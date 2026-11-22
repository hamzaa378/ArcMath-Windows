import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.view.View;
import android.view.MotionEvent;
import android.widget.Button;
import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.KeyFeedback;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.ui.CommercialCalculatorScreen;
import com.novacalc.app.math.CommercialCalculator;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Method;

/** Deterministic JVM-stub smoke/regression tests for optional feedback. */
public final class V42125UniversalFeedbackTest {
    static int n=0;
    static void check(boolean condition,String message){n++;if(!condition)throw new AssertionError(message);}
    static void testBasic(){
        Context context=new Context();
        View button=new View(context);
        AudioManager.calls=0;
        AudioManager.setRingerForTest(AudioManager.RINGER_MODE_NORMAL);
        KeyFeedback.emit(button,true,false);
        check(button.testHapticCount()==1,"vibration default on");
        check(AudioManager.calls==0,"sound default off");
        KeyFeedback.emit(button,false,true);
        check(button.testHapticCount()==1,"vibration toggle off");
        check(AudioManager.calls==1,"opted-in audio click");
        AudioManager.setRingerForTest(AudioManager.RINGER_MODE_SILENT);
        KeyFeedback.emit(button,true,true);
        check(button.testHapticCount()==2,"silent mode preserves opted-in vibration");
        check(AudioManager.calls==1,"ringer silent suppresses app sound");
        AudioManager.setRingerForTest(AudioManager.RINGER_MODE_VIBRATE);
        KeyFeedback.emit(button,false,true);
        check(AudioManager.calls==1,"vibrate mode suppresses sound");
        AudioManager.setRingerForTest(AudioManager.RINGER_MODE_NORMAL);
        KeyFeedback.emit(null,true,true);
        check(AudioManager.calls==1,"null view safe");
    }
    static void testNativeButtons() throws Exception {
        MainActivity activity=new MainActivity();
        Method onCreate=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
        onCreate.setAccessible(true);onCreate.invoke(activity,new Object[]{null});
        check(activity.getPreferences(0).getBoolean("haptic",true),"default vibration enabled");
        check(!activity.getPreferences(0).getBoolean("keySound",false),"default sound disabled");
        Method factory=MainActivity.class.getDeclaredMethod("feedbackButton");factory.setAccessible(true);
        Button b=(Button)factory.invoke(activity);
        check(!b.isSoundEffectsEnabled(),"system default click muted for controlled buttons");
        AudioManager.calls=0;
        b.performClick();
        check(b.testHapticCount()==1,"advanced button click vibrates");
        check(AudioManager.calls==0,"advanced button click silent default");
        check(b.testHapticCount()==1,"single click produces one haptic event");
        activity.getPreferences(0).edit().putBoolean("haptic",false).putBoolean("keySound",true).apply();
        b.performClick();
        check(b.testHapticCount()==1,"app vibration preference respected");
        check(AudioManager.calls==1,"app sound preference respected");
    }
    static void testAllFiveModeButtons() throws Exception {
        Activity a=new Activity();
        for(boolean cw:new boolean[]{false,true}){
            CalculatorSkin skin=new CalculatorSkin(a,key->{});
            skin.setProfile(cw);
            skin.feedbackSettings(true,false);
            Method send=CalculatorSkin.class.getDeclaredMethod("send",String.class);
            send.setAccessible(true);
            AudioManager.calls=0;
            send.invoke(skin,"7");
            check(skin.testHapticCount()==1,(cw?"CW":"ES")+" key vibrates once");
            check(AudioManager.calls==0,(cw?"CW":"ES")+" key silent default");
            skin.feedbackSettings(false,true);
            send.invoke(skin,"8");
            check(skin.testHapticCount()==1,(cw?"CW":"ES")+" haptic setting respected");
            check(AudioManager.calls==1,(cw?"CW":"ES")+" opt-in click plays");
        }
        for(CommercialCalculator.Model model:new CommercialCalculator.Model[]{
                 CommercialCalculator.Model.DJ_120D,CommercialCalculator.Model.MJ_12D}){
            CommercialCalculatorScreen screen=new CommercialCalculatorScreen(a,model,()->{});
            Method factory=CommercialCalculatorScreen.class.getDeclaredMethod("keyButton",String.class);
            factory.setAccessible(true);
            Button key=(Button)factory.invoke(screen,"7");
            a.getPreferences(0).edit().putBoolean("haptic",true).putBoolean("keySound",false).apply();
            AudioManager.calls=0;
            key.performClick();
            check(key.testHapticCount()==1,model+" key vibrates once");
            check(AudioManager.calls==0,model+" defaults to silent");
            a.getPreferences(0).edit().putBoolean("haptic",false).putBoolean("keySound",true).apply();
            key.performClick();
            check(key.testHapticCount()==1,model+" vibration disabled");
            check(AudioManager.calls==1,model+" opt-in sound plays");
            screen.shutdown();
        }
    }
    static void testSourceContracts() throws Exception {
        String base="app/src/main/java/com/novacalc/app/";
        String main=Files.readString(Path.of(base+"MainActivity.java"));
        String commercial=Files.readString(Path.of(base+"ui/CommercialCalculatorScreen.java"));
        String skin=Files.readString(Path.of(base+"ui/CalculatorSkin.java"));
        check(main.contains("getBoolean(\"haptic\",true)"),"vibration on by default");
        check(main.contains("getBoolean(\"keySound\",false)"),"sound off by default");
        check(Files.readString(Path.of(base+"ui/FeedbackButton.java")).contains("setSoundEffectsEnabled(false)"),"native buttons prevent duplicate sound");
        check(commercial.contains("new FeedbackButton(activity)"),"both commercial models share feedback");
        check(commercial.contains("App touch vibration:")&&commercial.contains("App key sound:"),"commercial feedback controls present");
        check(skin.contains("KeyFeedback.emit(this,vibration,sound)"),"scientific and Advanced canvas share feedback");
        check(main.contains("skin.feedbackSettings(haptic,sound)"),"skin refreshes settings after commercial mode");
        for(String forbidden:new String[]{"Vibrator.vibrate", "VibrationEffect.createWaveform", "MediaPlayer.create"})
            check(!main.contains(forbidden)&&!commercial.contains(forbidden),"no unauthorized long buzz or audio asset");
    }
    public static void main(String[] args)throws Exception {
        testBasic();testNativeButtons();testAllFiveModeButtons();testSourceContracts();
        System.out.println("PASS: "+n+" v4.21.25 universal key feedback, silent-mode and profile-isolation assertions");
    }
}
