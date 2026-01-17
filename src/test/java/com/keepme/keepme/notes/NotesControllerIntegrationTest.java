package com.keepme.keepme.notes;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.keepme.keepme.notes.api.CreateNoteRequest;
import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NotesControllerIntegrationTest {
	@Autowired
	private ObjectMapper objectMapper;

	@Value("${local.server.port}")
	private int port;

	private RestTemplate restTemplate;

	@BeforeEach
	void setUp() {
		restTemplate = new RestTemplate();
		restTemplate.setErrorHandler(new DefaultResponseErrorHandler() {
			@Override
			public boolean hasError(ClientHttpResponse response) throws IOException {
				return false;
			}
		});
	}

	@Test
	void createAndListNotes() throws Exception {
		String userId = "user-" + UUID.randomUUID();
		String content = "first note";

		createNote(userId, content);

		ResponseEntity<String> response = restTemplate.getForEntity(
			baseUrl() + "/api/notes?userId={userId}",
			String.class,
			userId
		);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		JsonNode list = objectMapper.readTree(response.getBody());
		assertThat(list.size()).isEqualTo(1);
		assertThat(list.get(0).get("content").asText()).isEqualTo(content);
		assertThat(list.get(0).get("userId").asText()).isEqualTo(userId);
	}

	@Test
	void getNoteById() throws Exception {
		String userId = "user-" + UUID.randomUUID();
		String content = "find me";

		UUID noteId = createNote(userId, content);

		ResponseEntity<String> response = restTemplate.getForEntity(
			baseUrl() + "/api/notes/{id}",
			String.class,
			noteId
		);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		JsonNode note = objectMapper.readTree(response.getBody());
		assertThat(note.get("id").asText()).isEqualTo(noteId.toString());
		assertThat(note.get("content").asText()).isEqualTo(content);
	}

	@Test
	void deleteNoteRemovesIt() throws Exception {
		String userId = "user-" + UUID.randomUUID();
		UUID noteId = createNote(userId, "to delete");

		ResponseEntity<String> deleteResponse = restTemplate.exchange(
			baseUrl() + "/api/notes/{id}",
			HttpMethod.DELETE,
			HttpEntity.EMPTY,
			String.class,
			noteId
		);
		assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

		ResponseEntity<String> getResponse = restTemplate.getForEntity(
			baseUrl() + "/api/notes/{id}",
			String.class,
			noteId
		);
		assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
	}

	private UUID createNote(String userId, String content) throws Exception {
		ResponseEntity<String> response = restTemplate.postForEntity(
			baseUrl() + "/api/notes",
			new CreateNoteRequest(userId, content),
			String.class
		);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		JsonNode note = objectMapper.readTree(response.getBody());
		return UUID.fromString(note.get("id").asText());
	}

	private String baseUrl() {
		return "http://localhost:" + port;
	}
}
