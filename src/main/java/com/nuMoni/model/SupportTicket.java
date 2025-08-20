package com.nuMoni.model;

import com.nuMoni.dto.SupportTicketDTO;
import com.nuMoni.utils.DateUtill;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "support_ticket")
public class SupportTicket {

    @Id
    private String id;

    private String userId;

    private String name;

    private String userType;

    private String category;

    private String description;

    private String employeeName;

    private String employeeId;

    private String status;

    private String remarks;

    private Date closingDate;

    private Date raiseDate;

    private Date createAt;

    private Date updateAt;

    public SupportTicket(SupportTicketDTO supportTicket) {
        DateUtill dateUtill = new DateUtill();
        this.id = supportTicket.getId();
        this.userId = supportTicket.getUserId();
        this.name = supportTicket.getName();
        this.userType = supportTicket.getUserType();
        this.category = supportTicket.getCategory();
        this.employeeName = supportTicket.getEmployeeName();
        this.employeeId = supportTicket.getEmployeeId();
        this.description = supportTicket.getDescription();
        this.status = supportTicket.getStatus();
        this.remarks = supportTicket.getRemarks();
        this.closingDate = dateUtill.getStringTODateWk(supportTicket.getClosingDate());
        this.raiseDate = dateUtill.getStringTODateWk(supportTicket.getRaiseDate());
        this.createAt = supportTicket.getCreateAt();
        this.updateAt = supportTicket.getUpdateAt();
    }
}
