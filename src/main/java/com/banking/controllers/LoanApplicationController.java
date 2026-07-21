package com.banking.controllers;

import com.banking.models.dtos.LoanApplicationRequestDTO;
import com.banking.models.dtos.LoanApplicationResponseDTO;
import com.banking.advice.ApiResponse;
import com.banking.services.LoanApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;

    // API cho Khách hàng: Tạo hồ sơ vay
    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<LoanApplicationResponseDTO>> applyForLoan(@Valid @RequestBody LoanApplicationRequestDTO request) {
        return ResponseEntity.ok(ApiResponse.success(loanApplicationService.createLoanApplication(request)));
    }

    // API cho Admin: Duyệt hồ sơ vay
    @PostMapping("/{loanId}/approve")
    public ResponseEntity<ApiResponse<LoanApplicationResponseDTO>> approveLoan(@PathVariable Long loanId, @RequestParam Long adminId) {
        return ResponseEntity.ok(ApiResponse.success(loanApplicationService.approveLoanApplication(loanId, adminId)));
    }

    // API cho Khách hàng: Lấy danh sách lịch sử vay
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<LoanApplicationResponseDTO>>> getLoansByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success(loanApplicationService.getLoansByCustomer(customerId)));
    }

    // API cho Admin: Lấy danh sách vay đang chờ duyệt
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<LoanApplicationResponseDTO>>> getPendingLoans() {
        return ResponseEntity.ok(ApiResponse.success(loanApplicationService.getPendingLoans()));
    }
}
