package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.BigDecimal;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class PhysicalDistributionPrecisionAudit {
 static SwingLauncher normal(int kind){var a=cw("Distribution");row(a,kind);return a;}
 static SwingLauncher bin(int kind,boolean list){var a=cw("Distribution");row(a,kind);row(a,list?0:1);return a;}
 static void enter(SwingLauncher a,String... v){sequence(a,"EXE",v);cap(a,"EXE");}
 static void nearRel(SwingLauncher a,double expected,double tolerance){double got=a.model().answer().re;demand(Math.abs(got-expected)<=Math.abs(expected)*tolerance,"expected "+expected+" got "+got);}
 static void run(Path shots){
  test("CW Normal PD uses centered decimal inputs rather than collapsed binary64",()->{
   var a=normal(2);enter(a,"100000000000000000001","100000000000000000000","1");
   nearRel(a,.24197072451914337,1e-12);paintNamed(a,shots,"CW-normal-PD-high-offset");
  });
  test("CW Normal CD high offset and very narrow interval retain nonzero area",()->{
   var a=normal(3);enter(a,"100000000000000000000","100000000000000000001","100000000000000000000","1");
   nearRel(a,.3413447460685429,1e-12);
   a=normal(3);enter(a,"1","1.000000000000000000001","0","1");
   nearRel(a,2.4197072451914337e-22,1e-12);
  });
  test("CW inverse normal uses exact upper-tail complement and offset",()->{
   var a=normal(4);enter(a,"0.9999999999999999999999","0","1");
   nearRel(a,9.741789943090927,1e-8);
   a=normal(4);enter(a,"0.5000000000000000000001","100000000000000000000","100000000000000000000");
   BigDecimal exact=a.model().answer().decimalValue();
   demand(exact!=null&&exact.compareTo(new BigDecimal("100000000000000000000"))>0,"inverse result lost tiny but representable offset");
  });
  test("CW discrete probability near p=1 remains nonzero in PD and CD",()->{
   for(int kind:new int[]{0,1}){var a=bin(kind,false);enter(a,"4","5","0.9999999999999999999999");nearRel(a,5e-22,1e-10);}
  });
  test("CW near-integer and out-of-domain parameter inputs cannot be silently rounded valid",()->{
   var a=bin(0,false);enter(a,"2","5.000000000000000000001","0.5");
   demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.FORM_ERROR,"noninteger N accepted");
   a=bin(0,false);enter(a,"2","5","1.000000000000000000001");
   demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.FORM_ERROR,"p > 1 accepted");
  });
  test("CW list cell retains fractional decimal input and its invalid probability row",()->{
   var a=bin(0,true);sequence(a,"EXE","2.000000000000000000001","2");cap(a,"EXE");
   enter(a,"5","0.5");
   var d=hw(a).androidFlow().distributionList();
   equalsText("2.000000000000000000001",d.inputAt(0));equalsText("ERROR",d.probabilityAt(0));
   demand(Double.parseDouble(d.probabilityAt(1))>0,"valid row lost");
  });
  test("CW Math Box attempts reject a noninteger at decimal precision",()->{
   var a=cw("Math Box");row(a,0);row(a,1);sequence(a,"EXE","1.000000000000000000001");
   demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.FORM_ERROR,"noninteger attempt count accepted");
   equalsText("Range ERROR",hw(a).view().lines[0]);
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));System.out.println("DISTRIBUTION PRECISION "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
