package com.example.rag;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {
  private final OllamaClient ollama;
  private final ChunkRepository repo;
  private final RagConfig cfg;

  public RagService(OllamaClient ollama, ChunkRepository repo, RagConfig cfg) {
    this.ollama = ollama;
    this.repo = repo;
    this.cfg = cfg;
  }

  public RagAnswer ask(String docId, String question) {
    float[] qEmb = ollama.embed(cfg.getEmbedModel(), question);
    List<ChunkRepository.DocChunk> top = repo.searchTopK(docId, qEmb, cfg.getTopK());

    String context = buildContext(top, cfg.getMaxContextChars());

    String system = """
      You are a careful assistant.
      Answer ONLY using the provided CONTEXT.
      If the context is insufficient, say exactly what is missing.
      Always cite sources using bracket IDs like [id:123].
      Do not invent facts.
      """;

    String user = "QUESTION:\n" + question +
        "\n\nCONTEXT (excerpts from the document):\n" + context +
        "\n\nINSTRUCTIONS:\n- Provide a clear answer grounded in CONTEXT.\n- Add citations like [id:123] after each important claim.";

    String answer = ollama.chat(cfg.getChatModel(), system, user);
    return new RagAnswer(answer, top);
  }

  private String buildContext(List<ChunkRepository.DocChunk> chunks, int maxChars) {
    StringBuilder sb = new StringBuilder();
    for (var c : chunks) {
      String block =
          "[id:" + c.id() + "] " + c.headingPath() + " (para " + c.paraStart() + "-" + c.paraEnd() + ")\n" +
          c.content() + "\n\n---\n\n";
      if (sb.length() + block.length() > maxChars) break;
      sb.append(block);
    }
    return sb.toString();
  }

  public record RagAnswer(String answer, List<ChunkRepository.DocChunk> sources) {}

  public java.util.List<ChunkRepository.DocChunk> searchOnly(String docId, String question) {
    float[] qEmb = ollama.embed(cfg.getEmbedModel(), question);
    return repo.searchTopK(docId, qEmb, cfg.getTopK());
  }
}
