import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.*;

public final class V42126PhysicalInputOutputUiTest {
 static int n;
 static void test(boolean good,String msg){n++;if(!good)throw new AssertionError(msg);}
 static Object get(Object x,String f)throws Exception{Field p=x.getClass().getDeclaredField(f);p.setAccessible(true);return p.get(x);}
 static void put(Object x,String f,Object v)throws Exception{Field p=x.getClass().getDeclaredField(f);p.setAccessible(true);p.set(x,v);}
 static Object call(Object x,String method,Class<?>[] types,Object... args)throws Exception{
  Method m=x.getClass().getDeclaredMethod(method,types);m.setAccessible(true);return m.invoke(x,args);
 }
 static class UI{
  final MainActivity app=new MainActivity();final CalculatorSkin skin;
  UI(String profile)throws Exception{
   call(app,"onCreate",new Class<?>[]{android.os.Bundle.class},new Object[]{null});
   skin=(CalculatorSkin)get(app,"skin"); key("PROFILE:"+profile);
   if(profile.equals("CW"))key("APP:0");
  }
  void key(String... keys)throws Exception{for(String k:keys)call(app,"onKey",new Class<?>[]{String.class},k);}
  String output()throws Exception{return (String)get(app,"output");}
  String[] options()throws Exception{return (String[])get(skin,"menuItems");}
 }
 static void cwFormatRoundTrip()throws Exception{
  UI cw=new UI("CW");
  cw.key("3","÷","2","EXE");
  String original=cw.output();
  test((boolean)get(cw.app,"formatResultReady"),"CW result format eligible");
  cw.key("FORMAT");test(cw.skin.isMenuOpen(),"format opens");
  String[] items=cw.options();int idx=Arrays.asList(items).indexOf("Decimal");
  test(idx>=0,"Decimal conversion listed");
  cw.key("MENU_PICK:"+idx);
  test((boolean)get(cw.app,"cwFormatConverted"),"converted display status");
  test(((Complex)get(cw.app,"last")).re==1.5,"Ans unchanged by FORMAT");
  cw.key("BACK");test(Objects.equals(original,cw.output()),"BACK restores original exact output");
  test(!(boolean)get(cw.app,"cwFormatConverted"),"conversion cleared");
  cw.key("AC","1","0","EXE","FORMAT");
  test(cw.skin.isMenuOpen(),"new result format opens");
  test(Arrays.asList(cw.options()).contains("Prime Factor"),"prime available for CW Calculate");
  cw.key("AC");
  test(!(boolean)get(cw.app,"cwFormatConverted"),"menu cancellation doesn't restore unrelated result");
  // Same numeric answer in Complex app must not expose Calculate-only factorization.
  cw.key("HOME","APP:7","2","EXE","FORMAT");
  test(cw.skin.isMenuOpen(),"Complex FORMAT opens after a numeric answer");
  test(!Arrays.asList(cw.options()).contains("Prime Factor"),
       "Complex FORMAT excludes Calculate-only prime action");
 }
 static void physicalInvalidFormRecovery(String profile)throws Exception{
  UI ui=new UI(profile);
  Class<?> action=Class.forName("com.novacalc.app.MainActivity$FormAction");
  Object callback=Proxy.newProxyInstance(action.getClassLoader(),new Class<?>[]{action},(obj,method,args)->{
   if(method.getName().equals("calculate"))throw new IllegalArgumentException("invalid coefficient");return null;
  });
  call(ui.app,"form",new Class<?>[]{String.class,String[].class,String[].class,action},
       "EQUATION • physical field",new String[]{"a","b"},new String[]{"3","5"},callback);
  Object before=get(ui.app,"activeForm");
  test(before!=null,"sequential physical keypad form opened "+profile);
  call(ui.app,"endForm",new Class<?>[]{});
  test(ui.skin.isInfoOpen(),"invalid physical input shows error "+profile);
  test(get(ui.app,"activeForm")==before,"invalid form values preserved "+profile);
  ui.key("BACK");
  test(!ui.skin.isInfoOpen(),"BACK dismisses error "+profile);
  test(ui.skin.isEntryOpen(),"BACK restores editable coefficients "+profile);
  test(get(ui.app,"activeForm")==before,"form object unchanged "+profile);
 }
 static void commercialSmoke()throws Exception{
  for(CommercialCalculator.Model model:CommercialCalculator.Model.values()){
    CommercialCalculator c=new CommercialCalculator(model);
    c.press("8");c.press("8");c.press("÷");c.press("4");c.press("=");
    test(c.display().contains("22"),model+" exact integer quotient");
    c.press("▲");test(c.reviewIndex()>=0,model+" review select");
    c.press("AC");test(c.reviewIndex()<0,model+" reset returns from review");
  }
 }
 public static void main(String[] args)throws Exception{
   cwFormatRoundTrip();physicalInvalidFormRecovery("CW");physicalInvalidFormRecovery("ES");commercialSmoke();
   System.out.println("PASS: "+n+" v4.21.26 physical FORMAT cycle, input-error recovery, and four-profile UI checks");
 }
}
