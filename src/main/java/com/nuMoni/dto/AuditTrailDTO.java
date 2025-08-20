package com.nuMoni.dto;

import com.nuMoni.model.AuditTrail;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class AuditTrailDTO {


    @Id
    private String id;

    private String userId;

    private String userName;

    private String userType;

    private String changeLog;

    private String createdBy; //email as createdBy

    private String typeId;

    private String type;

    private String action;

    private Date accessDate;

    private String systemIp;

    private LocalDateTime createdTime;

    public AuditTrailDTO(AuditTrail auditTrail) {
        this.id = auditTrail.getId();
        this.userId = auditTrail.getUserId();
        this.userName = auditTrail.getUserName();
        this.userType = auditTrail.getUserType();
        this.createdBy = auditTrail.getCreatedBy();
        this.typeId = auditTrail.getTypeId();
        this.type = auditTrail.getType();
        this.action = auditTrail.getAction();
        this.changeLog = auditTrail.getChangeLog();
        this.accessDate = auditTrail.getAccessDate();
        this.systemIp = auditTrail.getSystemIp();
        this.createdTime = auditTrail.getCreatedTime();
    }
}
