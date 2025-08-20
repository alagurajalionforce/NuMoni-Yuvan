package com.nuMoni.controller;

import com.nuMoni.dao.UserRepository;
import com.nuMoni.dto.EmployeeDTO;
import com.nuMoni.model.Status;
import com.nuMoni.services.EmployeeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/app")
@Tag(name = "EmployeeController", description = "numoni employee related operation")
public class EmployeeController {

    @Autowired
    EmployeeService employeeService;


    @Autowired
    UserRepository userRepository;


    @PostMapping("/employee")
    public ResponseEntity<?> createEmployee(@RequestBody EmployeeDTO employee) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return employeeService.createEmployee(employee, userDetails.getUsername());
    }

    @PutMapping("/employee")
    public ResponseEntity<?> updateEmployee(@RequestBody EmployeeDTO employeeDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return employeeService.updateEmployee(employeeDTO, userDetails.getUsername());
    }

    @GetMapping("/employee/{id}")
    public ResponseEntity<?> getEmployee(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return employeeService.getEmployee(id, userDetails.getUsername());
    }

    @DeleteMapping("/employee/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        employeeService.deleteEmployee(id, userDetails.getUsername());
        return new ResponseEntity<Status>(new Status("200", "SuccessFully deleted"), HttpStatus.OK);
    }

    @GetMapping("/getEmployeeList")
    public ResponseEntity<?> getEmployeeList(Pageable pageable, @RequestParam(value = "employeeName", required = false) String employeeName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return employeeService.getEmployeeList(employeeName, userDetails.getUsername(), pageable);
    }

    @GetMapping("/getDropDownEmployeeList")
    public ResponseEntity<?> getDropDownEmployeeList(@RequestParam(value = "employeeName", required = false) String employeeName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return employeeService.getFilterEmployeeList(employeeName, userDetails.getUsername());
    }


}
