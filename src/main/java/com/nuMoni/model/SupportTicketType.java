package com.nuMoni.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "support_ticket_type")
public class SupportTicketType {


    @Id
    private String id;

    private String userType;

    private String name;



}
