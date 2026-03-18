package moz.ai.reminder.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ReminderTest {

	@Test
	@DisplayName("Builder로 Reminder 생성 - 기본값 확인")
	void createWithBuilder_defaultValues() {
		Reminder reminder = Reminder.builder()
				.title("장보기")
				.build();

		assertThat(reminder.getTitle()).isEqualTo("장보기");
		assertThat(reminder.isCompleted()).isFalse();
		assertThat(reminder.getPriority()).isEqualTo(Priority.NONE);
		assertThat(reminder.getMemo()).isNull();
		assertThat(reminder.getDueDate()).isNull();
		assertThat(reminder.getCompletedAt()).isNull();
	}

	@Test
	@DisplayName("Builder로 Reminder 생성 - 모든 필드 지정")
	void createWithBuilder_allFields() {
		Reminder reminder = Reminder.builder()
				.title("운동하기")
				.memo("헬스장 가기")
				.dueDate(LocalDate.of(2026, 3, 20))
				.priority(Priority.HIGH)
				.isCompleted(true)
				.build();

		assertThat(reminder.getTitle()).isEqualTo("운동하기");
		assertThat(reminder.getMemo()).isEqualTo("헬스장 가기");
		assertThat(reminder.getDueDate()).isEqualTo(LocalDate.of(2026, 3, 20));
		assertThat(reminder.getPriority()).isEqualTo(Priority.HIGH);
		assertThat(reminder.isCompleted()).isTrue();
	}

	@Test
	@DisplayName("Setter로 완료 상태 토글")
	void toggleCompleted() {
		Reminder reminder = Reminder.builder().title("장보기").build();

		reminder.setCompleted(true);
		assertThat(reminder.isCompleted()).isTrue();

		reminder.setCompleted(false);
		assertThat(reminder.isCompleted()).isFalse();
	}

	@Test
	@DisplayName("Setter로 우선순위 변경")
	void changePriority() {
		Reminder reminder = Reminder.builder().title("장보기").build();
		assertThat(reminder.getPriority()).isEqualTo(Priority.NONE);

		reminder.setPriority(Priority.HIGH);
		assertThat(reminder.getPriority()).isEqualTo(Priority.HIGH);
	}
}
