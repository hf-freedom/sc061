package com.ems.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Asset {
    private String id;
    private String assetNo;
    private String name;
    private String category;
    private String brand;
    private String model;
    private String specification;
    private BigDecimal value;
    private LocalDate purchaseDate;
    private String serialNumber;

    private AssetStatus status;
    private String employeeId;
    private LocalDate assignDate;
    private LocalDate expectedReturnDate;
    private LocalDate actualReturnDate;

    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum AssetStatus {
        AVAILABLE,
        ASSIGNED,
        REPAIRING,
        SCRAPPED,
        LOST
    }
}
