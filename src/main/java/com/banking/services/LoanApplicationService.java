package com.banking.services;

import com.banking.models.dtos.LoanApplicationRequestDTO;
import com.banking.models.dtos.LoanApplicationResponseDTO;

import java.util.List;

public interface LoanApplicationService {
    LoanApplicationResponseDTO createLoanApplication(LoanApplicationRequestDTO request);
    LoanApplicationResponseDTO approveLoanApplication(Long loanId, Long adminId);
    List<LoanApplicationResponseDTO> getLoansByCustomer(Long customerId);
    List<LoanApplicationResponseDTO> getPendingLoans();
}
