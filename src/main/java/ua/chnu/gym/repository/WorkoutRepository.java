package ua.chnu.gym.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ua.chnu.gym.model.Workout;

public interface WorkoutRepository extends MongoRepository<Workout, String> {
}
