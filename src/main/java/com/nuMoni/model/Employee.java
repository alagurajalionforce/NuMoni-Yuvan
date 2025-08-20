package com.nuMoni.model;

import com.nuMoni.dto.EmployeeDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "employee")
public class Employee {

    @Id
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

    public Employee(EmployeeDTO employee) {
        this.id = employee.getId();
        this.name = employee.getName();
        this.position = employee.getPosition();
        this.department = employee.getDepartment();
        this.email = employee.getEmail();
        this.phone = employee.getPhone();
        this.shift = employee.getShift();
        this.loginAccess = employee.getLoginAccess();
        this.roleName = employee.getRoleName();
        this.password = employee.getPassword();
        this.shift = employee.getShift();
        this.shift = employee.getShift();
        this.createdAt = employee.getCreatedAt();
        this.updatedAt = employee.getUpdatedAt();
    }
}
