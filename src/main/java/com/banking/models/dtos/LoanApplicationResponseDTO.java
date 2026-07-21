package com.banking.models.dtos;

import com.banking.models.entities.LoanApplication;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class LoanApplicationResponseDTO {
    private Long id;
    private Long customerId;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
    
    public static LoanApplicationResponseDTO fromEntity(LoanApplication entity) {
        return LoanApplicationResponseDTO.builder()
                .id(entity.getId())
                .customerId(entity.getCustomer().getId())
                .amount(entity.getAmount())
                .status(entity.getStatus().name())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
