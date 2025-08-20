package com.nuMoni.services;

import com.nuMoni.config.Constants;
import com.nuMoni.dao.EmployeeRepository;
import com.nuMoni.dao.RoleRepository;
import com.nuMoni.dao.UserRepository;
import com.nuMoni.dto.EmployeeDTO;
import com.nuMoni.dto.PageDataDto;
import com.nuMoni.dto.EmployeeDTO;
import com.nuMoni.exception.ResourceNotFoundException;
import com.nuMoni.model.*;
import com.nuMoni.model.Employee;
import com.nuMoni.payload.response.MessageResponse;
import com.nuMoni.utils.DateUtill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EmployeeService {

    @Autowired
    EmployeeRepository employeeRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    DateUtill dateUtill;

    @Autowired
    AuditService auditService;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    PasswordEncoder encoder;


    public ResponseEntity<?> createEmployee(EmployeeDTO employeeDTO, String username) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        String userName = employeeDTO.getEmail();
        if (employeeRepository.existsByEmail(userName)) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.EMAIL_DUPLICATE));
        }

        if (employeeRepository.existsByPhone(employeeDTO.getPhone())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.PHONE_DUPLICATE));
        }

        if (userRepository.existsByUserName(userName)) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.EMAIL_DUPLICATE));
        }
        if (userRepository.existsByPhoneNumberAndUserType(employeeDTO.getPhone(), "NUMONI")) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.PHONE_DUPLICATE));
        }

        Employee employee = new Employee(employeeDTO);
        employee.setCreatedAt(dateUtill.getNGDate());
        employee.setUpdatedAt(dateUtill.getNGDate());
        employee = employeeRepository.save(employee);
        if (employee.getLoginAccess() == true) {
            updateLogin(employee);
        }
        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "CREATE","NuMoni Employee Created ", "NUMONI_USER", employee.getId(), null);
        return new ResponseEntity<>(new EmployeeDTO(employee), HttpStatus.OK);
    }

    public ResponseEntity<?> updateEmployee(EmployeeDTO employeeDTO, String username) {

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));

        /*String userName = employeeDTO.getEmail();
        if (employeeRepository.existsByEmail(userName)) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.EMAIL_DUPLICATE));
        }

        if (employeeRepository.existsByPhone(employeeDTO.getPhone())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.PHONE_DUPLICATE));
        }

        if (userRepository.existsByUserName(userName)) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.EMAIL_DUPLICATE));
        }
        if (userRepository.existsByPhoneNumberAndUserType(employeeDTO.getPhone(), "NUMONI")) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(Constants.PHONE_DUPLICATE));
        }*/
        Employee employee = null;
        Employee oldEmployee = null;
        if (employeeDTO.getId() != null) {
            Optional<Employee> empl = employeeRepository.findById(employeeDTO.getId());
            if (empl.isPresent()) {
                oldEmployee = empl.get();
                employee = new Employee(employeeDTO);
                employee.setPassword(empl.get().getPassword());
            } else {
                employee = new Employee(employeeDTO);
            }
        } else {
            employee = new Employee(employeeDTO);
        }
        employee.setUpdatedAt(dateUtill.getNGDate());
        employee = employeeRepository.save(employee);

        StringBuilder changeLog = new StringBuilder();

        if (oldEmployee.getName() != null && !oldEmployee.getName().isEmpty()) {
            if (!Objects.equals(oldEmployee.getName(), employeeDTO.getName())) {
                changeLog.append("NuMoni Employee name changed from ")
                        .append(oldEmployee.getName())
                        .append(" To ")
                        .append(employeeDTO.getName())
                        .append(".");
            }
        } else if (employeeDTO.getName() != null) {
            changeLog.append(" NuMoni Employee name set as ").append(employeeDTO.getName()).append(".");
        }

        if (oldEmployee.getPosition() != null && !oldEmployee.getPosition().isEmpty()) {
            if (!Objects.equals(oldEmployee.getPosition(), employeeDTO.getPosition())) {
                changeLog.append("NuMoni Employee position changed from ")
                        .append(oldEmployee.getPosition())
                        .append(" To ")
                        .append(employeeDTO.getPosition())
                        .append(".");
            }
        } else if (employeeDTO.getPosition() != null) {
            changeLog.append(" NuMoni Employee position set as ").append(employeeDTO.getPosition()).append(".");
        }

        if (oldEmployee.getDepartment() != null && !oldEmployee.getDepartment().isEmpty()) {
            if (!Objects.equals(oldEmployee.getDepartment(), employeeDTO.getDepartment())) {
                changeLog.append("NuMoni Employee department changed from ")
                        .append(oldEmployee.getDepartment())
                        .append(" To ")
                        .append(employeeDTO.getDepartment())
                        .append(".");
            }
        } else if (employeeDTO.getDepartment() != null) {
            changeLog.append(" NuMoni Employee department set as ").append(employeeDTO.getDepartment()).append(".");
        }

        if (oldEmployee.getEmail() != null && !oldEmployee.getEmail().isEmpty()) {
            if (!Objects.equals(oldEmployee.getEmail(), employeeDTO.getEmail())) {
                changeLog.append("NuMoni Employee email changed from ")
                        .append(oldEmployee.getEmail())
                        .append(" To ")
                        .append(employeeDTO.getEmail())
                        .append(".");
            }
        } else if (employeeDTO.getEmail() != null) {
            changeLog.append(" NuMoni Employee email set as ").append(employeeDTO.getEmail()).append(".");
        }

        if (oldEmployee.getPhone() != null && !oldEmployee.getPhone().isEmpty()) {
            if (!Objects.equals(oldEmployee.getPhone(), employeeDTO.getPhone())) {
                changeLog.append("NuMoni Employee phone changed from ")
                        .append(oldEmployee.getPhone())
                        .append(" To ")
                        .append(employeeDTO.getPhone())
                        .append(".");
            }
        } else if (employeeDTO.getPhone() != null) {
            changeLog.append(" NuMoni Employee phone set as ").append(employeeDTO.getPhone()).append(".");
        }

        if (oldEmployee.getShift() != null && !oldEmployee.getShift().isEmpty()) {
            if (!Objects.equals(oldEmployee.getShift(), employeeDTO.getShift())) {
                changeLog.append("NuMoni Employee shift changed from ")
                        .append(oldEmployee.getShift())
                        .append(" To ")
                        .append(employeeDTO.getShift())
                        .append(".");
            }
        } else if (employeeDTO.getShift() != null) {
            changeLog.append(" NuMoni Employee shift set as ").append(employeeDTO.getShift()).append(".");
        }
        if (oldEmployee.getLoginAccess() != null ) {
            if (!Objects.equals(oldEmployee.getLoginAccess(), employeeDTO.getLoginAccess())) {
                changeLog.append("NuMoni Employee loginAccess changed from ")
                        .append(oldEmployee.getLoginAccess())
                        .append(" To ")
                        .append(employeeDTO.getLoginAccess())
                        .append(".");
            }
        } else if (employeeDTO.getLoginAccess() != null) {
            changeLog.append(" NuMoni Employee loginAccess set as ").append(employeeDTO.getLoginAccess()).append(".");
        }

        if (oldEmployee.getRoleName() != null && !oldEmployee.getRoleName().isEmpty() ) {
            if (!Objects.equals(oldEmployee.getRoleName(), employeeDTO.getRoleName())) {
                changeLog.append("NuMoni Employee roleName changed from ")
                        .append(oldEmployee.getRoleName())
                        .append(" To ")
                        .append(employeeDTO.getRoleName())
                        .append(".");
            }
        } else if (employeeDTO.getRoleName() != null) {
            changeLog.append(" NuMoni Employee roleName set as ").append(employeeDTO.getRoleName()).append(".");
        }

        auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "UPDATE", changeLog.toString(), "NUMONI_USER", employee.getId(), null);

        return new ResponseEntity<>(new EmployeeDTO(employee), HttpStatus.OK);
    }

    private String auditText(Employee user){
        String auditText = "Name="+ user.getName()+", Email="+user.getEmail()+", PhoneNumber="+user.getPhone()+", Department = "+user.getDepartment() +
                ", Position = "+user.getPosition()+", Shift = "+user.getShift();
        if(user.getLoginAccess() != null){
            auditText = ", LoginAccess="+user.getLoginAccess();
        }
        if(user.getRoleName() != null){
            auditText = ", RoleName="+user.getRoleName();
        }
        return auditText;
    }

    public ResponseEntity<?> getEmployee(String id, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isPresent()) {
            EmployeeDTO result = new EmployeeDTO(employee.get());
            return new ResponseEntity<EmployeeDTO>(result, HttpStatus.OK);
        } else {
            return new ResponseEntity<EmployeeDTO>(HttpStatus.NOT_FOUND);
        }
    }

    public void deleteEmployee(String id, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isPresent()) {
            auditService.saveAudit(user.getId(), user.getUserName(), user.getUserType(), user.getEmail(), "DELETE","NuMoni Employee  ( Name : "+employee.get().name+") Deleted", "NUMONI_USER", employee.get().getId(), null);
            employeeRepository.delete(employee.get());
        } else {
            throw new RuntimeException();
        }
    }


    public ResponseEntity<?> getEmployeeList(String employeeName, String username, Pageable pageable) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Page<Employee> list = null;
        if (employeeName != null) {
            list = employeeRepository.findByName(employeeName, pageable);
        } else {
            list = employeeRepository.findAll(pageable);
        }
        if (list != null) {
            List<EmployeeDTO> result = list.toList().stream().map(data -> {
                EmployeeDTO EmployeeDTO = new EmployeeDTO(data);
                return EmployeeDTO;
            }).collect(Collectors.toList());
            PageDataDto<EmployeeDTO> pageData = new PageDataDto(result, list);
            return new ResponseEntity<PageDataDto<EmployeeDTO>>(pageData, HttpStatus.OK);
        } else {
            return new ResponseEntity<EmployeeDTO>(HttpStatus.NOT_FOUND);
        }
    }


    public ResponseEntity<?> getFilterEmployeeList(String employeeName, String username) {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Pageable pageable = PageRequest.of(0, 100);

        List<Employee> list = null;
        if (employeeName != null) {
            list = employeeRepository.findByNameWithOutPage(employeeName);
        } else {
            list = employeeRepository.findByNameWithOutpage(employeeName, pageable);
        }
        if (list != null) {
            List<EmployeeDTO> result = list.stream().map(data -> {
                EmployeeDTO EmployeeDTO = new EmployeeDTO(data);
                return EmployeeDTO;
            }).collect(Collectors.toList());

            return new ResponseEntity<List<EmployeeDTO>>(result, HttpStatus.OK);
        } else {
            return new ResponseEntity<EmployeeDTO>(HttpStatus.NOT_FOUND);
        }
    }

    public void updateLogin(Employee employee) {
        if (userRepository.existsByUserName(employee.getEmail())) {
            log.info("Already created {} {}{}");
        }else {
            User user = new User();
            user.setName(employee.getName());
            user.setUserName(employee.getEmail());
            user.setEmail(employee.getEmail());
            user.setStatus(Constants.ACTIVE_STATUS);
            if (employee.getPassword() != null) {
                user.setPassword(encoder.encode(employee.password));
            } else {
                user.setPassword(encoder.encode("changeme"));
            }
            Set<Role> roles = new HashSet<>();
            Role userRole = roleRepository.findByName(employee.getRoleName())
                    .orElseThrow(() -> new RuntimeException(Constants.ROLE_NOT_FOUND));
            roles.add(userRole);
            user.setRoles(roles);
            user.setUserType("NUMONI");
             userRepository.save(user);
        }
    }
}
