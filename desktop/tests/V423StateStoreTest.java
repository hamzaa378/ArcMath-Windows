package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.nio.file.*;

/** Cross-process persistence scenarios, including user-profile data isolation. */
public final class V423StateStoreTest {
    static int assertions;
    static void ok(boolean value,String reason){assertions++;if(!value)throw new AssertionError(reason);}
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("novacalc-v423-state-");
        Path file=dir.resolve("desktop.properties");
        try{
            DesktopStateStore store=new DesktopStateStore(file);
            DesktopModel old=new DesktopModel();
            old.switchCalculatorProfile(CalculatorProfile.ENHANCED);
            old.setEnhancedTableLimit(250);
            old.setAngle(Expression.Angle.RAD);
            old.setFormat(DisplayFormat.Mode.FIX,9);
            old.setDecimalComma(true);
            old.setDigitSeparator(true);
            old.setMixedFractions(true);
            old.setComplexPolar(true);
            old.setInput("3+4i");old.evaluate();
            old.storeVariable("x",Complex.real(-7.25));
            old.storedMatrices.put("MatA",new double[][]{{1,2},{3,4}});
            old.storedVectors.put("VctB",new double[]{1,2,3});
            old.tableF="x^2";old.tableG="x+1";old.tableType=NumberTable.BOTH;
            old.storedNumberTable=new NumberTable(new String[][]{{"1","1","2"},{"2","4","3"}},NumberTable.BOTH);
            store.save(old);
            ok(Files.size(file)>0,"State persisted to user-owned file");
            DesktopModel restored=new DesktopModel();
            ok(store.load(restored),"State loaded");
            ok(restored.calculatorProfile()==CalculatorProfile.ENHANCED,"Enhanced profile persisted");
            ok(restored.enhancedTableLimit()==250,"Enhanced row cap persisted");
            ok(restored.angle()==Expression.Angle.RAD,"RAD persisted");
            ok(restored.format().mode()==DisplayFormat.Mode.FIX&&restored.format().digits()==9,"FIX9 persisted");
            ok(restored.format().decimalComma()&&restored.format().digitSeparator(),"Decimal preferences persisted");
            ok(restored.mixedFractions()&&restored.complexPolar(),"Output style persisted");
            ok(restored.variable("x").re==-7.25,"Memory X persisted");
            ok(restored.answer().re==3&&restored.answer().im==4,"Complex Ans persisted");
            ok(restored.storedMatrices.get("MatA")[1][0]==3,"Matrix A contents persisted");
            ok(restored.storedVectors.get("VctB")[2]==3,"Vector B contents persisted");
            ok("x^2".equals(restored.tableF)&&"x+1".equals(restored.tableG),"Table functions persisted");
            ok(restored.storedNumberTable.rows()==2&&"4".equals(restored.storedNumberTable.value(1,1)),"Table rows persisted");
            restored.switchCalculatorProfile(CalculatorProfile.CW);
            ok(restored.tableLimit(NumberTable.BOTH)<250,"CW physical Table limit unaffected by Enhanced preferences");
            ok(restored.history().isEmpty(),"History not falsely saved across sessions");
            Path missing=dir.resolve("not-here.properties");
            ok(!new DesktopStateStore(missing).load(new DesktopModel()),"Missing file creates clean startup");
            Files.writeString(file,"schema=3\n");
            boolean blocked=false;
            try{store.load(new DesktopModel());}catch(java.io.IOException error){blocked=true;}
            ok(blocked,"Future state schema rejected safely");
        }finally{
            try(var files=Files.list(dir)){for(Path f:(Iterable<Path>)files::iterator)Files.deleteIfExists(f);}
            Files.deleteIfExists(dir);
        }
        System.out.println("PASS: "+assertions+" v4.23 user-state, registers, formatting, table, validation and profile checks");
    }
}
