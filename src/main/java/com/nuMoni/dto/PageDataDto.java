package com.nuMoni.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class PageDataDto<T> {


    private Integer totalPages;

    private Long totalRows;

    private Integer currentPage;

    private List<T> pageData;


    public PageDataDto (List<T> pageDto, Page pageData)
    {
        this.totalPages = pageData.getTotalPages();
        this.totalRows = pageData.getTotalElements();
        this.currentPage = pageData.getNumber();
        this.pageData = pageDto;
    }

    public PageDataDto (List<T> pageDto, Pageable pageData, Page pageData1)
    {
        this.totalPages = pageData1.getTotalPages();
        this.totalRows = (long) pageDto.size();
        this.currentPage = pageData.getPageNumber();
        this.pageData = pageDto;
    }

    public PageDataDto (Integer totalPages,Integer totalRows, Integer currentPage, List<T> pageDto )
    {
        this.totalPages = totalPages;
        this.totalRows = (long) totalRows;
        this.currentPage = currentPage;
        this.pageData = pageDto;
    }
}
