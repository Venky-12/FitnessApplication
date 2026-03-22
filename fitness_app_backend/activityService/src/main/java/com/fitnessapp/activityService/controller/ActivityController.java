package com.fitnessapp.activityService.controller;

import com.fitnessapp.activityService.dto.ActivityRequest;
import com.fitnessapp.activityService.dto.ActivityResponse;
import com.fitnessapp.activityService.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @PostMapping
    public ResponseEntity<ActivityResponse> trackActivity(@RequestBody ActivityRequest activityRequest,@RequestHeader("X-User-ID") String userId){
        if(userId!=null){
            activityRequest.setUserId(userId);
        }
        return ResponseEntity.ok(activityService.trackActivity(activityRequest));
    }

    @GetMapping
    public ResponseEntity<List<ActivityResponse>> getUserActivities(@RequestHeader("X-User-ID") String userId){
        return ResponseEntity.ok(activityService.getUserActivities(userId));
    }
    @GetMapping("/{activityId}")
    public ResponseEntity<ActivityResponse> getActivityByActivityId(@PathVariable("activityId") String activityId){
        return ResponseEntity.ok(activityService.getActivityByActivityId(activityId));
    }
}
