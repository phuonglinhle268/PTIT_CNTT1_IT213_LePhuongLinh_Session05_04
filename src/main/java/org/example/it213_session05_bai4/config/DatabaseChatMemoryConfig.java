package org.example.it213_session05_bai4.config;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.jdbc.JdbcChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseChatMemoryConfig {

    /**
     * Khởi tạo Bean lưu trữ lịch sử hội thoại vào cơ sở dữ liệu quan hệ MySQL qua JdbcTemplate
     */
    @Bean
    public ChatMemory chatMemory(JdbcTemplate jdbcTemplate) {
        return JdbcChatMemory.builder()
                .jdbcTemplate(jdbcTemplate)
                .build();
    }

    /**
     * Cấu hình ChatClient kết hợp cùng MessageChatMemoryAdvisor
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return builder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }
}