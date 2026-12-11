package com.ir.podcast.model;
import java.util.List;
public record PodcastEpisode(String id, String title, String description, String audioUrl, List<TranscriptSegment> transcriptSegments) {}
