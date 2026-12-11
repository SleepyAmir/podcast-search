package com.ir.podcast.controller;
import com.ir.podcast.agent.PodcastSearchAgent;
import com.ir.podcast.crawler.PodcastCrawlerService;
import com.ir.podcast.ir.PodcastIndexService;
import com.ir.podcast.model.*;
import com.ir.podcast.stt.SpeechToTextService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class PodcastController {
 private final PodcastCrawlerService crawler;private final SpeechToTextService stt;private final PodcastIndexService index;private final PodcastSearchAgent agent;
 public PodcastController(PodcastCrawlerService crawler,SpeechToTextService stt,PodcastIndexService index,PodcastSearchAgent agent){this.crawler=crawler;this.stt=stt;this.index=index;this.agent=agent;}
 @PostMapping("/crawl-and-index") public Map<String,Object> crawl(@RequestBody CrawlRequest request)throws Exception{
  List<PodcastEpisode> episodes=stt.transcribe(crawler.crawl(request.url(),request.episodeLimit()));int chunks=index.index(episodes);
  return Map.of("status","indexed","episodes",episodes.size(),"chunks",chunks);
 }
 @PostMapping("/seed") public Map<String,Object> seed(){var episodes=stt.sampleEpisodes();return Map.of("status","indexed","episodes",episodes.size(),"chunks",index.index(episodes));}
 @GetMapping("/search") public SearchResponse search(@RequestParam String query,@RequestParam(defaultValue="5") int topK){return agent.search(query,topK);}
}
