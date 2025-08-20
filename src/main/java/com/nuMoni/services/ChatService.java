package com.nuMoni.services;

import com.nuMoni.dao.*;
import com.nuMoni.dto.ChatRes;
import com.nuMoni.dto.PageDataDto;
import com.nuMoni.exception.ResourceNotFoundException;
import com.nuMoni.model.*;
import com.nuMoni.payload.request.ChatConfigRequest;
import com.nuMoni.payload.request.ChatRequest;
import com.nuMoni.payload.response.ChatResponse;
import com.nuMoni.payload.response.CustomerChatRes;
import com.nuMoni.payload.response.MerchantTransaction;
import com.nuMoni.utils.DateUtill;
import com.nuMoni.utils.S3Utill;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.endpoints.internal.Value;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChatService {


    @Autowired
    UserRepository userRepository;

    @Autowired
    ChatDetailsRepository chatDetailsRepository;

    @Autowired
    ChatConfigurationRepository chatConfigurationRepository;

    @Autowired
    MerchantDetailsRepository merchantDetailsRepository;

    @Autowired
    CustomerDetailsRepository customerDetailsRepository;


    @Autowired
    UserImageRepository userImageRepository;


    @Autowired
    S3Utill s3Utill;


    @Autowired
    DateUtill dateUtill;

    @Autowired
    MongoTemplate mongoTemplate;


    public Boolean chatConfig(ChatConfigRequest chatConfigRequest, String userId) {
        User user = userRepository.findByUserName(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        ChatConfiguration chatConfig = new ChatConfiguration(chatConfigRequest);
        chatConfigurationRepository.save(chatConfig);
        return true;
    }

    public List<ChatConfigRequest> chatConfigList(String userId) {
        List<ChatConfiguration> chatConfigurations = chatConfigurationRepository.findAll();
        return chatConfigurations.stream().map(data -> new ChatConfigRequest(data)).collect(Collectors.toList());
    }

    public ChatConfigRequest chatConfig(String id) {
        Optional<ChatConfiguration> chatConfigurations = chatConfigurationRepository.findById(id);
        return new ChatConfigRequest(chatConfigurations.get());
    }


    public Boolean customerChat(ChatRequest chatRequest, String userId) {

        User user = userRepository.findByUserName(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        ChatDetails chatDetails = new ChatDetails();
        chatDetails.setText(chatRequest.getText());
        chatDetails.setSenderId(chatRequest.getSenderId());
        chatDetails.setReceiverId(chatRequest.getReceiverId());
        chatDetails.setCreatedDt(dateUtill.getNGDate());
        chatDetails.setUpdatedDt(dateUtill.getNGDate());
        chatDetails.setSendBy(chatRequest.getSendBy());
        chatDetails.setCreatedBy(user.getId());
        chatDetails.setCustomerId(chatRequest.getSenderId());
        chatDetails.setMerchantId(chatRequest.getReceiverId());
        chatDetails.setMechantchat(true);
        chatDetails.setCustomerchat(true);

        /*Optional<CustomerDetails> customerDetails = customerDetailsRepository.findByUserId(chatRequest.getSenderId());
        if (customerDetails.isPresent()) {
            chatDetails.setCustomerName(customerDetails.get().getName());
        }
        Optional<MerchantDetails> merchantDetails = merchantDetailsRepository.findByUserId(chatRequest.getReceiverId());
        if (merchantDetails.isPresent()) {
            chatDetails.setMerchantName(merchantDetails.get().getBusinessName());
        }*/

        chatDetailsRepository.save(chatDetails);
        return true;
    }


    public Boolean merchantChat(ChatRequest chatRequest, String userId) {

        User user = userRepository.findByUserName(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        ChatDetails chatDetails = new ChatDetails();
        chatDetails.setSendBy(chatRequest.getSendBy());
        chatDetails.setText(chatRequest.getText());
        chatDetails.setSenderId(chatRequest.getSenderId());
        chatDetails.setReceiverId(chatRequest.getReceiverId());
        chatDetails.setCreatedDt(dateUtill.getNGDate());
        chatDetails.setUpdatedDt(dateUtill.getNGDate());
        chatDetails.setCreatedBy(user.getId());

        chatDetails.setMerchantId(chatRequest.getSenderId());
        chatDetails.setCustomerId(chatRequest.getReceiverId());

        chatDetails.setMechantchat(true);
        chatDetails.setCustomerchat(true);

        /*Optional<MerchantDetails> merchantDetails = merchantDetailsRepository.findByUserId(chatRequest.getSenderId());
        if (merchantDetails.isPresent()) {
            chatDetails.setMerchantName(merchantDetails.get().getBusinessName());
        }
        Optional<CustomerDetails> customerDetails = customerDetailsRepository.findByUserId(chatRequest.getReceiverId());
        if (customerDetails.isPresent()) {
            chatDetails.setCustomerName(customerDetails.get().getName());
        }*/

        chatDetailsRepository.save(chatDetails);
        return true;
    }

    public List<ChatResponse> chatDetails(String merchantId, String customerId, String type , String userId) {

        User user = userRepository.findByUserName(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        AggregationResults<ChatRes> chatDetails = null;

        if(type != null && type.equalsIgnoreCase("MERCHANT")) {
             chatDetails = chatDetailsRepository.findByMerchantChatList(customerId, merchantId);
        } else {
            chatDetails = chatDetailsRepository.findByCustomerChatList(customerId, merchantId);
        }

        List<ChatResponse> chatResponses = chatDetails.getMappedResults().stream().map(chat -> {
            ChatResponse chatResponse = new ChatResponse(chat);
            if(chatResponse.getText().contains("url=")){
                String path = chatResponse.getText().replace("url=","");
                System.out.println(" path == "+path);
                chatResponse.setText(s3Utill.getImageUrl(path));
            }
            if (chatResponse.getMerchantImagePath() != null) {
                chatResponse.setMerchantImagePath(s3Utill.getImageUrl(chatResponse.getMerchantImagePath()));
            }
            if (chatResponse.getCustomerId() != null) {
                Optional<UserImage> userImage = userImageRepository.findByUserId(chatResponse.getCustomerId());
                if (userImage.isPresent()) {
                    chatResponse.setCustomerImagePath(s3Utill.getImageUrl(userImage.get().getImage()));
                }
            }
            return chatResponse;
        }).collect(Collectors.toList());

        return chatResponses;
    }


    public void update_delivery(String chatId, String userId) {

        Optional<ChatDetails> chatDetails = chatDetailsRepository.findById(chatId);
        if (chatDetails.isPresent()) {
            ChatDetails chat = chatDetails.get();
            chat.setDelivery(true);
            chatDetailsRepository.save(chat);
        }
    }


    public void read_chat(String chatId, String userId) {

        Optional<ChatDetails> chatDetails = chatDetailsRepository.findById(chatId);
        if (chatDetails.isPresent()) {
            ChatDetails chat = chatDetails.get();
            chat.setRead(true);
            chatDetailsRepository.save(chat);
        }
    }


    public void clearChat(String type, String merchantId , String customerId) {

        Query query = new Query(Criteria.where("merchantId").is(merchantId).and("customerId").is(customerId));
        Update update = null;
        if(type.equalsIgnoreCase("MERCHANT")) {
            update = new Update().set("mechantchat", false);
        }else {
            update = new Update().set("customerchat", false);
        }
        mongoTemplate.updateMulti(query, update, ChatDetails.class);
    }


    public ResponseEntity<?> cutomerChatMerchantList(String senderId, String merchantName, String userId, Pageable pageable) {

        User user = userRepository.findByUserName(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // 1. Lookup customers
        LookupOperation lookupCustomer = LookupOperation.newLookup()
                .from("customerDetails")
                .localField("customerId")
                .foreignField("userId")
                .as("customer");
        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindCustomer = Aggregation.unwind("customer", true);

        LookupOperation lookupUserImage = LookupOperation.newLookup()
                .from("userimage")
                .localField("customer.userId")
                .foreignField("userId")
                .as("image");

        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindImage = Aggregation.unwind("image", true);

        // 2. Lookup merchant
        LookupOperation lookupMerchant = LookupOperation.newLookup()
                .from("merchantDetails")
                .localField("merchantId")
                .foreignField("userId")
                .as("merchant");

        // 4. Unwind user (optional, if you need user filtering)
        UnwindOperation unwindMerchant = Aggregation.unwind("merchant", true);

        // 5. Match (optional filter by user or product)
        MatchOperation match = getMatch(null, merchantName, null, senderId, "merchant");

        // 6. Group by category
        GroupOperation group = Aggregation.group("merchantId")
                .first("merchant.businessName").as("merchantName")
                .first("merchant.businessImagePath").as("merchantImage")
                .first("customer.userId").as("customerId")
                .first("merchant.userId").as("merchantId")
                .first("customer.name").as("customerName")
                .first("image.image").as("customerImage")
                .first("updatedDt").as("lastUpdated")
                .first("text").as("msg");

        // 7. Project final fields
        ProjectionOperation project = Aggregation.project()
                .and("customerId").as("customerId")
                .and("merchantId").as("merchantId")
                .and("merchantName").as("merchantName")
                .and("merchantImage").as("merchantImage")
                .and("lastUpdated").as("lastUpdated")
                .and("customerName").as("customerName")
                .and("msg").as("text")
                .and("customerImage").as("customerImage");

        // 8. Sort by createdDt
        SortOperation sort = Aggregation.sort(Sort.by(Sort.Direction.DESC, "updatedDt"));

        int skip = pageable.getPageNumber() * pageable.getPageSize();

        int size = pageable.getPageSize();

        // 9. Pagination
        SkipOperation skipOp = Aggregation.skip((long) skip);

        LimitOperation limitOp = Aggregation.limit(size);

        // Final Aggregation Pipeline
        Aggregation aggregation = null;
        if (match != null) {

            aggregation = Aggregation.newAggregation(

                    sort,
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,
                    match,


                    group,
                    project,
                    skipOp,
                    limitOp
            );
        } else {
            aggregation = Aggregation.newAggregation(
                    sort,
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,
                    group,
                    project,
                    skipOp,
                    limitOp
            );
        }

        // Execute
        AggregationResults<CustomerChatRes> results = mongoTemplate.aggregate(
                aggregation, "chat_details", CustomerChatRes.class);

        List<CustomerChatRes> list = results.getMappedResults();

        // Get total count (repeat aggregation up to group)
        Aggregation countAgg = null;
        if (match != null) {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,
                    match,
                    group
            );
        } else {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,
                    group

            );
        }

        long total = mongoTemplate.aggregate(countAgg, "chat_details", Document.class)
                .getMappedResults().size();

        int pages = getPages(pageable.getPageSize(), total);
        int currentPage = pageable.getPageNumber();


        List<ChatResponse> chatResponses = list.stream().map(chat -> {
            ChatResponse chatResponse = new ChatResponse(chat);

            if (chatResponse.getCustomerImagePath() != null && !chatResponse.getCustomerImagePath().isEmpty()) {
                chatResponse.setCustomerImagePath(s3Utill.getImageUrl(chatResponse.getCustomerImagePath()));
            }
            if (chatResponse.getMerchantImagePath() != null && !chatResponse.getMerchantImagePath().isEmpty()) {
                chatResponse.setMerchantImagePath(s3Utill.getImageUrl(chatResponse.getMerchantImagePath()));
            }
            return chatResponse;
        }).collect(Collectors.toList());

        if (!chatResponses.isEmpty()) {

            PageDataDto<ChatResponse> pageData = new PageDataDto(pages, list.size(), currentPage, chatResponses);
            return new ResponseEntity<PageDataDto<ChatResponse>>(pageData, HttpStatus.OK);

        } else {
            return new ResponseEntity<PageDataDto<ChatResponse>>(HttpStatus.NOT_FOUND);
        }
    }


    private int getPages(int size, long total) {
        float d = ((float) total / (float) size);
        int pages = (int) Math.ceil(d);
        return pages;
    }


    private MatchOperation getMatch(String customerName, String merchantName, String merchantId, String customerId, String type) {
        MatchOperation match = null;
       /* Date fromDate = null;
        Date toDate = null;
        if (startDate != null) {
            fromDate = dateUtill.getStringTODateWkWithStartTime(startDate);
        }

        if (endDate != null) {
            toDate = dateUtill.getStringTODateWkWithStartTime(endDate);
        }*/

        Criteria criteria = new Criteria();

        List<Criteria> andCriteria = new ArrayList<>();

        if (merchantName != null && !merchantName.isEmpty()) {
            andCriteria.add(Criteria.where("merchant.businessName").regex(merchantName, "i"));
        }

        if (customerName != null && !customerName.isEmpty()) {
            andCriteria.add(Criteria.where("customer.name").regex(customerName, "i"));
        }

        if (customerId != null && !customerId.isEmpty()) {
            andCriteria.add(Criteria.where("customerId").is(customerId));
        }

        if (merchantId != null && !merchantId.isEmpty()) {
            andCriteria.add(Criteria.where("merchantId").is(merchantId));
        }

        if(type.equalsIgnoreCase("merchant")){
            andCriteria.add(Criteria.where("mechantchat").is(true));
        }else {
            andCriteria.add(Criteria.where("customerchat").is(true));
        }

        /*if (fromDate != null) {
            andCriteria.add(Criteria.where("createdDt").gte(fromDate));
        }

        if (toDate != null) {
            andCriteria.add(Criteria.where("createdDt").lte(toDate));
        }*/

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));
            match = new MatchOperation(criteria);
        }


        return match;
    }


    public ResponseEntity<?> merchantChatCustomerList(String senderId, String customerName, String userId, Pageable pageable) {

        User user = userRepository.findByUserName(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));


        // 1. Lookup customers
        LookupOperation lookupCustomer = LookupOperation.newLookup()
                .from("customerDetails")
                .localField("customerId")
                .foreignField("userId")
                .as("customer");
        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindCustomer = Aggregation.unwind("customer", true);

        LookupOperation lookupUserImage = LookupOperation.newLookup()
                .from("userimage")
                .localField("customer.userId")
                .foreignField("userId")
                .as("image");

        // 3. Unwind product (assuming 1:1)
        UnwindOperation unwindImage = Aggregation.unwind("image", true);

        // 2. Lookup merchant
        LookupOperation lookupMerchant = LookupOperation.newLookup()
                .from("merchantDetails")
                .localField("merchantId")
                .foreignField("userId")
                .as("merchant");

        // 4. Unwind user (optional, if you need user filtering)
        UnwindOperation unwindMerchant = Aggregation.unwind("merchant", true);

        // 5. Match (optional filter by user or product)
        MatchOperation match = getMatch(customerName, null, senderId, null,"customer");

        // 6. Group by category
        GroupOperation group = Aggregation.group("customerId")
                .first("merchant.businessName").as("merchantName")
                .first("merchant.businessImagePath").as("merchantImage")
                .first("customer.userId").as("customerId")
                .first("merchant.userId").as("merchantId")
                .first("customer.name").as("customerName")
                .first("image.image").as("customerImage")
                .first("updatedDt").as("lastUpdated")
                .first("text").as("msg");

        // 7. Project final fields
        ProjectionOperation project = Aggregation.project()
                .and("customerId").as("customerId")
                .and("merchantId").as("merchantId")
                .and("merchantName").as("merchantName")
                .and("merchantImage").as("merchantImage")
                .and("lastUpdated").as("lastUpdated")
                .and("customerName").as("customerName")
                .and("msg").as("text")
                .and("customerImage").as("customerImage");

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

            aggregation = Aggregation.newAggregation(
                    sort,

                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,
                    match,

                    group,
                    project,

                    skipOp,
                    limitOp
            );
        } else {
            aggregation = Aggregation.newAggregation(
                    sort,
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,

                    group,
                    project,

                    skipOp,
                    limitOp
            );
        }

        // Execute
        AggregationResults<CustomerChatRes> results = mongoTemplate.aggregate(
                aggregation, "chat_details", CustomerChatRes.class);

        List<CustomerChatRes> list = results.getMappedResults();

        // Get total count (repeat aggregation up to group)
        Aggregation countAgg = null;
        if (match != null) {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,
                    match,
                    group
            );
        } else {
            countAgg = Aggregation.newAggregation(
                    lookupCustomer,
                    lookupUserImage,
                    lookupMerchant,
                    unwindCustomer,
                    unwindImage,
                    unwindMerchant,
                    group

            );
        }

        long total = mongoTemplate.aggregate(countAgg, "chat_details", Document.class)
                .getMappedResults().size();

        int pages = getPages(pageable.getPageSize(), total);
        int currentPage = pageable.getPageNumber();

        System.out.println(list);

        List<ChatResponse> chatResponses = list.stream().map(chat -> {
            ChatResponse chatResponse = new ChatResponse(chat);

            if (chatResponse.getCustomerImagePath() != null && !chatResponse.getCustomerImagePath().isEmpty()) {
                chatResponse.setCustomerImagePath(s3Utill.getImageUrl(chatResponse.getCustomerImagePath()));
            }
            if (chatResponse.getMerchantImagePath() != null && !chatResponse.getMerchantImagePath().isEmpty()) {
                 chatResponse.setMerchantImagePath(s3Utill.getImageUrl(chatResponse.getMerchantImagePath()));
            }
            return chatResponse;
        }).collect(Collectors.toList());

        if (!chatResponses.isEmpty()) {
            PageDataDto<ChatResponse> pageData = new PageDataDto(pages, list.size(), currentPage, chatResponses);
            return new ResponseEntity<PageDataDto<ChatResponse>>(pageData, HttpStatus.OK);

        } else {
            return new ResponseEntity<PageDataDto<ChatResponse>>(HttpStatus.NOT_FOUND);
       }

    }


    public List<ChatResponse> merchantChatList(String senderId, String userId) {

        User user = userRepository.findByUserName(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        List<ChatDetails> chatDetails = chatDetailsRepository.findAll();

        List<ChatResponse> chatResponses = chatDetails.stream().map(chat -> {
            ChatResponse chatResponse = new ChatResponse(chat);
            if (chatResponse.getCustomerId() != null) {
                Optional<CustomerDetails> customerDetails = customerDetailsRepository.findByUserId(chatResponse.getCustomerId());
                if (customerDetails.isPresent()) {
                    Optional<UserImage> userImage = userImageRepository.findByUserId(chatResponse.getCustomerId());
                    if (userImage.isPresent()) {
                        chatResponse.setCustomerImagePath(s3Utill.getImageUrl(userImage.get().getImage()));
                    }
                }
            }
            if (chatResponse.getMerchantId() != null) {
                Optional<MerchantDetails> merchantDetails = merchantDetailsRepository.findById(chatResponse.getMerchantId());
                if (merchantDetails.isPresent()) {
                    if (merchantDetails.get().getBusinessImagePath() != null) {
                        chatResponse.setMerchantImagePath(s3Utill.getImageUrl(merchantDetails.get().getBusinessImagePath()));
                    }
                }
            }
            return chatResponse;
        }).collect(Collectors.toList());

        return chatResponses;
    }


}
