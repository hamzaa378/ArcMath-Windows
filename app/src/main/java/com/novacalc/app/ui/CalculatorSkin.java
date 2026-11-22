package com.novacalc.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.util.Log;
import com.novacalc.app.math.BaseNLcdLayout;
import com.novacalc.app.math.LcdTextViewport;
import com.novacalc.app.math.LcdNumericPreview;
import com.novacalc.app.math.PhysicalKeyMap;
import com.novacalc.app.math.PhoneTypography;
import com.novacalc.app.math.StatisticsTable;
import com.novacalc.app.math.CalculatorGrid;
import com.novacalc.app.math.CwCoefficientScreen;
import com.novacalc.app.math.CwModeEditorLayout;
import com.novacalc.app.math.NaturalMathLayout;
import com.novacalc.app.math.NavigationPad;
import com.novacalc.app.math.MathBoxTable;
import com.novacalc.app.math.CWMath;
import com.novacalc.app.math.CwLcdIndicators;
import com.novacalc.app.math.DisplayFormat;
import com.novacalc.app.math.CombinatoricsNotation;
import com.novacalc.app.math.CasioDisplayNotation;
import com.novacalc.app.math.NumberTable;
import com.novacalc.app.math.TableDisplayOptions;
import com.novacalc.app.math.DistributionList;
import com.novacalc.app.math.EnhancedGraphWorkspace;
import com.novacalc.app.math.EnhancedUiPalette;

import java.util.ArrayList;
import java.util.List;

/**
 * A full-viewport, key-operated scientific calculator face.
 * All rendering is original vector artwork. No navigation/footer controls exist
 * outside the calculator: HOME, MODE, SETTINGS and SHIFT own their interactions.
 * The logical face is stretched to the available safe Android viewport, rather
 * than centred inside an aspect-ratio letterbox; touch hitboxes use the same map.
 */
public final class CalculatorSkin extends View {
    public interface KeyListener { void onKey(String key); }
    private static final int ES_W=420,ES_H=875,WIDE_W=900,WIDE_H=480;
    private static final int GOLD=Color.rgb(232,196,98),PINK=Color.rgb(236,129,161);
    private static final int LCD_ES=Color.rgb(189,206,184),LCD_CW=Color.rgb(207,216,206);
    private static final int WHITE=Color.rgb(243,244,246),ES_DARK=Color.rgb(42,52,81);
    // The original non-Plus ES uses a silver-blue housing and dark navy
    // numerals, not the charcoal housing of the Menu calculator.
    private static final int ES_SHELL=Color.rgb(163,175,187),ES_LIGHT=Color.rgb(218,226,231);
    private static final int CW_DARK=Color.rgb(35,37,41);
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ArrayList<Key> keys=new ArrayList<>();
    private final KeyListener listener;
    private final RectF navigation=new RectF(0,0,0,0);
    private final RectF lcd=new RectF(0,0,0,0);
    private String expression="",result="0",mode="COMP",angle="DEG";
    private int mathSelectionStart=-1,mathSelectionEnd=-1;
    private NaturalMathLayout.Plan mathTapPlan;
    private float mathTapLeft,mathTapBaseline,mathTapScale,mathTapScroll,mathTapTop,mathTapBottom;
    private int cursor=0;
    private int lcdValuePage=0;
    private String lcdValueIdentity="";
    private String lcdSelectedIdentity="";
    private int lcdSelectedPage=0;
    private boolean overwrite, modeMenu, shift, alpha, powered=true, displayError;
    private boolean naturalDisplay=true,naturalOutput=true;
    private DisplayFormat.Mode cwNumberFormat=DisplayFormat.Mode.NORM1;
    private boolean cwEngineeringIndicator=false,cwPolarIndicator=false;
    private boolean cwHistoryPrevious=false,cwHistoryNext=false;
    private String keyPrompt="";
    private boolean vibration=true,sound=false,cw=false,wide=false,homeOpen=false;
    private boolean enhancedProfile=false;
    private boolean advancedStudioHome=false;
    private boolean profileChooser=false,menuOpen=false,entryOpen=false,infoOpen=false;
    private String entryActionLabel="Execute";
    private String infoTitle="", infoText="";
    private boolean statisticsResultsOpen=false;
    private String statisticsResultsTitle="";
    private String[] statisticsResultsLabels=new String[0],statisticsResultsValues=new String[0];
    private int statisticsResultsOffset=0;
    private int infoOffset=0;
    private String menuTitle="",entryTitle="",entryPrompt="",entryText="";
    private String[] menuItems=new String[0];
    private boolean[] menuChildren=new boolean[0];
    private int menuIndex=0,entryStep=0,entryTotal=0,entryCursor=0;
    private boolean menuWrap=true;
    private boolean entryExecuteSelected=false;
    private boolean entryDistributionParameters=false;
    private String[] entryDistributionLabels=new String[0],entryDistributionValues=new String[0];
    private int homeIndex=0;
    private StatisticsTable statTable;
    private boolean statOpen=false,variableOpen=false;
    private boolean statTyping=false;
    private String statBuffer="";
    private String[] variableNames=new String[0],variableValues=new String[0];
    private int variableIndex=0;
    private CalculatorGrid numericGrid;
    private boolean gridOpen=false, pagesOpen=false;
    private String gridTitle="",pagesTitle="";
    private String[] resultPages=new String[0];
    private int resultPageIndex;
    private boolean sheetOpen=false;
    private int sheetRow=0,sheetCol=0,sheetFirstCol=0;
    private String[][] sheetView=new String[6][5];
    private String sheetSelectedContents="";
    private String sheetPastePrompt="";
    public void setSheetPastePrompt(String message){
        sheetPastePrompt=message==null?"":message;
        invalidate();
    }
    private int sheetStart=0;
    private int plotMode=0; // 0 calculator, 1 unit-circle, 2 number line, 3 legacy function graph
    private EnhancedGraphWorkspace.Scene enhancedGraph; // Enhanced only; full-screen workspace
    private double circleRadians;
    private double[] lineCoeffs=new double[0];
    private String lineOperator=">=";
    private double[] realRoots=new double[0];
    private double[] graphX=new double[0],graphY=new double[0];
    private double graphLo,graphHi,graphMin,graphMax;
    private String graphFormula="f(x)";
    private float scaleX=1,scaleY=1;
    private int tableVisiblePreference=TableDisplayOptions.AUTO;
    private int alternateLabelSize=1;
    private int contrast=5;
    private boolean smallLineFont=false;
    private float lcdTypeScale=1.08f;
    private float phoneLabelScale=1f;
    public void setLcdTypeScale(int choice){
        if(choice<0||choice>2)throw new IllegalArgumentException("LCD text size 0..2");
        lcdTypeScale=1f+choice*.08f;invalidate();
    }
    public void setTableVisibleRows(int rows){TableDisplayOptions.visibleRows(rows,193);tableVisiblePreference=rows;invalidate();}
    public int visibleTableRows(){return tableRowsVisible();}
    public void setAlternateLabelSize(int option){
        if(option<0||option>2)throw new IllegalArgumentException("SHIFT legend scale must be 0..2");
        alternateLabelSize=option;invalidate();
    }
    public void setContrast(int level){
        contrast=Math.max(1,Math.min(10,level));invalidate();
    }
    public void setSmallLineFont(boolean value){smallLineFont=value;invalidate();}
    private String pressedNav="";
    private float touchDownX,touchDownY;
    private long touchDownMs;
    private String downKeyAction="";
    // Layout metrics are shared by painting, scrolling and touch hitboxes.
    // Important: these control how many rows fit in the LCD, NOT the calculator's
    // actual maximum data-row counts (ES/CW firmware limits remain unchanged).
    private int tableRowsVisible(){return cw&&tableVisiblePreference==TableDisplayOptions.AUTO?4:
            TableDisplayOptions.visibleRows(tableVisiblePreference,lcd.height());}
    private float tableRowHeight(){return TableDisplayOptions.rowHeight(tableRowsVisible(),lcd.height());}
    private int statRowsVisible(){return Math.max(4,Math.min(8,(int)((lcd.height()-63)/18.5f)));}
    private int sheetRowsVisible(){return 4;}
    private int distributionRowsVisible(){return Math.max(4,Math.min(8,(int)((lcd.height()-69)/17.5f)));}
    private int mathBoxRowsVisible(){return Math.max(4,Math.min(8,(int)((lcd.height()-58)/18f)));}
    private float menuRowHeight(){return 20f*lcdTypeScale;}
    /** Menu rows occupy only the band between the title and reserved footer.
     * Do not let a large LCD font push the final choice into the hint/result line. */
    private int menuRowsVisible(){
        return Math.max(1,Math.min(8,(int)Math.floor((lcd.height()-38f-25f)/menuRowHeight())));
    }
    private int resultsRowsVisible(){
        boolean regression=statisticsResultsTitle!=null&&statisticsResultsTitle.startsWith("y=");
        // Text-size preference changes glyph height, so fewer rows must be
        // displayed rather than drawing one result on top of the next.
        return Math.max(2,Math.min(7,(int)((lcd.height()-(regression?84f:67f))/statisticsRowHeight())));
    }
    private float statisticsRowHeight(){return Math.max(18.8f,16.5f*lcdTypeScale);}
    private float statisticsFirstBaseline(){
        return lcd.top+((statisticsResultsTitle!=null&&statisticsResultsTitle.startsWith("y="))?66f:47f);
    }
    private static int firstVisible(int index,int length,int rows){
        return Math.max(0,Math.min(Math.max(0,length-rows),index-1));
    }
    private NumberTable numberTable;
    private boolean numberTableOpen=false;
    private DistributionList distributionList;
    private boolean distributionOpen=false;
    private MathBoxTable mathBoxTable;
    private boolean mathBoxOpen=false;
    private static final String[] APPS={"Calculate","Statistics","Distribution","Spreadsheet","Table","Equation",
            "Inequality","Complex","Base-N","Matrix","Vector","Ratio","Math Box"};
    // The HOME screen uses model-specific vector pictograms, never emoji or font-glyph stand-ins.
    private static final int HOME_ICON_COUNT=13;

    private static final class Key {
        final String action,printed,shifted,alpha;
        final RectF area;
        final int fill,ink;
        Key(String action,String printed,String shifted,String alpha,float x,float y,float w,float h,int fill,int ink){
            this.action=action;this.printed=printed;this.shifted=shifted;this.alpha=alpha;
            this.area=new RectF(x,y,x+w,y+h);this.fill=fill;this.ink=ink;
        }
    }
    public CalculatorSkin(Context context,KeyListener listener){
        super(context);this.listener=listener;
        setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        setContentDescription("ArcMath Studio. Use the calculator keys on this screen.");
        layoutKeys();
    }
    public void setKeyPrompt(String prompt){keyPrompt=prompt==null?"":prompt;invalidate();}
    public void setNaturalDisplay(boolean enabled){naturalDisplay=enabled;invalidate();}
    public void setNaturalOutput(boolean enabled){naturalOutput=enabled;invalidate();}
    /** The CW indicator strip reflects persistent settings, not the active app title.
     * Keeping its state separate means every HOME app shows the same correct flags.
     */
    public void setCwIndicatorSettings(DisplayFormat.Mode numberFormat,boolean engineering,
            boolean polarComplex,boolean historyPrevious,boolean historyNext){
        if(numberFormat==null)throw new IllegalArgumentException("Number format required");
        cwNumberFormat=numberFormat;cwEngineeringIndicator=engineering;cwPolarIndicator=polarComplex;
        cwHistoryPrevious=historyPrevious;cwHistoryNext=historyNext;invalidate();
    }
    private void drawCwStatusBar(Canvas c,int ink){
        // Fixed status row: shift, MathIO, angle unit, FIX/SCI, engineering,
        // complex-result form, and calculation-history arrows.
        java.util.List<String> flags=CwLcdIndicators.visible(shift,naturalDisplay,angle,
                cwNumberFormat,cwEngineeringIndicator,cwPolarIndicator,
                cwHistoryPrevious,cwHistoryNext);
        float x=lcd.left+14f,y=lcd.top+16.5f;
        c.save();c.clipRect(lcd.left+8,lcd.top+3,lcd.right-8,lcd.top+23);
        for(String flag:flags){
            if("MATH_IO".equals(flag)){
                // A small structured-radical symbol, not the text "MathIO".
                line(c,ink,1.4f,x,y-3,x+3,y+1);
                line(c,ink,1.4f,x+3,y+1,x+7,y-8);
                line(c,ink,1.3f,x+7,y-8,x+20,y-8);
                outline(c,ink,x+11,y-5,7,6,0.8f);
                x+=27;
            } else {
                float size=("FIX".equals(flag)||"SCI".equals(flag))?10:12;
                pen.setTypeface(android.graphics.Typeface.MONOSPACE);
                pen.setTextSize(size);
                float width=pen.measureText(flag)+8;
                write(c,flag,x+width/2,y,size,ink,true);
                x+=width;
            }
        }
        c.restore();
        line(c,Color.rgb(132,152,143),0.6f,lcd.left+9,lcd.top+24,lcd.right-9,lcd.top+24);
    }
    public void setProfile(boolean useCW){cw=useCW;homeOpen=false;sheetOpen=false;plotMode=0;enhancedGraph=null;layoutKeys();invalidate();}
    public void setEnhancedProfile(boolean enhanced){
        if(enhanced&&!cw)throw new IllegalArgumentException("Enhanced profile requires CW layout");
        enhancedProfile=enhanced;
        if(!enhanced){enhancedGraph=null;advancedStudioHome=false;}
        invalidate();
    }
    public boolean isEnhancedProfile(){return enhancedProfile;}
    public boolean isCW(){return cw;}
    public void showProfileChooser(){profileChooser=true;advancedStudioHome=false;homeOpen=false;menuOpen=false;entryOpen=false;invalidate();}
    public void showAdvancedStudioHome(){
        if(!enhancedProfile)return;
        advancedStudioHome=true;profileChooser=false;homeOpen=false;menuOpen=false;
        entryOpen=false;infoOpen=false;enhancedGraph=null;invalidate();
    }
    public boolean isAdvancedStudioHomeOpen(){return enhancedProfile&&advancedStudioHome;}
    public void closeAdvancedStudioHome(){advancedStudioHome=false;invalidate();}
    public boolean isProfileChooserOpen(){return profileChooser;}
    public void closeProfileChooser(){profileChooser=false;invalidate();}
    public void showMenu(String title,String[] items){
        showMenu(title,items,new boolean[items.length]);
    }
    public void showMenu(String title,String[] items,boolean[] children){
        // Screens explicitly identified as statistics lists are bounded, like
        // the data table. MainActivity additionally supplies its mode context.
        boolean stats=title!=null&&title.toUpperCase(java.util.Locale.ROOT).contains("STAT");
        showMenu(title,items,children,!stats);
    }
    public void showMenu(String title,String[] items,boolean[] children,boolean wrap){
        if(title==null)throw new IllegalArgumentException("Menu title required");
        if(items==null||items.length==0)throw new IllegalArgumentException("Menu cannot be empty");
        if(children==null||children.length!=items.length)throw new IllegalArgumentException("Menu children/entries mismatch");
        // Menus are modal: a previously open info dialog must not obscure one.
        // Keep result-page state underneath for BACK, but draw/menu-dispatch it last.
        profileChooser=false;mathBoxOpen=false;infoOpen=false;menuOpen=true;
        menuTitle=title.startsWith("CW • ")?title.substring(5):title;
        menuItems=items.clone();menuChildren=children.clone();menuIndex=0;
        menuWrap=wrap;invalidate();
    }
    public boolean isMenuOpen(){return menuOpen;}
    public boolean isInfoOpen(){return infoOpen;}
    public void closeInfo(){infoOpen=false;invalidate();}
    public void showInfo(String title,String message){
        menuOpen=false;entryOpen=false;infoOpen=true;
        infoTitle=title;infoText=message==null?"":message;
        infoOffset=0;invalidate();
    }
    private int infoRowsVisible(){return Math.max(4,Math.min(8,(int)((lcd.height()-61)/19f)));}
    public void infoMove(String direction){
        if(!infoOpen)return;
        int lines=infoText.split("\n",-1).length;
        infoOffset=Math.max(0,Math.min(Math.max(0,lines-infoRowsVisible()),
                infoOffset+("UP".equals(direction)?-1:1)));
        invalidate();
    }
    public void showGrid(String title,CalculatorGrid grid){
        if(grid==null)throw new IllegalArgumentException("Grid required");
        numericGrid=grid;gridTitle=title;gridOpen=true;pagesOpen=false;
        menuOpen=false;entryOpen=false;infoOpen=false;homeOpen=false;invalidate();
    }
    public boolean isGridOpen(){return gridOpen;}
    public void refreshGrid(){invalidate();}
    public void closeGrid(){gridOpen=false;invalidate();}
    public void showResultPages(String title,String[] pages){
        if(pages==null||pages.length==0)throw new IllegalArgumentException("Results required");
        resultPages=pages.clone();pagesTitle=title;resultPageIndex=0;lcdValuePage=0;
        // A result must not be hidden beneath an old Distribution/Table grid.
        pagesOpen=true;gridOpen=false;distributionOpen=false;numberTableOpen=false;
        statisticsResultsOpen=false;homeOpen=false;sheetOpen=false;statOpen=false;
        menuOpen=false;entryOpen=false;infoOpen=false;invalidate();
    }
    public boolean isResultPagesOpen(){return pagesOpen;}
    public void closeResultPages(){pagesOpen=false;invalidate();}
    public void resultPageMove(int delta){
        int old=resultPageIndex;
        resultPageIndex=Math.max(0,Math.min(resultPages.length-1,resultPageIndex+delta));
        if(resultPageIndex!=old)lcdValuePage=0;
        invalidate();
    }
    public int selectedResultPage(){return resultPageIndex;}
    public int resultPageCount(){return resultPages.length;}
    public void closeMenu(){menuOpen=false;invalidate();}
    public void menuMove(String direction){
        if(!menuOpen)return;
        int step;
        if("UP".equals(direction)||"LEFT".equals(direction))step=-1;
        else if("DOWN".equals(direction)||"RIGHT".equals(direction))step=1;
        else return;
        if(menuWrap)menuIndex=Math.floorMod(menuIndex+step,menuItems.length);
        else menuIndex=Math.max(0,Math.min(menuItems.length-1,menuIndex+step));
        invalidate();
    }
    public boolean isMenuWrapping(){return menuWrap;}
    public int selectedMenuItem(){return menuIndex;}
    public void setMenuSelection(int index){
        menuIndex=Math.max(0,Math.min(menuItems.length-1,index));invalidate();
    }
    public int menuCount(){return menuItems.length;}
    public void showEntry(String title,String prompt,String value,int step,int total,int cursor){
        showEntry(title,prompt,value,step,total,cursor,false);
    }
    public void showEntry(String title,String prompt,String value,int step,int total,int cursor,boolean executeSelected){
        entryDistributionParameters=false;menuOpen=false;infoOpen=false;entryOpen=true;entryTitle=title;entryPrompt=prompt;entryText=value;
        entryStep=step;entryTotal=total;entryCursor=Math.max(0,Math.min(cursor,value.length()));
        entryExecuteSelected=executeSelected;invalidate();
    }
    /** fx-991CW Distribution parameter LCD. All parameters and Execute
     * are visible simultaneously, matching the original hardware's layout. */
    public void showDistributionParameterEntry(String title,String[] labels,String[] values,
            int selected,int cursor,boolean executeSelected){
        if(labels==null||values==null||labels.length!=values.length||labels.length==0)
            throw new IllegalArgumentException("Invalid distribution parameters");
        entryDistributionParameters=true;
        entryActionLabel="Execute";
        entryDistributionLabels=labels.clone();entryDistributionValues=values.clone();
        entryTitle=title;entryStep=selected;entryCursor=cursor;
        entryExecuteSelected=executeSelected;entryOpen=true;
        menuOpen=false;infoOpen=false;invalidate();
    }
    /** Shared CW LCD parameter-list renderer: Distribution and Table use Execute,
     * while Spreadsheet fill workflows use Confirm, matching the hardware. */
    public void showParameterEntry(String title,String[] labels,String[] values,
            int selected,int cursor,boolean executeSelected,String action){
        showDistributionParameterEntry(title,labels,values,selected,cursor,executeSelected);
        entryActionLabel=action;
    }
    public boolean isEntryOpen(){return entryOpen;}
    public void closeEntry(){entryOpen=false;entryDistributionParameters=false;invalidate();}
    public void feedbackSettings(boolean vibrate,boolean sound){this.vibration=vibrate;this.sound=sound;}
    public void showNumberTable(NumberTable table){
        if(table==null)throw new IllegalArgumentException("Table required");
        numberTable=table;numberTableOpen=true;pagesOpen=false;statisticsResultsOpen=false;
        infoOpen=false;menuOpen=false;homeOpen=false;entryOpen=false;invalidate();
    }
    public boolean isNumberTableOpen(){return numberTableOpen;}
    public void closeNumberTable(){numberTableOpen=false;invalidate();}
    public void numberTableMove(String direction){
        if(numberTableOpen&&numberTable!=null){numberTable.move(direction);invalidate();}
    }
    public void showDistribution(DistributionList list){
        if(list==null)throw new IllegalArgumentException("Distribution required");
        distributionList=list;distributionOpen=true;pagesOpen=false;statisticsResultsOpen=false;
        homeOpen=false;menuOpen=false;entryOpen=false;infoOpen=false;
        invalidate();
    }
    public void closeDistribution(){distributionOpen=false;invalidate();}
    public boolean isDistributionOpen(){return distributionOpen;}
    public void refreshDistribution(){invalidate();}
    public void showHome(){
        if(!cw)return;
        // Screen flags are not saved data. Starting HOME must not resurrect a
        // result or parameter editor behind the app launcher.
        distributionOpen=false;numberTableOpen=false;mathBoxOpen=false;
        statOpen=false;statisticsResultsOpen=false;pagesOpen=false;
        gridOpen=false;menuOpen=false;entryOpen=false;infoOpen=false;
        variableOpen=false;sheetOpen=false;plotMode=0;
        homeOpen=true;homeIndex=0;invalidate();
    }
    public boolean isHomeOpen(){return homeOpen;}
    /** Retained random outcomes; both CW Math Box result types use this grid. */
    public void showMathBox(CWMath.Simulation simulation,MathBoxTable.View view){
        mathBoxTable=new MathBoxTable(simulation,view);mathBoxOpen=true;pagesOpen=false;statisticsResultsOpen=false;
        menuOpen=false;entryOpen=false;infoOpen=false;homeOpen=false;invalidate();
    }
    public boolean isMathBoxOpen(){return mathBoxOpen;}
    public void closeMathBox(){mathBoxOpen=false;invalidate();}
    public void mathBoxMove(String direction){
        if(mathBoxOpen&&mathBoxTable!=null){mathBoxTable.move(direction);invalidate();}
    }
    public void mathBoxPick(int row,int col){
        if(mathBoxOpen&&mathBoxTable!=null){
            while(mathBoxTable.row()<row)mathBoxTable.move("DOWN");
            while(mathBoxTable.row()>row)mathBoxTable.move("UP");
            while(mathBoxTable.column()<col)mathBoxTable.move("RIGHT");
            while(mathBoxTable.column()>col)mathBoxTable.move("LEFT");
            invalidate();
        }
    }
    /** Only the Math Box Relative Freq column has a decimal value eligible
     * for the CW CATALOG > A=...z= > Store action. */
    public double selectedMathBoxRelativeFrequency(){
        if(!mathBoxOpen||mathBoxTable==null||
                mathBoxTable.view==MathBoxTable.View.LIST||mathBoxTable.column()!=2)
            throw new IllegalArgumentException("Select a Relative Freq cell to store");
        return Double.parseDouble(mathBoxTable.value(mathBoxTable.row(),2));
    }
    public MathBoxTable.View activeMathBoxView(){return mathBoxTable==null?null:mathBoxTable.view;}
    public int selectedMathBoxRow(){return mathBoxTable==null?0:mathBoxTable.row();}
    public int selectedMathBoxColumn(){return mathBoxTable==null?0:mathBoxTable.column();}
    public CWMath.Simulation activeMathBoxSimulation(){return mathBoxTable==null?null:mathBoxTable.source;}
    public void showStatistics(StatisticsTable table){
        statisticsResultsOpen=false;pagesOpen=false;statTable=table;statOpen=true;variableOpen=false;homeOpen=false;menuOpen=false;entryOpen=false;infoOpen=false;invalidate();
    }
    public void closeStatistics(){statOpen=false;statTyping=false;invalidate();}
    public void showStatisticsResults(String title,String[] labels,String[] values){
        if(labels==null||values==null||labels.length!=values.length||labels.length==0)
            throw new IllegalArgumentException("Statistics result rows required");
        statisticsResultsTitle=title;statisticsResultsLabels=labels.clone();
        statisticsResultsValues=values.clone();statisticsResultsOffset=0;
        statisticsResultsOpen=true;pagesOpen=false;statOpen=false;menuOpen=false;entryOpen=false;
        infoOpen=false;homeOpen=false;invalidate();
    }
    /** Open the complete, unrounded result in a scrollable LCD detail view.
     * An ellipsis in a narrow result column is only a visual preview: the
     * original numeric string is preserved for this touch action. */
    public void showStatisticsResultDetail(int index){
        if(!statisticsResultsOpen||index<0||index>=statisticsResultsLabels.length)return;
        String value=statisticsResultsValues[index];
        StringBuilder lines=new StringBuilder("Full value:");
        for(int at=0;at<value.length();at+=28){
            lines.append('\n').append(value,at,Math.min(value.length(),at+28));
        }
        showInfo("STAT • "+statisticsResultsLabels[index],lines.toString());
    }
    public boolean isStatisticsResultsOpen(){return statisticsResultsOpen;}
    public void closeStatisticsResults(){statisticsResultsOpen=false;invalidate();}
    public void statisticsResultsMove(int count){
        statisticsResultsOffset=Math.max(0,Math.min(Math.max(0,statisticsResultsLabels.length-resultsRowsVisible()),
            statisticsResultsOffset+count));invalidate();
    }
    public boolean isStatisticsOpen(){return statOpen;}
    public void statTyping(String draft,boolean editing){statBuffer=draft;statTyping=editing;invalidate();}
    public void refreshStatistics(){invalidate();}
    public void showVariableList(String[] names,String[] values){
        if(names.length!=values.length)throw new IllegalArgumentException("Variables and values mismatch");
        variableNames=names.clone();variableValues=values.clone();variableIndex=0;
        variableOpen=true;menuOpen=false;entryOpen=false;infoOpen=false;invalidate();
    }
    public void closeVariableList(){variableOpen=false;invalidate();}
    public boolean isVariableListOpen(){return variableOpen;}
    public String selectedVariable(){return variableNames[variableIndex];}
    public void variableMove(String direction){
        if(variableNames.length==0)return;
        if("UP".equals(direction))variableIndex=Math.floorMod(variableIndex-1,variableNames.length);
        if("DOWN".equals(direction))variableIndex=(variableIndex+1)%variableNames.length;
        if("LEFT".equals(direction))variableIndex=Math.max(0,variableIndex-5);
        if("RIGHT".equals(direction))variableIndex=Math.min(variableNames.length-1,variableIndex+5);
        invalidate();
    }
    public void variableChoose(int idx){variableIndex=Math.max(0,Math.min(variableNames.length-1,idx));invalidate();}

    public void showSheet(){
        homeOpen=false;plotMode=0;pagesOpen=false;statisticsResultsOpen=false;
        menuOpen=false;entryOpen=false;infoOpen=false;sheetOpen=true;sheetRow=0;sheetCol=0;
        sheetFirstCol=0;invalidate();}
    public boolean isSheetOpen(){return sheetOpen;}
    public void closeSheet(){sheetOpen=false;invalidate();}
    public void sheetMove(String direction){
        if("UP".equals(direction))sheetRow=Math.max(0,sheetRow-1);
        if("DOWN".equals(direction))sheetRow=Math.min(44,sheetRow+1);
        if("LEFT".equals(direction))sheetCol=Math.max(0,sheetCol-1);
        if("RIGHT".equals(direction))sheetCol=Math.min(4,sheetCol+1);
        ensureSheetColumnVisible();
        invalidate();
    }
    private void ensureSheetColumnVisible(){
        // The CW keeps its horizontal viewport when moving E -> D; only
        // moving back to A requires restoring the A-D view.
        if(sheetCol<sheetFirstCol)sheetFirstCol=sheetCol;
        if(sheetCol>=sheetFirstCol+4)sheetFirstCol=sheetCol-3;
    }
    public int firstSheetColumn(){return sheetFirstCol;}
    public String selectedCell(){return ""+(char)('A'+sheetCol)+(sheetRow+1);}
    /** Restore the cell being edited after the live-grid Grab reference picker. */
    public void selectSheetCell(String address){
        int[] location=com.novacalc.app.math.SheetMath.address(address);
        sheetRow=location[0];sheetCol=location[1];
        ensureSheetColumnVisible();invalidate();
    }
    public void setSelectedSheetContents(String contents){
        sheetSelectedContents=contents==null?"":contents;
        invalidate();
    }
    public int visibleSheetRows(){return sheetRowsVisible();}
    public int firstSheetRow(){return firstVisible(sheetRow,45,sheetRowsVisible());}
    public void setSheetView(String[][] grid,int first){
        if(grid==null||grid.length!=sheetRowsVisible())throw new IllegalArgumentException("Wrong sheet preview row count");
        sheetView=grid;sheetStart=first;invalidate();
    }
    public boolean isPlotOpen(){return plotMode!=0 || enhancedGraph!=null;}
    public boolean isEnhancedGraphOpen(){return enhancedProfile&&enhancedGraph!=null;}
    public void closeEnhancedGraph(){enhancedGraph=null;invalidate();}
    public void showEnhancedGraph(EnhancedGraphWorkspace.Scene scene){
        if(!enhancedProfile||scene==null)throw new IllegalStateException("Enhanced graph requires Enhanced profile");
        enhancedGraph=scene;advancedStudioHome=false;
        plotMode=0;homeOpen=false;sheetOpen=false;
        invalidate();
    }
    public void closePlot(){plotMode=0;enhancedGraph=null;invalidate();}
    public void showCircle(double radians){
        if(!Double.isFinite(radians))throw new IllegalArgumentException("Finite angle required");
        homeOpen=false;sheetOpen=false;circleRadians=radians;plotMode=1;invalidate();
    }
    public void showGraph(String formula,double[] xs,double[] ys,double minY,double maxY){
        if(formula==null||xs==null||ys==null||xs.length!=ys.length||xs.length<2||!(maxY>minY))
            throw new IllegalArgumentException("Valid 2D graph series required");
        homeOpen=false;sheetOpen=false;plotMode=3;graphFormula=formula;
        graphX=xs.clone();graphY=ys.clone();graphLo=xs[0];graphHi=xs[xs.length-1];
        graphMin=minY;graphMax=maxY;invalidate();
    }
    public void showNumberLine(double[] coefficients,String operator,double[] roots){
        if(coefficients==null||coefficients.length<2||operator==null||roots==null)throw new IllegalArgumentException("Number-line inputs required");
        homeOpen=false;sheetOpen=false;lineCoeffs=coefficients.clone();lineOperator=operator;realRoots=roots.clone();
        plotMode=2;invalidate();
    }
    /** Clears transient LCD layers before entering the CW/ES Base-N editor.
     * Every other physical app keeps its existing transition and artwork.
     * Android canvas draws happen later, so an obsolete graph/grid cannot be
     * allowed to paint over the new Base-N screen. */
    public void prepareBaseN(){
        homeOpen=false;menuOpen=false;entryOpen=false;infoOpen=false;
        numberTableOpen=false;distributionOpen=false;statisticsResultsOpen=false;
        statOpen=false;variableOpen=false;gridOpen=false;pagesOpen=false;
        sheetOpen=false;mathBoxOpen=false;plotMode=0;enhancedGraph=null;
        profileChooser=false;modeMenu=false;keyPrompt="";
        lcdValuePage=0;lcdValueIdentity="";lcdSelectedPage=0;
        expression="";result="0";cursor=0;displayError=false;
        invalidate();
    }
    public void closeHome(){homeOpen=false;invalidate();}
    public void homeMove(String direction){
        if(!homeOpen)return;
        if("LEFT".equals(direction))homeIndex=Math.floorMod(homeIndex-1,APPS.length);
        else if("RIGHT".equals(direction))homeIndex=(homeIndex+1)%APPS.length;
        else if("UP".equals(direction)){
            // Three-column icon grid: wrap to the bottom icon in this column.
            if(homeIndex<3){
                int last=(APPS.length-1)/3*3+homeIndex;
                homeIndex=last<APPS.length?last:last-3;
            }else homeIndex-=3;
        }else if("DOWN".equals(direction)){
            // Moving past the final row restarts at the top of that column.
            homeIndex=homeIndex+3<APPS.length?homeIndex+3:homeIndex%3;
        }
        invalidate();
    }
    public int selectedHome(){return homeIndex;}
    public void setMathSelection(int from,int to){
        mathSelectionStart=from;mathSelectionEnd=to;invalidate();
    }
    /** Returns the source caret nearest a physical point in the MathIO LCD. */
    private int mathCaretAt(float x,float y){
        if(mathTapPlan==null||y<mathTapTop||y>mathTapBottom||mathTapScale<=0)return -1;
        float virtualX=(x-mathTapLeft)/mathTapScale+mathTapScroll;
        float virtualY=(y-mathTapBaseline)/mathTapScale;
        return mathTapPlan.hitTest(virtualX,virtualY);
    }
    public void update(String expr,String answer,String calculationMode,String angleUnit,boolean shift,boolean alpha,
                       boolean on,boolean error,int caret,boolean overwrite,boolean modeMenu){
        if(!java.util.Objects.equals(lcdValueIdentity,answer)){
            lcdValueIdentity=answer==null?"":answer;lcdValuePage=0;
        }
        expression=expr;result=answer;mode=calculationMode;angle=angleUnit;this.shift=shift;this.alpha=alpha;
        powered=on;displayError=error;cursor=Math.max(0,Math.min(caret,expr.length()));
        this.overwrite=overwrite;this.modeMenu=modeMenu;invalidate();
    }
    private void key(String name,String printed,String shifted,String alpha,float x,float y,float w,float h,int bg,int fg){
        String legend=PhysicalKeyMap.shiftLegend(cw,name);
        String al=PhysicalKeyMap.alphaLegend(cw,name);
        // A tested physical key map controls the visible legend and SHIFT action.
        if(!legend.isEmpty())shifted=legend;
        if(!al.isEmpty())alpha=al;
        if(name.equals("SHIFT")){
            // Original hardware uses a dark modifier key with a gold legend,
            // not a giant solid-yellow button.
            bg=cw?Color.rgb(217,181,85):Color.rgb(49,55,82);
            fg=cw?WHITE:GOLD;
        }else if(name.equals("ALPHA")&&!cw){
            bg=Color.rgb(49,55,82);
            fg=PINK;
        }
        // The original x^y key retains its position, with a higher-contrast fill.
        if(name.equals("xʸ")){bg=cw?Color.rgb(91,117,127):Color.rgb(203,223,233);
            fg=cw?WHITE:Color.rgb(24,43,54);}
        // The artwork and key dispatcher must use the SAME secondary-label map.
        // In particular, numeric and trigonometric CW keys must not lose the
        // printed SHIFT legends merely because a keypad row passed an empty label.
        String manualLegend=PhysicalKeyMap.shiftLegend(cw,name);
        if(!manualLegend.isEmpty())shifted=manualLegend;
        if(!cw){
            String physicalAlpha=PhysicalKeyMap.alphaLegend(false,name);
            alpha=physicalAlpha;
        }
        keys.add(new Key(name,printed,shifted,alpha,x,y,w,h,bg,fg));
    }
    private void es(String action,String sh,String al,float x,float y,float w,float h,boolean light){
        key(action,action,sh,al,x,y,w,h,light?ES_LIGHT:ES_DARK,light?Color.rgb(29,35,43):WHITE);
    }
    private void cw(String action,String printed,String shifted,float x,float y,float w,float h,boolean special){
        int bg=special?Color.rgb(58,61,64):Color.rgb(74,76,79);
        key(action,printed,shifted,"",x,y,w,h,bg,WHITE);
    }
    private void esTopRow(int y,float x,float space,float h){
        // Four top actions sit as two physical pairs either side of the rocker.
        // They share the six-column function-key width, instead of four
        // oversized caps spanning the entire housing.
        float gap=6f,w=(space-gap*5)/6f;
        String[] names={"CALC","∫","d/dx","log□"};
        String[] sh={"SOLVE","Σ","","CAT"};
        int[] columns={0,1,4,5};
        for(int i=0;i<4;i++)es(names[i],sh[i],"",x+columns[i]*(w+gap),y,w,h,true);
    }
    private void esRow(String[] names,String[] shifted,String[] alpha,int y,float x,float space,float h){
        float gap=6,width=(space-gap*(names.length-1))/names.length;
        for(int i=0;i<names.length;i++)es(names[i],shifted[i],alpha[i],x+i*(width+gap),y,width,h,true);
    }
    private void cwRow(String[] names,String[] labels,int y,float x,float space,float h){
        float gap=6,width=(space-gap*(names.length-1))/names.length;
        for(int i=0;i<names.length;i++)cw(names[i],labels[i],"",x+i*(width+gap),y,width,h,false);
    }
    private void layoutKeys(){
        keys.clear();
        if(wide){if(cw)cwLandscape();else esLandscape();return;}
        if(cw)cwPortrait();else esPortrait();
    }
    private void esPortrait(){
        lcd.set(27,68,393,261);navigation.set(153,270,279,348);
        es("SHIFT","","",22,286,58,46,false);
        es("ALPHA","","",90,286,58,46,false);
        es("MODE","SETUP","",284,286,54,46,false);
        es("ON","","",349,286,48,46,false);
        esTopRow(353,25,370,43);
        esRow(new String[]{"a b/c","√","x²","xʸ","log","ln"},new String[]{"d/c","cbrt","x³","root","10ˣ","eˣ"},
              new String[]{"","","","","",""},411,25,370,45);
        esRow(new String[]{"(-)","°′″","hyp","sin","cos","tan"},new String[]{"","","","sin⁻¹","cos⁻¹","tan⁻¹"},
              new String[]{"","","","A","B","C"},470,25,370,45);
        esRow(new String[]{"RCL","ENG","(",")","S⇔D","M+"},new String[]{"STO","","","","","M−"},
              new String[]{"","i","X","Y","","M"},529,25,370,45);
        esNumbers(591,657,723,789,56,25,370);
    }
    private void esNumbers(int y1,int y2,int y3,int y4,int h,float x,float span){
        String[][] rows={{"7","8","9","DEL","AC"},{"4","5","6","×","÷"},
                {"1","2","3","+","−"},{"0",".","×10ˣ","Ans","="}};
        // The secondary legends come from the central physical-key map.
        // Do not print unsupported shortcuts or mix ES/CW legends.
        String[][] shifted={{"","","","",""},{"","","","",""},
                {"","","","",""},{"","","","",""}};
        int[] ys={y1,y2,y3,y4};float gap=8,w=(span-gap*4)/5;
        for(int r=0;r<4;r++)for(int c=0;c<5;c++){
            String name=rows[r][c];
            // Dark numeric caps match the original ES's raised blue/navy keys.
            // The original fx-991ES (not ES PLUS) has dark numeric caps.
            int bg=(name.equals("DEL")||name.equals("AC"))?Color.rgb(159,70,83):ES_DARK;
            if(name.equals("="))bg=Color.rgb(55,63,113);
            key(name,name,shifted[r][c],"",x+c*(w+gap),ys[r],w,h,bg,WHITE);
        }
    }
    private void cwPortrait(){
        lcd.set(27,68,393,261);navigation.set(151,270,281,364);
        // Original CW control hierarchy: ON/HOME, SETTINGS/BACK, REPLAY/OK,
        // SHIFT/VARIABLE/FUNCTION/CATALOG/TOOLS. These are independent touch keys.
        cw("ON","ON","",24,277,49,37,true);
        cw("HOME","HOME","",86,277,50,37,true);
        cw("SETTINGS","SETTINGS","",24,326,49,38,true);
        cw("BACK","BACK","",86,326,50,38,true);
        cw("SHIFT","SHIFT","",22,380,51,43,true);
        cw("VARIABLE","VARIABLE","",83,380,53,43,true);
        cw("FUNCTION","FUNCTION","",145,380,54,43,true);
        cw("CATALOG","CATALOG","",281,380,57,43,true);
        cw("TOOLS","TOOLS","",347,380,52,43,true);
        cwRow(new String[]{"x","a b/c","√","xʸ","x²","log□"},
                new String[]{"x","a b/c","√","xʸ","x²","log□"},438,23,374,49);
        cwRow(new String[]{"Ans","sin","cos","tan","(",")"},
                new String[]{"Ans","sin","cos","tan","(",")"},500,23,374,49);
        cwNumbers(564,632,700,768,59,25,370);
    }
    private void cwNumbers(int y1,int y2,int y3,int y4,int h,float x,float span){
        String[][] rows={{"7","8","9","DEL","AC"},{"4","5","6","×","÷"},
                {"1","2","3","+","−"},{"0",".","×10ˣ","FORMAT","EXE"}};
        String[][] label={{"7","8","9","⌫","AC"},{"4","5","6","×","÷"},
                {"1","2","3","+","−"},{"0",".","×10ˣ","FORMAT","EXE"}};
        int[] ys={y1,y2,y3,y4};float gap=8,width=(span-4*gap)/5;
        for(int r=0;r<4;r++)for(int c=0;c<5;c++){
            String name=rows[r][c];int color=name.equals("EXE")?Color.rgb(93,104,108):
                    name.equals("AC")||name.equals("DEL")?Color.rgb(103,110,115):Color.rgb(73,76,80);
            key(name,label[r][c],"","",x+c*(width+gap),ys[r],width,h,color,WHITE);
        }
    }
    private void esLandscape(){
        lcd.set(23,87,385,251);navigation.set(139,320,267,454);
        es("SHIFT","","",422,12,66,42,false);
        es("ALPHA","","",497,12,66,42,false);
        es("MODE","SETUP","",720,12,76,42,false);
        es("ON","","",807,12,66,42,false);
        esTopRow(67,419,458,38);
        esRow(new String[]{"a b/c","√","x²","xʸ","log","ln"},new String[]{"d/c","cbrt","x³","root","10ˣ","eˣ"},
                new String[]{"","","","","",""},109,419,458,37);
        esRow(new String[]{"(-)","°′″","hyp","sin","cos","tan"},new String[]{"","","","sin⁻¹","cos⁻¹","tan⁻¹"},
                new String[]{"","","","A","B","C"},151,419,458,37);
        esRow(new String[]{"RCL","ENG","(",")","S⇔D","M+"},new String[]{"STO","","","","","M−"},
                new String[]{"","i","X","Y","","M"},193,419,458,37);
        esNumbers(239,298,357,416,49,419,458);
    }
    private void cwLandscape(){
        lcd.set(23,87,385,251);navigation.set(139,320,267,454);
        String[] row={"ON","HOME","SETTINGS","BACK","SHIFT","VARIABLE"};
        String[] labels={"ON","HOME","SET","↶","⇧","VAR"};
        for(int i=0;i<6;i++)cw(row[i],labels[i],"",420+i*78,12,71,41,true);
        String[] top={"FUNCTION","CATALOG","TOOLS","x","a b/c","xʸ"};
        String[] lab={"f(x)","CATALOG","TOOLS","x","a/b","x^□"};
        cwRow(top,lab,67,419,458,42);
        cwRow(new String[]{"√","x²","sin","cos","tan","Ans"},
                new String[]{"√","x²","sin","cos","tan","Ans"},121,419,458,42);
        cwRow(new String[]{"(",")","(-)","°′″","S⇔D","log□"},
                new String[]{"(",")","(-)","°′″","⇔","logₐ"},175,419,458,42);
        cwNumbers(239,298,357,416,49,419,458);
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        setMeasuredDimension(Math.max(1,MeasureSpec.getSize(widthSpec)),Math.max(1,MeasureSpec.getSize(heightSpec)));
    }
    private void rect(Canvas c,int color,float x,float y,float w,float h,float radius){
        pen.setColor(color);pen.setStyle(Paint.Style.FILL);
        c.drawRoundRect(new RectF(x,y,x+w,y+h),radius,radius,pen);
    }
    private void line(Canvas c,int color,float width,float x,float y,float x2,float y2){
        pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(width);
        c.drawLine(x,y,x2,y2,pen);pen.setStyle(Paint.Style.FILL);
    }
    private void write(Canvas c,String value,float x,float base,float size,int color,boolean bold){
        pen.setColor(color);
        boolean lcdText=lcd.contains(x,base-4);
        pen.setTypeface(lcdText?android.graphics.Typeface.MONOSPACE:
                android.graphics.Typeface.create("sans-serif",bold?1:0));
        pen.setTextAlign(Paint.Align.CENTER);
        if(lcdText&&size>=12)size*=lcdTypeScale;
        pen.setTextScaleX(1f);
        pen.setTextSize(size);
        if(lcdText&&value!=null){
            float maximum=Math.min(x-lcd.left,lcd.right-x)*2-10f;
            if(maximum>16f&&pen.measureText(value)>maximum){
                float factor=maximum/Math.max(1f,pen.measureText(value));
                if(factor>=.60f)pen.setTextScaleX(factor);
                else{
                    // Menus and badges may abbreviate; numeric result paths
                    // instead use paged values and never call this fallback.
                    int count=value.codePointCount(0,value.length());
                    int keep=Math.max(3,(int)Math.floor(count*factor));
                    value=LcdTextViewport.compactCell(value,keep);
                }
            }
        }
        c.drawText(value,x,base,pen);pen.setTextScaleX(1f);
    }
    private void right(Canvas c,String value,float x,float base,float size,int color){
        pen.setColor(color);pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextAlign(Paint.Align.RIGHT);
        if(lcd.contains(x-2,base-4)){
            size*=lcdTypeScale;
            pen.setTextSize(size);
            float available=Math.max(30f,x-lcd.left-13f);
            if(pen.measureText(value)>available)
                size=Math.max(13f,size*available/pen.measureText(value));
        }
        pen.setTextSize(size);c.drawText(value,x,base,pen);
    }
    private void leftText(Canvas c,String value,float x,float baseline,float size,int color){
        pen.setColor(color);pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextAlign(Paint.Align.LEFT);
        if(lcd.contains(x,baseline-4))size*=lcdTypeScale;
        pen.setTextSize(size);c.drawText(value,x,baseline,pen);
    }
    /** Draw numeric results in the physical calculator's mantissa ×10 raised-power
     * notation instead of machine E notation or an ever-shrinking font. The
     * underlying full result and Ans remain untouched by this display method.
     */
    private boolean drawPhysicalScientific(Canvas c,String value,int ink,float baseline,
                                           float rightEdge,float width,float mainSize){
        if(value==null)return false;
        pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextScaleX(1f);
        pen.setTextSize(mainSize*lcdTypeScale);
        boolean overflow=pen.measureText(value)>width;
        // The physical LCD has ten significant result digits even if a phone
        // screen could fit many more at its native resolution.
        boolean exceedsPhysicalDigits=value.matches("[+-]?[0-9]+(?:\\.[0-9]+)?")&&
                value.replaceAll("[^0-9]","").length()>10;
        CasioDisplayNotation.Scientific form=CasioDisplayNotation.forDisplay(
                value,overflow||exceedsPhysicalDigits,10);
        if(form==null)return false;
        String exponent=Integer.toString(form.exponent);
        float baseSize=mainSize*lcdTypeScale,expSize=baseSize*.61f;
        // Retain a normal-size number. Reduce significant digits, not font size,
        // if a narrow physical LCD cannot fit all ten digits and the exponent.
        for(int significant=10;significant>=3;significant--){
            CasioDisplayNotation.Scientific fit=CasioDisplayNotation.forDisplay(value,true,significant);
            if(fit==null)break;
            String prefix=fit.mantissa+"×10";
            pen.setTextSize(baseSize);
            float prefixWidth=pen.measureText(prefix);
            pen.setTextSize(expSize);
            float expWidth=pen.measureText(Integer.toString(fit.exponent));
            if(prefixWidth+expWidth+3<=width||significant==3){
                float x=rightEdge-prefixWidth-expWidth-3;
                c.save();c.clipRect(rightEdge-width-2,baseline-baseSize*1.32f,
                                    rightEdge+2,baseline+baseSize*.32f);
                pen.setColor(ink);pen.setTypeface(android.graphics.Typeface.MONOSPACE);
                pen.setTextAlign(Paint.Align.LEFT);pen.setTextScaleX(1f);
                pen.setTextSize(baseSize);c.drawText(prefix,x,baseline,pen);
                pen.setTextSize(expSize);c.drawText(Integer.toString(fit.exponent),
                        x+prefixWidth+2,baseline-baseSize*.51f,pen);
                c.restore();return true;
            }
        }
        return false;
    }
    /** Render long numeric or symbolic values in readable pages rather than cutting off digits.
     * Swipe horizontally on the answer half of the LCD to see later pages.
     * The source value is never shortened and the calculation is unchanged.
     */
    private void drawReadableValue(Canvas c,String value,int ink,float bottom,float availableWidth){
        if(value==null)value="";
        if(drawPhysicalScientific(c,value,ink,bottom,lcd.right-14,availableWidth,24f)){
            lcdValuePage=0;return;
        }
        float font=24f;
        pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextScaleX(1f);
        pen.setTextSize(font*lcdTypeScale);
        while(font>16f&&pen.measureText(value)>availableWidth){
            font-=.5f;pen.setTextSize(font*lcdTypeScale);
        }
        c.save();c.clipRect(lcd.left+9,Math.max(lcd.top+89,bottom-66),lcd.right-8,lcd.bottom-2);
        if(pen.measureText(value)<=availableWidth){
            right(c,value,lcd.right-14,bottom,font,ink);
            lcdValuePage=0;
        }else{
            // Keep a legible minimum instead of shrinking a 50-digit number
            // until it becomes practically unreadable.
            float lineSize=17f;
            pen.setTextSize(lineSize*lcdTypeScale);
            float widest=Math.max(pen.measureText("W"),pen.measureText("0"));
            int columns=Math.max(4,(int)Math.floor((availableWidth-8)/Math.max(1f,widest)));
            LcdTextViewport.Page p=LcdTextViewport.page(value,columns,2,lcdValuePage);
            lcdValuePage=p.index;
            right(c,p.lines[0],lcd.right-16,bottom-27,lineSize,ink);
            right(c,p.lines[1],lcd.right-16,bottom,lineSize,ink);
            if(p.hasPrevious)write(c,"◀",lcd.left+12,bottom-29,10,ink,true);
            if(p.hasNext)write(c,"▶",lcd.left+12,bottom-4,10,ink,true);
        }
        c.restore();
    }
    /** Long single-value result pages, especially Distribution's P = result,
     * use horizontal LCD paging; short/multi-result pages keep normal
     * left/right navigation semantics.
     */
    private boolean resultValueNeedsPaging(){
        if(!pagesOpen||resultPages.length==0)return false;
        String text=resultPages[resultPageIndex];
        int split=text.indexOf(" = ");
        if(split<0||text.indexOf('\n')>=0)return false;
        String numeric=text.substring(split+3).trim();
        pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextSize(16f*lcdTypeScale);
        return pen.measureText(numeric)>lcd.width()*.68f;
    }

    private void turnLcdValuePage(int delta){
        if(delta!=0){lcdValuePage=Math.max(0,lcdValuePage+delta);invalidate();}
    }
    /** Full LCD-height-aware MathIO layout: left-aligned input, independent right-aligned answer.
     * Parenthesized fraction, power, mixed and radical templates can be nested. Long expressions
     * scroll around the insertion cursor rather than being centred or shrunk to illegibility.
     */
    /** LCD-only spelling; the parser retains its canonical lower-case `ans`
     * variable and unchanged source offsets, so calculator behavior and
     * caret/touch selection remain authoritative in MathIO. */
    private static String lcdExpressionTokens(String source){
        return CombinatoricsNotation.display(source)
                .replaceAll("(?<![A-Za-z0-9_])ans(?![A-Za-z0-9_])","Ans");
    }
    private boolean drawNaturalMath(Canvas c,String expression,int ink){
        if(expression.isEmpty())return false;
        NaturalMathLayout.Plan math;
        try{math=NaturalMathLayout.layout(expression,cursor,26f);}
        catch(IllegalArgumentException ex){return false;}
        float left=lcd.left+13,right=lcd.right-12;
        float top=lcd.top+30,bottom=lcd.bottom-49;
        float scale=Math.min(1f,(bottom-top)/Math.max(1,math.bottom-math.top));
        float width=(right-left),visible=width/scale;
        float caretX=Float.isFinite(math.caretX)?math.caretX:math.width;
        float scroll=Math.max(0,Math.min(Math.max(0,math.width-visible),caretX-visible*.72f));
        float baseline=top-math.top*scale;
        mathTapPlan=math;mathTapLeft=left;mathTapBaseline=baseline;
        mathTapScale=scale;mathTapScroll=scroll;mathTapTop=top;mathTapBottom=bottom;
        c.save();c.clipRect(left-1,top-1,right+1,bottom+2);
        c.translate(left-scroll*scale,baseline);c.scale(scale,scale);
        if(mathSelectionStart>=0&&mathSelectionEnd>mathSelectionStart){
            NaturalMathLayout.Bounds bounds=math.selectionBounds(mathSelectionStart,mathSelectionEnd,26f);
            if(bounds!=null){
                pen.setColor(Color.rgb(151,169,163));
                c.drawRoundRect(new RectF(bounds.left,bounds.top,bounds.right,bounds.bottom),2,2,pen);
            }
        }
        pen.setTextAlign(Paint.Align.LEFT);pen.setTypeface(android.graphics.Typeface.create("sans-serif",1));
        pen.setColor(ink);
        for(NaturalMathLayout.Glyph glyph:math.glyphs){
            pen.setColor(glyph.active||glyph.text.contains("│")?ink:Color.rgb(104,119,111));
            pen.setTextSize(glyph.size);c.drawText(lcdExpressionTokens(glyph.text),glyph.x,glyph.y,pen);
        }
        pen.setColor(ink);
        for(NaturalMathLayout.Rule rule:math.rules)
            line(c,ink,1.6f,rule.x1,rule.y1,rule.x2,rule.y2);
        c.restore();
        if(scroll>1)write(c,"◀",lcd.left+5,lcd.top+63,9,ink,true);
        if(math.width>visible+scroll+1)write(c,"▶",lcd.right-5,lcd.top+63,9,ink,true);
        return true;
    }
    /** The physical ES MODE LCD uses four rows and two numbered columns.
     * Avoid centering a 40+ character string that will bleed outside the bezel. */
    private void drawEsModeMenu(Canvas c,int ink){
        String[][] names={{"1:COMP","2:CMPLX"},{"3:STAT","4:BASE-N"},
                          {"5:EQN","6:MATRIX"},{"7:TABLE","8:VECTOR"}};
        float left=lcd.left+16,split=lcd.left+lcd.width()*.51f;
        float first=lcd.top+53,step=Math.min(30f,(lcd.height()-73f)/3f);
        c.save();c.clipRect(lcd.left+8,lcd.top+23,lcd.right-8,lcd.bottom-5);
        for(int row=0;row<names.length;row++){
            float y=first+row*step;
            leftText(c,names[row][0],left,y,16,ink);
            leftText(c,names[row][1],split,y,16,ink);
        }
        c.restore();
    }
    private static String tail(String value,int cap){return value.length()>cap?"◀"+value.substring(value.length()-cap):value;}
    private void display(Canvas c){
        rect(c,enhancedProfile?Color.rgb(72,135,148):Color.rgb(114,121,122),
                lcd.left-5,lcd.top-5,lcd.width()+10,lcd.height()+10,8);
        // Enhanced uses its own legible screen tint; hardware modes retain their LCD colours.
        int tint=Math.round((contrast-5)*3);
        int base=enhancedProfile?228:cw?207:189;
        int green=enhancedProfile?240:cw?216:206;
        int blue=enhancedProfile?235:cw?206:184;
        rect(c,Color.rgb(Math.max(150,Math.min(245,base-tint)),
                Math.max(160,Math.min(245,green-tint)),Math.max(145,Math.min(245,blue-tint))),
                lcd.left,lcd.top,lcd.width(),lcd.height(),4);
        if(!powered)return;
        int ink=Color.rgb(25,44,36);
        if(cw){
            drawCwStatusBar(c,ink);
            if(mode.startsWith("BASE-N")&&!menuOpen&&!entryOpen){
                leftText(c,BaseNLcdLayout.radixHeading(mode,true),lcd.left+13,
                        lcd.top+39,12,ink);
            }
        }else if(!numberTableOpen||menuOpen||entryOpen){
            if(mode.startsWith("BASE-N")){
                leftText(c,BaseNLcdLayout.radixHeading(mode,false),lcd.left+13,lcd.top+17,12,ink);
                if(shift)write(c,"S",lcd.right-35,lcd.top+17,11,ink,true);
                if(alpha)write(c,"A",lcd.right-18,lcd.top+17,11,ink,true);
            }else write(c,(shift?"S  ":"")+(alpha?"A  ":"")+(overwrite?"OVR  ":"")+
                    "ES "+mode+"  "+angle,lcd.centerX(),lcd.top+17,12,ink,true);
        }
        // Errors and informational LCD dialogs must be on top of an underlying
        // Distribution List (or any other retained editor). Otherwise an invalid
        // p appears to do nothing because the x/P grid paints over the error.
        if(infoOpen){drawInfo(c,ink);return;}
        // The interactive surface must be on top of retained result/table pages.
        // The old order painted a Statistics/Equation result instead of an opened
        // TOOLS/CATALOG menu; it could leave that value on the menu's last line.
        if(menuOpen){drawMenu(c,ink);return;}
        if(entryOpen){drawEntry(c,ink);return;}
        if(numberTableOpen){drawNumberTable(c,ink);return;}
        if(distributionOpen&&distributionList!=null){drawDistribution(c,ink);return;}
        if(statisticsResultsOpen){drawStatisticsResults(c,ink);return;}
        if(pagesOpen){drawResultPage(c,ink);return;}
        if(gridOpen){drawGrid(c,ink);return;}
        if(variableOpen){drawVariableList(c,ink);return;}
        if(mathBoxOpen){drawMathBox(c,ink);return;}
        if(statOpen){drawStatistics(c,ink);return;}
        if(homeOpen&&cw){
            drawHome(c,ink);return;
        }
        if(sheetOpen){drawSpreadsheet(c,ink);return;}
        if(plotMode==1){drawCirclePlot(c,ink);return;}
        if(plotMode==2){drawNumberLine(c,ink);return;}
        if(plotMode==3){drawFunctionGraph(c,ink);return;}
        if(modeMenu&&!cw){drawEsModeMenu(c,ink);return;}
        String editor=expression.isEmpty()?"0":
                lcdExpressionTokens(expression.substring(0,cursor))+"│"+
                lcdExpressionTokens(expression.substring(cursor));
        if(!keyPrompt.isEmpty()){
            write(c,keyPrompt,lcd.centerX(),lcd.top+43,14,ink,true);
            write(c,"Select a marked key • AC cancel",lcd.centerX(),lcd.top+75,11,ink,false);
         } else if(!(!mode.startsWith("BASE-N")&&naturalDisplay&&drawNaturalMath(c,expression,ink)))
            leftText(c,tail(editor,wide?30:31),lcd.left+15,lcd.top+82,
                smallLineFont?(wide?21:23):(wide?26:28),ink);
        if(mode.startsWith("BASE-N")){
            if(!displayError&&BaseNLcdLayout.binaryMode(mode)&&
                    (result.length()==16||result.length()==32)){
                // The original CW uses TWO rows of 16 grouped bits. Drawing all
                // 32 digits on one canvas line clipped the highest-order bits.
                String[] lines=BaseNLcdLayout.binaryRows(result);
                float font=23f;
                pen.setTypeface(android.graphics.Typeface.MONOSPACE);
                while(font>11f){
                    pen.setTextSize(font*lcdTypeScale);
                    if(pen.measureText(lines[0])<=lcd.width()-30)break;
                    font-=.5f;
                }
                c.save();c.clipRect(lcd.left+9,lcd.top+111,lcd.right-8,lcd.bottom-5);
                if(lines.length==2){
                    right(c,lines[0],lcd.right-13,lcd.bottom-43,font,ink);
                    right(c,lines[1],lcd.right-13,lcd.bottom-14,font,ink);
                }else right(c,lines[0],lcd.right-13,lcd.bottom-15,font,ink);
                c.restore();
            }else{
                // Fit by measured glyph width, not by character-count estimates.
                float font=24;
                pen.setTypeface(android.graphics.Typeface.MONOSPACE);
                while(font>11){
                    pen.setTextSize(font*lcdTypeScale);
                    if(pen.measureText(result)<=lcd.width()-26)break;
                    font-=.5f;
                }
                c.save();c.clipRect(lcd.left+8,lcd.top+112,lcd.right-7,lcd.bottom-4);
                right(c,result,lcd.right-12,lcd.bottom-15,font,ink);
                c.restore();
            }
        }else if(displayError || !(naturalOutput&&
                (drawFractionAnswer(c,result,ink)||drawSymbolicAnswer(c,result,ink))))
            drawReadableValue(c,result,ink,lcd.bottom-17,lcd.width()-29);
    }
    /** Natural-entry renderer for a single editable fraction, radical or power.
     * More elaborate nested MathIO is still displayed linearly, never falsely
     * presented as full firmware-equivalent structured editing.
     */
    private boolean drawSimpleMath(Canvas c,String editor,int ink){
        if(editor.isEmpty())return false;
        if(drawMixedTemplate(c,editor,ink))return true;
        if(editor.charAt(0)=='('){
            int close=closingParen(editor,0);
            if(close>0&&close+2<editor.length()&&editor.charAt(close+1)=='/'&&
                    editor.charAt(close+2)=='('&&closingParen(editor,close+2)==editor.length()-1){
                String numerator=editor.substring(1,close);
                String denominator=editor.substring(close+3,editor.length()-1);
                boolean topCursor=cursor>=1&&cursor<=close;
                boolean bottomCursor=cursor>=close+3&&cursor<=editor.length()-1;
                if(topCursor)numerator=withCaret(numerator,cursor-1);
                if(bottomCursor)denominator=withCaret(denominator,cursor-close-3);
                if(numerator.isEmpty())numerator="□";
                if(denominator.isEmpty())denominator="□";
                float cx=lcd.centerX(),baseline=lcd.top+66;
                float size=Math.min(20,Math.max(11,270f/(Math.max(4,Math.max(numerator.length(),denominator.length())))));
                write(c,numerator,cx,baseline-18,size,ink,true);
                line(c,ink,2,cx-70,baseline-10,cx+70,baseline-10);
                write(c,denominator,cx,baseline+13,size,ink,true);
                return true;
            }
        }
        if(editor.startsWith("sqrt(")&&closingParen(editor,4)==editor.length()-1){
            String value=editor.substring(5,editor.length()-1);
            if(cursor>=5&&cursor<=editor.length()-1)value=withCaret(value,cursor-5);
            write(c,"√",lcd.centerX()-76,lcd.top+79,33,ink,false);
            line(c,ink,1.5f,lcd.centerX()-52,lcd.top+46,lcd.centerX()+91,lcd.top+46);
            write(c,value.isEmpty()?"□":value,lcd.centerX()+15,lcd.top+76,21,ink,true);
            return true;
        }
        if(drawSuperscript(c,editor,ink))return true;
        return false;
    }
    /** A true three-box MathIO mixed-number preview in the LCD. */
    private boolean drawMixedTemplate(Canvas c,String expression,int ink){
        int begin=expression.indexOf("mixed(");
        if(begin<0)return false;
        int open=begin+5,close=closingParen(expression,open);
        if(close<0)return false;
        String fields=expression.substring(open+1,close);
        String[] parts=fields.split(",",-1);
        if(parts.length!=3)return false;
        int firstComma=expression.indexOf(',',open+1),secondComma=expression.indexOf(',',firstComma+1);
        if(firstComma<0||secondComma<0)return false;
        String[] names={parts[0],parts[1],parts[2]};
        int[] starts={open+1,firstComma+1,secondComma+1};
        for(int i=0;i<3;i++){
            if(cursor>=starts[i]&&cursor<=starts[i]+parts[i].length())
                names[i]=withCaret(parts[i],cursor-starts[i]);
            if(names[i].isEmpty())names[i]="□";
        }
        String prefix=expression.substring(0,begin),suffix=expression.substring(close+1);
        // Fixed positions guarantee that the fraction rule never obscures text.
        float x=lcd.centerX(),base=lcd.top+77;
        int numSize=Math.max(12,Math.min(20,28-Math.max(names[1].length(),names[2].length())));
        float span=(Math.max(names[1].length(),names[2].length())*numSize*.48f)+10;
        span=Math.max(36,Math.min(span,95));
        write(c,names[0],x-70,base,23,ink,true);
        write(c,names[1],x+16,base-22,numSize,ink,true);
        line(c,ink,1.8f,x+16-span/2,base-13,x+16+span/2,base-13);
        write(c,names[2],x+16,base+7,numSize,ink,true);
        if(!prefix.isEmpty())write(c,tail(prefix,8),lcd.left+30,base,17,ink,false);
        if(!suffix.isEmpty())write(c,tail(suffix,8),lcd.right-33,base,17,ink,false);
        return true;
    }
    /** Superscript appears above the base, even for compound expressions
     * such as 1+2^(3) or 2^(3)+5. Nested templates remain a documented gap. */
    private boolean drawSuperscript(Canvas c,String expression,int ink){
        int at=expression.indexOf("^(");
        if(at<=0)return false;
        int close=closingParen(expression,at+1);
        if(close<0||expression.indexOf("^(",at+2)>=0)return false;
        String pre=expression.substring(0,at),exp=expression.substring(at+2,close),post=expression.substring(close+1);
        String base=pre;
        if(cursor<=at)base=withCaret(base,cursor);
        else if(cursor>=at+2&&cursor<=close)exp=withCaret(exp,cursor-at-2);
        else if(cursor>close)post=withCaret(post,cursor-close-1);
        if(exp.isEmpty())exp="□";
        float width=lcd.width()-42,mainSize=24,expSize=16;
        for(int i=0;i<7;i++){
            float rough=(base.length()+post.length())*mainSize*.56f+exp.length()*expSize*.54f;
            if(rough<=width)break;mainSize*=.89f;expSize*=.89f;
        }
        pen.setTypeface(android.graphics.Typeface.create("sans-serif",1));
        pen.setTextSize(mainSize);float baseW=pen.measureText(base),postW=pen.measureText(post);
        pen.setTextSize(expSize);float expW=pen.measureText(exp);
        float total=baseW+expW+postW+7;
        float left=lcd.centerX()-total/2f,baseline=lcd.top+82;
        pen.setColor(ink);pen.setTextAlign(Paint.Align.LEFT);pen.setTextSize(mainSize);
        c.drawText(base,left,baseline,pen);
        pen.setTextSize(expSize);c.drawText(exp,left+baseW+2,baseline-mainSize*.69f,pen);
        pen.setTextSize(mainSize);c.drawText(post,left+baseW+expW+7,baseline,pen);
        return true;
    }
    /**
     * Draw exact simple surd and pi results with a real fraction rule or radical
     * rather than printing a linear string of slash characters. Complex sums
     * remain text: rearranging their terms could change meaning.
     */
    private boolean drawSymbolicAnswer(Canvas canvas,String value,int ink){
        if(value==null||value.length()>45||!value.matches("[−-]?(?:[0-9]+)?(?:√[0-9]+|π)(?:/[0-9]+)?"))
            return false;
        String source=value.replace('−','-');
        java.util.regex.Matcher radical=java.util.regex.Pattern.compile("√([0-9]+)").matcher(source);
        source=radical.replaceAll("sqrt($1)");
        int slash=source.lastIndexOf('/');
        if(slash>0)source="("+source.substring(0,slash)+")/("+source.substring(slash+1)+")";
        NaturalMathLayout.Plan plan;
        try{plan=NaturalMathLayout.layoutResult(source,25f);}catch(RuntimeException ex){return false;}
        if(plan.width<=0)return false;
        float top=lcd.bottom-70,bottom=lcd.bottom-7;
        float scale=Math.min(1f,Math.min((lcd.width()-24)/plan.width,
            (bottom-top)/Math.max(1f,plan.bottom-plan.top)));
        if(scale<.60f)return false; // readable text pages instead of microscopic radical glyphs
        float base=top-plan.top*scale;
        canvas.save();canvas.clipRect(lcd.left+4,top-2,lcd.right-5,bottom+2);
        canvas.translate(lcd.right-15-plan.width*scale,base);
        canvas.scale(scale,scale);
        pen.setTextAlign(Paint.Align.LEFT);
        pen.setColor(ink);
        pen.setTypeface(android.graphics.Typeface.create("sans-serif",1));
        for(NaturalMathLayout.Glyph glyph:plan.glyphs){
            pen.setTextSize(glyph.size);
            canvas.drawText(glyph.text,glyph.x,glyph.y,pen);
        }
        for(NaturalMathLayout.Rule rule:plan.rules)
            line(canvas,ink,1.6f,rule.x1,rule.y1,rule.x2,rule.y2);
        canvas.restore();return true;
    }
    /** Draw computed proper/improper/mixed results with a horizontal fraction bar. */
    private boolean drawFractionAnswer(Canvas c,String value,int ink){
        if(value==null||!value.matches("[−-]?[0-9]+(?: [0-9]+)?/[0-9]+"))return false;
        int slash=value.indexOf('/'),space=value.lastIndexOf(' ',slash);
        String whole=space<0?"":value.substring(0,space);
        String numerator=value.substring(space+1,slash);
        String denominator=value.substring(slash+1);
        if(space<0&&numerator.startsWith("-")){
            whole="−";numerator=numerator.substring(1);
        }else if(space<0&&numerator.startsWith("−")){
            whole="−";numerator=numerator.substring(1);
        }
        float y=lcd.bottom-22;
        int nSize=18;
        pen.setTextSize(nSize);
        float fractionWidth=Math.max(pen.measureText(numerator),pen.measureText(denominator))+12;
        float wholeWidth=0;
        if(!whole.isEmpty()){pen.setTextSize(23);wholeWidth=pen.measureText(whole)+8;}
        float total=wholeWidth+fractionWidth,rightEdge=lcd.right-19;
        if(total>lcd.width()-32)return false;
        float fx=rightEdge-fractionWidth/2;
        if(!whole.isEmpty())write(c,whole,rightEdge-total+wholeWidth/2,y,23,ink,true);
        write(c,numerator,fx,y-13,nSize,ink,true);
        line(c,ink,1.6f,fx-fractionWidth/2,y-8,fx+fractionWidth/2,y-8);
        write(c,denominator,fx,y+10,nSize,ink,true);
        return true;
    }
    private static String withCaret(String text,int caret){
        int at=Math.max(0,Math.min(caret,text.length()));
        return text.substring(0,at)+"│"+text.substring(at);
    }
    private static int closingParen(String source,int open){
        if(open<0||open>=source.length()||source.charAt(open)!='(')return -1;
        int depth=0;
        for(int i=open;i<source.length();i++){
            if(source.charAt(i)=='(')depth++;
            if(source.charAt(i)==')'&&--depth==0)return i;
        }
        return -1;
    }
    /** Physical-style table: fixed headers, selected cell, and scrollable rows. */
    /** Official CW distribution list view: current x cell and computed P column.
     * Values retain their row order when the result column is populated. */
    /** Fit a grid value to its own cell rectangle, never overpainting neighbours.
     * Truncated data remains available in the selected-cell detail region.
     */
    private void drawCellText(Canvas c,String value,float center,float baseline,float cellWidth,
                              float preferredSize,int color,boolean bold){
        if(value==null)value="";
        pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextAlign(Paint.Align.CENTER);
        float size=preferredSize*lcdTypeScale;
        pen.setTextSize(size);
        float max=Math.max(15,cellWidth-7);
        while(size>9f&&pen.measureText(value)>max){size-=.5f;pen.setTextSize(size);}
        if(pen.measureText(value)>max){
            int characters=Math.max(3,(int)(max/Math.max(1f,pen.measureText("0"))));
            // A probability such as 0.000000012345 should never become
            // ...2345: the zeros determine its magnitude. Display a compact
            // scientific approximation instead; full digits remain below.
            while(characters>3&&pen.measureText(LcdNumericPreview.compactCell(value,characters))>max)
                characters--;
            value=LcdNumericPreview.compactCell(value,characters);
        }
        c.save();c.clipRect(center-cellWidth/2+2,baseline-20,center+cellWidth/2-2,baseline+4);
        write(c,value,center,baseline,size/lcdTypeScale,color,bold);
        c.restore();
    }
    /** Fixed-size physical LCD grid preview. The full, unchanged value is
     * available in the selected-value strip; never miniaturize probabilities. */
    private void drawDistributionCell(Canvas c,String value,float center,float baseline,
                                      float cellWidth,int color){
        if(value==null)value="";
        float size=12f*lcdTypeScale;
        float available=Math.max(15f,cellWidth-7);
        pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextAlign(Paint.Align.CENTER);
        pen.setTextScaleX(1f);
        pen.setTextSize(size);
        if(pen.measureText(value)>available){
            int chars=Math.max(3,(int)(available/Math.max(1f,pen.measureText("0"))));
            while(chars>3&&pen.measureText(LcdNumericPreview.compactCell(value,chars))>available)chars--;
            value=LcdNumericPreview.compactCell(value,chars);
        }
        c.save();c.clipRect(center-cellWidth/2+2,baseline-20,center+cellWidth/2-2,baseline+4);
        pen.setTextSize(size);pen.setColor(color);pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextAlign(Paint.Align.CENTER);pen.setTextScaleX(1f);
        c.drawText(value,center,baseline,pen);
        c.restore();
    }
    private void drawSelectedValue(Canvas c,String value,int ink){
        if(value==null)value="";
        if(!value.equals(lcdSelectedIdentity)){
            lcdSelectedIdentity=value;lcdSelectedPage=0;
        }
        float width=lcd.width()-57;
        // The Distribution / TABLE selected-value strip is a calculator detail line:
        // prefer physical scientific notation or fixed-size paging, not font shrinking.
        // Explicitly exponent-formatted selected values use the physical glyph.
        // Long raw cell contents must remain pageable (not silently reduced to a
        // scientific preview), so every original digit can still be inspected.
        boolean exponentText=value.matches("(?i).*[0-9][e][+-]?[0-9]+$");
        if(exponentText&&drawPhysicalScientific(c,value,ink,lcd.bottom-5,lcd.right-16,width,15f)){
            lcdSelectedPage=0;return;
        }
        pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextSize(15f*lcdTypeScale);
        if(pen.measureText(value)<=width){
            right(c,value,lcd.right-16,lcd.bottom-5,15f,ink);
            lcdSelectedPage=0;
        }else{
            pen.setTextSize(12f*lcdTypeScale);
            int columns=Math.max(4,(int)((width-8)/Math.max(1f,pen.measureText("W"))));
            LcdTextViewport.Page page=LcdTextViewport.selectedValuePage(value,columns,lcdSelectedPage);
            lcdSelectedPage=page.index;
            pen.setColor(ink);pen.setTypeface(android.graphics.Typeface.MONOSPACE);
            pen.setTextAlign(Paint.Align.RIGHT);pen.setTextScaleX(1f);
            pen.setTextSize(12f*lcdTypeScale);
            c.save();c.clipRect(lcd.left+42,lcd.bottom-21,lcd.right-13,lcd.bottom-1);
            c.drawText(page.lines[0],lcd.right-21,lcd.bottom-5,pen);
            c.restore();
            if(page.hasPrevious)write(c,"◀",lcd.left+11,lcd.bottom-5,9,ink,true);
            if(page.hasNext)write(c,"▶",lcd.left+25,lcd.bottom-5,9,ink,true);
        }
    }
    private void turnSelectedValuePage(int delta){
        lcdSelectedPage=Math.max(0,lcdSelectedPage+delta);invalidate();
    }
    private void drawDistribution(Canvas c,int ink){
        DistributionList d=distributionList;
        if(d==null)return;
        // Original ClassWiz: x and P narrow columns on the LEFT, app name on RIGHT.
        float x0=lcd.left+27f, p0=lcd.left+lcd.width()*.35f;
        float divider=lcd.left+lcd.width()*.59f;
        line(c,ink,1f,divider,lcd.top+22,divider,lcd.bottom-20);
        leftText(c,"x",x0+25,lcd.top+34,13,ink);
        leftText(c,"P",p0+14,lcd.top+34,13,ink);
        String[] name=d.title().split(" ");
        leftText(c,name[0],divider+8,lcd.top+37,13,ink);
        if(name.length>1)leftText(c,name[1],divider+8,lcd.top+56,13,ink);
        int count=distributionRowsVisible(),first=firstVisible(d.row(),d.rows(),count);
        float base=lcd.top+39f;
        for(int i=0;i<count&&first+i<d.rows();i++){
            int at=first+i;float y=base+i*17.5f;
            if(at==d.row()){
                float selectedX=d.column()==0?x0+2:p0-9;
                float selectedWidth=d.column()==0?Math.max(24,p0-x0-6):Math.max(25,divider-p0+5);
                rect(c,Color.rgb(37,50,39),selectedX,y,selectedWidth,17f,1);
            }
            leftText(c,Integer.toString(at+1),lcd.left+9,y+13,11,ink);
            String value=d.inputAt(at);
            if(at==d.row()&&d.typing())value+="│";
            drawDistributionCell(c,value,(x0+p0)/2+4,y+13,p0-x0-4,
                    at==d.row()&&d.column()==0?Color.WHITE:ink);
            drawDistributionCell(c,d.probabilityAt(at),p0+(divider-p0)/2,y+13,divider-p0-4,
                    at==d.row()&&d.column()==1?Color.WHITE:ink);
        }
        String chosen=d.column()==0?d.inputAt(d.row()):d.probabilityAt(d.row());
        drawSelectedValue(c,chosen,ink);
    }
    private void drawNumberTable(Canvas c,int ink){
        if(numberTable==null)return;
        int columns=numberTable.columns(),count=tableRowsVisible();
        float left=lcd.left+16f,right=lcd.right-16f,top=lcd.top+25f;
        float cellW=(right-left)/(columns+0.30f),rowNumberW=.30f*cellW;
        float headerH=23f,bodyH=Math.min(23f,(lcd.bottom-top-44f)/count);
        // CW grid has continuous, solid vertical and horizontal dividers.
        line(c,ink,1f,left,top,left,top+headerH+count*bodyH);
        for(int j=0;j<=columns;j++){
            float x=left+rowNumberW+j*cellW;
            line(c,ink,1f,x,top,x,top+headerH+count*bodyH);
        }
        line(c,ink,1f,left,top,right,top);
        for(int row=0;row<=count;row++){
            float y=top+headerH+row*bodyH;
            line(c,ink,1f,left,y,right,y);
        }
        for(int j=0;j<columns;j++)
            write(c,numberTable.header(j),left+rowNumberW+(j+.5f)*cellW,
                    top+16,13,ink,true);
        int first=numberTable.firstVisibleRow(count);
        for(int i=0;i<count;i++){
            int r=first+i;float y=top+headerH+i*bodyH;
            if(r>=numberTable.rows())break;
            write(c,Integer.toString(r+1),left+rowNumberW/2,y+bodyH*.73f,10,ink,true);
            for(int j=0;j<columns;j++){
                float x=left+rowNumberW+j*cellW;
                boolean selected=r==numberTable.row()&&j==numberTable.col();
                if(selected)rect(c,Color.rgb(43,55,47),x+1,y+1,cellW-2,bodyH-2,0);
                String value=numberTable.value(r,j);
                float size=value.length()>10?10f:12f;
                drawCellText(c,value,x+cellW/2,y+bodyH*.73f,cellW,size,
                        selected?Color.WHITE:ink,false);
            }
        }
        String detail;
        if(numberTable.value(numberTable.row(),numberTable.col()).isEmpty()){
            String header=numberTable.header(numberTable.col());
            detail=numberTable.col()==0 ? (numberTable.dual()?"f(x)/g(x): None":numberTable.header(1)+": None"):
                    header+": None";
        }else detail=numberTable.value(numberTable.row(),numberTable.col());
        drawSelectedValue(c,detail,ink);
    }
    /** Original CW Ratio: three editable coefficients embedded in A:B=X:D,
     * rather than the unrelated matrix-like coefficient table. */
    private void drawRatioEditor(Canvas c,int ink,CalculatorGrid g){
        boolean numerator="D".equals(g.heading(2));
        write(c,"Ratio",lcd.centerX(),lcd.top+30,14,ink,true);
        float y=lcd.top+83f,w=lcd.width();
        for(int col=0;col<3;col++){
            float x=lcd.left+w*CwCoefficientScreen.ratioCenter(col,numerator);
            if(g.column()==col)rect(c,Color.rgb(139,174,149),x-29,y-24,58,31,3);
            String value=g.text(0,col)+(g.column()==col&&g.editing()?"│":"");
            write(c,tail(value,8),x,y,22,ink,g.column()==col);
        }
        write(c,":",lcd.left+w*.265f,y,24,ink,false);
        write(c,"=",lcd.left+w*.50f,y,23,ink,false);
        write(c,":",lcd.left+w*.735f,y,24,ink,false);
        write(c,"X",lcd.left+w*(numerator?.625f:.85f),y,22,ink,true);
        write(c,(g.column()+1)+" / 3",lcd.right-21,lcd.bottom-12,11,ink,false);
    }
    /** Original CW Simul editor displays equations, not a spreadsheet grid.
     * The same coefficient storage is retained for editing and solving. */
    private void drawEquationEditor(Canvas c,int ink,CalculatorGrid g){
        boolean simultaneous=CwCoefficientScreen.simultaneous(gridTitle);
        boolean inequality=CwCoefficientScreen.inequality(gridTitle);
        int terms=g.columns-1;
        String[] symbols={"x","y","z","w"};
        write(c,simultaneous?"Simul Equation":inequality?"Inequality":"Polynomial",lcd.centerX(),lcd.top+28,14,ink,true);
        int rows=simultaneous?g.rows:1;
        float space=Math.min(32,(lcd.height()-75f)/Math.max(1,rows));
        float firstY=lcd.top+65f;
        float left=lcd.left+16f,width=lcd.width()-32f;
        // Keep the polynomial/inequality comparison on the SAME baseline as
        // the coefficients. Reserve real space for '=0', '>0', '≤0', etc.
        // Simultaneous equations use all the width for their right-hand value.
        float coefficientWidth=simultaneous?width:Math.max(60f,width-48f);
        for(int r=0;r<rows;r++){
            float y=firstY+r*space;
            for(int col=0;col<g.columns;col++){
                float cx=left+coefficientWidth*CwCoefficientScreen.expressionCenter(col,g.columns);
                float cellW=coefficientWidth/g.columns;
                if(g.row()==r&&g.column()==col)
                    rect(c,Color.rgb(139,174,149),cx-cellW*.43f,y-19,cellW*.86f,24,3);
                String text=g.text(r,col);
                if(g.row()==r&&g.column()==col&&g.editing())text+="│";
                float size=g.columns>=5?13:16;
                String term;
                if(simultaneous){
                    if(col==g.columns-1)term="="+tail(text,6);
                    else term=signedTerm(text,col==0)+symbols[col];
                }else{
                    int power=terms-col;
                    term=signedTerm(text,col==0)+(power==0?"":power==1?"x":"x"+superscript(power));
                }
                write(c,term,cx,y,size,ink,r==g.row()&&col==g.column());
            }
        }
        if(!simultaneous)write(c,inequality?CwCoefficientScreen.inequalitySuffix(gridTitle):"=0",
                lcd.right-28,firstY,14,ink,true);
        write(c,(g.row()+1)+" / "+g.rows,lcd.right-24,lcd.bottom-12,11,ink,false);
    }
    /** An entered negative coefficient is a subtraction term on the LCD,
     * not the visually misleading "+-3x". Symbolic input is not altered. */
    private static String signedTerm(String value,boolean first){
        String text=tail(value,6);
        if(text.startsWith("-"))return "−"+text.substring(1);
        if(text.startsWith("−"))return text;
        return (first?"":"+")+text;
    }
    private static String superscript(int n){
        switch(n){case 2:return "²";case 3:return "³";case 4:return "⁴";default:return "^"+n;}
    }
    /** CW Matrix and Vector editors use the geometric mathematical layout
     * of the dedicated register instead of an unrelated spreadsheet table.
     * The matching touch geometry is in CwModeEditorLayout. */
    private void drawRegisterEditor(Canvas c,int ink,CalculatorGrid g,boolean vector){
        String heading=vector?"Vector Editor":"Matrix Editor";
        write(c,heading,lcd.centerX(),lcd.top+26,14,ink,true);
        float xLeft=lcd.left+lcd.width()*.10f;
        float xRight=lcd.left+lcd.width()*.90f;
        float top=lcd.top+lcd.height()*.38f;
        float bottom=lcd.top+lcd.height()*.80f;
        float edgeLeft=xLeft-8f,edgeRight=xRight+8f;
        line(c,ink,1.7f,edgeLeft,top,edgeLeft,bottom);
        line(c,ink,1.7f,edgeLeft,top,edgeLeft+7,top);
        line(c,ink,1.7f,edgeLeft,bottom,edgeLeft+7,bottom);
        line(c,ink,1.7f,edgeRight,top,edgeRight,bottom);
        line(c,ink,1.7f,edgeRight-7,top,edgeRight,top);
        line(c,ink,1.7f,edgeRight-7,bottom,edgeRight,bottom);
        for(int row=0;row<g.rows;row++)for(int col=0;col<g.columns;col++){
            float cx=lcd.left+lcd.width()*CwModeEditorLayout.centerX(col,g.columns);
            float cy=lcd.top+lcd.height()*CwModeEditorLayout.centerY(row,g.rows);
            float width=(xRight-xLeft)/g.columns;
            float height=(bottom-top)/g.rows;
            boolean focused=row==g.row()&&col==g.column();
            if(focused)rect(c,Color.rgb(139,174,149),cx-width*.40f,
                    cy-height*.44f,width*.80f,height*.83f,3);
            String value=g.text(row,col)+(focused&&g.editing()?"│":"");
            int size=g.columns>=4?12:g.columns==3?14:17;
            if(value.length()>7)size=Math.max(10,size-2);
            write(c,tail(value,g.columns>=4?7:10),cx,cy+5,size,ink,focused);
        }
        write(c,(g.row()+1)+","+(g.column()+1),lcd.right-22,lcd.bottom-10,10,ink,false);
    }
    private void drawGrid(Canvas c,int ink){
        if(numericGrid==null)return;
        CalculatorGrid g=numericGrid;
        if(cw&&CwCoefficientScreen.ratio(gridTitle)){drawRatioEditor(c,ink,g);return;}
        if(cw&&CwCoefficientScreen.expressionGrid(gridTitle)){drawEquationEditor(c,ink,g);return;}
        if(cw&&gridTitle.contains("MATRIX EDITOR")){drawRegisterEditor(c,ink,g,false);return;}
        if(cw&&gridTitle.contains("VECTOR EDITOR")){drawRegisterEditor(c,ink,g,true);return;}
        write(c,tail(gridTitle,44),lcd.centerX(),lcd.top+30,12,ink,true);
        int shown=Math.min(4,g.columns);
        int first=g.firstVisibleColumn(shown);
        float x0=lcd.left+34,cellW=(lcd.width()-42)/shown;
        for(int col=first;col<first+shown;col++)
            write(c,g.heading(col),x0+(col-first+.5f)*cellW,lcd.top+46,11,ink,true);
        float rowH=18.5f,top=lcd.top+50;
        int visible=statRowsVisible(),firstRow=firstVisible(g.row(),g.rows,visible);
        for(int index=0;index<visible&&firstRow+index<g.rows;index++){
            int row=firstRow+index;
            write(c,Integer.toString(row+1),lcd.left+22,top+index*rowH+13,11,ink,false);
            for(int col=first;col<first+shown;col++){
                float x=x0+(col-first)*cellW;
                if(row==g.row()&&col==g.column())
                    rect(c,Color.rgb(139,174,149),x+1,top+index*rowH,cellW-3,rowH-1,2);
                String value=g.text(row,col);
                if(row==g.row()&&col==g.column()&&g.editing())value+="│";
                write(c,tail(value,Math.max(5,17/shown+4)),x+cellW/2,top+index*rowH+13,
                        shown>=4?11:13,ink,row==g.row()&&col==g.column());
            }
        }
        if(g.columns>shown)
            write(c,"◀ Col "+(first+1)+"–"+(first+shown)+" / "+g.columns+" ▶",lcd.centerX(),lcd.bottom-27,10,ink,true);
        String fullGridCell=g.text(g.row(),g.column());
        if(fullGridCell.length()>11)drawSelectedValue(c,fullGridCell,ink);
        else write(c,"EXE next/solve • ↑↓←→ cell • DEL edit",lcd.centerX(),lcd.bottom-9,9,ink,false);
    }
    /** A genuine stacked MathO fraction for Ratio and Equation solution pages. */
    private boolean drawPageFraction(Canvas c,String raw,int ink,float baseline){
        if(raw==null||!raw.matches("[−-]?[0-9]+(?: [0-9]+)?/[0-9]+"))return false;
        int slash=raw.indexOf('/'),space=raw.lastIndexOf(' ',slash);
        String numerator=raw.substring(space+1,slash),denominator=raw.substring(slash+1);
        String whole=space<0?"":raw.substring(0,space);
        if(space<0&&(numerator.startsWith("-")||numerator.startsWith("−"))){
            whole="−";numerator=numerator.substring(1);
        }
        pen.setTextSize(20);
        float barWidth=Math.max(32,Math.max(pen.measureText(numerator),pen.measureText(denominator))+14);
        if(barWidth+Math.max(0,whole.length()*13)>lcd.width()-30)return false;
        float cx=lcd.right-18-barWidth/2;
        if(!whole.isEmpty())write(c,whole,cx-barWidth/2-18,baseline,21,ink,true);
        write(c,numerator,cx,baseline-15,20,ink,true);
        line(c,ink,1.9f,cx-barWidth/2,baseline-8,cx+barWidth/2,baseline-8);
        write(c,denominator,cx,baseline+13,20,ink,true);
        return true;
    }
    private void drawPageValue(Canvas c,String value,int ink,float baseline){
        float max=lcd.width()*.68f;
        if(drawPhysicalScientific(c,value,ink,baseline,lcd.right-14,max,22f))return;
        pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        float size=24f;pen.setTextSize(size*lcdTypeScale);
        while(size>12f&&pen.measureText(value)>max){size-=.5f;pen.setTextSize(size*lcdTypeScale);}
        if(pen.measureText(value)<=max)right(c,value,lcd.right-14,baseline,size,ink);
        else{
            // Put the complete value on its own readable line beneath its label.
            // Two-line result must end above the fixed BACK/next footer.
            // Previously it was rendered at bottom-18 and overlapped that line.
            drawReadableValue(c,value,ink,lcd.bottom-34,lcd.width()-29);
        }
    }
    private void drawResultPage(Canvas c,int ink){
        write(c,tail(pagesTitle,40),lcd.centerX(),lcd.top+28,13,ink,true);
        String text=resultPages[resultPageIndex];
        String[] lines=text.split("\n",-1);
        if(lines.length==2&&lines[0].contains(" of y")&&lines[1].contains("=")){
            // fx-991CW polynomial vertex: descriptive heading, x=/y= at
            // left, value at right; not a centred generic result page.
            float headingSize=16;
            while(headingSize>11&&textWidth(lines[0],headingSize)>lcd.width()-30)headingSize-=.5f;
            leftText(c,lines[0],lcd.left+18,lcd.top+53,headingSize,ink);
            String[] pair=lines[1].split("=",2);
            leftText(c,pair[0].trim()+" =",lcd.left+23,lcd.top+89,20,ink);
            String value=pair.length>1?pair[1].trim():"";
            float size=25;
            while(size>14&&textWidth(value,size)>lcd.width()*.72f)size-=1;
            if(!(naturalOutput&&drawPageFraction(c,value,ink,lcd.top+89)))
                drawPageValue(c,value,ink,lcd.top+89);
        }else if(lines.length==1&&text.contains(" = ")&&!text.contains("No Local")){
            int split=text.indexOf(" = ");
            String label=text.substring(0,split)+" =";
            float labelSize=20;
            while(labelSize>11&&textWidth(label,labelSize)>lcd.width()*.54f)labelSize-=.5f;
            leftText(c,label,lcd.left+23,lcd.top+85,labelSize,ink);
            String value=text.substring(split+3);
            float size=25;
            while(size>13&&textWidth(value,size)>lcd.width()*.72f)size-=1;
            if(!(naturalOutput&&drawPageFraction(c,value,ink,lcd.top+85)))
                drawPageValue(c,value,ink,lcd.top+85);
        }else{
            for(int i=0;i<Math.min(3,lines.length);i++){
                float size=18;
                while(size>12&&textWidth(lines[i],size)>lcd.width()-28)size-=1;
                write(c,lines[i],lcd.centerX(),lcd.top+56+i*24,size,ink,i==0);
            }
        }
        if(cw&&(CwCoefficientScreen.ratio(pagesTitle)||
                CwCoefficientScreen.simultaneous(pagesTitle)||CwCoefficientScreen.polynomial(pagesTitle))){
            if(resultPages.length>1){
                if(resultPageIndex>0)write(c,"▲",lcd.right-29,lcd.top+27,12,ink,true);
                if(resultPageIndex<resultPages.length-1)write(c,"▼",lcd.right-16,lcd.top+27,12,ink,true);
            }
            write(c,Integer.toString(resultPageIndex+1),lcd.right-22,lcd.bottom-7,11,ink,false);
        }else write(c,(resultPageIndex+1)+" / "+resultPages.length+"  ↑↓/EXE next • BACK edit",lcd.centerX(),lcd.bottom-7,10,ink,false);
    }
    /** fx-991CW statistics result list: only the actual rows scroll. There is
     * no changing mean/value overlay at the bottom. Regression results show the
     * selected y equation, not a second 'Reg Results' banner.
     */
    private void drawStatisticsResults(Canvas c,int ink){
        boolean regression=statisticsResultsTitle!=null&&statisticsResultsTitle.startsWith("y=");
        if(regression){
            float headingSize=14f;
            pen.setTypeface(android.graphics.Typeface.MONOSPACE);
            pen.setTextScaleX(1f);
            pen.setTextSize(headingSize*lcdTypeScale);
            while(headingSize>10f&&pen.measureText(statisticsResultsTitle)>lcd.width()-36f){
                headingSize-=.5f;pen.setTextSize(headingSize*lcdTypeScale);
            }
            leftText(c,statisticsResultsTitle,lcd.left+18,lcd.top+41,headingSize,ink);
        }
        float firstY=statisticsFirstBaseline(),rowHeight=statisticsRowHeight();
        int visible=resultsRowsVisible();
        float rightEdge=lcd.right-16f,labelX=lcd.left+19f;
        float totalWidth=rightEdge-labelX;
        for(int i=0;i<visible&&statisticsResultsOffset+i<statisticsResultsLabels.length;i++){
            int at=statisticsResultsOffset+i;
            float y=firstY+i*rowHeight;
            String label=statisticsResultsLabels[at]+" =";
            String value=statisticsResultsValues[at];
            pen.setTypeface(android.graphics.Typeface.MONOSPACE);
            pen.setTextScaleX(1f);
            float labelSize=13.5f;
            pen.setTextSize(labelSize*lcdTypeScale);
            // Reserve most of the LCD for the result, including long scientific
            // notation. Long labels shrink independently from the value.
            float labelBudget=Math.max(54f,totalWidth*.39f);
            while(labelSize>10f&&pen.measureText(label)>labelBudget){
                labelSize-=.5f;pen.setTextSize(labelSize*lcdTypeScale);
            }
            float labelWidth=pen.measureText(label);
            leftText(c,label,labelX,y,labelSize,ink);
            float valueLeft=labelX+labelWidth+9f;
            float available=Math.max(0f,rightEdge-valueLeft);
            float valueSize=13.5f;
            pen.setTypeface(android.graphics.Typeface.MONOSPACE);
            pen.setTextScaleX(1f);pen.setTextSize(valueSize*lcdTypeScale);
            // Only permit scientific rendering when its *whole* mantissa and
            // exponent have room. A clipped mantissa can look like a wrong
            // calculation even when the underlying value is correct.
            if(available>=70f&&drawPhysicalScientific(c,value,ink,y,rightEdge,available,valueSize))continue;
            while(valueSize>10f&&pen.measureText(value)>available){
                valueSize-=.5f;pen.setTextSize(valueSize*lcdTypeScale);
            }
            String preview=value;
            if(pen.measureText(preview)>available){
                // Mark an incomplete preview explicitly; tapping the row opens
                // every original character in a scrollable full-value view.
                while(preview.length()>1&&pen.measureText("…"+preview)>available)
                    preview=preview.substring(1);
                preview="…"+preview;
                if(pen.measureText(preview)>available)preview="…";
            }
            c.save();c.clipRect(valueLeft,y-rowHeight+3f,rightEdge+2,y+4f);
            right(c,preview,rightEdge,y,valueSize,ink);
            c.restore();
        }
        if(statisticsResultsLabels.length>visible){
            float trackTop=lcd.top+(regression?50:30),trackBottom=lcd.bottom-13;
            float section=(trackBottom-trackTop)*visible/statisticsResultsLabels.length;
            float scrollable=Math.max(1,statisticsResultsLabels.length-visible);
            float travel=trackBottom-trackTop-section;
            rect(c,Color.rgb(110,124,114),lcd.right-6,
                trackTop+travel*statisticsResultsOffset/scrollable,3,Math.max(8,section),1);
        }
    }
    private float textWidth(String text,float size){
        pen.setTextSize(size);return pen.measureText(text);
    }
    private void drawInfo(Canvas c,int ink){
        write(c,tail(infoTitle,45),lcd.centerX(),lcd.top+29,12,ink,true);
        String[] lines=infoText.split("\n",-1);
        for(int i=0;i<infoRowsVisible()&&infoOffset+i<lines.length;i++){
            write(c,tail(lines[infoOffset+i],47),lcd.centerX(),lcd.top+45+i*19,12,ink,false);
        }
        write(c,"↑↓ scroll   BACK close",lcd.centerX(),lcd.bottom-7,10,ink,true);
    }
    /** Visual labels only; keep internal menu IDs stable for source compatibility. */
    private String visiblePhysicalTitle(String original){
        if(enhancedProfile || original==null)return original;
        if(original.startsWith("CW • "))return "fx-991CW • "+original.substring(5);
        if(original.startsWith("ES • "))return "fx-991ES • "+original.substring(5);
        return original;
    }
    private void drawMenu(Canvas c,int ink){
        write(c,tail(visiblePhysicalTitle(menuTitle),41),lcd.centerX(),lcd.top+32,14,ink,true);
        int count=menuRowsVisible(),first=firstVisible(menuIndex,menuItems.length,count);
        for(int i=0;i<count&&first+i<menuItems.length;i++){
            int idx=first+i;float top=lcd.top+38+i*menuRowHeight();
            if(idx==menuIndex)rect(c,Color.rgb(145,169,149),lcd.left+9,top,lcd.width()-18,menuRowHeight()-1,3);
            String text=cw?menuItems[idx]:(idx+1)+"  "+menuItems[idx];
            float size=15.5f;
            boolean hasSubmenu=cw&&idx<menuChildren.length&&menuChildren[idx];
            while(size>11.5f&&textWidth(text,size)>lcd.width()-(hasSubmenu?57:39))size-=.5f;
            leftText(c,text,lcd.left+20,top+menuRowHeight()*.73f,size+0.5f,
                    idx==menuIndex?Color.rgb(21,47,29):ink);
            if(hasSubmenu)write(c,"›",lcd.right-21,top+menuRowHeight()*.72f,16,
                    idx==menuIndex?Color.rgb(21,47,29):ink,true);
        }
        // Footer stays in its own LCD band; never reuse result/selected-cell text.
        line(c,Color.rgb(132,152,143),.6f,lcd.left+11,lcd.bottom-22,lcd.right-11,lcd.bottom-22);
        write(c,cw?"↑↓ select  EXE/→ enter  ← BACK":"↑↓ select  1–9 direct  AC close",lcd.centerX(),lcd.bottom-7,9,ink,false);
    }
    /** LCD parameter list with N, p, Execute (or lambda, Execute).
     * A selected field highlights in dark ink; no phone-style text dialog. */
    private void drawDistributionParameterEntry(Canvas c,int ink){
        int count=entryDistributionLabels.length;
        leftText(c,tail(entryTitle,19),lcd.left+18,lcd.top+29,16,ink);
        float firstTop=lcd.top+39;
        float available=Math.max(55,lcd.height()-88);
        float rowHeight=Math.min(25f,Math.max(18f,available/(count+1)));
        for(int i=0;i<count;i++){
            float y=firstTop+i*rowHeight;
            boolean selected=i==entryStep&&!entryExecuteSelected;
            if(selected)rect(c,Color.rgb(37,50,39),lcd.left+14,y-2,lcd.width()-28,rowHeight-1,1);
            int color=selected?Color.WHITE:ink;
            leftText(c,entryDistributionLabels[i],lcd.left+26,y+rowHeight*.72f,16,color);
            String v=entryDistributionValues[i];
            if(selected)v=withCaret(v,entryCursor);
            float valueX=lcd.left+lcd.width()*.39f;
            float valueW=lcd.right-16-valueX;
            drawCellText(c,":"+v,valueX+valueW/2,y+rowHeight*.72f,valueW,16,color,selected);
        }
        float actionY=firstTop+count*rowHeight;
        if(entryExecuteSelected)
            rect(c,Color.rgb(37,50,39),lcd.left+14,actionY-2,lcd.width()-28,rowHeight,1);
        leftText(c,"▸"+entryActionLabel,lcd.left+19,actionY+rowHeight*.73f,16,
                entryExecuteSelected?Color.WHITE:ink);
        write(c,"↑↓ select • EXE confirm",lcd.centerX(),lcd.bottom-7,9,ink,false);
    }
    private void drawEntry(Canvas c,int ink){
        if(entryDistributionParameters){drawDistributionParameterEntry(c,ink);return;}
        boolean solverEquation=cw&&"SOLVER • Equation".equals(entryTitle);
        boolean solverGuess=cw&&"SOLVER • Initial Value".equals(entryTitle);
        if(solverEquation||solverGuess){
            write(c,solverGuess?"Enter Initial":"Solver",lcd.centerX(),lcd.top+32,14,ink,true);
            if(solverGuess)leftText(c,"Value",lcd.left+17,lcd.top+55,12,ink);
        }else{
            write(c,tail(entryTitle,30),lcd.centerX(),lcd.top+31,12,ink,true);
            write(c,(entryStep+1)+"/"+entryTotal+"  "+tail(entryPrompt,35),lcd.centerX(),lcd.top+55,11,ink,false);
        }
        String caret=entryText.substring(0,entryCursor)+"│"+entryText.substring(entryCursor);
        if(!solverGuess||!entryExecuteSelected)
            rect(c,Color.rgb(158,181,158),lcd.left+12,lcd.top+64,lcd.width()-24,34,3);
        String shown=solverGuess?entryPrompt+" "+(entryExecuteSelected?entryText:caret):caret;
        float font=15;
        pen.setTypeface(android.graphics.Typeface.MONOSPACE);
        pen.setTextSize(font*lcdTypeScale);
        while(font>10&&pen.measureText(shown)>lcd.width()-39){font-=.5f;pen.setTextSize(font*lcdTypeScale);}
        leftText(c,tail(shown,51),lcd.left+19,lcd.top+86,font,ink);
        if(solverGuess){
            float selectTop=lcd.top+110;
            if(entryExecuteSelected)
                rect(c,Color.rgb(145,169,149),lcd.left+12,selectTop,lcd.width()-24,27,3);
            leftText(c,"Execute",lcd.left+22,selectTop+19,17,ink);
            write(c,"↑↓ select  EXE confirm",lcd.centerX(),lcd.bottom-23,10,ink,false);
            write(c,"BACK: solve target",lcd.centerX(),lcd.bottom-9,10,ink,false);
        }else{
            write(c,solverEquation?"EXE: solve target   CATALOG: =":
                    "EXE next/solve • ↑↓ field • DEL backspace",
                    lcd.centerX(),lcd.bottom-23,10,ink,false);
            write(c,solverEquation?"VARIABLE: insert symbol  BACK: Equation":
                    "Tap value: edit all fields  •  BACK exit",
                    lcd.centerX(),lcd.bottom-9,10,ink,false);
        }
    }
    /** The same five top-level profiles are used by the drawing and touch hitboxes. */
    private static final String[] PROFILE_KEYS={"ES","CW","ENHANCED","DJ-120D","MJ-12D"};
    private static final String[] PROFILE_TITLES={
        "fx-991ES • CLASSIC","fx-991CW • MENU","ARCMATH • ADVANCED",
        "DJ-120D • REVIEW","MJ-12D • COMPACT"};
    private static final String[] PROFILE_SUBTITLES={
        "Original model • unofficial","Original model • unofficial","Graphing and scientific tools",
        "Original model • unofficial","Original model • unofficial"};
    private static final int[] PROFILE_COLORS={
        Color.rgb(193,199,212),Color.rgb(56,61,73),Color.rgb(29,97,106),
        Color.rgb(79,82,111),Color.rgb(84,78,54)};
    private void drawChooser(Canvas c,float virtualW,float virtualH){
        int dark=Color.rgb(28,33,44),white=Color.rgb(243,246,246);
        rect(c,dark,0,0,virtualW,virtualH,0);
        write(c,"A R C M A T H  S T U D I O",virtualW/2,virtualH*.135f,wide?31:26,white,true);
        write(c,"SELECT CALCULATOR MODE",virtualW/2,virtualH*.205f,wide?18:16,
                Color.rgb(195,216,216),true);
        if(!wide){
            float top=ES_H*.265f,height=ES_H*.105f,gap=ES_H*.016f;
            for(int i=0;i<PROFILE_KEYS.length;i++){
                float y=top+i*(height+gap);
                rect(c,PROFILE_COLORS[i],24,y,virtualW-48,height,13);
                int fg=i==0?Color.rgb(38,42,60):white;
                write(c,PROFILE_TITLES[i],virtualW/2,y+height*.43f,19,fg,true);
                write(c,PROFILE_SUBTITLES[i],virtualW/2,y+height*.76f,12,fg,false);
            }
        }else{
            float gap=10f,margin=14f,cell=(WIDE_W-2*margin-4*gap)/5f;
            for(int i=0;i<PROFILE_KEYS.length;i++){
                float x=margin+i*(cell+gap),y=WIDE_H*.31f,height=WIDE_H*.47f;
                rect(c,PROFILE_COLORS[i],x,y,cell,height,13);
                int fg=i==0?Color.rgb(38,42,60):white;
                String[] head=PROFILE_TITLES[i].split(" • ");
                write(c,head[0],x+cell/2,y+height*.37f,15,fg,true);
                if(head.length>1)write(c,head[1],x+cell/2,y+height*.49f,13,fg,true);
                // Two-line commercial descriptions stay within narrow landscape cards.
                if(i>=3){
                    write(c,"12-digit",x+cell/2,y+height*.67f,12,fg,false);
                    write(c,i==3?"Review functions":"Compact layout",x+cell/2,y+height*.77f,12,fg,false);
                }else write(c,i==2?"Advanced tools":"Scientific",x+cell/2,
                    y+height*.71f,12,fg,false);
            }
        }
        write(c,"Independent app • not affiliated with original manufacturers",virtualW/2,virtualH*.92f,14,
                Color.rgb(211,220,225),false);
    }
    private void drawHome(Canvas c,int ink){
        int page=homeIndex/6,first=page*6;
        write(c,"HOME   PAGE "+(page+1)+" / 3",lcd.centerX(),lcd.top+30,14,ink,true);
        float gap=6,cellW=(lcd.width()-22-2*gap)/3,cellH=68;
        for(int i=0;i<6&&first+i<APPS.length;i++){
            int row=i/3,col=i%3,idx=first+i;
            float x=lcd.left+11+col*(cellW+gap),y=lcd.top+39+row*(cellH+5);
            boolean selected=idx==homeIndex;
            if(selected)rect(c,Color.rgb(39,61,49),x,y,cellW,cellH,5);
            int iconInk=selected?Color.rgb(242,248,240):ink;
            drawHomeIcon(c,idx,x+cellW/2,y+25,iconInk);
            String caption=APPS[idx];
            if(caption.length()>11)caption=caption.substring(0,10)+"…";
            write(c,caption,x+cellW/2,y+57,13,iconInk,selected);
        }
        write(c,"▲ ▼ ◀ ▶  •  EXE",lcd.centerX(),lcd.bottom-12,11,ink,true);
    }
    /** HOME icons redrawn from the original fx-991CW 13-app icon inventory.
     * They are crisp original vector reconstructions, not proprietary bitmaps.
     * Screen captions and input actions remain independent of the icon artwork.
     */
    private void drawHomeIcon(Canvas c,int idx,float cx,float cy,int color){
        float x=cx-18;
        switch(idx){
            case 0: // Calculate: operation-symbol cluster (×,÷,+,=), not x²+1.
                write(c,"×",cx-8,cy-4,16,color,true);
                write(c,"÷",cx+8,cy-4,16,color,true);
                write(c,"+",cx-8,cy+12,17,color,true);
                write(c,"=",cx+8,cy+12,17,color,true);
                break;
            case 1: // Statistics: outlined staggered histogram with baseline.
                line(c,color,1.6f,x+3,cy+12,x+33,cy+12);
                int[] heights={21,15,26,18,12};
                for(int j=0;j<heights.length;j++)outline(c,color,x+5+j*5.5f,cy+11-heights[j],5.2f,heights[j],.25f);
                break;
            case 2: // Distribution: symmetric normal density over baseline.
                line(c,color,1.1f,x+2,cy+11,x+34,cy+11);
                for(int j=0;j<24;j++){
                    float a=(j-12)/4.5f,b=(j+1-12)/4.5f;
                    line(c,color,1.7f,x+2+j*1.33f,cy+10-25f*(float)Math.exp(-a*a*.5f),
                        x+2+(j+1)*1.33f,cy+10-25f*(float)Math.exp(-b*b*.5f));
                }
                break;
            case 3: // Spreadsheet: wide grid with dark header and one active cell.
                outline(c,color,x+1,cy-13,35,26,1);
                rect(c,color,x+2,cy-12,33,5,.5f);
                for(int j=1;j<4;j++)line(c,color,1f,x+1+j*8.75f,cy-13,x+1+j*8.75f,cy+13);
                for(int j=1;j<3;j++)line(c,color,1f,x+1,cy-13+j*8.7f,x+36,cy-13+j*8.7f);
                rect(c,color,x+11,cy-2,6,6,.3f);
                break;
            case 4: // Table: two-column grid with header and two cells.
                outline(c,color,x+4,cy-13,29,26,1);
                rect(c,color,x+5,cy-12,27,7,.3f);
                line(c,color,1f,x+18.5f,cy-13,x+18.5f,cy+13);
                line(c,color,1f,x+4,cy-4,x+33,cy-4);
                line(c,color,1f,x+4,cy+4,x+33,cy+4);
                break;
            case 5: // Equation: original icon reads xy=0, not x²=0.
                write(c,"xy=0",cx,cy+6,17,color,true);break;
            case 6: // Inequality: original icon reads xy>0, not x²>0.
                write(c,"xy>0",cx,cy+6,17,color,true);break;
            case 7: // Complex: i + argument wedge on split rectangle.
                outline(c,color,x+5,cy-12,29,25,1);
                line(c,color,1f,x+19,cy-12,x+19,cy+13);
                write(c,"i",x+12,cy+5,16,color,true);
                line(c,color,1.5f,x+22,cy+8,x+31,cy-7);
                line(c,color,1f,x+22,cy+8,x+31,cy+8);
                break;
            case 8: // Base-N: 2, 8, 10 and 16 radix-number tokens.
                write(c,"2 8",cx-10,cy-1,14,color,true);
                write(c,"10",cx+6,cy+9,13,color,true);
                write(c,"16",cx+17,cy-5,10,color,true);
                break;
            case 9: // Matrix: brackets enclosing a two-column array.
                line(c,color,1.9f,x+3,cy-13,x+3,cy+13);
                line(c,color,1.9f,x+3,cy-13,x+9,cy-13);
                line(c,color,1.9f,x+3,cy+13,x+9,cy+13);
                line(c,color,1.9f,x+34,cy-13,x+34,cy+13);
                line(c,color,1.9f,x+28,cy-13,x+34,cy-13);
                line(c,color,1.9f,x+28,cy+13,x+34,cy+13);
                for(int a=0;a<2;a++)for(int b=0;b<3;b++)rect(c,color,x+12+a*8,cy-9+b*8,5,5,.4f);
                break;
            case 10: // Vector: two axis-arrows and a diagonal vector.
                line(c,color,1.8f,x+7,cy+12,x+7,cy-12);
                line(c,color,1.8f,x+7,cy-12,x+3,cy-7);
                line(c,color,1.8f,x+7,cy-12,x+11,cy-7);
                line(c,color,1.8f,x+7,cy+12,x+32,cy+12);
                line(c,color,1.8f,x+32,cy+12,x+27,cy+8);
                line(c,color,1.8f,x+32,cy+12,x+27,cy+16);
                line(c,color,2.2f,x+7,cy+12,x+29,cy-9);
                line(c,color,2.2f,x+29,cy-9,x+21,cy-7);
                line(c,color,2.2f,x+29,cy-9,x+27,cy-1);
                break;
            case 11: // Ratio: two open coefficient boxes with a colon separator.
                outline(c,color,x+4,cy-9,11,15,.4f);
                outline(c,color,x+22,cy-9,11,15,.4f);
                rect(c,color,cx-1.5f,cy-5,3,3,1.5f);
                rect(c,color,cx-1.5f,cy+1,3,3,1.5f);
                break;
            case 12: // Math Box: two outlined dice, one rotated diamond-style.
                outline(c,color,x+2,cy-9,17,17,3);
                rect(c,color,x+9,cy-2,3.6f,3.6f,1.8f);
                line(c,color,1.8f,x+27,cy-13,x+37,cy-3);
                line(c,color,1.8f,x+37,cy-3,x+27,cy+7);
                line(c,color,1.8f,x+27,cy+7,x+17,cy-3);
                line(c,color,1.8f,x+17,cy-3,x+27,cy-13);
                rect(c,color,x+25,cy-5,4,4,2);
                break;
            default: throw new IllegalArgumentException("Unknown HOME pictogram: "+idx);
        }
    }
    private void outline(Canvas c,int color,float x,float y,float w,float h,float corner){
        pen.setColor(color);pen.setStrokeWidth(1.5f);pen.setStyle(Paint.Style.STROKE);
        c.drawRoundRect(new RectF(x,y,x+w,y+h),corner,corner,pen);
        pen.setStyle(Paint.Style.FILL);
    }
    private void drawMathBox(Canvas c,int ink){
        MathBoxTable grid=mathBoxTable;
        if(grid==null)return;
        String name=grid.source.dice?"DICE ROLL":"COIN TOSS";
        String view=grid.view==MathBoxTable.View.LIST?"LIST":"RELATIVE FREQ";
        write(c,name+" • "+view,lcd.centerX(),lcd.top+27,12,ink,true);
        int shown=Math.min(5,grid.columns());
        int firstColumn=grid.firstVisibleColumn(shown);
        int firstRow=grid.firstVisibleRow(mathBoxRowsVisible());
        float start=lcd.left+23,cellW=(lcd.width()-36)/shown,top=lcd.top+37;
        for(int col=0;col<shown;col++){
            String label=grid.heading(firstColumn+col);
            write(c,label,start+(col+.5f)*cellW,top+11,10,ink,true);
        }
        for(int row=0;row<mathBoxRowsVisible()&&firstRow+row<grid.rows();row++){
            float y=top+15+row*18;
            for(int col=0;col<shown;col++){
                int cId=firstColumn+col,rId=firstRow+row;
                float x=start+col*cellW;
                if(grid.row()==rId&&grid.column()==cId)
                    rect(c,Color.rgb(145,175,156),x,y,cellW-2,17,3);
                String v=grid.value(rId,cId);
                write(c,tail(v,(int)Math.max(4,cellW/7)),x+cellW/2,y+12,10,ink,
                    grid.row()==rId&&grid.column()==cId);
            }
        }
        write(c,"ARROWS navigate   TOOLS view   HOME exit",lcd.centerX(),lcd.bottom-7,9,ink,false);
    }
    private void drawStatistics(Canvas c,int ink){
        if(statTable==null)return;
        int columns=statTable.columns(),first=firstVisible(statTable.row(),statTable.rows(),statRowsVisible());
        write(c,(cw?"STATISTICS":"STAT")+"   "+(statTable.paired?"2-VAR":"1-VAR")+
                (statTable.frequency?"  FREQ":""),lcd.centerX(),lcd.top+31,12,ink,true);
        float left=lcd.left+33,usable=lcd.width()-42,colW=usable/columns;
        for(int j=0;j<columns;j++)write(c,statTable.heading(j),left+(j+.5f)*colW,lcd.top+47,12,ink,true);
        for(int k=0;k<statRowsVisible()&&first+k<statTable.rows();k++){
            int r=first+k;float y=lcd.top+50+k*18.5f;
            write(c,Integer.toString(r+1),lcd.left+17,y+14,10,ink,true);
            for(int j=0;j<columns;j++){
                float x=left+j*colW;boolean chosen=r==statTable.row()&&j==statTable.col();
                if(chosen)rect(c,Color.rgb(149,178,157),x+1,y,colW-2,17,2);
                String content=chosen&&statTyping?statBuffer+"│":statTable.text(r,j);
                if(content.isEmpty())content="·";
                drawCellText(c,content,x+colW/2,y+13,colW,columns==3?11:13,ink,chosen);
            }
        }
        String selectedStat=statTyping?statBuffer:statTable.text(statTable.row(),statTable.col());
        if(selectedStat.length()>11)drawSelectedValue(c,statTable.heading(statTable.col())+"="+selectedStat,ink);
        else write(c,cw?"EXE: results • TOOLS: edit":"AC: STAT Calc • SHIFT 1: menu",
                lcd.centerX(),lcd.bottom-7,10,ink,false);
    }
    private void drawVariableList(Canvas c,int ink){
        write(c,"VARIABLE    A–F, x, y, z",lcd.centerX(),lcd.top+30,13,ink,true);
        for(int i=0;i<variableNames.length;i++){
            int col=i/5,row=i%5;float cellW=(lcd.width()-20)/2, x=lcd.left+10+col*cellW;
            float y=lcd.top+35+row*17.5f;
            if(i==variableIndex)rect(c,Color.rgb(145,174,150),x,y,cellW-4,17,3);
            String line=variableNames[i]+" = "+tail(variableValues[i],13);
            write(c,line,x+cellW/2,y+12,11,ink,i==variableIndex);
        }
        write(c,"↑↓ choose  EXE actions  BACK return",lcd.centerX(),lcd.bottom-7,9,ink,false);
    }
    private void drawSpreadsheet(Canvas c,int ink){
        // CW spreadsheet: solid cell grid, dark selected header, four rows,
        // and the focused cell expression in a separate LCD bottom edit bar.
        float left=lcd.left+12f,right=lcd.right-12f,top=lcd.top+27f;
        float numberW=22f,colW=(right-left-numberW)/4f;
        int firstColumn=sheetFirstCol;
        float headerH=20f,rowH=23f;
        rect(c,Color.rgb(180,193,183),left,top,right-left,headerH,0);
        for(int visual=0;visual<4;visual++){
            int col=firstColumn+visual;
            float x=left+numberW+visual*colW;
            if(col==sheetCol)rect(c,Color.rgb(48,59,49),x+1,top+1,colW-2,headerH-2,0);
            write(c,""+(char)('A'+col),x+colW/2,top+14,12,col==sheetCol?Color.WHITE:ink,true);
        }
        for(int row=0;row<sheetRowsVisible()&&row<sheetView.length;row++){
            int actual=sheetStart+row;float y=top+headerH+row*rowH;
            if(actual==sheetRow)rect(c,Color.rgb(48,59,49),left+1,y+1,numberW-2,rowH-2,0);
            write(c,Integer.toString(actual+1),left+numberW/2,y+16,11,
                    actual==sheetRow?Color.WHITE:ink,true);
            for(int visual=0;visual<4;visual++){
                int col=firstColumn+visual;
                float x=left+numberW+visual*colW;
                boolean selected=actual==sheetRow&&col==sheetCol;
                if(selected)rect(c,Color.rgb(47,59,49),x+1,y+1,colW-2,rowH-2,0);
                String value=sheetView[row][col];if(value==null||value.equals("·"))value="";
                drawCellText(c,value,x+colW/2,y+16,colW,value.length()>7?10:12,
                        selected?Color.WHITE:ink,false);
            }
        }
        for(int i=0;i<=4;i++){
            float x=left+numberW+i*colW;
            line(c,ink,1,x,top,x,top+headerH+4*rowH);
        }
        line(c,ink,1,left,top,left,top+headerH+4*rowH);
        line(c,ink,1,right,top,right,top+headerH+4*rowH);
        for(int i=0;i<=4;i++){
            float y=top+headerH+i*rowH;
            line(c,ink,1,left,y,right,y);
        }
        line(c,ink,1,left,top,right,top);
        String selected=sheetPastePrompt.isEmpty()?sheetSelectedContents:sheetPastePrompt;
        float barY=lcd.bottom-23f;
        line(c,ink,1f,left,barY,right,barY);
        // Original CW displays the selected cell's full value on the lower
        // right, independent of the shortened value in the grid cell.
        drawSelectedValue(c,selected,ink);
    }
    private void drawCirclePlot(Canvas c,int ink){
        float cx=lcd.left+85,cy=lcd.top+76,r=40;
        pen.setColor(ink);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.8f);
        c.drawCircle(cx,cy,r,pen);pen.setStyle(Paint.Style.FILL);
        line(c,ink,1,cx-r-10,cy,cx+r+10,cy);line(c,ink,1,cx,cy-r-10,cx,cy+r+10);
        float px=cx+(float)(Math.cos(circleRadians)*r),py=cy-(float)(Math.sin(circleRadians)*r);
        line(c,Color.rgb(48,95,67),2,cx,cy,px,py);
        rect(c,Color.rgb(48,95,67),px-3,py-3,6,6,3);
        write(c,"UNIT CIRCLE",lcd.left+261,lcd.top+48,13,ink,true);
        write(c,String.format(java.util.Locale.US,"cos %.5g",Math.cos(circleRadians)),lcd.left+261,lcd.top+73,13,ink,false);
        write(c,String.format(java.util.Locale.US,"sin %.5g",Math.sin(circleRadians)),lcd.left+261,lcd.top+95,13,ink,false);
        write(c,"BACK: exit",lcd.left+261,lcd.top+116,11,ink,false);
    }
    private void drawNumberLine(Canvas c,int ink){
        write(c,"NUMBER LINE     "+lineOperator+" 0",lcd.centerX(),lcd.top+33,13,ink,true);
        float left=lcd.left+26,right=lcd.right-26,y=lcd.top+84;
        line(c,ink,2,left,y,right,y);
        double bound=2;
        for(double root:realRoots)if(Double.isFinite(root))bound=Math.max(bound,Math.abs(root)*1.25);
        double lo=-bound,hi=bound;
        float previous=left;
        int color=Color.rgb(39,119,81);
        for(int i=0;i<=100;i++){
            double x=lo+(hi-lo)*i/100.0;
            double val=0;for(double v:lineCoeffs)val=val*x+v;
            boolean positive=lineOperator.startsWith(">");
            boolean selected=positive?val>0:val<0;
            float px=left+(right-left)*i/100;
            if(selected)line(c,color,4,previous,y,px,y);
            previous=px;
        }
        boolean eq=lineOperator.endsWith("=");
        for(double root:realRoots)if(Double.isFinite(root)){
            float x=left+(float)((root-lo)/(hi-lo))*(right-left);
            if(x<left||x>right)continue;
            pen.setColor(eq?color:LCD_CW);pen.setStyle(Paint.Style.FILL);c.drawCircle(x,y,4,pen);
            pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.5f);c.drawCircle(x,y,4,pen);pen.setStyle(Paint.Style.FILL);
            write(c,String.format(java.util.Locale.US,"%.3g",root),x,y+19,10,ink,true);
        }
        write(c,"Green = solution    BACK: exit",lcd.centerX(),lcd.bottom-9,10,ink,false);
    }
    private static final String[] ADVANCED_TILES={
        "GRAPH","GALLERY","FUNCTIONS","SYMBOLIC","ANALYZE","3D SURFACE",
        "DATA","NOTEBOOK","TOOLS","EXAMPLES","FILES","SCIENTIFIC"};
    private static final String[] ADVANCED_TILE_SUB={
        "Live graphing","32 plot families","Edit all functions","Exact polynomial plots",
        "Roots and calculus","3D surfaces","Statistics and XY","Linked workbooks",
        "CAS, geometry and scripts","Starter projects","Save and restore","Expression input"};
    private static final String[] ADVANCED_TILE_KEYS={
        "ADV_GRAPH","ADV_GALLERY","ADV_FUNCTIONS","ADV_SYMBOLIC",
        "ADV_ANALYZE","ADV_SURFACE","ADV_DATA","ADV_NOTEBOOK",
        "ADV_TOOLS","ADV_EXAMPLES","ADV_FILES","ADV_SCIENTIFIC"};
    private static final float ADV_MARGIN=20f,ADV_GAP=11f;
    private static int advancedColumns(boolean isWide){return isWide?4:2;}
    private static float advancedTop(boolean isWide){return isWide?94:123;}
    private static float advancedBottom(float h,boolean isWide){return h-(isWide?22:59);}
    private void drawAdvancedStudioHome(Canvas c,float w,float h){
        int bg=Color.rgb(12,22,35),card=Color.rgb(29,47,69);
        int white=Color.rgb(244,247,254),muted=Color.rgb(174,195,215);
        rect(c,bg,0,0,w,h,0);
        leftText(c,"ARCMATH   /   ADVANCED",20,38,wide?20:23,white);
        leftText(c,"Graph  •  Algebra  •  Geometry  •  Data",20,wide?68:75,wide?13:15,muted);
        int columns=advancedColumns(wide),rows=(ADVANCED_TILES.length+columns-1)/columns;
        float top=advancedTop(wide),bottom=advancedBottom(h,wide);
        float cardWidth=(w-2*ADV_MARGIN-ADV_GAP*(columns-1))/columns;
        float cardHeight=(bottom-top-ADV_GAP*(rows-1))/rows;
        for(int i=0;i<ADVANCED_TILES.length;i++){
            int row=i/columns,col=i%columns;
            float x=ADV_MARGIN+col*(cardWidth+ADV_GAP),y=top+row*(cardHeight+ADV_GAP);
            rect(c,card,x,y,cardWidth,cardHeight,13);
            rect(c,i==0?Color.rgb(92,224,189):i==3?Color.rgb(242,182,115):
                Color.rgb(125,169,226),x+13,y+10,23,4,2);
            leftText(c,ADVANCED_TILES[i],x+13,y+cardHeight*.52f,wide?14:15,white);
            leftText(c,tail(ADVANCED_TILE_SUB[i],wide?30:24),x+13,y+cardHeight*.76f,
                wide?10:11,muted);
        }
        write(c,"Offline mathematics   •   BACK: calculator modes",w/2,h-(wide?6:27),
                wide?10:12,muted,false);
    }
    private String advancedHomeTouch(float x,float y,float w,float h){
        int columns=advancedColumns(wide),rows=(ADVANCED_TILE_KEYS.length+columns-1)/columns;
        float top=advancedTop(wide),bottom=advancedBottom(h,wide);
        float cardWidth=(w-2*ADV_MARGIN-ADV_GAP*(columns-1))/columns;
        float cardHeight=(bottom-top-ADV_GAP*(rows-1))/rows;
        for(int i=0;i<ADVANCED_TILE_KEYS.length;i++){
            int row=i/columns,col=i%columns;
            float left=ADV_MARGIN+col*(cardWidth+ADV_GAP);
            float high=top+row*(cardHeight+ADV_GAP);
            if(x>=left&&x<=left+cardWidth&&y>=high&&y<=high+cardHeight)
                return ADVANCED_TILE_KEYS[i];
        }
        return "";
    }
    /** A fixed-height legend prevents 10 plotted curves from destroying the chart viewport.
     * Both paint and hit testing use the same top coordinate. */
    private float advancedGraphPlotTop(int lines){
        return wide?Math.max(86,65+Math.min(2,lines)*16):
                    Math.max(132,78+Math.min(3,lines)*19);
    }
    /** Canvas-based, full-screen graph workspace; never shown in ES or CW. */
    private void drawEnhancedWorkspace(Canvas c,float w,float h){
        EnhancedGraphWorkspace.Scene scene=enhancedGraph;
        int bg=Color.rgb(14,23,38),panel=Color.rgb(26,40,60),ink=Color.rgb(234,243,255);
        int muted=Color.rgb(152,173,198),grid=Color.rgb(43,61,82);
        int[] palette={Color.rgb(111,178,255),Color.rgb(255,195,100),
                Color.rgb(121,227,172),Color.rgb(225,142,220)};
        rect(c,bg,0,0,w,h,0);
        leftText(c,"ARCMATH   /   ADVANCED GRAPH",18,33,wide?17:19,ink);
        right(c,"BACK  •  EXIT",w-16,33,wide?13:14,muted);
        int curveLines=scene.curves.size();
        int lines=curveLines+scene.shades.size()+scene.sequenceLabels.size()+scene.regions.size();
        if(scene.scatter!=null){
            right(c,"XY: "+scene.scatter.size()+" points",w-18,wide?52:53,12,muted);
        }
        int visibleLegend=Math.min(lines,wide?2:3);
        for(int i=0;i<visibleLegend;i++){
            float yy=wide?55+i*16:59+i*19;
            boolean shade=i>=curveLines&&i<curveLines+scene.shades.size();
            boolean seq=i>=curveLines+scene.shades.size()&&
                    i<curveLines+scene.shades.size()+scene.sequenceLabels.size();
            boolean region=i>=curveLines+scene.shades.size()+scene.sequenceLabels.size();
            String label=region?scene.regions.get(i-curveLines-scene.shades.size()-scene.sequenceLabels.size()).label:
                    seq?scene.sequenceLabels.get(i-curveLines-scene.shades.size()):
                    shade?scene.shades.get(i-curveLines).label:scene.curves.get(i).formula;
            String text=shade||seq||region||label.startsWith("Parametric ")||label.startsWith("Polar ")||
                    label.startsWith("Piecewise ")||label.endsWith(" fit")||label.startsWith("F(x,y)=0:")?
                    label:"f"+(i+1)+"(x) = "+label;
            rect(c,palette[i%palette.length],18,yy-9,6,6,3);
            leftText(c,tail(text,wide?52:35),31,yy,wide?12:15,ink);
        }
        if(lines>visibleLegend)right(c,"+"+(lines-visibleLegend)+" more in Plots",w-18,wide?80:129,11,muted);
        float plotTop=advancedGraphPlotTop(lines);
        float plotBottom=h-(wide?111:160);
        float left=wide?60:45,right=w-22;
        float width=right-left,height=plotBottom-plotTop;
        com.novacalc.app.math.EnhancedGraphViewport view =
                com.novacalc.app.math.EnhancedGraphViewport.of(scene,width,height);
        double visibleMinY=view.minY,visibleMaxY=view.maxY;
        rect(c,panel,left,plotTop,width,height,12);
        c.save();c.clipRect(left,plotTop,right,plotBottom);
        // Precomputed 2D region masks. Draw merged horizontal runs rather than
        // evaluating expressions from the Android Canvas/UI rendering thread.
        for(int which=0;which<scene.regions.size();which++){
            EnhancedGraphWorkspace.RegionMask mask=scene.regions.get(which);
            int fill=which==0?0x4848A5F2:0x48F2B45C;
            float cellW=width/mask.width;
            double maskYSpan=scene.maxY-scene.minY;
            for(int row=0;row<mask.height;row++){
                int col=0;
                while(col<mask.width){
                    if(!mask.inside(col,row)){col++;continue;}
                    int begin=col;
                    while(col<mask.width&&mask.inside(col,row))col++;
                    float topY=plotBottom-(float)(((scene.minY+(row+1)*maskYSpan/mask.height)-visibleMinY)/
                            (visibleMaxY-visibleMinY))*height;
                    float bottomY=plotBottom-(float)(((scene.minY+row*maskYSpan/mask.height)-visibleMinY)/
                            (visibleMaxY-visibleMinY))*height;
                    rect(c,fill,left+begin*cellW,topY,(col-begin)*cellW+.2f,
                        Math.max(0,bottomY-topY)+.2f,0);
                }
            }
        }
        if(scene.grid){
            for(int k=0;k<=10;k++){
                float xx=left+width*k/10,yy=plotTop+height*k/10;
                line(c,grid,.75f,xx,plotTop,xx,plotBottom);
                line(c,grid,.75f,left,yy,right,yy);
            }
        }
        if(scene.minX<=0&&scene.maxX>=0){
            float ox=left+(float)((0-scene.minX)/(scene.maxX-scene.minX))*width;
            line(c,muted,1,ox,plotTop,ox,plotBottom);
        }
        if(visibleMinY<=0&&visibleMaxY>=0){
            float oy=plotBottom-(float)((0-visibleMinY)/(visibleMaxY-visibleMinY))*height;
            line(c,muted,1,left,oy,right,oy);
        }
        // Inequality regions are rendered behind every function and scatter point.
        // A shaded strip is drawn only across a verified continuous boundary segment;
        // undefined values and poles remain unshaded rather than being bridged.
        for(int which=0;which<scene.shades.size();which++){
            EnhancedGraphWorkspace.ShadedRegion region=scene.shades.get(which);
            EnhancedGraphWorkspace.Curve boundary=region.boundary;
            int fill=which==0?0x4B50B8D6:0x4BDCA769;
            int edge=which==0?Color.rgb(90,199,222):Color.rgb(255,193,105);
            for(int i=1;i<boundary.x.length;i++){
                if(!boundary.connect[i])continue;
                double y0=boundary.y[i-1],y1=boundary.y[i];
                if(Math.abs(y1-y0)>2*(visibleMaxY-visibleMinY))continue;
                float x0=left+(float)((boundary.x[i-1]-scene.minX)/(scene.maxX-scene.minX))*width;
                float x1=left+(float)((boundary.x[i]-scene.minX)/(scene.maxX-scene.minX))*width;
                float yy=plotBottom-(float)((((y0+y1)*.5)-visibleMinY)/(visibleMaxY-visibleMinY))*height;
                float clipped=Math.max(plotTop,Math.min(plotBottom,yy));
                float start=region.above?plotTop:clipped;
                float end=region.above?clipped:plotBottom;
                if(end>start)rect(c,fill,x0,start,Math.max(0.8f,x1-x0+0.5f),end-start,0);
                // Dashed boundary for < and >; continuous for <= and >=.
                if(region.inclusive||i%3!=0){
                    float py0=plotBottom-(float)((y0-visibleMinY)/(visibleMaxY-visibleMinY))*height;
                    float py1=plotBottom-(float)((y1-visibleMinY)/(visibleMaxY-visibleMinY))*height;
                    line(c,edge,region.inclusive?1.8f:1.2f,x0,py0,x1,py1);
                }
            }
        }
        for(int which=0;which<curveLines;which++){
            EnhancedGraphWorkspace.Curve curve=scene.curves.get(which);
            for(int i=1;i<curve.x.length;i++){
                if(!curve.connect[i])continue;
                double y0=curve.y[i-1],y1=curve.y[i];
                // Hard clip beyond visible range, including near poles.
                if(Math.abs(y1-y0)>2*(visibleMaxY-visibleMinY))continue;
                float x0=left+(float)((curve.x[i-1]-scene.minX)/(scene.maxX-scene.minX))*width;
                float x1=left+(float)((curve.x[i]-scene.minX)/(scene.maxX-scene.minX))*width;
                float py0=plotBottom-(float)((y0-visibleMinY)/(visibleMaxY-visibleMinY))*height;
                float py1=plotBottom-(float)((y1-visibleMinY)/(visibleMaxY-visibleMinY))*height;
                line(c,palette[which%palette.length],2.6f,x0,py0,x1,py1);
            }
        }
        // Open/closed cut markers are independent of the sample grid, so a
        // discontinuous piecewise definition never acquires a false join.
        for(EnhancedGraphWorkspace.PiecewiseEndpoint mark:scene.piecewiseEndpoints){
            if(mark.x<scene.minX||mark.x>scene.maxX||mark.y<visibleMinY||mark.y>visibleMaxY)continue;
            float px=left+(float)((mark.x-scene.minX)/(scene.maxX-scene.minX))*width;
            float py=plotBottom-(float)((mark.y-visibleMinY)/(visibleMaxY-visibleMinY))*height;
            int color=palette[mark.curveIndex%palette.length];
            pen.setColor(mark.closed?color:panel);pen.setStyle(Paint.Style.FILL);
            c.drawCircle(px,py,4.5f,pen);
            pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.7f);
            c.drawCircle(px,py,4.5f,pen);pen.setStyle(Paint.Style.FILL);
        }
        for(EnhancedGraphWorkspace.SequencePoint mark:scene.sequencePoints){
            if(mark.index<scene.minX||mark.index>scene.maxX||
                    mark.value<visibleMinY||mark.value>visibleMaxY)continue;
            float px=left+(float)((mark.index-scene.minX)/(scene.maxX-scene.minX))*width;
            float py=plotBottom-(float)((mark.value-visibleMinY)/(visibleMaxY-visibleMinY))*height;
            pen.setColor(palette[(curveLines+mark.sequence)%palette.length]);
            pen.setStyle(Paint.Style.FILL);c.drawCircle(px,py,4.2f,pen);
        }
        if(scene.scatter!=null){
            int scatterInk=Color.rgb(255,132,145);
            for(int i=0;i<scene.scatter.size();i++){
                double sx=scene.scatter.x(i),sy=scene.scatter.y(i);
                if(sx<scene.minX||sx>scene.maxX||sy<visibleMinY||sy>visibleMaxY)continue;
                float px=left+(float)((sx-scene.minX)/(scene.maxX-scene.minX))*width;
                float py=plotBottom-(float)((sy-visibleMinY)/(visibleMaxY-visibleMinY))*height;
                pen.setColor(scatterInk);pen.setStyle(Paint.Style.FILL);
                c.drawCircle(px,py,4.8f,pen);
                pen.setColor(Color.rgb(12,23,38));pen.setStyle(Paint.Style.STROKE);
                pen.setStrokeWidth(1.2f);c.drawCircle(px,py,4.8f,pen);
                pen.setStyle(Paint.Style.FILL);
            }
        }
        if(scene.extraTrace!=null){
            EnhancedGraphWorkspace.ExtraTrace trace=scene.extraTrace;
            if(trace.x>=scene.minX&&trace.x<=scene.maxX&&
                    trace.y>=visibleMinY&&trace.y<=visibleMaxY){
                float px=left+(float)((trace.x-scene.minX)/(scene.maxX-scene.minX))*width;
                float py=plotBottom-(float)((trace.y-visibleMinY)/(visibleMaxY-visibleMinY))*height;
                rect(c,Color.rgb(255,255,255),px-6,py-6,12,12,6);
                rect(c,Color.rgb(22,36,56),px-3,py-3,6,6,3);
            }
        }else{
            float tracer=left+(float)((scene.traceX-scene.minX)/(scene.maxX-scene.minX))*width;
            line(c,Color.rgb(231,231,232),1,tracer,plotTop,tracer,plotBottom);
        }
        c.restore();
        String span=String.format(java.util.Locale.US,"x [%.5g, %.5g]    y [%.5g, %.5g]",
                scene.minX,scene.maxX,visibleMinY,visibleMaxY);
        leftText(c,span,left,plotBottom+18,wide?12:13,muted);
        if(scene.equalAxes)right(c,"1:1 AXES",right,plotBottom+39,wide?10:11,muted);
        String traceInfo=scene.extraTrace==null?
                String.format(java.util.Locale.US,"TRACE x = %.8g",scene.traceX):
                String.format(java.util.Locale.US,"%s = %.5g  •  (%.5g, %.5g)",
                        scene.extraTrace.polar?"θ":"t",scene.extraTrace.parameter,
                        scene.extraTrace.x,scene.extraTrace.y);
        leftText(c,traceInfo,left,plotBottom+39,wide?13:14,ink);
        String[] actions={"PLOTS","ANALYZE","DATA","FILES",
                "VIEW","ZOOM +","ZOOM −","STUDIO"};
        float firstTop=plotBottom+(wide?50:52),buttonH=wide?25:39;
        for(int i=0;i<actions.length;i++){
            int row=i/4,col=i%4;
            float bx=14+col*(w-28)/4,by=firstTop+row*(buttonH+7);
            float bw=(w-28)/4-6;
            rect(c,i==7?Color.rgb(36,114,119):panel,bx,by,bw,buttonH,7);
            write(c,actions[i],bx+bw/2,by+buttonH*.68f,wide?11:12,ink,true);
        }
    }
    private void enhancedGraphTouch(float x,float y,float w,float h){
        int legendLines=enhancedGraph.curves.size()+enhancedGraph.shades.size()+
                enhancedGraph.sequenceLabels.size()+enhancedGraph.regions.size();
        float top=advancedGraphPlotTop(legendLines);
        float bottom=h-(wide?111:160);
        float first=bottom+(wide?50:52),buttonH=wide?25:39;
        if(y>=first&&y<first+buttonH*2+7){
            int row=y<first+buttonH?0:1;
            int col=Math.min(3,Math.max(0,(int)((x-14)/((w-28)/4))));
            String[] actions={"GRAPH_PLOTS","GRAPH_ANALYZE","GRAPH_DATA","GRAPH_FILES",
                    "GRAPH_VIEW","GRAPH_ZOOM_IN","GRAPH_ZOOM_OUT","ADVANCED_STUDIO"};
            send(actions[row*4+col]);return;
        }
        if(touchDownY>top&&touchDownY<bottom && y>top&&y<bottom){
            float delta=x-touchDownX;
            if(Math.abs(delta)>25){
                send("GRAPH_PAN:"+Double.toString(-delta/(w-(wide?60:45)-22)));return;
            }
            double at=enhancedGraph.minX+
                    (enhancedGraph.maxX-enhancedGraph.minX)*(x-(wide?60:45))/(w-(wide?60:45)-22);
            send("GRAPH_TRACE_AT:"+Double.toString(at));
        }
    }
    private void drawFunctionGraph(Canvas c,int ink){
        float left=lcd.left+20,right=lcd.right-13,top=lcd.top+26,bottom=lcd.bottom-16;
        write(c,tail("PLOT: "+graphFormula,35),lcd.centerX(),lcd.top+17,11,ink,true);
        line(c,ink,1,left,bottom,right,bottom);line(c,ink,1,left,top,left,bottom);
        if(graphMin<0&&graphMax>0){
            float y=bottom-(float)((0-graphMin)/(graphMax-graphMin))*(bottom-top);
            line(c,Color.rgb(123,130,122),.8f,left,y,right,y);
        }
        if(graphLo<0&&graphHi>0){
            float x=left+(float)((0-graphLo)/(graphHi-graphLo))*(right-left);
            line(c,Color.rgb(123,130,122),.8f,x,top,x,bottom);
        }
        int color=Color.rgb(38,113,76);
        for(int i=1;i<graphX.length;i++){
            if(!Double.isFinite(graphY[i-1])||!Double.isFinite(graphY[i]))continue;
            // Don't connect across poles: a discontinuity has a large ordinate jump.
            if(Math.abs(graphY[i]-graphY[i-1])>.80*(graphMax-graphMin))continue;
            float x0=left+(float)((graphX[i-1]-graphLo)/(graphHi-graphLo))*(right-left);
            float x1=left+(float)((graphX[i]-graphLo)/(graphHi-graphLo))*(right-left);
            float y0=bottom-(float)((graphY[i-1]-graphMin)/(graphMax-graphMin))*(bottom-top);
            float y1=bottom-(float)((graphY[i]-graphMin)/(graphMax-graphMin))*(bottom-top);
            line(c,color,2,x0,y0,x1,y1);
        }
        write(c,String.format(java.util.Locale.US,"x [%.2g, %.2g]",graphLo,graphHi),lcd.centerX(),lcd.bottom-3,10,ink,false);
    }
    /** Physical-key primary symbols are drawn geometrically instead of using
     * a plain ASCII approximation such as "a b/c" for the fraction template.
     * The touch action remains the underlying calculator key name.
     */
    private static boolean isCwControlKey(String name){
        switch(name){case "ON":case "HOME":case "SETTINGS":case "BACK":
            case "SHIFT":case "VARIABLE":case "FUNCTION":case "CATALOG":
            case "TOOLS":return true;default:return false;}
    }
    private boolean drawKeyPictogram(Canvas c,Key k,float centerY,int ink,float size){
        float cx=k.area.centerX(),y=centerY;
        switch(k.action){
            case "a b/c":{
                float dx=cw?8f:10f;
                float left=cx-dx,right=cx+dx;
                line(c,ink,1.8f,left,y,right,y);
                // Two visible placeholder boxes make the CW fraction-template key recognizable.
                if(cw){
                    // CW primary fraction: filled numerator/denominator placeholders.
                    rect(c,ink,cx-5.5f,y-10.2f,11,8,1);
                    rect(c,ink,cx-5.5f,y+2.2f,11,8,1);
                }
                else {
                    // Original ES a b/c template: whole part to the left and
                    // a compact, genuinely stacked numerator/denominator.
                    write(c,"a",cx-12,y+5,12,ink,true);
                    line(c,ink,1.7f,cx-2,y,cx+15,y);
                    write(c,"b",cx+6,y-5,11,ink,true);
                    write(c,"c",cx+6,y+12,11,ink,true);
                }
                return true;
            }
            case "√":{
                line(c,ink,2.5f,cx-17,y+2,cx-11,y+10);
                line(c,ink,2.5f,cx-11,y+10,cx-4,y-10);
                line(c,ink,2,cx-4,y-10,cx+18,y-10);
                if(cw)rect(c,ink,cx+3,y-7,11,12,1);
                return true;
            }
            case "xʸ":{
                // A clear baseline x and a true raised input box, not two
                // unrelated squares that resemble a fraction template.
                if(cw){
                    // The raised square-power template uses boxes, not a printed x.
                    rect(c,ink,cx-13,y-4,16,16,1.5f);
                    rect(c,ink,cx+5,y-11,10,9,1);
                }else{
                    write(c,"x",cx-7,y+7,22,ink,true);
                    outline(c,ink,cx+3,y-12,10,9,1);
                }
                return true;
            }
            case "x²":{
                if(cw){
                    rect(c,ink,cx-11,y-5,17,17,1.4f);
                    write(c,"2",cx+11,y-6,13,ink,true);
                }else{
                    write(c,"x",cx-5,y+8,22,ink,true);
                    write(c,"2",cx+9,y-7,13,ink,true);
                }
                return true;
            }
            case "log□":{
                // The base belongs BELOW log, not beside it on the baseline.
                write(c,"log",cx-6,y+2,17,ink,true);
                outline(c,ink,cx+5,y+2,8,7,1);
                return true;
            }
            case "HOME":{
                line(c,ink,2.2f,cx-12,y-2,cx,y-13);line(c,ink,2.2f,cx,y-13,cx+12,y-2);
                line(c,ink,2,cx-9,y-4,cx-9,y+11);line(c,ink,2,cx+9,y-4,cx+9,y+11);
                line(c,ink,2,cx-9,y+11,cx+9,y+11);return true;
            }
            case "BACK":{
                // A drawn return-arrow does not depend on the installed font's
                // unpredictable symbol/emoji fallback.
                line(c,ink,2.5f,cx-12,y-1,cx+10,y-1);
                line(c,ink,2.5f,cx-12,y-1,cx-4,y-9);
                line(c,ink,2.5f,cx-12,y-1,cx-4,y+7);
                line(c,ink,2.5f,cx+10,y-1,cx+10,y+8);
                line(c,ink,2.5f,cx+10,y+8,cx+2,y+8);
                return true;
            }
            case "×10ˣ":{
                // EXP key: baseline multiplication-by-ten and a raised x,
                // not a font-dependent Unicode superscript.
                write(c,"×10",cx-5,y+7,17,ink,true);
                write(c,"x",cx+17,y-7,12,ink,true);
                return true;
            }
            case "S⇔D":{
                // A two-direction S/D conversion glyph. Use separate parallel
                // strokes and arrowheads to avoid a missing Unicode glyph.
                write(c,"S",cx-15,y+5,12,ink,true);
                write(c,"D",cx+15,y+5,12,ink,true);
                line(c,ink,1.6f,cx-7,y-5,cx+7,y-5);
                line(c,ink,1.6f,cx+7,y-5,cx+3,y-9);
                line(c,ink,1.6f,cx+7,y-5,cx+3,y-1);
                line(c,ink,1.6f,cx+7,y+5,cx-7,y+5);
                line(c,ink,1.6f,cx-7,y+5,cx-3,y+1);
                line(c,ink,1.6f,cx-7,y+5,cx-3,y+9);
                return true;
            }
            case "FORMAT":{
                // Physical CW key reads FORMAT. Text is more faithful than the
                // custom F/menu-bars symbol previously printed on its cap.
                return false;
            }
            case "SETTINGS":{
                for(int j=0;j<3;j++){
                    float lineY=y-8+j*8;
                    line(c,ink,1.8f,cx-13,lineY,cx+13,lineY);
                    rect(c,k.fill,cx-5+(j%2)*9,lineY-3.5f,7,7,2);
                    outline(c,ink,cx-5+(j%2)*9,lineY-3.5f,7,7,2);
                }return true;
            }
            case "SHIFT":{
                // Raised outline arrow on the physical yellow SHIFT cap.
                line(c,ink,2.4f,cx,y+11,cx,y-4);
                line(c,ink,2.4f,cx-11,y+1,cx,y-11);
                line(c,ink,2.4f,cx,y-11,cx+11,y+1);
                line(c,ink,2.4f,cx-11,y+1,cx-5,y+1);
                line(c,ink,2.4f,cx+11,y+1,cx+5,y+1);
                return true;
            }
            case "VARIABLE":{
                // CW VARIABLE key: boxed x with opposing transfer arrows.
                // Draw the arrows as strokes; the Unicode ↔ fallback varied by device.
                outline(c,ink,cx-8,y-6,21,16,1.5f);
                write(c,"x",cx+2,y+6,17,ink,true);
                line(c,ink,1.8f,cx-15,y-10,cx+4,y-10);
                line(c,ink,1.8f,cx+4,y-10,cx,y-14);
                line(c,ink,1.8f,cx+4,y-10,cx,y-6);
                line(c,ink,1.8f,cx+9,y+14,cx-11,y+14);
                line(c,ink,1.8f,cx-11,y+14,cx-7,y+10);
                line(c,ink,1.8f,cx-11,y+14,cx-7,y+18);
                return true;
            }
            case "FUNCTION":{
                // Physical FUNCTION cap uses a large slanted mathematical f(x),
                // unlike the previous small upright bold text approximation.
                pen.setColor(ink);
                pen.setTypeface(android.graphics.Typeface.create("serif",2));
                pen.setTextAlign(Paint.Align.CENTER);
                pen.setTextSize(19f);
                pen.setTextSkewX(-0.18f);
                c.drawText("f(x)",cx,y+6,pen);
                pen.setTextSkewX(0f);
                return true;
            }
            case "CATALOG":{
                // The actual fx-991CW CATALOG cap has an open-book pictogram,
                // not the cube previously drawn here. Independent stroked page
                // outlines avoid font/emoji substitutions on different phones.
                line(c,ink,2.2f,cx-15,y-10,cx-2,y-7);
                line(c,ink,2.2f,cx-2,y-7,cx-2,y+11);
                line(c,ink,2.2f,cx-2,y+11,cx-15,y+7);
                line(c,ink,2.2f,cx-15,y+7,cx-15,y-10);
                line(c,ink,2.2f,cx+2,y-7,cx+15,y-10);
                line(c,ink,2.2f,cx+15,y-10,cx+15,y+7);
                line(c,ink,2.2f,cx+15,y+7,cx+2,y+11);
                line(c,ink,2.2f,cx+2,y+11,cx+2,y-7);
                line(c,ink,1.7f,cx-2,y+11,cx+2,y+11);
                line(c,ink,1.3f,cx,y-8,cx,y+10);
                return true;
            }
            case "TOOLS":{
                for(int j=-1;j<=1;j++)rect(c,ink,cx+j*8-2.2f,y-2.2f,4.4f,4.4f,2.2f);return true;
            }
            default:return false;
        }
    }
    private boolean drawShiftFraction(Canvas c,Key k,int ink,float atY){
        if(!cw||!k.action.equals("a b/c"))return false;
        float cx=k.area.centerX();
        // A filled whole-number placeholder followed by a stacked fraction,
        // matching the CW's mixed-number shift legend (not a literal "a").
        rect(c,ink,cx-19,atY-4.5f,8,9,0.7f);
        line(c,ink,1.5f,cx-7,atY,cx+12,atY);
        rect(c,ink,cx-1.5f,atY-8,7,6,0.7f);
        rect(c,ink,cx-1.5f,atY+2,7,6,0.7f);
        return true;
    }
    private void drawNav(Canvas c){
        float x=navigation.left,y=navigation.top,w=navigation.width(),h=navigation.height();
        if(!cw){
            // Original non-Plus fx-991ES has a round REPLAY rocker, not four
            // isolated rectangular buttons. This changes paint only; touch
            // zones continue to use NavigationPad and the original bounds.
            float cx=x+w*.5f,cy=y+h*.51f;
            float radius=Math.min(w,h)*.48f;
            pen.setStyle(Paint.Style.FILL);
            pen.setColor(Color.rgb(37,43,79));c.drawCircle(cx,cy,radius+3,pen);
            pen.setColor(Color.rgb(98,114,153));c.drawCircle(cx,cy,radius,pen);
            pen.setColor(Color.rgb(56,67,112));c.drawCircle(cx,cy,radius*.72f,pen);
            String[] names={"UP","RIGHT","DOWN","LEFT"};
            String[] glyph={"▲","▶","▼","◀"};
            float[] ox={0f,.62f,0f,-.62f},oy={-.65f,0f,.65f,0f};
            for(int i=0;i<4;i++){
                float bx=cx+ox[i]*radius,by=cy+oy[i]*radius;
                if(pressedNav.equals(names[i])){
                    pen.setColor(Color.rgb(145,163,206));
                    c.drawCircle(bx,by,radius*.23f,pen);
                }
                write(c,glyph[i],bx,by+4f,wide?15:15,WHITE,true);
            }
            write(c,"REPLAY",cx,cy+4.5f,wide?9:10,WHITE,true);
            return;
        }
        int outer=enhancedProfile?Color.rgb(27,61,83):
                cw?Color.rgb(49,53,58):Color.rgb(55,58,92);
        rect(c,outer,x,y,w,h,cw?17:24);
        // Four distinctly outlined sectors; the touch detector uses corresponding
        // normalized centers, so diagonal taps never rely on a tiny dead strip.
        float[][] centers={{.5f,.19f},{.80f,.5f},{.5f,.81f},{.20f,.5f}};
        String[] names={"UP","RIGHT","DOWN","LEFT"};
        String[] glyph={"▲","▶","▼","◀"};
        float buttonW=w*.34f,buttonH=h*.29f;
        for(int i=0;i<4;i++){
            float cx=x+w*centers[i][0],cy=y+h*centers[i][1];
            int fill=pressedNav.equals(names[i])?
                    (enhancedProfile?Color.rgb(65,161,170):Color.rgb(137,153,174)):
                    enhancedProfile?Color.rgb(49,91,115):
                    (cw?Color.rgb(91,98,105):Color.rgb(105,109,148));
            rect(c,fill,cx-buttonW/2,cy-buttonH/2,buttonW,buttonH,7);
            write(c,glyph[i],cx,cy+5,wide?17:17,WHITE,true);
        }
        if(cw){
            rect(c,pressedNav.equals("OK")?Color.rgb(137,153,174):
                    enhancedProfile?Color.rgb(21,128,135):Color.rgb(111,117,122),
                x+w*.37f,y+h*.36f,w*.26f,h*.28f,6);
            write(c,"OK",x+w/2,y+h*.56f,wide?13:12,WHITE,true);
        }
        if(!wide)write(c,enhancedProfile?"NAVIGATION / OK":cw?"CURSOR / OK":"REPLAY",
                x+w/2,y-4,10,cw?Color.rgb(226,225,220):WHITE,true);
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        final int outerSave=canvas.save();
        // Key dispatch is not the same thing as drawing. An exception from
        // Canvas/Paint/layout would previously bypass the onKey error handler
        // and terminate the Activity. Log the complete cause and keep a usable
        // screen with an actionable HOME/MODE recovery message.
        try{drawCalculatorFrame(canvas);}
        catch(RuntimeException failure){
            Log.e("ArcMathCrash","Renderer failure: mode="+mode+" cw="+cw,failure);
            try{
                // Drop any unbalanced clip/scale from the failed frame before
                // painting device-coordinate fallback text.
                canvas.restoreToCount(outerSave);
                canvas.drawColor(Color.rgb(37,42,53));
                Paint fallback=new Paint(Paint.ANTI_ALIAS_FLAG);
                fallback.setColor(Color.WHITE);
                fallback.setTypeface(android.graphics.Typeface.create("sans-serif",1));
                fallback.setTextAlign(Paint.Align.LEFT);
                fallback.setTextSize(19f);
                canvas.drawText("Display error",24f,55f,fallback);
                fallback.setTextSize(13f);
                canvas.drawText(enhancedProfile?"Use Studio or BACK to recover":"Press HOME (CW) or MODE (ES)",24f,85f,fallback);
                canvas.drawText("Capture ArcMathCrash in Logcat",24f,112f,fallback);
            }catch(RuntimeException fallbackFailure){
                Log.e("ArcMathCrash","Renderer fallback failed",fallbackFailure);
            }
        }finally{
            // The original renderer uses nested save/restore; always restore
            // its outer checkpoint on success or failure.
            canvas.restoreToCount(outerSave);
        }
    }
    private void drawCalculatorFrame(Canvas canvas){
        int width=getWidth(),height=getHeight();
        if(width<=1||height<=1)return;
        boolean isWide=width>height*1.23f;
        if(wide!=isWide){wide=isWide;layoutKeys();}
        float virtualW=wide?WIDE_W:ES_W,virtualH=wide?WIDE_H:ES_H;
        scaleX=width/virtualW;scaleY=height/virtualH;
        phoneLabelScale=PhoneTypography.legendScale(width,height);
        canvas.save();canvas.scale(scaleX,scaleY);
        int outer=enhancedProfile?EnhancedUiPalette.SHELL:
                cw?Color.rgb(25,26,29):Color.rgb(93,99,117);
        rect(canvas,outer,0,0,virtualW,virtualH,0);
        float bezel=wide?7:8;
        rect(canvas,enhancedProfile?EnhancedUiPalette.BEZEL:cw?CW_DARK:ES_SHELL,
                bezel,bezel,virtualW-2*bezel,virtualH-2*bezel,wide?14:26);
        if(enhancedProfile){
            // A workbench identity exclusive to Enhanced. The physical CW/ES
            // reference hardware artwork below is not affected.
            float headerTop=wide?14f:13f;
            rect(canvas,Color.rgb(22,54,74),wide?12:16,headerTop,wide?379:388,
                    wide?50:48,wide?10:14);
            rect(canvas,EnhancedUiPalette.ACCENT,wide?17:22,wide?18:18,
                    wide?4:4,wide?38:36,2);
            leftText(canvas,"ARCMATH / ADVANCED",wide?32:38,wide?42:34,
                    wide?20:20,EnhancedUiPalette.LIGHT);
            right(canvas,wide?"GRAPH + SCIENTIFIC WORKSPACE":"WORKSPACE  •  TOUCH HEADER",
                    wide?385:391,wide?44:53,wide?11:10,EnhancedUiPalette.MUTED);
        }else if(wide){
            rect(canvas,cw?CW_DARK:ES_SHELL,11,11,382,virtualH-22,16);
            write(canvas,"ARCMATH",86,43,18,cw?WHITE:Color.rgb(246,248,246),true);
            write(canvas,enhancedProfile?"MENU / ARCMATH ADVANCED":
                    cw?"fx-991CW / SCIENTIFIC":"fx-991ES / SCIENTIFIC",278,42,
                    enhancedProfile?12:14,cw?Color.rgb(217,220,230):Color.rgb(243,246,241),true);
        }else{
            if(cw){
                // Slightly shallower black branding section and a thin
                // contrasting rim ahead of the LCD, without moving touch areas.
                rect(canvas,Color.rgb(65,68,70),13,47,394,16,5);
                rect(canvas,Color.rgb(119,125,126),25,63,370,2,1);
                write(canvas,"ARCMATH",81,31,17,WHITE,true);
                write(canvas,enhancedProfile?"ARCMATH • ADVANCED":"fx-991CW • SCIENTIFIC",
                        299,30,12,WHITE,true);
                write(canvas,enhancedProfile?"TAP TOP FOR ENHANCED TOOLS":"SCIENTIFIC CALCULATOR",
                        211,57,enhancedProfile?10:10,Color.rgb(226,230,231),true);
            }else{
                write(canvas,"ARCMATH",85,36,18,Color.rgb(246,248,246),true);
                write(canvas,"fx-991ES • SCIENTIFIC",300,35,13,Color.rgb(241,245,242),true);
                write(canvas,"ORIGINAL SCIENTIFIC LAYOUT",209,58,12,Color.rgb(237,240,226),true);
            }
        }
        if(profileChooser&&powered){drawChooser(canvas,virtualW,virtualH);canvas.restore();return;}
        if(enhancedProfile&&advancedStudioHome&&powered){
            drawAdvancedStudioHome(canvas,virtualW,virtualH);
            canvas.restore();return;
        }
        if(enhancedProfile&&enhancedGraph!=null&&powered&&
                !menuOpen&&!entryOpen&&!infoOpen){
            drawEnhancedWorkspace(canvas,virtualW,virtualH);
            canvas.restore();return;
        }
        display(canvas);
        drawNav(canvas);
        for(Key k:keys){
            boolean active=(k.action.equals("SHIFT")&&shift)||(k.action.equals("ALPHA")&&alpha);
            boolean numberKey=k.printed.length()==1&&Character.isDigit(k.printed.charAt(0));
            boolean actionKey=k.action.equals("EXE")||k.action.equals("=");
            boolean alternate=!k.shifted.isEmpty()||!k.alpha.isEmpty();
            // The original raised keycaps are visually separate from the yellow
            // secondary legends printed on the housing above them.
            // Reserve enough housing above the cap for the enlarged gold text.
            // Raised keycaps retain their full touch rectangle and center action.
            float topPad=alternate?(wide?14.5f:18.5f):3f;
            if(cw&&(k.action.equals("SETTINGS")||k.action.equals("BACK")||
                    k.action.equals("HOME")||k.action.equals("VARIABLE")||
                    k.action.equals("FUNCTION")||k.action.equals("CATALOG")||
                    k.action.equals("TOOLS")))topPad=4f;
            if(!cw){
                // ES physical keys have uniform cap height within each row.
                // Printed gold/alpha legends live on the housing, not inside
                // an independently shrunken raised keycap.
                topPad=(k.area.top>=350&&k.area.top<590)?(wide?14.5f:18.5f):
                       (k.area.top>=590||wide&&k.area.top>=239)?(wide?12f:15f):
                       (wide?11f:14f);
            }
            float capTop=k.area.top+topPad,capH=k.area.height()-topPad-2.4f;
            float radius=enhancedProfile?Math.min(13f,capH*.27f):
                    cw?(numberKey?Math.min(k.area.width(),capH)*.46f:
                    actionKey?Math.min(k.area.width(),capH)*.44f:
                    Math.min(k.area.width(),capH)*.40f):
                    k.action.equals("SHIFT")||k.action.equals("ALPHA")?
                        capH*.48f:Math.min(8,capH*.18f);
            rect(canvas,enhancedProfile?Color.rgb(4,15,27):Color.rgb(14,15,19),
                    k.area.left-1,capTop+3,k.area.width()+2,capH,radius);
            int activeFill=k.action.equals("SHIFT")?Color.rgb(252,219,112):
                    k.action.equals("ALPHA")?Color.rgb(245,154,184):Color.rgb(163,125,154);
            int ink=active?Color.rgb(47,43,45):
                    enhancedProfile?EnhancedUiPalette.text(k.action):k.ink;
            int keyFill=enhancedProfile?EnhancedUiPalette.fill(k.action,k.printed):k.fill;
            rect(canvas,active?activeFill:keyFill,k.area.left,capTop,k.area.width(),capH-2,radius);
            if(!active){
                pen.setStyle(Paint.Style.STROKE);
                pen.setColor(enhancedProfile?Color.rgb(101,151,169):
                        cw?Color.rgb(142,147,150):Color.rgb(251,251,251));
                pen.setStrokeWidth(1.1f);
                canvas.drawRoundRect(new RectF(k.area.left+2,capTop+1.5f,
                        k.area.right-2,capTop+capH-4),radius,radius,pen);
                pen.setStyle(Paint.Style.FILL);
            }
            float glyphY=capTop+(capH-2)*.51f;
            int length=k.printed.length();
            float textSize=length>=8?11.2f:length>=6?12.7f:length>=5?14.5f:
                    length>=4?17:length>=3?19:23;
            if(wide)textSize*=.87f;
            // Pictogram keys keep their action strings but no longer display
            // text approximations such as a/b, SET, ⇔, etc.
            boolean pictogram=drawKeyPictogram(canvas,k,glyphY,ink,textSize);
            if(!pictogram){
                // Fixed-size text based only on character count could spill
                // outside narrow phone keycaps or collide with neighbouring caps.
                pen.setTypeface(android.graphics.Typeface.create("sans-serif",1));
                pen.setTextSize(textSize);
                while(textSize>10f&&pen.measureText(k.printed)>k.area.width()-8f){
                    textSize-=.5f;pen.setTextSize(textSize);
                }
                textSize=Math.min(textSize,Math.max(10f,capH*.73f));
                canvas.save();canvas.clipRect(k.area.left+2,capTop+2,k.area.right-2,capTop+capH-4);
                write(canvas,k.printed,k.area.centerX(),glyphY+textSize*.32f,textSize,ink,true);
                canvas.restore();
            }
            if(cw&&!wide&&isCwControlKey(k.action)){
                float labelSize=k.action.length()>7?11.1f:12.0f;
                write(canvas,k.action,k.area.centerX(),k.area.top-4,labelSize,
                    enhancedProfile?EnhancedUiPalette.MUTED:Color.rgb(234,234,228),true);
            }
            if(active){
                pen.setColor(k.action.equals("SHIFT")?Color.rgb(99,65,20):Color.rgb(117,26,65));
                pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(2f);
                canvas.drawRoundRect(new RectF(k.area.left+1,capTop+1,k.area.right-1,capTop+capH-2),radius,radius,pen);
                pen.setStyle(Paint.Style.FILL);
            }
            if(!cw){
                if(!(mode.startsWith("BASE-N")&&isEsBaseOverride(k.action)))
                    drawEsLegends(canvas,k,topPad);
            }else if(!k.shifted.isEmpty()){
                float size=PhoneTypography.legendSize(wide,alternateLabelSize,phoneLabelScale);
                if(k.action.equals("a b/c")&&drawShiftFraction(canvas,k,
                        enhancedProfile?EnhancedUiPalette.ACCENT:GOLD,k.area.top+(wide?9:11))){/* special glyph */}
                else if(!cw&&(k.action.equals("×")||k.action.equals("÷"))){
                    float mid=k.area.centerX(),top=k.area.top+(wide?9f:11f);
                    // Complete nPr / nCr glyph: n, operator, and r, not P/C alone.
                    write(canvas,"n",mid-12,top-2,9,GOLD,true);
                    write(canvas,k.action.equals("×")?"P":"C",mid,top+2,13,GOLD,true);
                    write(canvas,"r",mid+11,top+3,9,GOLD,true);
                }
                else{
                    pen.setColor(enhancedProfile?EnhancedUiPalette.ACCENT:GOLD);
                    pen.setTypeface(android.graphics.Typeface.create("sans-serif",1));
                    pen.setTextAlign(Paint.Align.CENTER);pen.setTextSize(size);
                    float available=k.area.width()-6;
                    float len=pen.measureText(k.shifted);
                    pen.setTextScaleX(len>available?Math.max(.62f,available/len):1f);
                    // Ascenders and descenders must sit wholly in the housing
                    // above the cap; log and x² never share a painted baseline.
                    float legendBaseline=k.area.top+(wide?11.8f:14.8f);
                    canvas.drawText(k.shifted,k.area.centerX(),legendBaseline,pen);
                    pen.setTextScaleX(1);
                }
            }
            if(mode.startsWith("BASE-N")&&!cw){
                String baseLegend="";
                switch(k.action){
                    case "x²":baseLegend="DEC";break;case "xʸ":baseLegend="HEX";break;
                    case "log":baseLegend="BIN";break;case "ln":baseLegend="OCT";break;
                    case "(-)":baseLegend="A";break;case "°′″":baseLegend="B";break;
                    case "hyp":baseLegend="C";break;case "sin":baseLegend="D";break;
                    case "cos":baseLegend="E";break;case "tan":baseLegend="F";break;
                }
                if(!baseLegend.isEmpty()){
                    pen.setColor(Color.rgb(24,130,110));pen.setTextSize(wide?9:10);
                    pen.setTypeface(android.graphics.Typeface.create("sans-serif",1));
                    pen.setTextAlign(Paint.Align.CENTER);
                    canvas.save();
                    canvas.clipRect(k.area.left+2,k.area.top,k.area.right-2,capTop-1);
                    canvas.drawText(baseLegend,k.area.centerX(),k.area.top+Math.min(11,topPad-4),pen);
                    canvas.restore();
                }
            }
            if(cw&&!k.alpha.isEmpty()){
                pen.setColor(PINK);pen.setTypeface(android.graphics.Typeface.create("sans-serif",1));
                pen.setTextAlign(Paint.Align.RIGHT);pen.setTextSize(wide?10.4f:12.5f);
                canvas.drawText(k.alpha,k.area.right-4,k.area.top+(wide?12:16),pen);
            }
        }
        canvas.restore();
    }
    private static boolean isEsBaseOverride(String key){
        switch(key){
            case "x²":case "xʸ":case "log":case "ln":case "(-)":case "°′″":
            case "hyp":case "sin":case "cos":case "tan":return true;
            default:return false;
        }
    }
    /** ES secondary (gold) and ALPHA (pink) legends share one shallow strip.
     * They must never share horizontal space: earlier code centered the gold
     * legend and right-aligned the ALPHA letter over the same pixels.
     * The split is computed from measured glyph widths per key, on every
     * portrait/landscape scale, without changing any legend or key action.
     */
    private void drawEsLegends(Canvas canvas,Key k,float topPad){
        if(k.shifted.isEmpty()&&k.alpha.isEmpty())return;
        final float left=k.area.left+2f,right=k.area.right-2f;
        final float baseline=k.area.top+Math.min(wide?11f:13.5f,topPad-4f);
        final float bandBottom=k.area.top+topPad-1f;
        final float yTop=Math.max(0,k.area.top-3f);
        canvas.save();canvas.clipRect(left,yTop,right,bandBottom);
        pen.setTypeface(android.graphics.Typeface.create("sans-serif",1));
        pen.setTextScaleX(1f);
        float alphaWidth=0f,alphaSize=wide?10f:11.2f;
        if(!k.alpha.isEmpty()){
            pen.setTextSize(alphaSize);
            alphaWidth=Math.min(k.area.width()*.32f,pen.measureText(k.alpha));
        }
        float gap=k.alpha.isEmpty()?0f:4f;
        float shiftRight=right-alphaWidth-gap;
        float shiftWidth=Math.max(2f,shiftRight-left);
        if(!k.shifted.isEmpty()){
            pen.setColor(GOLD);pen.setTextAlign(Paint.Align.CENTER);
            float size=Math.min(PhoneTypography.legendSize(wide,alternateLabelSize,phoneLabelScale),
                    wide?12f:14f);
            // Reserve real space for the pink symbol, never print over it.
            pen.setTextSize(size);
            for(int i=0;i<32&&size>9f&&pen.measureText(k.shifted)>shiftWidth;i++){
                size-=.5f;pen.setTextSize(size);
            }
            if(pen.measureText(k.shifted)>shiftWidth)
                pen.setTextScaleX(Math.min(1f,shiftWidth/Math.max(1f,pen.measureText(k.shifted))));
            float center=(left+shiftRight)/2f;
            // Preserve the illustrated ES fraction/nPr/nCr legends when
            // there is no simultaneous alpha legend, but clip their strokes.
            if(k.alpha.isEmpty()&&k.action.equals("a b/c")&&
                    drawShiftFraction(canvas,k,GOLD,baseline-3f)){
                // drawn above, inside the reserved band
            }else if(k.alpha.isEmpty()&&(k.action.equals("×")||k.action.equals("÷"))){
                float psize=Math.min(11.5f,size);
                write(canvas,"n",center-11f,baseline-3f,psize*.77f,GOLD,true);
                write(canvas,k.action.equals("×")?"P":"C",center,baseline,psize,GOLD,true);
                write(canvas,"r",center+10f,baseline+1f,psize*.76f,GOLD,true);
            }else{
                canvas.drawText(k.shifted,center,baseline,pen);
            }
            pen.setTextScaleX(1f);
        }
        if(!k.alpha.isEmpty()){
            pen.setTextScaleX(1f);pen.setTextSize(alphaSize);
            pen.setTextAlign(Paint.Align.RIGHT);pen.setColor(PINK);
            canvas.drawText(k.alpha,right,baseline,pen);
        }
        canvas.restore();
    }
    private void send(String action){
        KeyFeedback.emit(this,vibration,sound);
        if(listener!=null)listener.onKey(action);
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        try{return handleCalculatorTouchEvent(event);}
        catch(RuntimeException failure){
            // Failures in hit testing/geometry occur BEFORE MainActivity.onKey,
            // so its existing exception handler cannot catch them.
            Log.e("ArcMathCrash","Touch failure: mode="+mode+" cw="+cw,failure);
            downKeyAction="";pressedNav="";invalidate();
            return true;
        }
    }
    // Named differently from Android View.dispatchTouchEvent(MotionEvent), which is public.
    // The framework retains its normal dispatch path through onTouchEvent.
    private boolean handleCalculatorTouchEvent(MotionEvent event){
        if(event.getAction()==MotionEvent.ACTION_CANCEL){
            downKeyAction="";pressedNav="";invalidate();return true;
        }
        if(event.getAction()==MotionEvent.ACTION_DOWN){
            touchDownX=event.getX()/Math.max(.00001f,scaleX);
            touchDownY=event.getY()/Math.max(.00001f,scaleY);
            touchDownMs=event.getEventTime();
            downKeyAction="";
            for(Key k:keys)if(k.area.contains(touchDownX,touchDownY)){
                downKeyAction=k.action;break;
            }
            pressedNav=navigation.contains(touchDownX,touchDownY)?
                NavigationPad.select((touchDownX-navigation.left)/navigation.width(),
                    (touchDownY-navigation.top)/navigation.height(),cw):"";
            invalidate();return true;
        }
        if(event.getAction()!=MotionEvent.ACTION_UP)return true;
        float x=event.getX()/Math.max(.00001f,scaleX),y=event.getY()/Math.max(.00001f,scaleY);
        if(enhancedProfile&&advancedStudioHome&&powered){
            String action=advancedHomeTouch(x,y,wide?WIDE_W:ES_W,wide?WIDE_H:ES_H);
            downKeyAction="";pressedNav="";
            if(!action.isEmpty())send(action);
            performClick();return true;
        }
        // Entire graph workspace is an Enhanced-only input surface. Physical
        // ES/CW gesture paths below remain unchanged when graphing is closed.
        if(enhancedProfile&&enhancedGraph!=null&&powered&&
                !menuOpen&&!entryOpen&&!infoOpen){
            enhancedGraphTouch(x,y,wide?WIDE_W:ES_W,wide?WIDE_H:ES_H);
            performClick();return true;
        }
        // Android-only app options: long-press the unmarked black brand bar.
        // This gesture does not change any physical CW/ES key or menu mapping.
        if(powered && !profileChooser && touchDownY>7f && touchDownY<60f &&
                touchDownX>10f && touchDownX<(wide?WIDE_W:ES_W)-10f &&
                Math.abs(x-touchDownX)<22f && Math.abs(y-touchDownY)<22f &&
                event.getEventTime()-touchDownMs>=750L){
            downKeyAction="";pressedNav="";invalidate();
            send("ARCMATH_SETTINGS");performClick();return true;
        }
        // A discoverable enhanced-only quick launcher. No physical key changes.
        if(powered && enhancedProfile && !profileChooser && touchDownY>7f && touchDownY<60f &&
                touchDownX>10f && touchDownX<(wide?WIDE_W:ES_W)-10f &&
                Math.abs(x-touchDownX)<22f && Math.abs(y-touchDownY)<22f){
            downKeyAction="";pressedNav="";invalidate();
            send("ENHANCED_TOOLS");performClick();return true;
        }
        // On the blank, powered-off LCD, all overlays and other controls are
        // inert. Wake reliably with the ON key even if the finger drifts a few
        // pixels outside the cap; never activate a different key on release.
        if(!powered){
            boolean onDown="ON".equals(downKeyAction);
            boolean onUp=false;
            for(Key k:keys)if("ON".equals(k.action)&&k.area.contains(x,y))onUp=true;
            if((onDown&&(Math.abs(x-touchDownX)<=22f&&Math.abs(y-touchDownY)<=22f))||
                    (onUp&&Math.abs(x-touchDownX)<=22f&&Math.abs(y-touchDownY)<=22f))send("ON");
            downKeyAction="";pressedNav="";invalidate();performClick();return true;
        }
        // The full-screen chooser must own touches before the underlying
        // keypad/navigation hitboxes. Otherwise a choice can be swallowed.
        if(profileChooser){
            downKeyAction="";pressedNav="";invalidate();
            if(wide){
                float margin=14f,gap=10f,cell=(WIDE_W-2*margin-4*gap)/5f;
                float fromY=WIDE_H*.31f,toY=fromY+WIDE_H*.47f;
                if(y>=fromY&&y<=toY){
                    for(int i=0;i<PROFILE_KEYS.length;i++){
                        float fromX=margin+i*(cell+gap);
                        if(x>=fromX&&x<=fromX+cell){send("PROFILE:"+PROFILE_KEYS[i]);break;}
                    }
                }
            }else{
                float top=ES_H*.265f,height=ES_H*.105f,gap=ES_H*.016f;
                for(int i=0;i<PROFILE_KEYS.length;i++){
                    float from=top+i*(height+gap);
                    if(x>=24&&x<=ES_W-24&&y>=from&&y<=from+height){
                        send("PROFILE:"+PROFILE_KEYS[i]);break;
                    }
                }
            }
            performClick();return true;
        }
        if(navigation.contains(touchDownX,touchDownY)){
            String swipe=NavigationPad.swipe(x-touchDownX,y-touchDownY,
                navigation.width(),navigation.height());
            String action=swipe.isEmpty()?NavigationPad.select(
                (x-navigation.left)/navigation.width(),(y-navigation.top)/navigation.height(),cw):swipe;
            pressedNav="";invalidate();
            if(!action.isEmpty())send(action);
            performClick();return true;
        }
        pressedNav="";invalidate();
        if(lcd.contains(touchDownX,touchDownY)&&lcd.contains(x,y)&&
                touchDownY>lcd.bottom-28f&&!menuOpen&&!entryOpen&&
                (numberTableOpen||statOpen||statisticsResultsOpen||distributionOpen||sheetOpen||gridOpen)&&
                Math.abs(x-touchDownX)>30f&&Math.abs(x-touchDownX)>Math.abs(y-touchDownY)*1.2f){
            turnSelectedValuePage(x<touchDownX?1:-1);
            performClick();return true;
        }
        if(lcd.contains(touchDownX,touchDownY)&&lcd.contains(x,y)&&
                !homeOpen&&!menuOpen&&!entryOpen&&!statOpen&&!distributionOpen&&
                !statisticsResultsOpen&&!sheetOpen&&!gridOpen&&(!pagesOpen||resultValueNeedsPaging())&&!numberTableOpen&&
                !mathBoxOpen&&!infoOpen&&touchDownY>lcd.top+105f&&
                Math.abs(x-touchDownX)>36f&&Math.abs(x-touchDownX)>Math.abs(y-touchDownY)*1.2f){
            turnLcdValuePage(x<touchDownX?1:-1);
            performClick();return true;
        }
        // Alternative to the small four-way rocker on narrow phones: gesture
        // navigation inside LCD tables/menus (not the ordinary expression editor).
        if(lcd.contains(touchDownX,touchDownY)&&lcd.contains(x,y)&&
                (homeOpen||menuOpen||entryDistributionParameters||statOpen||statisticsResultsOpen||distributionOpen||sheetOpen||
                 mathBoxOpen||gridOpen||variableOpen||pagesOpen||infoOpen||numberTableOpen)){
            String direction=NavigationPad.swipe(x-touchDownX,y-touchDownY,lcd.width(),lcd.height());
            if(!direction.isEmpty()){send(direction);performClick();return true;}
        }
        if(mathBoxOpen&&mathBoxTable!=null&&lcd.contains(x,y)){
            int firstRow=mathBoxTable.firstVisibleRow(mathBoxRowsVisible());
            int shown=Math.min(5,mathBoxTable.columns());
            int firstColumn=mathBoxTable.firstVisibleColumn(shown);
            int row=(int)Math.floor((y-lcd.top-52)/18f);
            float start=lcd.left+23,cellW=(lcd.width()-36)/shown;
            int col=(int)Math.floor((x-start)/cellW);
            if(row>=0&&row<mathBoxRowsVisible()&&col>=0&&col<shown)
                send("MATHBOX_PICK:"+(firstRow+row)+":"+(firstColumn+col));
            performClick();return true;
        }
        if(enhancedProfile&&entryOpen&&lcd.contains(x,y)&&
                ((!entryDistributionParameters&&y>=lcd.top+56&&y<=lcd.top+110)||
                 (entryDistributionParameters&&y>=lcd.top+14&&y<=lcd.top+36))){
            // Single Android editing surface for all inputs. Parameter rows
            // keep their dedicated native-like selection hit targets.
            send("FORM_EDIT_ALL");performClick();return true;
        }
        if(entryOpen&&entryDistributionParameters&&lcd.contains(x,y)){
            float top=lcd.top+39f;
            float available=Math.max(55,lcd.height()-88);
            float rowHeight=Math.min(25f,Math.max(18f,available/(entryDistributionLabels.length+1)));
            int index=(int)Math.floor((y-top+2)/rowHeight);
            if(index>=0&&index<=entryDistributionLabels.length)send("DIST_PARAM_PICK:"+index);
            performClick();return true;
        }
        if(distributionOpen&&distributionList!=null&&lcd.contains(x,y)&&!menuOpen&&!entryOpen){
            int row=(int)Math.floor((y-lcd.top-39)/17.5f);
            int index=firstVisible(distributionList.row(),distributionList.rows(),distributionRowsVisible())+row;
            if(row>=0&&row<distributionRowsVisible()&&index<distributionList.rows()){
                int column=distributionList.calculated()&&
                        x>=lcd.left+lcd.width()*.35f-11&&x<lcd.left+lcd.width()*.59f?1:0;
                send("DIST_PICK:"+index+":"+column);
            }
            performClick();return true;
        }
        if(numberTableOpen&&!menuOpen&&!entryOpen&&lcd.contains(x,y)){
            // Tap the displayed function heading to edit it directly, without
            // introducing another nested LCD submenu. The hardware TOOLS
            // path remains available and follows the original CW menu order.
            float headingTop=lcd.top+25f;
            if(cw && y>=headingTop && y<headingTop+23f){
                float gridLeft=lcd.left+16f;
                float cellW=(lcd.width()-32f)/(numberTable.columns()+.30f);
                int heading=(int)Math.floor((x-gridLeft-.30f*cellW)/cellW);
                if(heading>=1 && heading<numberTable.columns()){
                    String function=numberTable.header(heading);
                    send(function.equals("g(x)")?"TABLE_DEFINE:g":"TABLE_DEFINE:f");
                }
                performClick();return true;
            }
            float top=lcd.top+48f;
            float rowH=Math.min(23f,(lcd.bottom-(lcd.top+25f)-44f)/tableRowsVisible());
            int visualRow=(int)Math.floor((y-top)/rowH);
            float gridLeft=lcd.left+16f,cellW=(lcd.width()-32f)/(numberTable.columns()+.30f);
            int col=(int)Math.floor((x-gridLeft-.30f*cellW)/cellW);
            if(visualRow>=0&&visualRow<tableRowsVisible()&&col>=0&&col<numberTable.columns()){
                int r=numberTable.firstVisibleRow(tableRowsVisible())+visualRow;
                if(r<numberTable.rows())send("TABLE_PICK:"+r+":"+col);
            }
            performClick();return true;
        }
        if(statisticsResultsOpen&&lcd.contains(x,y)){
            int local=(int)Math.floor((y-statisticsFirstBaseline()+statisticsRowHeight()*.70f)/statisticsRowHeight());
            int at=statisticsResultsOffset+local;
            if(local>=0&&local<resultsRowsVisible()&&at<statisticsResultsLabels.length)
                send("STAT_RESULT_DETAIL:"+at);
            else send("STAT_RESULTS_NEXT");
            performClick();return true;
        }
        if(pagesOpen&&lcd.contains(x,y)){
            send("RESULT_NEXT");performClick();return true;
        }
        if(menuOpen&&lcd.contains(x,y)){
            int first=firstVisible(menuIndex,menuItems.length,menuRowsVisible());
            int row=(int)Math.floor((y-lcd.top-38)/menuRowHeight());
            if(row>=0&&row<menuRowsVisible()&&first+row<menuItems.length){menuIndex=first+row;send("MENU_PICK:"+menuIndex);}
            performClick();return true;
        }
        if(infoOpen&&lcd.contains(x,y)){
            send("INFO_NEXT");performClick();return true;
        }
        if(gridOpen&&numericGrid!=null&&lcd.contains(x,y)){
            if(cw&&CwCoefficientScreen.ratio(gridTitle)){
                int col=CwCoefficientScreen.ratioHitValue((x-lcd.left)/lcd.width(),
                        "D".equals(numericGrid.heading(2)));
                if(col>=0)send("GRID_PICK:0:"+col);
                performClick();return true;
            }
            if(cw&&CwCoefficientScreen.expressionGrid(gridTitle)){
                boolean simul=CwCoefficientScreen.simultaneous(gridTitle);
                float space=Math.min(32,(lcd.height()-75f)/Math.max(1,simul?numericGrid.rows:1));
                int row=simul?Math.max(0,Math.min(numericGrid.rows-1,
                        Math.round((y-(lcd.top+65f))/space))):0;
                float coefficientWidth=(lcd.width()-32f)-(simul?0f:48f);
                float normalized=(x-(lcd.left+16f))/coefficientWidth;
                if(normalized>=0&&normalized<=1f){
                    int col=CwCoefficientScreen.expressionHit(normalized,numericGrid.columns);
                    send("GRID_PICK:"+row+":"+col);
                }
                performClick();return true;
            }
            if(cw&&(gridTitle.contains("MATRIX EDITOR")||gridTitle.contains("VECTOR EDITOR"))){
                int row=CwModeEditorLayout.hitRow((y-lcd.top)/lcd.height(),numericGrid.rows);
                int col=CwModeEditorLayout.hitColumn((x-lcd.left)/lcd.width(),numericGrid.columns);
                send("GRID_PICK:"+row+":"+col);performClick();return true;
            }
            float top=lcd.top+50,rowH=18.5f;
            int index=(int)Math.floor((y-top)/rowH);
            int row=firstVisible(numericGrid.row(),numericGrid.rows,statRowsVisible())+index;
            int shown=Math.min(4,numericGrid.columns);
            int first=numericGrid.firstVisibleColumn(shown);
            float x0=lcd.left+34,cellW=(lcd.width()-42)/shown;
            int col=first+(int)Math.floor((x-x0)/cellW);
            if(index>=0&&index<statRowsVisible()&&row>=0&&row<numericGrid.rows&&col>=0&&col<numericGrid.columns)
                send("GRID_PICK:"+row+":"+col);
            performClick();return true;
        }
        if(homeOpen&&lcd.contains(x,y)){
            int page=homeIndex/6;float cellW=(lcd.width()-34)/3;
            int row=(int)Math.floor((y-lcd.top-39)/73f);
            int col=(int)Math.floor((x-lcd.left-11)/(cellW+6));
            int idx=page*6+row*3+col;
            if(row>=0&&row<2&&col>=0&&col<3&&idx<APPS.length){
                homeOpen=false;send("APP:"+idx);invalidate();}
            performClick();return true;
        }
        if(variableOpen&&lcd.contains(x,y)){
            int col=x>=lcd.centerX()?1:0;
            int row=(int)Math.floor((y-lcd.top-35)/17.5f);
            int chosen=col*5+row;
            if(row>=0&&row<5&&chosen<variableNames.length){variableChoose(chosen);send("VARIABLE_PICK");}
            performClick();return true;
        }
        if(statOpen&&statTable!=null&&lcd.contains(x,y)){
            int first=firstVisible(statTable.row(),statTable.rows(),statRowsVisible());
            int row=(int)Math.floor((y-lcd.top-50)/18.5f);
            float left=lcd.left+33,colW=(lcd.width()-42)/statTable.columns();
            int col=(int)((x-left)/colW);
            if(row>=0&&row<statRowsVisible()&&col>=0&&col<statTable.columns()){
                send("STAT_PICK:"+(first+row)+":"+col);
            }
            performClick();return true;
        }
        if(sheetOpen&&lcd.contains(x,y)){
            float startX=lcd.left+34f,step=(lcd.width()-24f-22f)/4f,top=lcd.top+47f;
            int visualCol=(int)((x-startX)/step),row=(int)((y-top)/23f);
            int col=sheetFirstCol+visualCol;
            if(visualCol>=0&&visualCol<4&&row>=0&&row<sheetRowsVisible()){
                int wantedRow=sheetStart+row;
                if(wantedRow==sheetRow&&col==sheetCol){send("SHEET_EDIT");}
                else{sheetRow=wantedRow;sheetCol=col;ensureSheetColumnVisible();invalidate();send("SHEET_SELECT");}
            }
            performClick();return true;
        }
        if(lcd.contains(x,y)){
            // Direct MathI editing on the LCD. Short tap moves the caret;
            // dragging selects a protected subtree/range; a long press selects
            // the closest mathematical atom. Grid, menu and result modes above
            // always take priority over expression input.
            if(naturalDisplay&&!modeMenu&&!mode.startsWith("BASE-N")&&!expression.isEmpty()&&
                    !menuOpen&&!homeOpen&&!entryOpen&&!gridOpen&&!statOpen&&
                    !distributionOpen&&!numberTableOpen&&!sheetOpen&&!pagesOpen&&
                    !statisticsResultsOpen&&!mathBoxOpen&&!infoOpen&&
                    !variableOpen&&!profileChooser){
                int from=mathCaretAt(touchDownX,touchDownY),to=mathCaretAt(x,y);
                if(from>=0&&to>=0){
                    if(Math.abs(x-touchDownX)>12||Math.abs(y-touchDownY)>9)
                        send("MATHIO_SELECT:"+Math.min(from,to)+":"+Math.max(from,to));
                    else if(event.getEventTime()-touchDownMs>=500)
                        send("MATHIO_ATOM:"+to);
                    else send("MATHIO_CARET:"+to);
                    performClick();return true;
                }
            }
            send("DETAIL");performClick();return true;
        }
        // A key press belongs to the key under ACTION_DOWN, not whichever
        // neighboring cap happens to contain the release coordinate.
        if(!downKeyAction.isEmpty()&&Math.abs(x-touchDownX)<=18f&&
                Math.abs(y-touchDownY)<=18f){
            String action=downKeyAction;downKeyAction="";
            send(action);performClick();return true;
        }
        downKeyAction="";
        performClick();return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
