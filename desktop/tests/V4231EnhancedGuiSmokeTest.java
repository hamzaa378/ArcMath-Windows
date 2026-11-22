package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.lang.reflect.Field;
import javax.swing.SwingUtilities;

/** Real Swing key-input paths and LCD preview assertions, run under Xvfb. */
public final class V4231EnhancedGuiSmokeTest {
    static int assertions;
    static void check(boolean value,String name){assertions++;if(!value)throw new AssertionError(name);}
    static String overlay(SwingLauncher ui)throws Exception{
        Field f=SwingLauncher.class.getDeclaredField("overlayKind");f.setAccessible(true);return (String)f.get(ui);
    }
    static void key(SwingLauncher ui,String... tokens){for(String token:tokens){
        try{
            // The original Android CW ignores numeric menu shortcuts.
            // Drive the real desktop overlay using DOWN and EXE instead.
            if(token.matches("[1-9]")&&overlay(ui)!=null&&ui.model().cwLayout()){
                for(int i=1;i<Integer.parseInt(token);i++)ui.pressKey("DOWN");
                ui.pressKey("EXE");
            }else ui.pressKey(token);
        }catch(Exception e){throw new IllegalStateException(e);}
    }}
    public static void main(String[] args)throws Exception{
        final Throwable[] error={null};
        SwingUtilities.invokeAndWait(()->{
            try{
                DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
                SwingLauncher ui=new SwingLauncher(m);ui.frame().setVisible(true);
                key(ui,"HEADER");check("ENHANCED".equals(overlay(ui)),"Header opens original Enhanced tools");
                key(ui,"4","1","3");check(m.enhancedLcdFontChoice()==2,"LCD largest through physical keys");
                check(Math.abs(ui.physicalFace().typeScale()-1.16f)<.001,"Actual rendered text scale");
                key(ui,"HEADER","4","3","4");check(m.enhancedTableLimit()==500,"Enhanced cap via physical keys");
                key(ui,"HEADER","4","4","1");check(m.enhancedShiftLegendChoice()==0,"SHIFT legend via keys");
                m.tableF="sin(x)";key(ui,"HEADER","5","4");
                check(!ui.physicalFace().hasGraphOrCirclePreview(),"Android graph opens editable LCD form first");
                key(ui,"EXE","EXE","EXE");
                check(ui.physicalFace().hasGraphOrCirclePreview(),"Graph plots with shared AST after editing form");
                key(ui,"BACK");check(!ui.physicalFace().hasGraphOrCirclePreview(),"BACK closes graph");
                m.setInput("30");m.evaluate();
                key(ui,"HEADER","8","2");check(ui.physicalFace().hasGraphOrCirclePreview(),"Unit circle is in LCD");
                key(ui,"BACK");check(!ui.physicalFace().hasGraphOrCirclePreview(),"BACK closes unit circle");
                key(ui,"HEADER","2");check("ENHANCED_HISTORY".equals(overlay(ui)),"History uses same LCD");
                key(ui,"1");check("ENHANCED_HISTORY_ENTRY".equals(overlay(ui)),"Android history-entry menu");
                key(ui,"1");check(m.input().equals("30"),"Restores stored expression via physical key");
                ui.selectProfile(CalculatorProfile.CW);
                check(Math.abs(ui.physicalFace().typeScale()-1.0f)<.001,"CW original display scale isolation");
                ui.selectProfile(CalculatorProfile.ES);
                check(m.history().isEmpty(),"Profile switch clears Enhanced history");
                ui.frame().dispose();
            }catch(Throwable t){error[0]=t;}
        });
        if(error[0]!=null)throw new AssertionError("GUI test",error[0]);
        System.out.println("PASS: "+assertions+" Enhanced physical-key, LCD and preview GUI assertions");
    }
}
