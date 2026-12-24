package com.novacalc.desktop;
import javax.swing.SwingUtilities;
import java.nio.file.*;
/** This is an observed route inventory, not a manual parity pass count. */
public final class PhysicalAppRouteInventory {
 static String screen(SwingLauncher a){
   if(a.physicalFace().overlayTitle()!=null)return "overlay="+a.physicalFace().overlayTitle();
   if(a.hardwareSession()==null)return "Scalar";
   var v=a.hardwareSession().view();
   return a.hardwareSession().screen()+" / "+v.title+" / "+String.join(" | ",v.lines);
 }
 public static void main(String[] args)throws Exception{
   SwingUtilities.invokeAndWait(()->{
     for(String mode:DesktopModel.CW_APPS){
       for(String key:new String[]{"CATALOG","TOOLS","FUNCTION","VARIABLE"}){
         var a=ModeInputOutputAudit.cw(mode);
         String before=screen(a);a.pressKey(key);String after=screen(a);
         System.out.println("CW "+mode+" | "+key+" | "+before+" => "+after);
       }
     }
     for(int i=0;i<DesktopModel.ES_MODES.length;i++){
       for(String key:new String[]{"7","8","Ans","RCL"}){
         var a=ModeInputOutputAudit.es(i);
         String before=screen(a);a.pressKey("SHIFT");a.pressKey(key);String after=screen(a);
         System.out.println("ES "+DesktopModel.ES_MODES[i]+" | SHIFT "+key+" | "+before+" => "+after);
       }
     }
   });
   System.exit(0);
 }
}
