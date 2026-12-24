package lab4.controller;

import jakarta.servlet.http.HttpServletRequest;

import lab4.service.RateLimitService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DiagnosticController {

    private final RateLimitService rateLimitService;

    public DiagnosticController(
            RateLimitService rateLimitService
    ) {
        this.rateLimitService = rateLimitService;
    }

    @GetMapping(
            value = "/diagnostics",
            produces = "text/plain;charset=UTF-8"
    )
    public String diagnostics(HttpServletRequest request) {

        return """
                === CONFIGURATION ===

                Mode: %s
                Original peer: %s
                Trusted proxy: %s
                Forwarded accepted: %s

                === ORIGINAL HEADERS ===

                Forwarded: %s
                X-Forwarded-For: %s
                X-Forwarded-Host: %s
                X-Forwarded-Proto: %s

                === EFFECTIVE REQUEST ===

                RemoteAddr: %s
                RemotePort: %d
                ServerName: %s
                ServerPort: %d
                Scheme: %s
                RequestURL: %s

                === REMAINING HEADERS ===

                Forwarded: %s
                X-Forwarded-For: %s
                """.formatted(
                request.getAttribute("lab4.mode"),
                request.getAttribute("lab4.peer"),
                request.getAttribute("lab4.trusted"),
                request.getAttribute("lab4.accepted"),

                request.getAttribute("lab4.rawForwarded"),
                request.getAttribute("lab4.rawXff"),
                request.getAttribute("lab4.rawHost"),
                request.getAttribute("lab4.rawProto"),

                request.getRemoteAddr(),
                request.getRemotePort(),
                request.getServerName(),
                request.getServerPort(),
                request.getScheme(),
                request.getRequestURL(),

                request.getHeader("Forwarded"),
                request.getHeader("X-Forwarded-For")
        );
    }

    @GetMapping(
            value = "/rate-limit",
            produces = "text/plain;charset=UTF-8"
    )
    public ResponseEntity<String> rateLimit(
            HttpServletRequest request
    ) {
        String ip = request.getRemoteAddr();

        if (!rateLimitService.allowRequest(ip)) {
            return ResponseEntity
                    .status(429)
                    .header("Cache-Control", "no-store")
                    .header("Retry-After", "60")
                    .body("Rate limit exceeded\nIP: " + ip);
        }

        return ResponseEntity
                .ok()
                .header("Cache-Control", "no-store")
                .body("Request accepted\nIP: " + ip);
    }
}