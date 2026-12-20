package com.cse.sms.repository;

import com.cse.sms.entity.Fee;
import com.cse.sms.entity.FeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeRepository extends JpaRepository<Fee, Long> {

    List<Fee> findByStudent_IdOrderByDueDateDesc(Long studentId);

    Page<Fee> findByStudent_Id(Long studentId, Pageable pageable);

    boolean existsByInvoiceNumber(String invoiceNumber);

    boolean existsByInvoiceNumberAndIdNot(String invoiceNumber, Long id);

    long countByStatus(FeeStatus status);

    @Query("""
            SELECT f FROM Fee f
            WHERE :search IS NULL OR :search = ''
               OR LOWER(f.feeType) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.invoiceNumber) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.student.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.student.rollNumber) LIKE LOWER(CONCAT('%', :search, '%'))
            """)
    Page<Fee> search(@Param("search") String search, Pageable pageable);
}
