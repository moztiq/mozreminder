package moz.ai.reminder.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReminderListTest {

	@Test
	@DisplayName("Builder로 ReminderList 생성 - 기본값 확인")
	void createWithBuilder_defaultValues() {
		ReminderList list = ReminderList.builder()
				.name("업무")
				.build();

		assertThat(list.getName()).isEqualTo("업무");
		assertThat(list.getColor()).isEqualTo("#007AFF");
		assertThat(list.isDefault()).isFalse();
		assertThat(list.getId()).isNull();
		assertThat(list.getCreatedAt()).isNull();
		assertThat(list.getUpdatedAt()).isNull();
	}

	@Test
	@DisplayName("Builder로 ReminderList 생성 - 모든 필드 지정")
	void createWithBuilder_allFields() {
		ReminderList list = ReminderList.builder()
				.name("쇼핑")
				.color("#FF3B30")
				.isDefault(true)
				.build();

		assertThat(list.getName()).isEqualTo("쇼핑");
		assertThat(list.getColor()).isEqualTo("#FF3B30");
		assertThat(list.isDefault()).isTrue();
	}

	@Test
	@DisplayName("NoArgsConstructor로 생성 후 Setter로 값 설정")
	void createWithNoArgsConstructor() {
		ReminderList list = new ReminderList();
		list.setName("개인");
		list.setColor("#34C759");

		assertThat(list.getName()).isEqualTo("개인");
		assertThat(list.getColor()).isEqualTo("#34C759");
	}

	@Test
	@DisplayName("Setter로 필드 수정")
	void updateWithSetter() {
		ReminderList list = ReminderList.builder()
				.name("업무")
				.color("#007AFF")
				.build();

		list.setName("업무 수정");
		list.setColor("#FF3B30");
		list.setDefault(true);

		assertThat(list.getName()).isEqualTo("업무 수정");
		assertThat(list.getColor()).isEqualTo("#FF3B30");
		assertThat(list.isDefault()).isTrue();
	}
}
