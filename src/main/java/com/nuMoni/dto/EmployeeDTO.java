package com.nuMoni.dto;

import com.nuMoni.model.Employee;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
@Setter
@Getter
@NoArgsConstructor
public class EmployeeDTO {

    public String id;
    public String name;
    public String position;
    public String department;
    public String email;
    public String phone;
    public String shift;

    public Boolean loginAccess;
    public String roleName;
    public String password;

    public Date createdAt;

    public Date updatedAt;

    public EmployeeDTO(Employee employee) {
        this.id = employee.getId();
        this.name = employee.getName();
        this.position = employee.getPosition();
        this.department = employee.getDepartment();
        this.email = employee.getEmail();
        this.phone = employee.getPhone();
        this.shift = employee.getShift();
        this.loginAccess = employee.getLoginAccess();
        this.roleName = employee.getRoleName();
        this.createdAt = employee.getCreatedAt();
        this.updatedAt = employee.getUpdatedAt();
    }
}
