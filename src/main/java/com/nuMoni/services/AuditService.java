package com.nuMoni.services;


import com.nuMoni.dao.AuditTrailRepository;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;


import com.nuMoni.dao.UserRepository;
import com.nuMoni.dto.AuditTrailDTO;
import com.nuMoni.dto.PageDataDto;
import com.nuMoni.model.AuditTrail;
import com.nuMoni.utils.DateUtill;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.*;
import org.springframework.stereotype.Service;


@Service
public class AuditService {


    @Autowired
    private AuditTrailRepository auditTrailRepository;


    @Autowired
    UserRepository userRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private DateUtill dateUtill;


    public ResponseEntity<?> auditTrailList(String username, String action, String startDate, String endDate, Pageable page) {


        int skip = page.getPageNumber() * page.getPageSize();
        int size = page.getPageSize();

        Query query = new Query();
        query.addCriteria(getMatch(username, action, startDate, endDate));

        query.with(Sort.by(Sort.Direction.DESC, "createdTime"));

        long total = mongoTemplate.count(query, AuditTrail.class);

        query.skip(skip);
        query.limit(size);
        List<AuditTrail> list = mongoTemplate.find(query, AuditTrail.class);

        int pages = getPages(page.getPageSize(), total);
        int currentPage = page.getPageNumber();

        if (!list.isEmpty()) {
            List<AuditTrailDTO> result = list.stream().map(AuditTrailDTO::new).toList();
            PageDataDto<AuditTrailDTO> pageData = new PageDataDto(pages, list.size(), currentPage, result);
            return new ResponseEntity<PageDataDto<AuditTrailDTO>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<AuditTrailDTO>(HttpStatus.NOT_FOUND);
        }
    }

    private int getPages(int size, long total) {

        float d = ((float) total / (float) size);
        int pages = (int) Math.ceil(d);
        return pages;

    }

    private Criteria getMatch(String userName, String action, String startDate, String endDate) {
        MatchOperation match = null;
        Date fromDate = null;
        Date toDate = null;
        /*if (startDate != null) {
            fromDate = dateUtill.getStringTODateWkWithStartTime(startDate);
        }

        if (endDate != null) {
            toDate = dateUtill.getStringTODateWkWithStartTime(endDate);
        }*/
        if(startDate != null) {
            LocalDate localDateFrom = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime startOfDayUTC = localDateFrom.atStartOfDay(ZoneOffset.UTC);
            fromDate = Date.from(startOfDayUTC.toInstant());
        }
        if(endDate != null) {
            LocalDate localDateEnd = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime endOfDayUTC = localDateEnd.plusDays(1).atStartOfDay(ZoneOffset.UTC);
            toDate = Date.from(endOfDayUTC.toInstant());
        }

        Criteria criteria = new Criteria();

        List<Criteria> andCriteria = new ArrayList<>();

        if (userName != null && !userName.isEmpty()) {
            andCriteria.add(Criteria.where("createdBy").regex(userName,"i"));
        }

        if (action != null && !action.isEmpty()) {
            andCriteria.add(Criteria.where("action").in(action));
        }

        if (fromDate != null) {
            andCriteria.add(Criteria.where("accessDate").gte(fromDate));
        }

        if (toDate != null) {
            andCriteria.add(Criteria.where("accessDate").lte(toDate));
        }

        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));
        }

        return criteria;
    }


    public void saveAudit(String userId, String userName, String userType, String email,  String action,  String changeLog, String type , String typeId, String systemIp) {

        AuditTrail auditTrail = new AuditTrail();
        auditTrail.setAccessDate(dateUtill.getNGDate());
        auditTrail.setAction(action);
        auditTrail.setChangeLog(changeLog);
        auditTrail.setCreatedBy(email);
        auditTrail.setUserName(userName);
        auditTrail.setUserType(userType);
        auditTrail.setUserId(userId);
        auditTrail.setType(type);
        auditTrail.setTypeId(typeId);
        auditTrail.setSystemIp(systemIp);
        auditTrail.setCreatedTime(LocalDateTime.now(ZoneId.of("UTC")));
        auditTrailRepository.save(auditTrail);
    }


}