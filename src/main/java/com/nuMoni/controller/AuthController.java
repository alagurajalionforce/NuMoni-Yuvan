package com.nuMoni.controller;


import java.io.IOException;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;


import com.nuMoni.dto.NumoniUserDTO;
import com.nuMoni.dto.SupportTicketDTO;
import com.nuMoni.exception.TokenRefreshException;
import com.nuMoni.model.*;
import com.nuMoni.payload.request.*;
import com.nuMoni.payload.response.*;
import com.nuMoni.dao.*;
import com.nuMoni.services.*;
import com.nuMoni.utils.DateUtill;
import com.nuMoni.utils.UserThreadLocal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.nuMoni.config.Constants;
import com.nuMoni.security.jwt.JwtUtils;
import com.nuMoni.security.services.UserDetailsImpl;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
@Tag(name = "AuthController", description = "authentication Operation")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    RefreshTokenRepository refreshTokenRepository;

    @Autowired
    MerchantDetailsRepository merchantRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    SmsService smsService;

    @Autowired
    OtpGenerator otpGenerator;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    AuditService auditService;

    @Autowired
    UserService userService;

    @Autowired
    FileStorageService fileStorageService;

    @Autowired
    MerchantLocationRepository merchantLocationRepository;

    @Autowired
    CustomerLocationRepository customerLocationRepository;

    @Autowired
    CustomerDetailsRepository customerDetailsRepository;

    @Autowired
    BankInformationRepository bankInformationRepository;

    @Autowired
    NotificationService notificationService;

    @Autowired
    PaymentGatewayService paymentGatewayService;

    DateUtill dateUtill;

    @Autowired
    RefreshTokenService refreshTokenService;

    @Autowired
    SupportTicketService supportTicketService;


    public AuthController(DateUtill dateUtill) {
        this.dateUtill = dateUtill;
    }

    @PostMapping("/merchantsignin")
    @Operation(summary = "merchant Login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        String userName = loginRequest.getUsername() + "_MERCHANT";
        UserThreadLocal.get().setDeviceId(loginRequest.getDeviceId());


        Optional<User> userAuthCheck = userRepository.findByUserNameAndUserType(userName,"MERCHANT");
        if(!userAuthCheck.isPresent()){
            userAuthCheck = userRepository.findByPhoneNumberAndUserType(loginRequest.getUsername(),"MERCHANT");
            if(userAuthCheck.isPresent()){
                userName  = userAuthCheck.get().getUserName();
            }
        }


        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userName, loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication, "MERCHANT");

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .toList();

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());

        userService.addDeviceIdForLoggedUser(userDetails.getId(), loginRequest.getDeviceId());
        auditService.saveAudit(userDetails.getId(), userDetails.getUsername(), userDetails.getUserType(), loginRequest.getUsername(), "LOGIN", "Merchant User Login at username : " + loginRequest.getUsername(), "MERCHANT", null, UserThreadLocal.get().getDeviceId());

        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername().replace("_MERCHANT", ""),
                userDetails.getUserType(),
                roles, refreshToken.getRefreshToken()));
    }


    @PostMapping("/refreshToken")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {

        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken).map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUserId).map(user -> {
                    Optional<User> userOptional = userRepository.findById(user);
                    String token = jwtUtils.generateJwtToken(userOptional.get().getUserName(), userOptional.get().getId(), userOptional.get().getUserType());
                    return ResponseEntity.ok(new TokenRefreshResponse(token, requestRefreshToken));
                }).orElseThrow(() -> new TokenRefreshException(requestRefreshToken, "Refresh token was expired. Please make a new signin request!"));
    }

    /*@PostMapping("/refreshToken")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshToken) {

        if (Objects.nonNull(refreshToken.getRefreshToken())) {

            Optional<RefreshToken> refreshTokenValidate = refreshTokenRepository.findByRefreshToken(refreshToken.getRefreshToken());

            if (refreshTokenValidate.isPresent()) {

                if (refreshTokenService.verifyExpiration(refreshTokenValidate.get())) {

                    Optional<User> userData = userRepository.findByUserName(refreshTokenValidate.get().getUserName());


                    if (userData.isPresent() && userData.get().getStatus().equals(Constants.ACTIVE_STATUS)) {

                        String jwt = jwtUtils.generateJwtToken(refreshTokenValidate.get().getUserName(), userData.get().getId(), userData.get().getUserType());
                        List<String> roles = userData.get().getRoles().stream()
                                .map(v -> v.getName().name()).toList();

                        Instant instant = Instant.ofEpochMilli(refreshTokenValidate.get().getExpiryTime());
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                                .withZone(ZoneId.systemDefault());
                        String refreshTokenExpiry = formatter.format(instant);

                        return ResponseEntity.ok(new JwtResponse(jwt,
                                userData.get().getId(),
                                userData.get().getUserName(),
                                userData.get().getUserType(),
                                roles, refreshTokenValidate.get().getRefreshToken(),
                                refreshTokenExpiry
                        ));
                    } else {
                        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

                    }
                }

            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }
*/
    @PostMapping("/generateOtp")
    public ResponseEntity<String> generateOtp(@RequestBody GeneratOtpRequest key) {

        if (Objects.nonNull(key.getUserName())) {
            Long value = otpGenerator.generateOtp();
            System.out.println("Username = " + key.getUserName());
            System.out.println("UserType = " + key.getUserType());
            String userName = key.getUserName() + "_" + key.getUserType();
            smsService.sendExternalRequest(key.getPhoneNumber(), value, userName);
            return ResponseEntity.ok("Otp Generated Successfully Otp : " + value);
        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/generateOtpforuser")
    public ResponseEntity<String> generateOtpforuser(@RequestBody GeneratOtpRequest key) {

        if (Objects.nonNull(key.getUserName())) {
            System.out.println("Username = " + key.getUserName());
            System.out.println("UserType = " + key.getUserType());
            String userName = key.getUserName() + "_" + key.getUserType();
            Optional<User> userData = userRepository.findByUserName(userName);

            if (!userData.isPresent()) {
                if (Objects.nonNull(key.getPhoneNumber())) {
                    userData = userRepository.findByPhoneNumberAndUserType(key.getPhoneNumber(), key.getUserType());
                }
            }
            Long value = otpGenerator.generateOtp();
            smsService.sendExternalRequest(userData.get().getPhoneNumber(), value, userName);
            return ResponseEntity.ok("Otp Generated Successfully Otp : " + value);
        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }


    @PostMapping("/validateOtp")
    public ResponseEntity<?> validateOtp(@Valid @RequestBody OtpRequest key) {

        System.out.println("Username = " + key.getUserName());
        System.out.println("UserType = " + key.getUserType());

        String userName = key.getUserName() + "_" + key.getUserType();

        if (smsService.validateOtp(key.getOtp(), userName)) {
            return ResponseEntity.ok(new Status(Constants.OTP_VALIDATION_SUCCESS));
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

/*

    @PostMapping("/validateOtpforToken")
    public ResponseEntity<?> validateOtpforToken(@Valid @RequestBody OtpRequest otpRequest) {

        if (smsService.validateOtp(otpRequest.getOtp(), otpRequest.getUserName())) {

            Optional<User> userData = userRepository.findByUserName(otpRequest.getUserName());
            if (!userData.isPresent()) {
                userData = userRepository.findByPhoneNumber(otpRequest.getUserName());
            }

            if (userData.isPresent() && userData.get().getStatus().equals(Constants.ACTIVE_STATUS)) {

                String jwt = jwtUtils.generateJwtToken(otpRequest.getUserName(), userData.get().getId(), userData.get().getUserType());

                List<String> roles = userData.get().getRoles().stream()
                        .map(v -> v.getName()).toList();

                RefreshToken refreshToken = refreshTokenService.createRefreshToken(userData.get().getId());

                return ResponseEntity.ok(new JwtResponse(jwt,
                        userData.get().getId(),
                        userData.get().getUserName(),
                        userData.get().getUserType(),
                        roles, refreshToken.getRefreshToken()
                ));
            } else {
                return new ResponseEntity<>(new Status("Validation Error"), HttpStatus.UNAUTHORIZED);

            }

        } else {
            return new ResponseEntity<>(new Status("Validation Error"), HttpStatus.UNAUTHORIZED);
        }

    }
*/


    @PostMapping("/merchantsignup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {

        /*String jsonPayload = null;
        com.fasterxml.jackson.databind.ObjectMapper mapper = new ObjectMapper();
        try {
            log.info("  ####### ");
            jsonPayload = mapper.writeValueAsString(signUpRequest);
            log.info("request ===  " + jsonPayload);
            log.info("  ####### ");
        } catch (Exception e) {
            e.printStackTrace();
        }*/

        String userName = signUpRequest.getUsername() + "_MERCHANT";
        if (userRepository.existsByUserName(userName)) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.EMAIL_DUPLICATE));
        }

        if (userRepository.existsByPhoneNumberAndUserType(signUpRequest.getPhoneNumber(), "MERCHANT")) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.PHONE_DUPLICATE));
        }

        User user = new User();
        Set<Role> roles = new HashSet<>();
        user.setName(signUpRequest.getName());
        user.setEmail(signUpRequest.getUsername());
        user.setUserType("MERCHANT");
        user.setPhoneNumber(signUpRequest.getPhoneNumber());
        user.setUserName(userName);
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        user.setStatus(Constants.ACTIVE_STATUS);
        Set<String> strRoles = signUpRequest.getRoles();


        if (strRoles == null) {
            Role userRole = roleRepository.findByName(ERole.ROLE_MERCHANT)
                    .orElseThrow(() -> new RuntimeException(Constants.ROLE_NOT_FOUND));
            roles.add(userRole);
        } else {
            strRoles.forEach(role -> {
                switch (role) {
                    case "merchant":
                        Optional<Role> merchantRole = roleRepository.findByName(ERole.ROLE_MERCHANT);
                        roles.add(merchantRole.get());
                        break;

                    case "customer":
                        Optional<Role> modRole = roleRepository.findByName(ERole.ROLE_CUSTOMER);
                        roles.add(modRole.get());
                        break;

                    case "admin":
                        Optional<Role> adminRole = roleRepository.findByName(ERole.ROLE_ADMIN);
                        roles.add(adminRole.get());
                        break;

                    case "support":
                        Optional<Role> supportRole = roleRepository.findByName(ERole.ROLE_SUPPORT);
                        roles.add(supportRole.get());
                        break;

                    default:
                        Optional<Role> userRole = roleRepository.findByName(ERole.ROLE_MERCHANT);
                        roles.add(userRole.get());
                }
            });
        }

        user.setRoles(roles);
        User userdata = userRepository.save(user);

        MerchantDetails merchantDetails = new MerchantDetails();
        merchantDetails.setUserId(userdata.getId());
        merchantDetails.setEmail(signUpRequest.getBusinessEmail());
        merchantDetails.setBusinessPhoneNo(signUpRequest.getBusinessPhoneNo());
        merchantDetails.setBusinessImagePath(signUpRequest.getBusinessImagePath());
        merchantDetails.setBusinessName(signUpRequest.getBusinessName());
        merchantDetails.setCategory(signUpRequest.getCategory());
        merchantDetails.setId(String.valueOf(generateUniqueNumber()));
        merchantDetails.setRegisteredBusiness(signUpRequest.getRegisteredBusiness());
        merchantDetails.setTermAndCondition(signUpRequest.getTermAndCondition());
        merchantDetails.setBusinessName(signUpRequest.getBusinessName());

        merchantDetails.setWebsite(signUpRequest.getWebsite());
        merchantDetails.setWhatsapp(signUpRequest.getWhatsapp());
        merchantDetails.setFacebook(signUpRequest.getFacebook());
        merchantDetails.setInstagram(signUpRequest.getInstagram());
        merchantDetails.setTwitter(signUpRequest.getTwitter());
        merchantDetails.setTiktok(signUpRequest.getTiktok());
        merchantDetails.setLinkedin(signUpRequest.getLinkedin());
        merchantDetails.setSnapchat(signUpRequest.getSnapchat());
        merchantDetails.setTin(signUpRequest.getTin());
        merchantDetails.setTinPath(signUpRequest.getTinPath());

        merchantDetails.setMenuPath(signUpRequest.getMenuPath());
        merchantDetails.setIdCardNo(signUpRequest.getIdCardNo());
        merchantDetails.setNationalIdCardNo(signUpRequest.getNationalIdCardNo());
        merchantDetails.setBusinessReqNo(signUpRequest.getBusinessReqNo());
        merchantDetails.setDescription(signUpRequest.getDescription());
        merchantDetails.setSpendMinimumAmount(signUpRequest.getSpendMinimumAmount());
        merchantDetails.setCacDocumentPath(signUpRequest.getCacDocumentPath());
        merchantDetails.setReqCertificatePath(signUpRequest.getReqCertificatePath());
        merchantDetails.setSellOffline(signUpRequest.getSellOffline());
        merchantDetails.setVerifiedNin(signUpRequest.getVerifiedNin());
        merchantDetails.setVerifiedCac(signUpRequest.getVerifiedCac());
        merchantDetails.setVerifiedTin(signUpRequest.getVerifiedTin());
        merchantDetails.setStatus("Pending");
        merchantDetails.setNotification(true);
        merchantDetails.setCreatedDt(dateUtill.getNGDate());
        merchantDetails.setUpdatedDt(dateUtill.getNGDate());
        merchantRepository.save(merchantDetails);

        BankInformation bankInformation = new BankInformation();
        bankInformation.setMerchantId(user.getId());
        bankInformation.setBankname(signUpRequest.getBankname());
        bankInformation.setBankTransferCode(signUpRequest.getBankTransferCode());
        bankInformation.setAccountNo(signUpRequest.getAccountNo());
        bankInformation.setAccountHolderName(signUpRequest.getAccountHolderName());
        bankInformation.setBankcode(signUpRequest.getBankcode());
        bankInformation.setCreatedDt(dateUtill.getNGDate());
        BankInformation res = bankInformationRepository.save(bankInformation);
        userService.updateBankName(res);

        MerchantLocation merchantLocation = new MerchantLocation();
        merchantLocation.setMerchantId(user.getId());
        merchantLocation.setStoreNo(signUpRequest.getStoreNo());
        merchantLocation.setCity(signUpRequest.getCity());
        merchantLocation.setStreet(signUpRequest.getStreet());
        merchantLocation.setCountry(signUpRequest.getCountry());
        merchantLocation.setLatitude(signUpRequest.getLatitude());
        merchantLocation.setLongitude(signUpRequest.getLongitude());
        merchantLocationRepository.save(merchantLocation);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userdata.getUserName(), signUpRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication, "MERCHANT");

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles_list = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .toList();

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userdata.getId());

        userService.addDeviceIdForLoggedUser(userDetails.getId(), signUpRequest.getDeviceId());
        auditService.saveAudit(userDetails.getId(), userDetails.getUsername(), userDetails.getUserType(), signUpRequest.getUsername(), "LOGIN", "Merchant User Login at username : " + signUpRequest.getUsername(), "MERCHANT", null, UserThreadLocal.get().getDeviceId());

        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername().replace("_MERCHANT", ""),
                userDetails.getUserType(),
                roles_list, refreshToken.getRefreshToken()));
    }




    @GetMapping("/checkIfEmailExists")
    public ResponseEntity<?> checkIfEmailExists(@RequestParam("email") Optional<String> email, @RequestParam("userType") Optional<String> userType) {


        HashMap<String, String> responseMessage = new HashMap<String, String>();
        HttpStatus responseStatus;

        if (email.isEmpty()) {
            responseMessage.put("message", "Email is required");
            responseStatus = HttpStatus.BAD_REQUEST;
            return new ResponseEntity<>(responseMessage, responseStatus);
        }

        if (userType.isEmpty()) {
            responseMessage.put("message", "UserType is required");
            responseStatus = HttpStatus.BAD_REQUEST;
            return new ResponseEntity<>(responseMessage, responseStatus);
        }

        String userName = email.get() + "_" + userType.get();

        Optional<User> checkForUser = userRepository.findByUserNameAndUserType(userName, userType.get());

        if (checkForUser.isPresent()) {
            responseMessage.put("message", "Email already in use");
            responseStatus = HttpStatus.CONFLICT;

        } else {
            responseMessage.put("message", "Email not in use");
            responseStatus = HttpStatus.OK;
        }

        return new ResponseEntity<>(responseMessage, responseStatus);
    }


    @PostMapping("/customerSignup")
    public ResponseEntity<?> customerRegisterUser(@Valid @RequestBody CustomerSignupRequest signUpRequest) {


        String userName = signUpRequest.getUsername() + "_CUSTOMER";
        if (userRepository.existsByUserName(userName)) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.EMAIL_DUPLICATE));
        }

        if (userRepository.existsByPhoneNumberAndUserType(signUpRequest.getPhoneNumber(), "CUSTOMER")) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.PHONE_DUPLICATE));
        }
        // Create new user's account
        User user = new User();
        user.setName(signUpRequest.getName());
        user.setPhoneNumber(signUpRequest.getPhoneNumber());
        user.setUserName(userName);
        user.setEmail(signUpRequest.getUsername());
        user.setStatus(Constants.ACTIVE_STATUS);
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        Set<Role> roles = new HashSet<>();
        Role userRole = roleRepository.findByName(ERole.ROLE_CUSTOMER)
                .orElseThrow(() -> new RuntimeException(Constants.ROLE_NOT_FOUND));
        roles.add(userRole);
        user.setRoles(roles);
        user.setTemporary(false);
        user.setUserType("CUSTOMER");
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        User userdata = userRepository.save(user);
        CustomerDetails customer = new CustomerDetails();
        customer.setId(String.valueOf(generateUniqueNumber()));
        customer.setUserId(userdata.getId());
        customer.setPhoneNumber(signUpRequest.getPhoneNumber());
        customer.setEmail(userdata.getEmail());
        customer.setName(userdata.getName());
        customer.setTermAndCondition(signUpRequest.getTermAndCondition());
        customer.setCreatedDt(dateUtill.getNGDate());
        customer.setUpdatedDt(dateUtill.getNGDate());
        customer.setNotification(true);
        CustomerDetails customerDetails = customerDetailsRepository.save(customer);
        paymentGatewayService.createVirtualAccount(customerDetails);
        CustomerLocation location = new CustomerLocation();
        location.setCustomerId(userdata.getId());
        location.setHomeNumber(signUpRequest.getHomeNumber());
        location.setStreet(signUpRequest.getStreet());
        location.setCity(signUpRequest.getCity());
        location.setCountry(signUpRequest.getCountry());
        location.setLatitude(signUpRequest.getCountry());
        location.setLongitude(signUpRequest.getLongitude());
        customerLocationRepository.save(location);

        userService.addDeviceIdForLoggedUser(userdata.getId(), signUpRequest.getDeviceId());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userdata.getUserName(), signUpRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication, "CUSTOMER");

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles_list = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .toList();

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userdata.getId());

        auditService.saveAudit(userDetails.getId(), userDetails.getUsername(), userDetails.getUserType(), signUpRequest.getUsername(), "LOGIN", "Customer User Login at username : " + signUpRequest.getUsername(), "CUSTOMER", null, signUpRequest.getDeviceId());

        return new ResponseEntity<JwtResponse>(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername().replace("_CUSTOMER", ""),
                userDetails.getUserType(),
                roles_list, refreshToken.getRefreshToken()), HttpStatus.OK);

    }


    @PostMapping("/customerSignin")
    public ResponseEntity<?> customerSignIn(@Valid @RequestBody LoginRequest loginRequest) {

        String userName = loginRequest.getUsername() + "_" + "CUSTOMER";

        Optional<User> userAuthCheck = userRepository.findByUserNameAndUserType(userName,"CUSTOMER");
        if(!userAuthCheck.isPresent()){
            userAuthCheck = userRepository.findByPhoneNumberAndUserType(loginRequest.getUsername(),"CUSTOMER");
            if(userAuthCheck.isPresent()){
                userName  = userAuthCheck.get().getUserName();
            }
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userName, loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = jwtUtils.generateJwtToken(authentication, "CUSTOMER");

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .toList();

        if (!roles.contains("ROLE_CUSTOMER")) {
            return ResponseEntity.badRequest().body("Customer account do not exists");
        }

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());

        userService.addDeviceIdForLoggedUser(userDetails.getId(), loginRequest.getDeviceId());

        auditService.saveAudit(userDetails.getId(), userDetails.getUsername(), userDetails.getUserType(), loginRequest.getUsername(), "LOGIN", "Customer User Login username : " + loginRequest.getUsername(), "CUSTOMER", null, loginRequest.getDeviceId());


        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername().replace("_CUSTOMER", ""),
                userDetails.getUserType(),
                roles, refreshToken.getRefreshToken()));
    }


    public static String generateUniqueNumber() {

        // Get the current time
        LocalTime now = LocalTime.now();

        // Calculate the number of seconds since the start of the day
        int secondsSinceMidnight = now.toSecondOfDay();

        // Assuming there won't be more than 86400 seconds in a day, we have 5 digits here
        // We can then add one more digit by using a rolling counter if needed.

        // If you don't need more than one unique number per second, this would be sufficient
        // However, if you do, you might need a counter that increments and rolls over
        // every second to add as the 6th digit.

        // Ensure the result is a 6-digit number
        int uniqueNumber = secondsSinceMidnight % 1000000;

        String paddedNumber = String.format("%06d", uniqueNumber);


        return paddedNumber;
    }

    @GetMapping("/exists/{phoneNumber}")
    public ResponseEntity<ExistResponse> checkUserExistsByPhoneNumber(@PathVariable String phoneNumber, @RequestParam String userType) {

        boolean exists = userRepository.existsByPhoneNumberAndUserType(phoneNumber, userType);
        return ResponseEntity.ok(new ExistResponse(exists));
    }

    @GetMapping("/getMerchantDetail")
    public ResponseEntity<?> getMerchantDetail(@RequestParam(required = false) String merchantId) {
        return ResponseEntity.ok(userService.getMerchantDetails(merchantId));
    }


    public boolean isExpired(Date inputDate) {
        // Get the current date
        Calendar currentDate = Calendar.getInstance();
        currentDate.setTime(dateUtill.getNGDate());

        // Add 7 days to the current date to calculate the expiry date
        Calendar expiryDate = Calendar.getInstance();
        expiryDate.setTime(dateUtill.getNGDate());
        expiryDate.add(Calendar.DAY_OF_MONTH, 7);

        // Check if the input date is after the calculated expiry date
        return inputDate.after(expiryDate.getTime());
    }

    @PostMapping(value = "/file", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "userName", required = false) String userName,
                                        @RequestParam(value = "type", required = false) String type) throws IOException {

        if (file != null) {
            /*if (type != null && type.equalsIgnoreCase("profile")) {
                return fileStorageService.storeProfileImage(file, userName);
            } else {
                return fileStorageService.storeDocuments(file, userName);
            }*/
            String result = userService.uploadtoS3(file);
            return new ResponseEntity<String>(result, HttpStatus.OK);
        } else {
            return new ResponseEntity<String>("Not a valid file", HttpStatus.OK);
        }
    }


    @PostMapping("/generateOtpForForgetPwd")
    public ResponseEntity<String> generateOtpForForgetPwd(@RequestBody GeneratOtpRequest key) {

        if (Objects.nonNull(key.getUserName())) {
            String userName = key.getUserName() + "_" + key.getUserType();
            Optional<User> userData = userRepository.findByUserName(userName);
            if (!userData.isPresent()) {
                if (Objects.nonNull(key.getPhoneNumber())) {
                    userData = userRepository.findByPhoneNumberAndUserType(key.getPhoneNumber(), key.getUserType());
                }
            }
            Long value = otpGenerator.generateOtp();
            smsService.sendExternalRequest(userData.get().getPhoneNumber(), value, key.getUserName());
            return ResponseEntity.ok("Otp Generated Successfully Otp : " + value);
        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/updateForgetPassword")
    public ResponseEntity<?> updateForgetPassword(@RequestBody ForgetPasswordRequest key) {

        if (Objects.nonNull(key.getUserName())) {

            String userName = key.getUserName() + "_" + key.getUserType();

            Optional<User> userData = userRepository.findByUserName(userName);

            if (userData.isPresent()) {
                User user = userData.get();
                user.setPassword(encoder.encode(key.password));
                user.setUpdatedDt(dateUtill.getNGDate());
                userRepository.save(user);
                return new ResponseEntity<>(new Status("200", "SuccessFully updated!!"), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(new Status("204", "User not Found!!!"), HttpStatus.OK);
            }
        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }


    @PostMapping("/signin")
    public ResponseEntity<?> authenticateAdmin(@Valid @RequestBody LoginRequest loginRequest) {

        String userName = loginRequest.getUsername();

        Optional<User> userAuthCheck = userRepository.findByUserNameAndUserType(userName,"NUMONI");
        if(!userAuthCheck.isPresent()){
            userAuthCheck = userRepository.findByPhoneNumberAndUserType(loginRequest.getUsername(),"NUMONI");
            if(userAuthCheck.isPresent()){
                userName  = userAuthCheck.get().getUserName();
            }
        }


        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userName, loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication, "NUMONI");

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        System.out.println("RoleName == " + userDetails.getAuthorities());
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .toList();

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());

        userService.addDeviceIdForLoggedUser(userDetails.getId(), loginRequest.getDeviceId());
        auditService.saveAudit(userDetails.getId(), userDetails.getUsername(), userDetails.getUserType(), loginRequest.getUsername(), "LOGIN", "Numoni User Login at username : " + loginRequest.getUsername(), "NUMONI_USER", null, loginRequest.getDeviceId());
        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getUserType(),
                roles, refreshToken.getRefreshToken()));
    }

/*
    @PostMapping(value = "/uploadfiles3", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> uploadfiles3(@RequestParam("file") MultipartFile file) throws IOException {

        if (file != null) {
            return new ResponseEntity<String>(userService.uploadtoS3(file), HttpStatus.OK);
        } else {
            return new ResponseEntity<String>("Not a valid file", HttpStatus.OK);
        }
    }*/

    /* @PostMapping("/createLoginNumoniUser")
     public ResponseEntity<?> createLoginNumoniUser(@Valid @RequestBody NumoniUserDTO signUpRequest) {


         String userName = signUpRequest.getEmail();
         if (userRepository.existsByUserName(userName)) {
             return ResponseEntity
                     .badRequest()
                     .body(new MessageResponse(Constants.EMAIL_DUPLICATE));
         }
         if (userRepository.existsByPhoneNumberAndUserType(signUpRequest.getPhone(), "NUMONI")) {
             return ResponseEntity
                     .badRequest()
                     .body(new MessageResponse(Constants.PHONE_DUPLICATE));
         }

         // Create new user's account
         User user = new User();
         user.setName(signUpRequest.getName());
         user.setUserName(userName);
         user.setEmail(signUpRequest.getEmail());
         user.setStatus(Constants.ACTIVE_STATUS);
         user.setPassword(encoder.encode("changeme"));
         Set<Role> roles = new HashSet<>();
         Role userRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                 .orElseThrow(() -> new RuntimeException(Constants.ROLE_NOT_FOUND));
         roles.add(userRole);
         user.setRoles(roles);
         user.setUserType("NUMONI");
         User userdata = userRepository.save(user);
         return new ResponseEntity<Status>(new Status("200", "successfully created!!!"), HttpStatus.OK);
     }

 */
    public void updateAuditTrail(User user) {
        String action = null;
        String type = null;
        if (user.getUserType().equalsIgnoreCase("MERCHANT")) {
            action = "User LogOut";
            type = "MERCHANT_USER";
        } else if (user.getUserType().equalsIgnoreCase("CUSTOMER")) {
            action = "User LogOut";
            type = "CUSTOMER_USER";
        } else if (user.getUserType().equalsIgnoreCase("NUMONI")) {
            action = "User LogOut";
            type = "NUMONI_USER";
        }
    }


}
