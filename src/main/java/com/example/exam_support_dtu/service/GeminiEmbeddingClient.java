package com.example.exam_support_dtu.service;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeminiEmbeddingClient {

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String EMBED_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-embedding-2:embedContent?key=";

    public String getEmbedding(String text) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = EMBED_API_URL + apiKey;

            // Build request body theo chuẩn API của Gemini
            JSONObject body = new JSONObject();
            JSONObject model = new JSONObject();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();

            part.put("text", text);
            parts.put(part);
            content.put("parts", parts);
            model.put("content", content);
            body.put("model", "models/gemini-embedding-2");
            body.put("content", content);

            // nén 3072 số  còn 768 số:
            body.put("outputDimensionality", 768);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> request = new HttpEntity<>(body.toString(), headers);

            // Gọi API
            String response = restTemplate.postForObject(url, request, String.class);

            // Parse kết quả trả về lấy mảng giá trị (values)
            JSONObject jsonResponse = new JSONObject(response);
            JSONArray values = jsonResponse.getJSONObject("embedding").getJSONArray("values");

            // Trả về dạng chuỗi "[0.123, 0.456, ...]" để ép kiểu SQL cho pgvector
            return values.toString();

        } catch (Exception e) {
            System.err.println("Lỗi khi nhúng vector: " + e.getMessage());
            return null;
        }
    }
}