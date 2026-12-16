package com.example.advancerag.DTO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class PdfProperties {
  private String mode;
  private String path;
  private int pagesPerDocument;
  private boolean leftAlignment;
  private int numberOfTopTextLinesToDelete;
  private int numberOfBottomTextLinesToDelete;
}
