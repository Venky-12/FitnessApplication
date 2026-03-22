package com.fitness.gateway.user;
import jakarta.ws.rs.WebApplicationException;
import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private WebClient webClient;

    public Mono<Boolean> validateUser(String userId) {

        return webClient.get()
                .uri("/api/users/{userId}/validate", userId)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.warn("User not found or bad request for userId={}", userId);
                    return Mono.empty(); // treat as false later
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("User service error for userId={}", userId);
                    return Mono.error(new RuntimeException("User service unavailable"));
                })
                .bodyToMono(Boolean.class)
                .timeout(Duration.ofSeconds(3))
                .doOnNext(result ->
                        log.info("User validation result for {} : {}", userId, result)
                )
                .onErrorResume(WebClientResponseException.class, ex -> {
                    log.error("WebClient error while validating userId={} status={}",
                            userId, ex.getStatusCode());
                    return Mono.just(false);
                })
                .onErrorResume(Exception.class, ex -> {
                    log.error("Unexpected error while validating userId={}", userId, ex);
                    return Mono.just(false);
                })
                .defaultIfEmpty(false);


    }

    public Mono<UserResponse> registerUser(RegisterRequest registerRequest) {
        return webClient.post()
                .uri("/api/users/register").bodyValue(registerRequest)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response -> {
                    log.warn("Bad request for user={}", registerRequest.getEmail());
                    return Mono.empty(); // treat as false later
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("User service error for user={}", registerRequest.getEmail());
                    return Mono.error(new RuntimeException("User service unavailable"));
                })
                .bodyToMono(UserResponse.class)
                .timeout(Duration.ofSeconds(3))
                .doOnNext(result ->
                        log.info("User Register result for {} : {}", registerRequest.getEmail(), result)
                );
    }
}
