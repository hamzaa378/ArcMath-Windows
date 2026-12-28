package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
public class EsMultiStatementAudit {
 static void run(){
  test("ES manual 3+3 : 3×3 shows 6 then 9 and intermediate Disp",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"3","+","3","ALPHA","a b/c","3","×","3","=");
   equalsText("6",a.model().fullResult());demand(a.model().esStatementPending(),"Disp missing");
   cap(a,"=");equalsText("9",a.model().fullResult());demand(!a.model().esStatementPending(),"Disp remains");
  });
  test("ES statement Ans updates only as each equals is pressed",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"2","ALPHA","a b/c","Ans","+","3","ALPHA","a b/c","Ans","×","2","=");
   equalsText("2",a.model().fullResult());demand(a.model().answer().re==2,"Ans not first");cap(a,"=");equalsText("5",a.model().fullResult());
   cap(a,"=");equalsText("10",a.model().fullResult());demand(a.model().answer().re==10,"Ans not last");
  });
  test("ES future error does not prevent first result; Ans preserved on second error",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"7","ALPHA","a b/c","2","÷","0","=");equalsText("7",a.model().fullResult());
   cap(a,"=");equalsText("Math ERROR",a.model().fullResult());demand(a.model().answer().re==7&&!a.model().esStatementPending(),"Ans or Disp corrupted");
   cap(a,"RIGHT");demand(a.model().cursor()>=3,"second statement error points to first");
  });
  test("ES AC aborts a chain, normal new operation retains Ans",()->{
   var a=fresh(CalculatorProfile.ES);cap(a,"7","ALPHA","a b/c","9","=");equalsText("7",a.model().fullResult());
   cap(a,"AC","Ans","+","2","=");equalsText("9",a.model().fullResult());demand(!a.model().esStatementPending(),"stale Disp");
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(EsMultiStatementAudit::run);System.out.println("ES STATEMENTS "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
