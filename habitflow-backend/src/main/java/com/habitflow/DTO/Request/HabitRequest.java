package com.habitflow.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HabitRequest {

    @NotBlank(message="Habit name is required")
    @Size(max = 100, message = "Habit name must not exceed 100 characters")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    public HabitRequest(){

    }
    public HabitRequest(String name,String description){
        this.name = name;
        this.description = description;
    }


}
