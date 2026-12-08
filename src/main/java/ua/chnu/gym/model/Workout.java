package ua.chnu.gym.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Тренування у спортзалі.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Workout {
    private String id;
    private String title;
    private String muscleGroup;
    private int durationMinutes;
    private String difficulty;
}
