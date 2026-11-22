package com.novacalc.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.novacalc.app.math.BaseNMath;
import com.novacalc.app.math.BaseNCalculator;
import com.novacalc.app.math.BaseNPhysical;
import com.novacalc.app.math.NumberTable;
import com.novacalc.app.math.PhysicalInputOutput;
import com.novacalc.app.math.TableRange;
import com.novacalc.app.math.TableDisplayOptions;
import com.novacalc.app.math.EngineeringSymbols;
import com.novacalc.app.math.DisplayFormat;
import com.novacalc.app.math.DistributionList;
import com.novacalc.app.math.CwDistributionMenu;
import com.novacalc.app.math.CwResetPolicy;
import com.novacalc.app.math.ExactQuadratic;
import com.novacalc.app.math.SavedValues;
import com.novacalc.app.math.CalculusMath;
import com.novacalc.app.math.CWMath;
import com.novacalc.app.math.CwCoefficientScreen;
import com.novacalc.app.math.CombinatoricsNotation;
import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.MathBoxTable;
import com.novacalc.app.math.SheetMath;
import com.novacalc.app.math.Complex;
import com.novacalc.app.math.EquationMath;
import com.novacalc.app.math.EquationSolver;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.MatrixMath;
import com.novacalc.app.math.PolynomialMath;
import com.novacalc.app.math.PolynomialResultSequence;
import com.novacalc.app.math.ProbabilityMath;
import com.novacalc.app.math.StatisticsMath;
import com.novacalc.app.math.StatisticsTable;
import com.novacalc.app.math.StatisticsExpressions;
import com.novacalc.app.math.StatisticsResultLayout;
import com.novacalc.app.math.NaturalMathEditor;
import com.novacalc.app.math.MathIODocument;
import com.novacalc.app.math.MathIOEvaluator;
import com.novacalc.app.math.MathIOEditingSession;
import com.novacalc.app.math.MathTemplateTree;
import com.novacalc.app.math.MathIOErrorMap;
import com.novacalc.app.math.SymbolicMath;
import com.novacalc.app.math.PhysicalMenus;
import com.novacalc.app.math.ArcMathQr;
import com.novacalc.app.math.AdvancedQrTransfer;
import com.novacalc.app.math.CasioClassWizLink;
import com.novacalc.app.ui.ArcMathQrView;
import com.novacalc.app.math.FractionMath;
import com.novacalc.app.math.ExpressionUndo;
import com.novacalc.app.math.ScientificConstants;
import com.novacalc.app.math.UnitConversions;
import com.novacalc.app.math.VectorMath;
import com.novacalc.app.math.GraphMath;
import com.novacalc.app.math.AdvancedPlotRecipes;
import com.novacalc.app.math.AdvancedGraphGallery;
import com.novacalc.app.math.AdvancedPhasePortrait;
import com.novacalc.app.ui.AdvancedPhaseCanvas;
import com.novacalc.app.math.AdvancedSymbolicPlot;
import com.novacalc.app.math.AdvancedMathWorkbench;
import com.novacalc.app.math.AdvancedAnalysisLab;
import com.novacalc.app.math.AdvancedWorkspaceHistory;
import com.novacalc.app.math.AdvancedMultipleRegression;
import com.novacalc.app.math.AdvancedRationalLimits;
import com.novacalc.app.math.AdvancedProjectCatalog;
import com.novacalc.app.math.AdvancedGraphTableInspector;
import com.novacalc.app.ui.AdvancedSplitGraphCanvas;
import com.novacalc.app.math.AdvancedParameterSweep;
import com.novacalc.app.math.AdvancedGraphExplorer;
import com.novacalc.app.math.AdvancedNumericalSolver;
import com.novacalc.app.math.AdvancedSurface3D;
import com.novacalc.app.math.AdvancedSurfaceProject;
import com.novacalc.app.math.AdvancedGraphTableBridge;
import com.novacalc.app.ui.AdvancedSurfaceCanvas;
import com.novacalc.app.math.AdvancedPolynomialCas;
import com.novacalc.app.math.AdvancedSymbolicDerivative;
import com.novacalc.app.math.AdvancedGeometryScene;
import com.novacalc.app.math.AdvancedGeometryConstraints;
import com.novacalc.app.math.AdvancedPersistentConstraints;
import com.novacalc.app.math.AdvancedMathScript;
import com.novacalc.app.math.AdvancedLinkedWorkbook;
import com.novacalc.app.math.AdvancedWorkspaceArchive;
import com.novacalc.app.math.AdvancedSensitivityLab;
import com.novacalc.app.math.AdvancedCorrelatedUncertainty;
import com.novacalc.app.math.AdvancedMultivariableCalculus;
import com.novacalc.app.math.AdvancedNumericalLinearAlgebra;
import com.novacalc.app.math.AdvancedUncertaintyDistribution;
import com.novacalc.app.math.AdvancedSnapshotFingerprint;
import com.novacalc.app.ui.AdvancedUncertaintyCanvas;
import com.novacalc.app.math.AdvancedResultShelf;
import com.novacalc.app.ui.AdvancedGeometryCanvas;
import com.novacalc.app.ui.AdvancedSpreadsheetCanvas;
import com.novacalc.app.math.EnhancedGraphWorkspace;
import com.novacalc.app.math.EnhancedGraphTable;
import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.ui.CommercialCalculatorScreen;
import com.novacalc.app.math.PhysicalKeyMap;
import com.novacalc.app.math.SexagesimalMath;
import com.novacalc.app.math.CatalogModel;
import com.novacalc.app.math.CwFormatMenu;
import com.novacalc.app.math.PhysicalSexagesimalDisplay;
import com.novacalc.app.math.CalculatorGrid;
import com.novacalc.app.math.MatrixExpression;
import com.novacalc.app.math.VectorExpression;
import com.novacalc.app.math.CwCatalogData;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.ui.FeedbackButton;
import com.novacalc.app.ui.PracticalToolsPanel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.IntConsumer;
import java.util.function.Function;

/** Fully offline, Java/Android SDK only. No proprietary calculator assets. */
public final class MainActivity extends Activity {
    private static final String CRASH_TAG="ArcMathCrash";
    private CalculatorSkin skin;
    private final StringBuilder expr=new StringBuilder();
    private final MathIOEditingSession mathIO=new MathIOEditingSession();
    private final Map<String,Complex> vars=new HashMap<>();
    private final Map<String,double[][]> matrices=new HashMap<>();
    private final Map<String,double[]> vectors=new HashMap<>();
    private final DisplayFormat display=new DisplayFormat();
    private final ExpressionUndo editUndo=new ExpressionUndo();
    private final SheetMath sheet=new SheetMath();
    private BaseNCalculator physicalBase;
    private DistributionList activeDistribution;
    private boolean cwProfile=false;
    /** Physical ES/CW, Enhanced and two independent commercial top-level profiles. */
    private CalculatorProfile calculatorProfile=CalculatorProfile.ES;
    private boolean enhancedProfile=false;
    // Enhanced-only session. Deliberately not part of physical ES/CW state.
    private EnhancedGraphWorkspace enhancedGraph;
    // Dedicated Advanced laboratories. Never shared with the four hardware-fidelity profiles.
    private AdvancedGeometryScene advancedGeometry;
    private AdvancedPersistentConstraints advancedConstraints;
    private AdvancedGeometryCanvas advancedGeometryView;
    private AdvancedLinkedWorkbook advancedLinkedNotebook;
    private final AdvancedResultShelf advancedResults=new AdvancedResultShelf();
    private String advancedBeforeImport;
    private static final String ADVANCED_UNIFIED_PREF="advancedUnifiedWorkspaceAWS1";
    private static final String ADVANCED_PREIMPORT_PREF="advancedPreImportBackupV42130";
    private static final String ADVANCED_HISTORY_PREF="advancedWorkspaceHistoryAWH1";
    private static final String ADVANCED_PROJECTS_PREF="advancedNamedProjectsAPC1";
    private AdvancedProjectCatalog advancedProjects;
    private AdvancedWorkspaceHistory advancedCheckpointHistory;
    private static final String ADVANCED_GEOMETRY_PREF="advancedGeometryAGG1";
    private static final String ADVANCED_CONSTRAINTS_PREF="advancedGeometryConstraintsAGCP1";
    private static final String ADVANCED_LINKED_PREF="advancedLinkedALW1";
    private static final String ADVANCED_SCRIPT_PREF="advancedMathProgramV1";
    /** In-memory rollback for an explicit Advanced graph replacement (never physical). */
    private String advancedPreviousGraph;
    private static final String ADVANCED_SESSION_KEY="advancedStudioRecoveryV1";
    private CommercialCalculatorScreen commercialScreen;
    private final CommercialCalculator commercialDJ=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
    private final CommercialCalculator commercialMJ=new CommercialCalculator(CommercialCalculator.Model.MJ_12D);
    private int enhancedGraphSelected=0;
    /** FORMAT only applies to a successfully computed result, not a draft input or HOME label. */
    private boolean formatResultReady=false;
    // FORMAT changes only the visible result. BACK restores the original
    // calculation output without recalculating or altering Ans.
    private boolean cwFormatConverted=false;
    private String cwFormatOriginalOutput=null;
    /** True only after a successful scalar EXE/equals operation. */
    private boolean postResultReady=false;
    private String fFunction="x", gFunction="x^2";
    // cw TABLE state is intentionally separate from ES's read-only generated table.
    private NumberTable activeNumberTable;
    private int tableType=NumberTable.BOTH;
    private double tableStart=1,tableEnd=5,tableStep=1;
    private int tableVisibleRows=TableDisplayOptions.AUTO;
    private int tableExtendedLimit=0;
    private int alternateLabelSize=2; // 0 compact, 1 readable, 2 large (default)
    private int lcdFontChoice=1; // 0 normal, 1 larger, 2 largest
    private int displayContrast=5;
    private int autoPowerOffMinutes=10;
    private int cwQrVersion=11; // original CW System Settings default
    private boolean engineerSymbolEnabled=false;
    private boolean smallLineFont=false;
    private long lastInteractionMs=android.os.SystemClock.elapsedRealtime();
    private final Runnable autoOffCheck=new Runnable(){
        @Override public void run(){
            if(skin==null)return;
            if(powered&&android.os.SystemClock.elapsedRealtime()-lastInteractionMs>=
                    autoPowerOffMinutes*60_000L){powerOff();}
            skin.postDelayed(this,60_000L);
        }
    };

    private double statMean=Double.NaN,statSd=Double.NaN;
    private StatisticsTable statTable;
    private String selectedStatRegression="LINEAR",statDraft="";
    private boolean statTyping=false,statCalcActive=false;
    private final List<String> history=new ArrayList<>();
    private final List<String> historyAnswers=new ArrayList<>();
    private int cursor=0,histAt=-1,errorCaret=-1;
    private int mathSelectionFrom=-1,mathSelectionTo=-1;
    private boolean shift,alpha,hyp,powered=true,error=false,fraction=false,engineering=false,overwrite=false,modeMenu=false;
    private boolean haptic=true,sound=false,naturalDisplay=true,naturalOutput=true,linearOutput=false,statFrequencyDefault=false,complexPolar=false;
    private int cwInputOutputChoice=0,esInputOutputChoice=0,advancedInputOutputChoice=0;
    private boolean fractionMixedPref=false;
    private boolean sheetShowFormula=true;
    private String sheetPasteFrom="";
    private boolean sheetPasteCut=false;
    /** Spreadsheet CATALOG > Grab temporarily exposes the live LCD cell grid. */
    private boolean sheetGrabActive=false;
    private String sheetGrabOrigin="";
    // Physical ES workflow: SHIFT RCL (STO) or RCL, then one red-legend key.
    private String pendingMemory="",pendingNumberFormat="";
    // Both ES and CW print INS over DEL; MathI captures the preceding argument.
    private boolean pendingNaturalIns=false;
    // CW contrast is an arrow-adjusted LCD editor, not a list of presets.
    private boolean contrastEditing=false;
    private int contrastBeforeEdit=5;
    private Expression.Angle angle=Expression.Angle.DEG;
    private String mode="COMP", output="0";
    private Complex last=Complex.ZERO;
    private IntConsumer keyMenuHandler;
    private static final class MenuPage {
        final String title;final String[] entries;final IntConsumer handler;
        int selectedIndex;
        final boolean[] children;
        final boolean wrap;
        boolean hasChild(int i){return i>=0&&i<children.length&&children[i];}
        MenuPage(String title,String[] entries,boolean[] children,IntConsumer handler,boolean wrap){
            this.title=title;this.entries=entries.clone();this.children=children.clone();this.handler=handler;
            this.wrap=wrap;
        }
    }
    private final java.util.ArrayDeque<MenuPage> menuBackStack=new java.util.ArrayDeque<>();
    private MenuPage currentMenu;
    private boolean choosingMenu=false;
    private FormSession activeForm;
    // Needed to restore the physical CW inequality type menu after BACK from
    // its coefficient editor, without discarding the selected degree/sign.
    private int cwInequalityDegree=2,cwInequalitySignIndex=0;
    private int cwRatioType=-1;
    private int cwDistributionResultKind=-1;
    private String cwSolverEquation="",cwSolverTarget="x";
    private double cwSolverGuess=0,cwSolverIteration=Double.NaN;
    private EquationSolver.Result cwSolverLast;
    private static final class GridSession {
        final String title;
        final CalculatorGrid editor;
        final GridAction onComplete;
        final boolean saveOnBack;
        GridSession(String title,CalculatorGrid editor,GridAction action,boolean saveOnBack){
            this.title=title;this.editor=editor;onComplete=action;this.saveOnBack=saveOnBack;
        }
    }
    private interface GridAction { String[] calculate(double[][] cells) throws Exception; }
    private GridSession activeGrid;
    private static final class FormSession {
        final String title;
        final String[] prompts, values;
        final FormAction action;
        int field=0, caret=0;
        boolean replaceInitialValue;
        boolean solverExecuteSelected;
        boolean distributionListParameters;
        boolean tableRangeParameters;
        boolean tableCellParameters;
        boolean spreadsheetFillParameters;
        boolean distributionVariableParameters;
        boolean distributionExecuteSelected;
        FormSession(String title,String[] prompts,String[] defaults,FormAction callback){
            this.title=title;this.prompts=prompts.clone();this.values=defaults.clone();this.action=callback;
            caret=values[0].length();
            replaceInitialValue="SOLVER • Initial Value".equals(title) ||
                "Define f(x)".equals(title) || "Define g(x)".equals(title);
        }
    }

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(25,28,45));
        getWindow().setNavigationBarColor(Color.rgb(25,28,45));
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        setTitle("ArcMath Studio");
        for(String key:new String[]{"a","b","c","d","e","f","x","y","z","m","ans"})vars.put(key,Complex.ZERO);
        try{angle=Expression.Angle.valueOf(getPreferences(0).getString("angle","DEG"));}catch(Exception ignored){}
        tableVisibleRows=getPreferences(0).getInt("tableVisibleRows",TableDisplayOptions.AUTO);
        if(tableVisibleRows!=0&&tableVisibleRows!=4&&tableVisibleRows!=6&&tableVisibleRows!=8&&tableVisibleRows!=10)tableVisibleRows=0;
        tableExtendedLimit=getPreferences(0).getInt("tableExtendedLimit",0);
        if(tableExtendedLimit!=0&&tableExtendedLimit!=100&&tableExtendedLimit!=250&&tableExtendedLimit!=500)tableExtendedLimit=0;
        alternateLabelSize=Math.max(0,Math.min(2,getPreferences(0).getInt("alternateLabelSize",2)));
        lcdFontChoice=Math.max(0,Math.min(2,getPreferences(0).getInt("lcdFontChoice",1)));
        displayContrast=Math.max(1,Math.min(10,getPreferences(0).getInt("displayContrast",5)));
        autoPowerOffMinutes=getPreferences(0).getInt("autoPowerOffMinutes",10)==60?60:10;
        engineerSymbolEnabled=getPreferences(0).getBoolean("engineerSymbolEnabled",false);
        smallLineFont=getPreferences(0).getBoolean("smallLineFont",false);
        cwQrVersion=getPreferences(0).getInt("cwQrVersion",11)==3?3:11;
        sheet.setAngle(angle);
        calculatorProfile=CalculatorProfile.restore(
                getPreferences(0).getString("calculatorProfile",null),
                getPreferences(0).getBoolean("cwProfile",false));
        // Both commercial profiles are completely independent and keep their
        // own 12-digit values, review histories and display presets when the
        // Android activity is recreated or the app is restarted.
        commercialDJ.restoreState(getPreferences(0).getString("commercialDJstate",null));
        commercialMJ.restoreState(getPreferences(0).getString("commercialMJstate",null));
        cwProfile=calculatorProfile.cwLayout;
        enhancedProfile=calculatorProfile.extendedFeatures;
        fFunction=getPreferences(0).getString("fFunction",cwProfile?"":"x");
        gFunction=getPreferences(0).getString("gFunction",cwProfile?"":"x^2");
        last=new Complex(Double.longBitsToDouble(getPreferences(0).getLong("lastReal",0)),Double.longBitsToDouble(getPreferences(0).getLong("lastImag",0)));
        vars.put("ans",last);
        try{
            display.set(DisplayFormat.Mode.valueOf(getPreferences(0).getString("formatMode","NORM1")),getPreferences(0).getInt("formatDigits",4));
        }catch(RuntimeException ignored){}
        display.setDecimalComma(getPreferences(0).getBoolean("decimalComma",false));
        display.setDigitSeparator(getPreferences(0).getBoolean("digitSeparator",false));
        complexPolar=getPreferences(0).getBoolean("complexPolar",false);
        for(String id:new String[]{"A","B","C","D"}){
            try{String saved=getPreferences(0).getString("matrix_"+id,"");if(!saved.isEmpty())matrices.put("Mat"+id,SavedValues.matrix(saved));}catch(RuntimeException ignored){}
            try{String saved=getPreferences(0).getString("vector_"+id,"");if(!saved.isEmpty())vectors.put("Vct"+id,SavedValues.vector(saved));}catch(RuntimeException ignored){}
        }
        for(String key:new String[]{"a","b","c","d","e","f","x","y","z","m"}){
            vars.put(key,new Complex(Double.longBitsToDouble(getPreferences(0).getLong("var_"+key,0)),
                    Double.longBitsToDouble(getPreferences(0).getLong("imag_"+key,0))));
        }
        // The calculator itself owns the ENTIRE window. No footer, tabs,
        // external style picker, or Android action bar consume vertical space.
        skin=new CalculatorSkin(this,this::onKey);
        haptic=getPreferences(0).getBoolean("haptic",true);
        sound=getPreferences(0).getBoolean("keySound",false);
        skin.feedbackSettings(haptic,sound);
        fractionMixedPref=getPreferences(0).getBoolean("fractionMixed",false);
        naturalDisplay=getPreferences(0).getBoolean("naturalDisplay",true);
        naturalOutput=getPreferences(0).getBoolean("naturalOutput",true);
        statFrequencyDefault=getPreferences(0).getBoolean("statFrequencyDefault",false);
        // Restore each physical model's input/output preference independently.
        // Legacy booleans are retained as a migration fallback, not as a substitute
        // for the separate exact LineO and decimal-only output choices.
        restorePhysicalInputOutput(true);
        skin.setProfile(cwProfile);
        skin.setEnhancedProfile(enhancedProfile);
        skin.setTableVisibleRows(tableVisibleRows);
        skin.setAlternateLabelSize(alternateLabelSize);
        skin.setLcdTypeScale(lcdFontChoice);
        skin.setContrast(displayContrast);
        skin.setSmallLineFont(smallLineFont);
        setContentView(skin);
        skin.postDelayed(autoOffCheck,60_000L);
        immersive();
        refresh();
        // Always ask which physical calculator profile to enter on app launch.
        // Selection is drawn full screen, never as an Android bottom sheet/dialog.
        skin.showProfileChooser();
    }
    @Override protected void onPause(){
        saveAdvancedRecovery();
        getPreferences(0).edit()
                .putString("commercialDJstate",commercialDJ.saveState())
                .putString("commercialMJstate",commercialMJ.saveState())
                .apply();
        super.onPause();
    }
    @Override protected void onDestroy(){
        if(skin!=null)skin.removeCallbacks(autoOffCheck);
        if(commercialScreen!=null)commercialScreen.shutdown();
        super.onDestroy();
    }
    private void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|
            View.SYSTEM_UI_FLAG_FULLSCREEN|
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE|
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override public void onWindowFocusChanged(boolean hasFocus){
        super.onWindowFocusChanged(hasFocus);
        if(hasFocus)immersive();
    }
    private void refresh(){
        if(skin==null)return;
        skin.setMathSelection(mathSelectionFrom,mathSelectionTo);
        skin.setCwIndicatorSettings(display.mode(),engineerSymbolEnabled,complexPolar,
                histAt>0&&histAt<=history.size(),histAt>=0&&histAt<history.size()-1);
        if(mode.equals("BASE-N")&&physicalBase!=null){
            String entry=physicalBase.expression();
            skin.update(entry,error?"Math ERROR":physicalBase.answer(),"BASE-N • "+physicalBase.indicator(),"",shift,alpha,powered,error,
                    entry.length(),false,modeMenu);
            return;
        }
        skin.update(expr.toString(),output,statCalcActive?"STAT CALC":mode,angle.name(),shift,alpha,powered,error,cursor,overwrite,modeMenu);
    }
    private void store(){
        android.content.SharedPreferences.Editor prefs=getPreferences(0).edit().putString("angle",angle.name())
                .putLong("lastReal",Double.doubleToLongBits(last.re)).putLong("lastImag",Double.doubleToLongBits(last.im));
        for(String key:new String[]{"a","b","c","d","e","f","x","y","z","m"}){
            prefs.putLong("var_"+key,Double.doubleToLongBits(vars.get(key).re));
            prefs.putLong("imag_"+key,Double.doubleToLongBits(vars.get(key).im));
        }
        prefs.apply();
    }
    /** MathIO's tree is authoritative while editing. Keep the old string
     * field solely as a compatibility adapter for modes/history/LCD. */
    private MathIOEditingSession currentMathIO(){
        if(!mathIO.source().equals(expr.toString()))mathIO.loadLegacy(expr.toString(),cursor);
        else mathIO.placeCaret(cursor);
        return mathIO;
    }
    private void publishMathIO(){
        expr.setLength(0);expr.append(mathIO.source());cursor=mathIO.caret();
        mathSelectionFrom=-1;mathSelectionTo=-1;
        // Never show an answer from a prior completed expression underneath
        // a newly edited group. Ans remains full precision until EXE.
        output="";error=false;errorCaret=-1;formatResultReady=false;refresh();
    }
    private void applyDocumentEdit(MathIODocument.Change change){
        formatResultReady=false;
        editUndo.record(expr.toString(),cursor);
        currentMathIO().commit(change);
        publishMathIO();
    }
    private boolean hasMathSelection(){return mathSelectionFrom>=0&&mathSelectionTo>mathSelectionFrom;}
    private MathIODocument.Range mathSelection(){
        return currentMathIO().document().safeRange(mathSelectionFrom,mathSelectionTo);
    }
    private void deleteMathSelection(){
        if(hasMathSelection())applyDocumentEdit(currentMathIO().document().replace(mathSelection(),""));
    }
    /** Direct LCD touches use the same editable AST and undo history as keys. */
    private void mathTouch(String key){
        if(!naturalDisplay||mode.equals("BASE-N")||modeMenu||error)return;
        // Touching an old expression explicitly enters its edit state.
        postResultReady=false;
        MathIODocument document=currentMathIO().document();
        try{
            if(key.startsWith("MATHIO_CARET:")){
                int target=Integer.parseInt(key.substring(13));
                cursor=document.snap(target);mathSelectionFrom=-1;mathSelectionTo=-1;
            }else if(key.startsWith("MATHIO_ATOM:")){
                MathIODocument.Range selected=document.selectAtom(Integer.parseInt(key.substring(12)));
                mathSelectionFrom=selected.from;mathSelectionTo=selected.to;cursor=selected.to;
            }else if(key.startsWith("MATHIO_SELECT:")){
                String[] positions=key.substring(14).split(":");
                if(positions.length!=2)return;
                MathIODocument.Range selected=document.safeRange(Integer.parseInt(positions[0]),Integer.parseInt(positions[1]));
                mathSelectionFrom=selected.from;mathSelectionTo=selected.to;cursor=selected.to;
            }
        }catch(IllegalArgumentException ex){return;}
        refresh();
    }
    /** Start the next calculation from the full-precision Ans register, never
     * from the visible or previously typed expression. This also clears the
     * authoritative MathIO tree so natural and linear input behave alike. */
    private void beginAfterResult(boolean useAns){
        if(!postResultReady)return;
        postResultReady=false;
        // Only the ordinary scalar-calculation editor uses automatic Ans.
        if(!("COMP".equals(mode)||"CALCULATE".equals(mode)||
             "CMPLX".equals(mode)||"COMPLEX".equals(mode)||statCalcActive))return;
        String fresh=useAns?"ans":"";
        editUndo.clear();
        expr.setLength(0);expr.append(fresh);
        cursor=expr.length();mathIO.loadLegacy(fresh,cursor);
        mathSelectionFrom=-1;mathSelectionTo=-1;
        output="";error=false;errorCaret=-1;formatResultReady=false;
        histAt=history.size();
    }
    private static boolean tokenContinuesAns(String value){
        // Literal minus is the unary negative key; mathematical minus is the
        // subtract operator. Prefix functions and digits start a fresh entry.
        return "+".equals(value)||"−".equals(value)||"×".equals(value)||
            "÷".equals(value)||"*".equals(value)||"/".equals(value)||
            "^".equals(value)||value.startsWith("^(")||
            "^2".equals(value)||"^3".equals(value)||"!".equals(value)||
            "nCr".equals(value)||"nPr".equals(value);
    }
    private void insertMathTemplate(String template,int offset){
        beginAfterResult(false);
        MathIOEditingSession session=currentMathIO();
        editUndo.record(expr.toString(),cursor);
        if(hasMathSelection())session.select(mathSelectionFrom,mathSelectionTo);
        session.insertTemplate(template,offset);
        publishMathIO();
    }
    /** Apply one authoritative tree transaction and publish only at the LCD boundary. */
    private void mathTransaction(java.util.function.Consumer<MathIOEditingSession> action){
        beginAfterResult(false);
        formatResultReady=false;
        MathIOEditingSession session=currentMathIO();
        editUndo.record(expr.toString(),cursor);
        if(hasMathSelection())session.select(mathSelectionFrom,mathSelectionTo);
        try{
            action.accept(session);
            publishMathIO();
        }catch(IllegalArgumentException ex){
            // Editing errors (notably bounded input length) are LCD errors,
            // never an uncaught exception on Android's UI thread.
            error(ex);
        }
    }
    private void mixedFractionKey(){
        if(naturalDisplay)insertMathTemplate("mixed(,,)",6);
        else insert("mixed(,,)");
    }
    private void templateKey(String key){
        beginAfterResult("xʸ".equals(key));
        formatResultReady=false;
        if(pendingNaturalIns){
            pendingNaturalIns=false;skin.setKeyPrompt("");
            if("√".equals(key)){
                mathTransaction(session->session.wrapPreviousTemplate(MathTemplateTree.Kind.ROOT));return;
            }
        }
        if(naturalDisplay&&hasMathSelection()){
            MathIODocument document=currentMathIO().document();
            MathIODocument.Range selected=mathSelection();
            MathTemplateTree.Kind kind;
            switch(key){
                case "a b/c":kind=MathTemplateTree.Kind.FRACTION;break;
                case "√":kind=MathTemplateTree.Kind.ROOT;break;
                case "xʸ":kind=MathTemplateTree.Kind.POWER;break;
                case "log□":kind=MathTemplateTree.Kind.LOG_BASE;break;
                case "x√":kind=MathTemplateTree.Kind.INDEXED_ROOT;break;
                default:throw new IllegalArgumentException("Unknown template key");
            }
            applyDocumentEdit(document.wrapTemplate(selected,kind));return;
        }
        if(!naturalDisplay){
            switch(key){case "a b/c":insert("/");return;case "√":insert("sqrt(");return;
                case "xʸ":insert("^");return;default:throw new IllegalArgumentException("Unknown template key");}
        }
        if("√".equals(key)){insertMathTemplate("sqrt()",5);return;}
        if("log□".equals(key)){insertMathTemplate("logab(,)",6);return;}
        if("x√".equals(key)){insertMathTemplate("nroot(,)",6);return;}
        MathIOEditingSession session=currentMathIO();
        editUndo.record(expr.toString(),cursor);
        if("a b/c".equals(key))session.fraction();
        else if("xʸ".equals(key))session.power();
        else throw new IllegalArgumentException("Unknown template key");
        publishMathIO();
    }
    /** ES SHIFT Ans applies a degree/radian/grad tag to the preceding atom. */
    private void insertTaggedAngle(String function){
        // ES angle tags also capture an owned operand rather than assembling
        // expression text; works for a nested fraction as well as a number.
        mathTransaction(session->session.wrapPrevious(function));
    }
    private void insert(String value){
        beginAfterResult(tokenContinuesAns(value));
        formatResultReady=false;
        if(naturalDisplay){
            MathIOEditingSession session=currentMathIO();
            editUndo.record(expr.toString(),cursor);
            if(hasMathSelection()){
                session.select(mathSelectionFrom,mathSelectionTo);
                if(NaturalMathEditor.isFunctionPrefix(value))
                    session.wrap(value.substring(0,value.length()-1));
                else session.insert(value);
            }else if(NaturalMathEditor.isFunctionPrefix(value)){
                String name=value.substring(0,value.length()-1);
                session.insertTemplate(name+"()",name.length()+1);
            }else session.insert(value);
            publishMathIO();return;
        }
        editUndo.record(expr.toString(),cursor);
        if(overwrite && cursor<expr.length()){
            int end=Math.min(expr.length(),cursor+value.length());expr.replace(cursor,end,value);
            cursor+=value.length();
        } else {expr.insert(cursor,value);cursor+=value.length();}
        output="";error=false;errorCaret=-1;refresh();
    }
    private void persistRegisters(){
        android.content.SharedPreferences.Editor ed=getPreferences(0).edit();
        for(String id:new String[]{"A","B","C","D"}){
            double[][] m=matrices.get("Mat"+id);double[] v=vectors.get("Vct"+id);
            if(m!=null)ed.putString("matrix_"+id,SavedValues.stringify(m));else ed.remove("matrix_"+id);
            if(v!=null)ed.putString("vector_"+id,SavedValues.stringify(v));else ed.remove("vector_"+id);
        }ed.apply();
    }
    private double[][] resolveMatrix(String value){
        double[][] stored=matrices.get(value.trim());
        return stored!=null?MatrixMath.copy(stored):SavedValues.matrix(value);
    }
    private double[] resolveVector(String value){
        double[] stored=vectors.get(value.trim());
        return stored!=null?stored.clone():SavedValues.vector(value);
    }
    private Map<String,Complex> evaluationVariables(){
        Map<String,Complex> input=new HashMap<>(vars);
        if(statCalcActive&&statTable!=null)input.putAll(StatisticsExpressions.variables(statTable,selectedStatRegression));
        return input;
    }
    private double numeric(String value){Complex v=Expression.eval(value,angle,evaluationVariables(),functionDefinitions());if(Math.abs(v.im)>1e-9)throw new IllegalArgumentException("Real value required");return v.re;}
    private String number(double d){return display.format(d);}
    private void setAnswer(String s){output=s;error=false;refresh();}
    private int findErrorCaret(Exception ex){
        String input=expr.toString(),message=ex.getMessage()==null?"":ex.getMessage();
        java.util.regex.Matcher location=java.util.regex.Pattern.compile("(?i)(?:at )?position\\s+(\\d+)").matcher(message);
        if(location.find()){
            try{return Math.max(0,Math.min(input.length(),Integer.parseInt(location.group(1))-1));}
            catch(NumberFormatException ignored){}
        }
        // Division by zero has no parser offset in the current numerical
        // engine. Locate its operand so the documented 14÷0×2 → 14÷10×2
        // key-recovery workflow can be performed without clearing input.
        java.util.regex.Matcher zero=java.util.regex.Pattern.compile("[÷/]\\s*(?:0(?:\\.0*)?)(?![0-9.])").matcher(input);
        if(zero.find())return zero.start()+1;
        return Math.max(0,Math.min(input.length(),cursor));
    }
    private void error(Exception ex){
        postResultReady=false;
        String msg=ex.getMessage();if(msg==null)msg=ex.getClass().getSimpleName();
        errorCaret=findErrorCaret(ex);
        output=MathIOErrorMap.classify(ex,cwProfile,mode);error=true;formatResultReady=false;refresh();
        Toast.makeText(this,msg,Toast.LENGTH_LONG).show();
    }
    private String complexResultText(Complex value){
        if(cwProfile&&engineerSymbolEnabled&&Math.abs(value.im)<1e-10&&
                !"BASE-N".equals(mode))return EngineeringSymbols.format(value.re,display);
        if(!(complexPolar&&("COMPLEX".equals(mode)||"CMPLX".equals(mode))))return display.complex(value);
        double a=angle==Expression.Angle.DEG?Math.toDegrees(value.arg()):
            angle==Expression.Angle.GRAD?value.arg()*200/Math.PI:value.arg();
        return display.format(value.abs())+"∠"+display.format(a);
    }
    private void accept(Complex value){if(!value.finite())throw new ArithmeticException("Non-finite result");cwFormatConverted=false;cwFormatOriginalOutput=null;formatResultReady=true;last=value;vars.put("ans",value);output=complexResultText(value);error=false;fraction=false;engineering=false;store();refresh();}
    private void equalsKey(){
        if(mode.equals("VECTOR")&&expr.toString().matches("(?is).*\\b(?:VctA|VctB|VctC|VctD|VctAns|dot|cross|norm|unit|angle)\\b.*")){
            try{
                Object value=VectorExpression.evaluate(expr.toString(),vectors,angle);
                if(value instanceof double[]){
                    double[] v=(double[])value;vectors.put("VctAns",v.clone());
                    setAnswer("VctAns = "+Arrays.toString(v));
                    skin.showResultPages("VctAns",new String[]{Arrays.toString(v)});
                }else {accept(Complex.real((Double)value));postResultReady=true;}
            }catch(Exception ex){error(ex);}return;
        }
        if(mode.equals("MATRIX")&&expr.toString().matches("(?is).*\\b(?:MatA|MatB|MatC|MatD|MatAns|det|trn|transpose|inv|identity|rank|trace)\\b.*")){
            try{
                Object value=MatrixExpression.evaluate(expr.toString(),matrices);
                if(value instanceof double[][]){
                    double[][] m=(double[][])value;matrices.put("MatAns",MatrixMath.copy(m));
                    String[] pages=new String[m.length];
                    for(int i=0;i<m.length;i++)pages[i]="Row "+(i+1)+"  "+Arrays.toString(m[i]);
                    setAnswer("MatAns "+m.length+"×"+m[0].length);
                    skin.showResultPages("MatAns",pages);
                }else {accept(Complex.real((Double)value));postResultReady=true;}
            }catch(Exception ex){error(ex);}return;
        }
        try{
            String evaluated=expr.toString();
            // Both MathIO and LineIO use the single AST-backed evaluator.
            // MathIO uses its retained document; statement chains are split
            // only at top-level separators, with AST-owned calculations.
            Complex[] values;
            if(naturalDisplay&&evaluated.indexOf(':')<0){
                values=new Complex[]{MathIOEvaluator.eval(currentMathIO().document(),angle,
                    evaluationVariables(),functionDefinitions())};
            }else values=MathIOEvaluator.evalStatements(evaluated,angle,
                    evaluationVariables(),functionDefinitions());
            accept(values[values.length-1]);
            // A typed sexagesimal expression stays sexagesimal on the LCD;
            // the stored Ans remains the full-precision numeric value.
            if(values.length==1&&Math.abs(last.im)<1e-10&&
                    SexagesimalMath.hasDmsInput(evaluated))
                setAnswer(SexagesimalMath.format(last.re,angle));
            if(values.length==1&&!SexagesimalMath.hasDmsInput(evaluated)&&naturalOutput&&
                    (display.mode()==DisplayFormat.Mode.NORM1||display.mode()==DisplayFormat.Mode.NORM2)&&
                    Math.abs(last.im)<1e-10&&("COMP".equals(mode)||"CALCULATE".equals(mode))){
                // Exact normal forms are derived from the input syntax, never by
                // guessing that a floating-point decimal represents a radical.
                String exact=naturalDisplay?
                    SymbolicMath.format(currentMathIO().document(),angle,last.re,fractionMixedPref):
                    SymbolicMath.format(evaluated,angle,last.re,fractionMixedPref);
                if(exact!=null)setAnswer(exact);
                else if(FractionMath.fractionExpression(evaluated))
                    setAnswer(FractionMath.format(last.re,fractionMixedPref,display.format(last.re)));
            }
            if(values.length>1){
                String[] commands=expr.toString().split(":",-1);StringBuilder out=new StringBuilder();
                for(int i=0;i<values.length;i++){if(i>0)out.append("   ");out.append(commands[i].trim()).append(" = ").append(display.complex(values[i]));}
                setAnswer(out.toString());
            }
            if(history.size()>=100){history.remove(0);historyAnswers.remove(0);}
            history.add(expr.toString());historyAnswers.add(output);histAt=history.size();
            postResultReady=true;
        }catch(Exception ex){error(ex);}
    }
    private void powerOff(){
        postResultReady=false;formatResultReady=false;
        // Casio discards Spreadsheet contents on power-off. The physical
        // keyboard cannot keep editing an obscured LCD while powered down.
        if(cwProfile){
            sheet.clear();sheetGrabActive=false;sheetGrabOrigin="";
            cancelSheetPaste();
        }
        activeForm=null;shift=false;alpha=false;
        if(skin!=null)skin.closeEntry();
        powered=false;refresh();
    }
    /** One fault boundary for every keypad and LCD touch action. Individual
     * calculators still report their normal syntax/range errors themselves;
     * this last resort keeps an invalid menu index or stale overlay callback
     * from terminating the Android activity. */
    /** Same system-respecting feedback for Advanced action buttons and app controls.
     * A real click (touch, keyboard, or accessibility) emits exactly once.
     */
    private Button feedbackButton(){
        return new FeedbackButton(this);
    }
    private void onKey(String key){
        if(key==null)return;
        try{dispatchKey(key);}
        catch(RuntimeException ex){recoverInputFailure(ex);}
    }
    private void recoverInputFailure(RuntimeException ex){
        // Keep enough detail for Android Logcat without logging typed formulas.
        // Android Logcat retains the full stack trace, unlike the earlier
        // one-line System.err handler. Never include the entered expression.
        Log.e(CRASH_TAG,"Input failure: mode="+mode+" cw="+cwProfile,ex);
        shift=false;alpha=false;choosingMenu=false;
        if(skin==null)return;
        try{
            if("BASE-N".equals(mode)&&physicalBase!=null){
                baseError(ex);return;
            }
            // A non-modal information page is dismissed by BACK/AC/OK.
            // Do not reset calculations or registers because an input failed.
            skin.showInfo("INPUT ERROR",
                    "The selected action could not be completed. Press BACK to return, or AC to clear input.");
        }catch(RuntimeException screenFailure){
            // A broken overlay must not recurse into error rendering.
            Log.e(CRASH_TAG,"Failed to draw input error overlay: mode="+mode,screenFailure);
        }
    }
    private void dispatchKey(String key){
        lastInteractionMs=android.os.SystemClock.elapsedRealtime();
        // Power is handled before every UI overlay (including the profile chooser).
        // On a touch device a single deliberate tap on ON is sufficient.
        if(!powered){
            if("ON".equals(key)){
                powered=true;
                if(skin.isSheetOpen())refreshSheetPreview();
                refresh();
            }
            return;
        }
        if(key.startsWith("PROFILE:")){
            saveAdvancedRecovery();
            sheetGrabActive=false;
            calculatorProfile=CalculatorProfile.fromId(key.substring("PROFILE:".length()));
            cwProfile=calculatorProfile.cwLayout;
            enhancedProfile=calculatorProfile.extendedFeatures;
            enhancedGraph=null;enhancedGraphSelected=0;advancedPreviousGraph=null;
            if(enhancedProfile)restoreAdvancedRecovery();
            getPreferences(0).edit().putString("calculatorProfile",calculatorProfile.id)
                .putBoolean("cwProfile",cwProfile).apply();
            // A previous mode can own a grid, editor or result overlay even
            // after the chooser has hidden its visible menu. Discard all such
            // transient state before entering another profile.
            activeForm=null;activeGrid=null;activeDistribution=null;cwDistributionResultKind=-1;
            currentMenu=null;keyMenuHandler=null;menuBackStack.clear();choosingMenu=false;
            cwSolverLast=null;statTable=null;statTyping=false;statDraft="";
            sheet.clear();cancelSheetPaste();
            skin.closeProfileChooser();skin.closeStatistics();skin.closeStatisticsResults();
            skin.closeVariableList();skin.closeGrid();skin.closeResultPages();
            skin.closeDistribution();skin.closeSheet();skin.closeMathBox();
            skin.closeInfo();skin.closeMenu();skin.closeEntry();skin.closePlot();
            skin.setProfile(cwProfile);skin.setEnhancedProfile(enhancedProfile);
            restorePhysicalInputOutput(false);
            history.clear();historyAnswers.clear();histAt=-1;editUndo.clear();
            activeNumberTable=null;tableType=cwProfile?NumberTable.BOTH:NumberTable.F_ONLY;
            mode=cwProfile?"CALCULATE":"COMP";postResultReady=false;formatResultReady=false;modeMenu=false;shift=false;alpha=false;skin.closeNumberTable();
            pendingMemory="";pendingNumberFormat="";pendingNaturalIns=false;contrastEditing=false;
            overwrite=false;statCalcActive=false;physicalBase=null;mathSelectionFrom=-1;mathSelectionTo=-1;skin.setKeyPrompt("");
            setAnswer(enhancedProfile?"ADVANCED • choose a workspace":
                    cwProfile?"fx-991CW • HOME selects apps":"fx-991ES • MODE selects modes");
            if(calculatorProfile.isCommercial()){
                openCommercialCalculator(calculatorProfile==CalculatorProfile.DJ_120D?
                    CommercialCalculator.Model.DJ_120D:CommercialCalculator.Model.MJ_12D);
            }else if(enhancedProfile)skin.showAdvancedStudioHome();
            else if(cwProfile)skin.showHome();
            return;
        }
        if(skin.isProfileChooserOpen())return;
        if(enhancedProfile && "ADVANCED_STUDIO".equals(key)){
            saveAdvancedRecovery();
            activeForm=null;skin.closeEntry();skin.closeEnhancedGraph();
            skin.showAdvancedStudioHome();return;
        }
        if(enhancedProfile && skin.isAdvancedStudioHomeOpen()){
            // Virtual Studio tiles own the dashboard. Legacy key-dispatch tests,
            // keyboard shortcuts and TalkBack access continue to work.
            if(key.startsWith("ADV_")||"BACK".equals(key)||"HOME".equals(key)){
                handleAdvancedStudioKey(key);return;
            }
            skin.closeAdvancedStudioHome();
        }
        // Tap the LCD form editor heading to edit all fields in one Android
        // editor. Hardware-like sequential input remains usable unchanged.
        if("FORM_EDIT_ALL".equals(key) && activeForm!=null && enhancedProfile){
            showFormAllFields(activeForm);return;
        }
        // Long-pressing the unmarked ArcMath header opens APP settings, not
        // an extra physical CW/ES CATALOG, TOOLS or SETTINGS entry.
        if("ARCMATH_SETTINGS".equals(key)||"NOVACALC_SETTINGS".equals(key)){
            arcMathDisplaySettings();return;
        }
        // Ignore retired v4.21.8 physical shortcut events without typing them into the expression.
        if("NOVACALC_QUICK_TOOLS".equals(key))return;
        if("ENHANCED_TOOLS".equals(key)){
            if(enhancedProfile){shift=false;alpha=false;enhancedTools();}
            return;
        }
        // SHIFT is a physical modifier regardless of which LCD panel owns
        // input. In particular, CATALOG and nested menu screens cannot ignore
        // it or SHIFT+AC (OFF) becomes unreachable there.
        if("SHIFT".equals(key)){shift=!shift;alpha=false;refresh();return;}
        // Original CW QR key is available from HOME, SETTINGS, results,
        // errors, tables and spreadsheet screens. Route before overlay owners.
        if(calculatorProfile==CalculatorProfile.CW&&shift&&"x".equals(key)){
            shift=false;cwShowQr();return;
        }
        // OFF is a global physical key chord. It must work even while a
        // Statistics table, Solver form, nested menu, or cell editor owns keys.
        if("AC".equals(key)&&shift){powerOff();return;}
        // Grab pauses the cell editor and uses the real spreadsheet grid as a
        // reference picker. Navigation must win over activeForm key dispatch.
        if(sheetGrabActive){
            switch(key){
                case "UP":case "DOWN":case "LEFT":case "RIGHT":
                    skin.sheetMove(key);refreshSheetPreview();return;
                case "SHEET_SELECT":refreshSheetPreview();return;
                case "EXE":case "OK":case "SHEET_EDIT":
                    String reference=skin.selectedCell();
                    finishSpreadsheetGrab();
                    if(activeForm!=null)formInsert(reference);
                    return;
                case "BACK":case "AC":case "ON":
                    finishSpreadsheetGrab();return;
                case "HOME":
                    finishSpreadsheetGrab();activeForm=null;skin.closeEntry();cwHome();return;
                default:return;
            }
        }
        if(key.startsWith("MATHIO_")){mathTouch(key);return;}
        // The Enhanced graph is a separate, full-screen surface. Intercept only
        // while the graph itself has focus; normal menu/form/info flows continue
        // using their already tested dispatcher. No ES/CW graph key overrides.
        if(enhancedProfile&&skin.isEnhancedGraphOpen()&&activeForm==null&&
                !skin.isMenuOpen()&&!skin.isInfoOpen()){
            handleEnhancedGraphKey(key);return;
        }
        // Physical error-location recovery: original CW accepts OK/BACK/AC;
        // the original ES accepts the replay arrows. Other keys continue to
        // follow their normal workflow rather than silently clearing input.
        if(error&&activeForm==null&&activeGrid==null&&!skin.isMenuOpen()&&
                ("COMP".equals(mode)||"CALCULATE".equals(mode))&&
                (key.equals("LEFT")||key.equals("RIGHT")||
                    (cwProfile&&(key.equals("OK")||key.equals("BACK")||key.equals("AC"))))){
            error=false;output="";
            cursor=Math.max(0,Math.min(expr.length(),errorCaret>=0?errorCaret:cursor));
            if(naturalDisplay)cursor=com.novacalc.app.math.MathTemplateTree.parse(expr.toString()).snapCaret(cursor);
            errorCaret=-1;refresh();return;
        }
        // The real CW SETTINGS key is available while viewing TABLE and other
        // calculator apps. It must not be swallowed by their grid key handlers.
        if(cwProfile&&key.equals("SETTINGS")&&!skin.isHomeOpen()&&
                activeForm==null&&activeGrid==null){cwSettings();return;}
        if(key.startsWith("MATHBOX_PICK:")&&skin.isMathBoxOpen()){
            String[] ids=key.substring("MATHBOX_PICK:".length()).split(":");
            if(ids.length==2)skin.mathBoxPick(Integer.parseInt(ids[0]),Integer.parseInt(ids[1]));
            return;
        }
        if(skin.isMathBoxOpen()&&!skin.isMenuOpen()&&!skin.isInfoOpen()&&!skin.isEntryOpen()){
            switch(key){
                case "UP":case "DOWN":case "LEFT":case "RIGHT":skin.mathBoxMove(key);return;
                case "TOOLS":case "EXE":case "OK":
                    CWMath.Simulation s=skin.activeMathBoxSimulation();
                    if(s!=null)showMathBoxResultType(s);
                    return;
                case "HOME":skin.closeMathBox();cwHome();return;
                case "CATALOG":
                    try{
                        final double picked=skin.selectedMathBoxRelativeFrequency();
                        final CWMath.Simulation original=skin.activeMathBoxSimulation();
                        final MathBoxTable.View view=skin.activeMathBoxView();
                        final int selectedRow=skin.selectedMathBoxRow();
                        final int selectedColumn=skin.selectedMathBoxColumn();
                        cwCellValueStoreCatalog("MATH BOX",()->picked,()->{
                            skin.showMathBox(original,view);
                            skin.mathBoxPick(selectedRow,selectedColumn);
                        });
                    }catch(RuntimeException ex){error(ex);}
                    return;
                case "AC":case "BACK":
                    CWMath.Simulation current=skin.activeMathBoxSimulation();
                    skin.closeMathBox();
                    if(current!=null)showMathBoxResultType(current);
                    else mathBoxSettings();
                    return;
                default:return;
            }
        }
        if(skin.isNumberTableOpen() && !skin.isMenuOpen() && !skin.isInfoOpen() && activeForm==null){
            // Android-only direct header tap: selecting f(x)/g(x) opens that
            // equation's editor immediately. The original CW TOOLS hierarchy
            // and all physical key routes remain unchanged.
            if(cwProfile && "TABLE".equals(mode) && key.startsWith("TABLE_DEFINE:")){
                String selection=key.substring("TABLE_DEFINE:".length());
                if("f".equals(selection) && activeNumberTable.type()!=NumberTable.G_ONLY)
                    defineFunction(true);
                else if("g".equals(selection) && activeNumberTable.type()!=NumberTable.F_ONLY)
                    defineFunction(false);
                return;
            }
            if(key.startsWith("TABLE_PICK:")){
                String[] target=key.substring("TABLE_PICK:".length()).split(":");
                if(target.length==2){
                    activeNumberTable.select(Integer.parseInt(target[0]),Integer.parseInt(target[1]));
                    skin.showNumberTable(activeNumberTable);
                }
                return;
            }
            switch(key){
                case "UP":case "DOWN":case "LEFT":case "RIGHT":skin.numberTableMove(key);return;
                case "HOME":
                    // CW HOME alone does not erase Table rows; they are lost
                    // only when a different app is launched from HOME.
                    skin.closeNumberTable();
                    if(cwProfile)cwHome();else activeNumberTable=null;
                    return;
                case "BACK":skin.closeNumberTable();return;
                case "AC":
                    if(cwProfile)clearCWTableOnAC();
                    else{skin.closeNumberTable();table();}
                    return;
                case "TOOLS":if(cwProfile)tableTools();return;
                case "CATALOG":if(cwProfile)tableCellCatalog();return;
                case "FUNCTION":if(cwProfile)functionMemory();return;
                case "EXE":case "OK":case "=":
                    if(cwProfile && activeNumberTable.col()==0)editTableX(null);
                    return;
                case "DEL":if(cwProfile){tableDeleteRow();}return;
                case "+":if(cwProfile){tableStepValue(true);return;}break;
                case "−":if(cwProfile){tableStepValue(false);return;}break;
                default:break;
            }
            if(cwProfile&&activeNumberTable.col()==0&&
                    (key.equals("(-)")||key.equals(".")||key.length()==1&&Character.isDigit(key.charAt(0)))){
                editTableX(key.equals("(-)")?"-":key);
            }
            return;
        }
        // Result pages may be retained beneath a modal CATALOG/TOOLS/SETTINGS
        // screen. Menus must receive arrow and EXE keys ahead of those pages.
        if(skin.isStatisticsResultsOpen()&&!skin.isMenuOpen()&&!skin.isInfoOpen()&&!skin.isEntryOpen()){
            if(key.startsWith("STAT_RESULT_DETAIL:")){
                try{skin.showStatisticsResultDetail(Integer.parseInt(key.substring(19)));}
                catch(NumberFormatException ignored){}
                return;
            }
            switch(key){
                case "UP":skin.statisticsResultsMove(-1);return;
                case "DOWN":case "STAT_RESULTS_NEXT":skin.statisticsResultsMove(1);return;
                case "LEFT":skin.statisticsResultsMove(-5);return;
                case "RIGHT":skin.statisticsResultsMove(5);return;
                case "HOME":skin.closeStatisticsResults();if(cwProfile)cwHome();return;
                case "BACK":case "AC":
                    skin.closeStatisticsResults();
                    if(!statCalcActive&&statTable!=null){skin.showStatistics(statTable);updateStatEditor();}
                    else refresh();
                    return;
                default:return;
            }
        }
        if(contrastEditing){
            switch(key){
                case "LEFT":case "RIGHT":
                    displayContrast=Math.max(1,Math.min(10,displayContrast+(key.equals("RIGHT")?1:-1)));
                    skin.setContrast(displayContrast);showContrastEditor();return;
                case "EXE":case "OK":case "=":
                    getPreferences(0).edit().putInt("displayContrast",displayContrast).apply();
                    contrastEditing=false;skin.closeInfo();if(cwProfile)cwSystemSettings();else esSetupSecondPage();return;
                case "BACK":case "AC":
                    displayContrast=contrastBeforeEdit;skin.setContrast(displayContrast);
                    contrastEditing=false;skin.closeInfo();if(cwProfile)cwSystemSettings();else esSetupSecondPage();return;
                case "HOME":
                    displayContrast=contrastBeforeEdit;skin.setContrast(displayContrast);
                    contrastEditing=false;skin.closeInfo();if(cwProfile)cwHome();else esSetup();return;
                default:return;
            }
        }
        if(skin.isInfoOpen()){
            switch(key){
                case "UP":skin.infoMove("UP");return;
                case "DOWN":case "INFO_NEXT":skin.infoMove("DOWN");return;
                case "HOME":skin.closeInfo();if(cwProfile)cwHome();return;
                case "BACK":case "AC":case "EXE":case "=":
                    skin.closeInfo();
                    if(activeForm!=null)refreshEntry();
                    return;
                default:return;
            }
        }
        if(key.startsWith("STAT_PICK:")&&skin.isStatisticsOpen()){
            String[] parts=key.substring(10).split(":");
            if(parts.length==2){try{commitStat();statTable.select(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]));updateStatEditor();}catch(Exception ex){error(ex);}}return;
        }
        if(key.startsWith("MENU_PICK:")){
            chooseKeyMenu(Integer.parseInt(key.substring("MENU_PICK:".length())));return;
        }
        if(skin.isMenuOpen()){
            switch(key){
                case "UP":case "DOWN":
                    // Original fx-991ES SHIFT+MODE contains a second SETTINGS
                    // page, reached by DOWN from item 8 (or UP to go back).
                    // This is the physical menu, never ArcMath app extras.
                    if(!cwProfile && currentMenu!=null){
                        if("DOWN".equals(key) && "ES • SHIFT MODE SETUP".equals(currentMenu.title)
                                && skin.selectedMenuItem()==7){esSetupSecondPage();return;}
                        if("UP".equals(key) && "ES • SETUP PAGE 2".equals(currentMenu.title)
                                && skin.selectedMenuItem()==0){esSetup();return;}
                    }
                    skin.menuMove(key);return;
                case "RIGHT":
                    // Original fx-991CW uses RIGHT to enter a highlighted submenu.
                    if(cwProfile){
                        if(currentMenu!=null&&currentMenu.hasChild(skin.selectedMenuItem()))
                            chooseKeyMenu(skin.selectedMenuItem());
                        return;
                    }
                    skin.menuMove(key);return;
                case "LEFT":
                    // CW nested one-column menus use LEFT to move up a level.
                    if(cwProfile){
                        if(!menuBackStack.isEmpty()){
                            MenuPage previous=menuBackStack.pop();
                            currentMenu=previous;keyMenuHandler=previous.handler;
                            skin.showMenu(previous.title,previous.entries,previous.children,previous.wrap);
                            skin.setMenuSelection(previous.selectedIndex);
                        }else{skin.closeMenu();currentMenu=null;keyMenuHandler=null;}
                        return;
                    }
                    skin.menuMove(key);return;
                case "OK":case "EXE":case "=":chooseKeyMenu(skin.selectedMenuItem());return;
                case "BACK":
                    // Math Box navigation is RESULT -> RESULT TYPE ->
                    // parameter editor -> Math Box app menu. A result shown
                    // from the LCD is not a child of the generic menu stack.
                    if(cwProfile&&currentMenu!=null&&
                            "CW • RESULT TYPE".equals(currentMenu.title)){
                        skin.closeMenu();currentMenu=null;keyMenuHandler=null;
                        menuBackStack.clear();mathBoxSettings();return;
                    }
                    // CW Solver owns these screens. BACK must return to the
                    // preceding solver stage, never leave a blank LCD.
                    if(cwProfile&&currentMenu!=null&&"SOLVER".equals(currentMenu.title)){
                        skin.closeMenu();currentMenu=null;keyMenuHandler=null;
                        menuBackStack.clear();cwSolverInitialValue();return;
                    }
                    if(cwProfile&&currentMenu!=null&&"Solve Target".equals(currentMenu.title)){
                        skin.closeMenu();currentMenu=null;keyMenuHandler=null;
                        menuBackStack.clear();cwSolverEquationEntry();return;
                    }
                    if(!menuBackStack.isEmpty()){
                        MenuPage previous=menuBackStack.pop();
                        currentMenu=previous;keyMenuHandler=previous.handler;
                        skin.showMenu(previous.title,previous.entries,previous.children,previous.wrap);
                        skin.setMenuSelection(previous.selectedIndex);
                    }else{skin.closeMenu();currentMenu=null;keyMenuHandler=null;}
                    return;
                case "HOME":
                    skin.closeMenu();menuBackStack.clear();currentMenu=null;keyMenuHandler=null;
                    if(cwProfile){activeForm=null;skin.closeEntry();cwHome();}return;
                case "AC":skin.closeMenu();menuBackStack.clear();currentMenu=null;keyMenuHandler=null;return;
                default:
                    // fx-991ES offers numbered menus. Original fx-991CW menus
                    // instead require cursor selection plus EXE (unlike later CW+).
                    if(!cwProfile&&key.length()==1&&key.charAt(0)>='1'&&key.charAt(0)<='9'){
                        int i=key.charAt(0)-'1';if(i<skin.menuCount())chooseKeyMenu(i);
                    }
                    return;
            }
        }
        if(skin.isVariableListOpen()){handleVariableKey(key);return;}
        if(skin.isResultPagesOpen()){
            // Original CW MatAns/VctAns pages are calculation results, not a
            // generic paginated help view. An operator starts a new input
            // using the answer register, AC leaves a blank calculation screen,
            // and BACK/left/right exposes the original expression for editing.
            if(cwProfile&&activeGrid==null&&
                    (("MATRIX".equals(mode)&&matrices.containsKey("MatAns"))||
                     ("VECTOR".equals(mode)&&vectors.containsKey("VctAns")))){
                String ansRegister="MATRIX".equals(mode)?"MatAns":"VctAns";
                if(key.equals("AC")){
                    skin.closeResultPages();expr.setLength(0);cursor=0;
                    editUndo.clear();refresh();return;
                }
                if(key.equals("BACK")||key.equals("LEFT")||key.equals("RIGHT")){
                    skin.closeResultPages();cursor=expr.length();refresh();return;
                }
                if(key.equals("+")||key.equals("−")||key.equals("×")||key.equals("÷")){
                    skin.closeResultPages();expr.setLength(0);expr.append(ansRegister);
                    cursor=expr.length();editUndo.clear();insert(key);return;
                }
            }
            if(cwProfile&&"DISTRIBUTION".equals(mode)&&cwDistributionResultKind>=0&&
                    ("BACK".equals(key)||"EXE".equals(key)||"OK".equals(key)||"AC".equals(key))){
                skin.closeResultPages();distributionVariable(cwDistributionResultKind);return;
            }
            if(cwProfile&&"EQUATION".equals(mode)&&cwSolverLast!=null&&activeGrid==null){
                if("BACK".equals(key)||"LEFT".equals(key)){
                    skin.closeResultPages();cwSolverInitialValue();return;
                }
                if("EXE".equals(key)||"OK".equals(key)||"AC".equals(key)){
                    skin.closeResultPages();cwSolverEquationEntry();return;
                }
            }
            switch(key){
                case "UP":case "LEFT":skin.resultPageMove(-1);return;
                case "DOWN":case "RIGHT":case "RESULT_NEXT":skin.resultPageMove(1);return;
                case "EXE":case "=":case "OK":
                    // Casio polynomial/equation workflow: EXE after the final
                    // result returns to the coefficient editor, retaining values.
                    if(activeGrid!=null&&skin.selectedResultPage()==skin.resultPageCount()-1){
                        skin.closeResultPages();skin.showGrid(activeGrid.title,activeGrid.editor);
                    }else skin.resultPageMove(1);
                    return;
                case "BACK":
                    skin.closeResultPages();
                    if(activeGrid!=null)skin.showGrid(activeGrid.title,activeGrid.editor);
                    return;
                case "HOME":skin.closeResultPages();activeGrid=null;if(cwProfile)cwHome();return;
                case "AC":skin.closeResultPages();
                    if(activeGrid!=null){
                        // AC from the displayed Ratio result returns to the
                        // existing coefficients. Only AC inside the editor resets to 1.
                        skin.showGrid(activeGrid.title,activeGrid.editor);
                    }
                    return;
                default:return;
            }
        }
        if(activeGrid!=null){handleGridKey(key);return;}
        if(activeForm!=null){handleFormKey(key);return;}
        if(skin.isDistributionOpen()){handleDistributionKey(key);return;}
        if(skin.isStatisticsOpen()){handleStatisticKey(key);return;}

        if(key.startsWith("APP:")){
            int index=Integer.parseInt(key.substring(4));skin.closeHome();launchCW(index);return;
        }
        if(cwProfile&&skin.isHomeOpen()){
            switch(key){
                case "SETTINGS":skin.showInfo("CW • GET STARTED",
                        "Select an application with arrows, then EXE.\nSETTINGS opens Calc Settings, System Settings and Reset inside apps.\nArcMath Studio preferences: SETTINGS > System Settings.");return;
                case "HOME":skin.showHome();return; // HOME always opens HOME; never closes it
                case "BACK":case "AC":skin.closeHome();return;
                case "UP":case "DOWN":case "LEFT":case "RIGHT":skin.homeMove(key);return;
                case "OK":case "EXE":skin.closeHome();launchCW(skin.selectedHome());return;
                default:return;
            }
        }
        if(cwProfile&&skin.isSheetOpen()){
            switch(key){
                case "HOME":cancelSheetPaste();skin.closeSheet();cwHome();return;
                case "BACK":if(!sheetPasteFrom.isEmpty()){cancelSheetPaste();return;}
                    skin.closeSheet();return;
                case "UP":case "DOWN":case "LEFT":case "RIGHT":
                    skin.sheetMove(key);refreshSheetPreview();return;
                case "SHEET_SELECT":refreshSheetPreview();return;
                case "EXE":case "OK":case "SHEET_EDIT":
                    if(!sheetPasteFrom.isEmpty())pasteSelectedSheetCell();
                    else editSelectedSheetCell();return;
                case "TOOLS":if(sheetPasteFrom.isEmpty())spreadsheet();return;
                case "CATALOG":if(sheetPasteFrom.isEmpty())catalog();return;
                case "VARIABLE":variablesMenu();return;
                case "SHIFT":shift=!shift;alpha=false;refresh();return;
                case "DEL":
                    // CW Spreadsheet deletes the selected cell immediately.
                    if(sheetPasteFrom.isEmpty()){
                        sheet.put(skin.selectedCell(),"");refreshSheetPreview();
                    }
                    return;
                case "AC":
                    if(shift){powerOff();return;}
                    if(!sheetPasteFrom.isEmpty()){cancelSheetPaste();return;}
                    showKeyMenu("CLEAR " + skin.selectedCell()+"?",new String[]{"Cancel", "Clear selected cell"},i->{
                        if(i==1){sheet.put(skin.selectedCell(),"");refreshSheetPreview();}
                    });return;
                default:
                    // A first digit opens a fresh LCD cell-entry field rather than
                    // appending to the stored floating-point string (1.0 + 2 != 12).
                    // This preserves multi-digit constants and normal editing.
                    if(key.length()==1&&(Character.isDigit(key.charAt(0))||key.equals(".")||key.equals("="))){
                        beginSheetCellEntry(key);return;
                    }
                    return;
            }
        }
        if(cwProfile&&skin.isPlotOpen()&&(key.equals("BACK")||key.equals("AC")||key.equals("HOME"))){
            skin.closePlot();if(key.equals("HOME"))cwHome();return;
        }
        // CW keys are interpreted before the shared ES scientific keyboard mapping.
        if(!powered){if("ON".equals(key)){powered=true;refresh();}return;}
        if("DETAIL".equals(key)){showFullResult();return;}
        // Number-format prompt follows ES SHIFT MODE 6/7/8 just like the
        // physical calculator: the next number key is the format selection.
        if(!pendingNumberFormat.isEmpty()){
            if(key.equals("AC")||key.equals("ON")){pendingNumberFormat="";skin.setKeyPrompt("");return;}
            if(key.length()==1&&Character.isDigit(key.charAt(0))){finishEsFormat(key.charAt(0)-'0');return;}
            return;
        }
        if(!pendingMemory.isEmpty()){
            if(key.equals("AC")||key.equals("ON")){pendingMemory="";skin.setKeyPrompt("");return;}
            String id=PhysicalKeyMap.esMemoryLetter(key);
            if(id!=null){
                String prompt=pendingMemory;pendingMemory="";skin.setKeyPrompt("");
                if(prompt.equals("STO")){
                    vars.put(id,last);store();setAnswer(id.toUpperCase(Locale.US)+" ← "+display.complex(last));
                }else{
                    Complex val=vars.get(id);
                    setAnswer(id.toUpperCase(Locale.US)+" = "+display.complex(val));
                }
            }
            return;
        }
        if("BASE-N".equals(mode)&&physicalBase!=null&&!modeMenu){
            handlePhysicalBaseKey(key);
            return;
        }
        if(cwProfile){
            // SHIFT is a real modifier even for CW keys such as HOME/SETTINGS.
            if(shift&&!"SHIFT".equals(key)){
                shift=false;refresh();
                // SHIFT does not hijack HOME for ArcMath-specific style changes.
                // The style selector lives under SETTINGS > System Settings.
                shiftAction(key);return;
            }
            switch(key){
                case "HOME":cwHome();return;
                case "BACK":
                    if(cwFormatConverted&&formatResultReady&&cwFormatOriginalOutput!=null){
                        String original=cwFormatOriginalOutput;
                        cwFormatConverted=false;cwFormatOriginalOutput=null;
                        setAnswer(original);return;
                    }
                    if(statCalcActive){returnToStatisticsEditor();return;}
                    cwHome();return;
                case "OK":equalsKey();return;
                case "SETTINGS":setup();return;
                case "VARIABLE":if(mode.equals("VECTOR"))vector();else if(mode.equals("MATRIX"))matrix();else variablesMenu();return;
                case "FUNCTION":functionMemory();return;
                case "CATALOG":catalog();return;
                case "TOOLS":cwTools();return;
                case "FORMAT":formatMenu();return;
                case "EXE":key="=";break;
                default:break;
            }
        }
        if(modeMenu){
            if(key.length()==1 && key.charAt(0)>='1' && key.charAt(0)<='8'){
                modeMenu=false;chooseMode(key.charAt(0)-'1');return;
            }
            if("AC".equals(key)||"MODE".equals(key)){modeMenu=false;refresh();return;}
            return;
        }
        if("SHIFT".equals(key)){shift=!shift;alpha=false;refresh();return;}
        if("ALPHA".equals(key)){alpha=!alpha;shift=false;refresh();return;}
        if("MODE".equals(key)){boolean useShift=shift;shift=false;refresh();if(useShift)setup();else{modeMenu=true;setAnswer("Select mode 1–8");}return;}
        if("LEFT".equals(key)||"RIGHT".equals(key)){
            postResultReady=false;
            if(naturalDisplay&&hasMathSelection()){
                cursor="LEFT".equals(key)?mathSelectionFrom:mathSelectionTo;
                mathSelectionFrom=-1;mathSelectionTo=-1;refresh();return;
            }
            if(naturalDisplay){
                MathIOEditingSession session=currentMathIO();
                session.navigate(key);cursor=session.caret();
            }else cursor=Math.max(0,Math.min(expr.length(),cursor+(key.equals("LEFT")?-1:1)));
            refresh();return;
        }
        if("UP".equals(key)||"DOWN".equals(key)){
            postResultReady=false;
            if(hasMathSelection()){mathSelectionFrom=-1;mathSelectionTo=-1;}
            if(naturalDisplay){
                MathIOEditingSession session=currentMathIO();
                if(session.navigate(key)){cursor=session.caret();refresh();return;}
            }
            browse(key.equals("UP")?-1:1);return;
        }
        if(shift){shift=false;refresh();shiftAction(key);return;}
        if(alpha){alpha=false;refresh();alphaAction(key);return;}
        // MathI INS captures the complete previous atom for functions.
        // Unrelated keys cancel the one-shot operation.
        if(pendingNaturalIns && (key.equals("sin")||key.equals("cos")||key.equals("tan")||
                key.equals("log")||key.equals("ln"))){
            pendingNaturalIns=false;skin.setKeyPrompt("");
            final String insFunction=key;mathTransaction(session->session.wrapPrevious(insFunction));return;
        }
        if(pendingNaturalIns&&!key.equals("√")){
            pendingNaturalIns=false;skin.setKeyPrompt("");
        }
        switch(key){
            case "ON":postResultReady=false;formatResultReady=false;editUndo.clear();expr.setLength(0);cursor=0;mathSelectionFrom=-1;mathSelectionTo=-1;setAnswer("0");break;
            case "AC":postResultReady=false;formatResultReady=false;editUndo.record(expr.toString(),cursor);expr.setLength(0);cursor=0;mathSelectionFrom=-1;mathSelectionTo=-1;setAnswer("0");break;
            case "DEL":postResultReady=false;if(hasMathSelection()){
                deleteMathSelection();break;
            }if(cursor>0){
                if(naturalDisplay)mathTransaction(MathIOEditingSession::backspace);
                else{editUndo.record(expr.toString(),cursor);expr.deleteCharAt(--cursor);refresh();}
            }break;
            case "=":equalsKey();break;
            case "Ans":insert("ans");break;
            case "×10ˣ":insert("E");break;
            case "×":insert("×");break;
            case "÷":insert("÷");break;
            case "−":insert("−");break;
            case "(-)":insert("-");break;
            case "x⁻¹":insert("^(-1)");break;
            case "a b/c":templateKey("a b/c");break;
            case "log□":if(naturalDisplay)templateKey("log□");else insert("logab(");break;
            case "√":templateKey("√");break;
            case "x²":beginAfterResult(true);if(naturalDisplay)mathTransaction(session->session.fixedPower(2));
                else insert("^2");break;
            case "xʸ":templateKey("xʸ");break;
            case ")":if(naturalDisplay)mathTransaction(MathIOEditingSession::closeTemplate);
                else insert(")");break;
            case "log":insert("log(");break;
            case "ln":insert("ln(");break;
            case "hyp":hyp=!hyp;setAnswer(hyp?"HYP active: choose sin/cos/tan":"HYP off");break;
            case "sin":case "cos":case "tan":insert(key+(hyp?"h":"")+"(");hyp=false;break;
            case "°′″":insert("°");break; // ES dedicated DMS key inserts input separator
            case "RCL":if(cwProfile)recall();else beginEsMemory("RCL");break;
            case "ENG":if(mode.equals("CMPLX")){insert("i");}else{engineering=true;showEngineering();}break;
            case "S⇔D":toggleFraction();break;
            case "M+":adjustMemory(1);break;
            case "CALC":calculateSubstitution();break;
            case "∫":if(naturalDisplay)mathTransaction(MathIOEditingSession::integral);
                else calculus(false);break;
            case "d/dx":if(naturalDisplay)mathTransaction(MathIOEditingSession::derivative);
                else derivative();break;
            case "nCr":combination(true);break;
            case "nPr":combination(false);break;
            case "x!":insert("!");break;
            default:insert(key);
        }
    }
    private void alphaAction(String key){
        String mapped=PhysicalKeyMap.alphaToken(key);
        if(mapped!=null){insert(mapped);return;}
        // Unmarked ES keys cannot insert a fictitious alternate variable.
        // Ignore the unmatched ALPHA combination rather than silently inserting
        // a different value than the red legend claims.
        setAnswer("No ALPHA function for this key");
    }
    private void insertModeKey(){
        if(naturalDisplay){
            pendingNaturalIns=true;
            skin.setKeyPrompt("INS • choose an argument function");
            refresh();
        }else{
            overwrite=!overwrite;
            refresh();
        }
    }
    private void shiftAction(String key){
        // CW SHIFT + LEFT / RIGHT moves outside a mixed, integral or summation
        // template in natural input. Do not insert literal arrow tokens.
        if(cwProfile&&(key.equals("LEFT")||key.equals("RIGHT"))){
            if(naturalDisplay){
                MathIOEditingSession session=currentMathIO();
                session.jumpOutside(key.equals("RIGHT"));cursor=session.caret();
            }
            refresh();return;
        }
        // HYP followed by SHIFT + trig selects inverse hyperbolic functions.
        if(hyp&&(key.equals("sin")||key.equals("cos")||key.equals("tan"))){
            insert("a"+key+"h(");hyp=false;return;
        }
        // Structural MathI is handled before the legacy one-line SHIFT token
        // mapping. CW and ES differ for SHIFT+x²; do not conflate them.
        if(naturalDisplay&&key.equals("log")){
            mathTransaction(MathIOEditingSession::tenPower);return;
        }
        if(naturalDisplay&&!cwProfile&&key.equals("x²")){
            beginAfterResult(true);mathTransaction(session->session.fixedPower(3));return;
        }
        // This same mapping supplies the printed gold secondary legends.
        if(!cwProfile&&key.equals("log□")){insert("logb(");return;}
        if(naturalDisplay&&!cwProfile&&key.equals("√")){
            mathTransaction(session->session.insertTemplate("cbrt()",5));return;
        }
        if(naturalDisplay&&((cwProfile&&key.equals("√"))||(!cwProfile&&key.equals("xʸ")))){
            mathTransaction(session->session.insertTemplate("nroot(,)",6));return;
        }
        if(naturalDisplay&&cwProfile&&key.equals("(-)")){
            mathTransaction(session->session.insertTemplate("abs()",4));return;
        }
        String mapped=PhysicalKeyMap.shiftToken(cwProfile,key);
        if(mapped!=null){
            if("nPr".equals(mapped)||"nCr".equals(mapped))combination("nCr".equals(mapped));
            else insert(mapped);
            return;
        }
        if(cwProfile&&"FUNCTION".equals(key)){functionMemory();return;}
        if(cwProfile&&"FORMAT".equals(key)){formatMenu();return;}
        if(cwProfile&&"x".equals(key)){
            // Original SHIFT+QR entry point. Render a standards-compliant QR,
            // never claim the proprietary ClassPad handoff format is reproduced.
            cwShowQr();return;
        }
        if("a b/c".equals(key)){mixedFractionKey();return;}
        switch(key){
            case "AC":powerOff();break;
            case "MODE":setup();break;
            case "DEL":
                // INS is printed above DEL on both original physical keypads.
                insertModeKey();
                break;
            case "RCL":if(cwProfile)saveMemory();else beginEsMemory("STO");break;
            case "M+":adjustMemory(-1);break;
            case "CALC":solveNumeric();break;
            case "∫":if(naturalDisplay)mathTransaction(MathIOEditingSession::summation);
                else sigma();break;
            case "x⁻¹":insert("!");break;
            case "√":insert("cbrt(");break;
            case "x²":beginAfterResult(true);if(naturalDisplay)mathTransaction(session->session.fixedPower(3));
                else insert("^3");break;
            case "a b/c":mixedFractionKey();break;
            case "log□":insert("logb(");break;
            case "xʸ":insert("root(");break;
            case "log":if(naturalDisplay)mathTransaction(MathIOEditingSession::tenPower);
                else insert("10^(");break;
            case "ln":insert("exp(");break;
            case "sin":insert(hyp?"asinh(":"asin(");hyp=false;break;
            case "cos":insert(hyp?"acosh(":"acos(");hyp=false;break;
            case "tan":insert(hyp?"atanh(":"atan(");hyp=false;break;
            case "3":if(cwProfile)insert("3");else{mode="BASE-N";baseN();}break;
            case ")":insert(",");break;
            case "ENG":insert("∠");break;
            case "Ans":if(!cwProfile)showKeyMenu("ES • DRG▶",new String[]{"°  Degree","ʳ  Radian","ᵍ  Gradian"},
                j->insertTaggedAngle(new String[]{"angledeg","anglerad","anglegrad"}[j]));break;
            case "7":constants();break;
            case "8":conversions();break;
            case "9":clearMenu();break;
            case "1":if(statTable!=null)statsTools();else setAnswer("Select STAT mode first");break;
            case "S⇔D":if(!cwProfile)toggleMixedImproperResult();else formatMenu();break;
            default:
                // An unprinted SHIFT combination must not silently execute
                // the unshifted key (which can alter the calculation).
                refresh();
        }
    }
    private void clearMenu(){
        showKeyMenu("ES • CLR",new String[]{"Cancel","Clear setup (angle, format)","Clear all memories","Clear all"},i->{
            if(i==0)return;
            if(i==1||i==3){angle=Expression.Angle.DEG;display.set(DisplayFormat.Mode.NORM1,4);sheet.setAngle(angle);
                getPreferences(0).edit().putString("angle",angle.name()).putString("formatMode","NORM1").putInt("formatDigits",4).apply();}
            if(i==2||i==3){for(String k:vars.keySet())vars.put(k,Complex.ZERO);last=Complex.ZERO;
                vars.put("ans",last);matrices.clear();vectors.clear();persistRegisters();store();}
            setAnswer("CLR complete");
        });
    }
    private void browse(int direction){
        postResultReady=false;
        if(history.isEmpty())return;
        histAt=Math.max(0,Math.min(history.size()-1,(histAt<0?history.size():histAt)+direction));
        String source=history.get(histAt);
        expr.setLength(0);expr.append(source);cursor=expr.length();setAnswer(historyAnswers.get(histAt));
    }
    private void chooseMode(int which){
        postResultReady=false;statCalcActive=false;editUndo.clear();
        // Original fx-991ES guide: switching calculation modes clears its
        // calculation-expression history, but does not clear Ans/registers.
        history.clear();historyAnswers.clear();histAt=-1;
        expr.setLength(0);cursor=0;error=false;errorCaret=-1;
        mode=new String[]{"COMP","CMPLX","STAT","BASE-N","EQN","MATRIX","TABLE","VECTOR"}[which];
        physicalBase=null;
        modeMenu=false;setAnswer("Mode: "+mode);
        if(which!=2){statTable=null;skin.closeStatistics();}
        if(which==2)statistics();if(which==3)baseN();if(which==4)equations();
        if(which==5)matrix();if(which==6)table();if(which==7)vector();
    }
    /** Full-screen readout for long answers clipped by the physical-style LCD. */
    private void showFullResult(){
        String raw="EXPRESSION\n"+expr+"\nRESULT\n"+output.replace("   ","\n");
        StringBuilder lines=new StringBuilder();
        for(String line:raw.split("\n",-1)){
            if(line.isEmpty()){lines.append('\n');continue;}
            while(line.length()>44){lines.append(line,0,44).append('\n');line=line.substring(44);}
            lines.append(line).append('\n');
        }
        skin.showInfo("FULL RESULT", lines.toString());
    }
    /** Each key is a native Android Button in this optional TalkBack-friendly control surface. */
    private void accessibleKeypad(){
        String[] keys={"SHIFT","ALPHA","ON","AC","DEL","MODE","sin","cos","tan","log","ln","√",
                "x²","xʸ","x⁻¹","(",")","S⇔D","7","8","9","×","÷","Ans",
                "4","5","6","+","−","×10ˣ","1","2","3","(-)","°′″","hyp",
                "0",".","π","x!","nCr","nPr","=","HOME","FUNCTION","CATALOG","LEFT","RIGHT"};
        ScrollView scroll=new ScrollView(this);LinearLayout container=new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);container.setPadding(8,8,8,8);
        TextView result=new TextView(this);result.setTextSize(15);result.setTextIsSelectable(true);
        result.setText("Calculation: "+expr+"\nAnswer: "+output);
        container.addView(result);
        for(int row=0;row<(keys.length+5)/6;row++){
            LinearLayout line=new LinearLayout(this);line.setOrientation(LinearLayout.HORIZONTAL);
            for(int col=0;col<6;col++){
                int i=row*6+col;if(i>=keys.length)break;
                String name=keys[i];Button b=feedbackButton();b.setText(name);b.setTextSize(12);b.setAllCaps(false);
                b.setContentDescription("Calculator key "+name);
                b.setOnClickListener(v->{
                    try{if(name.equals("HOME"))cwHome();else if(name.equals("π"))insert("π");else if(name.equals("x!"))insert("!");else onKey(name);
                        result.setText("Calculation: "+expr+"\nAnswer: "+output);
                    }catch(Exception error){result.setText("Error: "+error.getMessage());}
                });
                line.addView(b,new LinearLayout.LayoutParams(0,Math.round(50*getResources().getDisplayMetrics().density),1));
            }container.addView(line);
        }
        scroll.addView(container);
        new AlertDialog.Builder(this).setTitle("Accessible scientific keys").setView(scroll)
                .setPositiveButton("Close",null).show();
    }
    private void selectStyle(){
        // The same first-launch switcher is also accessible from calculator settings.
        activeForm=null;skin.closeEntry();skin.showProfileChooser();
    }
    private static final String[] CW_APPS={"Calculate","Statistics","Distribution","Spreadsheet","Table","Equation","Inequality","Complex","Base-N","Matrix","Vector","Ratio","Math Box"};
    private static final String[] CW_ICONS={"∑","σ","P","▦","f","x","≤","i","16","▤","→","a:b","⚄"};
    /** HOME is drawn inside the calculator LCD and navigated with the physical keys. */
    private void cwHome(){
        if(enhancedProfile){
            activeForm=null;activeGrid=null;skin.closeEntry();skin.closeGrid();
            skin.closeEnhancedGraph();skin.showAdvancedStudioHome();return;
        }
        postResultReady=false;
        sheetGrabActive=false;
        cancelSheetPaste();
        statCalcActive=false;editUndo.clear();
        // Per CW manual, HOME exits Spreadsheet and discards its cells.
        sheet.clear();skin.closeNumberTable();skin.closeDistribution();activeDistribution=null;
        // f(x)/g(x) survive HOME (including a switch to another CW app).
        // Their reset belongs to AC in Table, Reset, and input/output changes.
        if(!enhancedProfile){history.clear();historyAnswers.clear();histAt=-1;}
        else histAt=history.size(); // Enhanced: persistent history across HOME.
        // MatAns/VctAns survive viewing HOME; a switch to a DIFFERENT
        // calculator app invalidates the two transient answer registers.
        skin.showHome();
    }
    private void launchCW(int index){
        if(index<0||index>=CW_APPS.length)throw new IllegalArgumentException("Invalid app");
        // Original CW Table Type persists when selecting another app; Table
        // Range and generated values do not. Returning to the same Table app
        // from HOME does not count as selecting a different app.
        if("TABLE".equals(mode)&&index!=4){
            tableStart=1;tableEnd=5;tableStep=1;
            activeNumberTable=null;
        }
        String nextApp=CW_APPS[index].toUpperCase(Locale.US);
        if(!mode.equals(nextApp)){
            matrices.remove("MatAns");vectors.remove("VctAns");
        }
        mode=nextApp;postResultReady=false;formatResultReady=false;modeMenu=false;physicalBase=null;
        skin.closeDistribution();activeDistribution=null;cwDistributionResultKind=-1;
        expr.setLength(0);cursor=0;
        setAnswer((enhancedProfile?"Scientific app: ":"CW app: ")+CW_APPS[index]);
        switch(index){
            case 1:statistics();break;
            case 2:distribution();break;
            case 3:openSheet();break;
            case 4:table();break;
            case 5:equations();break;
            case 6:inequality();break;
            case 8:baseN();break;
            case 9:setAnswer("MATRIX • Press VARIABLE to define a matrix");break;
            case 10:
                setAnswer("VECTOR • Press VARIABLE to define a vector");break;
            case 11:ratio();break;
            case 12:mathBox();break;
            default:break;
        }
    }
    private void undoExpression(boolean redo){
        try{
            ExpressionUndo.State prior=redo?editUndo.redo(expr.toString(),cursor):
                    editUndo.undo(expr.toString(),cursor);
            MathIODocument restored=MathIODocument.parse(prior.expression);
            expr.setLength(0);expr.append(restored.serialize());cursor=restored.snap(prior.cursor);
            mathSelectionFrom=-1;mathSelectionTo=-1;
            refresh();
        }catch(IllegalArgumentException ex){setAnswer(ex.getMessage());}
    }
    private void cwTools(){
        // Physical TOOLS contains app-specific operations only. NovaCalc
        // additions live under a long-press of the app's black header.
        if(mode.equals("STATISTICS")){statsTools();return;}
        if(mode.equals("MATRIX")){matrix();return;}
        if(mode.equals("EQUATION")){equations();return;}
        if(mode.equals("VECTOR")){
            showKeyMenu("VECTOR • TOOLS",new String[]{"Define Vector","Vector Calc","View registers"},i->{
                if(i==0)vector();else if(i==1)vectorOperations();else showSavedVectors();
            });return;
        }
        if(mode.equals("SPREADSHEET")){spreadsheet();return;}
        if(mode.equals("TABLE")){tableTools();return;}
        // Complex output preferences belong to SETTINGS > Calc Settings, not
        // a replacement for the physical app TOOLS list.
        showKeyMenu(mode+" • TOOLS",new String[]{"Undo"},i->undoExpression(editUndo.canRedo()));
    }
    /** Enhanced-only launcher. The original CW TOOLS/CATALOG definitions are unchanged. */
    private void enhancedTools(){
        if(!enhancedProfile)return;
        // The tools launcher can be tapped while an information page is open.
        // Close it before presenting an actionable menu, or INFO steals EXE.
        skin.closeInfo();
        showKeyMenu("ARCMATH ADVANCED • TOOLS",new String[]{
            "Scientific apps • 13 tools", "History • reopen expression",
            "Inspect complete result", "Readable display controls",
            "Power & CALC extras", "Spreadsheet extensions",
            "Complex output extensions", "Math Box visual extras",
            "Open graph studio", "Change calculator profile",
            "Everyday practical tools", "Unified math workbench • direct editors",
            "Share current Advanced expression by QR", "Import graph from scanned QR text",
            "ClassWiz QR interoperability • inspect captured link"},i->{
            switch(i){
                case 0:showKeyMenu("ADVANCED • SCIENTIFIC APPS",CW_APPS,j->{
                    // Same app-switch cleanup rules as HOME, but keep enhanced history.
                    activeForm=null;activeGrid=null;skin.closeEntry();skin.closeGrid();
                    cwHome();skin.closeHome();launchCW(j);
                });break;
                case 1:enhancedHistory();break;
                case 2:enhancedResultInspector();break;
                case 3:enhancedDisplayControls();break;
                case 4:arcMathCalculateExtras();break;
                case 5:arcMathSpreadsheetExtras();break;
                case 6:arcMathComplexExtras();break;
                case 7:mathBoxExtras();break;
                case 8:openEnhancedGraph();break;
                case 9:selectStyle();break;
                case 10:openPracticalTools();break;
                case 11:advancedToolsHub();break;
                case 12:advancedShareQr();break;
                case 13:advancedImportGraphQr();break;
                case 14:advancedInspectCasioQr();break;
            }
        });
    }

    /** Independent Advanced 2D vector-field laboratory. Input edits never change
     * scientific calculator registers or the user's saved graph workspace. */
    private void advancedPhasePortraitStudio(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        int pad=Math.round(12*getResources().getDisplayMetrics().density);
        body.setPadding(pad,pad,pad,pad);
        TextView introduction=new TextView(this);
        introduction.setText("Autonomous system: dx/dt = P(x,y), dy/dt = Q(x,y). " +
            "Draw to apply input changes, then tap the plot to add a trajectory. " +
            "Equilibrium classification is local linearization, not a global stability proof.");
        introduction.setTextSize(14);body.addView(introduction);
        String[] labels={"dx/dt = P(x,y)","dy/dt = Q(x,y)",
                         "Minimum x","Maximum x","Minimum y","Maximum y"};
        String[] initial={"-y","x","-6","6","-6","6"};
        EditText[] inputs=new EditText[labels.length];
        for(int i=0;i<inputs.length;i++){
            TextView prompt=new TextView(this);prompt.setText(labels[i]);body.addView(prompt);
            EditText edit=new EditText(this);edit.setSingleLine(true);
            edit.setInputType(InputType.TYPE_CLASS_TEXT);edit.setText(initial[i]);
            edit.setContentDescription("Advanced phase portrait • "+labels[i]);
            body.addView(edit);inputs[i]=edit;
        }
        AdvancedPhasePortrait.Model first=AdvancedPhasePortrait.create(
            initial[0],initial[1],-6,6,-6,6,angle,vars);
        AdvancedPhaseCanvas canvas=new AdvancedPhaseCanvas(this,first);
        canvas.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,Math.round(360*getResources().getDisplayMetrics().density)));
        body.addView(canvas);
        TextView result=new TextView(this);result.setTextSize(15);result.setTextIsSelectable(true);
        result.setText("Tap the field to add a trajectory. This is the oscillator x'=-y, y'=x.");
        body.addView(result);
        final AdvancedPhasePortrait.Model[] model={first};
        final String[][] currentInput={initial.clone()};
        canvas.onSelection((x,y,feedback)->{
            if(!advancedSameInput(inputs,currentInput[0])){
                result.setText("Field input was edited. Press Draw / Update to apply new equations.\n"+feedback);
            }else result.setText(feedback);
        });
        Button draw=feedbackButton();draw.setText("Draw / Update field");body.addView(draw);
        Button equilibrium=feedbackButton();equilibrium.setText("Equilibrium at selected point");body.addView(equilibrium);
        Button clear=feedbackButton();clear.setText("Clear trajectories");body.addView(clear);
        Button copy=feedbackButton();copy.setText("Copy trajectory CSV");body.addView(copy);
        draw.setOnClickListener(view->{
            try{
                String[] values=advancedFormValues(inputs);
                AdvancedPhasePortrait.Model next=AdvancedPhasePortrait.create(values[0],values[1],
                    Double.parseDouble(values[2]),Double.parseDouble(values[3]),
                    Double.parseDouble(values[4]),Double.parseDouble(values[5]),angle,vars);
                canvas.setModel(next);model[0]=next;currentInput[0]=values;
                result.setText("Field updated: "+next.field(17,17).size()+
                    " valid arrows. Tap anywhere to add trajectories.");
            }catch(RuntimeException failure){
                result.setText("Cannot update field; previous graph retained. "+failure.getMessage());
            }
        });
        equilibrium.setOnClickListener(view->{
            if(!advancedSameInput(inputs,currentInput[0])){
                result.setText("Inputs have changed. Press Draw / Update before analyzing.");return;
            }
            try{
                AdvancedPhasePortrait.Equilibrium eq=model[0].equilibrium(
                    canvas.selectedX(),canvas.selectedY());
                result.setText(eq.readable());advancedResults.add("Phase portrait equilibrium",eq.readable());
            }catch(RuntimeException bad){result.setText("Equilibrium unavailable: "+bad.getMessage());}
        });
        clear.setOnClickListener(view->{canvas.clearTrajectories();result.setText("Trajectories cleared; vector field retained.");});
        copy.setOnClickListener(view->{
            if(!advancedSameInput(inputs,currentInput[0])){
                result.setText("Inputs changed. Press Draw / Update before exporting.");return;
            }
            if(canvas.lastTrajectory().isEmpty()){
                result.setText("Tap the field first to create a trajectory.");return;
            }
            advancedCopy("Phase portrait trajectory CSV",model[0].trajectoryCsv(canvas.lastTrajectory()));
        });
        Button notebook=feedbackButton();notebook.setText("Send trajectory XY to Linked Notebook");
        body.addView(notebook);
        notebook.setOnClickListener(view->{
            if(!advancedSameInput(inputs,currentInput[0])){
                result.setText("Inputs changed. Press Draw / Update before importing.");return;
            }
            if(canvas.lastTrajectory().size()<2){
                result.setText("Tap a seed to generate at least two trajectory points.");return;
            }
            final String sampled;
            try{sampled=model[0].trajectoryXYcsv(canvas.lastTrajectory(),63);}
            catch(RuntimeException invalid){result.setText(invalid.getMessage());return;}
            new AlertDialog.Builder(this).setTitle("Replace notebook XY cells?")
                .setMessage("Importing this phase trajectory will replace the current worksheet cells. " +
                    "Save the Advanced project if you want to keep them.")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Import XY",(d,which)->{
                    try{int rows=advancedLinkedWorkbook().importXYcsv(sampled);
                        advancedNotebookSaved();
                        result.setText("Imported "+rows+" trajectory samples into the Linked Notebook. " +
                            "The original phase field and graph workspace were preserved.");}
                    catch(RuntimeException invalid){result.setText("Worksheet unchanged: "+invalid.getMessage());}
                }).show();
        });
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        new AlertDialog.Builder(this).setTitle("ADVANCED • VECTOR FIELD & PHASE PORTRAIT")
            .setView(scroll).setPositiveButton("Back to Studio",null).show();
    }
    private static String[] advancedFormValues(EditText[] input){
        String[] result=new String[input.length];
        for(int i=0;i<input.length;i++)result[i]=input[i].getText().toString().trim();
        return result;
    }
    private static boolean advancedSameInput(EditText[] input,String[] expected){
        return java.util.Arrays.equals(advancedFormValues(input),expected);
    }

    /** Original graph gallery: multi-family with transactional Add/Replace actions. */
    private void advancedGraphGallery(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        AdvancedGraphGallery.Example[] items=AdvancedGraphGallery.Example.values();
        String[] names=new String[items.length];for(int i=0;i<items.length;i++)names[i]=items[i].label();
        new AlertDialog.Builder(this).setTitle("ADVANCED • GRAPH GALLERY")
            .setItems(names,(dialog,index)->{
                AdvancedGraphGallery.Example selected=items[index];
                new AlertDialog.Builder(this).setTitle(selected.title)
                    .setMessage("Graph type: "+selected.kind+". Add to current workspace or start a new one? " +
                        "Existing graphs are preserved unless Replace is chosen.")
                    .setNeutralButton("Add",(d,w)->advancedApplyGraphGallery(selected,false))
                    .setPositiveButton("Replace",(d,w)->advancedApplyGraphGallery(selected,true))
                    .setNegativeButton("Cancel",null).show();
            }).setNegativeButton("Close",null).show();
    }
    private void advancedApplyGraphGallery(AdvancedGraphGallery.Example selected,boolean replace){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        try{
            EnhancedGraphWorkspace candidate=AdvancedGraphGallery.apply(enhancedGraph,selected,
                angle,vars,replace);
            advancedPreviousGraph=enhancedGraph==null?null:enhancedGraph.saveState();
            enhancedGraph=candidate;enhancedGraphSelected=0;
            advancedLinkedWorkbook().attachGraph(enhancedGraph);
            refreshEnhancedGraph();saveAdvancedRecovery();
        }catch(RuntimeException failure){skin.showInfo("ADVANCED • GRAPH GALLERY",
            "Nothing changed: "+(failure.getMessage()==null?"Invalid plot":failure.getMessage()));}
    }
    /** Only exact bounded polynomials are presented as symbolic graph results. */
    private void advancedSymbolicPlot(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        new AlertDialog.Builder(this).setTitle("ADVANCED • SYMBOLIC GRAPH LAB")
            .setItems(new String[]{"Exact derivative and plot", "Exact antiderivative and plot",
                "Simplify polynomial (exact)","Factor polynomial over rational roots",
                "Elementary derivative and plot (RAD only)"},(d,which)->{
                advancedLabForm("Symbolic polynomial",new String[]{"Polynomial in x"},
                    new String[]{"x^3-3*x"},
                    "Exact rational polynomial algebra (degree ≤12). Plot operations add a new curve; " +
                    "results are checked before replacing the graph workspace.",values->{
                        if(which==2)return AdvancedPolynomialCas.solve("SIMPLIFY",values[0],"");
                        if(which==3)return AdvancedPolynomialCas.solve("FACTOR_RATIONAL",values[0],"");
                        if(which==4){
                            String result=AdvancedSymbolicDerivative.derivative(values[0]);
                            EnhancedGraphWorkspace candidate=AdvancedSymbolicPlot.plotElementary(enhancedGraph,
                                values[0],angle,vars,false);
                            advancedPreviousGraph=enhancedGraph==null?null:enhancedGraph.saveState();
                            enhancedGraph=candidate;advancedLinkedWorkbook().attachGraph(enhancedGraph);
                            refreshEnhancedGraph();saveAdvancedRecovery();
                            return "Symbolic derivative (RAD): "+result;
                        }
                        AdvancedSymbolicPlot.Operation op=which==0?
                            AdvancedSymbolicPlot.Operation.DERIVATIVE:
                            AdvancedSymbolicPlot.Operation.ANTIDERIVATIVE;
                        AdvancedSymbolicPlot.Result result=AdvancedSymbolicPlot.transform(values[0],op);
                        EnhancedGraphWorkspace candidate=AdvancedSymbolicPlot.plot(enhancedGraph,
                            values[0],op,angle,vars,false);
                        advancedPreviousGraph=enhancedGraph==null?null:enhancedGraph.saveState();
                        enhancedGraph=candidate;advancedLinkedWorkbook().attachGraph(enhancedGraph);
                        refreshEnhancedGraph();saveAdvancedRecovery();
                        return result.exact+"\nNew graph: y = "+result.plotExpression;
                    });
            }).setNegativeButton("Close",null).show();
    }
    /** First-class Advanced Studio: no CW HOME, CW icons, or 49-item flat launcher. */
    private void handleAdvancedStudioKey(String key){
        switch(key){
            case "ADV_GRAPH":openEnhancedGraph();return;
            case "ADV_GALLERY":advancedGraphGallery();return;
            case "ADV_SYMBOLIC":advancedSymbolicPlot();return;
            case "ADV_SURFACE":advancedSurfaceSetup();return;
            case "ADV_NOTEBOOK":advancedLinkedInteractive();return;
            case "ADV_FUNCTIONS":openEnhancedGraph();enhancedGraphFunctions();return;
            case "ADV_ANALYZE":openEnhancedGraph();advancedAnalyzeMenu();return;
            case "ADV_DATA":openEnhancedGraph();advancedDataMenu();return;
            case "ADV_FILES":openEnhancedGraph();advancedFilesMenu();return;
            case "ADV_TOOLS":advancedIntegratedWorkspace();return;
            case "ADV_EXAMPLES":advancedPlotRecipesMenu();return;
            case "ADV_SCIENTIFIC":advancedScientificSheet();return;
            case "ADV_CALC":skin.closeAdvancedStudioHome();mode="CALCULATE";
                setAnswer("Scientific workspace • HOME returns to Studio");return;
            case "BACK":case "HOME":skin.showProfileChooser();return;
            default:return;
        }
    }
    /** Smartphone-first tool discovery. The separate physical-key menu remains
     * available for compatibility, but tapping the Studio Tools tile never
     * switches into a CW/ES app or pushes users through LCD menu pages. */
    /** Native, single-screen Advanced-only field editor, independent of physical
     * keypad forms. Calculations are not committed until Calculate succeeds. */
    private void advancedLabForm(String title,String[] prompts,String[] defaults,String instructions,
                                 Function<String[],String> evaluate){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(prompts.length!=defaults.length)throw new IllegalArgumentException("Invalid Advanced form");
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(14*getResources().getDisplayMetrics().density+.5f);
        body.setPadding(pad,pad,pad,pad);
        TextView note=new TextView(this);note.setText(instructions);note.setTextSize(14);body.addView(note);
        EditText[] fields=new EditText[prompts.length];
        for(int i=0;i<prompts.length;i++){
            TextView label=new TextView(this);label.setText(prompts[i]);body.addView(label);
            fields[i]=new EditText(this);fields[i].setInputType(InputType.TYPE_CLASS_TEXT);
            boolean multiline=defaults[i].contains("\n")||prompts[i].toLowerCase(java.util.Locale.ROOT).contains("rows")
                ||prompts[i].toLowerCase(java.util.Locale.ROOT).contains("script");
            fields[i].setSingleLine(!multiline);fields[i].setText(defaults[i]);
            fields[i].setContentDescription("Advanced "+title+" • "+prompts[i]);
            body.addView(fields[i]);
        }
        TextView result=new TextView(this);result.setTextSize(15);result.setTextIsSelectable(true);
        result.setText("Press Calculate to see the result. The physical calculators will not be changed.");
        body.addView(result);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        final String[] current={null};
        final String[][] calculatedInputs={null};
        AlertDialog dialog=new AlertDialog.Builder(this)
                .setTitle("ADVANCED • "+title).setView(scroll)
                .setNegativeButton("Close",null)
                .setNeutralButton("Copy result",null)
                .setPositiveButton("Calculate",null).create();
        if(dialog==null)return;
        dialog.setOnShowListener(ignore->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view->{
                try{
                    String[] values=new String[fields.length];
                    for(int i=0;i<fields.length;i++)values[i]=fields[i].getText().toString();
                    current[0]=evaluate.apply(values);
                    calculatedInputs[0]=values.clone();
                    result.setText(current[0]==null?"Completed":current[0]);
                    if(current[0]!=null)advancedResults.add(title,current[0]);
                }catch(RuntimeException error){current[0]=null;calculatedInputs[0]=null;
                    result.setText("Check input: "+(error.getMessage()==null?error.toString():error.getMessage()));}
            });
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(view->{
                if(current[0]==null){result.setText("Calculate a result before copying.");return;}
                if(!advancedSameInput(fields,calculatedInputs[0])){
                    result.setText("Inputs changed since the last calculation. Calculate again before copying.");return;
                }
                advancedCopy(title,current[0]);
            });
        });
        dialog.show();
    }
    private void advancedCopy(String name,String text){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        android.content.ClipboardManager clipboard=(android.content.ClipboardManager)
                getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if(clipboard!=null){clipboard.setPrimaryClip(android.content.ClipData.newPlainText(
                "ArcMath Advanced • "+name,text));Toast.makeText(this,"Copied",Toast.LENGTH_SHORT).show();}
    }
    /** All six new labs are confined to the independent Advanced profile. */
    private void advancedCasExtended(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        new AlertDialog.Builder(this).setTitle("ADVANCED • SYMBOLIC / EQUATIONS")
            .setItems(new String[]{"Elementary symbolic integral","Exact two-equation linear system", "Stationary points of polynomial",
                "Exact linear system (2–6 unknowns)","Rational integral over a linear denominator","Rational integral over two linear factors",
                "Exact matrix inverse (2–6)","Exact rational-function limits"},(d,i)->{
                if(i==0)advancedLabForm("Symbolic integration",new String[]{"Expression in x"},
                    new String[]{"sin(2*x+1)"},
                    "Exact primitives for polynomials and documented elementary forms. Unknown forms are rejected.",
                    values->com.novacalc.app.math.AdvancedCasExpansion.integrate(values[0]));
                else if(i==1)advancedLabForm("Exact 2×2 linear equations",new String[]{
                    "First equation a,b,c (ax+by=c)","Second equation a,b,c"},
                    new String[]{"2,3,7","1,-1,1"},
                    "Coefficients are exact rational decimals. Singular and inconsistent systems are identified.",
                    values->com.novacalc.app.math.AdvancedCasExpansion.solveExactLinear2(values[0],values[1]));
                else if(i==2)advancedLabForm("Polynomial stationary points",new String[]{"Polynomial in x"},
                    new String[]{"x^3-3*x"},"Find real roots of the exact derivative with numerical coordinates.",
                    values->com.novacalc.app.math.AdvancedCasExpansion.criticalPoints(values[0]));
                else if(i==3)advancedLabForm("Exact rational linear system",new String[]{"Augmented matrix rows (CSV, one equation per line)"},
                    new String[]{"2,1,5\n1,-1,1"},
                    "Use 2–6 equations and the same number of unknowns. Last column is the right-hand side. " +
                    "Results are exact fractions, and singular systems are classified.",
                    values->com.novacalc.app.math.AdvancedCasExpansion.solveExactSystem(values[0]));
                else if(i==7)advancedLabForm("Exact rational-function limit",new String[]{
                    "Numerator polynomial","Denominator polynomial","Approach x (or inf / -inf)"},
                    new String[]{"x^2-1","x-1","1"},
                    "Exact two-sided and one-sided rational limits; holes and poles distinguished. " +
                    "Polynomial degree ≤12; no transcendental functions or arbitrary CAS claims.",
                    values->AdvancedRationalLimits.evaluate(values[0],values[1],values[2]).report());
                else if(i==6)advancedLabForm("Exact rational matrix inverse",new String[]{"Matrix rows (CSV)"},
                    new String[]{"2,1\n1,1"},
                    "Square 2×2 through 6×6 matrices; exact fractions and singularity checks.",
                    values->com.novacalc.app.math.AdvancedCasExpansion.exactMatrixInverse(values[0]));
                else if(i==5)advancedLabForm("Rational integral over two linear factors",new String[]{
                    "Polynomial numerator","First linear factor","Second linear factor"},
                    new String[]{"x+2","x+1","x+3"},
                    "Exact rational polynomial division and partial fractions, including repeated factors. " +
                    "Valid where denominators are nonzero.",
                    values->com.novacalc.app.math.AdvancedCasExpansion.integrateTwoLinears(
                        values[0],values[1],values[2]));
                else advancedLabForm("Rational integral",new String[]{"Polynomial numerator","Linear denominator"},
                    new String[]{"x^2+1","x+1"},
                    "Exact polynomial division followed by a logarithmic primitive. The denominator must be linear.",
                    values->com.novacalc.app.math.AdvancedCasExpansion.integrateOverLinear(values[0],values[1]));
            }).setNegativeButton("Back",null).show();
    }
    private void advancedGeometryConstraintSolver(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(advancedGeometry().points().size()<2){skin.showInfo("GEOMETRY CONSTRAINTS",
            "Create at least two independent points in Geometry Canvas first.");return;}
        java.util.List<com.novacalc.app.math.AdvancedGeometryScene.Point> points=advancedGeometry().points();
        String a=points.get(0).id,b=points.get(1).id;
        advancedLabForm("Geometry constraints",new String[]{"Constraint rules (one per line)"},
            new String[]{advancedConstraints==null?
                "FIX "+a+" "+points.get(0).x+" "+points.get(0).y+"\nDIST "+a+" "+b+" 5\nHORIZ "+a+" "+b:
                advancedConstraints.rules},
            "Supported rules: FIX A x y; DIST A B length; HORIZ A B; VERT A B; " +
                "COINC A B; PAR A B C D; PERP A B C D; ANGLE A B C degrees; " +
                "MID M A B; EQUAL A B C D; ONCIRCLE P CENTER radius. " +
                "Solve changes independent points only. Invalid or incompatible constraints preserve the old scene.",
            values->{
                AdvancedPersistentConstraints project=AdvancedPersistentConstraints.create(advancedGeometry(),values[0]);
                advancedConstraints=project;advancedGeometry=project.scene;
                if(advancedGeometryView!=null)advancedGeometryView.setScene(advancedGeometry);
                advancedGeometrySaved();
                return project.summary()+"\n"+AdvancedGeometryConstraints.diagnose(project.scene,values[0])+
                    "\nConstraints will be re-solved on future drags and retained after app restart.";
            });
    }
    private void advancedInferenceMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        new AlertDialog.Builder(this).setTitle("ADVANCED • STATISTICAL INFERENCE")
            .setItems(new String[]{"One-sample t test","Welch independent t test", "Paired t test",
                "Chi-square goodness-of-fit","One-way ANOVA", "Pearson correlation", "Spearman rank correlation",
                "One-proportion z test + Wilson interval", "Bootstrap median interval"},(dialog,which)->{
                switch(which){
                    case 0:advancedLabForm("One-sample t test",new String[]{"Observations","Null mean"},
                        new String[]{"4,5,6,7,8","5"},"Two-sided Student t p-value; requires approximately independent observations.",v->
                        com.novacalc.app.math.AdvancedInferenceLab.oneSampleT(
                            com.novacalc.app.math.AdvancedInferenceLab.parseData(v[0]),Double.parseDouble(v[1])).report());break;
                    case 1:case 2:advancedLabForm(which==1?"Welch t test":"Paired t test",
                        new String[]{"Sample A","Sample B"},
                        new String[]{"3,4,6,8,9","1,3,4,5,7"},
                        which==1?"Independent samples; unequal variances permitted.":
                            "Matched observations in corresponding positions; two-sided test.",v->{
                            double[] first=com.novacalc.app.math.AdvancedInferenceLab.parseData(v[0]),
                                second=com.novacalc.app.math.AdvancedInferenceLab.parseData(v[1]);
                            return (which==1?com.novacalc.app.math.AdvancedInferenceLab.twoSampleWelch(first,second):
                                com.novacalc.app.math.AdvancedInferenceLab.pairedT(first,second)).report();
                        });break;
                    case 3:advancedLabForm("Chi-square goodness of fit",new String[]{"Observed counts", "Expected counts"},
                        new String[]{"15,25,20","20,20,20"},"Expected counts should generally be at least five; " +
                            "expected totals must match observed.",v->
                            com.novacalc.app.math.AdvancedInferenceLab.chiSquareGoodness(
                                com.novacalc.app.math.AdvancedInferenceLab.parseData(v[0]),
                                com.novacalc.app.math.AdvancedInferenceLab.parseData(v[1])).report());break;
                    case 4:advancedLabForm("One-way ANOVA",new String[]{"Groups separated by vertical bars |"},
                        new String[]{"3,4,5,6|5,6,7,8|8,9,10,11"},
                        "Requires at least two independent groups, approximately normal residuals and suitable variance assumptions.",v->{
                            String[] groups=v[0].split("\\|",-1);
                            double[][] data=new double[groups.length][];
                            for(int k=0;k<groups.length;k++)data[k]=
                                com.novacalc.app.math.AdvancedInferenceLab.parseData(groups[k]);
                            return com.novacalc.app.math.AdvancedInferenceLab.oneWayAnova(data).report();
                        });break;
                    case 5:case 6:advancedLabForm(which==5?"Pearson correlation":"Spearman correlation",
                        new String[]{"Paired X values", "Paired Y values"},
                        new String[]{"1,2,3,4,5,6,7", "1,2,2,4,4,5,7"},
                        "Two-sided approximate significance. Independent paired observations are required; " +
                            "large-sample rank inference is approximate with ties.",v->
                            com.novacalc.app.math.AdvancedStatisticalExtensions.correlation(
                                com.novacalc.app.math.AdvancedInferenceLab.parseData(v[0]),
                                com.novacalc.app.math.AdvancedInferenceLab.parseData(v[1]),which==6).report());break;
                    case 7:advancedLabForm("One-proportion z and Wilson interval",
                        new String[]{"Number of successes", "Number of trials", "Null proportion"},
                        new String[]{"62","100","0.5"},
                        "95% Wilson interval; normal-approximation two-sided hypothesis test. " +
                            "Confirm independence and enough expected successes/failures.",v->
                            com.novacalc.app.math.AdvancedStatisticalExtensions.oneProportion(
                                Integer.parseInt(v[0]),Integer.parseInt(v[1]),Double.parseDouble(v[2])).report());break;
                    case 8:advancedLabForm("Bootstrap median",
                        new String[]{"Sample data", "Bootstrap draws (200–4000)", "Random seed"},
                        new String[]{"3,4,4,7,9,12,15,18", "1500", "42"},
                        "Reproducible percentile-bootstrap 95% confidence interval. Avoid overinterpreting tiny samples.",v->
                            com.novacalc.app.math.AdvancedStatisticalExtensions.bootstrapMedian(
                                com.novacalc.app.math.AdvancedInferenceLab.parseData(v[0]),
                                Integer.parseInt(v[1]),Long.parseLong(v[2])).report());break;
                    default:break;
                }
            }).setNegativeButton("Back",null).show();
    }
    private void advancedDistributionMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        com.novacalc.app.math.AdvancedInferenceLab.Family[] kinds=
            com.novacalc.app.math.AdvancedInferenceLab.Family.values();
        String[] labels=new String[kinds.length];for(int i=0;i<kinds.length;i++)labels[i]=kinds[i].name().replace('_',' ');
        new AlertDialog.Builder(this).setTitle("ADVANCED • DISTRIBUTION PLOTS")
            .setItems(labels,(dialog,which)->advancedLabForm("Distribution • "+labels[which],
                new String[]{"Parameter a (mean / df / n / shape)","Parameter b (SD / df2 / p / scale)",
                    "Minimum x","Maximum x","Probe x","Quantile probability (0..1)"},
                new String[]{which==0||which==9?"0":which==4?"20":which==10?"2":"5",
                    which==0?"1":which==4?"0.5":which==9?"0.6":which==10?"3":"2",
                    which>=9?"0":"-4",which>=9?"8":"12","1","0.95"},
                "View probability density or mass, CDF and a touch-sensitive chart. " +
                    "Lognormal a=log-space mean, b=log-space SD; Weibull a=shape, b=scale. " +
                    "Other parameters depend on the distribution; invalid combinations are rejected.",v->{
                    double a=Double.parseDouble(v[0]),b=Double.parseDouble(v[1]),
                        from=Double.parseDouble(v[2]),to=Double.parseDouble(v[3]),x=Double.parseDouble(v[4]),
                        probability=Double.parseDouble(v[5]);
                    com.novacalc.app.math.AdvancedInferenceLab.Family kind=kinds[which];
                    double density=com.novacalc.app.math.AdvancedInferenceLab.pdf(kind,x,a,b),
                        cdf=com.novacalc.app.math.AdvancedInferenceLab.cdf(kind,x,a,b),
                        q=com.novacalc.app.math.AdvancedInferenceLab.quantile(kind,probability,a,b);
                    String csv=com.novacalc.app.math.AdvancedInferenceLab.distributionCurve(kind,a,b,from,to,201);
                    advancedDistributionChart(kind,a,b,from,to,csv);
                    return "PDF/PMF at x="+x+" = "+density+"\nCDF = "+cdf+
                        "\nQuantile("+probability+") = "+q;
                })).setNegativeButton("Back",null).show();
    }
    private void advancedDistributionChart(com.novacalc.app.math.AdvancedInferenceLab.Family family,
        double a,double b,double lo,double hi,String csv){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        com.novacalc.app.ui.AdvancedDistributionCanvas chart=
            new com.novacalc.app.ui.AdvancedDistributionCanvas(this,family,a,b,lo,hi);
        body.addView(chart,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            (int)(330*getResources().getDisplayMetrics().density)));
        Button copy=feedbackButton();copy.setText("Copy density / CDF CSV");
        copy.setOnClickListener(v->advancedCopy("Distribution curve",csv));body.addView(copy);
        new AlertDialog.Builder(this).setTitle("PROBABILITY • "+family.name().replace('_',' '))
            .setView(body).setPositiveButton("Done",null).show();
    }
    private void advancedRegressionMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        new AlertDialog.Builder(this).setTitle("ADVANCED • REGRESSION MODELS")
            .setItems(new String[]{"Polynomial regression (degree 1–5)","Binary logistic regression (L2 regularized)",
                "Polynomial diagnostic lab • residuals / LOOCV / intervals"},
                (dialog,which)->{
                  if(which==2){advancedLabForm("Regression diagnostic lab",
                      new String[]{"X observations", "Y observations", "Polynomial degree (1–5)",
                          "Predict at x", "Interval confidence (0.5–1)"},
                      new String[]{"0,1,2,3,4,5,6,7,8,9", "2,3,6,11,18,27,38,51,66,83", "2", "5.5", "0.95"},
                      "Compute R², PRESS / leave-one-out error, influence, standardized residuals and intervals. " +
                          "The chart can export row-level CSV. Observational regression does not imply causation.",v->{
                        com.novacalc.app.math.AdvancedRegressionDiagnostics.Result diag=
                            com.novacalc.app.math.AdvancedRegressionDiagnostics.analyze(
                                com.novacalc.app.math.AdvancedInferenceLab.parseData(v[0]),
                                com.novacalc.app.math.AdvancedInferenceLab.parseData(v[1]),Integer.parseInt(v[2]));
                        String report=diag.report()+"\n"+diag.predictionInterval(Double.parseDouble(v[3]),
                            Double.parseDouble(v[4]));
                        advancedRegressionDiagnosticChart(diag);return report;
                      });return;}
                  advancedLabForm(which==0?"Polynomial least-squares fit":"Binary logistic fit",
                    new String[]{"x values","y values",which==0?"Degree (1–5)":"L2 penalty (1e-6..100)","Predict at x"},
                    new String[]{"0,1,2,3,4,5,6",which==0?"2,3,6,11,18,27,38":"0,0,0,1,1,1,1",
                        which==0?"2":"0.1","2.5"},
                    "Fits the data in Advanced only. Results are predictive models; fit diagnostics do not prove causation.",v->{
                        double[] x=com.novacalc.app.math.AdvancedInferenceLab.parseData(v[0]),
                            y=com.novacalc.app.math.AdvancedInferenceLab.parseData(v[1]);
                        com.novacalc.app.math.AdvancedRegressionLab.Fit model=which==0?
                            com.novacalc.app.math.AdvancedRegressionLab.polynomial(x,y,Integer.parseInt(v[2])):
                            com.novacalc.app.math.AdvancedRegressionLab.logistic(x,y,Double.parseDouble(v[2]));
                        double at=Double.parseDouble(v[3]);return model.report()+"\nPrediction at x="+at+" = "+model.predict(at);
                    });})
            .setNegativeButton("Back",null).show();
    }
    private void advancedRegressionDiagnosticChart(
        com.novacalc.app.math.AdvancedRegressionDiagnostics.Result diagnostics){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        TextView hint=new TextView(this);hint.setText("Residuals versus fitted values. Orange highlights Cook's D > 4/n; tap a point for details.");
        body.addView(hint);
        com.novacalc.app.ui.AdvancedResidualCanvas chart=
            new com.novacalc.app.ui.AdvancedResidualCanvas(this,diagnostics);
        body.addView(chart,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            (int)(320*getResources().getDisplayMetrics().density)));
        Button copy=feedbackButton();copy.setText("Copy residual diagnostics CSV");
        copy.setOnClickListener(v->advancedCopy("Advanced regression diagnostics",diagnostics.csv()));body.addView(copy);
        new AlertDialog.Builder(this).setTitle("ADVANCED • REGRESSION DIAGNOSTICS")
            .setView(body).setPositiveButton("Done",null).show();
    }
    private void advancedContourViewer(AdvancedSurface3D surface){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        new AlertDialog.Builder(this).setTitle("ADVANCED • 3D CONTOUR MAP")
            .setItems(new String[]{"Open map • 5 automatic heights", "Enter custom heights"},(d,option)->{
                if(option==0){advancedContourChart(com.novacalc.app.math.AdvancedSurfaceContours.automatic(surface,5));
                    return;}
                advancedLabForm("3D contour heights",new String[]{"Comma-separated Z heights (1–8)"},
                    new String[]{"0,1,2"},"Generate top-down level curves on the current sampled 3D surface. " +
                    "Gaps and detected discontinuities are excluded.",values->{
                        double[] heights=com.novacalc.app.math.AdvancedSurfaceContours.parseLevels(values[0]);
                        com.novacalc.app.math.AdvancedSurfaceContours.Map contours=
                            com.novacalc.app.math.AdvancedSurfaceContours.generate(surface,heights);
                        advancedContourChart(contours);return contours.report();
                    });
            }).setNegativeButton("Back",null).show();
    }
    private void advancedContourChart(com.novacalc.app.math.AdvancedSurfaceContours.Map contours){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        TextView summary=new TextView(this);summary.setText(contours.report());body.addView(summary);
        com.novacalc.app.ui.AdvancedContourCanvas chart=new com.novacalc.app.ui.AdvancedContourCanvas(this,contours);
        body.addView(chart,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            (int)(330*getResources().getDisplayMetrics().density)));
        Button copy=feedbackButton();copy.setText("Copy contour segments CSV");
        copy.setOnClickListener(v->advancedCopy("Advanced 3D contours",contours.csv()));body.addView(copy);
        new AlertDialog.Builder(this).setTitle("ADVANCED • TOP-DOWN CONTOURS")
            .setView(body).setPositiveButton("Done",null).show();
    }
    private void advancedImplicitSurfaceSetup(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        advancedLabForm("Implicit 3D mesh F(x,y,z)=level",new String[]{"F(x,y,z)","Level",
            "X min","X max","Y min","Y max","Z min","Z max","Grid (9–25)"},
            new String[]{"x^2+y^2+z^2","9","-4","4","-4","4","-4","4","17"},
            "Marching tetrahedra renders a bounded shaded mesh. Domain gaps remain empty; mesh sampling " +
                "is not topologically certified. Drag to rotate or use zoom controls.",v->{
                com.novacalc.app.math.AdvancedImplicit3D mesh=
                    com.novacalc.app.math.AdvancedImplicit3D.sample(v[0],Double.parseDouble(v[1]),
                        Double.parseDouble(v[2]),Double.parseDouble(v[3]),Double.parseDouble(v[4]),
                        Double.parseDouble(v[5]),Double.parseDouble(v[6]),Double.parseDouble(v[7]),
                        Integer.parseInt(v[8]),enhancedGraph==null?Expression.Angle.RAD:enhancedGraph.angleUnit(),vars);
                advancedImplicitViewer(mesh,null);return mesh.summary();
            });
    }
    private static final String ADVANCED_IMPLICIT_PREF="arcmath_implicit_v42117";
    private void advancedOpenSavedImplicit(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String[] slots=new String[3];for(int i=0;i<3;i++)slots[i]="Implicit 3D slot "+(i+1)+
            (getPreferences(0).getString(ADVANCED_IMPLICIT_PREF+"_"+(i+1),"").isEmpty()?" • empty":" • saved");
        new AlertDialog.Builder(this).setTitle("OPEN IMPLICIT 3D PROJECT")
            .setItems(slots,(d,which)->{
                try{
                    String stored=getPreferences(0).getString(ADVANCED_IMPLICIT_PREF+"_"+(which+1),"");
                    com.novacalc.app.math.AdvancedImplicitProject restored=
                        com.novacalc.app.math.AdvancedImplicitProject.load(stored);
                    advancedImplicitViewer(restored.mesh,restored);
                }catch(RuntimeException bad){skin.showInfo("IMPLICIT 3D RESTORE",bad.getMessage());}
            }).setNegativeButton("Back",null).show();
    }
    private void advancedImplicitViewer(com.novacalc.app.math.AdvancedImplicit3D mesh,
        com.novacalc.app.math.AdvancedImplicitProject restored){
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        TextView summary=new TextView(this);summary.setText(mesh.summary());body.addView(summary);
        com.novacalc.app.ui.AdvancedImplicitCanvas canvas=
            new com.novacalc.app.ui.AdvancedImplicitCanvas(this,mesh);
        body.addView(canvas,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            (int)(360*getResources().getDisplayMetrics().density)));
        if(restored!=null)canvas.restoreView(restored.yaw,restored.pitch,restored.zoom);
        LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
        Button left=feedbackButton();left.setText("↶");left.setOnClickListener(v->canvas.rotate(-20));row.addView(left);
        Button right=feedbackButton();right.setText("↷");right.setOnClickListener(v->canvas.rotate(20));row.addView(right);
        Button closer=feedbackButton();closer.setText("+");closer.setOnClickListener(v->canvas.magnify(1.2));row.addView(closer);
        Button farther=feedbackButton();farther.setText("−");farther.setOnClickListener(v->canvas.magnify(.8));row.addView(farther);
        body.addView(row);
        LinearLayout camera=new LinearLayout(this);camera.setOrientation(LinearLayout.HORIZONTAL);
        Button up=feedbackButton();up.setText("Tilt +");up.setOnClickListener(v->canvas.tilt(10));camera.addView(up);
        Button down=feedbackButton();down.setText("Tilt −");down.setOnClickListener(v->canvas.tilt(-10));camera.addView(down);
        Button reset=feedbackButton();reset.setText("Reset view");reset.setOnClickListener(v->canvas.resetCamera());camera.addView(reset);
        body.addView(camera);
        Button save=feedbackButton();save.setText("Save implicit 3D project");
        save.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("SAVE IMPLICIT 3D")
            .setItems(new String[]{"Slot 1","Slot 2","Slot 3"},(d,which)->{
                try{
                    com.novacalc.app.math.AdvancedImplicitProject snapshot=
                        new com.novacalc.app.math.AdvancedImplicitProject(mesh,
                            canvas.yawDegrees(),canvas.pitchDegrees(),canvas.zoom());
                    getPreferences(0).edit().putString(ADVANCED_IMPLICIT_PREF+"_"+(which+1),snapshot.save()).apply();
                    Toast.makeText(this,"Implicit 3D saved in slot "+(which+1),Toast.LENGTH_SHORT).show();
                }catch(RuntimeException bad){skin.showInfo("SAVE IMPLICIT 3D",bad.getMessage());}
            }).setNegativeButton("Cancel",null).show());body.addView(save);
        Button open=feedbackButton();open.setText("Open saved implicit 3D");
        open.setOnClickListener(v->advancedOpenSavedImplicit());body.addView(open);
        Button copy=feedbackButton();copy.setText("Copy triangle coordinates CSV");
        copy.setOnClickListener(v->advancedCopy("Implicit 3D triangles",mesh.verticesCsv()));body.addView(copy);
        new AlertDialog.Builder(this).setTitle("ADVANCED • SHADED IMPLICIT 3D")
            .setView(body).setPositiveButton("Done",null).show();
    }
    private void advancedCasMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String[] labels={"Simplify polynomial exactly","Differentiate polynomial","Integrate polynomial",
                "Divide polynomials (quotient and remainder)","Roots (linear or quadratic)","Evaluate polynomial at x",
                "Differentiate elementary functions (chain rule)","Evaluate symbolic derivative at x",
                "Polynomial GCD (exact)","Definite polynomial integral (exact)","Factor rational roots (exact)",
                "Find ALL real polynomial roots (degree ≤12)"};
        String[] actions={"SIMPLIFY","DIFFERENTIATE","INTEGRATE","DIVIDE","ROOTS","EVALUATE",
                "GENERAL_DERIVATIVE","DERIVATIVE_AT","GCD","DEFINITE_INTEGRAL","FACTOR_RATIONAL","REAL_ROOTS"};
        new AlertDialog.Builder(this).setTitle("ADVANCED • EXACT POLYNOMIAL ALGEBRA")
            .setItems(labels,(dialog,i)->advancedLabForm(labels[i],
                new String[]{(i==6||i==7)?"Expression in x":"Polynomial in x",
                    i==3||i==8?"Second polynomial":i==9?"Integration bounds (lower,upper)":
                    i==5||i==7?"Value of x":"Other input (unused)"},
                new String[]{(i==6||i==7)?"sin(x^2)+exp(x)":"(x+1)^2 - x^2",
                    i==7?"1":i==8?"x+1":i==9?"0,2":""},
                "Polynomial mode uses exact rational coefficients (degree ≤12). Elementary symbolic derivatives " +
                "support sin, cos, tan, exp, ln, log, sqrt and inverse trigonometry in radians. " +
                "General integration and multivariate CAS are not yet supported.",
                values->i==6?"d/dx = "+AdvancedSymbolicDerivative.derivative(values[0]):
                        i==7?"Derivative at x = "+AdvancedSymbolicDerivative.at(values[0],Double.parseDouble(values[1])):
                        AdvancedPolynomialCas.solve(actions[i],values[0],values[1])))
            .setNegativeButton("Back",null).show();
    }
    private AdvancedGeometryScene advancedGeometry(){
        if(advancedGeometry==null){
            try{
                String snapshot=getPreferences(0).getString(ADVANCED_GEOMETRY_PREF,"");
                advancedGeometry=snapshot.isEmpty()?new AdvancedGeometryScene():AdvancedGeometryScene.load(snapshot);
                String rules=getPreferences(0).getString(ADVANCED_CONSTRAINTS_PREF,"");
                if(!rules.isEmpty())try{
                    AdvancedPersistentConstraints candidate=AdvancedPersistentConstraints.load(rules);
                    if(candidate.scene.save().equals(advancedGeometry.save()))advancedConstraints=candidate;
                }catch(RuntimeException invalid){advancedConstraints=null;}
            }catch(RuntimeException bad){advancedGeometry=new AdvancedGeometryScene();advancedConstraints=null;}
        }
        return advancedGeometry;
    }
    private void advancedGeometrySaved(){
        if(calculatorProfile!=CalculatorProfile.ENHANCED||advancedGeometry==null)return;
        // Constructions and saved rules must agree before any persistence.
        if(advancedConstraints!=null&&!advancedConstraints.sceneSnapshot().equals(advancedGeometry.save())){
            try{
                advancedConstraints=advancedConstraints.reapply(advancedGeometry);
                advancedGeometry=advancedConstraints.scene;
                if(advancedGeometryView!=null)advancedGeometryView.setScene(advancedGeometry);
            }catch(RuntimeException conflict){
                advancedConstraints=advancedConstraints.rollback();
                advancedGeometry=advancedConstraints.scene;
                if(advancedGeometryView!=null)advancedGeometryView.setScene(advancedGeometry);
                skin.showInfo("CONSTRAINT NOT SATISFIED",conflict.getMessage());return;
            }
        }
        getPreferences(0).edit().putString(ADVANCED_GEOMETRY_PREF,advancedGeometry.save())
            .putString(ADVANCED_CONSTRAINTS_PREF,advancedConstraints==null?"":advancedConstraints.save()).apply();
        advancedLinkedWorkbook().attachGeometry(advancedGeometry);
        if(advancedGeometryView!=null)advancedGeometryView.invalidate();
    }
    private void advancedGeometryOpen(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        AdvancedGeometryScene scene=advancedGeometry();
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        TextView directions=new TextView(this);
        directions.setText("Drag a labeled point. Connected lines and circles move with it. " +
                "Zoom, pan, fit points or enable 0.5/1-unit snapping. Use Construct to add dependent objects.");
        directions.setTextSize(14);directions.setPadding(14,12,14,12);body.addView(directions);
        AdvancedGeometryCanvas canvas=new AdvancedGeometryCanvas(this,scene);
        advancedGeometryView=canvas;
        body.addView(canvas,new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,(int)(300*getResources().getDisplayMetrics().density)));
        canvas.onChanged(this::advancedGeometrySaved);
        canvas.onMove((point,x,y)->{
            if(advancedConstraints!=null){
                advancedConstraints=advancedConstraints.move(point,x,y);
                advancedGeometry=advancedConstraints.scene;
                advancedLinkedWorkbook().attachGeometry(advancedGeometry);
                return advancedGeometry;
            }
            advancedGeometry().putPoint(point,x,y);return advancedGeometry();
        });
        LinearLayout geometryViewControls=new LinearLayout(this);
        geometryViewControls.setOrientation(LinearLayout.HORIZONTAL);
        Button zoomIn=feedbackButton();zoomIn.setText("+ Zoom");
        zoomIn.setOnClickListener(v->canvas.zoom(0.7));geometryViewControls.addView(zoomIn);
        Button zoomOut=feedbackButton();zoomOut.setText("− Zoom");
        zoomOut.setOnClickListener(v->canvas.zoom(1.4));geometryViewControls.addView(zoomOut);
        Button fit=feedbackButton();fit.setText("Fit points");
        fit.setOnClickListener(v->canvas.fitScene());geometryViewControls.addView(fit);
        body.addView(geometryViewControls);
        LinearLayout geometryPanControls=new LinearLayout(this);
        geometryPanControls.setOrientation(LinearLayout.HORIZONTAL);
        Button left=feedbackButton();left.setText("←");left.setOnClickListener(v->canvas.pan(-.2,0));geometryPanControls.addView(left);
        Button right=feedbackButton();right.setText("→");right.setOnClickListener(v->canvas.pan(.2,0));geometryPanControls.addView(right);
        Button up=feedbackButton();up.setText("↑");up.setOnClickListener(v->canvas.pan(0,.2));geometryPanControls.addView(up);
        Button down=feedbackButton();down.setText("↓");down.setOnClickListener(v->canvas.pan(0,-.2));geometryPanControls.addView(down);
        Button snap=feedbackButton();snap.setText("Snap grid: off");
        snap.setOnClickListener(v->{double step=canvas.snapStep()==0?.5:canvas.snapStep()==.5?1:0;
            canvas.setSnapStep(step);snap.setText("Snap grid: "+(step==0?"off":step));});
        geometryPanControls.addView(snap);body.addView(geometryPanControls);
        Button construct=feedbackButton();construct.setText("Construct / edit points, segments, circles");
        body.addView(construct);construct.setOnClickListener(v->advancedGeometryMenu());
        Button examine=feedbackButton();examine.setText("Distances, angles, intersections and transformations");
        body.addView(examine);examine.setOnClickListener(v->advancedGeometryAnalyze());
        Button rules=feedbackButton();rules.setText("Persistent constraints • edit / clear");
        rules.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("ADVANCED • CONSTRAINT RULES")
            .setItems(new String[]{"Edit / solve saved constraints","Show active constraints","Clear active constraints"},(d,i)->{
                if(i==0)advancedGeometryConstraintSolver();
                else if(i==1)skin.showInfo("SAVED GEOMETRY RULES",advancedConstraints==null?
                    "No active constraints":advancedConstraints.summary());
                else{advancedConstraints=null;advancedGeometrySaved();
                    Toast.makeText(this,"Constraints cleared; points preserved",Toast.LENGTH_SHORT).show();}
            }).show());body.addView(rules);
        Button toSheet=feedbackButton();toSheet.setText("Link geometry coordinates to worksheet");
        body.addView(toSheet);toSheet.setOnClickListener(v->{
            try{
                int n=advancedLinkedWorkbook().linkGeometry(advancedGeometry());
                advancedNotebookSaved();Toast.makeText(this,n+" geometry points linked to worksheet",Toast.LENGTH_LONG).show();
            }catch(RuntimeException failure){skin.showInfo("GEOMETRY LINK FAILED",failure.getMessage());}
        });
        Button copy=feedbackButton();copy.setText("Copy point coordinates (CSV)");
        body.addView(copy);copy.setOnClickListener(v->advancedCopy("Geometry",advancedGeometry().csv()));
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        new AlertDialog.Builder(this).setTitle("ADVANCED • INTERACTIVE GEOMETRY")
                .setView(scroll).setNegativeButton("Return to Studio",(dialog,which)->advancedGeometrySaved())
                .show();
    }
    private void advancedGeometryMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String[] names={"Add or move named point","Connect two points (segment)","Circle around named point",
                "Remove point and its dependent constructions","Load sample triangle A-B-C","List all constructions",
                "Dependent translation (moves with source)","Dependent rotation around point",
                "Dependent point on a segment","Perpendicular foot on a line",
                "Dependent reflection across a line", "Circle–line intersection (dependent)",
                "Circle–circle intersection (dependent)",
                "Constrained point on a moving circle", "Parallel vector from moving segment",
                "Perpendicular vector from moving segment"};
        new AlertDialog.Builder(this).setTitle("ADVANCED • GEOMETRY CONSTRUCTION")
            .setItems(names,(d,i)->{
                switch(i){
                case 0:advancedLabForm("Point coordinates",new String[]{"Point name","x","y"},
                    new String[]{"A","0","0"},"Existing named points update immediately.",v->{
                        advancedGeometry().putPoint(v[0].trim(),Double.parseDouble(v[1]),Double.parseDouble(v[2]));
                        advancedGeometrySaved();return advancedGeometry().report();});break;
                case 1:advancedLabForm("Segment",new String[]{"From point","To point"},
                    new String[]{"A","B"},"Define the two points first.",v->{
                        advancedGeometry().addSegment(v[0].trim(),v[1].trim());advancedGeometrySaved();return advancedGeometry().report();});break;
                case 2:advancedLabForm("Circle",new String[]{"Center point","Radius"},
                    new String[]{"A","2"},"The center stays linked when dragged.",v->{
                        advancedGeometry().addCircle(v[0].trim(),Double.parseDouble(v[1]));
                        advancedGeometrySaved();return advancedGeometry().report();});break;
                case 3:advancedLabForm("Remove point",new String[]{"Point name"},
                    new String[]{"A"},"Dependent segments and circles are removed too.",v->{
                        advancedGeometry().removePoint(v[0].trim());advancedGeometrySaved();return advancedGeometry().report();});break;
                case 4:{AdvancedGeometryScene triangle=new AdvancedGeometryScene();
                    triangle.putPoint("A",-4,-2);triangle.putPoint("B",4,-2);triangle.putPoint("C",0,4);
                    triangle.addSegment("A","B");triangle.addSegment("B","C");triangle.addSegment("C","A");
                    advancedGeometry=triangle;if(advancedGeometryView!=null)advancedGeometryView.setScene(triangle);
                    advancedGeometrySaved();break;}
                case 5:skin.showInfo("ADVANCED GEOMETRY",advancedGeometry().report());break;
                case 6:advancedLabForm("Dependent translation",new String[]{"Source point","dx","dy","Result point"},
                    new String[]{"A","2","1","T"},"Result follows the source if it is dragged.",v->{
                        advancedGeometry().constructTranslation(v[0],Double.parseDouble(v[1]),Double.parseDouble(v[2]),v[3]);
                        advancedGeometrySaved();return advancedGeometry().report();});break;
                case 7:advancedLabForm("Dependent rotation",new String[]{"Source","Center","Degrees","Result"},
                    new String[]{"A","B","90","R"},"Rotate relative to the current center point.",v->{
                        advancedGeometry().constructRotation(v[0],v[1],Double.parseDouble(v[2]),v[3]);
                        advancedGeometrySaved();return advancedGeometry().report();});break;
                case 8:advancedLabForm("Point on segment",new String[]{"Start","End","Fraction (0–1)","Result"},
                    new String[]{"A","B","0.5","P"},"The result follows both segment endpoints.",v->{
                        advancedGeometry().constructOnSegment(v[0],v[1],Double.parseDouble(v[2]),v[3]);
                        advancedGeometrySaved();return advancedGeometry().report();});break;
                case 9:advancedLabForm("Perpendicular projection",new String[]{"Point","Line A","Line B","Result"},
                    new String[]{"C","A","B","F"},"Foot is calculated on the infinite line through A and B.",v->{
                        advancedGeometry().constructPerpendicularFoot(v[0],v[1],v[2],v[3]);
                        advancedGeometrySaved();return advancedGeometry().report();});break;
                case 10:advancedLabForm("Reflect across line",new String[]{"Point","Line A","Line B","Result"},
                    new String[]{"C","A","B","Q"},"Reflection updates when either line endpoint moves.",v->{
                        advancedGeometry().constructReflection(v[0],v[1],v[2],v[3]);
                        advancedGeometrySaved();return advancedGeometry().report();});break;
                case 11:advancedLabForm("Circle–line intersection",new String[]{"Center","Line A","Line B","Radius","Branch (+1 or -1)","Result"},
                    new String[]{"A","B","C","2","1","I"},"The chosen intersection follows moving source points. Invalid movement is rolled back.",v->{
                        advancedGeometry().constructCircleLineIntersection(v[0],v[1],v[2],Double.parseDouble(v[3]),
                            Integer.parseInt(v[4]),v[5]);advancedGeometrySaved();return advancedGeometry().report();});break;
                case 12:advancedLabForm("Circle–circle intersection",new String[]{"Center A","Center B","Radius A","Radius B","Branch (+1 or -1)","Result"},
                    new String[]{"A","B","3","3","1","I"},"The chosen intersection follows both centers. Tangency is supported.",v->{
                        advancedGeometry().constructCircleCircleIntersection(v[0],v[1],Double.parseDouble(v[2]),
                            Double.parseDouble(v[3]),Integer.parseInt(v[4]),v[5]);
                        advancedGeometrySaved();return advancedGeometry().report();});break;
                case 13:advancedLabForm("Point constrained on circle",new String[]{"Center","Point defining radius","Angle in degrees","Result"},
                    new String[]{"A","B","45","P"},"The radius follows B while the angle remains fixed.",v->{
                        advancedGeometry().constructOnCircle(v[0],v[1],Double.parseDouble(v[2]),v[3]);
                        advancedGeometrySaved();return advancedGeometry().report();});break;
                case 14:case 15:{final boolean perpendicular=i==15;
                    advancedLabForm(perpendicular?"Perpendicular vector":"Parallel vector",
                        new String[]{"Origin","Reference A","Reference B","Scale","Result"},
                        new String[]{"C","A","B","1","P"},"Derived result follows all three source points.",v->{
                            advancedGeometry().constructVectorConstraint(v[0],v[1],v[2],Double.parseDouble(v[3]),perpendicular,v[4]);
                            advancedGeometrySaved();return advancedGeometry().report();});break;}
                }
            }).setNegativeButton("Back",null).show();
    }
    private void advancedGeometryAnalyze(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String[] labels={"Distance A–B","Midpoint of A–B → M","Angle A–B–C (vertex B)",
                "Triangle area A–B–C","Centroid of A–B–C → G","Intersection AB and CD → I",
                "Rotate A around B → R","Translate A by vector → T","Slope of AB"};
        new AlertDialog.Builder(this).setTitle("ADVANCED • GEOMETRY ANALYSIS")
            .setItems(labels,(d,i)->advancedLabForm(labels[i],
                new String[]{"Point A","Point B","Point C","Point D / degrees / Δx","Δy"},
                new String[]{"A","B","C",i==6?"90":i==7?"2":"D","3"},
                "Derived points are saved to the scene; moving the original points updates connected segments. " +
                "Use decimal Cartesian coordinates.",v->{
                    AdvancedGeometryScene scene=advancedGeometry();String a=v[0].trim(),b=v[1].trim(),c=v[2].trim();
                    String out;
                    switch(i){
                        case 0:out="Distance = "+scene.distance(a,b);break;
                        case 1:scene.constructMidpoint(a,b,"M");out=scene.report();break;
                        case 2:out="Angle in degrees = "+scene.angle(a,b,c);break;
                        case 3:out="Triangle area = "+scene.triangleArea(a,b,c);break;
                        case 4:scene.constructCentroid(a,b,c,"G");out=scene.report();break;
                        case 5:scene.constructIntersection(a,b,c,v[3].trim(),"I");out=scene.report();break;
                        case 6:scene.addConstructed(scene.rotate(a,b,Double.parseDouble(v[3]),"R"));out=scene.report();break;
                        case 7:scene.addConstructed(scene.translate(a,Double.parseDouble(v[3]),Double.parseDouble(v[4]),"T"));out=scene.report();break;
                        default:out="Slope = "+scene.slope(a,b);break;
                    }
                    advancedGeometrySaved();return out;
                }))
            .setNegativeButton("Back",null).show();
    }
    private void advancedProgramOpen(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String previous=getPreferences(0).getString(ADVANCED_SCRIPT_PREF,AdvancedMathScript.example());
        advancedLabForm("Offline math program",new String[]{"Program (one command per line)"},
                new String[]{previous},
                "Commands: def f(t)=t^2, let, print, assert, if/else/end, bounded for/end, " +
                "plot and table. Max 500 loop iterations; no device, network or file access.",
                values->{
                    AdvancedMathScript.Result result=AdvancedMathScript.run(values[0],angle,evaluationVariables());
                    if(!result.plots.isEmpty()){
                        EnhancedGraphWorkspace candidate=enhancedGraph==null?
                            new EnhancedGraphWorkspace(angle,vars):
                            EnhancedGraphWorkspace.restoreState(enhancedGraph.saveState(),vars);
                        for(String formula:result.plots)candidate.add(formula);
                        candidate.scene();
                        advancedPreviousGraph=enhancedGraph==null?null:enhancedGraph.saveState();
                        enhancedGraph=candidate;saveAdvancedRecovery();
                    }
                    getPreferences(0).edit().putString(ADVANCED_SCRIPT_PREF,values[0]).apply();
                    String extra="";
                    if(!result.tableCsv.isEmpty()){
                        advancedCopy("Math program CSV",result.tableCsv);
                        try{
                            int count=advancedLinkedWorkbook().importXYcsv(result.tableCsv);
                            advancedNotebookSaved();extra="\n"+count+" XY rows also copied into Advanced worksheet.";
                        }catch(RuntimeException tooLarge){
                            extra="\nTable CSV copied to clipboard (worksheet import supports 2–63 rows).";
                        }
                    }
                    return "Executed safely. "+result.plots.size()+" plots added.\n"+result.text+extra;
                });
    }
    private AdvancedLinkedWorkbook advancedLinkedWorkbook(){
        if(advancedLinkedNotebook==null){
            String saved=getPreferences(0).getString(ADVANCED_LINKED_PREF,"");
            try{advancedLinkedNotebook=saved.isEmpty()?new AdvancedLinkedWorkbook(enhancedGraph):
                    AdvancedLinkedWorkbook.load(saved,enhancedGraph);}
            catch(RuntimeException invalid){advancedLinkedNotebook=new AdvancedLinkedWorkbook(enhancedGraph);}
        }
        advancedLinkedNotebook.attachGraph(enhancedGraph);
        advancedLinkedNotebook.attachGeometry(advancedGeometry());
        return advancedLinkedNotebook;
    }
    private void advancedNotebookSaved(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        getPreferences(0).edit().putString(ADVANCED_LINKED_PREF,advancedLinkedWorkbook().save()).apply();
    }
    /** Actual touch-selectable, paged spreadsheet. It stays independent of
     * the physical CW Spreadsheet and responds to live graph formula changes. */
    private void advancedLinkedInteractive(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        TextView instructions=new TextView(this);
        instructions.setText("Tap a cell to edit. Live graph values recalculate on each redraw. " +
            "Use page buttons for all 64 rows / 12 columns.");
        instructions.setTextSize(14);body.addView(instructions);
        AdvancedSpreadsheetCanvas canvas=new AdvancedSpreadsheetCanvas(this,advancedLinkedWorkbook());
        body.addView(canvas,new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,(int)(460*getResources().getDisplayMetrics().density)));
        canvas.onCellSelected(address->advancedLabForm("Cell "+address,
            new String[]{"Contents (number or =formula)"},new String[]{advancedLinkedWorkbook().raw(address)},
            "Examples: =graphf(1,A2), =B2*2, =C2+A2. Circular references are rejected.",v->{
                advancedLinkedWorkbook().put(address,v[0]);advancedNotebookSaved();canvas.invalidate();
                return address+" = "+advancedLinkedWorkbook().evaluate(address);
            }));
        LinearLayout commands=new LinearLayout(this);commands.setOrientation(LinearLayout.HORIZONTAL);
        Button undo=feedbackButton();undo.setText("Undo");undo.setOnClickListener(v->{
            try{advancedLinkedWorkbook().undo();advancedNotebookSaved();canvas.invalidate();}
            catch(RuntimeException ex){skin.showInfo("WORKSHEET UNDO",ex.getMessage());}
        });commands.addView(undo);
        Button redo=feedbackButton();redo.setText("Redo");redo.setOnClickListener(v->{
            try{advancedLinkedWorkbook().redo();advancedNotebookSaved();canvas.invalidate();}
            catch(RuntimeException ex){skin.showInfo("WORKSHEET REDO",ex.getMessage());}
        });commands.addView(redo);
        Button paste=feedbackButton();paste.setText("Paste cells");paste.setOnClickListener(v->advancedLabForm(
            "Paste spreadsheet block",new String[]{"Top-left address","Tab-separated cells (rows on separate lines)"},
            new String[]{canvas.selectedCell(),"1\t2\n3\t4"},
            "Atomic paste: a bad formula cancels the entire block.",values->{
                int count=advancedLinkedWorkbook().paste(values[0],values[1]);
                advancedNotebookSaved();canvas.invalidate();return "Pasted "+count+" cells.";
            }));commands.addView(paste);
        body.addView(commands);
        Button graphLink=feedbackButton();graphLink.setText("Edit graph ↔ synchronize table / trace");
        graphLink.setContentDescription("Advanced worksheet synchronized graph editing and tracing");
        graphLink.setOnClickListener(v->advancedGraphWorksheetSync());body.addView(graphLink);
        Button liveStatistics=feedbackButton();liveStatistics.setText("Insert live statistics • mean / SD / correlation / fit");
        liveStatistics.setOnClickListener(v->advancedLabForm("Linked worksheet statistics",
            new String[]{"X range (e.g. A2:A11)","Y range (e.g. B2:B11)","First empty output cell (e.g. H2)"},
            new String[]{"A2:A11","B2:B11","H2"},
            "Inserts five live formulas in one column (mean, SD, correlation, slope, intercept). " +
            "The destination must be empty. Undo returns to the previous sheet; formulas update with source changes.",fields->{
                String x=fields[0].trim(),y=fields[1].trim();
                String[] aRange=x.split(":",-1),bRange=y.split(":",-1);
                if(aRange.length!=2||bRange.length!=2)throw new IllegalArgumentException("Enter ranges like A2:A11");
                String[] formulas={"=statmean("+x+")","=statsd("+x+")","=correl("+x+","+y+")",
                    "=slope("+x+","+y+")","=intercept("+x+","+y+")"};
                AdvancedLinkedWorkbook book=advancedLinkedWorkbook();
                int[] start=AdvancedLinkedWorkbook.parseAddress(fields[2]);
                if(start[0]+formulas.length>AdvancedLinkedWorkbook.ROWS)
                    throw new IllegalArgumentException("Output needs five available rows");
                StringBuilder block=new StringBuilder();
                for(int i=0;i<formulas.length;i++){
                    String at=""+(char)('A'+start[1])+(start[0]+i+1);
                    if(!book.raw(at).isEmpty())throw new IllegalArgumentException("Output cell "+at+" is not empty");
                    if(i>0)block.append('\n');block.append(formulas[i]);
                }
                // paste validates the complete set of live formulas before committing.
                book.paste(fields[2],block.toString());advancedNotebookSaved();canvas.invalidate();
                StringBuilder output=new StringBuilder();
                for(int i=0;i<formulas.length;i++){
                    String at=""+(char)('A'+start[1])+(start[0]+i+1);
                    output.append(at).append(" • ").append(formulas[i]).append(" = ")
                        .append(book.evaluate(at)).append('\n');
                }
                return output+"Results stay linked. Use Undo to restore your previous worksheet.";
            }));body.addView(liveStatistics);
        Button linkedPredictions=feedbackButton();linkedPredictions.setText("Live regression → predicted value / R²");
        linkedPredictions.setContentDescription("Add live regression predictions tied to graph or worksheet data");
        linkedPredictions.setOnClickListener(v->advancedLabForm("Live regression and model diagnostics",
            new String[]{"X range (e.g. A2:A11)","Y range (e.g. B2:B11)",
                "Predict at input cell (e.g. A12)","First empty output cell (e.g. H9)"},
            new String[]{"A2:A11","B2:B11","A12","H9"},
            "Pastes prediction and R² formulas atomically. Any graphf() cells in the training " +
            "ranges recalculate when the plot changes. Undo restores the previous cells.",values->{
                String left=values[0].trim(),right=values[1].trim(),xCell=values[2].trim();
                AdvancedLinkedWorkbook book=advancedLinkedWorkbook();
                int[] row=AdvancedLinkedWorkbook.parseAddress(values[3]);
                if(row[0]>=AdvancedLinkedWorkbook.ROWS-1)throw new IllegalArgumentException("Two output rows are required");
                String first=""+(char)('A'+row[1])+(row[0]+1);
                String second=""+(char)('A'+row[1])+(row[0]+2);
                if(!book.raw(first).isEmpty()||!book.raw(second).isEmpty())
                    throw new IllegalArgumentException("Destination cells must be empty");
                book.paste(first,"=regpredict("+left+","+right+","+xCell+")\n"+
                    "=rsquared("+left+","+right+")");
                advancedNotebookSaved();canvas.invalidate();
                return "Live prediction " + first + " = "+book.evaluate(first)+
                    "\nRegression R² " + second + " = "+book.evaluate(second)+
                    "\nChanges to source cells or graph formulas update both.";
            }));body.addView(linkedPredictions);
        LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
        Button up=feedbackButton();up.setText("↑ Rows");up.setOnClickListener(v->canvas.previousRows());row.addView(up);
        Button down=feedbackButton();down.setText("↓ Rows");down.setOnClickListener(v->canvas.nextRows());row.addView(down);
        body.addView(row);
        LinearLayout columns=new LinearLayout(this);columns.setOrientation(LinearLayout.HORIZONTAL);
        Button previous=feedbackButton();previous.setText("← Columns");previous.setOnClickListener(v->canvas.previousColumns());columns.addView(previous);
        Button next=feedbackButton();next.setText("→ Columns");next.setOnClickListener(v->canvas.nextColumns());columns.addView(next);
        body.addView(columns);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        new AlertDialog.Builder(this).setTitle("ADVANCED • LIVE WORKSHEET")
            .setView(scroll).setNegativeButton("Done",null).show();
    }

    private void advancedLinkedMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String[] actions={"Generate live table from graph f(x)","View notebook rows",
                "Edit cell or formula","Publish XY columns to graph scatter",
                "Copy numeric CSV","Reset empty workbook","How graph linking works",
                "Open interactive spreadsheet grid (tap cells)",
                "Link geometry point coordinates (live)","Undo worksheet edit","Redo worksheet edit",
                "Paste rectangular TSV block","Fill formula down","Inspect cell dependencies",
                "Generate live graph calculus table (value / slope / integral)",
                "Live regression prediction and R² worksheet formulas"};
        new AlertDialog.Builder(this).setTitle("ADVANCED • LINKED GRAPH / SHEET")
            .setItems(actions,(dialog,i)->{
                switch(i){
                    case 0:advancedLabForm("Link graph functions",new String[]{"Start x","End x","Number of rows (2–63)"},
                        new String[]{"-5","5","21"},"Creates A = x, B = graphf(1,A2), C = graphf(2,A2), etc. " +
                        "Changing a graph expression or x cell updates formula results immediately.",v->{
                            advancedLinkedWorkbook().sampleGraph(Double.parseDouble(v[0]),Double.parseDouble(v[1]),Integer.parseInt(v[2]));
                            advancedNotebookSaved();return advancedLinkedWorkbook().preview(1,Math.min(22,Integer.parseInt(v[2])+1),4);
                        });break;
                    case 1:advancedLabForm("Show sheet rows",new String[]{"First row","Last row","Columns (1–12)"},
                        new String[]{"1","20","4"},"Displayed cells are live formula results, not static copies.",v->
                            advancedLinkedWorkbook().preview(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2])));break;
                    case 2:advancedLabForm("Edit spreadsheet cell",new String[]{"Address (A1–L64)","Value or formula"},
                        new String[]{"D2","=B2*2"},"Cell expressions start with '='; try =graphf(1,A2), =B2+C2 or =A2^2.",v->{
                            advancedLinkedWorkbook().put(v[0],v[1]);advancedNotebookSaved();
                            return v[0]+" = "+advancedLinkedWorkbook().evaluate(v[0])+"\n"+
                                    advancedLinkedWorkbook().preview(1,10,4);
                        });break;
                    case 3:advancedLabForm("Send sheet to graph",new String[]{"X column","Y column","First row","Last row"},
                        new String[]{"A","B","2","20"},"Copies valid XY rows into the current Advanced graph's scatter plot.",v->{
                            int count=advancedLinkedWorkbook().publishXY(v[0].trim(),v[1].trim(),Integer.parseInt(v[2]),Integer.parseInt(v[3]));
                            saveAdvancedRecovery();return "Sent "+count+" linked observations to Advanced scatter plot.";
                        });break;
                    case 4:advancedLabForm("Export numeric sheet",new String[]{"Rows (1–64)","Columns (1–12)"},
                        new String[]{"21","4"},"CSV includes evaluated numeric values; unresolved formulas show #ERROR.",v->{
                            String csv=advancedLinkedWorkbook().csv(Integer.parseInt(v[0]),Integer.parseInt(v[1]));
                            advancedCopy("Linked worksheet CSV",csv);return "Copied CSV:\n"+csv;
                        });break;
                    case 5:advancedLinkedNotebook=new AdvancedLinkedWorkbook(enhancedGraph);
                        advancedNotebookSaved();break;
                    case 6:skin.showInfo("ADVANCED • GRAPH LINKED CELLS",
                        "Create a sampled table. A2 holds x, B2 =graphf(1,A2) reads the live graph. " +
                        "Edit A2 to recalculate B2. Use =graphd(1,A2) for slope, " +
                        "=graphi(1,A2,A3) for area and =B2*2 for other columns. " +
                        "Send columns to scatter for XY plotting. This notebook is independent of CW Spreadsheet.");break;
                    case 7:advancedLinkedInteractive();break;
                    case 8:{int count=advancedLinkedWorkbook().linkGeometry(advancedGeometry());
                        advancedNotebookSaved();skin.showInfo("LIVE GEOMETRY LINK",
                            count+" points linked. Columns A/B use geox/geoy formulas, column C is radius.");break;}
                    case 9:advancedLinkedWorkbook().undo();advancedNotebookSaved();break;
                    case 10:advancedLinkedWorkbook().redo();advancedNotebookSaved();break;
                    case 11:advancedLabForm("Paste block",new String[]{"Top-left cell","TSV values"},
                        new String[]{"A2","1\t2\n3\t4"},"Paste rows and columns in one atomic operation.",v->{
                            int n=advancedLinkedWorkbook().paste(v[0],v[1]);advancedNotebookSaved();return "Pasted "+n+" cells.";
                        });break;
                    case 12:advancedLabForm("Fill down",new String[]{"Formula cell","Last row (1–64)"},
                        new String[]{"B2","20"},"Relative references shift. Use $A$2 to anchor a row and column.",v->{
                            int n=advancedLinkedWorkbook().fillDown(v[0],Integer.parseInt(v[1]));
                            advancedNotebookSaved();return "Filled "+n+" rows.";
                        });break;
                    case 13:advancedLabForm("Cell links",new String[]{"Cell address"},new String[]{"B2"},
                        "Show graph, geometry and cell dependencies.",v->advancedLinkedWorkbook().dependencies(v[0]));break;
                    case 14:advancedLabForm("Live calculus table",new String[]{"Start x","End x","Rows (2–63)"},
                        new String[]{"0","2","21"},"A=x, B=f(x), C=graphd(1,A2), D=graphi(1,$A$2,A3). " +
                            "Edits to A or to the plotted function recalculate the notebook.",v->{
                            advancedLinkedWorkbook().sampleGraphCalculus(Double.parseDouble(v[0]),
                                Double.parseDouble(v[1]),Integer.parseInt(v[2]));
                            advancedNotebookSaved();return advancedLinkedWorkbook().preview(1,Math.min(12,Integer.parseInt(v[2])+1),4);
                        });break;
                    case 15:advancedLabForm("Live regression formula builder",new String[]{
                        "X training range","Y training range","Predict at cell","Output cell"},
                        new String[]{"A2:A11","B2:B11","A12","H9"},
                        "Adds two linked formulas (prediction and R²). Graph-backed source cells update automatically.",v->{
                            AdvancedLinkedWorkbook book=advancedLinkedWorkbook();
                            int[] start=AdvancedLinkedWorkbook.parseAddress(v[3]);
                            if(start[0]>=AdvancedLinkedWorkbook.ROWS-1)throw new IllegalArgumentException("Two rows required");
                            String first=""+(char)('A'+start[1])+(start[0]+1);
                            String second=""+(char)('A'+start[1])+(start[0]+2);
                            if(!book.raw(first).isEmpty()||!book.raw(second).isEmpty())throw new IllegalArgumentException("Output cells not empty");
                            book.paste(first,"=regpredict("+v[0]+","+v[1]+","+v[2]+")\n"+
                                "=rsquared("+v[0]+","+v[1]+")");
                            advancedNotebookSaved();return first+" prediction "+book.evaluate(first)+
                                "; "+second+" R² "+book.evaluate(second);
                        });break;
                }
            }).setNegativeButton("Back",null).show();
    }

    /** One Advanced-only entry point for all mathematical laboratories. This
     * works with the SAME graph/geometry/worksheet objects rather than copies. */
    private void advancedIntegratedWorkspace(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        AdvancedGeometryScene geometry=advancedGeometry();
        AdvancedLinkedWorkbook workbook=advancedLinkedWorkbook();
        float density=getResources().getDisplayMetrics().density;
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        int pad=Math.round(12*density);body.setPadding(pad,pad,pad,pad);
        TextView summary=new TextView(this);summary.setTextSize(15);
        summary.setText("LIVE WORKSPACE\n"+
            "Graph plots: "+(enhancedGraph==null?0:enhancedGraph.plotCount())+
            "  •  Geometry points: "+geometry.points().size()+
            "\nWorksheet revision: "+workbook.revision()+
            "  •  Saved results: "+advancedResults.size()+
            "  •  Angle: "+angle);
        body.addView(summary);
        String last=advancedResults.latest();
        if(!last.isEmpty()){
            TextView recent=new TextView(this);recent.setTextSize(13);
            recent.setText("Last result: "+(last.length()>110?last.substring(0,110)+"…":last));
            recent.setPadding(0,pad,0,pad);body.addView(recent);
        }
        String[] actions={
            "Graph & Analyze","Live Worksheet","Geometry Canvas","Symbolic CAS",
            "Math Programs","Recent Results","Copy Workspace","Save Workspace",
            "Restore Saved","Import Snapshot","Undo Import","More Tools",
            "Graph Explorer","3D Surface","Graph ↔ Worksheet","Open saved 3D",
            "3D Implicit Mesh","Geometry Constraint Solver","CAS Extended",
            "Statistical Inference","Distributions & Graphs","Regression Models", "Open saved implicit 3D",
            "Save History Checkpoint","Undo History Checkpoint","Redo History Checkpoint",
            "Multiple Regression (X1, X2)","Graph Function Editor (up to 10)","Animated Parameter Slider",
            "Named Advanced Projects","Linked Graph + Table",
            "Sensitivity & Uncertainty","Review Snapshot Import",
            "Correlated X/Y Uncertainty","Recovery Vault & Fingerprints",
            "Multivariable Calculus & Linear Algebra"
        };
        final AlertDialog[] active={null};
        for(int start=0;start<actions.length;start+=2){
            LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
            for(int j=start;j<Math.min(start+2,actions.length);j++){
                final int option=j;Button action=feedbackButton();action.setText(actions[j]);
                action.setContentDescription("Advanced workspace: "+actions[j]);
                action.setOnClickListener(v->{
                    if(active[0]!=null)active[0].dismiss();
                    advancedWorkspaceAction(option);
                });
                row.addView(action,new LinearLayout.LayoutParams(0,Math.round(62*density),1));
            }
            body.addView(row);
        }
        TextView hint=new TextView(this);hint.setTextSize(13);
        hint.setText("All four labs share the same live graph, geometry and worksheet. " +
            "Use the notebook undo/redo for cell edits; Save Workspace for a complete snapshot. " +
            "Only Advanced contains these tools.");
        hint.setPadding(0,pad,0,0);body.addView(hint);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        active[0]=new AlertDialog.Builder(this).setTitle("ArcMath • Advanced Workspace")
            .setView(scroll).setNegativeButton("Return to Studio",null).create();
        if(active[0]!=null)active[0].show();
    }
    private void advancedWorkspaceAction(int i){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
try{switch(i){
                    case 0:openEnhancedGraph();break;
                    case 1:advancedLinkedInteractive();break;
                    case 2:advancedGeometryOpen();break;
                    case 3:advancedCasMenu();break;
                    case 4:advancedProgramOpen();break;
                    case 5:advancedResultHistory();break;
                    case 6:advancedCopy("Portable Advanced workspace",advancedWorkspaceExport());break;
                    case 7:getPreferences(0).edit().putString(ADVANCED_UNIFIED_PREF,
                        advancedWorkspaceExport()).apply();
                        skin.showInfo("WORKSPACE SAVED","All current Advanced graph, geometry, worksheet, program and last result saved.");break;
                    case 8:{String saved=getPreferences(0).getString(ADVANCED_UNIFIED_PREF,"");
                        if(saved.isEmpty())throw new IllegalArgumentException("No saved integrated workspace");
                        new AlertDialog.Builder(this).setTitle("Restore Advanced workspace?")
                            .setMessage("This replaces the current Advanced graph, geometry and worksheet. You may undo this import once.")
                            .setNegativeButton("Cancel",null)
                            .setPositiveButton("Restore",(d,which)->{
                                try{advancedWorkspaceImport(saved);advancedIntegratedWorkspace();}
                                catch(RuntimeException bad){skin.showInfo("RESTORE FAILED",bad.getMessage());}
                            }).show();break;}
                    case 9:advancedWorkspaceImportPreview();break;
                    case 10:if(advancedBeforeImport==null)throw new IllegalArgumentException("No imported session to undo");
                        String previous=advancedBeforeImport;advancedWorkspaceImport(previous);
                        advancedBeforeImport=null;break;
                    case 11:advancedNativeToolsHub();break;
                    case 12:advancedGraphingCalculatorLab();break;
                    case 13:advancedSurfaceSetup();break;
                    case 14:advancedGraphWorksheetSync();break;
                    case 15:advancedSavedSurface();break;
                    case 16:advancedImplicitSurfaceSetup();break;
                    case 17:advancedGeometryConstraintSolver();break;
                    case 18:advancedCasExtended();break;
                    case 19:advancedInferenceMenu();break;
                    case 20:advancedDistributionMenu();break;
                    case 21:advancedRegressionMenu();break;
                    case 22:advancedOpenSavedImplicit();break;
                    case 23:advancedHistoryCheckpoint();break;
                    case 24:advancedHistoryRestore(false);break;
                    case 25:advancedHistoryRestore(true);break;
                    case 26:advancedMultipleRegressionForm();break;
                    case 27:advancedNativeFunctionManager();break;
                    case 28:advancedParameterSlider();break;
                    case 29:advancedNamedProjectMenu();break;
                    case 30:advancedSplitGraphTable();break;
                    case 31:advancedSensitivityMenu();break;
                    case 32:advancedWorkspaceImportPreview();break;
                    case 33:advancedCorrelatedUncertaintyMenu();break;
                    case 34:advancedRecoveryVaultMenu();break;
                    case 35:advancedHigherMathematicsMenu();break;
                    default:return;
        }}catch(RuntimeException failure){skin.showInfo("ADVANCED WORKSPACE",failure.getMessage());}
    }
    /** Project history is persisted separately from the current project.
     * Only verified AWS snapshots enter the bounded 12-checkpoint timeline. */
    private AdvancedWorkspaceHistory advancedHistory(){
        if(advancedCheckpointHistory==null)
            advancedCheckpointHistory=AdvancedWorkspaceHistory.load(
                getPreferences(0).getString(ADVANCED_HISTORY_PREF,""));
        return advancedCheckpointHistory;
    }
    private void advancedHistoryCheckpoint(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        AdvancedWorkspaceHistory history=advancedHistory();
        boolean added=history.checkpoint(advancedWorkspaceExport());
        getPreferences(0).edit().putString(ADVANCED_HISTORY_PREF,history.save()).apply();
        skin.showInfo("ADVANCED HISTORY",(added?"Saved checkpoint.":"Current checkpoint already saved.")+
            "\nTotal: "+history.count()+" (maximum 12)\nUse Undo/Redo for saved checkpoints.");
    }
    private void advancedHistoryRestore(boolean redo){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        AdvancedWorkspaceHistory history=advancedHistory();
        String target=redo?history.previewRedo():history.previewUndo();
        // Import validates all snapshot sections before applying; the history cursor
        // advances ONLY after a successful complete replacement.
        advancedWorkspaceImport(target);
        if(redo)history.confirmRedo();else history.confirmUndo();
        getPreferences(0).edit().putString(ADVANCED_HISTORY_PREF,history.save()).apply();
        skin.showInfo("ADVANCED HISTORY",(redo?"Redo":"Undo")+" restored checkpoint "+
            (history.selectedIndex()+1)+" of "+history.count());
    }
    private void advancedMultipleRegressionForm(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        advancedLabForm("Two-predictor multiple regression",new String[]{
            "Rows x1,x2,y (one per line)","Predict x1","Predict x2"},
            new String[]{"0,0,4.9\n1,0,7.1\n0,1,1.7\n1,1,4.1\n2,0,9.2\n0,2,-1.2\n2,2,3.0",
                "1.5","0.5"},
            "Fits y = b0+b1*x1+b2*x2 with rank checks, coefficient uncertainty, " +
                "adjusted R², PRESS and 95% prediction intervals. At least five observations.",
            values->AdvancedMultipleRegression.fitCsv(values[0]).report(
                Double.parseDouble(values[1]),Double.parseDouble(values[2])));
    }
    /** Persist six independently named Advanced snapshots; never shared with the
     * hardware-fidelity profiles. Import itself is still validated and atomic. */
    private AdvancedProjectCatalog advancedProjectCatalog(){
        if(advancedProjects==null)advancedProjects=AdvancedProjectCatalog.load(
            getPreferences(0).getString(ADVANCED_PROJECTS_PREF,""));
        return advancedProjects;
    }
    private void persistAdvancedProjectCatalog(){
        getPreferences(0).edit().putString(ADVANCED_PROJECTS_PREF,
            advancedProjectCatalog().save()).apply();
    }
    private void advancedNamedProjectMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        AdvancedProjectCatalog catalog=advancedProjectCatalog();
        new AlertDialog.Builder(this).setTitle("ADVANCED • NAMED PROJECTS (6 slots)")
            .setItems(new String[]{"Save current workspace", "Open project", "Rename project",
                "Delete project", "List saved projects", "Export named project"},(dialog,choice)->{
                try{
                    if(choice==0)advancedLabForm("Save named project",new String[]{"Project name"},
                        new String[]{"Calculus Study"},"Saves the entire current Advanced workspace. " +
                        "Existing project of the same name is replaced only after validation.",values->{
                            catalog.put(values[0],advancedWorkspaceExport());persistAdvancedProjectCatalog();
                            return "Saved "+values[0]+" ("+catalog.count()+" / 6).";
                        });
                    else if(choice==4){skin.showInfo("NAMED ADVANCED PROJECTS",
                        catalog.names().isEmpty()?"No saved projects":String.join("\n",catalog.names()));}
                    else{
                        java.util.List<String> names=catalog.names();
                        if(names.isEmpty())throw new IllegalArgumentException("Save a project first");
                        new AlertDialog.Builder(this).setTitle("Choose an Advanced project")
                            .setItems(names.toArray(new String[0]),(select,index)->{
                                String name=names.get(index);
                                try{
                                    if(choice==1)new AlertDialog.Builder(this)
                                        .setTitle("Restore project: "+name+"?")
                                        .setMessage("Replaces the current Advanced project after full validation. " +
                                            "Undo Import can restore your previous session.")
                                        .setNegativeButton("Cancel",null)
                                        .setPositiveButton("Restore",(answer,which)->{
                                            try{advancedWorkspaceImport(catalog.get(name));
                                                skin.showInfo("PROJECT RESTORED",name);}
                                            catch(RuntimeException error){skin.showInfo("PROJECT RESTORE FAILED",error.getMessage());}
                                        }).show();
                                    else if(choice==2)advancedLabForm("Rename saved project",
                                        new String[]{"New project name"},new String[]{name},
                                        "The saved content is preserved.",values->{
                                            catalog.rename(name,values[0]);persistAdvancedProjectCatalog();
                                            return "Renamed "+name+" to "+values[0];});
                                    else if(choice==3)new AlertDialog.Builder(this)
                                        .setTitle("Delete saved project: "+name+"?")
                                        .setNegativeButton("Cancel",null)
                                        .setPositiveButton("Delete",(answer,which)->{
                                            catalog.remove(name);persistAdvancedProjectCatalog();
                                        }).show();
                                    else if(choice==5)advancedCopy("Named Advanced project "+name,catalog.get(name));
                                }catch(RuntimeException bad){skin.showInfo("NAMED PROJECTS",bad.getMessage());}
                            }).setNegativeButton("Back",null).show();
                    }
                }catch(RuntimeException bad){skin.showInfo("NAMED PROJECTS",bad.getMessage());}
            }).setNegativeButton("Close",null).show();
    }
    /** A real linked chart and numerical table are shown together in the same
     * Android view. Touching the chart updates the selected row and graph trace. */
    private void advancedSplitGraphTable(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(enhancedGraph==null||enhancedGraph.formulas().isEmpty()){
            skin.showInfo("LINKED GRAPH + TABLE","Add a rectangular graph function first.");return;
        }
        AdvancedGraphTableInspector.Snapshot snapshot=AdvancedGraphTableInspector.sample(
            enhancedGraph,enhancedGraph.minX(),enhancedGraph.maxX(),41);
        int density=Math.max(1,Math.round(getResources().getDisplayMetrics().density));
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(8*density,8*density,8*density,8*density);
        TextView intro=new TextView(this);intro.setText("Touch the plot to choose a table row. " +
            "The selected X also moves the Advanced graph trace. Undefined values remain blank in CSV.");
        body.addView(intro);
        AdvancedSplitGraphCanvas plot=new AdvancedSplitGraphCanvas(this,snapshot);
        body.addView(plot,new LinearLayout.LayoutParams(-1,230*density));
        TextView selected=new TextView(this);selected.setTextSize(15);
        selected.setText("Trace x = "+snapshot.rows.get(0).x);body.addView(selected);
        TextView table=new TextView(this);table.setTextSize(12);table.setTextIsSelectable(true);
        table.setText(snapshot.preview(41));
        ScrollView scrollTable=new ScrollView(this);scrollTable.addView(table);
        body.addView(scrollTable,new LinearLayout.LayoutParams(-1,220*density));
        plot.setTraceListener((row,x)->{
            enhancedGraph.trace(x);
            selected.setText("Selected table row "+(row+1)+" • x = "+x+
                " • "+snapshot.preview(row+1).split("\n")[row+1]);
        });
        new AlertDialog.Builder(this).setTitle("ADVANCED • LIVE GRAPH + TABLE")
            .setView(body)
            .setNeutralButton("Copy CSV",(d,w)->advancedCopy("Linked plot CSV",snapshot.csv()))
            .setPositiveButton("Return to graph",(d,w)->refreshEnhancedGraph())
            .setNegativeButton("Close",null).show();
    }

    /** Phone-native function list, separate from the original physical MODE menus. */
    private void advancedNativeFunctionManager(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(enhancedGraph==null)openEnhancedGraph();
        java.util.List<String> functions=enhancedGraph.formulas();
        String[] labels=new String[functions.size()+1];labels[0]="+ Add rectangular function (10 total plots max)";
        for(int i=0;i<functions.size();i++)labels[i+1]="f"+(i+1)+"(x) = "+functions.get(i);
        new AlertDialog.Builder(this).setTitle("ADVANCED • FUNCTION EDITOR")
            .setItems(labels,(d,choice)->{
                if(choice==0){
                    advancedLabForm("Add graph function",new String[]{"y = f(x)"},new String[]{"sin(x)"},
                        "Adds a validated curve. Polar, parametric and implicit plots share the ten-plot limit.",v->{
                            if(enhancedGraph.plotCount()>=EnhancedGraphWorkspace.MAX_CURVES)
                                throw new IllegalArgumentException("Maximum ten plots reached");
                            EnhancedGraphWorkspace candidate=EnhancedGraphWorkspace.restoreState(enhancedGraph.saveState(),vars);
                            candidate.add(v[0]);candidate.requireVisible(candidate.formulas().size()-1);candidate.scene();
                            enhancedGraph=candidate;advancedLinkedWorkbook().attachGraph(enhancedGraph);
                            refreshEnhancedGraph();saveAdvancedRecovery();
                            return "Added f"+candidate.formulas().size()+"(x) = "+v[0];
                        });return;
                }
                int index=choice-1;
                new AlertDialog.Builder(this).setTitle("Function "+(index+1))
                    .setItems(new String[]{"Edit function","Remove function","Trace function"},(dialog,action)->{
                        try{
                            if(action==0)advancedLabForm("Edit graph function",new String[]{"y = f(x)"},
                                new String[]{enhancedGraph.formulas().get(index)},"Validates before replacing the existing plot.",v->{
                                    EnhancedGraphWorkspace candidate=EnhancedGraphWorkspace.restoreState(enhancedGraph.saveState(),vars);
                                    candidate.replace(index,v[0]);candidate.requireVisible(index);candidate.scene();
                                    enhancedGraph=candidate;advancedLinkedWorkbook().attachGraph(enhancedGraph);
                            refreshEnhancedGraph();saveAdvancedRecovery();
                                    return "Function "+(index+1)+" updated";
                                });
                            else if(action==1){
                                EnhancedGraphWorkspace candidate=EnhancedGraphWorkspace.restoreState(enhancedGraph.saveState(),vars);
                                candidate.remove(index);candidate.scene();enhancedGraph=candidate;advancedLinkedWorkbook().attachGraph(enhancedGraph);
                                enhancedGraphSelected=Math.max(0,Math.min(index,candidate.formulas().size()-1));
                                refreshEnhancedGraph();saveAdvancedRecovery();
                            }else{enhancedGraphSelected=index;enhancedGraphTraceInfo();}
                        }catch(RuntimeException bad){skin.showInfo("FUNCTION EDIT",bad.getMessage());}
                    }).setNegativeButton("Back",null).show();
            }).setNegativeButton("Close",null).show();
    }
    private void advancedParameterSlider(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(enhancedGraph==null||enhancedGraph.formulas().isEmpty()){
            skin.showInfo("PARAMETER SLIDER","Add a rectangular graph function first.");return;
        }
        String[] names=new String[enhancedGraph.formulas().size()];
        for(int i=0;i<names.length;i++)names[i]="Function "+(i+1)+" • "+enhancedGraph.formulas().get(i);
        new AlertDialog.Builder(this).setTitle("ADVANCED • PARAMETER SLIDER")
            .setItems(names,(dialog,index)->advancedLabForm("Parameter sweep setup",
                new String[]{"Expression containing a (e.g. a*x^2)","Minimum a","Maximum a"},
                new String[]{"a*x^2","-3","3"},
                "Calculate to open live slider. Moving the slider updates the selected function; Cancel restores it.",values->{
                    String template=values[0];double low=Double.parseDouble(values[1]),high=Double.parseDouble(values[2]);
                    AdvancedParameterSweep.frame(template,low,high,0,100);
                    final String saved=enhancedGraph.saveState();
                    LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
                    TextView status=new TextView(this);status.setText("a = "+low);body.addView(status);
                    android.widget.SeekBar slider=new android.widget.SeekBar(this);slider.setMax(100);body.addView(slider);
                    final boolean[] keep={false};
                    android.app.AlertDialog popup=new AlertDialog.Builder(this).setTitle("LIVE PARAMETER • a")
                        .setView(body).setNegativeButton("Restore Original",null)
                        .setPositiveButton("Keep Current Graph",(d,w)->keep[0]=true).create();
                    slider.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
                        public void onStartTrackingTouch(android.widget.SeekBar s){}
                        public void onStopTrackingTouch(android.widget.SeekBar s){}
                        public void onProgressChanged(android.widget.SeekBar s,int progress,boolean user){
                            try{
                                String expression=AdvancedParameterSweep.frame(template,low,high,progress,100);
                                EnhancedGraphWorkspace candidate=EnhancedGraphWorkspace.restoreState(enhancedGraph.saveState(),vars);
                                candidate.replace(index,expression);candidate.scene();
                                enhancedGraph=candidate;advancedLinkedWorkbook().attachGraph(enhancedGraph);
                                refreshEnhancedGraph();
                                status.setText("a = "+(low+(high-low)*progress/100.0));
                            }catch(RuntimeException failure){status.setText("Cannot plot parameter: "+failure.getMessage());}
                        }
                    });
                    popup.setOnDismissListener(d->{
                        if(!keep[0]){
                            enhancedGraph=EnhancedGraphWorkspace.restoreState(saved,vars);
                            advancedLinkedWorkbook().attachGraph(enhancedGraph);refreshEnhancedGraph();
                        }else saveAdvancedRecovery();
                    });popup.show();slider.setProgress(50);
                    return "Slider opened for function "+(index+1);
                }))
            .setNegativeButton("Back",null).show();
    }
    /** Advanced-only two-way graph/worksheet editing, without entering CW TABLE. */
    private void advancedGraphWorksheetSync(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        new AlertDialog.Builder(this).setTitle("ADVANCED • GRAPH ↔ WORKSHEET")
            .setItems(new String[]{"Edit graph and regenerate linked table",
                "Trace graph at selected worksheet cell","Open synchronized worksheet","View graph and table status"},(dialog,option)->{
                try{
                    AdvancedGraphTableBridge bridge=new AdvancedGraphTableBridge(enhancedGraph,advancedLinkedWorkbook());
                    switch(option){
                    case 0:advancedLabForm("Graph ↔ worksheet",new String[]{"Function number (1–10)","y = f(x)",
                        "Start x","End x","Table rows (2–63)"},
                        new String[]{"1",enhancedGraph.formulas().isEmpty()?"x^2":enhancedGraph.formulas().get(0),
                            Double.toString(enhancedGraph.minX()),Double.toString(enhancedGraph.maxX()),"21"},
                        "Edits the graph and rebuilds the linked worksheet. If validation fails, the graph and sheet remain unchanged.",v->{
                            bridge.editAndResample(Integer.parseInt(v[0])-1,v[1],Double.parseDouble(v[2]),
                                Double.parseDouble(v[3]),Integer.parseInt(v[4]));
                            advancedNotebookSaved();saveAdvancedRecovery();
                            return advancedLinkedWorkbook().preview(1,Math.min(12,Integer.parseInt(v[4])+1),4);
                        });break;
                    case 1:advancedLabForm("Trace graph from cell",new String[]{"Cell holding x"},
                        new String[]{"A2"},"Uses the current sheet value to position the graph trace.",v->{
                            double x=bridge.traceAtCell(v[0]);saveAdvancedRecovery();
                            return "Graph trace x = "+x+"\n"+bridge.status(v[0]);
                        });break;
                    case 2:advancedLinkedInteractive();break;
                    default:skin.showInfo("SYNCHRONIZED GRAPH / TABLE",bridge.status("A2"));break;
                    }
                }catch(RuntimeException failure){skin.showInfo("GRAPH / WORKSHEET",failure.getMessage());}
            }).setNegativeButton("Back",null).show();
    }
    private void advancedResultHistory(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        java.util.List<String> entries=advancedResults.entries();
        if(entries.isEmpty()){skin.showInfo("RESULT SHELF","Run a CAS, geometry, spreadsheet or math calculation to keep its result here.");return;}
        String[] labels=new String[entries.size()];
        for(int i=0;i<entries.size();i++){
            String text=entries.get(i);int newline=text.indexOf('\n');
            labels[i]=(i+1)+". "+text.substring(0,newline<0?text.length():newline);
        }
        new AlertDialog.Builder(this).setTitle("ADVANCED • RECENT RESULTS")
            .setItems(labels,(d,index)->new AlertDialog.Builder(this)
                .setTitle(labels[index]).setMessage(entries.get(index))
                .setPositiveButton("Copy",(x,which)->advancedCopy("Advanced result",entries.get(index)))
                .setNegativeButton("Close",null).show())
            .setNegativeButton("Back",null).show();
    }
    private String advancedWorkspaceExport(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)
            throw new IllegalArgumentException("Advanced mode only");
        String graphState=enhancedGraph==null||
            (enhancedGraph.plotCount()==0&&enhancedGraph.scatter()==null&&
                enhancedGraph.regionLabels().isEmpty()&&enhancedGraph.inequalityLabels().isEmpty())
            ?"":enhancedGraph.saveState();
        return AdvancedWorkspaceArchive.pack(graphState,advancedGeometry().save(),
            advancedLinkedWorkbook().save(),getPreferences(0).getString(ADVANCED_SCRIPT_PREF,""),
            advancedResults.latest(),advancedConstraints==null?"":advancedConstraints.save());
    }
    /** A dedicated two-step preview: malformed data is never used to replace a session.
     * The existing transactional importer still independently validates at commit. */
    private void advancedWorkspaceImportPreview(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        // Large snapshots can approach 900 KB. Inspect clipboard data directly
        // without inserting a huge Base64 string into an editable text widget.
        android.content.ClipboardManager clipboard=(android.content.ClipboardManager)
            getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if(clipboard!=null&&clipboard.hasPrimaryClip()){
            android.content.ClipData clip=clipboard.getPrimaryClip();
            if(clip!=null&&clip.getItemCount()>0){
                CharSequence text=clip.getItemAt(0).coerceToText(this);
                if(text!=null&&text.length()<=920000&&
                    (text.toString().startsWith("AWS1:")||text.toString().startsWith("AWS2:"))){
                    advancedWorkspaceReviewAndConfirm(text.toString());return;
                }
            }
        }
        EditText input=new EditText(this);
        input.setHint("Paste complete AWS1:/AWS2: snapshot");
        input.setContentDescription("Advanced workspace snapshot text to review");
        input.setSingleLine(false);
        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle("Advanced • Review workspace snapshot")
            .setMessage("Copy an Advanced workspace snapshot before opening this tool, or paste it here. Nothing is replaced without a second confirmation.")
            .setView(input)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Review",null).create();
        dialog.setOnShowListener(ignored->dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v->{
                if(advancedWorkspaceReviewAndConfirm(input.getText().toString().trim()))dialog.dismiss();
            }));
        dialog.show();
    }
    private boolean advancedWorkspaceReviewAndConfirm(String snapshot){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return false;
        try{
            AdvancedWorkspaceArchive a=AdvancedWorkspaceArchive.unpack(snapshot);
            EnhancedGraphWorkspace graph=a.graph.isEmpty()?null:EnhancedGraphWorkspace.restoreState(a.graph,vars);
            if(graph!=null)graph.scene();
            AdvancedGeometryScene geometry=AdvancedGeometryScene.load(a.geometry);
            if(!a.geometryRules.isEmpty()){
                AdvancedPersistentConstraints rules=AdvancedPersistentConstraints.load(a.geometryRules);
                if(!rules.scene.save().equals(geometry.save()))
                    throw new IllegalArgumentException("Geometry constraints mismatch");
            }
            AdvancedLinkedWorkbook sheet=AdvancedLinkedWorkbook.load(a.worksheet,graph);
            sheet.attachGeometry(geometry);
            String detail="Checksum and all graph/geometry/worksheet sections validated.\n"+
                "Incoming graph formulas: "+(graph==null?0:graph.formulas().size())+"\n"+
                "Incoming geometry points: "+geometry.points().size()+"\n"+
                "Incoming worksheet revision: "+sheet.revision()+"\n\n"+
                "Current graph formulas: "+(enhancedGraph==null?0:enhancedGraph.formulas().size())+"\n"+
                "Current geometry points: "+advancedGeometry().points().size()+"\n\n"+
                "Import replaces current Advanced graph, geometry, worksheet and saved script. " +
                "The previous snapshot can be restored once using Undo Import.";
            new AlertDialog.Builder(this).setTitle("Confirm Advanced import")
                .setMessage(detail).setNegativeButton("Keep current",null)
                .setPositiveButton("Replace workspace",(d,which)->{
                    try{advancedWorkspaceImport(snapshot);
                        skin.showInfo("WORKSPACE IMPORTED","Advanced snapshot imported. Undo Import is available in Integrated Workspace.");}
                    catch(RuntimeException invalid){skin.showInfo("IMPORT FAILED",invalid.getMessage());}
                }).show();
            return true;
        }catch(RuntimeException failure){
            skin.showInfo("SNAPSHOT NOT VALID",failure.getMessage()==null?"Invalid snapshot":failure.getMessage());
            return false;
        }
    }
    private void advancedSensitivityMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(enhancedGraph==null||enhancedGraph.formulas().isEmpty()){
            skin.showInfo("ADVANCED • UNCERTAINTY","Plot an ordinary y=f(x) function first.");return;
        }
        advancedUncertaintyStudio(false);
    }
    private void advancedCorrelatedUncertaintyMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        advancedUncertaintyStudio(true);
    }
    /** One native Advanced-only view with immutable simulation data, touch-inspected
     * histogram/CDF, and separate, stale-input-guarded raw sample/bin exports. */
    private void advancedUncertaintyStudio(boolean correlated){
        final String title=correlated?"CORRELATED X/Y UNCERTAINTY":"SENSITIVITY & UNCERTAINTY";
        final String[] prompts=correlated?
            new String[]{"z = f(x,y)","Nominal x","Nominal y","Input σx","Input σy","Correlation ρ (-0.99..0.99)","Even samples (200–4000)"}:
            new String[]{"Function number (1–10)","Nominal x","Input σ","Even samples (200–4000)"};
        final String[] defaults=correlated?
            new String[]{"x+2*y","1","2","0.1","0.2","0.5","1000"}:
            new String[]{"1","1","0.1","1000"};
        float density=getResources().getDisplayMetrics().density;
        int pad=Math.round(12*density);
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(pad,pad,pad,pad);
        TextView hint=new TextView(this);hint.setTextSize(13);
        hint.setText(correlated?
            "Simulate two correlated Normal inputs through z=f(x,y). ρ is specified, not estimated. No calculator memory is modified.":
            "Propagate normally distributed uncertainty through an existing graph function. Results are reproducible and read-only.");
        body.addView(hint);
        EditText[] inputs=new EditText[prompts.length];
        for(int i=0;i<prompts.length;i++){
            TextView prompt=new TextView(this);prompt.setText(prompts[i]);body.addView(prompt);
            EditText field=new EditText(this);field.setInputType(InputType.TYPE_CLASS_TEXT);
            field.setSingleLine(true);field.setText(defaults[i]);
            field.setContentDescription("Advanced uncertainty • "+prompts[i]);body.addView(field);inputs[i]=field;
        }
        TextView summary=new TextView(this);summary.setTextSize(13);summary.setTextIsSelectable(true);
        summary.setText("Select Calculate to generate a distribution. Output quantiles are NOT parameter confidence intervals.");
        summary.setPadding(0,pad,0,pad);body.addView(summary);
        LinearLayout chartArea=new LinearLayout(this);chartArea.setOrientation(LinearLayout.VERTICAL);
        final String[][] calculated={null};
        final String[] rawSamples={null},rawBins={null};
        Button run=feedbackButton();run.setText("Calculate & Plot");
        run.setOnClickListener(v->{
            rawSamples[0]=null;rawBins[0]=null;calculated[0]=null;chartArea.removeAllViews();
            try{
                String[] values=new String[inputs.length];
                for(int i=0;i<inputs.length;i++)values[i]=inputs[i].getText().toString().trim();
                double[] samples;String reportText;
                if(correlated){
                    AdvancedCorrelatedUncertainty.Report result=AdvancedCorrelatedUncertainty.analyze(
                        values[0],angle,vars,Double.parseDouble(values[1]),Double.parseDouble(values[2]),
                        Double.parseDouble(values[3]),Double.parseDouble(values[4]),
                        Double.parseDouble(values[5]),Integer.parseInt(values[6]));
                    samples=result.outputSamples();reportText=result.readable();rawSamples[0]=result.csv();
                }else{
                    AdvancedSensitivityLab.Report report=AdvancedSensitivityLab.analyze(
                        enhancedGraph,Integer.parseInt(values[0])-1,Double.parseDouble(values[1]),
                        Double.parseDouble(values[2]),Integer.parseInt(values[3]));
                    samples=report.outputSamples();reportText=report.readable();rawSamples[0]=report.csv();
                }
                AdvancedUncertaintyDistribution plot=new AdvancedUncertaintyDistribution(samples,20);
                rawBins[0]=plot.csv();calculated[0]=values;
                summary.setText(reportText);advancedResults.add(title,reportText);
                AdvancedUncertaintyCanvas canvas=new AdvancedUncertaintyCanvas(this,plot);
                chartArea.addView(canvas,new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,Math.round(260*density)));
                TextView inspected=new TextView(this);inspected.setTextSize(12);
                inspected.setText("Tap a bar/position to inspect its interval. " + plot.binSummary(0));
                chartArea.addView(inspected);
                canvas.setOnSelection((bin,description)->inspected.setText(description));
                LinearLayout modes=new LinearLayout(this);modes.setOrientation(LinearLayout.HORIZONTAL);
                Button histogram=feedbackButton();histogram.setText("Histogram");
                histogram.setOnClickListener(t->canvas.setCdf(false));
                modes.addView(histogram,new LinearLayout.LayoutParams(0,Math.round(52*density),1));
                Button cumulative=feedbackButton();cumulative.setText("Empirical CDF");
                cumulative.setOnClickListener(t->canvas.setCdf(true));
                modes.addView(cumulative,new LinearLayout.LayoutParams(0,Math.round(52*density),1));
                chartArea.addView(modes);
            }catch(RuntimeException failure){
                rawSamples[0]=null;rawBins[0]=null;calculated[0]=null;
                summary.setText("Check inputs: "+(failure.getMessage()==null?"Invalid parameters":failure.getMessage()));
            }
        });body.addView(run);
        body.addView(chartArea);
        LinearLayout exports=new LinearLayout(this);exports.setOrientation(LinearLayout.HORIZONTAL);
        Button sampleButton=feedbackButton();sampleButton.setText("Copy samples CSV");
        sampleButton.setOnClickListener(v->{
            if(rawSamples[0]==null||!advancedSameInput(inputs,calculated[0])){
                summary.setText("Inputs changed or no result. Calculate again before exporting samples.");return;}
            advancedCopy(title+" sample CSV",rawSamples[0]);
        });exports.addView(sampleButton,new LinearLayout.LayoutParams(0,Math.round(58*density),1));
        Button binButton=feedbackButton();binButton.setText("Copy bins CSV");
        binButton.setOnClickListener(v->{
            if(rawBins[0]==null||!advancedSameInput(inputs,calculated[0])){
                summary.setText("Inputs changed or no result. Calculate again before exporting bins.");return;}
            advancedCopy(title+" histogram CSV",rawBins[0]);
        });exports.addView(binButton,new LinearLayout.LayoutParams(0,Math.round(58*density),1));
        body.addView(exports);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        new AlertDialog.Builder(this).setTitle("ADVANCED • "+title).setView(scroll)
            .setNegativeButton("Close",null).show();
    }
    /** A persistent pre-import recovery slot, independent of the manual 12-checkpoint history.
     * Imports never overwrite it until the incoming and current snapshots validate. */
    private void advancedRecoveryVaultMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        final String backup=getPreferences(0).getString(ADVANCED_PREIMPORT_PREF,"");
        String[] options={"Inspect current fingerprint","Inspect pre-import backup",
            "Restore pre-import backup","Copy pre-import backup","Clear pre-import backup"};
        new AlertDialog.Builder(this).setTitle("ADVANCED • RECOVERY VAULT")
            .setMessage("A successful workspace import stores a persistent copy of the previous Advanced workspace. " +
                "Independent of the manual checkpoint history. Backups are local to this app installation.")
            .setItems(options,(dialog,index)->{
                try{switch(index){
                    case 0:skin.showInfo("CURRENT WORKSPACE",AdvancedSnapshotFingerprint.description(advancedWorkspaceExport()));break;
                    case 1:if(backup.isEmpty())throw new IllegalArgumentException("No pre-import backup available");
                        skin.showInfo("PRE-IMPORT BACKUP",AdvancedSnapshotFingerprint.description(backup));break;
                    case 2:if(backup.isEmpty())throw new IllegalArgumentException("No pre-import backup available");
                        // Existing preview validates all sections and prompts before replacement.
                        advancedWorkspaceReviewAndConfirm(backup);break;
                    case 3:if(backup.isEmpty())throw new IllegalArgumentException("No pre-import backup available");
                        AdvancedWorkspaceArchive.unpack(backup);
                        advancedCopy("Advanced pre-import backup",backup);break;
                    case 4:if(backup.isEmpty())throw new IllegalArgumentException("No pre-import backup available");
                        new AlertDialog.Builder(this).setTitle("Clear recovery backup?")
                            .setMessage("This deletes the local pre-import backup; manual saved projects and checkpoints remain untouched.")
                            .setNegativeButton("Cancel",null)
                            .setPositiveButton("Clear",(d,w)->{
                                if(getPreferences(0).edit().remove(ADVANCED_PREIMPORT_PREF).commit())
                                    skin.showInfo("RECOVERY VAULT","Pre-import backup cleared.");
                                else skin.showInfo("RECOVERY VAULT","Could not persist backup removal.");
                            }).show();break;
                    default:break;
                }}catch(RuntimeException invalid){skin.showInfo("RECOVERY VAULT",invalid.getMessage());}
            }).setNegativeButton("Close",null).show();
    }
    private void advancedWorkspaceImport(String snapshot){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)
            throw new IllegalArgumentException("Advanced mode only");
        // Validate ALL candidates first. Never partly overwrite an active session.
        AdvancedWorkspaceArchive archive=AdvancedWorkspaceArchive.unpack(snapshot);
        EnhancedGraphWorkspace nextGraph=archive.graph.isEmpty()?null:
            EnhancedGraphWorkspace.restoreState(archive.graph,vars);
        if(nextGraph!=null)nextGraph.scene();
        AdvancedGeometryScene nextGeometry=AdvancedGeometryScene.load(archive.geometry);
        AdvancedPersistentConstraints nextRules=null;
        if(!archive.geometryRules.isEmpty()){
            nextRules=AdvancedPersistentConstraints.load(archive.geometryRules);
            if(!nextRules.scene.save().equals(nextGeometry.save()))
                throw new IllegalArgumentException("Geometry constraints do not match archived construction");
        }
        AdvancedLinkedWorkbook nextSheet=AdvancedLinkedWorkbook.load(archive.worksheet,nextGraph);
        nextSheet.attachGeometry(nextGeometry);
        String before=advancedWorkspaceExport();
        // Synchronously persist the previous COMPLETE workspace before altering live objects.
        // If storage cannot accept this copy, abort rather than sacrifice recovery.
        if(!getPreferences(0).edit().putString(ADVANCED_PREIMPORT_PREF,before).commit())
            throw new IllegalStateException("Unable to persist pre-import recovery copy");
        enhancedGraph=nextGraph;advancedGeometry=nextGeometry;advancedConstraints=nextRules;advancedLinkedNotebook=nextSheet;
        advancedBeforeImport=before;
        if(advancedGeometryView!=null)advancedGeometryView.setScene(nextGeometry);
        getPreferences(0).edit()
            .putString(ADVANCED_GEOMETRY_PREF,nextGeometry.save())
            .putString(ADVANCED_CONSTRAINTS_PREF,nextRules==null?"":nextRules.save())
            .putString(ADVANCED_LINKED_PREF,nextSheet.save())
            .putString(ADVANCED_SCRIPT_PREF,archive.script).apply();
        if(!archive.lastResult.isEmpty())advancedResults.add("Restored",archive.lastResult);
        saveAdvancedRecovery();
        if(nextGraph!=null)refreshEnhancedGraph();
        else{skin.closeEnhancedGraph();skin.showAdvancedStudioHome();}
    }
    private void advancedNativeToolsHub(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        // Eight task-driven destinations, instead of a 14-entry scrolling list.
        // Advanced mathematical categories are one level down, other major labs
        // are always reachable directly from the Tools tile.
        String[] destinations={
            "Math Workbench • matrices, vectors and statistics",
            "Symbolic CAS • algebra and derivatives",
            "Geometry Canvas • drag and construct",
            "Math Programs • automate calculations",
            "Linked Notebook • graph / table / spreadsheet",
            "Everyday Tools • finance and engineering",
            "Graphs & Analysis Lab",
            "Scientific expression editor",
            "Specialist compatibility tools",
            "Integrated Workspace • synchronized dashboard",
            "Graph Explorer • scan, curves, tables, numerical solver",
            "3D Surface • rotate, tilt and export z=f(x,y)",
            "Phase Portrait • 2D vector fields, trajectories, equilibria",
            "QR Share • copy/scan expression without switching modes",
            "QR Import • add scanned ArcMath graph from clipboard",
            "Sensitivity • propagate graph input uncertainty",
            "Workspace Import • validate and review first",
            "Correlated inputs • joint uncertainty & CDF",
            "Recovery Vault • inspect/restore previous workspace",
            "Higher Mathematics • Hessian, Newton, QR least squares, eigenvalues"
        };
        new AlertDialog.Builder(this)
            .setTitle("ARCMATH ADVANCED • LABS & TOOLS")
            .setItems(destinations,(dialog,index)->{
                switch(index){
                    case 0:advancedNativeMathPicker();break;
                    case 1:advancedCasMenu();break;
                    case 2:advancedGeometryOpen();break;
                    case 3:advancedProgramOpen();break;
                    case 4:advancedLinkedMenu();break;
                    case 5:openPracticalTools();break;
                    case 6:openEnhancedGraph();advancedAnalyzeMenu();break;
                    case 7:advancedScientificSheet();break;
                    case 8:advancedToolsHub();break;
                    case 9:advancedIntegratedWorkspace();break;
                    case 10:advancedGraphingCalculatorLab();break;
                    case 11:advancedSurfaceSetup();break;
                    case 12:advancedPhasePortraitStudio();break;
                    case 13:advancedShareQr();break;
                    case 14:advancedImportGraphQr();break;
                    case 15:advancedSensitivityMenu();break;
                    case 16:advancedWorkspaceImportPreview();break;
                    case 17:advancedCorrelatedUncertaintyMenu();break;
                    case 18:advancedRecoveryVaultMenu();break;
                    case 19:advancedHigherMathematicsMenu();break;
                    default:break;
                }
            }).setNegativeButton("Back to Studio",null).show();
    }
    /** Source-isolated numerical methods: none is part of the four hardware profiles. */
    private void advancedHigherMathematicsMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String[] entries={
            "Gradient, Hessian and stationary-point classification",
            "Damped Newton local minimum in two variables",
            "Householder QR least-squares fit",
            "Symmetric matrix eigenvalues and eigenvectors"
        };
        new AlertDialog.Builder(this).setTitle("ADVANCED • HIGHER MATHEMATICS")
            .setItems(entries,(dialog,which)->advancedHigherMathematicsForm(which))
            .setNegativeButton("Back to Labs",(d,which)->advancedNativeToolsHub()).show();
    }
    private void advancedHigherMathematicsForm(int which){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        switch(which){
            case 0:
                advancedCsvForm("GRADIENT & HESSIAN",new String[]{"f(x,y)","x","y"},
                    new String[]{"x^2+2*y^2","0","0"},
                    "Numerical partial derivatives, symmetric Hessian and local stationary-point classification. " +
                    "Supports the current Advanced angle setting, without modifying saved variables.",v->{
                    AdvancedMultivariableCalculus.Derivatives result=AdvancedMultivariableCalculus.derivatives(
                        v[0],angle,evaluationVariables(),Double.parseDouble(v[1]),Double.parseDouble(v[2]));
                    return new String[]{result.readable(),result.csv(),null};
                });break;
            case 1:
                advancedCsvForm("DAMPED NEWTON MINIMUM",new String[]{"f(x,y)","Starting x","Starting y"},
                    new String[]{"(x-3)^2+2*(y+1)^2","0","0"},
                    "Bounded and damped Newton search. Requires a positive-definite Hessian; " +
                    "convergence is local, not proof of a global minimum.",v->{
                    AdvancedMultivariableCalculus.Minimum result=AdvancedMultivariableCalculus.localMinimum(
                        v[0],angle,evaluationVariables(),Double.parseDouble(v[1]),Double.parseDouble(v[2]));
                    return new String[]{result.readable(),result.solution.csv(),null};
                });break;
            case 2:
                advancedCsvForm("QR LEAST SQUARES",new String[]{"Design matrix rows (semicolon separated)","Target values"},
                    new String[]{"1,0; 1,1; 1,2; 1,3","1,3,5,7"},
                    "Enter rows separated by semicolons and numbers separated by commas. " +
                    "Supports 2–50 rows, up to 6 columns, full column rank. Uses Householder QR, not normal equations.",v->{
                    AdvancedNumericalLinearAlgebra.LeastSquares result=AdvancedNumericalLinearAlgebra.leastSquares(
                        AdvancedNumericalLinearAlgebra.parseMatrix(v[0]),AdvancedNumericalLinearAlgebra.parseVector(v[1]));
                    return new String[]{result.readable(),result.csv(),null};
                });break;
            case 3:
                advancedCsvForm("SYMMETRIC EIGENSYSTEM",new String[]{"Symmetric matrix rows (semicolon separated)"},
                    new String[]{"2,1; 1,2"},
                    "Jacobi eigenvalues/eigenvectors for real symmetric 2×2 to 6×6 matrices. " +
                    "Eigenvector signs and repeated-eigenvalue bases need not be unique.",v->{
                    AdvancedNumericalLinearAlgebra.Eigen result=AdvancedNumericalLinearAlgebra.symmetricEigen(
                        AdvancedNumericalLinearAlgebra.parseMatrix(v[0]));
                    return new String[]{result.readable(),result.csv(),null};
                });break;
            default:throw new IllegalArgumentException("Unknown higher mathematics tool");
        }
    }
    private void advancedNativeMathPicker(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String[] categories={
            "Matrices & linear systems", "Vectors & geometry algebra",
            "Complex numbers", "Equation solving", "Statistics & regression",
            "Number systems", "Probability & counting"
        };
        AdvancedMathWorkbench.Group[] groups={
            AdvancedMathWorkbench.Group.MATRICES,AdvancedMathWorkbench.Group.VECTORS,
            AdvancedMathWorkbench.Group.COMPLEX,AdvancedMathWorkbench.Group.EQUATIONS,
            AdvancedMathWorkbench.Group.STATISTICS,AdvancedMathWorkbench.Group.NUMBER_SYSTEMS,
            AdvancedMathWorkbench.Group.PROBABILITY
        };
        new AlertDialog.Builder(this)
            .setTitle("ADVANCED • MATH WORKBENCH")
            .setItems(categories,(dialog,index)->advancedNativeMathGroup(groups[index]))
            .setNegativeButton("Back to Labs",(dialog,ignored)->advancedNativeToolsHub())
            .show();
    }
    private void advancedNativeMathGroup(AdvancedMathWorkbench.Group group){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        AdvancedMathWorkbench.Operation[] operations=AdvancedMathWorkbench.operations(group);
        String[] labels=new String[operations.length];
        for(int i=0;i<operations.length;i++)labels[i]=operations[i].label;
        new AlertDialog.Builder(this)
                .setTitle("ADVANCED • "+group.name().replace('_',' '))
                .setItems(labels,(dialog,selected)->advancedMathEditor(operations[selected]))
                .setNegativeButton("Back to categories",(dialog,ignored)->advancedNativeToolsHub())
                .show();
    }

    /** All optional mathematical capabilities are reachable from Advanced Studio,
     * with original physical calculator profiles left untouched. */
    private void advancedToolsHub(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        showKeyMenu("ADVANCED • UNIFIED WORKBENCH",new String[]{
            "Matrices • determinant, inverse, systems",
            "Vectors • dot, cross, angle, projection",
            "Complex • arithmetic and polar",
            "Equations • quadratic and numeric SOLVE",
            "Statistics • summaries and regression",
            "Number systems • bases 2 through 36",
            "Probability • normal, binomial, Poisson, nCr/nPr",
            "Everyday • finance, shopping and engineering",
            "Graphs • plotting and numerical analysis",
            "Scientific expression editor",
            "Specialist compatibility tools"
        },i->{
            switch(i){
                case 0:advancedMathGroup(AdvancedMathWorkbench.Group.MATRICES);break;
                case 1:advancedMathGroup(AdvancedMathWorkbench.Group.VECTORS);break;
                case 2:advancedMathGroup(AdvancedMathWorkbench.Group.COMPLEX);break;
                case 3:advancedMathGroup(AdvancedMathWorkbench.Group.EQUATIONS);break;
                case 4:advancedMathGroup(AdvancedMathWorkbench.Group.STATISTICS);break;
                case 5:advancedMathGroup(AdvancedMathWorkbench.Group.NUMBER_SYSTEMS);break;
                case 6:advancedMathGroup(AdvancedMathWorkbench.Group.PROBABILITY);break;
                case 7:openPracticalTools();break;
                case 8:openEnhancedGraph();advancedAnalyzeMenu();break;
                case 9:advancedScientificSheet();break;
                case 10:enhancedTools();break;
            }
        });
    }
    /** One operation per complete native form, not nested parameter-by-parameter
     * keypad screens. Evaluations are pure and never modify physical-mode state. */
    private void advancedMathGroup(AdvancedMathWorkbench.Group group){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        AdvancedMathWorkbench.Operation[] options=AdvancedMathWorkbench.operations(group);
        String[] names=new String[options.length];
        for(int i=0;i<options.length;i++)names[i]=options[i].label;
        showKeyMenu("ADVANCED • "+group.name().replace('_',' '),names,
                which->advancedMathEditor(options[which]));
    }
    private void advancedMathEditor(AdvancedMathWorkbench.Operation operation){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        LinearLayout body=new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(16*getResources().getDisplayMetrics().density+.5f);
        body.setPadding(pad,pad,pad,pad);
        TextView help=new TextView(this);
        help.setText(operation.help+"\nEnter expressions such as pi/2 or sqrt(2) in numeric fields. " +
            "For matrices, use commas between columns and semicolons between rows.");
        help.setTextSize(14);body.addView(help);
        EditText[] fields=new EditText[operation.prompts.length];
        for(int i=0;i<fields.length;i++){
            TextView label=new TextView(this);
            label.setText(operation.prompts[i]);label.setTextSize(15);body.addView(label);
            EditText input=new EditText(this);
            input.setSingleLine(false);
            input.setInputType(InputType.TYPE_CLASS_TEXT);
            input.setText(operation.defaults[i]);
            input.setHint(operation.prompts[i]);
            input.setContentDescription("Advanced "+operation.label+" • "+operation.prompts[i]);
            body.addView(input,new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
            fields[i]=input;
        }
        TextView result=new TextView(this);
        result.setTextSize(16);
        result.setTextIsSelectable(true);
        result.setPadding(0,pad,0,0);
        result.setContentDescription("Advanced workbench calculation result");
        result.setText("Calculate to see the result. Copy works after a successful calculation.");
        body.addView(result);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        final String[] validResult={null};
        AlertDialog dialog=new AlertDialog.Builder(this)
                .setTitle("ADVANCED • "+operation.label)
                .setView(scroll)
                .setNegativeButton("Close",null)
                .setNeutralButton("Copy result",null)
                .setPositiveButton("Calculate",null).create();
        if(dialog==null)return;
        dialog.setOnShowListener(ignore->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
                try{
                    String[] inputs=new String[fields.length];
                    for(int i=0;i<fields.length;i++)inputs[i]=fields[i].getText().toString();
                    validResult[0]=AdvancedMathWorkbench.evaluate(operation,inputs,angle,evaluationVariables());
                    result.setText(validResult[0]);
                }catch(RuntimeException bad){
                    validResult[0]=null;
                    result.setText("Check inputs: "+(bad.getMessage()==null?"Invalid operation":bad.getMessage()));
                }
            });
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{
                if(validResult[0]==null){result.setText("Calculate a valid result before copying.");return;}
                android.content.ClipboardManager clipboard=(android.content.ClipboardManager)
                        getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                if(clipboard==null){result.setText("Clipboard is unavailable.");return;}
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText(
                        "ArcMath Advanced • "+operation.label,validResult[0]));
                Toast.makeText(this,"Result copied",Toast.LENGTH_SHORT).show();
            });
        });
        dialog.show();
    }

    /** Smartphone-native Advanced evaluator; bypasses the physical CW keyboard.
     * Uses the SAME AST and variable semantics as the existing mathematical engine. */
    private String evaluateAdvancedScientific(String source){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)
            throw new IllegalStateException("Advanced scientific editor requires Advanced mode");
        if(source==null||source.trim().isEmpty())
            throw new IllegalArgumentException("Enter a mathematical expression");
        String clean=source.trim();
        if(clean.length()>4096)throw new IllegalArgumentException("Expression is too long");
        Complex[] results=MathIOEvaluator.evalStatements(clean,angle,
                evaluationVariables(),functionDefinitions());
        if(results.length==0||!results[results.length-1].finite())
            throw new ArithmeticException("Expression has no finite result");
        // Only commit validated expressions. Physical calculator data and history
        // are not touched by opening/cancelling this independent Android sheet.
        expr.setLength(0);expr.append(clean);cursor=expr.length();
        accept(results[results.length-1]);
        if(results.length>1){
            StringBuilder multi=new StringBuilder();
            for(int i=0;i<results.length;i++){
                if(i>0)multi.append("   ");
                multi.append(display.complex(results[i]));
            }
            setAnswer(multi.toString());
        }
        if(history.size()>=100){history.remove(0);historyAnswers.remove(0);}
        history.add(clean);historyAnswers.add(output);histAt=history.size();
        postResultReady=true;
        return output;
    }
    private void advancedScientificSheet(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        ScrollView scroll=new ScrollView(this);
        LinearLayout content=new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(18*getResources().getDisplayMetrics().density+.5f);
        content.setPadding(pad,pad,pad,pad);
        TextView caption=new TextView(this);
        caption.setText("Type an expression directly. Use x to plot a function. " +
            "Examples: x^2-4, sin(x), sqrt(2), 3*(5+7). Angle mode: "+angle);
        caption.setTextSize(15);content.addView(caption);
        EditText input=new EditText(this);
        input.setSingleLine(false);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(expr.length()==0?"":expr.toString());
        input.setHint("Enter an expression, e.g. (3+5)^2");
        input.setContentDescription("Advanced mathematical expression");
        content.addView(input,new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView results=new TextView(this);
        results.setText("Evaluate to see a result. Plot opens the graph workspace.");
        results.setTextSize(16);
        results.setPadding(0,pad,0,0);
        results.setTextIsSelectable(true);
        content.addView(results);
        scroll.addView(content);
        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle("ADVANCED • SCIENTIFIC WORKBENCH")
            .setView(scroll)
            .setNegativeButton("Back to Studio",null)
            .setNeutralButton("Plot expression",null)
            .setPositiveButton("Evaluate",null).create();
        if(dialog==null)return; // Android test stubs do not display native dialogs.
        dialog.setOnShowListener(d->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
                try{results.setText("Result: "+evaluateAdvancedScientific(input.getText().toString()));}
                catch(Exception failure){
                    results.setText("Check expression: "+(failure.getMessage()==null?
                        "Invalid input":failure.getMessage()));
                }
            });
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{
                try{
                    String source=input.getText().toString().trim();
                    EnhancedGraphWorkspace candidate=new EnhancedGraphWorkspace(angle,vars);
                    candidate.add(source);candidate.scene();
                    advancedPreviousGraph=enhancedGraph==null?null:enhancedGraph.saveState();
                    enhancedGraph=candidate;enhancedGraphSelected=0;
                    dialog.dismiss();refreshEnhancedGraph();saveAdvancedRecovery();
                }catch(Exception failure){
                    results.setText("Cannot plot: "+(failure.getMessage()==null?
                        "Enter y=f(x)":failure.getMessage()));
                }
            });
        });
        dialog.show();
    }
    /** Resume the last Advanced graph across app switches. Physical profiles never read it. */
    private void restoreAdvancedRecovery(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String saved=getPreferences(0).getString(ADVANCED_SESSION_KEY,"");
        if(saved.isEmpty())return;
        try{
            EnhancedGraphWorkspace candidate=EnhancedGraphWorkspace.restoreState(saved,vars);
            candidate.scene();
            enhancedGraph=candidate;
        }catch(RuntimeException bad){
            // Leave the malformed snapshot untouched for diagnosis; never erase a
            // user-created graph slot or make entering Advanced crash.
            android.util.Log.e(CRASH_TAG,"Ignoring invalid Advanced recovery snapshot",bad);
        }
    }
    private void saveAdvancedRecovery(){
        if(calculatorProfile!=CalculatorProfile.ENHANCED||enhancedGraph==null)return;
        try{
            enhancedGraph.scene();
            getPreferences(0).edit().putString(ADVANCED_SESSION_KEY,enhancedGraph.saveState()).apply();
        }catch(RuntimeException bad){
            // Preserve the previous usable recovery snapshot if the graph is invalid.
            android.util.Log.e(CRASH_TAG,"Retaining previous Advanced snapshot",bad);
        }
    }
    private void advancedPlotRecipesMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        AdvancedPlotRecipes.Recipe[] recipes=AdvancedPlotRecipes.Recipe.values();
        String[] labels=new String[recipes.length];
        for(int i=0;i<recipes.length;i++)labels[i]=recipes[i].label();
        showKeyMenu("ADVANCED • STARTER GRAPHS",labels,index->{
            AdvancedPlotRecipes.Recipe recipe=recipes[index];
            showKeyMenu("EXAMPLE • "+recipe.title,new String[]{
                "About this example", "Open as new graph", "Add to current graph"
            },action->{
                if(action==0){
                    skin.showInfo("EXAMPLE • "+recipe.title,
                        recipe.explanation+"\n\nOpen new creates a separate graph. Add keeps existing curves if there is space.");
                    return;
                }
                try{
                    EnhancedGraphWorkspace candidate;
                    if(action==1){
                        candidate=AdvancedPlotRecipes.create(recipe,angle,vars);
                    }else{
                        if(enhancedGraph==null)candidate=new EnhancedGraphWorkspace(angle,vars);
                        else candidate=EnhancedGraphWorkspace.restoreState(enhancedGraph.saveState(),vars);
                        recipe.apply(candidate,candidate.angleUnit());
                        candidate.scene();
                    }
                    String previous=enhancedGraph==null?null:enhancedGraph.saveState();
                    advancedPreviousGraph=previous;
                    enhancedGraph=candidate;enhancedGraphSelected=0;
                    refreshEnhancedGraph();saveAdvancedRecovery();
                }catch(RuntimeException bad){
                    skin.showInfo("EXAMPLE COULD NOT BE ADDED",
                        bad.getMessage()==null?"The current graph was not changed.":bad.getMessage());
                }
            });
        });
    }
    private void advancedUndoGraphReplacement(){
        if(!enhancedProfile||advancedPreviousGraph==null){
            skin.showInfo("ADVANCED • UNDO","No earlier graph from this session to restore.");return;
        }
        try{
            EnhancedGraphWorkspace restored=EnhancedGraphWorkspace.restoreState(advancedPreviousGraph,vars);
            restored.scene();
            advancedPreviousGraph=enhancedGraph==null?null:enhancedGraph.saveState();
            enhancedGraph=restored;enhancedGraphSelected=0;
            refreshEnhancedGraph();saveAdvancedRecovery();
        }catch(RuntimeException bad){enhancedGraphError(bad);}
    }
    /** Small contextual menus replace the 49-item graph menu in normal use. */
    private void advancedPlotsMenu(){
        showKeyMenu("ADVANCED • PLOTS",new String[]{
            "Functions: add / edit / remove", "Add parametric curve", "Add polar curve",
            "Add implicit contour", "Two-branch piecewise", "Three-branch piecewise",
            "Add explicit sequence", "Add recursive sequence", "Shade y inequality",
            "Shade F(x,y) region", "Combine regions (AND)", "Combine regions (OR)",
            "Manage curved plots", "Manage piecewise", "Manage inequalities",
            "Manage contours", "Manage sequences", "Manage 2D regions",
            "Graph gallery (32 types)", "Symbolic derivative / integral plots",
            "Vector field / phase portrait"
        },i->{switch(i){
            case 0:enhancedGraphFunctions();break;case 1:enhancedParametricAdd();break;
            case 2:enhancedPolarAdd();break;case 3:enhancedImplicitAdd();break;
            case 4:enhancedPiecewiseAdd(false);break;case 5:enhancedPiecewiseAdd(true);break;
            case 6:enhancedSequenceAdd(false);break;case 7:enhancedSequenceAdd(true);break;
            case 8:advancedInequalitySheet();break;
            case 9:advancedRegionSheet(EnhancedGraphWorkspace.RegionJoin.SINGLE);break;
            case 10:advancedRegionSheet(EnhancedGraphWorkspace.RegionJoin.AND);break;
            case 11:advancedRegionSheet(EnhancedGraphWorkspace.RegionJoin.OR);break;
            case 12:enhancedExtraPlotsMenu();break;case 13:enhancedPiecewiseManage();break;
            case 14:enhancedInequalityManage();break;case 15:enhancedImplicitManage();break;
            case 16:enhancedSequenceMenu();break;case 17:enhancedRegionsManage();break;
            case 18:advancedGraphGallery();break;case 19:advancedSymbolicPlot();break;
            case 20:advancedPhasePortraitStudio();break;
        }});
    }
    private void advancedAnalyzeMenu(){
        showKeyMenu("ADVANCED • ANALYZE",new String[]{
            "Trace selected curve", "Find root", "Find intersection", "Slope at trace",
            "Definite integral", "Local minimum", "Local maximum", "Arc length",
            "Area between curves", "Tangent and normal", "Curved plot trace",
            "Parametric / polar length", "Parametric / polar tangent", "Graph table / Analysis Lab"
        },i->{switch(i){
            case 0:enhancedGraphTraceInfo();break;case 1:enhancedGraphRoot();break;
            case 2:enhancedGraphIntersection();break;case 3:enhancedGraphDerivative();break;
            case 4:enhancedGraphIntegral();break;case 5:enhancedGraphExtremum(false);break;
            case 6:enhancedGraphExtremum(true);break;case 7:enhancedArcLength();break;
            case 8:enhancedAreaBetween();break;case 9:enhancedTangentNormal();break;
            case 10:enhancedExtraTraceMenu();break;case 11:enhancedExtraArcLength();break;
            case 12:enhancedExtraGeometry();break;case 13:advancedTablesMenu();break;
        }});
    }
    private void advancedDataMenu(){
        showKeyMenu("ADVANCED • DATA",new String[]{
            "Add XY observations", "Manage XY datasets", "Statistics / regression summary",
            "Choose regression model", "Statistical plot", "Graph values table",
            "Toggle fitted curve", "Clear XY observations"
        },i->{switch(i){
            case 0:enhancedScatterAdd();break;case 1:enhancedDatasetManage();break;
            case 2:enhancedScatterStats();break;case 3:enhancedRegressionModelMenu();break;
            case 4:enhancedStatisticsViewMenu();break;case 5:enhancedGraphValueTable();break;
            case 6:enhancedScatterToggleFit();break;case 7:enhancedScatterClear();break;
        }});
    }
    private void advancedFilesMenu(){
        showKeyMenu("ADVANCED • WORKSPACES",new String[]{
            "Save current graph", "Load saved graph", "Delete saved graph",
            "Undo last example", "Starter graph examples", "Plot inventory / overview"
        },i->{if(i==0)enhancedGraphSave();else if(i==1)enhancedGraphLoad();
            else if(i==2)enhancedGraphDelete();
            else if(i==3)advancedUndoGraphReplacement();
            else if(i==4)advancedPlotRecipesMenu();else advancedPlotInventory();});
    }
    private void advancedViewMenu(){
        showKeyMenu("ADVANCED • VIEW",new String[]{
            "Set horizontal window", "Set vertical window", "Auto-fit Y",
            "Reset view", "Toggle grid", "Equal axes (1:1)", "Quick windows / all tools"
        },i->{switch(i){
            case 0:enhancedGraphWindow();return;case 1:enhancedGraphYWindow();return;
            case 2:enhancedGraph.autoFit();break;case 3:enhancedGraph.reset();break;
            case 4:enhancedGraph.toggleGrid();break;
            case 5:enhancedGraph.toggleEqualAxes();break;
            case 6:showKeyMenu("ADVANCED • VIEW SHORTCUTS",new String[]{
                "Quick window presets", "All graph tools (legacy)"},action->{
                if(action==0)advancedViewPresets();else enhancedGraphOptions();});return;
        }refreshEnhancedGraph();});
    }
    /** Keep established menu positions intact for historical key navigation. */
    private void advancedTablesMenu(){
        if(!enhancedProfile)return;
        showKeyMenu("ADVANCED • TABLES & ANALYSIS",new String[]{
                "Graph value table", "Analysis Lab • slopes / areas / CSV"},i->{
            if(i==0)enhancedGraphValueTable();else advancedAnalysisLab();
        });
    }
    /** Graph overview includes every curve family without reopening its editor. */
    private void advancedPlotInventory(){
        if(!enhancedProfile||enhancedGraph==null)return;
        StringBuilder report=new StringBuilder();
        int number=1;
        for(String f:enhancedGraph.formulas())report.append(number++).append(". y = ").append(f).append('\n');
        for(String f:enhancedGraph.extraPlotLabels())report.append(number++).append(". ").append(f).append('\n');
        for(String f:enhancedGraph.implicitLabels())report.append(number++).append(". contour ").append(f).append('\n');
        for(String f:enhancedGraph.piecewiseLabels())report.append(number++).append(". ").append(f).append('\n');
        for(String f:enhancedGraph.sequenceLabels())report.append(number++).append(". ").append(f).append('\n');
        for(String f:enhancedGraph.inequalityLabels())report.append("Shade: ").append(f).append('\n');
        for(String f:enhancedGraph.regionLabels())report.append("Region: ").append(f).append('\n');
        if(enhancedGraph.scatter()!=null)report.append("XY observations: ")
                .append(enhancedGraph.scatter().size()).append('\n');
        if(report.length()==0)report.append("No plots yet. Use Plots or Examples to begin.");
        report.append("\nX window: ").append(enhancedGraph.minX())
              .append(" to ").append(enhancedGraph.maxX());
        skin.showInfo("ADVANCED • PLOT INVENTORY",report.toString());
    }
    /** Fast viewport actions are confined to Advanced, never physical TABLE modes. */
    private void advancedViewPresets(){
        if(!enhancedProfile||enhancedGraph==null)return;
        showKeyMenu("ADVANCED • QUICK WINDOWS",new String[]{
                "Standard: -10 to 10", "Positive: 0 to 10", "Small: -1 to 1",
                "Trig: two periods (angle-aware)", "Near trace: width 2", "Reset trace and auto-fit"},i->{
            try{
                switch(i){
                    case 0:enhancedGraph.window(-10,10);break;
                    case 1:enhancedGraph.window(0,10);break;
                    case 2:enhancedGraph.window(-1,1);break;
                    case 3:double cycle=enhancedGraph.angleUnit()==Expression.Angle.DEG?360:
                            enhancedGraph.angleUnit()==Expression.Angle.GRAD?400:2*Math.PI;
                        enhancedGraph.window(-cycle,cycle);break;
                    case 4:double x=enhancedGraph.traceX();enhancedGraph.window(x-1,x+1);break;
                    case 5:enhancedGraph.reset();break;
                    default:return;
                }
                refreshEnhancedGraph();saveAdvancedRecovery();
            }catch(RuntimeException bad){enhancedGraphError(bad);}
        });
    }
    /** Independent Advanced-only three-dimensional surface plotting. */
    private void advancedSurfaceSetup(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        advancedLabForm("3D Surface",new String[]{"z = expression in x,y", "X minimum", "X maximum",
            "Y minimum", "Y maximum", "Grid samples per axis (9–65)"},
            new String[]{"sin(x)*cos(y)","-5","5","-5","5","33"},
            "Creates a drag-to-rotate wireframe with tilt and zoom buttons. " +
            "Sampling is bounded and undefined values remain gaps. The surface is separate from 2D graphs.",values->{
                AdvancedSurface3D surface=AdvancedSurface3D.sample(values[0],
                    Double.parseDouble(values[1]),Double.parseDouble(values[2]),
                    Double.parseDouble(values[3]),Double.parseDouble(values[4]),
                    Integer.parseInt(values[5]),enhancedGraph!=null?enhancedGraph.angleUnit():Expression.Angle.RAD,vars);
                advancedSurfaceViewer(surface);
                return surface.summary();
            });
    }
    private static final String ADVANCED_3D_PREF="arcmath_surface_v42116";
    private void advancedSavedSurface(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String[] titles=new String[3];
        for(int i=0;i<3;i++)titles[i]="3D project "+(i+1)+
            (getPreferences(0).getString(ADVANCED_3D_PREF+"_"+(i+1),"").isEmpty()?" • empty":" • saved");
        new AlertDialog.Builder(this).setTitle("OPEN SAVED 3D PROJECT")
            .setItems(titles,(dialog,which)->{
                try{
                    String raw=getPreferences(0).getString(ADVANCED_3D_PREF+"_"+(which+1),"");
                    if(raw.isEmpty())throw new IllegalArgumentException("No 3D project saved in slot "+(which+1));
                    AdvancedSurfaceProject restored=AdvancedSurfaceProject.load(raw);
                    advancedSurfaceViewer(restored.surface,restored);
                }catch(RuntimeException invalid){skin.showInfo("3D PROJECT RESTORE",invalid.getMessage());}
            }).setNegativeButton("Cancel",null).show();
    }
    private void advancedSurfaceViewer(AdvancedSurface3D surface){advancedSurfaceViewer(surface,null);}
    private void advancedSurfaceViewer(AdvancedSurface3D surface,AdvancedSurfaceProject restored){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        TextView label=new TextView(this);label.setText(surface.summary()+"\nDrag to rotate and tilt.");
        label.setTextSize(13);body.addView(label);
        AdvancedSurfaceCanvas canvas=new AdvancedSurfaceCanvas(this,surface);
        body.addView(canvas,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            Math.round(345*getResources().getDisplayMetrics().density)));
        TextView probeLabel=new TextView(this);probeLabel.setText("Tap the 3D wireframe to probe coordinates and tangent plane. Drag to rotate.");
        probeLabel.setTextSize(13);body.addView(probeLabel);
        final String[] lastProbe={""};
        canvas.onProbe(probe->{lastProbe[0]=probe.report();probeLabel.setText(lastProbe[0]);});
        if(restored!=null){
            canvas.restoreView(restored.yaw,restored.pitch,restored.zoom,restored.altitudeColors,restored.probeRow,restored.probeCol);
            if(restored.probeRow>=0)try{probeLabel.setText(canvas.selectGrid(restored.probeRow,restored.probeCol).report());}
            catch(RuntimeException ignored){probeLabel.setText("Saved point currently undefined");}
        }

        LinearLayout rotation=new LinearLayout(this);rotation.setOrientation(LinearLayout.HORIZONTAL);
        Button left=feedbackButton();left.setText("↶");left.setContentDescription("Rotate 3D surface left");
        left.setOnClickListener(v->canvas.rotate(-20));rotation.addView(left);
        Button right=feedbackButton();right.setText("↷");right.setContentDescription("Rotate 3D surface right");
        right.setOnClickListener(v->canvas.rotate(20));rotation.addView(right);
        Button up=feedbackButton();up.setText("Tilt +");up.setOnClickListener(v->canvas.tilt(10));rotation.addView(up);
        Button down=feedbackButton();down.setText("Tilt -");down.setOnClickListener(v->canvas.tilt(-10));rotation.addView(down);
        body.addView(rotation);
        LinearLayout magnify=new LinearLayout(this);magnify.setOrientation(LinearLayout.HORIZONTAL);
        Button closer=feedbackButton();closer.setText("Zoom +");closer.setOnClickListener(v->{try{canvas.magnify(1.25);}catch(RuntimeException ignored){}});
        magnify.addView(closer);
        Button farther=feedbackButton();farther.setText("Zoom -");farther.setOnClickListener(v->{try{canvas.magnify(.8);}catch(RuntimeException ignored){}});
        magnify.addView(farther);
        Button csv=feedbackButton();csv.setText("Copy XYZ CSV");csv.setOnClickListener(v->advancedCopy("3D surface XYZ",surface.csv()));
        magnify.addView(csv);body.addView(magnify);
        LinearLayout display=new LinearLayout(this);display.setOrientation(LinearLayout.HORIZONTAL);
        Button colors=feedbackButton();colors.setText("Height colors");colors.setContentDescription("Toggle 3D surface height colors");
        colors.setOnClickListener(v->canvas.toggleAltitudeColors());display.addView(colors);
        Button shading=feedbackButton();shading.setText("Surface shading");
        shading.setContentDescription("Cycle shaded, wireframe and combined 3D rendering");
        shading.setOnClickListener(v->{canvas.cycleSurfaceStyle();
            shading.setText(new String[]{"Wireframe","Shaded + wire","Shaded"}[canvas.surfaceStyle()]);});
        display.addView(shading);
        Button adaptive=feedbackButton();adaptive.setText("Adaptive mesh");
        adaptive.setContentDescription("Toggle bounded adaptive 3D surface sampling");
        // The legacy canvas.toggleAdaptive() API remains supported for callers; the visible button cycles quality.
        adaptive.setOnClickListener(v->{try{
            String status=canvas.cycleAdaptiveQuality();
            adaptive.setText(canvas.adaptiveQuality()==0?"Adaptive detail: OFF":
                "Adaptive detail: "+new String[]{"","FAST","BALANCED","FINE"}[canvas.adaptiveQuality()]);
            probeLabel.setText(status);
        }catch(RuntimeException problem){skin.showInfo("ADAPTIVE 3D",problem.getMessage());}});
        Button reset=feedbackButton();reset.setText("Reset camera");reset.setContentDescription("Reset 3D camera");
        reset.setOnClickListener(v->canvas.resetCamera());display.addView(reset);body.addView(display);
        body.addView(adaptive); // Full-width option avoids a fourth cramped row button on phones.
        Button contours=feedbackButton();contours.setText("3D contour map / level curves");
        contours.setContentDescription("View top-down contour levels and export contour coordinates");
        contours.setOnClickListener(v->advancedContourViewer(surface));body.addView(contours);
        Button measure=feedbackButton();measure.setText("3D surface integral / area / volume");
        measure.setContentDescription("Measure signed and absolute 3D surface volume and area numerically");
        measure.setOnClickListener(v->advancedLabForm("Surface integral / area / volume",
            new String[]{"Quadrature subdivisions per axis (8–65)"},new String[]{"25"},
            "Numerical midpoint approximation. Undefined cells are omitted; compare increasingly fine grids " +
            "before interpreting a result.",fields->com.novacalc.app.math.AdvancedSurfaceMeasure.integrate(
                surface,Integer.parseInt(fields[0])).report()));body.addView(measure);
        LinearLayout projectControls=new LinearLayout(this);projectControls.setOrientation(LinearLayout.HORIZONTAL);
        Button save3d=feedbackButton();save3d.setText("Save 3D project");
        save3d.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("SAVE 3D PROJECT")
            .setItems(new String[]{"Project slot 1", "Project slot 2", "Project slot 3"},(dialog,which)->{
                try{
                    AdvancedSurfaceProject project=new AdvancedSurfaceProject(surface,canvas.yawDegrees(),canvas.pitchDegrees(),
                        canvas.zoom(),canvas.altitudeColors(),canvas.selectedRow(),canvas.selectedColumn());
                    getPreferences(0).edit().putString(ADVANCED_3D_PREF+"_"+(which+1),project.save()).apply();
                    Toast.makeText(this,"3D project saved in slot "+(which+1),Toast.LENGTH_SHORT).show();
                }catch(RuntimeException bad){skin.showInfo("3D SAVE FAILED",bad.getMessage());}
            }).setNegativeButton("Cancel",null).show());
        projectControls.addView(save3d);
        Button load3d=feedbackButton();load3d.setText("Open saved 3D");load3d.setOnClickListener(v->advancedSavedSurface());
        projectControls.addView(load3d);body.addView(projectControls);
        LinearLayout probeControls=new LinearLayout(this);probeControls.setOrientation(LinearLayout.HORIZONTAL);
        Button exactProbe=feedbackButton();exactProbe.setText("Probe (x,y)");
        exactProbe.setOnClickListener(v->advancedLabForm("3D exact coordinate probe",new String[]{"x","y"},
            new String[]{"0","0"},"Evaluate original expression at these coordinates, with approximate partial derivatives.",fields->{
                AdvancedSurface3D.Probe point=surface.probe(Double.parseDouble(fields[0]),Double.parseDouble(fields[1]));
                lastProbe[0]=point.report();probeLabel.setText(lastProbe[0]);return lastProbe[0];
            }));probeControls.addView(exactProbe);
        Button copyProbe=feedbackButton();copyProbe.setText("Copy probe");
        copyProbe.setOnClickListener(v->{if(lastProbe[0].isEmpty())skin.showInfo("3D PROBE","Tap a sample or enter exact coordinates first.");
            else advancedCopy("3D probe and tangent plane",lastProbe[0]);});probeControls.addView(copyProbe);
        body.addView(probeControls);
        Button section=feedbackButton();section.setText("Cross-section → table / graph");
        section.setContentDescription("Sample a 3D surface cross-section into CSV or Advanced worksheet");
        section.setOnClickListener(v->advancedLabForm("3D cross-section",new String[]{
            "Varying axis (X or Y)","Fixed other coordinate","Samples (2–63)","Replace Advanced notebook data? YES or NO"},
            new String[]{"X","0","41","NO"},
            "Creates a 2D section using the original surface expression, not an approximate mesh. " +
            "YES replaces the Advanced worksheet data with two columns (coordinate, height). Save your workspace first.",fields->{
                boolean xAxis=fields[0].trim().equalsIgnoreCase("X");
                if(!xAxis&&!fields[0].trim().equalsIgnoreCase("Y"))throw new IllegalArgumentException("Axis must be X or Y");
                double fixed=Double.parseDouble(fields[1]);int samples=Integer.parseInt(fields[2]);
                AdvancedSurface3D.Section sampled=xAxis?surface.sectionAtY(fixed,samples):surface.sectionAtX(fixed,samples);
                String confirm=fields[3].trim();
                if(!confirm.equalsIgnoreCase("YES")&&!confirm.equalsIgnoreCase("NO"))
                    throw new IllegalArgumentException("Choose YES or NO for notebook replacement");
                if(confirm.equalsIgnoreCase("YES")){
                    int imported=advancedLinkedWorkbook().importXYcsv(sampled.xyCsv());
                    advancedNotebookSaved();return "Imported "+imported+" points into Advanced worksheet A/B.\n"+sampled.summary();
                }
                return sampled.summary();
            }));body.addView(section);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        new AlertDialog.Builder(this).setTitle("ADVANCED • 3D SURFACE")
            .setView(scroll).setNegativeButton("Close",null).show();
    }
    /** Advanced-only investigation hub. Hardware-faithful calculator profiles never reach it. */
    private void advancedGraphingCalculatorLab(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String[] actions={"Find all roots / crossings / stationary points / inflections",
            "Multi-curve function, slope and area table (CSV)",
            "Parametric / polar coordinates and slopes (CSV)",
            "Solve two nonlinear equations F(x,y)=G(x,y)=0",
            "ODE initial value solution y'=F(x,y) • RK4 (CSV)",
            "Open linked spreadsheet (live graph cells)",
            "Open graph and graphical trace", "3D Surface • touch-rotate z=f(x,y)"};
        new AlertDialog.Builder(this).setTitle("ADVANCED • GRAPH EXPLORER")
            .setItems(actions,(dialog,selected)->{
                switch(selected){
                    case 0:advancedGraphExplorerSurvey();break;
                    case 1:advancedGraphMultiTable();break;
                    case 2:advancedCurvedTable();break;
                    case 3:advancedSystemSolve();break;
                    case 4:advancedOdeSolve();break;
                    case 5:advancedLinkedInteractive();break;
                    case 6:openEnhancedGraph();break;
                    default:advancedSurfaceSetup();break;
                }
            }).setNegativeButton("Back",null).show();
    }
    /** One-screen native editor with independent result and CSV buttons.
     * Optional XY publication always asks before replacing notebook contents. */
    private void advancedCsvForm(String title,String[] prompts,String[] defaults,String help,
                                Function<String[],String[]> calculate){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(prompts.length!=defaults.length)throw new IllegalArgumentException("Invalid graph form");
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        int pad=Math.round(14*getResources().getDisplayMetrics().density);
        body.setPadding(pad,pad,pad,pad);
        TextView instructions=new TextView(this);instructions.setText(help);instructions.setTextSize(14);
        body.addView(instructions);
        EditText[] inputs=new EditText[prompts.length];
        for(int i=0;i<prompts.length;i++){
            TextView name=new TextView(this);name.setText(prompts[i]);body.addView(name);
            EditText edit=new EditText(this);edit.setInputType(InputType.TYPE_CLASS_TEXT);
            edit.setSingleLine(!defaults[i].contains("\n")&&!prompts[i].toLowerCase(java.util.Locale.ROOT).contains("rows"));
            edit.setContentDescription("Advanced Graph Explorer • "+prompts[i]);
            edit.setText(defaults[i]);body.addView(edit);inputs[i]=edit;
        }
        TextView output=new TextView(this);output.setText("Press Calculate. Copy CSV exports only the data.");
        output.setTextIsSelectable(true);output.setTextSize(14);body.addView(output);
        final String[][] current={null};
        final String[][] calculatedInputs={null};
        Button notebook=feedbackButton();notebook.setText("Send XY to Linked Notebook");
        notebook.setContentDescription("Send Graph Explorer XY to notebook (replaces cells)");
        notebook.setOnClickListener(view->{
            if(!advancedSameInput(inputs,calculatedInputs[0])){
                output.setText("Inputs changed. Recalculate before importing XY data.");return;
            }
            if(current[0]==null||current[0].length<3||current[0][2]==null){
                output.setText("This result has no XY table. Calculate a table first.");return;
            }
            new AlertDialog.Builder(this).setTitle("Replace Linked Notebook data?")
                .setMessage("The XY import replaces existing worksheet cells. Save your workspace first if needed.")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Import XY",(d,which)->{
                    try{int rows=advancedLinkedWorkbook().importXYcsv(current[0][2]);
                        advancedNotebookSaved();output.setText("Sent "+rows+" XY rows to the Linked Notebook.");}
                    catch(RuntimeException invalid){output.setText("Import rejected: "+invalid.getMessage());}
                }).show();
        });body.addView(notebook);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("ADVANCED • "+title).setView(scroll)
            .setNegativeButton("Close",null).setNeutralButton("Copy CSV",null)
            .setPositiveButton("Calculate",null).create();
        if(dialog==null)return;
        dialog.setOnShowListener(ignored->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view->{
                try{String[] values=new String[inputs.length];
                    for(int i=0;i<inputs.length;i++)values[i]=inputs[i].getText().toString().trim();
                    current[0]=calculate.apply(values);
                    calculatedInputs[0]=values.clone();
                    if(current[0]==null||current[0].length<2)throw new IllegalArgumentException("Invalid result");
                    output.setText(current[0][0]);advancedResults.add(title,current[0][0]);
                }catch(RuntimeException failure){current[0]=null;calculatedInputs[0]=null;
                    output.setText("Check inputs: "+(failure.getMessage()==null?"Invalid numerical input":failure.getMessage()));}
            });
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(view->{
                if(current[0]==null){output.setText("Calculate the result first.");return;}
                if(!advancedSameInput(inputs,calculatedInputs[0])){
                    output.setText("Inputs changed. Recalculate before copying CSV.");return;
                }
                advancedCopy(title+" CSV",current[0][1]);
            });
        });dialog.show();
    }
    private void advancedGraphExplorerSurvey(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(enhancedGraph==null||enhancedGraph.formulas().isEmpty()){
            skin.showInfo("GRAPH EXPLORER","Plot a y=f(x) function first.");return;
        }
        advancedCsvForm("ALL GRAPH EVENTS",new String[]{"Function number (1–10)",
                "Second function (0 = none)","Start x","End x","Scan steps (80–2400)"},
            new String[]{"1","0",Double.toString(enhancedGraph.minX()),Double.toString(enhancedGraph.maxX()),"640"},
            "Scan for multiple numerical roots, intersections, local extrema and inflections. " +
                "The search is resolution-limited, not a proof that every event was found.",values->{
                AdvancedGraphExplorer.Report r=AdvancedGraphExplorer.investigate(enhancedGraph,
                    Integer.parseInt(values[0])-1,Integer.parseInt(values[1])-1,
                    Double.parseDouble(values[2]),Double.parseDouble(values[3]),Integer.parseInt(values[4]));
                return new String[]{r.readable(),r.csv(),null};
            });
    }
    private void advancedGraphMultiTable(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(enhancedGraph==null||enhancedGraph.formulas().isEmpty()){
            skin.showInfo("GRAPH TABLE","Add a y=f(x) plot first.");return;
        }
        advancedCsvForm("MULTI-CURVE TABLE",new String[]{"Start x","End x","Rows (2–121)"},
            new String[]{Double.toString(enhancedGraph.minX()),Double.toString(enhancedGraph.maxX()),"41"},
            "Reports f(x), slope and accumulated signed area for all plotted ordinary functions. " +
                "Domain gaps remain blank in the CSV. For live formulas, use Linked Notebook.",values->{
                AdvancedGraphExplorer.FunctionTable table=AdvancedGraphExplorer.functionTable(enhancedGraph,
                    Double.parseDouble(values[0]),Double.parseDouble(values[1]),Integer.parseInt(values[2]));
                String[] csv=table.csv().split("\n",-1);StringBuilder xy=new StringBuilder("x,y\n");
                if(Integer.parseInt(values[2])<=63){for(int i=1;i<csv.length;i++){
                    if(csv[i].isEmpty())continue;String[] parts=csv[i].split(",",-1);
                    if(parts.length>=2&&!parts[1].isEmpty())xy.append(parts[0]).append(',').append(parts[1]).append('\n');
                }}
                return new String[]{table.readable(),table.csv(),xy.toString()};
            });
    }
    private void advancedCurvedTable(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(enhancedGraph==null||enhancedGraph.extraPlotLabels().isEmpty()){
            skin.showInfo("CURVE TABLE","Add a parametric or polar plot first.");return;
        }
        advancedCsvForm("CURVED PLOT TABLE",new String[]{"Curved plot number","Rows (2–121)"},
            new String[]{"1","41"},"Sample polar and parametric curves with t,x,y,dx/dt,dy/dt, " +
                "tangent slope and cumulative chord length.",values->{
                AdvancedGraphExplorer.FunctionTable table=AdvancedGraphExplorer.curvedTable(enhancedGraph,
                    Integer.parseInt(values[0])-1,Integer.parseInt(values[1]));
                String[] csv=table.csv().split("\n",-1);StringBuilder xy=new StringBuilder("x,y\n");
                if(Integer.parseInt(values[1])<=63){for(int i=1;i<csv.length;i++){
                    if(csv[i].isEmpty())continue;String[] parts=csv[i].split(",",-1);
                    if(parts.length>=3&&!parts[1].isEmpty()&&!parts[2].isEmpty())
                        xy.append(parts[1]).append(',').append(parts[2]).append('\n');
                }}
                return new String[]{table.readable(),table.csv(),xy.toString()};
            });
    }
    private void advancedNumericalMenu(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        new AlertDialog.Builder(this).setTitle("ADVANCED • NUMERICAL SOLVER")
            .setItems(new String[]{"Solve F(x,y)=G(x,y)=0","ODE y'=F(x,y) • RK4"},
                (dialog,i)->{if(i==0)advancedSystemSolve();else advancedOdeSolve();})
            .setNegativeButton("Back",null).show();
    }
    private void advancedSystemSolve(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        advancedLabForm("TWO EQUATIONS",new String[]{"First residual F(x,y)","Second residual G(x,y)",
            "Initial x","Initial y"},new String[]{"x^2+y^2-25","y-x","3","3"},
            "Damped Newton solve, with finite-difference Jacobian. " +
            "Returns a numerical solution near the starting point or a failure message.",values->{
                AdvancedNumericalSolver.Point p=AdvancedNumericalSolver.solve2(values[0],values[1],
                    Double.parseDouble(values[2]),Double.parseDouble(values[3]),
                    enhancedGraph!=null?enhancedGraph.angleUnit():Expression.Angle.RAD,vars);
                return p.readable();
            });
    }
    private void advancedOdeSolve(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        advancedCsvForm("DIFFERENTIAL EQUATION",new String[]{"Slope F(x,y)","Initial x",
            "Initial y","End x","RK4 steps (2–3000)"},
            new String[]{"x+y","0","1","2","40"},
            "Numerically solve y'=F(x,y). Results are bounded and may require smaller step sizes; " +
            "this is not a symbolic or error-certified solver. Publish at most 63 XY rows to the notebook.",values->{
                int count=Integer.parseInt(values[4]);
                AdvancedNumericalSolver.OdeTable table=AdvancedNumericalSolver.solveOde(values[0],
                    Double.parseDouble(values[1]),Double.parseDouble(values[2]),
                    Double.parseDouble(values[3]),count,
                    enhancedGraph!=null?enhancedGraph.angleUnit():Expression.Angle.RAD,vars);
                String[] csv=table.csv().split("\n",-1);StringBuilder xy=new StringBuilder("x,y\n");
                if(count<=62){for(int i=1;i<csv.length;i++){
                    if(csv[i].isEmpty())continue;String[] parts=csv[i].split(",",-1);
                    if(parts.length>=2)xy.append(parts[0]).append(',').append(parts[1]).append('\n');
                }}
                return new String[]{table.readable(),table.csv(),xy.toString()};
            });
    }
    /** A compact one-screen workbench; no nested field-by-field calculator UI. */
    private void advancedAnalysisLab(){
        if(!enhancedProfile||enhancedGraph==null)return;
        List<String> names=enhancedGraph.formulas();
        if(names.isEmpty()){
            skin.showInfo("ADVANCED • ANALYSIS LAB",
                    "Add an ordinary y=f(x) function first. Contours, polar and parametric curves have separate analysis tools.");
            return;
        }
        String[] items=new String[names.size()];
        for(int i=0;i<items.length;i++)items[i]="f"+(i+1)+"(x) = "+names.get(i);
        showKeyMenu("ADVANCED • SELECT FUNCTION",items,this::advancedAnalysisLabInput);
    }
    private void advancedAnalysisLabInput(int selected){
        if(!enhancedProfile||enhancedGraph==null||selected<0||selected>=enhancedGraph.formulas().size())return;
        LinearLayout body=new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(16*getResources().getDisplayMetrics().density+.5f);
        body.setPadding(pad,pad,pad,pad);
        TextView instructions=new TextView(this);
        instructions.setText("y = "+enhancedGraph.formulas().get(selected)+
            "\nEvaluate values, numerical slopes and signed area. Rows: 2–81. No graph state is modified.");
        instructions.setTextSize(15);body.addView(instructions);
        EditText start=new EditText(this),end=new EditText(this),rows=new EditText(this);
        EditText[] fields={start,end,rows};
        String[] names={"Start x", "End x", "Number of rows"};
        String[] defaults={Double.toString(enhancedGraph.minX()),
            Double.toString(enhancedGraph.maxX()),"11"};
        for(int i=0;i<fields.length;i++){
            fields[i].setSingleLine(true);
            fields[i].setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL|
                    InputType.TYPE_NUMBER_FLAG_SIGNED);
            fields[i].setHint(names[i]);fields[i].setContentDescription(names[i]);
            fields[i].setText(defaults[i]);body.addView(fields[i]);
        }
        TextView output=new TextView(this);
        output.setText("Choose Calculate to generate the table, then Copy CSV to use it elsewhere.");
        output.setTextSize(13);output.setTextIsSelectable(true);body.addView(output);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        final AdvancedAnalysisLab.Report[] result={null};
        AlertDialog dialog=new AlertDialog.Builder(this)
                .setTitle("ADVANCED • ANALYSIS LAB")
                .setView(scroll)
                .setNegativeButton("Close",null)
                .setNeutralButton("Copy CSV",null)
                .setPositiveButton("Calculate",null).create();
        if(dialog==null)return;
        dialog.setOnShowListener(ignored->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
                try{
                    double from=Double.parseDouble(start.getText().toString().trim());
                    double to=Double.parseDouble(end.getText().toString().trim());
                    int count=Integer.parseInt(rows.getText().toString().trim());
                    result[0]=AdvancedAnalysisLab.analyze(enhancedGraph,selected,from,to,count);
                    output.setText(result[0].readable());
                }catch(RuntimeException ex){
                    result[0]=null;
                    output.setText("Cannot calculate: "+(ex.getMessage()==null?"Invalid inputs":ex.getMessage()));
                }
            });
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{
                if(result[0]==null){output.setText("Calculate the table before copying CSV.");return;}
                android.content.ClipboardManager clipboard=(android.content.ClipboardManager)
                        getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                if(clipboard==null){output.setText("Clipboard service unavailable.");return;}
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText(
                        "ArcMath Advanced analysis CSV",result[0].csv()));
                Toast.makeText(this,"Analysis CSV copied",Toast.LENGTH_SHORT).show();
            });
        });
        dialog.show();
    }
    /** DJ/MJ launch only from their own top-level profiles, not Enhanced tools. */
    private void openCommercialCalculator(CommercialCalculator.Model model){
        if(!calculatorProfile.isCommercial() ||
            (model==CommercialCalculator.Model.DJ_120D)!=
                (calculatorProfile==CalculatorProfile.DJ_120D))return;
        if(commercialScreen!=null)commercialScreen.shutdown();
        commercialScreen=new CommercialCalculatorScreen(this,model,this::closeCommercialCalculator,
                commercialDJ,commercialMJ);
        setContentView(commercialScreen);
    }
    private void closeCommercialCalculator(){
        haptic=getPreferences(0).getBoolean("haptic",true);
        sound=getPreferences(0).getBoolean("keySound",false);
        if(skin!=null)skin.feedbackSettings(haptic,sound);
        if(commercialScreen==null)return;
        commercialScreen.shutdown();commercialScreen=null;
        setContentView(skin);immersive();refresh();skin.showProfileChooser();
    }
    /** Entries are exact source/result pairs; the small LCD menu only previews them. */
    private void enhancedHistory(){
        if(!enhancedProfile)return;
        if(history.isEmpty()){
            skin.showInfo("ENHANCED • HISTORY","No calculations yet.\nCalculate an expression, then reopen History from the header.");
            return;
        }
        final int count=Math.min(20,history.size());
        String[] rows=new String[count];
        for(int i=0;i<count;i++){
            int source=history.size()-1-i;
            String expression=history.get(source).replace('\n',' ');
            if(expression.length()>30)expression=expression.substring(0,29)+"…";
            rows[i]=(i+1)+"  "+expression;
        }
        showKeyMenu("ENHANCED • HISTORY",rows,i->{
            final int source=history.size()-1-i;
            final String previousExpression=history.get(source);
            final String previousResult=historyAnswers.get(source);
            showKeyMenu("ENHANCED • HISTORY ENTRY",new String[]{
                "Edit previous expression","View full stored result"},choice->{
                if(choice==0){
                    expr.setLength(0);expr.append(previousExpression);
                    cursor=expr.length();formatResultReady=false;error=false;
                    setAnswer("History expression restored • EXE to calculate");
                }else{
                    skin.showInfo("ENHANCED • STORED RESULT",
                            "Expression:\n"+previousExpression+"\nResult:\n"+previousResult);
                }
            });
        });
    }
    private void enhancedResultInspector(){
        if(!enhancedProfile)return;
        String expression=expr.length()==0?"(empty)":expr.toString();
        skin.showInfo("ENHANCED • FULL RESULT",
                "Expression:\n"+expression+"\nDisplayed result:\n"+output+
                "\nAns real: "+Double.toString(last.re)+
                "\nAns imaginary: "+Double.toString(last.im));
    }
    private void enhancedDisplayControls(){
        if(!enhancedProfile)return;
        showKeyMenu("ENHANCED • DISPLAY",new String[]{
            "LCD text size","TABLE visible rows", "Extended TABLE capacity",
            "SHIFT legend size", "All app settings"},i->{
            switch(i){
                case 0:lcdFontMenu();break;
                case 1:tableVisibleRowsMenu();break;
                case 2:tableCapacityMenu();break;
                case 3:secondaryLabelSizeMenu();break;
                case 4:arcMathDisplaySettings();break;
            }
        });
    }

    /** Optional ArcMath tools remain callable outside the physical menus. */
    private void arcMathCalculateExtras(){
        showKeyMenu("ArcMath • CALCULATE EXTRAS",new String[]{
                "CALC (substitute)","SOLVE (numerical)","Prime factorization",
                "Offline graph (extra)"},j->{
            switch(j){case 0:calculateSubstitution();break;
                case 1:solveNumeric();break;case 2:primeFactor();break;
                default:plotFunction();break;}
        });
    }
    private void arcMathComplexExtras(){
        showKeyMenu("ArcMath • COMPLEX EXTRAS",new String[]{
                "Set rectangular form","Set polar form","Clear input"},i->{
            if(i==0||i==1){
                complexPolar=i==1;
                getPreferences(0).edit().putBoolean("complexPolar",complexPolar).apply();
                setAnswer("Complex Result "+(complexPolar?"r∠θ":"a+bi"));
            }else{expr.setLength(0);cursor=0;setAnswer("0");}
        });
    }
    /** Enhanced G1 graphical workspace: 2D multi-series graphing. */
    private void openEnhancedGraph(){
        if(!enhancedProfile)return;
        if(enhancedGraph==null){
            enhancedGraph=new EnhancedGraphWorkspace(angle,vars);
            enhancedGraph.add(fFunction==null||fFunction.trim().isEmpty()?"x^2-4":fFunction);
        }
        refreshEnhancedGraph();
    }
    private void refreshEnhancedGraph(){
        if(!enhancedProfile||enhancedGraph==null)return;
        try{skin.showEnhancedGraph(enhancedGraph.scene());}
        catch(RuntimeException ex){enhancedGraphError(ex);}
    }
    private void enhancedGraphError(Exception ex){
        skin.showInfo("ENHANCED GRAPH • ERROR",
                ex.getMessage()==null?"Unable to render selected graph":ex.getMessage());
    }
    private void handleEnhancedGraphKey(String key){
        if(!enhancedProfile||enhancedGraph==null)return;
        try{
            if(key.startsWith("GRAPH_TRACE_AT:")){
                enhancedGraph.trace(Double.parseDouble(key.substring(15)));
                refreshEnhancedGraph();return;
            }
            if(key.startsWith("GRAPH_PAN:")){
                enhancedGraph.pan(Double.parseDouble(key.substring(10)));
                refreshEnhancedGraph();return;
            }
            switch(key){
                case "GRAPH_ADD":enhancedGraphAdd();return;
                case "GRAPH_PLOTS":advancedPlotsMenu();return;
                case "GRAPH_ANALYZE":advancedAnalyzeMenu();return;
                case "GRAPH_DATA":advancedDataMenu();return;
                case "GRAPH_FILES":advancedFilesMenu();return;
                case "GRAPH_VIEW":advancedViewMenu();return;
                case "GRAPH_OPTIONS":case "TOOLS":case "CATALOG":
                    enhancedGraphOptions();return;
                case "GRAPH_ZOOM_IN":case "UP":enhancedGraph.zoom(.5);break;
                case "GRAPH_ZOOM_OUT":case "DOWN":enhancedGraph.zoom(2);break;
                case "LEFT":
                    if(enhancedGraph.selectedExtraTrace()!=null)enhancedGraph.stepExtraTrace(-1);
                    else enhancedGraph.traceStep(-1);
                    break;
                case "RIGHT":
                    if(enhancedGraph.selectedExtraTrace()!=null)enhancedGraph.stepExtraTrace(1);
                    else enhancedGraph.traceStep(1);
                    break;
                case "GRAPH_GRID":enhancedGraph.toggleGrid();break;
                case "GRAPH_TRACE":case "EXE":case "OK":enhancedGraphTraceInfo();return;
                case "GRAPH_ROOT":enhancedGraphRoot();return;
                case "AC":enhancedGraph.reset();break;
                case "BACK":case "GRAPH_BACK":case "ADVANCED_STUDIO":
                    skin.closeEnhancedGraph();skin.showAdvancedStudioHome();return;
                case "HOME":skin.closeEnhancedGraph();skin.showAdvancedStudioHome();return;
                default:return;
            }
            refreshEnhancedGraph();
        }catch(RuntimeException ex){enhancedGraphError(ex);}
    }
    private void enhancedGraphOptions(){
        if(!enhancedProfile||enhancedGraph==null)return;
        showKeyMenu("ENHANCED • GRAPH WORKSPACE",new String[]{
            "Manage functions", "Set X window", "Set Y window", "Automatic Y fit",
            "Reset view", "Trace a point", "Find root", "Find intersection",
            "Slope at cursor", "Toggle grid", "Return to plot",
            "Definite integral", "Nearest local minimum", "Nearest local maximum",
            "Add parametric curve", "Add polar curve", "Manage parametric/polar curves",
            "Trace parametric/polar curve", "Graph value table (Enhanced)",
            "Equal-axis scale (1:1)", "Save graph workspace", "Load graph workspace",
            "Delete saved workspace", "Add scatter observations", "Toggle linear fit",
            "Scatter statistics", "Clear scatter observations",
            "Add shaded inequality", "Manage inequalities",
            "Add two-branch piecewise", "Add three-branch piecewise",
            "Manage piecewise plots", "Manage XY dataset",
            "Choose regression model", "Arc length of f(x)", "Area between two graphs",
            "Tangent and normal at cursor", "Add implicit contour F(x,y)=0",
            "Manage implicit contours", "Add explicit sequence",
            "Add recursive sequence", "Manage sequences / table",
            "Statistical plots (XY / histogram / box / residual / QQ)",
            "Add a 2D inequality F(x,y)", "Combine two 2D inequalities (AND)",
            "Combine two 2D inequalities (OR)", "Manage 2D regions",
            "Parametric/polar arc length", "Parametric/polar tangent"},choice->{
            try{
                switch(choice){
                    case 0:enhancedGraphFunctions();return;
                    case 1:enhancedGraphWindow();return;
                    case 2:enhancedGraphYWindow();return;
                    case 3:enhancedGraph.autoFit();break;
                    case 4:enhancedGraph.reset();break;
                    case 5:enhancedGraphTraceInfo();return;
                    case 6:enhancedGraphRoot();return;
                    case 7:enhancedGraphIntersection();return;
                    case 8:enhancedGraphDerivative();return;
                    case 9:enhancedGraph.toggleGrid();break;
                    case 11:enhancedGraphIntegral();return;
                    case 12:enhancedGraphExtremum(false);return;
                    case 13:enhancedGraphExtremum(true);return;
                    case 14:enhancedParametricAdd();return;
                    case 15:enhancedPolarAdd();return;
                    case 16:enhancedExtraPlotsMenu();return;
                    case 17:enhancedExtraTraceMenu();return;
                    case 18:enhancedGraphValueTable();return;
                    case 19:enhancedGraph.toggleEqualAxes();skin.closeMenu();break;
                    case 20:enhancedGraphSave();return;
                    case 21:enhancedGraphLoad();return;
                    case 22:enhancedGraphDelete();return;
                    case 23:enhancedScatterAdd();return;
                    case 24:enhancedScatterToggleFit();return;
                    case 25:enhancedScatterStats();return;
                    case 26:enhancedScatterClear();return;
                    case 27:enhancedInequalityAdd();return;
                    case 28:enhancedInequalityManage();return;
                    case 29:enhancedPiecewiseAdd(false);return;
                    case 30:enhancedPiecewiseAdd(true);return;
                    case 31:enhancedPiecewiseManage();return;
                    case 32:enhancedDatasetManage();return;
                    case 33:enhancedRegressionModelMenu();return;
                    case 34:enhancedArcLength();return;
                    case 35:enhancedAreaBetween();return;
                    case 36:enhancedTangentNormal();return;
                    case 37:enhancedImplicitAdd();return;
                    case 38:enhancedImplicitManage();return;
                    case 39:enhancedSequenceAdd(false);return;
                    case 40:enhancedSequenceAdd(true);return;
                    case 41:enhancedSequenceMenu();return;
                    case 42:enhancedStatisticsViewMenu();return;
                    case 43:enhancedRegionAdd(com.novacalc.app.math.EnhancedGraphWorkspace.RegionJoin.SINGLE);return;
                    case 44:enhancedRegionAdd(com.novacalc.app.math.EnhancedGraphWorkspace.RegionJoin.AND);return;
                    case 45:enhancedRegionAdd(com.novacalc.app.math.EnhancedGraphWorkspace.RegionJoin.OR);return;
                    case 46:enhancedRegionsManage();return;
                    case 47:enhancedExtraArcLength();return;
                    case 48:enhancedExtraGeometry();return;
                    default:break;
                }
                refreshEnhancedGraph();
            }catch(RuntimeException ex){enhancedGraphError(ex);}
        });
    }
    /** The normal Studio flow uses ONE editor, including relation choice.
     * The legacy hardware-driven selector remains available under All tools. */
    private static EnhancedGraphWorkspace.RegionRelation regionRelation(String raw){
        String value=raw.replace(" ","").trim();
        switch(value){
            case "<":case "LT":return EnhancedGraphWorkspace.RegionRelation.LT;
            case "<=":case "≤":case "LE":return EnhancedGraphWorkspace.RegionRelation.LE;
            case ">":case "GT":return EnhancedGraphWorkspace.RegionRelation.GT;
            case ">=":case "≥":case "GE":return EnhancedGraphWorkspace.RegionRelation.GE;
            default:throw new IllegalArgumentException("Relation must be <, <=, > or >=");
        }
    }
    private void advancedInequalitySheet(){
        form("ADVANCED • SHADE y REGION",
            new String[]{"Boundary f(x)","Relation: y > / >= / < / <= f(x)"},
            new String[]{"x^2",">="},v->{
                EnhancedGraphWorkspace.RegionRelation relation=regionRelation(v[1]);
                enhancedGraph.addInequality(v[0],
                    relation==EnhancedGraphWorkspace.RegionRelation.GT||
                    relation==EnhancedGraphWorkspace.RegionRelation.GE,
                    relation==EnhancedGraphWorkspace.RegionRelation.GE||
                    relation==EnhancedGraphWorkspace.RegionRelation.LE);
                refreshEnhancedGraph();return null;
            });
    }
    private void advancedRegionSheet(EnhancedGraphWorkspace.RegionJoin join){
        if(join==EnhancedGraphWorkspace.RegionJoin.SINGLE){
            form("ADVANCED • 2D REGION",new String[]{"F(x,y)","Relation to zero"},
                new String[]{"x^2+y^2-25","<="},v->{
                    enhancedGraph.addRegion(v[0],regionRelation(v[1]),null,null,join);
                    refreshEnhancedGraph();return null;
                });
        }else{
            form("ADVANCED • 2D "+join.name(),new String[]{
                "First F(x,y)","First relation to zero",
                "Second G(x,y)","Second relation to zero"},
                new String[]{"x^2+y^2-25","<=","y-x",">="},v->{
                    enhancedGraph.addRegion(v[0],regionRelation(v[1]),
                        v[2],regionRelation(v[3]),join);
                    refreshEnhancedGraph();return null;
                });
        }
    }
    private void enhancedRegionAdd(com.novacalc.app.math.EnhancedGraphWorkspace.RegionJoin join){
        if(enhancedGraph.regionLabels().size()>=EnhancedGraphWorkspace.MAX_REGIONS){
            skin.showInfo("2D REGION LIMIT","Maximum two combined 2D regions.");return;
        }
        String[] operators={"< 0","≤ 0","> 0","≥ 0"};
        if(join==com.novacalc.app.math.EnhancedGraphWorkspace.RegionJoin.SINGLE){
            showKeyMenu("ADVANCED • 2D INEQUALITY",operators,op->{
                form("ADVANCED • 2D REGION",new String[]{"F(x,y)"},new String[]{"x^2+y^2-25"},v->{
                    enhancedGraph.addRegion(v[0],
                        com.novacalc.app.math.EnhancedGraphWorkspace.RegionRelation.values()[op],
                        null,null,join);
                    refreshEnhancedGraph();return null;
                });
            });
        }else{
            showKeyMenu("ADVANCED • FIRST INEQUALITY",operators,first->{
                showKeyMenu("ADVANCED • SECOND INEQUALITY",operators,second->{
                    form("ADVANCED • 2D "+join.name(),
                        new String[]{"F(x,y) for first inequality", "G(x,y) for second inequality"},
                        new String[]{"x^2+y^2-25","y-x"},v->{
                            enhancedGraph.addRegion(v[0],
                                com.novacalc.app.math.EnhancedGraphWorkspace.RegionRelation.values()[first],
                                v[1],com.novacalc.app.math.EnhancedGraphWorkspace.RegionRelation.values()[second],join);
                            refreshEnhancedGraph();return null;
                        });
                });
            });
        }
    }
    private void enhancedRegionsManage(){
        java.util.List<String> names=enhancedGraph.regionLabels();
        if(names.isEmpty()){skin.showInfo("2D REGIONS","No 2D regions to remove.");return;}
        showKeyMenu("ADVANCED • REMOVE 2D REGION",names.toArray(new String[0]),index->{
            enhancedGraph.removeRegion(index);
            if(enhancedGraph.plotCount()==0&&enhancedGraph.scatter()==null&&
                enhancedGraph.inequalityLabels().isEmpty()&&enhancedGraph.regionLabels().isEmpty())
                enhancedGraph.add("x^2-4");
            refreshEnhancedGraph();
        });
    }
    private void enhancedExtraArcLength(){
        java.util.List<String> names=enhancedGraph.extraPlotLabels();
        if(names.isEmpty()){skin.showInfo("CURVE LENGTH","Add a parametric or polar curve first.");return;}
        showKeyMenu("ADVANCED • CURVE ARC LENGTH",names.toArray(new String[0]),index->{
            double[] domain=enhancedGraph.extraParameterDomain(index);
            form("ADVANCED • PARAMETER INTERVAL",new String[]{"Start parameter","End parameter"},
                new String[]{number(domain[0]),number(domain[1])},v->{
                    double result=enhancedGraph.extraArcLength(index,numeric(v[0]),numeric(v[1]));
                    skin.showInfo("PARAMETRIC/POLAR LENGTH","Arc length ≈ "+number(result));
                    return null;
                });
        });
    }
    private void enhancedExtraGeometry(){
        java.util.List<String> names=enhancedGraph.extraPlotLabels();
        if(names.isEmpty()){skin.showInfo("CURVE TANGENT","Add a parametric or polar curve first.");return;}
        showKeyMenu("ADVANCED • CURVE TANGENT",names.toArray(new String[0]),index->{
            double[] domain=enhancedGraph.extraParameterDomain(index);
            form("ADVANCED • CURVE PARAMETER",new String[]{"Parameter t / angle"},
                new String[]{number((domain[0]+domain[1])*.5)},v->{
                EnhancedGraphWorkspace.CurveGeometry g=enhancedGraph.extraGeometry(index,numeric(v[0]));
                String tangent=g.verticalTangent()?"x = "+number(g.x):
                    "y = "+number(g.y)+" + ("+number(g.slope)+")(x - "+number(g.x)+")";
                skin.showInfo("CURVE TANGENT", "Position ("+number(g.x)+", "+number(g.y)+")"+
                    "\ndx/dt = "+number(g.dx)+"\ndy/dt = "+number(g.dy)+"\n"+tangent);
                return null;
            });
        });
    }

    /** Enhancements are separate from Casio's physical Statistics application. */
    private void enhancedScatterAdd(){
        if(!enhancedProfile||enhancedGraph==null)return;
        // Two XY observations per entry: all fields can be entered with physical digits.
        form("ENHANCED • SCATTER POINTS",
            new String[]{"x1","y1","x2","y2"},
            new String[]{"0","0","1","1"},values->{
                double[] xx={numeric(values[0]),numeric(values[2])};
                double[] yy={numeric(values[1]),numeric(values[3])};
                enhancedGraph.addScatterObservations(xx,yy);
                refreshEnhancedGraph();return null;
            });
    }
    private void enhancedScatterToggleFit(){
        if(enhancedGraph.scatter()==null){
            skin.showInfo("SCATTER","Add two XY observations first.");return;
        }
        enhancedGraph.setScatterRegression(!enhancedGraph.scatter().regression);
        refreshEnhancedGraph();
    }
    private void enhancedScatterStats(){
        com.novacalc.app.math.EnhancedScatterSeries points=enhancedGraph.scatter();
        if(points==null){skin.showInfo("SCATTER","No XY observations saved.");return;}
        skin.showInfo("ENHANCED • SCATTER",
            "Points: "+points.size()+"\nLinear fit: "+(points.regression?"On":"Off")+
            "\ny = "+points.intercept+" + ("+points.slope+")x"+
            "\nR² = "+points.rSquared+
            "\nSelected model: "+enhancedGraph.regressionModel()+
            "\nModel equation: "+enhancedGraph.regression().description()+
            "\nModel R²: "+enhancedGraph.regression().rSquared);
    }
    private void enhancedStatisticsViewMenu(){
        if(enhancedGraph.scatter()==null){
            skin.showInfo("STATISTICAL PLOTS","Add an XY dataset first.");return;
        }
        EnhancedGraphWorkspace.StatisticsView[] views=EnhancedGraphWorkspace.StatisticsView.values();
        showKeyMenu("ADVANCED • STATISTICAL PLOTS",new String[]{
            "Return to XY graph","Y histogram","Y box and whiskers",
            "Regression residuals","Normal Q-Q plot"},index->{
                enhancedGraph.setStatisticsView(views[index]);refreshEnhancedGraph();
            });
    }
    private void enhancedSequenceAdd(boolean recursive){
        if(enhancedGraph.plotCount()>=EnhancedGraphWorkspace.MAX_CURVES){
            skin.showInfo("PLOT LIMIT","Four simultaneous plots maximum.");return;
        }
        form(recursive?"ADVANCED • RECURSIVE SEQUENCE":"ADVANCED • EXPLICIT SEQUENCE",
            new String[]{recursive?"a(n) using a=previous":"a(n) using n","First index","Terms (2–100)","Initial previous a"},
            new String[]{recursive?"a+2":"n^2","0","11","0"},v->{
                enhancedGraph.addSequence(v[0],recursive,Integer.parseInt(v[1].trim()),
                        Integer.parseInt(v[2].trim()),numeric(v[3]));
                refreshEnhancedGraph();return null;
            });
    }
    private void enhancedSequenceMenu(){
        java.util.List<String> labels=enhancedGraph.sequenceLabels();
        if(labels.isEmpty()){skin.showInfo("SEQUENCE","Add a sequence first.");return;}
        showKeyMenu("ADVANCED • SEQUENCES",labels.toArray(new String[0]),index->{
            showKeyMenu("SEQUENCE • OPTIONS",new String[]{"View terms and trace","Remove sequence"},choice->{
                if(choice==1){
                    enhancedGraph.removeSequence(index);
                    if(enhancedGraph.plotCount()==0&&enhancedGraph.scatter()==null&&
                            enhancedGraph.inequalityLabels().isEmpty()&&enhancedGraph.regionLabels().isEmpty())enhancedGraph.add("x^2-4");
                    refreshEnhancedGraph();return;
                }
                java.util.List<EnhancedGraphWorkspace.SequencePoint> points=enhancedGraph.sequenceTable(index);
                String[] rows=new String[points.size()];
                for(int i=0;i<rows.length;i++)rows[i]="n="+points.get(i).index+
                        "    a(n)="+shortGraphValue(points.get(i).value);
                showKeyMenu("ADVANCED • SEQUENCE TABLE",rows,chosen->{
                    EnhancedGraphWorkspace.SequencePoint p=points.get(chosen);
                    if(p.index>=enhancedGraph.minX()&&p.index<=enhancedGraph.maxX())
                        enhancedGraph.trace(p.index);
                    refreshEnhancedGraph();
                    skin.showInfo("SEQUENCE TERM","n="+p.index+"\na(n)="+p.value);
                });
            });
        });
    }
    private void enhancedImplicitAdd(){
        if(enhancedGraph.plotCount()>=EnhancedGraphWorkspace.MAX_CURVES){
            skin.showInfo("CURVE LIMIT","Maximum four simultaneous plots.");return;
        }
        form("ADVANCED • IMPLICIT CONTOUR",new String[]{"F(x,y) = 0 (enter left side)"},
                new String[]{"x^2+y^2-25"},values->{
                    enhancedGraph.addImplicit(values[0]);refreshEnhancedGraph();return null;
                });
    }
    private void enhancedImplicitManage(){
        java.util.List<String> labels=enhancedGraph.implicitLabels();
        if(labels.isEmpty()){skin.showInfo("IMPLICIT","No contours are plotted.");return;}
        showKeyMenu("ADVANCED • REMOVE CONTOUR",labels.toArray(new String[0]),index->{
            enhancedGraph.removeImplicit(index);
            if(enhancedGraph.plotCount()==0&&enhancedGraph.scatter()==null&&
                    enhancedGraph.inequalityLabels().isEmpty()&&enhancedGraph.regionLabels().isEmpty())enhancedGraph.add("x^2-4");
            refreshEnhancedGraph();
        });
    }
    private void enhancedRegressionModelMenu(){
        if(enhancedGraph.scatter()==null){
            skin.showInfo("REGRESSION","Add XY observations first.");return;
        }
        com.novacalc.app.math.EnhancedRegression.Model[] models=
                com.novacalc.app.math.EnhancedRegression.Model.values();
        String[] labels=new String[models.length];
        for(int i=0;i<models.length;i++)labels[i]=models[i].name();
        showKeyMenu("ADVANCED • REGRESSION",labels,index->{
            enhancedGraph.selectRegressionModel(models[index]);
            enhancedGraph.setScatterRegression(true);
            refreshEnhancedGraph();
            enhancedScatterStats();
        });
    }
    private void enhancedArcLength(){
        if(enhancedGraph.formulas().isEmpty()){
            skin.showInfo("ARC LENGTH","Add an ordinary y=f(x) function.");return;
        }
        final int chosen=Math.min(enhancedGraphSelected,enhancedGraph.formulas().size()-1);
        form("ADVANCED • ARC LENGTH",new String[]{"Lower x","Upper x"},
            new String[]{number(enhancedGraph.minX()),number(enhancedGraph.maxX())},v->{
                double result=enhancedGraph.arcLength(chosen,numeric(v[0]),numeric(v[1]));
                skin.showInfo("ARC LENGTH","f"+(chosen+1)+" length ≈ "+result);
                return null;
            });
    }
    private void enhancedAreaBetween(){
        if(enhancedGraph.formulas().size()<2){
            skin.showInfo("AREA","Plot two ordinary y=f(x) functions.");return;
        }
        form("ADVANCED • AREA BETWEEN",new String[]{"First curve (1-based)","Second curve","Lower x","Upper x"},
            new String[]{"1","2",number(enhancedGraph.minX()),number(enhancedGraph.maxX())},v->{
                int a=Integer.parseInt(v[0].trim())-1,b=Integer.parseInt(v[1].trim())-1;
                double result=enhancedGraph.areaBetween(a,b,numeric(v[2]),numeric(v[3]));
                skin.showInfo("AREA BETWEEN CURVES","Unsigned area ≈ "+result);
                return null;
            });
    }
    private void enhancedTangentNormal(){
        if(enhancedGraph.formulas().isEmpty()){
            skin.showInfo("TANGENT","Plot a y=f(x) function first.");return;
        }
        int chosen=Math.min(enhancedGraphSelected,enhancedGraph.formulas().size()-1);
        double x=enhancedGraph.traceX();
        try{
            double y=enhancedGraph.value(chosen,x),m=enhancedGraph.derivative(chosen,x);
            String normal=Math.abs(m)<1e-12?"x = "+x:
                    "y = "+y+" + ("+(-1/m)+")(x - "+x+")";
            skin.showInfo("TANGENT / NORMAL", "At x = "+x+", y = "+y+
                    "\nTangent: y = "+y+" + ("+m+")(x - "+x+")"+
                    "\nNormal: "+normal);
        }catch(RuntimeException ex){enhancedGraphError(ex);}
    }
    private void enhancedScatterClear(){
        enhancedGraph.clearScatter();
        if(enhancedGraph.plotCount()==0&&enhancedGraph.inequalityLabels().isEmpty())
            enhancedGraph.add("x^2-4");
        refreshEnhancedGraph();
    }
    /** Only Enhanced can shade inequality regions; the physical Inequality app is untouched. */
    private void enhancedInequalityAdd(){
        if(enhancedGraph.inequalityLabels().size()>=EnhancedGraphWorkspace.MAX_SHADES){
            skin.showInfo("INEQUALITY LIMIT","Up to two shaded inequalities.");return;
        }
        showKeyMenu("ENHANCED • SHADE REGION",new String[]{"y > f(x)","y ≥ f(x)","y < f(x)","y ≤ f(x)"},kind->{
            boolean above=kind<2,inclusive=kind%2==1;
            form("ENHANCED • INEQUALITY",new String[]{"Boundary f(x)"},new String[]{"x^2"},values->{
                enhancedGraph.addInequality(values[0],above,inclusive);
                refreshEnhancedGraph();return null;
            });
        });
    }
    private void enhancedInequalityManage(){
        List<String> labels=enhancedGraph.inequalityLabels();
        if(labels.isEmpty()){skin.showInfo("INEQUALITIES","No shaded regions to manage.");return;}
        showKeyMenu("ENHANCED • REMOVE INEQUALITY",labels.toArray(new String[0]),index->{
            enhancedGraph.removeInequality(index);refreshEnhancedGraph();
        });
    }
    /** Cut points are real x-values. At each cut the right-hand branch is closed.
     * Each branch is evaluated by the original Expression AST, not a new parser. */
    private void enhancedPiecewiseAdd(boolean three){
        if(enhancedGraph.plotCount()>=EnhancedGraphWorkspace.MAX_CURVES||
                enhancedGraph.piecewiseLabels().size()>=EnhancedGraphWorkspace.MAX_PIECEWISE){
            skin.showInfo("PIECEWISE LIMIT","Maximum four graph curves, including two piecewise plots.");return;
        }
        String[] names=three?
                new String[]{"f1(x), x < a","Cut a","f2(x), a ≤ x < b","Cut b","f3(x), x ≥ b"}:
                new String[]{"f1(x), x < a","Cut a","f2(x), x ≥ a"};
        String[] defaults=three?
                new String[]{"x+2","-1","x^2","2","-x+4"}:
                new String[]{"x+2","0","x^2"};
        form("ENHANCED • PIECEWISE",names,defaults,values->{
            if(three)enhancedGraph.addPiecewise(
                    new String[]{values[0],values[2],values[4]},
                    new double[]{numeric(values[1]),numeric(values[3])},
                    new boolean[]{false,false});
            else enhancedGraph.addPiecewise(new String[]{values[0],values[2]},
                    new double[]{numeric(values[1])},new boolean[]{false});
            refreshEnhancedGraph();return null;
        });
    }
    private void enhancedPiecewiseManage(){
        List<String> labels=enhancedGraph.piecewiseLabels();
        if(labels.isEmpty()){skin.showInfo("PIECEWISE","No piecewise plots to manage.");return;}
        showKeyMenu("ENHANCED • REMOVE PIECEWISE",labels.toArray(new String[0]),index->{
            enhancedGraph.removePiecewise(index);
            if(enhancedGraph.plotCount()==0&&enhancedGraph.scatter()==null&&
                    enhancedGraph.inequalityLabels().isEmpty()&&enhancedGraph.regionLabels().isEmpty())enhancedGraph.add("x^2-4");
            refreshEnhancedGraph();
        });
    }
    private void enhancedDatasetManage(){
        if(!enhancedProfile||enhancedGraph==null)return;
        showKeyMenu("ENHANCED • XY DATASET",new String[]{
                "View observation rows","Edit observation","Delete observation",
                "Sort by x (ascending)","Replace pairs (x,y;...)","Append pairs (x,y;...)",
                "Copy CSV to clipboard","Paste CSV from clipboard",
                "Toggle linear regression","Clear dataset",
                "Save active as named dataset", "Load named dataset", "Delete named dataset"},choice->{
            try{
                switch(choice){
                    case 0:enhancedDatasetRows(false);return;
                    case 1:enhancedDatasetRows(true);return;
                    case 2:enhancedDatasetDelete();return;
                    case 3:enhancedGraph.sortScatterByX();break;
                    case 4:case 5:enhancedDatasetInput(choice==5);return;
                    case 6:enhancedDatasetCopy();return;
                    case 7:enhancedDatasetPaste();return;
                    case 8:enhancedScatterToggleFit();return;
                    case 9:enhancedScatterClear();return;
                    case 10:enhancedDatasetSaveNamed();return;
                    case 11:enhancedDatasetChooseNamed(false);return;
                    case 12:enhancedDatasetChooseNamed(true);return;
                    default:return;
                }
                refreshEnhancedGraph();
            }catch(RuntimeException ex){enhancedGraphError(ex);}
        });
    }
    private void enhancedDatasetSaveNamed(){
        if(enhancedGraph.scatter()==null){skin.showInfo("XY DATASET","Add XY observations first.");return;}
        form("ADVANCED • NAME XY DATASET",new String[]{"Name (1–30 characters)"},
                new String[]{"Dataset 1"},values->{
                    enhancedGraph.storeDataset(values[0].trim());
                    refreshEnhancedGraph();return null;
                });
    }
    private void enhancedDatasetChooseNamed(boolean delete){
        java.util.List<String> names=enhancedGraph.namedDatasetNames();
        if(names.isEmpty()){skin.showInfo("XY DATASET","No named datasets have been saved.");return;}
        showKeyMenu(delete?"ADVANCED • DELETE DATASET":"ADVANCED • LOAD DATASET",
                names.toArray(new String[0]),index->{
                    if(delete)enhancedGraph.deleteNamedDataset(names.get(index));
                    else enhancedGraph.activateDataset(names.get(index));
                    refreshEnhancedGraph();
                });
    }
    private void enhancedDatasetRows(boolean edit){
        com.novacalc.app.math.EnhancedScatterSeries points=enhancedGraph.scatter();
        if(points==null){skin.showInfo("XY DATASET","Add observations first.");return;}
        String[] rows=new String[points.size()];
        for(int i=0;i<rows.length;i++)rows[i]=(i+1)+": "+points.x(i)+", "+points.y(i);
        showKeyMenu("ENHANCED • "+(edit?"EDIT XY ROW":"XY ROWS"),rows,index->{
            if(!edit){skin.showInfo("XY ROW "+(index+1),rows[index]);return;}
            form("ENHANCED • EDIT XY",new String[]{"x","y"},
                    new String[]{Double.toString(points.x(index)),Double.toString(points.y(index))},v->{
                enhancedGraph.editScatterObservation(index,numeric(v[0]),numeric(v[1]));
                refreshEnhancedGraph();return null;
            });
        });
    }
    private void enhancedDatasetDelete(){
        com.novacalc.app.math.EnhancedScatterSeries points=enhancedGraph.scatter();
        if(points==null){skin.showInfo("XY DATASET","No observations to delete.");return;}
        String[] rows=new String[points.size()];
        for(int i=0;i<rows.length;i++)rows[i]=(i+1)+": "+points.x(i)+", "+points.y(i);
        showKeyMenu("ENHANCED • DELETE XY ROW",rows,index->{
            try{enhancedGraph.deleteScatterObservation(index);refreshEnhancedGraph();}
            catch(RuntimeException ex){enhancedGraphError(ex);}
        });
    }
    private void enhancedDatasetInput(boolean append){
        form("ENHANCED • "+(append?"APPEND XY":"REPLACE XY"),
                new String[]{"x,y;x,y;..."},new String[]{"0,1;1,3;2,5"},values->{
            enhancedGraph.importScatterPairs(values[0],append);refreshEnhancedGraph();return null;
        });
    }
    private void enhancedDatasetCopy(){
        if(enhancedGraph.scatter()==null){skin.showInfo("XY DATASET","No dataset to copy.");return;}
        android.content.ClipboardManager clipboard=(android.content.ClipboardManager)
                getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if(clipboard==null)throw new IllegalStateException("Clipboard service unavailable");
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText(
                "ArcMath Advanced XY CSV",enhancedGraph.scatterCsv()));
        skin.showInfo("XY CSV COPIED","Copied "+enhancedGraph.scatter().size()+
                " observations as x,y CSV. Paste into a spreadsheet or another graph.");
    }
    private void enhancedDatasetPaste(){
        android.content.ClipboardManager clipboard=(android.content.ClipboardManager)
                getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if(clipboard==null||!clipboard.hasPrimaryClip()){
            skin.showInfo("XY CSV","Clipboard is empty.");return;
        }
        android.content.ClipData data=clipboard.getPrimaryClip();
        if(data==null||data.getItemCount()==0)throw new IllegalArgumentException("Clipboard has no text");
        CharSequence text=data.getItemAt(0).coerceToText(this);
        if(text==null)throw new IllegalArgumentException("Clipboard has no text");
        // Import is atomic. Keep the old dataset on malformed/oversized CSV.
        enhancedGraph.importScatterPairs(text.toString(),false);
        refreshEnhancedGraph();
    }
    private static final String[] GRAPH_SLOTS={"Workspace 1","Workspace 2","Workspace 3"};
    private static String graphSlotKey(int index){return "enhancedGraphSlot_"+index;}
    private void enhancedGraphSave(){
        if(!enhancedProfile||enhancedGraph==null)return;
        showKeyMenu("ENHANCED • SAVE GRAPH",GRAPH_SLOTS,choice->{
            try{
                String snapshot=enhancedGraph.saveState();
                getPreferences(0).edit().putString(graphSlotKey(choice),snapshot).apply();
                refreshEnhancedGraph();
                skin.showInfo("GRAPH WORKSPACE SAVED",GRAPH_SLOTS[choice]+" saved on this device.");
            }catch(RuntimeException ex){enhancedGraphError(ex);}
        });
    }
    private void enhancedGraphLoad(){
        if(!enhancedProfile)return;
        showKeyMenu("ENHANCED • LOAD GRAPH",GRAPH_SLOTS,choice->{
            String saved=getPreferences(0).getString(graphSlotKey(choice),"");
            if(saved.isEmpty()){
                skin.showInfo("NO SAVED GRAPH",GRAPH_SLOTS[choice]+" is empty.");return;
            }
            try{
                // Transactional: retain the live workspace if parsing/rendering fails.
                EnhancedGraphWorkspace candidate=EnhancedGraphWorkspace.restoreState(saved,vars);
                candidate.scene();
                enhancedGraph=candidate;enhancedGraphSelected=0;
                skin.closeMenu();refreshEnhancedGraph();
            }catch(RuntimeException ex){enhancedGraphError(ex);}
        });
    }
    private void enhancedGraphDelete(){
        if(!enhancedProfile)return;
        showKeyMenu("ENHANCED • DELETE GRAPH",GRAPH_SLOTS,choice->{
            new AlertDialog.Builder(this)
                .setTitle("Delete "+GRAPH_SLOTS[choice]+"?")
                .setMessage("This removes only this saved Enhanced graph workspace.")
                .setNegativeButton("Cancel",(dialog,which)->refreshEnhancedGraph())
                .setPositiveButton("Delete",(dialog,which)->{
                    getPreferences(0).edit().remove(graphSlotKey(choice)).apply();
                    skin.closeMenu();refreshEnhancedGraph();
                }).show();
        });
    }
    /** Read-only x/f(x) table attached to Enhanced's graph session, never CW TABLE. */
    private void enhancedGraphValueTable(){
        if(enhancedGraph==null||enhancedGraph.formulas().isEmpty()){
            skin.showInfo("ENHANCED • GRAPH TABLE",
                "Add an ordinary y=f(x) curve before opening the value table.");return;
        }
        form("ENHANCED • GRAPH TABLE",new String[]{"Start x","End x","Rows (2–21)"},
            new String[]{number(enhancedGraph.minX()),number(enhancedGraph.maxX()),"11"},values->{
                double start=numeric(values[0]),end=numeric(values[1]);
                int rows=Integer.parseInt(values[2].trim());
                java.util.List<EnhancedGraphTable.Row> table=
                    EnhancedGraphTable.sample(enhancedGraph,start,end,rows);
                String[] labels=new String[table.size()];
                for(int i=0;i<table.size();i++){
                    EnhancedGraphTable.Row row=table.get(i);
                    StringBuilder label=new StringBuilder("x="+shortGraphValue(row.x));
                    for(int j=0;j<Math.min(row.columns(),2);j++)
                        label.append("  f").append(j+1).append("=")
                             .append(shortGraphValue(row.value(j)));
                    labels[i]=label.toString();
                }
                showKeyMenu("ENHANCED • GRAPH TABLE",labels,chosen->{
                    EnhancedGraphTable.Row row=table.get(chosen);
                    enhancedGraph.trace(row.x);
                    refreshEnhancedGraph();
                    StringBuilder detail=new StringBuilder("x = "+number(row.x));
                    for(int j=0;j<row.columns();j++)
                        detail.append("\nf").append(j+1).append("(x) = ")
                              .append(Double.isFinite(row.value(j))?
                                  number(row.value(j)):"undefined");
                    skin.showInfo("ENHANCED • TABLE POINT",detail.toString());
                });
                return null;
            });
    }
    private static String shortGraphValue(double value){
        return Double.isFinite(value)?String.format(Locale.US,"%.5g",value):"undef";
    }
    private void enhancedParametricAdd(){
        if(enhancedGraph.plotCount()>=EnhancedGraphWorkspace.MAX_CURVES){
            skin.showInfo("GRAPH • CURVE LIMIT","Maximum four simultaneous curves.");return;
        }
        form("ENHANCED • PARAMETRIC CURVE",
            new String[]{"x(t)","y(t)","Start t","End t"},
            new String[]{"3*cos(t)","3*sin(t)","0",angle==Expression.Angle.DEG?"360":
                    angle==Expression.Angle.GRAD?"400":"6.283185307179586"},v->{
                enhancedGraph.addParametric(v[0],v[1],numeric(v[2]),numeric(v[3]));
                refreshEnhancedGraph();return null;
            });
    }
    private void enhancedPolarAdd(){
        if(enhancedGraph.plotCount()>=EnhancedGraphWorkspace.MAX_CURVES){
            skin.showInfo("GRAPH • CURVE LIMIT","Maximum four simultaneous curves.");return;
        }
        form("ENHANCED • POLAR CURVE",
            new String[]{"r(theta) or r(θ)","Start angle","End angle"},
            new String[]{"3*sin(2*theta)","0",angle==Expression.Angle.DEG?"360":
                    angle==Expression.Angle.GRAD?"400":"6.283185307179586"},v->{
                enhancedGraph.addPolar(v[0],numeric(v[1]),numeric(v[2]));
                refreshEnhancedGraph();return null;
            });
    }
    private void enhancedExtraPlotsMenu(){
        List<String> labels=enhancedGraph.extraPlotLabels();
        if(labels.isEmpty()){
            skin.showInfo("ENHANCED • CURVES","No parametric or polar curves. Add one in OPTIONS.");return;
        }
        showKeyMenu("ENHANCED • REMOVE CURVE",labels.toArray(new String[0]),choice->{
            enhancedGraph.removeExtraPlot(choice);
            if(enhancedGraph.plotCount()==0){enhancedGraph.add("x^2-4");enhancedGraphSelected=0;}
            refreshEnhancedGraph();
        });
    }
    private void enhancedExtraTraceMenu(){
        List<String> names=enhancedGraph.extraPlotLabels();
        if(names.isEmpty()){
            skin.showInfo("ENHANCED • TRACE", "Add a parametric or polar curve first.");return;
        }
        showKeyMenu("ENHANCED • CURVE TRACE",names.toArray(new String[0]),index->{
            try{
                EnhancedGraphWorkspace.ExtraTrace point=enhancedGraph.traceExtraMiddle(index);
                refreshEnhancedGraph();
                skin.showInfo("ENHANCED • CURVE TRACE",formatExtraTrace(point)+
                    "\nLEFT/RIGHT move along parameter.\nTRACE shows the selected point.");
            }catch(RuntimeException ex){enhancedGraphError(ex);}
        });
    }
    private String formatExtraTrace(EnhancedGraphWorkspace.ExtraTrace point){
        return (point.polar?"θ":"t")+" = "+number(point.parameter)+
                "\nx ≈ "+number(point.x)+"\ny ≈ "+number(point.y);
    }

    private void enhancedGraphFunctions(){
        List<String> formulas=enhancedGraph.formulas();
        String[] options=new String[formulas.size()+1];
        options[0]="Add new function (max 10)";
        for(int i=0;i<formulas.size();i++)options[i+1]="f"+(i+1)+"(x) = "+formulas.get(i);
        showKeyMenu("ENHANCED • FUNCTIONS",options,selection->{
            if(selection==0)enhancedGraphAdd();
            else{
                enhancedGraphSelected=selection-1;
                showKeyMenu("ENHANCED • FUNCTION",new String[]{"Edit selected", "Remove selected", "Trace selected"},choice->{
                    if(choice==0)enhancedGraphEdit();
                    else if(choice==1){
                        enhancedGraph.remove(enhancedGraphSelected);
                        if(enhancedGraph.plotCount()==0){
                            // Reopen the add-entry workflow rather than leave a blank plot.
                            enhancedGraphAdd();
                        }else{
                            enhancedGraphSelected=Math.max(0,Math.min(enhancedGraphSelected,enhancedGraph.formulas().size()-1));
                            refreshEnhancedGraph();
                        }
                    }else enhancedGraphTraceInfo();
                });
            }
        });
    }
    private void enhancedGraphAdd(){
        if(enhancedGraph.plotCount()>=EnhancedGraphWorkspace.MAX_CURVES){
            skin.showInfo("GRAPH • FUNCTION LIMIT","Maximum ten simultaneous plots.");return;
        }
        form("ENHANCED • ADD FUNCTION",new String[]{"y = f(x)"},new String[]{"sin(x)"},v->{
            enhancedGraph.add(v[0]);
            try{
                enhancedGraph.requireVisible(enhancedGraph.formulas().size()-1);
                enhancedGraph.scene();
            }
            catch(RuntimeException ex){
                enhancedGraph.remove(enhancedGraph.formulas().size()-1);
                throw ex;
            }
            enhancedGraphSelected=enhancedGraph.formulas().size()-1;
            refreshEnhancedGraph();return null;
        });
    }
    private void enhancedGraphEdit(){
        final int selected=enhancedGraphSelected;
        form("ENHANCED • EDIT FUNCTION",new String[]{"y = f(x)"},
                new String[]{enhancedGraph.formulas().get(selected)},v->{
                    String previous=enhancedGraph.formulas().get(selected);
                    enhancedGraph.replace(selected,v[0]);
                    try{enhancedGraph.requireVisible(selected);enhancedGraph.scene();}
                    catch(RuntimeException ex){enhancedGraph.replace(selected,previous);throw ex;}
                    refreshEnhancedGraph();return null;
                });
    }
    private void enhancedGraphWindow(){
        form("ENHANCED • X WINDOW",new String[]{"Minimum x", "Maximum x"},
                new String[]{Double.toString(enhancedGraph.minX()),Double.toString(enhancedGraph.maxX())},v->{
                    double oldMin=enhancedGraph.minX(),oldMax=enhancedGraph.maxX();
                    enhancedGraph.window(numeric(v[0]),numeric(v[1]));
                    try{enhancedGraph.scene();}
                    catch(RuntimeException ex){enhancedGraph.window(oldMin,oldMax);throw ex;}
                    refreshEnhancedGraph();return null;
                });
    }
    private void enhancedGraphYWindow(){
        EnhancedGraphWorkspace.Scene scene=enhancedGraph.scene();
        form("ENHANCED • Y WINDOW",new String[]{"Minimum y", "Maximum y"},
                new String[]{Double.toString(scene.minY),Double.toString(scene.maxY)},v->{
                    enhancedGraph.yWindow(numeric(v[0]),numeric(v[1]));
                    refreshEnhancedGraph();return null;
                });
    }
    private void enhancedGraphTraceInfo(){
        EnhancedGraphWorkspace.ExtraTrace point=enhancedGraph.selectedExtraTrace();
        if(point!=null){
            skin.showInfo("ENHANCED • CURVE TRACE",formatExtraTrace(point));return;
        }
        if(enhancedGraph.formulas().isEmpty()){
            enhancedExtraTraceMenu();return;
        }
        double x=enhancedGraph.traceX();
        StringBuilder info=new StringBuilder("x = ").append(x);
        for(int i=0;i<enhancedGraph.formulas().size();i++){
            info.append("\nf").append(i+1).append("(x) = ")
                .append(enhancedGraph.value(i,x));
        }
        skin.showInfo("ENHANCED • TRACE",info.toString());
    }
    private void enhancedGraphRoot(){
        if(enhancedGraph.formulas().isEmpty()){
            skin.showInfo("GRAPH • ROOT","Numerical roots require a y=f(x) function.");return;
        }
        try{
            double root=enhancedGraph.root(enhancedGraphSelected);
            enhancedGraph.trace(root);refreshEnhancedGraph();
            skin.showInfo("ENHANCED • NUMERICAL ROOT",
                    "f"+(enhancedGraphSelected+1)+"(x) = 0\nx ≈ "+root+
                    "\nNearest bracketed root in the visible window.");
        }catch(RuntimeException ex){enhancedGraphError(ex);}
    }
    private void enhancedGraphIntersection(){
        if(enhancedGraph.formulas().size()<2){
            skin.showInfo("GRAPH • INTERSECTION","Add a second function first.");return;
        }
        try{
            double root=enhancedGraph.intersection(0,1);
            enhancedGraph.trace(root);refreshEnhancedGraph();
            skin.showInfo("ENHANCED • INTERSECTION",
                    "f1(x) = f2(x)\nx ≈ "+root+"\ny ≈ "+enhancedGraph.value(0,root));
        }catch(RuntimeException ex){enhancedGraphError(ex);}
    }
    private void enhancedGraphDerivative(){
        try{
            double x=enhancedGraph.traceX();
            double slope=enhancedGraph.derivative(enhancedGraphSelected,x);
            skin.showInfo("ENHANCED • NUMERICAL SLOPE",
                    "f"+(enhancedGraphSelected+1)+" at x = "+x+"\nf'(x) ≈ "+slope);
        }catch(RuntimeException ex){enhancedGraphError(ex);}
    }

    private void enhancedGraphIntegral(){
        if(enhancedGraph==null||enhancedGraph.formulas().isEmpty())return;
        final int selected=enhancedGraphSelected;
        form("ENHANCED • DEFINITE INTEGRAL",new String[]{"Lower x", "Upper x"},
                new String[]{Double.toString(enhancedGraph.minX()),Double.toString(enhancedGraph.maxX())},v->{
            double a=numeric(v[0]),b=numeric(v[1]);
            double result=enhancedGraph.integral(selected,a,b);
            skin.showInfo("ENHANCED • NUMERICAL INTEGRAL",
                    "∫ f"+(selected+1)+"(x) dx from "+a+" to "+b+"\n≈ "+result+
                    "\nNumerical estimate; requires a continuous, convergent interval.");
            return null;
        });
    }
    private void enhancedGraphExtremum(boolean maximum){
        if(enhancedGraph==null||enhancedGraph.formulas().isEmpty())return;
        try{
            EnhancedGraphWorkspace.Extremum e=enhancedGraph.extremum(enhancedGraphSelected,maximum);
            enhancedGraph.trace(e.x);refreshEnhancedGraph();
            skin.showInfo("ENHANCED • LOCAL "+(maximum?"MAXIMUM":"MINIMUM"),
                    "f"+(enhancedGraphSelected+1)+"(x)\nx ≈ "+e.x+"\ny ≈ "+e.y+
                    "\nNumerical local estimate in the visible X window.");
        }catch(RuntimeException ex){enhancedGraphError(ex);}
    }
    /**
     * Scannable standard QR with honest interoperability limits. The original
     * CW sends an unpublished ClassPad payload and may span many symbols.
     * ArcMath QR encodes ordinary UTF-8 calculation text or an official link.
     */
    private void cwShowQr(){
        if(!cwProfile||calculatorProfile!=CalculatorProfile.CW)return;
        final String calculation;
        try{calculation=ArcMathQr.payload(mode,expr.toString(),output);}catch(RuntimeException bad){
            skin.showInfo("CW • QR",bad.getMessage());return;
        }
        String text=expr.length()==0&&output.isEmpty()?ArcMathQr.OFFICIAL_CW_MANUAL:calculation;
        showArcMathQr("fx-991CW • QR",text,cwQrVersion,false);
    }
    private void advancedShareQr(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        if(enhancedGraph==null||enhancedGraph.formulas().isEmpty()){
            advancedShareQrExpression(expr.toString());return;
        }
        java.util.List<String> formulas=enhancedGraph.formulas();
        String[] choices=new String[formulas.size()];
        for(int i=0;i<choices.length;i++)choices[i]="f"+(i+1)+"(x) = "+formulas.get(i);
        new AlertDialog.Builder(this).setTitle("ADVANCED • SELECT GRAPH TO SHARE")
            .setItems(choices,(dialog,index)->advancedShareQrExpression(formulas.get(index)))
            .setNegativeButton("Cancel",null).show();
    }
    private void advancedShareQrExpression(String source){
        try{
            String text=AdvancedQrTransfer.encode(source,angle);
            showArcMathQr("ADVANCED • PORTABLE GRAPH QR",text,11,false);
        }catch(IllegalArgumentException bad){skin.showInfo("ADVANCED QR",bad.getMessage());}
    }
    private void advancedImportGraphQr(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        android.content.ClipboardManager clipboard=(android.content.ClipboardManager)
            getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if(clipboard==null||!clipboard.hasPrimaryClip()){
            skin.showInfo("IMPORT GRAPH QR","Copy scanned ArcMath Graph QR text to the clipboard first.");return;
        }
        try{
            android.content.ClipData clip=clipboard.getPrimaryClip();
            if(clip==null||clip.getItemCount()==0)throw new IllegalArgumentException("Empty clipboard");
            CharSequence source=clip.getItemAt(0).coerceToText(this);
            AdvancedQrTransfer.Graph graph=AdvancedQrTransfer.decode(source==null?null:source.toString(),angle);
            new AlertDialog.Builder(this).setTitle("ADVANCED • IMPORT GRAPH")
                .setMessage("Add y = "+graph.function+"\nAngle: "+graph.angle+"\nThis will not change existing plots.")
                .setPositiveButton("Validate and add",(d,w)->{
                    try{
                        EnhancedGraphWorkspace candidate=enhancedGraph==null?
                            new EnhancedGraphWorkspace(angle,vars):
                            EnhancedGraphWorkspace.restoreState(enhancedGraph.saveState(),vars);
                        if(candidate.plotCount()>=EnhancedGraphWorkspace.MAX_CURVES)
                            throw new IllegalArgumentException("Ten-plot limit reached");
                        candidate.add(graph.function);
                        candidate.requireVisible(candidate.formulas().size()-1);
                        candidate.scene();
                        enhancedGraph=candidate;enhancedGraphSelected=candidate.formulas().size()-1;
                        advancedLinkedWorkbook().attachGraph(candidate);
                        refreshEnhancedGraph();saveAdvancedRecovery();
                    }catch(RuntimeException failure){skin.showInfo("IMPORT NOT APPLIED",failure.getMessage());}
                }).setNegativeButton("Cancel",null).show();
        }catch(RuntimeException bad){skin.showInfo("INVALID GRAPH QR",bad.getMessage());}
    }
    /** Experimental genuine-ClassWiz URL handoff, available only in Advanced.
     * Inspects a scanned URL before any explicit external-browser action.
     * It never claims to forge Casio payloads or act as an authenticity check. */
    private void advancedInspectCasioQr(){
        if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;
        String seed="";
        android.content.ClipboardManager clipboard=(android.content.ClipboardManager)
            getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if(clipboard!=null&&clipboard.hasPrimaryClip()){
            android.content.ClipData clip=clipboard.getPrimaryClip();
            if(clip!=null&&clip.getItemCount()>0){
                CharSequence data=clip.getItemAt(0).coerceToText(this);
                if(data!=null&&data.length()<=CasioClassWizLink.MAX_URL_LENGTH)seed=data.toString();
            }
        }
        final EditText entry=new EditText(this);
        entry.setText(seed);
        entry.setSingleLine(false);
        entry.setMinLines(3);
        entry.setHint("Paste the URL scanned from a genuine ClassWiz QR");
        new AlertDialog.Builder(this)
            .setTitle("ADVANCED • CLASSWIZ LINK INSPECTOR")
            .setMessage("Read-only interoperability test. Does not convert or generate proprietary Casio QR data.")
            .setView(entry)
            .setPositiveButton("Validate URL",(dialog,which)->{
                final CasioClassWizLink.Inspection report;
                try{report=CasioClassWizLink.inspect(entry.getText().toString());}
                catch(RuntimeException bad){skin.showInfo("CLASSWIZ URL NOT ACCEPTED",bad.getMessage());return;}
                new AlertDialog.Builder(this)
                    .setTitle("CLASSWIZ • CAPTURE INSPECTED")
                    .setMessage(report.summary()+"\n\nOnly open links you trust. Data will be sent to Casio by the browser.")
                    .setPositiveButton("Open official Casio link",(d,w)->{
                        try{startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(report.originalUrl)));}
                        catch(RuntimeException failure){skin.showInfo("BROWSER NOT AVAILABLE",failure.getMessage());}
                    })
                    .setNeutralButton("Copy captured URL",(d,w)->advancedCopy("Captured ClassWiz URL",report.originalUrl))
                    .setNegativeButton("Cancel",null).show();
            })
            .setNegativeButton("Cancel",null).show();
    }

    private void showArcMathQr(String title,String text,int version,boolean officialGuide){
        final ArcMathQr.Symbol qr;
        try{qr=ArcMathQr.encode(text,version);}catch(RuntimeException bad){
            skin.showInfo("QR CODE",bad.getMessage()+"\nUse Version 11 in CW System Settings or shorten the expression.");
            return;
        }
        int dp=Math.max(1,Math.round(getResources().getDisplayMetrics().density));
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(12*dp,8*dp,12*dp,8*dp);
        TextView label=new TextView(this);
        label.setText((officialGuide?"Official user-guide URL":"ArcMath plain-text QR")+
            " • Version "+version+" • Offline\n"+
            "This is a standard QR code, not a Casio ClassPad QR payload.");
        body.addView(label);
        ArcMathQrView pixels=new ArcMathQrView(this,qr);
        body.addView(pixels,new LinearLayout.LayoutParams(-1,Math.max(235,295*dp)));
        TextView details=new TextView(this);details.setTextIsSelectable(true);
        details.setText(text);body.addView(details);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        new AlertDialog.Builder(this).setTitle(title)
            .setView(scroll)
            .setNeutralButton("Copy encoded text",(d,w)->advancedCopy("ArcMath QR data",text))
            .setPositiveButton("Official CW guide",(d,w)->showArcMathQr(
                "fx-991CW • OFFICIAL MANUAL",ArcMathQr.OFFICIAL_CW_MANUAL,11,true))
            .setNegativeButton("Close",null).show();
    }

    /** Optional local graph instead of the physical CW's online QR-based handoff. */
    private void plotFunction(){
        form(enhancedProfile?"ADVANCED • FUNCTION PLOT":"CW • Offline function plot",
            new String[]{"f(x) expression", "Minimum x", "Maximum x"},
                new String[]{fFunction,"-5","5"},v->{
                    GraphMath.Series values=GraphMath.sample(v[0],numeric(v[1]),numeric(v[2]),angle,vars,201);
                    skin.showGraph(v[0],values.x,values.y,values.minY,values.maxY);
                    return "f(x) = "+v[0]+"\nX range ["+number(values.minX)+", "+number(values.maxX)+"]\n"
                            +"Y range ["+number(values.minY)+", "+number(values.maxY)+"]\n"
                            +"View graph on LCD; BACK closes graph.";
                });
    }
    /** Real CW FORMAT entries depend on the completed result, not the mode heading. */
    private void formatMenu(){
        if(!cwProfile||!formatResultReady||error)return;
        final int[] actions=CwFormatMenu.actions(last,mode);
        if(actions.length==0)return;
        showKeyMenu("FORMAT",CwFormatMenu.labels(actions),choice->{
            try{
                String original=cwFormatConverted?cwFormatOriginalOutput:output;
                switch(actions[choice]){
                    case CwFormatMenu.STANDARD:
                        if(Math.abs(last.im)<1e-10)showFractionResult(false);
                        else setAnswer(display.complex(last));break;
                    case CwFormatMenu.DECIMAL:setAnswer(display.complex(last));break;
                    case CwFormatMenu.PRIME_FACTOR:
                        setAnswer(CWMath.primeFactorization((long)last.re));break;
                    case CwFormatMenu.RECTANGULAR:setAnswer(display.complex(last));break;
                    case CwFormatMenu.POLAR:
                        double a=angle==Expression.Angle.DEG?Math.toDegrees(last.arg()):
                                angle==Expression.Angle.GRAD?last.arg()*200/Math.PI:last.arg();
                        setAnswer(number(last.abs())+"∠"+number(a));break;
                    case CwFormatMenu.IMPROPER:showFractionResult(false);break;
                    case CwFormatMenu.MIXED:showFractionResult(true);break;
                    case CwFormatMenu.ENGINEERING:showEngineering();break;
                    case CwFormatMenu.SEXAGESIMAL:displaySexagesimalResult();break;
                    default:break;
                }
                if(original!=null){cwFormatOriginalOutput=original;cwFormatConverted=true;}
            }catch(Exception ex){error(ex);}
        });
    }
    private void showFractionResult(boolean mixed){
        if(Math.abs(last.im)>1e-10)throw new IllegalArgumentException("Fraction conversion requires a real result");
        setAnswer(FractionMath.format(last.re,mixed,display.format(last.re)));
    }
    private void displaySexagesimalResult(){
        if(Math.abs(last.im)>1e-10)throw new IllegalArgumentException("Sexagesimal conversion needs a real result");
        setAnswer(PhysicalSexagesimalDisplay.format(last.re));
    }

    private static final String[] CW_VARIABLES={"A","B","C","D","E","F","x","y","z"};
    private static final String[] ES_VARIABLES={"A","B","C","D","E","F","X","Y","M"};
    private void variablesMenu(){
        if(!cwProfile){recall();return;}
        String[] values=new String[CW_VARIABLES.length];
        for(int i=0;i<values.length;i++){
            Complex v=vars.get(CW_VARIABLES[i].toLowerCase(Locale.US));
            values[i]=v==null?"0":display.complex(v);
        }
        skin.showVariableList(CW_VARIABLES,values);
    }
    private void handleVariableKey(String key){
        switch(key){
            case "HOME":skin.closeVariableList();cwHome();return;
            case "VARIABLE":case "BACK":case "AC":skin.closeVariableList();if(activeForm!=null)refreshEntry();return;
            case "UP":case "DOWN":case "LEFT":case "RIGHT":skin.variableMove(key);return;
            case "EXE":case "OK":case "VARIABLE_PICK":variableActions(skin.selectedVariable());return;
            default:return;
        }
    }
    private void variableActions(String label){
        String id=label.toLowerCase(Locale.US);
        skin.closeVariableList();
        String[] opts={"Insert "+label+" into expression","Store Ans in "+label,"Edit "+label+" value","Clear "+label,
                "Store selected STAT cell in "+label};
        showKeyMenu("VARIABLE • "+label,opts,i->{
            if(i==0){
                if(activeGrid!=null){activeGrid.editor.insert(id);skin.showGrid(activeGrid.title,activeGrid.editor);}
                else if(activeForm!=null)formInsert(id);
                else if(statTable!=null&&skin.isStatisticsOpen()){
                    if(!statTyping){statDraft="";statTyping=true;}
                    statDraft+=id;updateStatEditor();
                }else insert(id);
                return;
            }
            if(i==1){vars.put(id,last);store();setAnswer(label+" = "+display.complex(last));if(activeForm!=null)refreshEntry();return;}
            if(i==2){form("Set variable "+label,new String[]{"Value of "+label},
                    new String[]{display.complex(vars.get(id))},v->{Complex z=Expression.eval(v[0],angle,vars);
                        vars.put(id,z);store();return label+" = "+display.complex(z);});return;}
            if(i==3){vars.put(id,Complex.ZERO);store();setAnswer(label+" = 0");if(activeForm!=null)refreshEntry();return;}
            if(statTable==null||!skin.isStatisticsOpen()){setAnswer("Open a STAT table first");return;}
            try{
                Double value=statTable.value(statTable.row(),statTable.col());
                if(value==null){if(statTable.frequency&&statTable.col()==statTable.columns()-1)value=1.0;
                    else throw new IllegalArgumentException("Selected STAT cell is blank");}
                vars.put(id,Complex.real(value));store();setAnswer(label+" = "+number(value));
            }catch(Exception ex){error(ex);}
        });
    }
    /** The CW FUNCTION key has four core choices, not a general function library. */
    private void functionMemory(){
        if(!CatalogModel.functionAllowed(mode)){
            setAnswer("FUNCTION is unavailable in this CW app");return;
        }
        if(activeForm!=null && activeForm.title.equals("Define f(x)")){
            showCatalogNode(CatalogModel.functionInsideDefinition(true));return;
        }
        if(activeForm!=null && activeForm.title.equals("Define g(x)")){
            showCatalogNode(CatalogModel.functionInsideDefinition(false));return;
        }
        showCatalogNode(CatalogModel.functions());
    }
    private Map<String,String> functionDefinitions(){
        Map<String,String> d=new HashMap<>();
        if(fFunction!=null&&!fFunction.trim().isEmpty())d.put("f",fFunction);
        if(gFunction!=null&&!gFunction.trim().isEmpty())d.put("g",gFunction);
        return d;
    }
    private void defineFunction(boolean f){
        form("Define "+(f?"f(x)":"g(x)"),new String[]{"Expression containing x"},
                new String[]{f?fFunction:gFunction},v->{
                    Map<String,String> definitions=functionDefinitions();
                    definitions.put(f?"f":"g",v[0]);
                    Map<String,Complex> test=new HashMap<>(vars);test.put("x",Complex.real(1));
                    Expression.eval(v[0],angle,test,definitions);
                    if(f)fFunction=v[0];else gFunction=v[0];
                    getPreferences(0).edit().putString(f?"fFunction":"gFunction",v[0]).apply();
                    // The original CW recomputes table values on direct function
                    // changes, but leaves other retained/composite dependencies
                    // to the explicit TOOLS > Recalculate operation.
                    if(cwProfile&&mode.equals("TABLE")&&activeNumberTable!=null&&
                            !(f?gFunction:fFunction).matches("(?is).*\\b"+(f?"f":"g")+"\\s*\\(.*"))
                        recalculateTableCells();
                    return (f?"f(x)":"g(x)")+" = "+v[0];
                });
    }
    private void primeFactor(){
        form("Prime factorization",new String[]{"Integer n (2 to 10^12)"},new String[]{Math.abs(last.im)<1e-9?String.format(Locale.US,"%.0f",last.re):"360"},v->{
            return v[0]+" = "+CWMath.primeFactorization(Long.parseLong(v[0]));
        });
    }
    /** The CW Ratio app uses the same EXE-driven coefficient editor as its
     * physical counterpart, with three initial 1 values (not a text form).
     * The original ES has no Ratio app. */
    private void ratio(){
        showKeyMenu("RATIO",new String[]{"A:B=X:D","A:B=C:X"},this::ratioCoefficients);
    }
    private void ratioCoefficients(int type){
        cwRatioType=type;
        CalculatorGrid coefficients=new CalculatorGrid(1,"A","B",type==0?"D":"C");
        coefficients.fillAll("1");
        showGrid("RATIO • COEFFICIENTS",coefficients,values->{
            double answer=CWMath.ratio(values[0][0],values[0][1],values[0][2],type==0);
            String shown=number(answer);
            if(naturalOutput)shown=CwCoefficientScreen.exactRatio(
                    coefficients.text(0,0),coefficients.text(0,1),coefficients.text(0,2),
                    type==0,fractionMixedPref,shown);
            return new String[]{"X = "+shown};
        },false);
    }
    /** Physical CW Inequality workflow: degree -> inequality sign ->
     * coefficient grid -> result. The offline number-line is an extra tool,
     * not shown as if it were a built-in physical CW result. */
    private void inequality(){
        showKeyMenu("INEQUALITY • DEGREE",new String[]{"ax²+bx+c","ax³+bx²+cx+d", "ax⁴+bx³+cx²+dx+e"},
            degreeIndex->inequalityTypeMenu(degreeIndex+2));
    }
    private void inequalityTypeMenu(int degree){
        cwInequalityDegree=degree;
        final String[] signs={">","<","≥","≤"};
        final String[] operators={">","<",">=","<="};
        String polynomial=degree==2?"ax²+bx+c":degree==3?"ax³+bx²+cx+d":"ax⁴+bx³+cx²+dx+e";
        String[] items=new String[4];
        for(int i=0;i<4;i++)items[i]=polynomial+signs[i]+"0";
        showKeyMenu("INEQUALITY • TYPE",items,signIndex->{
            cwInequalitySignIndex=signIndex;
            String[] heading=new String[degree+1];
            for(int i=0;i<=degree;i++)heading[i]=Character.toString((char)('a'+i));
            CalculatorGrid grid=new CalculatorGrid(1,heading);
            showGrid("INEQUALITY • COEFFICIENT "+signs[signIndex]+"0",grid,values->
                new String[]{CWMath.inequality(values[0].clone(),operators[signIndex])},false);
        });
    }
    /** CW Distribution: seven official types, and the physical List/Variable
     * branch for binomial and Poisson (Normal always uses Variable). */
    private void distribution(){
        showKeyMenu("DISTRIBUTION",CwDistributionMenu.OPTIONS,selection->{
            final int kind=CwDistributionMenu.internalKind(selection);
            if(CwDistributionMenu.isNormal(selection)){distributionVariable(kind);return;}
            showKeyMenu(CwDistributionMenu.OPTIONS[selection],new String[]{"List","Variable"},method->{
                if(method==0){
                    activeDistribution=new DistributionList(CwDistributionMenu.listKind(selection));
                    skin.showDistribution(activeDistribution);
                }else distributionVariable(kind);
            });
        });
    }
    /** An executed Variable calculation sets Ans, matching the physical CW. */
    private String distributionAnswer(double value){
        if(!Double.isFinite(value))throw new IllegalArgumentException("Distribution calculation out of range");
        accept(Complex.real(value));
        skin.showResultPages("DISTRIBUTION • RESULT",new String[]{
            (cwDistributionResultKind==2?"xInv = ":"P = ")+number(value)});
        // The Variable path has a separate result screen, and EXE/BACK
        // returns to the retained parameter editor.
        return null;
    }
    private final Map<String,String> distributionParametersMemory=new HashMap<>();
    private String[] distributionDefaults(String[] names,String[] defaults){
        String[] values=defaults.clone();
        for(int i=0;i<names.length;i++){
            String remembered=distributionParametersMemory.get(names[i]);
            if(remembered!=null)values[i]=remembered;
        }
        return values;
    }
    private String rememberDistribution(String[] names,String[] values,double answer){
        String formatted=distributionAnswer(answer);
        for(int i=0;i<names.length;i++)distributionParametersMemory.put(names[i],values[i]);
        return formatted;
    }
    /** The parameter LCD accepts equivalent numeric integer expressions
     * (5, 5.0, 2+3), but never truncates a fractional x or N. */
    private int distributionInteger(String raw,String name){
        double value=numeric(raw);
        if(!Double.isFinite(value)||value<0||value>10000||value!=Math.rint(value))
            throw new IllegalArgumentException(name+" must be a whole number from 0 to 10000");
        return (int)value;
    }
    private void distributionVariable(int kind){
        cwDistributionResultKind=kind;
        final String[] labels={"Normal PD","Normal CD","Inverse Normal","Binomial PD","Binomial CD","Poisson PD","Poisson CD"};
        if(kind==0){
            String[] names={"x","μ","σ"};
            distributionVariableForm(labels[kind],names,distributionDefaults(names,new String[]{"0","0","1"}),v->
                rememberDistribution(names,v,CWMath.normalPdf(numeric(v[0]),numeric(v[1]),numeric(v[2]))));
        }else if(kind==1){
            String[] names={"Lower","Upper","μ","σ"};
            distributionVariableForm(labels[kind],names,distributionDefaults(names,new String[]{"-1.96","1.96","0","1"}),v->
                rememberDistribution(names,v,CWMath.normalCdf(numeric(v[0]),numeric(v[1]),numeric(v[2]),numeric(v[3]))));
        }else if(kind==2){
            String[] names={"Area","μ","σ"};
            distributionVariableForm(labels[kind],names,distributionDefaults(names,new String[]{"0.975","0","1"}),v->
                rememberDistribution(names,v,CWMath.inverseNormal(numeric(v[0]),numeric(v[1]),numeric(v[2]))));
        }else if(kind==3||kind==4){
            String[] names={"x","N","p"};
            distributionVariableForm(labels[kind],names,distributionDefaults(names,new String[]{"2","5","0.5"}),v->
                rememberDistribution(names,v,kind==3?
                    ProbabilityMath.binomial(distributionInteger(v[1],"N"),distributionInteger(v[0],"x"),numeric(v[2])):
                    ProbabilityMath.binomialCdf(distributionInteger(v[1],"N"),distributionInteger(v[0],"x"),numeric(v[2]))));
        }else{
            String[] names={"x","λ"};
            distributionVariableForm(labels[kind],names,distributionDefaults(names,new String[]{"2","3"}),v->
                rememberDistribution(names,v,kind==5?
                    ProbabilityMath.poisson(distributionInteger(v[0],"x"),numeric(v[1])):
                    ProbabilityMath.poissonCdf(distributionInteger(v[0],"x"),numeric(v[1]))));
        }
    }
    /** The CW Variable workflows use the same on-LCD parameter list as List.
     * Normal PD/CD/Inverse Normal and Binomial/Poisson Variable each end
     * with an Execute row, not a series of independent phone-style prompts.
     */
    private void distributionVariableForm(String title,String[] names,String[] defaults,FormAction callback){
        form(title,names,defaults,callback);
        activeForm.distributionListParameters=true;
        activeForm.distributionVariableParameters=true;
        activeForm.replaceInitialValue=true;
        refreshEntry();
    }
    /** The physical fx-991CW shows N, p and Execute on ONE screen after
     * List input, not the generic one-parameter-at-a-time form. The same
     * retained x table backs the parameter editor and the result list. */
    private void distributionListForm(String title,String[] names,String[] defaults,FormAction callback){
        form(title,names,defaults,callback);
        activeForm.distributionListParameters=true;
        activeForm.replaceInitialValue=true;
        refreshEntry();
    }
    private void distributionParameters(){
        final DistributionList table=activeDistribution;
        if(table==null)return;
        if(table.binomial())distributionListForm(table.kind==DistributionList.Kind.BINOMIAL_PD?"Binomial PD":"Binomial CD",new String[]{"N","p"},
                distributionDefaults(new String[]{"N","p"},
                    new String[]{Integer.toString(table.trials()),number(table.successProbability())}),v->{
                    table.calculateBinomial(distributionInteger(v[0],"N"),numeric(v[1]),display);
                    distributionParametersMemory.put("N",v[0]);
                    distributionParametersMemory.put("p",v[1]);
                    skin.showDistribution(table);return null;
                });
        else distributionListForm(table.kind==DistributionList.Kind.POISSON_PD?"Poisson PD":"Poisson CD",new String[]{"λ"},
                distributionDefaults(new String[]{"λ"},new String[]{number(table.mean())}),v->{
                    table.calculatePoisson(numeric(v[0]),display);
                    distributionParametersMemory.put("λ",v[0]);
                    skin.showDistribution(table);return null;
                });
    }
    /** Real CW: TOOLS > Edit > Insert Row / Delete All. DEL deletes a
     * selected row directly; calculation parameters are opened with EXE.
     * Keep these distinct rather than exposing extra commands on TOOLS. */
    private void distributionTools(){
        showKeyMenu("DISTRIBUTION • TOOLS",new String[]{"Edit"},
            new boolean[]{true},index->showKeyMenu("DISTRIBUTION • Edit",
                new String[]{"Insert Row","Delete All"},choice->{
                    if(activeDistribution==null)return;
                    try{
                        if(choice==0)activeDistribution.insertRow();
                        else activeDistribution.deleteAll();
                        skin.showDistribution(activeDistribution);
                    }catch(Exception ex){error(ex);}
                }));
    }
    /** A CATALOG entry marked "A=" and its Store command act on the
     * *currently highlighted* table cell; the same workflow is available
     * in Statistics and Distribution. Capturing the cell only when Store
     * executes prevents an unrelated Ans value from being saved. */
    private interface CwCellValue { double read(); }
    private void cwCellValueStoreCatalog(String app,CwCellValue source){
        cwCellValueStoreCatalog(app,source,null);
    }
    private void cwCellValueStoreCatalog(String app,CwCellValue source,Runnable onStored){
        String[] options=new String[CW_VARIABLES.length];
        for(int i=0;i<options.length;i++)options[i]=CW_VARIABLES[i]+"=";
        boolean[] children=new boolean[options.length];
        java.util.Arrays.fill(children,true);
        showKeyMenu(app+" • CATALOG",options,children,selected->{
            final String variable=CW_VARIABLES[selected];
            showKeyMenu(variable+"=",new String[]{"Store"},choice->{
                try{
                    double value=source.read();
                    if(!Double.isFinite(value))throw new IllegalArgumentException("Cannot store nonfinite cell value");
                    vars.put(variable.toLowerCase(java.util.Locale.US),Complex.real(value));
                    store();
                    setAnswer(variable+" = "+number(value));
                    if(onStored!=null)onStored.run();
                    if("STATISTICS".equals(app))updateStatEditor();
                    else if(activeDistribution!=null)skin.refreshDistribution();
                }catch(RuntimeException ex){error(ex);}
            });
        });
    }
    private void handleDistributionKey(String key){
        if(activeDistribution==null){skin.closeDistribution();return;}
        try{
            if(key.startsWith("DIST_PICK:")){
                String target=key.substring(10);
                String[] parts=target.split(":");
                activeDistribution.select(Integer.parseInt(parts[0]));
                if(parts.length>1)activeDistribution.selectColumn(Integer.parseInt(parts[1]));
                skin.refreshDistribution();return;
            }
            switch(key){
                case "UP":case "DOWN":case "LEFT":case "RIGHT":activeDistribution.move(key);skin.refreshDistribution();return;
                case "EXE":case "=":case "OK":
                    if(activeDistribution.calculated())distributionParameters();
                    else if(activeDistribution.exe())skin.refreshDistribution();
                    else distributionParameters();
                    return;
                case "DEL":
                    if(activeDistribution.typing())activeDistribution.backspace();
                    else activeDistribution.deleteRow();
                    skin.refreshDistribution();return;
                case "TOOLS":distributionTools();return;
                case "CATALOG":
                    // Context-sensitive CATALOG stores the highlighted x value,
                    // rather than inserting ordinary expression functions.
                    activeDistribution.commit();
                    cwCellValueStoreCatalog("DISTRIBUTION",()->activeDistribution.selectedNumericValue());return;
                case "HOME":skin.closeDistribution();activeDistribution=null;cwHome();return;
                case "BACK":case "AC":
                    skin.closeDistribution();activeDistribution=null;distribution();return;
                case "SHIFT":shift=!shift;alpha=false;refresh();return;
                case "(-)":case "−":activeDistribution.insert("-");skin.refreshDistribution();return;
                default:
                    if(key.length()==1&&Character.isDigit(key.charAt(0)))activeDistribution.insert(key);
                    skin.refreshDistribution();return;
            }
        }catch(Exception ex){error(ex);skin.refreshDistribution();}
    }
    /** Spreadsheet uses the calculator's own LCD grid and navigation pad. */
    private void openSheet(){
        cancelSheetPaste();skin.showSheet();refreshSheetPreview();
        setAnswer("SPREADSHEET • arrows to move, EXE to edit, TOOLS for options");
    }
    /** COPY / CUT are keypad paste-standby modes, not source/destination forms. */
    private void beginSheetPaste(boolean cut){
        String selected=skin.selectedCell();
        if(sheet.get(selected).isEmpty()){
            setAnswer("Select a nonempty source cell");return;
        }
        sheetPasteFrom=selected;sheetPasteCut=cut;
        skin.setSheetPastePrompt((cut?"Cut":"Copy")+" "+selected+" • EXE paste");
        refreshSheetPreview();
    }
    private void cancelSheetPaste(){
        sheetPasteFrom="";sheetPasteCut=false;
        if(skin!=null)skin.setSheetPastePrompt("");
    }
    private void pasteSelectedSheetCell(){
        String destination=skin.selectedCell();
        try{
            if(sheetPasteCut){
                sheet.cut(sheetPasteFrom,destination);
                cancelSheetPaste();
            }else sheet.copy(sheetPasteFrom,destination);
            skin.sheetMove("DOWN"); // CW copy paste advances to the next row.
            refreshSheetPreview();
        }catch(Exception ex){error(ex);refreshSheetPreview();}
    }
    private void beginSheetCellEntry(String initial){
        final String address=skin.selectedCell();
        form("SPREADSHEET • "+address,new String[]{"Value / formula"},new String[]{initial},v->{
            sheet.put(address,v[0]);
            skin.sheetMove("DOWN");refreshSheetPreview();
            return null;
        });
    }
    private void refreshSheetPreview(){
        if(!skin.isSheetOpen())return;
        String focus=skin.selectedCell();
        String formula=sheet.get(focus);
        if(sheetShowFormula)skin.setSelectedSheetContents(formula);
        else{
            try{skin.setSelectedSheetContents(formula.isEmpty()?"":number(sheet.displayed(focus)));}
            catch(RuntimeException error){skin.setSelectedSheetContents("ERROR");}
        }
        int first=skin.firstSheetRow();int rows=skin.visibleSheetRows();String[][] values=new String[rows][5];
        for(int r=0;r<rows;r++)for(int c=0;c<5;c++){
            String cell=""+(char)('A'+c)+(first+r+1);
            if(sheet.get(cell).isEmpty()){values[r][c]="·";continue;}
            try{values[r][c]=number(sheet.displayed(cell));}
            catch(Exception ex){values[r][c]="ERR";}
        }
        skin.setSheetView(values,first);
    }
    private void editSelectedSheetCell(){
        String address=skin.selectedCell();
        form("SPREADSHEET • "+address,new String[]{"Value or formula (begin with =); max 49 characters"},
            new String[]{sheet.get(address)},v->{
                sheet.put(address,v[0]);
                skin.sheetMove("DOWN");refreshSheetPreview();
                return null;
            });
    }
    /** Original CW Grab shows the actual sheet with Set:[OK] at the bottom.
     * Arrow keys or a grid tap choose a reference, BACK cancels without edits.
     * The suspended formula editor resumes with its caret unchanged.
     */
    private void spreadsheetGrab(){
        if(activeForm==null||!skin.isSheetOpen()){
            setAnswer("Edit a Spreadsheet cell to use Grab");return;
        }
        sheetGrabOrigin=skin.selectedCell();
        sheetGrabActive=true;
        skin.closeEntry();
        skin.setSheetPastePrompt("Set:[OK]");
        refreshSheetPreview();
    }
    private void finishSpreadsheetGrab(){
        sheetGrabActive=false;
        skin.setSheetPastePrompt("");
        if(!sheetGrabOrigin.isEmpty())skin.selectSheetCell(sheetGrabOrigin);
        sheetGrabOrigin="";
        if(activeForm!=null)refreshEntry();
        else refreshSheetPreview();
    }
    /** The Spreadsheet CATALOG changes with context: the selected cell
     * has an A= > Store path, while the cell editor has formula commands.
     */
    private void spreadsheetCellCatalog(){
        showKeyMenu("CATALOG",new String[]{"A="},top->{
            showKeyMenu("A=",new String[]{"Store"},option->{
                String[] targets={"A","B","C","D","E","F","x","y","z"};
                showKeyMenu("Store",targets,i->{
                    String address=skin.selectedCell();
                    try{
                        if(sheet.get(address).isEmpty())
                            throw new IllegalArgumentException("Select a populated Spreadsheet cell");
                        double value=sheet.displayed(address);
                        if(!Double.isFinite(value))
                            throw new IllegalArgumentException("Spreadsheet cell is not a real number");
                        vars.put(targets[i].toLowerCase(Locale.US),Complex.real(value));
                        store();refreshSheetPreview();
                    }catch(Exception ex){error(ex);}
                });
            });
        });
    }
    private void spreadsheet(){
        String[] ops={"Fill Formula","Fill Value","Edit Cell","Available Memory",
            "Copy & Paste","Cut & Paste","Delete All","Auto Calc",
            "Show Cell","Recalculate"};
        showKeyMenu("CW • SPREADSHEET • "+sheet.used()+" / 170 cells",ops,i->{
            switch(i){
                case 0:case 1:{final boolean asValue=i==1;
                    String startCell=skin.selectedCell();
                    form(asValue?"Fill Value":"Fill Formula",
                        new String[]{asValue?"Value":"Form","Range"},
                        new String[]{"",startCell+":"+startCell},v->{
                            String[] endpoints=v[1].trim().toUpperCase(Locale.US).split(":",-1);
                            if(endpoints.length!=2)throw new IllegalArgumentException("Range must be A1:B3");
                            if(asValue)sheet.fillValue(v[0],endpoints[0],endpoints[1]);
                            else sheet.fillFormula(v[0],endpoints[0],endpoints[1]);
                            refreshSheetPreview();return null;
                        });
                    activeForm.spreadsheetFillParameters=true;
                    activeForm.replaceInitialValue=true;
                    refreshEntry();break;}
                case 2:editSelectedSheetCell();break;
                case 3:skin.showInfo("AVAILABLE MEMORY", ""+sheet.availableMemory()+" bytes");break;
                case 4:beginSheetPaste(false);break;
                case 5:beginSheetPaste(true);break;
                case 6:showKeyMenu("Delete All?",new String[]{"Cancel","Delete All"},choice->{
                    if(choice==1){sheet.clear();refreshSheetPreview();}
                });break;
                case 7:showKeyMenu("Auto Calc",new String[]{"On","Off"},choice->{
                    sheet.setAutoCalc(choice==0);refreshSheetPreview();
                });break;
                case 8:showKeyMenu("Show Cell",new String[]{"Formula","Value"},choice->{
                    sheetShowFormula=choice==0;refreshSheetPreview();
                });break;
                case 9:sheet.recalculate();refreshSheetPreview();break;

            }
        });
    }
    /** Optional Spreadsheet tools do not occupy physical CW TOOLS rows. */
    private void arcMathSpreadsheetExtras(){
        showKeyMenu("ArcMath • SPREADSHEET EXTRAS",new String[]{
                "Copy/Fill from cell","Delete selected cell","Spreadsheet help"},i->{
            switch(i){
                case 0:showKeyMenu("COPY / FILL",new String[]{"Copy relative formula","Fill from cell"},choice->{
                    if(choice==0)form("Copy cell",new String[]{"Source","Destination"},new String[]{"B1","B2"},v->{
                        sheet.copy(v[0],v[1]);refreshSheetPreview();return "Copied to "+v[1];});
                    else form("Fill range",new String[]{"Source","Bottom-right"},new String[]{"B1","B5"},v->{
                        sheet.fill(v[0],v[1]);refreshSheetPreview();return "Filled "+v[0]+":"+v[1];});
                });break;
                case 1:sheet.put(skin.selectedCell(),"");refreshSheetPreview();break;
                default:skin.showInfo("SPREADSHEET GUIDE",
                    "A1–E45; 170 nonempty cells maximum.\n"
                    +"Value entry: numeric keypad opens an LCD editor.\n"
                    +"Formula: begin with =. Formula references support $A$1.\n"
                    +"Auto Calc Off: dependents update on Recalculate.\n"
                    +"Show Cell: Formula / Value. HOME clears cells.");break;
            }
        });
    }
    /** Original CW shows Result Type first, followed by Sum/Difference only
     * for a two-dice Relative Freq selection. BACK from the result returns
     * here without drawing another simulation or losing the trial data. */
    private void showMathBoxResultType(CWMath.Simulation simulation){
        showKeyMenu("CW • RESULT TYPE",new String[]{"List","Relative Freq"},which->{
            if(which==0){skin.showMathBox(simulation,MathBoxTable.View.LIST);return;}
            if(simulation.dice&&simulation.units==2){
                showKeyMenu("CW • RELATIVE FREQ",new String[]{"Sum","Difference"},choice->
                    skin.showMathBox(simulation,choice==0?
                        MathBoxTable.View.FREQUENCY_SUM:MathBoxTable.View.FREQUENCY_DIFF));
            }else skin.showMathBox(simulation,MathBoxTable.View.FREQUENCY_SUM);
        });
    }
    // Original fx-991CW Math Box contains exactly Dice Roll and Coin Toss.
    // ArcMath's separate Number Line and Circle extras must not appear in
    // this physical menu (they belong to newer CW variants).
    private boolean mathBoxDice=true;
    /** 0=Off; 1..3 are the physical #1/#2/#3 fixed-simulation modes. */
    private int mathBoxSameResult=0;
    private int mathBoxUnits=2,mathBoxAttempts=20;
    private void mathBox(){
        showKeyMenu("CW • MATH BOX",new String[]{"Dice Roll","Coin Toss"},i->{
            mathBoxDice=i==0;
            mathBoxUnits=2;mathBoxAttempts=20;mathBoxSameResult=0;
            mathBoxSettings();
        });
    }
    /** The original parameter list groups Dice/Coins, Attempts, Same Result
     * and Execute. Individual choices open their own physical submenus.
     * Fixed-seed options are repeatable within ArcMath. Casio's proprietary
     * #1/#2/#3 output sequences have not been established as identical.
     */
    private void mathBoxSettings(){
        String title=mathBoxDice?"Dice Roll":"Coin Toss";
        showKeyMenu(title,new String[]{
            (mathBoxDice?"Dice  ":"Coins  ")+mathBoxUnits,
            "Attempts  "+mathBoxAttempts,
            "Same Result  "+(mathBoxSameResult==0?"Off":"#"+mathBoxSameResult),
            "Execute"
        },new boolean[]{true,true,true,false},choice->{
            switch(choice){
                case 0:showKeyMenu(mathBoxDice?"Dice":"Coins",
                    new String[]{mathBoxDice?"1 Die":"1 Coin",mathBoxDice?"2 Dice":"2 Coins",
                        mathBoxDice?"3 Dice":"3 Coins"},i->{
                        mathBoxUnits=i+1;mathBoxSettings();
                    });break;
                case 1:form("MATH BOX • Attempts",new String[]{"Attempts (1–250)"},
                    new String[]{Integer.toString(mathBoxAttempts)},v->{
                        int count=Integer.parseInt(v[0]);
                        if(count<1||count>250)throw new IllegalArgumentException("Attempts must be from 1 to 250");
                        showKeyMenu("Attempts",new String[]{"Confirm"},i->{
                            mathBoxAttempts=count;mathBoxSettings();
                        });return null;
                    });break;
                case 2:showKeyMenu("Same Result",new String[]{"Off","#1","#2","#3"},i->{
                    mathBoxSameResult=i;mathBoxSettings();
                });break;
                default:
                    CWMath.Simulation result=CWMath.simulate(mathBoxDice,mathBoxUnits,
                        mathBoxAttempts,mathBoxSameResult==0?new Random():
                            new Random(0x991C001L+0x5DEECE66DL*mathBoxSameResult));
                    showMathBoxResultType(result);break;
            }
        });
    }
    private void modes(){
        String[] items={"1  COMP  •  Scientific", "2  CMPLX  •  Complex numbers", "3  STAT  •  Statistics", "4  BASE-N  •  Number bases",
                "5  EQN  •  Linear / Polynomial", "6  MATRIX  •  Matrices", "7  TABLE  •  f(x) table", "8  VECTOR  •  Vectors"};
        showKeyMenu("MODE — touch to select", items, which ->chooseMode(which));
    }
    /** The ES SHIFT-MODE menu and CW SETTINGS hierarchy are intentionally different. */
    private void setup(){if(cwProfile)cwSettings();else esSetup();}
    private void setAngle(Expression.Angle unit){
        angle=unit;sheet.setAngle(unit);store();setAnswer("Angle: "+unit);
    }
    private void beginEsMemory(String operation){
        pendingMemory=operation;shift=false;alpha=false;
        skin.setKeyPrompt(operation+"  A B C D E F X Y M");refresh();
    }
    private void beginEsNumberFormat(String operation){
        pendingNumberFormat=operation;
        skin.setKeyPrompt(operation.equals("NORM")?"NORM → 1 / 2":operation+" → digit 0–9");
    }
    private void finishEsFormat(int digit){
        String mode=pendingNumberFormat;
        if(mode.equals("NORM")&&digit!=1&&digit!=2)return;
        pendingNumberFormat="";skin.setKeyPrompt("");
        DisplayFormat.Mode fmt;
        int digits=digit;
        switch(mode){
            case "FIX":fmt=DisplayFormat.Mode.FIX;break;
            case "SCI":fmt=DisplayFormat.Mode.SCI;digits=digit==0?10:digit;break;
            case "NORM":fmt=digit==1?DisplayFormat.Mode.NORM1:DisplayFormat.Mode.NORM2;digits=4;break;
            default:return;
        }
        display.set(fmt,digits);
        getPreferences(0).edit().putString("formatMode",fmt.name()).putInt("formatDigits",digits).apply();
        setAnswer("Display: "+fmt+(mode.equals("NORM")?"":" "+digits));
    }
    /** Model-specific line output is exact but never drawn as a MathO stacked fraction.
     * DecimalO is separate: it must not emit an exact symbolic/fraction result. */
    private void restorePhysicalInputOutput(boolean migrateLegacySettings){
        if(calculatorProfile==CalculatorProfile.CW){
            int fallback=migrateLegacySettings?
                PhysicalInputOutput.legacyCw(naturalDisplay,naturalOutput):0;
            cwInputOutputChoice=PhysicalInputOutput.checkedCwChoice(
                getPreferences(0).getInt("cwInputOutputChoice",fallback));
            assignPhysicalInputOutput(PhysicalInputOutput.cw(cwInputOutputChoice));
        }else if(calculatorProfile==CalculatorProfile.ES){
            int fallback=migrateLegacySettings?
                PhysicalInputOutput.legacyEs(naturalDisplay,naturalOutput):0;
            esInputOutputChoice=PhysicalInputOutput.checkedEsChoice(
                getPreferences(0).getInt("esInputOutputChoice",fallback));
            assignPhysicalInputOutput(PhysicalInputOutput.es(esInputOutputChoice));
        }else if(calculatorProfile==CalculatorProfile.ENHANCED){
            advancedInputOutputChoice=PhysicalInputOutput.checkedCwChoice(
                getPreferences(0).getInt("advancedInputOutputChoice",0));
            assignPhysicalInputOutput(PhysicalInputOutput.cw(advancedInputOutputChoice));
        }else{
            linearOutput=false;
            skin.setNaturalDisplay(naturalDisplay);
            skin.setNaturalOutput(naturalOutput);
        }
    }
    private void assignPhysicalInputOutput(PhysicalInputOutput.Choice option){
        naturalDisplay=option.naturalInput;
        naturalOutput=option.exactOutput;
        linearOutput=option.linearOutput;
        if(naturalDisplay)overwrite=false;
        pendingNaturalIns=false;
        skin.setNaturalDisplay(naturalDisplay);
        skin.setNaturalOutput(option.stackedMathOutput());
    }
    private void selectPhysicalInputOutput(PhysicalInputOutput.Choice option){
        boolean changed=naturalDisplay!=option.naturalInput||naturalOutput!=option.exactOutput||
            linearOutput!=option.linearOutput;
        if(cwProfile&&changed){
            // Table data and function definitions are invalidated on every
            // input/output transition, including MathO <-> DecimalO and
            // LineO <-> DecimalO. Preserve Table Range and Table Type.
            if("TABLE".equals(mode)){tableDeleteAll();clearFunctionDefinitions();}
            else if(naturalDisplay!=option.naturalInput)clearFunctionDefinitions();
        }
        assignPhysicalInputOutput(option);
        getPreferences(0).edit().putBoolean("naturalDisplay",naturalDisplay)
            .putBoolean("naturalOutput",naturalOutput).apply();
        setAnswer(option.label+" selected");
    }
    private void selectCwInputOutput(int index){
        int chosen=PhysicalInputOutput.checkedCwChoice(index);
        if(enhancedProfile){
            advancedInputOutputChoice=chosen;
            selectPhysicalInputOutput(PhysicalInputOutput.cw(chosen));
            getPreferences(0).edit().putInt("advancedInputOutputChoice",chosen).apply();
        }else{
            cwInputOutputChoice=chosen;
            selectPhysicalInputOutput(PhysicalInputOutput.cw(chosen));
            getPreferences(0).edit().putInt("cwInputOutputChoice",chosen).apply();
        }
    }
    private void selectEsInputOutput(int index){
        esInputOutputChoice=PhysicalInputOutput.checkedEsChoice(index);
        selectPhysicalInputOutput(PhysicalInputOutput.es(esInputOutputChoice));
        getPreferences(0).edit().putInt("esInputOutputChoice",esInputOutputChoice).apply();
    }
    /** Physical first-page numbers: 1 MthIO, 2 LineIO, 3 Deg, 4 Rad, 5 Gra,
     * 6 Fix, 7 Sci, 8 Norm. Extra app controls are labelled as extensions. */
    private void esSetup(){
        String[] opts={"MthIO (MathO / LineO)","LineIO","Deg","Rad","Gra",
                "Fix (next digit)","Sci (next digit)","Norm (1 or 2)"};
        showKeyMenu("ES • SHIFT MODE SETUP",opts,i->{
            switch(i){
                case 0:showKeyMenu("ES • MthIO",new String[]{"MathO (limited natural display)","LineO"},j->selectEsInputOutput(j));break;
                case 1:selectEsInputOutput(2);break;
                case 2:setAngle(Expression.Angle.DEG);break;
                case 3:setAngle(Expression.Angle.RAD);break;
                case 4:setAngle(Expression.Angle.GRAD);break;
                case 5:beginEsNumberFormat("FIX");break;
                case 6:beginEsNumberFormat("SCI");break;
                case 7:beginEsNumberFormat("NORM");break;
            }
        });
    }
    /** Original fx-991ES (non-PLUS) second SETUP page from its user manual.
     * Entries 1-6 are the original ab/c, d/c, CMPLX, STAT, Disp, CONT.
     * App-level haptics, mode switching and extra equations are kept away
     * from this physical menu. */
    private void esSetupSecondPage(){
        showKeyMenu("ES • SETUP PAGE 2",new String[]{
                "ab/c • Mixed Fraction", "d/c • Improper Fraction",
                "CMPLX • Result", "STAT • Frequency", "Disp • Decimal Point",
                "CONT • Contrast"},i->{
            switch(i){
                case 0:setFractionResultPreference(true);break;
                case 1:setFractionResultPreference(false);break;
                case 2:showKeyMenu("ES • CMPLX FORMAT",new String[]{"a+bi","r∠θ"},j->{
                    complexPolar=j==1;
                    getPreferences(0).edit().putBoolean("complexPolar",complexPolar).apply();
                    setAnswer("CMPLX result "+(complexPolar?"r∠θ":"a+bi"));
                });break;
                case 3:showKeyMenu("ES • STAT FORMAT",new String[]{"On","Off"},j->{
                    statFrequencyDefault=j==0;
                    getPreferences(0).edit().putBoolean("statFrequencyDefault",statFrequencyDefault).apply();
                    if(statTable!=null)startStatisticsEditor(statTable.paired,statFrequencyDefault,selectedStatRegression);
                    else setAnswer("STAT Freq "+(statFrequencyDefault?"ON":"OFF"));
                });break;
                case 4:showKeyMenu("ES • DISP",new String[]{"Dot (.)","Comma (,)"},j->{
                    display.setDecimalComma(j==1);
                    getPreferences(0).edit().putBoolean("decimalComma",j==1).apply();
                    setAnswer("Decimal point "+(j==0?"Dot":"Comma"));
                });break;
                case 5:contrastMenu();break;
                default:throw new IllegalArgumentException("ES SETUP item");
            }
        });
    }
    private void esMoreSettings(){
        String[] opts={"STAT Freq On/Off","Fraction Result (ab/c / d/c)","Key vibration","Key sound","Reset memory",
                "Change calculator mode","User guide","Function audit","Accessible native keys","Extended equations (Advanced only)","ArcMath Studio display & controls"};
        showKeyMenu("Advanced • legacy preferences",opts,i->{
            switch(i){
                case 0:statsFrequencyPreference();break;
                case 1:showKeyMenu("ES • Fraction Result",new String[]{"ab/c (Mixed)","d/c (Improper)"},
                        j->setFractionResultPreference(j==0));break;
                case 2:toggleVibration();break;
                case 3:toggleKeySound();break;
                case 4:resetMemory();break;
                case 5:selectStyle();break;
                case 6:help("guide.html");break;
                case 7:help("audit.html");break;
                case 8:accessibleKeypad();break;
                case 9:extraEquationMenu();break;
                case 10:arcMathDisplaySettings();break;
            }
        });
    }
    private void cwSettings(){
        showKeyMenu("CW • SETTINGS",PhysicalMenus.CW_SETTINGS,i->{
            switch(i){
                case 0:cwCalcSettings();break;
                case 1:cwSystemSettings();break;
                case 2:cwResetSettings();break;
                case 3:skin.showInfo("CW • GET STARTED","HOME → choose calculator app → EXE.\nCATALOG: insert math symbols.\nVARIABLE: list of nine registers.\nTOOLS: app-specific operations.");break;
            }
        });
    }
    /** Original 991CW category order, excluding the QR setting by request.
     * ArcMath-specific customization lives below System Settings. */
    private void cwCalcSettings(){
        String[] opts=PhysicalMenus.CW_CALC;
        showKeyMenu("CW • Calc Settings",opts,i->{
            switch(i){
                case 0:showKeyMenu("CW • Input/Output",PhysicalMenus.CW_IO,
                        this::selectCwInputOutput);break;
                case 1:showKeyMenu("CW • Angle Unit",new String[]{"Degree","Radian","Gradian"},
                        j->setAngle(new Expression.Angle[]{Expression.Angle.DEG,Expression.Angle.RAD,Expression.Angle.GRAD}[j]));break;
                case 2:cwNumberFormatMenu();break;
                case 3:showKeyMenu("CW • Engineer Symbol",new String[]{"On (approx)","Off"},j->{
                    engineerSymbolEnabled=j==0;
                    getPreferences(0).edit().putBoolean("engineerSymbolEnabled",engineerSymbolEnabled).apply();
                    setAnswer("Engineer Symbol "+(engineerSymbolEnabled?"On (approx)":"Off"));});break;
                case 4:showKeyMenu("CW • Fraction Result",new String[]{"Mixed Fraction","Improp Fraction"},
                        j->setFractionResultPreference(j==0));break;
                case 5:showKeyMenu("CW • Complex Result",new String[]{"a+bi","r∠θ"},j->{
                    complexPolar=j==1;
                    getPreferences(0).edit().putBoolean("complexPolar",complexPolar).apply();
                    setAnswer("Complex Result "+(complexPolar?"r∠θ":"a+bi"));
                });break;
                case 6:showKeyMenu("CW • Decimal Mark",new String[]{"Dot","Comma"},j->{
                    display.setDecimalComma(j==1);
                    getPreferences(0).edit().putBoolean("decimalComma",j==1).apply();
                    setAnswer("Decimal Mark "+(j==0?"Dot":"Comma"));
                });break;
                case 7:showKeyMenu("CW • Digit Separator",new String[]{"On","Off"},j->{
                    display.setDigitSeparator(j==0);
                    getPreferences(0).edit().putBoolean("digitSeparator",j==0).apply();
                    setAnswer("Digit Separator " +(j==0?"On":"Off"));
                });break;
            }
        });
    }
    /** CW uses selectable setting pages, not the ES digit-entry SETUP prompt. */
    private void cwNumberFormatMenu(){
        showKeyMenu("CW • Number Format",PhysicalMenus.CW_NUMBER_FORMAT,i->{
            if(i==0){
                String[] opts=new String[10];for(int j=0;j<10;j++)opts[j]=Integer.toString(j);
                showKeyMenu("CW • Fix",opts,j->applyCWNumberFormat(DisplayFormat.Mode.FIX,j));
            }else if(i==1){
                String[] opts=new String[10];for(int j=0;j<10;j++)opts[j]=Integer.toString(j+1);
                showKeyMenu("CW • Sci",opts,j->applyCWNumberFormat(DisplayFormat.Mode.SCI,j+1));
            }else showKeyMenu("CW • Norm",new String[]{"Norm 1","Norm 2"},
                j->applyCWNumberFormat(j==0?DisplayFormat.Mode.NORM1:DisplayFormat.Mode.NORM2,4));
        });
    }
    private void applyCWNumberFormat(DisplayFormat.Mode mode,int digits){
        display.set(mode,digits);
        getPreferences(0).edit().putString("formatMode",mode.name()).putInt("formatDigits",digits).apply();
        setAnswer("Number Format: "+mode+((mode==DisplayFormat.Mode.FIX||mode==DisplayFormat.Mode.SCI)?" "+digits:""));
    }
    private void cwSystemSettings(){
        String[] opts=PhysicalMenus.CW_SYSTEM;
        showKeyMenu("CW • System Settings",opts,i->{
            switch(i){
                case 0:contrastMenu();break;
                case 1:autoPowerOffMenu();break;
                case 2:showKeyMenu("CW • MultiLine Font",new String[]{"Normal Font","Small Font"},j->{
                    smallLineFont=j==1;
                    skin.setSmallLineFont(smallLineFont);
                    getPreferences(0).edit().putBoolean("smallLineFont",smallLineFont).apply();
                    setAnswer("Line font "+(j==0?"Normal":"Small"));
                });break;
                case 3:showKeyMenu("CW • QR Code",new String[]{"Version 3","Version 11"},j->{
                    cwQrVersion=j==0?3:11;
                    getPreferences(0).edit().putInt("cwQrVersion",cwQrVersion).apply();
                    // Setting selection returns to System Settings, retaining the current expression.
                });break;
            }
        });
    }
    private void cwResetSettings(){
        showKeyMenu("CW • Reset",PhysicalMenus.CW_RESET,i->{
            switch(i){
                case 0:confirmCWReset(false,false);break;
                case 1:confirmCWReset(true,false);break;
                case 2:confirmCWReset(true,true);break;
            }
        });
    }
    private void confirmCWReset(boolean eraseMemory,boolean initializeAll){
        final CwResetPolicy.Kind kind=initializeAll?CwResetPolicy.Kind.INITIALIZE_ALL:
                eraseMemory?CwResetPolicy.Kind.VARIABLE_MEMORY:CwResetPolicy.Kind.SETTINGS_DATA;
        final String title=CwResetPolicy.label(kind);
        showKeyMenu("RESET • "+title+"?",new String[]{"No","Yes"},i->{
            if(i!=1)return;
            if(CwResetPolicy.clearsAppData(kind)){
                // Matrix/Vector registers, Spreadsheet, Distribution values,
                // defining equations and statistics are calculator *data*.
                // Clearing Variable Memory must NOT erase these stores.
                matrices.clear();vectors.clear();persistRegisters();
                sheet.clear();cancelSheetPaste();skin.closeSheet();
                activeDistribution=null;distributionParametersMemory.clear();cwDistributionResultKind=-1;
                skin.closeDistribution();
                clearFunctionDefinitions();activeNumberTable=null;skin.closeNumberTable();
                statTable=null;statCalcActive=false;statDraft="";statTyping=false;
                skin.closeStatistics();skin.closeStatisticsResults();
                history.clear();historyAnswers.clear();histAt=-1;
                editUndo.clear();mathSelectionFrom=-1;mathSelectionTo=-1;
                expr.setLength(0);cursor=0;error=false;errorCaret=-1;
                tableStart=1;tableEnd=5;tableStep=1;tableType=NumberTable.BOTH;
                // Original initialization retains hardware-only display
                // contrast / Auto Power Off, and our optional UI density.
                angle=Expression.Angle.DEG;sheet.setAngle(angle);
                naturalDisplay=true;naturalOutput=true;linearOutput=false;overwrite=false;
                cwInputOutputChoice=0;
                skin.setNaturalDisplay(true);skin.setNaturalOutput(true);
                display.set(DisplayFormat.Mode.NORM1,4);
                display.setDecimalComma(false);display.setDigitSeparator(false);
                fractionMixedPref=false;complexPolar=false;engineering=false;engineerSymbolEnabled=false;
                statFrequencyDefault=false;smallLineFont=false;skin.setSmallLineFont(false);
                getPreferences(0).edit().putBoolean("naturalDisplay",true).putBoolean("naturalOutput",true)
                    .putInt("cwInputOutputChoice",0)
                    .putString("angle",angle.name()).putString("formatMode","NORM1").putInt("formatDigits",4)
                    .putBoolean("fractionMixed",false).putBoolean("decimalComma",false)
                    .putBoolean("digitSeparator",false).putBoolean("complexPolar",false)
                    .putBoolean("statFrequencyDefault",false).putBoolean("smallLineFont",false)
                    .putBoolean("engineerSymbolEnabled",false).apply();
            }
            if(CwResetPolicy.clearsUserMemory(kind)){
                for(String k:vars.keySet())vars.put(k,Complex.ZERO);
                last=Complex.ZERO;vars.put("ans",last);
            }
            store();setAnswer(title+" complete");
            if(CwResetPolicy.clearsAppData(kind))cwHome();
        });
    }
    private void contrastMenu(){
        contrastBeforeEdit=displayContrast;contrastEditing=true;showContrastEditor();
    }
    private void showContrastEditor(){
        StringBuilder bar=new StringBuilder();
        for(int i=1;i<=10;i++)bar.append(i<=displayContrast?'■':'□');
        skin.showInfo("Contrast", "◀  "+bar+"  ▶\n"+
                "LEFT/RIGHT: adjust   EXE: save   BACK: cancel");
    }
    private void autoPowerOffMenu(){
        showKeyMenu("CW • Auto Power Off",new String[]{"10 Min.","60 Min."},i->{
            autoPowerOffMinutes=i==0?10:60;
            getPreferences(0).edit().putInt("autoPowerOffMinutes",autoPowerOffMinutes).apply();
            setAnswer("Auto power off "+autoPowerOffMinutes+" min");
        });
    }
    /** Strict Enhanced-only feature boundary: no physical mode can open extra calculators. */
    private void openPracticalTools(){
        if(!enhancedProfile || calculatorProfile!=CalculatorProfile.ENHANCED)return;
        PracticalToolsPanel.open(this,"ArcMath Advanced");
    }
    private void arcMathDisplaySettings(){
        // App-level accessibility controls are not new calculator functions.
        // Only Advanced may expose additional mathematics and practical workflows.
        if(!enhancedProfile){
            showKeyMenu("ARCMATH • DISPLAY & ACCESSIBILITY",new String[]{
                "Visible TABLE rows", "Yellow SHIFT label size", "LCD/menu text size",
                "Key vibration", "Key sound", "Change calculator profile",
                "User guide", "Function coverage", "Accessible native keys"},i->{
                switch(i){
                    case 0:tableVisibleRowsMenu();break;
                    case 1:secondaryLabelSizeMenu();break;
                    case 2:lcdFontMenu();break;
                    case 3:toggleVibration();break;
                    case 4:toggleKeySound();break;
                    case 5:selectStyle();break;
                    case 6:help("guide.html");break;
                    case 7:help("audit.html");break;
                    case 8:accessibleKeypad();break;
                }
            });
            return;
        }
        showKeyMenu("ArcMath • DISPLAY & CONTROLS",new String[]{
            "Visible TABLE rows","TABLE row capacity (Enhanced only)","Yellow SHIFT label size",
            "LCD/menu text size","Key vibration","Key sound","Change calculator style","User guide",
            "Function coverage","Accessible native keys","ArcMath: Math Box extras",
            "ArcMath: CALC/Graph extras","ArcMath: Spreadsheet extras",
            "ArcMath: Complex extras","ArcMath: Power shortcuts","ES extra preferences",
            "Enhanced tools (Enhanced profile)"},i->{
            switch(i){
                case 0:tableVisibleRowsMenu();break;
                case 1:tableCapacityMenu();break;
                case 2:secondaryLabelSizeMenu();break;
                case 3:lcdFontMenu();break;
                case 4:toggleVibration();break;
                case 5:toggleKeySound();break;
                case 6:selectStyle();break;
                case 7:help("guide.html");break;
                case 8:help("audit.html");break;
                case 9:accessibleKeypad();break;
                case 10:mathBoxExtras();break;
                case 11:arcMathCalculateExtras();break;
                case 12:arcMathSpreadsheetExtras();break;
                case 13:arcMathComplexExtras();break;
                case 14:showKeyMenu("ArcMath • POWER SHORTCUTS",new String[]{"10ˣ","eˣ"},j->{
                    catalogInsert(j==0?"10^(":"exp(");
                });break;
                case 15:esMoreSettings();break;
                case 16:if(enhancedProfile)enhancedTools();else selectStyle();break;
            }
        });
    }
    /** Legacy ArcMath-only extras remain accessible in our own Settings,
     * while the physical CW Math Box menu stays manufacturer-correct. */
    private void mathBoxExtras(){
        showKeyMenu("ArcMath Studio • Math Box extras",
            new String[]{"Number line (inequality)","Unit circle"},i->{
                if(i==0){inequality();return;}
                form("Unit circle values",new String[]{"Angle ("+angle+")"},
                    new String[]{"30"},v->{
                    double x=numeric(v[0]);
                    Map<String,Complex> values=new HashMap<>(vars);
                    values.put("x",Complex.real(x));
                    double radians=angle==Expression.Angle.DEG?Math.toRadians(x):
                        angle==Expression.Angle.GRAD?x*Math.PI/200:x;
                    skin.showCircle(radians);
                    return "cos = "+Expression.eval("cos(x)",angle,values)
                        +"\nsin = "+Expression.eval("sin(x)",angle,values)
                        +"\nθ = "+number(x)+" "+angle;
                });
            });
    }
    private void lcdFontMenu(){
        showKeyMenu("ArcMath • LCD / MENU FONT",new String[]{
            "Normal • 100%","Larger • 108% (default)","Largest • 116%"},i->{
            lcdFontChoice=i;skin.setLcdTypeScale(i);
            getPreferences(0).edit().putInt("lcdFontChoice",i).apply();
            setAnswer("LCD text size: "+new String[]{"100%","108%","116%"}[i]);
        });
    }
    private void tableVisibleRowsMenu(){
        showKeyMenu("ArcMath • Visible TABLE rows",new String[]{
            "Auto • readable","4 • spacious","6 • balanced","8 • compact","10 • dense"},i->{
            tableVisibleRows=new int[]{0,4,6,8,10}[i];
            skin.setTableVisibleRows(tableVisibleRows);
            getPreferences(0).edit().putInt("tableVisibleRows",tableVisibleRows).apply();
            setAnswer("Visible TABLE rows: "+(tableVisibleRows==0?"Auto":tableVisibleRows));
        });
    }
    private void tableCapacityMenu(){
        showKeyMenu("ArcMath • TABLE capacity",new String[]{
            "Physical ES/CW limits (default)","Extended 100 rows","Extended 250 rows","Extended 500 rows"},i->{
            tableExtendedLimit=new int[]{0,100,250,500}[i];
            getPreferences(0).edit().putInt("tableExtendedLimit",tableExtendedLimit).apply();
            setAnswer(tableExtendedLimit==0?"Physical TABLE limits":
                "ArcMath extension: "+tableExtendedLimit+" TABLE rows");
        });
    }
    private void secondaryLabelSizeMenu(){
        showKeyMenu("ArcMath • SHIFT label size",new String[]{
            "Compact","Readable","Large (default)"},i->{
            alternateLabelSize=i;skin.setAlternateLabelSize(i);
            getPreferences(0).edit().putInt("alternateLabelSize",i).apply();
            setAnswer("Yellow SHIFT labels: "+new String[]{"Compact","Readable","Large"}[i]);
        });
    }
    private void statsFrequencyPreference(){
        showKeyMenu("STAT • Frequency",new String[]{"Frequency Off","Frequency On"},i->{
            statFrequencyDefault=i==1;
            getPreferences(0).edit().putBoolean("statFrequencyDefault",statFrequencyDefault).apply();
            if(statTable!=null)startStatisticsEditor(statTable.paired,statFrequencyDefault,selectedStatRegression);
            else setAnswer("STAT Freq "+(statFrequencyDefault?"ON":"OFF"));
        });
    }
    private void toggleVibration(){
        haptic=!haptic;skin.feedbackSettings(haptic,sound);
        getPreferences(0).edit().putBoolean("haptic",haptic).apply();
        setAnswer("Vibration "+(haptic?"ON":"OFF"));
    }
    private void toggleKeySound(){
        sound=!sound;skin.feedbackSettings(haptic,sound);
        getPreferences(0).edit().putBoolean("keySound",sound).apply();
        setAnswer("Key sounds "+(sound?"ON":"OFF"));
    }
    private void resetMemory(){showKeyMenu("RESET ALL MEMORY?",new String[]{"No • cancel", "Yes • delete saved values"},i->{
        if(i==1){for(String k:vars.keySet())vars.put(k,Complex.ZERO);last=Complex.ZERO;
            matrices.clear();vectors.clear();persistRegisters();store();setAnswer("Memory and registers cleared");}
    });}
    private void showGrid(String title,CalculatorGrid editor,GridAction action,boolean saveOnBack){
        activeForm=null;skin.closeEntry();
        activeGrid=new GridSession(title,editor,action,saveOnBack);
        skin.showGrid(title,editor);
    }
    private void finishGrid(){
        GridSession current=activeGrid;
        if(current==null)return;
        try{
            String[] results=current.onComplete.calculate(current.editor.values(this::numeric));
            // A size-confirmation grid may open a second editor. Do not overwrite it.
            if(activeGrid!=current)return;
            if(results==null||results.length==0)throw new IllegalArgumentException("No result");
            setAnswer(results[0].replace('\n',' '));
            if(!current.saveOnBack){skin.showResultPages(current.title+" • RESULTS",results);}
            else{skin.closeGrid();activeGrid=null;}
        }catch(Exception ex){
            error(ex);
            // Original CW shows a full LCD error page. Leaving the grid on top
            // of the error concealed Math ERROR for invalid Ratio coefficients.
            if(cwProfile&&!current.saveOnBack&&
                    (CwCoefficientScreen.ratio(current.title)||
                     CwCoefficientScreen.expressionGrid(current.title)))
                skin.showResultPages(current.title+" • ERROR",new String[]{output});
            else skin.showGrid(current.title,current.editor);
        }
    }
    private void gridInsert(String key){
        if(activeGrid==null)return;
        CalculatorGrid g=activeGrid.editor;
        String token;
        if(shift){shift=false;refresh();token=PhysicalKeyMap.shiftToken(cwProfile,key);
            if(token!=null){g.insert(token);skin.refreshGrid();}return;}
        if(alpha){alpha=false;refresh();token=PhysicalKeyMap.alphaToken(key);
            if(token!=null){g.insert(token);skin.refreshGrid();}return;}
        switch(key){
            case "(-)":case "−":token="-";break;
            case "×":token="*";break;
            case "÷":token="/";break;
            case "×10ˣ":token="E";break;
            case "x²":token="^2";break;
            case "xʸ":token="^";break;
            case "√":token="sqrt(";break;
            case "sin":case "cos":case "tan":token=key+"(";break;
            case "ln":case "log":token=key+"(";break;
            case "Ans":token="ans";break;
            case "a b/c":token="/";break;
            case "S⇔D":token="/";break;
            default:token=key.length()==1?key:null;
        }
        if(token!=null){g.insert(token);skin.refreshGrid();}
    }
    private boolean cwCoefficientGrid(){
        if(!cwProfile||activeGrid==null||activeGrid.saveOnBack)return false;
        String title=activeGrid.title;
        return ("EQUATION".equals(mode)&&(title.contains("UNKNOWNS")||title.startsWith("POLYNOMIAL")))||
            ("INEQUALITY".equals(mode)&&title.startsWith("INEQUALITY • COEFFICIENT"));
    }
    private void handleGridKey(String key){
        CalculatorGrid g=activeGrid.editor;
        try{
            if(key.startsWith("GRID_PICK:")){
                String[] rc=key.substring(10).split(":");
                if(rc.length==2){g.select(Integer.parseInt(rc[0]),Integer.parseInt(rc[1]));skin.refreshGrid();}
                return;
            }
            switch(key){
                case "SHIFT":shift=!shift;alpha=false;refresh();return;
                case "ALPHA":alpha=!alpha;shift=false;refresh();return;
                case "UP":case "DOWN":case "LEFT":case "RIGHT":g.move(key);skin.refreshGrid();return;
                case "DEL":g.delete();skin.refreshGrid();return;
                case "AC":
                    // Original CW: AC on an Equation/Inequality coefficient
                    // editor resets ALL coefficients to zero without exiting.
                    // Do not apply this to matrix/vector editors or ES modes.
                    if(cwProfile&&"RATIO".equals(mode)&&activeGrid.title.startsWith("RATIO")){
                        g.fillAll("1");skin.refreshGrid();return;
                    }
                    if(cwCoefficientGrid()){
                        g.clearAll();skin.refreshGrid();return;
                    }
                    if(activeGrid.saveOnBack)finishGrid();
                    else{skin.closeGrid();activeGrid=null;}
                    return;
                case "VARIABLE":if(cwProfile){variablesMenu();return;}break;
                case "EXE":case "OK":case "=":
                    // Physical coefficient editors first commit the last
                    // entered coefficient. A further EXE calculates.
                    if(!activeGrid.saveOnBack && g.editing() &&
                       g.row()==g.rows-1 && g.column()==g.columns-1){
                        g.commit();skin.refreshGrid();return;
                    }
                    if(g.advance())finishGrid();else skin.refreshGrid();return;
                case "BACK":
                    if(cwProfile&&"RATIO".equals(mode)&&activeGrid.title.startsWith("RATIO")){
                        skin.closeGrid();activeGrid=null;ratio();
                        skin.setMenuSelection(Math.max(0,cwRatioType));return;
                    }
                    if(cwCoefficientGrid()){
                        String screen=activeGrid.title;
                        skin.closeGrid();activeGrid=null;
                        // Original CW BACK returns to the immediately preceding
                        // degree/unknowns or inequality-sign menu, not HOME.
                        if(screen.startsWith("INEQUALITY")){
                            inequality();chooseKeyMenu(cwInequalityDegree-2);
                            skin.setMenuSelection(cwInequalitySignIndex);
                        }else{
                            boolean simul=screen.contains("UNKNOWNS");
                            equations();chooseKeyMenu(simul?0:1);
                        }
                        return;
                    }
                    if(activeGrid.saveOnBack){finishGrid();}else{skin.closeGrid();activeGrid=null;}
                    return;
                case "HOME":
                    if(activeGrid.saveOnBack){finishGrid();if(activeGrid!=null)return;}
                    skin.closeGrid();activeGrid=null;if(cwProfile)cwHome();return;
                case "ON":skin.closeGrid();activeGrid=null;return;
                case "TOOLS":
                    showKeyMenu("EDITOR • TOOLS",new String[]{"Calculate / store","Clear selected cell","Clear all cells","Return to editor"},i->{
                        if(i==0)finishGrid();
                        else if(i==1){g.clearCell();skin.showGrid(activeGrid.title,g);}
                        else if(i==2){g.clearAll();skin.showGrid(activeGrid.title,g);}
                        else skin.showGrid(activeGrid.title,g);
                    });return;
                default:gridInsert(key);
            }
        }catch(Exception ex){error(ex);skin.showGrid(activeGrid.title,g);}
    }
    private interface FormAction { String calculate(String[] values) throws Exception; }
    /** All fields are edited together for Advanced, avoiding cascaded sub-forms.
     * Physical calculator forms must stay on their original keypad workflows.
     * Input values are committed atomically only when validation succeeds. */
    private void showFormAllFields(FormSession session){
        final int count=session.values.length;
        ScrollView scroll=new ScrollView(this);
        LinearLayout layout=new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(16*getResources().getDisplayMetrics().density+.5f);
        layout.setPadding(pad,pad,pad,pad);
        final EditText[] inputs=new EditText[count];
        for(int i=0;i<count;i++){
            TextView caption=new TextView(this);
            caption.setText(session.prompts[i]);caption.setTextSize(14);
            layout.addView(caption);
            EditText field=new EditText(this);
            field.setSingleLine(true);
            field.setInputType(InputType.TYPE_CLASS_TEXT);
            field.setText(session.values[i]);
            field.setContentDescription(session.prompts[i]);
            layout.addView(field,new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
            inputs[i]=field;
        }
        scroll.addView(layout);
        AlertDialog dialog=new AlertDialog.Builder(this)
                .setTitle(session.title.replace("ENHANCED •", "ADVANCED •"))
                .setView(scroll)
                .setNegativeButton("Cancel",(d,w)->{})
                .setPositiveButton("Apply",null).create();
        // Headless Android stub environment: keep the original form route so
        // older source regression tests can drive physical-style EXE keys.
        if(dialog==null){activeForm=session;refreshEntry();return;}
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v->{
                String[] values=new String[count];
                for(int i=0;i<count;i++)values[i]=inputs[i].getText().toString().trim();
                try{
                    String answer=session.action.calculate(values.clone());
                    System.arraycopy(values,0,session.values,0,count);
                    if(activeForm==session){activeForm=null;skin.closeEntry();}
                    if(answer!=null)setAnswer(answer.replace('\n',' '));
                    dialog.dismiss();
                }catch(Exception ex){
                    Toast.makeText(this,ex.getMessage()==null?
                        "Check the input values":ex.getMessage(),Toast.LENGTH_LONG).show();
                }
            }));
        dialog.show();
    }
    /** A calculator LCD form. Numeric, formula and catalog input uses actual face keys. */
    private void form(String title,String[] prompts,String[] defaults,FormAction callback){
        if(prompts.length==0||prompts.length!=defaults.length)throw new IllegalArgumentException("Invalid calculator form");
        FormSession next=new FormSession(title,prompts,defaults,callback);
        if(enhancedProfile && (title.startsWith("ENHANCED •")||
                title.startsWith("ADVANCED •"))){
            showFormAllFields(next);
        }else{
            activeForm=next;
            refreshEntry();
        }
    }
    private void refreshEntry(){
        if(activeForm==null)return;
        FormSession f=activeForm;
        if(f.distributionListParameters||f.tableRangeParameters||f.tableCellParameters||f.spreadsheetFillParameters){
            skin.showParameterEntry(f.title,f.prompts,f.values,f.field,f.caret,
                f.distributionExecuteSelected,f.spreadsheetFillParameters?"Confirm":"Execute");
            return;
        }
        skin.showEntry(f.title,f.prompts[f.field],f.values[f.field],f.field,f.values.length,f.caret,
            f.solverExecuteSelected);
    }
    private void selectFormField(int delta){
        FormSession f=activeForm;
        f.field=Math.max(0,Math.min(f.values.length-1,f.field+delta));
        f.caret=f.values[f.field].length();refreshEntry();
    }
    private void formInsert(String text){
        FormSession f=activeForm;
        if(f.solverExecuteSelected){f.solverExecuteSelected=false;f.replaceInitialValue=true;}
        // The CW initial-value field is a selected variable value: the first
        // typed number replaces it rather than appending to the existing zero.
        if(f.replaceInitialValue){
            f.replaceInitialValue=false;
            if(f.title.startsWith("Define ") || text.matches("[0-9.−-]")){
                f.values[f.field]="";f.caret=0;
            }
        }
        String v=f.values[f.field];
        f.values[f.field]=v.substring(0,f.caret)+text+v.substring(f.caret);
        f.caret+=text.length();refreshEntry();
    }
    private void endForm(){
        FormSession completed=activeForm;activeForm=null;skin.closeEntry();
        try{
            String answer=completed.action.calculate(completed.values.clone());
            if(answer!=null)setAnswer(answer.replace('\n',' '));
        }catch(Exception ex){
            if(enhancedProfile&&completed.title.startsWith("ENHANCED •")){
                // Preserve graph form input after an error, instead of
                // turning a graph validation failure into a calculator error.
                activeForm=completed;refreshEntry();
                skin.showInfo("GRAPH INPUT ERROR",ex.getMessage()==null?"Invalid graph input":ex.getMessage());
            }else if(completed.distributionListParameters||completed.tableRangeParameters||completed.tableCellParameters||completed.spreadsheetFillParameters){
                activeForm=completed;refreshEntry();
                skin.showInfo(completed.tableRangeParameters?"Table Range ERROR":
                    completed.tableCellParameters?"TABLE ERROR":
                    completed.spreadsheetFillParameters?"Spreadsheet ERROR":"Distribution ERROR",
                    ex.getMessage()==null?"Math ERROR":ex.getMessage());
            }else if(cwProfile&&"SOLVER • Equation".equals(completed.title)){
                activeForm=completed;refreshEntry();
                skin.showInfo("SOLVER • ERROR",ex.getMessage()==null?"Syntax ERROR":ex.getMessage());
            }else{
                // Physical forms still use their original sequential keypad
                // workflow. A bad coefficient/parameter shows an error and
                // BACK returns to the same populated input screen.
                activeForm=completed;
                output=MathIOErrorMap.classify(ex,cwProfile,mode);
                error=true;formatResultReady=false;
                skin.showInfo("INPUT ERROR",output);
            }
        }
    }
    private static final String[] FORM_TOKENS={"x","y","z","A","B","C","D","E","F","M","i","π","exp(1)","MatA","MatB","MatC","VctA","VctB","VctC","A1","B1","C1","D1","E1","SUM(","MEAN(","MIN(","MAX(","sin(","cos(","tan(","asin(","acos(","atan(","ln(","log(","sqrt(","abs(","ncr(","npr(","logb(","root(",",",";",":","<",">","<=",">=","=","/","*","^","(",")","BIN","OCT","DEC","HEX","normal","poisson","binomial","FIX","SCI","NORM1","NORM2","pol","rec","dms","decimal","DEG","RAD","GRAD"};
    private void formCatalog(){
        if(cwProfile){catalog();return;}
        showKeyMenu("INSERT TOKEN",FORM_TOKENS,n->{
            if(activeForm!=null)formInsert(FORM_TOKENS[n]);
        });
    }
    /** Physical CW distribution parameter selection: up/down highlights N,
     * p and Execute. EXE commits and advances; Execute+OK computes the list.
     * BACK returns to the original x table without dropping its data. */
    private void handleDistributionListParameterKey(String key){
        FormSession f=activeForm;
        if(key.startsWith("DIST_PARAM_PICK:")){
            int index=Integer.parseInt(key.substring("DIST_PARAM_PICK:".length()));
            if(index>=0&&index<=f.values.length){
                f.distributionExecuteSelected=index==f.values.length;
                if(!f.distributionExecuteSelected){f.field=index;f.caret=f.values[index].length();f.replaceInitialValue=true;}
                refreshEntry();
            }
            return;
        }
        switch(key){
            case "BACK":case "ON":
                activeForm=null;skin.closeEntry();
                if((f.tableRangeParameters||f.tableCellParameters) && activeNumberTable!=null)skin.showNumberTable(activeNumberTable);
                else if(f.spreadsheetFillParameters)refreshSheetPreview();
                else if(f.distributionVariableParameters)distribution();
                else if(activeDistribution!=null)skin.showDistribution(activeDistribution);
                return;
            case "HOME":
                activeForm=null;skin.closeEntry();cwHome();return;
            case "UP":case "DOWN":{
                int current=f.distributionExecuteSelected?f.values.length:f.field;
                int step=key.equals("DOWN")?1:-1;
                int index=Math.floorMod(current+step,f.values.length+1);
                f.distributionExecuteSelected=index==f.values.length;
                if(!f.distributionExecuteSelected){f.field=index;f.caret=f.values[index].length();f.replaceInitialValue=true;}
                refreshEntry();return;
            }
            case "EXE":case "OK":case "=":
                // A CW TABLE x-cell commits immediately with EXE. The
                // multi-field range/distribution forms retain their Execute row.
                if(f.tableCellParameters){endForm();return;}
                if(f.distributionExecuteSelected){endForm();return;}
                if(f.field==f.values.length-1){f.distributionExecuteSelected=true;refreshEntry();return;}
                f.field++;f.caret=f.values[f.field].length();f.replaceInitialValue=true;refreshEntry();return;
            case "LEFT":case "RIGHT":
                if(f.distributionExecuteSelected)return;
                f.replaceInitialValue=false;
                f.caret=Math.max(0,Math.min(f.values[f.field].length(),f.caret+(key.equals("RIGHT")?1:-1)));
                refreshEntry();return;
            case "AC":
                if(f.distributionExecuteSelected){f.distributionExecuteSelected=false;f.field=0;f.replaceInitialValue=true;}
                else{f.values[f.field]="";f.caret=0;f.replaceInitialValue=false;}
                refreshEntry();return;
            case "DEL":
                if(f.distributionExecuteSelected)return;
                if(f.replaceInitialValue){f.values[f.field]="";f.caret=0;f.replaceInitialValue=false;}
                else if(f.caret>0){String v=f.values[f.field];f.values[f.field]=v.substring(0,f.caret-1)+v.substring(f.caret);f.caret--;}
                refreshEntry();return;
            case "(-)":case "−":
                if(!f.distributionExecuteSelected)formInsert("-");return;
            case ".":
                if(!f.distributionExecuteSelected)formInsert(".");return;
            default:
                if(!f.distributionExecuteSelected&&key.length()==1&&Character.isDigit(key.charAt(0)))
                    formInsert(key);
        }
    }
    private void handleFormKey(String key){
        FormSession f=activeForm;
        if(f.distributionListParameters||f.tableRangeParameters||f.tableCellParameters||f.spreadsheetFillParameters){
            handleDistributionListParameterKey(key);return;
        }
        switch(key){
            case "BACK":case "ON":
                activeForm=null;skin.closeEntry();
                if(cwProfile&&"BACK".equals(key)&&"SOLVER • Initial Value".equals(f.title))cwSolverTargetMenu();
                else if(cwProfile&&"BACK".equals(key)&&"SOLVER • Equation".equals(f.title))equations();
                return;
            case "HOME":
                activeForm=null;skin.closeEntry();if(cwProfile)cwHome();return;
            case "UP":
                if("SOLVER • Initial Value".equals(f.title)){
                    f.solverExecuteSelected=false;refreshEntry();return;
                }
                selectFormField(-1);return;
            case "DOWN":
                if("SOLVER • Initial Value".equals(f.title)){
                    f.solverExecuteSelected=true;refreshEntry();return;
                }
                selectFormField(1);return;
            case "LEFT":f.replaceInitialValue=false;f.caret=Math.max(0,f.caret-1);refreshEntry();return;
            case "RIGHT":f.replaceInitialValue=false;f.caret=Math.min(f.values[f.field].length(),f.caret+1);refreshEntry();return;
            case "DEL":if(f.caret>0){String v=f.values[f.field];f.values[f.field]=v.substring(0,f.caret-1)+v.substring(f.caret);f.caret--;refreshEntry();}return;
            case "AC":f.replaceInitialValue=false;f.values[f.field]="";f.caret=0;refreshEntry();return;
            case "EXE":case "=":case "OK":
                if("SOLVER • Initial Value".equals(f.title)&&!f.solverExecuteSelected){
                    f.solverExecuteSelected=true;refreshEntry();return;
                }
                if(f.field<f.values.length-1){selectFormField(1);}else endForm();return;
            case "CATALOG":
                if(cwProfile&&"SOLVER • Equation".equals(f.title)){
                    showKeyMenu("CATALOG",new String[]{"Equation","Functions"},i->{
                        if(i==0)showKeyMenu("Equation",new String[]{"="},j->formInsert("="));
                        else formCatalog();
                    });return;
                }
                formCatalog();return;
            case "FUNCTION":if(cwProfile){functionMemory();return;}formCatalog();return;
            case "TOOLS":if(cwProfile){cwTools();return;}formCatalog();return;
            case "VARIABLE":
                if(cwProfile&&"SOLVER • Equation".equals(f.title)){
                    String[] names={"A","B","C","D","E","F","x","y","z"};
                    showKeyMenu("SOLVER • Variables",names,i->formInsert(names[i]));return;
                }
                if(cwProfile){variablesMenu();return;}break;
            case "SHIFT":shift=!shift;alpha=false;refresh();return;
            case "ALPHA":alpha=!alpha;shift=false;refresh();return;
            default:break;
        }
        if(shift){
            shift=false;refresh();
            // The '=' secondary function of '(' is context-sensitive: Casio
            // enables it for Equation > Solver, not ordinary calculations.
            if(cwProfile&&key.equals("(")&&"SOLVER • Equation".equals(f.title)){
                formInsert("=");return;
            }
            if(!cwProfile&&key.equals("log□")){formCatalog();return;}
            if(key.equals("DEL")){
                // MathI INS is a main expression editor action, never DELETE
                // on a form owned by another app.
                return;
            }
            String secondary=PhysicalKeyMap.shiftToken(cwProfile,key);
            if(secondary!=null){formInsert(secondary);return;}
            // Unsupported SHIFT combinations must not insert a primary token.
            return;
        }
        if(alpha){alpha=false;String letter=PhysicalKeyMap.alphaToken(key);if(letter!=null){formInsert(letter);return;}}
        switch(key){
            case "(-)":case "−":formInsert("-");return;
            case "×":formInsert("*");return;
            case "÷":formInsert("/");return;
            case "a b/c":formInsert("/");return;
            case "x²":formInsert("^2");return;
            case "xʸ":formInsert("^");return;
            case "√":formInsert("sqrt(");return;
            case "×10ˣ":formInsert("E");return;
            case "ln":formInsert("ln(");return;
            case "log":formInsert("log(");return;
            case "log□":formInsert("logb(");return;
            case "sin":case "cos":case "tan":formInsert(key+"(");return;
            case "Ans":formInsert("ans");return;
            case "ENG":formInsert("i");return;
            case "S⇔D":formInsert(",");return;
            default:
                if(key.length()==1){formInsert(key);}return;
        }
    }
    private void showKeyMenu(String title,String[] items,IntConsumer handler){
        showKeyMenu(title,items,PhysicalMenus.cwMenuChildren(title,items.length),handler);
    }
    private void showKeyMenu(String title,String[] items,boolean[] children,IntConsumer handler){
        if(!choosingMenu)menuBackStack.clear();
        // Statistics has a bounded data cursor and bounded selection menus.
        // Other ES/CW menus wrap from the final choice to the first.
        boolean inStatistics="STAT".equals(mode)||"STATISTICS".equals(mode);
        boolean titledStatistics=title.toUpperCase(java.util.Locale.ROOT).contains("STAT");
        boolean wrap=!(inStatistics||titledStatistics);
        currentMenu=new MenuPage(title,items,children,handler,wrap);
        keyMenuHandler=handler;
        // Retain internal names for physical workflow logic, but never present
        // a CW profile identity while Advanced is active.
        String visibleTitle=enhancedProfile && title.startsWith("CW • ")?
                "ADVANCED • "+title.substring(5):title;
        skin.showMenu(visibleTitle,items,children,wrap);
    }
    private void chooseKeyMenu(int index){
        if(currentMenu==null||index<0||index>=currentMenu.entries.length)return;
        MenuPage previous=currentMenu;
        if(previous!=null)previous.selectedIndex=index;
        IntConsumer callback=keyMenuHandler;
        skin.closeMenu();currentMenu=null;keyMenuHandler=null;
        choosingMenu=true;
        try{if(callback!=null)callback.accept(index);}
        finally{choosingMenu=false;}
        // CW BACK goes back one SETTINGS / TOOLS level. Completed actions
        // leave the menu system without a stale back stack.
        if(currentMenu!=null && previous!=null)menuBackStack.push(previous);
        else if(cwProfile&&PhysicalMenus.cwSettingChoiceReturnsToParent(previous.title)&&
                !menuBackStack.isEmpty()){
            // After a radio value is chosen, the physical CW shows the parent
            // setting-list screen with the selected setting highlighted.
            MenuPage parent=menuBackStack.pop();
            currentMenu=parent;keyMenuHandler=parent.handler;
            skin.showMenu(parent.title,parent.entries,parent.children,parent.wrap);
            skin.setMenuSelection(parent.selectedIndex);
        }else menuBackStack.clear();
    }
    private void equations(){
        cwSolverLast=null;
        if(cwProfile){
            showKeyMenu("EQUATION",new String[]{"Simul Equation","Polynomial","Solver"},i->{
                if(i==0)showKeyMenu("SIMUL EQUATION",new String[]{"2 Unknowns","3 Unknowns","4 Unknowns"},n->linear(n+2));
                else if(i==1)showKeyMenu("POLYNOMIAL",new String[]{"ax²+bx+c=0","ax³+bx²+cx+d=0","ax⁴+bx³+cx²+dx+e=0"},n->polynomial(n+2));
                else cwSolverEquationEntry();
            });
        }else{
            showKeyMenu("EQN • TYPE",new String[]{"aX+bY=c","aX+bY+cZ=d","aX²+bX+c=0","aX³+bX²+cX+d=0"},i->{
                switch(i){case 0:linear(2);break;case 1:linear(3);break;
                    case 2:polynomial(2);break;case 3:polynomial(3);break;
                    default:throw new IllegalArgumentException("ES EQN option out of range");}
            });
        }
    }
    private void extraEquationMenu(){
        showKeyMenu("ArcMath Studio • Advanced equations",new String[]{"4 unknowns","Degree 4", "Degree 5", "Degree 6", "Degree 7", "Degree 8","Exact quadratic"},i->{
            if(i==0)linear(4);else if(i==6)quadraticExact();else polynomial(i+3);
        });
    }
    private void linear(int n){
        String[] names={"a","b","c","d","e"};
        String[] headers=new String[n+1];for(int i=0;i<=n;i++)headers[i]=names[i];
        CalculatorGrid grid=new CalculatorGrid(n,headers);
        showGrid(n+" UNKNOWNS • COEFFICIENTS",grid,a->{
            double[][] lhs=new double[n][n];double[] rhs=new double[n];
            for(int i=0;i<n;i++){System.arraycopy(a[i],0,lhs[i],0,n);rhs[i]=a[i][n];}
            EquationMath.Solution solution=EquationMath.solve(lhs,rhs);
            if(solution.type==EquationMath.Solution.Type.NONE)return new String[]{"No Solution"};
            if(solution.type==EquationMath.Solution.Type.INFINITE)return new String[]{"Infinite Solution"};
            String[] exact=cwProfile&&naturalOutput?
                CwCoefficientScreen.exactLinear(grid,solution.values,fractionMixedPref):null;
            String[] pages=new String[n];
            for(int i=0;i<n;i++)pages[i]=new String[]{"x","y","z","w"}[i]+" = "+
                (exact!=null?exact[i]:number(solution.values[i]));
            return pages;
        },false);
    }
    private void polynomial(int degree){
        String[] headings=new String[degree+1];
        String[] names={"a","b","c","d","e","f","g","h","k"};
        for(int i=0;i<headings.length;i++)headings[i]=names[i];
        CalculatorGrid grid=new CalculatorGrid(1,headings);
        showGrid("POLYNOMIAL • DEGREE "+degree,grid,values->{
            Complex[] roots=PolynomialMath.roots(values[0]);
            return PolynomialResultSequence.compose(values[0],roots,cwProfile,this::number);
        },false);
    }
    private void quadraticExact(){
        form("Exact quadratic roots (integers)",new String[]{"Coefficients a,b,c (commas)"},new String[]{"1,0,-2"},v->{
            double[] a=csv(v[0]);if(a.length!=3)throw new IllegalArgumentException("Enter a,b,c");
            return ExactQuadratic.roots(a[0],a[1],a[2]);
        });
    }
    private static String polyDefault(int degree){
        StringBuilder s=new StringBuilder("1");for(int k=1;k<degree;k++)s.append(",0");return s.append(",-1").toString();
    }
    private static double[] csv(String text){
        String[] ss=text.trim().split("[,;\\s]+");if(text.trim().isEmpty())throw new IllegalArgumentException("Enter numbers");
        double[] vals=new double[ss.length];for(int i=0;i<ss.length;i++){
            vals[i]=Double.parseDouble(ss[i]);if(!Double.isFinite(vals[i]))throw new IllegalArgumentException("Finite numbers only");
        }return vals;
    }
    private static double[][] parseMatrix(String s){return SavedValues.matrix(s);}
    private String matrixText(double[][] m){StringBuilder b=new StringBuilder();for(double[] row:m){
        b.append("[ ");for(int j=0;j<row.length;j++)b.append(number(row[j])).append(j==row.length-1?"":" , ");b.append(" ]\n");
    }return b.toString();}
    private void matrix(){
        int registers=cwProfile?4:3;
        String[] items=new String[registers+1];
        for(int i=0;i<registers;i++){
            String id="Mat"+(char)('A'+i);
            double[][] data=matrices.get(id);
            items[i]=id+"   "+(data==null?"None":data.length+"×"+data[0].length);
        }
        items[registers]="Matrix Operations";
        showKeyMenu(cwProfile?"MATRIX • VARIABLES":"ES MATRIX • SELECT",items,i->{
            if(i==registers)matrixOperations();
            else editMatrix("Mat"+(char)('A'+i));
        });
    }
    private void matrixOperations(){
        String[] ops={"A + B","A − B","A × B","det(A)","A⁻¹","transpose(A)","trace(A)","rank(A)","k × A","A^n (0–100)",
                "Edit MatA","Edit MatB","Edit MatC", "Edit MatD (CW)","View stored matrices"};
        showKeyMenu("MATRIX • TOOLS",ops,n->{
            if(n>=10){
                if(n==14){showSavedMatrices();return;}
                if(n==13&&!cwProfile){setAnswer("MatD requires CW profile");return;}
                editMatrix("Mat"+new String[]{"A","B","C","D"}[n-10]);return;
            }
            form(ops[n],
                n<3?new String[]{"Matrix A (MatA, MatB etc or CSV)","Matrix B"}:n>=8?new String[]{"Matrix A","Scalar / power"}:new String[]{"Matrix A"},
                n<3?new String[]{"MatA","MatB"}:n>=8?new String[]{"MatA","2"}:new String[]{"MatA"},v->{
                    double[][] a=resolveMatrix(v[0]);double[][] b=n<3?resolveMatrix(v[1]):null;
                    double[][] result;
                    switch(n){
                        case 0:result=MatrixMath.add(a,b);break;
                        case 1:result=MatrixMath.subtract(a,b);break;
                        case 2:result=MatrixMath.multiply(a,b);break;
                        case 3:return "det(A) = "+number(MatrixMath.det(a));
                        case 4:result=MatrixMath.inverse(a);break;
                        case 5:result=MatrixMath.transpose(a);break;
                        case 6:return "trace(A) = "+number(MatrixMath.trace(a));
                        case 7:return "rank(A) = "+MatrixMath.rank(a);
                        case 8:result=MatrixMath.scale(a,numeric(v[1]));break;
                        default:result=MatrixMath.power(a,Integer.parseInt(v[1]));break;
                    }
                    matrices.put("MatAns",MatrixMath.copy(result));
                    return "MatAns =\n"+matrixText(result);
                });
        });
    }
    private void editMatrix(String name){
        double[][] original=matrices.get(name);
        if(original!=null){
            showKeyMenu(name+" • STORED",new String[]{"Edit", "Define New", "View"},i->{
                if(i==0)openMatrixEditor(name,original.length,original[0].length,original);
                else if(i==1)matrixSize(name);
                else skin.showInfo(name,matrixText(original));
            });
        }else matrixSize(name);
    }
    private void matrixSize(String name){
        if(cwProfile){
            // Physical CW Matrix Size? is a three-item menu. Rows and
            // Columns open separate 1–4 choices before Confirm.
            cwMatrixSizeEditor(name,2,2);
        }else{
            String[] options=new String[9];int idx=0;
            for(int r=1;r<=3;r++)for(int c=1;c<=3;c++)options[idx++]=r+" × "+c;
            showKeyMenu(name+" • MATRIX SIZE",options,i->openMatrixEditor(name,i/3+1,i%3+1,null));
        }
    }
    private void cwMatrixSizeEditor(String name,int rows,int cols){
        showKeyMenu(name+" • MATRIX SIZE?",new String[]{
            "Rows  "+rows,"Columns  "+cols,"Confirm"},choice->{
            if(choice==0){
                showKeyMenu("Rows",new String[]{"1 Row","2 Rows","3 Rows","4 Rows"},
                    selected->cwMatrixSizeEditor(name,selected+1,cols));
            }else if(choice==1){
                showKeyMenu("Columns",new String[]{"1 Column","2 Columns","3 Columns","4 Columns"},
                    selected->cwMatrixSizeEditor(name,rows,selected+1));
            }else openMatrixEditor(name,rows,cols,null);
        });
    }
    private void openMatrixEditor(String name,int rows,int cols,double[][] original){
        String[] titles=new String[cols];for(int c=0;c<cols;c++)titles[c]="C"+(c+1);
        CalculatorGrid editor=new CalculatorGrid(rows,titles);
        if(original!=null)editor.load(original);
        showGrid(name+" • MATRIX EDITOR",editor,a->{
            matrices.put(name,MatrixMath.copy(a));persistRegisters();
            return new String[]{name+" stored ("+a.length+"×"+a[0].length+")"};
        },true);
    }
    private void showSavedMatrices(){
        StringBuilder s=new StringBuilder();for(String id:new String[]{"MatA","MatB","MatC","MatD","MatAns"}){
            s.append(id).append(":\n");s.append(matrices.containsKey(id)?matrixText(matrices.get(id)):"(not stored)\n");
        }
        skin.showInfo("SAVED MATRICES",s.toString());
    }
    /** Separate ES and CW statistics workflows, never a comma-separated input form. */
    private void statistics(){
        if(cwProfile){
            showKeyMenu("STATISTICS • Select type",new String[]{"1-Variable (x)","2-Variable (x, y)"},
                i->startStatisticsEditor(i==1,statFrequencyDefault,"LINEAR"));
        }else{
            showKeyMenu("STAT • Select type",new String[]{"1-VAR (x)","A+BX linear regression",
                    "Quadratic regression","ln X regression","e^X regression","A·B^X regression",
                    "A·X^B regression","1/X regression"},i->startStatisticsEditor(i!=0,statFrequencyDefault,i==0?"LINEAR":StatisticsTable.REGRESSIONS[i-1]));
        }
    }
    private void startStatisticsEditor(boolean paired,boolean freq,String reg){
        statCalcActive=false;
        statTable=new StatisticsTable(cwProfile,paired,freq);
        selectedStatRegression=reg;statTyping=false;statDraft="";
        mode=cwProfile?"STATISTICS":"STAT";
        skin.showStatistics(statTable);updateStatEditor();
    }
    private void updateStatEditor(){if(statTable==null)return;
        skin.statTyping(statDraft,statTyping);skin.refreshStatistics();
    }
    private void commitStat(){
        if(!statTyping)return;
        String t=statDraft.trim();
        if(t.isEmpty())statTable.clear(statTable.row(),statTable.col());
        else statTable.set(statTable.row(),statTable.col(),numeric(t));
        statTyping=false;statDraft="";updateStatEditor();
    }
    private void handleStatisticKey(String key){
        if(key.startsWith("STAT_PICK:"))return;
        try{
            switch(key){
                case "HOME":if(cwProfile){commitStat();skin.closeStatistics();cwHome();}return;
                case "BACK":if(cwProfile){commitStat();cwStatisticsOptions();}else{commitStat();skin.closeStatistics();}return;
                case "MODE":if(!cwProfile){commitStat();skin.closeStatistics();modeMenu=true;refresh();}return;
                case "ON":commitStat();skin.closeStatistics();return;
                case "TOOLS":commitStat();statsTools();return;
                case "CATALOG":
                    if(cwProfile){
                        commitStat();
                        cwCellValueStoreCatalog("STATISTICS",()->{
                            Double chosen=statTable.value(statTable.row(),statTable.col());
                            if(chosen==null&&statTable.frequency&&statTable.col()==statTable.columns()-1)
                                return 1.0; // An unedited Freq cell displays the default 1.
                            if(chosen==null)throw new IllegalArgumentException("Selected STAT cell is blank");
                            return chosen;
                        });
                    }else{commitStat();statsTools();}return;
                case "FUNCTION":if(cwProfile){commitStat();functionMemory();}return;
                case "VARIABLE":if(cwProfile){commitStat();variablesMenu();}return;
                case "SHIFT":shift=!shift;alpha=false;refresh();return;
                case "ALPHA":if(!cwProfile){alpha=!alpha;shift=false;refresh();}return;
                case "EXE":case "OK":case "=":
                    if(StatisticsResultLayout.openOptionsOnExe(cwProfile,statTyping)){
                        cwStatisticsOptions();return;
                    }
                    // ES convenience: a second execute on the newly blank
                    // trailing row opens STAT Calc. Hardware AC remains the
                    // canonical physical path and the first = saves each value.
                    if(!cwProfile&&!statTyping&&statTable.row()>0&&
                            statTable.value(statTable.row(),statTable.col())==null&&
                            statTable.value(statTable.row()-1,0)!=null){
                        enterStatisticsCalc();return;
                    }
                    commitStat();statTable.advance();updateStatEditor();return;
                case "UP":case "DOWN":case "LEFT":case "RIGHT":commitStat();statTable.move(key);updateStatEditor();return;
                case "DEL":
                    if(!statTyping){
                        // Both real fx-991CW and fx-991ES delete the complete
                        // selected observation row on DEL, shifting later rows.
                        statTable.deleteRow();
                    }else if(!statDraft.isEmpty())statDraft=statDraft.substring(0,statDraft.length()-1);
                    updateStatEditor();return;
                case "AC":
                    if(!cwProfile){commitStat();enterStatisticsCalc();}
                    else{statTyping=false;statDraft="";statTable.clear(statTable.row(),statTable.col());updateStatEditor();}
                    return;
                default:break;
            }
            String variableToken=null;
            if(shift){
                shift=false;refresh();
                if(key.equals("1")&&!cwProfile){commitStat();statsTools();return;}
                if(cwProfile)variableToken=PhysicalKeyMap.shiftToken(true,key);
                if(variableToken==null)return; // no unshifted fall-through
            }
            if(alpha){
                alpha=false;refresh();
                variableToken=PhysicalKeyMap.alphaToken(key);
            }
            String token;
            if(variableToken!=null){
                if(!statTyping){statDraft="";statTyping=true;}
                statDraft+=variableToken;updateStatEditor();return;
            }
            switch(key){
                case "(-)":token="-";break;
                case "−":token="-";break;
                case "×":token="*";break;
                case "÷":token="/";break;
                case "×10ˣ":token="E";break;
                default:token=key.length()==1?key:null;
            }
            if(token==null)return;
            if(!statTyping){statDraft="";statTyping=true;}
            if(statDraft.length()+token.length()<=44)statDraft+=token;
            updateStatEditor();
        }catch(Exception ex){error(ex);}
    }
    /** Statistics Calc uses the ordinary LCD expression editor and preserved table data. */
    private void enterStatisticsCalc(){
        if(statTable==null)throw new IllegalArgumentException("Enter STAT data first");
        // The physical calculator keeps its table and calculates on a separate LCD.
        // Do not silently continue with values from a different calculation mode.
        statCalcActive=true;skin.closeStatistics();editUndo.clear();
        expr.setLength(0);cursor=0;setAnswer("STAT CALC • CATALOG to insert values");
    }
    private void returnToStatisticsEditor(){
        statCalcActive=false;editUndo.clear();expr.setLength(0);cursor=0;
        skin.showStatistics(statTable);updateStatEditor();refresh();
    }
    /** Real CW: EXE from the STAT editor opens this compact results/calc menu.
     * TOOLS has its own separate editor and frequency settings menu.
     */
    private void cwStatisticsOptions(){
        if(statTable==null)return;
        if(statTable.paired){
            showKeyMenu("STATISTICS",new String[]{"2-Var Results","Reg Results","Statistics Calc"},i->{
                if(i==0)statResults();
                else if(i==1)statRegressionMenu();
                else cwSelectStatRegressionForCalc();
            });
        }else{
            showKeyMenu("STATISTICS",new String[]{"1-Var Results","Statistics Calc"},i->{
                if(i==0)statResults();else enterStatisticsCalc();
            });
        }
    }
    private void cwSelectStatRegressionForCalc(){
        showKeyMenu("STATISTICS • Regression Type",new String[]{
                "y=a+bx","y=a+bx+cx²","y=a+b·ln(x)","y=a·e^(bx)",
                "y=a b^x","y=a x^b","y=a+b/x"},i->{
            selectedStatRegression=StatisticsTable.REGRESSIONS[i];enterStatisticsCalc();
        });
    }
    private void statsTools(){
        if(statTable==null)return;
        if(cwProfile){
            // CW TOOLS has three top-level categories on the Statistics Editor.
            // Frequency is a submenu with explicit On/Off choices (not an
            // immediate toggle); selecting the current value keeps the data.
            showKeyMenu("STATISTICS • TOOLS",new String[]{"Edit","Frequency","Sort"},i->{
                switch(i){
                    case 0:statEditMenu();break;
                    case 1:statFrequencyMenu();break;
                    case 2:statSortMenu();break;
                }
            });
        }else{
            if(statCalcActive){
                // Official ES STAT Calculation Screen has SIX entries; Edit
                // is only present in the separate Statistics Editor workflow.
                showKeyMenu("SHIFT 1 • STAT",new String[]{"Type","Data","Sum","Var",
                        statTable.paired?"Reg":"Distr","MinMax"},i->{
                    switch(i){
                        case 0:statistics();break;
                        case 1:returnToStatisticsEditor();break;
                        case 2:esStatisticsMenu("Sum");break;
                        case 3:esStatisticsMenu("Var");break;
                        case 4:if(statTable.paired)statEstimateMenu();else esStatisticsDistrMenu();break;
                        case 5:esStatisticsMenu("MinMax");break;
                    }
                });
            }else{
                showKeyMenu("SHIFT 1 • STAT",new String[]{"Type","Data","Edit","Sum","Var",
                        "MinMax",statTable.paired?"Reg":"Distr"},i->{
                    switch(i){
                        case 0:statistics();break;
                        case 1:skin.showStatistics(statTable);updateStatEditor();break;
                        case 2:showKeyMenu("STAT • Edit",new String[]{"Ins","Del-A"},edit->{
                            if(edit==0){statTable.insertRow();skin.showStatistics(statTable);updateStatEditor();}
                            if(edit==1){startStatisticsEditor(statTable.paired,statTable.frequency,selectedStatRegression);}
                        });break;
                        case 3:esStatisticsMenu("Sum");break;
                        case 4:esStatisticsMenu("Var");break;
                        case 5:esStatisticsMenu("MinMax");break;
                        case 6:if(statTable.paired)statEstimateMenu();else esStatisticsDistrMenu();break;
                    }
                });
            }
        }
    }
    /** Physical ES STAT > Distr has four tokens, not a numeric form. */
    private void esStatisticsDistrMenu(){
        showKeyMenu("STAT • Distr",new String[]{"P(","Q(","R(","t"},i->{
            if(i==3)insert("statt(");
            else insert(new String[]{"p(","q(","r("}[i]);
        });
    }
    private void statEditMenu(){
        showKeyMenu("STATISTICS • Edit",new String[]{"Insert Row","Delete All"},i->{
            if(i==0){statTable.insertRow();updateStatEditor();}
            else showKeyMenu("Delete all STAT data?",new String[]{"Cancel","Delete all"},choice->{
                if(choice==1)startStatisticsEditor(statTable.paired,statTable.frequency,selectedStatRegression);
                else updateStatEditor();
            });
        });
    }
    private void esStatisticsMenu(String group){
        if(statTable==null)return;
        String[] names,actions;
        switch(group){
            case "Sum":
                if(statTable.paired){
                    names=new String[]{"Σx²","Σx","Σy²","Σy","Σxy","Σx³","Σx²y","Σx⁴"};
                    actions=new String[]{"sumX2","sumX","sumY2","sumY","sumXY","sumX3","sumX2Y","sumX4"};
                }else{
                    names=new String[]{"Σx²","Σx"};actions=new String[]{"sumX2","sumX"};
                }break;
            case "Var":
                if(statTable.paired){
                    names=new String[]{"n","x̄","σx","sx","ȳ","σy","sy"};
                    actions=new String[]{"n","meanX","popSdX","sampleSdX","meanY","popSdY","sampleSdY"};
                }else{
                    names=new String[]{"n","x̄","σx","sx"};
                    actions=new String[]{"n","meanX","popSdX","sampleSdX"};
                }break;
            case "MinMax":
                if(statTable.paired){
                    names=new String[]{"minX","maxX","minY","maxY"};
                    actions=new String[]{"minX","maxX","minY","maxY"};
                }else{
                    names=new String[]{"minX","maxX"};actions=new String[]{"minX","maxX"};
                }break;
            default:throw new IllegalArgumentException("Unknown ES STAT submenu");
        }
        showKeyMenu("STAT • "+group,names,i->statisticsCatalogValue(actions[i]));
    }
    private void statSortMenu(){
        if(statTable==null)return;
        java.util.ArrayList<String> names=new java.util.ArrayList<>();
        for(int c=0;c<statTable.columns();c++){
            names.add(statTable.heading(c)+" Ascending");names.add(statTable.heading(c)+" Descending");
        }
        showKeyMenu("STATISTICS • Sort",names.toArray(new String[0]),i->{
            statTable.sortBy(i/2,i%2==0);updateStatEditor();
        });
    }
    private void statEstimateMenu(){
        if(statTable==null||!statTable.paired){setAnswer("2-variable STAT required");return;}
        showKeyMenu("STAT • Regression",new String[]{"Regression coefficients","Estimate ŷ from x","Estimate x̂ from y",
                "Select regression type"},i->{
            if(i==0)statRegressionMenu();
            if(i==1||i==2){
                final boolean predictY=i==1;
                form("STAT • "+(predictY?"Estimate ŷ":"Estimate x̂"),
                        new String[]{predictY?"Input x":"Input y"},new String[]{"1"},fields->{
                    double value=numeric(fields[0]);
                    if(predictY)return "ŷ = "+number(statTable.estimateY(selectedStatRegression,value));
                    double[] estimates=statTable.estimateX(selectedStatRegression,value);
                    return estimates.length==1?"x̂ = "+number(estimates[0]):
                            "x̂1 = "+number(estimates[0])+"\nx̂2 = "+number(estimates[1]);
                });
            }
            if(i==3)statRegressionMenu();
        });
    }
    private void statFrequencyMenu(){
        if(statTable==null)return;
        final boolean current=statTable.frequency;
        showKeyMenu("STATISTICS • Frequency",new String[]{"On","Off"},selection->{
            boolean next=selection==0;
            if(next!=current){
                statFrequencyDefault=next;
                getPreferences(0).edit().putBoolean("statFrequencyDefault",next).apply();
                // Casio clears observations only when the frequency mode changes.
                startStatisticsEditor(statTable.paired,next,selectedStatRegression);
            }else{skin.showStatistics(statTable);updateStatEditor();}
        });
        skin.setMenuSelection(current?0:1);
    }
    private void statResults(){
        try{
            StatisticsTable.Summary summary=statTable.summary();
            statMean=summary.meanX;statSd=summary.popSdX;
            List<StatisticsResultLayout.Row> rows=StatisticsResultLayout.cw(summary,statTable.paired);
            String[] labels=new String[rows.size()],values=new String[rows.size()];
            for(int i=0;i<rows.size();i++){
                labels[i]=rows.get(i).label;
                values[i]=number(rows.get(i).value);
            }
            skin.showStatisticsResults("",labels,values);
        }catch(Exception ex){error(ex);}
    }
    private void statRegressionMenu(){
        if(!statTable.paired){setAnswer("Select 2-variable STAT for regression");return;}
        String[] names={"y = a + bx","y = a + bx + cx²","y=a+b·ln(x)","y=a·e^(bx)",
                "y = a b^x","y = a x^b","y = a + b/x"};
        showKeyMenu("STAT • REG RESULTS",names,i->{
            try{
                selectedStatRegression=StatisticsTable.REGRESSIONS[i];
                double[] result=statTable.regression(selectedStatRegression);
                String[] labels=result.length==3?new String[]{"a","b",i==1?"c":"r"}:new String[]{"a","b"};
                String[] values=new String[labels.length];
                for(int j=0;j<labels.length;j++)values[j]=number(result[j]);
                skin.showStatisticsResults(names[i].replace(" ",""),labels,values);
            }catch(Exception ex){error(ex);}
        });
    }
    private void normalStat(){
        form("STAT • Normal P/Q/R",new String[]{"Standardized t"},new String[]{"-1.96"},v->{
            double t=numeric(v[0]);return "P(t) = "+number(ProbabilityMath.p(t))+"; Q(t) = "+number(ProbabilityMath.q(t))+
                "; R(t) = "+number(ProbabilityMath.r(t));
        });
    }
    private void zScoreStat(){
        try{
            if(statTable==null||statTable.paired)throw new IllegalArgumentException("1-variable STAT required");
            StatisticsTable.Summary summary=statTable.summary();
            if(!(summary.popSdX>0))throw new IllegalArgumentException("Standard deviation must be positive");
            final double mean=summary.meanX,sd=summary.popSdX;
            form("STAT • z score",new String[]{"Value x"},new String[]{number(mean)},v->
                "z = "+number(ProbabilityMath.standardize(numeric(v[0]),mean,sd)));
        }catch(Exception ex){error(ex);}
    }
    /** Key-driven Base-N application. The active number base belongs to the LCD,
     * not a comma-separated conversion form or an Android dialog.
     */
    private void baseN(){
        // A Base-N launch is a full screen-state transition. In particular,
        // HOME, stale table/entry pages and older graph data must not remain
        // mounted behind the new screen (which could be redrawn asynchronously).
        // Build the numerical model before modifying any existing state.
        try{
            BaseNCalculator fresh=new BaseNCalculator(cwProfile);
            fresh.answer(); // validate the initial readout before showing Base-N
            skin.prepareBaseN();
            physicalBase=fresh;
            shift=false;alpha=false;expr.setLength(0);cursor=0;
            error=false;formatResultReady=false;modeMenu=false;
            activeForm=null;activeGrid=null;activeDistribution=null;
            currentMenu=null;keyMenuHandler=null;menuBackStack.clear();choosingMenu=false;
            skin.setKeyPrompt("");refresh();
        }catch(RuntimeException ex){
            Log.e(CRASH_TAG,"Base-N entry failed: cw="+cwProfile,ex);
            physicalBase=null;
            skin.showInfo("BASE-N ERROR","Base-N could not open. Press HOME (CW) or MODE (ES) to select another app.");
        }
    }
    private void insertBase(String token){
        try{physicalBase.insert(token);error=false;refresh();}
        catch(RuntimeException ex){baseError(ex);}
    }
    private void baseError(Exception ex){
        output="Math ERROR";error=true;
        // A physical calculator reports the failure on its LCD, without a mobile toast.
        skin.update(physicalBase.expression(),"Math ERROR", "BASE-N • "+physicalBase.indicator(),
                "",false,false,powered,true,physicalBase.expression().length(),false,false);
    }
    private void changeBase(BaseNMath.Base b){
        try{physicalBase.choose(b);error=false;refresh();}
        catch(RuntimeException ex){baseError(ex);}
    }
    private void baseLogicMenu(boolean cw){
        showKeyMenu(cw?"BASE-N • Logic Operation":"ES • BASE",new String[]{
                "and", "or", "xor", "xnor", "Not(", "Neg(",
                "Decimal(d)","Hexadecimal(h)","Binary(b)","Octal(o)"},i->{
            if(i<4)insertBase(" "+new String[]{"AND","OR","XOR","XNOR"}[i]+" ");
            else if(i<6)insertBase(i==4?"Not(":"Neg(");
            else insertBase(new String[]{"d(","h(","b(","o("}[i-6]);
        });
    }
    private void baseCatalog(){
        showKeyMenu("BASE-N • CATALOG",new String[]{"Hex Value","Base Prefix","Logic Operation"},i->{
            if(i==0)showKeyMenu("BASE-N • Hex Value",new String[]{"A","B","C","D","E","F"},j->insertBase("ABCDEF".substring(j,j+1)));
            else if(i==1)showKeyMenu("BASE-N • Base Prefix",new String[]{"Decimal(d)","Hexadecimal(h)","Binary(b)","Octal(o)"},j->
                    insertBase(new String[]{"d(","h(","b(","o("}[j]));
            else showKeyMenu("BASE-N • Logic Operation",new String[]{"Neg","Not","and","or","xor","xnor"},j->
                    insertBase(j==0?"Neg(":j==1?"Not(":" "+new String[]{"and","or","xor","xnor"}[j-2]+" "));
        });
    }
    private void handlePhysicalBaseKey(String key){
        if("SHIFT".equals(key)){shift=!shift;alpha=false;refresh();return;}
        if("ALPHA".equals(key)){alpha=!alpha;shift=false;refresh();return;}
        if("MODE".equals(key)&&!cwProfile){
            if(shift){shift=false;esSetup();return;}
            modeMenu=true;refresh();return;
        }
        if(cwProfile){
            if("HOME".equals(key)||"BACK".equals(key)){physicalBase=null;cwHome();return;}
            if("SETTINGS".equals(key)){cwSettings();return;}
            if("CATALOG".equals(key)){baseCatalog();return;}
            if("FORMAT".equals(key)){physicalBase.cycle();shift=false;error=false;refresh();return;}
            if("TOOLS".equals(key)||"FUNCTION".equals(key)||"VARIABLE".equals(key))return;
            if(shift){
                shift=false;
                String letter=PhysicalKeyMap.shiftToken(true,key);
                if(letter!=null&&letter.length()==1&&letter.charAt(0)>='a'&&letter.charAt(0)<='f'){
                    insertBase(letter);return;
                }
                refresh();return;
            }
        }else{
            if(shift){
                shift=false;
                if("3".equals(key)){baseLogicMenu(false);return;}
                if("MODE".equals(key)){esSetup();return;}
                refresh();return;
            }
            switch(key){
                case "x²":changeBase(BaseNMath.Base.DEC);return;
                case "xʸ":changeBase(BaseNMath.Base.HEX);return;
                case "log":changeBase(BaseNMath.Base.BIN);return;
                case "ln":changeBase(BaseNMath.Base.OCT);return;
                default:break;
            }
            if(physicalBase.base()==BaseNMath.Base.HEX){
                String letter=null;
                switch(key){case "(-)":letter="A";break;case "°′″":letter="B";break;
                    case "hyp":letter="C";break;case "sin":letter="D";break;
                    case "cos":letter="E";break;case "tan":letter="F";break;default:break;}
                if(letter!=null){insertBase(letter);return;}
            }
        }
        switch(key){
            case "ON":case "AC":physicalBase.clearEntry();error=false;refresh();return;
            case "DEL":physicalBase.backspace();error=false;refresh();return;
            case "EXE":case "OK":case "=":
                try{physicalBase.execute();error=false;refresh();}
                catch(RuntimeException ex){baseError(ex);}return;
            case "×":insertBase("*");return;
            case "÷":insertBase("/");return;
            case "−":insertBase("-");return;
            case "(-)":insertBase("-");return;
            case "+":case "-":case "(":case ")":insertBase(key);return;
            case "UP":case "DOWN":case "LEFT":case "RIGHT":return;
            case ".":case "×10ˣ":case "a b/c":case "x⁻¹":case "√":case "log□":
                baseError(new IllegalArgumentException("Not available in Base-N"));return;
            default:
                if(key.length()==1&&Character.digit(key.charAt(0),16)>=0){insertBase(key);return;}
                return;
        }
    }
    private String bases(int a){return "DEC = "+a+"\nBIN = "+Integer.toBinaryString(a)+"\nOCT = "+Integer.toOctalString(a)+"\nHEX = "+Integer.toHexString(a).toUpperCase(Locale.US);}
    private String[] evaluateTableRow(double x){
        Map<String,Complex> m=new HashMap<>(vars);
        m.put("x",Complex.real(x));
        Map<String,String> functions=functionDefinitions();
        String xText=number(x);
        String f=tableFunctionCell(fFunction,m,functions);
        String g=tableFunctionCell(gFunction,m,functions);
        if(tableType==NumberTable.F_ONLY)return new String[]{xText,f};
        if(tableType==NumberTable.G_ONLY)return new String[]{xText,g};
        return new String[]{xText,f,g};
    }
    private String tableFunctionCell(String definition,Map<String,Complex> values,Map<String,String> functions){
        // An unregistered f/g function leaves the corresponding CW column blank;
        // a single invalid numerical result must not prevent the other column.
        if(definition==null||definition.trim().isEmpty())return "";
        try{
            Complex result=Expression.eval(definition,angle,values,functions);
            return !Double.isFinite(result.re)||!Double.isFinite(result.im)?"ERROR":display.complex(result);
        }catch(RuntimeException ex){return "ERROR";}
    }
    private void refreshNumberTable(){
        int cap=TableDisplayOptions.maximumRows(cwProfile,tableType,enhancedProfile?tableExtendedLimit:0);
        double[] xs=TableRange.values(tableStart,tableEnd,tableStep,cwProfile,tableType,cap);
        String[][] data=new String[xs.length][];
        for(int i=0;i<xs.length;i++)data[i]=evaluateTableRow(xs[i]);
        activeNumberTable=new NumberTable(data,cwProfile?tableType:NumberTable.F_ONLY);
        skin.showNumberTable(activeNumberTable);
    }
    /** The physical ES TABLE generates read-only values after function, Start,
     * End and Step prompts. CW starts in a table and uses TOOLS to configure it. */
    private void table(){
        mode="TABLE";
        if(cwProfile){
            // Original CW Table starts at its number-table screen, not a
            // pre-generated result manufactured from default x/x² functions.
            if(activeNumberTable==null)tableDeleteAll();
            else skin.showNumberTable(activeNumberTable);
            return;
        }
        skin.closeNumberTable();
        form("ES • TABLE",new String[]{"f(x)","Start?","End?","Step?"},
                new String[]{fFunction,number(tableStart),number(tableEnd),number(tableStep)},v->{
                    Map<String,Complex> trial=new HashMap<>(vars);trial.put("x",Complex.real(1));
                    Expression.eval(v[0],angle,trial,functionDefinitions());
                    double a=numeric(v[1]),b=numeric(v[2]),c=numeric(v[3]);
                    TableRange.values(a,b,c,false,NumberTable.F_ONLY,TableDisplayOptions.maximumRows(false,NumberTable.F_ONLY,0));
                    fFunction=v[0];tableStart=a;tableEnd=b;tableStep=c;
                    tableType=NumberTable.F_ONLY;
                    refreshNumberTable();
                    return null;
                });
    }
    /** CW CATALOG on a Table result has a variable-store path for the selected cell.
     * Do not show the unrelated ordinary calculation function catalog here. */
    private void tableCellCatalog(){
        if(activeNumberTable==null)return;
        showKeyMenu("CATALOG",new String[]{"A="},index->{
            showKeyMenu("A=",new String[]{"Store"},chosen->{
                if(chosen!=0)return;
                String[] targets={"A","B","C","D","E","F","x","y","z"};
                showKeyMenu("Store",targets,i->{
                    String value=activeNumberTable.value(activeNumberTable.row(),activeNumberTable.col());
                    if(value.isEmpty()||"ERROR".equals(value)){error(new IllegalArgumentException("Select a numeric cell"));return;}
                    try{Complex parsed=Expression.eval(value,angle,vars,functionDefinitions());
                        vars.put(targets[i].toLowerCase(Locale.US),parsed);store();skin.showNumberTable(activeNumberTable);
                    }catch(Exception ex){error(ex);}
                });
            });
        });
    }
    private void tableTools(){
        if(!cwProfile){return;}
        // Original CW: Table Range is the first TOOLS entry.
        showKeyMenu("TABLE • TOOLS",new String[]{"Table Range","Define f(x)/g(x)",
                "Table Type","Edit","Recalculate"},item->{
            switch(item){
                case 0:tableRangeEditor();break;
                case 1:showKeyMenu("Define f(x)/g(x)",new String[]{"Define f(x)","Define g(x)"},
                        i->defineFunction(i==0));break;
                case 2:tableTypeMenu();break;
                case 3:tableEditMenu();break;
                case 4:recalculateTableCells();break;
                default:break;
            }
        });
    }
    private void tableRangeEditor(){
        form("TABLE • Range",new String[]{"Start","End","Step"},
            new String[]{number(tableStart),number(tableEnd),number(tableStep)},v->{
                double a=numeric(v[0]),b=numeric(v[1]),c=numeric(v[2]);
                TableRange.values(a,b,c,true,tableType,TableDisplayOptions.maximumRows(true,tableType,enhancedProfile?tableExtendedLimit:0));
                tableStart=a;tableEnd=b;tableStep=c;
                refreshNumberTable();
                return null;
            });
        activeForm.tableRangeParameters=true;
        activeForm.replaceInitialValue=true;
        refreshEntry();
    }
    private void tableTypeMenu(){
        showKeyMenu("TABLE • Table Type",new String[]{"f(x)/g(x)","f(x)","g(x)"},i->{
            // A Table Type change clears existing calculated x/f(x)/g(x)
            // rows in the physical CW. Keep the range settings and functions.
            tableType=i;
            tableDeleteAll();
        });
    }
    private void tableEditMenu(){
        // CW Edit submenu contains row insertion and Delete All. Row deletion
        // uses the DEL key, and editing x uses EXE on the highlighted x cell.
        showKeyMenu("TABLE • Edit",new String[]{"Insert Row","Delete All"},i->{
            if(i==0)tableInsertRow();else tableDeleteAll();
        });
    }
    private void editTableX(String firstKey){
        if(activeNumberTable==null)return;
        int selected=activeNumberTable.row();
        String prior=activeNumberTable.value(selected,0);
        String initial=firstKey==null?prior:firstKey;
        form("TABLE • x("+(selected+1)+")",new String[]{"x value"},
                new String[]{initial},v->{
                    if(v[0].trim().isEmpty()){
                        activeNumberTable.replaceRow(selected,new String[activeNumberTable.columns()]);
                    }else{
                        double x=numeric(v[0]);
                        if(!Double.isFinite(x))throw new IllegalArgumentException("Finite x required");
                        activeNumberTable.replaceRow(selected,evaluateTableRow(x));
                    }
                    extendTableWhenLastXEntered(selected);
                    activeNumberTable.select(selected,0);
                    skin.showNumberTable(activeNumberTable);
                    return null;
                });
        activeForm.tableCellParameters=true;
        activeForm.replaceInitialValue=true;
        refreshEntry();
    }
    private void tableInsertRow(){
        if(activeNumberTable==null)return;
        try{
            int selected=activeNumberTable.row();
            activeNumberTable.insertRow(selected,new String[activeNumberTable.columns()],
                    TableDisplayOptions.maximumRows(true,tableType,enhancedProfile?tableExtendedLimit:0));
            skin.showNumberTable(activeNumberTable);
        }catch(Exception ex){error(ex);}
    }
    private void tableDeleteRow(){
        if(activeNumberTable==null)return;
        try{activeNumberTable.deleteRow(activeNumberTable.row());
            skin.showNumberTable(activeNumberTable);
        }catch(Exception ex){error(ex);}
    }
    private void tableDeleteAll(){
        // Physical CW starts with four editable blank x rows, not a one-row 1/1 table.
        String[][] blanks=new String[4][tableType==NumberTable.BOTH?3:2];
        for(int i=0;i<blanks.length;i++)java.util.Arrays.fill(blanks[i],"");
        activeNumberTable=new NumberTable(blanks,tableType);
        skin.showNumberTable(activeNumberTable);
    }
    private void extendTableWhenLastXEntered(int row){
        if(activeNumberTable==null||row!=activeNumberTable.rows()-1||
                activeNumberTable.value(row,0).isEmpty())return;
        int limit=TableDisplayOptions.maximumRows(true,tableType,enhancedProfile?tableExtendedLimit:0);
        if(activeNumberTable.rows()<limit){
            String[] blank=new String[activeNumberTable.columns()];
            java.util.Arrays.fill(blank,"");
            activeNumberTable.insertRow(activeNumberTable.rows(),blank,limit);
            activeNumberTable.select(row,0);
        }
    }
    private void clearFunctionDefinitions(){
        fFunction="";gFunction="";
        getPreferences(0).edit().putString("fFunction","").putString("gFunction","").apply();
    }
    private void clearCWTableOnAC(){
        // Published CW data-retention rule: AC discards f/g definitions and
        // table rows but keeps the range and Table Type settings.
        clearFunctionDefinitions();tableDeleteAll();
    }
    private void tableStepValue(boolean plus){
        if(activeNumberTable==null||activeNumberTable.col()!=0||activeNumberTable.row()==0)return;
        try{
            int r=activeNumberTable.row();String previous=activeNumberTable.value(r-1,0);
            if(previous.isEmpty())return;
            double x=numeric(previous)+(plus?tableStep:-tableStep);
            activeNumberTable.replaceRow(r,evaluateTableRow(x));
            extendTableWhenLastXEntered(r);
            skin.showNumberTable(activeNumberTable);
        }catch(Exception ex){error(ex);}
    }
    private void recalculateTableCells(){
        if(activeNumberTable==null){table();return;}
        try{
            for(int i=0;i<activeNumberTable.rows();i++){
                String x=activeNumberTable.value(i,0);
                if(!x.isEmpty())activeNumberTable.replaceRow(i,evaluateTableRow(numeric(x)));
            }
            skin.showNumberTable(activeNumberTable);
        }catch(Exception ex){error(ex);}
    }
    private void vector(){
        int registers=cwProfile?4:3;
        String[] options=new String[registers+1];
        for(int i=0;i<registers;i++){
            String id="Vct"+(char)('A'+i);
            double[] data=vectors.get(id);
            options[i]=id+"   "+(data==null?"None":data.length+"D");
        }
        options[registers]="Vector Operations";
        showKeyMenu(cwProfile?"VECTOR • VARIABLES":"ES VECTOR • SELECT",options,n->{
            if(n==registers)vectorOperations();
            else editVector("Vct"+(char)('A'+n));
        });
    }
    /** Operations consume the registers the user entered on the calculator grid,
     * never an unrelated CSV prompt. Matrices/vectors keep distinct profile limits. */
    private void vectorOperations(){
        String[] ops={"VctA · VctB","VctA × VctB (3D)","|VctA|","Unit(VctA)",
                "Angle(VctA,VctB)","VctA + VctB","VctA − VctB","k × VctA",
                "VctA • Edit","VctB • Edit","VctC • Edit","VctD • Edit (CW)","View registers"};
        showKeyMenu("VECTOR • OPERATIONS",ops,n->{
            if(n>=8){
                if(n==12){showSavedVectors();return;}
                if(n==11&&!cwProfile){setAnswer("VctD exists in CW style only");return;}
                editVector("Vct"+new String[]{"A","B","C","D"}[n-8]);return;
            }
            try{
                double[] a=vectors.get("VctA"),b=vectors.get("VctB");
                if(a==null)throw new IllegalArgumentException("Define VctA using TOOLS before calculating");
                if((n==0||n==1||n==4||n==5||n==6)&&b==null)
                    throw new IllegalArgumentException("Define VctB using TOOLS before calculating");
                if(n==7){
                    form("k × VctA",new String[]{"Scalar k"},new String[]{"2"},v->{
                        double[] r=VectorMath.scale(a,numeric(v[0]));
                        vectors.put("VctAns",r);return "VctAns = "+Arrays.toString(r);
                    });return;
                }
                double[] result=null;double scalar=Double.NaN;
                switch(n){
                    case 0:scalar=VectorMath.dot(a,b);break;
                    case 1:result=VectorMath.cross(a,b);break;
                    case 2:scalar=VectorMath.magnitude(a);break;
                    case 3:result=VectorMath.unit(a);break;
                    case 4:
                        double rad=VectorMath.angle(a,b);
                        scalar=angle==Expression.Angle.DEG?Math.toDegrees(rad):
                            angle==Expression.Angle.GRAD?rad*200/Math.PI:rad;break;
                    case 5:result=VectorMath.add(a,b);break;
                    case 6:result=VectorMath.subtract(a,b);break;
                    default:throw new IllegalArgumentException("Unknown vector operation");
                }
                if(result!=null){vectors.put("VctAns",result);
                    skin.showResultPages("VctAns",new String[]{Arrays.toString(result)});
                }else{accept(Complex.real(scalar));
                    skin.showResultPages("VECTOR • RESULT",new String[]{number(scalar)+(n==4?" "+angle:"")});}
            }catch(Exception ex){error(ex);}
        });
    }
    private void editVector(String name){
        final double[] previous=vectors.get(name);
        if(cwProfile&&previous!=null){
            showKeyMenu(name+" • STORED",new String[]{"Edit","Define New","View"},index->{
                if(index==0)openVectorEditor(name,previous.length,previous);
                else if(index==1)vectorDimensions(name);
                else skin.showInfo(name,Arrays.toString(previous));
            });
        }else vectorDimensions(name);
    }
    private void vectorDimensions(String name){
        if(cwProfile){
            showKeyMenu(name+" • Dimension?",new String[]{"Dimensions","Confirm"},index->{
                if(index==0)showKeyMenu("Dimensions",new String[]{"2 Dimensions","3 Dimensions"},choice->
                    openVectorDimensionConfirm(name,choice+2));
                else openVectorEditor(name,2,null);
            });
        }else{
            showKeyMenu(name+" • VECTOR SIZE",new String[]{"2 dimensions","3 dimensions"},choice->
                openVectorEditor(name,choice+2,null));
        }
    }
    private void openVectorDimensionConfirm(String name,int dimensions){
        showKeyMenu(name+" • Dimension?",new String[]{dimensions+" Dimensions","Confirm"},index->{
            if(index==0)vectorDimensions(name);
            else openVectorEditor(name,dimensions,null);
        });
        skin.setMenuSelection(1);
    }
    private void openVectorEditor(String name,int count,double[] old){
        CalculatorGrid grid=new CalculatorGrid(count,"value");
        if(old!=null&&old.length==count){
            double[][] values=new double[count][1];
            for(int i=0;i<count;i++)values[i][0]=old[i];grid.load(values);
        }
        showGrid(name+" • VECTOR EDITOR",grid,values->{
            double[] vector=new double[count];
            for(int i=0;i<count;i++)vector[i]=values[i][0];
            vectors.put(name,vector);persistRegisters();
            return new String[]{name+" stored ("+count+"D)"};
        },true);
    }
    private void showSavedVectors(){
        StringBuilder s=new StringBuilder();for(String id:new String[]{"VctA","VctB","VctC","VctD","VctAns"}){
            s.append(id).append(": ").append(vectors.containsKey(id)?Arrays.toString(vectors.get(id)):"(not stored)").append('\n');
        }
        skin.showInfo("SAVED VECTORS",s.toString());
    }
    private void calculus(boolean unused){form("∫ Numerical definite integral",new String[]{"f(x)","Lower bound a","Upper bound b"},
            new String[]{"x^2","0","3"},v->{return "∫ = "+number(CalculusMath.integral(v[0],numeric(v[1]),numeric(v[2]),angle));});}
    private void derivative(){form("d/dx Numerical derivative",new String[]{"f(x)","At x ="},new String[]{"x^3","2"},
            v->{return "f′(x) ≈ "+number(CalculusMath.derivative(v[0],numeric(v[1]),angle));});}
    private void sigma(){form("Σ Discrete summation",new String[]{"f(x)","Start integer","End integer"},new String[]{"x^2","1","5"},v->{
        return "Σ = "+number(CalculusMath.sigma(v[0],Integer.parseInt(v[1]),Integer.parseInt(v[2]),angle));
    });}
    /** Permutation/combination are infix operations on the physical ES.
     * Example: 10 SHIFT × 4 = 5040. The number already entered is n; only
     * the next typed number is r. Catalog/accessibility keys use the same path.
     */
    private void combination(boolean choose){
        insert(CombinatoricsNotation.operator(choose));
    }
    private void calculateSubstitution(){form("CALC • substitute X",new String[]{"Expression containing x","Value for x"},new String[]{expr.length()==0?"x^2+1":expr.toString(),"2"},v->{
        Map<String,Complex> m=new HashMap<>(vars);m.put("x",Complex.real(numeric(v[1])));Complex c=Expression.eval(v[0],angle,m);accept(c);return "Result = "+c;
    });}
    /** Original ES: SHIFT+CALC SOLVE acts on the existing expression and
     * defaults to x; the CW has separate Equation > Solver screens. */
    private void solveNumeric(){
        final String equation=expr.length()==0?"x^2-2":expr.toString();
        form("ES • SOLVE",new String[]{"Initial value of X?"},new String[]{"1"},v->{
            EquationSolver.Result r=EquationSolver.solve(equation,"x",numeric(v[0]),angle,evaluationVariables(),100);
            if(!r.converged)throw new ArithmeticException("Can't Solve — change initial value");
            vars.put("x",Complex.real(r.root));store();
            return "X = "+number(r.root)+"\nL-R = "+number(r.residual);
        });
    }
    private void cwSolverEquationEntry(){
        cwSolverLast=null;
        form("SOLVER • Equation",new String[]{"Enter an equation"},new String[]{cwSolverEquation},v->{
            String input=v[0].trim();
            if(input.isEmpty())throw new IllegalArgumentException("Enter equation");
            // Enforce the CW equation grammar before opening Solve Target.
            if(input.chars().filter(ch->ch=='=').count()>1||
                    input.startsWith("=")||input.endsWith("="))
                throw new IllegalArgumentException("Syntax ERROR: expected one equality");
            if(EquationSolver.variables(input).length==0)
                throw new IllegalArgumentException("Variable ERROR: enter A-F or x/y/z");
            cwSolverEquation=input;
            cwSolverTargetMenu();return null;
        });
    }
    private void cwSolverTargetMenu(){
        String[] found=EquationSolver.variables(cwSolverEquation);
        if(found.length==0)throw new IllegalArgumentException("Variable ERROR");
        showKeyMenu("Solve Target",found,i->{
            cwSolverTarget=found[i];
            // On first solve, CW shows the current stored variable as its guess.
            if(cwSolverLast==null){
                Complex stored=vars.get(cwSolverTarget);
                cwSolverGuess=stored==null?0:stored.re;
            }
            cwSolverInitialValue();
        });
        for(int i=0;i<found.length;i++)if(found[i].equals(cwSolverTarget)){
            skin.setMenuSelection(i);break;
        }
    }
    private void cwSolverInitialValue(){
        form("SOLVER • Initial Value",new String[]{cwSolverTarget+" ="},
            new String[]{number(cwSolverGuess)},v->{
                cwSolverGuess=numeric(v[0]);
                cwSolverExecute(100);return null;
            });
    }
    private void cwSolverExecute(int steps){
        cwSolverIteration=Double.NaN;
        cwSolverSolveFrom(cwSolverGuess,steps);
    }
    private void cwSolverContinue(int steps){
        if(!Double.isFinite(cwSolverIteration)){cwSolverInitialValue();return;}
        cwSolverSolveFrom(cwSolverIteration,steps);
    }
    private void cwSolverSolveFrom(double startingValue,int steps){
        try{
            EquationSolver.Result result=EquationSolver.solve(cwSolverEquation,cwSolverTarget,startingValue,
                angle,evaluationVariables(),steps);
            if(!result.converged){
                // Continuation uses the latest iterate, but a successful solve
                // keeps the user's original input guess for returning via BACK.
                cwSolverIteration=result.root;
                showKeyMenu("Can't Solve",new String[]{"Continue","Exit"},i->{
                    if(i==0)cwSolverContinue(100);
                    else{cwSolverIteration=Double.NaN;cwSolverInitialValue();}
                });return;
            }
            cwSolverIteration=Double.NaN;
            cwSolverLast=result;
            vars.put(result.variable,Complex.real(result.root));store();
            setAnswer(result.variable+" = "+number(result.root));
            skin.showResultPages("SOLVER • RESULT",new String[]{
                result.variable+" = "+number(result.root)+"\nL-R = "+number(result.residual)});
        }catch(Exception ex){error(ex);}
    }
    private void sexagesimal(){form("DMS • degrees / minutes / seconds",new String[]{"Decimal degrees OR d,m,s","Type: decimal or dms"},new String[]{"12.5","decimal"},v->{
        if(v[1].equalsIgnoreCase("decimal")){
            double x=numeric(v[0]);int d=(int)Math.floor(Math.abs(x));double minutes=(Math.abs(x)-d)*60;int m=(int)Math.floor(minutes);double seconds=(minutes-m)*60;
            return (x<0?"−":"")+d+"° "+m+"′ "+number(seconds)+"″";
        }
        double[] a=csv(v[0]);if(a.length!=3)throw new IllegalArgumentException("Enter d,m,s separated by commas");
        if(a[1]<0||a[1]>=60||a[2]<0||a[2]>=60)throw new IllegalArgumentException("0 ≤ minutes,seconds < 60");
        return "Degrees = "+number(Math.copySign(Math.abs(a[0])+a[1]/60+a[2]/3600,a[0]));
    });}
    private void recall(){
        String[] names={"A","B","C","D","E","F","X","Y","M"};
        showKeyMenu("RCL • recall memory", names, i ->insert(names[i].toLowerCase(Locale.US)));
    }
    private void saveMemory(){
        String[] names={"A","B","C","D","E","F","X","Y","M"};
        showKeyMenu("STO • store answer in", names, i ->{
            vars.put(names[i].toLowerCase(Locale.US),last);store();setAnswer("Stored "+names[i]+" = "+last);
        });
    }
    private void adjustMemory(int direction){
        Complex m=vars.get("m");Complex r=m.add(last.scale(direction));vars.put("m",r);store();setAnswer("M = "+r);
    }
    private void toggleFraction(){
        if(Math.abs(last.im)>1e-10){setAnswer("Fraction conversion: real only");return;}
        fraction=!fraction;
        setAnswer(fraction?FractionMath.format(last.re,fractionMixedPref,display.format(last.re)):
                display.complex(last));
    }
    /** fx-991ES: SHIFT+S⇔D toggles improper / mixed result form. */
    private void toggleMixedImproperResult(){
        fractionMixedPref=!fractionMixedPref;
        getPreferences(0).edit().putBoolean("fractionMixed",fractionMixedPref).apply();
        if(Math.abs(last.im)<1e-10){
            fraction=true;
            setAnswer(FractionMath.format(last.re,fractionMixedPref,display.format(last.re)));
        }
    }
    private void setFractionResultPreference(boolean mixed){
        fractionMixedPref=mixed;
        getPreferences(0).edit().putBoolean("fractionMixed",mixed).apply();
        setAnswer("Fraction result: "+(mixed?"Mixed":"Improper"));
    }
    private void showEngineering(){
        if(Math.abs(last.im)>1e-10){setAnswer(last.toString());return;}
        double value=last.re;
        if(value==0){setAnswer("0");return;}
        int exponent=(int)(Math.floor(Math.log10(Math.abs(value))/3)*3);
        setAnswer(number(value/Math.pow(10,exponent))+" ×10^"+exponent);
    }
    private void displayPrecision(){
        form("Persistent display mode",new String[]{"Mode: NORM1, NORM2, FIX or SCI","Digits: FIX 0–9 decimal places, SCI 1–10 significant digits"},
                new String[]{display.mode().name(),Integer.toString(display.digits())},v->{
                    DisplayFormat.Mode format=DisplayFormat.Mode.valueOf(v[0].toUpperCase(Locale.US));
                    int digits=Integer.parseInt(v[1]);display.set(format,digits);
                    getPreferences(0).edit().putString("formatMode",format.name()).putInt("formatDigits",digits).apply();
                    return "Display mode saved: "+format+" / "+digits+"\nCurrent result: "+display.complex(last);
                });
    }
    /** Unlike ES, the CW has a CATALOG key with categorized, app-filtered commands. */
    private void catalog(){
        if(cwProfile&&"SPREADSHEET".equals(mode)&&skin.isSheetOpen()&&activeForm==null){
            spreadsheetCellCatalog();return;
        }
        CatalogModel.Item root=CatalogModel.root(mode,cwProfile,statTable!=null&&statTable.paired);
        if(root.children.isEmpty()){setAnswer("CATALOG not available in Base-N");return;}
        showCatalogNode(root);
    }
    private void showCatalogNode(CatalogModel.Item node){
        if(!node.isGroup()){catalogAction(node.action);return;}
        boolean[] children=new boolean[node.children.size()];
        for(int i=0;i<children.length;i++)children[i]=node.child(i).isGroup();
        showKeyMenu((enhancedProfile?"ADVANCED • ":cwProfile?"CW • ":"")+node.label,node.entries(),children,
                i->showCatalogNode(node.child(i)));
    }
    private void catalogInsert(String token){
        if(activeForm!=null){formInsert(token);return;}
        // CATALOG and the physical keypad must create identical editable
        // MathIO templates. A raw function prefix is NOT an editable template.
        if(naturalDisplay){
            switch(token){
                case "10^(":mathTransaction(MathIOEditingSession::tenPower);return;
                case "logab(":insertMathTemplate("logab(,)",6);return;
                case "root(":case "nroot(":insertMathTemplate("nroot(,)",6);return;
                case "sqrt(":insertMathTemplate("sqrt()",5);return;
                case "cbrt(":insertMathTemplate("cbrt()",5);return;
                case "abs(":insertMathTemplate("abs()",4);return;
            }
        }
        insert(token);
    }
    private void catalogAction(String action){
        if(action.startsWith("INSERT:")){catalogInsert(action.substring(7));return;}
        if(action.startsWith("STAT_VALUE:")){statisticsCatalogValue(action.substring(11));return;}
        if(action.startsWith("CAT_CONST:")){
            String[] parts=action.substring(10).split(":");
            catalogInsert(Double.toString(CwCatalogData.constant(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]))));
            return;
        }
        if(action.startsWith("CAT_CONVERT:")){
            String[] parts=action.substring(12).split(":");
            int c=Integer.parseInt(parts[0]),i=Integer.parseInt(parts[1]);
            try{
                if(activeForm!=null){
                    String prior=activeForm.values[activeForm.field];
                    activeForm.values[activeForm.field]=CwCatalogData.applyExpression(c,i,prior);
                    activeForm.caret=activeForm.values[activeForm.field].length();refreshEntry();
                }else{
                    String next=CwCatalogData.applyExpression(c,i,expr.toString());
                    editUndo.record(expr.toString(),cursor);expr.setLength(0);expr.append(next);
                    cursor=expr.length();refresh();
                }
            }catch(Exception ex){error(ex);}
            return;
        }
        switch(action){
            case "DERIVATIVE":if(activeForm==null&&naturalDisplay)mathTransaction(MathIOEditingSession::derivative);
                else derivative();break;
            case "INTEGRAL":if(activeForm==null&&naturalDisplay)mathTransaction(MathIOEditingSession::integral);
                else calculus(false);break;
            case "SUMMATION":if(activeForm==null&&naturalDisplay)mathTransaction(MathIOEditingSession::summation);
                else sigma();break;
            case "RECT_TO_POLAR":case "POLAR_TO_RECT":
                coordinateForm(action.equals("RECT_TO_POLAR"));break;
            case "SEXAGESIMAL":sexagesimal();break;
            case "RANDOM_INTEGER":catalogInsert("ranint(");break;
            case "ROUND_OFF":catalogInsert("rnd(");break;
            case "CONSTANTS":constants();break;
            case "CONVERSIONS":conversions();break;
            case "STAT_RESULTS":statsTools();break;
            case "STAT_REG":statRegressionMenu();break;
            case "STAT_NORM":normalStat();break;
            case "STAT_STANDARDIZE":zScoreStat();break;
            case "STAT_ESTIMATE":statEstimateMenu();break;
            case "MATRIX_TOOLS":matrixOperations();break;
            case "VECTOR_TOOLS":vectorOperations();break;
            case "MATRIX_A":catalogInsert("MatA");break;
            case "MATRIX_B":catalogInsert("MatB");break;
            case "MATRIX_C":catalogInsert("MatC");break;
            case "MATRIX_D":catalogInsert("MatD");break;
            case "MATRIX_ANS":catalogInsert("MatAns");break;
            case "VECTOR_A":catalogInsert("VctA");break;
            case "VECTOR_B":catalogInsert("VctB");break;
            case "VECTOR_C":catalogInsert("VctC");break;
            case "VECTOR_D":catalogInsert("VctD");break;
            case "VECTOR_ANS":catalogInsert("VctAns");break;
            case "SHEET_GRAB":spreadsheetGrab();break;
            case "DEFINE_F":defineFunction(true);break;
            case "DEFINE_G":defineFunction(false);break;
            default:setAnswer("Unsupported command: "+action);
        }
    }
    private void statisticsCatalogValue(String name){
        try{
            if(statTable==null)throw new IllegalArgumentException("Enter STAT observations first");
            StatisticsTable.Summary r=statTable.summary();
            if((name.equals("q1")||name.equals("median")||name.equals("q3"))&&
                    (!cwProfile||statTable.paired))
                throw new IllegalArgumentException("Q1, Med and Q3 require CW 1-Variable STAT");
            double value;
            switch(name){
                case "sumX":value=r.sumX;break;case "sumX2":value=r.sumX2;break;
                case "sumX3":value=r.sumX3;break;case "sumX4":value=r.sumX4;break;
                case "sumY":value=r.sumY;break;case "sumY2":value=r.sumY2;break;
                case "sumXY":value=r.sumXY;break;case "sumX2Y":value=r.sumX2Y;break;
                case "meanX":value=r.meanX;break;case "meanY":value=r.meanY;break;
                case "popVarX":value=r.popVarX;break;case "popVarY":value=r.popVarY;break;
                case "sampleVarX":value=r.sampleVarX;break;case "sampleVarY":value=r.sampleVarY;break;
                case "popSdX":value=r.popSdX;break;case "popSdY":value=r.popSdY;break;
                case "sampleSdX":value=r.sampleSdX;break;case "sampleSdY":value=r.sampleSdY;break;
                case "n":value=r.n;break;case "minX":value=r.minX;break;
                case "maxX":value=r.maxX;break;case "minY":value=r.minY;break;
                case "maxY":value=r.maxY;break;
                case "q1":value=r.q1;break;case "median":value=r.median;break;
                case "q3":value=r.q3;break;
                case "regA":case "regB":case "regC":case "regR":{
                    if(!statTable.paired)throw new IllegalArgumentException("Regression requires 2-variable STAT");
                    double[] reg=statTable.regression(selectedStatRegression);
                    int index=name.equals("regA")?0:name.equals("regB")?1:2;
                    if(index>=reg.length||(name.equals("regC")&&!selectedStatRegression.equals("QUADRATIC"))||
                            (name.equals("regR")&&selectedStatRegression.equals("QUADRATIC")))
                        throw new IllegalArgumentException("Not available for the selected regression");
                    value=reg[index];break;
                }
                default:throw new IllegalArgumentException("Unknown STAT variable");
            }
            if(!Double.isFinite(value))throw new IllegalArgumentException("Statistic undefined for current observations");
            if(statCalcActive){
                // In both ES STAT Calc and CW Statistics Calc the menu inserts
                // a live statistical variable, rather than opening a help popup.
                insert(StatisticsExpressions.token(name));
            }else if(cwProfile){
                enterStatisticsCalc();insert(StatisticsExpressions.token(name));
            }else{
                // ES editor key sequences should normally use AC to Calc first.
                // Preserve the table and enter Calc if the menu was opened early.
                enterStatisticsCalc();insert(StatisticsExpressions.token(name));
            }
        }catch(Exception ex){error(ex);}
    }
    private void coordinateForm(boolean polar){
        form(polar?"Pol( • Rect to Polar":"Rec( • Polar to Rect",
            new String[]{polar?"x":"r",polar?"y":"θ"},new String[]{"3","4"},v->{
                double a=numeric(v[0]),b=numeric(v[1]);
                if(polar){double angleRad=Math.atan2(b,a);
                    double theta=angle==Expression.Angle.DEG?Math.toDegrees(angleRad):
                        angle==Expression.Angle.GRAD?angleRad*200/Math.PI:angleRad;
                    vars.put("x",Complex.real(Math.hypot(a,b)));vars.put("y",Complex.real(theta));store();
                    return "r="+number(Math.hypot(a,b))+"   θ="+number(theta);
                }
                double rad=angle==Expression.Angle.DEG?Math.toRadians(b):
                    angle==Expression.Angle.GRAD?b*Math.PI/200:b;
                double x=a*Math.cos(rad),y=a*Math.sin(rad);
                vars.put("x",Complex.real(x));vars.put("y",Complex.real(y));store();
                return "x="+number(x)+"   y="+number(y);
            });
    }
    private void constants(){
        String[] labels=new String[ScientificConstants.NAMES.length];
        for(int i=0;i<labels.length;i++)labels[i]=String.format(Locale.US,"%02d • %s (%s)",i+1,ScientificConstants.NAMES[i],ScientificConstants.UNITS[i]);
        showKeyMenu("Scientific constants • current CODATA", labels, n ->{
            double value=ScientificConstants.VALUES[n];insert(Double.toString(value));setAnswer(ScientificConstants.NAMES[n]+" = "+value);
        });
    }
    private void conversions(){
        showKeyMenu("Unit conversions", UnitConversions.NAMES, n ->form("Convert "+UnitConversions.NAMES[n],
                new String[]{"Input value"},new String[]{"1"},v->{return UnitConversions.NAMES[n]+" = "+number(UnitConversions.convert(n,numeric(v[0])));}));
    }
    private void coordinates(){form("Coordinate conversion",new String[]{"Type: pol or rec","First value (x or r)","Second value (y or θ)"},new String[]{"pol","3","4"},v->{
        double a=numeric(v[1]),b=numeric(v[2]);
        if(v[0].equalsIgnoreCase("pol")){
            double angleRad=Math.atan2(b,a);double theta=angle==Expression.Angle.DEG?Math.toDegrees(angleRad):angle==Expression.Angle.GRAD?angleRad*200/Math.PI:angleRad;
            return "r = "+number(Math.hypot(a,b))+"\nθ = "+number(theta)+" "+angle;
        }
        if(!v[0].equalsIgnoreCase("rec"))throw new IllegalArgumentException("Type pol or rec");
        double t=angle==Expression.Angle.DEG?Math.toRadians(b):angle==Expression.Angle.GRAD?b*Math.PI/200:b;
        return "x = "+number(a*Math.cos(t))+"\ny = "+number(a*Math.sin(t));
    });}
    private void help(String file){
        WebView web=new WebView(this);web.getSettings().setJavaScriptEnabled(false);
        web.loadUrl("file:///android_asset/"+file);
        new AlertDialog.Builder(this).setTitle(file.equals("guide.html")?"User Guide":file.equals("audit.html")?"Feature Audit":"Function Reference")
                .setView(web).setPositiveButton("Close",(d,n)->web.destroy()).show();
    }
    @Override public void onBackPressed(){
        if(commercialScreen!=null){closeCommercialCalculator();return;}
        if(skin!=null&&skin.isProfileChooserOpen())return;
        if(skin!=null&&skin.isInfoOpen()){skin.closeInfo();return;}
        if(skin!=null&&skin.isMenuOpen()){skin.closeMenu();return;}
        if(skin!=null&&skin.isEnhancedGraphOpen()){
            skin.closeEnhancedGraph();return;
        }
        if(activeForm!=null){activeForm=null;skin.closeEntry();return;}
        if(skin!=null&&skin.isHomeOpen()){skin.closeHome();return;}
        if(skin!=null&&skin.isSheetOpen()){skin.closeSheet();return;}
        if(skin!=null&&skin.isPlotOpen()){skin.closePlot();return;}
        if(!expr.toString().isEmpty()){expr.setLength(0);cursor=0;setAnswer("0");}
        else super.onBackPressed();
    }
}
