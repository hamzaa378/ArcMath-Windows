package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;
import java.awt.*;

/** Implementation-first checks. These verify Android math dispatch, not pixel-level acceptance. */
public final class V4264AllModesImplementationTest {
    private static int count=0;
    private static void check(boolean value,String why){count++;if(!value)throw new AssertionError(why);}
    private static AdvancedStudioExtendedWorkflow flow(AdvancedStudioGraphSession s, AdvancedStudioExtendedWorkflow.Area a){
        return new AdvancedStudioExtendedWorkflow(s,a);
    }
    private static AdvancedStudioExtendedWorkflow run(AdvancedStudioGraphSession s,AdvancedStudioExtendedWorkflow.Area a,int action,int fields){
        AdvancedStudioExtendedWorkflow w=flow(s,a);w.select(action);w.press("EXE");
        for(int j=0;j<fields;j++)w.press("EXE");
        check(w.error().isEmpty(),a+" action "+action+" error: "+w.error());
        return w;
    }
    private static JButton find(Component c,String name){
        if(c instanceof JButton b&&name.equals(b.getClientProperty("arcmath.advancedTile")))return b;
        if(c instanceof Container parent)for(Component child:parent.getComponents()){
            JButton match=find(child,name);if(match!=null)return match;
        }
        return null;
    }
    public static void main(String[] args)throws Exception{
        Path temp=Files.createTempDirectory("arcmath-v4264-");
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
        AdvancedStudioGraphSession s=new AdvancedStudioGraphSession(m,temp.resolve("slots.properties"));
        try{
            AdvancedStudioExtendedWorkflow noCurve=run(s,AdvancedStudioExtendedWorkflow.Area.ANALYZE,10,0);
            check(noCurve.result().contains("parametric"),"curved analysis requires actual curve");
            AdvancedStudioExtendedWorkflow plot=flow(s,AdvancedStudioExtendedWorkflow.Area.PLOTS);
            check(plot.choices().length==27,"all Android graph families have LCD actions");
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,0,1);
            check(s.graph().formulas().size()==1,"ordinary graph created on Android engine");
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,3,4);
            check(s.graph().extraPlotLabels().size()==1,"parametric curve created");
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,4,3);
            check(s.graph().extraPlotLabels().size()==2,"polar curve created");
            AdvancedStudioExtendedWorkflow trace=run(s,AdvancedStudioExtendedWorkflow.Area.ANALYZE,10,2);
            check(trace.result().contains("x=")&&trace.result().contains("y="),"parameter trace returns Cartesian point");
            AdvancedStudioExtendedWorkflow length=run(s,AdvancedStudioExtendedWorkflow.Area.ANALYZE,11,3);
            check(length.result().contains("6.28"),"parametric unit circle arc length from real graph engine");
            AdvancedStudioExtendedWorkflow tangent=run(s,AdvancedStudioExtendedWorkflow.Area.ANALYZE,12,2);
            check(tangent.result().contains("dx/dt=")&&tangent.result().contains("dy/dt="),"curved tangent geometry");
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,6,2);
            check(s.graph().inequalityLabels().size()==1,"shaded inequality created");
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,8,3);
            check(s.graph().piecewiseLabels().size()==1,"two-piece curve created");
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,11,1);
            check(s.graph().implicitLabels().size()==1,"implicit contour created");
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,13,4);
            check(s.graph().sequenceLabels().size()==1,"explicit sequence created");
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,16,2);
            check(s.graph().regionLabels().size()==1,"2D region created");
            String state=s.graph().saveState();
            s.save(0);
            check(s.hasSlot(0),"mixed graph saved in slot");
            check(EnhancedGraphWorkspace.restoreState(state,m.variables()).plotCount()>=6,"Android mixed-family snapshot roundtrip");
            AdvancedStudioExtendedWorkflow edit=flow(s,AdvancedStudioExtendedWorkflow.Area.PLOTS);
            edit.select(1);edit.press("EXE");check(edit.stage()==AdvancedStudioExtendedWorkflow.Stage.PLOT_ITEM,"select function to edit");
            edit.press("EXE");check(edit.stage()==AdvancedStudioExtendedWorkflow.Stage.FORM,"function editor opened");
            edit.press("EXE");check(edit.error().isEmpty(),"replacing function with itself remains valid");
            String previous=s.graph().saveState();
            AdvancedStudioExtendedWorkflow fail=flow(s,AdvancedStudioExtendedWorkflow.Area.PLOTS);
            fail.select(0);fail.press("EXE");fail.press("AC");fail.press("1");fail.press("(");fail.press("EXE");
            check(!fail.error().isEmpty(),"bad plot expression rejected");
            check(s.graph().saveState().equals(previous),"bad plot edit does not mutate workspace");
            AdvancedStudioExtendedWorkflow remove=flow(s,AdvancedStudioExtendedWorkflow.Area.PLOTS);
            remove.select(12);remove.press("EXE");remove.press("EXE");
            check(s.graph().implicitLabels().isEmpty(),"plot removal via LCD");
            check(s.load(0)&&s.graph().implicitLabels().size()==1,"saved mixed graph restored");
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,20,2);
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,21,2);
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,22,0);
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,23,0);
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,24,0);
            run(s,AdvancedStudioExtendedWorkflow.Area.PLOTS,25,0);
            check(s.graph().minX()==-10&&s.graph().maxX()==10,"window tools restore bounds");
            AdvancedStudioExtendedWorkflow importRows=flow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            importRows.select(1);importRows.press("EXE");check(importRows.stage()==AdvancedStudioExtendedWorkflow.Stage.DATA_MANAGE,"advanced dataset manager");
            check(importRows.choices().length==13,"Android full 13 dataset actions");
            importRows.select(4);importRows.press("EXE");importRows.press("EXE");
            check(s.graph().scatter()!=null&&s.graph().scatter().size()==3,"batch XY import");
            AdvancedStudioExtendedWorkflow rows=flow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            rows.select(1);rows.press("EXE");rows.select(1);rows.press("EXE");
            check(rows.stage()==AdvancedStudioExtendedWorkflow.Stage.DATA_ROWS,"dataset row editor reachable");
            rows.press("EXE");check(rows.stage()==AdvancedStudioExtendedWorkflow.Stage.FORM,"row edit fields");
            rows.press("EXE");rows.press("EXE");check(rows.error().isEmpty(),"row edit evaluated");
            AdvancedStudioExtendedWorkflow name=flow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            name.select(1);name.press("EXE");name.select(10);name.press("EXE");name.press("EXE");
            check(s.graph().namedDatasetNames().contains("Dataset 1"),"named XY dataset saved");
            AdvancedStudioExtendedWorkflow list=flow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            list.select(1);list.press("EXE");list.select(11);list.press("EXE");
            check(list.stage()==AdvancedStudioExtendedWorkflow.Stage.DATA_NAMED,"named selection menu");
            list.press("EXE");check(list.result().contains("Loaded"),"named dataset restored");
            AdvancedStudioExtendedWorkflow csv=flow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            csv.select(1);csv.press("EXE");csv.select(6);csv.press("EXE");
            check(csv.result().contains("x,y")&&csv.result().contains("0.0"),"XY CSV export");
            String scatterBefore=s.scatterCsv();
            try{s.importScatter("0,1;bad,2",false);throw new AssertionError("bad dataset imported");}
            catch(IllegalArgumentException ok){check(true,"invalid CSV rejected");}
            check(s.scatterCsv().equals(scatterBefore),"invalid import retains dataset");
            AdvancedStudioExtendedWorkflow sorted=flow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            sorted.select(1);sorted.press("EXE");sorted.select(3);sorted.press("EXE");
            check(sorted.error().isEmpty(),"sort dataset");
            AdvancedStudioExtendedWorkflow deleted=flow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            deleted.select(1);deleted.press("EXE");deleted.select(2);deleted.press("EXE");deleted.press("EXE");
            check(s.graph().scatter().size()==2,"selected observation deleted without clearing dataset");
            check(s.graph().namedDatasetNames().size()==1,"deleting live row preserves stored named dataset");
            AdvancedStudioExtendedWorkflow surface=run(s,AdvancedStudioExtendedWorkflow.Area.SURFACE,0,6);
            check(s.surface()!=null && s.surface().validCount>500,"3D mesh uses Android sampler");
            check(surface.result().contains("samples"),"3D surface summary returned");
            check(run(s,AdvancedStudioExtendedWorkflow.Area.SURFACE,7,0).result().contains("contour"),
                "3D contour map generated from Android engine");
            check(run(s,AdvancedStudioExtendedWorkflow.Area.SURFACE,8,1).result().contains("level"),
                "custom 3D contour heights calculated");
            check(run(s,AdvancedStudioExtendedWorkflow.Area.SURFACE,9,1).result().contains("Signed"),
                "Android 3D numerical surface measurement");
            check(run(s,AdvancedStudioExtendedWorkflow.Area.SURFACE,10,0).result().contains("x,y,z"),
                "surface XYZ CSV available for clipboard export");
            run(s,AdvancedStudioExtendedWorkflow.Area.SURFACE,11,0);
            check(Files.isRegularFile(temp.resolve("advanced-surface-slot2.state")),"3D slot 2 saved separately");
            run(s,AdvancedStudioExtendedWorkflow.Area.SURFACE,13,0);
            check(Files.isRegularFile(temp.resolve("advanced-surface-slot3.state")),"3D slot 3 saved separately");
            s.updateSurface(AdvancedSurface3D.sample("x+y",-2,2,-2,2,9,m.angle(),m.variables()));
            check(run(s,AdvancedStudioExtendedWorkflow.Area.SURFACE,12,0).result().contains("restored"),
                "restore 3D slot 2");
            check(s.surface().expression.contains("sin"),"3D slot restores original expression");
            check(s.loadSurface(3),"3D slot 3 independently loads");
            try{s.saveSurface(4);throw new AssertionError("invalid surface slot accepted");}
            catch(IllegalArgumentException good){check(true,"invalid 3D slot rejected");}
            AdvancedStudioExtendedWorkflow clipboard=flow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            clipboard.select(1);clipboard.press("EXE");clipboard.select(4);clipboard.press("EXE");
            check(clipboard.pasteField("5,25;6,36;7,49"),"desktop LCD form accepts CSV paste");
            clipboard.press("EXE");check(s.graph().scatter().size()==3,"pasted CSV applied atomically");
            AdvancedStudioExtendedWorkflow saveCustom=flow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            saveCustom.select(1);saveCustom.press("EXE");saveCustom.select(10);saveCustom.press("EXE");
            check(saveCustom.pasteField("Research Data 2"),"named dataset can be entered by keyboard or paste");
            saveCustom.press("EXE");
            check(s.graph().namedDatasetNames().contains("Research Data 2"),"user-named data slot saved");
            AdvancedStudioGraphSession empty=new AdvancedStudioGraphSession(m,temp.resolve("other.properties"));
            run(empty,AdvancedStudioExtendedWorkflow.Area.PLOTS,0,1);
            AdvancedStudioExtendedWorkflow clearLast=flow(empty,AdvancedStudioExtendedWorkflow.Area.PLOTS);
            clearLast.select(2);clearLast.press("EXE");clearLast.press("EXE");
            check(empty.graph().plotCount()==0,"last graph curve can be removed safely");
            run(empty,AdvancedStudioExtendedWorkflow.Area.PLOTS,0,1);
            check(empty.graph().plotCount()==1,"graph can be rebuilt after removing last curve");
            // Other profiles are still routed to their own Android math/controller pathways.
            for(CalculatorProfile cp:new CalculatorProfile[]{CalculatorProfile.ES,CalculatorProfile.CW,
                CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D}){
                DesktopModel physical=new DesktopModel();physical.switchCalculatorProfile(cp);
                check(!physical.enhanced(),"Advanced-only plot controls isolated: "+cp);
            }
            System.out.println("PASS: "+count+" v4.26.4 Android-engine plot, curved analysis, dataset, persistence, profile tests");
        }finally{
            try(var walk=Files.walk(temp)){walk.sorted(Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(Exception ignored){}});}
        }
        if(!GraphicsEnvironment.isHeadless()){
            SwingUtilities.invokeAndWait(()->{
                DesktopModel app=new DesktopModel();SwingLauncher gui=new SwingLauncher(app);
                try{
                    gui.frame().setVisible(true);gui.selectProfile(CalculatorProfile.ENHANCED);
                    JButton edit=find((Container)gui.frame().getGlassPane(),"FUNCTIONS");
                    check(edit!=null,"Functions tile exists");edit.doClick();
                    check(gui.isExtendedWorkflowOpen(),"FUNCTIONS tile opens full plot-family editor");
                    check(gui.extendedWorkflow().area()==AdvancedStudioExtendedWorkflow.Area.PLOTS,"graph editor active");
                    gui.pressKey("HOME");check(gui.isAdvancedStudioHomeVisible(),"returns to Advanced Studio");
                    gui.selectProfile(CalculatorProfile.ES);
                    check(!gui.isExtendedWorkflowOpen(),"physical ES does not retain advanced editor");
                    System.out.println("PASS: "+count+" v4.26.4 GUI routing assertions");
                }finally{gui.frame().dispose();}
            });
        }
    }
}
