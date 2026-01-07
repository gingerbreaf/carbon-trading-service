package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.Company;
import com.example.demo.entity.Request;
import com.example.demo.repository.CompanyRepository;
import com.example.demo.repository.RequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RequestService {
    
    @Autowired
    private RequestRepository requestRepository;
    
    @Autowired
    private CompanyRepository companyRepository;
    
    // Get all requests made BY the company
    public List<RequestResponse> getMyRequests(Long companyId) {
        List<Request> requests = requestRepository.findByRequestorCompanyIdOrderByRequestDateDesc(companyId);
        return requests.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    // Get all requests made TO the company
    public List<RequestResponse> getIncomingRequests(Long companyId) {
        List<Request> requests = requestRepository.findByTargetCompanyIdOrderByRequestDateDesc(companyId);
        return requests.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    // Create a new request
    @Transactional
    public RequestResponse createRequest(Long requestorCompanyId, CreateRequestDto dto) {
        // Validate companies exist
        Company requestorCompany = companyRepository.findById(requestorCompanyId)
                .orElseThrow(() -> new RuntimeException("Requestor company not found"));
        
        Company targetCompany = companyRepository.findById(dto.getTargetCompanyId())
                .orElseThrow(() -> new RuntimeException("Target company not found"));
        
        // Validate request type
        Request.RequestType requestType;
        try {
            requestType = Request.RequestType.valueOf(dto.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid request type. Must be BUY or SELL");
        }
        
        // Create request
        Request request = new Request();
        request.setRequestDate(LocalDateTime.now());
        request.setRequestorCompany(requestorCompany);
        request.setTargetCompany(targetCompany);
        request.setCarbonUnitPrice(dto.getPrice());
        request.setCarbonQuantity(dto.getQuantity());
        request.setRequestReason(dto.getReason());
        request.setRequestType(requestType);
        request.setStatus(Request.RequestStatus.PENDING);
        request.setViewed(false);
        
        request = requestRepository.save(request);
        
        return convertToResponse(request);
    }
    
    // Update an existing request
    @Transactional
    public RequestResponse updateRequest(Long requestId, Long companyId, UpdateRequestDto dto) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        
        // Verify the request belongs to the company
        if (!request.getRequestorCompany().getId().equals(companyId)) {
            throw new RuntimeException("You can only update your own requests");
        }
        
        // Can only update pending requests
        if (request.getStatus() != Request.RequestStatus.PENDING) {
            throw new RuntimeException("Cannot update a request that is not pending");
        }
        
        // Update fields if provided
        if (dto.getPrice() != null) {
            request.setCarbonUnitPrice(dto.getPrice());
        }
        if (dto.getQuantity() != null) {
            request.setCarbonQuantity(dto.getQuantity());
        }
        if (dto.getReason() != null) {
            request.setRequestReason(dto.getReason());
        }
        
        request = requestRepository.save(request);
        
        return convertToResponse(request);
    }
    
    // Delete a request
    @Transactional
    public void deleteRequest(Long requestId, Long companyId) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        
        // Verify the request belongs to the company
        if (!request.getRequestorCompany().getId().equals(companyId)) {
            throw new RuntimeException("You can only delete your own requests");
        }
        
        // Can only delete pending requests
        if (request.getStatus() != Request.RequestStatus.PENDING) {
            throw new RuntimeException("Cannot delete a request that is not pending");
        }
        
        requestRepository.delete(request);
    }
    
    // Accept or reject a request
    @Transactional
    public RequestResponse updateRequestStatus(Long requestId, Long companyId, StatusUpdateDto dto) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        
        // Verify the request is for this company
        if (!request.getTargetCompany().getId().equals(companyId)) {
            throw new RuntimeException("You can only update requests made to your company");
        }
        
        // Can only update pending requests
        if (request.getStatus() != Request.RequestStatus.PENDING) {
            throw new RuntimeException("Request is already processed");
        }
        
        Request.RequestStatus newStatus = Request.RequestStatus.valueOf(dto.getStatus());
        request.setStatus(newStatus);
        
        // If accepted, update balances
        if (newStatus == Request.RequestStatus.ACCEPTED) {
            processAcceptedRequest(request);
        }
        
        request = requestRepository.save(request);
        
        return convertToResponse(request);
    }
    
    // Bulk accept/reject requests
    @Transactional
    public List<RequestResponse> bulkUpdateStatus(Long companyId, BulkActionDto dto) {
        Request.RequestStatus newStatus = Request.RequestStatus.valueOf(dto.getStatus());
        
        List<Request> requests = requestRepository.findAllById(dto.getIds());
        
        for (Request request : requests) {
            // Verify the request is for this company
            if (!request.getTargetCompany().getId().equals(companyId)) {
                throw new RuntimeException("You can only update requests made to your company");
            }
            
            // Can only update pending requests
            if (request.getStatus() == Request.RequestStatus.PENDING) {
                request.setStatus(newStatus);
                
                // If accepted, update balances
                if (newStatus == Request.RequestStatus.ACCEPTED) {
                    processAcceptedRequest(request);
                }
            }
        }
        
        requests = requestRepository.saveAll(requests);
        
        return requests.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    // Get overdue requests
    public List<RequestResponse> getOverdueRequests(Long companyId) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
        List<Request> requests = requestRepository.findOverdueRequests(companyId, cutoffDate);
        
        return requests.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    // Helper method to process accepted request and update balances
    private void processAcceptedRequest(Request request) {
        Company requestor = request.getRequestorCompany();
        Company target = request.getTargetCompany();
        
        BigDecimal totalPrice = request.getCarbonUnitPrice()
                .multiply(BigDecimal.valueOf(request.getCarbonQuantity()));
        
        if (request.getRequestType() == Request.RequestType.BUY) {
            // Requestor wants to BUY from target
            // Requestor: loses cash, gains carbon
            // Target: gains cash, loses carbon
            
            // Validate target has enough carbon
            if (target.getCarbonBalance().compareTo(BigDecimal.valueOf(request.getCarbonQuantity())) < 0) {
                throw new RuntimeException("Target company does not have enough carbon credits");
            }
            
            // Validate requestor has enough cash
            if (requestor.getCashBalance().compareTo(totalPrice) < 0) {
                throw new RuntimeException("Requestor company does not have enough cash");
            }
            
            requestor.setCashBalance(requestor.getCashBalance().subtract(totalPrice));
            requestor.setCarbonBalance(requestor.getCarbonBalance().add(BigDecimal.valueOf(request.getCarbonQuantity())));
            
            target.setCashBalance(target.getCashBalance().add(totalPrice));
            target.setCarbonBalance(target.getCarbonBalance().subtract(BigDecimal.valueOf(request.getCarbonQuantity())));
            
        } else {
            // Requestor wants to SELL to target
            // Requestor: gains cash, loses carbon
            // Target: loses cash, gains carbon
            
            // Validate requestor has enough carbon
            if (requestor.getCarbonBalance().compareTo(BigDecimal.valueOf(request.getCarbonQuantity())) < 0) {
                throw new RuntimeException("Requestor company does not have enough carbon credits");
            }
            
            // Validate target has enough cash
            if (target.getCashBalance().compareTo(totalPrice) < 0) {
                throw new RuntimeException("Target company does not have enough cash");
            }
            
            requestor.setCashBalance(requestor.getCashBalance().add(totalPrice));
            requestor.setCarbonBalance(requestor.getCarbonBalance().subtract(BigDecimal.valueOf(request.getCarbonQuantity())));
            
            target.setCashBalance(target.getCashBalance().subtract(totalPrice));
            target.setCarbonBalance(target.getCarbonBalance().add(BigDecimal.valueOf(request.getCarbonQuantity())));
        }
        
        companyRepository.save(requestor);
        companyRepository.save(target);
    }
    
    // Helper method to convert entity to response DTO
    private RequestResponse convertToResponse(Request request) {
        boolean isOverdue = request.getStatus() == Request.RequestStatus.PENDING &&
                request.getRequestDate().isBefore(LocalDateTime.now().minusDays(7));
        
        return RequestResponse.builder()
                .id(request.getId())
                .requestDate(request.getRequestDate())
                .companyName(request.getTargetCompany().getCompanyName())
                .carbonUnitPrice(request.getCarbonUnitPrice())
                .carbonQuantity(request.getCarbonQuantity())
                .requestReason(request.getRequestReason())
                .requestType(request.getRequestType().name())
                .status(request.getStatus().name())
                .isOverdue(isOverdue)
                .requestorCompanyId(request.getRequestorCompany().getId())
                .targetCompanyId(request.getTargetCompany().getId())
                .build();
    }
}

