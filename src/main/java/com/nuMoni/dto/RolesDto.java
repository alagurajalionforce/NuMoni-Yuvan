package com.nuMoni.dto;

import com.nuMoni.model.Role;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@NoArgsConstructor
public class RolesDto {

    private String id;

    private String name;

    public RolesDto(Role model) {

        this.id = model.getId();
        this.name = model.getName();
    }


}
