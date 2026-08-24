package org.example.hackathon_de09.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hackathon_de09.model.entity.*;
import org.example.hackathon_de09.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializeService {

    private final MaterialGroupRepository materialGroupRepository;
    private final MaterialRepository materialRepository;
    private final StaffRepository staffRepository;

    @PostConstruct
    public void initializeDatabase() {
        if (materialGroupRepository.count() == 0) {
            System.out.println("Initializing generic data for De09...");
            MaterialGroup c1 = materialGroupRepository.save(new MaterialGroup(null, "Type A", "Description A"));
            MaterialGroup c2 = materialGroupRepository.save(new MaterialGroup(null, "Type B", "Description B"));
            
            materialRepository.saveAll(List.of(
                new Material(null, "Item 1", "Desc 1", new BigDecimal("100000"), 50, null, c1),
                new Material(null, "Item 2", "Desc 2", new BigDecimal("200000"), 30, null, c2)
            ));
            
            staffRepository.saveAll(List.of(
                new Staff(null, "User A", "0901234567", "a@example.com", "Address A"),
                new Staff(null, "User B", "0912345678", "b@example.com", "Address B")
            ));
        }
    }
}
