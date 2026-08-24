package org.example.hackathon_de09.service;

import lombok.RequiredArgsConstructor;
import org.example.hackathon_de09.model.constant.ImportReceiptStatus;
import org.example.hackathon_de09.model.dto.ImportItemRequest;
import org.example.hackathon_de09.model.entity.ImportDetail;
import org.example.hackathon_de09.model.entity.ImportReceipt;
import org.example.hackathon_de09.model.entity.Material;
import org.example.hackathon_de09.model.entity.Staff;
import org.example.hackathon_de09.repository.ImportDetailRepository;
import org.example.hackathon_de09.repository.ImportReceiptRepository;
import org.example.hackathon_de09.repository.MaterialRepository;
import org.example.hackathon_de09.repository.StaffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;

@Service
@RequiredArgsConstructor
public class ImportReceiptService {

    private static final String AI_CHATBOT_NOTE = "Đặt qua AI Chatbot";

    private final ImportReceiptRepository importReceiptRepository;
    private final ImportDetailRepository importDetailRepository;
    private final MaterialRepository materialRepository;
    private final StaffRepository staffRepository;

    @Transactional
    public ImportReceipt save(ImportReceipt importReceipt) {
        return importReceiptRepository.save(importReceipt);
    }

    @Transactional(readOnly = true)
    public List<ImportReceipt> getRecentReceipts(int limit) {
        return importReceiptRepository.findRecent(PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public List<ImportReceipt> searchByStaffKeyword(String keyword) {
        return importReceiptRepository.searchByStaffKeyword(keyword);
    }

    @Transactional
    public ImportReceipt createImportReceipt(String staffPhone, String staffName, List<ImportItemRequest> items) {
        if (!StringUtils.hasText(staffPhone)) {
            throw new IllegalArgumentException("Thiếu số điện thoại nhân viên (staffPhone)");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Danh sách vật tư trống, không thể tạo phiếu nhập kho");
        }

        Staff staff = staffRepository.findByPhone(staffPhone.trim())
                .orElseGet(() -> staffRepository.save(new Staff(
                        null,
                        StringUtils.hasText(staffName) ? staffName.trim() : "Khách AI",
                        staffPhone.trim(),
                        null,
                        null
                )));

        ImportReceipt receipt = new ImportReceipt();
        receipt.setStaff(staff);
        receipt.setImportReceiptDate(LocalDateTime.now());
        receipt.setStatus(ImportReceiptStatus.PENDING);
        receipt.setNote(AI_CHATBOT_NOTE);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<ImportDetail> details = new ArrayList<>();

        for (ImportItemRequest item : items) {
            Material material = resolveMaterial(item);
            int quantity = item.quantity() != null && item.quantity() > 0 ? item.quantity() : 1;
            BigDecimal unitPrice = material.getPrice();
            BigDecimal lineAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(lineAmount);

            details.add(new ImportDetail(null, receipt, material, quantity, unitPrice));
        }

        receipt.setTotalAmount(totalAmount);
        receipt = importReceiptRepository.save(receipt);
        for (ImportDetail detail : details) {
            detail.setImportReceipt(receipt);
        }
        importDetailRepository.saveAll(details);

        return receipt;
    }

    private Material resolveMaterial(ImportItemRequest item) {
        if (item.materialId() != null) {
            return materialRepository.findById(item.materialId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vật tư có id = " + item.materialId()));
        }
        if (!StringUtils.hasText(item.materialName())) {
            throw new IllegalArgumentException("Mỗi vật tư cần có materialId hoặc materialName");
        }
        List<Material> matches = materialRepository.searchByKeyword(item.materialName().trim());
        if (matches.isEmpty()) {
            throw new IllegalArgumentException("Không tìm thấy vật tư nào khớp với \"" + item.materialName() + "\"");
        }
        return matches.stream()
                .filter(m -> m.getName().equalsIgnoreCase(item.materialName().trim()))
                .findFirst()
                .orElse(matches.get(0));
    }
}
