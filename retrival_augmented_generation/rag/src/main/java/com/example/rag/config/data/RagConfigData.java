package com.example.rag.config.data;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.example.rag.dto.ChunkProperties;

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
}
