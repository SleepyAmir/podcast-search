package com.ir.podcast.ir;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import java.nio.file.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class VectorStoreConfig {
 private static final Logger log = LoggerFactory.getLogger(VectorStoreConfig.class);
 @Bean VectorStore podcastVectorStore(EmbeddingModel model,@Value("${app.index.path:podcast-vector-store.json}") String path){
  SimpleVectorStore store=SimpleVectorStore.builder(model).build();
  Path file=Path.of(path); if(Files.exists(file)) try{if(Files.size(file)==0){log.warn("Vector store file {} is empty; starting with a fresh index",file);}else{store.load(file.toFile());log.info("Loaded vector store from {}",file);}}catch(Exception e){log.error("Vector store file {} is unreadable or corrupt; starting with an empty index",file,e);} return store;
 }
}
