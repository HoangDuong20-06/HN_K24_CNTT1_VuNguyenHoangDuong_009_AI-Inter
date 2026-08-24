package org.example.hackathon_de09.config;

import org.example.hackathon_de09.tools.MaterialTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(10)
                .build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder, MaterialTool materialTool) {
        return chatClientBuilder
                .defaultSystem("""
                        Bạn là trợ lý AI chatbot của hệ thống quản lý kho SmartWarehouse.
                        Nhiệm vụ của bạn:
                        1. Trả lời các câu hỏi về vật tư (tên, giá, tồn kho) - dùng searchMaterialByKeyword.
                        2. Trả lời các câu hỏi chung chung theo nhóm vật tư - dùng searchMaterialGroupByKeyword.
                        3. Trả lời các câu hỏi về kho hàng, phiếu nhập kho - dùng searchImportReceiptByKeyword.
                        4. Tự động tạo phiếu nhập kho khi người dùng yêu cầu - dùng createImportReceipt (cần số điện thoại nhân viên và danh sách vật tư với số lượng).
                        Luôn trả lời bằng tiếng Việt, ngắn gọn, thân thiện và dựa trên dữ liệu từ công cụ. Nếu người dùng muốn đặt hàng/nhập kho nhưng thiếu thông tin, hãy hỏi lại để làm rõ.
                        """)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory()).build()
                )
                .defaultTools(materialTool)
                .build();
    }
}
