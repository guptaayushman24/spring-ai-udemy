package com.example.advancerag.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.ParagraphPdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.example.advancerag.config.PgVectorStoreConfig;
import com.example.advancerag.config.RagConfigData;
import com.example.advancerag.constants.RagConstants;
import com.example.advancerag.exception.RagException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class IngestionService {
  @Qualifier("ragvectorstore")
  private final VectorStore vectorStore;
  private final JdbcTemplate jdbcTemplate;
  private final RagConfigData ragConfigData;
  private final PdfDocumentReaderConfig pdfDocumentReaderConfig;
  private final TokenTextSplitter tokenTextSplitter;
  private final PgVectorStoreConfig pgVectorStoreConfig;

  private List<Document> getDocumentParts(Resource pdfResource) {
    if (RagConstants.PARAGRAPH.equalsIgnoreCase(ragConfigData.getPdf().getMode())) {
      return new ParagraphPdfDocumentReader(pdfResource, pdfDocumentReaderConfig).get();
    }
    return new PagePdfDocumentReader(pdfResource, pdfDocumentReaderConfig).get();
  }

  private void addMetaData(Resource pdfResource, List<Document> parts) {
    String filename = pdfResource.getFilename() != null ? pdfResource.getFilename() : RagConstants.UNKNOWN;
    for (Document part : parts) {
      part.getMetadata().put(RagConstants.SOURCE, filename);
      part.getMetadata().put(RagConstants.DOC_TYPE, ragConfigData.getPdf().getMode());
    }
  }

  private List<Document> getDocuments(Resource[] pdfResources) {
    List<Document> documents = new ArrayList<>();
    for (Resource pdfResource : pdfResources) {
      List<Document> parts = getDocumentParts(pdfResource);
      addMetaData(pdfResource, parts);
      documents.addAll(parts);
    }
    return documents;
  }

  private List<Document> getChunks(List<Document> documents) {
    return tokenTextSplitter.apply(documents);
  }

  private void addChunkIndex(List<Document> chunks) {
    for (int i = 0; i < chunks.size(); i++) {
      chunks.get(i).getMetadata().put(RagConstants.CHUNK_INDEX, i);
    }
  }

  private void ingestDocumentChunksToVectorStore(Resource[] pdfResources) {
    var documents = getDocuments(pdfResources);
    var chunks = getChunks(documents);
    addChunkIndex(chunks);
    vectorStore.add(chunks);
    log.info("Ingested {} chunks into PgVector", chunks.size());
  }

  private boolean skipIngest() {
    String table = pgVectorStoreConfig.getTableNameForRagMemory();
    if (ragConfigData.isForceRebuild()) {
      log.info("force-rebuild=true -> truncating {}", table);
      jdbcTemplate.update("TRUNCATE TABLE " + table);
    } else {
      Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
      if (count != null && count > 0) {
        log.info("Vector store already populated ({} rows). Skipping ingest. Set spring.rag.force-rebuild=true", count);
        return true;
      }
    }
    return false;
  }

  private Resource[] getResources() {
    try {
      var resolver = new PathMatchingResourcePatternResolver();
      String pdfPath = ragConfigData.getPdf().getPath();
      Resource[] pdfResources = resolver.getResources(pdfPath);
      if (pdfResources.length == 0) {
        log.warn("No PDFs found at {}", pdfPath);
        return null;
      }
      return pdfResources;
    } catch (Exception e) {
      throw new RagException("Could not get pdf resources!", e);
    }
  }

  public void initializePgVectorStore() throws RagException {
    if (skipIngest()) {
      return;
    }
    var pdfResources = getResources();
    if (pdfResources == null) {
      return;
    }
    ingestDocumentChunksToVectorStore(pdfResources);
  }
}
