package com.example.chat_memory.configuration;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.chat_memory.advisor.PromptChatMemoryAdvisor;

@Configuration
public class ChatClientConfig {

  // The advisor adds the stored history to each prompt and saves the new
  // messages.
  @Bean
  public ChatClient chatClientConfiguration(OpenAiChatModel openAiChatModel, ChatMemory chatMemory) {
    return ChatClient.builder(openAiChatModel)
        .defaultAdvisors(new PromptChatMemoryAdvisor(chatMemory))
        .build();
  }

  @Bean
  public ChatMemory chatMemory(ChatMemoryRepository chatMemoryRepository) {
    return MessageWindowChatMemory.builder()
        .chatMemoryRepository(chatMemoryRepository) // the JDBC repository
        .maxMessages(30)
        .build();
  }
}
