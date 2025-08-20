package com.nuMoni.dao;

import com.nuMoni.model.Employee;
import com.nuMoni.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends MongoRepository<Employee,String> {


    @Query("{ name: { $regex: ?0 , $options: 'i' } } ")
    Page<Employee> findByName(String name, Pageable pageable);

    @Query("{ name: { $regex: ?0 , $options: 'i' } } ")
    List<Employee> findByNameWithOutpage(String name, Pageable pageable);


    @Query("{ name: { $regex: ?0 , $options: 'i' } } ")
    List<Employee> findByNameWithOutPage(String name);

    Boolean existsByEmail(String email);

    Boolean existsByPhone(String phone);

}
