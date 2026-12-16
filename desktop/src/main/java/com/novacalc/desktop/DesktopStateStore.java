package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.*;
import java.util.Properties;
import java.util.Locale;

/** Native desktop counterpart to Android's persistent calculator preferences.
 * User data stays in the user's own config directory, even with an all-users
 * Windows installer. No executable expressions are evaluated on load.
 * The original Android state/mathematical classes are not modified.
 */
public final class DesktopStateStore {
    private static final long MAX_CONFIG_BYTES=512*1024;
    private final Path file;
    public DesktopStateStore(Path file){if(file==null)throw new IllegalArgumentException("File required");this.file=file;}
    public static Path defaultPath(){
        return pathFor("ArcMathStudio", "arcmathstudio");
    }
    public static Path legacyPath(){
        return pathFor("NovaCalc", "novacalc");
    }
    private static Path pathFor(String windowsName,String linuxName){
        // Portable development candidates use an isolated user-data directory.
        // Ordinary installed builds keep their existing AppData/XDG paths.
        String isolated=System.getProperty("arcmath.userDataDir","");
        if(!isolated.isBlank())return Paths.get(isolated).toAbsolutePath().normalize().resolve("desktop-state.properties");
        String os=System.getProperty("os.name","").toLowerCase(Locale.ROOT);
        String local=System.getenv("LOCALAPPDATA");
        if(os.contains("win")){
            return Paths.get(local!=null&&!local.isBlank()?local:
                    Paths.get(System.getProperty("user.home"),"AppData","Local").toString(),
                    windowsName,"desktop-state.properties");
        }
        String xdg=System.getenv("XDG_CONFIG_HOME");
        Path dir=xdg!=null&&!xdg.isBlank()?Paths.get(xdg):
                 Paths.get(System.getProperty("user.home"),".config");
        return dir.resolve(linuxName).resolve("desktop-state.properties");
    }
    public Path location(){return file;}
    public void save(DesktopModel m) throws IOException {
        Properties p=new Properties();p.setProperty("schema","1");
        p.setProperty("profile",m.calculatorProfile().id);
        p.setProperty("angle",m.angle().name());
        p.setProperty("format",m.format().mode().name());
        p.setProperty("digits",Integer.toString(m.format().digits()));
        p.setProperty("decimalComma",Boolean.toString(m.format().decimalComma()));
        p.setProperty("digitSeparator",Boolean.toString(m.format().digitSeparator()));
        p.setProperty("cwQrVersion",Integer.toString(m.cwQrVersion()));
        p.setProperty("autoPowerOffMinutes",Integer.toString(m.autoPowerOffMinutes()));
        p.setProperty("naturalInput",Boolean.toString(m.naturalInput()));
        p.setProperty("naturalOutput",Boolean.toString(m.naturalOutput()));
        p.setProperty("physicalInputOutput.es",Integer.toString(m.inputOutputChoice(CalculatorProfile.ES)));
        p.setProperty("physicalInputOutput.cw",Integer.toString(m.inputOutputChoice(CalculatorProfile.CW)));
        p.setProperty("physicalInputOutput.enhanced",Integer.toString(m.inputOutputChoice(CalculatorProfile.ENHANCED)));
        p.setProperty("mixedFractions",Boolean.toString(m.mixedFractions()));
        p.setProperty("complexPolar",Boolean.toString(m.complexPolar()));
        p.setProperty("statFrequencyDefault",Boolean.toString(m.statFrequencyDefault()));
        p.setProperty("engineeringSymbols",Boolean.toString(m.engineeringSymbols()));
        p.setProperty("cwContrast",Integer.toString(m.cwContrast()));
        p.setProperty("desktopLcdScale",Float.toString(m.desktopLcdScale()));
        p.setProperty("smallLineFont",Boolean.toString(m.smallLineFont()));
        p.setProperty("enhancedTableLimit",Integer.toString(m.enhancedTableLimit()));
        if(m.enhanced()){
            p.setProperty("enhanced.lcdFontChoice",Integer.toString(m.enhancedLcdFontChoice()));
            p.setProperty("enhanced.tableVisibleRows",Integer.toString(m.enhancedTableVisibleRows()));
            p.setProperty("enhanced.shiftLegendChoice",Integer.toString(m.enhancedShiftLegendChoice()));
        }
        p.setProperty("answer",encodeComplex(m.answer()));
        for(var variable:m.variables().entrySet())p.setProperty("var."+variable.getKey(),encodeComplex(variable.getValue()));
        for(var register:m.storedMatrices.entrySet()){
            double[][] values=register.getValue();
            if(!register.getKey().matches("Mat(A|B|C|D|Ans)")||values==null||values.length<1||values.length>4)continue;
            boolean valid=true;for(double[] row:values)if(row==null||row.length<1||row.length>4)valid=false;
            if(!valid)continue;
            p.setProperty("matrix."+register.getKey()+".rows",Integer.toString(values.length));
            p.setProperty("matrix."+register.getKey()+".cols",Integer.toString(values[0].length));
            for(int i=0;i<values.length;i++)for(int j=0;j<values[i].length;j++)
                p.setProperty("matrix."+register.getKey()+"."+i+"."+j,Double.toString(values[i][j]));
        }
        for(var register:m.storedVectors.entrySet()){
            double[] values=register.getValue();
            if(!register.getKey().matches("Vct(A|B|C|D|Ans)")||values==null||values.length<2||values.length>3)continue;
            p.setProperty("vector."+register.getKey()+".size",Integer.toString(values.length));
            for(int i=0;i<values.length;i++)p.setProperty("vector."+register.getKey()+"."+i,Double.toString(values[i]));
        }
        p.setProperty("table.f",m.tableF);p.setProperty("table.g",m.tableG);
        for(CalculatorProfile profile:new CalculatorProfile[]{CalculatorProfile.ES,CalculatorProfile.CW,CalculatorProfile.ENHANCED}){
            String[] pair=m.functionsFor(profile);
            p.setProperty("functions."+profile.name()+".f",pair[0]);
            p.setProperty("functions."+profile.name()+".g",pair[1]);
        }
        p.setProperty("table.type",Integer.toString(m.tableType));
        p.setProperty("table.start",Double.toString(m.tableStart));
        p.setProperty("table.end",Double.toString(m.tableEnd));
        p.setProperty("table.step",Double.toString(m.tableStep));
        if(m.storedNumberTable!=null){
            NumberTable t=m.storedNumberTable;
            p.setProperty("table.rows",Integer.toString(t.rows()));
            p.setProperty("table.type",Integer.toString(t.type()));
            for(int i=0;i<t.rows();i++)for(int j=0;j<t.columns();j++)
                p.setProperty("table."+i+"."+j,t.value(i,j));
        }
        Path parent=file.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path tmp=Files.createTempFile(parent,".novacalc-",".tmp");
        try{
            try(OutputStream out=Files.newOutputStream(tmp)){p.store(out,"ArcMath Studio desktop user state v1");}
            if(Files.size(tmp)>MAX_CONFIG_BYTES)throw new IOException("Calculator state exceeds size limit");
            try{Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException ex){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp);}
    }
    private static String encodeComplex(Complex c){return Double.toString(c.re)+","+Double.toString(c.im);}
    private static Complex complex(Properties p,String key,Complex fallback){
        try{
            String[] values=p.getProperty(key,"").split(",",-1);
            if(values.length!=2)return fallback;
            Complex c=new Complex(Double.parseDouble(values[0]),Double.parseDouble(values[1]));
            return c.finite()?c:fallback;
        }catch(RuntimeException problem){return fallback;}
    }
    private static double real(Properties p,String key,double fallback){
        try{double d=Double.parseDouble(p.getProperty(key,""));return Double.isFinite(d)?d:fallback;}
        catch(RuntimeException ex){return fallback;}
    }
    private static int integer(Properties p,String key,int fallback,int min,int max){
        try{int i=Integer.parseInt(p.getProperty(key,""));return i>=min&&i<=max?i:fallback;}
        catch(RuntimeException ex){return fallback;}
    }
    public boolean load(DesktopModel m) throws IOException {
        if(!Files.isRegularFile(file))return false;
        if(Files.size(file)>MAX_CONFIG_BYTES)throw new IOException("State file exceeds size limit");
        Properties p=new Properties();
        try(InputStream in=Files.newInputStream(file)){p.load(in);}
        if(!"1".equals(p.getProperty("schema")))throw new IOException("Unsupported ArcMath Studio state version");
        String profile=p.getProperty("profile","ES");
        try{m.switchCalculatorProfile(CalculatorProfile.valueOf(profile));}
        catch(IllegalArgumentException ignored){m.switchCalculatorProfile(CalculatorProfile.ES);}
        try{m.setAngle(Expression.Angle.valueOf(p.getProperty("angle","DEG")));}
        catch(IllegalArgumentException ignored){}
        DisplayFormat.Mode format=DisplayFormat.Mode.NORM1;
        try{format=DisplayFormat.Mode.valueOf(p.getProperty("format","NORM1"));}
        catch(IllegalArgumentException ignored){}
        int digits=integer(p,"digits",4,0,10);
        try{m.setFormat(format,digits);}catch(IllegalArgumentException ignored){}
        m.setDecimalComma(Boolean.parseBoolean(p.getProperty("decimalComma","false")));
        m.setDigitSeparator(Boolean.parseBoolean(p.getProperty("digitSeparator","false")));
        boolean oldNatural=Boolean.parseBoolean(p.getProperty("naturalInput","true"));
        boolean oldExact=Boolean.parseBoolean(p.getProperty("naturalOutput","true"));
        m.restoreInputOutputChoices(
            integer(p,"physicalInputOutput.es",PhysicalInputOutput.legacyEs(oldNatural,oldExact),0,2),
            integer(p,"physicalInputOutput.cw",PhysicalInputOutput.legacyCw(oldNatural,oldExact),0,3),
            integer(p,"physicalInputOutput.enhanced",0,0,3));
        m.setMixedFractions(Boolean.parseBoolean(p.getProperty("mixedFractions","false")));
        m.setComplexPolar(Boolean.parseBoolean(p.getProperty("complexPolar","false")));
        m.setStatFrequencyDefault(Boolean.parseBoolean(p.getProperty("statFrequencyDefault","false")));
        m.setEngineeringSymbols(Boolean.parseBoolean(p.getProperty("engineeringSymbols","false")));
        m.setCwContrast(integer(p,"cwContrast",4,0,8));
        try{m.setDesktopLcdScale(Float.parseFloat(p.getProperty("desktopLcdScale","1.0")));}
        catch(NumberFormatException ignored){m.setDesktopLcdScale(1f);}
        m.setSmallLineFont(Boolean.parseBoolean(p.getProperty("smallLineFont","false")));
        int qr=integer(p,"cwQrVersion",DesktopModel.DEFAULT_CW_QR_VERSION,3,11);
        m.setCwQrVersion(qr==3?3:DesktopModel.DEFAULT_CW_QR_VERSION);
        int autoOff=integer(p,"autoPowerOffMinutes",10,10,60);
        m.setAutoPowerOffMinutes(autoOff==60?60:10);
        if(m.enhanced()){
            m.setEnhancedTableLimit(integer(p,"enhancedTableLimit",0,0,500));
            m.setEnhancedLcdFontChoice(integer(p,"enhanced.lcdFontChoice",1,0,2));
            int tableRows=integer(p,"enhanced.tableVisibleRows",0,0,10);
            if(tableRows!=0&&tableRows!=4&&tableRows!=6&&tableRows!=8&&tableRows!=10)tableRows=0;
            m.setEnhancedTableVisibleRows(tableRows);
            m.setEnhancedShiftLegendChoice(integer(p,"enhanced.shiftLegendChoice",2,0,2));
        }
        for(String name:m.variables().keySet()){
            Complex old=m.variable(name);Complex next=complex(p,"var."+name,old);
            if(name.length()==1)m.storeVariable(name,next);
        }
        Complex ans=complex(p,"answer",Complex.ZERO);
        m.restoreAnswer(ans);
        m.storedMatrices.clear();m.storedVectors.clear();
        for(String name:new String[]{"MatA","MatB","MatC","MatD","MatAns"}){
            int rows=integer(p,"matrix."+name+".rows",0,1,4);
            int cols=integer(p,"matrix."+name+".cols",0,1,4);
            if(rows==0||cols==0)continue;
            double[][] matrix=new double[rows][cols];
            for(int i=0;i<rows;i++)for(int j=0;j<cols;j++)
                matrix[i][j]=real(p,"matrix."+name+"."+i+"."+j,0);
            m.storedMatrices.put(name,matrix);
        }
        for(String name:new String[]{"VctA","VctB","VctC","VctD","VctAns"}){
            int size=integer(p,"vector."+name+".size",0,2,3);
            if(size==0)continue;
            double[] v=new double[size];
            for(int i=0;i<size;i++)v[i]=real(p,"vector."+name+"."+i,0);
            m.storedVectors.put(name,v);
        }
        // The previous v4.26.2 state file had one shared f/g pair. Migrate it
        // only into its originally active profile; do not leak to other modes.
        CalculatorProfile current=m.calculatorProfile();
        for(CalculatorProfile calculator:new CalculatorProfile[]{CalculatorProfile.ES,CalculatorProfile.CW,CalculatorProfile.ENHANCED}){
            String prefix="functions."+calculator.name()+".";
            String defaultF=calculator==CalculatorProfile.ES?"x":"";
            String defaultG=calculator==CalculatorProfile.ES?"x^2":"";
            m.restoreFunctionsFor(calculator,
                p.getProperty(prefix+"f",calculator==current?p.getProperty("table.f",defaultF):defaultF),
                p.getProperty(prefix+"g",calculator==current?p.getProperty("table.g",defaultG):defaultG));
        }
        m.tableStart=real(p,"table.start",1);
        m.tableEnd=real(p,"table.end",5);
        m.tableStep=real(p,"table.step",1);
        int tableType=integer(p,"table.type",NumberTable.F_ONLY,0,2);
        m.tableType=tableType;
        int rowCount=integer(p,"table.rows",0,1,500);
        if(rowCount!=0){
            int cols=tableType==NumberTable.BOTH?3:2;
            String[][] data=new String[rowCount][cols];
            for(int i=0;i<rowCount;i++)for(int j=0;j<cols;j++)
                data[i][j]=p.getProperty("table."+i+"."+j,"");
            m.storedNumberTable=new NumberTable(data,tableType);
        }
        return true;
    }
}
