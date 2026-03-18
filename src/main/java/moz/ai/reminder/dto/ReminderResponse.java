package moz.ai.reminder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import moz.ai.reminder.domain.Priority;
import moz.ai.reminder.domain.Reminder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Builder
public class ReminderResponse {

	private Long id;
	private String title;
	private String memo;
	private LocalDate dueDate;
	private Priority priority;
	private boolean isCompleted;
	private LocalDateTime completedAt;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private Long listId;

	public static ReminderResponse from(Reminder entity) {
		return ReminderResponse.builder()
				.id(entity.getId())
				.title(entity.getTitle())
				.memo(entity.getMemo())
				.dueDate(entity.getDueDate())
				.priority(entity.getPriority())
				.isCompleted(entity.isCompleted())
				.completedAt(entity.getCompletedAt())
				.createdAt(entity.getCreatedAt())
				.updatedAt(entity.getUpdatedAt())
				.listId(entity.getReminderList() != null ? entity.getReminderList().getId() : null)
				.build();
	}
}
