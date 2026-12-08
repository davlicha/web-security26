package ua.chnu.gym.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.service.WorkoutService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workouts")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping
    public List<Workout> getAll() {
        return workoutService.getAll();
    }

    /** Тренування, які створив поточний тренер (за email із JWT). */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/my")
    public List<Workout> getMine() {
        return workoutService.getMine();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{id}")
    public Workout getById(@PathVariable String id) {
        return workoutService.getById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Workout create(@RequestBody Workout workout) {
        return workoutService.create(workout);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Workout update(@PathVariable String id, @RequestBody Workout workout) {
        return workoutService.update(id, workout);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        workoutService.delete(id);
    }
}
