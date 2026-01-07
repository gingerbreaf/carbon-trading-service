package com.example.demo.controller;

import com.example.demo.dto.BalanceResponse;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/account")
public class AccountController {
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        
        BalanceResponse response = accountService.getBalance(companyId);
        return ResponseEntity.ok(response);
    }
}

