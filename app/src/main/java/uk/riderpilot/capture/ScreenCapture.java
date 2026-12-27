package uk.riderpilot.capture;
import android.accessibilityservice.AccessibilityService;
import android.os.SystemClock;
import android.view.accessibility.*;
import java.util.*;
public class ScreenCapture extends AccessibilityService {
 private final Map<String,Long> last=new HashMap<>();
 private final Map<String,String> lastShape=new HashMap<>();
 private final Map<String,Long> lastLog=new HashMap<>();
 @Override protected void onServiceConnected(){Logbook.append(this,"accessibility","connected",Map.of());}
 @Override public void onInterrupt(){Logbook.append(this,"accessibility","interrupted",Map.of());}
 @Override public void onAccessibilityEvent(AccessibilityEvent event){
  if(!Logbook.active(this))return;
  String pkg=event.getPackageName()==null?"":event.getPackageName().toString();
  String platform=FieldProbe.platform(pkg);
  if(platform==null)return;
  long now=SystemClock.elapsedRealtime();
  if(now-last.getOrDefault(pkg,0L)<350)return;last.put(pkg,now);
  List<AccessibilityWindowInfo> windows=getWindows();int visible=0;
  for(AccessibilityWindowInfo window:windows){
   AccessibilityNodeInfo root=window.getRoot();if(root==null)continue;
   try{
    if(root.getPackageName()==null||!pkg.contentEquals(root.getPackageName()))continue;
    visible++;probe(platform,root,window.getType(),event.getEventType(),now);
   }finally{root.recycle();}
  }
  if(visible==0){
   AccessibilityNodeInfo root=getRootInActiveWindow();
   if(root!=null){try{if(root.getPackageName()!=null&&pkg.contentEquals(root.getPackageName())){visible++;probe(platform,root,-1,event.getEventType(),now);}}finally{root.recycle();}}
  }
  if(visible==0&&now-lastLog.getOrDefault(platform,0L)>4000){lastLog.put(platform,now);Logbook.append(this,"accessibility","no_visible_tree",Map.of("platform",platform,"event_type",event.getEventType()));}
 }
 private void probe(String platform,AccessibilityNodeInfo root,int window,int event,long now){
  Scan scan=new Scan();walk(root,scan,0);Map<String,Object> m=FieldProbe.inspect(scan.text);m.put("platform",platform);m.put("window_type",window);m.put("node_count",scan.nodes);m.put("clickable_count",scan.clickable);m.put("confirm_clickable",scan.confirm);m.put("map_like_nodes",scan.mapNodes);
  m.put("unknown_text_fields",scan.unknown);
  String key=platform+":"+window;String fingerprint=m.toString();
  if(fingerprint.equals(lastShape.get(key))&&now-lastLog.getOrDefault(key,0L)<8000)return;
  lastShape.put(key,fingerprint);lastLog.put(key,now);m.put("event_type",event);Logbook.append(this,"accessibility","visible_tree",m);
 }
 static class Scan{int nodes,clickable,mapNodes,unknown;boolean confirm;List<String> text=new ArrayList<>();}
 private void walk(AccessibilityNodeInfo n,Scan s,int depth){
  if(depth>24||s.nodes>=350)return;s.nodes++;
  if(n.isClickable())s.clickable++;
  String cls=n.getClassName()==null?"":n.getClassName().toString().toLowerCase(Locale.ROOT);
  if(cls.contains("map")||cls.contains("surfaceview")||cls.contains("textureview"))s.mapNodes++;
  for(CharSequence item:new CharSequence[]{n.getText(),n.getContentDescription()}){
   if(item==null||item.length()==0||item.length()>4096)continue;String v=item.toString();
   if(!s.text.contains(v)&&s.text.size()<200)s.text.add(v);
   if(n.isClickable()&&(v.equalsIgnoreCase("confirm")||v.equalsIgnoreCase("accept")))s.confirm=true;
   if(n.isClickable()&&v.length()>35)s.unknown++;
  }
  for(int i=0;i<n.getChildCount()&&s.nodes<350;i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){try{walk(c,s,depth+1);}finally{c.recycle();}}}
 }
}
