package com.nuMoni.dao;

import com.nuMoni.model.ModulePrivilegeMapping;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ModulePrivilegeMappingRepository extends MongoRepository<ModulePrivilegeMapping,String> {


Optional<ModulePrivilegeMapping> findByRoleIdAndModuleId(String roleId, String moduleId);
}
