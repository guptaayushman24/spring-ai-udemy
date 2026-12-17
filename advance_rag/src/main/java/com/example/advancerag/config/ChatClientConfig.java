package com.example.advancerag.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import com.example.advancerag.DTO.ChunkProperties;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(RagConfigData.class)
public class ChatClientConfig {

   private final PgVectorStoreConfig pgVectorStoreConfig;

   @Bean
   public RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(
         @Qualifier("ragvectorstore") VectorStore vectorStore,
         RagConfigData ragConfigData) {
      return RetrievalAugmentationAdvisor.builder()
            .documentRetriever(VectorStoreDocumentRetriever.builder()
                  .vectorStore(vectorStore)
                  .topK(ragConfigData.getTopK())
                  .similarityThreshold(ragConfigData.getSimilarityThreshold())
                  .build())
            .queryAugmenter(ContextualQueryAugmenter.builder()
                  .allowEmptyContext(false)
                  .build())
            .build();
   }

   @Bean
   public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel,
         RetrievalAugmentationAdvisor retrievalAugmentationAdvisor) {
      return ChatClient.builder(ollamaChatModel)
            .defaultAdvisors(retrievalAugmentationAdvisor)
            .build();
   }


   @Bean("chatvectorstore")
   public PgVectorStore chatMemoryVectorStore(JdbcTemplate jdbcTemplate,
         PgVectorStoreConfig pgVectorStoreConfigData,
         EmbeddingModel embeddingModel) {
      return PgVectorStore.builder(jdbcTemplate, embeddingModel)
            .vectorTableName(pgVectorStoreConfigData.getTableNameForChatMemory())
            .initializeSchema(pgVectorStoreConfigData.isInitializeSchema())
            .dimensions(pgVectorStoreConfigData.getDimensions())
            .distanceType(PgVectorStore.PgDistanceType.valueOf(pgVectorStoreConfigData.getDistanceType()))
            .indexType(PgVectorStore.PgIndexType.valueOf(pgVectorStoreConfigData.getIndexType()))
            .maxDocumentBatchSize(pgVectorStoreConfigData.getMaxDocumentBatchSize())
            .build();
   }

   @Bean("ragvectorstore")
   public PgVectorStore ragVectorStore(JdbcTemplate jdbcTemplate,
         PgVectorStoreConfig pgVectorStoreConfigData,
         EmbeddingModel embeddingModel) {
      return PgVectorStore.builder(jdbcTemplate, embeddingModel)
            .vectorTableName(pgVectorStoreConfigData.getTableNameForRagMemory())
            .initializeSchema(pgVectorStoreConfigData.isInitializeSchema())
            .dimensions(pgVectorStoreConfigData.getDimensions())
            .distanceType(PgVectorStore.PgDistanceType.valueOf(pgVectorStoreConfigData.getDistanceType()))
            .indexType(PgVectorStore.PgIndexType.valueOf(pgVectorStoreConfigData.getIndexType()))
            .maxDocumentBatchSize(pgVectorStoreConfigData.getMaxDocumentBatchSize())
            .build();
   }

   @Bean
   public TokenTextSplitter tokenTextSplitter(RagConfigData ragConfigData) {
      ChunkProperties chunk = ragConfigData.getChunk();
      return TokenTextSplitter.builder()
            .withChunkSize(chunk.getSize())
            .withMinChunkSizeChars(chunk.getMinChunkSize())
            .withMinChunkLengthToEmbed(chunk.getMinChunkToEmbed())
            .withMaxNumChunks(chunk.getMaxNumChunks())
            .withKeepSeparator(chunk.isKeepSeparator())
            .build();
   }

   /*
    * User query
    * │
    * ▼
    * 1. PRE-RETRIEVAL (query ko behtar banao)
    * ├─ QueryTransformer → query rewrite / compress / translate
    * └─ QueryExpander → ek query se kai queries banao
    * │
    * ▼
    * 2. RETRIEVAL
    * ├─ DocumentRetriever → har query ke liye vector store search
    * └─ DocumentJoiner → alag-alag results ko merge karo
    * │
    * ▼
    * 3. POST-RETRIEVAL
    * └─ DocumentPostProcessor → re-rank, duplicates hatao, compress karo
    * │
    * ▼
    * 4. GENERATION
    * └─ QueryAugmenter → chunks ko prompt mein jodo
    * │
    * ▼
    * LLM
    */
}
