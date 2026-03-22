package com.fitnessapp.activityService.repository;

import com.fitnessapp.activityService.dto.ActivityResponse;
import com.fitnessapp.activityService.model.Activity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ActivityRepository extends MongoRepository<Activity,String> {
    List<Activity> findByUserId(String userId);
}
