package moz.ai.reminder.controller;

import moz.ai.reminder.domain.Reminder;
import moz.ai.reminder.dto.ReminderRequest;
import moz.ai.reminder.repository.ReminderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReminderControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ReminderRepository reminderRepository;

	@BeforeEach
	void setUp() {
		reminderRepository.deleteAll();
	}

	@Test
	@DisplayName("GET /api/reminders — 전체 리마인더 조회")
	void findAll() throws Exception {
		reminderRepository.save(Reminder.builder().title("장보기").build());
		reminderRepository.save(Reminder.builder().title("운동하기").build());

		mockMvc.perform(get("/api/reminders"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].title").value("장보기"))
				.andExpect(jsonPath("$[1].title").value("운동하기"));
	}

	@Test
	@DisplayName("GET /api/reminders/{id} — 리마인더 단건 조회")
	void findById() throws Exception {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		mockMvc.perform(get("/api/reminders/{id}", saved.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("장보기"))
				.andExpect(jsonPath("$.completed").value(false));
	}

	@Test
	@DisplayName("GET /api/reminders/{id} — 존재하지 않으면 404")
	void findById_notFound() throws Exception {
		mockMvc.perform(get("/api/reminders/{id}", 99L))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("POST /api/reminders — 리마인더 생성")
	void create() throws Exception {
		ReminderRequest request = ReminderRequest.builder().title("장보기").build();

		mockMvc.perform(post("/api/reminders")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.title").value("장보기"))
				.andExpect(jsonPath("$.completed").value(false));
	}

	@Test
	@DisplayName("PUT /api/reminders/{id} — 리마인더 수정")
	void update() throws Exception {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());
		ReminderRequest request = ReminderRequest.builder().title("장보기 수정").build();

		mockMvc.perform(put("/api/reminders/{id}", saved.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("장보기 수정"));
	}

	@Test
	@DisplayName("PUT /api/reminders/{id} — 존재하지 않으면 404")
	void update_notFound() throws Exception {
		ReminderRequest request = ReminderRequest.builder().title("없음").build();

		mockMvc.perform(put("/api/reminders/{id}", 99L)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("PATCH /api/reminders/{id}/toggle — 완료 토글")
	void toggle() throws Exception {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		mockMvc.perform(patch("/api/reminders/{id}/toggle", saved.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(true));

		mockMvc.perform(patch("/api/reminders/{id}/toggle", saved.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(false));
	}

	@Test
	@DisplayName("PATCH /api/reminders/{id}/toggle — 존재하지 않으면 404")
	void toggle_notFound() throws Exception {
		mockMvc.perform(patch("/api/reminders/{id}/toggle", 99L))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("DELETE /api/reminders/{id} — 리마인더 삭제")
	void deleteReminder() throws Exception {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		mockMvc.perform(delete("/api/reminders/{id}", saved.getId()))
				.andExpect(status().isNoContent());
	}

	@Test
	@DisplayName("DELETE /api/reminders/{id} — 존재하지 않으면 404")
	void deleteReminder_notFound() throws Exception {
		mockMvc.perform(delete("/api/reminders/{id}", 99L))
				.andExpect(status().isNotFound());
	}
}
