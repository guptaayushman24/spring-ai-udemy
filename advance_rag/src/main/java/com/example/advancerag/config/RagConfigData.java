package com.example.advancerag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.example.advancerag.DTO.ChunkProperties;
import com.example.advancerag.DTO.PdfProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "spring.rag")
public class RagConfigData {
  private boolean forceRebuild;
  private int topK;
  private double similarityThreshold;
  private ChunkProperties chunk;
  private PdfProperties pdf;
  
}