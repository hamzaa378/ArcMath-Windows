import com.novacalc.app.math.*;
import java.nio.charset.StandardCharsets;
import java.util.Random;
public class V42128QrAndManualMathTest {
  static int tests;
  static void ok(boolean condition,String message){tests++;if(!condition)throw new AssertionError(message);}
  static void invalid(Runnable job,String message){try{job.run();throw new AssertionError(message);}catch(IllegalArgumentException expected){tests++;}}
  static void symbol(ArcMathQr.Symbol qr,int expected){
    ok(qr.size==expected,"QR size");
    for(int x=0;x<7;x++)for(int y=0;y<7;y++){
      boolean dark=x==0||x==6||y==0||y==6||(x>=2&&x<=4&&y>=2&&y<=4);
      ok(qr.dark(x,y)==dark,"QR finder top-left");
      ok(qr.dark(qr.size-7+x,y)==dark,"QR finder top-right");
      ok(qr.dark(x,qr.size-7+y)==dark,"QR finder bottom-left");
    }
    ok(qr.dark(8,qr.size-8),"Fixed QR dark module");
    boolean[][] copy=qr.matrix();copy[0][0]=false;
    ok(qr.dark(0,0),"QR matrix defensive copy");
    invalid(()->qr.dark(-1,0),"Negative X rejected");
    invalid(()->qr.dark(0,qr.size),"Out-of-bounds Y rejected");
  }
  public static void main(String[] args){
    symbol(ArcMathQr.encode("https://support.casio.com",3),29);
    symbol(ArcMathQr.encode(ArcMathQr.OFFICIAL_CW_MANUAL,11),61);
    ok(ArcMathQr.encode("x^2+sin(x)",3).version==3,"Small expression Version 3");
    ok(ArcMathQr.encode("fx-991CW result: 1.234",11).version==11,"Result QR Version 11");
    invalid(()->ArcMathQr.encode("abc",7),"Only genuine configured versions");
    invalid(()->ArcMathQr.encode("",0),"Incorrect version rejected");
    invalid(()->ArcMathQr.encode("x".repeat(54),3),"v3 capacity bounded");
    invalid(()->ArcMathQr.encode("x".repeat(322),11),"v11 capacity bounded");
    ok(ArcMathQr.encode("x".repeat(53),3).size==29,"v3 maximum capacity");
    ok(ArcMathQr.encode("x".repeat(321),11).size==61,"v11 maximum capacity");
    String graphQr=AdvancedQrTransfer.encode("sin(x)+a*x^2",Expression.Angle.RAD);
    AdvancedQrTransfer.Graph recovered=AdvancedQrTransfer.decode(graphQr,Expression.Angle.RAD);
    ok(recovered.function.equals("sin(x)+a*x^2"),"Graph QR function round-trips");
    ok(recovered.angle==Expression.Angle.RAD,"Graph QR angle preserved");
    ok(ArcMathQr.encode(graphQr,11).size==61,"Transfer fits QR Version 11");
    invalid(()->AdvancedQrTransfer.decode(graphQr,Expression.Angle.DEG),"Mismatched angle refused");
    invalid(()->AdvancedQrTransfer.decode("QR-data-not-ArcMath",Expression.Angle.RAD),"Foreign QR not imported");
    invalid(()->AdvancedQrTransfer.decode(graphQr.replace("sin", "cos"),Expression.Angle.RAD),"Tampered QR checksum rejected");
    invalid(()->AdvancedQrTransfer.decode("ARCMATH-GRAPH-1|RAD|%ZZ",Expression.Angle.RAD),"Malformed percent encoding refused");
    invalid(()->AdvancedQrTransfer.encode("",Expression.Angle.RAD),"Empty graph not shared");
    ok(ArcMathQr.payload("CALCULATE","3+5","8").contains("3+5"),"QR has actual formula");
    ok(ArcMathQr.payload("CALCULATE","3+5","8").contains("ArcMath Studio"),"No implied Casio endorsement");
    invalid(()->ArcMathQr.payload("CALCULATE","x".repeat(130),"1"),"Payload cap is explicit");
    ok(PhysicalMenus.CW_SYSTEM.length==4,"Original CW System Settings includes QR");
    ok(PhysicalMenus.CW_SYSTEM[3].equals("QR Code"),"Original CW QR setting follows font");
    ok(PhysicalMenus.cwCanOpenWithRight("CW • System Settings",3),"RIGHT opens QR submenu");
    ok(PhysicalMenus.cwSettingChoiceReturnsToParent("CW • QR Code"),"QR radio returns to parent");
    ok(PhysicalMenus.ES_MODES.length==8,"Original ES mode count");
    CommercialCalculator dj=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
    CommercialCalculator mj=new CommercialCalculator(CommercialCalculator.Model.MJ_12D);
    ok(dj.model()!=mj.model(),"DJ and MJ engines independent");
    invalid(()->mj.setDecimals(2),"MJ rejects DJ-only rounding switch");
    for(CommercialCalculator c:new CommercialCalculator[]{dj,mj}){
      for(String key:new String[]{"2","0","+","1","0","-","5","×","2","÷","5","="})c.press(key);
      ok(c.canReview(),"Manual finalized review enables");
      ok(c.reviewableSteps().size()>0,"Manual stores review steps");
      c.press("AC");ok(!c.canReview(),"AC clears review");
    }
    System.out.println("PASS: "+tests+" new QR standard, manual route, bounded payload and original commercial assertions");
  }
}
