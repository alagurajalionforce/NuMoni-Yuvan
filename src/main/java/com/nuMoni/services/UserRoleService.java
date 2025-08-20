package com.nuMoni.services;

import com.nuMoni.dao.ModulePrivilegeMappingRepository;
import com.nuMoni.dao.ModulesRepository;
import com.nuMoni.dao.RoleRepository;
import com.nuMoni.dto.ModulePrivilegeMappingDto;
import com.nuMoni.dto.ModulesDto;
import com.nuMoni.dto.RolesDto;
import com.nuMoni.exception.ResourceNotFoundException;
import com.nuMoni.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserRoleService {


    @Autowired
    RoleRepository roleRepository;

    @Autowired
    ModulesRepository modulesRepository;

    @Autowired
    ModulePrivilegeMappingRepository modulePrivilegeMappingRepository;

    @Autowired
    MongoTemplate mongoTemplate;


    /* Roles */
    public ResponseEntity<?> saveRole(RolesDto dto) {
        Optional<Role> existingRole = roleRepository.findByName(dto.getName());
        if (!existingRole.isPresent()) {
            Role model = new Role(dto);
            roleRepository.save(model);
            return new ResponseEntity<Status>(new Status("200", "Roles saved successfully!!!"), HttpStatus.OK);
        }
        return ResponseEntity.badRequest().body("Role already exist");
    }

    public ResponseEntity<?> getAllRoles() {
        List<Role> role = roleRepository.findAll();
        return new ResponseEntity<List<Role>>(role, HttpStatus.OK);
    }

    public ResponseEntity<?> deleteRole(String roleId) {
        Optional<Role> existingRole = roleRepository.findById(roleId);
        if (existingRole.isPresent()) {
            roleRepository.deleteById(roleId);
            return new ResponseEntity<Status>(new Status("200", "Roles deleted successfully!!!"), HttpStatus.OK);
        }
        return ResponseEntity.badRequest().body("Role doesn't exist");
    }

    /* Modules */
    public ResponseEntity<?> saveModule(ModulesDto dto) {
        Optional<Modules> existingModule = modulesRepository.findByName(dto.getModuleName());
        if (!existingModule.isPresent()) {
            Modules model = new Modules(dto);
            modulesRepository.save(model);
            return new ResponseEntity<Status>(new Status("200", "Modules saved successfully!!!"), HttpStatus.OK);
        }
        return ResponseEntity.badRequest().body("Modules already exist");
    }

    public ResponseEntity<?> getAllModules() {
        List<Modules> module = modulesRepository.findAll();
        List<ModulesDto> dto = module.stream().map(val -> new ModulesDto(val)).collect(Collectors.toList());
        return new ResponseEntity<List<ModulesDto>>(dto, HttpStatus.OK);
    }

    public ResponseEntity<?> deleteModule(String moduleId) {
        Optional<Modules> existingModule = modulesRepository.findById(moduleId);
        if (existingModule.isPresent()) {
            modulesRepository.deleteById(moduleId);
            return new ResponseEntity<Status>(new Status("200", "Module deleted successfully!!!"), HttpStatus.OK);
        }
        return ResponseEntity.badRequest().body("Module doesn't exist");
    }


    /* Module Privilege Mapping */
    public ResponseEntity<?> saveModulePrivilegeMapping(List<ModulePrivilegeMappingDto> dtos) {

        List<ModulePrivilegeMapping> mappingsToSave = new ArrayList<>();

        for (ModulePrivilegeMappingDto dto : dtos) {

            try {
                Optional<ModulePrivilegeMapping> existingMapping = modulePrivilegeMappingRepository.findByRoleIdAndModuleId(dto.getRoleId(), dto.getModuleId());
                if (existingMapping.isPresent()) {
                    ModulePrivilegeMapping model = existingMapping.get();
                    model.setPrivilegeCreate(dto.getPrivilegeCreate());
                    model.setPrivilegeView(dto.getPrivilegeView());
                    model.setPrivilegeUpdate(dto.getPrivilegeUpdate());
                    model.setPrivilegeDelete(dto.getPrivilegeDelete());
                    mappingsToSave.add(model);
                } else {
                    ModulePrivilegeMapping model = new ModulePrivilegeMapping(dto);
                    mappingsToSave.add(model);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        }

        modulePrivilegeMappingRepository.saveAll(mappingsToSave);
        return new ResponseEntity<>(new Status("200", "ModulePrivilegeMappings saved successfully!!!"), HttpStatus.OK);
    }

    public ResponseEntity<?> getModulePrivileges(String roleId, String roleName, String moduleId, String moduleName) {



        Query query = new Query();
        query.addCriteria(getMatch(roleId, roleName, moduleId, moduleName));

        List<ModulePrivilegeMapping> list = mongoTemplate.find(query, ModulePrivilegeMapping.class);

        List<ModulePrivilegeMappingDto> dto = list.stream()
                     .map(ModulePrivilegeMappingDto::new).collect(Collectors.toList());

        return new ResponseEntity<List<ModulePrivilegeMappingDto>>(dto, HttpStatus.OK);

    }

    public ResponseEntity<?> getModulePrivilegesById(String id) {
        Optional<ModulePrivilegeMapping> existingMapping = modulePrivilegeMappingRepository.findById(id);
        if (existingMapping.isPresent()) {
            ModulePrivilegeMappingDto dto = new ModulePrivilegeMappingDto(existingMapping.get());
            return new ResponseEntity<ModulePrivilegeMappingDto>(dto, HttpStatus.OK);
        }
        return ResponseEntity.badRequest().body("A mapping with the given id doesn't exists");

    }






    private Criteria getMatch(String roleId, String roleName, String moduleId, String moduleName) {


        Criteria criteria = new Criteria();

        List<Criteria> andCriteria = new ArrayList<>();

        if (roleId != null && !roleId.isEmpty()) {
            andCriteria.add(Criteria.where("roleId").is(roleId));
        }

        if (moduleId != null && !moduleId.isEmpty()) {
            andCriteria.add(Criteria.where("moduleId").is(moduleId));
        }

        if (roleName != null) {
            andCriteria.add(Criteria.where("roleName").is(roleName));
        }

        if (moduleName != null) {
            andCriteria.add(Criteria.where("moduleName").gte(moduleName));
        }


        // Combine all conditions with AND
        if (!andCriteria.isEmpty()) {
            criteria = new Criteria().andOperator(andCriteria.toArray(new Criteria[0]));

        }

        return criteria;
    }

}
