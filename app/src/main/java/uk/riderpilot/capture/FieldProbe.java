package uk.riderpilot.capture;
import java.util.*;
import java.util.regex.*;
/** Strict allowlist: no raw screen or notification text leaves the classifier. */
final class FieldProbe {
 static final Pattern FEE=Pattern.compile("£\\s*(\\d{1,3}\\.\\d{2})(?!\\d)");
 static final Pattern MI=Pattern.compile("(?i)\\b(\\d{1,3}(?:\\.\\d+)?)\\s*mi(?:les?)?\\b");
 static final Pattern MIN=Pattern.compile("(?i)\\b(\\d{1,3})\\s*min(?:ute)?s?\\b");
 static final Pattern POST=Pattern.compile("(?i)\\b(?:GIR\\s*0AA|[A-Z]{1,2}[0-9][0-9A-Z]?\\s*[0-9][A-Z]{2})\\b");
 static final Pattern COUNTDOWN=Pattern.compile("(?i)\\b\\d{1,2}\\s*(?:sec(?:ond)?s?)\\b|\\b0[01]:[0-5][0-9]\\b");
 static final Pattern COORD=Pattern.compile("(?i)\\b(?:lat(?:itude)?|lon(?:gitude)?|lng)\\s*[:=]\\s*[+-]?\\d+(?:\\.\\d+)?");
 static final String[] LABELS={"accept","confirm","decline","reject","new order","delivery request","delivery","pickup","pick up","collect","drop-off","drop off","customer","restaurant","total","must verify id","return eligible","double","triple","stacked","order offer","expires","time remaining","seconds"};
 static String platform(String pkg){if("com.ubercab.driver".equals(pkg))return "Uber Eats";if("com.deliveroo.driver".equals(pkg)||"com.deliveroo.rider".equals(pkg))return "Deliveroo";return null;}
 static Map<String,Object> inspect(List<String> values){
  String text=String.join("\n",values);String lower=text.toLowerCase(Locale.ROOT);Map<String,Object> out=new LinkedHashMap<>();
  List<String> labels=new ArrayList<>();for(String word:LABELS)if(Pattern.compile("(?i)(?<![a-z])"+Pattern.quote(word)+"(?![a-z])").matcher(lower).find())labels.add(word);
  // Numeric fare/distance/time are allowed; all text, names and locations remain private.
  out.put("fee_values",matches(FEE,text));out.put("mile_values",matches(MI,text));out.put("minute_values",matches(MIN,text));
  out.put("postcode_present",POST.matcher(text).find());out.put("coordinate_label_present",COORD.matcher(text).find());out.put("countdown_like_text",COUNTDOWN.matcher(text).find());out.put("labels",labels);
  out.put("text_field_count",values.size());out.put("offer_like",(labels.contains("accept")||labels.contains("confirm")||labels.contains("new order")||labels.contains("delivery request")||labels.contains("order offer"))&&!matches(FEE,text).isEmpty());
  return out;
 }
 private static List<String> matches(Pattern p,String s){Set<String> result=new LinkedHashSet<>();Matcher m=p.matcher(s);while(m.find()&&result.size()<8)result.add(m.group(1));return new ArrayList<>(result);}
}
