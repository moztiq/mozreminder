package moz.ai.reminder.service;

import moz.ai.reminder.domain.Reminder;
import moz.ai.reminder.dto.ReminderRequest;
import moz.ai.reminder.dto.ReminderResponse;
import moz.ai.reminder.repository.ReminderRepository;
import moz.ai.reminder.service.ports.inp.ReminderService;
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
class ReminderServiceTest {

	@Autowired
	private ReminderService reminderService;

	@Autowired
	private ReminderRepository reminderRepository;

	@BeforeEach
	void setUp() {
		reminderRepository.deleteAll();
	}

	@Test
	@DisplayName("전체 리마인더 조회")
	void findAll() {
		reminderRepository.save(Reminder.builder().title("장보기").build());
		reminderRepository.save(Reminder.builder().title("운동하기").build());

		List<ReminderResponse> result = reminderService.findAll();

		assertThat(result).hasSize(2);
		assertThat(result.get(0).getTitle()).isEqualTo("장보기");
		assertThat(result.get(1).getTitle()).isEqualTo("운동하기");
	}

	@Test
	@DisplayName("ID로 리마인더 조회 - 성공")
	void findById_success() {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		ReminderResponse result = reminderService.findById(saved.getId());

		assertThat(result.getTitle()).isEqualTo("장보기");
		assertThat(result.isCompleted()).isFalse();
	}

	@Test
	@DisplayName("ID로 리마인더 조회 - 존재하지 않으면 예외")
	void findById_notFound() {
		assertThatThrownBy(() -> reminderService.findById(99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("리마인더를 찾을 수 없습니다");
	}

	@Test
	@DisplayName("리마인더 생성")
	void create() {
		ReminderRequest request = ReminderRequest.builder().title("장보기").build();

		ReminderResponse result = reminderService.create(request);

		assertThat(result.getId()).isNotNull();
		assertThat(result.getTitle()).isEqualTo("장보기");
		assertThat(result.isCompleted()).isFalse();
	}

	@Test
	@DisplayName("리마인더 수정")
	void update() {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		ReminderRequest request = ReminderRequest.builder().title("장보기 수정").build();
		ReminderResponse result = reminderService.update(saved.getId(), request);

		assertThat(result.getTitle()).isEqualTo("장보기 수정");
	}

	@Test
	@DisplayName("리마인더 완료 토글")
	void toggle() {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		ReminderResponse toggled = reminderService.toggle(saved.getId());
		assertThat(toggled.isCompleted()).isTrue();

		ReminderResponse toggledBack = reminderService.toggle(saved.getId());
		assertThat(toggledBack.isCompleted()).isFalse();
	}

	@Test
	@DisplayName("리마인더 삭제")
	void delete_success() {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		reminderService.delete(saved.getId());

		assertThat(reminderRepository.findById(saved.getId())).isEmpty();
	}

	@Test
	@DisplayName("리마인더 삭제 - 존재하지 않으면 예외")
	void delete_notFound() {
		assertThatThrownBy(() -> reminderService.delete(99L))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
