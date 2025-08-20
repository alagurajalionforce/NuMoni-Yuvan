package com.nuMoni.dto;

import com.nuMoni.model.ModulePrivilegeMapping;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class ModulePrivilegeMappingDto {
	

    private String id;

    private String roleId;

    private String roleName;

    private String moduleId;

    private String moduleName;

    private Boolean privilegeCreate;

    private Boolean privilegeUpdate;

    private Boolean privilegeDelete;

    private Boolean privilegeView;


    public ModulePrivilegeMappingDto(ModulePrivilegeMapping model) {
        this.id = model.getId();
        this.roleId = model.getRoleId();
        this.roleName = model.getRoleName();
        this.moduleId = model.getModuleId();
        this.moduleName = model.getModuleName();
        this.privilegeCreate = model.getPrivilegeCreate();
        this.privilegeView = model.getPrivilegeView();
        this.privilegeUpdate = model.getPrivilegeUpdate();
        this.privilegeDelete = model.getPrivilegeDelete();
    }
}
