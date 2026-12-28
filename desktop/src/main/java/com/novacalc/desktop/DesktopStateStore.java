package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.*;
import java.util.Properties;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;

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
        p.setProperty("desktopLargeKeys",Boolean.toString(m.desktopLargeKeys()));
        p.setProperty("smallLineFont",Boolean.toString(m.smallLineFont()));
        p.setProperty("enhancedTableLimit",Integer.toString(m.enhancedTableLimit()));
        {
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
            java.math.BigDecimal[][] exact=m.enhanced()?null:m.matrixDecimal(register.getKey());
            for(int i=0;i<values.length;i++)for(int j=0;j<values[i].length;j++)
                p.setProperty("matrix."+register.getKey()+"."+i+"."+j,exact==null?Double.toString(values[i][j]):exact[i][j].toString());
        }
        for(var register:m.storedVectors.entrySet()){
            double[] values=register.getValue();
            if(!register.getKey().matches("Vct(A|B|C|D|Ans)")||values==null||values.length<2||values.length>3)continue;
            p.setProperty("vector."+register.getKey()+".size",Integer.toString(values.length));
            java.math.BigDecimal[] exact=m.enhanced()?null:m.vectorDecimal(register.getKey());
            for(int i=0;i<values.length;i++)p.setProperty("vector."+register.getKey()+"."+i,exact==null?Double.toString(values[i]):exact[i].toString());
        }
        p.setProperty("table.f",m.tableF);p.setProperty("table.g",m.tableG);
        for(CalculatorProfile profile:new CalculatorProfile[]{CalculatorProfile.ES,CalculatorProfile.CW,CalculatorProfile.ENHANCED}){
            writeMemory(p,"scientific."+profile.name()+".",m.memoryFor(profile));
            String[] pair=m.functionsFor(profile);
            p.setProperty("functions."+profile.name()+".f",pair[0]);
            p.setProperty("functions."+profile.name()+".g",pair[1]);
        }
        p.setProperty("table.type",Integer.toString(m.tableType));
        java.math.BigDecimal[] range=m.exactTableRange();
        p.setProperty("table.start",range[0].toString());
        p.setProperty("table.end",range[1].toString());
        p.setProperty("table.step",range[2].toString());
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
    private static void writeMemory(Properties p,String prefix,DesktopModel.DeviceMemory m){
        p.setProperty(prefix+"present","true");
        p.setProperty(prefix+"angle",m.angle().name());
        p.setProperty(prefix+"format",m.format().name());p.setProperty(prefix+"digits",Integer.toString(m.digits()));
        p.setProperty(prefix+"decimalComma",Boolean.toString(m.decimalComma()));p.setProperty(prefix+"digitSeparator",Boolean.toString(m.digitSeparator()));
        p.setProperty(prefix+"mixedFractions",Boolean.toString(m.mixedFractions()));p.setProperty(prefix+"complexPolar",Boolean.toString(m.complexPolar()));
        p.setProperty(prefix+"statFrequencyDefault",Boolean.toString(m.statFrequency()));p.setProperty(prefix+"engineeringSymbols",Boolean.toString(m.engineeringSymbols()));
        p.setProperty(prefix+"smallLineFont",Boolean.toString(m.smallFont()));p.setProperty(prefix+"cwContrast",Integer.toString(m.contrast()));
        p.setProperty(prefix+"cwQrVersion",Integer.toString(m.qrVersion()));p.setProperty(prefix+"autoPowerOffMinutes",Integer.toString(m.autoOff()));
        p.setProperty(prefix+"answer",encodeComplex(m.answer()));
        m.variables().forEach((key,value)->p.setProperty(prefix+"var."+key,encodeComplex(value)));
        m.exactVariables().forEach((key,value)->p.setProperty(prefix+"varExact."+key,value));
        for(var entry:m.matrices().entrySet()){
            double[][] values=entry.getValue();String name=prefix+"matrix."+entry.getKey()+".";
            if(!entry.getKey().matches("Mat(A|B|C|D|Ans)")||values==null||values.length<1||values.length>4||values[0]==null||values[0].length<1||values[0].length>4)continue;
            boolean valid=true;for(double[] row:values)if(row==null||row.length!=values[0].length)valid=false;
            if(!valid)continue;
            p.setProperty(name+"rows",Integer.toString(values.length));p.setProperty(name+"cols",Integer.toString(values[0].length));
            java.math.BigDecimal[][] exact=m.matrixDecimals().get(entry.getKey());
            for(int i=0;i<values.length;i++)for(int j=0;j<values[i].length;j++)p.setProperty(name+i+"."+j,exact==null?Double.toString(values[i][j]):exact[i][j].toString());
        }
        for(var entry:m.vectors().entrySet()){
            double[] values=entry.getValue();String name=prefix+"vector."+entry.getKey()+".";
            if(!entry.getKey().matches("Vct(A|B|C|D|Ans)")||values==null||values.length<2||values.length>3)continue;
            p.setProperty(name+"size",Integer.toString(values.length));
            java.math.BigDecimal[] exact=m.vectorDecimals().get(entry.getKey());
            for(int i=0;i<values.length;i++)p.setProperty(name+i,exact==null?Double.toString(values[i]):exact[i].toString());
        }
        p.setProperty(prefix+"table.type",Integer.toString(m.tableType()));
        p.setProperty(prefix+"table.start",m.tableStart().toString());
        p.setProperty(prefix+"table.end",m.tableEnd().toString());
        p.setProperty(prefix+"table.step",m.tableStep().toString());
        // Original CW distribution parameters survive until Settings & Data
        // or Initialize All; unlike the x-data list, they are persistent.
        // Use the existing profile-scoped bank; no old schema migration needed.
        for(String name:DISTRIBUTION_PARAMETER_NAMES){
            String value=m.distribution().get(name);
            if(value!=null&&value.length()<=128)p.setProperty(prefix+"distribution."+name,value);
        }
    }
    private static final String[] DISTRIBUTION_PARAMETER_NAMES={"x","N","p","μ","σ","Lower","Upper","Area","λ"};
    private static Map<String,String> readDistribution(Properties p,String prefix,CalculatorProfile profile){
        Map<String,String> values=new LinkedHashMap<>();
        if(profile!=CalculatorProfile.CW)return values;
        for(String key:DISTRIBUTION_PARAMETER_NAMES){
            String raw=p.getProperty(prefix+"distribution."+key);
            if(raw==null||raw.length()>128)continue;
            try{
                java.math.BigDecimal decimal=new java.math.BigDecimal(raw);
                if(Math.abs((long)decimal.scale())>500)continue;
                Complex value=PhysicalRangePolicy.checked(Complex.physicalDecimal(decimal,false),0);
                values.put(key,PhysicalDistributionMath.editable(value));
            }catch(RuntimeException invalid){/* Invalid saved parameter: fall back to original default. */}
        }
        return values;
    }
    private static Complex scopedComplex(Properties p,String key,Complex fallback,CalculatorProfile profile){
        try{
            String[] value=p.getProperty(key,"").split(",",-1);
            if(value.length!=2||value[0].length()>128||value[1].length()>128)return fallback;
            double im=Double.parseDouble(value[1]);
            if(profile==CalculatorProfile.ENHANCED){
                Complex c=new Complex(Double.parseDouble(value[0]),im);return c.finite()?c:fallback;
            }
            java.math.BigDecimal reDecimal=new java.math.BigDecimal(value[0]),imDecimal=new java.math.BigDecimal(value[1]);
            if(Math.abs((long)reDecimal.scale())>500||Math.abs((long)imDecimal.scale())>500)return fallback;
            Complex c=Complex.physicalComplex(reDecimal,imDecimal,profile==CalculatorProfile.ES);
            return PhysicalRangePolicy.checked(c,0);
        }catch(RuntimeException ex){return fallback;}
    }
    private static boolean flag(Properties p,String key,boolean fallback){return Boolean.parseBoolean(p.getProperty(key,Boolean.toString(fallback)));}
    private static DesktopModel.DeviceMemory readMemory(Properties p,String prefix,CalculatorProfile profile){
        DesktopModel.DeviceMemory def=DesktopModel.defaultMemory(profile);
        Expression.Angle angle=def.angle();DisplayFormat.Mode format=def.format();
        try{angle=Expression.Angle.valueOf(p.getProperty(prefix+"angle",angle.name()));}catch(IllegalArgumentException ignored){}
        try{format=DisplayFormat.Mode.valueOf(p.getProperty(prefix+"format",format.name()));}catch(IllegalArgumentException ignored){}
        int digits=integer(p,prefix+"digits",def.digits(),format==DisplayFormat.Mode.SCI?1:0,format==DisplayFormat.Mode.FIX?9:10);
        Map<String,Complex> variables=new LinkedHashMap<>(def.variables());
        for(String name:p.stringPropertyNames()){
            if(name.startsWith(prefix+"var.")){
                String key=name.substring((prefix+"var.").length());
                if(key.matches("[a-z]"))variables.put(key,scopedComplex(p,name,Complex.ZERO,profile));
            }
        }
        Complex ans=scopedComplex(p,prefix+"answer",Complex.ZERO,profile);variables.put("ans",ans);
        Map<String,String> exactVariables=new LinkedHashMap<>();
        if(profile==CalculatorProfile.CW)for(String key:variables.keySet()){
            String exact=p.getProperty(prefix+"varExact."+key);
            if(DesktopModel.validExactVariable(exact,variables.get(key)))exactVariables.put(key,exact);
        }
        Map<String,double[][]> matrices=new LinkedHashMap<>();
        Map<String,double[]> vectors=new LinkedHashMap<>();
        Map<String,java.math.BigDecimal[][]> matrixDecimals=new LinkedHashMap<>();
        Map<String,java.math.BigDecimal[]> vectorDecimals=new LinkedHashMap<>();
        for(String name:new String[]{"MatA","MatB","MatC","MatD","MatAns"}){
            String key=prefix+"matrix."+name+".";
            int rows=integer(p,key+"rows",0,1,4),cols=integer(p,key+"cols",0,1,4);
            if(rows==0||cols==0)continue;
            double[][] m=new double[rows][cols];
            if(profile==CalculatorProfile.ENHANCED){
                for(int i=0;i<rows;i++)for(int j=0;j<cols;j++)m[i][j]=real(p,key+i+"."+j,0);
            }else{
                java.math.BigDecimal[][] exact=new java.math.BigDecimal[rows][cols];
                for(int i=0;i<rows;i++)for(int j=0;j<cols;j++){exact[i][j]=registerDecimal(p,key+i+"."+j,profile);m[i][j]=exact[i][j].doubleValue();}
                matrixDecimals.put(name,exact);
            }
            matrices.put(name,m);
        }
        for(String name:new String[]{"VctA","VctB","VctC","VctD","VctAns"}){
            String key=prefix+"vector."+name+".";int len=integer(p,key+"size",0,2,3);
            if(len==0)continue;double[] v=new double[len];
            if(profile==CalculatorProfile.ENHANCED){for(int i=0;i<len;i++)v[i]=real(p,key+i,0);}
            else{
                java.math.BigDecimal[] exact=new java.math.BigDecimal[len];
                for(int i=0;i<len;i++){exact[i]=registerDecimal(p,key+i,profile);v[i]=exact[i].doubleValue();}
                vectorDecimals.put(name,exact);
            }
            vectors.put(name,v);
        }
        int qr=integer(p,prefix+"cwQrVersion",def.qrVersion(),3,11);
        int autoOff=integer(p,prefix+"autoPowerOffMinutes",def.autoOff(),10,60);
        return new DesktopModel.DeviceMemory(variables,exactVariables,ans,matrices,vectors,matrixDecimals,vectorDecimals,readDistribution(p,prefix,profile),angle,format,digits,
            flag(p,prefix+"decimalComma",false),flag(p,prefix+"digitSeparator",false),flag(p,prefix+"mixedFractions",false),
            flag(p,prefix+"complexPolar",false),flag(p,prefix+"statFrequencyDefault",false),flag(p,prefix+"engineeringSymbols",false),
            flag(p,prefix+"smallLineFont",false),integer(p,prefix+"cwContrast",4,0,8),qr==3?3:DesktopModel.DEFAULT_CW_QR_VERSION,
            autoOff==60?60:10,integer(p,prefix+"table.type",def.tableType(),0,2),
            decimalRange(p,prefix+"table.start",1,profile),decimalRange(p,prefix+"table.end",5,profile),decimalRange(p,prefix+"table.step",1,profile));
    }
    private static java.math.BigDecimal registerDecimal(Properties p,String key,CalculatorProfile profile){
        try{
            String text=p.getProperty(key,"0");if(text.length()>128)return java.math.BigDecimal.ZERO;
            java.math.BigDecimal d=new java.math.BigDecimal(text);
            if(Math.abs((long)d.scale())>500)return java.math.BigDecimal.ZERO;
            Complex result=PhysicalRangePolicy.checked(Complex.physicalDecimal(d,profile==CalculatorProfile.ES),0);
            return result.decimalValue()!=null?result.decimalValue():java.math.BigDecimal.valueOf(result.re);
        }catch(RuntimeException invalid){return java.math.BigDecimal.ZERO;}
    }
    private static java.math.BigDecimal decimalRange(Properties p,String key,int fallback,CalculatorProfile profile){
        try{
            String text=p.getProperty(key);
            if(text==null||text.length()>100)return java.math.BigDecimal.valueOf(fallback);
            java.math.BigDecimal value=new java.math.BigDecimal(text);
            if(!Double.isFinite(value.doubleValue())||Math.abs((long)value.scale())>500)return java.math.BigDecimal.valueOf(fallback);
            if(profile==CalculatorProfile.ES||profile==CalculatorProfile.CW){
                Complex physical=PhysicalRangePolicy.checked(Complex.physicalDecimal(value,profile==CalculatorProfile.ES),0);
                value=physical.decimalValue()!=null?physical.decimalValue():java.math.BigDecimal.valueOf(physical.re);
            }
            if(key.endsWith("step")&&value.signum()<=0)return java.math.BigDecimal.valueOf(fallback);
            return value;
        }catch(RuntimeException ex){return java.math.BigDecimal.valueOf(fallback);}
    }
    private static String encodeComplex(Complex c){return (c.realDecimalValue()==null?Double.toString(c.re):c.realDecimalValue().toString())+","+(c.imaginaryDecimalValue()==null?Double.toString(c.im):c.imaginaryDecimalValue().toString());}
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
        try{m.switchCalculatorProfile(CalculatorProfile.fromId(profile));}
        catch(IllegalArgumentException ignored){m.switchCalculatorProfile(CalculatorProfile.ES);}
        boolean oldNatural=Boolean.parseBoolean(p.getProperty("naturalInput","true"));
        boolean oldExact=Boolean.parseBoolean(p.getProperty("naturalOutput","true"));
        m.restoreInputOutputChoices(
            integer(p,"physicalInputOutput.es",PhysicalInputOutput.legacyEs(oldNatural,oldExact),0,2),
            integer(p,"physicalInputOutput.cw",PhysicalInputOutput.legacyCw(oldNatural,oldExact),0,3),
            integer(p,"physicalInputOutput.enhanced",0,0,3));
        m.setDesktopLargeKeys(Boolean.parseBoolean(p.getProperty("desktopLargeKeys","false")));
        try{m.setDesktopLcdScale(Float.parseFloat(p.getProperty("desktopLcdScale","1.0")));}
        catch(NumberFormatException ignored){m.setDesktopLcdScale(1f);}
        int tableRows=integer(p,"enhanced.tableVisibleRows",0,0,10);
        if(tableRows!=0&&tableRows!=4&&tableRows!=6&&tableRows!=8&&tableRows!=10)tableRows=0;
        m.restoreEnhancedPreferences(integer(p,"enhancedTableLimit",0,0,500),integer(p,"enhanced.lcdFontChoice",1,0,2),
            tableRows,integer(p,"enhanced.shiftLegendChoice",2,0,2));
        // Legacy v1 files had one shared bank, accessible from every profile.
        // Seed each virtual device from that bank once rather than silently
        // losing previously accessible registers. Subsequent saves are scoped.
        boolean scoped=p.stringPropertyNames().stream().anyMatch(k->k.startsWith("scientific.")&&k.endsWith(".present"));
        for(CalculatorProfile target:new CalculatorProfile[]{CalculatorProfile.ES,CalculatorProfile.CW,CalculatorProfile.ENHANCED}){
            String prefix="scientific."+target.name()+".";
            m.restoreMemoryFor(target,scoped?(flag(p,prefix+"present",false)?readMemory(p,prefix,target):DesktopModel.defaultMemory(target)):readMemory(p,"",target));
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
        int tableType=m.tableType;
        int rowCount=integer(p,"table.rows",0,1,500);
        if(rowCount!=0&&(current==CalculatorProfile.ES||current==CalculatorProfile.CW||current==CalculatorProfile.ENHANCED)){
            int cols=tableType==NumberTable.BOTH?3:2;
            String[][] data=new String[rowCount][cols];
            for(int i=0;i<rowCount;i++)for(int j=0;j<cols;j++)
                data[i][j]=p.getProperty("table."+i+"."+j,"");
            m.storedNumberTable=new NumberTable(data,tableType);
        }
        return true;
    }
}
