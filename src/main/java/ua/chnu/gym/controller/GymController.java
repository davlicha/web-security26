package ua.chnu.gym.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Привітання для різних ролей — для перевірки доступу.
 */
@RestController
@RequestMapping("/api/v1/gym")
public class GymController {

    @GetMapping("/hello")
    public String helloGuest() {
        return "Welcome to the gym, guest!";
    }

    @GetMapping("/client")
    public String helloClient() {
        return "Hello, client! Ready for your workout?";
    }

    @GetMapping("/coach")
    public String helloCoach() {
        return "Hello, coach! Your clients are waiting.";
    }

    @GetMapping("/owner")
    public String helloOwner() {
        return "Hello, owner! Here is the gym report.";
    }

    @GetMapping("/staff")
    public String helloStaff() {
        return "Hello, staff member!";
    }
}
