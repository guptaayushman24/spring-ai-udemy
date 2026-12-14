package com.example.chat_memory.advisor;

import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.prompt.Prompt;

/** Puts the conversation history into the system prompt as plain text. */
public class PromptChatMemoryAdvisor implements BaseAdvisor {

  private final ChatMemory chatMemory;

  public PromptChatMemoryAdvisor(ChatMemory chatMemory) {
    this.chatMemory = chatMemory;
  }

  @Override
  public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
    String conversationId = conversationId(request.context());

    String history = chatMemory.get(conversationId).stream()
        .filter(m -> m.getMessageType() == MessageType.USER || m.getMessageType() == MessageType.ASSISTANT)
        .map(m -> m.getMessageType() + ": " + m.getText())
        .collect(Collectors.joining(System.lineSeparator()));

    String systemText = request.prompt().getSystemMessage().getText();
    Prompt prompt = request.prompt().augmentSystemMessage(
        systemText + "\n\nConversation history:\n" + history);

    chatMemory.add(conversationId, request.prompt().getUserMessage());

    return request.mutate().prompt(prompt).build();
  }

  @Override
  public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
    if (response.chatResponse() != null) {
      chatMemory.add(conversationId(response.context()),
          response.chatResponse().getResults().stream().map(g -> g.getOutput())
              .collect(Collectors.toList()));
    }
    return response;
  }

  @Override
  public int getOrder() {
    return Advisor.DEFAULT_CHAT_MEMORY_PRECEDENCE_ORDER;
  }

  private String conversationId(java.util.Map<String, Object> context) {
    Object id = context.get(ChatMemory.CONVERSATION_ID);
    return id != null ? id.toString() : "default";
  }
}
