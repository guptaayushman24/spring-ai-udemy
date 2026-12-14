package com.example.rag.config;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import com.example.rag.config.data.RagConfigData;
import com.example.rag.dto.ChunkProperties;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@EnableConfigurationProperties(RagConfigData.class)
public class SimpleRagConfiguration {
  private static final String FILES_PATH = "classpath:rag/mini-employee-handbook-files/files/*.md";
  // Relative to the project folder (rag/), which must be the working directory
  private static final String VECTOR_STORE_PATH = "src/main/resources/rag/mini-employee-handbook-files/vector-store/vectorstore.json";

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

  @Bean
  public SimpleVectorStore simpleVectorStore(EmbeddingModel embeddingModel, TokenTextSplitter tokenTextSplitter,
      RagConfigData ragConfigData) throws IOException {
       
      var simpleVectorStore = SimpleVectorStore.builder(embeddingModel).build();

      var vectorStoreFile = new File(VECTOR_STORE_PATH);

      if (vectorStoreFile.exists() && !ragConfigData.isForceRebuild()){
        log.info("Vector store file exist,loading it from :{}",VECTOR_STORE_PATH);
        simpleVectorStore.load(vectorStoreFile); // loading the vectors from the stored file
        return simpleVectorStore;
      }

      log.info("Creating a new vector store file at : {}",VECTOR_STORE_PATH);

      var documents = loadDocuments();
      var chunks = getChunks(documents,tokenTextSplitter);
      simpleVectorStore.add(chunks);
      simpleVectorStore.save(vectorStoreFile); // On the first time the vectors are storing in the path so in the future will load from the specific location 
      return simpleVectorStore;
  }

  private List<Document> loadDocuments() throws IOException{
    PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

    Resource [] resources = resolver.getResources(FILES_PATH);
    List<Document> documents =  new ArrayList<>();
    for (Resource resource:resources){
      TextReader reader = new TextReader(resource);
      reader.getCustomMetadata().put("category",resource.getFilename().replace(".md", ""));
      reader.getCustomMetadata().put("version","2026.01");
      documents.addAll(reader.read());
    }

    return documents;
  }

  private List<Document> getChunks(List<Document> documents,TokenTextSplitter tokenTextSplitter){
    return tokenTextSplitter.apply(documents);
  }
}
