import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import java.lang.reflect.*;
import java.math.*;
import java.util.*;
/** Four physical Casio targets: deterministic source-level inventory and production key-route audit. */
public final class V4213FourModeAcceptanceAudit {
  static int checks=0;
  static void ok(boolean c,String s){checks++;if(!c)throw new AssertionError(s);}
  static Object get(Object o,String name)throws Exception{
    Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
  }
  static Object invoke(Object o,String name,Class<?>[] types,Object...args)throws Exception{
    Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
    try{return m.invoke(o,args);}catch(InvocationTargetException ex){throw new AssertionError(name,ex.getCause());}
  }
  static final class Session{
    final MainActivity app=new MainActivity();final CalculatorSkin skin;
    Session(String profile)throws Exception{invoke(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
      skin=(CalculatorSkin)get(app,"skin");key("PROFILE:"+profile);}
    void key(String key)throws Exception{invoke(app,"onKey",new Class[]{String.class},key);}
    String mode()throws Exception{return (String)get(app,"mode");}
  }
  public static void main(String[] args)throws Exception{
    ok(PhysicalMenus.ES_MODES.length==8,"original ES has exactly eight modes");
    ok(PhysicalMenus.ES_MODES[6].equals("TABLE"),"ES TABLE 7th physical mode");
    ok(PhysicalMenus.CW_SETTINGS.length==4,"CW settings menu has four root items");
    ok(PhysicalMenus.CW_CALC.length==8,"CW original calculator settings inventory");
    ok(PhysicalMenus.CW_RESET.length==3,"CW resets inventory");
    ok(PhysicalMenus.cwCanOpenWithRight("DISTRIBUTION",0),"Binomial PD child");
    ok(PhysicalMenus.cwCanOpenWithRight("DISTRIBUTION",6),"Poisson CD child");
    ok(!PhysicalMenus.cwCanOpenWithRight("DISTRIBUTION",2),"Normal PD direct entry");
    ok(!PhysicalMenus.cwUsesNumberShortcut()&&PhysicalMenus.esUsesNumberShortcut(),"mode menu shortcut isolation");
    ok(CalculatorProfile.values().length==5,"five top-level modes");
    ok(!CalculatorProfile.CW.extendedFeatures&&!CalculatorProfile.ES.extendedFeatures,"physical scientific profiles isolated");
    for(String name:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
      CalculatorProfile p=CalculatorProfile.fromId(name);
      ok(!p.extendedFeatures,"Physical mode "+name+" not Enhanced");
      ok(p.isCommercial()==(name.startsWith("DJ")||name.startsWith("MJ")),"physical mode identity "+name);
    }
    String[] expectedDJ={"DISP","GO TO","AUTO REVIEW","CORRECT","▲","▼"};
    CommercialKeypadLayout dj=CommercialKeypadLayout.forModel(CommercialCalculator.Model.DJ_120D);
    CommercialKeypadLayout mj=CommercialKeypadLayout.forModel(CommercialCalculator.Model.MJ_12D);
    ok(dj.tallPlusColumn()==4&&mj.tallPlusColumn()==3,"model-specific tall + columns");
    for(int col=0;col<6;col++)ok(expectedDJ[col].equals(dj.keyAt(0,col)),"DJ top row key "+col);
    ok("000".equals(dj.keyAt(5,2)),"DJ triple zero");
    for(int col=0;col<6;col++)ok(!"GO TO".equals(mj.keyAt(0,col)),"MJ no GO TO");
    for(int row=0;row<6;row++)for(int col=0;col<6;col++)ok(!"000".equals(mj.keyAt(row,col)),"MJ no triple zero");
    ok(mj.keyAt(0,0)==null&&mj.keyAt(0,1)==null,"MJ shorter review row");
    for(CommercialCalculator.Model model:CommercialCalculator.Model.values()){
      CommercialCalculator c=new CommercialCalculator(model);
      for(String token:new String[]{"6","÷","3","×","5","+","2",".","4","-","1","="})c.press(token);
      ok(!c.error(),model+" manual arithmetic produced no error");
      ok(c.value().subtract(new BigDecimal("11.4")).abs().doubleValue()<1e-10,model+" manual 11.4 example");
      ok(c.canReview(),model+" finalized result reviewable");
      ok(c.reviewableSteps().size()<=CommercialCalculator.MAX_REVIEW_STEPS,model+" 150-step bound");
      c.press("AC");ok(!c.canReview(),model+" AC clears review");
      if(model==CommercialCalculator.Model.MJ_12D){
        boolean rejects=false;try{c.setDecimals(2);}catch(IllegalArgumentException valid){rejects=true;}
        ok(rejects,"MJ has no DJ rounding switch");
      }else{
        c.setDecimals(2);ok(c.decimalPlaces()==2,"DJ decimal switch");
      }
    }
    Session cw=new Session("CW");
    String[] apps={"CALCULATE","STATISTICS","DISTRIBUTION","SPREADSHEET","TABLE",
      "EQUATION","INEQUALITY","COMPLEX","BASE-N","MATRIX","VECTOR","RATIO","MATH BOX"};
    for(int i=0;i<apps.length;i++){
      cw.key("HOME");cw.key("APP:"+i);
      ok(!cw.skin.isEnhancedGraphOpen(),"CW app "+i+" does not launch Enhanced");
      ok(!"".equals(cw.mode()),"CW app "+i+" has a mode");
    }
    cw.key("HOME");cw.key("APP:3");cw.key("TOOLS");
    ok(cw.skin.isMenuOpen(),"Spreadsheet TOOLS opens");
    cw.skin.setMenuSelection(7);cw.key("RIGHT");
    ok("Auto Calc".equals(get(cw.skin,"menuTitle")),"Spreadsheet Auto Calc child via RIGHT");
    cw.key("BACK");cw.skin.setMenuSelection(8);cw.key("RIGHT");
    ok("Show Cell".equals(get(cw.skin,"menuTitle")),"Spreadsheet Show Cell child via RIGHT");
    cw.key("HOME");cw.key("APP:2");cw.skin.setMenuSelection(0);cw.key("RIGHT");
    ok("Binomial PD".equals(get(cw.skin,"menuTitle")),"Distribution List/Variable child via RIGHT");
    Session es=new Session("ES");es.key("MODE");
    ok(es.skin.isMenuOpen()||!"".equals(es.mode()),"ES numbered MODE selection remains available");
    Session commercialDJ=new Session("DJ-120D");Session commercialMJ=new Session("MJ-12D");
    ok(!commercialDJ.skin.isEnhancedGraphOpen()&&!commercialMJ.skin.isEnhancedGraphOpen(),"commercial mode isolation");
    System.out.println("PASS: "+checks+" four-physical-mode source, keypad, engine and production submenu assertions");
  }
}
