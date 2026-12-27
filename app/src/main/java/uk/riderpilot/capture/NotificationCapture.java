package uk.riderpilot.capture;
import android.app.Notification;
import android.os.Bundle;
import android.service.notification.*;
import java.util.*;
public class NotificationCapture extends NotificationListenerService {
 @Override public void onListenerConnected(){Logbook.append(this,"notification","connected",Map.of());}
 @Override public void onListenerDisconnected(){Logbook.append(this,"notification","disconnected",Map.of());}
 @Override public void onNotificationPosted(StatusBarNotification sbn){
  String p=FieldProbe.platform(sbn.getPackageName());if(p==null||!Logbook.active(this))return;
  List<String> values=new ArrayList<>();Bundle b=sbn.getNotification().extras;
  if(b!=null)for(String k:new String[]{Notification.EXTRA_TITLE,Notification.EXTRA_TEXT,Notification.EXTRA_BIG_TEXT,Notification.EXTRA_SUB_TEXT}){CharSequence v=b.getCharSequence(k);if(v!=null&&v.length()<4096&&!values.contains(v.toString()))values.add(v.toString());}
  Map<String,Object> m=FieldProbe.inspect(values);m.put("platform",p);m.put("notification_fields_present",values.size());Logbook.append(this,"notification","posted",m);
 }
 @Override public void onNotificationRemoved(StatusBarNotification sbn){String p=FieldProbe.platform(sbn.getPackageName());if(p!=null)Logbook.append(this,"notification","removed",Map.of("platform",p));}
}
