package ua.chnu.gym;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Seed вимкнено, тому контекст піднімається навіть без запущеної MongoDB
@SpringBootTest(properties = "app.seed.enabled=false")
class GymSecurityApplicationTests {

    @Test
    void contextLoads() {
    }

}
