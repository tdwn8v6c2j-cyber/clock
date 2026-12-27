package uk.riderpilot.capture;
import android.content.*;
import android.os.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

final class Logbook {
 static final long LIMIT=8*60*60*1000L, MAX_BYTES=2_000_000;
 static final String FILE="capture-report.jsonl";
 private static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("session",0);}
 static synchronized boolean active(Context c){long start=prefs(c).getLong("start",-1),now=SystemClock.elapsedRealtime();return prefs(c).getBoolean("active",false)&&start>=0&&now>=start&&now-start<LIMIT&&c.getFileStreamPath(FILE).length()<MAX_BYTES;}
 static synchronized void start(Context c){
  prefs(c).edit().putBoolean("active",true).putLong("start",SystemClock.elapsedRealtime()).apply();
  append(c,"session","start",Map.of("android_api",Build.VERSION.SDK_INT,"test_version","0.1","max_hours",8));
 }
 static synchronized void stop(Context c){if(active(c))append(c,"session","stop",Map.of());prefs(c).edit().putBoolean("active",false).apply();}
 static synchronized void clear(Context c){stop(c);c.deleteFile(FILE);}
 static synchronized void append(Context c,String source,String event,Map<String,?> fields){
  if(!active(c))return;try{
   JSONObject j=new JSONObject();j.put("elapsed_ms",SystemClock.elapsedRealtime()-prefs(c).getLong("start",0));j.put("source",source);j.put("event",event);
   for(var entry:fields.entrySet())j.put(entry.getKey(),JSONObject.wrap(entry.getValue()));
   byte[] bytes=(j.toString()+"\n").getBytes(StandardCharsets.UTF_8);if(c.getFileStreamPath(FILE).length()+bytes.length>MAX_BYTES){prefs(c).edit().putBoolean("active",false).apply();return;}
   try(FileOutputStream f=c.openFileOutput(FILE,Context.MODE_APPEND)){f.write(bytes);}
  }catch(Exception ignored){}
 }
 static synchronized byte[] read(Context c)throws IOException{
  if(!c.getFileStreamPath(FILE).exists())return new byte[0];
  try(FileInputStream in=c.openFileInput(FILE);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return out.toByteArray();}
 }
}
