package moz.ai.reminder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import moz.ai.reminder.domain.ReminderList;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Builder
public class ReminderListResponse {

	private Long id;
	private String name;
	private String color;
	private boolean isDefault;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

	public static ReminderListResponse from(ReminderList entity) {
		return ReminderListResponse.builder()
				.id(entity.getId())
				.name(entity.getName())
				.color(entity.getColor())
				.isDefault(entity.isDefault())
				.createdAt(entity.getCreatedAt())
				.updatedAt(entity.getUpdatedAt())
				.build();
	}
}
