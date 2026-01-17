CREATE TABLE notes (
    id UUID PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    content VARCHAR(4000) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_notes_user_id_created_at
    ON notes (user_id, created_at DESC);
