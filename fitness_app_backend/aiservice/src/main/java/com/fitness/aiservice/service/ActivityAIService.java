package com.fitness.aiservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ActivityAIService {


    private static final Logger log = LoggerFactory.getLogger(ActivityAIService.class);

    @Autowired
    private GeminiService geminiService;



    public Recommendation generateRecommendation(Activity activity){
        String prompt = createPromptForActivity(activity);
        String aiResponse = geminiService.getAnswer(prompt);
        log.info(aiResponse);
        return processAiResponse(activity,aiResponse);
    }

    private Recommendation processAiResponse(Activity activity, String aiResponse) {
        try {

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(aiResponse);
            JsonNode textNode = root
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text");

            String jsonContent = textNode.asText()
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            log.info("PARSED RESPONSE FROM AI : {}", jsonContent);

            JsonNode analysisJson = mapper.readTree(jsonContent);
            JsonNode analysisNode = analysisJson.path("analysis");
            StringBuilder fullAnalysis = new StringBuilder();
            addAnalysisSection(fullAnalysis,analysisNode,"overall","Overall: ");
            addAnalysisSection(fullAnalysis,analysisNode,"pace","Pace: ");
            addAnalysisSection(fullAnalysis,analysisNode,"heartRate","Heart Rate: ");
            addAnalysisSection(fullAnalysis,analysisNode,"caloriesBurned","Calories Burned: ");

            List<String> improvements = extractImprovements(analysisJson.path("improvements"));
            List<String> suggestions = extractSuggestions(analysisJson.path("suggestions"));
            List<String> safety = extractSafetyGuidelines(analysisJson.path("safety"));

            return Recommendation.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .activityType(activity.getType())
                    .recommendation(fullAnalysis.toString().trim())
                    .improvements(improvements)
                    .suggestions(suggestions)
                    .safety(safety)
                    .createdAt(LocalDateTime.now())
                    .build();


        } catch (Exception ex) {
            log.error("Error processing AI response for activityId={}", activity.getId(), ex);
            return createDefaultRecommendation(activity);
        }
    }

    private Recommendation createDefaultRecommendation(Activity activity) {

        List<String> improvements = List.of(
                "Gradually increase workout intensity to improve endurance.",
                "Include strength training 2–3 times per week to support overall fitness.",
                "Maintain consistent training sessions to improve long-term performance."
        );

        List<String> suggestions = List.of(
                "Try a moderate 30–40 minute cardio workout such as jogging, cycling, or brisk walking.",
                "Include interval training once a week to improve cardiovascular fitness.",
                "Add a recovery or cross-training day such as swimming or yoga."
        );

        List<String> safety = List.of(
                "Always warm up before starting your workout and cool down afterwards.",
                "Stay hydrated and maintain proper nutrition for recovery.",
                "Stop exercising if you experience pain, dizziness, or unusual discomfort."
        );

        return Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .activityType(activity.getType())
                .recommendation("AI analysis was not available. Basic fitness guidance has been provided instead.")
                .improvements(improvements)
                .suggestions(suggestions)
                .safety(safety)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<String> extractSafetyGuidelines(JsonNode safety) {
        List<String> safetyData = new ArrayList<>();
        if(safety.isArray()){
            safety.forEach(safetyPoint -> {
               safetyData.add(safetyPoint.asText());
            });
        }
        return safetyData.isEmpty()? Collections.singletonList("Follow General Safety Guidelines."):safetyData;
    }

    private List<String> extractSuggestions(JsonNode suggestions) {
        List<String> suggestionsData = new ArrayList<>();
        if(suggestions.isArray()){
            suggestions.forEach(suggestion -> {
                String workout =  suggestion.path("workout").asText();
                String description =  suggestion.path("description").asText();
                suggestionsData.add(String.format("%s: %s",workout,description));
            });
        }
        return suggestionsData.isEmpty()? Collections.singletonList("No Specific suggestions provided"):suggestionsData;
    }

    private List<String> extractImprovements(JsonNode improvements) {
        List<String> improvementsData = new ArrayList<>();
        if(improvements.isArray()){
            improvements.forEach(improvement -> {
                String area = improvement.path("area").asText();
                String recommendation = improvement.path("recommendation").asText();
                improvementsData.add(String.format("%s: %s",area,recommendation));
            });
        }
        return improvementsData.isEmpty()? Collections.singletonList("No Specific improvements provided"):improvementsData;
    }

    private void addAnalysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String key, String prefix) {
        if(!analysisNode.path(key).isMissingNode()){
            fullAnalysis.append(prefix)
                    .append(analysisNode.path(key).asText())
                    .append("\n\n");
        }
    }

    private String createPromptForActivity(Activity activity) {
        return String.format("""
                        You are a professional fitness performance analyst.
                        
                        Analyze the following fitness activity and respond ONLY with valid JSON.
                        Do NOT include any explanation, markdown, or extra text outside JSON.
                        Ensure the JSON is syntactically valid.
                        
                        Required JSON format:
                        
                        {
                          "analysis": {
                            "overall": "Overall performance analysis",
                            "pace": "Pace analysis",
                            "heartRate": "Heart rate analysis",
                            "caloriesBurned": "Calories burned analysis"
                          },
                          "improvements": [
                            {
                              "area": "Improvement area name",
                              "recommendation": "Detailed actionable recommendation"
                            }
                          ],
                          "suggestions": [
                            {
                              "workout": "Workout name",
                              "description": "Workout description"
                            }
                          ],
                          "safety": [
                            "Safety recommendation 1",
                            "Safety recommendation 2"
                          ]
                        }
                        
                        Fitness Activity Data:
                        - Activity Type: %s
                        - Duration: %d minutes
                        - Calories Burned: %d
                        - Additional Metrics: %s
                        
                        Focus on:
                        - Performance quality
                        - Efficiency
                        - Training progression
                        - Recovery guidance
                        - Injury prevention
                        
                        Return ONLY valid JSON.
                        """,
                activity.getType(),
                activity.getDuration(),
                activity.getCaloriesBurned(),
                activity.getAdditionalMetrics()
        );
    }
}
