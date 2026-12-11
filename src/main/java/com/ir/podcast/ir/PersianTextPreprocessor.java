package com.ir.podcast.ir;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ir.podcast.model.TranscriptSegment;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;
import java.text.Normalizer;
import java.util.*;

@Component
public class PersianTextPreprocessor {
 private static final Logger log = LoggerFactory.getLogger(PersianTextPreprocessor.class);
 public String normalize(String input){
  log.debug("Normalizing text chars={}",input==null?0:input.length());
  if(input==null)return "";
  String s=Jsoup.parse(input).text().replace('ي','ی').replace('ى','ی').replace('ك','ک');
  StringBuilder b=new StringBuilder(); for(char c:s.toCharArray()){ if(c>='٠'&&c<='٩') b.append((char)('0'+c-'٠')); else if(c>='۰'&&c<='۹') b.append((char)('0'+c-'۰')); else b.append(c); }
  // Keep stop words: dense embeddings benefit from full sentence syntax and contextual meaning.
  return Normalizer.normalize(b,Normalizer.Form.NFC).replaceAll("\\s+"," ").trim();
 }
 public List<TranscriptSegment> chunk(TranscriptSegment segment,int maxWords,int overlap){
  String[] words=normalize(segment.text()).split("\\s+"); if(words.length==0||words[0].isEmpty())return List.of();
  List<TranscriptSegment> chunks=new ArrayList<>(); int step=Math.max(1,maxWords-Math.max(0,overlap));
  for(int start=0;start<words.length;start+=step){int end=Math.min(words.length,start+maxWords); chunks.add(new TranscriptSegment(segment.startTimeSeconds(),segment.endTimeSeconds(),String.join(" ",Arrays.copyOfRange(words,start,end)))); if(end==words.length)break;}
  return chunks;
 }
}
