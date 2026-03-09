package com.productcalculation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    private Long id;

    private String name;

    private double materials;
    private double extraMaterials;
    private double waste;

    private double salaryMain;
    private double salaryExtra;

    private double preparingCost;
    private double overhead;

    private int quantity;

}