package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class RealModeIsolationAudit {
 static void evaluate(SwingLauncher app,String input,boolean cw){
   cap(app,"AC");app.model().setInput(input);cap(app,cw?"EXE":"=");
 }
 static void run(){
   for(boolean cw:new boolean[]{false,true})test((cw?"CW":"ES")+" real calculation app excludes complex intermediate / stored values",()->{
     var a=cw?ModeInputOutputAudit.cw("Calculate"):ModeInputOutputAudit.es(0);
     evaluate(a,"7",cw);a.model().storeVariable("A",new Complex(3,4));
     for(String expression:new String[]{"sqrt(-1)","sqrt(-1)^2","A*conj(A)","sqrt(-1e-30)","1∠0"}){
       evaluate(a,expression,cw);
       demand(a.model().errorState()!=null&&a.model().errorState().label().equals("Math ERROR"),"real-only must reject "+expression+": "+a.model().fullResult());
       demand(a.model().answer().re==7&&a.model().answer().im==0,"error preserves Ans");
     }
     evaluate(a,"asin(0.5)",cw);demand(Math.abs(a.model().answer().re-30)<1e-9&&a.model().answer().im==0,"real arcsin remains supported");
     evaluate(a,"sqrt(4)+3",cw);demand(a.model().answer().re==5,"real math unaffected");
     if(cw)ModeInputOutputAudit.mode(a,java.util.Arrays.asList(a.model().modes()).indexOf("Complex"));else cap(a,"MODE","2");
     evaluate(a,"(1+i)^2+(1-i)^2",cw);demand(a.model().answer().abs()<1e-12,"documented complex workflow");
     evaluate(a,"sqrt(-1)",cw);demand(a.model().answer().im==1,"complex mode accepts imaginary result");
   });
   test("CW registered functions and statistics real-only expression contexts",()->{
     var a=ModeInputOutputAudit.cw("Calculate");a.model().defineFunction(true,"sqrt(-1)^2");
     evaluate(a,"f(3)",true);demand(a.model().errorState()!=null,"registered function cannot smuggle a nonreal intermediate");
     cap(a,"AC");ModeInputOutputAudit.mode(a,java.util.Arrays.asList(a.model().modes()).indexOf("Statistics"));
     cap(a,"EXE");cap(a,"5","+");a.model().storeVariable("A",new Complex(1,2));
     cap(a,"VARIABLE","RIGHT","EXE","EXE");
     demand(a.hardwareSession().statisticsTable().value(0,0)==null,"invalid complex observation not stored");
   });
   test("Advanced ordinary shared AST retains complex computation ability",()->{
     var a=ModeInputOutputAudit.es(0);a.model().switchCalculatorProfile(CalculatorProfile.ENHANCED);a.model().selectMode("Calculate");
     a.model().setInput("sqrt(-1)^2");a.model().evaluate();demand(Math.abs(a.model().answer().re+1)<1e-12,"Advanced math remains complex-capable");
   });
 }
 public static void main(String[] args)throws Exception{
   SwingUtilities.invokeAndWait(RealModeIsolationAudit::run);
   System.out.println("REAL MODE "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
