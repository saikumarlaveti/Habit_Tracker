
package com.habitflow.Service;

import com.habitflow.DTO.Request.HabitRequest;
import com.habitflow.DTO.Response.HabitResponse;
import com.habitflow.Entity.Habit;
import com.habitflow.Exception.HabitNotFoundException;
import com.habitflow.repository.HabitRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HabitService {

    private final HabitRepository habitRepository;

    public HabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    // Application status
    public String applicationStatus() {
        System.out.println("Reached Service Class");
        return "Welcome to the Habit Tracker Application....Running";
    }

    // Create a habit
    public HabitResponse createHabit(HabitRequest request) {

        Habit habit = new Habit();

        habit.setName(request.getName());
        habit.setDescription(request.getDescription());

        Habit savedHabit = habitRepository.save(habit);

        return new HabitResponse(
                savedHabit.getId(),
                savedHabit.getName(),
                savedHabit.getDescription()
        );
    }

    // Get all habits
    public List<HabitResponse> getAllHabit() {

        List<Habit> habits = habitRepository.findAll();

        return habits.stream()
                .map(habit -> new HabitResponse(
                        habit.getId(),
                        habit.getName(),
                        habit.getDescription()
                ))
                .toList();
    }

    // Get habit by ID
    public HabitResponse getHabitById(Long id) {

        Habit habit = habitRepository.findById(id)
                .orElseThrow(() ->
                        new HabitNotFoundException(
                                "Habit not found with id: " + id
                        )
                );

        return new HabitResponse(
                habit.getId(),
                habit.getName(),
                habit.getDescription()
        );
    }

    // Update habit by ID
    public HabitResponse updateById(Long id, HabitRequest request) {

        Habit habit = habitRepository.findById(id)
                .orElseThrow(() ->
                        new HabitNotFoundException(
                                "Habit not found with id: " + id
                        )
                );

        habit.setName(request.getName());
        habit.setDescription(request.getDescription());

        Habit updatedHabit = habitRepository.save(habit);

        return new HabitResponse(
                updatedHabit.getId(),
                updatedHabit.getName(),
                updatedHabit.getDescription()
        );
    }

    // Delete habit by ID
    public void deleteHabit(Long id) {

        Habit habit = habitRepository.findById(id)
                .orElseThrow(() ->
                        new HabitNotFoundException(
                                "Habit not found with id: " + id
                        )
                );

        habitRepository.delete(habit);
    }
}
