package in.manohar.authify.controller;

import in.manohar.authify.io.ProfileRequest;
import in.manohar.authify.io.ProfileResponse;
import in.manohar.authify.service.EmailService;
import in.manohar.authify.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final EmailService emailService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse register(@Valid @RequestBody ProfileRequest request) {

        // Save the user first
        ProfileResponse response = profileService.createProfile(request);

        // Try to send welcome email, but don't fail registration if email fails
        try {
            emailService.sendWelcomeEmail(response.getEmail(), response.getName());
        } catch (Exception e) {
            System.out.println("Welcome email could not be sent: " + e.getMessage());
        }

        return response;
    }

    @GetMapping("/profile")
    public ProfileResponse getProfile(
            @CurrentSecurityContext(expression = "authentication?.name") String email) {
        return profileService.getProfile(email);
    }
}