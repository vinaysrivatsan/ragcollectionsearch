package com.example.rag;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rag")
public class RagConfig {
  private String ollamaBaseUrl;
  private String embedModel;
  private String chatModel;
  private int topK = 6;
  private int maxContextChars = 14000;

  public String getOllamaBaseUrl() { return ollamaBaseUrl; }
  public void setOllamaBaseUrl(String ollamaBaseUrl) { this.ollamaBaseUrl = ollamaBaseUrl; }

  public String getEmbedModel() { return embedModel; }
  public void setEmbedModel(String embedModel) { this.embedModel = embedModel; }

  public String getChatModel() { return chatModel; }
  public void setChatModel(String chatModel) { this.chatModel = chatModel; }

  public int getTopK() { return topK; }
  public void setTopK(int topK) { this.topK = topK; }

  public int getMaxContextChars() { return maxContextChars; }
  public void setMaxContextChars(int maxContextChars) { this.maxContextChars = maxContextChars; }
}
