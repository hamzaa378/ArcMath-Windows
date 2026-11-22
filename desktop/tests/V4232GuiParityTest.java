package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import javax.swing.SwingUtilities;
import java.lang.reflect.Field;

/** Real GUI key sequences, including invalid graph input followed by recovery. */
public final class V4232GuiParityTest {
    private static int count;
    private static void check(boolean ok,String message){count++;if(!ok)throw new AssertionError(message);}
    private static void key(SwingLauncher ui,String... keys){for(String k:keys){
        try{
            Field overlay=SwingLauncher.class.getDeclaredField("overlayKind");overlay.setAccessible(true);
            if(k.matches("[1-9]")&&overlay.get(ui)!=null&&ui.model().cwLayout()){
                for(int i=1;i<Integer.parseInt(k);i++)ui.pressKey("DOWN");ui.pressKey("EXE");
            }else ui.pressKey(k);
        }catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
    }}
    public static void main(String[] args) throws Exception {
        final Throwable[] failure={null};
        SwingUtilities.invokeAndWait(()->{
            try{
                DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
                m.tableF="x^2";
                SwingLauncher ui=new SwingLauncher(m);ui.frame().setVisible(true);
                key(ui,"HEADER","5","4");
                check(!ui.physicalFace().hasGraphOrCirclePreview(),"Graph tool starts with in-LCD parameter form");
                Field f=SwingLauncher.class.getDeclaredField("graphWorkflow");f.setAccessible(true);
                EnhancedGraphWorkflow graph=(EnhancedGraphWorkflow)f.get(ui);
                check(graph!=null&&graph.selected()==0,"Graph controller opens on expression field");
                key(ui,"EXE","AC","1","EXE","AC","3","EXE");
                check(ui.physicalFace().hasGraphOrCirclePreview(),"Physical EXE actions plot chosen range");
                check(f.get(ui)==null,"Graph form closes after plot");
                key(ui,"BACK");check(!ui.physicalFace().hasGraphOrCirclePreview(),"BACK closes graph preview");
                key(ui,"HEADER","5","4","BACK");
                check(f.get(ui)==null,"BACK from graph expression cancels without second window");
                ui.selectProfile(CalculatorProfile.CW);
                check(f.get(ui)==null,"Switching profiles clears Enhanced graph state");
                ui.frame().dispose();
            }catch(Throwable t){failure[0]=t;}
        });
        if(failure[0]!=null)throw new AssertionError("v4.23.2 GUI parity",failure[0]);
        System.out.println("PASS: "+count+" v4.23.2 physical LCD graph GUI assertions");
    }
}
