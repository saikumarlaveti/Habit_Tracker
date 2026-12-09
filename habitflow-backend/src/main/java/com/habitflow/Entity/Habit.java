package com.habitflow.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Generated;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Optional;

@Entity
@Table(name="habits")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Habit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="habit_name",nullable = false,length = 150)
    private String name;

    @Column(name="description",length = 500)
    private String description;

    @Column(name = "category", length = 100)
    private String category;

    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;

    public Habit(String name, String description,String category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

}
