package com.ir.podcast.ir;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import java.nio.file.*;

@Configuration
public class VectorStoreConfig {
 @Bean VectorStore podcastVectorStore(EmbeddingModel model,@Value("${app.index.path:podcast-vector-store.json}") String path){
  SimpleVectorStore store=SimpleVectorStore.builder(model).build();
  Path file=Path.of(path); if(Files.exists(file)) try{store.load(file.toFile());}catch(Exception e){throw new IllegalStateException("Unable to load vector index",e);} return store;
 }
}
