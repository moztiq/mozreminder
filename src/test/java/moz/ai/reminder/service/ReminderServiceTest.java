package moz.ai.reminder.service;

import moz.ai.reminder.domain.Priority;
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

import java.time.LocalDate;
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
	}

	@Test
	@DisplayName("완료 필터 조회")
	void findByCompleted() {
		reminderRepository.save(Reminder.builder().title("장보기").isCompleted(false).build());
		reminderRepository.save(Reminder.builder().title("운동하기").isCompleted(true).build());

		assertThat(reminderService.findByCompleted(false)).hasSize(1);
		assertThat(reminderService.findByCompleted(true)).hasSize(1);
	}

	@Test
	@DisplayName("오늘 마감 리마인더 조회")
	void findToday() {
		reminderRepository.save(Reminder.builder().title("오늘 할 일").dueDate(LocalDate.now()).build());
		reminderRepository.save(Reminder.builder().title("내일 할 일").dueDate(LocalDate.now().plusDays(1)).build());
		reminderRepository.save(Reminder.builder().title("날짜 없음").build());

		List<ReminderResponse> result = reminderService.findToday();

		assertThat(result).hasSize(1);
		assertThat(result.get(0).getTitle()).isEqualTo("오늘 할 일");
	}

	@Test
	@DisplayName("예정된 리마인더 조회 - 날짜순 정렬")
	void findScheduled() {
		reminderRepository.save(Reminder.builder().title("나중").dueDate(LocalDate.now().plusDays(3)).build());
		reminderRepository.save(Reminder.builder().title("먼저").dueDate(LocalDate.now().plusDays(1)).build());
		reminderRepository.save(Reminder.builder().title("날짜 없음").build());

		List<ReminderResponse> result = reminderService.findScheduled();

		assertThat(result).hasSize(2);
		assertThat(result.get(0).getTitle()).isEqualTo("먼저");
		assertThat(result.get(1).getTitle()).isEqualTo("나중");
	}

	@Test
	@DisplayName("리마인더 생성 - 메모, 날짜, 우선순위 포함")
	void create_withAllFields() {
		ReminderRequest request = ReminderRequest.builder()
				.title("장보기")
				.memo("우유, 빵")
				.dueDate(LocalDate.of(2026, 3, 20))
				.priority(Priority.HIGH)
				.build();

		ReminderResponse result = reminderService.create(request);

		assertThat(result.getTitle()).isEqualTo("장보기");
		assertThat(result.getMemo()).isEqualTo("우유, 빵");
		assertThat(result.getDueDate()).isEqualTo(LocalDate.of(2026, 3, 20));
		assertThat(result.getPriority()).isEqualTo(Priority.HIGH);
	}

	@Test
	@DisplayName("리마인더 생성 - 우선순위 미지정 시 NONE")
	void create_defaultPriority() {
		ReminderRequest request = ReminderRequest.builder().title("장보기").build();

		ReminderResponse result = reminderService.create(request);

		assertThat(result.getPriority()).isEqualTo(Priority.NONE);
	}

	@Test
	@DisplayName("리마인더 수정")
	void update() {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		ReminderRequest request = ReminderRequest.builder()
				.title("장보기 수정")
				.memo("메모 추가")
				.dueDate(LocalDate.of(2026, 3, 25))
				.priority(Priority.MEDIUM)
				.build();
		ReminderResponse result = reminderService.update(saved.getId(), request);

		assertThat(result.getTitle()).isEqualTo("장보기 수정");
		assertThat(result.getMemo()).isEqualTo("메모 추가");
		assertThat(result.getDueDate()).isEqualTo(LocalDate.of(2026, 3, 25));
		assertThat(result.getPriority()).isEqualTo(Priority.MEDIUM);
	}

	@Test
	@DisplayName("리마인더 완료 토글 - completedAt 설정/해제")
	void toggle_setsCompletedAt() {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());

		ReminderResponse toggled = reminderService.toggle(saved.getId());
		assertThat(toggled.isCompleted()).isTrue();
		assertThat(toggled.getCompletedAt()).isNotNull();

		ReminderResponse toggledBack = reminderService.toggle(saved.getId());
		assertThat(toggledBack.isCompleted()).isFalse();
		assertThat(toggledBack.getCompletedAt()).isNull();
	}

	@Test
	@DisplayName("리마인더 삭제")
	void delete_success() {
		Reminder saved = reminderRepository.save(Reminder.builder().title("장보기").build());
		reminderService.delete(saved.getId());
		assertThat(reminderRepository.findById(saved.getId())).isEmpty();
	}

	@Test
	@DisplayName("존재하지 않는 리마인더 조회 시 예외")
	void findById_notFound() {
		assertThatThrownBy(() -> reminderService.findById(99L))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
