package com.nuMoni.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Date;


@Getter
@Setter
@NoArgsConstructor
@Document(collection = "audit_trail")
public class AuditTrail {



    @Id
    private String id;

    private String userId;

    private String userName;

    private String userType;

    private String createdBy; //email as createdBy

    private String typeId;

    private String type;

    private String action;

    private String changeLog;

    private Date accessDate;

    private String systemIp;

    private LocalDateTime createdTime;


}
