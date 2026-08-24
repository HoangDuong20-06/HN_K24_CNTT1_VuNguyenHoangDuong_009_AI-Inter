package org.example.hackathon_de09.repository;

import org.example.hackathon_de09.model.entity.ImportReceipt;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImportReceiptRepository extends JpaRepository<ImportReceipt, Long> {

    @Query("""
            SELECT ir FROM ImportReceipt ir
            JOIN FETCH ir.staff s
            WHERE LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR s.phone LIKE CONCAT('%', :keyword, '%')
            ORDER BY ir.importReceiptDate DESC
            """)
    List<ImportReceipt> searchByStaffKeyword(@Param("keyword") String keyword);

    @Query("""
            SELECT ir FROM ImportReceipt ir
            JOIN FETCH ir.staff
            ORDER BY ir.importReceiptDate DESC
            """)
    List<ImportReceipt> findRecent(Pageable pageable);
}
