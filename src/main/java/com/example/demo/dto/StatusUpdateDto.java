package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusUpdateDto {
    
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "ACCEPTED|REJECTED", message = "Status must be ACCEPTED or REJECTED")
    private String status;
}

