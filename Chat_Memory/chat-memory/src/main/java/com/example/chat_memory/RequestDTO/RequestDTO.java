package com.example.chat_memory.RequestDTO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data 
@Getter 
@Setter 
public class RequestDTO {
  private final String query;
  private final String conversationId;
}
