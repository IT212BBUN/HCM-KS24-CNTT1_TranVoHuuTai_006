package com.banking.models.repositories;

import com.banking.models.entities.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    
    /**
     * Lấy danh sách hồ sơ vay theo ID của Khách hàng
     */
    List<LoanApplication> findByCustomerId(Long customerId);

    /**
     * Lấy danh sách hồ sơ vay theo trạng thái (Ví dụ: PENDING để admin xét duyệt)
     */
    List<LoanApplication> findByStatus(LoanApplication.LoanStatus status);
}
