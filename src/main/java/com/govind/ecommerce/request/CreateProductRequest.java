package com.govind.ecommerce.request;

import lombok.Data;

import java.util.List;

@Data
public class CreateProductRequest {
    private String title;
    private String description;
    private Integer mrpPrice;
    private Integer sellingPrice;
    private String color;
    private List<String> images;
    private  String category;
    private Integer quantity;
    private String category2;
    private String category3;
    private String sizes;

}
