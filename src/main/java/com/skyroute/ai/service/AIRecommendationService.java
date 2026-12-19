
package com.skyroute.ai.service;

import com.openai.client.OpenAIClient;
import com.openai.models.ChatModel;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.skyroute.ai.dto.AIRecommendationRequest;
import org.springframework.stereotype.Service;

@Service
public class AIRecommendationService {

    private final OpenAIClient openAIClient;

    public AIRecommendationService(OpenAIClient openAIClient) {
        this.openAIClient = openAIClient;
    }

    public String getRecommendations(AIRecommendationRequest request) {

        String prompt = """
                You are SkyRoute AI, an intelligent flight travel assistant.

                Suggest suitable travel options using these details:

                Origin: %s
                Destination: %s
                Departure Date: %s
                Passengers: %d
                Budget: %s INR
                Preferences: %s

                Give useful travel suggestions in simple language.
                Do not invent flight availability, prices or booking details.
                Explain that actual flights must be checked in SkyRoute.
                """.formatted(
                request.getOrigin(),
                request.getDestination(),
                request.getDepartureDate(),
                request.getPassengers(),
                request.getBudget(),
                request.getPreferences()
        );

        ChatCompletionCreateParams params =
                ChatCompletionCreateParams.builder()
                        .model(ChatModel.GPT_4O_MINI)
                        .addUserMessage(prompt)
                        .build();

        ChatCompletion completion =
                openAIClient.chat().completions().create(params);

        return completion.toString();    }
}