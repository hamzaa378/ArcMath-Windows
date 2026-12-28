package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import java.lang.reflect.Method;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** Real UI edit windows must keep the insertion/limit cursor visible despite
 * long source and expanded physical commands. */
public final class PhysicalDraftViewportAudit {
 static void run(Path shots){
  test("ES Base-N limit cursor at far right is included in viewport",()->{
   String text="1+".repeat(49)+"1■";
   // Historical renderer counted only a thin caret. Verify actual pixel helper
   // or, before the fix, its pre-existing char-window behavior.
   Method m;
   try{m=PhysicalFacePanel.class.getDeclaredMethod("baseDraft",String.class,int.class);m.setAccessible(true);
    String visible=(String)m.invoke(null,text,20);demand(visible.endsWith("■")&&visible.startsWith("◀"),"hidden limit cursor "+visible);
   }catch(NoSuchMethodException newer){
    var w=LcdDraftViewport.fit(text.substring(0,text.length()-1),text.length()-1,"■",240,s->s,s->s.length()*12);
    demand(w.text().endsWith("■")&&w.text().startsWith("◀"),"hidden limit cursor "+w.text());
   }
  });
  test("Measured viewport fits multi-glyph atomic unit conversion tokens",()->{
   String token=CwScientificToken.conversion(0,0),text=token.repeat(50);
   int between=25;var w=LcdDraftViewport.fit(text,between,"│",240,EsScientificToken::display,s->s.length()*12);
   demand(w.text().contains("│")&&w.text().startsWith("◀")&&w.text().endsWith("▶")&&w.text().length()*12<=240,"view "+w.text());
   demand(w.start()<=between&&w.end()>=between&&w.end()-w.start()<10,"encoded width confused with display width");
  });
  test("Actual ES Base-N and CW LineIO long command draft screenshots",()->{
   var a=ModeInputOutputAudit.es(3);for(int i=0;i<49;i++)cap(a,"1","+");cap(a,"1");paintNamed(a,shots,"ES-base-long-limit-end");
   var b=fresh(CalculatorProfile.CW);b.model().selectInputOutput(2);String token=CwScientificToken.conversion(0,0);
   b.model().setInput("1"+token.repeat(40));paintNamed(b,shots,"CW-linear-long-conversion-end");
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length>0?Files.createDirectories(Path.of(args[0])):null;SwingUtilities.invokeAndWait(()->run(shots));System.out.println("DRAFT VIEWPORT "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
