CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS doc_chunk (
  id BIGSERIAL PRIMARY KEY,
  doc_id TEXT NOT NULL,
  heading_path TEXT,
  para_start INT,
  para_end INT,
  content TEXT NOT NULL,
  embedding vector(768) NOT NULL
);

CREATE INDEX IF NOT EXISTS doc_chunk_embedding_idx
ON doc_chunk
USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100);
