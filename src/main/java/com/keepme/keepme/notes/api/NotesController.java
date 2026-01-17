package com.keepme.keepme.notes.api;

import com.keepme.keepme.notes.model.Note;
import com.keepme.keepme.notes.service.NoteService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/notes")
public class NotesController {
	private final NoteService noteService;

	public NotesController(NoteService noteService) {
		this.noteService = noteService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public NoteResponse createNote(@RequestBody CreateNoteRequest request) {
		String userId = requireField(request.userId(), "userId");
		String content = requireField(request.content(), "content");
		Note note = noteService.createNote(userId, content);
		return NoteResponse.from(note);
	}

	@GetMapping
	public List<NoteResponse> listNotes(@RequestParam("userId") String userId) {
		String normalizedUserId = requireField(userId, "userId");
		return noteService.listNotes(normalizedUserId).stream()
			.map(NoteResponse::from)
			.toList();
	}

	@GetMapping("/{id}")
	public NoteResponse getNote(@PathVariable("id") UUID id) {
		return noteService.getNote(id)
			.map(NoteResponse::from)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteNote(@PathVariable("id") UUID id) {
		if (!noteService.deleteNote(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found");
		}
	}

	private String requireField(String value, String fieldName) {
		if (value == null || value.trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
		}
		return value.trim();
	}
}
