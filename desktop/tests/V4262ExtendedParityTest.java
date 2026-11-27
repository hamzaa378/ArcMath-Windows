package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.awt.*;
import javax.swing.*;

/** Android v4.21.34 engine-based extended workflows and actual desktop key routes. */
public final class V4262ExtendedParityTest {
    private static int n;
    private static void yes(boolean value,String msg){n++;if(!value)throw new AssertionError(msg);}
    private static void enter(AdvancedStudioExtendedWorkflow w,int count){for(int i=0;i<count;i++)w.press("EXE");}
    private static AdvancedStudioExtendedWorkflow newFlow(AdvancedStudioGraphSession s,AdvancedStudioExtendedWorkflow.Area a){
        return new AdvancedStudioExtendedWorkflow(s,a);
    }
    private static JButton tile(Container c,String target){
        for(Component child:c.getComponents()){
            if(child instanceof JButton button&&target.equals(button.getClientProperty("arcmath.advancedTile")))return button;
            if(child instanceof Container inner){JButton found=tile(inner,target);if(found!=null)return found;}
        }return null;
    }
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("arcmath-v4262-");
        try{
            DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.ENHANCED);
            AdvancedStudioGraphSession s=new AdvancedStudioGraphSession(model,dir.resolve("slots.properties"));
            AdvancedStudioExtendedWorkflow examples=newFlow(s,AdvancedStudioExtendedWorkflow.Area.EXAMPLES);
            yes(examples.choices().length==AdvancedPlotRecipes.Recipe.values().length,"original Android starter recipe list");
            examples.press("EXE");yes(examples.stage()==AdvancedStudioExtendedWorkflow.Stage.EXAMPLE_ACTION,"example detail actions");
            examples.press("EXE");yes(examples.result().contains("roots near"),"Android example explanation");
            examples.press("EXE");examples.press("EXE");examples.press("DOWN");examples.press("EXE");
            yes(s.graph().formulas().contains("x^2-4"),"Android recipe uses same graph engine");
            String snap=s.graph().saveState();
            try{s.recipe(999,true);throw new AssertionError("invalid recipe accepted");}catch(IllegalArgumentException good){yes(true,"invalid recipe rejected");}
            yes(s.graph().saveState().equals(snap),"failed example leaves graph unchanged");
            AdvancedStudioExtendedWorkflow analyze=newFlow(s,AdvancedStudioExtendedWorkflow.Area.ANALYZE);
            yes(analyze.choices().length==14,"Android 14-option Analyze menu");
            analyze.select(0);analyze.press("EXE");yes(analyze.stage()==AdvancedStudioExtendedWorkflow.Stage.CURVE,"select ordinary curve");
            analyze.press("EXE");yes(analyze.stage()==AdvancedStudioExtendedWorkflow.Stage.FORM,"trace uses keypad form");
            analyze.press("EXE");yes(analyze.result().contains("y="),"Android trace values");
            analyze.press("EXE");analyze.select(13);analyze.press("EXE");analyze.press("EXE");enter(analyze,3);
            yes(analyze.result().contains("Signed area")&&analyze.result().contains("slope"),"Android AnalysisLab values");
            AdvancedStudioExtendedWorkflow surf=newFlow(s,AdvancedStudioExtendedWorkflow.Area.SURFACE);
            yes(surf.choices().length>=7,"original seven 3D actions retained");
            surf.press("EXE");yes(surf.stage()==AdvancedStudioExtendedWorkflow.Stage.FORM,"3D LCD input");
            enter(surf,6);yes(surf.stage()==AdvancedStudioExtendedWorkflow.Stage.RESULT,"3D sampler output");
            yes(s.surface()!=null&&s.surface().size==33&&s.surface().validCount>500,"Android AST surface sampled");
            AdvancedSurfacePanel renderer=new AdvancedSurfacePanel(()->{});renderer.setSurface(s.surface());
            double z=renderer.zoom();renderer.scale(1.25);yes(renderer.zoom()>z,"in-window wireframe zoom");
            renderer.rotate(20,10);yes(renderer.surface()==s.surface(),"camera moves without recalculating AST");
            surf.press("EXE");surf.select(1);surf.press("EXE");enter(surf,2);
            yes(surf.result().contains("Tangent plane"),"Android surface probe");
            surf.press("EXE");surf.select(5);surf.press("EXE");
            yes(Files.isRegularFile(dir.resolve("advanced-surface.state")),"portable Android surface project persisted");
            AdvancedStudioGraphSession recovered=new AdvancedStudioGraphSession(model,dir.resolve("slots.properties"));
            yes(recovered.loadSurface()&&recovered.surface().expression.equals(s.surface().expression),"3D recovery across process");
            byte[] saved=Files.readAllBytes(dir.resolve("advanced-surface.state"));
            Files.writeString(dir.resolve("advanced-surface.state"),"corrupted");
            try{recovered.loadSurface();throw new AssertionError("corrupted state accepted");}
            catch(IllegalArgumentException good){yes(true,"corrupt 3D project rejected");}
            yes(recovered.surface().expression.equals(s.surface().expression),"failed load retains current surface");
            Files.write(dir.resolve("advanced-surface.state"),saved);
            AdvancedStudioExtendedWorkflow data=newFlow(s,AdvancedStudioExtendedWorkflow.Area.DATA);
            yes(data.choices().length==8,"Android 8-option Data menu");
            data.press("EXE");enter(data,2);
            yes(s.graph().scatter()==null&&data.result().contains("First XY"),"single XY pair pending, no fake regression");
            data.press("EXE");data.press("EXE");
            data.press("AC");data.press("1");data.press("EXE");data.press("AC");data.press("2");data.press("EXE");
            yes(s.graph().scatter()!=null&&s.graph().scatter().size()==2,"two Android XY observations committed");
            data.press("EXE");data.select(6);data.press("EXE");
            yes(s.graph().scatter().regression,"fitted curve toggled via Android math");
            data.press("EXE");data.select(7);data.press("EXE");
            yes(s.graph().scatter()==null,"XY dataset cleared without touching function plots");
            yes(s.graph().formulas().contains("x^2-4"),"data isolation from Cartesian graph");
            System.out.println("PASS: "+n+" ArcMath v4.26.2 Advanced Analyze/Surface/Data/Examples engine and persistence assertions");
        }finally{
            try(var files=Files.list(dir)){files.forEach(f->{try{Files.deleteIfExists(f);}catch(Exception ignored){}});}Files.deleteIfExists(dir);
        }
        SwingUtilities.invokeAndWait(()->{
            DesktopModel m=new DesktopModel();SwingLauncher gui=new SwingLauncher(m);
            try{
                gui.frame().setVisible(true);gui.selectProfile(CalculatorProfile.ENHANCED);
                for(String name:new String[]{"ANALYZE","3D SURFACE","DATA","EXAMPLES"}){
                    JButton b=tile((Container)gui.frame().getGlassPane(),name);
                    yes(b!=null,name+" Studio tile present");b.doClick();
                    yes(gui.isExtendedWorkflowOpen(),name+" opens in-window LCD workflow");
                    gui.pressKey("HOME");yes(gui.isAdvancedStudioHomeVisible(),name+" HOME returns Studio");
                }
                JButton surface=tile((Container)gui.frame().getGlassPane(),"3D SURFACE");
                yes(surface!=null,"3D Surface tile available");surface.doClick();
                for(int i=0;i<7;i++)gui.pressKey("EXE");
                yes(gui.isAdvancedSurfaceVisible(),"3D preview opens beside the same calculator, not another window");
                yes(gui.surfacePanel().surface()!=null&&gui.surfacePanel().surface().validCount>500,
                    "desktop wireframe renders original Android surface samples");
                String shot=System.getProperty("arcmath.screenshot","");
                if(!shot.isEmpty()){
                    try{
                        gui.frame().validate();
                        java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(
                            gui.frame().getWidth(),gui.frame().getHeight(),java.awt.image.BufferedImage.TYPE_INT_RGB);
                        Graphics2D g=img.createGraphics();gui.frame().printAll(g);g.dispose();
                        javax.imageio.ImageIO.write(img,"png",new java.io.File(shot));
                    }catch(java.io.IOException ex){throw new RuntimeException(ex);}
                }
                gui.pressKey("HOME");yes(!gui.isAdvancedSurfaceVisible(),"HOME closes only the Advanced surface pane");
                gui.selectProfile(CalculatorProfile.CW);
                yes(!gui.isExtendedWorkflowOpen(),"physical CW cannot access Enhanced controllers");
                System.out.println("PASS: "+n+" ArcMath v4.26.2 combined GUI assertions");
            }finally{gui.frame().dispose();}
        });
        System.exit(0);
    }
}
