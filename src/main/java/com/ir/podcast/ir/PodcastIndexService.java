package com.ir.podcast.ir;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ir.podcast.model.*;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.file.*;
import java.util.*;

@Service
public class PodcastIndexService {
 private static final Logger log = LoggerFactory.getLogger(PodcastIndexService.class);
 private final VectorStore store; private final PersianTextPreprocessor preprocessor;
 @Value("${app.index.path:podcast-vector-store.json}") private String path;
 public PodcastIndexService(VectorStore store, PersianTextPreprocessor preprocessor){this.store=store;this.preprocessor=preprocessor;}
 public synchronized int index(List<PodcastEpisode> episodes){
  log.info("Indexing started episodes={}",episodes.size());
  List<Document> docs=new ArrayList<>();
  for(PodcastEpisode e:episodes) { int segmentNumber=0; for(TranscriptSegment seg:e.transcriptSegments()==null?List.<TranscriptSegment>of():e.transcriptSegments()) {int chunkNumber=0;for(TranscriptSegment c:preprocessor.chunk(seg,90,18)){
   Map<String,Object> metadata=new HashMap<>();metadata.put("episodeId",e.id());metadata.put("title",e.title());metadata.put("audioUrl",e.audioUrl());metadata.put("startTimeSeconds",c.startTimeSeconds());
   // Stable IDs make repeated seed/index operations replace, rather than duplicate, the same chunks.
   String id=UUID.nameUUIDFromBytes((e.id()+":"+segmentNumber+":"+chunkNumber).getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
   docs.add(new Document(id,preprocessor.normalize(c.text()),metadata));chunkNumber++;}segmentNumber++;}}
  log.info("Prepared {} transcript chunks",docs.size());
  if(!docs.isEmpty())store.add(docs); persist(); return docs.size();
 }
 public List<ScoredDocument> searchTopK(String query,int topK){
  int k=Math.max(1,Math.min(topK,50));
  return store.similaritySearch(SearchRequest.builder().query(preprocessor.normalize(query)).topK(k).build()).stream()
   .map(d->new ScoredDocument(d.getText(),d.getMetadata(),d.getScore()==null?0:d.getScore())).toList();
 }
 private void persist(){ if(store instanceof SimpleVectorStore simple) try{simple.save(Path.of(path).toFile());}catch(Exception e){throw new IllegalStateException("Unable to save vector index",e);} }
 public record ScoredDocument(String text,Map<String,Object> metadata,double score){}
}
