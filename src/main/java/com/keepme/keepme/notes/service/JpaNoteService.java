package com.keepme.keepme.notes.service;

import com.keepme.keepme.notes.model.Note;
import com.keepme.keepme.notes.persistence.NoteEntity;
import com.keepme.keepme.notes.persistence.NoteRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class JpaNoteService implements NoteService {
	private final NoteRepository noteRepository;

	public JpaNoteService(NoteRepository noteRepository) {
		this.noteRepository = noteRepository;
	}

	@Override
	public Note createNote(String userId, String content) {
		NoteEntity entity = new NoteEntity(null, userId, content, Instant.now());
		return toModel(noteRepository.save(entity));
	}

	@Override
	public List<Note> listNotes(String userId) {
		return noteRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
			.map(this::toModel)
			.toList();
	}

	@Override
	public Optional<Note> getNote(UUID id) {
		return noteRepository.findById(id).map(this::toModel);
	}

	@Override
	public boolean deleteNote(UUID id) {
		if (!noteRepository.existsById(id)) {
			return false;
		}
		noteRepository.deleteById(id);
		return true;
	}

	private Note toModel(NoteEntity entity) {
		return new Note(entity.getId(), entity.getUserId(), entity.getContent(), entity.getCreatedAt());
	}
}
