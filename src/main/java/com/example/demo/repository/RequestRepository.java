package com.example.demo.repository;

import com.example.demo.entity.Request;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {
    
    // Find all requests made BY a specific company
    List<Request> findByRequestorCompanyIdOrderByRequestDateDesc(Long requestorCompanyId);
    
    // Find all requests made TO a specific company
    List<Request> findByTargetCompanyIdOrderByRequestDateDesc(Long targetCompanyId);
    
    // Find overdue requests (>7 days old and still pending)
    @Query("SELECT r FROM Request r WHERE r.targetCompany.id = :targetCompanyId " +
           "AND r.status = 'PENDING' AND r.requestDate < :cutoffDate")
    List<Request> findOverdueRequests(@Param("targetCompanyId") Long targetCompanyId, 
                                      @Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Find pending requests for a company
    List<Request> findByTargetCompanyIdAndStatus(Long targetCompanyId, Request.RequestStatus status);
}

