package in.manohar.authify.controller;

import in.manohar.authify.io.ProfileRequest;
import in.manohar.authify.io.ProfileResponse;
import in.manohar.authify.service.EmailService;
import in.manohar.authify.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.CurrentSecurityContext;

@RestController
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final EmailService emailService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse register(@Valid @RequestBody ProfileRequest request) {

        System.out.println("=================================");
        System.out.println("REGISTER CONTROLLER HIT");
        System.out.println("Name  : " + request.getName());
        System.out.println("Email : " + request.getEmail());
        System.out.println("=================================");

        try {

            System.out.println("STEP 1 - Calling createProfile()");
            ProfileResponse response = profileService.createProfile(request);
            System.out.println("STEP 2 - User saved successfully");

            try {
                System.out.println("STEP 3 - Sending welcome email");
                emailService.sendWelcomeEmail(response.getEmail(), response.getName());
                System.out.println("STEP 4 - Welcome email sent");
            } catch (Exception e) {
                System.out.println("EMAIL ERROR");
                e.printStackTrace();
            }

            System.out.println("STEP 5 - Returning response");
            return response;

        } catch (Exception e) {

            System.out.println("REGISTER ERROR");
            e.printStackTrace();

            throw e;
        }
    }

    @GetMapping("/profile")
    public ProfileResponse getProfile(
            @CurrentSecurityContext(expression = "authentication?.name") String email) {

        return profileService.getProfile(email);
    }
}