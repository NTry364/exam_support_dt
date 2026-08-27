CREATE EXTENSION IF NOT EXISTS vector;
ALTER TABLE exam_sp.exam_schedule ADD COLUMN IF NOT EXISTS embedding vector(768);
ALTER TABLE exam_sp.exam_room ADD COLUMN IF NOT EXISTS embedding vector(768);
ALTER TABLE exam_sp.documents ADD COLUMN IF NOT EXISTS embedding vector(768);
