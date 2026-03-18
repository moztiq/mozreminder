package moz.ai.reminder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import moz.ai.reminder.domain.Reminder;

@Getter
@AllArgsConstructor
@Builder
public class ReminderResponse {

	private Long id;
	private String title;
	private boolean isCompleted;

	public static ReminderResponse from(Reminder entity) {
		return ReminderResponse.builder()
				.id(entity.getId())
				.title(entity.getTitle())
				.isCompleted(entity.isCompleted())
				.build();
	}
}
