package uk.riderpilot.capture;
import android.app.Activity;
import android.os.*;
import android.content.*;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.view.*;
import java.io.*;
import java.util.*;
public class MainActivity extends Activity {
 private final Handler handler=new Handler(Looper.getMainLooper());private TextView status;
 private static final int BG=0xff111815,CARD=0xff1d2c26,WHITE=0xfff5faf6,MUTED=0xffa8b9af,GREEN=0xff64e5a2;
 private LinearLayout page;
 private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 private LinearLayout card(String title){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(16),dp(16),dp(16),dp(16));GradientDrawable bg=new GradientDrawable();bg.setColor(CARD);bg.setCornerRadius(dp(16));c.setBackground(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);page.addView(c,p);TextView h=text(title,19,WHITE);h.setTypeface(null,Typeface.BOLD);c.addView(h);return c;}
 private void note(LinearLayout c,String s){TextView t=text(s,14,MUTED);t.setPadding(0,dp(8),0,dp(5));c.addView(t);}
 private void button(LinearLayout c,String s,Runnable run){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(0xff10231a);GradientDrawable d=new GradientDrawable();d.setColor(GREEN);d.setCornerRadius(dp(10));b.setBackground(d);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.topMargin=dp(10);c.addView(b,p);b.setOnClickListener(v->run.run());}
 @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(16),dp(18),dp(16),dp(24));scroll.addView(page);setContentView(scroll);
  scroll.setOnApplyWindowInsetsListener((v,i)->{if(Build.VERSION.SDK_INT>=35){android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(0,bars.top,0,bars.bottom);}return i;});
  TextView t=text("RiderPilot Capture",29,WHITE);t.setTypeface(null,Typeface.BOLD);page.addView(t);TextView sub=text("Private diagnostic • Read only",14,MUTED);sub.setPadding(0,0,0,dp(18));page.addView(sub);
  LinearLayout c=card("Session");status=text("",16,WHITE);c.addView(status);
  button(c,"Start 8-hour test",()->{if(Logbook.active(this)){toast("Already running");return;}Logbook.start(this);refresh();});
  button(c,"Stop recording",()->{Logbook.stop(this);refresh();});
  note(c,"Open both Rider apps as usual. You may leave this app in the background. Do not force-stop it. The Android system may pause service delivery.");
  c=card("Permissions");note(c,"Android grants broad special access. This app filters to Uber Driver and Deliveroo Rider, reads only during active sessions and never clicks.");
  button(c,"Enable notification access",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
  button(c,"Enable accessibility service",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
  c=card("Report");note(c,"Stores only redacted diagnostic signals and numeric offer fields. No names, full addresses, postcode values, screenshots, passwords, message text, or GPS coordinates are written. No internet permission.");
  button(c,"Export report (JSONL)",()->{Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);intent.setType("text/plain");intent.addCategory(Intent.CATEGORY_OPENABLE);intent.putExtra(Intent.EXTRA_TITLE,"riderpilot-capture-report.jsonl");startActivityForResult(intent,42);});
  button(c,"Delete report",()->new android.app.AlertDialog.Builder(this).setTitle("Delete diagnostic report?").setMessage("This stops the session and removes its local report.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{Logbook.clear(this);refresh();}).show());
  note(c,"Diagnostic only. Do not use the app while riding. It does not measure all missed offers; compare the report with your own observations after the shift.");
  handler.post(tick);
 }
 private void toast(String t){Toast.makeText(this,t,Toast.LENGTH_LONG).show();}
 private boolean enabled(String key,String component){String v=Settings.Secure.getString(getContentResolver(),key);if(v==null)return false;for(String s:v.split(":")){ComponentName cn=ComponentName.unflattenFromString(s);if(cn!=null&&cn.getPackageName().equals(getPackageName())&&cn.getClassName().equals(component))return true;}return false;}
 private void refresh(){boolean a=enabled("enabled_accessibility_services",ScreenCapture.class.getName()),n=enabled("enabled_notification_listeners",NotificationCapture.class.getName());long bytes=getFileStreamPath(Logbook.FILE).length();status.setText((Logbook.active(this)?"● RECORDING":"○ STOPPED")+"\nAccessibility: "+(a?"enabled":"not enabled")+"\nNotifications: "+(n?"enabled":"not enabled")+"\nLocal report: "+bytes+" bytes");status.setTextColor(Logbook.active(this)?GREEN:WHITE);}
 private final Runnable tick=new Runnable(){public void run(){refresh();handler.postDelayed(this,1500);}};
 @Override protected void onResume(){super.onResume();if(status!=null)refresh();}
 @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);super.onDestroy();}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==42&&result==RESULT_OK&&data!=null&&data.getData()!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new IOException();out.write(Logbook.read(this));toast("Report exported. Review before sharing.");}catch(Exception e){toast("Export failed.");}}}
}
