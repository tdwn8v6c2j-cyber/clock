package uk.riderpilot.capture;
import java.util.*;
public class FieldProbeTest {
 public static void main(String[] args){
  Map<String,Object> m=FieldProbe.inspect(List.of("Delivery","£7.78","36 min (6.5 mi) total","Example Merchant","Sample Private Name","123 Test Road, London E1 1AA","Confirm","Must verify ID","Return eligible delivery"));
  String x=m.toString();if(!x.contains("7.78")||!x.contains("36")||!x.contains("6.5")||!x.contains("postcode_present=true")||!x.contains("offer_like=true")||x.contains("Example Merchant")||x.contains("Private Name")||x.contains("Test Road")||x.contains("E1 1AA"))throw new AssertionError(x);
  if(FieldProbe.platform("com.example.other")!=null)throw new AssertionError("allowlist");
  System.out.println("PASS: expected numeric fields, postcode presence, offer detection, privacy and package filter");
 }
}
