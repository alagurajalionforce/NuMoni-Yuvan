package com.nuMoni.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "bank_details")
public class BankName {

    @Id
    private String id;

    private String bankname;

    private String bankcode;

    private String transfercode;

    @CreatedDate
    private Date createdDt;
}
