package moz.ai.reminder.controller;

import tools.jackson.databind.ObjectMapper;
import moz.ai.reminder.domain.ReminderList;
import moz.ai.reminder.dto.ReminderListRequest;
import moz.ai.reminder.repository.ReminderListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReminderListControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ReminderListRepository reminderListRepository;

	@BeforeEach
	void setUp() {
		reminderListRepository.deleteAll();
	}

	@Test
	@DisplayName("GET /api/lists — 전체 리스트 조회")
	void findAll() throws Exception {
		reminderListRepository.save(ReminderList.builder().name("업무").build());
		reminderListRepository.save(ReminderList.builder().name("개인").color("#34C759").build());

		mockMvc.perform(get("/api/lists"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].name").value("업무"))
				.andExpect(jsonPath("$[1].name").value("개인"));
	}

	@Test
	@DisplayName("GET /api/lists/{id} — 리스트 단건 조회")
	void findById() throws Exception {
		ReminderList saved = reminderListRepository.save(ReminderList.builder().name("업무").build());

		mockMvc.perform(get("/api/lists/{id}", saved.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(saved.getId()))
				.andExpect(jsonPath("$.name").value("업무"))
				.andExpect(jsonPath("$.color").value("#007AFF"));
	}

	@Test
	@DisplayName("GET /api/lists/{id} — 존재하지 않는 리스트 조회 시 404")
	void findById_notFound() throws Exception {
		mockMvc.perform(get("/api/lists/{id}", 99L))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value(containsString("리스트를 찾을 수 없습니다")));
	}

	@Test
	@DisplayName("POST /api/lists — 리스트 생성")
	void create() throws Exception {
		ReminderListRequest request = ReminderListRequest.builder()
				.name("쇼핑")
				.color("#FF3B30")
				.build();

		mockMvc.perform(post("/api/lists")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value("쇼핑"))
				.andExpect(jsonPath("$.color").value("#FF3B30"));
	}

	@Test
	@DisplayName("POST /api/lists — 색상 미지정 시 기본값")
	void create_defaultColor() throws Exception {
		ReminderListRequest request = ReminderListRequest.builder()
				.name("업무")
				.build();

		mockMvc.perform(post("/api/lists")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.color").value("#007AFF"));
	}

	@Test
	@DisplayName("PUT /api/lists/{id} — 리스트 수정")
	void update() throws Exception {
		ReminderList saved = reminderListRepository.save(ReminderList.builder().name("업무").build());

		ReminderListRequest request = ReminderListRequest.builder()
				.name("업무 수정")
				.color("#FF9500")
				.build();

		mockMvc.perform(put("/api/lists/{id}", saved.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("업무 수정"))
				.andExpect(jsonPath("$.color").value("#FF9500"));
	}

	@Test
	@DisplayName("PUT /api/lists/{id} — 존재하지 않는 리스트 수정 시 404")
	void update_notFound() throws Exception {
		ReminderListRequest request = ReminderListRequest.builder().name("없음").build();

		mockMvc.perform(put("/api/lists/{id}", 99L)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("DELETE /api/lists/{id} — 리스트 삭제")
	void deleteList() throws Exception {
		ReminderList saved = reminderListRepository.save(ReminderList.builder().name("쇼핑").build());

		mockMvc.perform(delete("/api/lists/{id}", saved.getId()))
				.andExpect(status().isNoContent());
	}

	@Test
	@DisplayName("DELETE /api/lists/{id} — 기본 리스트 삭제 시 409")
	void deleteList_defaultList() throws Exception {
		ReminderList defaultList = reminderListRepository.save(
				ReminderList.builder().name("미리 알림").isDefault(true).build());

		mockMvc.perform(delete("/api/lists/{id}", defaultList.getId()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.message").value(containsString("기본 리스트는 삭제할 수 없습니다")));
	}

	@Test
	@DisplayName("DELETE /api/lists/{id} — 존재하지 않는 리스트 삭제 시 404")
	void deleteList_notFound() throws Exception {
		mockMvc.perform(delete("/api/lists/{id}", 99L))
				.andExpect(status().isNotFound());
	}
}
