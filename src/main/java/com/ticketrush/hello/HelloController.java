package com.ticketrush.hello;

import java.time.Instant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/api/hello")
    public HelloResponse hello() {
        return new HelloResponse("Hello, TicketRush!", Instant.now());
    }

    public record HelloResponse(String message, Instant serverTime) {}
}