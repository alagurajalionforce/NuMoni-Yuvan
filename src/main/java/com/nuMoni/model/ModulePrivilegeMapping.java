package com.nuMoni.model;

import com.nuMoni.dto.ModulePrivilegeMappingDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "module_privilege_mapping")
public class ModulePrivilegeMapping {


    @Id
    private String id;

    private String roleId;

    private String roleName;

    private String moduleId;

    private String moduleName;

    private Boolean privilegeCreate;

    private Boolean privilegeUpdate;

    private Boolean privilegeDelete;

    private Boolean privilegeView;



    public ModulePrivilegeMapping(ModulePrivilegeMappingDto dto) {
        this.id = dto.getId();
        this.roleId = dto.getRoleId();
        this.roleName = dto.getRoleName();
        this.moduleId = dto.getModuleId();
        this.moduleName = dto.getModuleName();
        this.privilegeCreate = dto.getPrivilegeCreate();
        this.privilegeView = dto.getPrivilegeView();
        this.privilegeUpdate = dto.getPrivilegeUpdate();
        this.privilegeDelete = dto.getPrivilegeDelete();


    }
}
