package com.keepme.keepme.notes.model;

import java.time.Instant;
import java.util.UUID;

public record Note(UUID id, String userId, String content, Instant createdAt) {
}
