package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
/** Manual-backed random value range and presentation; does not claim a particular firmware PRNG sequence. */
public final class PhysicalRandomDisplayAudit {
 static void calc(SwingLauncher a,String x){a.model().setInput(x);a.model().evaluate();demand(a.model().errorState()==null,x+" "+a.model().fullResult());}
 static void run(){
  for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
   test(p+" Ran# exact three-digit range and natural fraction presentation",()->{
    var a=fresh(p);for(int i=0;i<100;i++){
     calc(a,"rand");BigDecimal v=new BigDecimal(a.model().exactAnswer());
     demand(v.signum()>=0&&v.compareTo(new BigDecimal(".999"))<=0&&v.movePointRight(3).stripTrailingZeros().scale()<=0,"random range "+v);
     String label=a.model().fullResult();
     if(v.signum()!=0)demand(label.contains("/")&&label.equals(FractionMath.formatPhysical(a.model().answer(),false,"bad")),"random fraction "+v+" presented "+label);
    }
   });
   test(p+" LineIO Ran# decimal and 1000 times Ran# exact integer",()->{
    var a=fresh(p);a.model().setNaturalInputOutput(false,false);for(int i=0;i<100;i++){
      calc(a,"rand");demand(!a.model().fullResult().contains("/"),"LineIO fraction "+a.model().fullResult());
      calc(a,"1000rand");BigDecimal v=new BigDecimal(a.model().exactAnswer());
      demand(v.signum()>=0&&v.compareTo(BigDecimal.valueOf(999))<=0&&v.stripTrailingZeros().scale()<=0,"random integer "+v);
    }
   });
   test(p+" RanInt# documented near maximum integer endpoints",()->{
    var a=fresh(p);for(int i=0;i<100;i++){
     calc(a,"ranint(9999999998,9999999999)");BigDecimal v=new BigDecimal(a.model().exactAnswer());
     demand(v.compareTo(BigDecimal.valueOf(9999999998L))==0||v.compareTo(BigDecimal.valueOf(9999999999L))==0,"endpoint "+v);
    }
   });
  }
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(PhysicalRandomDisplayAudit::run);System.out.println("RANDOM DISPLAY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
