package com.example.chat_memory.configuration;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

  // The advisor adds the stored history to each prompt and saves the new messages.
  @Bean
  public ChatClient chatClientConfiguration (OpenAiChatModel openAiChatModel,ChatMemory chatMemory){
    return ChatClient.builder(openAiChatModel)
    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
    .build();
  }
}
