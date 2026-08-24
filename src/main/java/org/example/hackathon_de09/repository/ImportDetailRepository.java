package org.example.hackathon_de09.repository;

import org.example.hackathon_de09.model.entity.ImportDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImportDetailRepository extends JpaRepository<ImportDetail, Long> {

    @Query("""
            SELECT d FROM ImportDetail d
            JOIN FETCH d.material m
            JOIN FETCH m.materialGroup
            WHERE d.importReceipt.id = :receiptId
            """)
    List<ImportDetail> findByReceiptId(@Param("receiptId") Long receiptId);
}
