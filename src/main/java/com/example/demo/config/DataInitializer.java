package com.example.demo.config;

import com.example.demo.entity.Company;
import com.example.demo.entity.Request;
import com.example.demo.repository.CompanyRepository;
import com.example.demo.repository.RequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private CompanyRepository companyRepository;
    
    @Autowired
    private RequestRepository requestRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Create sample companies
        Company dbs = new Company();
        dbs.setCompanyName("DBS Bank");
        dbs.setUsername("dbs");
        dbs.setPassword(passwordEncoder.encode("password123"));
        dbs.setCarbonBalance(new BigDecimal("5000"));
        dbs.setCashBalance(new BigDecimal("100000"));
        dbs.setRole("ROLE_USER");
        
        Company tesla = new Company();
        tesla.setCompanyName("Tesla Inc");
        tesla.setUsername("tesla");
        tesla.setPassword(passwordEncoder.encode("password123"));
        tesla.setCarbonBalance(new BigDecimal("3000"));
        tesla.setCashBalance(new BigDecimal("250000"));
        tesla.setRole("ROLE_USER");
        
        Company microsoft = new Company();
        microsoft.setCompanyName("Microsoft Corp");
        microsoft.setUsername("microsoft");
        microsoft.setPassword(passwordEncoder.encode("password123"));
        microsoft.setCarbonBalance(new BigDecimal("7500"));
        microsoft.setCashBalance(new BigDecimal("500000"));
        microsoft.setRole("ROLE_USER");
        
        Company apple = new Company();
        apple.setCompanyName("Apple Inc");
        apple.setUsername("apple");
        apple.setPassword(passwordEncoder.encode("password123"));
        apple.setCarbonBalance(new BigDecimal("4200"));
        apple.setCashBalance(new BigDecimal("350000"));
        apple.setRole("ROLE_USER");
        
        Company amazon = new Company();
        amazon.setCompanyName("Amazon");
        amazon.setUsername("amazon");
        amazon.setPassword(passwordEncoder.encode("password123"));
        amazon.setCarbonBalance(new BigDecimal("6000"));
        amazon.setCashBalance(new BigDecimal("400000"));
        amazon.setRole("ROLE_USER");
        
        companyRepository.saveAll(Arrays.asList(dbs, tesla, microsoft, apple, amazon));
        
        // Create sample requests
        // Request 1: Tesla wants to BUY from DBS
        Request request1 = new Request();
        request1.setRequestDate(LocalDateTime.now().minusDays(2));
        request1.setRequestorCompany(tesla);
        request1.setTargetCompany(dbs);
        request1.setCarbonUnitPrice(new BigDecimal("55.00"));
        request1.setCarbonQuantity(200);
        request1.setRequestReason("Need carbon credits for quarterly offset");
        request1.setRequestType(Request.RequestType.BUY);
        request1.setStatus(Request.RequestStatus.PENDING);
        request1.setViewed(false);
        
        // Request 2: Microsoft wants to SELL to DBS
        Request request2 = new Request();
        request2.setRequestDate(LocalDateTime.now().minusDays(5));
        request2.setRequestorCompany(microsoft);
        request2.setTargetCompany(dbs);
        request2.setCarbonUnitPrice(new BigDecimal("52.00"));
        request2.setCarbonQuantity(300);
        request2.setRequestReason("Surplus credits available");
        request2.setRequestType(Request.RequestType.SELL);
        request2.setStatus(Request.RequestStatus.PENDING);
        request2.setViewed(false);
        
        // Request 3: DBS wants to BUY from Apple
        Request request3 = new Request();
        request3.setRequestDate(LocalDateTime.now().minusDays(1));
        request3.setRequestorCompany(dbs);
        request3.setTargetCompany(apple);
        request3.setCarbonUnitPrice(new BigDecimal("58.00"));
        request3.setCarbonQuantity(150);
        request3.setRequestReason("Monthly carbon offset requirement");
        request3.setRequestType(Request.RequestType.BUY);
        request3.setStatus(Request.RequestStatus.PENDING);
        request3.setViewed(false);
        
        // Request 4: Amazon wants to SELL to DBS (overdue - 10 days old)
        Request request4 = new Request();
        request4.setRequestDate(LocalDateTime.now().minusDays(10));
        request4.setRequestorCompany(amazon);
        request4.setTargetCompany(dbs);
        request4.setCarbonUnitPrice(new BigDecimal("50.00"));
        request4.setCarbonQuantity(500);
        request4.setRequestReason("Excess carbon credits from renewable projects");
        request4.setRequestType(Request.RequestType.SELL);
        request4.setStatus(Request.RequestStatus.PENDING);
        request4.setViewed(false);
        
        // Request 5: DBS wants to SELL to Tesla
        Request request5 = new Request();
        request5.setRequestDate(LocalDateTime.now().minusDays(3));
        request5.setRequestorCompany(dbs);
        request5.setTargetCompany(tesla);
        request5.setCarbonUnitPrice(new BigDecimal("60.00"));
        request5.setCarbonQuantity(100);
        request5.setRequestReason("Liquidating excess inventory");
        request5.setRequestType(Request.RequestType.SELL);
        request5.setStatus(Request.RequestStatus.PENDING);
        request5.setViewed(false);
        
        // Request 6: Apple wants to BUY from Microsoft (overdue - 8 days old)
        Request request6 = new Request();
        request6.setRequestDate(LocalDateTime.now().minusDays(8));
        request6.setRequestorCompany(apple);
        request6.setTargetCompany(microsoft);
        request6.setCarbonUnitPrice(new BigDecimal("53.50"));
        request6.setCarbonQuantity(250);
        request6.setRequestReason("Quarterly sustainability target");
        request6.setRequestType(Request.RequestType.BUY);
        request6.setStatus(Request.RequestStatus.PENDING);
        request6.setViewed(false);
        
        // Request 7: Tesla wants to SELL to Amazon
        Request request7 = new Request();
        request7.setRequestDate(LocalDateTime.now().minusDays(4));
        request7.setRequestorCompany(tesla);
        request7.setTargetCompany(amazon);
        request7.setCarbonUnitPrice(new BigDecimal("57.00"));
        request7.setCarbonQuantity(180);
        request7.setRequestReason("Generated from solar panel installations");
        request7.setRequestType(Request.RequestType.SELL);
        request7.setStatus(Request.RequestStatus.PENDING);
        request7.setViewed(false);
        
        requestRepository.saveAll(Arrays.asList(request1, request2, request3, request4, request5, request6, request7));
        
        System.out.println("============================================");
        System.out.println("Sample data initialized successfully!");
        System.out.println("============================================");
        System.out.println("Test Companies (username / password):");
        System.out.println("1. dbs / password123");
        System.out.println("2. tesla / password123");
        System.out.println("3. microsoft / password123");
        System.out.println("4. apple / password123");
        System.out.println("5. amazon / password123");
        System.out.println("============================================");
        System.out.println("Sample requests created:");
        System.out.println("- Total: 7 requests");
        System.out.println("- Overdue: 2 requests (>7 days old)");
        System.out.println("============================================");
    }
}

