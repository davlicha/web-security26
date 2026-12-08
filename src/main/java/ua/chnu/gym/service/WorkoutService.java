package ua.chnu.gym.service;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ua.chnu.gym.model.Workout;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class WorkoutService {

    private final List<Workout> workouts = new ArrayList<>();

    {
        workouts.add(new Workout("1", "Full body starter", "FULL_BODY", 45, "EASY"));
        workouts.add(new Workout("2", "Leg day", "LEGS", 60, "HARD"));
        workouts.add(new Workout("3", "Push: chest & triceps", "CHEST", 50, "MEDIUM"));
    }

    public List<Workout> getAll() {
        return workouts;
    }

    public Workout getById(String id) {
        return workouts.stream()
                .filter(w -> w.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Workout not found: " + id));
    }

    public Workout create(Workout workout) {
        workout.setId(UUID.randomUUID().toString());
        workouts.add(workout);
        return workout;
    }

    public Workout update(String id, Workout workout) {
        Workout existing = getById(id);
        existing.setTitle(workout.getTitle());
        existing.setMuscleGroup(workout.getMuscleGroup());
        existing.setDurationMinutes(workout.getDurationMinutes());
        existing.setDifficulty(workout.getDifficulty());
        return existing;
    }

    public void delete(String id) {
        workouts.remove(getById(id));
    }
}
