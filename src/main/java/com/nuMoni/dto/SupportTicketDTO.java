package com.nuMoni.dto;

import com.nuMoni.model.SupportImage;
import com.nuMoni.model.SupportTicket;
import com.nuMoni.utils.DateUtill;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
public class SupportTicketDTO {


    private String id;

    private String userId;

    private String name;

    private String userType;

    private String category;

    private String description;

    private String employeeName;

    private String employeeId;

    private String closingDate;

    private String raiseDate;

    private String status;

    private String remarks;

    private Date createAt;

    private Date updateAt;

   private List<SupportImageDTO> imagepath ;



    public SupportTicketDTO(SupportTicket supportTicket) {
        DateUtill dateUtill = new DateUtill();
        this.id = supportTicket.getId();
        this.userId = supportTicket.getUserId();
        this.name = supportTicket.getName();
        this.userType = supportTicket.getUserType();
        this.category = supportTicket.getCategory();
        this.description = supportTicket.getDescription();
        this.employeeName = supportTicket.getEmployeeName();
        this.employeeId = supportTicket.getEmployeeId();
        this.status = supportTicket.getStatus();
        this.remarks = supportTicket.getRemarks();
        this.closingDate = dateUtill.getDateTOStringWk(supportTicket.getClosingDate());
        this.raiseDate = dateUtill.getDateTOStringWk(supportTicket.getRaiseDate());
        this.createAt = supportTicket.getCreateAt();
        this.updateAt = supportTicket.getUpdateAt();


    }
}
