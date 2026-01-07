package com.example.demo.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkActionDto {
    
    @NotEmpty(message = "Request IDs cannot be empty")
    private List<Long> ids;
    
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "ACCEPTED|REJECTED", message = "Status must be ACCEPTED or REJECTED")
    private String status;
}

