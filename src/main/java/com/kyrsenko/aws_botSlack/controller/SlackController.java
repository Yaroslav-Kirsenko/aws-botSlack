package com.kyrsenko.aws_botSlack.controller;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kyrsenko.aws_botSlack.service.AIService;
import com.kyrsenko.aws_botSlack.service.SlackService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/slack")
public class SlackController {

    private final SlackService slackService;
    private final AIService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SlackController(SlackService slackService, AIService aiService) {
        this.slackService = slackService;
        this.aiService = aiService;
    }

    @PostMapping("/events")
    public ResponseEntity<String> handleSlackEvent(@RequestBody String payload) throws IOException {
        JsonNode jsonNode = objectMapper.readTree(payload);
        String type = jsonNode.path("type").asText();

        // 1. Перевірка Slack URL verification
        if ("url_verification".equals(type)) {
            return ResponseEntity.ok(jsonNode.path("challenge").asText());
        }

        // 2. Обробка повідомлення або згадки
        if ("event_callback".equals(type)) {
            JsonNode event = jsonNode.path("event");

            if (event.has("bot_id")) {
                return ResponseEntity.ok("ignored"); // Не відповідати на повідомлення від ботів
            }

            String eventType = event.path("type").asText();
            String text = event.path("text").asText().toLowerCase();
            String channel = event.path("channel").asText();

            if ("app_mention".equals(eventType) || "message".equals(eventType)) {
                String aiResponse = aiService.answer(text);
                slackService.sendMessageWithRatingButtons(channel, aiResponse); // ⬅ надсилаємо з кнопками
            }

            return ResponseEntity.ok("ok");
        }

        if ("block_actions".equals(type)) {
            JsonNode actions = jsonNode.path("actions");
            String actionId = actions.get(0).path("action_id").asText();

            JsonNode channelNode = jsonNode.path("channel");
            String channelId = channelNode.path("id").asText();

            if ("feedback_useful".equals(actionId)) {
                slackService.sendMessage("✅ Дякуємо за ваш позитивний відгук!", channelId);
            } else if ("feedback_not_useful".equals(actionId)) {
                slackService.sendMessage("❌ Дякуємо! Ми покращимо відповідь.", channelId);
            }

            return ResponseEntity.ok("");
        }

        return ResponseEntity.ok("ok");
    }

    @PostMapping("/interactions")
    public ResponseEntity<String> handleInteraction(@RequestParam("payload") String payloadJson) throws Exception {
        JsonNode payload = objectMapper.readTree(payloadJson);

        String actionId = payload.at("/actions/0/action_id").asText();
        String user = payload.at("/user/username").asText();
        String channel = payload.at("/channel/id").asText();


        if ("feedback_useful".equals(actionId)) {
            slackService.sendMessage("Дякуємо за корисну оцінку! 🙌", channel);
        } else if ("feedback_not_useful".equals(actionId)) {
            slackService.sendMessage("Шкода, що відповідь не була корисною. 😢", channel);
        }

        return ResponseEntity.ok(""); // Slack очікує 200 OK
    }
}
