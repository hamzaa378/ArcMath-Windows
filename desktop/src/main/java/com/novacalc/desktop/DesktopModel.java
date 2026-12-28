package com.novacalc.desktop;
import com.novacalc.app.math.PhysicalPowerToken;
import com.novacalc.app.math.EsScientificToken;
import com.novacalc.app.math.EngineeringSymbols;
import com.novacalc.app.math.CwScientificToken;
import com.novacalc.app.math.EsMetricConversions;
import com.novacalc.app.math.ExpressionFailureLocation;
import com.novacalc.app.math.ExpressionErrorNavigator;

import com.novacalc.app.math.Complex;
import com.novacalc.app.math.DecimalLinearAlgebra;
import java.math.BigDecimal;
import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.DisplayFormat;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.LcdTextViewport;
import com.novacalc.app.math.PhysicalKeyMap;
import com.novacalc.app.math.SexagesimalMath;
import com.novacalc.app.math.NumberTable;
import com.novacalc.app.math.MathIOEditingSession;
import com.novacalc.app.math.MathIODocument;
import com.novacalc.app.math.PhysicalInputOutput;
import com.novacalc.app.math.PhysicalRangePolicy;
import com.novacalc.app.math.SymbolicMath;
import com.novacalc.app.math.FractionMath;
import com.novacalc.app.math.MathIOEvaluator;
import com.novacalc.app.math.MathIOErrorMap;
import com.novacalc.app.math.TableDisplayOptions;
import java.util.Arrays;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * UI-toolkit-independent desktop application state / physical-key controller.
 * All scalar calculations are delegated to Android's existing AST engine.
 * v4.20 adds a separate shared-engine mode workspace; full Android UI parity remains pending.
 */
public final class DesktopModel {
    /** Compatibility alias for v4.19–4.20 desktop tests and integrations. */
    public enum Profile { ES, CW, ENHANCED }
    public static final String[] ES_MODES = {"COMP", "CMPLX", "STAT", "BASE-N", "EQN", "MATRIX", "TABLE", "VECTOR"};
    public static final String[] CW_APPS = {"Calculate", "Statistics", "Distribution", "Spreadsheet", "Table", "Equation", "Inequality", "Complex", "Base-N", "Matrix", "Vector", "Ratio", "Math Box"};
    // Active device registers survive changes of app/mode. Each scientific
    // calculator has a separate bank when switching virtual devices.
    final Map<String,double[][]> storedMatrices = new LinkedHashMap<>();
    final Map<String,double[]> storedVectors = new LinkedHashMap<>();
    private final Map<String,BigDecimal[][]> matrixDecimals=new LinkedHashMap<>();
    private final Map<String,BigDecimal[]> vectorDecimals=new LinkedHashMap<>();
    BigDecimal[][] matrixDecimal(String name){
        double[][] backup=storedMatrices.get(name);if(backup==null)return null;
        BigDecimal[][] exact=matrixDecimals.get(name);
        if(exact!=null&&java.util.Arrays.deepEquals(backup,DecimalLinearAlgebra.doubles(exact)))return DecimalLinearAlgebra.copy(exact);
        return DecimalLinearAlgebra.from(backup);
    }
    BigDecimal[] vectorDecimal(String name){
        double[] backup=storedVectors.get(name);if(backup==null)return null;
        BigDecimal[] exact=vectorDecimals.get(name);
        if(exact!=null&&Arrays.equals(backup,DecimalLinearAlgebra.doubles(exact)))return DecimalLinearAlgebra.copy(exact);
        return DecimalLinearAlgebra.from(backup);
    }
    Map<String,BigDecimal[][]> decimalMatrices(){
        Map<String,BigDecimal[][]> out=new LinkedHashMap<>();if(!enhanced())storedMatrices.keySet().forEach(k->out.put(k,matrixDecimal(k)));return out;
    }
    Map<String,BigDecimal[]> decimalVectors(){
        Map<String,BigDecimal[]> out=new LinkedHashMap<>();if(!enhanced())storedVectors.keySet().forEach(k->out.put(k,vectorDecimal(k)));return out;
    }
    private BigDecimal physicalCell(BigDecimal x){
        Complex value=physicalNumericValue(Complex.physicalDecimal(x,profile==CalculatorProfile.ES));
        return value.decimalValue()!=null?value.decimalValue():BigDecimal.valueOf(value.re);
    }
    void storeMatrixDecimal(String name,BigDecimal[][] value){
        BigDecimal[][] exact=DecimalLinearAlgebra.copy(value);
        for(int r=0;r<exact.length;r++)for(int c=0;c<exact[r].length;c++)exact[r][c]=physicalCell(exact[r][c]);
        matrixDecimals.put(name,exact);storedMatrices.put(name,DecimalLinearAlgebra.doubles(exact));
    }
    void storeVectorDecimal(String name,BigDecimal[] value){
        BigDecimal[] exact=DecimalLinearAlgebra.copy(value);for(int i=0;i<exact.length;i++)exact[i]=physicalCell(exact[i]);
        vectorDecimals.put(name,exact);storedVectors.put(name,DecimalLinearAlgebra.doubles(exact));
    }
    NumberTable storedNumberTable;
    // Android MainActivity retains these Distribution parameter defaults for the session.
    final Map<String,String> distributionParameterMemory=new LinkedHashMap<>();
    String tableF="x",tableG="x^2";
    // Android v4.21.37 stores independently defined f/g for each scientific
    // profile. Commercial profiles have their own separate calculator state.
    private final String[][] functionDefinitions=new String[3][2];
    private static int functionSlot(CalculatorProfile profile){
        // Commercial models have independent arithmetic state and must never
        // alias the Advanced Studio function-definition cache.
        return profile==CalculatorProfile.ES?0:profile==CalculatorProfile.CW?1:
            profile==CalculatorProfile.ENHANCED?2:-1;
    }
    private void rememberFunctions(){
        int slot=functionSlot(profile);
        if(slot>=0){functionDefinitions[slot][0]=tableF;functionDefinitions[slot][1]=tableG;}
    }
    private void recallFunctions(){
        int slot=functionSlot(profile);
        if(slot<0){tableF="";tableG="";return;}
        tableF=functionDefinitions[slot][0]==null?(slot==0?"x":""):functionDefinitions[slot][0];
        tableG=functionDefinitions[slot][1]==null?(slot==0?"x^2":""):functionDefinitions[slot][1];
    }
    /** Keep the profile cache coherent when the Android Table editor changes
     * definitions without going through the standalone FUNCTION form. */
    void rememberCurrentFunctionDefinitions(){ rememberFunctions(); }
    void clearActiveFunctionDefinitions(){
        tableF="";tableG="";
        rememberFunctions();
    }
    String[] functionsFor(CalculatorProfile source){
        int slot=functionSlot(source);
        if(slot<0)return new String[]{"",""};
        if(source==profile)return new String[]{tableF,tableG};
        return new String[]{functionDefinitions[slot][0]==null?(slot==0?"x":""):functionDefinitions[slot][0],
            functionDefinitions[slot][1]==null?(slot==0?"x^2":""):functionDefinitions[slot][1]};
    }
    /** Android Define f/g: validate at x=1 against the other saved function,
     * then update only the active scientific profile. Invalid definitions do
     * not overwrite the last usable expression or another profile's data. */
    /** Active profile definitions used by Android's expression evaluator. */
    Map<String,String> activeFunctionDefinitions(){
        Map<String,String> definitions=new java.util.HashMap<>();
        if(tableF!=null&&!tableF.isBlank())definitions.put("f",tableF);
        if(tableG!=null&&!tableG.isBlank())definitions.put("g",tableG);
        return definitions;
    }
    public void defineFunction(boolean f,String expression){
        if(expression==null||expression.trim().isEmpty())
            throw new IllegalArgumentException("Function expression required");
        java.util.Map<String,String> definitions=activeFunctionDefinitions();
        definitions.put(f?"f":"g",expression);
        java.util.Map<String,Complex> test=new java.util.HashMap<>(vars);
        // Register the expression, not its value at x=1. A valid function
        // such as 1/(x-1) must not be rejected at its isolated singularity.
        MathIODocument.parse(expression);
        RuntimeException failure=null;
        boolean valid=false;
        for(double point:new double[]{1,0,-1,2,-2,.5,10}){
            test.put("x",Complex.real(point));
            try{
                if((enhanced()?Expression.eval(expression,angle,test,definitions):Expression.evalPhysical(expression,angle,test,definitions,false,profile==CalculatorProfile.ES,display)).finite()){valid=true;break;}
            }catch(RuntimeException ex){failure=ex;}
        }
        if(!valid){
            // Syntax/unrecognized functions are errors at registration.
            // A domain failure or unresolved/cyclic reference is reported
            // only when the stored definition is actually evaluated.
            if(failure!=null && !(failure instanceof ArithmeticException)
                    && !String.valueOf(failure.getMessage()).matches("(?is).*(circular|define [fg]\\(x\\)|real value required|division by zero|domain|integer required).*"))
                throw failure;
        }
        if(f)tableF=expression;else tableG=expression;
        rememberFunctions();
        status=(f?"f(x)":"g(x)")+" defined";
    }
    void restoreFunctionsFor(CalculatorProfile target,String f,String g){
        int slot=functionSlot(target);
        if(slot<0)throw new IllegalArgumentException("Scientific function profile required");
        functionDefinitions[slot][0]=f==null?"":f;functionDefinitions[slot][1]=g==null?"":g;
        if(target==profile)recallFunctions();
    }
    int tableType=NumberTable.F_ONLY;
    double tableStart=1,tableEnd=5,tableStep=1;
    // Retain the physical model's working decimal x ranges independently
    // from the compatibility doubles used by old Advanced/desktop callers.
    private java.math.BigDecimal[] decimalTableRange={java.math.BigDecimal.ONE,java.math.BigDecimal.valueOf(5),java.math.BigDecimal.ONE};
    java.math.BigDecimal[] exactTableRange(){
        double[] legacy={tableStart,tableEnd,tableStep};
        java.math.BigDecimal[] out=decimalTableRange.clone();
        for(int i=0;i<3;i++)if(Double.compare(out[i].doubleValue(),legacy[i])!=0)out[i]=java.math.BigDecimal.valueOf(legacy[i]);
        return out;
    }
    void setExactTableRange(java.math.BigDecimal start,java.math.BigDecimal end,java.math.BigDecimal step){
        decimalTableRange=new java.math.BigDecimal[]{start,end,step};
        tableStart=start.doubleValue();tableEnd=end.doubleValue();tableStep=step.doubleValue();
    }
    private void resetTableRange(){setExactTableRange(java.math.BigDecimal.ONE,java.math.BigDecimal.valueOf(5),java.math.BigDecimal.ONE);}
    private int enhancedTableLimit=0;
    private int enhancedLcdFontChoice=1;
    private int enhancedTableVisibleRows=0;
    private int enhancedShiftLegendChoice=2;
    public int enhancedLcdFontChoice(){return enhancedLcdFontChoice;}
    public int enhancedTableVisibleRows(){return enhancedTableVisibleRows;}
    public int enhancedShiftLegendChoice(){return enhancedShiftLegendChoice;}
    void restoreEnhancedPreferences(int limit,int lcd,int rows,int shift){
        enhancedTableLimit=limit;enhancedLcdFontChoice=lcd;enhancedTableVisibleRows=rows;enhancedShiftLegendChoice=shift;
    }
    public void setEnhancedLcdFontChoice(int i){
        if(!enhanced()||i<0||i>2)throw new IllegalArgumentException("Enhanced LCD setting");
        enhancedLcdFontChoice=i;
    }
    public void setEnhancedTableVisibleRows(int value){
        if(!enhanced()||(value!=0&&value!=4&&value!=6&&value!=8&&value!=10))
            throw new IllegalArgumentException("Enhanced Table rows");
        enhancedTableVisibleRows=value;
    }
    public void setEnhancedShiftLegendChoice(int i){
        if(!enhanced()||i<0||i>2)throw new IllegalArgumentException("Enhanced SHIFT size");
        enhancedShiftLegendChoice=i;
    }
    // Per-model physical I/O choices. Android v4.21.31 and newer distinguish
    // an exact linear LineO fraction from a MathO stacked fraction; the older
    // desktop boolean pair lost this distinction and leaked settings across models.
    private boolean naturalInput=true,naturalOutput=true,linearOutput=false;
    private int cwInputOutputChoice=0,esInputOutputChoice=0,advancedInputOutputChoice=0;
    private boolean engineerSymbols,mixedFractions,complexPolar,smallLineFont;
    private boolean statFrequencyDefault;
    static final int DEFAULT_CW_QR_VERSION=11;
    private int cwQrVersion=DEFAULT_CW_QR_VERSION,autoPowerOffMinutes=10;
    public int cwQrVersion(){return cwQrVersion;}
    public void setCwQrVersion(int version){
        if(version!=3&&version!=11)throw new IllegalArgumentException("CW QR version must be 3 or 11");
        cwQrVersion=version;
    }
    public int autoPowerOffMinutes(){return autoPowerOffMinutes;}
    public void setAutoPowerOffMinutes(int minutes){
        if(minutes!=10&&minutes!=60)throw new IllegalArgumentException("Auto power off must be 10 or 60 minutes");
        autoPowerOffMinutes=minutes;
    }

    public boolean naturalInput(){return naturalInput;}
    public boolean naturalOutput(){return naturalOutput;}
    public boolean linearOutput(){return linearOutput;}
    public int inputOutputChoice(){
        return profile==CalculatorProfile.ES?esInputOutputChoice:
            profile==CalculatorProfile.ENHANCED?advancedInputOutputChoice:cwInputOutputChoice;
    }
    public int inputOutputChoice(CalculatorProfile forProfile){
        if(forProfile==CalculatorProfile.ES)return esInputOutputChoice;
        if(forProfile==CalculatorProfile.ENHANCED)return advancedInputOutputChoice;
        if(forProfile==CalculatorProfile.CW)return cwInputOutputChoice;
        return 0;
    }
    public PhysicalInputOutput.Choice physicalInputOutput(){
        return profile==CalculatorProfile.ES?PhysicalInputOutput.es(esInputOutputChoice):
            PhysicalInputOutput.cw(profile==CalculatorProfile.ENHANCED?advancedInputOutputChoice:cwInputOutputChoice);
    }
    private void applyInputOutput(PhysicalInputOutput.Choice next,boolean invalidateTable){
        boolean changed=naturalInput!=next.naturalInput||naturalOutput!=next.exactOutput||
            linearOutput!=next.linearOutput;
        // Android v4.21.31: a CW Table format transition clears saved x/f/g
        // entries even for MathO -> DecimalO (the input family is unchanged).
        if(changed&&invalidateTable&&cwLayout()){
            if("Table".equals(mode)){storedNumberTable=null;tableF="";tableG="";}
            else if(naturalInput!=next.naturalInput){tableF="";tableG="";}
        }
        if(changed&&invalidateTable&&profile==CalculatorProfile.ES&&"TABLE".equals(mode)&&naturalInput!=next.naturalInput){storedNumberTable=null;tableF="";}
        if(changed&&invalidateTable){
            resetPhysicalReplay();if(cwLayout())rememberFunctions();
        }
        naturalInput=next.naturalInput;
        if(naturalInput)overwriteInput=false;
        naturalOutput=next.exactOutput;
        linearOutput=next.linearOutput;
    }
    public void selectInputOutput(int choice){
        if(profile==CalculatorProfile.ES){
            esInputOutputChoice=PhysicalInputOutput.checkedEsChoice(choice);
        }else if(profile==CalculatorProfile.ENHANCED){
            advancedInputOutputChoice=PhysicalInputOutput.checkedCwChoice(choice);
        }else if(profile==CalculatorProfile.CW){
            cwInputOutputChoice=PhysicalInputOutput.checkedCwChoice(choice);
        }else throw new IllegalStateException("Physical I/O belongs to the scientific calculator profiles");
        applyInputOutput(physicalInputOutput(),true);
        status="Input/Output: "+physicalInputOutput().label;
    }
    /** Backward compatible API for early desktop extensions; the physical
     * settings menus use selectInputOutput(index), not a lossy boolean pair. */
    public void setNaturalInputOutput(boolean naturalInput,boolean exactOutput){
        if(profile==CalculatorProfile.ES)
            selectInputOutput(PhysicalInputOutput.legacyEs(naturalInput,exactOutput));
        else selectInputOutput(PhysicalInputOutput.legacyCw(naturalInput,exactOutput));
    }
    /** Restore per-model I/O without changing the currently active profile. */
    void restoreInputOutputChoices(int es,int cw,int advanced){
        esInputOutputChoice=PhysicalInputOutput.checkedEsChoice(es);
        cwInputOutputChoice=PhysicalInputOutput.checkedCwChoice(cw);
        advancedInputOutputChoice=PhysicalInputOutput.checkedCwChoice(advanced);
        applyInputOutput(physicalInputOutput(),false);
    }
    public boolean complexPolar(){return complexPolar;}
    public boolean statFrequencyDefault(){return statFrequencyDefault;}
    public void setStatFrequencyDefault(boolean enabled){statFrequencyDefault=enabled;}
    /** Android MainActivity.complexResultText, applied only to Complex/CMPLX. */
    private Boolean esComplexOverride;
    private String esComplexSource="";
    private boolean activeEsComplexOverride(){return profile==CalculatorProfile.ES&&"CMPLX".equals(mode)&&esComplexOverride!=null&&input().equals(esComplexSource);}
    public void esComplexFormat(boolean polar){
        if(input().isBlank())setInput("ans");
        esComplexSource=input();esComplexOverride=polar;
    }
    String formatVariable(Complex z,DisplayFormat formatter){return enhanced()?formatter.complex(z):formatter.complexPhysical(z);}
    private String complexResultText(Complex z){
        boolean polar=activeEsComplexOverride()?esComplexOverride:complexPolar;
        if(!(polar && ("CMPLX".equals(mode)||"Complex".equals(mode))))return rectangularResult(z,false);
        return polarResult(z);
    }
    private boolean complexMathOutput(){
        return !enhanced()&&naturalOutput&&!linearOutput&&("Complex".equals(mode)||"CMPLX".equals(mode))&&
            (display.mode()==DisplayFormat.Mode.NORM1||display.mode()==DisplayFormat.Mode.NORM2);
    }
    private String polarResult(Complex z){
        if(!enhanced()){
            Complex r=PhysicalRangePolicy.call("abs",z,null,angle,vars,Map.of(),false,0,profile==CalculatorProfile.ES);
            Complex theta=PhysicalRangePolicy.call("arg",z,null,angle,vars,Map.of(),false,0,profile==CalculatorProfile.ES);
            String magnitude=display.format(r);
            if(complexMathOutput()&&pureRationalComplexSource(input())){
                String root=knownRadical(r.decimalValue());
                if(root!=null)magnitude=root;
            }
            return magnitude+complexSeparator("∠")+display.format(theta);
        }
        double arg=z.arg();
        double theta=angle==Expression.Angle.DEG?Math.toDegrees(arg):angle==Expression.Angle.GRAD?arg*200/Math.PI:arg;
        return display.format(z.abs())+complexSeparator("∠")+display.format(theta);
    }
    private String complexSeparator(String symbol){
        return separateComplexLines()?"\n"+symbol:symbol;
    }
    private boolean separateComplexLines(){
        return profile==CalculatorProfile.CW&&"Complex".equals(mode)&&(!naturalOutput||linearOutput)||
            profile==CalculatorProfile.ES&&"CMPLX".equals(mode)&&linearOutput;
    }
    private String rectangularResult(Complex z,boolean exactPolarInput){
        if(separateComplexLines()&&z.im!=0)return display.formatRealComponent(z)+"\n"+display.formatImaginaryComponent(z)+"i";
        if(complexMathOutput()&&z.im!=0){
            if(exactPolarInput||input().contains("∠")){
                // The original CW and ES manuals show 2∠45 = √2+√2i.
                // Restrict the promotion to explicit exact integer/polar
                // source and require the rounded decimal component to match.
                String source=input().replace(" ","");
                if(source.matches("[0-9]+∠[+−-]?[0-9]+")){
                    String re=knownRadical(z.realDecimalValue()),im=knownRadical(z.imaginaryDecimalValue()==null?null:z.imaginaryDecimalValue().abs());
                    if(re!=null&&im!=null)return re+(z.im<0?" − ":" + ")+im+"i";
                }
            }
            String exact=exactRectangularSource(input(),z);
            if(exact!=null)return exact;
        }
        return enhanced()?display.complex(z):display.complexPhysical(z);
    }
    private String knownRadical(BigDecimal value){
        if(value==null||value.signum()==0||value.abs().compareTo(BigDecimal.valueOf(32))>0)return null;
        int k=(int)Math.round(value.doubleValue()*value.doubleValue());
        int root=(int)Math.sqrt(k);
        if(k<2||k>999||root*root==k)return null;
        java.math.MathContext mc=new java.math.MathContext(profile==CalculatorProfile.ES?15:23,java.math.RoundingMode.HALF_UP);
        BigDecimal expected=BigDecimal.valueOf(k).sqrt(mc);
        return expected.compareTo(value.abs())==0?(value.signum()<0?"−":"")+"√"+k:null;
    }
    private static String expandedExactSource(String source){
        return source.replace(" ","").replace("−","-").replace("×","*").replace("÷","/")
            .replace(PhysicalPowerToken.token(-1),"^(-1)").replace(PhysicalPowerToken.token(2),"^2").replace(PhysicalPowerToken.token(3),"^3");
    }
    private static boolean pureRationalComplexSource(String source){
        String x=expandedExactSource(source);
        return x.length()<=256&&x.contains("i")&&x.matches("[0-9i+*/^()-]+");
    }
    /** Source proof for explicit rectangular sums. Avoid guessing a surd or
     * re-evaluating a random number, variable or other stateful expression. */
    private String exactRectangularSource(String source,Complex z){
        if(z.realDecimalValue()==null||z.imaginaryDecimalValue()==null)return null;
        String x=expandedExactSource(source);
        if(x.isEmpty()||x.length()>256||!x.contains("i"))return null;
        String a=null,b=null;
        if(pureRationalComplexSource(x)&&(x.contains("/")||x.contains("^"))){
            a=FractionMath.formatPhysical(Complex.physicalDecimal(z.realDecimalValue(),profile==CalculatorProfile.ES),false,null);
            b=FractionMath.formatPhysical(Complex.physicalDecimal(z.imaginaryDecimalValue(),profile==CalculatorProfile.ES),false,null);
        }else if(x.replace("sqrt","").replace("√","").replace("π","").matches("[0-9i+*/^()-]+")){
            StringBuilder real=new StringBuilder(),imag=new StringBuilder();
            int depth=0,start=0;boolean valid=true;
            for(int j=0;j<=x.length();j++){
                char c=j==x.length()?'+':x.charAt(j);
                if(c=='(')depth++;else if(c==')')depth--;
                if((j==x.length()||((c=='+'||c=='-')&&depth==0&&j>start))&&depth==0){
                    String term=x.substring(start,j);start=j;
                    if(term.isEmpty()){valid=false;break;}
                    boolean imaginary=term.endsWith("i");
                    if(imaginary)term=term.substring(0,term.length()-1);
                    if(term.contains("i")){valid=false;break;}
                    if(imaginary&&term.endsWith("*"))term=term.substring(0,term.length()-1);
                    if(imaginary&&(term.isEmpty()||term.equals("+")||term.equals("-")))term+="1";
                    StringBuilder dest=imaginary?imag:real;
                    if(dest.length()>0&&!term.startsWith("+")&&!term.startsWith("-"))dest.append('+');
                    dest.append(term);
                }
            }
            if(valid&&depth==0){
                a=exactComponent(real.length()==0?"0":real.toString(),z.realDecimalValue());
                b=exactComponent(imag.length()==0?"0":imag.toString(),z.imaginaryDecimalValue());
            }
        }
        boolean specialA=a!=null&&(a.contains("/")||a.contains("√")||a.contains("π"));
        boolean specialB=b!=null&&(b.contains("/")||b.contains("√")||b.contains("π"));
        if(!specialA&&!specialB)return null;
        if(!specialA)a=display.formatRealComponent(z);
        if(!specialB)b=display.format(Complex.physicalDecimal(z.imaginaryDecimalValue().abs(),profile==CalculatorProfile.ES));
        else if(b.startsWith("-")||b.startsWith("−"))b=b.substring(1);
        if(b.equals("1"))b="";
        if(z.realDecimalValue().signum()==0)return (z.im<0?"−":"")+b+"i";
        return a+(z.im<0?" − ":" + ")+b+"i";
    }
    private String exactComponent(String source,BigDecimal expected){
        try{
            Complex value=MathIOEvaluator.calculate(MathIODocument.parse(source),angle,Map.of(),Map.of(),true,true,profile==CalculatorProfile.ES).value;
            BigDecimal decimal=value.decimalValue()!=null?value.decimalValue():BigDecimal.valueOf(value.re);
            if(decimal.compareTo(expected)!=0)return null;
            return SymbolicMath.formatPhysical(source,angle,expected.doubleValue(),false);
        }catch(RuntimeException notProven){return null;}
    }
    public void setComplexPolar(boolean polar){complexPolar=polar;}
    public boolean mixedFractions(){return mixedFractions;}
    public void setMixedFractions(boolean mixed){mixedFractions=mixed;}
    public void setEngineeringSymbols(boolean enabled){engineerSymbols=enabled;display.setEngineeringSymbols(profile==CalculatorProfile.CW&&enabled);reformatResult();}
    public boolean engineeringSymbols(){return engineerSymbols;}
    public void setSmallLineFont(boolean enabled){smallLineFont=enabled;}
    public boolean smallLineFont(){return smallLineFont;}
    private int cwContrast=4;
    public int cwContrast(){return cwContrast;}
    public void setCwContrast(int level){cwContrast=Math.max(0,Math.min(8,level));}
    // Desktop-wide touch preference, intentionally not a physical-profile
    // calculator setting or resettable memory register.
    private boolean desktopLargeKeys;
    public boolean desktopLargeKeys(){return desktopLargeKeys;}
    public void setDesktopLargeKeys(boolean enabled){desktopLargeKeys=enabled;}
    private float desktopLcdScale=1f;
    public float desktopLcdScale(){return desktopLcdScale;}
    public void setDesktopLcdScale(float scale){
        desktopLcdScale=Float.isFinite(scale)?Math.max(.85f,Math.min(1.4f,scale)):1f;
    }
    /** CW reset scopes mirror the shared Android CwResetPolicy categories. */
    public void reset(int kind){
        if(kind<0||kind>2)throw new IllegalArgumentException("Reset kind");
        if(kind==0||kind==2){
            angle=Expression.Angle.DEG;
            display.set(DisplayFormat.Mode.NORM1,4);
            display.setDecimalComma(false);display.setDigitSeparator(false);
            // Reset only the selected calculator, never another virtual device.
            if(functionSlot(profile)>=0)selectInputOutput(0);
            engineerSymbols=false;display.setEngineeringSymbols(false);mixedFractions=false;complexPolar=false;smallLineFont=false;statFrequencyDefault=false;
            cwQrVersion=DEFAULT_CW_QR_VERSION;
            if(kind==2&&profile!=CalculatorProfile.CW)autoPowerOffMinutes=10;
        }
        if(kind==0||kind==2){
            storedMatrices.clear();storedVectors.clear();matrixDecimals.clear();vectorDecimals.clear();storedNumberTable=null;distributionParameterMemory.clear();
            clearActiveFunctionDefinitions();tableType=profile==CalculatorProfile.ES?NumberTable.F_ONLY:NumberTable.BOTH;resetTableRange();
        }
        if(kind==1||kind==2){
            for(String variable:vars.keySet())vars.put(variable,Complex.ZERO);
            exactVariables.clear();answer=Complex.ZERO;
        }
        if(kind==0||kind==2||profile==CalculatorProfile.ES)resetPhysicalReplay();
        if(kind==2){history.clear();studioLog.remove(profile);if(enhanced()){enhancedTableLimit=0;enhancedLcdFontChoice=1;enhancedTableVisibleRows=0;enhancedShiftLegendChoice=2;}}
        clearEntry();status="Reset completed";
    }
    public Complex variable(String name){
        if(name==null||name.isEmpty())throw new IllegalArgumentException("Variable");
        return vars.getOrDefault(name.toLowerCase(java.util.Locale.ROOT),Complex.ZERO);
    }
    public void adjustMemory(int direction){
        if(direction!=1&&direction!=-1)throw new IllegalArgumentException("Memory sign");
        if(!showingResult&&!input().isBlank())evaluate();
        if(!input().isBlank()&&!validResultForFormat())return;
        Complex current=variable("m");
        try{
            Complex updated=physicalNumericValue(current.add(answer.scale(direction)));
            storeVariable("M",updated);status="M = "+display.complex(updated);
        }catch(ArithmeticException ex){presentResult("Math ERROR");status="Memory overflow";}
    }
    private final Map<String,String> exactVariables=new LinkedHashMap<>();
    public void storeVariable(String name,Complex value){storeVariableExact(name,value,null);}
    public void storeVariableExact(String name,Complex value,String exact){
        if(name==null||!name.matches("[a-zA-Z]"))throw new IllegalArgumentException("Variable");
        if(value==null||!value.finite())throw new IllegalArgumentException("Finite variable");
        String key=name.toLowerCase(java.util.Locale.ROOT);
        Complex stored=physicalNumericValue(value);vars.put(key,stored);
        exactVariables.remove(key);
        if(profile==CalculatorProfile.CW&&validExactVariable(exact,stored))exactVariables.put(key,exact);
    }
    /** Only retain proven forms attached to numerical memory. Saved data is
     * validated independently; never infer a radical from approximate digits. */
    static boolean validExactVariable(String exact,Complex value){
        if(exact==null||exact.length()>48||value==null||!value.finite()||value.im!=0||
                !(exact.contains("/")||exact.contains("√")||exact.contains("π"))||
                !exact.matches("[0-9 √π+−/-]+"))return false;
        try{
            String source=exactDisplaySource(exact);
            double expected=Expression.eval(source,Expression.Angle.RAD).re;
            return Double.isFinite(expected)&&Math.abs(expected-value.re)<=Math.max(Math.abs(value.re),1e-99)*1e-12;
        }catch(RuntimeException invalid){return false;}
    }
    private static String exactDisplaySource(String exact){
        return FractionMath.convertExact(exact,false,exact).replace('−','-').replaceAll("√([0-9]+)","sqrt($1)");
    }
    private static final java.util.regex.Pattern MEMORY_EXACT_LEX=java.util.regex.Pattern.compile(
        "(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[Ee][+-]?[0-9]+)?|[A-Za-z][A-Za-z0-9_]*|[π+−*/×÷^!%(),.\\-\uE1A0-\uE1A2]|\\s+");
    /** Substitute only source-proven memory operands, in a distinct symbolic
     * calculation. Never change the numeric evaluation, or a locally bound
     * variable of a calculus expression or user-defined function. */
    private String exactMemoryExpression(String source,Complex value){
        if(profile!=CalculatorProfile.CW||value.im!=0||exactVariables.isEmpty())return null;
        java.util.regex.Matcher token=MEMORY_EXACT_LEX.matcher(source);
        StringBuilder substituted=new StringBuilder();
        int position=0;boolean replaced=false;
        java.util.Set<String> functions=java.util.Set.of("sqrt","cbrt","mixed","abs","nroot","root","pow","pow10","log","logab","logb","ln","sin","cos","tan","asin","acos","atan");
        while(position<source.length()){
            token.region(position,source.length());
            if(!token.lookingAt())return null;
            String part=token.group(),name=part.toLowerCase(java.util.Locale.ROOT);
            position=token.end();
            if(name.matches("ans|[a-fxyz]")){
                String exact=exactVariables.get(name);Complex stored=vars.get(name);
                if(validExactVariable(exact,stored)){
                    substituted.append('(').append(exactDisplaySource(exact)).append(')');
                    replaced=true;
                }else if(stored!=null&&stored.im==0&&stored.decimalValue()!=null&&stored.decimalValue().stripTrailingZeros().scale()<=0){
                    // Stored integers are their own exact values, even when
                    // there is no separate non-integer symbolic form.
                    substituted.append('(').append(stored.decimalValue().toPlainString()).append(')');
                }else return null;
            }else if(Character.isLetter(part.charAt(0))&&part.charAt(0)!='π'){
                // Only deterministic mathematical calls whose arguments use
                // ordinary outer memory. Do not capture f/g or summation x.
                if(!functions.contains(name)||position>=source.length()||source.charAt(position)!='(')return null;
                substituted.append(part);
            }else substituted.append(part);
            if(substituted.length()>256)return null;
        }
        if(!replaced)return null;
        String exact=SymbolicMath.formatPhysical(substituted.toString(),angle,value.re,mixedFractions);
        return validExactVariable(exact,value)?exact:null;
    }
    String exactVariableResult(String source,Complex value){
        if(profile!=CalculatorProfile.CW||value.im!=0)return null;
        String exact=SymbolicMath.formatPhysical(source,angle,value.re,mixedFractions);
        if(exact==null)exact=exactMemoryExpression(source,value);
        if(exact==null&&FractionMath.fractionExpression(source))exact=FractionMath.formatPhysical(value,mixedFractions,null);
        return validExactVariable(exact,value)?exact:null;
    }
    String formatStoredVariable(String name,DisplayFormat formatter){
        String exact=profile==CalculatorProfile.CW?exactVariables.get(name.toLowerCase(java.util.Locale.ROOT)):null;
        return exact!=null?FractionMath.convertExact(exact,mixedFractions,exact):formatVariable(variable(name),formatter);
    }
    /** Reopen an Enhanced history expression in the normal AST editor. */
    public void restoreHistoryExpression(int index){
        if(!enhanced())throw new IllegalStateException("Enhanced only");
        if(index<0||index>=history.size())throw new IndexOutOfBoundsException(index);
        HistoryItem item=new java.util.ArrayList<>(history).get(index);
        selectMode("Calculate");setInput(item.expression);
    }

    public int enhancedTableLimit(){return enhancedTableLimit;}
    public void setEnhancedTableLimit(int limit){
        if(!enhanced())throw new IllegalStateException("Extended Table capacity is Enhanced-only");
        TableDisplayOptions.maximumRows(true,NumberTable.F_ONLY,limit);
        enhancedTableLimit=limit;
    }
    public int tableLimit(int type){return TableDisplayOptions.maximumRows(cwLayout(),type,enhanced()?enhancedTableLimit:0);}
    private final StringBuilder input = new StringBuilder();
    // Logical expression and physical LCD conversion token are intentionally
    // separate, as in Android MainActivity 4.21.37. No arithmetic precision
    // is lost to the human-readable label, and edits invalidate the label.
    private String conversionExpression="",conversionLabel="";
    public String lcdInput(){
        if(activeEsComplexOverride())return input()+(esComplexOverride?"→r∠θ":"→a+bi");
        return !conversionLabel.isEmpty()&&input.toString().equals(conversionExpression)?conversionLabel:EsScientificToken.display(input());
    }
    private void invalidateConversion(){conversionExpression="";conversionLabel="";}
    /** Android MainActivity.catalogInsert: the same MathIO template must be created
     * whether it came from CATALOG or the calculator keypad. The old Windows
     * path appended bare prefixes and lost the editable denominator/arguments. */
    public void insertCatalogToken(String token){
        if(token==null||token.isEmpty())return;
        if(profile==CalculatorProfile.CW&&token.length()==1){
            if(CwScientificToken.isConversion(token.charAt(0))&&(showingResult||input().isBlank()))setInput("Ans");
            else if((EngineeringSymbols.isToken(token.charAt(0))||PhysicalPowerToken.isToken(token.charAt(0))||"!%°ʳᵍ".indexOf(token.charAt(0))>=0)&&showingResult)setInput("Ans");
        }
        if(naturalInput){
            switch(token){
                case "^2":if(!enhanced())preparePostfixAnswer();naturalEdit(editor->editor.fixedPower(2));return;
                case "^3":if(!enhanced())preparePostfixAnswer();naturalEdit(editor->editor.fixedPower(3));return;
                case "10^(":case "pow10(":if(enhanced())naturalEdit(MathIOEditingSession::tenPower);else naturalEdit(editor->editor.insertTemplate("pow10()",6));return;
                case "logab(":naturalEdit(editor->editor.insertTemplate("logab(,)",6));return;
                case "root(":case "nroot(":naturalEdit(editor->editor.insertTemplate("nroot(,)",6));return;
                case "sqrt(":naturalEdit(editor->editor.insertTemplate("sqrt()",5));return;
                case "cbrt(":naturalEdit(editor->editor.insertTemplate("cbrt()",5));return;
                case "abs(":naturalEdit(editor->editor.insertTemplate("abs()",4));return;
                default:break;
            }
        }
        append(!enhanced()&&token.equals("10^(")?"pow10(":token);
    }
    /** Android's natural-display CATALOG calculus entries use the existing AST
     * math templates. Non-natural input opens a form on Android; do not silently
     * write an incomplete expression when Windows has no equivalent form. */
    public boolean insertCatalogCalculus(String action){
        if(!naturalInput){
            if(enhanced())return false;
            String command=switch(action){case "DERIVATIVE"->"diff(";case "INTEGRAL"->"intg(";case "SUMMATION"->"sigma(";default->null;};
            if(command==null)return false;append(command);return true;
        }
        switch(action){
            case "DERIVATIVE":naturalEdit(MathIOEditingSession::derivative);return true;
            case "INTEGRAL":naturalEdit(MathIOEditingSession::integral);return true;
            case "SUMMATION":naturalEdit(MathIOEditingSession::summation);return true;
            default:return false;
        }
    }
    public void insertCwConversion(int category,int entry){
        if(profile==CalculatorProfile.CW){insertCatalogToken(CwScientificToken.conversion(category,entry));return;}
        String prior=input();
        String expr=com.novacalc.app.math.CwCatalogData.applyExpression(category,entry,prior);
        String label=com.novacalc.app.math.CwCatalogData.presentation(category,entry,prior);
        setInput(expr);conversionExpression=expr;conversionLabel=label;
    }
    public void insertEsMetricCode(int code){
        if(showingResult||input().isBlank())setInput("Ans");
        append(EsScientificToken.conversion(code));
    }
    public void insertEsConversion(int index){
        String prior=input();
        String expr=com.novacalc.app.math.UnitConversions.applyExpression(index,prior);
        String label=com.novacalc.app.math.UnitConversions.presentation(index,prior);
        setInput(expr);conversionExpression=expr;conversionLabel=label;
    }
    // Same authoritative AST editing session used by Android MainActivity.
    private final MathIOEditingSession mathEditor=new MathIOEditingSession();
    private boolean pendingNaturalIns;
    private boolean overwriteInput;
    public boolean naturalInsPending(){return pendingNaturalIns&&naturalInput&&!enhanced();}
    public boolean overwriteInput(){return !naturalInput&&overwriteInput&&!enhanced();}
    public boolean inputLimitWarning(){return profile==CalculatorProfile.ES&&esExpressionBytes(input.toString())>=89;}
    // ES PLUS colon expressions are executed one statement per physical "=".
    // Keep the pending statement index separate from Ans, history and the editor.
    private int esNextStatement;
    boolean esStatementPending(){return profile==CalculatorProfile.ES&&esNextStatement>0&&showingResult&&errorState==null;}
    private record EsStatement(String expression,int offset){}
    private static java.util.List<EsStatement> esStatements(String source){
        java.util.ArrayList<EsStatement> out=new java.util.ArrayList<>();
        int depth=0,start=0;
        for(int i=0;i<=source.length();i++){
            char c=i==source.length()?':':source.charAt(i);
            if(c=='(')depth++;
            else if(c==')'&&--depth<0)throw new IllegalArgumentException("Unbalanced parentheses");
            if(c==':'&&depth==0){out.add(new EsStatement(source.substring(start,i),start));start=i+1;}
        }
        if(depth!=0)throw new IllegalArgumentException("Unbalanced parentheses");
        return out;
    }
    /** Failed physical scientific calculation, including recoverable expression location. */
    public record ErrorState(String label,String source,int caret,boolean parserLocated,String detail){}
    private ErrorState errorState;
    public ErrorState errorState(){return errorState;}
    public boolean recoverError(){
        if(errorState==null)return false;
        int at=errorState.caret();errorState=null;esNextStatement=0;
        mathEditor.placeCaret(at);cursor=mathEditor.caret();showingResult=false;result="";resultPage=0;
        status="Ready to correct expression";return true;
    }
    private boolean publishMathIO(){
        if(profile==CalculatorProfile.ES&&esExpressionBytes(mathEditor.source())>99){
            mathEditor.loadLegacy(input.toString(),Math.min(cursor,input.length()));
            status="Expression input is limited to 99 bytes";
            return false;
        }
        errorState=null;esNextStatement=0;invalidateConversion();replayIndex=-1;displayedScalar=null;displayedExact=null;
        input.setLength(0);input.append(mathEditor.source());cursor=mathEditor.caret();
        showingResult=false;resultPage=0;return true;
    }
    private static final java.util.regex.Pattern LINEAR_TOKEN=java.util.regex.Pattern.compile("(?i)(?:[a-z][a-z0-9]*\\(|Ans|Ran#|rand|nPr|nCr)");
    private static int linearTokenEnd(String source,int at){
        if(at>=source.length())return source.length();
        java.util.regex.Matcher m=LINEAR_TOKEN.matcher(source);m.region(at,source.length());
        if(m.lookingAt())return m.end();
        return source.offsetByCodePoints(Math.max(0,at),1);
    }
    private static int linearTokenStart(String source,int caret){
        int at=0;while(at<caret){int next=linearTokenEnd(source,at);if(next>=caret)return at;at=next;}return 0;
    }
    static int esExpressionBytes(String source){
        // Manual says most numeral/symbol/function tokens are one byte,
        // some templates cost several; this is a canonical-token estimate.
        int units=0;for(int at=0;at<source.length();){if(!Character.isWhitespace(source.charAt(at)))units++;at=linearTokenEnd(source,at);}return units;
    }
    public MathIOEditingSession mathEditor(){return mathEditor;}
    public void undo(){if(mathEditor.undo())publishMathIO();}
    public void redo(){if(mathEditor.redo())publishMathIO();}

    private final Map<String, Complex> vars = new LinkedHashMap<>();
    private final DisplayFormat display = new DisplayFormat();
    private CalculatorProfile profile = CalculatorProfile.ES;
    public static final class HistoryItem {
        public final String expression, formattedResult;
        final Complex value;
        final String exact;
        HistoryItem(String expression,String formattedResult,Complex value,String exact){
            this.expression=expression;this.formattedResult=formattedResult;this.value=value;this.exact=exact;
        }
    }
    private final Deque<HistoryItem> history=new ArrayDeque<>();
    private final java.util.ArrayList<HistoryItem> physicalReplay=new java.util.ArrayList<>();
    private int replayIndex=-1;
    boolean replayPrevious(){return !physicalReplay.isEmpty()&&replayIndex<physicalReplay.size()-1;}
    boolean replayNext(){return replayIndex>0;}
    private boolean replayMove(int step){
        if(physicalReplay.isEmpty()||!supportsScalarEntry())return false;
        if((step<0&&!replayPrevious())||(step>0&&!replayNext()))return true;
        replayIndex+=step<0?1:-1;esNextStatement=0;
        HistoryItem event=physicalReplay.get(replayIndex);
        mathEditor.loadLegacy(event.expression,event.expression.length());
        input.setLength(0);input.append(event.expression);cursor=mathEditor.caret();
        invalidateConversion();result=event.formattedResult;displayedScalar=event.value;displayedExact=event.exact;
        showingResult=true;resultPage=0;
        status="Replay "+(replayIndex+1)+" of "+physicalReplay.size();return true;
    }
    /** Older replay pairs above the active pair; newest first for bottom-up LCD placement. */
    java.util.List<HistoryItem> previousLinearPairs(int count){
        int first=Math.max(0,replayIndex+1);
        if(replayIndex<0&&showingResult)first=1;
        first=Math.min(first,physicalReplay.size());
        return java.util.List.copyOf(physicalReplay.subList(first,Math.min(first+count,physicalReplay.size())));
    }
    private void resetPhysicalReplay(){physicalReplay.clear();replayIndex=-1;}
    private final Map<CalculatorProfile,Deque<HistoryItem>> studioLog=new java.util.EnumMap<>(CalculatorProfile.class);
    java.util.List<HistoryItem> studioLog(){
        Deque<HistoryItem> entries=studioLog.get(profile);
        return entries==null?java.util.List.of():java.util.List.copyOf(entries);
    }
    private static final int HISTORY_LIMIT=100; // Android MainActivity retains 100 results.
    private String mode = ES_MODES[0];
    private Expression.Angle angle = Expression.Angle.DEG;
    private Complex answer = Complex.ZERO;
    // A recalled result is visible but must not replace Ans. FORMAT and S⇔D
    // operate on this display snapshot, including its original symbolic form.
    private Complex displayedScalar;
    private String displayedExact;
    private String result = "0";
    private String status = "Ready · AST calculator";
    private boolean shift, alpha, hyperbolic, powered = true, showingResult = true;
    private int resultPage = 0, cursor = 0;

    /** A virtual scientific device has independent settings and memory, just
     * as two different physical calculators do. Desktop LCD scale remains an
     * application accessibility preference, not a device memory. */
    record DeviceMemory(Map<String,Complex> variables,Map<String,String> exactVariables,Complex answer,Map<String,double[][]> matrices,
                        Map<String,double[]> vectors,Map<String,BigDecimal[][]> matrixDecimals,Map<String,BigDecimal[]> vectorDecimals,Map<String,String> distribution,
                        Expression.Angle angle,DisplayFormat.Mode format,int digits,
                        boolean decimalComma,boolean digitSeparator,boolean mixedFractions,
                        boolean complexPolar,boolean statFrequency,boolean engineeringSymbols,
                        boolean smallFont,int contrast,int qrVersion,int autoOff,
                        int tableType,java.math.BigDecimal tableStart,java.math.BigDecimal tableEnd,java.math.BigDecimal tableStep) {}
    private final Map<CalculatorProfile,DeviceMemory> scientificMemory=new java.util.EnumMap<>(CalculatorProfile.class);
    private static Map<String,Complex> blankVariableBank(){
        Map<String,Complex> result=new LinkedHashMap<>();
        for(String name:new String[]{"a","b","c","d","e","f","x","y","z","m","ans"})result.put(name,Complex.ZERO);
        return result;
    }
    static DeviceMemory defaultMemory(CalculatorProfile target){
        return new DeviceMemory(blankVariableBank(),Map.of(),Complex.ZERO,Map.of(),Map.of(),Map.of(),Map.of(),Map.of(),
            Expression.Angle.DEG,DisplayFormat.Mode.NORM1,4,false,false,false,false,false,false,false,
            4,DEFAULT_CW_QR_VERSION,10,target==CalculatorProfile.ES?NumberTable.F_ONLY:NumberTable.BOTH,java.math.BigDecimal.ONE,java.math.BigDecimal.valueOf(5),java.math.BigDecimal.ONE);
    }
    private static Map<String,double[][]> copyMatrices(Map<String,double[][]> source){
        Map<String,double[][]> result=new LinkedHashMap<>();
        source.forEach((key,value)->result.put(key,Arrays.stream(value).map(double[]::clone).toArray(double[][]::new)));
        return result;
    }
    private static Map<String,double[]> copyVectors(Map<String,double[]> source){
        Map<String,double[]> result=new LinkedHashMap<>();source.forEach((key,value)->result.put(key,value.clone()));
        return result;
    }
    private DeviceMemory captureMemory(){
        java.math.BigDecimal[] range=exactTableRange();
        return new DeviceMemory(new LinkedHashMap<>(vars),new LinkedHashMap<>(exactVariables),answer,copyMatrices(storedMatrices),copyVectors(storedVectors),decimalMatrices(),decimalVectors(),
            new LinkedHashMap<>(distributionParameterMemory),angle,display.mode(),display.digits(),display.decimalComma(),display.digitSeparator(),
            mixedFractions,complexPolar,statFrequencyDefault,engineerSymbols,smallLineFont,cwContrast,cwQrVersion,autoPowerOffMinutes,
            tableType,range[0],range[1],range[2]);
    }
    DeviceMemory memoryFor(CalculatorProfile target){
        if(functionSlot(target)<0)throw new IllegalArgumentException("Scientific profile required");
        return profile==target?captureMemory():scientificMemory.getOrDefault(target,defaultMemory(target));
    }
    void restoreMemoryFor(CalculatorProfile target,DeviceMemory memory){
        if(functionSlot(target)<0)throw new IllegalArgumentException("Scientific profile required");
        scientificMemory.put(target,memory);
        if(profile==target)applyMemory(memory);
    }
    private void applyMemory(DeviceMemory m){
        vars.clear();vars.putAll(m.variables());answer=m.answer();vars.put("ans",answer);
        exactVariables.clear();exactVariables.putAll(m.exactVariables());
        storedMatrices.clear();storedMatrices.putAll(copyMatrices(m.matrices()));
        storedVectors.clear();storedVectors.putAll(copyVectors(m.vectors()));
        matrixDecimals.clear();m.matrixDecimals().forEach((key,value)->matrixDecimals.put(key,DecimalLinearAlgebra.copy(value)));
        vectorDecimals.clear();m.vectorDecimals().forEach((key,value)->vectorDecimals.put(key,DecimalLinearAlgebra.copy(value)));
        distributionParameterMemory.clear();distributionParameterMemory.putAll(m.distribution());
        angle=m.angle();display.setPhysicalDigits(profile==CalculatorProfile.CW||profile==CalculatorProfile.ES);display.set(m.format(),m.digits());display.setDecimalComma(m.decimalComma());display.setDigitSeparator(m.digitSeparator());
        mixedFractions=m.mixedFractions();complexPolar=m.complexPolar();statFrequencyDefault=m.statFrequency();
        engineerSymbols=m.engineeringSymbols();display.setEngineeringSymbols(profile==CalculatorProfile.CW&&engineerSymbols);smallLineFont=m.smallFont();cwContrast=m.contrast();
        cwQrVersion=m.qrVersion();autoPowerOffMinutes=m.autoOff();
        tableType=m.tableType();setExactTableRange(m.tableStart(),m.tableEnd(),m.tableStep());
    }
    public DesktopModel() {vars.putAll(blankVariableBank());display.setPhysicalDigits(true);}
    public Profile profile(){return Profile.valueOf(profile.id);}
    public CalculatorProfile calculatorProfile(){return profile;}
    public boolean cwLayout(){return profile.cwLayout;}
    public boolean enhanced(){return profile.extendedFeatures;}
    public java.util.List<HistoryItem> history(){return java.util.Collections.unmodifiableList(new java.util.ArrayList<>(history));}
    public String mode(){return mode;}
    public String[] modes(){return (profile == CalculatorProfile.ES ? ES_MODES : CW_APPS).clone();}
    public Map<String,Complex> variables(){return Collections.unmodifiableMap(vars);}
    public String input(){return input.toString();}
    public int cursor(){return cursor;}
    public String result(){return result;}
    public Complex answer(){return answer;}
    public String status(){return status;}
    public boolean isPowered(){return powered;}
    public boolean shift(){return shift;}
    public boolean alpha(){return alpha;}
    public Expression.Angle angle(){return angle;}
    public DisplayFormat format(){return display;}
    public boolean showingResult(){return showingResult;}
    public boolean supportsScalarEntry(){return "COMP".equals(mode)||"CMPLX".equals(mode)||"Calculate".equals(mode)||"Complex".equals(mode);}

    public void switchProfile(Profile next){
        if(next==null)throw new IllegalArgumentException("Profile");
        switchCalculatorProfile(CalculatorProfile.valueOf(next.name()));
    }
    public void switchCalculatorProfile(CalculatorProfile next){
        if(next==null)throw new IllegalArgumentException("Profile");
        rememberFunctions();
        if(profile!=next){
            if(functionSlot(profile)>=0)scientificMemory.put(profile,captureMemory());
            profile=next;
            applyMemory(functionSlot(next)>=0?scientificMemory.getOrDefault(next,defaultMemory(next)):defaultMemory(next));
        }
        recallFunctions();mode=profile==CalculatorProfile.ES?ES_MODES[0]:CW_APPS[0];
        if(profile==CalculatorProfile.ES||profile==CalculatorProfile.CW||profile==CalculatorProfile.ENHANCED)
            applyInputOutput(physicalInputOutput(),false);
        storedNumberTable=null;
        resetPhysicalReplay();clearEntry();history.clear();shift=false;alpha=false;hyperbolic=false;powered=true;overwriteInput=false;
        status=profile==CalculatorProfile.ES?"fx-991ES profile":
                profile==CalculatorProfile.CW?"fx-991CW profile":"ArcMath Advanced (CW layout)";
    }
    public void selectMode(String name){
        if(!Arrays.asList(modes()).contains(name))throw new IllegalArgumentException("Unknown mode: "+name);
        if(!mode.equals(name))resetPhysicalReplay();
        mode=name;clearEntry();status=supportsScalarEntry()?"AST expression entry ready":
            "Mode selected; editor opens in this window";
    }
    public void clearEntry(){
        endEngineeringConversion();
        esComplexOverride=null;esComplexSource="";
        errorState=null;esNextStatement=0;invalidateConversion();replayIndex=-1;displayedScalar=null;displayedExact=null;
        input.setLength(0);cursor=0;resultPage=0;showingResult=false;result="";
        mathEditor.loadLegacy("",0);pendingNaturalIns=false;
    }
    /** HOME switches app using the same mode cleanup path; enhanced history survives. */
    public void home(){
        clearEntry();shift=false;alpha=false;
        // Android CW clears ordinary calculation history on HOME, but
        // NovaCalc Enhanced preserves its extended history across HOME.
        if(cwLayout()&&!enhanced()){history.clear();resetPhysicalReplay();}
        status="HOME ready";
    }
    public void quickSwitch(String app){
        if(!cwLayout())throw new IllegalStateException("Quick switch requires CW layout");
        // Android clears Table rows/range when leaving that app, while keeping
        // f(x), g(x), and the Table Type. A return to the SAME app retains rows.
        // Android CW invalidates only the transient answer registers on app changes.
        if(!mode.equals(app)){
            storedMatrices.remove("MatAns");storedVectors.remove("VctAns");matrixDecimals.remove("MatAns");vectorDecimals.remove("VctAns");
        }
        if("Table".equals(mode)&&!"Table".equals(app)){
            storedNumberTable=null;resetTableRange();
        }
        home();selectMode(app);
    }
    public String fullResult(){return result;}
    /** Change only the visible result representation; never recompute or round Ans. */
    public void presentResult(String rendered){
        if(rendered==null)throw new IllegalArgumentException("Rendered result");
        errorState=null;result=rendered;showingResult=true;resultPage=0;
    }

    public int resultPageIndex(){return resultPage;}
    public void setInput(String expression){
        if(expression==null)throw new IllegalArgumentException("Expression");
        mathEditor.loadLegacy(expression,expression.length());publishMathIO();
    }
    public void setAngle(Expression.Angle next){if(next==null)throw new IllegalArgumentException("Angle");angle=next;status="Angle: "+next;}
    public void setFormat(DisplayFormat.Mode mode,int digits){if(profile==CalculatorProfile.ES)resetPhysicalReplay();display.set(mode,digits);reformatResult();status="Display: "+mode;}
    Complex visibleScalar(){return displayedScalar!=null?displayedScalar:answer;}
    String exactVisibleForm(){return displayedExact;}
    boolean validResultForFormat(){return showingResult&&errorState==null&&!result.startsWith("ERROR")&&!result.endsWith("ERROR");}
    public void reformatResult(){
        if(errorState!=null)return;
        if(validResultForFormat())result=complexResultText(visibleScalar());
        resultPage=0;
    }
    void formatStandard(){
        if(validResultForFormat())presentResult(displayedExact!=null?displayedExact:complexResultText(visibleScalar()));
    }
    void formatRectangular(){
        if(validResultForFormat())presentResult(rectangularResult(visibleScalar(),input.indexOf("∠")>=0));
    }
    void formatPolar(){if(validResultForFormat())presentResult(polarResult(visibleScalar()));}
    void formatFraction(boolean mixed){
        if(!validResultForFormat()||displayedScalar==null)return;
        String fallback=complexResultText(visibleScalar());
        String exact=FractionMath.convertExact(displayedExact,mixed,null);
        presentResult(exact!=null?exact:enhanced()?FractionMath.format(visibleScalar().re,mixed,fallback):FractionMath.formatPhysical(visibleScalar(),mixed,fallback));
    }
    private void formatEsToggle(boolean mix){
        if(!validResultForFormat()||displayedScalar==null)return;
        if(mix){
            if(displayedExact==null||!displayedExact.contains("/"))return;
            String fallback=complexResultText(visibleScalar());
            String improper=FractionMath.convertExact(displayedExact,false,null);
            String mixed=FractionMath.convertExact(displayedExact,true,null);
            if(improper==null||mixed==null){
                improper=FractionMath.format(visibleScalar().re,false,fallback);
                mixed=FractionMath.format(visibleScalar().re,true,fallback);
            }
            if(improper.contains("/")&&mixed.contains("/"))presentResult(result.equals(mixed)?improper:mixed);
        }else if(displayedExact!=null){
            if(result.contains("/")||result.contains("√")||result.contains("π"))reformatResult();
            else presentResult(displayedExact);
        }
    }
    public void setDecimalComma(boolean value){display.setDecimalComma(value);}
    public void setDigitSeparator(boolean value){display.setDigitSeparator(value);}
    /** Android accept(Complex.real(...)): an app's scalar result updates Ans.
     * The active LCD page stays owned by its mode controller. */
    void acceptModeScalar(double value){acceptModeComplex(Complex.real(value));}
    /** Android accept(Complex) also supports complex CALC results. */
    void acceptModeComplex(Complex value){
        if(value==null)throw new ArithmeticException("Non-finite mode result");
        value=physicalNumericValue(value);
        errorState=null;answer=value;vars.put("ans",answer);exactVariables.remove("ans");
        displayedScalar=value;displayedExact=null;
        result=complexResultText(answer);resultPage=0;showingResult=true;
    }
    /** Restore saved Ans without altering the active LCD workflow. */
    void restoreAnswer(Complex next){
        if(next==null||!next.finite())throw new IllegalArgumentException("Finite answer required");
        answer=physicalNumericValue(next);vars.put("ans",answer);exactVariables.remove("ans");
    }
    public String exactAnswer(){
        if(!enhanced()&&answer.realDecimalValue()!=null){
            String re=answer.realDecimalValue().stripTrailingZeros().toString();
            return answer.im==0?re:re+(answer.im>=0?"+":"")+answer.imaginaryDecimalValue().stripTrailingZeros().toString()+"i";
        }
        return answer.re+(answer.im==0?"":(answer.im>=0?"+":"")+answer.im+"i");
    }

    /** Includes all digits of the formatted result across pages. */
    public LcdTextViewport.Page page(int columns,int rows){return LcdTextViewport.page(result,columns,rows,resultPage);}
    public void stepPage(int direction){
        int pages=profile()==Profile.CW?CwLcdPolicy.resultPage(result,0).pages:LcdTextViewport.page(result,18,2,0).pages;
        resultPage=Math.max(0,Math.min(pages-1,resultPage+direction));
    }
    private Integer engExponent;
    private java.math.BigDecimal engValue;
    private int engStandardExponent;
    public boolean engineeringConversion(){return engExponent!=null;}
    public void startEngineeringConversion(double value){startEngineeringConversion(Complex.real(value));}
    public void startEngineeringConversion(Complex value){
        engValue=value.decimalValue()!=null?value.decimalValue():java.math.BigDecimal.valueOf(value.re);
        engStandardExponent=engExponent=EngineeringSymbols.standardExponent(engValue);
        showEngineering();
    }
    private void showEngineering(){
        presentResult(display.engineeringConversion(engValue,engExponent,profile==CalculatorProfile.CW&&engineerSymbols));
    }
    public void endEngineeringConversion(){engExponent=null;}
    public boolean engineeringKey(String key){
        if(engExponent==null||"SHIFT".equals(key))return false;
        if(profile==CalculatorProfile.ES){
            if("ENG".equals(key)){
                int next=engExponent+(shift?3:-3);shift=false;
                if(next>=-99&&next<=99&&Math.abs(next-engStandardExponent)<=12){engExponent=next;showEngineering();}
                return true;
            }
            endEngineeringConversion();return false;
        }
        if("LEFT".equals(key)||"RIGHT".equals(key)){
            int next=engExponent+("LEFT".equals(key)?3:-3);
            // Keep the mantissa usable on the physical LCD.
            if(next>=-99&&next<=99&&
                (engValue.signum()==0||Math.abs(next-engStandardExponent)<=12)){
                engExponent=next;showEngineering();
            }
            return true;
        }
        if(java.util.Set.of("AC","BACK","EXE","OK","=","ON","OFF","HOME","SETTINGS","FORMAT").contains(key)){
            endEngineeringConversion();
            if("BACK".equals(key)||"EXE".equals(key)||"OK".equals(key)||"=".equals(key))return true;
            return false;
        }
        return true;
    }
    public LcdTextViewport.Page cwResultPage(){return CwLcdPolicy.resultPage(result,resultPage);}
    public void append(String token){
        if(token==null||token.isEmpty())return;
        if(errorState!=null)return;
        if(showingResult){
            if(token.matches("[+*/^−-]"))mathEditor.loadLegacy("Ans",3);
            else mathEditor.loadLegacy("",0);
        }
        boolean accepted;
        if(naturalInput){
            mathEditor.insert(token);accepted=publishMathIO();
        }else{
            String prior=mathEditor.source();int at=mathEditor.caret();
            int end=overwriteInput()?linearTokenEnd(prior,at):at;
            String next=prior.substring(0,at)+token+prior.substring(end);
            mathEditor.loadLegacy(next,at+token.length());accepted=publishMathIO();
        }
        if(accepted)status="Ready · "+angle;
    }
    private void preparePostfixAnswer(){
        if(showingResult){mathEditor.loadLegacy("Ans",3);publishMathIO();}
    }
    private void naturalEdit(java.util.function.Consumer<MathIOEditingSession> change){
        if(!naturalInput)throw new IllegalStateException("MathIO operation requires natural input");
        if(showingResult)mathEditor.loadLegacy("",0);
        change.accept(mathEditor);if(publishMathIO())status="MathIO AST editing";
    }
    /** The Casio scientific LCD has a two-digit exponent range; keep
     * Advanced's IEEE double range independent of physical profiles. */
    Complex physicalNumericValue(Complex v){
        if(!v.finite())throw new ArithmeticException("Non-finite result");
        if(profile!=CalculatorProfile.CW&&profile!=CalculatorProfile.ES)return v;
        return PhysicalRangePolicy.checked(v.inPhysicalPrecision(profile==CalculatorProfile.ES),0);
    }
    public void evaluate(){evaluate(false);}
    private void evaluate(boolean forceDecimal){
        if(!supportsScalarEntry()){
            status="Use the in-window editor for "+mode+"; this mode does not accept scalar keypad input.";
            return;
        }
        if(input.length()==0){status="Enter an expression";return;}
        int statementOffset=0;
        int nextStatement=0;
        try{
            // The Android calculation path uses the same MathIOEvaluator AST
            // and SymbolicMath exact output policy, rather than a second parser.
            String source=input.toString();
            boolean sequential=profile==CalculatorProfile.ES&&source.indexOf(':')>=0;
            if(sequential){
                var statements=esStatements(source);
                if(statements.size()<2||esNextStatement>=statements.size())throw new IllegalArgumentException("Invalid statement sequence");
                EsStatement part=statements.get(esNextStatement);
                source=part.expression();statementOffset=part.offset();
                nextStatement=esNextStatement+1<statements.size()?esNextStatement+1:0;
                if(source.isBlank())throw new IllegalArgumentException("Empty statement");
            }
            Complex candidate;
            boolean realOnly=!enhanced()&&("COMP".equals(mode)||"Calculate".equals(mode));
            PhysicalCoordinateExpression.Pair coordinate=!enhanced()&&("COMP".equals(mode)||"Calculate".equals(mode))?
                PhysicalCoordinateExpression.evaluate(source,this,vars):null;
            Map<String,Complex> coordinateStores=Collections.emptyMap();
            if(coordinate!=null)candidate=coordinate.firstValue();
            else if(realOnly&&source.indexOf(':')<0){
                MathIODocument doc=naturalInput&&!sequential?mathEditor.document():MathIODocument.parse(source);
                MathIOEvaluator.Result evaluated=MathIOEvaluator.calculateWithCoordinates(doc,angle,vars,activeFunctionDefinitions(),profile==CalculatorProfile.ES,display);
                candidate=evaluated.value;coordinateStores=evaluated.coordinateStores;
            }
            else if(naturalInput&&source.indexOf(':')<0)
                candidate=MathIOEvaluator.calculate(sequential?com.novacalc.app.math.MathIODocument.parse(source):mathEditor.document(),angle,vars,activeFunctionDefinitions(),realOnly,!enhanced(),profile==CalculatorProfile.ES,display).value;
            else{
                Complex[] statements=MathIOEvaluator.evalStatements(source,angle,vars,activeFunctionDefinitions(),realOnly,!enhanced(),profile==CalculatorProfile.ES,display);
                candidate=statements[statements.length-1];
            }
            candidate=physicalNumericValue(candidate);
            String nextResult=coordinate!=null?coordinate.display(this):source.contains("∠")&&!complexPolar&&!activeEsComplexOverride()?rectangularResult(candidate,true):complexResultText(candidate);
            // Store exact form separately even when the initial presentation
            // is decimal. Do not re-evaluate the expression or replace Ans.
            String exact=null;
            boolean displayExactInitially=true;
            if(coordinate==null&&candidate.im==0&&("COMP".equals(mode)||"Calculate".equals(mode))&&source.indexOf(':')<0){
                MathIODocument exactDocument=naturalInput&&!sequential?mathEditor.document():com.novacalc.app.math.MathIODocument.parse(source);
                exact=enhanced()?SymbolicMath.format(exactDocument,angle,candidate.re,mixedFractions):
                    SymbolicMath.formatPhysical(exactDocument,angle,candidate.re,mixedFractions);
                String decimalPattern="[+−-]?(?:[0-9]+[.][0-9]*|[.][0-9]+)";
                boolean irrationalSource=source.contains("√")||source.toLowerCase(java.util.Locale.ROOT).contains("sqrt")||source.contains("π");
                // Ran# is a three-digit discrete decimal, documented to be
                // presented as a fraction in MathO. Use the sampled value,
                // never evaluate the random expression a second time.
                boolean directRandom=!enhanced()&&com.novacalc.app.math.PhysicalRandomToken.direct(source);
                if(exact==null&&(enhanced()||!irrationalSource)&&(directRandom||FractionMath.fractionExpression(source)||source.matches(decimalPattern))){
                    String rational=enhanced()?FractionMath.format(candidate.re,mixedFractions,nextResult):FractionMath.formatPhysical(candidate,mixedFractions,nextResult);
                    if(rational.contains("/")){
                        exact=rational;
                        displayExactInitially=!source.matches(decimalPattern)&&(!directRandom||naturalInput);
                    }
                }
                if(exact!=null&&!(exact.contains("/")||exact.contains("√")||exact.contains("π")))exact=null;
            }
            if(complexMathOutput()&&candidate.im==0&&source.toLowerCase(java.util.Locale.ROOT).startsWith("abs(")&&pureRationalComplexSource(source.substring(4)))exact=knownRadical(candidate.decimalValue());
            if(profile==CalculatorProfile.CW&&coordinate==null&&coordinateStores.isEmpty()&&exact==null)exact=exactMemoryExpression(source,candidate);
            String memoryExact=exact;
            if(!enhanced()&&exact!=null&&(exact.contains("π")&&Math.abs(candidate.re)>=1e6||linearOutput&&(exact.contains("√")||exact.contains("π"))))exact=null;
            if(!naturalInput&&source.contains(com.novacalc.app.math.LinearFractionInput.SEPARATOR)&&source.contains("."))displayExactInitially=false;
            if(!forceDecimal&&!display.engineeringSymbols()&&naturalOutput&&displayExactInitially&&exact!=null&&(display.mode()==DisplayFormat.Mode.NORM1||display.mode()==DisplayFormat.Mode.NORM2))
                nextResult=exact;
            if(!enhanced()&&!forceDecimal&&naturalOutput&&coordinate==null&&
                    SexagesimalMath.physicalArithmeticResult(source)&&SexagesimalMath.canFormatPhysical(candidate))
                nextResult=SexagesimalMath.formatPhysical(candidate);
            if(coordinate!=null)coordinate.store(this);
            else coordinateStores.forEach(this::storeVariable);
            errorState=null;esNextStatement=nextStatement;answer=candidate;vars.put("ans",candidate);
            exactVariables.remove("ans");
            if(profile==CalculatorProfile.CW&&validExactVariable(memoryExact,candidate))exactVariables.put("ans",memoryExact);
            result=nextResult;displayedScalar=candidate;displayedExact=exact;
            resultPage=0;showingResult=true;status="Calculated by shared Android AST engine";
            HistoryItem recorded=new HistoryItem(input.toString(),result,candidate,exact);
            replayIndex=-1;
            if(!enhanced()){
                physicalReplay.add(0,recorded);replayIndex=0;
                if(profile==CalculatorProfile.ES){
                    int bytes=0;
                    for(int i=0;i<physicalReplay.size();i++){
                        HistoryItem old=physicalReplay.get(i);
                        // The original describes approximately 200 bytes,
                        // not UTF-8 storage. Estimate the stored input/output
                        // in calculator command/glyph units, not Java encoding.
                        bytes+=esExpressionBytes(old.expression)+esExpressionBytes(old.formattedResult);
                        if(i>0&&bytes>200){physicalReplay.subList(i,physicalReplay.size()).clear();break;}
                    }
                }else if(physicalReplay.size()>HISTORY_LIMIT)physicalReplay.remove(physicalReplay.size()-1);
            }
            Deque<HistoryItem> log=studioLog.computeIfAbsent(profile,ignored->new ArrayDeque<>());
            log.addFirst(recorded);
            while(log.size()>HISTORY_LIMIT)log.removeLast();
            if(enhanced()){
                history.addFirst(recorded);
                while(history.size()>HISTORY_LIMIT)history.removeLast();
            }
        }catch(IllegalArgumentException|ArithmeticException ex){
            displayedScalar=null;displayedExact=null;esNextStatement=0;
            result=MathIOErrorMap.classify(ex,cwLayout(),mode);resultPage=0;showingResult=true;status="Input error: "+ex.getMessage();
            if(profile()==Profile.CW||profile()==Profile.ES){
                String source=input.toString();
                int located=ExpressionFailureLocation.offset(ex);
                if(source.indexOf(':')>=0){
                    if(profile==CalculatorProfile.ES&&located>=0)located+=statementOffset;
                    else located=-1;
                }
                int at=located>=0?located:ExpressionErrorNavigator.caret(source,ex.getMessage(),cursor);
                // ES PLUS manual's 14÷0×2 screen puts the caret just after
                // the zero, so a further LEFT inserts the missing leading 1.
                if(profile()==Profile.ES&&"Math ERROR".equals(result)&&at<source.length()&&at>=0&&source.charAt(at)=='0')at++;
                errorState=new ErrorState(result,source,Math.max(0,Math.min(source.length(),at)),located>=0,ex.getMessage());
            }
        }
    }
    public void press(String key){
        if(key==null)return;
        if("ON".equals(key)){resetPhysicalReplay();clearEntry();powered=true;shift=false;alpha=false;status="Powered on";return;}
        if(!powered)return;
        if("SHIFT".equals(key)){shift=!shift;alpha=false;status=shift?"SHIFT active":"SHIFT cancelled";return;}
        if("ALPHA".equals(key)){alpha=!alpha;shift=false;status=alpha?"ALPHA active":"ALPHA cancelled";return;}
        if("HOME".equals(key)||"MODE".equals(key)){
            status="Select an app / mode from the mode selector";return;
        }
        if(shift&&("AC".equals(key)||"OFF".equals(key))){powered=false;shift=false;alpha=false;status="Powered off";return;}
        if("OFF".equals(key)){powered=false;shift=false;alpha=false;status="Powered off";return;}
        if("AC".equals(key)){clearEntry();shift=false;alpha=false;hyperbolic=false;status="Cleared";return;}
        if(errorState!=null){
            if((profile==CalculatorProfile.ES?java.util.Set.of("LEFT","RIGHT"):java.util.Set.of("LEFT","RIGHT","BACK","OK","EXE","=")).contains(key))recoverError();
            return;
        }
        if("hyp".equals(key)&&!shift&&!alpha){hyperbolic=!hyperbolic;status=hyperbolic?"HYP active":"HYP off";return;}
        if(hyperbolic&&(key.equals("sin")||key.equals("cos")||key.equals("tan"))){
            String token=(shift?"a":"")+key+"h(";
            shift=false;alpha=false;hyperbolic=false;append(token);return;
        }
        if(shift&&"DEL".equals(key)&&!enhanced()){
            shift=false;
            if(naturalInput){pendingNaturalIns=true;status="INS · select a function";}
            else{overwriteInput=!overwriteInput;status=overwriteInput?"Overwrite mode":"Insert mode";}
            return;
        }else if(shift&&"DEL".equals(key)&&cwLayout()){
            pendingNaturalIns=true;shift=false;status="INS · select a function";return;
        }
        if("DEL".equals(key)||"BACKSPACE".equals(key)){
            if(naturalInput)naturalEdit(MathIOEditingSession::backspace);
            else if(overwriteInput()&&cursor<input.length()){
                int end=linearTokenEnd(input.toString(),cursor);
                mathEditor.loadLegacy(input.substring(0,cursor)+input.substring(end),cursor);publishMathIO();
            }else if(!overwriteInput()&&cursor>0){
                int from=!enhanced()?linearTokenStart(input.toString(),cursor):input.offsetByCodePoints(cursor,-1);
                mathEditor.loadLegacy(input.substring(0,from)+input.substring(cursor),from);
                publishMathIO();
            }
            showingResult=false;shift=false;alpha=false;return;
        }
        if(profile==CalculatorProfile.CW&&("PAGE_UP".equals(key)||"PAGE_DOWN".equals(key))){
            boolean first="PAGE_UP".equals(key);
            if(showingResult){resultPage=first?0:Math.max(0,cwResultPage().pages-1);}
            else{mathEditor.placeCaret(first?0:input.length());cursor=mathEditor.caret();}
            return;
        }
        if("LEFT".equals(key)||"RIGHT".equals(key)||"UP".equals(key)||"DOWN".equals(key)){
            boolean up="UP".equals(key),down="DOWN".equals(key),left="LEFT".equals(key);
            if((up||down)&&(showingResult||input.length()==0)&&replayMove(up?-1:1))return;
            if(showingResult){
                if(result.endsWith("ERROR")&&(key.equals("LEFT")||key.equals("RIGHT"))){
                    showingResult=false;result="";mathEditor.placeCaret(key.equals("LEFT")?0:input.length());cursor=mathEditor.caret();return;
                }
                int pages=profile==CalculatorProfile.CW?cwResultPage().pages:page(18,2).pages;
                if(!up&&!down&&pages<=1&&input.length()>0&&!enhanced()){
                    mathEditor.placeCaret(left?input.length():0);cursor=mathEditor.caret();
                    showingResult=false;replayIndex=-1;esNextStatement=0;status="Editing previous calculation";return;
                }
                stepPage(left||up?-1:1);return;}
            if(naturalInput&&shift&&!up&&!down){
                mathEditor.jumpOutside(!left);shift=false;
            }else if(naturalInput){
                if(profile==CalculatorProfile.ES&&left&&cursor==0)mathEditor.placeCaret(input.length());
                else if(profile==CalculatorProfile.ES&&"RIGHT".equals(key)&&cursor==input.length())mathEditor.placeCaret(0);
                else mathEditor.navigate(key);
            }else if(!enhanced()){
                if(up&&profile==CalculatorProfile.ES)mathEditor.placeCaret(0);
                else if(down&&profile==CalculatorProfile.ES)mathEditor.placeCaret(input.length());
                else if(left)mathEditor.placeCaret(linearTokenStart(input.toString(),cursor));
                else if("RIGHT".equals(key))mathEditor.placeCaret(linearTokenEnd(input.toString(),cursor));
            }else mathEditor.placeCaret(cursor+("LEFT".equals(key)?-1:"RIGHT".equals(key)?1:0));
            cursor=mathEditor.caret();return;
        }
        if("=".equals(key)||"EXE".equals(key)){
            boolean decimal=profile==CalculatorProfile.CW&&shift&&"EXE".equals(key);
            shift=false;alpha=false;evaluate(decimal);return;
        }
        if(profile==CalculatorProfile.ES&&"°′″".equals(key)&&!shift&&!alpha){
            if(validResultForFormat()){
                if(result.contains("′")||result.contains("″"))reformatResult();
                else if(SexagesimalMath.canFormatPhysical(visibleScalar()))presentResult(SexagesimalMath.formatPhysical(visibleScalar()));
            }else append(SexagesimalMath.entry());
            return;
        }
        if(profile==CalculatorProfile.ES&&"S⇔D".equals(key)&&!alpha){
            formatEsToggle(shift);shift=false;return;
        }
        if(shift&&"Ans".equals(key)&&profile==CalculatorProfile.ES){
            angle=angle==Expression.Angle.DEG?Expression.Angle.RAD:angle==Expression.Angle.RAD?Expression.Angle.GRAD:Expression.Angle.DEG;
            shift=false;status="Angle: "+angle;return;
        }
        if("Ans".equals(key)){append("Ans");shift=false;alpha=false;return;}
        if(profile==CalculatorProfile.ES&&"COMP".equals(mode)&&"ENG".equals(key)&&!alpha){
            if(engExponent!=null){engineeringKey(key);return;}
            boolean reverse=shift;shift=false;
            if(!showingResult&&!input().isBlank())evaluate();
            if(validResultForFormat()){
                startEngineeringConversion(visibleScalar());
                if(reverse){shift=true;engineeringKey("ENG");}
            }
            return;
        }
        if(pendingNaturalIns&&!enhanced()&&naturalInput){
            pendingNaturalIns=false;
            com.novacalc.app.math.MathTemplateTree.Kind kind=null;
            String function=null;
            if(shift){
                if("√".equals(key))kind=cwLayout()?com.novacalc.app.math.MathTemplateTree.Kind.INDEXED_ROOT:com.novacalc.app.math.MathTemplateTree.Kind.CUBE_ROOT;
                else if("xʸ".equals(key)&&!cwLayout())kind=com.novacalc.app.math.MathTemplateTree.Kind.INDEXED_ROOT;
                else if("hyp".equals(key))kind=com.novacalc.app.math.MathTemplateTree.Kind.ABSOLUTE;
                else if("log".equals(key)&&!cwLayout())function="pow10";
                else if("ln".equals(key)&&!cwLayout())function="exp";
                else if("log□".equals(key)&&cwLayout())function="ln";
                else if("x²".equals(key)&&cwLayout())function="log";
                else if(java.util.Set.of("sin","cos","tan").contains(key))function="a"+key;
            }else{
                if("√".equals(key))kind=com.novacalc.app.math.MathTemplateTree.Kind.ROOT;
                else if("a b/c".equals(key))kind=com.novacalc.app.math.MathTemplateTree.Kind.FRACTION;
                else if("xʸ".equals(key))kind=com.novacalc.app.math.MathTemplateTree.Kind.POWER;
                else if("log□".equals(key))kind=com.novacalc.app.math.MathTemplateTree.Kind.LOG_BASE;
                else if(java.util.Set.of("sin","cos","tan","log","ln").contains(key))function=key;
            }
            if(kind!=null){var target=kind;shift=false;naturalEdit(editor->editor.wrapNextTemplate(target));return;}
            if(function!=null){String target=function;shift=false;naturalEdit(editor->editor.wrapNext(target));return;}
        }
        if(shift){
            if(profile==CalculatorProfile.CW&&java.util.Set.of("−","-").contains(key)){
                shift=false;if(showingResult)clearEntry();append("-");return;
            }
            if(profile==CalculatorProfile.ES&&naturalInput&&"hyp".equals(key)){
                shift=false;naturalEdit(editor->editor.insertTemplate("abs()",4));return;
            }
            if(profile==CalculatorProfile.ES&&naturalInput&&"log□".equals(key)){
                shift=false;naturalEdit(MathIOEditingSession::summation);return;
            }
            if(naturalInput&&"a b/c".equals(key)){
                shift=false;naturalEdit(editor->editor.insertTemplate("mixed(,,)",6));return;
            }
            if(!cwLayout()&&"x⁻¹".equals(key)){
                shift=false;preparePostfixAnswer();append("!");return;
            }
            if(!cwLayout()&&naturalInput&&"∫".equals(key)){
                shift=false;naturalEdit(MathIOEditingSession::derivative);return;
            }
            if(naturalInput&&"log".equals(key)){
                shift=false;if(enhanced())naturalEdit(MathIOEditingSession::tenPower);else naturalEdit(editor->editor.insertTemplate("pow10()",6));return;
            }
            if(!cwLayout()&&"x²".equals(key)){
                shift=false;
                if(!enhanced())preparePostfixAnswer();
                if(naturalInput)naturalEdit(editor->editor.fixedPower(3));else append(enhanced()?"^3":PhysicalPowerToken.token(3));
                return;
            }
            if(profile==CalculatorProfile.CW&&"xʸ".equals(key)){
                shift=false;preparePostfixAnswer();append(PhysicalPowerToken.token(-1));return;
            }
            if(naturalInput&&"√".equals(key)&&cwLayout()){
                shift=false;naturalEdit(editor->editor.insertTemplate("nroot(,)",6));return;
            }
            String token=PhysicalKeyMap.shiftToken(profile.cwLayout,key);
            shift=false;
            if(token!=null){append(token);return;}
            status="SHIFT + "+key+" requires an app-specific menu or action";return;
        }
        if(alpha){
            String token=profile==CalculatorProfile.ES?("CALC".equals(key)?"=":PhysicalKeyMap.alphaToken(key)):null;
            alpha=false;
            if(token!=null){append(token);return;}
            status="ALPHA action not yet mapped for "+key;return;
        }
        if(pendingNaturalIns){
            pendingNaturalIns=false;
            if(naturalInput&&Arrays.asList("sin","cos","tan","log","ln").contains(key)){
                naturalEdit(editor->editor.wrapPrevious(key));return;
            }
            if(naturalInput&&"√".equals(key)){
                naturalEdit(editor->editor.wrapPreviousTemplate(com.novacalc.app.math.MathTemplateTree.Kind.ROOT));return;
            }
        }
        switch(key){
            case "a b/c":
                if(naturalInput)naturalEdit(MathIOEditingSession::fraction);
                else append(enhanced()?"/":com.novacalc.app.math.LinearFractionInput.SEPARATOR);break;
            case "log□":
                if(naturalInput)naturalEdit(editor->editor.insertTemplate("logab(,)",6));
                else if(enhanced())append("logab(");
                else status="Logarithm template requires Natural input";break;
            case ")":
                if(naturalInput)naturalEdit(MathIOEditingSession::closeTemplate);
                else append(")");break;
            case "×":case "*":append("*");break;
            case "÷":case "/":append("/");break;
            case "−":case "-":append("-");break;
            case "(-)":if(showingResult)clearEntry();append("-");break;
            case "π":append("π");break;
            case "√":
                if(naturalInput)naturalEdit(editor->editor.insertTemplate("sqrt()",5));
                else append("sqrt(");break;
            case "x⁻¹":
                preparePostfixAnswer();
                append(enhanced()?"^(-1)":PhysicalPowerToken.token(-1));break;
            case "x²":
                if(!enhanced())preparePostfixAnswer();
                if(naturalInput)naturalEdit(editor->editor.fixedPower(2));
                else append(enhanced()?"^2":PhysicalPowerToken.token(2));break;
            case "xʸ":
                if(!enhanced())preparePostfixAnswer();
                if(naturalInput)naturalEdit(MathIOEditingSession::power);
                else append("^");break;
            case "×10ˣ":append("E");break;
            case "log":append("log(");break;
            case "ln":append("ln(");break;
            case "∫":if(naturalInput)naturalEdit(MathIOEditingSession::integral);else append("intg(");break;
            case "d/dx":if(naturalInput)naturalEdit(MathIOEditingSession::derivative);else append("diff(");break;
            case "sin":case "cos":case "tan":append(key+"(");break;
            case "ENG":
                if(profile==CalculatorProfile.ES&&"CMPLX".equals(mode))append("i");
                else status="Key pending desktop mapping: "+key;
                break;
            case "SETTINGS":status="Use the Angle / Display menus";break;
            default:
                if(key.matches("[0-9.]|[+()^,]|[a-zA-Z]")||"i".equals(key))append(key);
                else status="Key pending desktop mapping: "+key;
        }
    }
}
