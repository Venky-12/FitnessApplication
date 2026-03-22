package com.fitness.aiservice.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "recommendations")
public class Recommendation {

    @Id
    private String id;

    private String activityId;
    private String userId;
    private String activityType;
    private String recommendation;
    private List<String> improvements;
    private List<String> suggestions;
    private List<String> safety;

    @CreatedDate
    private LocalDateTime createdAt;

    // Private constructor for Builder
    private Recommendation(Builder builder) {
        this.id = builder.id;
        this.activityId = builder.activityId;
        this.userId = builder.userId;
        this.activityType = builder.activityType;
        this.recommendation = builder.recommendation;
        this.improvements = builder.improvements;
        this.suggestions = builder.suggestions;
        this.safety = builder.safety;
        this.createdAt = builder.createdAt;
    }

    // Default constructor (required by MongoDB)
    public Recommendation() {
    }

    // Static Builder method
    public static Builder builder() {
        return new Builder();
    }

    // Builder Class
    public static class Builder {

        private String id;
        private String activityId;
        private String userId;
        private String activityType;
        private String recommendation;
        private List<String> improvements;
        private List<String> suggestions;
        private List<String> safety;
        private LocalDateTime createdAt;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder activityId(String activityId) {
            this.activityId = activityId;
            return this;
        }

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder activityType(String activityType) {
            this.activityType = activityType;
            return this;
        }

        public Builder recommendation(String recommendation) {
            this.recommendation = recommendation;
            return this;
        }

        public Builder improvements(List<String> improvements) {
            this.improvements = improvements;
            return this;
        }

        public Builder suggestions(List<String> suggestions) {
            this.suggestions = suggestions;
            return this;
        }

        public Builder safety(List<String> safety) {
            this.safety = safety;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Recommendation build() {
            return new Recommendation(this);
        }
    }

    // Getters & Setters

    public String getId() {
        return id;
    }

    public String getActivityId() {
        return activityId;
    }

    public String getUserId() {
        return userId;
    }

    public String getActivityType() {
        return activityType;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public List<String> getImprovements() {
        return improvements;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public List<String> getSafety() {
        return safety;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setActivityId(String activityId) {
        this.activityId = activityId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public void setImprovements(List<String> improvements) {
        this.improvements = improvements;
    }

    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }

    public void setSafety(List<String> safety) {
        this.safety = safety;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}