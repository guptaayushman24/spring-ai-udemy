package com.example.advancerag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
@Configuration
@ConfigurationProperties(prefix = "spring.ai.vectorstore.pgvector")
public class PgVectorStoreConfig {
  private String tableNameForChatMemory;
  private String tableNameForRagMemory;
  /** Enable / initialize the pgvector schema (default: false) */
  private boolean initializeSchema;
  /** Index type, e.g. HNSW */
  private String indexType;
  /** Distance type, e.g. COSINE_DISTANCE */
  private String distanceType;
  /** Vector dimensionality (optional; can be autodetected) */
  private Integer dimensions;
  /** Maximum number of documents to add in a single batch */
  private Integer maxDocumentBatchSize;
}
