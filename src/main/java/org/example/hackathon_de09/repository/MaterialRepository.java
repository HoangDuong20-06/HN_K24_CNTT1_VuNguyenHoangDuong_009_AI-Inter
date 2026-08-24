package org.example.hackathon_de09.repository;

import org.example.hackathon_de09.model.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    @Query("""
            SELECT m FROM Material m
            JOIN FETCH m.materialGroup g
            WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(g.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            ORDER BY m.name
            """)
    List<Material> searchByKeyword(@Param("keyword") String keyword);
}
