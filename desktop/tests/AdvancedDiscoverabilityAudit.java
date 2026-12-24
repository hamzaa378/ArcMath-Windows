package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.nio.file.*;
import javax.swing.*;
import static com.novacalc.desktop.ResolutionAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
public class AdvancedDiscoverabilityAudit {
 static int routes,ready,limited,missing;
 static void require(boolean b,String m){if(!b)throw new AssertionError(m);}
 static AbstractButton tile(Component c,String id){
   if(c instanceof AbstractButton b&&id.equals(b.getClientProperty("arcmath.advancedTile")))return b;
   if(c instanceof Container p)for(Component k:p.getComponents()){var b=tile(k,id);if(b!=null)return b;}
   return null;
 }
 static JList<?> taskList(Component c){
   if(c instanceof JList<?> l){for(int i=0;i<l.getModel().getSize();i++)if(String.valueOf(l.getModel().getElementAt(i)).contains("Graph & Analyze"))return l;}
   if(c instanceof Container p)for(Component k:p.getComponents()){var l=taskList(k);if(l!=null)return l;}
   return null;
 }
 static SwingLauncher dashboard(int w,int h){
   var a=SwingLauncher.offscreen(new DesktopModel());size(a,w,h);select(a,CalculatorProfile.ENHANCED);size(a,w,h);
   a.pressKey("HOME");size(a,w,h);require(a.isAdvancedStudioHomeVisible(),"missing dashboard");return a;
 }
 static void clickTile(SwingLauncher a,String id){
   var b=tile(a.studioRoot().getGlassPane(),id);require(b!=null,"missing tile "+id);
   b.scrollRectToVisible(new Rectangle(0,0,b.getWidth(),b.getHeight()));clickButton(b);
   layout(a.studioRoot());require(!a.isAdvancedStudioHomeVisible(),"tile did not open");
 }
 static void verifyTile(SwingLauncher a,String tile){
   boolean ok=switch(tile){
     case "GRAPH" -> a.isGraphWorkbenchVisible();
     case "GALLERY" -> a.studioWorkflowStage().equals("GALLERY");
     case "FUNCTIONS" -> a.isExtendedWorkflowOpen()&&a.extendedWorkflow().area()==AdvancedStudioExtendedWorkflow.Area.PLOTS;
     case "SYMBOLIC" -> a.studioWorkflowStage().equals("SYMBOLIC_MENU");
     case "ANALYZE" -> a.isExtendedWorkflowOpen()&&a.extendedWorkflow().area()==AdvancedStudioExtendedWorkflow.Area.ANALYZE;
     case "3D SURFACE" -> a.isExtendedWorkflowOpen()&&a.extendedWorkflow().area()==AdvancedStudioExtendedWorkflow.Area.SURFACE;
     case "DATA" -> a.isExtendedWorkflowOpen()&&a.extendedWorkflow().area()==AdvancedStudioExtendedWorkflow.Area.DATA;
     case "NOTEBOOK" -> a.isAdvancedNotebookVisible();
     case "TOOLS" -> a.advancedWorkbenchStage().equals("GROUPS");
     case "EXAMPLES" -> a.isExtendedWorkflowOpen()&&a.extendedWorkflow().area()==AdvancedStudioExtendedWorkflow.Area.EXAMPLES;
     case "FILES" -> a.studioWorkflowStage().equals("FILES_MENU");
     case "SCIENTIFIC" -> a.model().mode().equals("Calculate")&&!a.isGraphWorkbenchVisible()&&!a.isStudioWorkflowOpen()&&!a.isExtendedWorkflowOpen()&&!a.isAdvancedWorkbenchOpen();
     case "WORKSPACE" -> a.isP0P1Visible()&&a.p0p1Panel().selectedTab()==0;
     case "BATCH" -> a.isP0P1Visible()&&a.p0p1Panel().selectedTab()==1;
     case "STUDY" -> a.isP0P1Visible()&&a.p0p1Panel().selectedTab()==2;
     case "DATASETS" -> a.isP0P1Visible()&&a.p0p1Panel().selectedTab()==3;
     case "INTEGRITY" -> a.isP0P1Visible()&&a.p0p1Panel().selectedTab()==4;
     default -> false;
   };require(ok,"tile incorrect "+tile);routes++;
 }
 static void verifyTask(SwingLauncher a,int id){
   boolean ok=switch(id){
     case 0,12,30 -> a.isGraphWorkbenchVisible();
     case 1,14 -> a.isAdvancedNotebookVisible();
     case 3,18 -> a.studioWorkflowStage().equals("SYMBOLIC_MENU");
     case 5,11 -> a.physicalFace().overlayTitle()!=null;
     case 7,8 -> a.studioWorkflowStage().equals("FILES_SLOTS");
     case 13 -> a.isExtendedWorkflowOpen()&&a.extendedWorkflow().stage()==AdvancedStudioExtendedWorkflow.Stage.FORM;
     case 15 -> a.isExtendedWorkflowOpen()&&a.extendedWorkflow().area()==AdvancedStudioExtendedWorkflow.Area.SURFACE&&a.extendedWorkflow().selected()==6;
     case 20,35 -> a.advancedWorkbenchStage().equals("OPERATIONS");
     case 21 -> a.isExtendedWorkflowOpen()&&a.extendedWorkflow().stage()==AdvancedStudioExtendedWorkflow.Stage.DATA_MODEL;
     case 27 -> a.isExtendedWorkflowOpen()&&a.extendedWorkflow().area()==AdvancedStudioExtendedWorkflow.Area.PLOTS;
     case 28,37 -> a.isP0P1Visible()&&a.p0p1Panel().selectedTab()==2;
     case 29 -> a.studioWorkflowStage().equals("FILES_MENU");
     case 34,39 -> a.isP0P1Visible()&&a.p0p1Panel().selectedTab()==4;
     case 36 -> a.isP0P1Visible()&&a.p0p1Panel().selectedTab()==1;
     case 38 -> a.isP0P1Visible()&&a.p0p1Panel().selectedTab()==3;
     default -> false;
   };require(ok,"task dispatch incorrect "+id);
 }
 static void run(Path shots)throws Exception{
   String[] names={"GRAPH","GALLERY","FUNCTIONS","SYMBOLIC","ANALYZE","3D SURFACE","DATA","NOTEBOOK","TOOLS","EXAMPLES","FILES","SCIENTIFIC","WORKSPACE","BATCH","STUDY","DATASETS","INTEGRITY"};
   for(String name:names){var a=dashboard(764,379);clickTile(a,name);verifyTile(a,name);System.out.println("TILE,"+name+",PASS");}
   var quick=dashboard(764,379);var b=find(quick.studioRoot(),"arcmath.advanced.findTool",null);
   require(b!=null&&frac(b)>.99,"Find a tool not readily visible");
   if(shots!=null)paint(quick,shots,"advanced-quick-home");
   clickButton(b);require(quick.isP0P1Visible(),"quick search route");
   var sc=dashboard(764,379);clickButton(find(sc.studioRoot(),"arcmath.advanced.scientific",null));
   cap(sc,"7","+","2","EXE");require(sc.model().answer().re==9,"scientific quick route still intercepted");
   System.out.println("QUICK,Find tool and Scientific PASS");
   for(var task:AdvancedTaskCatalog.TASKS){
      var a=dashboard(1080,720);clickTile(a,"WORKSPACE");var list=taskList(a.p0p1Panel());require(list!=null,"task list absent");
      int row=-1;for(int i=0;i<list.getModel().getSize();i++)if(String.valueOf(list.getModel().getElementAt(i)).startsWith(task.label+" "))row=i;
      require(row>=0,"missing task "+task.label);list.setSelectedIndex(row);
      var open=find(a.p0p1Panel(),null,"Open task");var route=AdvancedDesktopRoutes.route(task.id);
      if(route.availability()==AdvancedDesktopRoutes.Availability.NOT_PORTED){
         require(!open.isEnabled(),"missing feature falsely actionable "+task.label);missing++;
      }else{
         require(open.isEnabled(),"ported feature blocked "+task.label);open.doClick(0);verifyTask(a,task.id);
         if(route.availability()==AdvancedDesktopRoutes.Availability.READY)ready++;else limited++;
      }
      System.out.println("TASK,"+task.id+","+task.label+","+route.availability()+","+route.detail());
   }
   System.out.println("ADVANCED ROUTES "+routes+"/17 non-modal dashboard tiles; "+ready+" ready + "+limited+" limited + "+missing+" not ported task labels; diagnostic dialog not native-tested");
 }
 public static void main(String[] args)throws Exception{
   Path out=args.length>0?Files.createDirectories(Path.of(args[0])):null;
   System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-advanced-discoverability").toString());
   SwingUtilities.invokeAndWait(()->{try{run(out);}catch(Exception ex){throw new RuntimeException(ex);}});
   System.exit(0);
 }
}
