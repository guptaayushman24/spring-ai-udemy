package com.example.chat_memory.RequestDTO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data 
@Getter 
@Setter 
public class OrderDTO {
  private final String orderId;
  private final String carrier;
  private final String status;
  private final String userId;
  private final String userName;
}
