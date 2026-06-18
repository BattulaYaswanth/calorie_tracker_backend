package org.yaswanth.calorie_tracker_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import java.util.Map;

@RequiredArgsConstructor
@Service
public class AiChatService {
    private final OpenAiChatModel chatModel;
    public Map<String,ChatResponse> getResponse(String imageUrl,String quantity) {
        String prompt = """
You are a nutrition analysis expert.

Analyze the provided food image and/or food description and estimate its nutritional values.

Food image: %s
User quantity: %s

Return ONLY valid JSON with the following schema:

{
  "food_name": "string",
  "estimated_quantity": "string",
  "estimated_calories": 0,
  "macronutrients": {
    "protein_g": 0,
    "carbohydrates_g": 0,
    "fat_g": 0,
    "fiber_g": 0,
    "sugar_g": 0
  },
  "confidence": "high|medium|low",
  "assumptions": ["string"]
}
""".formatted(imageUrl, quantity);
        ChatResponse response = this.chatModel.call(
                new Prompt(
                        prompt,
                        OpenAiChatOptions.builder()
                                .model("openai/gpt-oss-120b")
                                .temperature(0.5)
                                .build()
                ));
        return Map.of("generation",response);
    }
}
