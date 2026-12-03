package com.habitflow;

import com.habitflow.Service.HabitService;
import com.habitflow.DTO.Response.HabitResponse;
import com.habitflow.Entity.Habit;
import com.habitflow.Exception.HabitNotFoundException;
import com.habitflow.repository.HabitRepository;
import com.habitflow.DTO.Request.HabitRequest;
import static org.mockito.ArgumentMatchers.any;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HabitServiceTest {

	@Mock
	private HabitRepository habitRepository;

	@InjectMocks
	private HabitService habitService;

	@Test
	void shouldReturnHabitWhenIdExists() {

		// Arrange
		Long habitId = 1L;

		Habit habit = new Habit();
		habit.setId(habitId);
		habit.setName("Reading");
		habit.setDescription("Read Java for 30 minutes");

		when(habitRepository.findById(habitId))
				.thenReturn(Optional.of(habit));

		// Act
		HabitResponse response =
				habitService.getHabitById(habitId);

		// Assert
		assertNotNull(response);
		assertEquals(habitId, response.getId());
		assertEquals("Reading", response.getName());
		assertEquals(
				"Read Java for 30 minutes",
				response.getDescription()
		);

		verify(habitRepository).findById(habitId);
	}

	@Test
	void shouldThrowExceptionWhenHabitDoesNotExist() {

		// Arrange
		Long habitId = 100L;

		when(habitRepository.findById(habitId))
				.thenReturn(Optional.empty());

		// Act and Assert
		HabitNotFoundException exception = assertThrows(
				HabitNotFoundException.class,
				() -> habitService.getHabitById(habitId)
		);

		assertEquals(
				"Habit not found with id: 100",
				exception.getMessage()
		);

		verify(habitRepository).findById(habitId);
	}

	@Test
	void shouldCreateHabitSuccessfully() {

		// Arrange
		HabitRequest request = new HabitRequest();
		request.setName("Reading");
		request.setDescription("Read Java for 30 minutes");

		when(habitRepository.save(any(Habit.class)))
				.thenAnswer(invocation -> {

					Habit habitToSave = invocation.getArgument(0);

					habitToSave.setId(1L);

					return habitToSave;
				});

		// Act
		HabitResponse response = habitService.createHabit(request);

		// Assert
		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Reading", response.getName());
		assertEquals(
				"Read Java for 30 minutes",
				response.getDescription()
		);

		verify(habitRepository).save(any(Habit.class));
	}


	@Test
	void shouldReturnAllHabits() {

		// Arrange
		Habit habit1 = new Habit();
		habit1.setId(1L);
		habit1.setName("Reading");
		habit1.setDescription("Read Java daily");

		Habit habit2 = new Habit();
		habit2.setId(2L);
		habit2.setName("Exercise");
		habit2.setDescription("Exercise for 30 minutes");

		List<Habit> habits = List.of(habit1, habit2);

		when(habitRepository.findAll()).thenReturn(habits);

		// Act
		List<HabitResponse> responses = habitService.getAllHabit();

		// Assert
		assertNotNull(responses);
		assertEquals(2, responses.size());

		assertEquals("Reading", responses.get(0).getName());
		assertEquals("Exercise", responses.get(1).getName());

		assertEquals(1L, responses.get(0).getId());
		assertEquals(2L, responses.get(1).getId());

		verify(habitRepository).findAll();
	}

	@Test
	void shouldUpdateHabitSuccessfully() {

		// Arrange
		Long habitId = 1L;

		Habit existingHabit = new Habit();
		existingHabit.setId(habitId);
		existingHabit.setName("Reading");
		existingHabit.setDescription("Read Java");

		HabitRequest request = new HabitRequest();
		request.setName("Exercise");
		request.setDescription("Exercise for 30 minutes");

		when(habitRepository.findById(habitId))
				.thenReturn(Optional.of(existingHabit));

		when(habitRepository.save(any(Habit.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		// Act
		HabitResponse response =
				habitService.updateById(habitId, request);

		// Assert
		assertNotNull(response);
		assertEquals(habitId, response.getId());
		assertEquals("Exercise", response.getName());
		assertEquals(
				"Exercise for 30 minutes",
				response.getDescription()
		);

		verify(habitRepository).findById(habitId);
		verify(habitRepository).save(existingHabit);
	}


	@Test
	void shouldThrowExceptionWhenUpdatingNonExistingHabit() {

		// Arrange
		Long habitId = 100L;

		HabitRequest request = new HabitRequest();
		request.setName("Exercise");
		request.setDescription("Exercise daily");

		when(habitRepository.findById(habitId))
				.thenReturn(Optional.empty());

		// Act and Assert
		HabitNotFoundException exception = assertThrows(
				HabitNotFoundException.class,
				() -> habitService.updateById(habitId, request)
		);

		assertEquals(
				"Habit not found with id: 100",
				exception.getMessage()
		);

		verify(habitRepository).findById(habitId);

		verify(habitRepository, never())
				.save(any(Habit.class));
	}

	@Test
	void shouldDeleteHabitSuccessfully() {
		Long habitId = 1L;

		Habit habit = new Habit();
		habit.setId(habitId);
		habit.setName("Reading");
		habit.setDescription("Read Java");

		when(habitRepository.findById(habitId))
				.thenReturn(Optional.of(habit));

		habitService.deleteHabit(habitId);

		verify(habitRepository).findById(habitId);
		verify(habitRepository).delete(habit);
	}

	@Test
	void shouldThrowExceptionWhenDeletingNonExistingHabit() {
		Long habitId = 100L;

		when(habitRepository.findById(habitId))
				.thenReturn(Optional.empty());

		HabitNotFoundException exception = assertThrows(
				HabitNotFoundException.class,
				() -> habitService.deleteHabit(habitId)
		);

		assertEquals("Habit not found with id: 100", exception.getMessage());

		verify(habitRepository).findById(habitId);
		verify(habitRepository, never()).delete(any(Habit.class));
	}

}
