package com.example.chat_memory.ResponseDTO;

import java.util.List;

import lombok.Data;

@Data
public class WeatherOutFitResponse {

  private List<OutfitRecommendation> outfitRecommendations;
  private List<String> additionalTips;

  @Data
  public static class OutfitRecommendation {
    private String occasion;
    private String upperWear;
    private String lowerWear;
    private String footwear;
    private List<String> accessories;
    private String reason;
  }
}
