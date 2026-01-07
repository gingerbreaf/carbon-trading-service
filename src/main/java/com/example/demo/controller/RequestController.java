package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/requests")
public class RequestController {
    
    @Autowired
    private RequestService requestService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // Get all requests made BY this company
    @GetMapping("/my")
    public ResponseEntity<List<RequestResponse>> getMyRequests(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        
        List<RequestResponse> requests = requestService.getMyRequests(companyId);
        return ResponseEntity.ok(requests);
    }
    
    // Get all requests made TO this company
    @GetMapping("/incoming")
    public ResponseEntity<List<RequestResponse>> getIncomingRequests(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        
        List<RequestResponse> requests = requestService.getIncomingRequests(companyId);
        return ResponseEntity.ok(requests);
    }
    
    // Create a new request
    @PostMapping("/new")
    public ResponseEntity<RequestResponse> createRequest(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CreateRequestDto dto) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        
        RequestResponse response = requestService.createRequest(companyId, dto);
        return ResponseEntity.ok(response);
    }
    
    // Update an existing request
    @PutMapping("/{id}")
    public ResponseEntity<RequestResponse> updateRequest(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody UpdateRequestDto dto) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        
        RequestResponse response = requestService.updateRequest(id, companyId, dto);
        return ResponseEntity.ok(response);
    }
    
    // Delete a request
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        
        requestService.deleteRequest(id, companyId);
        return ResponseEntity.noContent().build();
    }
    
    // Accept or reject a request
    @PatchMapping("/{id}/status")
    public ResponseEntity<RequestResponse> updateRequestStatus(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody StatusUpdateDto dto) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        
        RequestResponse response = requestService.updateRequestStatus(id, companyId, dto);
        return ResponseEntity.ok(response);
    }
    
    // Bulk accept/reject requests
    @PostMapping("/bulk-action")
    public ResponseEntity<List<RequestResponse>> bulkAction(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody BulkActionDto dto) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        
        List<RequestResponse> responses = requestService.bulkUpdateStatus(companyId, dto);
        return ResponseEntity.ok(responses);
    }
    
    // Get overdue requests (alerts)
    @GetMapping("/alerts")
    public ResponseEntity<List<RequestResponse>> getAlerts(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long companyId = jwtUtil.extractCompanyId(token);
        
        List<RequestResponse> overdueRequests = requestService.getOverdueRequests(companyId);
        return ResponseEntity.ok(overdueRequests);
    }
}

