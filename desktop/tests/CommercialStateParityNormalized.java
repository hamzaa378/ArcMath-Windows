package com.novacalc.desktop;
import com.novacalc.app.math.CommercialCalculator;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.SwingUtilities;

/** Compare panel routing and LCD with the Android engine, including real EDT timers. */
public final class CommercialStateParityNormalized {
    private static int checks;
    private static void ok(boolean v,String m){checks++;if(!v)throw new AssertionError(m);}
    private static void on(Runnable r)throws Exception{SwingUtilities.invokeAndWait(r);}
    private static java.util.Properties state(CommercialCalculator calculator){return state(calculator.saveState());}
    private static java.util.Properties state(String encoded){
        var properties=new java.util.Properties();
        try{properties.load(new java.io.ByteArrayInputStream(java.util.Base64.getDecoder().decode(encoded)));}
        catch(java.io.IOException ex){throw new AssertionError(ex);}
        return properties;
    }
    private static void same(CommercialDesktopPanel p,CommercialCalculator a,String context){
        ok(p.lcdText().equals(a.display()),context+" LCD expected "+a.display()+" got "+p.lcdText());
        ok(state(p.calculator()).equals(state(a)),context+" complete engine state");
    }
    private static void sequence(CommercialDesktopPanel p,CommercialCalculator a,String... keys){
        for(String k:keys){p.press(k);a.press(k);same(p,a,k);}
    }
    public static void main(String[] args)throws Exception{
        Path path=Files.createTempDirectory("arc-commercial-parity");
        String oldData=System.getProperty("arcmath.userDataDir");
        try{System.setProperty("arcmath.userDataDir",path.toString());
            ok(CommercialDesktopSession.defaultDirectory().equals(path.toAbsolutePath().normalize().resolve("commercial")),"portable commercial state isolated");
        }finally{if(oldData==null)System.clearProperty("arcmath.userDataDir");else System.setProperty("arcmath.userDataDir",oldData);}
        CommercialDesktopSession session=new CommercialDesktopSession(path);
        for(CommercialCalculator.Model model:CommercialCalculator.Model.values()){
            CommercialDesktopPanel[] ref=new CommercialDesktopPanel[1];
            CommercialCalculator a=new CommercialCalculator(model);
            on(()->{ref[0]=new CommercialDesktopPanel(model,session,()->{});
                CommercialDesktopPanel p=ref[0];
                sequence(p,a,"AC","1","2","3","+","4","=","M+","MRC","GT","AC","9","÷","0","=");
                ok(p.lcdText().equals("E")&&!p.statusText().isEmpty(),"Android error presentation");
                sequence(p,a,"AC","1","2","3");p.press("DEL");a.press("▶");same(p,a,"keyboard Backspace");
                String before=p.calculator().saveState();p.press("SHIFT");p.press("(");p.press("LEFT");
                if(model==CommercialCalculator.Model.MJ_12D){p.press("GO TO");p.press("000");}
                ok(state(before).equals(state(p.calculator())),"unsupported keys cannot mutate state");
                sequence(p,a,"AC","DISP HOLD","▼","DISP","▲","DISP","1","2","3","4","5","6","7",".","8","9","DISP");
                p.setDisplayPreset(false,CommercialCalculator.Grouping.INDIAN);a.setGrouping(CommercialCalculator.Grouping.INDIAN);same(p,a,"first display preset");
                p.setDisplayPreset(true,CommercialCalculator.Grouping.B);a.setAlternateGrouping(CommercialCalculator.Grouping.B);same(p,a,"second display preset");
                sequence(p,a,"AC","1","+","2","+","3","=","▲","▼");
                if(model==CommercialCalculator.Model.DJ_120D)sequence(p,a,"GO TO","1","GO TO");
                p.setTapeVisible(true);ok(p.tapeText().contains("001")&&p.tapeText().contains("REVIEW TAPE"),"tape shown");
                p.setTapeVisible(false);ok(p.tapeText().isEmpty(),"tape hidden");
                p.press("AUTO REVIEW");ok(p.autoReviewRunning(),"timed review started");
            });
            Thread.sleep(850);
            on(()->{CommercialDesktopPanel p=ref[0];ok(p.calculator().reviewIndex()>=1,"timed replay advances across steps");p.press("AUTO REVIEW");ok(!p.autoReviewRunning(),"second AUTO REVIEW cancels");
                p.calculator().reviewFromFirst();p.startHeldReview(1);});
            Thread.sleep(400);
            on(()->{CommercialDesktopPanel p=ref[0];p.stopHeldReview();ok(p.calculator().reviewIndex()>=2,"held arrow advances");p.press("AUTO REVIEW");p.shutdown();ok(!p.autoReviewRunning(),"shutdown cancels timer");
                p.press("AC");p.press("7");p.press("M+");});
            CommercialDesktopSession restored=new CommercialDesktopSession(path);
            ok(state(restored.forModel(model)).equals(state(session.forModel(model))),"model persisted");
        }
        ok(session.forModel(CommercialCalculator.Model.DJ_120D)!=session.forModel(CommercialCalculator.Model.MJ_12D),"independent engines");
        System.out.println("PASS: "+checks+" DJ/MJ screen, key routing, display, review timers and persistence checks");System.exit(0);
    }
}
