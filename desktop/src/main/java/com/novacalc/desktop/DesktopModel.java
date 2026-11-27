package com.novacalc.desktop;

import com.novacalc.app.math.Complex;
import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.DisplayFormat;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.LcdTextViewport;
import com.novacalc.app.math.PhysicalKeyMap;
import com.novacalc.app.math.NumberTable;
import com.novacalc.app.math.MathIOEditingSession;
import com.novacalc.app.math.MathIODocument;
import com.novacalc.app.math.PhysicalInputOutput;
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
    // One application-level registry, as in Android MainActivity. Mode screens may
    // be replaced, but MatA..D and VctA..D must not disappear on each visit.
    final Map<String,double[][]> storedMatrices = new LinkedHashMap<>();
    final Map<String,double[]> storedVectors = new LinkedHashMap<>();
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
        test.put("x",Complex.real(1));
        Complex sample=Expression.eval(expression,angle,test,definitions);
        if(!sample.finite())throw new IllegalArgumentException("Function must yield a finite value at x=1");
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
    private int enhancedTableLimit=0;
    private int enhancedLcdFontChoice=1;
    private int enhancedTableVisibleRows=0;
    private int enhancedShiftLegendChoice=2;
    public int enhancedLcdFontChoice(){return enhancedLcdFontChoice;}
    public int enhancedTableVisibleRows(){return enhancedTableVisibleRows;}
    public int enhancedShiftLegendChoice(){return enhancedShiftLegendChoice;}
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
    private int cwQrVersion=3,autoPowerOffMinutes=10;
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
        if(changed&&invalidateTable&&cwLayout())rememberFunctions();
        naturalInput=next.naturalInput;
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
    private String complexResultText(Complex z){
        if(!(complexPolar && ("CMPLX".equals(mode)||"Complex".equals(mode))))return display.complex(z);
        double theta=angle==Expression.Angle.DEG?Math.toDegrees(z.arg()):
                     angle==Expression.Angle.GRAD?z.arg()*200/Math.PI:z.arg();
        return display.format(z.abs())+"∠"+display.format(theta);
    }
    public void setComplexPolar(boolean polar){complexPolar=polar;}
    public boolean mixedFractions(){return mixedFractions;}
    public void setMixedFractions(boolean mixed){mixedFractions=mixed;}
    public void setEngineeringSymbols(boolean enabled){engineerSymbols=enabled;}
    public boolean engineeringSymbols(){return engineerSymbols;}
    public void setSmallLineFont(boolean enabled){smallLineFont=enabled;}
    public boolean smallLineFont(){return smallLineFont;}
    /** CW reset scopes mirror the shared Android CwResetPolicy categories. */
    public void reset(int kind){
        if(kind<0||kind>2)throw new IllegalArgumentException("Reset kind");
        if(kind==0||kind==2){
            angle=Expression.Angle.DEG;
            display.set(DisplayFormat.Mode.NORM1,4);
            display.setDecimalComma(false);display.setDigitSeparator(false);
            restoreInputOutputChoices(0,0,0);
            engineerSymbols=false;mixedFractions=false;complexPolar=false;smallLineFont=false;statFrequencyDefault=false;
            cwQrVersion=3;autoPowerOffMinutes=10;
        }
        if(kind==0||kind==2){
            storedMatrices.clear();storedVectors.clear();storedNumberTable=null;
            clearActiveFunctionDefinitions();tableStart=1;tableEnd=5;tableStep=1;
        }
        if(kind==1||kind==2){
            for(String variable:vars.keySet())vars.put(variable,Complex.ZERO);
            answer=Complex.ZERO;
        }
        if(kind==2){history.clear();enhancedTableLimit=0;enhancedLcdFontChoice=1;enhancedTableVisibleRows=0;enhancedShiftLegendChoice=2;}
        clearEntry();status="Reset completed";
    }
    public Complex variable(String name){
        if(name==null||name.isEmpty())throw new IllegalArgumentException("Variable");
        return vars.getOrDefault(name.toLowerCase(java.util.Locale.ROOT),Complex.ZERO);
    }
    public void adjustMemory(int direction){
        if(direction!=1&&direction!=-1)throw new IllegalArgumentException("Memory sign");
        Complex current=variable("m");
        Complex updated=current.add(answer.scale(direction));
        storeVariable("M",updated);
        status="M = "+display.complex(updated);
    }
    public void storeVariable(String name,Complex value){
        if(name==null||!name.matches("[a-zA-Z]"))throw new IllegalArgumentException("Variable");
        if(value==null||!value.finite())throw new IllegalArgumentException("Finite variable");
        vars.put(name.toLowerCase(java.util.Locale.ROOT),value);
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
        return !conversionLabel.isEmpty()&&input.toString().equals(conversionExpression)?conversionLabel:input();
    }
    private void invalidateConversion(){conversionExpression="";conversionLabel="";}
    /** Android MainActivity.catalogInsert: the same MathIO template must be created
     * whether it came from CATALOG or the calculator keypad. The old Windows
     * path appended bare prefixes and lost the editable denominator/arguments. */
    public void insertCatalogToken(String token){
        if(token==null||token.isEmpty())return;
        if(naturalInput){
            switch(token){
                case "10^(":naturalEdit(MathIOEditingSession::tenPower);return;
                case "logab(":naturalEdit(editor->editor.insertTemplate("logab(,)",6));return;
                case "root(":case "nroot(":naturalEdit(editor->editor.insertTemplate("nroot(,)",6));return;
                case "sqrt(":naturalEdit(editor->editor.insertTemplate("sqrt()",5));return;
                case "cbrt(":naturalEdit(editor->editor.insertTemplate("cbrt()",5));return;
                case "abs(":naturalEdit(editor->editor.insertTemplate("abs()",4));return;
                default:break;
            }
        }
        append(token);
    }
    /** Android's natural-display CATALOG calculus entries use the existing AST
     * math templates. Non-natural input opens a form on Android; do not silently
     * write an incomplete expression when Windows has no equivalent form. */
    public boolean insertCatalogCalculus(String action){
        if(!naturalInput)return false;
        switch(action){
            case "DERIVATIVE":naturalEdit(MathIOEditingSession::derivative);return true;
            case "INTEGRAL":naturalEdit(MathIOEditingSession::integral);return true;
            case "SUMMATION":naturalEdit(MathIOEditingSession::summation);return true;
            default:return false;
        }
    }
    public void insertCwConversion(int category,int entry){
        String prior=input();
        String expr=com.novacalc.app.math.CwCatalogData.applyExpression(category,entry,prior);
        String label=com.novacalc.app.math.CwCatalogData.presentation(category,entry,prior);
        setInput(expr);conversionExpression=expr;conversionLabel=label;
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
    private void publishMathIO(){
        invalidateConversion();
        input.setLength(0);input.append(mathEditor.source());cursor=mathEditor.caret();
        showingResult=false;resultPage=0;
    }
    public MathIOEditingSession mathEditor(){return mathEditor;}
    public void undo(){if(mathEditor.undo())publishMathIO();}
    public void redo(){if(mathEditor.redo())publishMathIO();}

    private final Map<String, Complex> vars = new LinkedHashMap<>();
    private final DisplayFormat display = new DisplayFormat();
    private CalculatorProfile profile = CalculatorProfile.ES;
    public static final class HistoryItem {
        public final String expression, formattedResult;
        HistoryItem(String expression,String formattedResult){this.expression=expression;this.formattedResult=formattedResult;}
    }
    private final Deque<HistoryItem> history=new ArrayDeque<>();
    private static final int HISTORY_LIMIT=100; // Android MainActivity retains 100 results.
    private String mode = ES_MODES[0];
    private Expression.Angle angle = Expression.Angle.DEG;
    private Complex answer = Complex.ZERO;
    private String result = "0";
    private String status = "Ready · AST calculator";
    private boolean shift, alpha, hyperbolic, powered = true, showingResult = true;
    private int resultPage = 0, cursor = 0;

    public DesktopModel() {
        for(String name : new String[]{"a","b","c","d","e","f","x","y","z","m","ans"}) vars.put(name, Complex.ZERO);
    }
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
        profile=next;recallFunctions();mode=profile==CalculatorProfile.ES?ES_MODES[0]:CW_APPS[0];
        if(profile==CalculatorProfile.ES||profile==CalculatorProfile.CW||profile==CalculatorProfile.ENHANCED)
            applyInputOutput(physicalInputOutput(),false);
        storedNumberTable=null;tableType=profile==CalculatorProfile.ES?NumberTable.F_ONLY:NumberTable.BOTH;
        clearEntry();history.clear();shift=false;alpha=false;hyperbolic=false;powered=true;
        status=profile==CalculatorProfile.ES?"fx-991ES profile":
                profile==CalculatorProfile.CW?"fx-991CW profile":"ArcMath Advanced (CW layout)";
    }
    public void selectMode(String name){
        if(!Arrays.asList(modes()).contains(name))throw new IllegalArgumentException("Unknown mode: "+name);
        mode=name;clearEntry();status=supportsScalarEntry()?"AST expression entry ready":
            "Mode selected; editor opens in this window";
    }
    public void clearEntry(){
        invalidateConversion();
        input.setLength(0);cursor=0;resultPage=0;showingResult=false;result="";
        mathEditor.loadLegacy("",0);pendingNaturalIns=false;
    }
    /** HOME switches app using the same mode cleanup path; enhanced history survives. */
    public void home(){
        clearEntry();shift=false;alpha=false;
        // Android CW clears ordinary calculation history on HOME, but
        // NovaCalc Enhanced preserves its extended history across HOME.
        if(cwLayout()&&!enhanced())history.clear();
        status="HOME ready";
    }
    public void quickSwitch(String app){
        if(!cwLayout())throw new IllegalStateException("Quick switch requires CW layout");
        // Android clears Table rows/range when leaving that app, while keeping
        // f(x), g(x), and the Table Type. A return to the SAME app retains rows.
        // Android CW invalidates only the transient answer registers on app changes.
        if(!mode.equals(app)){
            storedMatrices.remove("MatAns");storedVectors.remove("VctAns");
        }
        if("Table".equals(mode)&&!"Table".equals(app)){
            storedNumberTable=null;tableStart=1;tableEnd=5;tableStep=1;
        }
        home();selectMode(app);
    }
    public String fullResult(){return result;}
    /** Change only the visible result representation; never recompute or round Ans. */
    public void presentResult(String rendered){
        if(rendered==null)throw new IllegalArgumentException("Rendered result");
        result=rendered;showingResult=true;resultPage=0;
    }

    public int resultPageIndex(){return resultPage;}
    public void setInput(String expression){
        if(expression==null)throw new IllegalArgumentException("Expression");
        mathEditor.loadLegacy(expression,expression.length());publishMathIO();
    }
    public void setAngle(Expression.Angle next){if(next==null)throw new IllegalArgumentException("Angle");angle=next;status="Angle: "+next;}
    public void setFormat(DisplayFormat.Mode mode,int digits){display.set(mode,digits);reformatResult();status="Display: "+mode;}
    public void reformatResult(){if(showingResult && !result.startsWith("ERROR")&&!result.endsWith("ERROR"))result=complexResultText(answer);resultPage=0;}
    public void setDecimalComma(boolean value){display.setDecimalComma(value);}
    public void setDigitSeparator(boolean value){display.setDigitSeparator(value);}
    /** Android accept(Complex.real(...)): an app's scalar result updates Ans.
     * The active LCD page stays owned by its mode controller. */
    void acceptModeScalar(double value){acceptModeComplex(Complex.real(value));}
    /** Android accept(Complex) also supports complex CALC results. */
    void acceptModeComplex(Complex value){
        if(value==null||!value.finite())throw new ArithmeticException("Non-finite mode result");
        answer=value;vars.put("ans",answer);
        result=complexResultText(answer);resultPage=0;showingResult=true;
    }
    /** Restore saved Ans without altering the active LCD workflow. */
    void restoreAnswer(Complex next){
        if(next==null||!next.finite())throw new IllegalArgumentException("Finite answer required");
        answer=next;vars.put("ans",next);
    }
    public String exactAnswer(){return answer.re+ (answer.im==0?"":(answer.im>=0?"+":"")+answer.im+"i");}

    /** Includes all digits of the formatted result across pages. */
    public LcdTextViewport.Page page(int columns,int rows){return LcdTextViewport.page(result,columns,rows,resultPage);}
    public void stepPage(int direction){
        int pages=LcdTextViewport.page(result,18,2,0).pages;
        resultPage=Math.max(0,Math.min(pages-1,resultPage+direction));
    }
    public void append(String token){
        if(token==null||token.isEmpty())return;
        if(showingResult){
            if(token.matches("[+*/^−-]"))mathEditor.loadLegacy("Ans",3);
            else mathEditor.loadLegacy("",0);
        }
        if(naturalInput){
            mathEditor.insert(token);publishMathIO();
        }else{
            String prior=mathEditor.source();int at=mathEditor.caret();
            String next=prior.substring(0,at)+token+prior.substring(at);
            mathEditor.loadLegacy(next,at+token.length());publishMathIO();
        }
        status="Ready · "+angle;
    }
    private void naturalEdit(java.util.function.Consumer<MathIOEditingSession> change){
        if(!naturalInput)throw new IllegalStateException("MathIO operation requires natural input");
        if(showingResult)mathEditor.loadLegacy("",0);
        change.accept(mathEditor);publishMathIO();status="MathIO AST editing";
    }
    public void evaluate(){
        if(!supportsScalarEntry()){
            status="Use the in-window editor for "+mode+"; this mode does not accept scalar keypad input.";
            return;
        }
        if(input.length()==0){status="Enter an expression";return;}
        try{
            // The Android calculation path uses the same MathIOEvaluator AST
            // and SymbolicMath exact output policy, rather than a second parser.
            String source=input.toString();
            Complex candidate;
            if(naturalInput&&source.indexOf(':')<0)
                candidate=MathIOEvaluator.eval(mathEditor.document(),angle,vars,activeFunctionDefinitions());
            else{
                Complex[] statements=MathIOEvaluator.evalStatements(source,angle,vars,activeFunctionDefinitions());
                candidate=statements[statements.length-1];
            }
            if(!candidate.finite())throw new ArithmeticException("Non-finite result");
            answer=candidate;vars.put("ans",candidate);
            result=complexResultText(candidate);
            // Android applies exact symbolic output only in normal display,
            // scalar COMP/Calculate, and when the chosen profile permits it.
            if(naturalOutput&&candidate.im==0&&
               (display.mode()==DisplayFormat.Mode.NORM1||display.mode()==DisplayFormat.Mode.NORM2)&&
               ("COMP".equals(mode)||"Calculate".equals(mode))&&source.indexOf(':')<0){
                String exact=naturalInput?
                    SymbolicMath.format(mathEditor.document(),angle,candidate.re,mixedFractions):
                    SymbolicMath.format(source,angle,candidate.re,mixedFractions);
                if(exact!=null)result=exact;
                else if(FractionMath.fractionExpression(source))
                    result=FractionMath.format(candidate.re,mixedFractions,display.format(candidate.re));
            }
            resultPage=0;showingResult=true;status="Calculated by shared Android AST engine";
            if(enhanced()){
                history.addFirst(new HistoryItem(input.toString(),result));
                while(history.size()>HISTORY_LIMIT)history.removeLast();
            }
        }catch(IllegalArgumentException|ArithmeticException ex){
            result=MathIOErrorMap.classify(ex,cwLayout(),mode);resultPage=0;showingResult=true;status="Input error: "+ex.getMessage();
        }
    }
    public void press(String key){
        if(key==null)return;
        if(!powered){if("ON".equals(key)){powered=true;status="Powered on";}return;}
        if("ON".equals(key)){status="Powered on";return;}
        if("SHIFT".equals(key)){shift=!shift;alpha=false;status=shift?"SHIFT active":"SHIFT cancelled";return;}
        if("ALPHA".equals(key)){alpha=!alpha;shift=false;status=alpha?"ALPHA active":"ALPHA cancelled";return;}
        if("HOME".equals(key)||"MODE".equals(key)){
            status="Select an app / mode from the mode selector";return;
        }
        if(shift&&("AC".equals(key)||"OFF".equals(key))){powered=false;shift=false;alpha=false;status="Powered off";return;}
        if("OFF".equals(key)){powered=false;shift=false;alpha=false;status="Powered off";return;}
        if("AC".equals(key)){clearEntry();shift=false;alpha=false;hyperbolic=false;status="Cleared";return;}
        if("hyp".equals(key)){hyperbolic=!hyperbolic;status=hyperbolic?"HYP active":"HYP off";return;}
        if(hyperbolic&&(key.equals("sin")||key.equals("cos")||key.equals("tan"))){
            String token=(shift?"a":"")+key+"h(";
            shift=false;alpha=false;hyperbolic=false;append(token);return;
        }
        if(shift&&"DEL".equals(key)&&cwLayout()){
            pendingNaturalIns=true;shift=false;status="INS · select a function";return;
        }
        if("DEL".equals(key)||"BACKSPACE".equals(key)){
            if(naturalInput)naturalEdit(MathIOEditingSession::backspace);
            else if(cursor>0){
                int from=input.offsetByCodePoints(cursor,-1);
                mathEditor.loadLegacy(input.substring(0,from)+input.substring(cursor),from);
                publishMathIO();
            }
            showingResult=false;shift=false;alpha=false;return;
        }
        if("LEFT".equals(key)||"RIGHT".equals(key)||"UP".equals(key)||"DOWN".equals(key)){
            if(showingResult){
                if(result.endsWith("ERROR")&&(key.equals("LEFT")||key.equals("RIGHT"))){
                    showingResult=false;result="";mathEditor.placeCaret(key.equals("LEFT")?0:input.length());cursor=mathEditor.caret();return;
                }
                stepPage("LEFT".equals(key)||"UP".equals(key)?-1:1);return;}
            if(naturalInput)mathEditor.navigate(key);
            else mathEditor.placeCaret(cursor+("LEFT".equals(key)?-1:"RIGHT".equals(key)?1:0));
            cursor=mathEditor.caret();return;
        }
        if("=".equals(key)||"EXE".equals(key)){shift=false;alpha=false;evaluate();return;}
        if(shift&&"Ans".equals(key)&&profile==CalculatorProfile.ES){
            angle=angle==Expression.Angle.DEG?Expression.Angle.RAD:angle==Expression.Angle.RAD?Expression.Angle.GRAD:Expression.Angle.DEG;
            shift=false;status="Angle: "+angle;return;
        }
        if("Ans".equals(key)){append("Ans");shift=false;alpha=false;return;}
        if(shift){
            if(naturalInput&&"log".equals(key)){
                shift=false;naturalEdit(MathIOEditingSession::tenPower);return;
            }
            if(naturalInput&&!cwLayout()&&"x²".equals(key)){
                shift=false;naturalEdit(editor->editor.fixedPower(3));return;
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
                else append("/");break;
            case "log□":
                if(naturalInput)naturalEdit(editor->editor.insertTemplate("logab(,)",6));
                else append("logab(");break;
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
            case "x²":
                if(naturalInput)naturalEdit(editor->editor.fixedPower(2));
                else append("^2");break;
            case "xʸ":
                if(naturalInput)naturalEdit(MathIOEditingSession::power);
                else append("^");break;
            case "×10ˣ":append("E");break;
            case "log":append("log(");break;
            case "ln":append("ln(");break;
            case "∫":if(naturalInput)naturalEdit(MathIOEditingSession::integral);break;
            case "d/dx":if(naturalInput)naturalEdit(MathIOEditingSession::derivative);break;
            case "sin":case "cos":case "tan":append(key+"(");break;
            case "ENG":
                if(profile==CalculatorProfile.ES&&"CMPLX".equals(mode))append("i");
                else status="Key pending desktop mapping: "+key;
                break;
            case "S⇔D":status="Use Display menu to change output format";break;
            case "SETTINGS":status="Use the Angle / Display menus";break;
            default:
                if(key.matches("[0-9.]|[+()^,]|[a-zA-Z]")||"i".equals(key))append(key);
                else status="Key pending desktop mapping: "+key;
        }
    }
}
