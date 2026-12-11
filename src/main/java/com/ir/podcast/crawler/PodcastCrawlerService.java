package com.ir.podcast.crawler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ir.podcast.model.PodcastEpisode;
import com.ir.podcast.model.TranscriptSegment;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.parser.Parser;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class PodcastCrawlerService {
 private static final Logger log = LoggerFactory.getLogger(PodcastCrawlerService.class);
 public List<PodcastEpisode> crawl(String url, int maxEpisodes) throws Exception {
  log.info("Crawling url={} maxEpisodes={}",url,maxEpisodes);
  Document doc = Jsoup.connect(url).parser(Parser.xmlParser()).userAgent("PodcastSearchBot/1.0").timeout(15000).get();
  boolean rss = doc.select("channel item").size() > 0 || doc.select("entry").size() > 0;
  if (rss) { List<PodcastEpisode> episodes=rssEpisodes(doc, maxEpisodes); log.info("RSS crawl completed episodes={}",episodes.size()); return episodes; }
  Document html = Jsoup.parse(doc.html(), url);
  LinkedHashMap<String, PodcastEpisode> found = new LinkedHashMap<>();
  for (var a : html.select("a[href], audio[src], audio source[src]")) {
   String link = a.hasAttr("href") ? a.absUrl("href") : a.absUrl("src");
   if (!link.toLowerCase(Locale.ROOT).contains(".mp3")) continue;
   String title = a.hasAttr("href") ? a.text() : a.parent().text(); if(title.isBlank()) title = html.title();
   found.putIfAbsent(link, new PodcastEpisode(UUID.randomUUID().toString(), title, "", link, List.of()));
   if(found.size() >= maxEpisodes) break;
  }
  log.info("HTML crawl completed episodes={}",found.size());
  return List.copyOf(found.values());
 }
 private List<PodcastEpisode> rssEpisodes(Document doc, int max) {
  var entries = doc.select("channel item"); if(entries.isEmpty()) entries = doc.select("entry");
  List<PodcastEpisode> out = new ArrayList<>(); AtomicInteger ids = new AtomicInteger();
  for(var item : entries) {
   String audio = "";
   var enclosure = item.selectFirst("enclosure[url]"); if(enclosure != null) audio = enclosure.attr("url");
   if(audio.isBlank()) { var media = item.selectFirst("link[rel=enclosure][href]"); if(media != null) audio = media.attr("href"); }
   if(audio.isBlank() || !audio.toLowerCase(Locale.ROOT).contains(".mp3")) continue;
   String title = text(item,"title"), description = text(item,"description"); if(description.isBlank()) description=text(item,"summary");
   out.add(new PodcastEpisode("crawl-"+ids.incrementAndGet(), title, description, audio, List.of()));
   if(out.size() >= max) break;
  }
  return out;
 }
 private String text(org.jsoup.nodes.Element e,String selector){ var x=e.selectFirst(selector); return x == null ? "" : x.text(); }
}
