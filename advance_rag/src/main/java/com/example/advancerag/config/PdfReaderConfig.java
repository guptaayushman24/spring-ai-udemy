package com.example.advancerag.config;

import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.advancerag.DTO.PdfProperties;

@Configuration
public class PdfReaderConfig {

  @Bean
  public PdfDocumentReaderConfig pdfDocumentReaderConfig(RagConfigData ragConfigData) {
    PdfProperties pdf = ragConfigData.getPdf();
    ExtractedTextFormatter formatter =
        ExtractedTextFormatter.builder()
            .withLeftAlignment(pdf.isLeftAlignment())
            .withNumberOfTopTextLinesToDelete(pdf.getNumberOfTopTextLinesToDelete())
            .withNumberOfBottomTextLinesToDelete(pdf.getNumberOfBottomTextLinesToDelete())
            .build();

    return PdfDocumentReaderConfig.builder()
        .withPagesPerDocument(pdf.getPagesPerDocument())
        .withPageExtractedTextFormatter(formatter)
        .build();
  }
}
