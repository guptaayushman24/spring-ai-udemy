package com.example.chat_memory.RequestDTO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class WeatherOutFitRequestDTO {
  private String city;
  private String temperature;
  private String weather;
  private String message;
}
