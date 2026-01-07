package com.example.demo.service;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.Company;
import com.example.demo.repository.CompanyRepository;
import com.example.demo.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AuthService {
    
    @Autowired
    private CompanyRepository companyRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if username already exists
        if (companyRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        // Check if company name already exists
        if (companyRepository.existsByCompanyName(request.getCompanyName())) {
            throw new RuntimeException("Company name already exists");
        }
        
        // Create new company
        Company company = new Company();
        company.setCompanyName(request.getCompanyName());
        company.setUsername(request.getUsername());
        company.setPassword(passwordEncoder.encode(request.getPassword()));
        company.setCarbonBalance(BigDecimal.ZERO);
        company.setCashBalance(BigDecimal.ZERO);
        company.setRole("ROLE_USER");
        
        company = companyRepository.save(company);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(company.getUsername(), company.getId());
        
        return new AuthResponse(token, company.getId(), company.getCompanyName(), company.getUsername());
    }
    
    public AuthResponse login(LoginRequest request) {
        // Authenticate user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        // Get company details
        Company company = companyRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Generate JWT token
        String token = jwtUtil.generateToken(company.getUsername(), company.getId());
        
        return new AuthResponse(token, company.getId(), company.getCompanyName(), company.getUsername());
    }
}

