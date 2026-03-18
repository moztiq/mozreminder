package moz.ai.reminder.service;

import moz.ai.reminder.domain.ReminderList;
import moz.ai.reminder.dto.ReminderListRequest;
import moz.ai.reminder.dto.ReminderListResponse;
import moz.ai.reminder.service.ports.inp.ReminderListService;
import moz.ai.reminder.repository.ReminderListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ReminderListServiceTest {

	@Autowired
	private ReminderListService reminderListService;

	@Autowired
	private ReminderListRepository reminderListRepository;

	@BeforeEach
	void setUp() {
		reminderListRepository.deleteAll();
	}

	@Test
	@DisplayName("전체 리스트 조회")
	void findAll() {
		reminderListRepository.save(ReminderList.builder().name("업무").build());
		reminderListRepository.save(ReminderList.builder().name("개인").color("#34C759").build());

		List<ReminderListResponse> result = reminderListService.findAll();

		assertThat(result).hasSize(2);
		assertThat(result.get(0).getName()).isEqualTo("업무");
		assertThat(result.get(1).getName()).isEqualTo("개인");
	}

	@Test
	@DisplayName("ID로 리스트 조회 - 성공")
	void findById_success() {
		ReminderList saved = reminderListRepository.save(ReminderList.builder().name("업무").build());

		ReminderListResponse result = reminderListService.findById(saved.getId());

		assertThat(result.getId()).isEqualTo(saved.getId());
		assertThat(result.getName()).isEqualTo("업무");
	}

	@Test
	@DisplayName("ID로 리스트 조회 - 존재하지 않으면 예외")
	void findById_notFound() {
		assertThatThrownBy(() -> reminderListService.findById(99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("리스트를 찾을 수 없습니다");
	}

	@Test
	@DisplayName("리스트 생성 - 이름과 색상 지정")
	void create_withColor() {
		ReminderListRequest request = ReminderListRequest.builder()
				.name("쇼핑")
				.color("#FF3B30")
				.build();

		ReminderListResponse result = reminderListService.create(request);

		assertThat(result.getId()).isNotNull();
		assertThat(result.getName()).isEqualTo("쇼핑");
		assertThat(result.getColor()).isEqualTo("#FF3B30");
	}

	@Test
	@DisplayName("리스트 생성 - 색상 미지정 시 기본값")
	void create_defaultColor() {
		ReminderListRequest request = ReminderListRequest.builder()
				.name("업무")
				.build();

		ReminderListResponse result = reminderListService.create(request);

		assertThat(result.getColor()).isEqualTo("#007AFF");
	}

	@Test
	@DisplayName("리스트 수정 - 이름과 색상 변경")
	void update_success() {
		ReminderList saved = reminderListRepository.save(ReminderList.builder().name("업무").build());

		ReminderListRequest request = ReminderListRequest.builder()
				.name("업무 수정")
				.color("#FF9500")
				.build();

		ReminderListResponse result = reminderListService.update(saved.getId(), request);

		assertThat(result.getName()).isEqualTo("업무 수정");
		assertThat(result.getColor()).isEqualTo("#FF9500");
	}

	@Test
	@DisplayName("리스트 수정 - 존재하지 않으면 예외")
	void update_notFound() {
		ReminderListRequest request = ReminderListRequest.builder().name("없음").build();

		assertThatThrownBy(() -> reminderListService.update(99L, request))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("리스트 삭제 - 성공")
	void delete_success() {
		ReminderList saved = reminderListRepository.save(ReminderList.builder().name("쇼핑").build());

		reminderListService.delete(saved.getId());

		assertThat(reminderListRepository.findById(saved.getId())).isEmpty();
	}

	@Test
	@DisplayName("리스트 삭제 - 기본 리스트는 삭제 불가")
	void delete_defaultList_throwsException() {
		ReminderList defaultList = reminderListRepository.save(
				ReminderList.builder().name("미리 알림").isDefault(true).build());

		assertThatThrownBy(() -> reminderListService.delete(defaultList.getId()))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("기본 리스트는 삭제할 수 없습니다");
	}

	@Test
	@DisplayName("리스트 삭제 - 존재하지 않으면 예외")
	void delete_notFound() {
		assertThatThrownBy(() -> reminderListService.delete(99L))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
