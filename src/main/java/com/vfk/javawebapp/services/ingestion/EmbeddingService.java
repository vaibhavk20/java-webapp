package com.vfk.javawebapp.services.ingestion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Service
public class EmbeddingService {

    private static final int EXPECTED_DIMENSIONS = 768;

    private final RestClient restClient;
    private final String model;

    public EmbeddingService(@Value("${app.ai.ollama.base-url:http://localhost:11434}") String baseUrl,
                            @Value("${app.ai.ollama.embed-model:nomic-embed-text}") String model) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(30));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
        this.model = model;
    }

    public float[] embed(String text) {
        EmbedResponse response = restClient.post()
                .uri("/api/embed")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new EmbedRequest(model, text))
                .retrieve()
                .body(EmbedResponse.class);

        if (response == null || response.embeddings() == null || response.embeddings().isEmpty()) {
            throw new IllegalStateException("Embedding model returned an empty vector");
        }

        List<Double> values = response.embeddings().getFirst();
        if (values.size() != EXPECTED_DIMENSIONS) {
            throw new IllegalStateException("Expected " + EXPECTED_DIMENSIONS + " dimensions, got " + values.size());
        }

        float[] vector = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            vector[i] = values.get(i).floatValue();
        }
        return vector;
    }

    public String toPgVectorLiteral(float[] vector) {
        StringBuilder sb = new StringBuilder(vector.length * 10);
        sb.append('[');
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(vector[i]);
        }
        sb.append(']');
        return sb.toString();
    }

    private record EmbedRequest(String model, String input) {}
    private record EmbedResponse(List<List<Double>> embeddings) {}
}
