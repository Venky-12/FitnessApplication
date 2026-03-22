package com.fitnessapp.activityService.service;

import com.fitnessapp.activityService.dto.ActivityRequest;
import com.fitnessapp.activityService.dto.ActivityResponse;
import com.fitnessapp.activityService.model.Activity;
import com.fitnessapp.activityService.repository.ActivityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    private static final Logger log = LoggerFactory.getLogger(ActivityService.class);


    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private UserValidationService userValidationService;

    @Value("${rabbitmq.exchange.name}")
    private String exchange;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    @Autowired
    private RabbitTemplate rabbitTemplate;


    public ActivityResponse trackActivity(ActivityRequest activityRequest) {
        boolean isValidUser = userValidationService.validateUser(activityRequest.getUserId());
        if(!isValidUser){
            throw new RuntimeException("Invalid User : "+activityRequest.getUserId());
        }
        Activity activity = mapActivityRequestToActivity(activityRequest);
        Activity savedActivity = activityRepository.save(activity);

        //publish to rabbit mq for ai processing
        try{
            rabbitTemplate.convertAndSend(exchange,routingKey,savedActivity);
        }catch (Exception ex){
            log.error("failed to publish activity to rabbit mq : ",ex);
        }
        return mapActivityToResponse(savedActivity);
    }

    private Activity mapActivityRequestToActivity(ActivityRequest request) {

        return Activity.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .duration(request.getDuration())
                .caloriesBurned(request.getCaloriesBurned())
                .startTime(request.getStartTime())
                .additionalMetrics(request.getAdditionalMetrics())
                .build();
    }

    private ActivityResponse mapActivityToResponse(Activity activity) {

        ActivityResponse response = new ActivityResponse();

        response.setId(activity.getId());
        response.setUserId(activity.getUserId());
        response.setType(activity.getType());
        response.setDuration(activity.getDuration());
        response.setCaloriesBurned(activity.getCaloriesBurned());
        response.setStartTime(activity.getStartTime());
        response.setAdditionalMetrics(activity.getAdditionalMetrics());
        response.setCreatedAt(activity.getCreatedAt());
        response.setUpdatedAt(activity.getUpdatedAt());

        return response;
    }

    public List<ActivityResponse> getUserActivities(String userId) {
        return activityRepository.findByUserId(userId).stream().map(this::mapActivityToResponse).collect(Collectors.toList());
    }

    public ActivityResponse getActivityByActivityId(String activityId) {
        return activityRepository.findById(activityId).map(this::mapActivityToResponse).orElseThrow(() -> new RuntimeException("Activity not found for the requested activity id : "+activityId));
    }
}
