package moz.ai.reminder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class SmartListCountResponse {

	private long today;
	private long scheduled;
	private long all;
	private long completed;
}
