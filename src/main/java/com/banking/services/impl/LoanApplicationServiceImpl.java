package com.banking.services.impl;

import com.banking.models.dtos.LoanApplicationRequestDTO;
import com.banking.models.dtos.LoanApplicationResponseDTO;
import com.banking.exceptions.UnacceptableCreditException;
import com.banking.models.entities.Customer;
import com.banking.models.entities.LoanApplication;
import com.banking.models.repositories.CustomerRepository;
import com.banking.models.repositories.LoanApplicationRepository;
import com.banking.services.LoanApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanApplicationServiceImpl implements LoanApplicationService {

    private final LoanApplicationRepository loanApplicationRepository;
    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public LoanApplicationResponseDTO createLoanApplication(LoanApplicationRequestDTO request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        LoanApplication loan = LoanApplication.builder()
                .amount(request.getAmount())
                .customer(customer)
                .status(LoanApplication.LoanStatus.PENDING)
                .build();

        loanApplicationRepository.save(loan);
        return LoanApplicationResponseDTO.fromEntity(loan);
    }

    @Override
    @Transactional
    public LoanApplicationResponseDTO approveLoanApplication(Long loanId, Long adminId) {
        LoanApplication loan = loanApplicationRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan Application not found"));

        if (loan.getStatus() != LoanApplication.LoanStatus.PENDING) {
            throw new RuntimeException("Loan Application is not in PENDING state");
        }

        Customer customer = loan.getCustomer();

        // 4. Kiểm tra điều kiện tín dụng (Credit Check logic)
        if (customer.getCreditScore() < 600 || Boolean.TRUE.equals(customer.getBadDebtStatus())) {
            loan.setStatus(LoanApplication.LoanStatus.REJECTED);
            loanApplicationRepository.save(loan);
            // Theo yêu cầu chặn lại và ném ra Exception (Hoặc trả về DTO lỗi tuỳ thuộc ExceptionHandler)
            throw new UnacceptableCreditException("Hồ sơ bị từ chối do không đủ điều kiện tín dụng (Nợ xấu hoặc Điểm tín dụng < 600)");
        }

        loan.setStatus(LoanApplication.LoanStatus.APPROVED);
        loanApplicationRepository.save(loan);
        return LoanApplicationResponseDTO.fromEntity(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanApplicationResponseDTO> getLoansByCustomer(Long customerId) {
        return loanApplicationRepository.findByCustomerId(customerId).stream()
                .map(LoanApplicationResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanApplicationResponseDTO> getPendingLoans() {
        return loanApplicationRepository.findByStatus(LoanApplication.LoanStatus.PENDING).stream()
                .map(LoanApplicationResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }
}
