package com.example.chat_memory.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.chat_memory.RequestDTO.RequestDTO;


import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
public class Controller {
  private final ChatClient chatClient;

  @PostMapping ("/memory")
  public String commonChatClientMemory (@RequestBody RequestDTO requestDTO){
    return chatClient.prompt("User are useful assistant")
    .user(requestDTO.getQuery())
    .advisors(a->a.param(ChatMemory.CONVERSATION_ID,requestDTO.getConversationId()))
    .call()
    .content();
  }

}
