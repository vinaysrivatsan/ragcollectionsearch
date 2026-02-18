package com.example.rag;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
public class IngestService {
  private final OllamaClient ollama;
  private final ChunkRepository repo;
  private final RagConfig cfg;

  public IngestService(OllamaClient ollama, ChunkRepository repo, RagConfig cfg) {
    this.ollama = ollama;
    this.repo = repo;
    this.cfg = cfg;
  }

  public IngestResult ingestDocx(String docId, InputStream docxStream) throws Exception {
    int inserted = 0;
    int dim = -1;

    try (XWPFDocument doc = new XWPFDocument(docxStream)) {
      List<DocxExtractor.Piece> pieces = DocxExtractor.extract(doc);

      // Tune these for your doc:
      int maxChars = 1500;
      int overlapChars = 200;

      List<Chunker.Chunk> chunks = Chunker.chunk(pieces, maxChars, overlapChars);

      for (Chunker.Chunk c : chunks) {
        float[] emb = ollama.embed(cfg.getEmbedModel(), c.content());
        if (dim < 0) dim = emb.length;
        repo.insertChunk(docId, c.headingPath(), c.paraStart(), c.paraEnd(), c.content(), emb);
        inserted++;
      }
    }

    return new IngestResult(docId, inserted, dim);
  }

  public record IngestResult(String docId, int chunksInserted, int embeddingDim) {}
}
