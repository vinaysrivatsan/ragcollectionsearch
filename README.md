# RAG: Spring Boot + Ollama + pgvector (Postgres) — DOCX Q&A

This project provides:
- `POST /rag/ingest?docId=...` — upload a `.docx`, extract text + tables, chunk by headings, embed via Ollama, store in Postgres (pgvector)
- `GET /rag/ask?q=...&docId=...` — embed query, vector search top-K, call Ollama chat model, return answer with citations + sources

## Prereqs
- Docker (for Postgres + pgvector)
- Ollama running locally (default: http://localhost:11434)

Pull models:
```bash
ollama pull nomic-embed-text
ollama pull llama3.1:8b
```

## Start Postgres (pgvector)
```bash
docker compose up -d
```

Database: `ragdb` | user: `rag` | pass: `rag` at `localhost:5432`.

Schema is auto-created on boot via `src/main/resources/db/init.sql`.

## Run the app
If you already have Gradle:
```bash
gradle bootRun
```

If you want the Gradle wrapper jar, run once:
```bash
gradle wrapper
./gradlew bootRun
```

## Ingest your DOCX
```bash
curl -F "docId=wallet-report" -F "file=@"/path/to/Final Project Report.docx"" \
  http://localhost:8080/rag/ingest
```

## Ask questions
```bash
curl "http://localhost:8080/rag/ask?docId=wallet-report&q=List%20functional%20requirements%20and%20non-functional%20requirements"
```

## Notes
- Word docs do not have stable page numbers. Citations use `heading_path` + paragraph indices.
- Tables are extracted into text blocks so they can be retrieved.
