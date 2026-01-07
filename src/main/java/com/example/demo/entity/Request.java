package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Request {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDateTime requestDate;
    
    // The company that created this request
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requestor_company_id", nullable = false)
    private Company requestorCompany;
    
    // The company that receives this request
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_company_id", nullable = false)
    private Company targetCompany;
    
    @Column(nullable = false)
    private BigDecimal carbonUnitPrice;
    
    @Column(nullable = false)
    private Integer carbonQuantity;
    
    @Column(nullable = false, length = 500)
    private String requestReason;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestType requestType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.PENDING;
    
    @Column
    private Boolean viewed = false;
    
    public enum RequestType {
        BUY, SELL
    }
    
    public enum RequestStatus {
        PENDING, ACCEPTED, REJECTED
    }
}

