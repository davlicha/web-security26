package ua.chnu.gym.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ua.chnu.gym.model.Workout;

import java.util.List;

public interface WorkoutRepository extends MongoRepository<Workout, String> {

    List<Workout> findByCreatedBy(String createdBy);
}
