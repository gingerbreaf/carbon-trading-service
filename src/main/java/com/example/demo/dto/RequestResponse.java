package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestResponse {
    private Long id;
    private LocalDateTime requestDate;
    private String companyName;
    private BigDecimal carbonUnitPrice;
    private Integer carbonQuantity;
    private String requestReason;
    private String requestType;
    private String status;
    private Boolean isOverdue;
    private Long requestorCompanyId;
    private Long targetCompanyId;
}

