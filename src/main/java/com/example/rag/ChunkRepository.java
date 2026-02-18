package com.example.rag;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ChunkRepository {
  private final JdbcTemplate jdbc;

  public ChunkRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public void insertChunk(String docId, String heading, int paraStart, int paraEnd, String content, float[] embedding) {
    String sql = """
      INSERT INTO doc_chunk (doc_id, heading_path, para_start, para_end, content, embedding)
      VALUES (?, ?, ?, ?, ?, ?::vector)
      """;
    jdbc.update(sql, docId, heading, paraStart, paraEnd, content, PgVector.toSqlVector(embedding));
  }

  public List<DocChunk> searchTopK(String docId, float[] queryEmbedding, int topK) {
    String sql = """
      SELECT id, doc_id, heading_path, para_start, para_end, content,
             (embedding <=> ?::vector) AS dist
      FROM doc_chunk
      WHERE doc_id = ?
      ORDER BY dist ASC
      LIMIT ?
      """;

    return jdbc.query(sql,
        (rs, rowNum) -> new DocChunk(
            rs.getLong("id"),
            rs.getString("doc_id"),
            rs.getString("heading_path"),
            rs.getInt("para_start"),
            rs.getInt("para_end"),
            rs.getString("content"),
            rs.getDouble("dist")
        ),
        PgVector.toSqlVector(queryEmbedding),
        docId,
        topK
    );
  }

  public record DocChunk(
      long id,
      String docId,
      String headingPath,
      int paraStart,
      int paraEnd,
      String content,
      double dist
  ) {}
}
