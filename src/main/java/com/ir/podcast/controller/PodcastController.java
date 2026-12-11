package com.ir.podcast.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 private static final Logger log = LoggerFactory.getLogger(PodcastController.class);
 private final PodcastCrawlerService crawler;private final SpeechToTextService stt;private final PodcastIndexService index;private final PodcastSearchAgent agent;
 public PodcastController(PodcastCrawlerService crawler,SpeechToTextService stt,PodcastIndexService index,PodcastSearchAgent agent){this.crawler=crawler;this.stt=stt;this.index=index;this.agent=agent;}
 @PostMapping("/crawl-and-index") public Map<String,Object> crawl(@RequestBody CrawlRequest request)throws Exception{
  long started=System.nanoTime();log.info("Crawl-and-index started url={} maxEpisodes={}",request.url(),request.episodeLimit());
  List<PodcastEpisode> episodes=stt.transcribe(crawler.crawl(request.url(),request.episodeLimit()));int chunks=index.index(episodes);
  log.info("Crawl-and-index completed episodes={} chunks={} durationMs={}",episodes.size(),chunks,(System.nanoTime()-started)/1_000_000);
  return Map.of("status","indexed","episodes",episodes.size(),"chunks",chunks);
 }
 @PostMapping("/seed") public Map<String,Object> seed(){long started=System.nanoTime();log.info("Seed started");var episodes=stt.sampleEpisodes();int chunks=index.index(episodes);log.info("Seed completed episodes={} chunks={} durationMs={}",episodes.size(),chunks,(System.nanoTime()-started)/1_000_000);return Map.of("status","indexed","episodes",episodes.size(),"chunks",chunks);}
 @GetMapping("/search") public SearchResponse search(@RequestParam String query,@RequestParam(defaultValue="5") int topK){long started=System.nanoTime();log.info("Search request query={} topK={}",query,topK);SearchResponse response=agent.search(query,topK);log.info("Search completed expandedQuery={} results={} durationMs={}",response.expandedQuery(),response.results().size(),(System.nanoTime()-started)/1_000_000);return response;}
}
