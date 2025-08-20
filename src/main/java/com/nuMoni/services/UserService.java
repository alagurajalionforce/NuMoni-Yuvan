package com.nuMoni.services;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;

import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.nuMoni.dto.*;
import com.nuMoni.dao.*;
import com.nuMoni.exception.*;
import com.nuMoni.model.*;
import com.nuMoni.payload.request.*;
import com.nuMoni.payload.response.*;
import com.nuMoni.utils.*;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Service
public class UserService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    MerchantLocationRepository merchantLocationRepository;

    @Autowired
    ReviewRepository reviewRepository;

    @Autowired
    UserImageRepository userimageRepository;

    @Autowired
    BusinessImageRepository businessimageRepository;

    @Autowired
    UserMenuRepository usermenuRepository;

    @Autowired
    RefreshTokenRepository refreshTokenRepository;

    @Autowired
    MongoTemplate mongoTemplate;

    @Autowired
    MerchantDetailsRepository merchantRepository;

    @Autowired
    NotificationRepository notificationRepository;

    @Autowired
    RoleRepository roleRepository;

    @Value("${aws.s3.bucketName}")
    private String bucketName;

    @Value("${aws.s3.baseUrl}")
    private String baseUrl;

    @Autowired
    ConvertPdfToJpg convertPdfToJpg;

    @Autowired
    UserDeviceDetailRepository userDeviceDetailRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    CustomerDetailsRepository customerDetailsRepository;

    @Autowired
    CustomerLocationRepository customerLocationRepository;

    @Autowired
    DealRepository dealRepository;

    @Autowired
    DealImageRepository dealImageRepository;

    @Autowired
    BankInformationRepository bankInformationRepository;

    @Autowired
    NotificationService notificationService;

    @Autowired
    WalletRepository walletRepository;

    @Autowired
    PaymentGatewayService paymentGatewayService;

    @Autowired
    S3Utill s3Utill;

    private final S3Presigner presigner;


    @Autowired
    DateUtill dateUtill;

    @Autowired
    AuditService auditService;

    @Autowired
    BankNameRepository bankNameRepository;


    public UserService(@Value("${aws.s3.region}") String region) {

        this.presigner = S3Presigner.builder().region(Region.of(region)).credentialsProvider(DefaultCredentialsProvider.create()).build();
    }

    public UserDTO getUserProfile(String username) {

        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        UserDTO userDTO = mapUserToUserDTO(user);

        Optional<UserImage> userImage = userimageRepository.findByUserId(user.getId());
        if (userImage.isPresent()) {
            userDTO.setImageUrl(baseUrl + userImage.get().getImage());
            userDTO.setImage(userImage.get().getId());
        }

        Optional<BusinessImage> businessImage = businessimageRepository.findByUserId(user.getId());

        if (businessImage.isPresent()) {
            userDTO.setBusinessimageUrl(baseUrl + businessImage.get().getImage());
            userDTO.setBusinessimage(businessImage.get().getId());
        }

        Optional<MerchantDetails> merchantDetails = merchantRepository.findByUserId(user.getId());

        if (merchantDetails.isPresent()) {

            userDTO.setBusinessName(merchantDetails.get().getBusinessName());
            userDTO.setMerchantDetailsId(merchantDetails.get().getId());
            userDTO.setTin(merchantDetails.get().getTin());
            userDTO.setCategory(merchantDetails.get().getCategory());

            userDTO.setWebsite(merchantDetails.get().getWebsite());
            userDTO.setTiktok(merchantDetails.get().getTiktok());
            userDTO.setWhatsapp(merchantDetails.get().getWhatsapp());
            userDTO.setInstagram(merchantDetails.get().getInstagram());
            userDTO.setTwitter(merchantDetails.get().getTwitter());
            userDTO.setFacebook(merchantDetails.get().getFacebook());
            userDTO.setLinkedin(merchantDetails.get().getLinkedin());
            userDTO.setSnapchat(merchantDetails.get().getSnapchat());

            userDTO.setIdCardNo(merchantDetails.get().getIdCardNo());
            userDTO.setBusinessReqNo(merchantDetails.get().getBusinessReqNo());
            userDTO.setTinNo(merchantDetails.get().getTin());
            userDTO.setTinPath(merchantDetails.get().getTinPath());
            userDTO.setNationalIdCardNo(merchantDetails.get().getNationalIdCardNo());
            userDTO.setCacDocumentPath(merchantDetails.get().getCacDocumentPath());
            userDTO.setMenuPath(merchantDetails.get().getMenuPath());
            userDTO.setNotification(merchantDetails.get().isNotification());

        }
        return userDTO;
    }


    public UserDTO getUserProfilebyId(ObjectId id) {
        Optional<User> userData = userRepository.findById(id);

        if (userData.isPresent()) {
            User user = userData.get();

            UserDTO userDTO = mapUserToUserDTO(user);


            Optional<UserImage> userImage = userimageRepository.findByUserId(user.getId());
            if (userImage.isPresent()) {
                userDTO.setImage(userImage.get().getId());
            }

            Optional<BusinessImage> businessImage = businessimageRepository.findByUserId(user.getId());

            if (businessImage.isPresent()) {
                userDTO.setBusinessimage(businessImage.get().getId());
            }

            Optional<MerchantDetails> merchantDetails = merchantRepository.findByUserId(user.getId());

            if (merchantDetails.isPresent()) {
                userDTO.setBusinessName(merchantDetails.get().getBusinessName());
                userDTO.setMerchantDetailsId(merchantDetails.get().getId());
                userDTO.setTin(merchantDetails.get().getTin());
                userDTO.setCategory(merchantDetails.get().getCategory());
                userDTO.setWhatsapp(merchantDetails.get().getWhatsapp());
                userDTO.setInstagram(merchantDetails.get().getInstagram());
                userDTO.setTwitter(merchantDetails.get().getTwitter());
                userDTO.setFacebook(merchantDetails.get().getFacebook());
            }

            return userDTO;
        } else {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }

    }


    public Boolean updateUserImage(String userId, MultipartFile file) {
        Optional<UserImage> user = userimageRepository.findByUserId(userId);
        if (user.isPresent()) {
            String response = uploadtoS3(file);
            if (response != null) {
                user.get().setImage(response);
                userimageRepository.save(user.get());
            } else {
                return false;
            }
        } else {
            UserImage userimage = new UserImage();
            userimage.setUserId(userId);
            String response = uploadtoS3(file);
            userimage.setImage(response);
            userimageRepository.save(userimage);
        }
        return true;
    }

    public List<User> getUserList(ERole rolename) {
        Optional<Role> roles = roleRepository.findByName(rolename); // Assuming you have a method to find roles by name

        return roles.map(role -> {
            ObjectId objectId = new ObjectId(role.getId());
            List<User> users = userRepository.findByRoleId(objectId);
            users.forEach(user -> user.setPassword(null));  // Setting password to null to hide it
            return users;
        }).orElse(Collections.emptyList());
    }

    public String uploadtoS3(MultipartFile file) {

        Region yourRegion = Region.EU_WEST_1;

        S3Client s3Client = S3Client.builder().region(yourRegion).build();

        String uniqueIdentifier = UUID.randomUUID().toString();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder().bucket(bucketName).key(uniqueIdentifier + "_" + file.getOriginalFilename()).build();

        RequestBody requestBody;
        try {
            requestBody = RequestBody.fromInputStream(file.getInputStream(), file.getSize());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        PutObjectResponse response = s3Client.putObject(putObjectRequest, requestBody);
        if (response != null && response.eTag() != null) {
            System.out.println(" s3 Path == ");
            return uniqueIdentifier + "_" + file.getOriginalFilename();
        } else {
            return null;
        }
    }

    public ResponseEntity<?> downloadfile(String imageid, String type) throws Exception {
        System.out.println(imageid);
        if (Objects.nonNull(imageid) && !imageid.equals("null")) {
            if (type.equals("user")) {
                Optional<UserImage> user = userimageRepository.findById(new ObjectId(imageid));
                if (user.isPresent()) {
                    InputStream s3Object = downloadfroms3(user.get().getImage());

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.parseMediaType(Files.probeContentType(Path.of(user.get().getImage()))));
                    if (Objects.nonNull(s3Object)) {
                        return new ResponseEntity<>(new InputStreamResource(s3Object), headers, HttpStatus.OK);
                    } else {
                        System.out.println("Null Object");
                    }

                } else {
                    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
                }
            } else if (type.equals("business")) {
                Optional<BusinessImage> business = businessimageRepository.findById(new ObjectId(imageid));
                if (business.isPresent()) {
                    InputStream s3Object = downloadfroms3(business.get().getImage());

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.parseMediaType(Files.probeContentType(Path.of(business.get().getImage()))));
                    if (Objects.nonNull(s3Object)) {
                        return new ResponseEntity<>(new InputStreamResource(s3Object), headers, HttpStatus.OK);
                    }

                } else {
                    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
                }

            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        }


        return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }


    public ResponseEntity<?> downloadfile(String userId) throws Exception {
        System.out.println(userId);
        if (Objects.nonNull(userId) && !userId.equals("null")) {
            Optional<UserImage> user = userimageRepository.findByUserId((userId));
            if (user.isPresent()) {
                InputStream s3Object = downloadfroms3(user.get().getImage());

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.parseMediaType(Files.probeContentType(Path.of(user.get().getImage()))));
                if (Objects.nonNull(s3Object)) {
                    return new ResponseEntity<>(new InputStreamResource(s3Object), headers, HttpStatus.OK);
                } else {
                    System.out.println("Null Object");
                }

            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


    public InputStream downloadfroms3(String imagename) throws IOException {
        S3Client s3Client = S3Client.builder().region(Region.EU_WEST_1) // Replace with your AWS region
                .build();

        ResponseInputStream<GetObjectResponse> s3ObjectResponse = s3Client.getObject(GetObjectRequest.builder().bucket(bucketName).key(imagename).build());

        // Set the response headers

        return s3ObjectResponse;


    }

    public Boolean updateUserMenu(String userId, MultipartFile file) {
        try {


            List<String> menuInJpg = convertPdfToJpg.convertPdfToJpgAndUpload(file);

            Optional<UserMenu> user = usermenuRepository.findByUserId(userId);


            if (menuInJpg.isEmpty()) {
                return false;
            }

            if (user.isPresent()) {
                String response = uploadtoS3(file);
                if (Objects.nonNull(response)) {
                    user.get().setMenuFilesInJpg(menuInJpg);
                    user.get().setMenufile(response);
                    usermenuRepository.save(user.get());
                    return true;

                } else {
                    return false;
                }
            } else {
                String response = uploadtoS3(file);

                UserMenu userimage = new UserMenu();
                userimage.setUserId(userId);

                if (Objects.nonNull(response)) {
                    userimage.setMenufile(response);
                    userimage.setMenuFilesInJpg(menuInJpg);
                    usermenuRepository.save(userimage);
                    return true;
                } else {
                    return false;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public UserMenuResponse getUserMenu(String userId) {

        User user = userRepository.findByUserName(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Optional<UserMenu> usermenu = usermenuRepository.findByUserId(user.getId());

        if (usermenu.isPresent()) {
            System.out.println(usermenu.get().getUserId());
            UserMenuResponse userMenuResponse = new UserMenuResponse();
            userMenuResponse.setMenu(usermenu.get().getMenufile());
            userMenuResponse.setMenuId(usermenu.get().getId());
            userMenuResponse.setUserId(usermenu.get().getUserId());
            userMenuResponse.setUsername(user.getUserName());
            return userMenuResponse;
        } else {
            new ResourceNotFoundException("User not found with id: " + userId);

        }

        return null;
    }
/*


    private RewardTableDTO mapRewardTableToDTO(RewardTable rewardTable) {
        RewardTableDTO dto = new RewardTableDTO();
        dto.setMin(rewardTable.getMin());
        dto.setMax(rewardTable.getMax());
        dto.setId(rewardTable.getId());
        dto.setReward(rewardTable.getReward());
        return dto;
    }
*/


    private UserDTO mapUserToUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUserName(user.getUserName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setName(user.getName());
        dto.setLastName(user.getLastName());
        dto.setFirstName(user.getFirstName());
        //dto.setLocation(user.getLocation());
        return dto;
    }


    public Boolean updateBusinessImage(String userId, MultipartFile file) {
        Optional<BusinessImage> user = businessimageRepository.findByUserId(userId);
        if (user.isPresent()) {
            String response = uploadtoS3(file);
            if (Objects.nonNull(response)) {
                user.get().setImage(response);
                businessimageRepository.save(user.get());
                return true;
            } else {
                return false;
            }

        } else {
            BusinessImage userimage = new BusinessImage();
            userimage.setUserId(userId);
            String response = uploadtoS3(file);
            if (Objects.nonNull(response)) {
                userimage.setImage(response);
                businessimageRepository.save(userimage);
                return true;
            } else {
                return false;
            }
        }

    }

    public Boolean changeEmail(String userId, String email) {
        User user = userRepository.findByUserName(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));


        Optional<User> changeuser = userRepository.findByUserName(email);
        if (changeuser.isPresent()) {
            return false;
        } else {
            user.setUserName(email);
            userRepository.save(user);
            return true;
        }

    }


    public Boolean changePhoneNumber(String userId, String phoneNumber) {

        User user = userRepository.findByUserName(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Optional<User> changeuser = userRepository.findByUserName(phoneNumber);
        if (changeuser.isPresent()) {
            return false;
        } else {
            User oldUser = user;
            user.setPhoneNumber(phoneNumber);
            //user.setUserName(phoneNumber);
            userRepository.save(user);
            if (!Objects.equals(oldUser.getPhoneNumber(), phoneNumber)) {

                String type = null;
                String changeLog = null;
                if (user.getUserType().equalsIgnoreCase("MERCHANT")) {
                    changeLog = "Merchant PhoneNumber changed From " + user.getPhoneNumber() + " to  " + phoneNumber + ".";
                    type = "MERCHANT_USER";
                } else if (user.getUserType().equalsIgnoreCase("CUSTOMER")) {
                    changeLog = "Customer PhoneNumber changed From  " + user.getPhoneNumber() + " to  " + phoneNumber + ".";
                    type = "CUSTOMER_USER";
                } else if (user.getUserType().equalsIgnoreCase("NUMONI")) {
                    changeLog = "Numoni PhoneNumber changed From  " + user.getPhoneNumber() + " to " + phoneNumber + ".";
                    type = "NUMONI_USER";
                }
                auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", changeLog, type, user.getId(), UserThreadLocal.get().getDeviceId());

            }


            return true;
        }

    }


/*
    public Boolean changeBusinessDetails(BusinessRequest business, String username) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        Optional<MerchantDetails> merchantDetails = merchantRepository.findByUserId(user.getId());

        if (merchantDetails.isPresent()) {
            merchantDetails.get().setBusinessName(business.getBusinessName());
            //merchantDetails.get().setCategory(business.getCategory());
            merchantDetails.get().setWhatsapp(business.getWhatsapp());
            merchantDetails.get().setFacebook(business.getFacebook());
            merchantDetails.get().setInstagram(business.getInstagram());
            merchantDetails.get().setTwitter(business.getTwitter());
            merchantDetails.get().setTwitter(business.getTwitter());
            //merchantDetails.get().setLocation(business.getLocation());
            merchantRepository.save(merchantDetails.get());
        } else {
            return false;
        }
        if (Objects.nonNull(business.getPhoneNumber())) {
            user.setPhoneNumber(business.getPhoneNumber());
            //user.setLocation(business.getLocation());
            userRepository.save(user);
        }
        return true;
    }*/

    public MerchantDetailResponse getMerchantDetails(String merchantId) {

        Optional<MerchantDetails> details = merchantRepository.findByUserId(merchantId);

        if (details.isPresent()) {

            MerchantDetails merchantDetails = details.get();
            MerchantDetailResponse merchantDetailResponse = new MerchantDetailResponse();
            merchantDetailResponse.setMerchantId(merchantDetails.getUserId());
            if (merchantDetails.getQrCode() != null) {
                merchantDetailResponse.setQrCode(s3Utill.getImageUrl(merchantDetails.getQrCode()));
            }
            merchantDetailResponse.setDescription(merchantDetails.getDescription());
            merchantDetailResponse.setMerchantName(merchantDetails.getBusinessName());
            merchantDetailResponse.setMerchantId(merchantDetails.getId());
            merchantDetailResponse.setBusinessPhoneNo(merchantDetails.getBusinessPhoneNo());
            merchantDetailResponse.setStatus(merchantDetails.getStatus());

            merchantDetailResponse.setBusinessEmail(merchantDetails.getEmail());
            merchantDetailResponse.setDescription(merchantDetails.getDescription());
            merchantDetailResponse.setBusinessReqNo(merchantDetails.getBusinessReqNo());
            merchantDetailResponse.setRegisteredBusiness(merchantDetails.getRegisteredBusiness());
            merchantDetailResponse.setSpendMinimumAmount(merchantDetails.getSpendMinimumAmount());

            if (merchantDetails.getCacDocumentPath() != null && !merchantDetails.getCacDocumentPath().isEmpty()) {
                //System.out.println("cac==#"+merchantDetails.getCacDocumentPath()+"#===");
                merchantDetailResponse.setCacDocumentPath(s3Utill.getImageUrl(merchantDetails.getCacDocumentPath()));
            }
            if (merchantDetails.getReqCertificatePath() != null && !merchantDetails.getReqCertificatePath().isEmpty()) {
                //System.out.println("req==#"+merchantDetails.getReqCertificatePath()+"#===");
                merchantDetailResponse.setReqCertificatePath(s3Utill.getImageUrl(merchantDetails.getReqCertificatePath()));
            }
            if (merchantDetails.getBusinessImagePath() != null && !merchantDetails.getBusinessImagePath().isEmpty()) {
                //System.out.println("busimage==#"+merchantDetails.getBusinessImagePath()+"#===");
                merchantDetailResponse.setBusinessImagePath(s3Utill.getImageUrl(merchantDetails.getBusinessImagePath()));
            }
            if (merchantDetails.getTinPath() != null && !merchantDetails.getTinPath().isEmpty()) {
                //System.out.println("tin==#"+merchantDetails.getTinPath()+"#===");
                merchantDetailResponse.setTinPath(s3Utill.getImageUrl(merchantDetails.getTinPath()));
            }
            if (merchantDetails.getMenuPath() != null && !merchantDetails.getMenuPath().isEmpty()) {
                //System.out.println("menu==#"+merchantDetails.getMenuPath()+"#===");
                merchantDetailResponse.setMenuPath(s3Utill.getImageUrl(merchantDetails.getMenuPath()));
            }

            merchantDetailResponse.setNationalIdCardNo(merchantDetails.getNationalIdCardNo());
            merchantDetailResponse.setTinNo(merchantDetails.getTin());
            merchantDetailResponse.setIdCardNo(merchantDetails.getIdCardNo());
            merchantDetailResponse.setSellOffline(merchantDetails.getSellOffline());

            merchantDetailResponse.setVerifiedNin(merchantDetails.getVerifiedNin());
            merchantDetailResponse.setVerifiedCac(merchantDetails.getVerifiedCac());
            merchantDetailResponse.setVerifiedTin(merchantDetails.getVerifiedTin());

            Optional<Wallet> wallet = walletRepository.findByUserId(merchantDetails.getId());
            if (wallet.isPresent()) {
                merchantDetailResponse.setWallet(wallet.get());
            }

            Optional<User> user = userRepository.findById(merchantDetails.getUserId());
            if (user.isPresent()) {
                merchantDetailResponse.setUserInformation(getUserProfile(user.get().getUserName()));
            }

            List<MerchantLocation> locations = merchantLocationRepository.findByMerchantId(merchantDetails.getUserId());
            merchantDetailResponse.setLocations(locations);
            List<BankInformation> bankList = bankInformationRepository.findByMerchantId(merchantDetails.getUserId());
            merchantDetailResponse.setBankInformation(bankList);
            /*List<Deals> dealsList = dealRepository.findByUserId(merchantDetails.getUserId());
            if (!dealsList.isEmpty()) {
                List<DealsDTO> deals = dealsList.stream().map(data -> {
                            DealsDTO dealsDTO = new DealsDTO(data);
                            List<DealImage> dealImageList = dealImageRepository.findByDealId(dealsDTO.getId());
                            dealsDTO.setImagePath(dealImageList);
                            return dealsDTO;
                        }
                ).collect(Collectors.toList());
                merchantDetailResponse.setDeals(deals);
            }*/

            /*List<Review> reviews = reviewRepository.findByMerchantId(merchantDetails.getUserId());
            merchantDetailResponse.setReviews(reviews);
            if (reviews != null && !reviews.isEmpty()) {
                double averageRating = reviews.isEmpty() ?
                        0.0 :
                        reviews.stream().mapToDouble(Review::getRating).average().orElse(0.0);

                long numberOfReviews = reviews.size();
                merchantDetailResponse.setAverageRating(averageRating);
                merchantDetailResponse.setNumberOfReviews(numberOfReviews);
             *//*   Double percentage = rewardService.calculateRewardPercentage(merchantDetailResponse.getMerchantId(), Double.valueOf(amount));
                merchantDetailResponse.setPercentage(percentage);
                merchantDetailResponse.setRewardPoints(rewardService.calculateRewardPoints(Double.valueOf(amount), percentage));
              *//*
            }*/


            return merchantDetailResponse;

        } else {
            throw new ResourceNotFoundException("Details not found");
        }

    }

    public void addLocation(MerchantLocation location, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantLocation> optional = merchantLocationRepository.findById(location.getId());
        location.setMerchantId(user.getId());
        StringBuilder changeLog = new StringBuilder();
        if (optional.get().getCity() != null) {
            if (!Objects.equals(optional.get().getCity(), location.getCity())) {
                changeLog.append(" Merchant city changed from ").append(optional.get().getCity()).append(" To ").append(location.getCity()).append(".");
            }
        } else if (location.getCity() != null) {
            changeLog.append(" Merchant city set as ").append(location.getCity()).append(".");

        }
        if (optional.get().getStoreNo() != null) {
            if (!Objects.equals(optional.get().getStoreNo(), location.getStoreNo())) {
                changeLog.append(" Merchant storeNo changed from ").append(optional.get().getStoreNo()).append(" To ").append(location.getStoreNo()).append(".");
            }
        } else if (location.getStoreNo() != null) {
            changeLog.append(" Merchant storeNo set as ").append(location.getStoreNo()).append(".");

        }
        if (optional.get().getStreet() != null) {
            if (!Objects.equals(optional.get().getStreet(), location.getStreet())) {
                changeLog.append(" Merchant street changed from ").append(optional.get().getStreet()).append(" To ").append(location.getStreet()).append(".");
            }
        } else if (location.getStreet() != null) {
            changeLog.append(" Merchant street set as ").append(location.getStreet()).append(".");

        }
        if (optional.get().getCountry() != null) {
            if (!Objects.equals(optional.get().getCountry(), location.getStreet())) {
                changeLog.append(" Merchant country changed from ").append(optional.get().getCountry()).append(" To ").append(location.getCountry()).append(".");
            }
        } else if (location.getCountry() != null) {
            changeLog.append(" Merchant country set as ").append(location.getCountry()).append(".");

        }
        if (optional.get().getLatitude() != null) {
            if (!Objects.equals(optional.get().getLatitude(), location.getLatitude())) {
                changeLog.append(" Merchant latitude changed from ").append(optional.get().getLatitude()).append(" To ").append(location.getLatitude()).append(".");
            }
        } else if (location.getLatitude() != null) {
            changeLog.append(" Merchant latitude set as ").append(location.getLatitude()).append(".");

        }
        if (optional.get().getLongitude() != null) {
            if (!Objects.equals(optional.get().getLongitude(), location.getLongitude())) {
                changeLog.append(" Merchant longitude changed from ").append(optional.get().getLongitude()).append(" To ").append(location.getLongitude()).append(".");
            }
        } else if (location.getLongitude() != null) {
            changeLog.append(" Merchant longitude set as ").append(location.getLongitude()).append(".");

        }
        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", changeLog.toString(), "MERCHANT_USER", user.getId(), UserThreadLocal.get().getDeviceId());
        merchantLocationRepository.save(location);
    }


    public void addDeviceIdForLoggedUser(String userId, String deviceId) {
        if (deviceId != null && userId != null) {
            UserDeviceDetail userDeviceDetail = userDeviceDetailRepository.findByUserIdAndDeviceId(userId, deviceId);
            if (userDeviceDetail == null) {
                UserDeviceDetail device = new UserDeviceDetail();
                device.setDeviceId(deviceId);
                device.setUserId(userId);
                userDeviceDetailRepository.save(device);
            }
        }
    }

    public void deleteAccount(String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        updateAuditTrail(user, "userdelete", null);
        notificationRepository.deleteAll(notificationRepository.findByUserId(user.getId()));
        userRepository.delete(user);
    }


    public void webSiteAndSocialMedias(WebSiteAndSocialMedias webSiteAndSocialMedias, String username) {


        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantDetails> details = merchantRepository.findByUserId(webSiteAndSocialMedias.getMerchantId());
        if (details.isPresent()) {
            MerchantDetails merchantDetails = details.get();

            StringBuilder changeLog = new StringBuilder();

            if (merchantDetails.getWebsite() != null && !merchantDetails.getWebsite().isEmpty()) {
                if (!Objects.equals(merchantDetails.getWebsite(), webSiteAndSocialMedias.getWebsite())) {
                    changeLog.append(" Merchant website changed from ").append(merchantDetails.getWebsite()).append(" To ").append(webSiteAndSocialMedias.getWebsite()).append(".");
                }
            } else if (webSiteAndSocialMedias.getWebsite() != null) {
                changeLog.append(" Merchant website set as ").append(webSiteAndSocialMedias.getWebsite()).append(".");
            }
            if (merchantDetails.getWhatsapp() != null && !merchantDetails.getWhatsapp().isEmpty()) {
                if (!Objects.equals(merchantDetails.getWhatsapp(), webSiteAndSocialMedias.getWhatsapp())) {
                    changeLog.append(" Merchant Whatsapp changed from ").append(merchantDetails.getWhatsapp()).append(" To ").append(webSiteAndSocialMedias.getWhatsapp()).append(".");
                }
            } else if (webSiteAndSocialMedias.getWhatsapp() != null) {
                changeLog.append(" Merchant Whatsapp set as ").append(webSiteAndSocialMedias.getWhatsapp()).append(".");
            }
            if (merchantDetails.getInstagram() != null && !merchantDetails.getInstagram().isEmpty()) {
                if (!Objects.equals(merchantDetails.getInstagram(), webSiteAndSocialMedias.getInstagram())) {
                    changeLog.append(" Merchant Instagram changed from ").append(merchantDetails.getInstagram()).append(" To ").append(webSiteAndSocialMedias.getInstagram()).append(".");
                }
            } else if (webSiteAndSocialMedias.getInstagram() != null) {
                changeLog.append(" Merchant Instagram set as ").append(webSiteAndSocialMedias.getInstagram()).append(".");
            }

            if (merchantDetails.getTwitter() != null && !merchantDetails.getTwitter().isEmpty()) {
                if (!Objects.equals(merchantDetails.getTwitter(), webSiteAndSocialMedias.getTwitter())) {
                    changeLog.append(" Merchant Twitter changed from ").append(merchantDetails.getTwitter()).append(" To ").append(webSiteAndSocialMedias.getTwitter()).append(".");
                }
            } else if (webSiteAndSocialMedias.getTwitter() != null) {
                changeLog.append(" Merchant Twitter set as ").append(webSiteAndSocialMedias.getTwitter()).append(".");
            }

            if (merchantDetails.getFacebook() != null && !merchantDetails.getFacebook().isEmpty()) {
                if (!Objects.equals(merchantDetails.getFacebook(), webSiteAndSocialMedias.getFacebook())) {
                    changeLog.append(" Merchant Facebook changed from ").append(merchantDetails.getFacebook()).append(" To ").append(webSiteAndSocialMedias.getFacebook()).append(".");
                }
            } else if (webSiteAndSocialMedias.getFacebook() != null) {
                changeLog.append(" Merchant Facebook set as ").append(webSiteAndSocialMedias.getFacebook()).append(".");
            }

            if (merchantDetails.getLinkedin() != null && !merchantDetails.getLinkedin().isEmpty()) {
                if (!Objects.equals(merchantDetails.getLinkedin(), webSiteAndSocialMedias.getLinkedin())) {
                    changeLog.append(" Merchant Linkedin changed from ").append(merchantDetails.getLinkedin()).append(" To ").append(webSiteAndSocialMedias.getLinkedin()).append(".");
                }
            } else if (webSiteAndSocialMedias.getLinkedin() != null) {
                changeLog.append(" Merchant Linkedin set as ").append(webSiteAndSocialMedias.getLinkedin()).append(".");
            }

            if (merchantDetails.getTiktok() != null && !merchantDetails.getTiktok().isEmpty()) {
                if (!Objects.equals(merchantDetails.getTiktok(), webSiteAndSocialMedias.getTiktok())) {
                    changeLog.append(" Merchant Tiktok changed from ").append(merchantDetails.getTiktok()).append(" To ").append(webSiteAndSocialMedias.getTiktok()).append(".");
                }
            } else if (webSiteAndSocialMedias.getTiktok() != null) {
                changeLog.append(" Merchant Tiktok set as ").append(webSiteAndSocialMedias.getTiktok()).append(".");
            }

            if (merchantDetails.getSnapchat() != null && !merchantDetails.getSnapchat().isEmpty()) {
                if (!Objects.equals(merchantDetails.getSnapchat(), webSiteAndSocialMedias.getSnapchat())) {
                    changeLog.append(" Merchant Snapchat changed from ").append(merchantDetails.getSnapchat()).append(" To ").append(webSiteAndSocialMedias.getSnapchat()).append(".");
                }
            } else if (webSiteAndSocialMedias.getSnapchat() != null) {
                changeLog.append(" Merchant Snapchat set as ").append(webSiteAndSocialMedias.getSnapchat()).append(".");
            }

            merchantDetails.setWebsite(webSiteAndSocialMedias.getWebsite());
            merchantDetails.setWhatsapp(webSiteAndSocialMedias.getWhatsapp());
            merchantDetails.setFacebook(webSiteAndSocialMedias.getFacebook());
            merchantDetails.setInstagram(webSiteAndSocialMedias.getInstagram());
            merchantDetails.setTwitter(webSiteAndSocialMedias.getTwitter());
            merchantDetails.setTiktok(webSiteAndSocialMedias.getTiktok());
            merchantDetails.setLinkedin(webSiteAndSocialMedias.getLinkedin());
            merchantDetails.setSnapchat(webSiteAndSocialMedias.getSnapchat());
            merchantRepository.save(merchantDetails);

            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", changeLog.toString(), "MERCHANT_USER", user.getId(), UserThreadLocal.get().getDeviceId());
        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public void businessInformation(BusinessRequest businessRequest, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantDetails> details = merchantRepository.findByUserId(businessRequest.getMerchantId());
        if (details.isPresent()) {

            MerchantDetails merchantDetails = details.get();

            StringBuilder changeLog = new StringBuilder();

            if (merchantDetails.getBusinessName() != null && !merchantDetails.getBusinessName().isEmpty()) {
                if (!Objects.equals(merchantDetails.getBusinessName(), businessRequest.getBusinessName())) {
                    changeLog.append(" Merchant BusinessName changed from ").append(merchantDetails.getBusinessName()).append(" To ").append(businessRequest.getBusinessName()).append(".");
                }
            } else if (businessRequest.getBusinessName() != null && !businessRequest.getBusinessName().isEmpty()) {
                changeLog.append(" Merchant BusinessName set as ").append(businessRequest.getBusinessName()).append(".");
            }

            if (merchantDetails.getBusinessPhoneNo() != null && !merchantDetails.getBusinessPhoneNo().isEmpty()) {
                if (!Objects.equals(merchantDetails.getBusinessPhoneNo(), businessRequest.getBusinessPhoneNo())) {
                    changeLog.append(" Merchant BusinessPhoneNo changed from ").append(merchantDetails.getBusinessPhoneNo()).append(" To ").append(businessRequest.getBusinessPhoneNo()).append(".");
                }
            } else if (businessRequest.getBusinessPhoneNo() != null && !businessRequest.getBusinessPhoneNo().isEmpty() ) {
                changeLog.append(" Merchant BusinessPhoneNo set as ").append(businessRequest.getBusinessPhoneNo()).append(".");
            }

            if (merchantDetails.getBusinessReqNo() != null && !merchantDetails.getBusinessReqNo().isEmpty()) {
                if (!Objects.equals(merchantDetails.getBusinessReqNo(), businessRequest.getBusinessReqNo())) {
                    changeLog.append(" Merchant BusinessReqNo changed from ").append(merchantDetails.getBusinessReqNo()).append(" To ").append(businessRequest.getBusinessReqNo()).append(".");
                }
            } else if (businessRequest.getBusinessReqNo() != null && !businessRequest.getBusinessReqNo().isEmpty()) {
                changeLog.append(" Merchant BusinessReqNo set as ").append(businessRequest.getBusinessReqNo()).append(".");
            }

            if (merchantDetails.getEmail() != null && !merchantDetails.getEmail().isEmpty()) {
                if (!Objects.equals(merchantDetails.getEmail(), businessRequest.getBusinessEmail())) {
                    changeLog.append(" Merchant BusinessEmail changed from ").append(merchantDetails.getEmail()).append(" To ").append(businessRequest.getBusinessEmail()).append(".");
                }
            } else if (businessRequest.getBusinessEmail() != null && !businessRequest.getBusinessEmail().isEmpty() ) {
                changeLog.append(" Merchant BusinessEmail set as ").append(businessRequest.getBusinessEmail()).append(".");
            }

            if (merchantDetails.getTin() != null && !merchantDetails.getTin().isEmpty()) {
                if (!Objects.equals(merchantDetails.getTin(), businessRequest.getTinNo())) {
                    changeLog.append(" Merchant tinNo changed from ").append(merchantDetails.getTinNo()).append(" To ").append(businessRequest.getTinNo()).append(".");
                }
            } else if (businessRequest.getTinNo() != null && !businessRequest.getTinNo().isEmpty() ) {
                changeLog.append(" Merchant tinNo set as ").append(businessRequest.getTinNo()).append(".");
            }

            if (merchantDetails.getTinPath() != null && !merchantDetails.getTinPath().isEmpty()) {
                if (businessRequest.getTinPath() != null && !businessRequest.getTinPath().isEmpty()) {
                    if (!Objects.equals(merchantDetails.getTinPath(), businessRequest.getTinPath())) {
                        changeLog.append(" Merchant TinPath changed from ").append(merchantDetails.getTinPath()).append(" To ").append(businessRequest.getTinPath()).append(".");
                    }
                }
            } else if (businessRequest.getTinPath() != null && !businessRequest.getTinPath().isEmpty()) {
                changeLog.append(" Merchant TinPath set as ").append(businessRequest.getTinPath()).append(".");
            }

            if (merchantDetails.getMenuPath() != null && !merchantDetails.getMenuPath().isEmpty()) {
                if (businessRequest.getMenuPath() != null && !businessRequest.getMenuPath().isEmpty()) {
                    if (!Objects.equals(merchantDetails.getMenuPath(), businessRequest.getMenuPath())) {
                        changeLog.append(" Merchant MenuPath changed from ").append(merchantDetails.getMenuPath()).append(" To ").append(businessRequest.getMenuPath()).append(".");
                    }
                }
            } else if (businessRequest.getMenuPath() != null && !businessRequest.getMenuPath().isEmpty()) {
                changeLog.append(" Merchant MenuPath set as ").append(businessRequest.getMenuPath()).append(".");
            }

            if (merchantDetails.getIdCardNo() != null && !merchantDetails.getIdCardNo().isEmpty()) {
                if (!Objects.equals(merchantDetails.getIdCardNo(), businessRequest.getIdCardNo())) {
                    changeLog.append(" Merchant IdCardNo changed from ").append(merchantDetails.getIdCardNo()).append(" To ").append(businessRequest.getIdCardNo()).append(".");
                }
            } else if (businessRequest.getIdCardNo() != null && !businessRequest.getIdCardNo().isEmpty()) {
                changeLog.append(" Merchant IdCardNo set as ").append(businessRequest.getIdCardNo()).append(".");
            }

            if (merchantDetails.getDescription() != null && !merchantDetails.getDescription().isEmpty()) {
                if (!Objects.equals(merchantDetails.getDescription(), businessRequest.getDescription())) {
                    changeLog.append(" Merchant Description changed from ").append(merchantDetails.getDescription()).append(" To ").append(businessRequest.getDescription()).append(".");
                }
            } else if (businessRequest.getDescription() != null && !businessRequest.getDescription().isEmpty() ) {
                changeLog.append(" Merchant Description set as ").append(businessRequest.getDescription()).append(".");
            }

            if (merchantDetails.getNationalIdCardNo() != null && !merchantDetails.getNationalIdCardNo().isEmpty()) {
                if (!Objects.equals(merchantDetails.getNationalIdCardNo(), businessRequest.getNationalIdCardNo())) {
                    changeLog.append(" Merchant NationalIdCardNo changed from ").append(merchantDetails.getNationalIdCardNo()).append(" To ").append(businessRequest.getNationalIdCardNo()).append(".");
                }
            } else if (businessRequest.getNationalIdCardNo() != null) {
                changeLog.append(" Merchant NationalIdCardNo set as ").append(businessRequest.getNationalIdCardNo()).append(".");
            }

            if (merchantDetails.getReqCertificatePath() != null && !merchantDetails.getReqCertificatePath().isEmpty()) {
                if (businessRequest.getReqCertificatePath() != null && !businessRequest.getReqCertificatePath().isEmpty()) {

                    if (!Objects.equals(merchantDetails.getReqCertificatePath(), businessRequest.getReqCertificatePath())) {
                        changeLog.append(" Merchant ReqCertificatePath changed from ").append(merchantDetails.getReqCertificatePath()).append(" To ").append(businessRequest.getReqCertificatePath()).append(".");
                    }
                }
            } else if (businessRequest.getReqCertificatePath() != null && !businessRequest.getReqCertificatePath().isEmpty()) {
                changeLog.append(" Merchant ReqCertificatePath set as ").append(businessRequest.getReqCertificatePath()).append(".");
            }
            if (merchantDetails.getRegisteredBusiness() != null) {
                if (!Objects.equals(merchantDetails.getRegisteredBusiness(), businessRequest.getRegisteredBusiness())) {
                    changeLog.append(" Merchant RegisteredBusiness changed from ").append(merchantDetails.getRegisteredBusiness()).append(" To ").append(businessRequest.getRegisteredBusiness()).append(".");
                }
            } else if (businessRequest.getRegisteredBusiness() != null) {
                changeLog.append(" Merchant RegisteredBusiness set as ").append(businessRequest.getRegisteredBusiness()).append(".");
            }

            if (merchantDetails.getCacDocumentPath() != null && !merchantDetails.getCacDocumentPath().isEmpty()) {
                if (businessRequest.getCacDocumentPath() != null && !businessRequest.getCacDocumentPath().isEmpty()) {
                    if (!Objects.equals(merchantDetails.getCacDocumentPath(), businessRequest.getCacDocumentPath())) {
                        changeLog.append(" Merchant CacDocumentPath changed from ").append(merchantDetails.getCacDocumentPath()).append(" To ").append(businessRequest.getCacDocumentPath()).append(".");
                    }
                }
            } else if (businessRequest.getCacDocumentPath() != null && !businessRequest.getCacDocumentPath().isEmpty()) {
                changeLog.append(" Merchant CacDocumentPath set as ").append(businessRequest.getCacDocumentPath()).append(".");
            }

            if (merchantDetails.getSpendMinimumAmount() != null && !merchantDetails.getSpendMinimumAmount().isEmpty()) {
                if (!Objects.equals(merchantDetails.getSpendMinimumAmount(), businessRequest.getSpendMinimumAmount())) {
                    changeLog.append(" Merchant SpendMinimumAmount changed from ").append(merchantDetails.getSpendMinimumAmount()).append(" To ").append(businessRequest.getSpendMinimumAmount()).append(".");
                }
            } else if (businessRequest.getSpendMinimumAmount() != null && !businessRequest.getSpendMinimumAmount().isEmpty() ) {
                changeLog.append(" Merchant SpendMinimumAmount set as ").append(businessRequest.getSpendMinimumAmount()).append(".");
            }
            if (businessRequest.getTinPath() != null && !businessRequest.getTinPath().isEmpty()) {
                merchantDetails.setBusinessName(businessRequest.getBusinessName());
            }
            if (businessRequest.getTinPath() != null && !businessRequest.getTinPath().isEmpty()) {
                merchantDetails.setBusinessPhoneNo(businessRequest.getBusinessPhoneNo());
            }
            if (businessRequest.getTinPath() != null && !businessRequest.getTinPath().isEmpty()) {
                merchantDetails.setEmail(businessRequest.getBusinessEmail());
            }
            if (businessRequest.getTinPath() != null && !businessRequest.getTinPath().isEmpty()) {
                merchantDetails.setTin(businessRequest.getTinNo());
            }
            if (businessRequest.getDescription() != null && !businessRequest.getDescription().isEmpty()) {
                merchantDetails.setDescription(businessRequest.getDescription());
            }
            if (businessRequest.getTinPath() != null && !businessRequest.getTinPath().isEmpty()) {
                merchantDetails.setTinPath(businessRequest.getTinPath());
            }
            if (businessRequest.getMenuPath() != null && !businessRequest.getMenuPath().isEmpty()) {
                merchantDetails.setMenuPath(businessRequest.getMenuPath());
            }
            if (businessRequest.getIdCardNo() != null && !businessRequest.getIdCardNo().isEmpty()) {
                merchantDetails.setIdCardNo(businessRequest.getIdCardNo());
            }
            if (businessRequest.getNationalIdCardNo() != null && !businessRequest.getNationalIdCardNo().isEmpty()) {
                merchantDetails.setNationalIdCardNo(businessRequest.getNationalIdCardNo());
            }
            if (businessRequest.getBusinessReqNo() != null && !businessRequest.getBusinessReqNo().isEmpty()) {
                merchantDetails.setBusinessReqNo(businessRequest.getBusinessReqNo());
            }
            if (businessRequest.getRegisteredBusiness() != null ) {
                merchantDetails.setRegisteredBusiness(businessRequest.getRegisteredBusiness());
            }
            if (businessRequest.getCacDocumentPath() != null && !businessRequest.getCacDocumentPath().isEmpty()) {
                merchantDetails.setCacDocumentPath(businessRequest.getCacDocumentPath());
            }
            if (businessRequest.getReqCertificatePath() != null && !businessRequest.getReqCertificatePath().isEmpty()) {
                merchantDetails.setReqCertificatePath(businessRequest.getReqCertificatePath());
            }
            if (businessRequest.getSpendMinimumAmount() != null && !businessRequest.getSpendMinimumAmount().isEmpty()) {
                merchantDetails.setSpendMinimumAmount(businessRequest.getSpendMinimumAmount());
            }
            MerchantDetails res = merchantRepository.save(merchantDetails);

            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", changeLog.toString(), "MERCHANT_USER", user.getId(), UserThreadLocal.get().getDeviceId());
            notificationService.saveNotification(user.getId(), "Profile successfully updated", "Your business profile was updated successfully.");
        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public void bankInformation(BankRequest bankRequest, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantDetails> details = merchantRepository.findByUserId(bankRequest.getMerchantId());
        if (details.isPresent()) {
            if (bankRequest.getId() != null) {
                Optional<BankInformation> bankInformationOptional = bankInformationRepository.findById(bankRequest.getId());
                if (bankInformationOptional.isPresent()) {
                    BankInformation bankInformation = bankInformationOptional.get();
                    bankInformation.setMerchantId(bankRequest.getMerchantId());
                    bankInformation.setBankname(bankRequest.getBankname());
                    bankInformation.setAccountNo(bankRequest.getAccountNo());
                    bankInformation.setBankcode(bankRequest.getBankcode());
                    bankInformation.setBankTransferCode(bankRequest.getBankTransferCode());
                    bankInformation.setAccountHolderName(bankRequest.getAccountHolderName());
                    bankInformation.setUpdatedDt(dateUtill.getNGDate());
                    bankInformationRepository.save(bankInformation);
                    auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", "MERCHANT Update BankInformation ", "MERCHANT_USER", user.getId(), UserThreadLocal.get().getDeviceId());

                } else {
                    BankInformation bankInformation = new BankInformation();
                    bankInformation.setMerchantId(bankRequest.getMerchantId());
                    bankInformation.setBankname(bankRequest.getBankname());
                    bankInformation.setAccountNo(bankRequest.getAccountNo());
                    bankInformation.setBankcode(bankRequest.getBankcode());
                    bankInformation.setBankTransferCode(bankRequest.getBankTransferCode());
                    bankInformation.setAccountHolderName(bankRequest.getAccountHolderName());
                    bankInformation.setCreatedDt(dateUtill.getNGDate());
                    bankInformation.setUpdatedDt(dateUtill.getNGDate());
                    bankInformationRepository.save(bankInformation);
                    auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "CREATE", "MERCHANT Create BankInformation", "MERCHANT_USER", user.getId(), UserThreadLocal.get().getDeviceId());

                }
            } else {
                BankInformation bankInformation = new BankInformation();
                bankInformation.setMerchantId(bankRequest.getMerchantId());
                bankInformation.setBankname(bankRequest.getBankname());
                bankInformation.setBankcode(bankRequest.getBankcode());
                bankInformation.setBankTransferCode(bankRequest.getBankTransferCode());
                bankInformation.setAccountNo(bankRequest.getAccountNo());
                bankInformation.setCreatedDt(dateUtill.getNGDate());
                bankInformation.setUpdatedDt(dateUtill.getNGDate());
                bankInformationRepository.save(bankInformation);
                auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "CREATE", "MERCHANT Create BankInformation  ", "MERCHANT_USER", user.getId(), UserThreadLocal.get().getDeviceId());

            }
        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public void updateBankName(BankInformation information) {

        Optional<BankName> bankNameOptional = bankNameRepository.findByBanknameAndBankcode(information.getBankname(), information.getBankcode());
        if(!bankNameOptional.isPresent()){
            BankName bankName = new BankName();
            bankName.setBankcode(information.getBankcode());
            bankName.setCreatedDt(dateUtill.getNGDate());
            bankName.setTransfercode(information.getBankTransferCode());
            bankName.setBankname(information.getBankname());
            bankNameRepository.save(bankName);
        }
    }


    public void enableMerchantNotification(boolean enable, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantDetails> details = merchantRepository.findByUserId(user.getId());
        if (details.isPresent()) {
            MerchantDetails merchantDetails = details.get();
            merchantDetails.setNotification(enable);
            merchantRepository.save(merchantDetails);
            String auditText = null;
            if (enable) {
                auditText = "Merchant Enable Notification Settings ";
            } else {
                auditText = "Merchant Disable Notification Settings ) ";
            }
            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", auditText, "MERCHANT_USER", user.getId(), UserThreadLocal.get().getDeviceId());
        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public void updateCategory(CategoryRequest categoryRequest, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantDetails> details = merchantRepository.findByUserId(categoryRequest.getMerchantId());
        if (details.isPresent()) {
            MerchantDetails merchantDetails = details.get();
            merchantDetails.setCategory(categoryRequest.getCategory());
            merchantRepository.save(merchantDetails);
            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", "MERCHANT Updated  Category", "MERCHANT_USER", user.getId(), UserThreadLocal.get().getDeviceId());
        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public void personalInformation(PersonalInformationRequest request, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        StringBuilder changeLog = new StringBuilder();
        if (request.getName() != null && !request.getName().isEmpty()) {
            if (!Objects.equals(user.getName(), request.getName())) {
                changeLog.append(" Merchant name changed from ").append(user.getName()).append(" To ").append(request.getName()).append(".");
            }
            user.setName(request.getName());
        }
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (!Objects.equals(user.getEmail(), request.getEmail())) {
                changeLog.append(" Merchant email changed from ").append(user.getEmail()).append(" To ").append(request.getEmail()).append(".");
            }
            user.setUserName(request.getEmail());
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isEmpty()) {
            if (!Objects.equals(user.getPhoneNumber(), request.getPhoneNumber())) {
                changeLog.append(" Merchant phoneNumber changed from ").append(user.getPhoneNumber()).append(" To ").append(request.getPhoneNumber()).append(".");
            }
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getFirstName() != null && !request.getFirstName().isEmpty()) {
            if (!Objects.equals(user.getFirstName(), request.getFirstName())) {
                changeLog.append(" Merchant firstName changed from ").append(user.getFirstName()).append(" To ").append(request.getFirstName()).append(".");
            }
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null && !request.getLastName().isEmpty()) {
            if (!Objects.equals(user.getLastName(), request.getLastName())) {
                changeLog.append(" Merchant lastName changed from ").append(user.getEmail()).append(" To ").append(request.getLastName()).append(".");
            }
            user.setLastName(request.getLastName());
        }

        User rs = userRepository.save(user);


        auditService.saveAudit(rs.getId(), rs.getUserName(), rs.getUserType(), rs.getEmail(), "UPDATE", changeLog.toString(), "MERCHANT_USER", rs.getId(), UserThreadLocal.get().getDeviceId());
    }


    public void updatePassword(PasswordRequest request, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        user.setPassword(encoder.encode(request.getNewPassword()));
        userRepository.save(user);
        String type = null;
        String changeLog = null;
        if (user.getUserType().equalsIgnoreCase("MERCHANT")) {

            changeLog = "MERCHANT Password reset";
            type = "MERCHANT_USER";
        } else if (user.getUserType().equalsIgnoreCase("CUSTOMER")) {

            changeLog = "Customer Password reset";
            type = "CUSTOMER_USER";
        } else if (user.getUserType().equalsIgnoreCase("NUMONI")) {

            changeLog = "Numoni user Password reset";
            type = "NUMONI_USER";
        }

        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", changeLog, type, user.getId(), UserThreadLocal.get().getDeviceId());

        notificationService.saveNotification(user.getId(), "Password change", "Your password was changed. If this wasn’t you, contact support.");
    }


    // customer

    public void addCustomerLocation(CustomerLocation location, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<CustomerLocation> optional = customerLocationRepository.findById(location.getId());
        location.setCustomerId(user.getId());
        StringBuilder changeLog = new StringBuilder();
        if (optional.get().getCity() != null) {
            if (!Objects.equals(optional.get().getCity(), location.getCity())) {
                changeLog.append(" Customer city changed from ").append(optional.get().getCity()).append(" To ").append(location.getCity()).append(".");
            }
        } else if (location.getCity() != null) {
            changeLog.append(" Customer city set as ").append(location.getCity()).append(".");

        }
        if (optional.get().getHomeNumber() != null) {
            if (!Objects.equals(optional.get().getHomeNumber(), location.getHomeNumber())) {
                changeLog.append(" Customer homeNumber changed from ").append(optional.get().getHomeNumber()).append(" To ").append(location.getHomeNumber()).append(".");
            }
        } else if (location.getHomeNumber() != null) {
            changeLog.append(" Customer homeNumber set as ").append(location.getHomeNumber()).append(".");

        }
        if (optional.get().getStreet() != null) {
            if (!Objects.equals(optional.get().getStreet(), location.getStreet())) {
                changeLog.append(" Customer street changed from ").append(optional.get().getStreet()).append(" To ").append(location.getStreet()).append(".");
            }
        } else if (location.getStreet() != null) {
            changeLog.append(" Customer street set as ").append(location.getStreet()).append(".");

        }
        if (optional.get().getCountry() != null) {
            if (!Objects.equals(optional.get().getCountry(), location.getStreet())) {
                changeLog.append(" Customer country changed from ").append(optional.get().getCountry()).append(" To ").append(location.getCountry()).append(".");
            }
        } else if (location.getCountry() != null) {
            changeLog.append(" Customer country set as ").append(location.getCountry()).append(".");

        }
        if (optional.get().getLatitude() != null) {
            if (!Objects.equals(optional.get().getLatitude(), location.getLatitude())) {
                changeLog.append(" Customer latitude changed from ").append(optional.get().getLatitude()).append(" To ").append(location.getLatitude()).append(".");
            }
        } else if (location.getLatitude() != null) {
            changeLog.append(" Customer latitude set as ").append(location.getLatitude()).append(".");

        }
        if (optional.get().getLongitude() != null) {
            if (!Objects.equals(optional.get().getLongitude(), location.getLongitude())) {
                changeLog.append(" Customer longitude changed from ").append(optional.get().getLongitude()).append(" To ").append(location.getLongitude()).append(".");
            }
        } else if (location.getLongitude() != null) {
            changeLog.append(" Customer longitude set as ").append(location.getLongitude()).append(".");

        }
        customerLocationRepository.save(location);
        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", changeLog.toString(), "CUSTOMER_USER", user.getId(), UserThreadLocal.get().getDeviceId());

    }


    public void customerPersonalInformation(PersonalInformationRequest request, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        User oldUser = user;

        StringBuilder changeLog = new StringBuilder();

        user.setName(request.getName());
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {

            user.setUserName(request.getEmail() + "_CUSTOMER");
            user.setEmail(request.getEmail());

            if (!Objects.equals(oldUser.getEmail(), request.getEmail())) {
                changeLog.append("Customer userName changed from ").append(oldUser.getEmail()).append(" to ").append(request.getEmail()).append(". ");
            }
        }

        if (oldUser.getPhoneNumber() != null && !oldUser.getPhoneNumber().isEmpty()) {
            user.setPhoneNumber(request.getPhoneNumber());
            if (!Objects.equals(oldUser.getPhoneNumber(), request.getPhoneNumber())) {
                changeLog.append("Customer Phonenumber changed from ").append(oldUser.getPhoneNumber()).append(" to ").append(request.getPhoneNumber()).append(". ");
            }
        } else if (request.getPhoneNumber() != null && !request.getPhoneNumber().isEmpty()) {
            changeLog.append("Customer Phonenumber Set us ").append(request.getPhoneNumber()).append(".");
        }

        if (request.getName() != null && !request.getName().isEmpty()) {
            user.setName(request.getName());
            if (!Objects.equals(oldUser.getName(), request.getName())) {
                changeLog.append("Customer name changed from ").append(oldUser.getName()).append(" to ").append(request.getName()).append(". ");
            }
        } else if (request.getName() != null && !request.getName().isEmpty()) {
            changeLog.append("Customer name Set us ").append(request.getName()).append(".");
        }

        User user1 = userRepository.save(user);

        Optional<CustomerDetails> customerDetails = customerDetailsRepository.findByUserId(user1.getId());

        if (customerDetails.isPresent()) {
            CustomerDetails customerDetails1 = customerDetails.get();

            if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                user.setUserName(request.getEmail());
            }

            if (request.getPhoneNumber() != null && !request.getPhoneNumber().isEmpty()) {
                customerDetails1.setPhoneNumber(request.getPhoneNumber());
            }

            if (request.getName() != null && !request.getName().isEmpty()) {
                customerDetails1.setName(request.getName());
                if (!Objects.equals(oldUser.getName(), request.getName())) {
                    changeLog.append("Customer Name changed from ").append(oldUser.getName()).append(" to ").append(request.getName()).append(". ");
                }
            }

            customerDetailsRepository.save(customerDetails1);
        }


        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", changeLog.toString(), "CUSTOMER_USER", user.getId(), UserThreadLocal.get().getDeviceId());

    }

    public void enableCustomerNotification(boolean enable, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<CustomerDetails> customerDetails = customerDetailsRepository.findByUserId(user.getId());
        if (customerDetails.isPresent()) {
            CustomerDetails customerDetails1 = customerDetails.get();
            customerDetails1.setNotification(enable);
            customerDetailsRepository.save(customerDetails1);
            String auditText = null;
            if (enable) {
                auditText = " Customer Enable Notification Settings ";
            } else {
                auditText = "Customer Disable Notification Settings ) ";
            }
            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", auditText, "CUSTOMER_USER", user.getId(), UserThreadLocal.get().getDeviceId());
        } else {
            throw new RuntimeException("Customer not Found");
        }
    }

    public List<CustomerResponse> customerList(String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        List<CustomerDetails> details = customerDetailsRepository.findAll();
        if (!details.isEmpty()) {
            List<CustomerResponse> customerResponses = details.stream().map(data -> {
                CustomerResponse response = new CustomerResponse(data);
                Optional<UserImage> userImage = userimageRepository.findByUserId(response.getUserId());
                if (userImage.isPresent()) {
                    response.setUserImagePath(userImage.get().getImage());
                }
                List<CustomerLocation> customerLocations = customerLocationRepository.findByCustomerId(response.getUserId());
                if (!customerLocations.isEmpty()) {
                    response.setLocations(customerLocations);
                }
                return response;
            }).collect(Collectors.toList());
            return customerResponses;
        } else {
            throw new RuntimeException("Deals not Found");
        }
    }


    public ResponseEntity<?> allCustomerList(String customerName, String username, Pageable pageable) {

        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        Page<CustomerDetails> list = null;
        if (customerName != null) {
            list = customerDetailsRepository.findAll(customerName, pageable);
        } else {
            list = customerDetailsRepository.findAll(pageable);
        }

        if (list != null) {

            List<CustomerResponse> result = list.stream().map(data -> {
                CustomerResponse response = new CustomerResponse(data);
                Optional<UserImage> userImage = userimageRepository.findByUserId(response.getUserId());
                if (userImage.isPresent()) {
                    if (userImage.get().getImage() != null && !userImage.get().getImage().isEmpty()) {
                        response.setUserImagePath(s3Utill.getImageUrl(userImage.get().getImage()));
                    }
                }
                List<CustomerLocation> customerLocations = customerLocationRepository.findByCustomerId(response.getUserId());
                if (!customerLocations.isEmpty()) {
                    response.setLocations(customerLocations);
                }
                return response;
            }).collect(Collectors.toList());

            PageDataDto<CustomerResponse> pageData = new PageDataDto(result, list);
            return new ResponseEntity<PageDataDto<CustomerResponse>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<SupportTicketDTO>(HttpStatus.NOT_FOUND);
        }

    }


    public CustomerResponse customerDetails(String userId) {

        Optional<CustomerDetails> details = customerDetailsRepository.findByUserId(userId);
        if (details.isPresent()) {
            CustomerDetails customerDetails = details.get();
            if (customerDetails.getKudaAccountNumber() == null) {
                paymentGatewayService.createVirtualAccount(customerDetails);
            }
            CustomerResponse response = new CustomerResponse(customerDetails);
            Optional<Wallet> wallet = walletRepository.findByUserId(response.getId());
            if (wallet.isPresent()) {
                response.setWallet(wallet.get());
            }
            Optional<UserImage> userImage = userimageRepository.findByUserId(response.getUserId());
            if (userImage.isPresent()) {
                response.setUserImagePath(s3Utill.getImageUrl(userImage.get().getImage()));
            }
            List<CustomerLocation> customerLocations = customerLocationRepository.findByCustomerId(response.getUserId());
            if (!customerLocations.isEmpty()) {
                response.setLocations(customerLocations);
            }
            return response;
        } else {
            throw new RuntimeException("Customer not Found");
        }
    }


    public ResponseEntity<?> merchantList(String username, String merchantName, Pageable page) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Pageable pageable = PageRequest.of(page.getPageNumber(), page.getPageSize(), Sort.by(Sort.Direction.DESC, "updatedDt"));
        Page<MerchantDetails> list = null;
        if (merchantName != null) {
            list = merchantRepository.findAll(merchantName, pageable);
        } else {
            list = merchantRepository.findAll(pageable);
        }
        if (list != null) {
            List<MerchantDTO> result = list.toList().stream().map(data -> {
                MerchantDTO merchantDTO = new MerchantDTO(data);
                if (merchantDTO.getCacDocumentPath() != null && !merchantDTO.getCacDocumentPath().isEmpty()) {
                    merchantDTO.setCacDocumentPath(s3Utill.getImageUrl(merchantDTO.getCacDocumentPath()));
                }
                if (merchantDTO.getReqCertificatePath() != null && !merchantDTO.getReqCertificatePath().isEmpty()) {
                    merchantDTO.setReqCertificatePath(s3Utill.getImageUrl(merchantDTO.getReqCertificatePath()));
                }
                if (merchantDTO.getBusinessImagePath() != null && !merchantDTO.getBusinessImagePath().isEmpty()) {
                    merchantDTO.setBusinessImagePath(s3Utill.getImageUrl(merchantDTO.getBusinessImagePath()));
                }
                if (merchantDTO.getTinPath() != null && !merchantDTO.getTinPath().isEmpty()) {
                    merchantDTO.setTinPath(s3Utill.getImageUrl(merchantDTO.getTinPath()));
                }
                if (merchantDTO.getMenuPath() != null && !merchantDTO.getMenuPath().isEmpty()) {
                    merchantDTO.setMenuPath(s3Utill.getImageUrl(merchantDTO.getMenuPath()));
                }
                return merchantDTO;
            }).collect(Collectors.toList());
            PageDataDto<MerchantDTO> pageData = new PageDataDto(result, list);
            return new ResponseEntity<PageDataDto<MerchantDTO>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<MerchantDTO>(HttpStatus.NOT_FOUND);
        }
    }

    public ResponseEntity<?> allMerchantList(String merchantName, String username, Pageable page) {

        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        Pageable pageable = PageRequest.of(page.getPageNumber(), page.getPageSize(), Sort.by(Sort.Direction.DESC, "updatedDt"));

        Page<MerchantDetails> list = null;
        if (merchantName != null) {
            list = merchantRepository.findAll(merchantName, pageable);
        } else {
            list = merchantRepository.findAll(pageable);
        }
        if (list != null) {
            List<MerchantDTO> result = list.toList().stream().map(data -> {
                MerchantDTO merchantDTO = new MerchantDTO(data);
                if (merchantDTO.getCacDocumentPath() != null && !merchantDTO.getCacDocumentPath().isEmpty()) {
                    merchantDTO.setCacDocumentPath(s3Utill.getImageUrl(merchantDTO.getCacDocumentPath()));
                }
                if (merchantDTO.getReqCertificatePath() != null && !merchantDTO.getReqCertificatePath().isEmpty()) {
                    merchantDTO.setReqCertificatePath(s3Utill.getImageUrl(merchantDTO.getReqCertificatePath()));
                }
                if (merchantDTO.getBusinessImagePath() != null && !merchantDTO.getBusinessImagePath().isEmpty()) {
                    merchantDTO.setBusinessImagePath(s3Utill.getImageUrl(merchantDTO.getBusinessImagePath()));
                }
                if (merchantDTO.getTinPath() != null && !merchantDTO.getTinPath().isEmpty()) {
                    merchantDTO.setTinPath(s3Utill.getImageUrl(merchantDTO.getTinPath()));
                }
                if (merchantDTO.getMenuPath() != null && !merchantDTO.getMenuPath().isEmpty()) {
                    merchantDTO.setMenuPath(s3Utill.getImageUrl(merchantDTO.getMenuPath()));
                }
                return merchantDTO;
            }).collect(Collectors.toList());
            PageDataDto<MerchantDTO> pageData = new PageDataDto(result, list);
            return new ResponseEntity<PageDataDto<MerchantDTO>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<SupportTicketDTO>(HttpStatus.NOT_FOUND);
        }
    }

    public void updateProfileImage(BusinessRequest businessRequest, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantDetails> details = merchantRepository.findByUserId(businessRequest.getMerchantId());
        if (details.isPresent()) {
            MerchantDetails merchantDetails = details.get();
            merchantDetails.setBusinessImagePath(businessRequest.getBusinessImagePath());
            merchantRepository.save(merchantDetails);
            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", "MERCHANT  Profile Image Updated ", "MERCHANT_USER", user.getId(), UserThreadLocal.get().getDeviceId());
            notificationService.saveNotification(user.getId(), "Profile successfully updated", "Your business profile was updated successfully");
        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public void updateStatus(String merchantId, String status, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantDetails> details = merchantRepository.findByUserId(merchantId);
        if (details.isPresent()) {
            MerchantDetails merchantDetails = details.get();
            merchantDetails.setStatus(status);
            merchantRepository.save(merchantDetails);
            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", "Admin updated MERCHANT  Status ", "MERCHANT_USER", merchantDetails.getUserId(), UserThreadLocal.get().getDeviceId());
        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public void updateProfileImage(CustomerImageRequest request, String username) {
        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id : " + username));
        Optional<UserImage> details = userimageRepository.findByUserId(user.getId());
        if (details.isPresent()) {
            UserImage userImage = details.get();
            userImage.setImage(request.getImagePath());
            userimageRepository.save(userImage);
        } else {
            UserImage userImage = new UserImage();
            userImage.setUserId(user.getId());
            userImage.setImage(request.getImagePath());
            userimageRepository.save(userImage);
        }
        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", "Customer Profile Image Updated ", "CUSTOMER_USER", user.getId(), UserThreadLocal.get().getDeviceId());
        notificationService.saveNotification(user.getId(), "Profile successfully updated", "Your profile was updated successfully");
    }


    public ResponseEntity<?> merchantCustomerList(String username, String customerName, Pageable pageable) {

        User user = userRepository.findByUserName(username).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        Optional<MerchantDetails> merchantDetails = merchantRepository.findByUserId(user.getId());

        // 1. Lookup customers
        LookupOperation lookupCustomer = LookupOperation.newLookup().from("customerDetails").localField("customerId").foreignField("_id").as("customer");
        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindCustomer = Aggregation.unwind("customer");

        LookupOperation lookupUserImage = LookupOperation.newLookup().from("userimage").localField("customer.userId").foreignField("userId").as("image");

        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindImage = Aggregation.unwind("image", true);


        // 5. Match (optional filter by user or product)
        MatchOperation match = getMatch(customerName, null, null, null, merchantDetails.get().getId());


        // 6. Group by category
        GroupOperation group = Aggregation.group("customerId").first("image.image").as("userimage").first("customer._id").as("customerId").first("customer.name").as("customerName").first("customer.userId").as("userId").first("customer.phoneNumber").as("phoneNo").first("customer.email").as("email").max("createdDt").as("createdDt");

        // 7. Project final fields
        ProjectionOperation project = Aggregation.project().and("customerId").as("id").and("userId").as("userId").and("customerName").as("name").and("userimage").as("userImagePath").and("phoneNo").as("phoneNumber").and("email").as("email").and("createdDt").as("createdDt");


        // 8. Sort by createdDt
        SortOperation sort = Aggregation.sort(Sort.by(Sort.Direction.DESC, "createdDt"));

        int skip = pageable.getPageNumber() * pageable.getPageSize();

        int size = pageable.getPageSize();

        // 9. Pagination
        SkipOperation skipOp = Aggregation.skip((long) skip);

        LimitOperation limitOp = Aggregation.limit(size);

        // Final Aggregation Pipeline
        Aggregation aggregation = null;
        if (match != null) {

            aggregation = Aggregation.newAggregation(lookupCustomer, lookupUserImage, unwindCustomer, unwindImage, match,

                    group,

                    project, sort, skipOp, limitOp);
        } else {
            aggregation = Aggregation.newAggregation(lookupCustomer, lookupUserImage, unwindCustomer, unwindImage, group, project, sort, skipOp, limitOp);
        }

        // Execute
        AggregationResults<CustomerResponse> results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", CustomerResponse.class);

        List<CustomerResponse> list = results.getMappedResults();

        // Get total count (repeat aggregation up to group)
        Aggregation countAgg = null;
        if (match != null) {
            countAgg = Aggregation.newAggregation(lookupCustomer, lookupUserImage, match, group, unwindCustomer, unwindImage

            );
        } else {
            countAgg = Aggregation.newAggregation(lookupCustomer, lookupUserImage, unwindCustomer, unwindImage, group

            );
        }

        long total = mongoTemplate.aggregate(countAgg, "customer_wallet_ledger", Document.class).getMappedResults().size();


        int pages = getPages(pageable.getPageSize(), total);
        int currentPage = pageable.getPageNumber();

        if (!list.isEmpty()) {
            List<CustomerResponseDTO> customerResponses = list.stream().map(data -> {
                CustomerResponseDTO response = new CustomerResponseDTO(data);
                if (response.getUserImagePath() != null) {
                    response.setUserImagePath(s3Utill.getImageUrl(response.getUserImagePath()));
                }
                return response;
            }).collect(Collectors.toList());
            PageDataDto<CustomerResponseDTO> pageData = new PageDataDto(pages, list.size(), currentPage, customerResponses);
            return new ResponseEntity<PageDataDto<CustomerResponseDTO>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<PageDataDto<CustomerResponseDTO>>(HttpStatus.NOT_FOUND);
        }
    }

    public MerchantDetailResponse merchantByCustomer(String merchantId) {

        Optional<MerchantDetails> details = merchantRepository.findById(merchantId);

        if (details.isPresent()) {
            MerchantDetails merchantDetails = details.get();
            MerchantDetailResponse merchantDetailResponse = new MerchantDetailResponse();
            merchantDetailResponse.setMerchantId(merchantDetails.getUserId());
            merchantDetailResponse.setQrCode(merchantDetails.getQrCode());
            merchantDetailResponse.setDescription(merchantDetails.getDescription());
            merchantDetailResponse.setMerchantName(merchantDetails.getBusinessName());
            merchantDetailResponse.setMerchantId(merchantDetails.getId());
            merchantDetailResponse.setBusinessPhoneNo(merchantDetails.getBusinessPhoneNo());
            merchantDetailResponse.setBusinessImagePath(merchantDetails.getBusinessImagePath());
            merchantDetailResponse.setBusinessEmail(merchantDetails.getEmail());
            merchantDetailResponse.setDescription(merchantDetails.getDescription());
            merchantDetailResponse.setBusinessReqNo(merchantDetails.getBusinessReqNo());
            merchantDetailResponse.setRegisteredBusiness(merchantDetails.getRegisteredBusiness());
            merchantDetailResponse.setSpendMinimumAmount(merchantDetails.getSpendMinimumAmount());
            merchantDetailResponse.setCacDocumentPath(merchantDetails.getCacDocumentPath());
            merchantDetailResponse.setReqCertificatePath(merchantDetails.getReqCertificatePath());
            merchantDetailResponse.setNationalIdCardNo(merchantDetails.getNationalIdCardNo());
            merchantDetailResponse.setTinPath(merchantDetails.getTinPath());
            merchantDetailResponse.setTinNo(merchantDetails.getTin());
            merchantDetailResponse.setIdCardNo(merchantDetails.getIdCardNo());
            merchantDetailResponse.setSellOffline(merchantDetails.getSellOffline());
            merchantDetailResponse.setMenuPath(merchantDetails.getMenuPath());
            merchantDetailResponse.setVerifiedNin(merchantDetails.getVerifiedNin());
            merchantDetailResponse.setVerifiedCac(merchantDetails.getVerifiedCac());
            merchantDetailResponse.setVerifiedTin(merchantDetails.getVerifiedTin());

            Optional<Wallet> wallet = walletRepository.findByUserId(merchantDetails.getId());
            if (wallet.isPresent()) {
                merchantDetailResponse.setWallet(wallet.get());
            }

            Optional<User> user = userRepository.findById(merchantDetails.getUserId());
            if (user.isPresent()) {
                merchantDetailResponse.setUserInformation(getUserProfile(user.get().getUserName()));
            }

            if (merchantDetails.getCacDocumentPath() != null && !merchantDetails.getCacDocumentPath().isEmpty()) {
                //System.out.println("cac==#"+merchantDetails.getCacDocumentPath()+"#===");
                merchantDetailResponse.setCacDocumentPath(s3Utill.getImageUrl(merchantDetails.getCacDocumentPath()));
            }
            if (merchantDetails.getReqCertificatePath() != null && !merchantDetails.getReqCertificatePath().isEmpty()) {
                //System.out.println("req==#"+merchantDetails.getReqCertificatePath()+"#===");
                merchantDetailResponse.setReqCertificatePath(s3Utill.getImageUrl(merchantDetails.getReqCertificatePath()));
            }
            if (merchantDetails.getBusinessImagePath() != null && !merchantDetails.getBusinessImagePath().isEmpty()) {
                //System.out.println("busimage==#"+merchantDetails.getBusinessImagePath()+"#===");
                merchantDetailResponse.setBusinessImagePath(s3Utill.getImageUrl(merchantDetails.getBusinessImagePath()));
            }
            if (merchantDetails.getTinPath() != null && !merchantDetails.getTinPath().isEmpty()) {
                //System.out.println("tin==#"+merchantDetails.getTinPath()+"#===");
                merchantDetailResponse.setTinPath(s3Utill.getImageUrl(merchantDetails.getTinPath()));
            }
            if (merchantDetails.getMenuPath() != null && !merchantDetails.getMenuPath().isEmpty()) {
                //System.out.println("menu==#"+merchantDetails.getMenuPath()+"#===");
                merchantDetailResponse.setMenuPath(s3Utill.getImageUrl(merchantDetails.getMenuPath()));
            }
            List<MerchantLocation> locations = merchantLocationRepository.findByMerchantId(merchantDetails.getUserId());
            merchantDetailResponse.setLocations(locations);
            List<BankInformation> bankList = bankInformationRepository.findByMerchantId(merchantDetails.getUserId());
            merchantDetailResponse.setBankInformation(bankList);
            List<Deals> dealsList = dealRepository.findByUserId(merchantDetails.getUserId());
            if (!dealsList.isEmpty()) {
                List<DealsDTO> deals = dealsList.stream().map(data -> {
                    DealsDTO dealsDTO = new DealsDTO(data);
                    List<DealImage> dealImageList = dealImageRepository.findByDealId(dealsDTO.getId());
                    List<DealImageDTO> dealImageDTOS = dealImageList.stream().map(dealImage -> {
                        DealImageDTO dto = new DealImageDTO(dealImage);
                        dto.setImagePath(s3Utill.getImageUrl(dto.getImagePath()));
                        return dto;
                    }).collect(Collectors.toList());

                    dealsDTO.setImagePath(dealImageDTOS);
                    return dealsDTO;
                }).collect(Collectors.toList());
                merchantDetailResponse.setDeals(deals);
            }
            return merchantDetailResponse;

        } else {
            throw new ResourceNotFoundException("Details not found");
        }

    }


    private int getPages(int size, long total) {

        float d = ((float) total / (float) size);
        int pages = (int) Math.ceil(d);
        return pages;

    }


    private MatchOperation getMatch(String customerName, String merchantName, String startDate, String endDate, String merchantId) {
        MatchOperation match = null;
        Date fromDate = null;
        Date toDate = null;
       /* if (startDate != null) {
            fromDate = dateUtill.getStringTODateWkWithStartTime(startDate);
        }

        if (endDate != null) {
            toDate = dateUtill.getStringTODateWkWithStartTime(endDate);
        }*/

        if (startDate != null) {
            LocalDate localDateFrom = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime startOfDayUTC = localDateFrom.atStartOfDay(ZoneOffset.UTC);
            fromDate = Date.from(startOfDayUTC.toInstant());
        }
        if (endDate != null) {
            LocalDate localDateEnd = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime endOfDayUTC = localDateEnd.plusDays(1).atStartOfDay(ZoneOffset.UTC);
            toDate = Date.from(endOfDayUTC.toInstant());
        }

        Criteria criteria = new Criteria();

        List<Criteria> andCriteria = new ArrayList<>();

        if (merchantName != null && !merchantName.isEmpty()) {
            andCriteria.add(Criteria.where("merchant.businessName").regex(merchantName, "i"));
        }

        if (customerName != null && !customerName.isEmpty()) {
            andCriteria.add(Criteria.where("customer.name").regex(customerName, "i"));
        }

        if (merchantId != null) {
            andCriteria.add(Criteria.where("merchantId").is(merchantId));
        }
        if (fromDate != null) {
            andCriteria.add(Criteria.where("createdDt").gte(fromDate));
        }

        if (toDate != null) {
            andCriteria.add(Criteria.where("createdDt").lte(toDate));
        }

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));
            match = new MatchOperation(criteria);
        }


        return match;
    }


    public MerchantDetailResponse getCustomerMerchantDetails(String merchantId) {

        Optional<MerchantDetails> details = merchantRepository.findByUserId(merchantId);

        if (details.isPresent()) {


            MerchantDetails merchantDetails = details.get();
            MerchantDetailResponse merchantDetailResponse = new MerchantDetailResponse();
            merchantDetailResponse.setMerchantId(merchantDetails.getUserId());
            merchantDetailResponse.setQrCode(merchantDetails.getQrCode());
            merchantDetailResponse.setDescription(merchantDetails.getDescription());
            merchantDetailResponse.setMerchantName(merchantDetails.getBusinessName());
            merchantDetailResponse.setMerchantId(merchantDetails.getId());
            merchantDetailResponse.setBusinessPhoneNo(merchantDetails.getBusinessPhoneNo());
            merchantDetailResponse.setBusinessPhoneNo(merchantDetails.getBusinessPhoneNo());

            merchantDetailResponse.setBusinessEmail(merchantDetails.getEmail());
            merchantDetailResponse.setDescription(merchantDetails.getDescription());
            merchantDetailResponse.setBusinessReqNo(merchantDetails.getBusinessReqNo());
            merchantDetailResponse.setRegisteredBusiness(merchantDetails.getRegisteredBusiness());
            merchantDetailResponse.setSpendMinimumAmount(merchantDetails.getSpendMinimumAmount());

            if (merchantDetails.getCacDocumentPath() != null && !merchantDetails.getCacDocumentPath().isEmpty()) {
                //System.out.println("cac==#"+merchantDetails.getCacDocumentPath()+"#===");
                merchantDetailResponse.setCacDocumentPath(s3Utill.getImageUrl(merchantDetails.getCacDocumentPath()));
            }
            if (merchantDetails.getReqCertificatePath() != null && !merchantDetails.getReqCertificatePath().isEmpty()) {
                //System.out.println("req==#"+merchantDetails.getReqCertificatePath()+"#===");
                merchantDetailResponse.setReqCertificatePath(s3Utill.getImageUrl(merchantDetails.getReqCertificatePath()));
            }
            if (merchantDetails.getBusinessImagePath() != null && !merchantDetails.getBusinessImagePath().isEmpty()) {
                //System.out.println("busimage==#"+merchantDetails.getBusinessImagePath()+"#===");
                merchantDetailResponse.setBusinessImagePath(s3Utill.getImageUrl(merchantDetails.getBusinessImagePath()));
            }
            if (merchantDetails.getTinPath() != null && !merchantDetails.getTinPath().isEmpty()) {
                //System.out.println("tin==#"+merchantDetails.getTinPath()+"#===");
                merchantDetailResponse.setTinPath(s3Utill.getImageUrl(merchantDetails.getTinPath()));
            }
            if (merchantDetails.getMenuPath() != null && !merchantDetails.getMenuPath().isEmpty()) {
                //System.out.println("menu==#"+merchantDetails.getMenuPath()+"#===");
                merchantDetailResponse.setMenuPath(s3Utill.getImageUrl(merchantDetails.getMenuPath()));
            }


            merchantDetailResponse.setNationalIdCardNo(merchantDetails.getNationalIdCardNo());
            merchantDetailResponse.setTinNo(merchantDetails.getTin());
            merchantDetailResponse.setIdCardNo(merchantDetails.getIdCardNo());
            merchantDetailResponse.setSellOffline(merchantDetails.getSellOffline());

            merchantDetailResponse.setVerifiedNin(merchantDetails.getVerifiedNin());
            merchantDetailResponse.setVerifiedCac(merchantDetails.getVerifiedCac());
            merchantDetailResponse.setVerifiedTin(merchantDetails.getVerifiedTin());

            Optional<Wallet> wallet = walletRepository.findByUserId(merchantDetails.getId());
            if (wallet.isPresent()) {
                merchantDetailResponse.setWallet(wallet.get());
            }

            Optional<User> user = userRepository.findById(merchantDetails.getUserId());
            if (user.isPresent()) {
                merchantDetailResponse.setUserInformation(getUserProfile(user.get().getUserName()));
            }

            List<MerchantLocation> locations = merchantLocationRepository.findByMerchantId(merchantDetails.getUserId());
            merchantDetailResponse.setLocations(locations);
            List<BankInformation> bankList = bankInformationRepository.findByMerchantId(merchantDetails.getUserId());
            merchantDetailResponse.setBankInformation(bankList);


            List<Review> reviews = reviewRepository.findByMerchantId(merchantDetails.getUserId());
            //merchantDetailResponse.setReviews(reviews);
            if (reviews != null && !reviews.isEmpty()) {
                double averageRating = reviews.isEmpty() ? 0.0 : reviews.stream().mapToDouble(Review::getRating).average().orElse(0.0);
                long numberOfReviews = reviews.size();
                merchantDetailResponse.setAverageRating(averageRating);
                merchantDetailResponse.setNumberOfReviews(numberOfReviews);
            }

            return merchantDetailResponse;

        } else {
            throw new ResourceNotFoundException("Details not found");
        }

    }


    public ResponseEntity<?> customerDetailsWithUniqueId(String id) {

        Optional<CustomerDetails> details = customerDetailsRepository.findById(id);
        if (details.isPresent()) {
            CustomerDetails customerDetails = details.get();
            if (customerDetails.getKudaAccountNumber() == null) {
                paymentGatewayService.createVirtualAccount(customerDetails);
            }
            CustomerResponse response = new CustomerResponse(customerDetails);
            Optional<Wallet> wallet = walletRepository.findByUserId(response.getId());
            if (wallet.isPresent()) {
                response.setWallet(wallet.get());
            }
            Optional<UserImage> userImage = userimageRepository.findByUserId(response.getUserId());
            if (userImage.isPresent()) {
                response.setUserImagePath(s3Utill.getImageUrl(userImage.get().getImage()));
            }
            List<CustomerLocation> customerLocations = customerLocationRepository.findByCustomerId(response.getUserId());
            if (!customerLocations.isEmpty()) {
                response.setLocations(customerLocations);
            }
            return new ResponseEntity<CustomerResponse>(response, HttpStatus.OK);
        } else {
            return new ResponseEntity<CustomerResponse>(HttpStatus.NOT_FOUND);
        }
    }

    public void updateAuditTrail(User user, String datatype, String newText) {
        String action = null;
        String changeLog = null;
        String type = null;
        /*if (datatype.equalsIgnoreCase("email")) {

            if (user.getUserType().equalsIgnoreCase("MERCHANT")) {
                action = "UPDATE";
                changeLog = " Merchant username updated  from  username :" + user.getEmail() + " to username : " + newText;
                type = "MERCHANT_USER";
            } else if (user.getUserType().equalsIgnoreCase("CUSTOMER")) {
                action = "UPDATE";
                changeLog = "Customer username updated  from  username :" + user.getEmail() + " to username : " + newText;
                type = "CUSTOMER_USER";
            } else if (user.getUserType().equalsIgnoreCase("NUMONI")) {
                action = "UPDATE";
                changeLog = "NumoniEmployee username updated  from  username :" + user.getEmail() + " to username : " + newText;
                type = "NUMONI_USER";
            }

        } else*/
        if (datatype.equalsIgnoreCase("phone")) {

            if (user.getUserType().equalsIgnoreCase("MERCHANT")) {
                action = "UPDATE";
                changeLog = "MERCHANT User PhoneNumber Updated From PhoneNumber :" + user.getPhoneNumber() + " to PhoneNumber : " + newText;
                type = "MERCHANT_USER";
            } else if (user.getUserType().equalsIgnoreCase("CUSTOMER")) {
                action = "UPDATE";
                changeLog = "Customer User PhoneNumber Updated From  PhoneNumber :" + user.getPhoneNumber() + " to PhoneNumber : " + newText;
                type = "CUSTOMER_USER";
            } else if (user.getUserType().equalsIgnoreCase("NUMONI")) {
                action = "UPDATE";
                changeLog = "Numoni User PhoneNumber Updated From  PhoneNumber :" + user.getPhoneNumber() + " to PhoneNumber : " + newText;
                type = "NUMONI_USER";
            }

        } else if (datatype.equalsIgnoreCase("userdelete")) {

            if (user.getUserType().equalsIgnoreCase("MERCHANT")) {
                action = "DELETE";
                changeLog = "MERCHANT User Deleted at username :" + user.getEmail();
                type = "MERCHANT_USER";
            } else if (user.getUserType().equalsIgnoreCase("CUSTOMER")) {
                action = "DELETE";
                changeLog = "Customer User Deleted at username :" + user.getEmail();
                type = "CUSTOMER_USER";
            } else if (user.getUserType().equalsIgnoreCase("NUMONI")) {
                action = "DELETE";
                changeLog = "Numoni User Deleted at username :" + user.getEmail();
                type = "NUMONI_USER";
            }

        } else if (datatype.equalsIgnoreCase("password")) {

            if (user.getUserType().equalsIgnoreCase("MERCHANT")) {
                action = "UPDATE";
                changeLog = "MERCHANT Password reset";
                type = "MERCHANT_USER";
            } else if (user.getUserType().equalsIgnoreCase("CUSTOMER")) {
                action = "UPDATE";
                changeLog = "Customer Password reset";
                type = "CUSTOMER_USER";
            } else if (user.getUserType().equalsIgnoreCase("NUMONI")) {
                action = "UPDATE";
                changeLog = "Numoni user Password reset";
                type = "NUMONI_USER";
            }

        }
        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), action, changeLog, type, user.getId(), UserThreadLocal.get().getDeviceId());

    }


    public ResponseEntity<?> allAuthUserList(String userType, String name, String email) {
        Query query = new Query();
        query.addCriteria(getMatch(userType, name, email));
        List<User> list = mongoTemplate.find(query, User.class);
        List<AuthUserDto> authUserDtos = list.stream().map(AuthUserDto::new).toList();
        return new ResponseEntity<List<AuthUserDto>>(authUserDtos, HttpStatus.OK);
    }


    private Criteria getMatch(String userType, String name, String email) {


        Criteria criteria = new Criteria();

        List<Criteria> andCriteria = new ArrayList<>();

        if (userType != null && !userType.isEmpty()) {
            andCriteria.add(Criteria.where("userType").is(userType));
        }

        if (name != null && !name.isEmpty()) {
            andCriteria.add(Criteria.where("name").regex(name, "i"));
        }

        if (email != null && !email.isEmpty()) {
            andCriteria.add(Criteria.where("email").regex(email, "i"));
        }

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));
        }

        return criteria;
    }




}
