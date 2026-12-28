package com.novacalc.desktop;
import java.nio.file.Files;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.keys;
public class ShiftedQuadraticKeyProbe {
 static String[] ans(SwingLauncher a,String x,int k){
  cap(a,"AC");
  for(char digit:x.toCharArray())cap(a,String.valueOf(digit));
  cap(a,"CATALOG");row(a,0);row(a,3);row(a,k);cap(a,"EXE");
  return hw(a).view().lines;
 }
 public static void main(String... args)throws Exception{
  System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-shifted-stat").toString());
  SwingUtilities.invokeAndWait(()->{
   var a=cw("Statistics");row(a,1);sequence(a,"EXE","100000000","100000001","100000002","100000003","100000004");
   keys(a,"UP","UP","UP","UP","UP","RIGHT");sequence(a,"EXE","3","6","11","18","27");cap(a,"OK");row(a,2);row(a,1);
   String[] expected={"3","6","11","18","27"};
   for(int j=0;j<expected.length;j++){
      String[] result=ans(a,Integer.toString(100000000+j),5);
      System.out.println("CW ŷ: "+Arrays.toString(result));
      ok(result.length>1&&result[1].equals("= "+expected[j]),"physical CW estimated y "+j);
   }
   String[] x1=ans(a,"11",3),x2=ans(a,"11",4);
   System.out.println("CW x̂₁: "+Arrays.toString(x1));
   System.out.println("CW x̂₂: "+Arrays.toString(x2));
   // Original statistical formula defines x-hat1 as the plus-root branch.
   ok(x1.length>1&&x1[1].equals("= 100000002"),"physical CW estimated x 1");
   ok(x2.length>1&&x2[1].equals("= 99999996"),"physical CW estimated x 2");
  });System.exit(0);
 }
}
