package com.kyrsenko.aws_botSlack.service;


import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class AIService {

    private final HttpClient client;
    private final Gson gson;

    @Value("${api.apiUrl}")
    private String apiUrl;

    @Value("${api.apiKey}")
    private String apiKey;

    public AIService() {
        this.client = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    public String answer(String text) {
        // Формуємо тіло запиту згідно зі структурою Gemini API
        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", text)
                        })
                }
        );

        String jsonRequestBody = gson.toJson(requestBody);
        String fullUrl = apiUrl + "?key=" + apiKey;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonRequestBody, StandardCharsets.UTF_8))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonObject jsonResponse = JsonParser.parseString(response.body()).getAsJsonObject();

                JsonArray candidates = jsonResponse.getAsJsonArray("candidates");
                if (candidates != null && candidates.size() > 0) {
                    JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
                    JsonObject content = firstCandidate.getAsJsonObject("content");
                    JsonArray parts = content.getAsJsonArray("parts");

                    if (parts != null && parts.size() > 0) {
                        String aiText = parts.get(0).getAsJsonObject().get("text").getAsString();
                        return aiText;
                    }
                }
                return "Відповідь AI не містить тексту.";
            } else {
                return "Помилка: " + response.statusCode() + "\nВідповідь API: " + response.body();
            }
        } catch (Exception e) {
            return "Помилка з'єднання: " + e.getMessage();
        }
    }
}
