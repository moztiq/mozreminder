package moz.ai.reminder.service;

import lombok.RequiredArgsConstructor;
import moz.ai.reminder.domain.Priority;
import moz.ai.reminder.domain.Reminder;
import moz.ai.reminder.domain.ReminderList;
import moz.ai.reminder.dto.ReminderRequest;
import moz.ai.reminder.dto.ReminderResponse;
import moz.ai.reminder.dto.SmartListCountResponse;
import moz.ai.reminder.repository.ReminderListRepository;
import moz.ai.reminder.repository.ReminderRepository;
import moz.ai.reminder.service.ports.inp.ReminderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DefaultReminderService implements ReminderService {

	private final ReminderRepository reminderRepository;
	private final ReminderListRepository reminderListRepository;

	@Override
	public List<ReminderResponse> findAll() {
		return reminderRepository.findAll().stream()
				.map(ReminderResponse::from)
				.toList();
	}

	@Override
	public List<ReminderResponse> findByListId(Long listId) {
		return reminderRepository.findByReminderListId(listId).stream()
				.map(ReminderResponse::from)
				.toList();
	}

	@Override
	public List<ReminderResponse> findByCompleted(boolean completed) {
		return reminderRepository.findByIsCompleted(completed).stream()
				.map(ReminderResponse::from)
				.toList();
	}

	@Override
	public List<ReminderResponse> findToday() {
		return reminderRepository.findByDueDateAndIsCompleted(LocalDate.now(), false).stream()
				.map(ReminderResponse::from)
				.toList();
	}

	@Override
	public List<ReminderResponse> findScheduled() {
		return reminderRepository.findByDueDateIsNotNullAndIsCompletedOrderByDueDateAsc(false).stream()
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
				.memo(request.getMemo())
				.dueDate(request.getDueDate())
				.priority(request.getPriority() != null ? request.getPriority() : Priority.NONE)
				.build();
		if (request.getListId() != null) {
			ReminderList list = reminderListRepository.findById(request.getListId())
					.orElseThrow(() -> new IllegalArgumentException("리스트를 찾을 수 없습니다. id=" + request.getListId()));
			entity.setReminderList(list);
		}
		return ReminderResponse.from(reminderRepository.save(entity));
	}

	@Override
	@Transactional
	public ReminderResponse update(Long id, ReminderRequest request) {
		Reminder entity = reminderRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리마인더를 찾을 수 없습니다. id=" + id));
		entity.setTitle(request.getTitle());
		entity.setMemo(request.getMemo());
		entity.setDueDate(request.getDueDate());
		if (request.getPriority() != null) {
			entity.setPriority(request.getPriority());
		}
		return ReminderResponse.from(entity);
	}

	@Override
	@Transactional
	public ReminderResponse toggle(Long id) {
		Reminder entity = reminderRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리마인더를 찾을 수 없습니다. id=" + id));
		entity.setCompleted(!entity.isCompleted());
		entity.setCompletedAt(entity.isCompleted() ? LocalDateTime.now() : null);
		return ReminderResponse.from(entity);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Reminder entity = reminderRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리마인더를 찾을 수 없습니다. id=" + id));
		reminderRepository.delete(entity);
	}

	@Override
	public SmartListCountResponse getCounts() {
		return SmartListCountResponse.builder()
				.today(reminderRepository.countByDueDateAndIsCompleted(LocalDate.now(), false))
				.scheduled(reminderRepository.countByDueDateIsNotNullAndIsCompleted(false))
				.all(reminderRepository.countByIsCompleted(false))
				.completed(reminderRepository.countByIsCompleted(true))
				.build();
	}
}
