package com.banking.services.impl;

import com.banking.models.dtos.LoanApplicationRequestDTO;
import com.banking.models.dtos.LoanApplicationResponseDTO;
import com.banking.exceptions.UnacceptableCreditException;
import com.banking.models.entities.Customer;
import com.banking.models.entities.LoanApplication;
import com.banking.models.repositories.CustomerRepository;
import com.banking.models.repositories.LoanApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoanApplicationServiceImplTest {

    @Mock
    private LoanApplicationRepository loanApplicationRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private LoanApplicationServiceImpl loanApplicationService;

    private Customer customer;
    private LoanApplication loanApplication;
    private LoanApplicationRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setCreditScore(700);
        customer.setBadDebtStatus(false);

        requestDTO = new LoanApplicationRequestDTO();
        requestDTO.setCustomerId(1L);
        requestDTO.setAmount(new BigDecimal("100000"));

        loanApplication = new LoanApplication();
        loanApplication.setId(100L);
        loanApplication.setCustomer(customer);
        loanApplication.setAmount(new BigDecimal("100000"));
        loanApplication.setStatus(LoanApplication.LoanStatus.PENDING);
    }

    @Test
    void testCreateLoanApplication_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(loanApplicationRepository.save(any(LoanApplication.class))).thenAnswer(i -> {
            LoanApplication saved = i.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        LoanApplicationResponseDTO response = loanApplicationService.createLoanApplication(requestDTO);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals(LoanApplication.LoanStatus.PENDING.name(), response.getStatus());
        verify(loanApplicationRepository, times(1)).save(any(LoanApplication.class));
    }

    @Test
    void testApproveLoanApplication_Success() {
        when(loanApplicationRepository.findById(100L)).thenReturn(Optional.of(loanApplication));
        when(loanApplicationRepository.save(any(LoanApplication.class))).thenReturn(loanApplication);

        LoanApplicationResponseDTO response = loanApplicationService.approveLoanApplication(100L, 2L);

        assertNotNull(response);
        assertEquals(LoanApplication.LoanStatus.APPROVED.name(), response.getStatus());
        verify(loanApplicationRepository, times(1)).save(loanApplication);
    }

    @Test
    void testApproveLoanApplication_RejectDueToLowCreditScore() {
        customer.setCreditScore(500); // Dưới 600
        when(loanApplicationRepository.findById(100L)).thenReturn(Optional.of(loanApplication));

        UnacceptableCreditException exception = assertThrows(UnacceptableCreditException.class, () -> {
            loanApplicationService.approveLoanApplication(100L, 2L);
        });

        assertEquals("Hồ sơ bị từ chối do không đủ điều kiện tín dụng (Nợ xấu hoặc Điểm tín dụng < 600)", exception.getMessage());
        assertEquals(LoanApplication.LoanStatus.REJECTED, loanApplication.getStatus());
        verify(loanApplicationRepository, times(1)).save(loanApplication);
    }

    @Test
    void testApproveLoanApplication_RejectDueToBadDebt() {
        customer.setBadDebtStatus(true); // Có nợ xấu
        when(loanApplicationRepository.findById(100L)).thenReturn(Optional.of(loanApplication));

        UnacceptableCreditException exception = assertThrows(UnacceptableCreditException.class, () -> {
            loanApplicationService.approveLoanApplication(100L, 2L);
        });

        assertEquals("Hồ sơ bị từ chối do không đủ điều kiện tín dụng (Nợ xấu hoặc Điểm tín dụng < 600)", exception.getMessage());
        assertEquals(LoanApplication.LoanStatus.REJECTED, loanApplication.getStatus());
        verify(loanApplicationRepository, times(1)).save(loanApplication);
    }

    @Test
    void testApproveLoanApplication_NotPendingState() {
        loanApplication.setStatus(LoanApplication.LoanStatus.APPROVED);
        when(loanApplicationRepository.findById(100L)).thenReturn(Optional.of(loanApplication));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            loanApplicationService.approveLoanApplication(100L, 2L);
        });

        assertEquals("Loan Application is not in PENDING state", exception.getMessage());
        verify(loanApplicationRepository, never()).save(any(LoanApplication.class));
    }
}
