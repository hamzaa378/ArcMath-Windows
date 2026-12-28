package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.math.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;

public class PhysicalSpreadsheetPrecisionAudit {
    static BigDecimal d(String s){return new BigDecimal(s);}
    static void eq(String expected,Complex actual){
        BigDecimal value=actual.decimalValue()!=null?actual.decimalValue():BigDecimal.valueOf(actual.re);
        demand(d(expected).compareTo(value)==0,"expected "+expected+" got "+value);
    }
    static void value(SheetMath s,String a,String v){eq(v,s.displayedValue(a));}
    static void run(){
        test("CW recalculation uses one coherent random cell value for all dependents",()->{
            SheetMath s=new SheetMath();s.put("A1","=rand");s.put("A2","=A1");s.put("A3","=A2-A1");
            for(int i=0;i<32;i++){
                s.recalculate();
                demand(s.displayed("A1")==s.displayed("A2"),"inconsistent repeated reference");
                value(s,"A3","0");
            }
        });
        test("Auto Calc Off new formulas read the previous calculated cell, not a silent recalculation",()->{
            SheetMath s=new SheetMath();s.put("A1","1");s.put("B1","=2A1");s.setAutoCalc(false);
            s.put("A1","3");s.put("C1","=B1+1");
            value(s,"B1","2");value(s,"C1","3");
            s.recalculate();value(s,"B1","6");value(s,"C1","7");
        });
        test("Original CW constant rounding to ten significant digits uses decimal ties",()->{
            SheetMath s=new SheetMath();
            s.put("A1","12345678915");value(s,"A1","12345678920");
            s.put("A2","1000000000.499999999999");value(s,"A2","1000000000");
            s.put("A3","1000000000.5");value(s,"A3","1000000001");
        });
        test("CW formula chain retains invisible decimal digits between cells",()->{
            SheetMath s=new SheetMath();s.put("A1","1e20");s.put("B1","=A1+1");s.put("B2","=B1-A1");
            value(s,"B1","100000000000000000001");value(s,"B2","1");
            s.put("C1","=B1+1");s.put("C2","=B1+2");s.put("C3","=Min(C1:C2)");s.put("C4","=Max(C1:C2)");s.put("C5","=Mean(C1:C2)");
            value(s,"C3","100000000000000000002");value(s,"C4","100000000000000000003");value(s,"C5","100000000000000000002.5");
        });
        test("CW range sum cancellation, overflow isolation and ten-digit constants",()->{
            SheetMath s=new SheetMath();s.put("A1","1e20");s.put("A2","1");s.put("A3","-1e20");
            s.put("B1","=Sum(A1:A3)");value(s,"B1","1");
            s.put("D1","9e99");s.put("D2","=D1*10");
            try{s.displayedValue("D2");throw new AssertionError("overflow accepted");}catch(IllegalArgumentException expected){}
            value(s,"D1","9e99");value(s,"B1","1");
        });
        test("Auto Calc Off keeps full cached formula results until Recalculate",()->{
            SheetMath s=new SheetMath();s.put("A1","1e20");s.put("B1","=A1+1");s.put("C1","=B1-A1");
            s.setAutoCalc(false);s.put("A1","2e20");
            value(s,"B1","100000000000000000001");value(s,"C1","1");
            s.recalculate();value(s,"B1","200000000000000000001");value(s,"C1","1");
        });
        test("CW formula input and VARIABLE storage use the actual cached value",()->{
            var a=cw("Spreadsheet");var s=hw(a).androidFlow().sheet();
            sequence(a,"EXE","100000000000000000000");
            cap(a,"UP","RIGHT","SHIFT","(","SHIFT","4","1","+","1","EXE");
            value(s,"B1","100000000000000000001");
            cap(a,"UP","VARIABLE","OK","OK");eq("100000000000000000001",a.model().variable("A"));
            cap(a,"DOWN","SHIFT","(","SHIFT","5","1","−","SHIFT","4","1","EXE");
            value(s,"B2","1");
        });
        test("CW fill value rounds only the confirmed constant; fill formula retains precision",()->{
            SheetMath s=new SheetMath();s.put("A1","1e20");s.put("A2","2e20");
            s.fillFormula("A1+1","B1","B2");
            value(s,"B1","100000000000000000001");value(s,"B2","200000000000000000001");
            s.fillValue("B1","C1","C2");
            value(s,"C1","1e20");value(s,"C2","2e20");
        });
    }
    static void property(){
        Random r=new Random(426231255);int checks=0;
        for(int i=0;i<400;i++){
            int exponent=16+r.nextInt(5),a=1+r.nextInt(9),b=1+r.nextInt(999);
            BigDecimal base=BigDecimal.valueOf(a).scaleByPowerOfTen(exponent);
            {
                SheetMath s=new SheetMath();s.put("A1",base.toString());s.put("A2",Integer.toString(b));
                s.put("B1","=A1+A2");s.put("B2","=B1-A1");s.put("B3","=B1+A2");
                value(s,"B1",base.add(BigDecimal.valueOf(b)).toString());value(s,"B2",Integer.toString(b));
                value(s,"B3",base.add(BigDecimal.valueOf(2L*b)).toString());checks+=3;
            }
        }
        System.out.println("PASS independent spreadsheet decimal chains=400; values="+checks);
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(PhysicalSpreadsheetPrecisionAudit::run);property();
        System.out.println("Physical spreadsheet precision "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
    }
}
