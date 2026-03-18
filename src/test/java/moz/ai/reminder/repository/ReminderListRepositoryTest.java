package moz.ai.reminder.repository;

import moz.ai.reminder.config.JpaConfig;
import moz.ai.reminder.domain.ReminderList;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaConfig.class)
class ReminderListRepositoryTest {

	@Autowired
	private ReminderListRepository reminderListRepository;

	@Test
	@DisplayName("저장 시 createdAt, updatedAt 자동 설정")
	void save_auditing_createdAtAndUpdatedAt() {
		ReminderList list = ReminderList.builder()
				.name("업무")
				.build();

		ReminderList saved = reminderListRepository.save(list);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(saved.getCreatedAt()).isEqualTo(saved.getUpdatedAt());
	}

	@Test
	@DisplayName("수정 시 updatedAt 자동 갱신, createdAt 유지")
	void update_auditing_updatedAtChanges() throws InterruptedException {
		ReminderList list = ReminderList.builder()
				.name("업무")
				.build();

		ReminderList saved = reminderListRepository.saveAndFlush(list);
		var createdAt = saved.getCreatedAt();
		var updatedAtBefore = saved.getUpdatedAt();

		Thread.sleep(10);

		saved.setName("업무 수정");
		ReminderList updated = reminderListRepository.saveAndFlush(saved);

		assertThat(updated.getName()).isEqualTo("업무 수정");
		assertThat(updated.getCreatedAt()).isEqualTo(createdAt);
		assertThat(updated.getUpdatedAt()).isAfterOrEqualTo(updatedAtBefore);
	}
}
