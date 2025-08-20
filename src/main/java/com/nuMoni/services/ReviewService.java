package com.nuMoni.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.nuMoni.dto.PageDataDto;
import com.nuMoni.dto.ReviewDTO;
import com.nuMoni.dto.SupportTicketDTO;
import com.nuMoni.model.CustomerDetails;
import com.nuMoni.utils.DateUtill;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.nuMoni.model.Review;
import com.nuMoni.dao.CustomerDetailsRepository;
import com.nuMoni.dao.ReviewRepository;
import com.nuMoni.dao.UserRepository;

@Service
public class ReviewService {
	
    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    UserRepository userRepository;
    
    @Autowired
    private CustomerDetailsRepository customerDetailsRepository;

    @Autowired
    DateUtill dateUtill;

    public Review addReview(Review review, String userName) {
        review.setCreatedDt(dateUtill.getNGDate());
        review.setUpdatedDt(dateUtill.getNGDate());
        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByMerchantId(String merchantId) {

        return reviewRepository.findByMerchantId(merchantId);
    }


    public ResponseEntity<?> getReviewsByMerchantId(String merchantId, Pageable page) {
        Pageable pageable = PageRequest.of(page.getPageNumber(), page.getPageSize(), Sort.by(Sort.Direction.DESC,"createdDt"));
        Page<Review> list = reviewRepository.findByMerchantId(merchantId, pageable);

        List<ReviewDTO> reviewDTOS = list.stream().map(data -> {
            ReviewDTO reviewDTO = new ReviewDTO(data);
            Optional<CustomerDetails> customerDetails = customerDetailsRepository.findByUserId(reviewDTO.getCustomerId());
            if(customerDetails.isPresent()) {
            	reviewDTO.setCustomerName(customerDetails.get().getName());
            }
            return reviewDTO;
        }).collect(Collectors.toList());


        PageDataDto<ReviewDTO> pageData = new PageDataDto(reviewDTOS, list);
        return new ResponseEntity<PageDataDto<ReviewDTO>>(pageData, HttpStatus.OK);
    }
}
