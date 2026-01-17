package com.keepme.keepme.notes.api;

import com.keepme.keepme.notes.model.Note;
import java.time.Instant;
import java.util.UUID;

public record NoteResponse(UUID id, String userId, String content, Instant createdAt) {
	public static NoteResponse from(Note note) {
		return new NoteResponse(note.id(), note.userId(), note.content(), note.createdAt());
	}
}
