package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;
import javax.swing.*;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ResolutionAudit.*;
/** One visible press exposes large targets; the user's choice survives resize,
 * profile and state reload, with no automatic view jump during calculation. */
public final class TouchQuickAccessAudit{
 static AbstractButton toggle(SwingLauncher a){
    var b=find(a.studioRoot(),"arcmath.touchToggle",null);
    demand(b!=null,"no visible Touch/Fit control");
    demand(b.isVisible()&&frac(b)>.98&&b.getWidth()>=32&&b.getHeight()>=32,"touch control clipped or too small");
    return b;
 }
 static void run(Path shots){
  for(var p:StudioShell.PROFILES)test("One-touch large-key visibility and orientation for "+p,()->{
   var a=SwingLauncher.offscreen(new DesktopModel());size(a,764,379);select(a,p);
   var b=toggle(a);equalsText("Touch",b.getText());clickButton(b);size(a,764,379);demand(a.isLargeKeys(),"touch view not entered");
   equalsText("Fit",toggle(a).getText());
   size(a,379,764);demand(a.isLargeKeys(),"rotation lost touch view");b=toggle(a);
   paintNamed(a,shots,p+"-touch-toggle-portrait");clickButton(b);size(a,379,764);
   demand(!a.isLargeKeys(),"fit view not restored");equalsText("Touch",toggle(a).getText());
   for(var q:StudioShell.PROFILES)demand(frac(find(a.studioRoot(),"arcmath.profile."+q.name(),null))>.98,"profile clipped "+q);
  });
  test("Remember touch preference without losing a pending expression",()->{
   var a=SwingLauncher.offscreen(new DesktopModel());size(a,764,379);select(a,CalculatorProfile.CW);
   cap(a,"7","2","÷");clickButton(toggle(a));cap(a,"2","EXE");
   demand(a.model().answer().re==36,"split expression lost");size(a,379,764);
   Path state=Files.createTempDirectory("touch-preference").resolve("state.properties");new DesktopStateStore(state).save(a.model());
   var m=new DesktopModel();demand(new DesktopStateStore(state).load(m),"state load failed");
   var restored=SwingLauncher.offscreen(m);size(restored,764,379);
   demand(restored.isLargeKeys(),"touch preference did not persist");equalsText("Fit",toggle(restored).getText());
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length>0?Files.createDirectories(Path.of(args[0])):null;SwingUtilities.invokeAndWait(()->run(shots));System.out.println("TOUCH QUICK "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
