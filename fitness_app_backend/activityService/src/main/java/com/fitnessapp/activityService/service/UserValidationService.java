package com.fitnessapp.activityService.service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class UserValidationService {

    private static final Logger log = LoggerFactory.getLogger(UserValidationService.class);

    @Autowired
    private WebClient webClient;

    public boolean validateUser(String userId) {
        try {
            Boolean response = webClient.get()
                    .uri("/api/users/{userId}/validate", userId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();

            return Boolean.TRUE.equals(response);

        } catch (Exception ex) {
            log.error("User validation failed for userId: {}", userId, ex);
            return false;
        }
    }
}
