package com.nuMoni.controller;

import com.nuMoni.dao.UserRepository;
import com.nuMoni.dto.ModulePrivilegeMappingDto;
import com.nuMoni.dto.ModulesDto;
import com.nuMoni.dto.RolesDto;
import com.nuMoni.model.User;
import com.nuMoni.services.UserRoleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/app")
@Tag(name = "UserRoleController", description = "numoni user role management")
public class UserRoleController {


    
    @Autowired
    UserRoleService userRoleService;


    @Autowired
    UserRepository userRepository;

    /* Roles */
    @PostMapping("/saveRole")
    public ResponseEntity<?> saveRole(@RequestBody RolesDto dto, Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user != null)
            return userRoleService.saveRole(dto);

        else
            return ResponseEntity.badRequest().body("User not found");
    }

    @GetMapping("/getAllRoles")
    public ResponseEntity<?> getAllRoles(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user != null)
            return userRoleService.getAllRoles();

        else
            return ResponseEntity.badRequest().body("User not found");
    }

    @DeleteMapping("/deleteRole")
    public ResponseEntity<?> deleteRole(@RequestParam("roleId") String roleId, Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user != null)
            return userRoleService.deleteRole(roleId);

        else
            return ResponseEntity.badRequest().body("User not found");
    }

    /* Modules */
    @PostMapping("/saveModule")
    public ResponseEntity<?> saveModule(@RequestBody ModulesDto dto, Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user != null)
            return userRoleService.saveModule(dto);

        else
            return ResponseEntity.badRequest().body("User not found");
    }

    @GetMapping("/getAllModules")
    public ResponseEntity<?> getAllModules(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user != null)
            return userRoleService.getAllModules();
        else
            return ResponseEntity.badRequest().body("User not found");
    }

    @DeleteMapping("/deleteModule")
    public ResponseEntity<?> deleteModule(@RequestParam("moduleId") String moduleId, Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user != null)
            return userRoleService.deleteModule(moduleId);
        else
            return ResponseEntity.badRequest().body("User not found");
    }


    /* Module Privilege Mapping */
    @PostMapping("/saveModulePrivilegeMapping")
    public ResponseEntity<?> saveModulePrivilegeMapping(@RequestBody List<ModulePrivilegeMappingDto> dtos,
                                                        Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user != null)
            return userRoleService.saveModulePrivilegeMapping(dtos);

        else
            return ResponseEntity.badRequest().body("User not found");
    }

    @GetMapping("/getModulePrivileges")
    public ResponseEntity<?> getModulePrivileges(@RequestParam(value = "roleId", required = false) String roleId,
                                                         @RequestParam(value = "moduleId", required = false) String moduleId,
                                                         @RequestParam(value = "moduleName", required = false) String moduleName,
                                                         @RequestParam(value = "roleName", required = false) String roleName, Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user != null)
            return userRoleService.getModulePrivileges(roleId, roleName,  moduleId, moduleName);
        else
            return ResponseEntity.badRequest().body("User not found");
    }

    @GetMapping("/getModulePrivilegesById/{id}")
    public ResponseEntity<?> getModulePrivilegesById(@PathVariable String id, Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUserName(userPrincipal.getUsername());
        if (user != null)
            return userRoleService.getModulePrivilegesById(id);
        else
            return ResponseEntity.badRequest().body("User not found");
    }
}
