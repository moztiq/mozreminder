package moz.ai.reminder.service;

import lombok.RequiredArgsConstructor;
import moz.ai.reminder.domain.ReminderList;
import moz.ai.reminder.dto.ReminderListRequest;
import moz.ai.reminder.dto.ReminderListResponse;
import moz.ai.reminder.service.ports.inp.ReminderListService;
import moz.ai.reminder.repository.ReminderListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DefaultReminderListService implements ReminderListService {

	private final ReminderListRepository reminderListRepository;

	@Override
	public List<ReminderListResponse> findAll() {
		return reminderListRepository.findAll().stream()
				.map(ReminderListResponse::from)
				.toList();
	}

	@Override
	public ReminderListResponse findById(Long id) {
		ReminderList entity = reminderListRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리스트를 찾을 수 없습니다. id=" + id));
		return ReminderListResponse.from(entity);
	}

	@Override
	@Transactional
	public ReminderListResponse create(ReminderListRequest request) {
		ReminderList entity = ReminderList.builder()
				.name(request.getName())
				.color(request.getColor() != null ? request.getColor() : "#007AFF")
				.build();
		return ReminderListResponse.from(reminderListRepository.save(entity));
	}

	@Override
	@Transactional
	public ReminderListResponse update(Long id, ReminderListRequest request) {
		ReminderList entity = reminderListRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리스트를 찾을 수 없습니다. id=" + id));

		entity.setName(request.getName());
		if (request.getColor() != null) {
			entity.setColor(request.getColor());
		}
		return ReminderListResponse.from(entity);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		ReminderList entity = reminderListRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("리스트를 찾을 수 없습니다. id=" + id));

		if (entity.isDefault()) {
			throw new IllegalStateException("기본 리스트는 삭제할 수 없습니다.");
		}
		reminderListRepository.delete(entity);
	}
}
