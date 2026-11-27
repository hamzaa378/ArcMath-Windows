package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.util.*;

/** New manual-derived and edge-case oracles. No inherited test is changed. */
public final class HF7DeepFunctionalityTest {
    static int n;
    static void ok(boolean b,String label){n++;if(!b)throw new AssertionError(label);}
    static void near(double a,double b,String label){ok(Math.abs(a-b)<1e-8,label+": "+a+" expected "+b);}
    static void keys(ScalarWorkflow s,String...keys){for(String k:keys)s.press(k);}
    static void keys(AndroidModeFlow s,String...keys){for(String k:keys)s.press(k);}
    static ScalarWorkflow workflow(DesktopModel m,String expr,boolean solve){m.setInput(expr);return new ScalarWorkflow(m,solve);}
    static void prompt(ScalarWorkflow w,String name){ok(w.screen()==ScalarWorkflow.Screen.ENTRY&&w.fullText().contains("\n"+name+" = "),"expected prompt "+name+" got "+w.fullText());}
    static void answer(DesktopModel m,ScalarWorkflow w,double value){ok(w.screen()==ScalarWorkflow.Screen.RESULT,"result screen "+w.notice());near(m.answer().re,value,"Ans");}
    static void reject(Runnable r,String label){boolean fail=false;try{r.run();}catch(RuntimeException e){fail=true;}ok(fail,label);}
    public static void main(String[] args){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ES);
        ScalarWorkflow w=workflow(m,"3A+B",false);prompt(w,"A");keys(w,"5","=");prompt(w,"B");keys(w,"1","0","=");answer(m,w,25);
        near(m.variable("a").re,5,"A saved");near(m.variable("b").re,10,"B saved");
        keys(w,"CALC");prompt(w,"A");keys(w,"7","=","2","0","=");answer(m,w,41);
        w=workflow(m,"A=B+C",false);prompt(w,"B");keys(w,"4","=");prompt(w,"C");keys(w,"6","=");answer(m,w,10);near(m.variable("a").re,10,"assignment stored");
        w=workflow(m,"X+Y:X(X+Y)",false);keys(w,"2","=","3","=");answer(m,w,5);keys(w,"=");answer(m,w,10);
        w=workflow(m,"A=B+1:A*2:ans+3",false);prompt(w,"B");keys(w,"5","=");answer(m,w,6);keys(w,"=");answer(m,w,12);keys(w,"=");answer(m,w,15);
        w=workflow(m,"2AX+3BY+C",false);prompt(w,"A");keys(w,"2","=");prompt(w,"X");keys(w,"3","=");prompt(w,"B");keys(w,"4","=");prompt(w,"Y");keys(w,"5","=");prompt(w,"C");keys(w,"6","=");answer(m,w,78);
        w=workflow(m,"sin(A)+1E-3+M",false);prompt(w,"A");keys(w,"3","0","=");prompt(w,"M");keys(w,"2","=");answer(m,w,2.501);
        m.storeVariable("a",Complex.real(1.234567890123));m.setFormat(DisplayFormat.Mode.FIX,2);
        w=workflow(m,"A",false);keys(w,"=");answer(m,w,1.234567890123);near(m.variable("a").re,1.234567890123,"untouched prompt retains full precision");m.setFormat(DisplayFormat.Mode.NORM1,0);
        w=workflow(m,"A+B",false);keys(w,"9","=","AC");ok(w.isClosed(),"AC cancels prompt");near(m.variable("a").re,1.234567890123,"cancel retains register");
        w=workflow(m,"A/0",false);double oldAns=m.answer().re;keys(w,"8","=");ok(w.screen()==ScalarWorkflow.Screen.ENTRY&&!w.notice().isEmpty(),"invalid calculation stays editable");near(m.answer().re,oldAns,"failed calc retains Ans");near(m.variable("a").re,1.234567890123,"failed calc retains A");
        w=workflow(m,"Y=AX^2+B",true);prompt(w,"Y");keys(w,"0","=");prompt(w,"A");keys(w,"1","=");prompt(w,"B");keys(w,"(-)","2","=");prompt(w,"X");keys(w,"1","=","=");answer(m,w,Math.sqrt(2));near(m.variable("x").re,Math.sqrt(2),"X solved");ok(w.fullText().contains("L-R"),"residual display");
        w=workflow(m,"Y=X+5,Y",true);prompt(w,"X");keys(w,"2","=");prompt(w,"Y");keys(w,"0","=","=");answer(m,w,7);near(m.variable("y").re,7,"explicit target");
        w=workflow(m,"M+2=7,M",true);prompt(w,"M");keys(w,"0","=","=");answer(m,w,5);near(m.variable("m").re,5,"M alias stored");
        w=workflow(m,"A+1",true);ok(w.notice().contains("Variable ERROR"),"missing target rejected");
        m.setInput("x");m.press("ALPHA");m.press("CALC");ok(m.input().equals("x="),"physical ALPHA CALC equality");
        m.selectMode("CMPLX");w=workflow(m,"A+Bi",false);keys(w,"3","=","4","=");answer(m,w,3);near(m.answer().im,4,"complex variable prompt");
        Map<String,double[][]> matrices=new HashMap<>();matrices.put("MatA",new double[][]{{1,2},{3,4}});matrices.put("MatB",new double[][]{{1,0,2},{0,1,3}});
        Map<String,double[]> vectors=new HashMap<>();vectors.put("VctA",new double[]{1,2});vectors.put("VctB",new double[]{3,4});vectors.put("VctC",new double[]{1,2,3});
        java.util.function.ToDoubleFunction<String> scalar=s->Expression.eval(s,Expression.Angle.DEG,m.variables()).re;
        java.util.function.Function<String,Object> mat=s->PhysicalRegisterExpression.evaluate(s,true,matrices,vectors,scalar),vec=s->PhysicalRegisterExpression.evaluate(s,false,matrices,vectors,scalar);
        ok(Arrays.deepEquals((double[][])mat.apply("2MatA"),new double[][]{{2,4},{6,8}}),"implicit matrix scalar multiplication");
        ok(Arrays.deepEquals((double[][])mat.apply("MatA*MatB"),new double[][]{{1,2,8},{3,4,18}}),"rectangular product");
        near(((Number)mat.apply("det(MatA)+sqrt(4)")).doubleValue(),0,"composed determinant/scalar function");
        reject(()->mat.apply("sqrt(MatA)"),"invalid scalar function on matrix");reject(()->mat.apply("MatA+MatB"),"dimension mismatch");
        ok(Arrays.equals((double[])vec.apply("VctA*VctB"),new double[]{0,0,-2}),"2D cross gives 3D vector");
        near(((Number)vec.apply("VctA·VctB")).doubleValue(),11,"dot product");
        near(((Number)vec.apply("2*VctA·VctB")).doubleValue(),22,"dot precedence");
        near(((Number)vec.apply("acos((VctA·VctB)/(Abs(VctA)Abs(VctB)))")).doubleValue(),10.304846468766,"manual vector angle");
        reject(()->vec.apply("VctA·VctC"),"mismatched dot dimensions");reject(()->vec.apply("VctA/0"),"division by zero");
        near(((Number)vec.apply("Abs(VctC)")).doubleValue(),Math.sqrt(14),"3D magnitude");
        m.selectMode("MATRIX");m.storedMatrices.put("MatA",new double[][]{{1,2},{3,4}});AndroidModeFlow f=new AndroidModeFlow(m);
        // Leave the mode-entry selector, then insert MatA using the real SHIFT+4 menu.
        keys(f,"BACK");m.press("SHIFT");keys(f,"4","3");ok(f.fullText().contains("MatA│"),"register menu insertion");
        keys(f,"LEFT");ok(f.fullText().contains("│MatA"),"LEFT skips entire register");keys(f,"RIGHT");ok(f.fullText().contains("MatA│"),"RIGHT skips entire register");keys(f,"DEL");ok(!f.fullText().contains("MatA"),"DEL removes entire token");
        m.press("SHIFT");keys(f,"4","7");m.press("SHIFT");keys(f,"4","3", ")","=");near(m.answer().re,-2,"physical determinant");
        keys(f,"×","2","=");near(m.answer().re,-4,"scalar result Ans chaining");
        System.out.println("PASS: "+n+" HF7 deeper physical functionality assertions");
    }
}
