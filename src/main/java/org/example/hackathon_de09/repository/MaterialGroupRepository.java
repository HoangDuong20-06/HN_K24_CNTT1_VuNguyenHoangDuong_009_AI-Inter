package org.example.hackathon_de09.repository;

import org.example.hackathon_de09.model.entity.MaterialGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialGroupRepository extends JpaRepository<MaterialGroup, Long> {

    Optional<MaterialGroup> findByNameIgnoreCase(String name);

    @Query("""
            SELECT g FROM MaterialGroup g
            WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(g.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            ORDER BY g.name
            """)
    List<MaterialGroup> searchByKeyword(@Param("keyword") String keyword);
}
