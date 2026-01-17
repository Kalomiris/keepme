package com.keepme.keepme.notes.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<NoteEntity, UUID> {
	List<NoteEntity> findByUserIdOrderByCreatedAtDesc(String userId);
}
