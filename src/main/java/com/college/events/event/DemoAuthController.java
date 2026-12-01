package com.college.events.event;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Map;

@RestController
public class DemoAuthController {
    public static final String SESSION_ROLL_NO = "gather.student.rollNo";

    private final String demoRollNo;
    private final String demoPassword;

    public DemoAuthController(@Value("${app.demo.roll-no:}") String demoRollNo,
                              @Value("${app.demo.password:}") String demoPassword) {
        this.demoRollNo = demoRollNo.trim().toUpperCase(Locale.ROOT);
        this.demoPassword = demoPassword;
    }

    @GetMapping("/api/demo/session")
    public ResponseEntity<Map<String, Object>> session(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object rollNo = session == null ? null : session.getAttribute(SESSION_ROLL_NO);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of(
            "signedIn", rollNo != null,
            "rollNo", rollNo == null ? "" : rollNo,
            "demoAvailable", !demoRollNo.isBlank() && !demoPassword.isBlank(),
            "demoRollNo", demoRollNo
        ));
    }

    @PostMapping("/api/demo/signin")
    public ResponseEntity<Map<String, String>> signIn(@Valid @RequestBody SignInRequest body,
                                                       HttpServletRequest request) {
        if (demoRollNo.isBlank() || demoPassword.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).cacheControl(CacheControl.noStore())
                .body(Map.of("message", "Demo sign-in is not configured yet."));
        }

        byte[] suppliedRollNo = body.rollNo().trim().toUpperCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        byte[] expectedRollNo = demoRollNo.getBytes(StandardCharsets.UTF_8);
        byte[] suppliedPassword = body.password().getBytes(StandardCharsets.UTF_8);
        byte[] expectedPassword = demoPassword.getBytes(StandardCharsets.UTF_8);
        boolean valid = MessageDigest.isEqual(suppliedRollNo, expectedRollNo)
            & MessageDigest.isEqual(suppliedPassword, expectedPassword);
        if (!valid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).cacheControl(CacheControl.noStore())
                .body(Map.of("message", "Those demo credentials don’t match. Please try again."));
        }

        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(SESSION_ROLL_NO, demoRollNo);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of(
            "message", "You’re signed in. Welcome to your campus hub!",
            "rollNo", demoRollNo
        ));
    }

    @PostMapping("/api/demo/signout")
    public ResponseEntity<Map<String, String>> signOut(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(Map.of("message", "You’re signed out."));
    }

    public record SignInRequest(
        @NotBlank @Size(max = 40) @Pattern(regexp = "[A-Za-z0-9-]+") String rollNo,
        @NotBlank @Size(max = 128) String password
    ) {}
}
