package moz.ai.reminder.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
		assertThat(reminder.getId()).isNull();
	}

	@Test
	@DisplayName("Builder로 Reminder 생성 - 모든 필드 지정")
	void createWithBuilder_allFields() {
		Reminder reminder = Reminder.builder()
				.title("운동하기")
				.isCompleted(true)
				.build();

		assertThat(reminder.getTitle()).isEqualTo("운동하기");
		assertThat(reminder.isCompleted()).isTrue();
	}

	@Test
	@DisplayName("Setter로 완료 상태 토글")
	void toggleCompleted() {
		Reminder reminder = Reminder.builder()
				.title("장보기")
				.build();

		assertThat(reminder.isCompleted()).isFalse();

		reminder.setCompleted(true);
		assertThat(reminder.isCompleted()).isTrue();

		reminder.setCompleted(false);
		assertThat(reminder.isCompleted()).isFalse();
	}
}
