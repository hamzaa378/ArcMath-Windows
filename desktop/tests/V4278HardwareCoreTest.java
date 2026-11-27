package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.*;
import java.awt.*;
import java.nio.file.Files;
/** Independent literal oracles: do not compare against another controller. */
public final class V4278HardwareCoreTest {
 static int count;
 static void ok(boolean c,String m){count++;if(!c)throw new AssertionError(m);}
 static void keys(AndroidModeFlow f,String... k){for(String s:k)f.press(s);}
 static void keys(DesktopModel m,String... k){for(String s:k)m.press(s);}
 static AndroidModeFlow mode(DesktopModel m,String name){m.selectMode(name);return new AndroidModeFlow(m);}
 static void line(AndroidModeFlow f,String text){ok(f.view().lines.length==1&&f.view().lines[0].startsWith(text),"single prompt "+text+" actual "+java.util.Arrays.toString(f.view().lines));}
 static void val(AndroidModeFlow f,String expected){ok(f.view().lines[1].equals(expected),"base result "+expected+" actual "+f.view().lines[1]);}
 static AbstractButton find(Container p,String name){for(Component c:p.getComponents()){if(c instanceof AbstractButton&&name.equals(c.getName()))return (AbstractButton)c;if(c instanceof Container){AbstractButton b=find((Container)c,name);if(b!=null)return b;}}return null;}
 public static void main(String[] args)throws Exception{
  DesktopModel m=new DesktopModel();
  for(CalculatorProfile profile:new CalculatorProfile[]{CalculatorProfile.ES,CalculatorProfile.CW}){
   boolean cw=profile==CalculatorProfile.CW;String exe=cw?"EXE":"=";
   m.switchCalculatorProfile(profile);m.selectMode(cw?"Calculate":"COMP");
   keys(m,"AC","2","+","3","×","4",exe);ok(m.answer().re==14,"scientific precedence");
   keys(m,"(-)","5",exe);ok(m.answer().re==-5,"negative literal starts fresh");
   keys(m,"+","2",exe);ok(m.answer().re==-3,"operator continues Ans");
   keys(m,"AC","9","÷","0",exe);ok(m.fullResult().equals("Math ERROR"),"documented error label: "+m.fullResult());
   ok(m.answer().re==-3,"error does not replace Ans");keys(m,"RIGHT");ok(!m.showingResult()&&m.input().contains("0"),"error retains editable input");keys(m,"DEL","3",exe);ok(m.answer().re==3,"error recovery");
   AndroidModeFlow b=mode(m,cw?"Base-N":"BASE-N");keys(b,"1","5","×","3","7",exe);val(b,"555");keys(b,cw?"FORMAT":"xʸ");val(b,"0000022B");keys(b,exe);val(b,"0000022B");keys(b,cw?"FORMAT":"log");val(b,cw?"00000000000000000000001000101011":"0000001000101011");
   keys(b,"AC","1","1","+","1",exe);val(b,cw?"00000000000000000000000000000100":"0000000000000100");
   AndroidModeFlow e=mode(m,cw?"Equation":"EQN");if(cw)keys(e,"MENU_PICK:1","MENU_PICK:0");else keys(e,"3");
   keys(e,"1",exe,"0",exe,"(-)","4",exe);ok(e.stage()==AndroidModeFlow.Stage.GRID,"final coefficient committed, not solved");keys(e,exe);ok(e.stage()==AndroidModeFlow.Stage.RESULT,"explicit solve");
   String roots=String.join(" ",e.resultPages());ok(roots.contains("2")&&roots.contains("-2"),"quadratic roots +2 and -2: "+roots);
   keys(e,"AC");ok(e.stage()==AndroidModeFlow.Stage.GRID,"AC from answer to editor");keys(e,"AC");ok(e.grid().text(0,0).equals("0")&&e.grid().text(0,2).equals("0"),"AC clears all coefficients");
  }
  m.switchCalculatorProfile(CalculatorProfile.ES);AndroidModeFlow es=mode(m,"TABLE");line(es,"f(x)");keys(es,"AC");m.press("ALPHA");keys(es,")","x²","=");line(es,"Start?");keys(es,"(-)","1","=");line(es,"End?");keys(es,"1","=");line(es,"Step?");keys(es,".","5","=");ok(es.stage()==AndroidModeFlow.Stage.TABLE,"ES generates table");NumberTable t=es.numberTable();ok(t.rows()==5&&t.value(0,1).equals("1")&&t.value(2,1).equals("0")&&t.value(4,1).equals("1"),"ES x² table -1..1");keys(es,"9","=");ok(t.value(0,0).equals("-1"),"ES table read only");keys(es,"AC");line(es,"f(x)");
  keys(es,"=","1","=","3","1","=","1","=");ok(es.stage()==AndroidModeFlow.Stage.FORM&&es.notice().contains("ERROR"),"ES >30 rows rejected");
  m.switchCalculatorProfile(CalculatorProfile.CW);m.clearActiveFunctionDefinitions();AndroidModeFlow cw=mode(m,"Table");keys(cw,"2","EXE");ok(cw.numberTable().value(0,1).isEmpty()&&cw.numberTable().value(0,2).isEmpty(),"undefined functions blank");keys(cw,"TOOLS","MENU_PICK:1","MENU_PICK:0","x","^","2","EXE");
  ok(cw.stage()==AndroidModeFlow.Stage.TABLE&&cw.numberTable().value(0,1).equals("4"),"definition returns to table and calculates f(2)=4");
  SwingUtilities.invokeAndWait(()->{try{CommercialDesktopSession session=new CommercialDesktopSession(Files.createTempDirectory("arc-hw-core"));for(CommercialCalculator.Model model:CommercialCalculator.Model.values()){
   CommercialDesktopPanel panel=new CommercialDesktopPanel(model,session,()->{});for(String k:new String[]{"AC","2","+","3","="})panel.press(k);ok(panel.calculator().value().intValueExact()==5,"commercial arithmetic "+model);
   AbstractButton b=find(panel,"DJ_ROUND_5/4");ok((b!=null)==(model==CommercialCalculator.Model.DJ_120D),"DJ-only switch");if(b!=null){b.doClick();find(panel,"DJ_DECIMAL_2").doClick();ok(panel.calculator().rounding()==CommercialCalculator.Round.NEAREST&&panel.calculator().decimalPlaces()==2,"direct physical selector controls");for(String k:new String[]{"AC","1","÷","3","="})panel.press(k);ok(panel.calculator().value().toPlainString().equals("0.33"),"2-decimal rounding: "+panel.calculator().value());}panel.shutdown();
  }}catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS: "+count+" independent hardware core assertions");System.exit(0);
 }
}
