package com.example.rag;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;


@Component
public class OllamaClient {
  private final WebClient webClient;

  public OllamaClient(RagConfig cfg) {
    this.webClient = WebClient.builder()
        .baseUrl(cfg.getOllamaBaseUrl())
        .build();
  }

  public float[] embed(String model, String text) {
    JsonNode resp = webClient.post()
            .uri("/api/embeddings")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(new EmbReq(model, text))
            .retrieve()
            .bodyToMono(JsonNode.class)
            .timeout(Duration.ofSeconds(60))
            .block();


    if (resp == null || resp.get("embedding") == null) {
      throw new RuntimeException("Ollama embeddings response missing 'embedding'");
    }

    JsonNode arr = resp.get("embedding");
    float[] v = new float[arr.size()];
    for (int i = 0; i < arr.size(); i++) {
      v[i] = (float) arr.get(i).asDouble();
    }

    // L2 normalize (recommended for cosine similarity)
    double norm = 0.0;
    for (float x : v) norm += (double) x * x;
    norm = Math.sqrt(norm);
    if (norm > 0) {
      for (int i = 0; i < v.length; i++) v[i] /= (float) norm;
    }
    return v;
  }

  public String chat(String model, String system, String user) {
    JsonNode resp = webClient.post()
            .uri("/api/chat")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(new ChatReq(model, system, user))
            .retrieve()
            .bodyToMono(JsonNode.class)
            .timeout(Duration.ofSeconds(300))
            .block();


    if (resp == null || resp.get("message") == null || resp.get("message").get("content") == null) {
      throw new RuntimeException("Ollama chat response missing message.content");
    }
    return resp.get("message").get("content").asText();
  }

  public record EmbReq(String model, String prompt) {}

  public record ChatReq(
          String model,
          java.util.List<Message> messages,
          boolean stream,
          java.util.Map<String, Object> options
  ) {
    public ChatReq(String model, String system, String user) {
      this(
              model,
              java.util.List.of(new Message("system", system), new Message("user", user)),
              false,
              java.util.Map.of(
                      "num_predict", 200,   // cap output tokens
                      "temperature", 0.2
              )
      );
    }
  }




  public record Message(String role, String content) {}
}
