package com.fitness.aiservice.service;

import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommendationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ActivityMessageListener {

    @Autowired
    ActivityAIService aiService;

    @Autowired
    RecommendationRepository recommendationRepository;

    Logger logger = LoggerFactory.getLogger(ActivityMessageListener.class);

    @RabbitListener(queues = "activity.queue")
    public void processActivity(Activity activity){
        logger.info("Received Activity for processing : "+activity.getId());
        Recommendation recommendation = aiService.generateRecommendation(activity);
        recommendationRepository.save(recommendation);
    }

}
