package com.example.rag.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class ChunkProperties {

  private int size;
  private int minChunkSize;
  private int minChunkToEmbed;
  private int maxNumChunks;
  private boolean keepSeparator;

}
