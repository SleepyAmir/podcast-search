package com.ir.podcast.stt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ir.podcast.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SpeechToTextService {
 private static final Logger log = LoggerFactory.getLogger(SpeechToTextService.class);
 @Value("${app.stt.mode:mock}") private String mode;
 @Value("${app.stt.whisper-script:scripts/transcribe.py}") private String script;
 @Value("${app.stt.whisper-python:python3}") private String python;
 public List<PodcastEpisode> sampleEpisodes() {
  String[] titles={"مایکروسرویس‌ها و Spring Boot","داکر و مسیر استقرار DevOps","هوش مصنوعی و سامانه‌های RAG","Clean Code و معماری نرم‌افزار","ایندکس‌گذاری پایگاه داده"};
  String[] texts={
   "در معماری مایکروسرویس با Spring Boot هر سرویس مسئول یک قابلیت مستقل است. برای ارتباط سرویس‌ها از REST و پیام‌رسان استفاده می‌کنیم و با کشینگ و load balancing مقیاس‌پذیری را افزایش می‌دهیم.",
   "در این قسمت از Docker و DevOps صحبت می‌کنیم. ساخت image قابل تکرار، استفاده از container و پیاده‌سازی CI CD کمک می‌کند استقرار برنامه سریع و قابل اعتماد باشد.",
   "برای ساخت سامانه‌های RAG ابتدا اسناد را به chunk تقسیم و embedding تولید می‌کنیم. سپس vector database با جستجوی معنایی، context مرتبط را برای مدل زبانی بازیابی می‌کند.",
   "Clean Code یعنی نام‌گذاری روشن، توابع کوچک و جداسازی مسئولیت‌ها. معماری نرم‌افزار خوب وابستگی‌ها را کنترل می‌کند و تغییر و نگهداری سیستم را آسان‌تر می‌سازد.",
   "ایندکس‌گذاری پایگاه داده با B-tree و انتخاب درست ستون‌ها باعث بهبود query می‌شود. باید هزینه نوشتن و فضای ذخیره‌سازی را هم در کنار سرعت خواندن در نظر بگیریم."};
  List<PodcastEpisode> result=new ArrayList<>();
  for(int i=0;i<titles.length;i++){ var seg=new TranscriptSegment(12+i*7, 30+i*7, texts[i]); result.add(new PodcastEpisode("sample-"+(i+1),titles[i],texts[i],"https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",List.of(seg))); }
  return result;
 }
 public List<PodcastEpisode> transcribe(List<PodcastEpisode> episodes) {
  log.info("Transcription started mode={} episodes={}",mode,episodes.size());
  if(!"whisper".equalsIgnoreCase(mode)) return sampleForMissingTranscripts(episodes);
  List<PodcastEpisode> result=new ArrayList<>();
  for(PodcastEpisode e:episodes){
   try { Process p=new ProcessBuilder(python,script,e.audioUrl(),"--language","fa").redirectErrorStream(true).start();
    String output=new String(p.getInputStream().readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
    if(p.waitFor()!=0) throw new IllegalStateException("Whisper failed: "+output);
    result.add(parseWhisper(e,output));
   } catch(Exception ex){ throw new IllegalStateException("Could not transcribe episode "+e.title()+": "+ex.getMessage(),ex); }
  }
  return result;
 }
 private PodcastEpisode parseWhisper(PodcastEpisode e,String json) throws Exception {
  var root=new com.fasterxml.jackson.databind.ObjectMapper().readTree(json); List<TranscriptSegment> segments=new ArrayList<>();
  for(var s:root.path("segments")) segments.add(new TranscriptSegment(s.path("start").asDouble(),s.path("end").asDouble(),s.path("text").asText()));
  return new PodcastEpisode(e.id(),e.title(),e.description(),e.audioUrl(),segments);
 }
 private List<PodcastEpisode> sampleForMissingTranscripts(List<PodcastEpisode> episodes){
  if(episodes.stream().allMatch(e->e.transcriptSegments()!=null&&!e.transcriptSegments().isEmpty())) return episodes;
  List<PodcastEpisode> samples=sampleEpisodes();
  List<PodcastEpisode> out=new ArrayList<>(); for(int i=0;i<episodes.size();i++){var e=episodes.get(i); var s=samples.get(i%samples.size()); out.add(new PodcastEpisode(e.id(),e.title(),e.description(),e.audioUrl(),s.transcriptSegments()));} return out;
 }
}
