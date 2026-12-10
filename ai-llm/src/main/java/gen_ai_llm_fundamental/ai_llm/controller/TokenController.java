package gen_ai_llm_fundamental.ai_llm.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import gen_ai_llm_fundamental.ai_llm.request.RequestDTO;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
@RestController 

@RequestMapping ("/api")
public class TokenController {
  private final ChatClient chatClient;

  @PostMapping ("/commonchat")
  public ChatResponse token (@RequestBody RequestDTO requestDTO){
    return chatClient.prompt()
        .user(requestDTO.getQuery())
        .call()
        .chatResponse();
  }
}
