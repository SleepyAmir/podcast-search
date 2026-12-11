package com.ir.podcast.model;
public record CrawlRequest(String url, Integer maxEpisodes) {
 public int episodeLimit(){ return maxEpisodes == null || maxEpisodes < 1 ? 5 : Math.min(maxEpisodes,100); }
}
