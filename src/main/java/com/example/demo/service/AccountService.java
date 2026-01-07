package com.example.demo.service;

import com.example.demo.dto.BalanceResponse;
import com.example.demo.entity.Company;
import com.example.demo.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccountService {
    
    @Autowired
    private CompanyRepository companyRepository;
    
    public BalanceResponse getBalance(Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        
        return new BalanceResponse(
                company.getCompanyName(),
                company.getCarbonBalance(),
                company.getCashBalance()
        );
    }
}

