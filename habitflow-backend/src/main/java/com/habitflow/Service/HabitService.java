package com.habitflow.Service;

import com.habitflow.DTO.Request.HabitRequest;
import com.habitflow.DTO.Response.HabitResponse;
import com.habitflow.Entity.Habit;
import com.habitflow.repository.HabitRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class HabitService {

    private final HabitRepository habitRepository;

    public HabitService(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    //It was Created for the Testing purpose
    public String applicationStatus() {
        System.out.println("Reached Service Class");
        return "Welcome to the Habit Tracker Application....Running";
    }

    //Method - 1 : create Habit
    public HabitResponse createHabit(HabitRequest request) {
        // 1. Convert incoming request data into an entity.
        Habit habit = new Habit();
        habit.setName(request.getName());
        habit.setDescription(request.getDescription());

        // 2. Save the entity in the database.
        Habit savedHabit = habitRepository.save(habit);

        // 3. Convert the saved entity into the API response DTO.
        return new HabitResponse(
                savedHabit.getId(),
                savedHabit.getName(),
                savedHabit.getDescription()
        );
    }


    public List<HabitResponse> getAllHabit() {
        List<Habit> habits = habitRepository.findAll();

        return habits.stream().
                map(habit ->
                        new HabitResponse(
                                habit.getId(), habit.getName(), habit.getDescription()))
                .collect(Collectors.toList());
    }

    public Optional<HabitResponse> getHabitById(Long id) {
        return habitRepository.findById(id)
                .map(habit -> new HabitResponse(
                        habit.getId(),
                        habit.getName(),
                        habit.getDescription()
                ));
    }

    //updating request
    public Optional<HabitResponse> updateById(Long id, HabitRequest request) {
        Optional<Habit> result = habitRepository.findById(id);
        if (result.isPresent()) {
            Habit habit = result.get();
            habit.setName(request.getName());
            habit.setDescription(request.getDescription());
            habitRepository.save(habit);

            return habitRepository.findById(id).map(h -> new HabitResponse(
                    h.getId(),
                    h.getName(),
                    h.getDescription()));
        } else {
            return Optional.empty();
        }
    }

    public boolean deleteById(Long id) {
        Optional<Habit> habit = habitRepository.findById(id);
        if (habit.isPresent()) {
            habitRepository.deleteById(id);
            return true;
        }
        return false;

}
}
