package com.nuMoni.model;

import com.nuMoni.dto.ModulesDto;
import com.nuMoni.dto.RolesDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "modules")
public class Modules {

    @Id
    private String id;

    private String name;

    public Modules(ModulesDto dto) {
        this.id = dto.getId();
        this.name = dto.getModuleName();
    }
}
