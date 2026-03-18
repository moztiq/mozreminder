package moz.ai.reminder.controller;

import moz.ai.reminder.domain.Priority;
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

import java.time.LocalDate;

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
				.andExpect(jsonPath("$", hasSize(2)));
	}

	@Test
	@DisplayName("GET /api/reminders?completed=false — 미완료 필터")
	void findAll_completedFilter() throws Exception {
		reminderRepository.save(Reminder.builder().title("미완료").isCompleted(false).build());
		reminderRepository.save(Reminder.builder().title("완료").isCompleted(true).build());

		mockMvc.perform(get("/api/reminders").param("completed", "false"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].title").value("미완료"));
	}

	@Test
	@DisplayName("GET /api/reminders/today — 오늘 마감 리마인더")
	void findToday() throws Exception {
		reminderRepository.save(Reminder.builder().title("오늘").dueDate(LocalDate.now()).build());
		reminderRepository.save(Reminder.builder().title("내일").dueDate(LocalDate.now().plusDays(1)).build());

		mockMvc.perform(get("/api/reminders/today"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].title").value("오늘"));
	}

	@Test
	@DisplayName("GET /api/reminders/scheduled — 예정된 리마인더")
	void findScheduled() throws Exception {
		reminderRepository.save(Reminder.builder().title("나중").dueDate(LocalDate.now().plusDays(3)).build());
		reminderRepository.save(Reminder.builder().title("먼저").dueDate(LocalDate.now().plusDays(1)).build());
		reminderRepository.save(Reminder.builder().title("날짜 없음").build());

		mockMvc.perform(get("/api/reminders/scheduled"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].title").value("먼저"));
	}

	@Test
	@DisplayName("POST /api/reminders — 메모, 날짜, 우선순위 포함 생성")
	void create_withAllFields() throws Exception {
		ReminderRequest request = ReminderRequest.builder()
				.title("장보기")
				.memo("우유, 빵")
				.dueDate(LocalDate.of(2026, 3, 20))
				.priority(Priority.HIGH)
				.build();

		mockMvc.perform(post("/api/reminders")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.title").value("장보기"))
				.andExpect(jsonPath("$.memo").value("우유, 빵"))
				.andExpect(jsonPath("$.dueDate").value("2026-03-20"))
				.andExpect(jsonPath("$.priority").value("HIGH"));
	}

	@Test
	@DisplayName("PUT /api/reminders/{id} — 리마인더 수정")
	void update() throws Exception {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());
		ReminderRequest request = ReminderRequest.builder()
				.title("수정됨")
				.memo("메모")
				.priority(Priority.LOW)
				.build();

		mockMvc.perform(put("/api/reminders/{id}", saved.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("수정됨"))
				.andExpect(jsonPath("$.memo").value("메모"))
				.andExpect(jsonPath("$.priority").value("LOW"));
	}

	@Test
	@DisplayName("PATCH /api/reminders/{id}/toggle — 완료 토글 시 completedAt 설정")
	void toggle() throws Exception {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		mockMvc.perform(patch("/api/reminders/{id}/toggle", saved.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(true))
				.andExpect(jsonPath("$.completedAt").isNotEmpty());
	}

	@Test
	@DisplayName("DELETE /api/reminders/{id} — 리마인더 삭제")
	void deleteReminder() throws Exception {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		mockMvc.perform(delete("/api/reminders/{id}", saved.getId()))
				.andExpect(status().isNoContent());
	}

	@Test
	@DisplayName("GET /api/reminders/{id} — 존재하지 않으면 404")
	void findById_notFound() throws Exception {
		mockMvc.perform(get("/api/reminders/{id}", 99L))
				.andExpect(status().isNotFound());
	}
}
