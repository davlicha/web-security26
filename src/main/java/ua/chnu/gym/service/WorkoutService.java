package ua.chnu.gym.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.repository.WorkoutRepository;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutRepository workoutRepository;

    public List<Workout> getAll() {
        return workoutRepository.findAll();
    }

    public Workout getById(String id) {
        return workoutRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Workout not found: " + id));
    }

    public Workout create(Workout workout) {
        workout.setId(null);
        workout.setVersion(null);
        return workoutRepository.save(workout);
    }

    public Workout update(String id, Workout workout) {
        Workout existing = getById(id);
        existing.setTitle(workout.getTitle());
        existing.setMuscleGroup(workout.getMuscleGroup());
        existing.setDurationMinutes(workout.getDurationMinutes());
        existing.setDifficulty(workout.getDifficulty());
        return workoutRepository.save(existing);
    }

    public void delete(String id) {
        workoutRepository.delete(getById(id));
    }
}
