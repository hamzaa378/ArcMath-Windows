package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.util.*;
import java.math.BigDecimal;

/** Literal CW manual examples, physical navigation, and commercial replay boundaries. */
public final class HF8PhysicalWorkflowTest {
    static int checks;
    static void ok(boolean x,String message){checks++;if(!x)throw new AssertionError(message);}
    static void near(double a,double b,String m){ok(Math.abs(a-b)<1e-8,m+": "+a+" != "+b);}
    static void keys(AndroidModeFlow f,String...keys){for(String k:keys)f.press(k);}
    static void pick(AndroidModeFlow f,int i){keys(f,"MENU_PICK:"+i);}
    static void cat(AndroidModeFlow f,int reg){keys(f,"CATALOG","EXE");pick(f,reg);}
    static void cmd(AndroidModeFlow f,int i){keys(f,"CATALOG","EXE","MENU_PICK:5");pick(f,i);}
    static AndroidModeFlow flow(DesktopModel m,String mode){m.selectMode(mode);return new AndroidModeFlow(m);}
    static void matrix(DesktopModel m,double[][] expected,String msg){ok(Arrays.deepEquals(m.storedMatrices.get("MatAns"),expected),msg);}
    static void vector(DesktopModel m,double[] expected,String msg){double[] got=m.storedVectors.get("VctAns");ok(got!=null&&got.length==expected.length,msg+" dimension");for(int i=0;i<expected.length;i++)near(got[i],expected[i],msg);}
    static void reject(Runnable f,String msg){boolean rejected=false;try{f.run();}catch(RuntimeException e){rejected=true;}ok(rejected,msg);}
    static void keys(CommercialCalculator c,String...keys){for(String k:keys)c.press(k);}
    static void num(BigDecimal a,int b,String msg){ok(a.compareTo(BigDecimal.valueOf(b))==0,msg+": "+a);}
    public static void main(String[] args){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);
        AndroidModeFlow f=flow(m,"Matrix");
        // Define MatA through the variable/editor workflow, not by bypassing the controller.
        keys(f,"VARIABLE","EXE","DOWN","DOWN","EXE","2","EXE","1","EXE","1","EXE","1","EXE");
        ok(Arrays.deepEquals(m.storedMatrices.get("MatA"),new double[][]{{2,1},{1,1}}),"MatA editor committed");
        m.storedMatrices.put("MatB",new double[][]{{2,-1},{-1,2}});
        m.storedMatrices.put("MatC",new double[][]{{1,0,-1},{0,-1,1}});
        m.storedMatrices.put("MatD",new double[][]{{4,0},{0,4}});
        keys(f,"BACK","CATALOG","RIGHT");ok(f.view().title.equals("Matrix"),"Catalog right opens Matrix");
        ok(f.view().lines.length==6,"four registers, answer, command submenu");
        keys(f,"EXE","×");cat(f,1);keys(f,"EXE");matrix(m,new double[][]{{3,0},{1,1}},"manual matrix product");
        ok(f.stage()==AndroidModeFlow.Stage.MATRIX_RESULT,"MatAns screen");
        keys(f,"+ ".trim());cat(f,3);keys(f,"EXE");matrix(m,new double[][]{{7,0},{1,5}},"MatAns continuation with MatD");
        keys(f,"AC");ok(f.fullText().contains("│")&&!f.fullText().contains("MatAns│"),"AC clears expression");
        cmd(f,5);keys(f,"2",")","+");cat(f,0);keys(f,"EXE");matrix(m,new double[][]{{3,1},{1,2}},"Identity plus MatA");
        keys(f,"EXE");ok(f.fullText().contains("Identity(2)+MatA"),"EXE restores previous expression");
        keys(f,"AC");cat(f,0);cmd(f,0);keys(f,"EXE");matrix(m,new double[][]{{5,3},{3,2}},"matrix square");
        keys(f,"AC");cat(f,0);cmd(f,1);keys(f,"EXE");matrix(m,new double[][]{{13,8},{8,5}},"matrix cube");
        keys(f,"AC");cat(f,0);cmd(f,2);keys(f,"EXE");matrix(m,new double[][]{{1,-1},{-1,2}},"matrix inverse");
        keys(f,"AC");cmd(f,3);cat(f,0);keys(f,")","EXE");near(m.answer().re,1,"determinant");
        keys(f,"×","2","EXE");near(m.answer().re,2,"scalar continuation");
        keys(f,"AC");cmd(f,4);cat(f,2);keys(f,")","EXE");matrix(m,new double[][]{{1,0},{0,-1},{-1,1}},"rectangular transpose");
        keys(f,"AC");cmd(f,5);keys(f,"5",")","EXE");ok(f.stage()==AndroidModeFlow.Stage.EXPRESSION&&!f.notice().isEmpty(),"bad identity stays editable");matrix(m,new double[][]{{1,0},{0,-1},{-1,1}},"bad identity preserves answer");
        keys(f,"AC");cat(f,0);keys(f,"LEFT");ok(f.fullText().contains("│MatA"),"CW token-aware LEFT");keys(f,"RIGHT","DEL");ok(!f.fullText().contains("MatA"),"CW register deletion");
        // Vector workflow and all four registers.
        f=flow(m,"Vector");m.storedVectors.put("VctA",new double[]{1,2});m.storedVectors.put("VctB",new double[]{3,4});m.storedVectors.put("VctC",new double[]{2,-1,2});m.storedVectors.put("VctD",new double[]{1,1});
        cat(f,0);keys(f,"+");cat(f,1);keys(f,"EXE");vector(m,new double[]{4,6},"manual vector sum");
        keys(f,"-");cat(f,3);keys(f,"EXE");vector(m,new double[]{3,5},"VctAns minus VctD");
        keys(f,"AC");cat(f,0);cmd(f,0);cat(f,1);keys(f,"EXE");near(m.answer().re,11,"manual dot");
        keys(f,"AC");cat(f,0);cmd(f,1);cat(f,1);keys(f,"EXE");vector(m,new double[]{0,0,-2},"manual cross");
        keys(f,"AC");cmd(f,2);cat(f,0);m.press("SHIFT");keys(f,")");cat(f,1);keys(f,")","EXE");near(m.answer().re,10.304846468766,"manual angle degrees");
        keys(f,"AC");cmd(f,3);cat(f,1);keys(f,")","EXE");vector(m,new double[]{0.6,0.8},"manual unit vector");
        keys(f,"AC","CATALOG","DOWN","DOWN","DOWN","EXE","EXE");cat(f,2);keys(f,")","EXE");near(m.answer().re,3,"absolute vector magnitude");
        keys(f,"AC");cat(f,0);keys(f,"+");cat(f,2);keys(f,"EXE");ok(!f.notice().isEmpty(),"mixed dimensions rejected");vector(m,new double[]{0.6,0.8},"invalid calculation preserves vector answer");
        java.util.function.ToDoubleFunction<String> scalar=s->Expression.eval(s,Expression.Angle.RAD,m.variables()).re;
        near(((Number)PhysicalRegisterExpression.evaluate("Angle(VctA,VctB)",false,m.storedMatrices,m.storedVectors,scalar,true)).doubleValue(),Math.toRadians(10.304846468766),"angle radians");
        reject(()->PhysicalRegisterExpression.evaluate("Identity(2)",true,m.storedMatrices,m.storedVectors,scalar,false),"CW-only identity unavailable in ES parser");
        reject(()->PhysicalRegisterExpression.evaluate("MatD",true,m.storedMatrices,m.storedVectors,scalar,false),"ES fourth register unavailable");
        for(CommercialCalculator.Model model:CommercialCalculator.Model.values()){
            CommercialCalculator c=new CommercialCalculator(model);
            keys(c,"AC","1","2","÷","3","=");num(c.value(),4,"original division");
            keys(c,"▼","▼","CORRECT","0","CORRECT");ok(c.error()&&c.reviewIndex()==-1&&c.totalRecordedSteps()==0,"manual: failed correction invalidates review");num(c.grandTotal(),4,"prior GT preserved");
            c.resetRearMemoryButton();keys(c,"1","2","÷","3","=","▼","▼","CORRECT","2","CORRECT","▼");num(c.value(),6,"retry corrected division");num(c.grandTotal(),6,"corrected GT");
            c.resetRearMemoryButton();keys(c,"9","√","▼","▼","CORRECT");ok(!c.correcting(),"root result is not editable operand");
            keys(c,"▲","CORRECT","1","6","CORRECT","▼");num(c.value(),4,"root corrected from 9 to 16");
            c.resetRearMemoryButton();keys(c,"1","2","0","MU","2","5","%","5","+","5","=");num(c.grandTotal(),170,"markup and independent total");
            keys(c,"▼","CORRECT","9","0","CORRECT");num(c.grandTotal(),130,"corrected markup followed by independent total");
        }
        System.out.println("PASS: "+checks+" HF8 physical workflow assertions");
    }
}
