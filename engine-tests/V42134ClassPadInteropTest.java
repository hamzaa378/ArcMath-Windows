import com.novacalc.app.math.CasioClassWizLink;
import com.novacalc.app.math.ArcMathQr;
import com.novacalc.app.math.AdvancedQrTransfer;
import com.novacalc.app.math.Expression;

/** Manufacturer envelope INSPECTION only, not proprietary decoding. */
public final class V42134ClassPadInteropTest {
  static int n;
  static void ok(boolean b,String name){n++;if(!b)throw new AssertionError(name);}
  static void bad(String source){n++;try{CasioClassWizLink.inspect(source);throw new AssertionError("accepted bad URL: "+source);}catch(IllegalArgumentException expected){}}
  public static void main(String[]args){
    String known="http://wes.casio.com/math/index.php?q=I-234F+U-000000000000+M-X100000000+S-05099";
    var parsed=CasioClassWizLink.inspect(known);
    ok(parsed.hasCommonEnvelope(),"expected fields");
    ok(parsed.fields.size()==4,"field count");
    ok(parsed.fields.get("I").equals("234F"),"model field");
    ok(parsed.fields.get("M").equals("X100000000"),"M field");
    ok(parsed.route.equals("/math/index.php"),"route");
    ok(!parsed.secureTransport,"legacy HTTP marking");
    ok(!parsed.summary().contains("checksum verified"),"no invented validation");
    var tls=CasioClassWizLink.inspect(known.replace("http:","https:"));
    ok(tls.secureTransport,"HTTPS recognized");
    ok(tls.originalUrl.startsWith("https://wes.casio.com"),"url unchanged");
    ok(CasioClassWizLink.inspect(known.replace("/math/","/ncal/")).route.contains("ncal"),"ncal route");
    ok(CasioClassWizLink.inspect(known.replace("/math/","/calc/")).route.contains("calc"),"calc route");
    ok(CasioClassWizLink.inspect(known.replace("+U-", "%20U-")).fields.size()==4,"URL encoded separators");
    ok(CasioClassWizLink.inspect(known.replace("+U-", "%2BU-")).fields.size()==4,"encoded plus separator");
    ok(CasioClassWizLink.inspect(known.replace("+M-X100000000+S-05099","")).fields.size()==2,"partial envelope inspectable");
    ok(!CasioClassWizLink.inspect(known.replace("+M-X100000000+S-05099","")).hasCommonEnvelope(),"partial honesty");
    String[] reject={"https://wes.casio.com.evil.com/math/index.php?q=I-1234",
      "https://wes.casio.com@evil.com/math/index.php?q=I-1234",
      "javascript:alert(1)",
      "https://wes.casio.com:443/math/index.php?q=I-1234", // explicit ports not needed
      "https://wes.casio.com/math/index.php?notq=I-1234",
      "https://wes.casio.com/math/index.php?q=I-1234&url=https://evil.com",
      "https://wes.casio.com/math/index.php?q=I-1234+I-4567",
      "https://wes.casio.com/math/index.php?q=U-1234",
      "https://wes.casio.com/math/index.php?q=I-1234#fragment",
      "https://wes.casio.com/math/notindex.php?q=I-1234",
      "https://wes.casio.com/math/index.php?q=I-%0A1234",
      "https://wes.casio.com/math/index.php?q=I-12%3Cscript%3E",
      "https://wes.casio.com/math/index.php?q=I-1%20U-%3C",
      "http://wes.casio.com\\n.evil.com/math/index.php?q=I-1234",
      "https://foo.wes.casio.com/math/index.php?q=I-1234",
      "https://wes.casio.com/math/index.php?q=I-1234/../../",
      "https://wes.casio.com/math/index.php?q=I-12&x=1"};
    for(String s:reject)bad(s);
    bad("a".repeat(8193));
    // Do not alter existing ArcMath QR protocols while adding importer.
    String portable=AdvancedQrTransfer.encode("sin(x)+x^2",Expression.Angle.RAD);
    ok(AdvancedQrTransfer.decode(portable,Expression.Angle.RAD).function.equals("sin(x)+x^2"),"ArcMath graph round trip");
    ok(ArcMathQr.encode(known,11).size==61,"QR encoder unchanged");
    System.out.println("PASS: "+n+" ClassWiz envelope/transport/fail-closed/ArcMath QR assertions (not Casio service acceptance)");
  }
}
