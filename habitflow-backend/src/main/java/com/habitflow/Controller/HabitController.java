
package com.habitflow.Controller;

import com.habitflow.DTO.Request.HabitRequest;
import com.habitflow.DTO.Response.HabitResponse;
import com.habitflow.Service.HabitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/habits")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    // Check application status
    @GetMapping("/status")
    public String applicationStatus() {
        return habitService.applicationStatus();
    }

    // Create a habit
    @PostMapping
    public ResponseEntity<HabitResponse> createHabit(
            @Valid @RequestBody HabitRequest request) {

        HabitResponse response = habitService.createHabit(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all habits
    @GetMapping
    public ResponseEntity<List<HabitResponse>> getAllHabits() {

        List<HabitResponse> habits = habitService.getAllHabit();

        return ResponseEntity.ok(habits);
    }

    // Get habit by ID
    @GetMapping("/{id}")
    public ResponseEntity<HabitResponse> getHabitById(
            @PathVariable Long id) {

        HabitResponse habit = habitService.getHabitById(id);

        return ResponseEntity.ok(habit);
    }

    // Update habit by ID
    @PutMapping("/update/{id}")
    public ResponseEntity<HabitResponse> updateById(
            @PathVariable Long id,
            @Valid @RequestBody HabitRequest request) {

        HabitResponse updatedHabit = habitService.updateById(id, request);

        return ResponseEntity.ok(updatedHabit);
    }

    // Delete habit by ID
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {

        habitService.deleteHabit(id);

        return ResponseEntity.noContent().build();
    }
}
