package moz.ai.reminder.service;

import lombok.RequiredArgsConstructor;
import moz.ai.reminder.domain.Reminder;
import moz.ai.reminder.dto.ReminderRequest;
import moz.ai.reminder.dto.ReminderResponse;
import moz.ai.reminder.repository.ReminderRepository;
import moz.ai.reminder.service.ports.inp.ReminderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DefaultReminderService implements ReminderService {

	private final ReminderRepository reminderRepository;

	@Override
	public List<ReminderResponse> findAll() {
		return reminderRepository.findAll().stream()
				.map(ReminderResponse::from)
				.toList();
	}

	@Override
	public ReminderResponse findById(Long id) {
		Reminder entity = reminderRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리마인더를 찾을 수 없습니다. id=" + id));
		return ReminderResponse.from(entity);
	}

	@Override
	@Transactional
	public ReminderResponse create(ReminderRequest request) {
		Reminder entity = Reminder.builder()
				.title(request.getTitle())
				.build();
		return ReminderResponse.from(reminderRepository.save(entity));
	}

	@Override
	@Transactional
	public ReminderResponse update(Long id, ReminderRequest request) {
		Reminder entity = reminderRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리마인더를 찾을 수 없습니다. id=" + id));
		entity.setTitle(request.getTitle());
		return ReminderResponse.from(entity);
	}

	@Override
	@Transactional
	public ReminderResponse toggle(Long id) {
		Reminder entity = reminderRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리마인더를 찾을 수 없습니다. id=" + id));
		entity.setCompleted(!entity.isCompleted());
		return ReminderResponse.from(entity);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Reminder entity = reminderRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리마인더를 찾을 수 없습니다. id=" + id));
		reminderRepository.delete(entity);
	}
}
