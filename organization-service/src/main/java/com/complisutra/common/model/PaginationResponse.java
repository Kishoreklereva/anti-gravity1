package com.complisutra.common.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaginationResponse<T> {
    private int pageNo;
    private int pageSize;
    private long totalRecords;
    private int totalPages;
    private T data;
}
