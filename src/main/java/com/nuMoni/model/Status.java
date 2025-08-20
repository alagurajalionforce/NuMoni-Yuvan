package com.nuMoni.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Status {


    private String code;
    private String message;

    public Status(String message) {
        this.message = message;
    }

    public Status(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
