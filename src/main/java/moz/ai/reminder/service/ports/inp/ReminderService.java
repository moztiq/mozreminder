package moz.ai.reminder.service.ports.inp;

import moz.ai.reminder.dto.ReminderRequest;
import moz.ai.reminder.dto.ReminderResponse;
import moz.ai.reminder.dto.SmartListCountResponse;

import java.util.List;

public interface ReminderService {

	List<ReminderResponse> findAll();

	List<ReminderResponse> findByListId(Long listId);

	List<ReminderResponse> findByCompleted(boolean completed);

	List<ReminderResponse> findToday();

	List<ReminderResponse> findScheduled();

	ReminderResponse findById(Long id);

	ReminderResponse create(ReminderRequest request);

	ReminderResponse update(Long id, ReminderRequest request);

	ReminderResponse toggle(Long id);

	void delete(Long id);

	SmartListCountResponse getCounts();
}
