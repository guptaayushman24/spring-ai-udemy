package prompt_engineering.prompt.configuratioin;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import prompt_engineering.prompt.JailBreaker.BankingTools;

@Configuration  
public class ChatClientConfig {
  @Bean 
  public ChatClient chatClient (OpenAiChatModel openAiChatModel,BankingTools bankingTools){
    return ChatClient.builder(openAiChatModel)
    .defaultTools(bankingTools)
    .build();
  }
}
