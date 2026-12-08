package ua.chnu.gym.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.service.WorkoutService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workouts")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    @GetMapping
    public List<Workout> getAll() {
        return workoutService.getAll();
    }

    @GetMapping("/{id}")
    public Workout getById(@PathVariable String id) {
        return workoutService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Workout create(@RequestBody Workout workout) {
        return workoutService.create(workout);
    }

    @PutMapping("/{id}")
    public Workout update(@PathVariable String id, @RequestBody Workout workout) {
        return workoutService.update(id, workout);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        workoutService.delete(id);
    }
}
