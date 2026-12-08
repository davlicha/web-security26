package ua.chnu.gym.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Тренування у спортзалі.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(of = "id", callSuper = false)
@Document("workouts")
public class Workout extends Auditable {
    @Id
    private String id;
    private String title;
    private String muscleGroup;
    private Integer durationMinutes;
    private String difficulty;
}
