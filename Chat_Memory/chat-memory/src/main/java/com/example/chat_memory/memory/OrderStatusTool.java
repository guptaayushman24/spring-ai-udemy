package com.example.chat_memory.memory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.example.chat_memory.RequestDTO.OrderDTO;
import com.example.chat_memory.RequestDTO.OrderStatus;

import jakarta.annotation.PostConstruct;

@Component 
public class OrderStatusTool {
  Map<String,OrderDTO> orders = new ConcurrentHashMap<>();

  @PostConstruct 
  public void init(){
    for (int i=1;i<=10;i++){
      String orderId = "ORD-"+i;
      String userId = "USER-"+i;
      String userName = "USERNAME-"+i;
      OrderDTO orderDTO = new OrderDTO(orderId, i%2==0?"Online":"By Ship", OrderStatus.CREATED.name(), userId, userName);
      orders.put(orderId,orderDTO);
    }
  }

  /** Normalizes "ord 1", "ORD1", "ord-1" -> "ORD-1" (same for USER). */
  private String normalizeId(String id, String prefix){
    if (id == null) {
      return null;
    }
    String cleaned = id.trim().toUpperCase();
    if (cleaned.startsWith(prefix)) {
      cleaned = cleaned.substring(prefix.length()).replaceFirst("^[\\s\\-_:#]+", "");
    }
    return prefix + "-" + cleaned;
  }

  public String nextStage(String currentStatus){
    if (currentStatus.equals(OrderStatus.CREATED.name())){
      return OrderStatus.PROCESSING.toString();
    }

    else if (currentStatus.equals(OrderStatus.PROCESSING.name())){
      return OrderStatus.SHIPPED.toString();
    }

    else if (currentStatus.equals(OrderStatus.SHIPPED.name())){
      return OrderStatus.DELIVERED.toString();
    }

   return OrderStatus.DELIVERED.toString();
  }

  @Tool 
  public String getOrderStatus (@ToolParam (description = "Order Id") String orderId,@ToolParam (description = "User Id") String userId){
    orderId = normalizeId(orderId, "ORD");
    userId = normalizeId(userId, "USER");
    OrderDTO order = orders.get(orderId);
    if (order!=null && !order.getUserId().equalsIgnoreCase(userId)){
      return "Order Id:" +orderId+"does not belong to the User Id: "+userId;
    }

    if (order==null){
      return "No order found for Id :"+order;
    }

    String currentStatus = order.getStatus();
    String nextStatus = nextStage(currentStatus);

    OrderDTO updatedOrder = new OrderDTO(orderId, order.getCarrier(), nextStatus, order.getUserId(), order.getUserName());
    orders.put(orderId,updatedOrder);

    return "New status of order id"+orderId+"is"+nextStatus;

  }
  }
