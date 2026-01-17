package com.keepme.keepme.notes.service;

import com.keepme.keepme.notes.model.Note;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteService {
	Note createNote(String userId, String content);

	List<Note> listNotes(String userId);

	Optional<Note> getNote(UUID id);

	boolean deleteNote(UUID id);
}
