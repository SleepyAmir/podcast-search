package com.ir.podcast.model;
import java.util.List;
public record SearchResponse(String originalQuery, String expandedQuery, String agentSummary, List<SearchResultItem> results) {}
