package com.kyrsenko.aws_botSlack.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class SlackService {

    @Value("${slack.bot.token}")
    private String slackToken;

    @Value("${slack.default.channel}")
    public String defaultChannelId;

    private static final String SLACK_API_URL = "https://slack.com/api/chat.postMessage";
    private final RestTemplate restTemplate = new RestTemplate();

    public void sendMessage(String messageText, String channelId) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("channel", channelId);
        requestBody.put("text", messageText);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(slackToken);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(SLACK_API_URL, entity, String.class);

        System.out.println("HTTP статус: " + response.getStatusCode());
        System.out.println("Slack відповідь: " + response.getBody());
    }

    public void sendMessageWithRatingButtons(String channelId, String aiResponse) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("channel", channelId);

        Map<String, Object> section = Map.of(
                "type", "section",
                "text", Map.of(
                        "type", "mrkdwn",
                        "text", "*AI відповідь:*\n" + aiResponse
                )
        );

        Map<String, Object> likeButton = Map.of(
                "type", "button",
                "text", Map.of("type", "plain_text", "text", "👍 Корисно"),
                "style", "primary",
                "value", "feedback_useful",
                "action_id", "feedback_useful"
        );

        Map<String, Object> dislikeButton = Map.of(
                "type", "button",
                "text", Map.of("type", "plain_text", "text", "👎 Не корисно"),
                "style", "danger",
                "value", "feedback_not_useful",
                "action_id", "feedback_not_useful"
        );

        Map<String, Object> actions = Map.of(
                "type", "actions",
                "elements", new Object[]{likeButton, dislikeButton}
        );

        requestBody.put("blocks", new Object[]{section, actions});

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(slackToken);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(SLACK_API_URL, entity, String.class);

        System.out.println("HTTP статус: " + response.getStatusCode());
        System.out.println("Slack відповідь: " + response.getBody());
    }


}
