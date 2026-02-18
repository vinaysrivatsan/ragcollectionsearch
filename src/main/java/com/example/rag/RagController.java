package com.example.rag;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/rag")
public class RagController {
  private final IngestService ingest;
  private final RagService rag;

  public RagController(IngestService ingest, RagService rag) {
    this.ingest = ingest;
    this.rag = rag;
  }

  @PostMapping(value = "/ingest", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public IngestService.IngestResult ingest(@RequestParam("docId") String docId,
                                           @RequestParam("file") MultipartFile file) throws Exception {
    return ingest.ingestDocx(docId, file.getInputStream());
  }

  @GetMapping("/ask")
  public RagService.RagAnswer ask(@RequestParam("docId") String docId,
                                  @RequestParam("q") String q) {
    return rag.ask(docId, q);
  }

  @GetMapping("/search")
  public java.util.List<ChunkRepository.DocChunk> search(@RequestParam("docId") String docId,
                                                         @RequestParam("q") String q) {
    return rag.searchOnly(docId, q);
  }

}
