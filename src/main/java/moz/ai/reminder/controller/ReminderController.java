package moz.ai.reminder.controller;

import lombok.RequiredArgsConstructor;
import moz.ai.reminder.dto.ReminderRequest;
import moz.ai.reminder.dto.ReminderResponse;
import moz.ai.reminder.dto.SmartListCountResponse;
import moz.ai.reminder.service.ports.inp.ReminderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
public class ReminderController {

	private final ReminderService reminderService;

	@GetMapping
	public ResponseEntity<List<ReminderResponse>> findAll(
			@RequestParam(required = false) Long listId,
			@RequestParam(required = false) Boolean completed) {
		if (listId != null) {
			return ResponseEntity.ok(reminderService.findByListId(listId));
		}
		if (completed != null) {
			return ResponseEntity.ok(reminderService.findByCompleted(completed));
		}
		return ResponseEntity.ok(reminderService.findAll());
	}

	@GetMapping("/counts")
	public ResponseEntity<SmartListCountResponse> getCounts() {
		return ResponseEntity.ok(reminderService.getCounts());
	}

	@GetMapping("/today")
	public ResponseEntity<List<ReminderResponse>> findToday() {
		return ResponseEntity.ok(reminderService.findToday());
	}

	@GetMapping("/scheduled")
	public ResponseEntity<List<ReminderResponse>> findScheduled() {
		return ResponseEntity.ok(reminderService.findScheduled());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ReminderResponse> findById(@PathVariable Long id) {
		return ResponseEntity.ok(reminderService.findById(id));
	}

	@PostMapping
	public ResponseEntity<ReminderResponse> create(@RequestBody ReminderRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(reminderService.create(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ReminderResponse> update(@PathVariable Long id,
			@RequestBody ReminderRequest request) {
		return ResponseEntity.ok(reminderService.update(id, request));
	}

	@PatchMapping("/{id}/toggle")
	public ResponseEntity<ReminderResponse> toggle(@PathVariable Long id) {
		return ResponseEntity.ok(reminderService.toggle(id));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		reminderService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
