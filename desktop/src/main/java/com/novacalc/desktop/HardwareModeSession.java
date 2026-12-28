package com.novacalc.desktop;
import com.novacalc.app.math.PhysicalPowerToken;
import com.novacalc.app.math.CwScientificToken;
import com.novacalc.app.math.EngineeringSymbols;
import java.util.Locale;

import com.novacalc.app.math.Complex;
import com.novacalc.app.math.PhysicalKeyMap;
import com.novacalc.app.math.SexagesimalMath;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.DisplayFormat;
import com.novacalc.app.math.StatisticsResultLayout;
import com.novacalc.app.math.StatisticsTable;
import com.novacalc.app.math.StatisticsExpressions;
import com.novacalc.app.math.CatalogModel;
import com.novacalc.app.math.CwCatalogData;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Device-style, LCD-contained non-scalar mode controller.
 * Uses the ORIGINAL Android statistics table/result classes and the existing
 * DesktopModeService mathematical adapters. No expression parser is defined here.
 * No Swing dependency: state/key transitions can be tested without a display.
 */
public final class HardwareModeSession {
    public enum Screen { TYPE, STAT_GRID, STAT_OPTIONS, STAT_RESULTS, STAT_DETAIL, STAT_TOOLS, STAT_TOOL_DETAIL, STAT_CONFIRM, STAT_REGRESSIONS, STAT_CALC, STAT_CATALOG, STAT_FORM, STAT_STORE_VARIABLES, STAT_STORE_ACTION,
        OPERATION, FIELDS, RESULT, ANDROID_MENU, ANDROID_FORM, ANDROID_GRID, ANDROID_TABLE, ANDROID_SHEET, ANDROID_LIST, ANDROID_EXPRESSION }
    private final AndroidModeFlow androidFlow;
    private final DesktopModel model;
    private final DesktopModeService service;
    private final String mode;
    private Screen screen;
    private final String[] operations;
    private int selection;
    private int lineOffset;
    private int horizontalOffset;
    private final Map<String,String> preservedModeFields=new HashMap<>();
    private String[] fieldNames = new String[0];
    private String[] values = new String[0];
    private int fieldIndex;
    private String operation;
    private String result = "";
    private StatisticsTable statistics;
    private boolean statFrequency;
    private String statRegression = "LINEAR";
    private String statDraft = "";
    private int statDraftCaret;
    private boolean statTyping;
    private final List<String> statLabels = new ArrayList<>();
    private final List<String> statValues = new ArrayList<>();
    private String statCaption = "Statistics results";
    private int statDetailIndex=-1;
    /** Result pages use an Android-style first-visible-row offset, NOT a row cursor. */
    private int statResultsOffset=0;
    private static final int STAT_RESULT_ROWS_VISIBLE=6;
    private String notice = "";
    private String statCalcInput="",statCalcResult="";
    private int statCalcCaret,statGridOffset;
    private String lastStatExpression="",lastStatAnswer="",previousStatExpression="",previousStatAnswer="";
    private Screen statResultsBack=Screen.STAT_GRID;
    private boolean statRegressionFromCalc;
    private static final String[] CW_STAT_VARIABLES={"A","B","C","D","E","F","x","y","z"};
    private String statStoreVariable="A";
    private Screen statVariableOrigin=Screen.STAT_GRID,statCatalogOrigin=Screen.STAT_CALC;
    private String[] statVariableActions={"Store"};
    /** Android categorized CW catalog path, independent of ES SHIFT+1. */
    private CatalogModel.Item statCatalogNode;
    private CatalogFormWorkflow statForm;
    private final java.util.Deque<CatalogFrame> statCatalogHistory=new java.util.ArrayDeque<>();
    private static final class CatalogFrame {
        final CatalogModel.Item item;final int selected;
        CatalogFrame(CatalogModel.Item item,int selected){this.item=item;this.selected=selected;}
    }
    private static final String[] STAT_CATALOG={"meanX","sumX","sumX2","sigmaX","sx","n","minX","Q1","Med","Q3","maxX","meanY","sumY","sigmaY","sy","regA","regB","regR"};
    private static final String[] TYPES_CW={"1-Variable (x)","2-Variable (x, y)"};
    private static final String[] TYPES_ES={"1-VAR (x)","A+BX linear regression","Quadratic regression","ln X regression","e^X regression","A·B^X regression","A·X^B regression","1/X regression"};
    private static final String[] STAT_OPTIONS_1={"1-Var Results","Statistics Calc"};
    private static final String[] STAT_OPTIONS_2={"2-Var Results","Reg Results","Statistics Calc"};
    private static final String[] CW_STAT_TOOLS={"Edit","Frequency","Sort"};
    private static final String[] ES_STAT_EDITOR_TOOLS={"Type","Data","Edit"};
    private static final String[] ES_STAT_CALC_TOOLS={"Type","Data","Sum","Var","Distr","MinMax"};
    private static final String[] CW_STAT_REGRESSION_TYPES={"y=a+bx","y=a+bx+cx²","y=a+b·ln(x)",
        "y=a·e^(bx)","y=a b^x","y=a x^b","y=a+b/x"};
    private static final String[] CW_STAT_REGRESSION_RESULTS={"y = a + bx","y = a + bx + cx²",
        "y=a+b·ln(x)","y=a·e^(bx)","y = a b^x","y = a x^b","y = a + b/x"};
    private boolean statRegressionForCalc;
    private String statToolGroup="";
    private Screen screenBeforeTools=Screen.STAT_GRID;

    public HardwareModeSession(DesktopModel model,DesktopModeService service){
        this.model=model;this.service=service;this.mode=model.mode();
        this.statFrequency=model.statFrequencyDefault();
        if(model.supportsScalarEntry()||!service.supported(mode))throw new IllegalArgumentException("No hardware session for "+mode);
        operations=service.operations(mode);
        androidFlow=isStatistics()?null:new AndroidModeFlow(model);
        if(isStatistics()) screen=Screen.TYPE;
        else { screen=Screen.OPERATION; if(operations.length==1)startOperation(0); }
    }
    public String mode(){return mode;}
    public Screen screen(){
        if(androidFlow==null)return screen;
        switch(androidFlow.stage()){
            case MENU:return Screen.ANDROID_MENU;
            case FORM:return androidFlow.inlineSheet()?Screen.ANDROID_SHEET:androidFlow.inlineTable()?Screen.ANDROID_TABLE:Screen.ANDROID_FORM;
            case GRID:return Screen.ANDROID_GRID;
            case TABLE:return Screen.ANDROID_TABLE;
            case SHEET:case SHEET_PICK:case SHEET_GRAB:return Screen.ANDROID_SHEET;
            case DIST_LIST:return Screen.ANDROID_LIST;
            case MATHBOX_TABLE:return Screen.ANDROID_TABLE;
            case RESULT:case FORM_ERROR:return Screen.RESULT;
            default:return Screen.ANDROID_EXPRESSION;
        }
    }
    boolean jumpEditor(boolean end){
        if(!model.cwLayout()||model.enhanced())return false;
        if(androidFlow!=null)return androidFlow.jumpEditor(end);
        if(screen==Screen.STAT_GRID&&statTyping){statDraftCaret=end?statDraft.length():0;return true;}
        if(screen==Screen.STAT_CALC&&statCalcResult.isEmpty()&&!statCalcInput.isEmpty()){statCalcCaret=end?statCalcInput.length():0;return true;}
        return false;
    }
    AndroidModeFlow androidFlow(){return androidFlow;}
    void inputOutputChanged(int prior,int current){if(androidFlow!=null)androidFlow.inputOutputChanged(prior,current);}
    void synchronizeDefinedFunctions(boolean changedF){
        if(androidFlow!=null)androidFlow.synchronizeDefinedFunctions(changedF);
    }
    void prepareFunctionKey(){/* Opening a function menu must not commit the live draft. */}
    boolean functionKeyAvailable(){
        return androidFlow!=null?androidFlow.functionKeyAvailable():isStatistics()&&(screen==Screen.STAT_CALC||screen==Screen.STAT_GRID);
    }

    public boolean isStatistics(){return "STAT".equals(mode)||"Statistics".equals(mode);}
    public StatisticsTable statisticsTable(){return statistics;}
    public boolean statisticsTyping(){return statTyping;}
    public String currentDraft(){return statDraft;}
    public int selection(){return selection;}
    public String operation(){return operation;}
    public String result(){return result;}
    public String[] fieldNames(){return fieldNames.clone();}
    public String[] values(){return values.clone();}
    public int activeField(){return fieldIndex;}
    /** Enhanced spreadsheet extensions act on the active Android-derived sheet,
     * never on a second Spreadsheet instance. */
    public boolean beginEnhancedSheetCopyFill(){
        if(androidFlow==null||!"Spreadsheet".equals(mode)||!model.enhanced())return false;
        androidFlow.enhancedCopyFill();return true;
    }
    /** Real Android CW Table heading touch, handled by the existing LCD mode. */
    public boolean touchTableHeader(int visibleColumn){
        return androidFlow!=null&&androidFlow.touchTableHeader(visibleColumn);
    }
    public boolean touchSolverInitial(int index){return androidFlow!=null&&androidFlow.touchSolverInitial(index);}
    public boolean touchDistributionParameter(int index){return androidFlow!=null&&androidFlow.touchDistributionParameter(index);}
    public boolean touchTableCell(int row,int column){
        return androidFlow!=null&&androidFlow.touchTableCell(row,column);
    }
    /** Direct cell selection is also active for Statistics, matrices, vectors,
     * coefficient sheets, Spreadsheet, Distribution and Math Box tables. */
    public boolean touchGridCell(int row,int column){
        if(androidFlow!=null){
            try{return androidFlow.touchGridCell(row,column);}
            catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();return false;}
        }
        if(screen!=Screen.STAT_GRID||statistics==null||row<0||column<0||
            row>=statistics.rows()||column>=statistics.columns())return false;
        try{commitStat();statistics.select(row,column);return true;}
        catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();return false;}
    }
    /** Android CalculatorSkin.showStatisticsResultDetail: tap opens the
     * complete value instead of simply highlighting a potentially clipped row.
     * BACK returns to the same results list and retains its scroll position. */
    public boolean touchStatsResult(int row){
        if(screen!=Screen.STAT_RESULTS||row<0||row>=statLabels.size())return false;
        statDetailIndex=row;screen=Screen.STAT_DETAIL;return true;
    }
    public boolean deleteSelectedSpreadsheetCell(){
        if(androidFlow==null||!"Spreadsheet".equals(mode))return false;
        return androidFlow.deleteSelectedSpreadsheetCell();
    }
    public String notice(){return androidFlow==null?notice:androidFlow.notice();}
    /** Untruncated text for the optional desktop full-value inspector. */
    public String fullText(){
        if(androidFlow!=null)return androidFlow.fullText();
        if(isStatistics()){
            StringBuilder full=new StringBuilder(mode).append(" • ").append(statCaption).append('\n');
            if(statistics!=null){
                try{
                    if(!model.enhanced()){
                        for(var r:StatisticsResultLayout.physical(statistics))
                            full.append(r.label()).append(" = ").append(formatStatResult(r.value())).append('\n');
                    }else for(StatisticsResultLayout.Row r:StatisticsResultLayout.cw(statistics.summary(),statistics.paired))
                        full.append(r.label).append(" = ").append(model.format().format(r.value)).append('\n');
                    if(statistics.paired){
                        full.append("\nRegression ").append(statRegression).append('\n');
                        double[] c=statistics.regression(statRegression);
                        for(int i=0;i<c.length;i++)full.append(i==0?"a":i==1?"b":statRegression.equals("QUADRATIC")?"c":"r")
                            .append(" = ").append(model.format().format(c[i])).append('\n');
                    }
                }catch(RuntimeException error){full.append("Unable to calculate: ").append(error.getMessage());}
            }
            if(screen==Screen.STAT_CALC)full.append("\nExpression: ").append(statCalcInput).append("\n= ").append(statCalcResult);
            return full.toString();
        }
        StringBuilder full=new StringBuilder(mode).append(" • ").append(operation).append('\n');
        for(int i=0;i<fieldNames.length;i++)full.append(fieldNames[i]).append(": ").append(values[i]).append('\n');
        return full.append("\nResult:\n").append(result).toString();
    }

    private boolean physicalStats(){return model.profile()==DesktopModel.Profile.CW;}
    private StatisticsTable newStatisticsTable(boolean paired,boolean freq){
        statGridOffset=0;
        return new StatisticsTable(model.cwLayout(),paired,freq,!model.enhanced());
    }
    private int statisticsVisibleRows(){return physicalStats()?4:model.enhanced()?7:3;}
    private int firstStatisticsRow(int visible){
        if(model.enhanced())return Math.max(0,Math.min(statistics.row()-1,statistics.rows()-visible));
        int selected=statistics.row();
        if(selected<statGridOffset)statGridOffset=selected;
        else if(selected>=statGridOffset+visible)statGridOffset=selected-visible+1;
        statGridOffset=Math.max(0,Math.min(statGridOffset,statistics.rows()-visible));
        return statGridOffset;
    }
    private void startStatistics(int type){
        boolean paired=model.cwLayout()?type==1:type>0;
        statRegression=model.cwLayout()?"LINEAR":type==0?"LINEAR":StatisticsTable.REGRESSIONS[type-1];
        // On ES, changing the model of a paired regression keeps the same X/Y data.
        if(statistics==null||statistics.paired!=paired||statistics.frequency!=statFrequency)
            statistics=newStatisticsTable(paired,statFrequency);
        statDraft="";statDraftCaret=0;statTyping=false;selection=0;screen=Screen.STAT_GRID;notice="";
    }
    private void enterStatisticsCalc(){
        if(statistics==null)throw new IllegalStateException("Enter STAT data first");
        statCalcInput="";statCalcResult="";statCalcCaret=0;
        lastStatExpression=lastStatAnswer=previousStatExpression=previousStatAnswer="";
        screen=Screen.STAT_CALC;
        selection=0;notice="";
    }
    private void insertStatCalc(String token){
        if(token==null||token.isEmpty())return;
        if(!statCalcResult.isEmpty()){
            boolean continuation=token.length()==1&&(CwScientificToken.isConversion(token.charAt(0))||EngineeringSymbols.isToken(token.charAt(0))||PhysicalPowerToken.isToken(token.charAt(0)))||token.matches("[+*/^%-].*")||java.util.Set.of("!","→t","ŷ","x̂","x̂₁","x̂₂").contains(token);
            statCalcInput=continuation?"ans":"";
            statCalcCaret=statCalcInput.length();
            statCalcResult="";
        }
        var edit=PhysicalFieldFraction.catalog(model,statCalcInput,statCalcCaret,token);
        if(edit!=null){if(edit.source().length()<=256){statCalcInput=edit.source();statCalcCaret=edit.caret();}return;}
        if(statCalcInput.length()+token.length()>256)return;
        statCalcInput=statCalcInput.substring(0,statCalcCaret)+token+statCalcInput.substring(statCalcCaret);
        statCalcCaret+=token.length();
    }
    private void insertStatCommand(String token){
        if(screenBeforeTools!=Screen.STAT_CALC)enterStatisticsCalc();
        else screen=Screen.STAT_CALC;
        insertStatCalc(token);
    }
    private void syncEsFrequency(){
        if(model.cwLayout()||statFrequency==model.statFrequencyDefault())return;
        statFrequency=model.statFrequencyDefault();
        if(statistics!=null){
            statistics=newStatisticsTable(statistics.paired,statFrequency);
            statDraft="";statDraftCaret=0;statTyping=false;statCalcInput="";statCalcResult="";statCalcCaret=0;
            screen=Screen.STAT_GRID;selection=0;
        }
    }
    private String[] options(){return statistics!=null&&statistics.paired?STAT_OPTIONS_2:STAT_OPTIONS_1;}
    private String[] choices(){switch(screen){
        case TYPE:return model.cwLayout()?TYPES_CW:TYPES_ES;
        case STAT_OPTIONS:return options();
        case STAT_TOOLS:
            if(model.cwLayout())return screenBeforeTools==Screen.STAT_CALC?
                (statistics.paired?new String[]{"2-Var Results","Reg Results","Select Reg Type","Data Editor"}:
                    new String[]{"1-Var Results","Data Editor"}):CW_STAT_TOOLS;
            String[] titles=(screenBeforeTools==Screen.STAT_CALC?ES_STAT_CALC_TOOLS:ES_STAT_EDITOR_TOOLS).clone();
            if(screenBeforeTools==Screen.STAT_CALC)titles[4]=statistics!=null&&statistics.paired?"Reg":"Distr";
            return titles;
        case STAT_TOOL_DETAIL:return statDetailChoices();
        case STAT_CONFIRM:return new String[]{"Cancel","Delete All"};
        case STAT_REGRESSIONS:return statRegressionForCalc?CW_STAT_REGRESSION_TYPES:CW_STAT_REGRESSION_RESULTS;
        case STAT_CATALOG:return model.cwLayout()&&statCatalogNode!=null?
            statCatalogNode.entries():STAT_CATALOG;
        case STAT_STORE_VARIABLES:{
            String[] menu=new String[CW_STAT_VARIABLES.length];
            for(int i=0;i<menu.length;i++)menu[i]=CW_STAT_VARIABLES[i]+"="+(physicalStats()?" "+model.formatStoredVariable(CW_STAT_VARIABLES[i],new DisplayFormat()):"");
            return menu;
        }
        case STAT_STORE_ACTION:return statVariableActions;
        case OPERATION:return operations;
        default:return new String[0];
    }}
    private void selectChoice(){
        switch(screen){
            case TYPE:startStatistics(selection);return;
            case OPERATION:startOperation(selection);return;
            case STAT_OPTIONS:
                if(selection==0){statResultsBack=Screen.STAT_GRID;showStatsResults(false);return;}
                if(statistics.paired && selection==1){statRegressionFromCalc=false;statResultsBack=Screen.STAT_GRID;statRegressionForCalc=false;screen=Screen.STAT_REGRESSIONS;selection=0;return;}
                // Android CW 2-variable Statistics Calc requires an explicit
                // regression-type selection before opening the expression LCD.
                if(model.cwLayout()&&statistics.paired){
                    statRegressionFromCalc=false;statRegressionForCalc=true;screen=Screen.STAT_REGRESSIONS;selection=0;return;
                }
                enterStatisticsCalc();return;
            case STAT_TOOLS:selectStatisticsTool();return;
            case STAT_TOOL_DETAIL:selectStatDetail();return;
            case STAT_CONFIRM:
                if(selection==1){statistics=newStatisticsTable(statistics.paired,statistics.frequency);
                    statDraft="";statDraftCaret=0;statTyping=false;}
                screen=Screen.STAT_GRID;selection=0;return;
            case STAT_REGRESSIONS:
                statRegression=StatisticsTable.REGRESSIONS[selection];
                if(statRegressionForCalc){if(statRegressionFromCalc)screen=Screen.STAT_CALC;else enterStatisticsCalc();}
                else showStatsResults(true);
                return;
            case STAT_CATALOG:
                if(model.cwLayout()&&statCatalogNode!=null){selectStatisticsCatalog();return;}
                insertStatCalc(STAT_CATALOG[selection]);screen=Screen.STAT_CALC;return;
            case STAT_STORE_VARIABLES:
                statStoreVariable=CW_STAT_VARIABLES[selection];screen=Screen.STAT_STORE_ACTION;selection=0;return;
            case STAT_STORE_ACTION:
                String command=statVariableActions[selection];
                if(command.equals("Recall")){
                    screen=statVariableOrigin;insertCatalogText(statStoreVariable.toLowerCase(Locale.ROOT));selection=0;
                }else if(command.equals("Edit")){
                    statForm=new CatalogFormWorkflow(model,"EDIT_VAR:"+statStoreVariable,statistics,statRegression);
                    screen=Screen.STAT_FORM;selection=0;
                }else if(statVariableOrigin==Screen.STAT_CALC){
                    model.storeVariable(statStoreVariable,model.answer());screen=Screen.STAT_CALC;selection=0;
                }else storeStatisticsCell();
                return;
            default:return;
        }
    }
    /** Android CW: CATALOG on the active STAT editor cell stores the cell's
     * current numerical value, not a cached Ans or a Statistics result.
     * An untouched frequency cell has the physical default value 1.
     * Do not clear the editor or modify the active Ans register. */
    /** Route semantic actions from the top-level Windows CATALOG into the
     * active Statistics LCD state, not the generic scalar expression model.
     * Android MainActivity uses these same action families in Statistics Calc.
     * Returns false for actions outside this controller's responsibility. */
    boolean executeStatisticsCatalogAction(String action){
        if(!isStatistics()||action==null)return false;
        try{
            if("STAT_RESULTS".equals(action)){
                if(statistics==null)throw new IllegalArgumentException("Enter STAT data first");
                screenBeforeTools=screen;
                screen=Screen.STAT_TOOLS;selection=0;notice="";
                return true;
            }
            if("STAT_REG".equals(action)){
                if(statistics==null||!statistics.paired)
                    throw new IllegalArgumentException("Select 2-variable STAT for regression");
                statRegressionForCalc=false;
                screen=Screen.STAT_REGRESSIONS;selection=0;notice="";
                return true;
            }
            if(action.startsWith("STAT_VALUE:")){
                if(statistics==null)throw new IllegalArgumentException("Enter STAT observations first");
                String variable=action.substring("STAT_VALUE:".length());
                String token=StatisticsExpressions.token(variable);
                Map<String,Complex> available=StatisticsExpressions.variables(statistics,statRegression);
                Complex evaluated=available.get(token.toLowerCase(java.util.Locale.ROOT));
                if(evaluated==null||!evaluated.finite()||Math.abs(evaluated.im)>1e-10)
                    throw new IllegalArgumentException("Statistic unavailable for the current observations");
                if(screen!=Screen.STAT_CALC)enterStatisticsCalc();
                insertStatCalc(token);notice="";
                return true;
            }
            if("STAT_NORM".equals(action)||"STAT_STANDARDIZE".equals(action)||
                    "STAT_ESTIMATE".equals(action)){
                statForm=new CatalogFormWorkflow(model,action,statistics,statRegression);
                screen=Screen.STAT_FORM;selection=0;notice="";
                return true;
            }
            return false;
        }catch(RuntimeException error){notice="ERROR: "+error.getMessage();return true;}
    }

    private void openStatisticsCatalog(){
        statCatalogHistory.clear();statCatalogOrigin=screen;
        statCatalogNode=screen==Screen.STAT_GRID?CatalogModel.scalarEditor():CatalogModel.root("Statistics",true,statistics!=null&&statistics.paired,physicalStats()?statRegression:null);
        if(physicalStats())statCatalogNode=CatalogModel.physicalView(statCatalogNode,PhysicalFieldFraction.natural(model),screen==Screen.STAT_CALC);
        screen=Screen.STAT_CATALOG;selection=0;
    }
    private void selectStatisticsCatalog(){
        CatalogModel.Item entry=statCatalogNode.child(selection);
        if(entry.isGroup()){
            statCatalogHistory.push(new CatalogFrame(statCatalogNode,selection));
            statCatalogNode=entry;selection=0;return;
        }
        String action=entry.action;
        if(action==null)return;
        if(statCatalogOrigin==Screen.STAT_GRID){
            String token=null;
            if(action.startsWith("INSERT:"))token=action.substring(7);
            else if(action.startsWith("CAT_CONST:")){
                String[] parts=action.substring(10).split(":");
                token=Double.toString(CwCatalogData.constant(Integer.parseInt(parts[0]),Integer.parseInt(parts[1])));
            }else if(action.equals("ROUND_OFF"))token="rnd(";
            else if(action.equals("RANDOM_INTEGER"))token="ranint(";
            else if(action.equals("DERIVATIVE"))token="diff(";
            else if(action.equals("INTEGRAL"))token="intg(";
            else if(action.equals("SUMMATION"))token="sigma(";
            else if(action.startsWith("CAT_CONVERT:")){
                String[] parts=action.substring(12).split(":");
                String converted=CwCatalogData.applyExpression(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]),statDraft);
                if(converted.length()>44){notice="Cell entry too long";return;}
                statDraft=converted;statDraftCaret=converted.length();statTyping=true;
            }else{notice="Unavailable in this cell";return;}
            screen=Screen.STAT_GRID;selection=0;
            if(token!=null)insertCatalogText(token);
            statCatalogHistory.clear();statCatalogNode=null;return;
        }
        if(action.startsWith("STAT_VALUE:")){
            String token=StatisticsExpressions.token(action.substring("STAT_VALUE:".length()));
            Map<String,Complex> stats=StatisticsExpressions.variables(statistics,statRegression);
            if(!stats.containsKey(token.toLowerCase(java.util.Locale.ROOT)))
                throw new IllegalArgumentException("Statistic unavailable for the current observations");
            insertStatCalc(token);
        }else if(action.startsWith("INSERT:")){
            insertStatCalc(action.substring("INSERT:".length()));
        }else if(action.startsWith("CAT_CONST:")){
            String[] parts=action.substring("CAT_CONST:".length()).split(":");
            insertStatCalc(Double.toString(CwCatalogData.constant(
                Integer.parseInt(parts[0]),Integer.parseInt(parts[1]))));
        }else if(action.startsWith("CAT_CONVERT:")){
            String[] parts=action.substring("CAT_CONVERT:".length()).split(":");
            statCalcInput=CwCatalogData.applyExpression(Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),statCalcInput);
            statCalcCaret=statCalcInput.length();statCalcResult="";
        }else if("STAT_NORM".equals(action)||"STAT_STANDARDIZE".equals(action)||"STAT_ESTIMATE".equals(action)){
            statForm=new CatalogFormWorkflow(model,action,statistics,statRegression);
            screen=Screen.STAT_FORM;selection=0;statCatalogNode=null;statCatalogHistory.clear();return;
        }else if("RANDOM_INTEGER".equals(action))insertStatCalc("ranint(");
        else if("ROUND_OFF".equals(action))insertStatCalc("rnd(");
        else if("DERIVATIVE".equals(action))insertStatCalc("diff(");
        else if("INTEGRAL".equals(action))insertStatCalc("intg(");
        else if("SUMMATION".equals(action))insertStatCalc("sigma(");
        else if("STAT_REG".equals(action)){
            statRegressionForCalc=true;statRegressionFromCalc=true;screen=Screen.STAT_REGRESSIONS;selection=0;
            statCatalogHistory.clear();statCatalogNode=null;return;
        }else{
            notice="Unavailable in Statistics Calc: "+entry.label;
            return;
        }
        screen=Screen.STAT_CALC;selection=0;
        statCatalogHistory.clear();statCatalogNode=null;
    }
    private void storeStatisticsCell(){
        try{
            Double value=statistics.value(statistics.row(),statistics.col());
            if(value==null&&statistics.frequency&&statistics.col()==statistics.columns()-1)value=1.0;
            if(value==null||!Double.isFinite(value))throw new IllegalArgumentException("Selected STAT cell is blank");
            java.math.BigDecimal exact=statistics.decimalValue(statistics.row(),statistics.col());
            model.storeVariable(statStoreVariable,exact!=null&&!model.enhanced()?Complex.physicalDecimal(exact,!model.cwLayout()):Complex.real(value));
            notice=statStoreVariable+" = "+model.format().format(value);
            statTyping=false;statDraft="";statDraftCaret=0;screen=Screen.STAT_GRID;selection=0;
        }catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();}
    }
    private String[] statDetailChoices(){
        if("Edit".equals(statToolGroup))return model.cwLayout()?new String[]{"Insert Row","Delete All"}:
            new String[]{"Ins","Del-A"};
        if("Frequency".equals(statToolGroup))return new String[]{"On","Off"};
        if("Sort".equals(statToolGroup)){
            String[] result=new String[statistics.columns()*2];
            for(int col=0;col<statistics.columns();col++){
                result[2*col]=statistics.heading(col)+" Ascending";
                result[2*col+1]=statistics.heading(col)+" Descending";
            }
            return result;
        }
        if("Sum".equals(statToolGroup))return statistics.paired?
            new String[]{"Σx²","Σx","Σy²","Σy","Σxy","Σx³","Σx²y","Σx⁴"}:
            new String[]{"Σx²","Σx"};
        if("Var".equals(statToolGroup))return statistics.paired?
            new String[]{"n","x̄","σx","sx","ȳ","σy","sy"}:
            new String[]{"n","x̄","σx","sx"};
        if("MinMax".equals(statToolGroup))return statistics.paired?
            new String[]{"minX","maxX","minY","maxY"}:
            new String[]{"minX","maxX"};
        if(!model.cwLayout()&&statistics.paired&&"Reg".equals(statToolGroup))return "QUADRATIC".equals(statRegression)?
            new String[]{"A","B","C","x̂₁","x̂₂","ŷ"}:new String[]{"A","B","r","x̂","ŷ"};
        if("Distr / Reg".equals(statToolGroup)||"Distr".equals(statToolGroup)||"Reg".equals(statToolGroup))return statistics.paired?
            new String[]{"Regression coefficients","Estimate y","Estimate x","Select regression type"}:
            new String[]{"P(","Q(","R(","t"};
        return new String[0];
    }
    private void selectStatisticsTool(){
        String[] top=choices();
        statToolGroup=top[selection];selection=0;
        if(model.cwLayout()&&screenBeforeTools==Screen.STAT_CALC){
            switch(statToolGroup){
                case "1-Var Results":case "2-Var Results":
                    statResultsBack=Screen.STAT_CALC;showStatsResults(false);return;
                case "Reg Results":
                    statResultsBack=Screen.STAT_CALC;showStatsResults(true);return;
                case "Select Reg Type":
                    statRegressionForCalc=true;statRegressionFromCalc=true;screen=Screen.STAT_REGRESSIONS;return;
                case "Data Editor":screen=Screen.STAT_GRID;return;
            }
        }
        if(!model.cwLayout()){
            if(statToolGroup.equals("Type")){screen=Screen.TYPE;return;}
            if(statToolGroup.equals("Data")){screen=Screen.STAT_GRID;return;}
            if(statToolGroup.equals("Edit")){statToolGroup="Edit";screen=Screen.STAT_TOOL_DETAIL;return;}
        }
        screen=Screen.STAT_TOOL_DETAIL;
        if("Frequency".equals(statToolGroup)&&statistics!=null)
            selection=statistics.frequency?0:1; // Android preselects the active radio option.
    }
    private void selectStatDetail(){
        try{
            switch(statToolGroup){
                case "Edit":
                    if(selection==0){statistics.insertRow();screen=Screen.STAT_GRID;}
                    else if(!model.cwLayout()){ statistics=newStatisticsTable(statistics.paired,statistics.frequency);statDraft="";statDraftCaret=0;statTyping=false;screen=Screen.STAT_GRID;}
                    else {screen=Screen.STAT_CONFIRM;selection=0;}
                    break;
                case "Frequency":{
                    boolean next=selection==0;
                    if(next!=statistics.frequency){
                        // Android resets observations when the frequency column is changed.
                        statFrequency=next;
                        model.setStatFrequencyDefault(next);
                        statistics=newStatisticsTable(statistics.paired,next);
                    }
                    screen=Screen.STAT_GRID;break;
                }
                case "Sort":statistics.sortBy(selection/2,selection%2==0);screen=Screen.STAT_GRID;break;
                case "Sum":case "Var":case "MinMax":{
                    String[] key=statToolGroup.equals("Sum")?
                        (statistics.paired?new String[]{"sumX2","sumX","sumY2","sumY","sumXY","sumX3","sumX2Y","sumX4"}:new String[]{"sumX2","sumX"}):
                        statToolGroup.equals("Var")?
                        (statistics.paired?new String[]{"n","meanX","popSdX","sampleSdX","meanY","popSdY","sampleSdY"}:new String[]{"n","meanX","popSdX","sampleSdX"}):
                        (statistics.paired?new String[]{"minX","maxX","minY","maxY"}:new String[]{"minX","maxX"});
                    insertStatCommand(StatisticsExpressions.token(key[selection]));break;
                }
                case "Distr / Reg":case "Distr":case "Reg":
                    if(statistics.paired&&!model.cwLayout()){
                        String command=statDetailChoices()[selection];
                        insertStatCommand(switch(command){case "A"->"regA";case "B"->"regB";case "C"->"regC";case "r"->"regR";default->command;});
                    }else if(statistics.paired){screen=Screen.STAT_REGRESSIONS;selection=0;}
                    else insertStatCommand(new String[]{"p(","q(","r(","statt("}[selection]);
                    break;
            }
        }catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();return;}
        selection=0;
    }
    private void commitStat(){
        if(!statTyping)return;
        if(statDraft.trim().isEmpty())statistics.clear(statistics.row(),statistics.col());
        else {
            Complex v=model.physicalNumericValue(model.enhanced()?Expression.eval(statDraft,model.angle(),model.variables(),model.activeFunctionDefinitions()):Expression.evalPhysical(statDraft,model.angle(),model.variables(),model.activeFunctionDefinitions(),true,!model.cwLayout(),model.format()));
            if(!v.finite()||v.im!=0)throw new IllegalArgumentException("STAT requires a finite real value");
            if(v.decimalValue()!=null)statistics.setDecimal(statistics.row(),statistics.col(),v.decimalValue());
            else statistics.set(statistics.row(),statistics.col(),v.re);
        }
        statDraft="";statDraftCaret=0;statTyping=false;
    }
    private void showStatsResults(boolean regression){
        try{
            if(regression){
                int regressionIndex=java.util.Arrays.asList(StatisticsTable.REGRESSIONS).indexOf(statRegression);
                statCaption=regressionIndex>=0?CW_STAT_REGRESSION_RESULTS[regressionIndex].replace(" ",""):
                    "Regression • "+statRegression;
                statLabels.clear();statValues.clear();
                if(!model.enhanced()){
                    var coef=statistics.decimalRegression(statRegression);
                    String third="QUADRATIC".equals(statRegression)?"c":"r";
                    for(String label:new String[]{"a","b",third}){
                        java.math.BigDecimal v=coef.get("reg"+label.toUpperCase(Locale.ROOT));
                        if(v==null&&!label.equals("r"))throw new IllegalArgumentException("Regression coefficient overflow");
                        statLabels.add(label);statValues.add(v==null?"Undefined":formatStatResult(v));
                    }
                }else{
                    double[] coef=statistics.regression(statRegression);
                    statLabels.add("a");statValues.add(formatStatResult(coef[0]));
                    statLabels.add("b");statValues.add(formatStatResult(coef[1]));
                    if("QUADRATIC".equals(statRegression)){
                        statLabels.add("c");statValues.add(formatStatResult(coef[2]));
                    }else{statLabels.add("r");statValues.add(formatStatResult(coef[2]));}
                }
            }else{statCaption="";buildStatResults(false);}
            screen=Screen.STAT_RESULTS;selection=0;statResultsOffset=0;lineOffset=0;horizontalOffset=0;notice="";
        }catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();screen=statResultsBack;}
    }
    private String formatStatResult(double value){
        if(Double.isNaN(value))return "Undefined";
        return model.enhanced()?model.format().format(value):model.format().format(model.physicalNumericValue(Complex.real(value)));
    }
    private String formatStatResult(java.math.BigDecimal value){
        return model.format().format(model.physicalNumericValue(Complex.physicalDecimal(value,!model.cwLayout())));
    }
    private void buildStatResults(boolean ignored){
        statLabels.clear();statValues.clear();
        if(!model.enhanced()){
            for(var r:StatisticsResultLayout.physical(statistics)){
                statLabels.add(r.label());statValues.add(formatStatResult(r.value()));
            }
        }else for(StatisticsResultLayout.Row r:StatisticsResultLayout.cw(statistics.summary(),statistics.paired)){
            statLabels.add(r.label);statValues.add(formatStatResult(r.value));
        }
    }
    private void startOperation(int index){
        preserveFields();
        operation=operations[index];selection=index;screen=Screen.FIELDS;result="";fieldIndex=0;
        switch(mode){
            case "Distribution":
                if(operation.equals("Normal PDF")){fields("x","Mean","Std deviation");break;}
                if(operation.equals("Normal CDF")){fields("Lower bound","Upper bound","Mean","Std deviation");break;}
                if(operation.equals("Inverse normal")){fields("Area","Mean","Std deviation");break;}
                if(operation.startsWith("Binomial")){fields("Trials n","Successes x","Probability p");break;}
                fields("Count x","Mean lambda");break;
            case "TABLE":case "Table":fields("f(x)","Start","End","Step");break;
            case "Spreadsheet":
                if(operation.equals("Set cell"))fields("Cell address","Value / formula");
                else if(operation.equals("Show sheet")||operation.equals("Clear sheet"))fields();
                else fields("Cell address");break;
            case "BASE-N":case "Base-N":fields("Expression (selected base)");break;
            case "EQN":case "Equation":
                if(operation.equals("Solve linear system"))fields("Coefficients (rows ;)","Right side");
                else if(operation.equals("Polynomial roots"))fields("Coefficients (high to low)");
                else fields("Equation","Variable","Initial guess");break;
            case "Inequality":fields("Polynomial coefficients");break;
            case "MATRIX":case "Matrix":
                if(operation.equals("Add")||operation.equals("Multiply"))fields("Matrix A (rows ;)","Matrix B (rows ;)");
                else fields("Matrix A (rows ;)");break;
            case "VECTOR":case "Vector":
                if(operation.equals("Magnitude")||operation.equals("Unit"))fields("Vector A components");
                else fields("Vector A components","Vector B components");break;
            case "Ratio":fields("A","B",operation.equals("A:B = X:D")?"D":"C");break;
            case "Math Box":fields("Number of dice / coins","Trials");break;
            default:fields("Input");
        }
        notice="";
    }
    private void fields(String... names){
        fieldNames=names.clone();values=new String[names.length];
        for(int i=0;i<values.length;i++)values[i]=preservedModeFields.getOrDefault(names[i],"");
    }
    private void preserveFields(){
        for(int i=0;i<fieldNames.length;i++)preservedModeFields.put(fieldNames[i],values[i]);
    }
    public void setField(int index,String value){if(index<0||index>=values.length)throw new IndexOutOfBoundsException();values[index]=value;preserveFields();}
    private void calculate(){
        try{
            String[] args=new String[4];Arrays.fill(args,"");System.arraycopy(values,0,args,0,values.length);
            result=service.run(mode,operation,args[0],args[1],args[2],args[3]);
            screen=Screen.RESULT;selection=0;lineOffset=0;horizontalOffset=0;notice="";
        }catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();}
    }
    public void back(){
        if(isStatistics()&&!model.enhanced()&&notice.startsWith("ERROR:")){notice="";return;}
        if(statForm!=null){
            statForm.press("BACK");
            if(statForm.closed()){statForm=null;screen=Screen.STAT_CALC;}
            return;
        }
        if(androidFlow!=null){androidFlow.back();return;}
        notice="";
        switch(screen){
            case STAT_CALC:screen=Screen.STAT_GRID;selection=0;break;
            case STAT_CATALOG:
                if(model.cwLayout()&&!statCatalogHistory.isEmpty()){
                    CatalogFrame frame=statCatalogHistory.pop();
                    statCatalogNode=frame.item;selection=frame.selected;
                }else{statCatalogNode=null;screen=statCatalogOrigin;selection=0;}
                break;
            case STAT_STORE_ACTION:screen=Screen.STAT_STORE_VARIABLES;selection=0;break;
            case STAT_STORE_VARIABLES:screen=statVariableOrigin;selection=0;break;
            case STAT_REGRESSIONS:screen=statRegressionFromCalc?Screen.STAT_CALC:Screen.STAT_OPTIONS;selection=0;break;
            case STAT_TOOL_DETAIL:screen=Screen.STAT_TOOLS;selection=0;break;
            case STAT_CONFIRM:screen=Screen.STAT_TOOL_DETAIL;selection=0;break;
            case STAT_DETAIL:screen=Screen.STAT_RESULTS;break;
            case STAT_RESULTS:screen=statResultsBack;break;
            case STAT_TOOLS:screen=screenBeforeTools;break;
            case STAT_OPTIONS:screen=Screen.STAT_GRID;break;
            case STAT_GRID:
                if(model.cwLayout()){commitStat();screen=Screen.STAT_OPTIONS;}
                else screen=Screen.TYPE;
                selection=0;break;
            case RESULT:screen=Screen.FIELDS;break;
            case FIELDS:screen=Screen.OPERATION;break;
            default:break;
        }
    }
    private String token(String key){
        switch(key){
            case "×":return "*";case "÷":return "/";case "−":case "(-)":return "-";
            case "x²":return "^2";case "xʸ":return "^";case "√":return "sqrt(";
            case "log□":return !model.enhanced()&&PhysicalFieldFraction.linear(model)?null:"log(";case "log":return "log(";case "ln":return "ln(";
            case "×10ˣ":return "E";case "a b/c":return "/";
            case "sin":case "cos":case "tan":return key+"(";
            case "π":return "π";case "Ans":return "ans";
            case "x⁻¹":return "^(-1)";
            default:return key.matches("[0-9a-zA-Z.,;:=()^+*/%-]")?key:null;
        }
    }
    boolean esMemoryAvailable(boolean store){return !model.cwLayout()&&
        (androidFlow!=null?androidFlow.esMemoryAvailable(store):isStatistics()&&
        (screen==Screen.STAT_CALC||(!store&&screen==Screen.STAT_GRID)));}

    void esMemory(String variable,boolean store){
        if(!esMemoryAvailable(store))return;
        if(androidFlow!=null){androidFlow.esMemory(variable,store);return;}
        if(!store){
            if(screen==Screen.STAT_GRID||(!statCalcInput.isBlank()&&statCalcResult.isEmpty())){insertCatalogText(variable.toLowerCase(Locale.ROOT));return;}
            statCalcInput=variable.toLowerCase(Locale.ROOT);statCalcCaret=statCalcInput.length();statCalcResult="";
            handleStatistics("=");return;
        }
        if(statCalcResult.isEmpty()&&!statCalcInput.isBlank()){handleStatistics("=");if(statCalcResult.isEmpty())return;}
        if(!notice.isBlank())return;
        model.storeVariable(variable,model.answer());
    }
    void esMemoryAdjust(int direction){
        if(androidFlow!=null){androidFlow.esMemoryAdjust(direction);return;}
        if(screen!=Screen.STAT_CALC)return;
        if(statCalcResult.isEmpty()&&!statCalcInput.isBlank()){handleStatistics("=");if(statCalcResult.isEmpty())return;}
        if(!notice.isBlank())return;
        try{
            Complex next=model.physicalNumericValue(model.variable("m").add(model.answer().scale(direction)));
            model.storeVariable("m",next);
        }catch(ArithmeticException ex){notice="Math ERROR";}
    }
    boolean editingCatalogScalar(){return statForm!=null&&statForm.editingScalar();}
    boolean applyCatalogScalarAction(String command){return editingCatalogScalar()&&statForm.catalogAction(command);}
    boolean acceptsCatalogText(){return androidFlow!=null?androidFlow.acceptsCatalogText():isStatistics()&&(screen==Screen.STAT_CALC||screen==Screen.STAT_GRID);}
    public void insertCatalogText(String token){
        if(token==null||token.isEmpty())return;
        if(androidFlow!=null)androidFlow.insertCatalogText(token);
        else if(isStatistics()){
            if(screen==Screen.STAT_CALC)insertStatCalc(token);
            else if(screen==Screen.STAT_GRID){
                if(!statTyping){statTyping=true;statDraft="";statDraftCaret=0;}
                var edit=PhysicalFieldFraction.catalog(model,statDraft,statDraftCaret,token);
                if(edit!=null){if(edit.source().length()<=44){statDraft=edit.source();statDraftCaret=edit.caret();}}
                else if(statDraft.length()+token.length()<=44){statDraft=statDraft.substring(0,statDraftCaret)+token+statDraft.substring(statDraftCaret);statDraftCaret+=token.length();}
            }
        }
    }
    public void press(String key){
        if(key==null)return;
        if(isStatistics()&&!model.enhanced()&&notice.startsWith("ERROR:")){
            if(model.cwLayout()){
                if(java.util.Set.of("AC","BACK","OK","EXE","=","LEFT").contains(key))notice="";
            }else if(java.util.Set.of("AC","BACK","LEFT","RIGHT").contains(key)){
                notice="";
                if("AC".equals(key)){
                    if(screen==Screen.STAT_GRID){statDraft="";statDraftCaret=0;statTyping=false;}
                    if(screen==Screen.STAT_CALC){statCalcInput="";statCalcCaret=0;statCalcResult="";}
                }
            }
            return;
        }
        notice="";
        try{handle(key);}catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();}
    }
    private void handle(String key){
        if(statForm!=null){
            statForm.press(key);
            if(statForm.closed()){statForm=null;screen=Screen.STAT_CALC;}
            return;
        }
        if(key.startsWith("MENU_PICK:")&&androidFlow==null){
            String[] c=choices();int index=Integer.parseInt(key.substring("MENU_PICK:".length()));
            if(index>=0&&index<c.length){selection=index;selectChoice();}
            return;
        }
        if("BACK".equals(key)){back();return;}
        if("STAT_SHIFT1".equals(key)&&isStatistics()&&!model.cwLayout()){
            if(screen!=Screen.STAT_GRID&&screen!=Screen.STAT_CALC)return;
            screenBeforeTools=screen;screen=Screen.STAT_TOOLS;selection=0;return;
        }
        if("ON".equals(key)&&androidFlow==null)return;
        if("SHIFT".equals(key)||"ALPHA".equals(key)){if(!("ALPHA".equals(key)&&model.cwLayout()&&isStatistics()))model.press(key);return;}
        if(androidFlow!=null){androidFlow.press(key);return;}
        if(isStatistics()) {handleStatistics(key);return;}
        handleStructured(key);
    }
    private String statKeyToken(String key){
        if(model.shift()){String fixed=PhysicalFieldFraction.fixedKey(model,key,true);model.press("SHIFT");return fixed!=null?fixed:PhysicalKeyMap.shiftToken(model.cwLayout(),key);}
        if(model.alpha()){model.press("ALPHA");return PhysicalKeyMap.alphaToken(key);}
        if(!model.enhanced()&&"°′″".equals(key))return SexagesimalMath.entry();
        String fraction=PhysicalFieldFraction.linearKey(model,key);
        return fraction!=null?fraction:token(key);
    }
    private void handleStatistics(String key){
        if(screen==Screen.STAT_CALC){
            boolean powerFollow=!statCalcResult.isEmpty()&&!model.shift()&&java.util.Set.of("x²","xʸ").contains(key);
            var fractionEdit=PhysicalFieldFraction.edit(model,statCalcResult.isEmpty()?statCalcInput:powerFollow?"ans":"",statCalcResult.isEmpty()?statCalcCaret:powerFollow?3:0,key);
            if(fractionEdit!=null){statCalcInput=fractionEdit.source();statCalcCaret=fractionEdit.caret();statCalcResult="";return;}
            if(model.cwLayout()&&"VARIABLE".equals(key)){
                statVariableOrigin=screen;
                statVariableActions=statCalcResult.isEmpty()?new String[]{"Recall","Edit"}:new String[]{"Store","Recall","Edit"};
                screen=Screen.STAT_STORE_VARIABLES;selection=0;return;
            }
            if("CATALOG".equals(key)){
                if(model.cwLayout())openStatisticsCatalog();
                else {screen=Screen.STAT_CATALOG;selection=0;}
                return;
            }
            if("TOOLS".equals(key)){
                screenBeforeTools=screen;screen=Screen.STAT_TOOLS;selection=0;return;
            }
            if("AC".equals(key)){
                statCalcInput="";statCalcResult="";statCalcCaret=0;
                lastStatExpression=lastStatAnswer=previousStatExpression=previousStatAnswer="";
                return;
            }
            if("LEFT".equals(key)||"RIGHT".equals(key)){
                boolean replay=!statCalcResult.isEmpty();statCalcResult="";
                if(replay)statCalcCaret="LEFT".equals(key)?0:statCalcInput.length();
                else statCalcCaret=Math.max(0,Math.min(statCalcInput.length(),statCalcCaret+("LEFT".equals(key)?-1:1)));
                return;
            }
            if("DEL".equals(key)){
                if(statCalcCaret>0){statCalcInput=statCalcInput.substring(0,statCalcCaret-1)+statCalcInput.substring(statCalcCaret);statCalcCaret--;}
                statCalcResult="";return;
            }
            if("EXE".equals(key)||"=".equals(key)||"OK".equals(key)){
                try{
                    Map<String,Complex> vars=new LinkedHashMap<>(model.variables());
                    try{vars.putAll(StatisticsExpressions.variables(statistics,statRegression));}
                    catch(IllegalArgumentException missingData){/* Pure arithmetic still works. */}
                    Complex v;Map<String,Complex> coordinateStores=Map.of();
                    PhysicalCoordinateExpression.Pair coordinate=!model.enhanced()?PhysicalCoordinateExpression.evaluate(statCalcInput,model,vars):null;
                    String suffix=null;
                    for(String candidate:statistics.paired?new String[]{"x̂₁","x̂₂","x̂","ŷ"}:new String[]{"→t"})if(statCalcInput.endsWith(candidate)){suffix=candidate;break;}
                    if(coordinate!=null)v=coordinate.firstValue();
                    else if(suffix==null){
                        if(model.enhanced())v=Expression.eval(statCalcInput,model.angle(),vars,model.activeFunctionDefinitions());
                        else{
                            var evaluated=com.novacalc.app.math.MathIOEvaluator.calculateWithCoordinates(com.novacalc.app.math.MathIODocument.parse(statCalcInput),
                                model.angle(),vars,model.activeFunctionDefinitions(),!model.cwLayout(),model.format());
                            v=evaluated.value;coordinateStores=evaluated.coordinateStores;
                        }
                    }
                    else{
                        String expression=statCalcInput.substring(0,statCalcInput.length()-suffix.length());
                        Complex argument=model.enhanced()?Expression.eval(expression,model.angle(),vars,model.activeFunctionDefinitions()):Expression.evalPhysical(expression,model.angle(),vars,model.activeFunctionDefinitions(),true,!model.cwLayout(),model.format());
                        if(!argument.finite()||Math.abs(argument.im)>1e-10)throw new IllegalArgumentException("Real estimate argument required");
                        if(!model.enhanced()){
                            java.math.BigDecimal arg=argument.decimalValue()!=null?argument.decimalValue():java.math.BigDecimal.valueOf(argument.re);
                            java.math.BigDecimal value;
                            if(suffix.equals("→t"))value=statistics.normalizedDecimal(arg);
                            else if(suffix.equals("ŷ"))value=statistics.estimateYDecimal(statRegression,arg);
                            else{
                                java.math.BigDecimal[] estimates=statistics.estimateXDecimal(statRegression,arg);
                                int index=suffix.equals("x̂₂")?1:0;
                                if(index>=estimates.length)throw new IllegalArgumentException("No second estimated x");
                                value=estimates[index];
                            }
                            v=Complex.physicalDecimal(value,!model.cwLayout());
                        }else{
                            if(suffix.equals("→t")){
                                var stats=statistics.summary();
                                if(!(stats.popSdX>0))throw new IllegalArgumentException("Population SD must be nonzero");
                                v=Complex.real((argument.re-stats.meanX)/stats.popSdX);
                            }else if(suffix.equals("ŷ"))v=Complex.real(statistics.estimateY(statRegression,argument.re));
                            else{
                                double[] estimates=statistics.estimateX(statRegression,argument.re);
                                int index=suffix.equals("x̂₂")?1:0;
                                if(index>=estimates.length)throw new IllegalArgumentException("No second estimated x");
                                v=Complex.real(estimates[index]);
                            }
                        }
                    }
                    v=model.physicalNumericValue(v);
                    if(coordinate!=null)coordinate.store(model);
                    else coordinateStores.forEach(model::storeVariable);
                    statCalcResult=coordinate!=null?coordinate.display(model):model.formatVariable(v,model.format());
                    if(physicalStats()){
                        if(!statCalcInput.equals(lastStatExpression)){
                            previousStatExpression=lastStatExpression;previousStatAnswer=lastStatAnswer;
                        }
                        lastStatExpression=statCalcInput;lastStatAnswer=statCalcResult;
                    }
                    if(!model.enhanced())model.acceptModeComplex(v);
                }catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();}
                return;
            }
            insertStatCalc(statKeyToken(key));
            return;
        }
        if(screen==Screen.STAT_GRID){
            var fractionEdit=PhysicalFieldFraction.edit(model,statTyping?statDraft:"",statTyping?statDraftCaret:0,key);
            if(fractionEdit!=null){statDraft=fractionEdit.source();statDraftCaret=fractionEdit.caret();statTyping=true;return;}
            if("TOOLS".equals(key)){commitStat();screenBeforeTools=screen;screen=Screen.STAT_TOOLS;selection=0;return;}
            if("AC".equals(key)){
                if(statTyping){statDraft="";statDraftCaret=0;statTyping=false;}
                else if(!model.cwLayout())enterStatisticsCalc();
                else {screen=Screen.STAT_OPTIONS;selection=0;}
                return;
            }
            if("EXE".equals(key)||"=".equals(key)||"OK".equals(key)){
                if(!statTyping){
                    if(model.cwLayout()){screen=Screen.STAT_OPTIONS;selection=0;}
                    else statistics.advance();
                }else{commitStat();statistics.advance();}
                return;
            }
            if(Arrays.asList("UP","DOWN","LEFT","RIGHT").contains(key)){
                commitStat();statistics.move(key);return;
            }
            if("DEL".equals(key)){
                if(statTyping){if(statDraftCaret>0){statDraft=statDraft.substring(0,statDraftCaret-1)+statDraft.substring(statDraftCaret);statDraftCaret--;}}
                else statistics.deleteRow();return;
            }
            if(physicalStats()&&"CATALOG".equals(key)){
                if(statTyping)openStatisticsCatalog();return;
            }
            if(physicalStats()&&"VARIABLE".equals(key)&&statTyping){
                statVariableOrigin=screen;statVariableActions=new String[]{"Recall"};screen=Screen.STAT_STORE_VARIABLES;selection=0;return;
            }
            if("CATALOG".equals(key)||("VARIABLE".equals(key)&&model.cwLayout())){
                commitStat();selection=0;
                if(model.cwLayout()){statVariableOrigin=screen;statVariableActions=new String[]{"Store"};screen=Screen.STAT_STORE_VARIABLES;}
                else {screenBeforeTools=Screen.STAT_GRID;screen=Screen.STAT_TOOLS;}
                return;
            }
            String t=statKeyToken(key);
            if(t!=null){if(!statTyping){statTyping=true;statDraft="";statDraftCaret=0;}
                if(statDraft.length()+t.length()<=44){statDraft=statDraft.substring(0,statDraftCaret)+t+statDraft.substring(statDraftCaret);statDraftCaret+=t.length();}}
            return;
        }
        if(screen==Screen.STAT_RESULTS){
            if(physicalStats()){
                int maximum=Math.max(0,((statLabels.size()-1)/STAT_RESULT_ROWS_VISIBLE)*STAT_RESULT_ROWS_VISIBLE);
                if("UP".equals(key)||"PAGE_UP".equals(key))
                    statResultsOffset=Math.max(0,statResultsOffset-STAT_RESULT_ROWS_VISIBLE);
                else if("DOWN".equals(key)||"PAGE_DOWN".equals(key)||"STAT_RESULTS_NEXT".equals(key))
                    statResultsOffset=Math.min(maximum,statResultsOffset+STAT_RESULT_ROWS_VISIBLE);
                else if("AC".equals(key))screen=statResultsBack;
                return;
            }
            // CalculatorSkin.statisticsResultsMove scrolls the first visible row;
            // no result is selected or highlighted by arrow presses on Android.
            final int maximum=Math.max(0,statLabels.size()-STAT_RESULT_ROWS_VISIBLE);
            if("UP".equals(key))statResultsOffset=Math.max(0,statResultsOffset-1);
            else if("DOWN".equals(key)||"STAT_RESULTS_NEXT".equals(key))
                statResultsOffset=Math.min(maximum,statResultsOffset+1);
            else if("LEFT".equals(key))statResultsOffset=Math.max(0,statResultsOffset-5);
            else if("RIGHT".equals(key))statResultsOffset=Math.min(maximum,statResultsOffset+5);
            else if("AC".equals(key)||"BACK".equals(key))screen=statResultsBack;
            return;
        }
        if(screen==Screen.TYPE||screen==Screen.STAT_OPTIONS||screen==Screen.STAT_TOOLS||screen==Screen.STAT_TOOL_DETAIL||screen==Screen.STAT_CONFIRM||screen==Screen.STAT_REGRESSIONS||screen==Screen.STAT_CATALOG||
                screen==Screen.STAT_STORE_VARIABLES||screen==Screen.STAT_STORE_ACTION){
            navigateChoice(key);return;
        }
    }
    private void handleStructured(String key){
        if(screen==Screen.OPERATION){navigateChoice(key);return;}
        if(screen==Screen.RESULT){
            if("UP".equals(key))selection=Math.max(0,selection-1);
            else if("DOWN".equals(key))selection=Math.min(result.split("\\R",-1).length-1,selection+1);
            else if("LEFT".equals(key))horizontalOffset=Math.max(0,horizontalOffset-12);
            else if("RIGHT".equals(key))horizontalOffset+=12;
            else if("EXE".equals(key)||"=".equals(key)||"AC".equals(key))screen=Screen.FIELDS;
            else if("TOOLS".equals(key)){screen=Screen.OPERATION;selection=0;}
            return;
        }
        if("TOOLS".equals(key)){preserveFields();screen=Screen.OPERATION;selection=0;return;}
        if("UP".equals(key)){fieldIndex=Math.max(0,fieldIndex-1);return;}
        if("DOWN".equals(key)){fieldIndex=Math.min(values.length-1,fieldIndex+1);return;}
        if("LEFT".equals(key)){horizontalOffset=Math.max(0,horizontalOffset-1);return;}
        if("RIGHT".equals(key)){horizontalOffset++;return;}
        if("AC".equals(key)){if(values.length>0)values[fieldIndex]="";return;}
        if("DEL".equals(key)){
            if(values.length>0&&!values[fieldIndex].isEmpty())values[fieldIndex]=values[fieldIndex].substring(0,values[fieldIndex].length()-1);
            return;
        }
        if("EXE".equals(key)||"=".equals(key)||"OK".equals(key)){
            if(fieldIndex+1<values.length)fieldIndex++;
            else calculate();return;
        }
        String t=token(key);if(t!=null&&values.length>0&&values[fieldIndex].length()<256)values[fieldIndex]+=t;
    }
    private void navigateChoice(String key){
        String[] choices=choices();if(choices.length==0)return;
        if(physicalStats()&&screen==Screen.STAT_STORE_VARIABLES){
            if(java.util.Set.of("UP","DOWN","LEFT","RIGHT").contains(key)){
                selection=CwLcdPolicy.variableMove(selection,key,choices.length);return;
            }
            if(key.matches("[0-9.]")&&java.util.Arrays.asList(statVariableActions).contains("Edit")){
                statStoreVariable=CW_STAT_VARIABLES[selection];
                statForm=new CatalogFormWorkflow(model,"EDIT_VAR:"+statStoreVariable,statistics,statRegression);
                statForm.setField(0,key);screen=Screen.STAT_FORM;selection=0;return;
            }
        }
        if("AC".equals(key)){
            if(screen==Screen.TYPE&&statistics==null)return;
            if(!model.cwLayout()&&(screen==Screen.STAT_TOOL_DETAIL||screen==Screen.STAT_TOOLS||screen==Screen.TYPE)){screen=screenBeforeTools;selection=0;return;}
            back();selection=0;return;
        }
        if("LEFT".equals(key)&&model.cwLayout()){
            if(screen==Screen.STAT_CATALOG){back();return;}
            if(screen==Screen.STAT_STORE_ACTION){screen=Screen.STAT_STORE_VARIABLES;selection=0;return;}
            if(screen==Screen.STAT_STORE_VARIABLES){screen=statVariableOrigin;selection=0;return;}
            if(screen==Screen.STAT_TOOL_DETAIL)screen=Screen.STAT_TOOLS;
            else if(screen==Screen.STAT_REGRESSIONS)screen=statRegressionFromCalc?Screen.STAT_CALC:Screen.STAT_OPTIONS;
            else if(screen==Screen.STAT_TOOLS)screen=screenBeforeTools;
            else screen=Screen.STAT_GRID;
            selection=0;return;
        }
        if("RIGHT".equals(key)&&model.cwLayout()){
            if(screen==Screen.STAT_STORE_VARIABLES)selectChoice();
            else if(screen==Screen.STAT_CATALOG&&statCatalogNode!=null&&
                statCatalogNode.child(selection).isGroup())selectChoice();
            else if(screen==Screen.STAT_OPTIONS&&statistics.paired&&selection>0)selectChoice();
            else if(screen==Screen.STAT_TOOLS&&(screenBeforeTools==Screen.STAT_GRID||"Select Reg Type".equals(choices[selection])))selectChoice();
            else if(screen==Screen.STAT_TOOL_DETAIL&&"Edit".equals(statToolGroup)&&selection==1)selectChoice();
            return;
        }
        if("UP".equals(key)||(!model.cwLayout()&&"LEFT".equals(key))){
            selection=Math.max(0,selection-1);return;
        }
        if("DOWN".equals(key)||(!model.cwLayout()&&"RIGHT".equals(key))){
            selection=Math.min(choices.length-1,selection+1);return;
        }
        if("EXE".equals(key)||"OK".equals(key)||"=".equals(key)){selectChoice();return;}
        if(!model.cwLayout()&&key.matches("[1-9]")&&Integer.parseInt(key)<=choices.length){selection=Integer.parseInt(key)-1;selectChoice();}
    }
    /** The LCD owns this screen. View rows are NOT fed to the scalar expression field. */
    public View view(){
        if(isStatistics())syncEsFrequency();
        if(isStatistics()&&!model.enhanced()&&notice.startsWith("ERROR:")){
            String reason=notice.toLowerCase(java.util.Locale.ROOT);
            String label=reason.matches("(?s).*(syntax|unexpected token|expected|missing|unknown identifier|invalid expression).*")?"Syntax ERROR":"Math ERROR";
            return new View(label,new String[]{label},0,0,"stat-error",null,false,new boolean[0],false);
        }
        if(statForm!=null)return statForm.view();
        if(androidFlow!=null){
            View base=androidFlow.view();
            return new View(base.title,base.lines,base.selected,base.horizontalOffset,base.footer,
                androidFlow.tableView(),screen()==Screen.ANDROID_MENU,androidFlow.menuChildren(),false,
                androidFlow.stage()==AndroidModeFlow.Stage.RESULT,
                base.title.startsWith("BASE-N • ")?androidFlow.baseHistoryIndex():androidFlow.resultIndex(),
                base.title.startsWith("BASE-N • ")?androidFlow.baseHistorySize():androidFlow.resultPages().length,androidFlow.polynomialComplexIndicator());
        }
        String title=mode,footer="▲▼ move   EXE select   BACK return";
        List<String> lines=new ArrayList<>();int selected=-1;
        if(isStatistics()){
            switch(screen){
                case TYPE:title=model.cwLayout()?"STATISTICS • Type":"STAT • Type";
                    lines.addAll(Arrays.asList(choices()));selected=selection;break;
                case STAT_GRID:{
                    title="STAT "+(statistics.paired?"2-VAR":"1-VAR")+(statistics.frequency?"  Freq":"");
                    StringBuilder header=new StringBuilder("#");for(int c=0;c<statistics.columns();c++)header.append("    ").append(statistics.heading(c));
                    lines.add(header.toString());
                    int show=statisticsVisibleRows(),start=firstStatisticsRow(show);
                    for(int r=start;r<Math.min(statistics.rows(),start+show);r++){
                        StringBuilder row=new StringBuilder(String.format("%2d",r+1));
                        for(int c=0;c<statistics.columns();c++){
                            String val=r==statistics.row()&&c==statistics.col()&&statTyping?statDraft.substring(0,statDraftCaret)+"▏"+statDraft.substring(statDraftCaret):statistics.text(r,c);
                            if(val.length()>10)val=val.substring(0,10)+"…";
                            row.append("  ").append(r==statistics.row()&&c==statistics.col()?"["+val+"]":val.isEmpty()?"·":val);
                        }
                        lines.add(row.toString());
                        if(r==statistics.row())selected=lines.size()-1;
                    }
                    footer=model.cwLayout()?"EXE save/options  TOOLS edit":"= save  AC results  SHIFT+1";break;
                }
                case STAT_OPTIONS:title="STATISTICS • Results";lines.addAll(Arrays.asList(choices()));selected=selection;break;
                case STAT_TOOLS:title=model.cwLayout()?"STATISTICS • TOOLS":"SHIFT 1 • STAT";lines.addAll(Arrays.asList(choices()));selected=selection;break;
                case STAT_TOOL_DETAIL:title=(model.cwLayout()?"STATISTICS • ":"STAT • ")+statToolGroup;lines.addAll(Arrays.asList(choices()));selected=selection;break;
                case STAT_CONFIRM:title="Delete all STAT data?";lines.addAll(Arrays.asList(choices()));selected=selection;break;
                case STAT_REGRESSIONS:title=statRegressionForCalc?"STATISTICS • Regression Type":"STAT • Regression";
                    lines.addAll(Arrays.asList(choices()));selected=selection;break;
                case STAT_CATALOG:
                    title=model.cwLayout()&&statCatalogNode!=null?"CW • "+statCatalogNode.label:"STAT • Catalog";
                    lines.addAll(Arrays.asList(choices()));selected=selection;break;
                case STAT_STORE_VARIABLES:title=physicalStats()?"VARIABLE":"STATISTICS • CATALOG";lines.addAll(Arrays.asList(choices()));selected=selection;break;
                case STAT_STORE_ACTION:title=statStoreVariable+"=";lines.addAll(Arrays.asList(choices()));selected=selection;break;
                case STAT_CALC:
                    title="STAT • Calculation";
                    lines.add(statCalcResult.isEmpty()?statCalcInput.substring(0,statCalcCaret)+"▏"+statCalcInput.substring(statCalcCaret):statCalcInput);
                    if(!statCalcResult.isEmpty()){
                        lines.add("= "+statCalcResult);
                        if(physicalStats()&&!previousStatExpression.isEmpty()){
                            lines.add(previousStatExpression);lines.add(previousStatAnswer);
                        }
                    }
                    footer=physicalStats()&&statCalcInput.isEmpty()?"stat-idle:"+
                        (statistics.paired?CW_STAT_REGRESSION_RESULTS[java.util.Arrays.asList(StatisticsTable.REGRESSIONS).indexOf(statRegression)].replace(" ",""):"1-Variable"):
                        model.cwLayout()?"CATALOG values   EXE evaluate":"SHIFT 1: STAT   = evaluate";break;
                case STAT_RESULTS:
                    title=statCaption;for(int i=0;i<statLabels.size();i++)lines.add(statLabels.get(i)+" = "+statValues.get(i));
                    selected=statResultsOffset;footer="▲▼ scroll  ◀▶ five rows  BACK data";break;
                case STAT_DETAIL:
                    title="STAT • "+statLabels.get(statDetailIndex);
                    lines.add("Full value:");
                    String complete=statValues.get(statDetailIndex);
                    for(int offset=0;offset<complete.length();offset+=28)
                        lines.add(complete.substring(offset,Math.min(offset+28,complete.length())));
                    footer="BACK returns to Statistics results";break;
                default:break;
            }
        }else{
            switch(screen){
                case OPERATION:title=mode+" • Select";lines.addAll(Arrays.asList(operations));selected=selection;break;
                case FIELDS:
                    title=mode+" • "+operation;
                    for(int i=0;i<fieldNames.length;i++)lines.add(fieldNames[i]+": "+values[i]+(i==fieldIndex?"▏":""));
                    selected=fieldIndex;footer="EXE next/run   TOOLS operations";break;
                case RESULT:
                    title=mode+" • Result";lines.addAll(Arrays.asList(result.split("\\R",-1)));
                    selected=selection;footer="▲▼ lines ◀▶ digits   EXE edit";break;
                default:break;
            }
        }
        if(!notice.isEmpty())footer=notice;
        GridData cells=androidFlow!=null?androidFlow.tableView():statisticsGridView();
        boolean isMenu=(androidFlow!=null&&screen()==Screen.ANDROID_MENU)||
            (androidFlow==null&&(screen==Screen.TYPE||screen==Screen.OPERATION||screen==Screen.STAT_OPTIONS||
             screen==Screen.STAT_TOOLS||screen==Screen.STAT_TOOL_DETAIL||screen==Screen.STAT_CONFIRM||
             screen==Screen.STAT_REGRESSIONS||screen==Screen.STAT_CATALOG||
             screen==Screen.STAT_STORE_VARIABLES||screen==Screen.STAT_STORE_ACTION));
        boolean[] children=androidFlow!=null?androidFlow.menuChildren():new boolean[0];
        if(physicalStats()&&screen==Screen.STAT_OPTIONS&&statistics.paired)
            children=new boolean[]{false,true,true};
        if(physicalStats()&&screen==Screen.STAT_TOOLS){
            children=new boolean[lines.size()];
            for(int i=0;i<children.length;i++)children[i]=screenBeforeTools==Screen.STAT_GRID||lines.get(i).equals("Select Reg Type");
        }
        if(physicalStats()&&screen==Screen.STAT_TOOL_DETAIL&&"Edit".equals(statToolGroup))children=new boolean[]{false,true};
        if(screen==Screen.STAT_STORE_VARIABLES&&physicalStats()){children=new boolean[lines.size()];Arrays.fill(children,true);}
        if(screen==Screen.STAT_CATALOG&&model.cwLayout()&&statCatalogNode!=null){
            children=new boolean[statCatalogNode.children.size()];
            for(int i=0;i<children.length;i++)children[i]=statCatalogNode.child(i).isGroup();
        }
        return new View(title,lines.toArray(new String[0]),selected,horizontalOffset,footer,cells,isMenu,children,
            screen==Screen.STAT_RESULTS);
    }
    private GridData statisticsGridView(){
        if(screen!=Screen.STAT_GRID||statistics==null)return null;
        int visible=statisticsVisibleRows(),first=firstStatisticsRow(visible);
        int count=Math.min(visible,statistics.rows()-first);
        String[] headers=new String[statistics.columns()];
        for(int c=0;c<headers.length;c++)headers[c]=statistics.heading(c);
        String[][] cells=new String[count][headers.length];
        for(int r=0;r<count;r++)for(int c=0;c<headers.length;c++){
            int actual=first+r;
            cells[r][c]=actual==statistics.row()&&c==statistics.col()&&statTyping?statDraft.substring(0,statDraftCaret)+"│"+statDraft.substring(statDraftCaret):statistics.text(actual,c);
            if(model.cwLayout()&&!model.enhanced()&&!(actual==statistics.row()&&c==statistics.col()&&statTyping))
                cells[r][c]=com.novacalc.app.math.LcdNumericPreview.compactCell(cells[r][c],6);
        }
        String selected=statTyping?statDraft.substring(0,statDraftCaret)+"│"+statDraft.substring(statDraftCaret):statistics.text(statistics.row(),statistics.col());
        return new GridData("Statistics",model.cwLayout()?"CW STAT":"ES STAT",headers,cells,first,0,statistics.row(),statistics.col(),selected);
    }
    /** LCD cell information exported by the Android-derived state machines. */
    public static final class GridData {
        public final String kind,context;
        public final String[] headings;
        public final String[][] values;
        public final int firstRow,firstColumn,selectedRow,selectedColumn;
        public final String selectedValue;
        public GridData(String kind,String[] headings,String[][] values,int firstRow,int firstColumn,
                        int selectedRow,int selectedColumn,String selectedValue){
            this(kind,kind,headings,values,firstRow,firstColumn,selectedRow,selectedColumn,selectedValue);
        }
        public GridData(String kind,String context,String[] headings,String[][] values,int firstRow,int firstColumn,
                        int selectedRow,int selectedColumn,String selectedValue){
            this.kind=kind;this.context=context;this.headings=headings.clone();this.values=new String[values.length][];
            for(int i=0;i<values.length;i++)this.values[i]=values[i].clone();
            this.firstRow=firstRow;this.firstColumn=firstColumn;
            this.selectedRow=selectedRow;this.selectedColumn=selectedColumn;
            this.selectedValue=selectedValue==null?"":selectedValue;
        }
    }
    public static final class View {
        public final String title;
        public final String[] lines;
        public final int selected, horizontalOffset;
        public final String footer;
        public final GridData grid;
        public final boolean menu,statisticsResults,resultPage;
        public final boolean[] menuChildren;
        public final int pageIndex,pageCount;
        public final boolean polynomialComplex;
        View(String title,String[] lines,int selected,int horizontalOffset,String footer){
            this(title,lines,selected,horizontalOffset,footer,null,false,new boolean[0],false);
        }
        View(String title,String[] lines,int selected,int horizontalOffset,String footer,
             GridData grid,boolean menu,boolean[] menuChildren,boolean statisticsResults){
            this(title,lines,selected,horizontalOffset,footer,grid,menu,menuChildren,statisticsResults,false);
        }
        View(String title,String[] lines,int selected,int horizontalOffset,String footer,
             GridData grid,boolean menu,boolean[] menuChildren,boolean statisticsResults,boolean resultPage){
            this(title,lines,selected,horizontalOffset,footer,grid,menu,menuChildren,statisticsResults,resultPage,0,0,false);
        }
        View(String title,String[] lines,int selected,int horizontalOffset,String footer,
             GridData grid,boolean menu,boolean[] menuChildren,boolean statisticsResults,boolean resultPage,int pageIndex,int pageCount,boolean polynomialComplex){
            this.pageIndex=pageIndex;this.pageCount=pageCount;this.polynomialComplex=polynomialComplex;
            this.title=title;this.lines=lines.clone();this.selected=selected;
            this.horizontalOffset=horizontalOffset;this.footer=footer;
            this.grid=grid;this.menu=menu;this.menuChildren=menuChildren.clone();
            this.statisticsResults=statisticsResults;this.resultPage=resultPage;
        }
    }
}
