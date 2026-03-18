package moz.ai.reminder.repository;

import moz.ai.reminder.domain.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {

	List<Reminder> findByIsCompleted(boolean isCompleted);

	List<Reminder> findByDueDateAndIsCompleted(LocalDate dueDate, boolean isCompleted);

	List<Reminder> findByDueDateIsNotNullAndIsCompletedOrderByDueDateAsc(boolean isCompleted);

	List<Reminder> findByReminderListId(Long listId);

	long countByIsCompleted(boolean isCompleted);

	long countByDueDateAndIsCompleted(LocalDate dueDate, boolean isCompleted);

	long countByDueDateIsNotNullAndIsCompleted(boolean isCompleted);
}
