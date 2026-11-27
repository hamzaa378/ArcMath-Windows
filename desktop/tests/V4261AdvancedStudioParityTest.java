package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;

/** Android Advanced Gallery, Symbolic and three-slot workspace contract. */
public final class V4261AdvancedStudioParityTest {
  private static int n;
  private static void yes(boolean result,String why){n++;if(!result)throw new AssertionError(why);}
  private static DesktopModel enhanced(){DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ENHANCED);return m;}
  public static void main(String[] args)throws Exception{
    Path dir=Files.createTempDirectory("arcmath-advanced-v4261-");
    Path slots=dir.resolve("advanced-graph-slots.properties");
    try{
      DesktopModel model=enhanced();
      AdvancedStudioGraphSession session=new AdvancedStudioGraphSession(model,slots);
      yes(AdvancedStudioGraphSession.galleryLabels().length==AdvancedGraphGallery.Example.values().length,"same Android gallery catalog");
      yes(AdvancedStudioGraphSession.galleryLabels().length==32,"all 32 Android gallery entries");
      for(int i=0;i<32;i++)yes(AdvancedStudioGraphSession.galleryLabels()[i].equals(AdvancedGraphGallery.Example.values()[i].label()),"Android gallery order "+i);
      AdvancedStudioParityWorkflow gallery=new AdvancedStudioParityWorkflow(session,AdvancedStudioParityWorkflow.Stage.GALLERY);
      yes(gallery.choices().length==32,"gallery screen exposes 32 options");
      gallery.press("EXE");yes(gallery.stage()==AdvancedStudioParityWorkflow.Stage.GALLERY_CONFIRM,"choose gallery item opens Add/Replace");
      gallery.press("EXE");yes(gallery.stage()==AdvancedStudioParityWorkflow.Stage.RESULT,"Add gallery item runs");
      yes(session.curveCount()==1&&session.graph().formulas().get(0).equals("x^3-3*x"),"Android cubic formula");
      String first=session.graph().saveState();
      session.gallery(1,false);yes(session.curveCount()==2,"Add retains old graph");
      session.gallery(2,true);yes(session.curveCount()==1,"Replace resets old graph");
      yes(session.undoLastReplacement(),"undo last replacement");
      yes(session.curveCount()==2,"Undo restores exactly two curves");
      session.save(0);yes(session.hasSlot(0),"Android slot 1 stored");
      session.gallery(3,true);yes(session.curveCount()==1,"temporary graph changed");
      yes(session.load(0)&&session.curveCount()==2,"slot load restores graph");
      session.delete(0);yes(!session.hasSlot(0),"slot deletion");
      yes(!session.load(0),"empty slot stays empty");
      try{session.gallery(-1,true);throw new AssertionError("invalid gallery index accepted");}
      catch(IllegalArgumentException good){yes(true,"invalid gallery index rejected");}
      yes(session.curveCount()==2,"invalid gallery action transactional");
      AdvancedStudioParityWorkflow fileWorkflow=new AdvancedStudioParityWorkflow(session,AdvancedStudioParityWorkflow.Stage.FILES_MENU);
      yes(fileWorkflow.choices().length==6,"Android Files six actions");
      fileWorkflow.press("EXE");yes(fileWorkflow.stage()==AdvancedStudioParityWorkflow.Stage.FILES_SLOTS,"Save opens three slots");
      fileWorkflow.press("EXE");yes(fileWorkflow.stage()==AdvancedStudioParityWorkflow.Stage.RESULT,"Save result");
      yes(session.hasSlot(0),"same slot persisted");
      AdvancedStudioGraphSession restored=new AdvancedStudioGraphSession(model,slots);
      yes(restored.load(0)&&restored.curveCount()==2,"save survives a new session");
      String snapshot=restored.graph().saveState();
      PropertiesWriter.corrupt(slots);
      try{restored.load(0);throw new AssertionError("malformed graph accepted");}
      catch(Exception expected){yes(true,"malformed saved graph rejected");}
      yes(snapshot.equals(restored.graph().saveState()),"invalid load does not modify live graph");
      Files.delete(slots);
      String simpl=session.symbolic(2,"x^2+2*x+1");
      yes(simpl.contains("x^2")&&session.curveCount()==2,"simplify uses exact Android polynomial CAS without plotting");
      String derivative=session.symbolic(0,"x^3-3*x");
      yes(derivative.contains("3x^2")&&session.curveCount()==3,"derivative plots via Android engine");
      String anti=session.symbolic(1,"x");
      yes(anti.contains("Integral")&&session.curveCount()==4,"antiderivative plots via Android engine");
      String before=session.graph().saveState();
      try{session.symbolic(0,"sin(");throw new AssertionError("bad polynomial accepted");}
      catch(RuntimeException expected){yes(true,"bad symbolic source rejected");}
      yes(before.equals(session.graph().saveState()),"failed symbolic action is transactional");
      try{session.symbolic(4,"sin(x)");throw new AssertionError("DEG elementary derivative accepted");}
      catch(IllegalArgumentException expected){yes(true,"Android RAD-only rule");}
      yes(before.equals(session.graph().saveState()),"failed RAD-only action does not change graph");
      AdvancedStudioParityWorkflow symbolic=new AdvancedStudioParityWorkflow(session,AdvancedStudioParityWorkflow.Stage.SYMBOLIC_MENU);
      symbolic.press("EXE");yes(symbolic.stage()==AdvancedStudioParityWorkflow.Stage.SYMBOLIC_INPUT,"Symbolic edits on calculator LCD");
      symbolic.press("AC");for(String k:new String[]{"sin"})symbolic.press(k);
      symbolic.press("EXE");yes(symbolic.stage()==AdvancedStudioParityWorkflow.Stage.SYMBOLIC_INPUT,"invalid symbolic edit stays in editor");
      yes(!symbolic.error().isEmpty(),"symbolic failure message remains visible");
      DesktopModel cw=new DesktopModel();cw.switchCalculatorProfile(CalculatorProfile.CW);
      try{new AdvancedStudioGraphSession(cw,slots);throw new AssertionError("CW accessed Advanced");}
      catch(IllegalArgumentException good){yes(true,"CW isolation");}
      System.out.println("PASS: "+n+" ArcMath v4.26.1 Android Advanced Graph Gallery/Symbolic/Files assertions");
    }finally{
      Files.deleteIfExists(slots);Files.deleteIfExists(dir);
    }
  }
  static class PropertiesWriter {
    static void corrupt(Path p)throws Exception{
      java.util.Properties x=new java.util.Properties();x.setProperty("slot0","broken-base64");
      try(java.io.OutputStream o=Files.newOutputStream(p)){x.store(o,"test");}
    }
  }
}
