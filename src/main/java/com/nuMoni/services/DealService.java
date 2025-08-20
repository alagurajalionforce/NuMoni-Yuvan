package com.nuMoni.services;

import com.nuMoni.dao.*;
import com.nuMoni.dto.*;
import com.nuMoni.exception.ResourceNotFoundException;
import com.nuMoni.model.*;
import com.nuMoni.payload.request.DealRequest;
import com.nuMoni.payload.response.CustomerDealsResponse;
import com.nuMoni.utils.DateUtill;
import com.nuMoni.utils.S3Utill;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DealService {

    @Autowired
    DealRepository dealRepository;

    @Autowired
    DealImageRepository dealImageRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    DateUtill dateUtill;

    @Autowired
    MerchantDetailsRepository merchantDetailsRepository;

    @Autowired
    NotificationService notificationService;


    @Autowired
    S3Utill s3Utill;

    @Value("${aws.s3.bucketName}")
    private String bucketName;

    @Value("${aws.s3.baseUrl}")
    private String baseUrl;

    private final S3Presigner presigner;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private AuditService auditService;


    @Autowired
    CustomerFavouriteRepository customerFavouriteRepository;

    @Autowired
    MerchantLocationRepository merchantLocationRepository;


    public DealService(@Value("${aws.s3.region}") String region) {

        this.presigner = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }

    public void deal(DealRequest request, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        Deals deals = new Deals();
        deals.setName(request.getName());
        deals.setDealType(request.getDealType());
        deals.setDescription(request.getDescription());
        deals.setCategory(request.getCategory());
        deals.setDiscount(request.getDiscount());
        deals.setInitialPrice(request.getInitialPrice());
        deals.setUserId(user.getId());
        deals.setNewPrice(request.getNewPrice());
        deals.setStartDate(dateUtill.getStringTODateWk(request.getStartDate()));
        deals.setEndDate(dateUtill.getStringTODateWk(request.getEndDate()));
        deals.setCreatedDt(dateUtill.getNGDate());
        deals.setUpdatedDt(dateUtill.getNGDate());
        Deals res = dealRepository.save(deals);
        //List<DealImage> dealImageList = new ArrayList<>();
        if (!request.getImagePath().isEmpty()) {
            for (DealImage dealImage : request.getImagePath()) {
                dealImage.setDealId(res.getId());
                DealImage dealImage1 = dealImageRepository.save(dealImage);
                //dealImageList.add(dealImage1);
            }
        }
        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "CREATE", "Merchant Created deals", "DEALS", deals.getId(), null);
        notificationService.saveNotification(user.getId(), "Deal successfully created", "Your deal is now live! Customers can view it on the platform.");
    }

    public void updateDeal(DealRequest request, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<Deals> details = dealRepository.findById(request.getId());
        if (details.isPresent()) {
            Deals deals = details.get();

            StringBuilder changeLog = new StringBuilder();
            if (deals.getName() != null && !deals.getName().isEmpty()) {
                if (!Objects.equals(deals.getName(), request.getName())) {
                    changeLog.append("Deals name changed from ")
                            .append(deals.getName())
                            .append(" To ")
                            .append(request.getName())
                            .append(".");
                }
            } else if (request.getName() != null) {
                changeLog.append(" Deals name set as ").append(request.getName()).append(".");
            }

            if (deals.getDealType() != null && !deals.getDealType().isEmpty()) {
                if (!Objects.equals(deals.getDealType(), request.getDealType())) {
                    changeLog.append("Deals DealType changed from ")
                            .append(deals.getDealType())
                            .append(" To ")
                            .append(request.getDealType())
                            .append(".");
                }
            } else if (request.getDealType() != null) {
                changeLog.append(" Deals DealType set as ").append(request.getDealType()).append(".");
            }

            if (deals.getDescription() != null && !deals.getDescription().isEmpty()) {
                if (!Objects.equals(deals.getDescription(), request.getDescription())) {
                    changeLog.append("Deals description changed from ")
                            .append(deals.getDescription())
                            .append(" To ")
                            .append(request.getDescription())
                            .append(".");
                }
            } else if (request.getDescription() != null) {
                changeLog.append(" Deals description set as ").append(request.getDescription()).append(".");
            }

            if (deals.getCategory() != null && !deals.getCategory().isEmpty()) {
                if (!Objects.equals(deals.getCategory(), request.getCategory())) {
                    changeLog.append("Deals category changed from ")
                            .append(deals.getCategory())
                            .append(" To ")
                            .append(request.getCategory())
                            .append(".");
                }
            } else if (request.getCategory() != null) {
                changeLog.append(" Deals category set as ").append(request.getCategory()).append(".");
            }

            if (deals.getDiscount() != null && !deals.getDiscount().isEmpty()) {
                if (!Objects.equals(deals.getDiscount(), request.getDiscount())) {
                    changeLog.append("Deals discount changed from ")
                            .append(deals.getDiscount())
                            .append(" To ")
                            .append(request.getDiscount())
                            .append(".");
                }
            } else if (request.getDiscount() != null) {
                changeLog.append(" Deals discount set as ").append(request.getDiscount()).append(".");
            }
            if (deals.getInitialPrice() != null && !deals.getInitialPrice().isEmpty()) {
                if (!Objects.equals(deals.getInitialPrice(), request.getInitialPrice())) {
                    changeLog.append("Deals InitialPrice changed from ")
                            .append(deals.getInitialPrice())
                            .append(" To ")
                            .append(request.getInitialPrice())
                            .append(".");
                }
            } else if (request.getInitialPrice() != null) {
                changeLog.append(" Deals InitialPrice set as ").append(request.getInitialPrice()).append(".");
            }

            if (deals.getNewPrice() != null && !deals.getNewPrice().isEmpty()) {
                if (!Objects.equals(deals.getNewPrice(), request.getNewPrice())) {
                    changeLog.append("Deals NewPrice changed from ")
                            .append(deals.getNewPrice())
                            .append(" To ")
                            .append(request.getNewPrice())
                            .append(".");
                }
            } else if (request.getNewPrice() != null) {
                changeLog.append(" Deals NewPrice set as ").append(request.getNewPrice()).append(".");
            }

            if (deals.getStartDate() != null ) {
                if (!Objects.equals(deals.getStartDate(), dateUtill.getStringTODateWk(request.getStartDate()))) {
                    changeLog.append("Deals StartDate changed from ")
                            .append(deals.getStartDate())
                            .append(" To ")
                            .append(request.getStartDate())
                            .append(".");
                }
            } else if (request.getStartDate() != null) {
                changeLog.append(" Deals StartDate set as ").append(request.getStartDate()).append(".");
            }

            if (deals.getEndDate() != null ) {
                if (!Objects.equals(deals.getEndDate(), dateUtill.getStringTODateWk(request.getEndDate()))) {
                    changeLog.append("Deals EndDate changed from ")
                            .append(deals.getEndDate())
                            .append(" To ")
                            .append(request.getEndDate())
                            .append(".");
                }
            } else if (request.getEndDate() != null) {
                changeLog.append(" Deals EndDate set as ").append(request.getEndDate()).append(".");
            }


            deals.setName(request.getName());
            deals.setDealType(request.getDealType());
            deals.setDescription(request.getDescription());
            deals.setCategory(request.getCategory());
            deals.setDiscount(request.getDiscount());
            deals.setInitialPrice(request.getInitialPrice());
            deals.setUserId(user.getId());
            deals.setNewPrice(request.getNewPrice());
            deals.setStartDate(dateUtill.getStringTODateWk(request.getStartDate()));
            deals.setEndDate(dateUtill.getStringTODateWk(request.getEndDate()));
            Deals res = dealRepository.save(deals);
            //List<DealImage> dealImageList = new ArrayList<>();
            for (DealImage dealImage : request.getImagePath()) {
                dealImage.setDealId(res.getId());
                DealImage dealImage1 = dealImageRepository.save(dealImage);
                //dealImageList.add(dealImage1);
            }

            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", changeLog.toString(), "DEALS", deals.getId(), null);

            notificationService.saveNotification(user.getId(), "Deal successfully updated", "Your deal is now live! Customers can view it on the platform.");

        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public DealsDTO deal(String dealId, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<Deals> details = dealRepository.findById(dealId);
        if (details.isPresent()) {
            DealsDTO deals = new DealsDTO(details.get());
            List<DealImage> dealImageList = dealImageRepository.findByDealId(dealId);
            List<DealImageDTO> dealImageDTOS = dealImageList.stream().map(dealImage -> {
                DealImageDTO dto = new DealImageDTO(dealImage);

                var getReq = GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(dto.getImagePath())
                        .build();

                var presignReq = GetObjectPresignRequest.builder()
                        .signatureDuration(Duration.ofMinutes(15))
                        .getObjectRequest(getReq)
                        .build();

                String url = presigner.presignGetObject(presignReq)
                        .url()
                        .toString();

                dto.setImagePath(url);
                return dto;
            }).collect(Collectors.toList());

            deals.setImagePath(dealImageDTOS);
            return deals;
        } else {
            throw new RuntimeException("Deals not Found");
        }
    }


    public void deleteDeal(String dealId, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        System.out.println("==" + dealId + "==");
        Optional<Deals> deals = dealRepository.findById(dealId);
        if (deals.isPresent()) {
            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "DELETE", "Merchant Deleted Deals ", "DEALS", deals.get().getId(), null);
            dealRepository.delete(deals.get());
        } else {
            throw new RuntimeException("Deals not Found");
        }
    }


    public void deleteDealImages(List<DealImage> dealImages, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        if (dealImages != null && !dealImages.isEmpty()) {
            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "DELETE","Merchant Delete Deals Images", "DEALS", dealImages.get(0).getDealId(), null);
            dealImageRepository.deleteAll(dealImages);
        }

    }

    public ResponseEntity<?> dealsList(String username, String merchantId, String dealName, String startDate, String endDate, Pageable page) {


        if (merchantId == null) {
            User user = userRepository.findByUserName(username)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

            merchantId = user.getId();
        }
        int skip = page.getPageNumber() * page.getPageSize();
        int size = page.getPageSize();

        Query query = new Query();
        query.addCriteria(getMatch(dealName, merchantId, null, startDate, endDate));

        query.with(Sort.by(Sort.Direction.DESC, "createdDt"));

        long total = mongoTemplate.count(query, Deals.class);

        query.skip(skip);
        query.limit(size);
        List<Deals> list = mongoTemplate.find(query, Deals.class);

        int pages = getPages(page.getPageSize(), total);
        int currentPage = page.getPageNumber();

        if (!list.isEmpty()) {
            List<DealsDTO> result = list.stream().map(data -> {
                        DealsDTO dealsDTO = new DealsDTO(data);
                        List<DealImage> dealImageList = dealImageRepository.findByDealId(dealsDTO.getId());

                        List<DealImageDTO> dealImageDTOS = dealImageList.stream().map(dealImage -> {
                            DealImageDTO dto = new DealImageDTO(dealImage);
                            if (dto.getImagePath() != null) {
                                dto.setImagePath(s3Utill.getImageUrl(dto.getImagePath()));
                            }
                            return dto;
                        }).collect(Collectors.toList());

                        dealsDTO.setImagePath(dealImageDTOS);

                        return dealsDTO;
                    }
            ).collect(Collectors.toList());
            PageDataDto<DealsDTO> pageData = new PageDataDto(pages, list.size(), currentPage, result);
            return new ResponseEntity<PageDataDto<DealsDTO>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<SupportTicketDTO>(HttpStatus.NOT_FOUND);
        }
    }


    private int getPages(int size, long total) {

        float d = ((float) total / (float) size);
        int pages = (int) Math.ceil(d);
        return pages;

    }

    public ResponseEntity<?> dealsListByCustomer(String startDate, String endDate, String category, String username, String search, Pageable page) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        int skip = page.getPageNumber() * page.getPageSize();
        int size = page.getPageSize();

        Query query = new Query();
        query.addCriteria(getMatch(category, startDate, endDate, search));

        query.with(Sort.by(Sort.Direction.DESC, "createdDt"));

        long total = mongoTemplate.count(query, Deals.class);

        query.skip(skip);
        query.limit(size);
        List<Deals> list = mongoTemplate.find(query, Deals.class);

        int pages = getPages(page.getPageSize(), total);
        int currentPage = page.getPageNumber();

        if (!list.isEmpty()) {

            List<CustomerDealsResponse> result = list.stream().map(data -> {
                        CustomerDealsResponse dealsDTO = new CustomerDealsResponse(data);
                        Optional<MerchantDetails> merchantDetails = merchantDetailsRepository.findByUserId(dealsDTO.getUserId());
                        Optional<CustomerFavourite> customerFavourite = customerFavouriteRepository.findByDealId(dealsDTO.getId());
                        if (customerFavourite.isPresent()) {
                            dealsDTO.setCustomerFavourite(true);
                        }
                        if (merchantDetails.isPresent()) {
                            dealsDTO.setMerchantId(merchantDetails.get().getId());
                            dealsDTO.setMerchantName(merchantDetails.get().getBusinessName());
                            dealsDTO.setRegisteredBusiness(merchantDetails.get().getRegisteredBusiness());
                            dealsDTO.setSpendMinimumAmount(merchantDetails.get().getSpendMinimumAmount());
                            if (merchantDetails.get().getBusinessImagePath() != null && !merchantDetails.get().getBusinessImagePath().isEmpty()) {
                               dealsDTO.setMerchantBusinessImagePath(s3Utill.getImageUrl(merchantDetails.get().getBusinessImagePath()));
                            }
                            List<MerchantLocation> merchantLocations = merchantLocationRepository.findByMerchantId(merchantDetails.get().getUserId());
                            dealsDTO.setMerchantLocations(merchantLocations);
                        }

                        List<DealImage> dealImageList = dealImageRepository.findByDealId(dealsDTO.getId());
                        List<DealImageDTO> dealImageDTOS = dealImageList.stream().map(dealImage -> {
                            DealImageDTO dto = new DealImageDTO(dealImage);
                            if (dto.getImagePath() != null) {
                                dto.setImagePath(s3Utill.getImageUrl(dto.getImagePath()));
                            }
                            return dto;
                        }).collect(Collectors.toList());
                        dealsDTO.setImagePath(dealImageDTOS);
                        return dealsDTO;
                    }
            ).collect(Collectors.toList());
            PageDataDto<DealsDTO> pageData = new PageDataDto(pages, list.size(), currentPage, result);
            return new ResponseEntity<PageDataDto<DealsDTO>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<PageDataDto<CustomerDealsResponse>>(HttpStatus.NOT_FOUND);
        }
    }


    private Criteria getMatch(String dealName, String merchantId, String category, String startDate, String endDate) {
        MatchOperation match = null;
        Date fromDate = null;
        Date toDate = null;
        /*if (startDate != null) {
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

        if (dealName != null && !dealName.isEmpty()) {
            andCriteria.add(Criteria.where("name").regex(dealName, "i"));
        }

        if (category != null && !category.isEmpty()) {
            andCriteria.add(Criteria.where("category").regex(category, "i"));
        }

        if (merchantId != null) {
            andCriteria.add(Criteria.where("userId").is(merchantId));
        }

        if (fromDate != null) {
            andCriteria.add(Criteria.where("startDate").gte(fromDate));
        }

        if (toDate != null) {
            andCriteria.add(Criteria.where("endDate").lte(toDate));
        }

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));

        }

        return criteria;
    }


    private Criteria getMatch(String category, String startDate, String endDate, String search) {
        MatchOperation match = null;
        Date fromDate = null;
        Date toDate = null;
        /*if (startDate != null) {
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

        if (search != null && !search.isEmpty()) {
            andCriteria.add(Criteria.where("name").regex(search, "i")
                    .orOperator(Criteria.where("category").regex(search, "i"))
                    .orOperator(Criteria.where("description").regex(search, "i"))
                    .orOperator(Criteria.where("dealType").regex(search, "i"))
                    .orOperator(Criteria.where("initialPrice").regex(search, "i"))
                    .orOperator(Criteria.where("discount").regex(search, "i"))
                    .orOperator(Criteria.where("newPrice").regex(search, "i")));

            if (category != null && !category.isEmpty()) {
                andCriteria.add(Criteria.where("category").regex(category, "i"));
            }


            if (fromDate != null && toDate == null ) {
                andCriteria.add(Criteria.where("startDate").lte(fromDate));
            } else if (fromDate != null  ) {
                andCriteria.add(Criteria.where("startDate").gte(fromDate));
            }

            if (toDate != null) {
                andCriteria.add(Criteria.where("endDate").lte(toDate));
            }

        } else {

            if (category != null && !category.isEmpty()) {
                andCriteria.add(Criteria.where("category").regex(category, "i"));
            }


            if (fromDate != null && toDate == null ) {
                andCriteria.add(Criteria.where("startDate").lte(fromDate));
            } else if (fromDate != null  ) {
                andCriteria.add(Criteria.where("startDate").gte(fromDate));

            }

            if (toDate != null) {
                andCriteria.add(Criteria.where("endDate").lte(toDate));
            }
        }

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));

        }


        return criteria;
    }


}
