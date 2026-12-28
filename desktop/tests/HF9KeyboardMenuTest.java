package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.event.KeyEvent;
import java.awt.Component;
import java.util.Arrays;

/** Literal manual-derived navigation and source caret checks. No UI injection. */
public final class HF9KeyboardMenuTest {
    static int count;
    static void ok(boolean v,String msg){count++;if(!v)throw new AssertionError(msg);}
    static void keys(HardwareModeSession s,String... keys){for(String k:keys)s.press(k);}
    static String token(int key,int modifiers,char ch){return SwingLauncher.keyboardToken(new KeyEvent(new Component(){},KeyEvent.KEY_PRESSED,0,modifiers,key,ch),true);}
    public static void main(String[] args){
        int[] codes={KeyEvent.VK_F6,KeyEvent.VK_F7,KeyEvent.VK_F8,KeyEvent.VK_F9,KeyEvent.VK_F10,KeyEvent.VK_F12,KeyEvent.VK_DELETE,KeyEvent.VK_ESCAPE,KeyEvent.VK_ENTER};
        String[] names={"BACK","TOOLS","CATALOG","FUNCTION","VARIABLE","FORMAT","DEL","AC","EXE"};
        for(int i=0;i<codes.length;i++)ok(names[i].equals(token(codes[i],0,KeyEvent.CHAR_UNDEFINED)),"keyboard "+names[i]);
        ok("BACK".equals(token(KeyEvent.VK_LEFT,KeyEvent.ALT_DOWN_MASK,KeyEvent.CHAR_UNDEFINED)),"Alt+Left is back");
        var display=FunctionDefinitionLayout.prepare("f(x)=","x^2",2);
        ok(display.source().equals("f(x)=x^(2)")&&display.caret()==8,"power renderer normalizes source and cursor");
        var plan=com.novacalc.app.math.NaturalMathLayout.layout(display.source(),display.caret(),26f);
        ok(plan.containsCaret()&&plan.glyphs.stream().anyMatch(g->g.text.contains("2")&&g.size<26f),"superscript rendered with cursor");
        ok(LcdTouchMap.firstVisible(7,10,5)==3&&LcdTouchMap.menuRow(124,7,10,true)==3,"visible menu viewport matches hit geometry");
        ok("CORRECT".equals(SwingLauncher.commercialKeyboardToken(new KeyEvent(new Component(){},KeyEvent.KEY_PRESSED,0,0,KeyEvent.VK_F7,KeyEvent.CHAR_UNDEFINED))),"commercial CORRECT binding");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);m.selectMode("Table");
        HardwareModeSession s=new HardwareModeSession(m,new DesktopModeService(m));
        keys(s,"2","EXE","TOOLS");ok(Arrays.equals(s.view().lines,new String[]{"Table Range","Define f(x)/g(x)","Table Type","Edit","Recalculate"}),"physical Tools order");
        keys(s,"DOWN","RIGHT");ok(s.view().title.equals("Define f(x)/g(x)"),"RIGHT enters child");
        keys(s,"BACK");ok(s.view().selected==1&&s.view().title.equals("TABLE • TOOLS"),"back restores selected parent");
        keys(s,"RIGHT","EXE","x","x²");ok(s.view().lines[0].endsWith("x^(2)▏"),"owned exponent definition source");
        keys(s,"LEFT");ok(s.view().lines[0].endsWith("x^(2▏)"),"LEFT enters owned exponent slot");
        keys(s,"RIGHT","EXE");ok(s.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"single EXE restores Table");
        ok("4".equals(m.storedNumberTable.value(0,1)),"definition recomputes row");
        s.touchTableCell(0,0); // EXE now advances, explicitly return to original x.
        keys(s,"VARIABLE");ok(s.view().lines.length==9&&s.view().lines[0].startsWith("A="),"VAR shows all nine registers");
        keys(s,"RIGHT","EXE");ok(s.view().title.equals("B=")&&Arrays.equals(s.view().lines,new String[]{"Store"}),"VAR B Store child");
        keys(s,"EXE");ok(m.variable("B").re==2&&s.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"VAR stores selected cell and returns");
        keys(s,"TOOLS","BACK");ok(s.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"fresh Tools has no stale parent");
        keys(s,"TOOLS","DOWN","RIGHT","EXE","AC","9","BACK");ok("x^(2)".equals(m.tableF),"cancel does not commit");
        ok(s.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"cancel returns to table");
        keys(s,"TOOLS","EXE","AC","0","EXE","AC","2","EXE","AC","1","EXE");
        ok(s.view().selected==3&&s.view().lines.length==4,"range Execute row");
        keys(s,"EXE");ok(m.storedNumberTable.rows()==3,"range generation");
        ok("4".equals(m.storedNumberTable.value(2,1)),"range end value");
        DeviceMenuController d=new DeviceMenuController(m,k->{});d.settings();d.press("RIGHT");d.press("BACK");ok(d.view().selected==0,"settings parent restored");d.press("BACK");ok(!d.isOpen(),"settings closed");
        m.switchCalculatorProfile(CalculatorProfile.ES);d.settings();d.press("7");ok(d.awaitingEsFormat(),"ES format prompt");d.press("BACK");ok(!d.isOpen(),"ES format BACK cancels");
        System.out.println("PASS: "+count+" HF9 keyboard and manual-derived menu assertions");
    }
}
