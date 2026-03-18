package moz.ai.reminder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import moz.ai.reminder.domain.Priority;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReminderRequest {

	private String title;
	private String memo;
	private LocalDate dueDate;
	private Priority priority;
	private Long listId;
}
