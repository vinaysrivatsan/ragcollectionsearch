package com.example.rag;

import java.util.ArrayList;
import java.util.List;

public final class Chunker {
  private Chunker() {}

  public record Chunk(String headingPath, int paraStart, int paraEnd, String content) {}

  /**
   * Heading-aware chunking:
   * - Accumulates pieces under same heading
   * - Flushes when exceeding maxChars
   * - Adds overlap using tail of previous chunk
   */
  public static List<Chunk> chunk(List<DocxExtractor.Piece> pieces, int maxChars, int overlapChars) {
    List<Chunk> out = new ArrayList<>();
    if (pieces.isEmpty()) return out;

    String curHeading = null;
    StringBuilder buf = new StringBuilder();
    int bufStart = -1;
    int bufEnd = -1;
    String lastFlushed = "";

    for (DocxExtractor.Piece p : pieces) {
      if (curHeading == null) curHeading = p.headingPath();

      if (!p.headingPath().equals(curHeading)) {
        lastFlushed = flush(out, curHeading, bufStart, bufEnd, buf);
        buf.setLength(0);
        String overlap = tail(lastFlushed, overlapChars);
        if (!overlap.isBlank()) buf.append(overlap).append("\n");
        bufStart = -1;
        bufEnd = -1;
        curHeading = p.headingPath();
      }

      String text = p.text();
      if (text == null || text.isBlank()) continue;

      if (bufStart < 0) bufStart = p.index();
      bufEnd = p.index();

      if (buf.length() + text.length() + 1 > maxChars && buf.length() > 0) {
        lastFlushed = flush(out, curHeading, bufStart, bufEnd, buf);
        buf.setLength(0);
        String overlap = tail(lastFlushed, overlapChars);
        if (!overlap.isBlank()) buf.append(overlap).append("\n");
        bufStart = p.index();
        bufEnd = p.index();
      }

      buf.append(text).append("\n");
    }

    if (buf.length() > 0) flush(out, curHeading, bufStart, bufEnd, buf);

    return out;
  }

  private static String flush(List<Chunk> out, String heading, int start, int end, StringBuilder buf) {
    String content = buf.toString().trim();
    if (!content.isBlank()) out.add(new Chunk(heading, start, end, content));
    return content;
  }

  private static String tail(String s, int maxChars) {
    if (s == null) return "";
    if (s.length() <= maxChars) return s;
    return s.substring(Math.max(0, s.length() - maxChars));
  }
}
