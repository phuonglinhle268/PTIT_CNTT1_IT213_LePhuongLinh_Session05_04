package org.example.it213_session05_bai4.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/booking/agent")
public class BookingAgentController {

    private final ChatClient chatClient;

    public BookingAgentController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    // DTO tiếp nhận yêu cầu từ Client
    public record ChatRequest(
            String message,
            String conversationId
    ) {}

    // DTO trả về kết quả hội thoại kèm Session ID
    public record ChatResponse(
            String reply,
            String conversationId
    ) {}

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        // 1. Kiểm tra tính hợp lệ của tin nhắn
        if (request == null || request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().body(
                    new ChatResponse("Nội dung tin nhắn không được để trống.", null)
            );
        }

        // 2. Logic phòng thủ: Tái sử dụng hoặc tự sinh mới conversationId
        String activeConversationId = (request.conversationId() != null && !request.conversationId().isBlank())
                ? request.conversationId().trim()
                : UUID.randomUUID().toString();

        // 3. Thực thi ChatClient với Advisor AdvisorSpec
        String aiResponse = this.chatClient.prompt()
                .user(request.message().trim())
                .advisors(advisorSpec -> advisorSpec.param(
                        ChatMemory.CONVERSATION_ID,
                        activeConversationId
                ))
                .call()
                .content();

        // 4. Trả về kết quả kèm conversationId để Client lưu trữ cho lượt chat sau
        return ResponseEntity.ok(new ChatResponse(aiResponse, activeConversationId));
    }
}