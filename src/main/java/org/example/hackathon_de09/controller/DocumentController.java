package org.example.hackathon_de09.controller;

import org.example.hackathon_de09.model.entity.ImportReceipt;
import org.example.hackathon_de09.service.ImportReceiptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/document")
public class DocumentController {
    @Autowired
    private ImportReceiptService importReceiptService;

    @PostMapping("/add")
    public ImportReceipt addImportReceipt(ImportReceipt importReceipt) {
        return importReceiptService.save(importReceipt);
    }
}
