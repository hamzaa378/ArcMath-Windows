package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.PhysicalLcdParityAudit.cwRange;

public class PhysicalTablePrecisionAudit {
    static BigDecimal d(String s){return new BigDecimal(s);}
    static void eq(String expected,BigDecimal actual){demand(actual!=null&&d(expected).compareTo(actual)==0,"expected "+expected+" got "+actual);}
    static NumberTable data(SwingLauncher a){return hw(a).androidFlow().numberTable();}
    static void cell(SwingLauncher a,int r,int c,String expected){eq(expected,d(data(a).value(r,c)));}
    static void run(){
        test("CW range with distinct 21-digit x values no longer collapses to same x",()->{
            var a=cw("Table");a.model().defineFunction(true,"x-100000000000000000000");hw(a).synchronizeDefinedFunctions(true);
            cwRange(a,"100000000000000000000","100000000000000000002","1");
            demand(data(a).rows()==3,"range count: "+data(a).rows());
            cell(a,0,0,"100000000000000000000");cell(a,1,0,"100000000000000000001");cell(a,2,0,"100000000000000000002");
            cell(a,0,1,"0");cell(a,1,1,"1");cell(a,2,1,"2");
            eq("100000000000000000002",a.model().variable("x").decimalValue());
            hw(a).touchTableCell(2,0);cap(a,"EXE");
            cell(a,2,0,"100000000000000000002");
            cap(a,"EXE");cell(a,3,0,"100000000000000000003");cell(a,3,1,"3");
        });
        test("CW manually entered x, plus-step, and output VARIABLE store retain full precision",()->{
            var a=cw("Table");a.model().defineFunction(true,"x+1");hw(a).synchronizeDefinedFunctions(true);
            sequence(a,"EXE","100000000000000000001");cell(a,0,1,"100000000000000000002");
            cap(a,"EXE");cell(a,1,0,"100000000000000000002");cell(a,1,1,"100000000000000000003");
            hw(a).touchTableCell(1,1);cap(a,"VARIABLE","OK","OK");
            eq("100000000000000000003",a.model().variable("A").decimalValue());
            a.model().defineFunction(true,"x-100000000000000000000");hw(a).synchronizeDefinedFunctions(true);
            cell(a,0,1,"1");cell(a,1,1,"2");
        });
        test("CW range count is exact just below an integer number of steps",()->{
            var a=cw("Table");a.model().defineFunction(true,"x");hw(a).synchronizeDefinedFunctions(true);
            cwRange(a,"0","0.99999999999999999999999","1");
            demand(data(a).rows()==1,"rounded-up range row count "+data(a).rows());
            eq("0.99999999999999999999999",a.model().variable("x").decimalValue());
        });
        test("ES accepts its valid decimal table range and equation cancellation stays zero",()->{
            var a=es(6);cap(a,"ALPHA",")","=");
            sequence(a,"=","100000000000000","100000000000002","1");
            demand(data(a).rows()==3,"ES rows");
            cell(a,0,1,"100000000000000");cell(a,1,1,"100000000000001");cell(a,2,1,"100000000000002");
            eq("100000000000002",a.model().variable("x").decimalValue());
        });
        test("Exact table range and data survive state save/reload and profile isolation",()->{
            var a=cw("Table");a.model().defineFunction(true,"x-100000000000000000000");hw(a).synchronizeDefinedFunctions(true);
            cwRange(a,"100000000000000000000","100000000000000000002","1");
            Path path=Files.createTempFile("arcmath-table-decimal",".properties");
            try{
                new DesktopStateStore(path).save(a.model());
                var m=new DesktopModel();demand(new DesktopStateStore(path).load(m),"load");
                eq("100000000000000000002",m.exactTableRange()[1]);eq("100000000000000000001",d(m.storedNumberTable.value(1,0)));
                m.switchCalculatorProfile(CalculatorProfile.ES);eq("5",m.exactTableRange()[1]);
                m.switchCalculatorProfile(CalculatorProfile.CW);eq("100000000000000000002",m.exactTableRange()[1]);
            }finally{Files.deleteIfExists(path);}
        });
    }
    static void property(){
        Random r=new Random(426231254);int checks=0;
        for(int n=0;n<600;n++){
            BigDecimal step=BigDecimal.valueOf(1+r.nextInt(100)).scaleByPowerOfTen(r.nextInt(51)-25);
            BigDecimal start=BigDecimal.valueOf(r.nextInt(1000000)).scaleByPowerOfTen(r.nextInt(51)-25);
            int count=1+r.nextInt(45);
            BigDecimal end=start.add(step.multiply(BigDecimal.valueOf(count-1))).add(step.divide(BigDecimal.TEN));
            var values=TableRange.decimalValues(start,end,step,45,false);
            demand(values.length==count,"count");
            for(int i=0;i<count;i++){demand(values[i].compareTo(start.add(step.multiply(BigDecimal.valueOf(i))))==0,"value");checks++;}
            if(count==45){
                try{TableRange.decimalValues(start,start.add(step.multiply(BigDecimal.valueOf(45))),step,45,false);throw new AssertionError("over-capacity accepted");}
                catch(IllegalArgumentException ok){}
            }
        }
        System.out.println("PASS exact decimal table ranges=600; values="+checks);
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(PhysicalTablePrecisionAudit::run);property();
        System.out.println("Physical table precision "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
    }
}
