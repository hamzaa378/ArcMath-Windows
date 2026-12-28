package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.util.*;
import java.math.BigDecimal;
import java.util.function.*;

/**
 * UI-independent adaptation of the physical workflows in Android MainActivity.
 * The Android math classes own editable grids, tables and calculations.
 * Rendering is performed by the existing LCD face; no second expression parser.
 */
final class AndroidModeFlow {
    enum Stage { MENU, FORM, GRID, TABLE, SHEET, SHEET_PICK, SHEET_GRAB, DIST_LIST, MATHBOX_TABLE, RESULT, FORM_ERROR, EXPRESSION, VECTOR_HINT, MATRIX_RESULT }
    interface GridFinish { String[] finish(double[][] values); }
    interface FormFinish { String[] finish(String[] values); }
    static final class Menu {
        final String title; final String[] entries; final IntConsumer action; int selected; boolean[] children;
        Menu(String title,String[] entries,IntConsumer action){this.title=title;this.entries=entries;this.action=action;}
    }
    private final DesktopModel model;
    private final String mode;
    private Stage stage;
    private Menu menu;
    private Runnable returnVariableMenu;
    private java.util.function.BiConsumer<String,String> variableEditOpener;
    private final java.util.Map<Integer,Complex> resultScalars=new java.util.HashMap<>();
    private final java.util.Map<Integer,String> originalResultFormat=new java.util.HashMap<>();
    private record ExactCoefficient(String committed,String source){}
    private final java.util.Map<Integer,ExactCoefficient> coefficientSources=new java.util.HashMap<>();
    private Complex nextFormScalar;
    private Menu mathBoxResultTypes;
    private final Deque<Menu> menuParents=new ArrayDeque<>();
    private CalculatorGrid grid;
    private GridFinish gridFinish;
    /** Matrix/Vector grids commit on BACK/AC, matching Android GridSession.saveOnBack. */
    private boolean gridSaveOnBack;
    private String gridTitle;
    private NumberTable numberTable;
    private String tableEditing="";
    private boolean tableTyping;
    private int tableCaret,tableOffset;
    private boolean replaceTableDraft;
    private boolean physicalTable(){return model.profile()==DesktopModel.Profile.CW&&isTable();}
    private int tableViewport(){return model.enhanced()&&model.enhancedTableVisibleRows()>0?
        model.enhancedTableVisibleRows():cw()?4:3;}
    private int tableFirstRow(int count){
        if(model.enhanced())return numberTable.firstVisibleRow(count);
        int selected=numberTable.row();
        if(selected<tableOffset)tableOffset=selected;
        else if(selected>=tableOffset+count)tableOffset=selected-count+1;
        tableOffset=Math.max(0,Math.min(tableOffset,Math.max(0,numberTable.rows()-count)));
        return tableOffset;
    }
    private String fFunction="",gFunction="";
    private int tableType=NumberTable.BOTH;
    private double tableStart=1,tableEnd=5,tableStep=1;
    private java.math.BigDecimal[] decimalTableRange;
    private String formTitle;
    private String[] formNames={},formValues={};
    private int formIndex;
    private boolean formTyping;
    private int distributionFormFirst;
    private boolean formReplaceInitial;
    private boolean formRequiresExecuteRow;
    private int formCaret;
    private FormFinish formFinish;
    private Runnable formBack;
    private final Map<String,double[][]> matrices;
    private final Map<String,double[]> vectors;
    private final SheetMath sheet=new SheetMath();
    private int sheetRow,sheetCol,sheetRowOffset,sheetColOffset;
    private boolean showSheetFormula=true; // Android defaults Show Cell to Formula
    // Android Spreadsheet paste/Grab are keypad-driven selections in the LCD,
    // never separate source/destination entry forms.
    private String sheetPasteFrom="";
    private boolean sheetPasteCut;
    private int grabRow,grabCol;
    private Stage catalogReturnStage;
    private DistributionList distribution;
    private int distributionKind;
    private String[] pages={};
    private int page;
    private int horizontalOffset;
    private String notice="";
    private String registerError="";
    private String formError="";
    private Stage formErrorReturnStage=Stage.FORM;
    private String expr="";
    private int registerCaret;
    private boolean registerAnswer;
    private final BaseNCalculator physicalBase;
    private boolean baseError;
    private boolean baseHasResult;
    private CWMath.Simulation simulation;
    private MathBoxTable mathBoxTable;
    private int attemptDraft=5;
    private MatrixLcdResult matrixLcd;
    private boolean vectorAnswer;
    private Stage registerMenuHome;
    private int sameResult;
    private boolean dice=true;
    private int units=2,trials=20;
    private String previousTitle="";
    private Stage previousStage;
    private final Map<String,String> savedParameters=new HashMap<>();
    // Keep Distribution parameters isolated from Solver/Table/Spreadsheet forms.
    private final Map<String,String> distributionParametersMemory;
    private String solverEquation="";
    private String solverTarget="x";
    private double solverGuess;
    private double solverIteration=Double.NaN;
    private EquationSolver.Result solverLast;
    private boolean solverResult;
    /** The Android CW coefficient editor returns to the exact degree/type menu. */
    private int inequalityDegree=2,inequalitySignIndex=0;
    private int equationMenuIndex=0,equationSubIndex=0;
    private boolean complexRoots=true;

    AndroidModeFlow(DesktopModel model){
        this.model=model;mode=model.mode();sheet.setAngle(model.angle());sheet.setContext(model::variables,model::activeFunctionDefinitions,model::angle);sheet.setNumberFormatContext(model::format);sheet.setExternalContextRecalcRequired(!model.enhanced());
        physicalBase=new BaseNCalculator(model.cwLayout());
        this.matrices=model.storedMatrices;this.vectors=model.storedVectors;
        this.distributionParametersMemory=model.distributionParameterMemory;
        this.fFunction=model.tableF;this.gFunction=model.tableG;
        this.tableType=model.tableType;
        this.tableStart=model.tableStart;this.tableEnd=model.tableEnd;this.tableStep=model.tableStep;
        this.decimalTableRange=model.exactTableRange();
        this.numberTable=model.storedNumberTable;
        switch(mode){
            case "TABLE":case "Table":openTable();break;
            case "EQN":case "Equation":equations();break;
            case "MATRIX":case "Matrix":matrixEntry();break;
            case "VECTOR":case "Vector":vectorEntry();break;
            case "Spreadsheet":stage=Stage.SHEET;break;
            case "Distribution":distributionEntry();break;
            case "Inequality":inequality();break;
            case "Ratio":ratio();break;
            case "Math Box":mathBox();break;
            case "BASE-N":case "Base-N":stage=Stage.EXPRESSION;break;
            default:stage=Stage.EXPRESSION;
        }
    }
    Stage stage(){return stage;}
    boolean inlineSheet(){return cw()&&!model.enhanced()&&stage==Stage.FORM&&mode.equals("Spreadsheet")&&formTitle.startsWith("SPREADSHEET • ");}
    boolean editingDefinition(){return stage==Stage.FORM&&formTitle.startsWith("Define ");}
    boolean editingF(){return formTitle.equals("Define f(x)");}
    boolean inlineTable(){return cw()&&!model.enhanced()&&stage==Stage.FORM&&isTable()&&formTitle.startsWith("TABLE • x(");}
    private String inlineDraft(){String v=formValues[0];int c=Math.max(0,Math.min(formCaret,v.length()));return v.substring(0,c)+"│"+v.substring(c);}
    private Stage displayStage(){return inlineSheet()?Stage.SHEET:inlineTable()?Stage.TABLE:stage;}
    boolean isCwProfile(){return cw();}
    CalculatorGrid grid(){return grid;}
    NumberTable numberTable(){return numberTable;}
    SheetMath sheet(){return sheet;}
    /** Android Enhanced > Spreadsheet extras > Copy/Fill: reuse the same
     * SheetMath instance, form transitions and EXE navigation. */
    void enhancedCopyFill(){
        if(!model.enhanced()||!"Spreadsheet".equals(mode))
            throw new IllegalStateException("Enhanced Spreadsheet required");
        menu("COPY / FILL",choice->{
            if(choice==0){
                form("Copy cell",new String[]{"Source","Destination"},
                    new String[]{"B1","B2"},v->{
                        sheet.copy(v[0],v[1]);stage=Stage.SHEET;return null;
                    });
            }else{
                form("Fill range",new String[]{"Source","Bottom-right"},
                    new String[]{"B1","B5"},v->{
                        sheet.fill(v[0],v[1]);stage=Stage.SHEET;return null;
                    });
            }
        },"Copy relative formula","Fill from cell");
    }
    boolean deleteSelectedSpreadsheetCell(){
        if(stage!=Stage.SHEET)return false;
        sheet.put(sheetAddress(),"");return true;
    }
    DistributionList distributionList(){return distribution;}
    String notice(){return notice;}
    String[] resultPages(){return pages.clone();}
    int resultIndex(){return page;}
    boolean polynomialComplexIndicator(){return cw()&&complexRoots&&CwCoefficientScreen.polynomial(gridTitle);}
    String fullText(){
        if(stage==Stage.RESULT)return String.join("\n",pages);
        if(stage==Stage.MATHBOX_TABLE){
            StringBuilder out=new StringBuilder("MATH BOX\n");
            for(int c=0;c<mathBoxTable.columns();c++)out.append(mathBoxTable.heading(c)).append('\t');
            for(int r=0;r<mathBoxTable.rows();r++){
                out.append('\n');for(int c=0;c<mathBoxTable.columns();c++)out.append(mathBoxTable.value(r,c)).append('\t');
            }
            return out.toString();
        }
        StringBuilder b=new StringBuilder(view().title).append('\n');
        for(String line:view().lines)b.append(line).append('\n');
        return b.toString();
    }
    private boolean cw(){return model.cwLayout();}
    private void menu(String title,String[] entries,IntConsumer action){
        if(stage==Stage.MENU&&menu!=null)menuParents.push(menu);
        menu=new Menu(title,entries,action);stage=Stage.MENU;
    }
    private void menu(String title,IntConsumer action,String... entries){menu(title,entries,action);}
    private void result(String title,String... text){
        previousStage=stage;previousTitle=title;
        pages=text.clone();page=0;horizontalOffset=0;stage=Stage.RESULT;
    }
    private void form(String title,String[] labels,String[] initial,FormFinish done){
        formTitle=title;formNames=labels.clone();formValues=initial.clone();formIndex=0;distributionFormFirst=0;formTyping=false;formCaret=formValues.length==0?0:formValues[0].length();formFinish=done;
        // Android FormSession keeps a default expression for ordinary ES
        // forms and only replaces the initial field for designated editors.
        formReplaceInitial=title.startsWith("Define ")||title.startsWith("TABLE • x(")||
            title.startsWith("TABLE • Range")||title.startsWith("SOLVER • Initial Value")||
            title.startsWith("DISTRIBUTION •")||title.startsWith("Fill Value")||
            title.startsWith("Fill Formula")||title.equals("MATH BOX • Attempts")||
            java.util.Arrays.asList("Normal PD","Normal CD","Inverse Normal",
                "Binomial PD","Binomial CD","Poisson PD","Poisson CD").contains(title);
        // Android uses an Execute row only for parameter screens; ordinary
        // Spreadsheet cells / equation entries commit with a single EXE.
        formRequiresExecuteRow=title.startsWith("SOLVER • Initial Value")||
            title.startsWith("TABLE • Range")||
            title.startsWith("DISTRIBUTION •")||title.startsWith("Fill Value")||
            title.startsWith("Fill Formula")||
            java.util.Arrays.asList("Normal PD","Normal CD","Inverse Normal",
                "Binomial PD","Binomial CD","Poisson PD","Poisson CD").contains(title);
        formBack=()->{if(numberTable!=null&&isTable())stage=Stage.TABLE;
                     else if(mode.equals("Spreadsheet"))stage=Stage.SHEET;
                     else if(distribution!=null)stage=Stage.DIST_LIST;
                     else if(menu!=null)stage=Stage.MENU;};
        stage=Stage.FORM;
    }
    private void grid(String title,CalculatorGrid editor,GridFinish done){
        gridTitle=title;grid=editor;gridFinish=done;coefficientSources.clear();
        gridSaveOnBack=mode.equals("Matrix")||mode.equals("MATRIX")||mode.equals("Vector")||mode.equals("VECTOR");
        stage=Stage.GRID;
    }
    private String fmt(double x){return model.format().format(model.physicalNumericValue(Complex.real(x)).re);}
    private static String editableNumber(double x){
        return java.math.BigDecimal.valueOf(x).stripTrailingZeros().toString();
    }
    private String displayTableCell(int row,int col){
        String value=numberTable.value(row,col);
        if(!value.isEmpty()&&value.matches("[+-]?(?:[0-9]+(?:[.][0-9]*)?|[.][0-9]+)(?:[Ee][+-]?[0-9]+)?")){
            try{return model.enhanced()?fmt(val(value)):model.format().format(numericValue(value));}catch(RuntimeException ignored){return value;}
        }
        return value;
    }
    private boolean equationCoefficients(){
        return gridTitle!=null&&(gridTitle.contains("UNKNOWNS")||gridTitle.startsWith("POLYNOMIAL"));
    }
    private Complex numericValue(String raw){
        Complex x=model.physicalNumericValue(model.enhanced()?Expression.eval(raw,model.angle(),model.variables(),model.activeFunctionDefinitions()):Expression.evalPhysical(raw,model.angle(),model.variables(),model.activeFunctionDefinitions(),true,!model.cwLayout(),model.format()));
        if(!x.finite()||(!model.enhanced()?x.im!=0:Math.abs(x.im)>1e-10))throw new IllegalArgumentException("Finite real value required");
        return x;
    }
    private double val(String raw){return numericValue(raw).re;}
    private java.math.BigDecimal exactDecimal(String raw){
        Complex value=numericValue(raw);
        return value.decimalValue()!=null?value.decimalValue():java.math.BigDecimal.valueOf(value.re);
    }
    private String token(String key){
        switch(key){
            case "×":return "*";case "÷":return "/";case "−":case "(-)":return "-";
            case "x²":return "^2";case "xʸ":return "^";case "x⁻¹":return "^(-1)";case "√":return "sqrt(";
            case "log□":return "logb(";case "log":return "log(";case "ln":return "ln(";
            case "×10ˣ":return "E";case "a b/c":return "/";
            case "sin":case "cos":case "tan":return key+"(";
            case "π":return "π";case "Ans":return "ans";
            default:return key.length()==1&&"0123456789.,;:=()^-+*/%xyzABCDEF".contains(key)?key:null;
        }
    }
    private String editorToken(String key){
        if(!cw()&&model.alpha()){
            model.press("ALPHA");return PhysicalKeyMap.alphaToken(key);
        }
        if(model.shift()){
            String fixed=PhysicalFieldFraction.fixedKey(model,key,true);
            model.press("SHIFT");
            if(fixed!=null)return fixed;
            if(cw()&&"(".equals(key)&&(mode.equals("Spreadsheet")||mode.equals("Equation")&&"SOLVER • Equation".equals(formTitle)))return "=";
            if(cw()&&"−".equals(key))return "-";
            String shifted=PhysicalKeyMap.shiftToken(cw(),key);
            if(cw()&&mode.equals("Spreadsheet")&&shifted!=null&&shifted.matches("[a-f]"))return shifted.toUpperCase(Locale.ROOT);
            return shifted;
        }
        if(!model.enhanced()&&"°′″".equals(key))return SexagesimalMath.entry();
        if(!model.enhanced()&&mode.equals("Spreadsheet")&&"×10ˣ".equals(key))return SheetMath.SCI_EXPONENT;
        if(!model.enhanced()&&"log□".equals(key)&&PhysicalFieldFraction.linear(model))return null;
        String fraction=PhysicalFieldFraction.linearKey(model,key);
        return fraction!=null?fraction:token(key);
    }
    private boolean selectKey(String key){return key.equals("EXE")||key.equals("OK")||(!cw()&&key.equals("="));}
    private boolean arrows(String key){return Arrays.asList("UP","DOWN","LEFT","RIGHT").contains(key);}
    boolean acceptsCatalogText(){return registerError.isEmpty()&&(stage==Stage.FORM||stage==Stage.GRID||stage==Stage.EXPRESSION||stage==Stage.DIST_LIST&&distribution!=null&&distribution.column()==0||
        stage==Stage.VECTOR_HINT&&physicalRegisterMode());}
    boolean functionKeyAvailable(){return acceptsCatalogText()||stage==Stage.TABLE||stage==Stage.SHEET;}
    /** ES editors permit recall but explicitly reject STO/M+. On the
     * Matrix/Vector calculation screen scalar results use ordinary memory. */
    boolean esMemoryAvailable(boolean store){
        if(cw()||!registerError.isEmpty())return false;
        if(isBaseN())return stage==Stage.EXPRESSION&&!baseError;
        if(!store&&(stage==Stage.GRID||stage==Stage.FORM))return true;
        return physicalRegisterMode()&&(stage==Stage.EXPRESSION||
            stage==Stage.RESULT&&registerAnswer&&resultScalars.containsKey(0));
    }
    void esMemory(String variable,boolean store){
        if(!esMemoryAvailable(store))return;
        if(isBaseN()){
            if(store){if(baseMemoryReady())model.storeVariable(variable,Complex.real(physicalBase.value()));}
            else {boolean immediate=physicalBase.showingResult()||physicalBase.expression().isEmpty();baseInsert("@"+variable);if(immediate)baseExecute();}
            return;
        }
        if(!store){
            String token=variable.toLowerCase(Locale.ROOT);
            if(stage==Stage.GRID||stage==Stage.FORM){insertCatalogText(token);return;}
            boolean immediate=stage==Stage.RESULT||expr.isBlank();
            if(stage==Stage.RESULT)clearRegisterExpression();
            registerInsert(token);
            if(immediate)registerExpressionKey(mode.equals("MATRIX"),"=");
        }else if(esScalarMemoryReady())model.storeVariable(variable,model.answer());
    }
    void esMemoryAdjust(int direction){
        if(!esMemoryAvailable(true))return;
        if(isBaseN()){
            if(!baseMemoryReady())return;
            try{model.storeVariable("m",model.physicalNumericValue(model.variable("m").add(Complex.real((long)direction*physicalBase.value()))));}
            catch(ArithmeticException ex){baseError=true;}return;
        }
        if(!esScalarMemoryReady())return;
        try{model.storeVariable("m",model.physicalNumericValue(model.variable("m").add(model.answer().scale(direction))));}
        catch(ArithmeticException ex){notice=registerError="Math ERROR";}
    }
    private boolean esScalarMemoryReady(){
        if(stage==Stage.EXPRESSION){
            if(expr.isBlank()){notice="Syntax ERROR";return false;}
            registerExpressionKey(mode.equals("MATRIX"),"=");
        }
        return stage==Stage.RESULT&&registerAnswer&&resultScalars.containsKey(0)&&notice.isBlank();
    }
    /** Insert a CATALOG-selected token into the active Android-derived editor. */
    void insertCatalogText(String text){
        if(text==null||text.isEmpty())return;
        switch(stage){
            case FORM:
                if(formIndex<formValues.length){
                    String before=formReplaceInitial&&!formTyping?"":formValues[formIndex];
                    int at=formReplaceInitial&&!formTyping?0:formCaret;
                    var edit=PhysicalFieldFraction.catalog(model,before,at,text);
                    if(edit!=null){
                        if(physicalSheetEntryLimit()&&SheetMath.inputBytes(edit.source())>49){notice="ERROR: Memory ERROR (49 input bytes)";return;}
                        formValues[formIndex]=edit.source();formCaret=edit.caret();formTyping=true;formReplaceInitial=false;
                    }else formInsert(text);
                }break;
            case GRID:{
                var edit=PhysicalFieldFraction.catalog(model,grid.editing()?grid.text(grid.row(),grid.column()):"",grid.draftCaret(),text);
                if(edit!=null)grid.setDraft(edit.source(),edit.caret());else grid.insert(text);
                break;
            }
            case DIST_LIST:{
                var edit=PhysicalFieldFraction.catalog(model,distribution.typing()?distribution.inputAt(distribution.row()):"",distribution.caret(),text);
                if(edit!=null)distribution.replaceDraft(edit.source(),edit.caret());else distribution.insert(text);
                break;
            }
            case TABLE:if(physicalTable()&&numberTable.col()==0){
                var edit=PhysicalFieldFraction.catalog(model,tableTyping&&!replaceTableDraft?tableEditing:"",tableTyping&&!replaceTableDraft?tableCaret:0,text);
                if(edit!=null){tableEditing=edit.source();tableCaret=edit.caret();tableTyping=true;replaceTableDraft=false;}else insertTableDraft(text);
                }break;
            case SHEET:if(cw()&&mode.equals("Spreadsheet")){
                var edit=PhysicalFieldFraction.catalog(model,"",0,text);
                if(edit!=null){editSheetCell(edit.source());formCaret=edit.caret();}else editSheetCell(text);
                }break;
            case VECTOR_HINT:clearRegisterExpression();registerCatalogInsert(text);break;
            case EXPRESSION:if(isBaseN())baseInsert(text);else if(physicalRegisterMode())registerCatalogInsert(text);else expr+=text;break;
            default:notice="CATALOG token cannot be inserted into this screen";break;
        }
    }
    boolean jumpEditor(boolean end){
        if(!cw()||model.enhanced()||!registerError.isEmpty())return false;
        switch(stage){
            case FORM:
                if(formIndex<formValues.length&&(formTyping||inlineSheet()||formTitle.startsWith("Define "))){
                    formTyping=true;formReplaceInitial=false;formCaret=end?formValues[formIndex].length():0;return true;}
                break;
            case GRID:
                if(grid!=null&&grid.editing()){String draft=grid.text(grid.row(),grid.column());grid.setDraft(draft,end?draft.length():0);return true;}break;
            case TABLE:
                if(tableTyping){replaceTableDraft=false;tableCaret=end?tableEditing.length():0;return true;}break;
            case DIST_LIST:
                if(distribution!=null&&distribution.typing()){String draft=distribution.inputAt(distribution.row());distribution.replaceDraft(draft,end?draft.length():0);return true;}break;
            case EXPRESSION:
                if(isBaseN()&&!physicalBase.showingResult()){physicalBase.jump(end);return true;}
                if(physicalRegisterMode()&&!expr.isBlank()&&!registerAnswer){registerCaret=end?expr.length():0;return true;}break;
            default:break;
        }
        return false;
    }
    void press(String key){
        if(!registerError.isEmpty()){
            if(cw()){
                if(java.util.Set.of("BACK","AC","OK","EXE","LEFT").contains(key)){registerError="";notice="";}
            }else if(java.util.Set.of("BACK","AC","LEFT","RIGHT").contains(key)){
                registerError="";notice="";
                if("AC".equals(key))clearRegisterExpression();
            }
            return;
        }
        notice="";
        try{act(key);}catch(RuntimeException problem){
            // Physical structured calculation failures take the original
            // LCD error dialog, retaining the exact editor/draft and cursor.
            String message=String.valueOf(problem.getMessage());
            if(stage==Stage.FORM&&isTable()&&message.contains("Too many TABLE rows")){
                enterFormError(cw()?"Range ERROR":"Insufficient MEM Error");
            }else if(!model.enhanced()&&(isTable()||mode.equals("Spreadsheet"))){
                String label=MathIOErrorMap.classify(problem,cw(),mode);
                if(mode.equals("Spreadsheet")&&(message.contains("Cell must be A1 to E45")||message.contains("End cell precedes start")||message.contains("Enter A1:B3")))label="Range ERROR";
                enterFormError(label);
            }else if(!model.enhanced()&&mode.equals("Math Box")&&stage==Stage.FORM&&formTitle.equals("MATH BOX • Attempts")){
                enterFormError(message.contains("Whole number")||message.contains("Attempts")?"Range ERROR":MathIOErrorMap.classify(problem,true,mode));
            }else if(stage==Stage.FORM&&(mode.equals("Matrix")||mode.equals("MATRIX")||
                    mode.equals("Vector")||mode.equals("VECTOR")||(!model.enhanced()&&mode.equals("Distribution")))){
                enterFormError(MathIOErrorMap.classify(problem,cw(),mode));
            }else notice="ERROR: "+message;
        }
    }
    private void enterFormError(String label){formErrorReturnStage=stage;formError=label;stage=Stage.FORM_ERROR;}
    private void dismissFormError(){stage=formErrorReturnStage;formErrorReturnStage=Stage.FORM;formError="";}
    private void act(String key){
        // Direct menu selection is an automated/UI-tap action, not a physical
        // numeric shortcut. Production CW digit keys are intentionally ignored.
        if("TOOLS".equals(key)&&cw()&&stage==Stage.MENU&&menu!=null&&
                (menu.title.equals("POLYNOMIAL")||(menu.title.equals("EQUATION")&&menu.selected==1))){
            menu("Complex Roots",i->{
                complexRoots=i==0;
                if(!menuParents.isEmpty())menu=menuParents.pop();
            },"On","Off");
            menu.selected=complexRoots?0:1;
            return;
        }
        if(key.startsWith("MENU_PICK:")&&stage==Stage.MENU&&menu!=null){
            int selected=Integer.parseInt(key.substring("MENU_PICK:".length()));
            if(selected>=0&&selected<menu.entries.length){menu.selected=selected;menu.action.accept(selected);}
            return;
        }
        // Android GridSession supports direct cell taps; selection commits the
        // current draft before moving to the target coefficient.
        if(key.startsWith("GRID_PICK:")&&stage==Stage.MATRIX_RESULT){
            String[] indexes=key.substring("GRID_PICK:".length()).split(":");
            if(indexes.length==2)matrixLcd.select(Integer.parseInt(indexes[0]),Integer.parseInt(indexes[1]));
            return;
        }
        if(key.startsWith("GRID_PICK:")&&stage==Stage.GRID){
            String[] indexes=key.substring("GRID_PICK:".length()).split(":");
            if(indexes.length==2){commitNumericCoefficient();grid.select(Integer.parseInt(indexes[0]),Integer.parseInt(indexes[1]));}
            return;
        }
        if("SHEET_GRAB".equals(key)&&stage==Stage.FORM&&mode.equals("Spreadsheet")){
            grabRow=sheetRow;grabCol=sheetCol;stage=Stage.SHEET_GRAB;return;
        }
        if("BACK".equals(key)){back();return;}
        if(!cw()&&physicalRegisterMode()&&model.shift()&&((mode.equals("MATRIX")&&key.equals("4"))||
                (mode.equals("VECTOR")&&key.equals("5")))){
            model.press("SHIFT");
            Stage prior=stage;
            if(prior==Stage.GRID&&gridSaveOnBack)saveRegisterCell();
            registerMenuHome=prior;menuParents.clear();menu=null;
            esRegisterCommands(mode.equals("MATRIX"));return;
        }
        if("ON".equals(key)){
            // Original CW guide: ON clears all Spreadsheet input.
            if(!model.enhanced()&&mode.equals("Spreadsheet")){
                sheet.clear();sheetRow=sheetCol=sheetRowOffset=sheetColOffset=0;
                sheetPasteFrom="";sheetPasteCut=false;menuParents.clear();menu=null;catalogReturnStage=null;
                stage=Stage.SHEET;return;
            }
            // Android ON closes a grid without committing its unsubmitted draft.
            if(stage==Stage.GRID)stage=Stage.MENU;
            else if(stage==Stage.EXPRESSION&&isBaseN())expressionKey(key);
            return;
        }
        switch(stage){
            case MATRIX_RESULT:matrixLcdKey(key);return;
            case MENU:menuKey(key);return;
            case FORM:formKey(key);return;
            case FORM_ERROR:
                if("AC".equals(key)||"ON".equals(key)||"LEFT".equals(key)||"RIGHT".equals(key)||selectKey(key)){
                    dismissFormError();
                }return;
            case GRID:gridKey(key);return;
            case TABLE:tableKey(key);return;
            case SHEET:sheetKey(key);return;
            case SHEET_PICK:sheetPickerKey(key);return;
            case SHEET_GRAB:sheetGrabKey(key);return;
            case DIST_LIST:distributionKey(key);return;
            case MATHBOX_TABLE:
                if("VARIABLE".equals(key)&&mathBoxTable.view!=MathBoxTable.View.LIST&&
                        mathBoxTable.heading(mathBoxTable.column()).equals("Rel Fr"))
                    structuredVariables(()->model.enhanced()?Complex.real(val(mathBoxTable.value(mathBoxTable.row(),mathBoxTable.column()))):mathBoxTable.relativeValue(mathBoxTable.row()));
                else if(arrows(key))mathBoxTable.move(key);
                return;
            case RESULT:resultKey(key);return;
            case VECTOR_HINT:
                if(physicalRegisterMode()&&cw()&&"TOOLS".equals(key)){
                    registerMenuHome=Stage.VECTOR_HINT;
                    if(mode.equals("Matrix"))matrixRegisters();else vectorRegisters();
                    return;
                }
                if(cw()&&!model.enhanced()&&"CATALOG".equals(key)){stage=Stage.EXPRESSION;cwRegisterCatalog(mode.equals("Matrix"));return;}
                if(cw()&&!model.enhanced()&&!Arrays.asList("TOOLS","VARIABLE","EXE","OK").contains(key)){stage=Stage.EXPRESSION;expressionKey(key);return;}
                if(mode.equals("Matrix")){
                    if("TOOLS".equals(key)&&cw()){
                        menu("MATRIX • TOOLS",i->{if(i==0)matrixRegisters();else matrixOperations();},
                            "Define Matrix","Matrix Calc");
                    }else if("VARIABLE".equals(key)||selectKey(key))matrixRegisters();
                }else if("TOOLS".equals(key)&&cw()){
                    // Actual Android CW VECTOR TOOLS: unlike VARIABLE, TOOLS has
                    // a three-choice launcher and must not directly list VctA–D.
                    menu("VECTOR • TOOLS",i->{
                        if(i==0)vectorRegisters();
                        else if(i==1)vectorOperations();
                        else showVectorRegisterValues();
                    },"Define Vector","Vector Calc","View registers");
                }else if("VARIABLE".equals(key)||selectKey(key))vectorRegisters();
                return;
            case EXPRESSION:expressionKey(key);return;
        }
    }
    void back(){
        notice="";
        if(!registerError.isEmpty()){registerError="";return;}
        if(isBaseN()&&baseError&&model.profile()==DesktopModel.Profile.CW){baseError=false;return;}
        switch(stage){
            case MENU:
                if(!model.enhanced()&&mode.equals("Math Box")&&menu!=null){
                    if(menu.title.equals("CW • RESULT TYPE")){simulation=null;mathBoxTable=null;mathBoxSettings();break;}
                    if(menu.title.equals("CW • RELATIVE FREQ")&&mathBoxResultTypes!=null){menu=mathBoxResultTypes;break;}
                    if(menu.title.equals("Dice Roll")||menu.title.equals("Coin Toss")){mathBox();break;}
                    if(menu.title.equals("Attempts")){mathBoxAttempts(attemptDraft);break;}
                    if(java.util.Set.of("Dice","Coins","Same Result").contains(menu.title)){mathBoxSettings();break;}
                }
                if(mode.equals("Equation")&&menu!=null&&menu.title.equals("Solve Target")){
                    solverEquationEntry();break;
                }
                if(!menuParents.isEmpty())menu=menuParents.pop();
                else if(catalogReturnStage!=null){stage=catalogReturnStage;catalogReturnStage=null;menu=null;}
                else if(returnVariableMenu!=null)closeContextMenu();
                else if(registerMenuHome!=null){stage=registerMenuHome;registerMenuHome=null;menu=null;}
                else if(isTable()&&numberTable!=null)stage=Stage.TABLE;
                else if(mode.equals("Spreadsheet"))stage=Stage.SHEET;
                else if(distribution!=null)stage=Stage.DIST_LIST;
                else stage=Stage.EXPRESSION;
                break;
            case FORM:if(formBack!=null)formBack.run();break;
            case FORM_ERROR:dismissFormError();break;
            case GRID:
                if(gridSaveOnBack){if(physicalRegisterMode())grid.discardDraft();finishGrid();break;}
                if(cw()&&gridTitle.startsWith("RATIO")){ratio();break;}
                if(cw()&&gridTitle.startsWith("INEQUALITY")){
                    // Android returns to the sign choice, with the prior sign
                    // highlighted. It does not jump back to Degree.
                    menuParents.clear();inequality();
                    menu.selected=inequalityDegree-2;
                    menu.action.accept(inequalityDegree-2);
                    menu.selected=inequalitySignIndex;break;
                }
                if(cw()&&(gridTitle.startsWith("POLYNOMIAL")||gridTitle.contains("UNKNOWNS"))){
                    // CW digit keys are not menu shortcuts. Re-enter the actual
                    // child menu instead of sending an ignored numeric key.
                    boolean simul=gridTitle.contains("UNKNOWNS");
                    menuParents.clear();equations();menu.action.accept(simul?0:1);
                    menu.selected=equationSubIndex;break;
                }
                stage=Stage.MENU;break;
            case TABLE:cancelTableDraft();break;
            case SHEET:break;
            case SHEET_PICK:sheetPasteFrom="";sheetPasteCut=false;stage=Stage.SHEET;break;
            case SHEET_GRAB:sheetRow=grabRow;sheetCol=grabCol;stage=Stage.FORM;break;
            case DIST_LIST:distributionEntry();break;
            case MATHBOX_TABLE:
                if(mathBoxResultTypes!=null){while(!menuParents.isEmpty()&&menuParents.peek()!=mathBoxResultTypes)menuParents.pop();
                    if(!menuParents.isEmpty())menuParents.pop();menu=mathBoxResultTypes;}
                stage=Stage.MENU;break;
            case MATRIX_RESULT:if(physicalRegisterMode()){stage=Stage.EXPRESSION;registerAnswer=false;}else stage=Stage.MENU;break;
            case RESULT:
                if(cw()&&physicalRegisterMode()&&registerAnswer){stage=Stage.EXPRESSION;registerAnswer=false;break;}
                if(matrixLcd!=null&&"MatAns • CELL".equals(previousTitle)){stage=Stage.MATRIX_RESULT;break;}
                if(solverResult&&mode.equals("Equation")){
                    solverResult=false;if(model.enhanced())solverInitialValue();else solverTargetMenu();break;
                }
                if(isTable()&&numberTable!=null)stage=Stage.TABLE;
                else if(mode.equals("Spreadsheet"))stage=Stage.SHEET;
                else if(distribution!=null)stage=Stage.DIST_LIST;
                else if(grid!=null)stage=Stage.GRID;
                else if(formNames.length>0)stage=Stage.FORM;
                else if(menu!=null)stage=Stage.MENU;
                break;
            case EXPRESSION:break;
            case VECTOR_HINT:break;
        }
    }
    private boolean canOpenWithRight(String title,int index){
        if(menu!=null&&menu.title.equals(title)&&menu.children!=null)
            return index>=0&&index<menu.children.length&&menu.children[index];
        if(model.profile()==DesktopModel.Profile.CW){
            if(title.contains("MATRIX SIZE?"))return index==0||index==1;
            if(title.contains("Dimension?"))return index==0;
            if(title.equals("Register Tools"))return true;
        }
        if(cw()&&title.equals("VARIABLE")&&isTable())return index>=0&&index<9;
        if(physicalRegisterMode()&&cw()){
            if(title.equals("CATALOG"))return index>=0&&index<2;
            if(title.equals("Matrix")||title.equals("Vector"))return index==5;
        }
        return PhysicalMenus.cwCanOpenWithRight(title,index);
    }
    private void menuKey(String key){
        if(!model.enhanced()&&cw()&&CwLcdPolicy.variableGrid(menu.title,menu.entries.length)){
            if(arrows(key)){menu.selected=CwLcdPolicy.variableMove(menu.selected,key,menu.entries.length);return;}
            if(variableEditOpener!=null&&key.matches("[0-9.]")){
                variableEditOpener.accept(new String[]{"A","B","C","D","E","F","x","y","z"}[menu.selected],key);return;
            }
        }
        // Android's physical CW uses cursor + EXE, NEVER numbered menu keys.
        // LEFT returns to the parent; RIGHT opens only items marked as children.
        // Statistics menus clamp their cursor; other device menus wrap.
        if("AC".equals(key)||"HOME".equals(key)){
            menuParents.clear();menu=null;
            if(catalogReturnStage!=null){stage=catalogReturnStage;catalogReturnStage=null;return;}
            if(registerMenuHome!=null){stage=registerMenuHome;registerMenuHome=null;return;}
            if(isTable()&&numberTable!=null)stage=Stage.TABLE;
            else if(mode.equals("Spreadsheet"))stage=Stage.SHEET;
            else if(distribution!=null)stage=Stage.DIST_LIST;
            else stage=Stage.EXPRESSION;
            return;
        }
        if(!cw()&&menu.title.equals("ES • BASE")&&"DOWN".equals(key)){esBaseMenu(true);return;}
        if(!cw()&&menu.title.equals("ES • BASE PREFIX")&&"UP".equals(key)){esBaseMenu(false);return;}
        if("LEFT".equals(key)&&cw()){back();return;}
        if(!cw()&&!model.enhanced()&&!key.matches("[1-9]"))return;
        if("UP".equals(key)||"DOWN".equals(key)||(!cw()&&(key.equals("LEFT")||key.equals("RIGHT")))){
            int delta=key.equals("UP")||key.equals("LEFT")?-1:1;
            boolean wrap=!menu.title.toUpperCase(Locale.ROOT).contains("STAT");
            menu.selected=wrap?Math.floorMod(menu.selected+delta,menu.entries.length):
                Math.max(0,Math.min(menu.entries.length-1,menu.selected+delta));
            return;
        }
        if("RIGHT".equals(key)&&cw()){
            if(!canOpenWithRight(menu.title,menu.selected))return;
        }else if(!selectKey(key)&&(!(!cw()&&key.matches("[1-9]"))||cw()))return;
        int index=selectKey(key)||"RIGHT".equals(key)?menu.selected:Integer.parseInt(key)-1;
        if(index<0||index>=menu.entries.length)return;
        Menu active=menu;
        // Android menu selection saves the parent screen only for nested menus.
        stage=Stage.MENU;active.action.accept(index);
    }
    private void formInsert(String text){
        if(formIndex>=formValues.length||text==null||text.isEmpty())return;
        String before=formValues[formIndex];
        if(!formTyping){
            if(formReplaceInitial){before="";formCaret=0;}
            formTyping=true;formReplaceInitial=false;
        }
        int caret=Math.max(0,Math.min(before.length(),formCaret));
        // A physical E letter after a numeric coefficient is a cell/variable
        // multiplication, not the separate scientific exponent key.
        if(!model.enhanced()&&mode.equals("Spreadsheet")&&text.matches("E(?:[1-9]|[1-3][0-9]|4[0-5])?")&&caret>0&&Character.isDigit(before.charAt(caret-1)))
            text=SheetMath.IMPLICIT_E+text.substring(1);
        String next=before.substring(0,caret)+text+before.substring(caret);
        if(physicalSheetEntryLimit()&&SheetMath.inputBytes(next)>49){notice="ERROR: Memory ERROR (49 input bytes)";return;}
        formValues[formIndex]=next;
        formCaret=caret+text.length();
    }
    private boolean physicalSheetEntryLimit(){
        return !model.enhanced()&&mode.equals("Spreadsheet")&&formIndex==0;
    }
    private boolean physicalSheetFillForm(){
        return !model.enhanced()&&mode.equals("Spreadsheet")&&(formTitle.equals("Fill Formula")||formTitle.equals("Fill Value"));
    }
    private boolean physicalDistributionForm(){return !model.enhanced()&&mode.equals("Distribution")&&formRequiresExecuteRow;}
    private void commitDistributionField(){
        if(!physicalDistributionForm()||formIndex>=formValues.length||!formTyping)return;
        Complex value=numericValue(formValues[formIndex]);
        formValues[formIndex]=model.enhanced()?editableNumber(value.re):PhysicalDistributionMath.editable(value);
        distributionParametersMemory.put(formNames[formIndex],formValues[formIndex]);
        formCaret=formValues[formIndex].length();formTyping=false;
    }
    boolean touchSolverInitial(int index){
        if(stage!=Stage.FORM||model.enhanced()||!formTitle.equals("SOLVER • Initial Value")||index<0||index>1)return false;
        if(index==1&&formIndex==1){press("EXE");return true;}
        if(index!=formIndex){formIndex=index;if(index==0){formCaret=formValues[0].length();formTyping=false;formReplaceInitial=true;}}
        return true;
    }
    boolean touchDistributionParameter(int index){
        if(stage!=Stage.FORM||!physicalDistributionForm()||index<0||index>formValues.length)return false;
        notice="";
        try{
            commitDistributionField();
            if(index==formIndex&&index==formValues.length){press("EXE");return true;}
            formIndex=index;
            if(index<formValues.length){formCaret=formValues[index].length();formTyping=false;formReplaceInitial=true;}
            return true;
        }catch(RuntimeException ex){enterFormError(MathIOErrorMap.classify(ex,true,mode));return true;}
    }
    private void formKey(String key){
        if(cw()&&!model.enhanced()&&"VARIABLE".equals(key)&&formIndex<formValues.length){
            if("SOLVER • Equation".equals(formTitle)&&!formTyping){structuredVariables(null);return;}
            recallEditorVariable();return;
        }
        if("CATALOG".equals(key)&&mode.equals("Spreadsheet")){openSheetFormCatalog();return;}
        if(cw()&&"CATALOG".equals(key)&&"SOLVER • Equation".equals(formTitle)){
            menuParents.clear();menu=null;catalogReturnStage=Stage.FORM;catalogNode(physicalCatalog(CatalogModel.solver(),false));return;
        }
        if(cw()&&!model.enhanced()&&"CATALOG".equals(key)&&formIndex<formValues.length&&!mode.equals("Math Box")){
            openScalarEditorCatalog(Stage.FORM);return;
        }
        if(formIndex<formValues.length){
            String before=formReplaceInitial&&!formTyping?"":formValues[formIndex];
            int at=formReplaceInitial&&!formTyping?0:formCaret;
            var edit=PhysicalFieldFraction.edit(model,before,at,key);
            if(edit!=null){
                if(physicalSheetEntryLimit()&&SheetMath.inputBytes(edit.source())>49){notice="ERROR: Memory ERROR (49 input bytes)";return;}
                formValues[formIndex]=edit.source();formCaret=edit.caret();formTyping=true;formReplaceInitial=false;return;
            }
        }
        if("UP".equals(key)||"DOWN".equals(key)){
            commitDistributionField();
            int delta="UP".equals(key)?-1:1;
            if(formRequiresExecuteRow){
                // Android's parameter-sheet editor navigates cyclically across
                // all fields and the final Execute row. Ordinary forms have no
                // Execute row and must never select a non-existent field.
                formIndex=Math.floorMod(formIndex+delta,formValues.length+1);
            }else formIndex=Math.max(0,Math.min(formValues.length-1,formIndex+delta));
            if(formIndex<formValues.length){
                formCaret=formValues[formIndex].length();formTyping=false;
                formReplaceInitial=formRequiresExecuteRow;
            }
            return;
        }
        if(selectKey(key)){
            commitDistributionField();
            if(physicalSheetFillForm()&&"OK".equals(key)&&formIndex==1&&!formTyping){
                // The physical Range line uses OK to edit its existing
                // default range; EXE finishes editing and highlights Confirm.
                formTyping=true;formReplaceInitial=false;formCaret=formValues[formIndex].length();return;
            }
            if(mode.equals("Equation")&&formTitle.equals("SOLVER • Equation")){
                for(int i=0;i<formValues.length;i++)savedParameters.put(formNames[i],formValues[i]);
                formFinish.finish(formValues.clone());return;
            }
            if(formIndex<formValues.length-1){
                formIndex++;formTyping=false;formCaret=formValues[formIndex].length();
                formReplaceInitial=formRequiresExecuteRow;
                return;
            }
            if(formIndex==formValues.length-1&&formRequiresExecuteRow){formIndex=formValues.length;return;}
            for(int i=0;i<formValues.length;i++)savedParameters.put(formNames[i],formValues[i]);
            nextFormScalar=null;
            String[] r=formFinish.finish(formValues.clone());
            if(r!=null&&r.length>0){resultScalars.clear();if(nextFormScalar!=null)resultScalars.put(0,nextFormScalar);
                originalResultFormat.clear();result(formTitle,r);}
            return;
        }
        if(formIndex>=formValues.length){
            // Android AC from a parameter sheet's Execute row returns to
            // the first editable input without clearing the stored values.
            if("AC".equals(key)){formIndex=0;formCaret=formValues[0].length();formTyping=false;formReplaceInitial=true;}
            return;
        }
        if("LEFT".equals(key)||"RIGHT".equals(key)){
            formTyping=true;
            int at=Math.max(0,Math.min(formValues[formIndex].length(),formCaret));
            formCaret=key.equals("LEFT")?Math.max(0,at-1):Math.min(formValues[formIndex].length(),at+1);
            return;
        }
        if(key.equals("AC")){formValues[formIndex]="";formCaret=0;formTyping=true;return;}
        if(key.equals("DEL")){
            formTyping=true;
            String before=formValues[formIndex];
            int at=Math.max(0,Math.min(before.length(),formCaret));
            if(at>0){
                formValues[formIndex]=before.substring(0,at-1)+before.substring(at);
                formCaret=at-1;
            }
            return;
        }
        String t=editorToken(key);if(t!=null)formInsert(t);
    }
    /** Android finishGrid saves Matrix and Vector registers without opening a
     * result page. Coefficient grids instead show their calculated result. */
    private void finishGrid(){
        commitNumericCoefficient();
        try{
            if(physicalRegisterMode()&&gridSaveOnBack)saveRegisterCell();
            resultScalars.clear();originalResultFormat.clear();
            String[] calculated=gridFinish.finish(grid.values(this::val));
            if(gridSaveOnBack){
                if(!model.enhanced()){stage=Stage.EXPRESSION;menuParents.clear();menu=null;}
                else stage=Stage.MENU;
                return;
            }
            if(calculated==null||calculated.length==0)throw new IllegalArgumentException("No result");
            result(gridTitle+" • RESULTS",calculated);
        }catch(RuntimeException error){
            // CW Android MainActivity.finishGrid() shows the classified error
            // as a full LCD result page for coefficient grids. Keep the grid
            // intact so BACK/AC returns to the original editable values.
            if(cw()&&!gridSaveOnBack&&
                (CwCoefficientScreen.ratio(gridTitle)||CwCoefficientScreen.expressionGrid(gridTitle))){
                result(gridTitle+" • ERROR",MathIOErrorMap.classify(error,true,mode));
            }else throw error;
        }
    }
    private void gridKey(String key){
        if(cw()&&!model.enhanced()&&"CATALOG".equals(key)){openScalarEditorCatalog(Stage.GRID);return;}
        if(cw()&&"VARIABLE".equals(key)){
            if(grid.editing())recallEditorVariable();
            else structuredVariables(()->numericValue(grid.text(grid.row(),grid.column())));return;
        }
        var fractionEdit=PhysicalFieldFraction.edit(model,grid.editing()?grid.text(grid.row(),grid.column()):"",grid.draftCaret(),key);
        if(fractionEdit!=null){grid.setDraft(fractionEdit.source(),fractionEdit.caret());return;}
        if(physicalRegisterMode()&&gridSaveOnBack){
            if("AC".equals(key)){grid.discardDraft();finishGrid();return;}
            if("TOOLS".equals(key)&&cw()){
                saveRegisterCell();openRegisterTools(mode.equals("Matrix"),false);return;
            }
            if("OK".equals(key)&&cw()&&!grid.editing()){finishGrid();return;}
            if("EXE".equals(key)||(!cw()&&"=".equals(key))||("OK".equals(key)&&grid.editing())){
                saveRegisterCell();grid.advance();return;
            }
            if(arrows(key)){saveRegisterCell();grid.move(key);return;}
        }
        if(arrows(key)){commitNumericCoefficient();grid.move(key);return;}
        if("TOOLS".equals(key)){
            menu("EDITOR • TOOLS",choice->{
                switch(choice){
                    case 0:finishGrid();break;
                    case 1:grid.clearCell();stage=Stage.GRID;break;
                    case 2:grid.clearAll();coefficientSources.clear();stage=Stage.GRID;break;
                    default:stage=Stage.GRID;
                }
            },"Calculate / store","Clear selected cell","Clear all cells","Return to editor");
            return;
        }
        if(selectKey(key)){
            boolean cwCoefficients=(equationCoefficients()||(cw()&&(gridTitle.startsWith("INEQUALITY")||(!model.enhanced()&&gridTitle.startsWith("RATIO")))));
            // Android's CW coefficient editor stores the last draft first.
            if(cwCoefficients&&grid.editing()&&grid.row()==grid.rows-1&&grid.column()==grid.columns-1){
                commitNumericCoefficient();grid.commit();return;
            }
            commitNumericCoefficient();
            if(grid.advance())finishGrid();
            return;
        }
        if(key.equals("DEL")){grid.delete();return;}
        if(key.equals("AC")){
            if(cw()&&gridTitle.startsWith("RATIO")){grid.fillAll("1");coefficientSources.clear();return;}
            if(gridTitle.contains("UNKNOWNS")||gridTitle.startsWith("POLYNOMIAL")||(cw()&&gridTitle.startsWith("INEQUALITY"))){
                grid.clearAll();coefficientSources.clear();return;
            }
            if(gridSaveOnBack)finishGrid();
            else stage=Stage.MENU;
            return;
        }
        String t=editorToken(key);if(t!=null&&!t.equals("Pol(")&&!t.equals("Rec("))grid.insert(t);
    }
    /** Physical coefficient entries are numeric values, not formulas
     * that recalculate if a stored variable changes after EXE. Validate
     * before leaving the cell, retaining the editable draft on errors. */
    private void commitNumericCoefficient(){
        if(model.enhanced()||grid==null||!grid.editing()||gridSaveOnBack)return;
        if(!(equationCoefficients()||gridTitle.startsWith("INEQUALITY")||gridTitle.startsWith("RATIO")))return;
        int r=grid.row(),c=grid.column();
        String draft=grid.text(r,c);
        java.math.BigDecimal numeric=draft.isBlank()?java.math.BigDecimal.ZERO:exactDecimal(draft);
        String committed=numeric.stripTrailingZeros().toString();
        int cell=r*grid.columns+c;
        coefficientSources.remove(cell);
        // Retain only self-contained exact rational/surd expressions. Stored
        // variables and angle-dependent functions must never be re-evaluated.
        String allowed=draft.toLowerCase(java.util.Locale.ROOT).replace("sqrt","").replace("cbrt","").replace("abs","").replace("pi","").replace("π","").replace("e","");
        if(!draft.isBlank()&&allowed.matches("[0-9+*/^().− -]+")&&
                SymbolicMath.format(draft,model.angle(),numeric.doubleValue(),false)!=null)
            coefficientSources.put(cell,new ExactCoefficient(committed,draft));
        grid.set(r,c,committed);
    }
    private String coefficientSource(int r,int c){
        String committed=grid.text(r,c);
        ExactCoefficient exact=coefficientSources.get(r*grid.columns+c);
        return exact!=null&&exact.committed().equals(committed)?exact.source():committed;
    }
    private boolean provenRepeatedQuadratic(){
        String a=coefficientSource(0,0),b=coefficientSource(0,1),c=coefficientSource(0,2);
        // Exact AST algebra, never a heuristic near-zero test.
        String discriminant="("+b+")^2-4*("+a+")*("+c+")";
        return "0".equals(SymbolicMath.format(discriminant,model.angle(),0,false));
    }
    private void saveRegisterCell(){
        if(grid.editing()){
            int r=grid.row(),c=grid.column();
            String draft=grid.text(r,c);
            BigDecimal numeric=draft.isBlank()?BigDecimal.ZERO:exactDecimal(draft);
            grid.set(r,c,numeric.stripTrailingZeros().toString());
        }
        gridFinish.finish(grid.values(this::val));
    }
    private BigDecimal[][] registerGridDecimals(CalculatorGrid g){
        BigDecimal[][] data=new BigDecimal[g.rows][g.columns];
        for(int r=0;r<g.rows;r++)for(int c=0;c<g.columns;c++){
            String value=g.text(r,c);data[r][c]=value.isBlank()?BigDecimal.ZERO:exactDecimal(value);
        }
        return data;
    }
    private BigDecimal[] registerVectorDecimals(CalculatorGrid g){
        BigDecimal[][] data=registerGridDecimals(g);
        int n=cw()?data.length:data[0].length;BigDecimal[] values=new BigDecimal[n];
        for(int i=0;i<n;i++)values[i]=data[cw()?i:0][cw()?0:i];return values;
    }
    private void openContextMenu(String title,IntConsumer action,String... entries){
        variableEditOpener=null;
        Stage oldStage=stage;Menu oldMenu=menu;Deque<Menu> oldParents=new ArrayDeque<>(menuParents);
        returnVariableMenu=()->{stage=oldStage;menu=oldMenu;menuParents.clear();menuParents.addAll(oldParents);};
        menuParents.clear();menu=null;menu(title,action,entries);
    }
    private void closeContextMenu(){
        variableEditOpener=null;
        if(returnVariableMenu!=null){Runnable old=returnVariableMenu;returnVariableMenu=null;old.run();}
    }
    private void recallEditorVariable(){
        String[] vars={"A","B","C","D","E","F","x","y","z"};
        String[] labels=Arrays.stream(vars).map(v->v+"= "+model.formatStoredVariable(v,new DisplayFormat())).toArray(String[]::new);
        openContextMenu("VARIABLE",i->menu(vars[i]+"=",j->{
            closeContextMenu();insertCatalogText(vars[i].toLowerCase(Locale.ROOT));
        },"Recall"),labels);
        menu.children=new boolean[vars.length];Arrays.fill(menu.children,true);
    }
    private void structuredVariables(Supplier<Complex> selected){
        String[] vars={"A","B","C","D","E","F","x","y","z"};
        String[] labels=Arrays.stream(vars).map(v->v+"= "+model.formatStoredVariable(v,new DisplayFormat())).toArray(String[]::new);
        openContextMenu("VARIABLE",i->{
            String name=vars[i];
            if(selected!=null)menu(name+"=",j->{
                model.storeVariable(name,model.physicalNumericValue(selected.get()));closeContextMenu();
            },"Store");
            else if(stage==Stage.MENU)menu(name+"=",j->editSolverVariable(name,""),"Edit");
        },labels);
        if(selected==null)variableEditOpener=this::editSolverVariable;
    }
    private void editSolverVariable(String name,String initial){
        // Suspend the equation draft and restore its exact caret after editing.
        String[] names=formNames,values=formValues;String title=formTitle;
        int field=formIndex,caret=formCaret;
        boolean typing=formTyping,replace=formReplaceInitial,execute=formRequiresExecuteRow;
        FormFinish finish=formFinish;Runnable back=formBack;
        Runnable restore=()->{formNames=names;formValues=values;formTitle=title;formIndex=field;formCaret=caret;
            formTyping=typing;formReplaceInitial=replace;formRequiresExecuteRow=execute;formFinish=finish;formBack=back;closeContextMenu();};
        form("Edit "+name,new String[]{name+" ="},new String[]{initial},v->{
            Complex value=numericValue(v[0]);model.storeVariableExact(name,value,model.exactVariableResult(v[0],value));restore.run();return null;});
        formTyping=!initial.isEmpty();formCaret=initial.length();formReplaceInitial=false;formBack=restore;
    }
    private void openRegisterTools(boolean matrix,boolean answer){
        registerMenuHome=answer?Stage.MATRIX_RESULT:Stage.GRID;
        menu("Register Tools",choice->{
            if(choice==0){if(matrix)matrixRegisters();else vectorRegisters();return;}
            String name=matrix?"Mat":"Vct";
            menu("Store",at->{
                String destination=name+(char)('A'+at);
                if(matrix){
                    if(physicalRegisterMode()){
                        BigDecimal[][] copied=answer?model.matrixDecimal("MatAns"):registerGridDecimals(grid);
                        model.storeMatrixDecimal(destination,copied);matrixGrid(destination,copied.length,copied[0].length,matrices.get(destination));
                    }else{
                        double[][] copied=MatrixMath.copy(answer?matrices.get("MatAns"):grid.values(this::val));
                        matrices.put(destination,MatrixMath.copy(copied));matrixGrid(destination,copied.length,copied[0].length,copied);
                    }
                }else{
                    if(physicalRegisterMode()){
                        BigDecimal[] copied=answer?model.vectorDecimal("VctAns"):registerVectorDecimals(grid);
                        model.storeVectorDecimal(destination,copied);vectorGrid(destination,copied.length,vectors.get(destination));
                    }else{
                        double[] copied;
                        if(answer)copied=vectors.get("VctAns").clone();
                        else{
                            double[][] data=grid.values(this::val);copied=new double[data.length];
                            for(int i=0;i<data.length;i++)copied[i]=data[i][0];
                        }
                        vectors.put(destination,copied.clone());vectorGrid(destination,copied.length,copied);
                    }
                }
            },name+"A",name+"B",name+"C",name+"D");
        },matrix?"Define Matrix":"Define Vector","Store");
    }
    private void showMatrixAnswer(double[][] answer){
        vectorAnswer=false;
        String[][] cells=new String[answer.length][answer[0].length];
        for(int r=0;r<answer.length;r++)for(int c=0;c<answer[r].length;c++){
            double x=physicalRegisterMode()?model.physicalNumericValue(Complex.real(answer[r][c])).re:answer[r][c];
            String fallback=fmt(x);
            cells[r][c]=cw()&&model.naturalOutput()?FractionMath.format(x,model.mixedFractions(),fallback):fallback;
        }
        matrixLcd=new MatrixLcdResult(cells);
        stage=Stage.MATRIX_RESULT;
    }
    private void showMatrixAnswer(BigDecimal[][] answer){
        vectorAnswer=false;String[][] cells=new String[answer.length][answer[0].length];
        for(int r=0;r<answer.length;r++)for(int c=0;c<answer[r].length;c++){
            Complex value=model.physicalNumericValue(Complex.physicalDecimal(answer[r][c],!cw()));
            String fallback=model.format().format(value);
            cells[r][c]=cw()&&model.naturalOutput()?FractionMath.formatPhysical(value,model.mixedFractions(),fallback):fallback;
        }
        matrixLcd=new MatrixLcdResult(cells);stage=Stage.MATRIX_RESULT;
    }
    private void matrixLcdKey(String key){
        if(!model.enhanced()){
            if("AC".equals(key)){registerMenuHome=null;clearRegisterExpression();return;}
            if("TOOLS".equals(key)&&cw()){openRegisterTools(!vectorAnswer,true);return;}
            if("VARIABLE".equals(key)&&cw()){
                structuredVariables(()->Complex.physicalDecimal(vectorAnswer?model.vectorDecimal("VctAns")[matrixLcd.row()]:
                    model.matrixDecimal("MatAns")[matrixLcd.row()][matrixLcd.column()],!cw()));return;
            }
            if(Arrays.asList("+","-","−","×","÷","x²","x⁻¹").contains(key)||
                    (cw()&&!vectorAnswer&&model.shift()&&"xʸ".equals(key))){
                expr=vectorAnswer?"VctAns":"MatAns";registerCaret=expr.length();registerAnswer=false;stage=Stage.EXPRESSION;
                expressionKey(key);return;
            }
            if(cw()&&"CATALOG".equals(key)){
                registerMenuHome=Stage.MATRIX_RESULT;cwRegisterCatalog(!vectorAnswer);return;
            }
            if(selectKey(key)){if(cw()){stage=Stage.EXPRESSION;registerAnswer=false;}return;}
            if(arrows(key)){matrixLcd.move(key);return;}
            return;
        }
        if(cw()&&!model.enhanced()&&"CATALOG".equals(key)){expr="MatAns";registerCaret=expr.length();registerAnswer=false;stage=Stage.EXPRESSION;cwRegisterCatalog(true);return;}
        if(cw()&&!model.enhanced()&&selectKey(key)&&registerAnswer){stage=Stage.EXPRESSION;registerAnswer=false;return;}
        if(arrows(key)){matrixLcd.move(key);return;}
        if("TOOLS".equals(key)){
            menu("MATANS • TOOLS",i->{
                String target="Mat"+(char)('A'+i);
                double[][] original=matrices.get("MatAns");
                if(original==null)throw new IllegalArgumentException("MatAns is empty");
                matrices.put(target,MatrixMath.copy(original));
                stage=Stage.MATRIX_RESULT;notice=target+" copied from MatAns";
            },"Copy to MatA","Copy to MatB","Copy to MatC","Copy to MatD");
            return;
        }
        if(selectKey(key))result("MatAns • CELL",matrixLcd.selectedValue());
    }
    private void resultKey(String key){
        if(cw()&&"VARIABLE".equals(key)){
            Complex v=resultScalars.get(page);if(v!=null){structuredVariables(()->v);return;}
        }
        if(cw()&&"FORMAT".equals(key)&&mode.equals("Equation")){
            Complex v=resultScalars.get(page);
            if(v!=null&&v.im!=0){
                final int index=page;
                String initial=originalResultFormat.computeIfAbsent(index,k->pages[k]);
                String label=initial.substring(0,initial.indexOf('=')+1);
                openContextMenu("FORMAT",i->{
                    if(i==0)pages[index]=initial;
                    else pages[index]=label+" "+polynomialPolar(v);
                    closeContextMenu();
                },"Rectangular Coord","Polar Coord");
                return;
            }
        }
        if(cw()&&physicalRegisterMode()&&registerAnswer){
            if("AC".equals(key)){clearRegisterExpression();return;}
            if(selectKey(key)){stage=Stage.EXPRESSION;registerAnswer=false;return;}
            if(Arrays.asList("+","-","−","×","÷","x²","x⁻¹").contains(key)){
                boolean matrix=mode.equalsIgnoreCase("Matrix");expr="VctAns".equals(previousTitle)?"VctAns":"ans";
                registerCaret=expr.length();registerAnswer=false;stage=Stage.EXPRESSION;registerExpressionKey(matrix,key);return;
            }
            if("CATALOG".equals(key)){expr="VctAns".equals(previousTitle)?"VctAns":"ans";registerCaret=expr.length();registerAnswer=false;stage=Stage.EXPRESSION;cwRegisterCatalog(mode.equalsIgnoreCase("Matrix"));return;}
        }
        if(!cw()&&(mode.equals("MATRIX")||mode.equals("VECTOR"))){
            if("AC".equals(key)||selectKey(key)){expr="";registerCaret=0;registerAnswer=false;stage=Stage.EXPRESSION;return;}
            if(!"VctAns".equals(previousTitle)&&Arrays.asList("+","-","−","×","÷","x²","x⁻¹").contains(key)){
                expr="ans";registerCaret=expr.length();registerAnswer=false;stage=Stage.EXPRESSION;registerExpressionKey(mode.equals("MATRIX"),key);return;
            }
            if(mode.equals("VECTOR")&&"VctAns".equals(previousTitle)&&Arrays.asList("+","-","−","×","÷").contains(key)){
                expr="VctAns";registerCaret=expr.length();registerAnswer=false;stage=Stage.EXPRESSION;registerExpressionKey(false,key);return;
            }
        }
        if(matrixLcd!=null&&"MatAns • CELL".equals(previousTitle)){
            if(selectKey(key)||"AC".equals(key)){stage=Stage.MATRIX_RESULT;return;}
        }
        if(grid!=null&&!gridSaveOnBack&&
                (equationCoefficients()||CwCoefficientScreen.ratio(gridTitle)||CwCoefficientScreen.expressionGrid(gridTitle))){
            // The paged coefficient answer: arrows navigate result pages;
            // EXE advances, then reopens the same coefficients after the last
            // page. AC and BACK also reopen the preserved editor.
            if("UP".equals(key)||"LEFT".equals(key)){page=Math.max(0,page-1);return;}
            if("DOWN".equals(key)||"RIGHT".equals(key)){
                page=Math.min(pages.length-1,page+1);return;
            }
            if(selectKey(key)){
                if(page==pages.length-1)stage=Stage.GRID;
                else page++;
                return;
            }
            if("AC".equals(key)){stage=Stage.GRID;return;}
        }
        if(solverResult&&mode.equals("Equation")){
            if("BACK".equals(key)||"LEFT".equals(key)){
                solverResult=false;if(model.enhanced())solverInitialValue();else solverTargetMenu();return;
            }
            if(selectKey(key)||"AC".equals(key)){
                solverResult=false;solverEquationEntry();return;
            }
        }
        if("UP".equals(key))page=Math.max(0,page-1);
        else if("DOWN".equals(key))page=Math.min(pages.length-1,page+1);
        else if("LEFT".equals(key))horizontalOffset=Math.max(0,horizontalOffset-10);
        else if("RIGHT".equals(key))horizontalOffset+=10;
        else if(selectKey(key)||key.equals("AC"))back();
    }
    int baseHistoryIndex(){return physicalBase.historyIndex();}
    int baseHistorySize(){return physicalBase.historySize();}
    private boolean isBaseN(){return "BASE-N".equalsIgnoreCase(mode);}
    private void esBaseMenu(boolean prefixes){
        menuParents.clear();stage=Stage.EXPRESSION;
        if(prefixes)menu("ES • BASE PREFIX",i->baseInsert(new String[]{"d:","h:","b:","o:"}[i]),"d","h","b","o");
        else menu("ES • BASE",i->baseInsert(i<4?" "+new String[]{"AND","OR","XOR","XNOR"}[i]+" ":i==4?"Not(":"Neg("),"and","or","xor","xnor","Not","Neg");
    }
    private void baseInsert(String value){stage=Stage.EXPRESSION;menuParents.clear();try{physicalBase.insert(value,model.profile()!=DesktopModel.Profile.CW||baseHasResult);baseError=false;}catch(RuntimeException ex){baseError=true;}}
    private boolean baseMemoryReady(){
        if(!physicalBase.showingResult())baseExecute();
        return baseHasResult&&!baseError;
    }
    private void baseExecute(){
        try{
            if(!physicalBase.showingResult()){
                int n=physicalBase.execute(BaseNPhysical.integer(model.answer()),model.variables());
                if(!physicalBase.expression().isEmpty()){baseHasResult=true;model.acceptModeScalar(n);}
            }
            baseError=false;
        }catch(RuntimeException ex){baseError=true;}
    }
    private void baseVariables(){
        String[] vars={"A","B","C","D","E","F","x","y","z"};
        String[] labels=Arrays.stream(vars).map(v->v+"= "+model.formatStoredVariable(v,new DisplayFormat())).toArray(String[]::new);
        boolean store=baseHasResult&&physicalBase.showingResult()&&!baseError;
        openContextMenu("VARIABLE",i->{
            String name=vars[i];String[] options=store?new String[]{"Store","Recall","Edit"}:new String[]{"Recall","Edit"};
            menu(name+"=",j->{
                switch(options[j]){
                    case "Store":model.storeVariable(name,Complex.real(physicalBase.value()));closeContextMenu();break;
                    case "Recall":closeContextMenu();baseInsert("@"+name);break;
                    default:editBaseVariable(name,"");
                }
            },options);
        },labels);
        menu.children=new boolean[vars.length];Arrays.fill(menu.children,true);
        variableEditOpener=this::editBaseVariable;
    }
    private void editBaseVariable(String name,String initial){
        form("Edit "+name,new String[]{name+" ="},new String[]{initial},v->{Complex value=numericValue(v[0]);model.storeVariableExact(name,value,model.exactVariableResult(v[0],value));closeContextMenu();return null;});
        formTyping=!initial.isEmpty();formCaret=initial.length();formReplaceInitial=false;formBack=this::closeContextMenu;
    }
    private void baseChoose(BaseNMath.Base base){try{physicalBase.choose(base);baseError=false;}catch(RuntimeException ex){baseError=true;}}
    private void expressionKey(String key){
        if(!isBaseN()){
            boolean matrix=mode.equalsIgnoreCase("Matrix"),vector=mode.equalsIgnoreCase("Vector");
            if(matrix||vector){
                if(cw()&&"VARIABLE".equals(key)){if(matrix)matrixRegisters();else vectorRegisters();}
                else if(cw()&&!model.enhanced()&&"CATALOG".equals(key)){cwRegisterCatalog(matrix);}
                else if(physicalRegisterMode()&&cw()&&"TOOLS".equals(key)){
                    registerMenuHome=Stage.EXPRESSION;
                    if(matrix)matrixRegisters();else vectorRegisters();
                }
                else if("TOOLS".equals(key)||"CATALOG".equals(key)){if(matrix)matrixOperations();else vectorOperations();}
                else if(!cw()&&model.shift()){
                    model.press("SHIFT");
                    if((matrix&&"4".equals(key))||(vector&&"5".equals(key))){esRegisterCommands(matrix);return;}
                    if("x²".equals(key)){registerInsert(!model.enhanced()?PhysicalPowerToken.token(3):"^3");return;}
                    if("hyp".equals(key)){registerInsert("Abs(");return;}
                    String shifted=PhysicalKeyMap.shiftToken(false,key);
                    if(shifted!=null)registerInsert(shifted);
                }else if(cw()&&!model.enhanced()&&model.shift()){
                    var edit=PhysicalFieldFraction.edit(model,expr,registerCaret,key);
                    if(edit!=null){expr=edit.source();registerCaret=edit.caret();return;}
                    String fixed=PhysicalFieldFraction.fixedKey(model,key,true);
                    model.press("SHIFT");
                    if(fixed!=null){registerInsert(fixed);return;}
                    if(")".equals(key)){registerInsert(",");return;}
                    String shifted=PhysicalKeyMap.shiftToken(true,key);
                    if(shifted!=null)registerInsert(shifted.equals("^(-1)")?"^-1":shifted.equals("abs(")?"Abs(":shifted);
                }else if(!model.enhanced()){registerExpressionKey(matrix,key);}
            }
            return;
        }
        if(cw()){
            if("FORMAT".equals(key)){
                try{physicalBase.cycle();baseError=false;}catch(RuntimeException ex){baseError=true;}
                if(model.shift())model.press("SHIFT");return;
            }
            if("VARIABLE".equals(key)){baseVariables();return;}
            if("TOOLS".equals(key)||"FUNCTION".equals(key))return;
            if("CATALOG".equals(key)){
                menu("BASE-N • CATALOG",i->{
                    if(i==0)menu("BASE-N • Hex Value",j->baseInsert("ABCDEF".substring(j,j+1)),"A","B","C","D","E","F");
                    else if(i==1)menu("BASE-N • Base Prefix",j->baseInsert(new String[]{"d:","h:","b:","o:"}[j]),"Decimal(d)","Hexadecimal(h)","Binary(b)","Octal(o)");
                    else menu("BASE-N • Logic Operation",j->baseInsert(j==0?"Neg(":j==1?"Not(":" "+new String[]{"and","or","xor","xnor"}[j-2]+" "),"Neg","Not","and","or","xor","xnor");
                },"Hex Value","Base Prefix","Logic Operation");return;
            }
            if(model.shift()){
                model.press("SHIFT");String letter=PhysicalKeyMap.shiftToken(true,key);
                if(letter!=null&&letter.matches("[a-f]"))baseInsert(letter);return;
            }
        }else{
            if(model.shift()){
                model.press("SHIFT");
                if("3".equals(key))esBaseMenu(false);
                return;
            }
            if(model.alpha()){
                model.press("ALPHA");String name=PhysicalKeyMap.alphaToken(key);
                if(name!=null&&name.matches("[abcdefxym]"))baseInsert("@"+name);return;
            }
            switch(key){case "x²":baseChoose(BaseNMath.Base.DEC);return;case "xʸ":baseChoose(BaseNMath.Base.HEX);return;case "log":baseChoose(BaseNMath.Base.BIN);return;case "ln":baseChoose(BaseNMath.Base.OCT);return;}
            if(physicalBase.typingBase()==BaseNMath.Base.HEX){
                String letter=switch(key){case "(-)"->"A";case "°′″"->"B";case "hyp"->"C";case "sin"->"D";case "cos"->"E";case "tan"->"F";default->null;};
                if(letter!=null){baseInsert(letter);return;}
            }
        }
        switch(key){
            case "ON":physicalBase.clearHistory();
            case "AC":physicalBase.clearEntry();baseError=false;baseHasResult=false;return;
            case "DEL":physicalBase.backspace();baseError=false;return;
            case "LEFT":case "RIGHT":physicalBase.move("LEFT".equals(key)?-1:1);baseError=false;return;
            case "UP":case "DOWN":if(physicalBase.replay("UP".equals(key)?-1:1)){baseHasResult=true;baseError=false;}return;
            case "EXE":case "OK":case "=":baseExecute();return;
            case "Ans":baseInsert("Ans");return;
            case "×":baseInsert("*");return;case "÷":baseInsert("/");return;case "−":case "(-)":baseInsert("-");return;
            case "+":case "-":case "*":case "/":case "(":case ")":baseInsert(key);return;
            case ".":case "×10ˣ":case "a b/c":case "x⁻¹":case "√":case "log□":baseError=true;return;
            default:if(key.length()==1&&Character.digit(key.charAt(0),16)>=0)baseInsert(key);
        }
    }

    // ES Plus manual: one function prompt, then Start, End, Step, then read-only table.
    private boolean isTable(){return mode.equals("TABLE")||mode.equals("Table");}
    void inputOutputChanged(int prior,int current){
        if(isBaseN()&&prior!=current)physicalBase.clearHistory();
        if(!isTable()||prior==current)return;
        if(cw()){
            fFunction=model.tableF;gFunction=model.tableG;cancelTableDraft();
            menuParents.clear();menu=null;catalogReturnStage=null;
            blankTable();stage=Stage.TABLE;
        }else if((prior==2)!=(current==2)){
            fFunction="";numberTable=null;esTableEntered=false;
            menuParents.clear();menu=null;catalogReturnStage=null;openTable();
        }
    }
    private final String[] esTableDraft=new String[4];
    private boolean esTableEntered;
    private void openTable(){
        if(cw()){
            if(numberTable==null)blankTable();stage=Stage.TABLE;
        }else{
            tableType=NumberTable.F_ONLY;
            esTableDraft[0]=esTableEntered?fFunction:"";esTableEntered=true;
            esTableDraft[1]=tableRangeText(0);
            esTableDraft[2]=tableRangeText(1);esTableDraft[3]=tableRangeText(2);
            esTablePrompt(0);
        }
    }
    private void esTablePrompt(int index){
        String[] names={"f(x)","Start?","End?","Step?"};
        form("ES • TABLE",new String[]{names[index]},new String[]{esTableDraft[index]},v->{
            if(index==0){
                if(v[0].isBlank())throw new IllegalArgumentException("Enter a function");
                if(v[0].matches("(?is).*\\b(?:pol|rec|intg|integral|diff|derivative|sum|sigma)\\s*\\(.*"))
                    throw new IllegalArgumentException("Function not available in TABLE mode");
                MathIODocument.parse(v[0]);
            }else val(v[0]);
            esTableDraft[index]=v[0];
            if(index<3){esTablePrompt(index+1);return null;}
            applyTableRange(esTableDraft[1],esTableDraft[2],esTableDraft[3]);
            fFunction=esTableDraft[0];
            refreshTable();stage=Stage.TABLE;return null;
        });
        formReplaceInitial=true;
        formBack=()->{if(index>0)esTablePrompt(index-1);};
    }
    private int tableLimit(){return model.tableLimit(tableType);}
    private String tableRangeText(int i){
        if(!model.enhanced())return decimalTableRange[i].stripTrailingZeros().toString();
        return editableNumber(i==0?tableStart:i==1?tableEnd:tableStep);
    }
    private void applyTableRange(String a,String b,String step){
        if(model.enhanced()){
            double start=val(a),end=val(b),increment=val(step);
            TableRange.values(start,end,increment,cw(),tableType,tableLimit());
            tableStart=start;tableEnd=end;tableStep=increment;
            decimalTableRange=new java.math.BigDecimal[]{java.math.BigDecimal.valueOf(start),java.math.BigDecimal.valueOf(end),java.math.BigDecimal.valueOf(increment)};
        }else{
            java.math.BigDecimal start=exactDecimal(a),end=exactDecimal(b),increment=exactDecimal(step);
            TableRange.decimalValues(start,end,increment,tableLimit(),!cw());
            decimalTableRange=new java.math.BigDecimal[]{start,end,increment};
            tableStart=start.doubleValue();tableEnd=end.doubleValue();tableStep=increment.doubleValue();
        }
    }
    private Complex tableDecimal(java.math.BigDecimal value){
        return model.physicalNumericValue(Complex.physicalDecimal(value,!cw()));
    }
    private String tableNumericText(Complex value){
        return value.decimalValue()!=null&&!model.enhanced()?value.decimalValue().stripTrailingZeros().toString():editableNumber(value.re);
    }
    /** CW Function definitions can be changed while a Table LCD is active.
     * Android recomputes directly dependent cells, retaining the existing x
     * selection and the saved NumberTable object. */
    void synchronizeDefinedFunctions(boolean changedF){
        fFunction=model.tableF;gFunction=model.tableG;
        if(isTable()&&numberTable!=null){
            String other=changedF?gFunction:fFunction;
            String changed=changedF?"f":"g";
            String updated=changedF?fFunction:gFunction;
            boolean composite=(other!=null&&other.matches("(?is).*\\b"+changed+"\\s*\\(.*"))
                || (updated!=null&&updated.matches("(?is).*\\b[fg]\\s*\\(.*"));
            if(!composite){
                for(int r=0;r<numberTable.rows();r++){
                    String x=numberTable.value(r,0);
                    if(!x.isBlank())numberTable.replaceRow(r,tableRow(numericValue(x)));
                }
            }
            rememberTable();
        }
    }
    private void rememberTable(){
        model.storedNumberTable=numberTable;model.tableF=fFunction;model.tableG=gFunction;
        model.rememberCurrentFunctionDefinitions();
        model.tableType=tableType;model.setExactTableRange(decimalTableRange[0],decimalTableRange[1],decimalTableRange[2]);
    }
    private void blankTable(){
        String[][] rows=new String[4][tableType==NumberTable.BOTH?3:2];
        for(String[] row:rows)Arrays.fill(row,"");
        numberTable=new NumberTable(rows,tableType);tableOffset=0;rememberTable();
    }
    private String evalTable(String expression,Complex x){
        if(expression==null||expression.trim().isEmpty())return "";
        try{
            Map<String,Complex> v=new HashMap<>(model.variables());v.put("x",x);
            Map<String,String> definitions=model.activeFunctionDefinitions();
            if(fFunction==null||fFunction.isBlank())definitions.remove("f");else definitions.put("f",fFunction);
            if(gFunction==null||gFunction.isBlank())definitions.remove("g");else definitions.put("g",gFunction);
            Complex y=model.enhanced()?Expression.eval(expression,model.angle(),v,definitions):Expression.evalPhysical(expression,model.angle(),v,definitions,true,!model.cwLayout(),model.format());
            return y.finite()&&y.im==0?tableNumericText(model.physicalNumericValue(y)):"Math ERROR";
        }catch(RuntimeException error){return "Math ERROR";}
    }
    private String[] tableRow(Complex x){
        if(tableType==NumberTable.BOTH)return new String[]{tableNumericText(x),evalTable(fFunction,x),evalTable(gFunction,x)};
        return new String[]{tableNumericText(x),evalTable(tableType==NumberTable.G_ONLY?gFunction:fFunction,x)};
    }
    private void refreshTable(){
        if(model.enhanced()){
            double[] xs=TableRange.values(tableStart,tableEnd,tableStep,cw(),tableType,tableLimit());
            String[][] rows=new String[xs.length][];
            for(int i=0;i<xs.length;i++)rows[i]=tableRow(Complex.real(xs[i]));
            numberTable=new NumberTable(rows,tableType);tableOffset=0;rememberTable();
            if(xs.length>0)model.storeVariable("x",Complex.real(tableEnd));
        }else{
            java.math.BigDecimal[] xs=TableRange.decimalValues(decimalTableRange[0],decimalTableRange[1],decimalTableRange[2],tableLimit(),!cw());
            String[][] rows=new String[xs.length][];
            for(int i=0;i<xs.length;i++)rows[i]=tableRow(tableDecimal(xs[i]));
            numberTable=new NumberTable(rows,tableType);tableOffset=0;rememberTable();
            if(xs.length>0)model.storeVariable("x",tableDecimal(cw()?decimalTableRange[1]:xs[xs.length-1]));
        }
    }
    private void autoAppendTableRow(){
        if(!cw()||numberTable.rows()>=tableLimit())return;
        int r=numberTable.row();
        if(r!=numberTable.rows()-1||numberTable.value(r,0).isEmpty())return;
        numberTable.insertRow(numberTable.rows(),new String[numberTable.columns()],tableLimit());
        numberTable.select(r,0);
    }
    /** Android MainActivity.editTableX: the x value is edited in a one-field
     * LCD form, not by silently overwriting the highlighted grid cell.
     * Validation is atomic: invalid input leaves the stored row unchanged and
     * the form open, with BACK returning to the same selected row. */
    private void editTableCell(String firstKey){
        if(numberTable.col()!=0||!cw())return;
        final int selected=numberTable.row();
        String prior=numberTable.value(selected,0);
        form("TABLE • x("+(selected+1)+")",new String[]{"x value"},
            new String[]{firstKey==null?prior:firstKey},values->{
                if(values[0].trim().isEmpty()){
                    numberTable.replaceRow(selected,new String[numberTable.columns()]);
                }else{
                    Complex x=numericValue(values[0]);
                    numberTable.replaceRow(selected,tableRow(x));
                }
                numberTable.select(selected,0);
                autoAppendTableRow();rememberTable();stage=Stage.TABLE;
                return null;
            });
        // Numeric key creates the first character; subsequent keys append.
        formTyping=firstKey!=null;
        formCaret=formValues[0].length();
    }
    /** Android CW Table + and minus controls use the previous x value and the
     * configured range step. They are not expression-entry operators on this
     * screen (MainActivity.tableStepValue in the Android baseline). */
    private void stepTableValue(boolean plus){
        if(!cw()||tableTyping||numberTable.col()!=0||numberTable.row()==0)return;
        int row=numberTable.row();
        String previous=numberTable.value(row-1,0);
        if(previous.isEmpty())return;
        Complex x;
        if(model.enhanced())x=Complex.real(val(previous)+(plus?tableStep:-tableStep));
        else{
            java.math.BigDecimal prior=exactDecimal(previous),increment=decimalTableRange[2];
            x=tableDecimal(plus?prior.add(increment):prior.subtract(increment));
        }
        if(!x.finite())throw new IllegalArgumentException("Finite x required");
        numberTable.replaceRow(row,tableRow(x));
        autoAppendTableRow();
        rememberTable();
    }
    private void cancelTableDraft(){tableEditing="";tableCaret=0;tableTyping=false;replaceTableDraft=false;}
    private String visibleTableDraft(){
        return tableEditing.substring(0,tableCaret)+"│"+tableEditing.substring(tableCaret);
    }
    private void insertTableDraft(String text){
        if(!tableTyping||replaceTableDraft){tableTyping=true;tableEditing="";tableCaret=0;replaceTableDraft=false;}
        if(tableEditing.length()+text.length()<=96){
            tableEditing=tableEditing.substring(0,tableCaret)+text+tableEditing.substring(tableCaret);
            tableCaret+=text.length();
        }
    }
    private void commitTableDraft(){
        if(tableEditing.isBlank()){cancelTableDraft();return;}
        Complex x=numericValue(tableEditing);
        numberTable.replaceRow(numberTable.row(),tableRow(x));
        cancelTableDraft();
        advancePhysicalTableRow();
        rememberTable();
    }
    /** The physical CW leaves the committed x and calculated columns in
     * their row, then highlights the next x cell. At capacity the final
     * row remains selected; below capacity extend the data with a blank. */
    private void advancePhysicalTableRow(){
        autoAppendTableRow();
        numberTable.move("DOWN");
    }
    /** The physical Table editor owns one inline x draft. It never opens a
     * form when x is selected, and result columns are not editable. */
    private boolean physicalTableInput(String key){
        if(!physicalTable())return false;
        if(numberTable.col()==0){
            String before=tableTyping&&!replaceTableDraft?tableEditing:"";
            int caret=tableTyping&&!replaceTableDraft?tableCaret:0;
            var edit=PhysicalFieldFraction.edit(model,before,caret,key);
            if(edit!=null){tableEditing=edit.source();tableCaret=edit.caret();tableTyping=true;replaceTableDraft=false;return true;}
        }
        if(tableTyping){
            switch(key){
                case "EXE":case "OK":commitTableDraft();return true;
                case "AC":cancelTableDraft();return true;
                case "LEFT":replaceTableDraft=false;tableCaret=Math.max(0,tableCaret-1);return true;
                case "RIGHT":replaceTableDraft=false;tableCaret=Math.min(tableEditing.length(),tableCaret+1);return true;
                case "DEL":
                    replaceTableDraft=false;
                    if(tableCaret>0){tableEditing=tableEditing.substring(0,tableCaret-1)+tableEditing.substring(tableCaret);tableCaret--;}
                    return true;
                case "UP":case "DOWN":return true;
                case "TOOLS":case "VARIABLE":case "CATALOG":return true;
                default:String next=editorToken(key);if(next!=null)insertTableDraft(next);return true;
            }
        }
        if("OK".equals(key)||"CATALOG".equals(key))return true;
        if("EXE".equals(key)){
            if(numberTable.col()==0&&numberTable.row()>0&&!numberTable.value(numberTable.row()-1,0).isEmpty()){
                stepTableValue(true);
                advancePhysicalTableRow();
                rememberTable();
            }
            return true;
        }
        if(numberTable.col()!=0)return false;
        if(model.shift()&&"−".equals(key)){model.press("SHIFT");insertTableDraft("-");return true;}
        if("+".equals(key)||"−".equals(key)){stepTableValue("+".equals(key));return true;}
        if(key.equals("(-)")||key.equals(".")||key.matches("[0-9]")){
            insertTableDraft(key.equals("(-)")?"-":key);return true;
        }
        return false;
    }
    private void tableKey(String key){
        if(physicalTableInput(key))return;
        if(key.equals("TOOLS")){if(cw()){menuParents.clear();menu=null;tableTools();}return;}
        if(key.equals("VARIABLE")&&cw()){menuParents.clear();menu=null;tableVariableMenu();return;}
        if(key.equals("CATALOG")&&cw()){menuParents.clear();menu=null;tableStoreCatalog();return;}
        if(key.equals("AC")&&!cw()){openTable();return;}
        if(key.equals("AC")&&cw()){
            model.clearActiveFunctionDefinitions();fFunction=model.tableF;gFunction=model.tableG;
            blankTable();return;
        }
        if(key.equals("DEL")&&cw()){
            numberTable.deleteRow(numberTable.row());rememberTable();return;
        }
        if(arrows(key)){numberTable.move(key);return;}
        if(selectKey(key)){
            if(cw()&&numberTable.col()==0){
                int r=numberTable.row();
                if(!model.enhanced()&&r>0&&!numberTable.value(r-1,0).isEmpty())stepTableValue(true);
                else editTableCell(null);
            }
            return;
        }
        if(!cw())return;
        if(!model.enhanced()&&model.shift()&&"−".equals(key)&&numberTable.col()==0){
            model.press("SHIFT");editTableCell("-");return;
        }
        if("+".equals(key)||"−".equals(key)){
            stepTableValue("+".equals(key));return;
        }
        // Android opens a direct x editor for numbers, dot and the explicit
        // negative-sign key only. Function keys/operands do not edit result cells.
        if(numberTable.col()==0&&(key.equals("(-)")||key.equals(".")||
            key.length()==1&&Character.isDigit(key.charAt(0))))
            editTableCell(key.equals("(-)")?"-":key);
    }
    /** LCD grid taps follow the original Android grid/Spreadsheet/Distribution
     * selection rules. Invalid or off-screen taps cannot mutate calculator data. */
    boolean touchGridCell(int row,int column){
        if(row<0||column<0)return false;
        switch(stage){
            case GRID:
                if(grid==null||row>=grid.rows||column>=grid.columns)return false;
                if(physicalRegisterMode()&&gridSaveOnBack)saveRegisterCell();
                else commitNumericCoefficient();
                grid.select(row,column);return true;
            case MATRIX_RESULT:
                if(matrixLcd==null||row>=matrixLcd.rows()||column>=matrixLcd.columns())return false;
                matrixLcd.select(row,column);return true;
            case SHEET:case SHEET_PICK:case SHEET_GRAB:
                if(row>=SheetMath.ROWS||column>=SheetMath.COLS)return false;
                if(stage==Stage.SHEET){
                    if(row==sheetRow&&column==sheetCol)editSheetCell(null);
                    else {sheetRow=row;sheetCol=column;}
                }else{sheetRow=row;sheetCol=column;}
                return true;
            case DIST_LIST:
                if(distribution==null||row>=distribution.rows()||column>1||
                    (column==1&&!distribution.calculated()))return false;
                distribution.select(row);
                distribution.selectColumn(column);
                return true;
            case MATHBOX_TABLE:
                if(mathBoxTable==null||row>=mathBoxTable.rows()||column>=mathBoxTable.columns())return false;
                // The saved simulation remains immutable while browsing.
                while(mathBoxTable.row()>row)mathBoxTable.move("UP");
                while(mathBoxTable.row()<row)mathBoxTable.move("DOWN");
                while(mathBoxTable.column()>column)mathBoxTable.move("LEFT");
                while(mathBoxTable.column()<column)mathBoxTable.move("RIGHT");
                return true;
            default:return false;
        }
    }
    /** Android 4.21.37: tapping x directly enters the x editor without
     * the generic insertion submenu. Other table cells are read-only. */
    boolean touchTableCell(int row,int column){
        if(!isTable()||stage!=Stage.TABLE||numberTable==null||
           row<0||row>=numberTable.rows()||column<0||column>=numberTable.columns())return false;
        if(physicalTable()&&tableTyping){
            if(numberTable.row()==row&&numberTable.col()==column)return true;
            cancelTableDraft();
        }
        boolean repeated=numberTable.row()==row&&numberTable.col()==column;
        numberTable.select(row,column);
        if(physicalTable()&&repeated&&column==0){
            tableEditing=numberTable.value(row,column);
            tableCaret=tableEditing.length();tableTyping=true;replaceTableDraft=true;
        }else if(cw()&&!physicalTable()&&column==0)editTableCell(null);
        return true;
    }
    /** Android 4.21.31: tapping the f(x) or g(x) column header opens
     * its function editor directly. The normal TOOLS route is unaffected. */
    boolean touchTableHeader(int column){
        if(!cw()||!isTable()||stage!=Stage.TABLE||numberTable==null||tableTyping||
           column<0||column>=numberTable.columns())return false;
        String header=numberTable.header(column);
        if(!"f(x)".equals(header)&&!"g(x)".equals(header))return false;
        boolean f="f(x)".equals(header);
        form("Define "+header,new String[]{"Expression"},
            new String[]{f?fFunction:gFunction},v->{
                model.defineFunction(f,v[0]);
                synchronizeDefinedFunctions(f);
                stage=Stage.TABLE;
                return null;
            });
        return true;
    }
    /** Physical VAR > variable > Store for the selected Table cell. */
    private void tableVariableMenu(){
        String[] ids={"A","B","C","D","E","F","x","y","z"};
        String[] labels=new String[ids.length];
        DisplayFormat norm=new DisplayFormat(DisplayFormat.Mode.NORM1,4);
        for(int i=0;i<ids.length;i++)labels[i]=ids[i]+"= "+model.formatStoredVariable(ids[i],norm);
        menu("VARIABLE",i->menu(ids[i]+"=",action->{
            String value=numberTable.value(numberTable.row(),numberTable.col());
            if(value.isBlank()||value.endsWith("ERROR"))throw new IllegalArgumentException("Select a numeric cell");
            model.storeVariable(ids[i],model.enhanced()?Expression.eval(value,model.angle(),model.variables(),model.activeFunctionDefinitions()):Expression.evalPhysical(value,model.angle(),model.variables(),model.activeFunctionDefinitions(),false,!model.cwLayout(),model.format()));
            stage=Stage.TABLE;menuParents.clear();menu=null;
        },"Store"),labels);
    }
    /** CW Table cell CATALOG is Store, not the general function catalog. */
    private void tableStoreCatalog(){
        menu("CATALOG",i->menu("A=",j->menu("Store",k->{
            String value=numberTable.value(numberTable.row(),numberTable.col());
            if(value.isEmpty()||"ERROR".equals(value))throw new IllegalArgumentException("Select a numeric cell");
            Complex parsed=model.enhanced()?Expression.eval(value,model.angle(),model.variables(),model.activeFunctionDefinitions()):Expression.evalPhysical(value,model.angle(),model.variables(),model.activeFunctionDefinitions(),false,!model.cwLayout(),model.format());
            model.storeVariable(new String[]{"A","B","C","D","E","F","x","y","z"}[k],parsed);
            stage=Stage.TABLE;
        },"A","B","C","D","E","F","x","y","z"),"Store"),"A=");
    }
    private void tableTools(){
        menu("TABLE • TOOLS",i->{
            switch(i){
                case 0:form("TABLE • Range",new String[]{"Start","End","Step"},
                    new String[]{tableRangeText(0),tableRangeText(1),tableRangeText(2)},v->{
                        applyTableRange(v[0],v[1],v[2]);refreshTable();stage=Stage.TABLE;return null;
                    });break;
                case 1:menu("Define f(x)/g(x)",which->form("Define "+(which==0?"f(x)":"g(x)"),new String[]{"Expression"},
                    new String[]{which==0?fFunction:gFunction},v->{
                        // Android TABLE > TOOLS > Define uses the same validated
                        // FUNCTION editor as Calculate; never save unvalidated
                        // text or leave stale f/g definitions in a profile slot.
                        model.defineFunction(which==0,v[0]);
                        synchronizeDefinedFunctions(which==0);
                        stage=Stage.TABLE;
                        return null;
                    }),"Define f(x)","Define g(x)");break;
                case 2:menu("TABLE • Table Type",which->{tableType=which;blankTable();stage=Stage.TABLE;},"f(x)/g(x)","f(x)","g(x)");break;
                case 3:menu("TABLE • Edit",which->{
                    if(which==0)numberTable.insertRow(numberTable.row(),new String[numberTable.columns()],tableLimit());
                    else blankTable();stage=Stage.TABLE;
                },"Insert Row","Delete All");break;
                case 4:
                    for(int r=0;r<numberTable.rows();r++){
                        String x=numberTable.value(r,0);
                        if(!x.isEmpty())numberTable.replaceRow(r,tableRow(numericValue(x)));
                    }stage=Stage.TABLE;break;
            }
        },"Table Range","Define f(x)/g(x)","Table Type","Edit","Recalculate");
    }

    // EQUATION: same ES TYPE and CW Simul/Polynomial/Solver menus as Android.
    private void equations(){
        if(cw()){
            menu("EQUATION",i->{
                if(i==0)menu("SIMUL EQUATION",j->{equationMenuIndex=0;equationSubIndex=j;linear(j+2);},"2 Unknowns","3 Unknowns","4 Unknowns");
                else if(i==1)menu("POLYNOMIAL",j->{equationMenuIndex=1;equationSubIndex=j;polynomial(j+2);},"ax²+bx+c=0","ax³+bx²+cx+d=0","ax⁴+bx³+cx²+dx+e=0");
                else solver();
            },"Simul Equation","Polynomial","Solver");
        }else{
            menu("EQN • TYPE",i->{
                if(i==0)linear(2);else if(i==1)linear(3);else if(i==2)polynomial(2);else polynomial(3);
            },"aX+bY=c","aX+bY+cZ=d","aX²+bX+c=0","aX³+bX²+cX+d=0");
        }
    }
    private void linear(int n){
        String[] headings=Arrays.copyOf(new String[]{"a","b","c","d","e"},n+1);
        CalculatorGrid editor=new CalculatorGrid(n,headings);
        grid(n+" UNKNOWNS • COEFFICIENTS",editor,a->{
            double[][] lhs=new double[n][n];double[] rhs=new double[n];
            for(int r=0;r<n;r++){System.arraycopy(a[r],0,lhs[r],0,n);rhs[r]=a[r][n];}
            EquationMath.Solution.Type type;
            Complex[] solutions=new Complex[n];
            if(model.enhanced()){
                EquationMath.Solution solved=EquationMath.solve(lhs,rhs);type=solved.type;
                if(type==EquationMath.Solution.Type.UNIQUE)for(int i=0;i<n;i++)solutions[i]=Complex.real(solved.values[i]);
            }else{
                java.math.BigDecimal[][] left=new java.math.BigDecimal[n][n];java.math.BigDecimal[] right=new java.math.BigDecimal[n];
                for(int r=0;r<n;r++){for(int c=0;c<n;c++)left[r][c]=exactDecimal(editor.text(r,c));right[r]=exactDecimal(editor.text(r,n));}
                EquationMath.DecimalSolution solved=EquationMath.solveDecimal(left,right);type=solved.type();
                if(type==EquationMath.Solution.Type.UNIQUE)for(int i=0;i<n;i++)solutions[i]=model.physicalNumericValue(Complex.physicalDecimal(solved.values()[i],!cw()));
            }
            if(type==EquationMath.Solution.Type.NONE)return new String[]{"No Solution"};
            if(type==EquationMath.Solution.Type.INFINITE)return new String[]{"Infinite Solution"};
            double[] approximation=java.util.Arrays.stream(solutions).mapToDouble(z->z.re).toArray();
            String[] exact=model.naturalOutput()?CwCoefficientScreen.exactLinear(editor,approximation,model.mixedFractions()):null;
            for(int i=0;i<n;i++)resultScalars.put(i,solutions[i]);
            String[] p=new String[n];for(int i=0;i<n;i++)p[i]=(cw()?new String[]{"x","y","z","w"}:new String[]{"X","Y","Z","W"})[i]+" = "+
                (exact!=null?exact[i]:model.format().format(solutions[i]));
            return p;
        });
    }
    private String symbolicDisplay(String expression,double expected,boolean mixed){
        return model.enhanced()?SymbolicMath.format(expression,model.angle(),expected,mixed):
            SymbolicMath.formatPhysical(expression,model.angle(),expected,mixed);
    }
    private String polynomialPolar(Complex v){
        double theta=v.arg();if(theta==-Math.PI)theta=Math.PI;
        if(model.angle()==Expression.Angle.DEG)theta=Math.toDegrees(theta);
        else if(model.angle()==Expression.Angle.GRAD)theta*=200/Math.PI;
        return fmt(v.abs())+"∠"+fmt(theta);
    }
    private void polynomial(int degree){
        String[] names=Arrays.copyOf(new String[]{"a","b","c","d","e"},degree+1);
        grid("POLYNOMIAL • DEGREE "+degree,new CalculatorGrid(1,names),values->{
            double[] c=values[0];
            PolynomialMath.QuadraticSolution decimalQuadratic=null;
            java.math.BigDecimal qa=null,qb=null,qc=null;
            Complex vertexX=null,vertexY=null;
            if(degree==2&&!model.enhanced()){
                qa=exactDecimal(grid.text(0,0));qb=exactDecimal(grid.text(0,1));qc=exactDecimal(grid.text(0,2));
                decimalQuadratic=PolynomialMath.quadraticDecimal(qa,qb,qc,!cw(),provenRepeatedQuadratic());
                if(cw()){
                var mc=java.math.MathContext.DECIMAL128;
                vertexX=model.physicalNumericValue(Complex.physicalDecimal(qb.negate().divide(qa.multiply(java.math.BigDecimal.valueOf(2)),mc),!cw()));
                vertexY=model.physicalNumericValue(Complex.physicalDecimal(qc.multiply(qa).multiply(java.math.BigDecimal.valueOf(4)).subtract(qb.multiply(qb))
                    .divide(qa.multiply(java.math.BigDecimal.valueOf(4)),mc),!cw()));
                }
            }
            Complex[] roots=decimalQuadratic!=null?decimalQuadratic.roots():null;
            Complex[] distinctPhysical=null;
            java.math.BigDecimal[] highDegreeCoefficients=null;
            java.util.List<Complex> extremaValues=new java.util.ArrayList<>();
            if(!model.enhanced()&&degree>=3){
                highDegreeCoefficients=new java.math.BigDecimal[degree+1];
                for(int i=0;i<=degree;i++)highDegreeCoefficients[i]=exactDecimal(grid.text(0,i));
                roots=PhysicalPolynomialSolver.roots(highDegreeCoefficients,!cw());
                // The solver emits the same object for exact repeated roots;
                // distinct() uses object identity, not a floating tolerance.
                distinctPhysical=java.util.Arrays.stream(roots).distinct().toArray(Complex[]::new);
                if(degree==3&&distinctPhysical.length==3){
                    // The ES/CW manual examples give min, max, middle for three
                    // real roots, and a real root followed by +i and -i otherwise.
                    if(java.util.Arrays.stream(distinctPhysical).allMatch(z->z.im==0)){
                        distinctPhysical=new Complex[]{distinctPhysical[0],distinctPhysical[2],distinctPhysical[1]};
                    }else{
                        java.util.Arrays.sort(distinctPhysical,java.util.Comparator.comparingDouble(z->Math.abs(z.im)));
                        Complex real=distinctPhysical[0],u=distinctPhysical[1],v=distinctPhysical[2];
                        distinctPhysical=u.im>v.im?new Complex[]{real,u,v}:new Complex[]{real,v,u};
                    }
                }
            }
            if(roots==null)roots=PolynomialMath.roots(c);
            String[] result;
            if(decimalQuadratic!=null){
                String extremum=qa.signum()>0?"Min":"Max";
                String title=extremum+" of y=ax²+bx+c";
                // The target fx-991ES PLUS documentation lists roots only.
                // The CW explicitly has minimum/maximum coordinate pages.
                result=cw()?new String[]{"","",title+"\nx = "+model.format().format(vertexX),
                    title+"\ny = "+model.format().format(vertexY)}:new String[]{"",""};
            }else if(highDegreeCoefficients!=null){
                java.util.List<String> resultPages=new java.util.ArrayList<>();
                for(int i=0;i<roots.length;i++)resultPages.add("");
                if(cw()&&degree==3){
                    var extrema=PhysicalPolynomialSolver.cubicExtrema(highDegreeCoefficients);
                    if(extrema.isEmpty())resultPages.add("No Local Max/Min");
                    for(var ex:extrema){
                        Complex x=model.physicalNumericValue(Complex.physicalDecimal(ex.x(),false));
                        Complex y=model.physicalNumericValue(Complex.physicalDecimal(ex.y(),false));
                        extremaValues.add(x);extremaValues.add(y);
                        String title=(ex.minimum()?"Local Min":"Local Max")+" of y";
                        resultPages.add(title+"\nx = "+model.format().format(x));
                        resultPages.add(title+"\ny = "+model.format().format(y));
                    }
                }
                result=resultPages.toArray(String[]::new);
            }else result=PolynomialResultSequence.compose(c,roots,cw(),this::fmt);
            java.util.List<String> pages=new java.util.ArrayList<>();
            if(degree==2&&decimalQuadratic==null){
                // Physical quadratic solution labels use the +/- order when
                // nonreal; unlike an alphabetic sort, +i is shown first.
                if(roots[0].im<0||(roots[0].im==0&&roots[0].re<roots[1].re&&c[0]>0)){
                    Complex hold=roots[0];roots[0]=roots[1];roots[1]=hold;
                }
            }
            boolean repeated=decimalQuadratic!=null?decimalQuadratic.repeated():degree==2&&roots[0].sub(roots[1]).abs()<=1e-12*Math.max(1,roots[0].abs());
            Complex[] visibleRoots=distinctPhysical!=null?distinctPhysical:roots;
            boolean single=repeated||visibleRoots.length==1;
            for(int i=0;i<(single?1:visibleRoots.length);i++){
                Complex root=visibleRoots[i];
                if(cw()&&!complexRoots&&(model.enhanced()?Math.abs(root.im)>1e-10:root.im!=0))continue;
                root=model.physicalNumericValue(root);
                String display=model.formatVariable(root,model.format());
                if(degree==2&&model.naturalOutput()&&(root.abs()==0||root.abs()>1e-10)&&(root.im==0||Math.abs(root.im)>1e-10)&&
                        (model.format().mode()==DisplayFormat.Mode.NORM1||model.format().mode()==DisplayFormat.Mode.NORM2)){
                    String a=decimalQuadratic!=null?coefficientSource(0,0):editableNumber(c[0]), b=decimalQuadratic!=null?coefficientSource(0,1):editableNumber(c[1]), v=decimalQuadratic!=null?coefficientSource(0,2):editableNumber(c[2]);
                    String disc="("+b+")^2-4*("+a+")*("+v+")";
                    if(root.im==0){
                        for(String sign:decimalQuadratic!=null?new String[]{i==0?"+":"-"}:new String[]{"+","-"}){
                            String expression="(-("+b+")"+sign+"sqrt("+disc+"))/(2*("+a+"))";
                            String exact=symbolicDisplay(expression,root.re,model.mixedFractions());
                            if(exact!=null&&(!model.linearOutput()||(!exact.contains("√")&&!exact.contains("π")))){display=exact;break;}
                        }
                    }else{
                        String real=symbolicDisplay("-("+b+")/(2*("+a+"))",root.re,model.mixedFractions());
                        String imaginary=symbolicDisplay("sqrt(-("+disc+"))/(2*abs("+a+"))",Math.abs(root.im),model.mixedFractions());
                        if(real!=null&&imaginary!=null&&(!model.linearOutput()||(!real.contains("√")&&!imaginary.contains("√")&&!real.contains("π")&&!imaginary.contains("π")))){
                            String term=imaginary.equals("1")?"i":imaginary+"i";
                            display=root.re==0?(root.im<0?"−":"")+term:real+(root.im<0?" − ":" + ")+term;
                        }
                    }
                }
                int index=pages.size();
                resultScalars.put(index,root);
                String label=(cw()?"x":"X")+(single?"":"₁₂₃₄".substring(index,index+1))+" = ";
                if(!model.enhanced()&&root.im!=0){
                    if(cw())originalResultFormat.put(index,label+display);
                    if(model.complexPolar())display=polynomialPolar(root);
                }
                pages.add(label+display);
            }
            if(pages.isEmpty())return new String[]{"No Real Roots"};
            for(int i=roots.length;i<result.length;i++){
                String line=result[i];
                if(degree==2&&cw()&&line.contains("=")){
                    double vx=-c[1]/(2*c[0]),vy=Math.fma(c[0]*vx+c[1],vx,c[2]);
                    Complex vertex=decimalQuadratic!=null?(i==roots.length?vertexX:vertexY):Complex.real(i==roots.length?vx:vy);
                    double v=vertex.re;
                    resultScalars.put(pages.size(),vertex);
                    if(model.naturalOutput()&&(model.format().mode()==DisplayFormat.Mode.NORM1||model.format().mode()==DisplayFormat.Mode.NORM2))
                        line=line.substring(0,line.lastIndexOf('=')+1)+" "+FractionMath.format(v,model.mixedFractions(),fmt(v));
                }
                if(degree==3&&highDegreeCoefficients!=null&&cw()&&i-roots.length<extremaValues.size())
                    resultScalars.put(pages.size(),extremaValues.get(i-roots.length));
                pages.add(line);
            }
            return pages.toArray(new String[0]);
        });
    }
    // CW Solver follows MainActivity's equation -> variables actually present ->
    // initial value -> result / Can't Solve -> Continue or Exit workflow.
    private void solver(){solverLast=null;solverEquationEntry();}
    private void solverEquationEntry(){
        form("SOLVER • Equation",new String[]{"Enter an equation"},new String[]{solverEquation},v->{
            String equation=v[0].trim();
            if(equation.isEmpty())throw new IllegalArgumentException("Enter equation");
            long equalCount=equation.chars().filter(ch->ch=='=').count();
            if(equalCount>1||equation.startsWith("=")||equation.endsWith("="))
                throw new IllegalArgumentException("Syntax ERROR: expected one equality");
            if(EquationSolver.variables(equation).length==0)
                throw new IllegalArgumentException("Variable ERROR: enter A-F or x/y/z");
            solverEquation=equation;solverTargetMenu();return null;
        });
    }
    private void solverTargetMenu(){
        String[] available=EquationSolver.variables(solverEquation);
        if(available.length==0)throw new IllegalArgumentException("Variable ERROR");
        menu("Solve Target",available,i->{
            boolean changedTarget=!solverTarget.equals(available[i]);
            solverTarget=available[i];
            if(solverLast==null||changedTarget){
                Complex previous=model.variable(solverTarget);
                solverGuess=previous==null?0:previous.re;
            }
            solverInitialValue();
        });
        for(int i=0;i<available.length;i++)if(available[i].equals(solverTarget)){
            menu.selected=i;break;
        }
    }
    private void solverInitialValue(){
        form("SOLVER • Initial Value",new String[]{solverTarget+" ="},
            new String[]{editableNumber(solverGuess)},v->{
                solverGuess=val(v[0]);solverSolveFrom(solverGuess,100);return null;
            });
    }
    private void solverSolveFrom(double start,int iterations){
        EquationSolver.Result solution=model.enhanced()?EquationSolver.solve(solverEquation,solverTarget,start,
                    model.angle(),model.variables(),iterations):EquationSolver.solvePhysical(solverEquation,solverTarget,start,
                    model.angle(),model.variables(),iterations,false,model.format());
        if(!solution.converged){
            solverIteration=solution.root;
            menu("Can't Solve",i->{
                if(i==0){
                    if(!Double.isFinite(solverIteration)){solverInitialValue();return;}
                    solverSolveFrom(solverIteration,100);
                }else{solverIteration=Double.NaN;solverInitialValue();}
            },"Continue","Exit");
            return;
        }
        solverIteration=Double.NaN;solverLast=solution;
        model.storeVariable(solution.variable,Complex.real(solution.root));
        model.acceptModeScalar(solution.root);
        solverResult=true;
        result("SOLVER • RESULT",solverEquation+"\n"+solution.variable+" = "+fmt(solution.root)+
                  "\nL-R = "+fmt(solution.residual));
    }

    // MATRIX / VECTOR: Android register selection, dimension selection and CalculatorGrid.
    private boolean physicalRegisterMode(){return !model.enhanced()&&(mode.equalsIgnoreCase("Matrix")||mode.equalsIgnoreCase("Vector"));}
    private void clearRegisterExpression(){expr="";registerCaret=0;registerAnswer=false;stage=Stage.EXPRESSION;}
    /** Context-specific command insertion. Variable lists remain definition/edit portals. */
    private void cwRegisterCatalog(boolean matrix){
        catalogReturnStage=null;menuParents.clear();menu=null;
        catalogNode(physicalCatalog(CatalogModel.registerEditor(matrix),true));
    }
    /** ES uses numbered MATRIX/VECTOR command menus, not CW variable menus. */
    private void esRegisterCommands(boolean matrix){
        String prefix=matrix?"Mat":"Vct";
        String[] entries=matrix?new String[]{"Dim","Data","MatA","MatB","MatC","MatAns","det(","Trn("}:
            new String[]{"Dim","Data","VctA","VctB","VctC","VctAns","Dot"};
        menu(matrix?"MATRIX":"VECTOR",entries,i->{
            if(i<2){boolean dimension=i==0;
                menu(dimension?"Dim":"Data",j->{
                    String name=prefix+(char)('A'+j);
                    if(matrix){
                        double[][] old=matrices.get(name);
                        if(dimension||old==null)matrixSize(name);else matrixGrid(name,old.length,old[0].length,old);
                    }else{
                        double[] old=vectors.get(name);
                        if(dimension||old==null)vectorDimension(name);else vectorGrid(name,old.length,old);
                    }
                },prefix+"A",prefix+"B",prefix+"C");return;
            }
            registerInsert(i<=5?entries[i]:matrix?entries[i]:"·");
        });
    }
    private void registerInsert(String text){
        registerMenuHome=null;
        if(registerAnswer){expr="";registerCaret=0;registerAnswer=false;}
        registerCaret=Math.min(registerCaret,expr.length());
        expr=expr.substring(0,registerCaret)+text+expr.substring(registerCaret);
        registerCaret+=text.length();stage=Stage.EXPRESSION;menu=null;menuParents.clear();
    }
    private void registerCatalogInsert(String text){
        var edit=PhysicalFieldFraction.catalog(model,registerAnswer?"":expr,registerAnswer?0:registerCaret,text);
        if(edit==null){registerInsert(text);return;}
        registerMenuHome=null;expr=edit.source();registerCaret=edit.caret();registerAnswer=false;
        stage=Stage.EXPRESSION;menu=null;menuParents.clear();
    }
    private int registerBoundary(int direction){
        int next=Math.max(0,Math.min(expr.length(),registerCaret+direction));
        java.util.regex.Matcher tokens=java.util.regex.Pattern.compile("(?:Mat|Vct)(?:Ans|[ABCD])|(?:det|Det|Trn|Identity|Angle|UnitV|Abs|sqrt|asin|acos|atan|sin|cos|tan|ln|log)\\(").matcher(expr);
        while(tokens.find())if(next>tokens.start()&&next<tokens.end())return direction<0?tokens.start():tokens.end();
        return next;
    }
    private void registerExpressionKey(boolean matrix,String key){
        var fractionEdit=PhysicalFieldFraction.edit(model,registerAnswer?"":expr,registerAnswer?0:registerCaret,key);
        if(fractionEdit!=null){expr=fractionEdit.source();registerCaret=fractionEdit.caret();registerAnswer=false;return;}
        if("AC".equals(key)){expr="";registerCaret=0;registerAnswer=false;return;}
        if("LEFT".equals(key)){registerCaret=registerBoundary(-1);registerAnswer=false;return;}
        if("RIGHT".equals(key)){registerCaret=registerBoundary(1);registerAnswer=false;return;}
        if("DEL".equals(key)){
            if(registerCaret>0){int from=registerBoundary(-1);
                expr=expr.substring(0,from)+expr.substring(registerCaret);registerCaret=from;
            }
            registerAnswer=false;return;
        }
        if(selectKey(key)){
            if(expr.isBlank())return;
            try{
                PhysicalCoordinateExpression.Pair coordinate=PhysicalCoordinateExpression.evaluate(expr,model,model.variables());
                Object ans;Map<String,Complex> coordinateStores=Map.of();
                // The real register apps accept ordinary scalar calculations.
                // Delegate scalar-only expressions to the common AST so CONST,
                // CONV, powers and functions do not get a second, weaker parser.
                if(coordinate!=null)ans=coordinate.firstValue();
                else if(!expr.matches("(?s).*(?:Mat|Vct)(?:Ans|[ABCD]).*")&&!expr.contains("Identity(")){
                    if(model.enhanced())ans=numericValue(expr);
                    else{
                        var evaluated=MathIOEvaluator.calculateWithCoordinates(MathIODocument.parse(expr),model.angle(),model.variables(),model.activeFunctionDefinitions(),!cw(),model.format());
                        ans=evaluated.value;coordinateStores=evaluated.coordinateStores;
                    }
                }
                else if(physicalRegisterMode())ans=PhysicalRegisterExpression.evaluatePrecise(LinearFractionInput.normalize(expr),matrix,
                        model.decimalMatrices(),model.decimalVectors(),this::exactDecimal,cw());
                else ans=PhysicalRegisterExpression.evaluate(LinearFractionInput.normalize(expr),matrix,matrices,vectors,this::val,cw());
                if(ans instanceof BigDecimal[][] a){
                    showMatrixAnswer(a);model.storeMatrixDecimal("MatAns",a);
                }else if(ans instanceof BigDecimal[] a){
                    showVectorAnswer(a);model.storeVectorDecimal("VctAns",a);
                }else if(ans instanceof double[][]){
                    double[][] a=(double[][])ans;showMatrixAnswer(a);matrices.put("MatAns",MatrixMath.copy(a));
                }else if(ans instanceof double[]){
                    double[] a=(double[])ans;showVectorAnswer(a);vectors.put("VctAns",a.clone());
                }else{
                    Complex value=ans instanceof Complex v?v:ans instanceof BigDecimal d?Complex.physicalDecimal(d,!cw()):Complex.real(((Number)ans).doubleValue());
                    model.acceptModeComplex(value);resultScalars.clear();resultScalars.put(0,model.answer());
                    if(coordinate!=null)coordinate.store(model);
                    else coordinateStores.forEach(model::storeVariable);
                    String shown=model.format().format(model.answer());
                    if(ans instanceof Complex&&cw()&&model.naturalOutput()&&
                            (model.format().mode()==DisplayFormat.Mode.NORM1||model.format().mode()==DisplayFormat.Mode.NORM2)){
                        String exact=symbolicDisplay(expr,value.re,model.mixedFractions());
                        if(exact!=null&&(exact.contains("/")||exact.contains("√")||exact.contains("π"))&&
                                (!exact.contains("π")||Math.abs(value.re)<1e6)&&(!model.linearOutput()||!exact.contains("√")&&!exact.contains("π")))shown=exact;
                    }
                    result(mode,coordinate!=null?coordinate.display(model):shown);
                }
                registerAnswer=true;
            }catch(RuntimeException ex){notice=registerError=MathIOErrorMap.classify(ex,cw(),mode);}
            return;
        }
        if(model.alpha()){model.press("ALPHA");String alpha=PhysicalKeyMap.alphaToken(key);if(alpha!=null)registerInsert(alpha);return;}
        if("x⁻¹".equals(key)&&!model.shift()){registerInsert(model.enhanced()?"^-1":PhysicalPowerToken.token(-1));return;}
        String text=editorToken(key);if(text!=null)registerInsert(text);
    }
    private void showVectorAnswer(BigDecimal[] values){
        vectorAnswer=true;
        String[][] cells=new String[cw()?values.length:1][cw()?1:values.length];
        for(int i=0;i<values.length;i++)cells[cw()?i:0][cw()?0:i]=model.format().format(model.physicalNumericValue(Complex.physicalDecimal(values[i],!cw())));
        matrixLcd=new MatrixLcdResult(cells);stage=Stage.MATRIX_RESULT;
    }
    private void showVectorAnswer(double[] values){
        vectorAnswer=true;
        String[][] cells=new String[cw()?values.length:1][cw()?1:values.length];
        for(int i=0;i<values.length;i++){
            double number=model.physicalNumericValue(Complex.real(values[i])).re;
            String value=fmt(number);
            cells[cw()?i:0][cw()?0:i]=value;
        }
        matrixLcd=new MatrixLcdResult(cells);
        stage=Stage.MATRIX_RESULT;
    }
    private void matrixEntry(){
        if(cw()){stage=Stage.VECTOR_HINT;return;}matrixRegisters();
    }
    private void vectorEntry(){
        if(cw()){stage=Stage.VECTOR_HINT;return;}vectorRegisters();
    }
    private void matrixRegisters(){
        int count=cw()?4:3;String[] entries=new String[count+(model.enhanced()?1:0)];
        for(int i=0;i<count;i++){
            String name="Mat"+(char)('A'+i);double[][] m=matrices.get(name);
            entries[i]=name+(physicalRegisterMode()&&cw()?":":"  ")+(m==null?"None":m.length+"×"+m[0].length);
        }
        if(model.enhanced())entries[count]="Matrix Operations";
        menu(cw()?"MATRIX • VARIABLES":"ES MATRIX • SELECT",entries,i->{
            if(i==count)matrixOperations();else if(!cw()&&physicalRegisterMode())matrixSize("Mat"+(char)('A'+i));else editMatrix("Mat"+(char)('A'+i));
        });
    }
    private void editMatrix(String name){
        double[][] old=matrices.get(name);
        if(old==null)matrixSize(name);
        else if(physicalRegisterMode()&&cw())menu(name+" • STORED",i->{
            if(i==0)matrixGrid(name,old.length,old[0].length,old);else matrixSize(name);
        },"Edit","Define New");
        else menu(name+" • STORED",i->{
            if(i==0)matrixGrid(name,old.length,old[0].length,old);
            else if(i==1)matrixSize(name);
            else result(name,formatMatrix(old));
        },"Edit","Define New","View");
    }
    private void matrixSize(String name){
        if(cw())matrixSizeCW(name,2,2);
        else{
            String[] sizes=new String[9];
            for(int r=3;r>=1;r--)for(int c=3;c>=1;c--)sizes[(3-r)*3+3-c]=r+" × "+c;
            menu(name+" • MATRIX SIZE",sizes,i->matrixGrid(name,3-i/3,3-i%3,null));
        }
    }
    private void matrixSizeCW(String name,int rows,int cols){
        menu(name+" • MATRIX SIZE?",i->{
            if(i==0)menu("Rows",j->matrixSizeCW(name,j+1,cols),"1 Row","2 Rows","3 Rows","4 Rows");
            else if(i==1)menu("Columns",j->matrixSizeCW(name,rows,j+1),"1 Column","2 Columns","3 Columns","4 Columns");
            else matrixGrid(name,rows,cols,null);
        },model.profile()==DesktopModel.Profile.CW?"Rows :"+rows:"Rows  "+rows,model.profile()==DesktopModel.Profile.CW?"Columns :"+cols:"Columns  "+cols,"Confirm");
    }
    private void matrixGrid(String name,int rows,int cols,double[][] old){
        registerMenuHome=null;
        String[] headings=new String[cols];for(int j=0;j<cols;j++)headings[j]="C"+(j+1);
        CalculatorGrid g=new CalculatorGrid(rows,headings);
        if(old!=null){
            if(physicalRegisterMode()){
                var exact=model.matrixDecimal(name);for(int r=0;r<rows;r++)for(int c=0;c<cols;c++)g.set(r,c,exact[r][c].stripTrailingZeros().toString());
                g.select(0,0);
            }else g.load(old);
        }
        grid(name+" • MATRIX EDITOR",g,a->{
            if(physicalRegisterMode())model.storeMatrixDecimal(name,registerGridDecimals(g));
            else matrices.put(name,MatrixMath.copy(a));
            return new String[]{name+" stored ("+rows+"×"+cols+")"};});
    }
    private String formatMatrix(double[][] m){
        StringJoiner lines=new StringJoiner("\n");
        for(double[] row:m){StringJoiner line=new StringJoiner(" , ","[ "," ]");for(double x:row)line.add(fmt(x));lines.add(line.toString());}
        return lines.toString();
    }
    private double[][] resolveMatrix(String source){
        double[][] stored=matrices.get(source.trim());
        return stored==null?SavedValues.matrix(source):MatrixMath.copy(stored);
    }
    private void matrixOperations(){
        // Android v4.21.1 opens an in-LCD register selection form for EVERY
        // matrix operation. Never silently assume MatA / MatB on selection.
        String[] ops={"A + B","A − B","A × B","det(A)","A⁻¹","transpose(A)","trace(A)","rank(A)","k × A","A^n (0–100)",
            "Edit MatA","Edit MatB","Edit MatC","Edit MatD (CW)","View stored matrices"};
        menu("MATRIX • TOOLS",ops,i->{
            if(i>=10){
                if(i==14){StringBuilder b=new StringBuilder();for(String id:new String[]{"MatA","MatB","MatC","MatD","MatAns"})
                    b.append(id).append(":\n").append(matrices.containsKey(id)?formatMatrix(matrices.get(id))+"\n":"(not stored)\n");
                    result("SAVED MATRICES",b.toString());return;}
                if(i==13&&!cw())throw new IllegalArgumentException("MatD requires CW");
                editMatrix("Mat"+(char)('A'+i-10));return;
            }
            final int op=i;
            String[] labels=i<3?new String[]{"Matrix A (MatA, MatB etc or CSV)","Matrix B"}:
                i>=8?new String[]{"Matrix A","Scalar / power"}:new String[]{"Matrix A"};
            String[] defaults=i<3?new String[]{"MatA","MatB"}:
                i>=8?new String[]{"MatA","2"}:new String[]{"MatA"};
            form(ops[i],labels,defaults,v->{
                double[][] a=resolveMatrix(v[0]);
                double[][] b=op<3?resolveMatrix(v[1]):null;
                double[][] answer;
                switch(op){
                    case 0:answer=MatrixMath.add(a,b);break;
                    case 1:answer=MatrixMath.subtract(a,b);break;
                    case 2:answer=MatrixMath.multiply(a,b);break;
                    case 3:return new String[]{"det(A) = "+fmt(MatrixMath.det(a))};
                    case 4:answer=MatrixMath.inverse(a);break;
                    case 5:answer=MatrixMath.transpose(a);break;
                    case 6:return new String[]{"trace(A) = "+fmt(MatrixMath.trace(a))};
                    case 7:return new String[]{"rank(A) = "+MatrixMath.rank(a)};
                    case 8:answer=MatrixMath.scale(a,val(v[1]));break;
                    case 9:
                        // Android MainActivity passes the literal field to
                        // Integer.parseInt.  Using val() here accepted "2.0",
                        // "1+1", etc. that Android rejects at the form boundary.
                        answer=MatrixMath.power(a,Integer.parseInt(v[1].trim()));break;
                    default:throw new IllegalArgumentException("Matrix operation");
                }
                matrices.put("MatAns",MatrixMath.copy(answer));
                if(cw()){showMatrixAnswer(answer);return null;}
                return new String[]{"MatAns =",formatMatrix(answer)};
            });
        });
    }
    private double[][] requiredMatrix(double[][] value){if(value==null)throw new IllegalArgumentException("Define MatB first");return value;}
    private void vectorRegisters(){
        int count=cw()?4:3;String[] entries=new String[count+(model.enhanced()?1:0)];
        for(int i=0;i<count;i++){
            String id="Vct"+(char)('A'+i);double[] v=vectors.get(id);
            entries[i]=id+(physicalRegisterMode()&&cw()?":":"  ")+(v==null?"None":v.length+(physicalRegisterMode()&&cw()?"":"D"));
        }
        if(model.enhanced())entries[count]="Vector Operations";
        menu(cw()?"VECTOR • VARIABLES":"ES VECTOR • SELECT",entries,i->{
            if(i==count)vectorOperations();else editVector("Vct"+(char)('A'+i));
        });
    }
    private void editVector(String name){
        double[] v=vectors.get(name);
        if(v==null)vectorDimension(name);
        else if(physicalRegisterMode()&&cw())menu(name+" • STORED",i->{
            if(i==0)vectorGrid(name,v.length,v);else vectorDimension(name);
        },"Edit","Define New");
        else if(cw())menu(name+" • STORED",i->{
            if(i==0)vectorGrid(name,v.length,v);else if(i==1)vectorDimension(name);
            else result(name,Arrays.toString(v));
        },"Edit","Define New","View");
        else vectorDimension(name);
    }
    private void vectorDimension(String name){
        if(cw())vectorDimensionCW(name,0);
        else menu(name+" • VECTOR SIZE",i->vectorGrid(name,3-i,null),"3 dimensions","2 dimensions");
    }
    private void vectorDimensionCW(String name,int size){
        // Android's initial menu reads "Dimensions / Confirm". After choosing
        // 2D or 3D, the confirmation screen displays the chosen dimension.
        final boolean initial=size==0;
        menu(name+" • Dimension?",i->{
            if(i==0)menu("Dimensions",j->vectorDimensionCW(name,j+2),"2 Dimensions","3 Dimensions");
            else vectorGrid(name,initial?2:size,null);
        },model.profile()==DesktopModel.Profile.CW?"Dimensions :"+(initial?2:size):initial?"Dimensions":size+" Dimensions","Confirm");
        if(!initial)menu.selected=1; // Android highlights Confirm on return.
    }
    private void vectorGrid(String name,int length,double[] old){
        registerMenuHome=null;
        boolean row=!cw()&&physicalRegisterMode();
        String[] headings=new String[length];Arrays.fill(headings,"value");
        CalculatorGrid g=row?new CalculatorGrid(1,headings):new CalculatorGrid(length,"value");
        if(old!=null){
            if(physicalRegisterMode()){
                BigDecimal[] exact=model.vectorDecimal(name);for(int i=0;i<length;i++)g.set(row?0:i,row?i:0,exact[i].stripTrailingZeros().toString());
                g.select(0,0);
            }else{
                double[][] cells=new double[row?1:length][row?length:1];
                for(int i=0;i<length;i++)cells[row?0:i][row?i:0]=old[i];g.load(cells);
            }
        }
        grid(name+" • VECTOR EDITOR",g,a->{
            if(physicalRegisterMode())model.storeVectorDecimal(name,registerVectorDecimals(g));
            else{
                double[] v=new double[length];for(int i=0;i<length;i++)v[i]=a[row?0:i][row?i:0];vectors.put(name,v);
            }
            return new String[]{name+" stored ("+length+"D)"};
        });
    }
    private void showVectorRegisterValues(){
        StringBuilder text=new StringBuilder();
        for(String id:new String[]{"VctA","VctB","VctC","VctD","VctAns"})
            text.append(id).append(": ").append(vectors.containsKey(id)?Arrays.toString(vectors.get(id)):"(not stored)").append('\n');
        result("VECTORS",text.toString());
    }
    private void vectorOperations(){
        String[] ops={"VctA · VctB","VctA × VctB (3D)","|VctA|","Unit(VctA)","Angle(VctA,VctB)",
             "VctA + VctB","VctA − VctB","k × VctA","VctA • Edit","VctB • Edit","VctC • Edit","VctD • Edit (CW)","View registers"};
        menu("VECTOR • OPERATIONS",ops,i->{
            if(i>=8){
                if(i==12){StringBuilder s=new StringBuilder();for(String id:new String[]{"VctA","VctB","VctC","VctD","VctAns"})
                    s.append(id).append(": ").append(vectors.containsKey(id)?Arrays.toString(vectors.get(id)):"(not stored)").append('\n');
                    result("VECTORS",s.toString());return;}
                if(i==11&&!cw())throw new IllegalArgumentException("VctD requires CW");
                editVector("Vct"+(char)('A'+i-8));return;
            }
            double[] a=vectors.get("VctA"),b=vectors.get("VctB");
            if(a==null)throw new IllegalArgumentException("Define VctA first");
            if(i==7){form("k × VctA",new String[]{"k"},new String[]{"2"},v->{
                double[] r=VectorMath.scale(a,val(v[0]));vectors.put("VctAns",r);return new String[]{"VctAns = "+Arrays.toString(r)};
            });return;}
            double[] out=null;String scalar=null;double scalarValue=Double.NaN;
            switch(i){
                case 0:scalarValue=VectorMath.dot(a,requiredVector(b));scalar=fmt(scalarValue);break;
                case 1:out=VectorMath.cross(a,requiredVector(b));break;
                case 2:scalarValue=VectorMath.magnitude(a);scalar=fmt(scalarValue);break;
                case 3:out=VectorMath.unit(a);break;
                case 4:{
                    double rad=VectorMath.angle(a,requiredVector(b));
                    scalarValue=model.angle()==Expression.Angle.DEG?Math.toDegrees(rad):
                        model.angle()==Expression.Angle.GRAD?rad*200.0/Math.PI:rad;
                    scalar=fmt(scalarValue);break;
                }
                case 5:out=VectorMath.add(a,requiredVector(b));break;
                case 6:out=VectorMath.subtract(a,requiredVector(b));break;
                default:throw new IllegalArgumentException("Unknown vector operation");
            }
            if(out!=null){vectors.put("VctAns",out);result("VctAns",Arrays.toString(out));}
            else {
                // The Android vector operation records the numeric answer in Ans.
                // A selected angle unit has already been applied above.
                model.acceptModeScalar(scalarValue);
                result("VECTOR • RESULT",scalar+(i==4?" "+model.angle():""));
            }
        });
    }
    private double[] requiredVector(double[] value){
        if(value==null)throw new IllegalArgumentException("Define VctB using TOOLS before calculating");
        return value;
    }

    // SPREADSHEET: Android's cell grid owns copy/cut destination and Grab.
    private String sheetAddress(){return "ABCDE".charAt(sheetCol)+Integer.toString(sheetRow+1);}
    private int sheetFirstRow(){
        if(model.enhanced())return Math.max(0,Math.min(sheetRow-1,SheetMath.ROWS-4));
        if(sheetRow<sheetRowOffset)sheetRowOffset=sheetRow;
        if(sheetRow>=sheetRowOffset+4)sheetRowOffset=sheetRow-3;
        return sheetRowOffset=Math.max(0,Math.min(sheetRowOffset,SheetMath.ROWS-4));
    }
    private int sheetFirstColumn(){
        if(model.enhanced())return Math.max(0,Math.min(sheetCol-3,SheetMath.COLS-4));
        if(sheetCol<sheetColOffset)sheetColOffset=sheetCol;
        if(sheetCol>=sheetColOffset+4)sheetColOffset=sheetCol-3;
        return sheetColOffset=Math.max(0,Math.min(sheetColOffset,SheetMath.COLS-4));
    }
    private void moveSheet(String key){
        switch(key){
            case "UP":sheetRow=Math.max(0,sheetRow-1);break;
            case "DOWN":sheetRow=Math.min(SheetMath.ROWS-1,sheetRow+1);break;
            case "LEFT":sheetCol=Math.max(0,sheetCol-1);break;
            case "RIGHT":sheetCol=Math.min(SheetMath.COLS-1,sheetCol+1);break;
        }
    }
    private void sheetPickerKey(String key){
        if(arrows(key)){moveSheet(key);return;}
        if("AC".equals(key)){sheetPasteFrom="";sheetPasteCut=false;stage=Stage.SHEET;return;}
        if(selectKey(key)){
            if(sheetPasteCut){sheet.cut(sheetPasteFrom,sheetAddress());sheetPasteFrom="";sheetPasteCut=false;}
            else sheet.copy(sheetPasteFrom,sheetAddress());
            moveSheet("DOWN");
            if(sheetPasteFrom.isEmpty())stage=Stage.SHEET;
        }
    }
    private void sheetGrabKey(String key){
        if(arrows(key)){moveSheet(key);return;}
        if("AC".equals(key)){sheetRow=grabRow;sheetCol=grabCol;stage=Stage.FORM;return;}
        if(selectKey(key)){
            String address=sheetAddress();
            sheetRow=grabRow;sheetCol=grabCol;stage=Stage.FORM;
            formInsert(address);
        }
    }
    private void openSheetFormCatalog(){
        menuParents.clear();menu=null;catalogReturnStage=Stage.FORM;
        catalogNode(physicalCatalog(CatalogModel.root("Spreadsheet",true),false));
    }
    private void openScalarEditorCatalog(Stage origin){
        menuParents.clear();menu=null;catalogReturnStage=origin;catalogNode(physicalCatalog(CatalogModel.scalarEditor(),false));
    }
    private CatalogModel.Item physicalCatalog(CatalogModel.Item node,boolean coordinate){
        return model.enhanced()?node:CatalogModel.physicalView(node,PhysicalFieldFraction.natural(model),coordinate);
    }
    private void catalogNode(CatalogModel.Item node){
        menu(node.label,node.entries(),i->{
            CatalogModel.Item entry=node.child(i);
            if(entry.isGroup()){catalogNode(entry);return;}
            if("SHEET_GRAB".equals(entry.action)){
                menuParents.clear();menu=null;catalogReturnStage=null;grabRow=sheetRow;grabCol=sheetCol;
                stage=Stage.SHEET_GRAB;return;
            }
            String action=entry.action;
            if(action==null)return;
            String token=null;
            if(action.startsWith("INSERT:"))token=action.substring(7);
            else if(action.startsWith("CAT_CONST:")){
                String[] parts=action.substring(10).split(":");
                token="("+CwCatalogData.constant(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]))+")";
            }else if(action.equals("RANDOM_INTEGER"))token="ranint(";
            else if(action.equals("ROUND_OFF"))token="rnd(";
            else if(action.equals("DERIVATIVE"))token="diff(";
            else if(action.equals("INTEGRAL"))token="intg(";
            else if(action.equals("SUMMATION"))token="sigma(";
            if(token!=null){
                Stage origin=catalogReturnStage;
                menuParents.clear();menu=null;catalogReturnStage=null;
                if(origin==null){registerCatalogInsert(token);return;}
                stage=origin;insertCatalogText(token);
            }else if(action.startsWith("CAT_CONVERT:")){
                String[] parts=action.substring(12).split(":");
                int category=Integer.parseInt(parts[0]),conversionEntry=Integer.parseInt(parts[1]);
                Stage origin=catalogReturnStage;
                if(origin==Stage.FORM&&formIndex<formValues.length){
                    String cur=formTyping?formValues[formIndex]:"";
                    formValues[formIndex]=CwCatalogData.applyExpression(category,conversionEntry,cur);
                    formCaret=formValues[formIndex].length();formTyping=true;formReplaceInitial=false;
                    stage=origin;
                }else if(origin==Stage.GRID){
                    String cur=grid.editing()?grid.text(grid.row(),grid.column()):"";
                    String converted=CwCatalogData.applyExpression(category,conversionEntry,cur);
                    if(converted.length()>48){notice="Cell entry too long";return;}
                    grid.clearCell();grid.insert(converted);stage=origin;
                }else if(origin==null){
                    String cur=registerAnswer?"ans":expr;
                    expr=CwCatalogData.applyExpression(category,conversionEntry,cur);registerCaret=expr.length();
                    stage=Stage.EXPRESSION;registerAnswer=false;registerMenuHome=null;
                }else {notice="Command unavailable in this editor";return;}
                menuParents.clear();menu=null;catalogReturnStage=null;
            }else notice="Command unavailable in this editor";
        });
        menu.children=new boolean[node.children.size()];
        for(int i=0;i<menu.children.length;i++)menu.children[i]=node.child(i).isGroup();
    }
    private void sheetStoreCatalog(){
        menu("CATALOG",i->menu("A=",j->menu("Store",k->{
            String addr=sheetAddress();
            if(sheet.get(addr).isEmpty())throw new IllegalArgumentException("Select a populated Spreadsheet cell");
            Complex value=sheet.displayedValue(addr);
            if(!value.finite()||value.im!=0)throw new IllegalArgumentException("Spreadsheet cell must be a real number");
            String[] vars={"A","B","C","D","E","F","x","y","z"};
            model.storeVariable(vars[k],value);
            menuParents.clear();stage=Stage.SHEET;
        },"A","B","C","D","E","F","x","y","z"),"Store"),"A=");
    }
    private String sheetDisplay(String address){
        Complex value=sheet.displayedValue(address);
        return model.enhanced()?fmt(value.re):model.format().format(model.physicalNumericValue(value));
    }
    private void sheetVariable(){
        String[] ids={"A","B","C","D","E","F","x","y","z"};
        String[] labels=java.util.Arrays.stream(ids).map(id->id+"= "+model.formatStoredVariable(id,new DisplayFormat())).toArray(String[]::new);
        menu("VARIABLE",i->menu(ids[i]+"=",j->{
            if(sheet.get(sheetAddress()).isBlank())throw new IllegalArgumentException("Select a populated cell");
            model.storeVariable(ids[i],sheet.displayedValue(sheetAddress()));
            stage=Stage.SHEET;menuParents.clear();menu=null;
        },"Store"),labels);
    }
    private void sheetKey(String key){
        if(key.equals("VARIABLE")&&!model.enhanced()){sheetVariable();return;}
        if(key.equals("CATALOG")){if(model.enhanced())sheetStoreCatalog();return;}
        if(key.equals("TOOLS")){spreadsheetTools();return;}
        if(arrows(key)){moveSheet(key);return;}
        if(selectKey(key)){if(model.enhanced()||key.equals("OK"))editSheetCell(null);return;}
        if(key.equals("DEL")){sheet.put(sheetAddress(),"");return;}
        if(key.equals("AC")){
            // Original cell deletion is DEL (or TOOLS > Delete All).
            // Do not invent a destructive confirmation on the idle sheet.
            if(!model.enhanced())return;
            menu("CLEAR "+sheetAddress()+"?",i->{
                if(i==1)sheet.put(sheetAddress(),"");stage=Stage.SHEET;
            },"Cancel","Clear selected cell");return;
        }
        // The original CW also accepts reference letters and scientific
        // function keys as the first key of a new constant or formula.
        if(!model.enhanced()){
            var edit=PhysicalFieldFraction.edit(model,"",0,key);
            if(edit!=null){editSheetCell(edit.source());formCaret=edit.caret();return;}
            String initial=editorToken(key);
            if(initial!=null&&!initial.isEmpty())editSheetCell(initial);
            return;
        }
        // Keep the Enhanced/legacy cell editor's original explicit entry rules.
        if(key.equals("(-)")||(!model.enhanced()&&model.shift()&&key.equals("−"))){
            if(model.shift())model.press("SHIFT");editSheetCell("-");return;
        }
        if(!model.enhanced()&&model.shift()&&key.equals("(")){
            model.press("SHIFT");editSheetCell("=");return;
        }
        if(key.length()==1&&(Character.isDigit(key.charAt(0))||".=".contains(key)))editSheetCell(key);
    }
    private void editSheetCell(String initial){
        String address=sheetAddress();
        form("SPREADSHEET • "+address,new String[]{"Cell value / formula"},
            new String[]{initial==null?sheet.get(address):initial},v->{
                sheet.put(address,v[0]);moveSheet("DOWN");stage=Stage.SHEET;return null;
            });
        formTyping=initial!=null;
    }
    private void beginSheetPaste(boolean cut){
        String from=sheetAddress();
        if(sheet.get(from).isEmpty()){notice="Select a nonempty source cell";stage=Stage.SHEET;return;}
        sheetPasteFrom=from;sheetPasteCut=cut;stage=Stage.SHEET_PICK;
    }
    private void spreadsheetTools(){
        menu("SPREADSHEET • TOOLS",i->{
            switch(i){
                case 0:case 1:{boolean asValue=i==1;
                    form(asValue?"Fill Value":"Fill Formula",new String[]{asValue?"Value":"Form","Range"},
                        new String[]{"",sheetAddress()+":"+sheetAddress()},v->{
                            String[] range=v[1].toUpperCase(Locale.ROOT).split(":",-1);
                            if(range.length!=2)throw new IllegalArgumentException("Enter A1:B3");
                            if(asValue)sheet.fillValue(v[0],range[0],range[1]);
                            else sheet.fillFormula(v[0],range[0],range[1]);
                            stage=Stage.SHEET;return null;
                        });break;
                }
                case 2:editSheetCell(null);break;
                case 3:result("AVAILABLE MEMORY",sheet.availableMemory()+" bytes");break;
                case 4:case 5:beginSheetPaste(i==4);break;
                case 6:menu("Delete All?",k->{if(k==1)sheet.clear();stage=Stage.SHEET;},"Cancel","Delete All");break;
                case 7:menu("Auto Calc",k->{sheet.setAutoCalc(k==0);stage=Stage.SHEET;},"On","Off");break;
                case 8:menu("Show Cell",k->{showSheetFormula=k==0;stage=Stage.SHEET;},"Formula","Value");break;
                case 9:sheet.recalculate();stage=Stage.SHEET;break;
            }
        },"Fill Formula","Fill Value","Edit Cell","Available Memory","Cut & Paste","Copy & Paste","Delete All","Auto Calc","Show Cell","Recalculate");
    }

    // INEQUALITY and RATIO: Android degree / sign menus and coefficient grids.
    private String inequalityBound(java.math.BigDecimal root,int degree,boolean exact){
        String fallback=model.format().format(model.physicalNumericValue(Complex.physicalDecimal(root,false)));
        if(!exact||degree!=2||model.format().mode()==DisplayFormat.Mode.FIX||model.format().mode()==DisplayFormat.Mode.SCI||
                root.signum()!=0&&root.abs().compareTo(new java.math.BigDecimal("1e-10"))<0)return fallback;
        var a=exactDecimal(grid.text(0,0));var b=exactDecimal(grid.text(0,1));var c=exactDecimal(grid.text(0,2));
        var roots=PolynomialMath.quadraticDecimal(a,b,c,false,provenRepeatedQuadratic()).roots();
        String sign=root.compareTo(roots[0].decimalValue())==0?"+":"-";
        String sa=coefficientSource(0,0),sb=coefficientSource(0,1),sc=coefficientSource(0,2);
        String expr="(-("+sb+")"+sign+"sqrt(("+sb+")^2-4*("+sa+")*("+sc+")))/(2*("+sa+"))";
        String shown=symbolicDisplay(expr,root.doubleValue(),model.mixedFractions());
        return shown!=null?shown:fallback;
    }
    private void inequality(){
        menu("INEQUALITY • DEGREE",i->inequalitySigns(i+2),"ax²+bx+c","ax³+bx²+cx+d","ax⁴+bx³+cx²+dx+e");
    }
    private void inequalitySigns(int degree){
        inequalityDegree=degree;
        String poly=degree==2?"ax²+bx+c":degree==3?"ax³+bx²+cx+d":"ax⁴+bx³+cx²+dx+e";
        menu("INEQUALITY • TYPE",i->{
            inequalitySignIndex=i;
            String sign=new String[]{">","<","≥","≤"}[i];
            String operator=new String[]{">","<",">=","<="}[i];
            String[] headings=new String[degree+1];for(int j=0;j<=degree;j++)headings[j]=""+(char)('a'+j);
            grid("INEQUALITY • COEFFICIENT "+sign+"0",new CalculatorGrid(1,headings),v->{
                String intervals;
                if(model.enhanced())intervals=CWMath.inequality(v[0].clone(),operator);
                else if(degree==2)intervals=CWMath.quadraticInequality(exactDecimal(grid.text(0,0)),exactDecimal(grid.text(0,1)),exactDecimal(grid.text(0,2)),operator,provenRepeatedQuadratic());
                else {
                    java.math.BigDecimal[] coefficients=new java.math.BigDecimal[degree+1];
                    for(int j=0;j<=degree;j++)coefficients[j]=exactDecimal(grid.text(0,j));
                    intervals=PhysicalPolynomialSolver.inequality(coefficients,operator);
                }
                boolean natural=model.naturalInput()&&model.naturalOutput();
                return new String[]{model.enhanced()?intervals:PhysicalInequalityDisplay.renderDecimal(intervals,natural,
                    bound->inequalityBound(bound,degree,natural))};
            });
        },poly+">0",poly+"<0",poly+"≥0",poly+"≤0");
    }
    private void ratio(){
        menu("RATIO",i->{
            CalculatorGrid g=new CalculatorGrid(1,"A","B",i==0?"D":"C");g.fillAll("1");
            grid("RATIO • COEFFICIENTS",g,v->{
                Complex answer;
                if(model.enhanced())answer=Complex.real(CWMath.ratio(v[0][0],v[0][1],v[0][2],i==0));
                else{
                    java.math.BigDecimal a=exactDecimal(g.text(0,0)),b=exactDecimal(g.text(0,1)),other=exactDecimal(g.text(0,2));
                    if(a.signum()==0||b.signum()==0||other.signum()==0)throw new IllegalArgumentException("Math ERROR: all ratio coefficients must be nonzero");
                    java.math.BigDecimal value=(i==0?a:b).multiply(other).divide(i==0?b:a,java.math.MathContext.DECIMAL128);
                    answer=model.physicalNumericValue(Complex.physicalDecimal(value,false));
                }
                String fallback=model.format().format(answer);
                String shown=model.naturalOutput()?CwCoefficientScreen.exactRatio(
                    g.text(0,0),g.text(0,1),g.text(0,2),i==0,model.mixedFractions(),fallback):fallback;
                resultScalars.put(0,answer);
                return new String[]{"X = "+shown};
            });
        },"A:B=X:D","A:B=C:X");
    }

    // DISTRIBUTION: original 7-choice ordering, List vs Variable, and DistributionList.
    private void distributionEntry(){
        distribution=null;
        menu("DISTRIBUTION",CwDistributionMenu.OPTIONS,i->{
            distributionKind=CwDistributionMenu.internalKind(i);
            if(CwDistributionMenu.isNormal(i))distributionVariables(distributionKind);
            else menu(CwDistributionMenu.OPTIONS[i],choice->{
                if(choice==0){distribution=model.enhanced()?new DistributionList(CwDistributionMenu.listKind(i)):DistributionList.physical(CwDistributionMenu.listKind(i),this::numericValue);stage=Stage.DIST_LIST;}
                else distributionVariables(distributionKind);
            },"List","Variable");
        });
    }
    private int intValue(String raw){
        return model.enhanced()?intValue(val(raw)):PhysicalDistributionMath.count(exactDecimal(raw));
    }
    private int intValue(double x){if(x<0||x>ProbabilityMath.MAX_DISCRETE_COUNT||x!=Math.rint(x))throw new IllegalArgumentException("Whole number 0–"+ProbabilityMath.MAX_DISCRETE_COUNT+" required");
        return (int)x;
    }
    private void distributionVariables(int kind){
        String[] names,defaults;
        switch(kind){
            case 0:names=new String[]{"x","μ","σ"};defaults=new String[]{"0","0","1"};break;
            case 1:names=new String[]{"Lower","Upper","μ","σ"};defaults=new String[]{"-1.96","1.96","0","1"};break;
            case 2:names=new String[]{"Area","μ","σ"};defaults=new String[]{"0.975","0","1"};break;
            case 3:case 4:names=new String[]{"x","N","p"};defaults=new String[]{"2","5","0.5"};break;
            default:names=new String[]{"x","λ"};defaults=new String[]{"2","3"};break;
        }
        String[] vals=defaults.clone();
        for(int i=0;i<names.length;i++)vals[i]=distributionParametersMemory.getOrDefault(names[i],defaults[i]);
        final String[] labels={"Normal PD","Normal CD","Inverse Normal","Binomial PD","Binomial CD","Poisson PD","Poisson CD"};
        form(labels[kind],names,vals,v->{
            if(!model.enhanced()){
                java.math.BigDecimal[] d=Arrays.stream(v).map(this::exactDecimal).toArray(java.math.BigDecimal[]::new);
                Complex result;
                switch(kind){
                    case 0:result=Complex.real(PhysicalDistributionMath.normalPdf(d[0],d[1],d[2]));break;
                    case 1:result=Complex.real(PhysicalDistributionMath.normalCdf(d[0],d[1],d[2],d[3]));break;
                    case 2:result=PhysicalDistributionMath.inverseNormal(d[0],d[1],d[2]);break;
                    case 3:case 4:result=Complex.real(PhysicalDistributionMath.binomial(PhysicalDistributionMath.count(d[1]),PhysicalDistributionMath.count(d[0]),d[2],kind==4));break;
                    case 5:result=Complex.real(ProbabilityMath.poisson(PhysicalDistributionMath.count(d[0]),d[1].doubleValue()));break;
                    default:result=Complex.real(ProbabilityMath.poissonCdf(PhysicalDistributionMath.count(d[0]),d[1].doubleValue()));
                }
                result=model.physicalNumericValue(result);
                if(!result.finite())throw new IllegalArgumentException("Distribution calculation out of range");
                for(int j=0;j<names.length;j++)distributionParametersMemory.put(names[j],PhysicalDistributionMath.editable(Complex.physicalDecimal(d[j],false)));
                model.acceptModeComplex(result);nextFormScalar=result;
                return new String[]{(kind==2?"xInv = ":"P = ")+model.format().format(result)};
            }
            double[] parameters=Arrays.stream(v).mapToDouble(this::val).toArray();
            double ans;
            switch(kind){
                case 0:ans=CWMath.normalPdf(parameters[0],parameters[1],parameters[2]);break;
                case 1:ans=CWMath.normalCdf(parameters[0],parameters[1],parameters[2],parameters[3]);break;
                case 2:ans=CWMath.inverseNormal(parameters[0],parameters[1],parameters[2]);break;
                case 3:ans=ProbabilityMath.binomial(intValue(parameters[1]),intValue(parameters[0]),parameters[2]);break;
                case 4:ans=ProbabilityMath.binomialCdf(intValue(parameters[1]),intValue(parameters[0]),parameters[2]);break;
                case 5:ans=ProbabilityMath.poisson(intValue(parameters[0]),parameters[1]);break;
                default:ans=ProbabilityMath.poissonCdf(intValue(parameters[0]),parameters[1]);
            }
            if(!Double.isFinite(ans))throw new IllegalArgumentException("Distribution calculation out of range");
            if(!model.enhanced())ans=model.physicalNumericValue(Complex.real(ans)).re;
            for(int j=0;j<names.length;j++)distributionParametersMemory.put(names[j],model.enhanced()?v[j]:editableNumber(parameters[j]));
            model.acceptModeScalar(ans);nextFormScalar=Complex.real(ans);
            return new String[]{(kind==2?"xInv = ":"P = ")+fmt(ans)};
        });
        formRequiresExecuteRow=true; // Android parameter sheet ends with Execute.
    }
    private void distributionKey(String key){
        if("VARIABLE".equals(key)&&cw()&&!model.enhanced()){
            if(distribution.typing())recallEditorVariable();else structuredVariables(distribution::selectedComplex);
            return;
        }
        if(!model.enhanced()&&"CATALOG".equals(key)&&distribution.column()==0){
            openScalarEditorCatalog(Stage.DIST_LIST);return;
        }
        if(!model.enhanced()&&distribution.column()==0){
            String before=distribution.typing()?distribution.inputAt(distribution.row()):"";
            var edit=PhysicalFieldFraction.edit(model,before,distribution.caret(),key);
            if(edit!=null){distribution.replaceDraft(edit.source(),edit.caret());return;}
        }
        if(key.equals("TOOLS")){
            menu("DISTRIBUTION • TOOLS",i->menu("DISTRIBUTION • Edit",j->{
                if(j==0)distribution.insertRow();else distribution.deleteAll();
                stage=Stage.DIST_LIST;
            },"Insert Row","Delete All"),"Edit");return;
        }
        if(key.equals("CATALOG")&&model.enhanced()){
            distribution.commit();
            String[] vars={"A","B","C","D","E","F","x","y","z"};
            String[] choices=new String[vars.length];
            for(int i=0;i<vars.length;i++)choices[i]=vars[i]+"=";
            menu("DISTRIBUTION • CATALOG",choices,i->{
                final String target=vars[i];
                menu(target+"=",j->{
                    model.storeVariable(target,distribution.selectedComplex());
                    stage=Stage.DIST_LIST;
                },"Store");
            });return;
        }
        if(arrows(key)){distribution.move(key);return;}
        if(selectKey(key)){
            if(distribution.calculated()||!distribution.exe())distributionParameters();return;
        }
        if(key.equals("DEL")){
            if(distribution.typing())distribution.backspace();else distribution.deleteRow();
            return;
        }
        if(key.equals("AC")){distributionEntry();return;}
        String t=editorToken(key);if(t!=null)distribution.insert(t);
    }
    private void distributionParameters(){
        boolean bin=distribution.binomial();
        String[] labels=bin?new String[]{"N","p"}:new String[]{"λ"};
        String[] defaults=bin?new String[]{Integer.toString(distribution.trials()),editableNumber(distribution.successProbability())}:
                                new String[]{editableNumber(distribution.mean())};
        for(int i=0;i<labels.length;i++)defaults[i]=distributionParametersMemory.getOrDefault(labels[i],defaults[i]);
        String listTitle=bin?(distribution.kind==DistributionList.Kind.BINOMIAL_PD?"Binomial PD":"Binomial CD"):
            (distribution.kind==DistributionList.Kind.POISSON_PD?"Poisson PD":"Poisson CD");
        form(listTitle,labels,defaults,v->{
            if(!model.enhanced()){
                var d=Arrays.stream(v).map(this::exactDecimal).toArray(java.math.BigDecimal[]::new);
                if(bin)distribution.calculateBinomial(PhysicalDistributionMath.count(d[0]),d[1],model.format());
                else distribution.calculatePoisson(d[0].doubleValue(),model.format());
                for(int i=0;i<labels.length;i++)distributionParametersMemory.put(labels[i],PhysicalDistributionMath.editable(Complex.physicalDecimal(d[i],false)));
            }else{
                double[] parameters=Arrays.stream(v).mapToDouble(this::val).toArray();
                if(bin)distribution.calculateBinomial(intValue(parameters[0]),parameters[1],model.format());
                else distribution.calculatePoisson(parameters[0],model.format());
                for(int i=0;i<labels.length;i++)distributionParametersMemory.put(labels[i],v[i]);
            }
            stage=Stage.DIST_LIST;return null;
        });
        formRequiresExecuteRow=true;
    }

    // MATH BOX: follow the Android result-type, attempt-confirm and fixed-seed
    // navigation. The actual list/frequency pages use the shared MathBoxTable.
    private void mathBox(){
        if(!model.enhanced()){menuParents.clear();menu=null;}
        menu("CW • MATH BOX",i->{dice=i==0;units=1;trials=5;sameResult=0;mathBoxSettings();},
                "Dice Roll","Coin Toss");
    }
    private void mathBoxSettings(){
        if(!model.enhanced()){menuParents.clear();menu=null;}
        menu(dice?"Dice Roll":"Coin Toss",i->{
            if(i==0)menu(dice?"Dice":"Coins",j->{units=j+1;mathBoxSettings();},
                    dice?"1 Die":"1 Coin",dice?"2 Dice":"2 Coins",dice?"3 Dice":"3 Coins");
            else if(i==1)mathBoxAttempts(trials);
            else if(i==2)menu("Same Result",j->{sameResult=j;mathBoxSettings();},"Off","#1","#2","#3");
            else{
                Random source=sameResult==0?new Random():new Random(0x991C001L+0x5DEECE66DL*sameResult);
                simulation=CWMath.simulate(dice,units,trials,source);
                menu("CW • RESULT TYPE",j->{
                    if(j==1&&dice&&units==2)menu("CW • RELATIVE FREQ",k->showSimulation(
                        k==1?MathBoxTable.View.FREQUENCY_DIFF:MathBoxTable.View.FREQUENCY_SUM),"Sum","Difference");
                    else showSimulation(j==0?MathBoxTable.View.LIST:MathBoxTable.View.FREQUENCY_SUM);
                },"List","Relative Freq");
                mathBoxResultTypes=menu;
            }
        },(dice?"Dice  ":"Coins  ")+units,"Attempts  "+trials,
          "Same Result  "+(sameResult==0?"Off":"#"+sameResult),"Execute");
    }
    private void mathBoxAttempts(int initial){
        form("MATH BOX • Attempts",new String[]{"Attempts (1–250)"},new String[]{Integer.toString(initial)},v->{
            int n=intValue(v[0]);if(n<1||n>250)throw new IllegalArgumentException("Attempts 1–250");
            attemptDraft=n;
            menu("Attempts",j->{trials=n;mathBoxSettings();},"Confirm");return null;
        });
        if(!model.enhanced())formBack=this::mathBoxSettings;
    }
    private void showSimulation(MathBoxTable.View view){
        if(simulation==null)throw new IllegalStateException("Run simulation first");
        mathBoxTable=new MathBoxTable(simulation,view,!model.enhanced());stage=Stage.MATHBOX_TABLE;
    }

    /** Render cells like Android CalculatorSkin, without flattening them into prose. */
    private String undefinedTableNotice(){
        if(!cw()||model.enhanced()||numberTable==null||!numberTable.value(numberTable.row(),numberTable.col()).isEmpty())return "";
        boolean f=tableType!=NumberTable.G_ONLY&&(fFunction==null||fFunction.isBlank());
        boolean g=tableType!=NumberTable.F_ONLY&&(gFunction==null||gFunction.isBlank());
        return f&&g?"f(x)/g(x):None":f?"f(x):None":g?"g(x):None":"";
    }
    private String sheetDisplaySelection(){
        String raw=sheet.get(sheetAddress());
        if(raw.isEmpty()||showSheetFormula&&raw.startsWith("="))return raw;
        try{return sheetDisplay(sheetAddress());}catch(RuntimeException ex){return "ERROR";}
    }
    private String registerDisplayCell(int row,int col){
        String source=grid.text(row,col);
        if(!physicalRegisterMode()||!gridSaveOnBack||source.isBlank())return source;
        try{return model.format().format(numericValue(source));}
        catch(RuntimeException ignored){return source;}
    }
    HardwareModeSession.GridData tableView(){
        switch(displayStage()){
            case MATRIX_RESULT:{
                if(matrixLcd==null)return null;
                int nr=matrixLcd.rows(),nc=matrixLcd.columns();
                String[] headings=new String[nc];String[][] cells=new String[nr][nc];
                for(int c=0;c<nc;c++)headings[c]="C"+(c+1);
                for(int r=0;r<nr;r++)for(int c=0;c<nc;c++)
                    cells[r][c]=MatrixLcdResult.numericPreview(matrixLcd.value(r,c),9);
                return new HardwareModeSession.GridData(vectorAnswer?"Vector":"Matrix",vectorAnswer?"VctAns":"MatAns",headings,cells,0,0,
                    matrixLcd.row(),matrixLcd.column(),matrixLcd.selectedValue());
            }
            case TABLE:{
                if(numberTable==null)return null;
                int count=tableViewport();
                int first=tableFirstRow(count),n=Math.min(count,numberTable.rows()-first);
                String[] headings=new String[numberTable.columns()];
                for(int c=0;c<headings.length;c++)headings[c]=numberTable.header(c);
                String[][] data=new String[n][headings.length];
                for(int r=0;r<n;r++)for(int c=0;c<headings.length;c++){
                    int at=first+r;
                    data[r][c]=at==numberTable.row()&&c==numberTable.col()&&tableTyping?
                        visibleTableDraft():displayTableCell(at,c);
                }
                String selected=inlineTable()?inlineDraft():tableTyping?visibleTableDraft():displayTableCell(numberTable.row(),numberTable.col());
                if(selected.isEmpty())selected=undefinedTableNotice();
                return new HardwareModeSession.GridData("Table",cw()?"CW TABLE":"ES TABLE",headings,data,first,0,
                    numberTable.row(),numberTable.col(),selected);
            }
            case GRID:{
                if(grid==null)return null;
                int ncol=model.profile()==DesktopModel.Profile.CW&&CwCoefficientScreen.expressionGrid(gridTitle)?grid.columns:Math.min(4,grid.columns),colFirst=grid.firstVisibleColumn(ncol);
                int rowFirst=Math.max(0,Math.min(grid.row()-1,Math.max(0,grid.rows-4)));
                int nrow=Math.min(4,grid.rows-rowFirst);
                String[] headings=new String[ncol];
                String[][] data=new String[nrow][ncol];
                for(int c=0;c<ncol;c++)headings[c]=grid.heading(colFirst+c);
                for(int r=0;r<nrow;r++)for(int c=0;c<ncol;c++)data[r][c]=grid.row()==rowFirst+r&&grid.column()==colFirst+c&&grid.editing()?grid.draftTextWithCaret():registerDisplayCell(rowFirst+r,colFirst+c);
                String kind=cw()&&CwCoefficientScreen.ratio(gridTitle)?"Ratio":
                    cw()&&CwCoefficientScreen.expressionGrid(gridTitle)?"Equation":
                    gridTitle.contains("MATRIX")?"Matrix":gridTitle.contains("VECTOR")?"Vector":"Coefficient";
                return new HardwareModeSession.GridData(kind,gridTitle,headings,data,rowFirst,colFirst,
                    grid.row(),grid.column(),grid.editing()?grid.draftTextWithCaret():registerDisplayCell(grid.row(),grid.column()));
            }
            case SHEET:case SHEET_PICK:case SHEET_GRAB:{
                int firstCol=sheetFirstColumn();
                int firstRow=sheetFirstRow();
                String[] headings=new String[4];String[][] data=new String[4][4];
                for(int c=0;c<4;c++)headings[c]=String.valueOf("ABCDE".charAt(firstCol+c));
                for(int r=0;r<4;r++)for(int c=0;c<4;c++){
                    String cell="ABCDE".charAt(firstCol+c)+Integer.toString(firstRow+r+1);
                    String value=sheet.get(cell);
                    if(!value.isEmpty()){
                        try{value=sheetDisplay(cell);}catch(RuntimeException error){value="ERROR";}
                    }
                    data[r][c]=value;
                }
                return new HardwareModeSession.GridData("Spreadsheet",headings,data,firstRow,firstCol,
                    sheetRow,sheetCol,inlineSheet()?inlineDraft():sheetDisplaySelection());
            }
            case DIST_LIST:{
                if(distribution==null)return null;
                int first=distribution.firstVisibleRow(),n=Math.min(4,distribution.rows()-first);
                String[][] data=new String[n][2];
                for(int r=0;r<n;r++){
                    data[r][0]=distribution.row()==first+r&&distribution.typing()?distribution.draftDisplay():distribution.inputAt(first+r);
                    data[r][1]=distribution.probabilityAt(first+r);
                }
                String selected=distribution.column()==0?(distribution.typing()?distribution.draftDisplay():distribution.inputAt(distribution.row())):
                    distribution.probabilityAt(distribution.row());
                return new HardwareModeSession.GridData("Distribution",distribution.title(),new String[]{"x","P"},data,first,0,
                    distribution.row(),distribution.column(),selected);
            }
            case MATHBOX_TABLE:{
                if(mathBoxTable==null)return null;
                int firstCol=model.enhanced()?mathBoxTable.firstVisibleColumn(4):0,firstRow=mathBoxTable.firstVisibleRow(4);
                int ncol=model.enhanced()?Math.min(4,mathBoxTable.columns()-firstCol):mathBoxTable.columns();
                int nrow=Math.min(4,mathBoxTable.rows()-firstRow);
                String[] headings=new String[ncol];String[][] data=new String[nrow][ncol];
                for(int c=0;c<ncol;c++)headings[c]=mathBoxTable.heading(firstCol+c);
                for(int r=0;r<nrow;r++)for(int c=0;c<ncol;c++)data[r][c]=mathBoxTable.value(firstRow+r,firstCol+c);
                return new HardwareModeSession.GridData("Math Box",mathBoxTable.view.name()+":"+(mathBoxTable.source.dice?"DICE":"COIN")+":"+mathBoxTable.source.units+":"+mathBoxTable.source.trials,headings,data,firstRow,firstCol,
                    mathBoxTable.row(),mathBoxTable.column(),mathBoxTable.value(mathBoxTable.row(),mathBoxTable.column()));
            }
            default:return null;
        }
    }
    boolean[] menuChildren(){
        if(stage!=Stage.MENU||menu==null)return new boolean[0];
        boolean[] children=new boolean[menu.entries.length];
        for(int i=0;i<children.length;i++)children[i]=cw()&&canOpenWithRight(menu.title,i);
        return children;
    }

    HardwareModeSession.View view(){
        if(!registerError.isEmpty())return new HardwareModeSession.View(registerError,new String[]{registerError},-1,0,"register-error");
        String title=mode,footer="▲▼ move  EXE select  BACK return";
        List<String> lines=new ArrayList<>();int selected=-1;
        switch(stage){
            case MENU:
                title=menu.title;lines.addAll(Arrays.asList(menu.entries));selected=menu.selected;break;
            case FORM:
                title=formTitle;
                for(int i=0;i<formNames.length;i++){
                    String value=formValues[i];int cursor=Math.max(0,Math.min(value.length(),formCaret));
                    if(i==formIndex&&(!physicalSheetFillForm()&&!physicalDistributionForm()&&(model.enhanced()||!formTitle.equals("SOLVER • Initial Value"))||formTyping||i==0&&value.isEmpty()))value=value.substring(0,cursor)+"▏"+value.substring(cursor);
                    lines.add(!cw()&&formTitle.equals("ES • TABLE")&&formNames[i].equals("f(x)")?
                        "f(X)="+value:formNames[i]+": "+value);
                }
                if(formRequiresExecuteRow){String action=physicalSheetFillForm()?"Confirm":"Execute";lines.add(formIndex==formValues.length?"["+action+"]":action);}
                selected=formIndex;footer="▲▼ field  EXE next/execute  DEL edit";break;
            case GRID:
                title=gridTitle;
                StringBuilder head=new StringBuilder(" ");
                int colStart=grid.firstVisibleColumn(Math.min(4,grid.columns));
                for(int c=colStart;c<Math.min(grid.columns,colStart+4);c++)head.append(' ').append(grid.heading(c));
                lines.add(head.toString());
                for(int r=0;r<grid.rows;r++){
                    StringBuilder line=new StringBuilder(Integer.toString(r+1));
                    for(int c=colStart;c<Math.min(grid.columns,colStart+4);c++){
                        String value=grid.text(r,c);
                        line.append(' ').append(grid.row()==r&&grid.column()==c?"["+value+"]":value);
                    }
                    lines.add(line.toString());
                    if(r==grid.row())selected=r+1;
                }
                footer="EXE saves cell  ▲▼◀▶ move";break;
            case TABLE:
                title=(cw()?"CW":"ES")+" • TABLE";
                StringBuilder h=new StringBuilder("#");for(int c=0;c<numberTable.columns();c++)h.append("  ").append(numberTable.header(c));
                lines.add(h.toString());
                int capacity=tableViewport();
                int start=tableFirstRow(capacity);
                for(int r=start;r<Math.min(numberTable.rows(),start+capacity);r++){
                    StringBuilder line=new StringBuilder(Integer.toString(r+1));
                    for(int c=0;c<numberTable.columns();c++){
                        String v=numberTable.row()==r&&numberTable.col()==c&&tableTyping?tableEditing:displayTableCell(r,c);
                        line.append("  ").append(numberTable.row()==r&&numberTable.col()==c?"["+v+"]":v);
                    }
                    lines.add(line.toString());if(r==numberTable.row())selected=lines.size()-1;
                }
                footer=cw()?"TOOLS range/type/edit  EXE x-cell":"▲▼ scroll read-only table";
                if(!undefinedTableNotice().isEmpty())footer=undefinedTableNotice();break;
            case SHEET:
            case SHEET_PICK:
            case SHEET_GRAB:
                title="SPREADSHEET • "+sheetAddress()+"   "+sheet.used()+"/170";
                lines.add("      A       B       C       D       E");
                for(int r=sheetFirstRow();r<Math.min(SheetMath.ROWS,sheetFirstRow()+4);r++){
                    StringBuilder line=new StringBuilder(Integer.toString(r+1));
                    for(int c=0;c<SheetMath.COLS;c++){
                        String addr="ABCDE".charAt(c)+Integer.toString(r+1);
                        String v=sheet.get(addr);
                        if(!v.isEmpty()&&!showSheetFormula){try{v=sheetDisplay(addr);}catch(RuntimeException ex){v="ERROR";}}
                        if(v.length()>7)v=v.substring(0,6)+"…";
                        line.append("  ").append(r==sheetRow&&c==sheetCol?"["+v+"]":v.isEmpty()?"·":v);
                    }
                    lines.add(line.toString());if(r==sheetRow)selected=lines.size()-1;
                }
                footer=stage==Stage.SHEET_PICK?
                    (sheetPasteCut?"Cut ":"Copy ")+sheetPasteFrom+" • EXE paste  BACK cancel":
                    stage==Stage.SHEET_GRAB?"Grab • Set:[OK]  BACK cancel":
                    "EXE edit  TOOLS spreadsheet options";break;
            case DIST_LIST:
                title="DISTRIBUTION • "+distribution.title();
                lines.add("#   x      P");
                for(int r=distribution.firstVisibleRow();r<Math.min(distribution.rows(),distribution.firstVisibleRow()+4);r++){
                    lines.add((r+1)+"  "+(distribution.row()==r?"[":"")+distribution.inputAt(r)+
                            (distribution.row()==r?"]":"")+"  "+distribution.probabilityAt(r));
                    if(r==distribution.row())selected=lines.size()-1;
                }
                footer="EXE input/params  TOOLS edit";break;
            case MATHBOX_TABLE:
                title="MATH BOX • "+mathBoxTable.view;
                int left=mathBoxTable.firstVisibleColumn(4);
                StringBuilder headings=new StringBuilder();
                for(int c=left;c<Math.min(mathBoxTable.columns(),left+4);c++)headings.append(mathBoxTable.heading(c)).append("  ");
                lines.add(headings.toString());
                for(int r=mathBoxTable.firstVisibleRow(4);r<Math.min(mathBoxTable.rows(),mathBoxTable.firstVisibleRow(4)+4);r++){
                    StringBuilder line=new StringBuilder();
                    for(int c=left;c<Math.min(mathBoxTable.columns(),left+4);c++){
                        String v=mathBoxTable.value(r,c);
                        line.append(r==mathBoxTable.row()&&c==mathBoxTable.column()?"["+v+"]":v).append("  ");
                    }
                    lines.add(line.toString());if(r==mathBoxTable.row())selected=lines.size()-1;
                }
                footer="▲▼◀▶ browse simulation  BACK result type";break;
            case MATRIX_RESULT:
                String label=vectorAnswer?"VctAns":"MatAns";
                title=cw()?"CW • "+label:label;
                for(int r=0;r<matrixLcd.rows();r++){
                    StringBuilder row=new StringBuilder("[ ");
                    for(int c=0;c<matrixLcd.columns();c++){
                        if(c>0)row.append(" , ");
                        String cell=MatrixLcdResult.numericPreview(matrixLcd.value(r,c),8);
                        row.append(matrixLcd.row()==r&&matrixLcd.column()==c?"{"+cell+"}":cell);
                    }
                    lines.add(row.append(" ]").toString());
                }
                selected=matrixLcd.row();footer="▲▼◀▶ select  EXE full cell  TOOLS copy MatAns";break;
            case FORM_ERROR:
                title="INPUT ERROR";lines.add(formError);selected=-1;
                footer="BACK edit parameters";break;
            case RESULT:
                title=previousTitle.isEmpty()?mode+" • Result":previousTitle;
                // Android CalculatorSkin paints only the currently selected
                // result page. Previously this desktop view rendered *every*
                // polynomial root at once, even while EXE advanced page state.
                if(pages.length>0){
                    String[] visible=pages[Math.max(0,Math.min(page,pages.length-1))].split("\n",-1);
                    lines.addAll(Arrays.asList(visible));
                }
                selected=-1;
                footer=(page+1)+" / "+pages.length+"  ↑↓/EXE next • BACK edit";break;
            case VECTOR_HINT:
                title=mode.toUpperCase(Locale.ROOT);
                lines.add("Press VARIABLE to define a "+(mode.equals("Matrix")?"matrix":"vector"));
                lines.add("TOOLS / VARIABLE opens registers");break;
            case EXPRESSION:
                if(isBaseN()){
                    title="BASE-N • "+physicalBase.indicator();
                    lines.add(physicalBase.displayExpression());lines.add(baseError?"Math ERROR":physicalBase.answer());
                }else{
                    title=mode.toUpperCase(Locale.ROOT);
                    if(physicalRegisterMode()){
                        int caret=Math.max(0,Math.min(registerCaret,expr.length()));
                        lines.add(expr.substring(0,caret)+"│"+expr.substring(caret));lines.add("0");
                    }else{lines.add("");lines.add("");}
                }
                selected=-1;footer=isBaseN()?(baseError?"base-error":!physicalBase.showingResult()?"base-edit":!baseHasResult&&physicalBase.expression().isEmpty()?"base-idle":"base-result"):"";break;
        }
        if(!notice.isEmpty())footer=notice;
        int offset=horizontalOffset;
        if(stage==Stage.FORM&&physicalDistributionForm()){
            if(formIndex<distributionFormFirst)distributionFormFirst=formIndex;
            else if(formIndex>=distributionFormFirst+3)distributionFormFirst=formIndex-2;
            distributionFormFirst=Math.max(0,Math.min(distributionFormFirst,Math.max(0,lines.size()-3)));
            offset=distributionFormFirst;
        }
        return new HardwareModeSession.View(title,lines.toArray(new String[0]),selected,offset,footer);
    }
}
