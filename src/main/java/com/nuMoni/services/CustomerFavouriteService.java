package com.nuMoni.services;

import com.nuMoni.dao.*;
import com.nuMoni.dto.*;
import com.nuMoni.exception.ResourceNotFoundException;
import com.nuMoni.model.*;
import com.nuMoni.payload.request.CreateFavouriteRequest;
import com.nuMoni.payload.response.CustomerDealsResponse;
import com.nuMoni.utils.DateUtill;
import com.nuMoni.utils.S3Utill;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerFavouriteService {

    @Autowired
    private CustomerFavouriteRepository customerFavouriteRepository;

    @Autowired
    private DealRepository dealRepository;

    @Autowired
    private DealImageRepository dealImageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private S3Utill s3Utill;

    @Autowired
    private DateUtill dateUtill;

    @Autowired
    private MerchantDetailsRepository merchantDetailsRepository;


    @Autowired
    private MerchantLocationRepository merchantLocationRepository;

    @Autowired
    private AuditService auditService;


    public void createCustomerFavorite(CreateFavouriteRequest favouriteRequest, String userName) {
        User user = userRepository.findByUserName(userName)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userName));

        Optional<CustomerFavourite> optionalCustomerFavourite = customerFavouriteRepository.findByDealId(favouriteRequest.getDealId());
        CustomerFavourite customerFavourite = new CustomerFavourite(favouriteRequest);
        if (optionalCustomerFavourite.isPresent()) {
            customerFavourite.setId(optionalCustomerFavourite.get().getId());
            customerFavourite.setUpdatedDt(dateUtill.getNGDate());
        }
        customerFavourite.setCustomerId(user.getId());
        customerFavourite.setCreatedDt(dateUtill.getNGDate());
        CustomerFavourite customerFav = customerFavouriteRepository.save(customerFavourite);
        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "CREATE","Customer Select Favourite On Deal", "FAVOuRITE", customerFav.getId(), null);
    }


    public CustomerFavouriteResponse getFavourite(String id) {

        Optional<CustomerFavourite> customerFavourite = customerFavouriteRepository.findById(id);
        if (customerFavourite.isPresent()) {
            CustomerFavouriteResponse response = new CustomerFavouriteResponse(customerFavourite.get());
            Optional<Deals> details = dealRepository.findById(response.getDealId());
            if (details.isPresent()) {
                CustomerDealsResponse dealsDTO = new CustomerDealsResponse(details.get());
                Optional<MerchantDetails> merchantDetails = merchantDetailsRepository.findByUserId(dealsDTO.getUserId());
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
                response.setDealDetails(dealsDTO);
                return response;
            } else {
                new ResourceNotFoundException("favourite not Found !!!");
            }
            return null;
        }
        return null;
    }

    public ResponseEntity<?> getFavouriteList(String category, String username, Pageable pageable) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        Page<CustomerFavourite> customerFavouriteList = null;

        if (category != null && !category.isEmpty()) {
            customerFavouriteList = customerFavouriteRepository.getCustomerFavouriteByCustomerIdAndCategory(category, user.getId(), pageable);
        } else {
            customerFavouriteList = customerFavouriteRepository.getCustomerFavouriteByCustomerId(user.getId(), pageable);
        }


        if (customerFavouriteList != null) {

            List<CustomerFavouriteResponse> result = customerFavouriteList.stream().map(data -> {
                CustomerFavouriteResponse customerFavouriteResponse = new CustomerFavouriteResponse(data);
                Optional<Deals> details = dealRepository.findById(customerFavouriteResponse.getDealId());
                if (details.isPresent()) {
                    CustomerDealsResponse dealsDTO = new CustomerDealsResponse(details.get());
                    Optional<MerchantDetails> merchantDetails = merchantDetailsRepository.findByUserId(dealsDTO.getUserId());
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
                    customerFavouriteResponse.setDealDetails(dealsDTO);
                }
                return customerFavouriteResponse;
            }).collect(Collectors.toList());

            PageDataDto<CustomerFavouriteResponse> pageData = new PageDataDto(result, customerFavouriteList);
            return new ResponseEntity<PageDataDto<CustomerFavouriteResponse>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<CustomerFavouriteResponse>(HttpStatus.NOT_FOUND);
        }

    }

    public void deleteFavourite(String id) {

        Optional<CustomerFavourite> customerFavourite = customerFavouriteRepository.findById(id);
        if (customerFavourite.isPresent()) {
            customerFavouriteRepository.delete(customerFavourite.get());

        } else {
            new ResourceNotFoundException("favourite not Found !!!");
        }

    }
}
