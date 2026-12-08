package ua.chnu.gym.controller;

import org.springframework.security.access.prepost.PreAuthorize;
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

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/client")
    public String helloClient() {
        return "Hello, client! Ready for your workout?";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/coach")
    public String helloCoach() {
        return "Hello, coach! Your clients are waiting.";
    }

    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/owner")
    public String helloOwner() {
        return "Hello, owner! Here is the gym report.";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    @GetMapping("/staff")
    public String helloStaff() {
        return "Hello, staff member!";
    }
}
