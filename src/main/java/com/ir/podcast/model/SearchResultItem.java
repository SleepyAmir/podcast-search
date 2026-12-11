package com.ir.podcast.model;
public record SearchResultItem(int rank, double similarityScore, String episodeTitle, String audioUrl, double startTimeSeconds, String matchedSnippet, String agentExplanation) {}
