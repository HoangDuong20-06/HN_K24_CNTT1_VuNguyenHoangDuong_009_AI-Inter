package org.example.hackathon_de09.tools;

import lombok.RequiredArgsConstructor;
import org.example.hackathon_de09.model.constant.ImportReceiptStatus;
import org.example.hackathon_de09.model.dto.ImportItemRequest;
import org.example.hackathon_de09.model.entity.ImportDetail;
import org.example.hackathon_de09.model.entity.ImportReceipt;
import org.example.hackathon_de09.model.entity.Material;
import org.example.hackathon_de09.model.entity.MaterialGroup;
import org.example.hackathon_de09.repository.ImportDetailRepository;
import org.example.hackathon_de09.repository.MaterialGroupRepository;
import org.example.hackathon_de09.repository.MaterialRepository;
import org.example.hackathon_de09.service.ImportReceiptService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class MaterialTool {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat VND_FORMATTER = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    private final MaterialRepository materialRepository;
    private final MaterialGroupRepository materialGroupRepository;
    private final ImportDetailRepository importDetailRepository;
    private final ImportReceiptService importReceiptService;

    @Tool
    @Description("Chức năng này cho các câu hỏi cần nêu rõ vật tư")
    public String searchMaterialByKeyword(
            @ToolParam(description = "Từ khóa về vật tư cần tìm (tên vật tư, mô tả hoặc tên nhóm vật tư)") String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return "Vui lòng cung cấp từ khóa để tìm kiếm vật tư.";
        }
        List<Material> materials = materialRepository.searchByKeyword(keyword.trim());
        if (materials.isEmpty()) {
            return "Không tìm thấy vật tư nào khớp với từ khóa \"" + keyword + "\".";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Tìm thấy ").append(materials.size()).append(" vật tư khớp với \"").append(keyword).append("\":\n");
        for (Material m : materials) {
            sb.append("- ").append(m.getName())
                    .append(" | Nhóm: ").append(m.getMaterialGroup().getName())
                    .append(" | Giá: ").append(formatVnd(m.getPrice()))
                    .append(" | Tồn kho: ").append(m.getStock());
            if (m.getDescription() != null && !m.getDescription().isBlank()) {
                sb.append(" | Mô tả: ").append(m.getDescription());
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    @Tool
    @Description("Chức năng này cho các câu hỏi chung chung theo nhóm vật tư")
    public String searchMaterialGroupByKeyword(
            @ToolParam(description = "Từ khóa về nhóm vật tư cần tìm") String matirialGroupName) {
        if (matirialGroupName == null || matirialGroupName.isBlank()) {
            List<MaterialGroup> allGroups = materialGroupRepository.findAll();
            if (allGroups.isEmpty()) {
                return "Hiện tại hệ thống chưa có nhóm vật tư nào.";
            }
            StringBuilder sb = new StringBuilder("Danh sách tất cả nhóm vật tư:\n");
            for (MaterialGroup g : allGroups) {
                appendGroup(sb, g);
            }
            return sb.toString();
        }

        List<MaterialGroup> groups = materialGroupRepository.searchByKeyword(matirialGroupName.trim());
        if (groups.isEmpty()) {
            return "Không tìm thấy nhóm vật tư nào khớp với \"" + matirialGroupName + "\".";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Tìm thấy ").append(groups.size()).append(" nhóm vật tư khớp với \"")
                .append(matirialGroupName).append("\":\n");
        for (MaterialGroup g : groups) {
            appendGroup(sb, g);
        }
        return sb.toString();
    }

    private void appendGroup(StringBuilder sb, MaterialGroup group) {
        sb.append("- ").append(group.getName());
        if (group.getDescription() != null && !group.getDescription().isBlank()) {
            sb.append(": ").append(group.getDescription());
        }
        List<Material> materialsInGroup = materialRepository.searchByKeyword(group.getName());
        if (!materialsInGroup.isEmpty()) {
            sb.append("\n  Vật tư thuộc nhóm:");
            for (Material m : materialsInGroup) {
                sb.append("\n  * ").append(m.getName())
                        .append(" - Giá: ").append(formatVnd(m.getPrice()))
                        .append(", Tồn kho: ").append(m.getStock());
            }
        }
        sb.append("\n");
    }

    @Tool
    @Description("Chức năng này khi cho các câu hỏi về kho hàng")
    public String searchImportReceiptByKeyword(
            @ToolParam(description = "Câu hỏi hoặc từ khóa về phiếu nhập kho (tên nhân viên, số điện thoại nhân viên). Nếu để trống sẽ trả về các phiếu mới nhất") String question) {
        List<ImportReceipt> receipts;
        if (question == null || question.isBlank() || question.equalsIgnoreCase("all")) {
            receipts = importReceiptService.getRecentReceipts(10);
        } else {
            String keyword = extractSearchableText(question);
            receipts = importReceiptService.searchByStaffKeyword(keyword);
            if (receipts.isEmpty()) {
                receipts = importReceiptService.getRecentReceipts(10);
                StringBuilder sb = new StringBuilder();
                sb.append("Không tìm thấy phiếu nhập kho nào liên quan đến \"").append(question)
                        .append("\". Dưới đây là ").append(receipts.size())
                        .append(" phiếu nhập kho gần nhất:\n");
                for (ImportReceipt receipt : receipts) {
                    appendReceipt(sb, receipt);
                }
                return sb.toString();
            }
        }
        if (receipts.isEmpty()) {
            return "Hiện tại hệ thống chưa có phiếu nhập kho nào.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Tìm thấy ").append(receipts.size()).append(" phiếu nhập kho:\n");
        for (ImportReceipt receipt : receipts) {
            appendReceipt(sb, receipt);
        }
        return sb.toString();
    }

    private String extractSearchableText(String question) {
        String[] words = question.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.matches(".*\\d{4,}.*") || word.length() >= 3 && !isStopWord(word)) {
                if (!sb.isEmpty()) {
                    sb.append(" ");
                }
                sb.append(word);
            }
        }
        return sb.isEmpty() ? question.trim() : sb.toString();
    }

    private boolean isStopWord(String word) {
        String lower = word.toLowerCase(Locale.ROOT);
        return lower.startsWith("phiếu") || lower.startsWith("nhập") || lower.startsWith("kho")
                || lower.equals("của") || lower.equals("các") || lower.equals("những")
                || lower.equals("về") || lower.equals("là") || lower.equals("cho");
    }

    private void appendReceipt(StringBuilder sb, ImportReceipt receipt) {
        sb.append("- Phiếu #").append(receipt.getId())
                .append(" | Nhân viên: ").append(receipt.getStaff().getFullName())
                .append(" (").append(receipt.getStaff().getPhone()).append(")")
                .append(" | Ngày nhập: ").append(DATE_TIME_FORMATTER.format(receipt.getImportReceiptDate()))
                .append(" | Trạng thái: ").append(statusInVietnamese(receipt.getStatus()))
                .append(" | Tổng tiền: ").append(formatVnd(receipt.getTotalAmount()));
        if (receipt.getNote() != null && !receipt.getNote().isBlank()) {
            sb.append(" | Ghi chú: ").append(receipt.getNote());
        }
        List<ImportDetail> details = importDetailRepository.findByReceiptId(receipt.getId());
        if (!details.isEmpty()) {
            sb.append("\n  Chi tiết:");
            for (ImportDetail d : details) {
                sb.append("\n  * ").append(d.getMaterial().getName())
                        .append(" x ").append(d.getQuantity())
                        .append(" = ").append(formatVnd(d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity()))));
            }
        }
        sb.append("\n");
    }

    private String statusInVietnamese(ImportReceiptStatus status) {
        return switch (status) {
            case PENDING -> "Chờ duyệt";
            case APPROVED -> "Đã duyệt";
            case IMPORTED -> "Đã nhập kho";
            case CANCELLED -> "Đã huỷ";
        };
    }

    @Tool
    @Description("Chức năng này dùng để tự động tạo phiếu nhập kho. Cần có số điện thoại nhân viên và danh sách vật tư (mỗi vật tư gồm id hoặc tên và số lượng)")
    public String createImportReceipt(
            @ToolParam(description = "Số điện thoại của nhân viên tạo phiếu") String staffPhone,
            @ToolParam(required = false, description = "Tên nhân viên tạo phiếu (dùng khi nhân viên chưa tồn tại)") String staffName,
            @ToolParam(description = "Danh sách vật tư cần nhập, mỗi phần tử gồm materialId hoặc materialName và quantity") List<ImportItemRequest> items) {
        try {
            ImportReceipt receipt = importReceiptService.createImportReceipt(staffPhone, staffName, items);

            StringBuilder sb = new StringBuilder();
            sb.append("Đã tạo phiếu nhập kho thành công!\n")
                    .append("- Mã phiếu: #").append(receipt.getId()).append("\n")
                    .append("- Nhân viên: ").append(receipt.getStaff().getFullName())
                    .append(" (").append(receipt.getStaff().getPhone()).append(")\n")
                    .append("- Ngày tạo: ").append(DATE_TIME_FORMATTER.format(receipt.getImportReceiptDate())).append("\n")
                    .append("- Trạng thái: Chờ duyệt\n")
                    .append("- Tổng tiền: ").append(formatVnd(receipt.getTotalAmount())).append("\n")
                    .append("- Chi tiết:\n");

            List<ImportDetail> details = importDetailRepository.findByReceiptId(receipt.getId());
            for (ImportDetail d : details) {
                sb.append("  * ").append(d.getMaterial().getName())
                        .append(" x ").append(d.getQuantity())
                        .append(" = ").append(formatVnd(d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity()))))
                        .append("\n");
            }
            sb.append("Phiếu đang ở trạng thái PENDING (chờ duyệt).");
            return sb.toString();
        } catch (IllegalArgumentException e) {
            return "Không thể tạo phiếu nhập kho: " + e.getMessage();
        } catch (Exception e) {
            return "Đã xảy ra lỗi khi tạo phiếu nhập kho: " + e.getMessage();
        }
    }

    private String formatVnd(BigDecimal amount) {
        return VND_FORMATTER.format(amount) + " VNĐ";
    }
}
