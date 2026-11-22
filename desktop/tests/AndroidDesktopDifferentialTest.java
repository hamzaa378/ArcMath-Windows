package com.novacalc.desktop;

import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorProfile;
import java.lang.reflect.*;
import java.util.*;

/**
 * Cross-runtime test: execute production Android MainActivity key dispatcher
 * against Android API stubs, compare its real menu labels and action sequence
 * with the Windows/Linux controller. This does not certify pixel-level parity.
 */
public final class AndroidDesktopDifferentialTest {
    private static int checks=0;
    private static void check(boolean assertion,String message){
        checks++;if(!assertion)throw new AssertionError(message);
    }
    private static Object get(Object owner,String field) throws Exception {
        Field f=owner.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(owner);
    }
    private static final class AndroidDevice {
        final MainActivity activity=new MainActivity();
        final CalculatorSkin screen;
        AndroidDevice(String profile) throws Exception {
            Method create=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            create.setAccessible(true);create.invoke(activity,new Object[]{null});
            screen=(CalculatorSkin)get(activity,"skin");
            key("PROFILE:"+profile);
            if(!profile.equals("ES"))key("APP:0");
        }
        void key(String key)throws Exception{
            Method onKey=MainActivity.class.getDeclaredMethod("onKey",String.class);
            onKey.setAccessible(true);
            try{onKey.invoke(activity,key);}catch(InvocationTargetException e){throw new AssertionError("Android key "+key,e.getCause());}
        }
        String title()throws Exception{return (String)get(screen,"menuTitle");}
        String[] choices()throws Exception{return (String[])get(screen,"menuItems");}
    }
    private static void equalChoices(AndroidDevice android,DeviceMenuController desktop,String description)throws Exception{
        DeviceMenuController.View menu=desktop.view();
        check(menu!=null,description+" desktop has no menu");
        String[] a=android.choices();
        check(Arrays.equals(a,menu.entries),description+" Android "+Arrays.toString(a)+" vs desktop "+Arrays.toString(menu.entries));
    }
    private static void compareCatalog(String profile,String app,int index)throws Exception{
        AndroidDevice android=new AndroidDevice(profile);
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        if(!profile.equals("ES")){
            android.key("APP:"+index);model.quickSwitch(app);
        }else model.selectMode(app);
        DeviceMenuController desktop=new DeviceMenuController(model,command->{});
        android.key("CATALOG");desktop.catalog(false);
        equalChoices(android,desktop,profile+" / "+app+" catalog categories");
        if(desktop.view()!=null&&desktop.view().entries.length>0){
            android.key("MENU_PICK:0");desktop.choose(0);
            equalChoices(android,desktop,profile+" / "+app+" catalog first submenu");
        }
    }
    private static void compareSettings(String profile)throws Exception{
        AndroidDevice android=new AndroidDevice(profile);
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        DeviceMenuController desktop=new DeviceMenuController(model,command->{});
        if(profile.equals("ES")){android.key("SHIFT");android.key("MODE");}
        else android.key("SETTINGS");
        desktop.settings();equalChoices(android,desktop,profile+" settings");
        if(!profile.equals("ES")){
            android.key("MENU_PICK:0");desktop.choose(0);
            equalChoices(android,desktop,"CW Calc Settings");
            android.key("MENU_PICK:1");desktop.choose(1);
            equalChoices(android,desktop,"CW Angle Unit");
            android.key("MENU_PICK:1");desktop.choose(1);
            check(model.angle()==com.novacalc.app.math.Expression.Angle.RAD,"CW selected RAD");
        }else{
            android.key("MENU_PICK:7");desktop.choose(7);
            check(desktop.awaitingEsFormat(),"ES numerical format follows first page");
            android.key("2");desktop.press("2");
            check(model.format().mode()==com.novacalc.app.math.DisplayFormat.Mode.NORM2,"ES selected Norm 2");
        }
    }
    private static void compareEquation(String profile)throws Exception{
        AndroidDevice android=new AndroidDevice(profile);
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
        if(!profile.equals("ES")){android.key("APP:5");model.quickSwitch("Equation");}
        else{android.key("MODE");android.key("5");model.selectMode("EQN");}
        AndroidModeFlow flow=new AndroidModeFlow(model);
        check(Arrays.equals(android.choices(),flow.view().lines),profile+" Equation menu identical: "+
            Arrays.toString(android.choices())+" / "+Arrays.toString(flow.view().lines));
    }
    private static String[] normalized(String[] raw){
        String[] out=new String[raw.length];
        for(int i=0;i<raw.length;i++)out[i]=raw[i].trim().replaceAll("\\s+"," ");
        return out;
    }
    private static void equalModeMenu(AndroidDevice dev,HardwareModeSession session,String label)throws Exception {
        String[] android=normalized(dev.choices());
        String[] desktop=normalized(session.view().lines);
        check(Arrays.equals(android,desktop),label+" real Android "+Arrays.toString(android)+
            " / desktop "+Arrays.toString(desktop));
    }
    /**
     * Differential pass through ALL real Android mode launchers and the visible
     * contextual TOOLS entries. Avoids claiming that menu agreement is enough
     * to certify complete mode editing or rendering parity.
     */
    private static void auditAllModes() throws Exception {
        String[] names={"Calculate","Statistics","Distribution","Spreadsheet","Table","Equation",
            "Inequality","Complex","Base-N","Matrix","Vector","Ratio","Math Box"};
        for(String profile:new String[]{"ES","CW","ENHANCED"}){
            for(int i=0;i<(profile.equals("ES")?8:13);i++){
                AndroidDevice dev=new AndroidDevice(profile);
                String mode;
                if(profile.equals("ES")){
                    mode=new String[]{"COMP","CMPLX","STAT","BASE-N","EQN","MATRIX","TABLE","VECTOR"}[i];
                    dev.key("MODE");dev.key(""+(i+1));
                }else{mode=names[i];dev.key("APP:"+i);}
                DesktopModel model=new DesktopModel();
                model.switchCalculatorProfile(CalculatorProfile.valueOf(profile));
                if(profile.equals("ES"))model.selectMode(mode);else model.quickSwitch(mode);
                HardwareModeSession session=null;
                if(!model.supportsScalarEntry())session=new HardwareModeSession(model,new DesktopModeService(model));
                boolean actualMenu=dev.screen.isMenuOpen();
                if(actualMenu&&session!=null){
                    check(session.screen()==HardwareModeSession.Screen.ANDROID_MENU||
                        session.screen()==HardwareModeSession.Screen.TYPE,
                        profile+" "+mode+" must show a calculator mode menu");
                    equalModeMenu(dev,session,profile+" "+mode+" entry choices");
                }else if(!actualMenu&&session!=null){
                    check(session.screen()!=HardwareModeSession.Screen.ANDROID_MENU&&
                        session.screen()!=HardwareModeSession.Screen.TYPE,
                        profile+" "+mode+" should begin in its editor, not an extra menu");
                }
                if(!profile.equals("ES")&&!actualMenu){
                    dev.key("TOOLS");
                    if(session!=null)session.press("TOOLS");
                    if(dev.screen.isMenuOpen()){
                        if(session!=null)equalModeMenu(dev,session,profile+" "+mode+" TOOLS choices");
                        else{
                            DeviceMenuController menus=new DeviceMenuController(model,cmd->{});
                            menus.scalarTools();equalChoices(dev,menus,profile+" "+mode+" scalar TOOLS");
                        }
                    }else if(session!=null){
                        check(session.screen()!=HardwareModeSession.Screen.ANDROID_MENU,
                            profile+" "+mode+" TOOLS does not open a menu in Android");
                    }
                }
            }
        }
    }
    public static void main(String[] args)throws Exception{
        auditAllModes();
        compareSettings("ES");
        compareSettings("CW");
        compareSettings("ENHANCED");
        compareCatalog("CW","Calculate",0);
        compareCatalog("ENHANCED","Complex",7);
        compareEquation("ES");
        compareEquation("CW");
        compareEquation("ENHANCED");
        System.out.println("PASS: "+checks+" real Android MainActivity vs v4.22 mode/menu comparisons across ES, CW and Enhanced");
    }
}
