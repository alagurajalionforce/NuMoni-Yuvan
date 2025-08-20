package com.nuMoni.services;

import com.nuMoni.dao.SupportImageRepository;
import com.nuMoni.dao.SupportTicketRepository;
import com.nuMoni.dao.SupportTicketTypeRepository;
import com.nuMoni.dao.UserRepository;
import com.nuMoni.dto.DealsDTO;
import com.nuMoni.dto.PageDataDto;
import com.nuMoni.dto.SupportImageDTO;
import com.nuMoni.dto.SupportTicketDTO;
import com.nuMoni.exception.ResourceNotFoundException;
import com.nuMoni.model.*;
import com.nuMoni.utils.DateUtill;
import com.nuMoni.utils.S3Utill;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SupportTicketService {


    @Autowired
    SupportTicketRepository supportTicketRepository;


    @Autowired
    SupportImageRepository supportImageRepository;

    @Autowired
    UserRepository userRepository;


    @Autowired
    S3Utill s3Utill;


    @Autowired
    DateUtill dateUtill;

    @Autowired
    MongoTemplate mongoTemplate;

    @Autowired
    AuditService auditService;


    @Autowired
    SupportTicketTypeRepository supportTicketTypeRepository;


    public ResponseEntity<?> saveTicketType(SupportTicketType type) {

       SupportTicketType ticketType = supportTicketTypeRepository.save(type);
        if (ticketType != null) {
            return new ResponseEntity<SupportTicketType>(ticketType, HttpStatus.OK);
        } else {
            return new ResponseEntity<SupportTicketType>(HttpStatus.NOT_FOUND);
        }
    }


    public ResponseEntity<?> getTicketTypeList( String type) {

        Query query = new Query();
        query.addCriteria(Criteria.where("userType").is(type));
        List<SupportTicketType> list = mongoTemplate.find(query, SupportTicketType.class);
        if (list != null) {
            return new ResponseEntity<List<SupportTicketType>>(list, HttpStatus.OK);
        } else {
            return new ResponseEntity<List<SupportTicketType>>(HttpStatus.NOT_FOUND);
        }
    }


    public SupportTicketDTO createSupportTicket(SupportTicketDTO supportTicketDTO, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        SupportTicket supportTicket = new SupportTicket(supportTicketDTO);
        supportTicket.setCreateAt(dateUtill.getNGDate());
        supportTicket.setUpdateAt(dateUtill.getNGDate());
        supportTicket.setRaiseDate(dateUtill.getNGDate());
        supportTicket = supportTicketRepository.save(supportTicket);
        if(supportTicketDTO.getImagepath() != null && !supportTicketDTO.getImagepath().isEmpty()){
            for(SupportImageDTO supportImageDTO : supportTicketDTO.getImagepath()) {
                SupportImage supportImage = new SupportImage(supportImageDTO);
                supportImage.setSupportId(supportTicket.getId());
                supportImageRepository.save(supportImage);
            }
        }
        auditService.saveAudit(user.getId(), user.getUserName() , user.getUserType() , user.getEmail(), "CREATE","Support ticket created ", "SUPPORT_TICKET", supportTicket.getId(), null);

        return new SupportTicketDTO(supportTicket);
    }

    public SupportTicketDTO updateSupportTicket(SupportTicketDTO supportTicketDTO, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        SupportTicket supportTicket = new SupportTicket(supportTicketDTO);
        SupportTicket OldSupportTicket = null;
        if(supportTicketDTO.getId() != null){
            Optional<SupportTicket> supportTicket1 = supportTicketRepository.findById(supportTicketDTO.getId());
            if(supportTicket1.isPresent()){
                OldSupportTicket = supportTicket1.get();
                if(supportTicket1.get().getUserId() != null) {
                    supportTicket.setUserId(supportTicket1.get().getUserId());
                }
            }
        }

        StringBuilder changeLog = new StringBuilder();

        if (OldSupportTicket.getName() != null && !OldSupportTicket.getName().isEmpty()) {
            if (!Objects.equals(OldSupportTicket.getName(), supportTicket.getName())) {
                changeLog.append(" Support name changed from ")
                        .append(OldSupportTicket.getName())
                        .append(" To ")
                        .append(supportTicket.getName())
                        .append(".");
            }
        } else if (supportTicket.getName() != null) {
            changeLog.append(" Support name set as ").append(supportTicket.getName()).append(".");
        }

        if (OldSupportTicket.getUserType() != null && !OldSupportTicket.getUserType().isEmpty()) {
            if (!Objects.equals(OldSupportTicket.getUserType(), supportTicket.getUserType())) {
                changeLog.append(" Support userType changed from ")
                        .append(OldSupportTicket.getUserType())
                        .append(" To ")
                        .append(supportTicket.getUserType())
                        .append(".");
            }
        } else if (supportTicket.getUserType() != null) {
            changeLog.append(" Support userType set as ").append(supportTicket.getUserType()).append(".");
        }

        if (OldSupportTicket.getCategory() != null && !OldSupportTicket.getCategory().isEmpty()) {
            if (!Objects.equals(OldSupportTicket.getCategory(), supportTicket.getCategory())) {
                changeLog.append(" Support category changed from ")
                        .append(OldSupportTicket.getCategory())
                        .append(" To ")
                        .append(supportTicket.getCategory())
                        .append(".");
            }
        } else if (supportTicket.getCategory() != null) {
            changeLog.append(" Support category set as ").append(supportTicket.getCategory()).append(".");
        }

        if (OldSupportTicket.getDescription() != null && !OldSupportTicket.getDescription().isEmpty()) {
            if (!Objects.equals(OldSupportTicket.getDescription(), supportTicket.getDescription())) {
                changeLog.append(" Support description changed from ")
                        .append(OldSupportTicket.getDescription())
                        .append(" To ")
                        .append(supportTicket.getDescription())
                        .append(".");
            }
        } else if (supportTicket.getDescription() != null) {
            changeLog.append(" Support description set as ").append(supportTicket.getDescription()).append(".");
        }

        if (OldSupportTicket.getEmployeeName() != null && !OldSupportTicket.getEmployeeName().isEmpty()) {
            if (!Objects.equals(OldSupportTicket.getEmployeeName(), supportTicket.getEmployeeName())) {
                changeLog.append(" Support employeeName changed from ")
                        .append(OldSupportTicket.getEmployeeName())
                        .append(" To ")
                        .append(supportTicket.getEmployeeName())
                        .append(".");
            }
        } else if (supportTicket.getEmployeeName() != null) {
            changeLog.append(" Support employeeName set as ").append(supportTicket.getEmployeeName()).append(".");
        }

        if (OldSupportTicket.getStatus() != null && !OldSupportTicket.getStatus().isEmpty()) {
            if (!Objects.equals(OldSupportTicket.getStatus(), supportTicket.getStatus())) {
                changeLog.append(" Support status changed from ")
                        .append(OldSupportTicket.getStatus())
                        .append(" To ")
                        .append(supportTicket.getStatus())
                        .append(".");
            }
        } else if (supportTicket.getStatus() != null) {
            changeLog.append(" Support status set as ").append(supportTicket.getStatus()).append(".");
        }

        if (OldSupportTicket.getRemarks() != null && !OldSupportTicket.getRemarks().isEmpty()) {
            if (!Objects.equals(OldSupportTicket.getRemarks(), supportTicket.getRemarks())) {
                changeLog.append(" Support remarks changed from ")
                        .append(OldSupportTicket.getRemarks())
                        .append(" To ")
                        .append(supportTicket.getRemarks())
                        .append(".");
            }
        } else if (supportTicket.getRemarks() != null) {
            changeLog.append(" Support remarks set as ").append(supportTicket.getRemarks()).append(".");
        }

        if (OldSupportTicket.getClosingDate() != null ) {
            if (!Objects.equals(OldSupportTicket.getClosingDate(), supportTicket.getClosingDate())) {
                changeLog.append(" Support closingDate changed from ")
                        .append(OldSupportTicket.getClosingDate())
                        .append(" To ")
                        .append(supportTicket.getClosingDate())
                        .append(".");
            }
        } else if (supportTicket.getClosingDate() != null) {
            changeLog.append(" Support closingDate set as ").append(supportTicket.getClosingDate()).append(".");
        }

        supportTicket.setUpdateAt(dateUtill.getNGDate());
        supportTicket = supportTicketRepository.save(supportTicket);
        if(supportTicketDTO.getImagepath() != null && !supportTicketDTO.getImagepath().isEmpty()){
            for(SupportImageDTO supportImageDTO : supportTicketDTO.getImagepath()) {
                SupportImage supportImage = new SupportImage(supportImageDTO);
                supportImage.setSupportId(supportTicket.getId());
                supportImageRepository.save(supportImage);
            }
        }

        auditService.saveAudit(user.getId(), user.getUserName() , user.getUserType() , user.getEmail(), "UPDATE", changeLog.toString(), "SUPPORT_TICKET", supportTicket.getId(), null);

        return new SupportTicketDTO(supportTicket);
    }



    public ResponseEntity<?> getSupportTicket(String id, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<SupportTicket> supportTicket = supportTicketRepository.findById(id);
        if (supportTicket.isPresent()) {
            SupportTicketDTO result = new SupportTicketDTO(supportTicket.get());
            List<SupportImage> supportImages = supportImageRepository.findBySupportId(result.getId());
            List<SupportImageDTO> supportTicketDTOS = supportImages.stream().map(data -> {
                SupportImageDTO imageDTO = new SupportImageDTO(data);
                if(data.getImagePath() != null){
                    imageDTO.setImagePath(s3Utill.getImageUrl(data.getImagePath()));
                }
                return imageDTO;
            }).collect(Collectors.toList());
            result.setImagepath(supportTicketDTOS);
            return new ResponseEntity<SupportTicketDTO>(result, HttpStatus.OK);
        } else {
            return new ResponseEntity<SupportTicketDTO>(HttpStatus.NOT_FOUND);
        }
    }

    public void deleteSupportTicket(String id, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<SupportTicket> supportTicket = supportTicketRepository.findById(id);
        if (supportTicket.isPresent()) {
            auditService.saveAudit(user.getId(), user.getUserName() , user.getUserType() , user.getEmail(), "DELETE","Support ticket deleted", "SUPPORT_TICKET", supportTicket.get().getId(), null);
            supportTicketRepository.delete(supportTicket.get());
        } else {
            throw new RuntimeException();
        }
    }


    public ResponseEntity<?> getSupportTicketList(Pageable page, String username, String status, String empName, String userType, String userId ,String createdDate,  String closingDate) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        int skip = page.getPageNumber() * page.getPageSize();
        int size = page.getPageSize();

        Query query = new Query();
        query.addCriteria(getMatch(status, empName, userType, userId , createdDate, closingDate));
        query.with(Sort.by(Sort.Direction.DESC, "raiseDate"));

        long total = mongoTemplate.count(query, SupportTicket.class);

        query.skip(skip);
        query.limit(size);
        List<SupportTicket> list = mongoTemplate.find(query, SupportTicket.class);

        int pages = getPages(page.getPageSize(), total);
        int currentPage = page.getPageNumber();


        if (list != null) {
            List<SupportTicketDTO> result = list.stream().map(data -> {
                SupportTicketDTO supportTicketDTO = new SupportTicketDTO(data);
                List<SupportImage> supportImages = supportImageRepository.findBySupportId(supportTicketDTO.getId());
                List<SupportImageDTO> supportImageDTOS = supportImages.stream().map(data1 -> {
                    SupportImageDTO imageDTO = new SupportImageDTO(data1);
                    if(data1.getImagePath() != null){
                        imageDTO.setImagePath(s3Utill.getImageUrl(data1.getImagePath()));
                    }
                    return imageDTO;
                }).collect(Collectors.toList());
                supportTicketDTO.setImagepath(supportImageDTOS);
                return supportTicketDTO;

            }).collect(Collectors.toList());
            PageDataDto<DealsDTO> pageData = new PageDataDto(pages, list.size(), currentPage, result);
            return new ResponseEntity<PageDataDto<DealsDTO>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<SupportTicketDTO>(HttpStatus.NOT_FOUND);
        }
    }


    private Criteria getMatch(String status, String empName, String userType, String userId , String createdDate,  String closingDate) {
        MatchOperation match = null;
        Date closeDate = null;
        Date raiseDate = null;
        if (closingDate != null) {
            closeDate = dateUtill.getStringTODateWkWithStartTime(closingDate);
        }

        if (createdDate != null) {
            raiseDate = dateUtill.getStringTODateWkWithStartTime(createdDate);
        }


        Criteria criteria = new Criteria();

        List<Criteria> andCriteria = new ArrayList<>();

        if (status != null && !status.isEmpty()) {
            andCriteria.add(Criteria.where("status").regex(status, "i"));
        }

        if (userId != null && !userId.isEmpty()) {
            andCriteria.add(Criteria.where("userId").is(userId));
        }

        if (empName != null && !empName.isEmpty()) {
            andCriteria.add(Criteria.where("employeeName").regex(empName, "i"));
        }

        if (userType != null && !userType.isEmpty()) {
            andCriteria.add(Criteria.where("userType").regex(userType, "i"));
        }

        if (raiseDate != null) {
            andCriteria.add(Criteria.where("raiseDate").in(raiseDate));
        }

        if (closeDate != null) {
            andCriteria.add(Criteria.where("closingDate").in(closeDate));
        }

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));

        }

        return criteria;
    }


    private int getPages(int size, long total) {

        float d = ((float) total / (float) size);
        int pages = (int) Math.ceil(d);
        return pages;

    }



    public SupportTicketDTO createSupportTicket(SupportTicketDTO supportTicketDTO) {
        SupportTicket supportTicket = new SupportTicket(supportTicketDTO);
        supportTicket.setCreateAt(dateUtill.getNGDate());
        supportTicket.setUpdateAt(dateUtill.getNGDate());
        supportTicket.setRaiseDate(dateUtill.getNGDate());
        supportTicket = supportTicketRepository.save(supportTicket);
        if(supportTicketDTO.getImagepath() != null && !supportTicketDTO.getImagepath().isEmpty()){
            for(SupportImageDTO supportImageDTO : supportTicketDTO.getImagepath()) {
                SupportImage supportImage = new SupportImage(supportImageDTO);
                supportImage.setSupportId(supportTicket.getId());
                supportImageRepository.save(supportImage);
            }
        }
      //  auditService.saveAudit(user.getId(), user.getUserName() , user.getUserType() , user.getEmail(), "CREATE","Support ticket created At ( "+auditText(supportTicket)+")", "SUPPORT_TICKET", supportTicket.getId(), null);

        return new SupportTicketDTO(supportTicket);
    }
}
