package com.ir.podcast.agent;

import com.ir.podcast.ir.PodcastIndexService;
import com.ir.podcast.model.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class PodcastSearchAgent {
 private final PodcastIndexService index; private final ChatClient chat;
 public PodcastSearchAgent(PodcastIndexService index,ChatClient.Builder builder){this.index=index;this.chat=builder.build();}
 public SearchResponse search(String query,int topK){
  String expanded;
  try {expanded=chat.prompt().system("پرس‌وجوی فارسی را با معادل‌ها و مفاهیم فنی فارسی و انگلیسی گسترش بده. فقط عبارت توسعه‌یافته را بده.").user(query).call().content(); if(expanded==null||expanded.isBlank())expanded=query;}
  catch(Exception ex){expanded=query+" software programming فناوری نرم‌افزار";}
  var docs=index.searchTopK(expanded,topK); List<SearchResultItem> items=new ArrayList<>(); int rank=1;
  for(var d:docs){var m=d.metadata();String title=String.valueOf(m.getOrDefault("title","پادکست"));String url=String.valueOf(m.getOrDefault("audioUrl",""));double time=((Number)m.getOrDefault("startTimeSeconds",0d)).doubleValue();
   items.add(new SearchResultItem(rank++,d.score(),title,url,time,d.text(),"این بخش از گفت‌وگو درباره «"+query+"» محتوای مرتبط دارد.")); }
  String summary=items.isEmpty()?"نتیجه‌ای پیدا نشد. ابتدا پادکست‌ها را نمایه‌سازی کنید.":"«"+query+"» در "+items.size()+" بخش مرتبط از پادکست‌ها پیدا شد؛ نتایج بر اساس شباهت معنایی رتبه‌بندی شده‌اند.";
  return new SearchResponse(query,expanded,summary,items);
 }
}
