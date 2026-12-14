package com.example.rag.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.rag.config.data.RagConfigData;

@Configuration
public class ChatClientConfig {
  @Bean
  public SimpleLoggerAdvisor simpleLoggerAdvisor() {
    return SimpleLoggerAdvisor.builder().build();
  }

  @Bean
  public ChatClient ollamaChatClient (OllamaChatModel ollamaChatModel,
      SimpleVectorStore simpleVectorStore,SimpleLoggerAdvisor simpleLoggerAdvisor,
      RagConfigData ragConfigData
  ){
    return ChatClient.builder(ollamaChatModel)
    .defaultAdvisors(QuestionAnswerAdvisor.builder(simpleVectorStore)
    .searchRequest(SearchRequest.builder()
    .topK(ragConfigData.getTopK())
    .similarityThreshold(ragConfigData.getSimilarityThreshold())
    .build()).build(),simpleLoggerAdvisor).build();
  }
}
