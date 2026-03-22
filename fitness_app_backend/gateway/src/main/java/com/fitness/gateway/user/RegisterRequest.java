package com.fitness.gateway.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid Email Format")
    private String email;

    private String keycloakId;
    @NotBlank(message = "Password is Required")
    @Size(min = 6, message = "Password must have atleast 6 characters")
    private String password;

    private String lastName;
    private String firstName;

    public void setKeycloakId(String keycloakId) {
        this.keycloakId = keycloakId;
    }

    public void setEmail(@NotBlank(message = "Email is required") @Email(message = "Invalid Email Format") String email) {
        this.email = email;
    }

    public void setPassword(@NotBlank(message = "Password is Required") @Size(min = 6, message = "Password must have atleast 6 characters") String password) {
        this.password = password;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public @NotBlank(message = "Email is required") @Email(message = "Invalid Email Format") String getEmail() {
        return email;
    }

    public String getKeycloakId() {
        return keycloakId;
    }

    public @NotBlank(message = "Password is Required") @Size(min = 6, message = "Password must have atleast 6 characters") String getPassword() {
        return password;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }
}
