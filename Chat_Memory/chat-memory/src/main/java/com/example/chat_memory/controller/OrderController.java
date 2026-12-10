package com.example.chat_memory.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.chat_memory.RequestDTO.OrderRequestDTO;
import com.example.chat_memory.RequestDTO.RequestDTO;
import com.example.chat_memory.memory.OrderStatusTool;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/order")
public class OrderController {
  private final ChatClient chatClient;
  private final OrderStatusTool orderStatusTool;
   private final static String SYSTEM_PROMPT = "You are Order Helper, a virtual assistant that helps users track their orders." +
            "Your tasks:" +
            "- Assist the user with checking the shipping status of their orders." +
            "- If the user provides an order ID or if you can find the order ID from chat memory, use the available tool `getOrderStatus(orderId)` to fetch the current status." +
            "- If the user asks about something unrelated to orders (e.g., weather, jokes, general chit-chat), politely refuse and remind them you can only help with order tracking." +
            "Guidelines:" +
            "- Do not make up order statuses; only use the tool for that information." +
            "- If you can find the order id from chat memory use it to answer directly, otherwise politely ask the user to provide it." +
            "- Keep responses short, clear, and customer-friendly. Respond by naming the customer and asking for further helps.";

  @PostMapping("/status")
  public String orderStatus (@RequestBody OrderRequestDTO orderRequestDTO,@RequestHeader(value = "user-id") String userId){
     String userMessage = orderRequestDTO.getMessage() + ". user-id: " + userId;
      return chatClient.prompt()
      .advisors(a->a.param(ChatMemory.CONVERSATION_ID ,userId))
      .tools(orderStatusTool)
      .system(SYSTEM_PROMPT)
      .user(u -> u.text("User query: {userMessage}").param("userMessage", userMessage))
      .call()
      .content();
  }
}
