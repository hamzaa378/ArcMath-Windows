package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.Properties;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;

public final class ScientificDeviceMemoryAudit {
    static void put(DesktopModel m,String value){
        m.setInput(value);m.evaluate();m.storeVariable("A",m.answer());
    }
    static void is(DesktopModel m,double value,String info){
        demand(m.variable("A").re==value&&m.answer().re==value,info+" variable and Ans");
    }
    static void run() {
        test("CW settings/data reset from STAT returns HOME and discards old editor",()->{
            var a=ModeInputOutputAudit.cw("Statistics");cap(a,"EXE","7","EXE");
            cap(a,"SETTINGS");ModeInputOutputAudit.row(a,2);ModeInputOutputAudit.row(a,0);ModeInputOutputAudit.row(a,1);
            demand(a.physicalFace().overlayTitle()!=null&&a.physicalFace().overlayTitle().startsWith("HOME"),"reset returns Home");
            ModeInputOutputAudit.mode(a,1);cap(a,"EXE");
            demand(a.hardwareSession().statisticsTable().value(0,0)==null,"old observations cleared");
        });
        test("Independent ES/CW/Advanced registers and settings survive commercial switches",()->{
            var m=new DesktopModel();put(m,"17");m.setAngle(Expression.Angle.RAD);m.setFormat(DisplayFormat.Mode.FIX,2);
            m.storedMatrices.put("MatA",new double[][]{{17,2},{3,4}});m.storedVectors.put("VctA",new double[]{17,2});
            m.setStatFrequencyDefault(true);m.tableType=NumberTable.F_ONLY;m.selectInputOutput(2);
            m.switchCalculatorProfile(CalculatorProfile.CW);
            is(m,0,"fresh CW");demand(m.angle()==Expression.Angle.DEG&&m.format().mode()==DisplayFormat.Mode.NORM1,"default CW setting");
            demand(m.storedMatrices.isEmpty()&&m.storedVectors.isEmpty()&&!m.statFrequencyDefault(),"fresh CW bank");
            put(m,"23");m.setAngle(Expression.Angle.GRAD);m.setFormat(DisplayFormat.Mode.SCI,4);m.selectInputOutput(1);
            m.storedMatrices.put("MatA",new double[][]{{23,2},{3,4}});
            m.storedVectors.put("VctA",new double[]{23,2});
            m.switchCalculatorProfile(CalculatorProfile.ENHANCED);is(m,0,"fresh Advanced");put(m,"31");
            m.setEnhancedTableLimit(250);m.setEnhancedLcdFontChoice(2);
            m.switchCalculatorProfile(CalculatorProfile.DJ_120D);
            m.switchCalculatorProfile(CalculatorProfile.ES);is(m,17,"return ES");
            demand(m.angle()==Expression.Angle.RAD&&m.format().mode()==DisplayFormat.Mode.FIX&&m.inputOutputChoice()==2,"ES settings retained");
            demand(m.storedMatrices.get("MatA")[0][0]==17&&m.storedVectors.get("VctA")[0]==17&&m.statFrequencyDefault(),"ES bank retained");
            m.switchCalculatorProfile(CalculatorProfile.CW);is(m,23,"return CW");
            demand(m.angle()==Expression.Angle.GRAD&&m.format().mode()==DisplayFormat.Mode.SCI&&m.inputOutputChoice()==1,"CW settings retained");
            demand(m.storedMatrices.get("MatA")[0][0]==23&&m.storedVectors.get("VctA")[0]==23&&!m.statFrequencyDefault(),"CW bank retained");
            m.switchCalculatorProfile(CalculatorProfile.ENHANCED);is(m,31,"return Advanced");
            demand(m.enhancedTableLimit()==250&&m.enhancedLcdFontChoice()==2,"Advanced settings retained");
        });
        test("CW Reset scopes preserve contrast/auto-off and never reset another device",()->{
            var m=new DesktopModel();put(m,"17");m.selectInputOutput(2);
            m.switchCalculatorProfile(CalculatorProfile.CW);put(m,"23");m.selectInputOutput(1);
            m.setCwContrast(7);m.setAutoPowerOffMinutes(60);m.setAngle(Expression.Angle.RAD);
            m.defineFunction(true,"x+1");m.storedMatrices.put("MatA",new double[][]{{1,2},{3,4}});m.distributionParameterMemory.put("x","5");
            m.reset(0);
            is(m,23,"Settings & Data leaves scalar memory");
            demand(m.inputOutputChoice()==0&&m.angle()==Expression.Angle.DEG,"settings defaults");
            demand(m.cwContrast()==7&&m.autoPowerOffMinutes()==60,"physical system settings exempt");
            demand(m.storedMatrices.isEmpty()&&m.distributionParameterMemory.isEmpty()&&m.tableF.isBlank(),"settings reset clears other data");
            m.storedMatrices.put("MatA",new double[][]{{1,2},{3,4}});m.setAngle(Expression.Angle.RAD);
            m.reset(1);is(m,0,"Variable Memory");
            demand(m.angle()==Expression.Angle.RAD&&m.storedMatrices.containsKey("MatA"),"Variable Memory retains setup and other data");
            put(m,"9");m.reset(2);is(m,0,"Initialize All");
            demand(m.angle()==Expression.Angle.DEG&&m.cwContrast()==7&&m.autoPowerOffMinutes()==60&&m.storedMatrices.isEmpty(),"Initialize All exemptions");
            m.switchCalculatorProfile(CalculatorProfile.ES);is(m,17,"ES unaffected");
            demand(m.inputOutputChoice()==2,"ES I/O setting unaffected");
        });
        test("Independent device data round-trips while last active profile is commercial",()->{
            Path dir;
            try{dir=Files.createTempDirectory("arcmath-scoped-state");}catch(Exception e){throw new RuntimeException(e);}
            try{
                var file=dir.resolve("state.properties");var store=new DesktopStateStore(file);var m=new DesktopModel();
                put(m,"17");m.setStatFrequencyDefault(true);m.setFormat(DisplayFormat.Mode.FIX,2);
                m.storedMatrices.put("MatA",new double[][]{{17,2},{3,4}});
                m.switchCalculatorProfile(CalculatorProfile.CW);put(m,"100000000000000000001");m.setAutoPowerOffMinutes(60);
                m.storedMatrices.put("MatA",new double[][]{{23,2},{3,4}});
                m.switchCalculatorProfile(CalculatorProfile.ENHANCED);put(m,"31");m.setEnhancedTableLimit(250);m.setEnhancedTableVisibleRows(8);
                m.switchCalculatorProfile(CalculatorProfile.MJ_12D);store.save(m);
                var restored=new DesktopModel();demand(store.load(restored),"load");
                demand(restored.calculatorProfile()==CalculatorProfile.MJ_12D,"active commercial profile");
                restored.switchCalculatorProfile(CalculatorProfile.CW);
                demand(restored.answer().decimalValue().compareTo(new BigDecimal("100000000000000000001"))==0,"exact CW Ans persisted");
                demand(restored.variable("A").decimalValue().compareTo(new BigDecimal("100000000000000000001"))==0,"exact CW A persisted");
                demand(restored.autoPowerOffMinutes()==60&&restored.storedMatrices.get("MatA")[0][0]==23,"CW setup/matrix");
                restored.switchCalculatorProfile(CalculatorProfile.ES);is(restored,17,"ES reload");
                demand(restored.statFrequencyDefault()&&restored.format().mode()==DisplayFormat.Mode.FIX&&restored.storedMatrices.get("MatA")[0][0]==17,"ES setup/matrix");
                restored.switchCalculatorProfile(CalculatorProfile.ENHANCED);is(restored,31,"Advanced reload");
                demand(restored.enhancedTableLimit()==250&&restored.enhancedTableVisibleRows()==8,"inactive Advanced prefs persisted");
            }catch(Exception ex){throw new RuntimeException(ex);}finally{try{Files.deleteIfExists(dir.resolve("state.properties"));Files.deleteIfExists(dir);}catch(Exception ignored){}}
        });
        test("Legacy global bank migrates once without losing previously accessible memory",()->{
            Path file;
            try{file=Files.createTempFile("arcmath-legacy-state",".properties");}catch(Exception e){throw new RuntimeException(e);}
            try{
                Files.writeString(file,"schema=1\nprofile=CW\nvar.a=42,0.0\nanswer=42,0.0\nangle=RAD\nformat=FIX\ndigits=3\n");
                var m=new DesktopModel();var store=new DesktopStateStore(file);demand(store.load(m),"legacy load");
                is(m,42,"legacy CW");
                m.switchCalculatorProfile(CalculatorProfile.ES);is(m,42,"legacy ES accessible");
                put(m,"17");store.save(m);
                var reload=new DesktopModel();store.load(reload);is(reload,17,"scoped ES");
                reload.switchCalculatorProfile(CalculatorProfile.CW);is(reload,42,"scoped CW");
                demand(reload.angle()==Expression.Angle.RAD&&reload.format().mode()==DisplayFormat.Mode.FIX,"legacy setup migrated");
            }catch(Exception ex){throw new RuntimeException(ex);}finally{try{Files.deleteIfExists(file);}catch(Exception ignored){}}
        });
        test("CW spreadsheet VARIABLE always displays independent Norm 1",()->{
            var a=ModeInputOutputAudit.cw("Spreadsheet");
            a.model().setFormat(DisplayFormat.Mode.FIX,2);
            a.model().storeVariable("A",Complex.real(0.0012345));
            cap(a,"VARIABLE");
            demand(a.hardwareSession().view().lines[0].contains("1.2345E-03"),"Norm 1 list: "+a.hardwareSession().view().lines[0]);
        });
        test("Physical STAT overflow uses Math ERROR screen and dismisses back to data",()->{
            var a=ModeInputOutputAudit.cw("Statistics");cap(a,"EXE");
            a.hardwareSession().statisticsTable().set(0,0,1e60);
            a.hardwareSession().statisticsTable().set(1,0,1e60);
            cap(a,"EXE","EXE");
            demand(a.hardwareSession().view().title.equals("Math ERROR")&&a.hardwareSession().view().footer.equals("stat-error"),"range error instead of exponent > 99");
            cap(a,"BACK");
            demand(a.hardwareSession().view().grid!=null&&a.hardwareSession().statisticsTable().value(0,0)==1e60,"data retained");
        });
    }
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(ScientificDeviceMemoryAudit::run);
        System.out.println("Scientific memory "+passed+"/"+(passed+failures.size()));
        System.exit(failures.isEmpty()?0:1);
    }
}
