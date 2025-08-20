package com.nuMoni.services;

import com.nuMoni.dao.CategoryRepository;
import com.nuMoni.model.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommonService {

    @Autowired
    CategoryRepository categoryRepository;

    public  void createCategory(Category category){
        categoryRepository.save(category);
    }

    public List<Category> categoryList(){
        return categoryRepository.findAll();
    }

}
