package com.example.rag;

import org.apache.poi.xwpf.usermodel.*;

import java.util.ArrayList;
import java.util.List;

public final class DocxExtractor {
  private DocxExtractor() {}

  public record Piece(int index, String headingPath, String text) {}

  /**
   * Extracts paragraphs and tables.
   * - Headings are detected via paragraph style containing "Heading" (best-effort).
   * - Tables are converted to row-wise text blocks, under the current heading path.
   */
  public static List<Piece> extract(XWPFDocument doc) {
    List<Piece> out = new ArrayList<>();
    List<String> headingStack = new ArrayList<>();
    int idx = 0;

    for (IBodyElement el : doc.getBodyElements()) {
      if (el instanceof XWPFParagraph p) {
        String text = safeTrim(p.getText());
        if (text.isEmpty()) { idx++; continue; }

        String style = p.getStyle(); // e.g., "Heading1", "Heading 1"
        if (style != null && style.toLowerCase().contains("heading")) {
          int level = extractHeadingLevel(style);
          while (headingStack.size() >= level) headingStack.remove(headingStack.size() - 1);
          headingStack.add(text);
          idx++;
          continue;
        }

        String headingPath = headingStack.isEmpty() ? "Document" : String.join(" > ", headingStack);
        out.add(new Piece(idx, headingPath, text));
        idx++;
      } else if (el instanceof XWPFTable t) {
        String headingPath = headingStack.isEmpty() ? "Document" : String.join(" > ", headingStack);

        List<XWPFTableRow> rows = t.getRows();
        if (rows == null || rows.isEmpty()) { idx++; continue; }

        // Use first row cells as headers (best-effort)
        List<String> headers = new ArrayList<>();
        XWPFTableRow headerRow = rows.get(0);
        for (XWPFTableCell cell : headerRow.getTableCells()) {
          headers.add(safeTrim(cell.getText()));
        }

        for (int r = 0; r < rows.size(); r++) {
          XWPFTableRow row = rows.get(r);
          List<XWPFTableCell> cells = row.getTableCells();
          if (cells == null || cells.isEmpty()) continue;

          StringBuilder sb = new StringBuilder();
          sb.append("TABLE ROW ").append(r).append(":\n");
          for (int c = 0; c < cells.size(); c++) {
            String key;
            if (r == 0) key = "col" + c;
            else key = (c < headers.size() && !headers.get(c).isEmpty()) ? headers.get(c) : "col" + c;

            String val = safeTrim(cells.get(c).getText());
            if (val.isEmpty()) continue;
            sb.append("- ").append(key).append(": ").append(val).append("\n");
          }

          String rowText = sb.toString().trim();
          if (!rowText.isEmpty()) out.add(new Piece(idx, headingPath, rowText));
          idx++;
        }
      } else {
        idx++;
      }
    }

    return out;
  }

  private static String safeTrim(String s) {
    return s == null ? "" : s.trim();
  }

  private static int extractHeadingLevel(String style) {
    String digits = style.replaceAll("\\D+", "");
    if (!digits.isBlank()) {
      try { return Math.max(1, Integer.parseInt(digits)); } catch (Exception ignored) {}
    }
    return 1;
  }
}
