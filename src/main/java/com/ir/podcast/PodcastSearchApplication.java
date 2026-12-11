package com.ir.podcast;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class PodcastSearchApplication {
    private static final Logger log = LoggerFactory.getLogger(PodcastSearchApplication.class);
    @Value("${spring.ai.openai.base-url:}") private String baseUrl;
    @Value("${spring.ai.openai.chat.completions-path:/v1/chat/completions}") private String completionsPath;
    @Value("${spring.ai.openai.embedding.embeddings-path:/v1/embeddings}") private String embeddingsPath;
    @Value("${spring.ai.openai.chat.options.model:}") private String chatModel;
    @Value("${spring.ai.openai.embedding.options.model:}") private String embeddingModel;
    @Value("${app.stt.mode:mock}") private String sttMode;
    @Value("${app.index.path:podcast-vector-store.json}") private String vectorPath;
    @Value("${GEMINI_API_KEY:}") private String apiKey;

    public static void main(String[] args) { SpringApplication.run(PodcastSearchApplication.class, args); }

    @EventListener(ApplicationReadyEvent.class)
    public void diagnostics() {
        String masked = apiKey == null || apiKey.isBlank() ? "missing" : apiKey.substring(0, Math.min(4, apiKey.length())) + "***";
        log.info("Startup diagnostics: Gemini base-url={}, completions-path={}, embeddings-path={}, chat-model={}, embedding-model={}, STT mode={}, vector-store={}, API key={}", baseUrl, completionsPath, embeddingsPath, chatModel, embeddingModel, sttMode, vectorPath, masked);
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("your-key-here")) log.warn("GEMINI_API_KEY is missing; Gemini chat/embedding requests will not authenticate. Set GEMINI_API_KEY in the environment.");
    }
}
