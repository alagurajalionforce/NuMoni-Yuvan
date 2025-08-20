package com.nuMoni.dto;

import com.nuMoni.model.Modules;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@NoArgsConstructor
public class ModulesDto {

    private String id;

    private String moduleName;

    public ModulesDto(Modules model) {
        this.id = model.getId();
        this.moduleName = model.getName();
    }


}
