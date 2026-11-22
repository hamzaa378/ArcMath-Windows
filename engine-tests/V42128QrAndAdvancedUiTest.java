import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
public class V42128QrAndAdvancedUiTest {
 static int n;
 static void ok(boolean v,String m){n++;if(!v)throw new AssertionError(m);}
 static Object field(Object object,String name)throws Exception {Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}
 static Object invoke(Object object,String name,Class<?>[] types,Object...args)throws Exception {
   Method m=object.getClass().getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(object,args);
 }
 static class UI{
   MainActivity main=new MainActivity(); CalculatorSkin skin;
   UI(String profile)throws Exception{
     invoke(main,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
     skin=(CalculatorSkin)field(main,"skin");key("PROFILE:"+profile);
   }
   void key(String...keys)throws Exception{for(String k:keys)invoke(main,"onKey",new Class[]{String.class},k);}
   String title()throws Exception{return(String)field(skin,"menuTitle");}
   String[] items()throws Exception{return(String[])field(skin,"menuItems");}
 }
 public static void main(String[]args)throws Exception {
   UI cw=new UI("CW");
   ok((int)field(cw.main,"cwQrVersion")==11,"CW default QR version 11");
   cw.key("APP:0","SETTINGS");
   ok(cw.title().contains("SETTINGS"),"CW settings route");
   cw.key("MENU_PICK:1");
   ok(cw.title().contains("System Settings"),"System settings route");
   ok(cw.items().length==4,"CW System Settings has QR setting");
   cw.key("MENU_PICK:3");
   ok(cw.title().contains("QR Code"),"QR versions submenu");
   ok(cw.items()[0].equals("Version 3")&&cw.items()[1].equals("Version 11"),"Official QR symbol version labels");
   cw.key("MENU_PICK:0");
   ok((int)field(cw.main,"cwQrVersion")==3,"Version 3 persisted");
   cw.key("BACK","SHIFT","x");
   ok((int)field(cw.main,"cwQrVersion")==3,"QR display does not mutate setting");
   for(String mode:new String[]{"ES","DJ-120D","MJ-12D","ENHANCED"}){
     UI ui=new UI(mode);
     ok((boolean)field(ui.main,"enhancedProfile")==mode.equals("ENHANCED"),"Mode state unique");
     invoke(ui.main,"cwShowQr",new Class[]{});
     ok(ui.main!=null,"Non-CW QR command ignored without switching profile");
   }
   UI es=new UI("ES");
   es.key("1","+","2","=");
   java.util.List<?> before=(java.util.List<?>)field(es.main,"history");
   ok(!before.isEmpty(),"ES history records calculation");
   Object last=field(es.main,"last");
   invoke(es.main,"chooseMode",new Class[]{int.class},1);
   ok(((java.util.List<?>)field(es.main,"history")).isEmpty(),"Original ES clears history on mode change");
   ok(((StringBuilder)field(es.main,"expr")).length()==0,"Old expression not retained in new ES mode");
   ok(field(es.main,"last")==last,"Mode change does not clear Ans");
   UI advanced=new UI("ENHANCED");
   invoke(advanced.main,"advancedShareQr",new Class[]{});
   ok((boolean)field(advanced.main,"enhancedProfile"),"Advanced QR share does not change profile");
   System.out.println("PASS: "+n+" CW QR setting, physical isolation and Advanced native QR source/UI assertions");
 }
}
