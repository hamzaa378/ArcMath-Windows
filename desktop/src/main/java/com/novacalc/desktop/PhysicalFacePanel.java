package com.novacalc.desktop;

import com.novacalc.app.math.CwCoefficientScreen;
import com.novacalc.app.math.CwLcdIndicators;
import com.novacalc.app.math.GraphMath;
import com.novacalc.app.math.LcdTextViewport;
import com.novacalc.app.math.PhysicalKeyMap;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JPanel;

/**
 * Java2D adaptation of the ORIGINAL Android CalculatorSkin portrait key coordinates.
 * Logical size is 420 x 875; no bitmap sprites, third-party fonts or Android classes.
 * Artwork deliberately identifies ArcMath Studio rather than copying Casio branding.
 * Key hit areas and painted caps share the very same geometry.
 */
public final class PhysicalFacePanel extends JPanel {
    public static final int FACE_W=420, FACE_H=875;
    public static final class PhysicalKey {
        public final String action, printed, shifted, alpha;
        public final int x,y,w,h;
        public final boolean light;
        PhysicalKey(String action,String printed,String shift,String alpha,int x,int y,int w,int h,boolean light){
            this.action=action;this.printed=printed;this.shifted=shift;this.alpha=alpha;
            this.x=x;this.y=y;this.w=w;this.h=h;this.light=light;
        }
        boolean contains(float mx,float my){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    }
    private final DesktopModel model;
    private final Consumer<String> action;
    private final ArrayList<PhysicalKey> keys=new ArrayList<>();
    private HardwareModeSession.View hardwareView;
    private String workspaceTitle;
    private String workspaceResult;
    private String overlayTitle;
    private String[] overlayItems=new String[0];
    private int overlaySelection;
    private boolean[] overlayChildren=new boolean[0];
    private boolean homeGrid;
    private boolean esModeGrid;
    private boolean homeInfo;
    private float scale=1,offsetX=0,offsetY=0;
    private float typeScale=1;
    private float shiftLabelScale=1;
    private GraphMath.Series graphPreview;
    private String graphFormula;
    private Double circleRadians;
    private String circleCaption;
    public void setGraphPreview(GraphMath.Series values,String expression){
        if(values==null)throw new IllegalArgumentException("Graph required");
        graphPreview=values;graphFormula=expression;circleRadians=null;repaint();
    }
    public void setCirclePreview(double radians,double input,String unit){
        if(!Double.isFinite(radians))throw new IllegalArgumentException("Finite circle angle");
        circleRadians=radians;circleCaption="θ="+input+" "+unit;
        graphPreview=null;repaint();
    }
    public boolean hasGraphOrCirclePreview(){return graphPreview!=null||circleRadians!=null;}
    public void clearGraphOrCirclePreview(){graphPreview=null;circleRadians=null;repaint();}
    private static final Color LCD_ES=new Color(189,206,184), LCD_CW=new Color(207,216,206);
    private static final Color SHELL_ES=new Color(102,111,127), SHELL_CW=new Color(31,33,36);
    private static final Color INK=new Color(28,43,40), WHITE=new Color(241,242,244);
    private static final Color GOLD=new Color(233,195,95),PINK=new Color(233,140,167);

    public PhysicalFacePanel(DesktopModel model,Consumer<String> action){
        this.model=model;this.action=action;
        setOpaque(true);setBackground(new Color(30,33,37));
        setPreferredSize(new Dimension(420,875));
        rebuildKeys();
        addMouseListener(new MouseAdapter(){
            @Override public void mousePressed(MouseEvent e){
                float mx=(e.getX()-offsetX)/scale,my=(e.getY()-offsetY)/scale;
                if(mx<0||my<0||mx>FACE_W||my>FACE_H)return;
                if(my>=68&&my<=261&&mx>27&&mx<393){
                    // The Android NumberTable header has its own tap targets;
                    // it must not be flattened into an EXE press.
                    if(model.cwLayout()&&"Table".equals(model.mode())&&
                       hardwareView!=null&&hardwareView.grid!=null&&
                       "Table".equals(hardwareView.grid.kind)&&my>=129&&my<147){
                        HardwareModeSession.GridData table=hardwareView.grid;
                        int cols=table.headings.length;
                        if(cols>0){
                            int cellW=(384-37-26)/cols;
                            int col=(int)((mx-(37+26))/cellW);
                            if(col>=0&&col<cols){
                                String heading=table.headings[col];
                                if("f(x)".equals(heading)||"g(x)".equals(heading)){
                                    action.accept("TABLE_HEADER:"+col);return;
                                }
                            }
                        }
                    }
                    if(homeGrid){
                        int col=(int)Math.floor((mx-39)/116f);
                        int row=(int)Math.floor((my-117)/64f);
                        if(col>=0&&col<3&&row>=0&&row<2){
                            int x=39+col*116,y=117+row*64;
                            if(mx>=x&&mx<x+110&&my>=y&&my<y+60){
                                int idx=(overlaySelection/6)*6+row*3+col;
                                if(idx<overlayItems.length){action.accept("HOME_PICK:"+idx);return;}
                            }
                        }
                        return;
                    }
                    action.accept("LCD");return;
                }
                // Central REPLAY / cursor pad, same hit box as the Android drawing.
                if(mx>=148&&mx<=280&&my>=270&&my<=365){
                    if(my<299)action.accept("UP");
                    else if(my>336)action.accept("DOWN");
                    else if(mx<188)action.accept("LEFT");
                    else if(mx>239)action.accept("RIGHT");
                    else action.accept("OK");
                    return;
                }
                for(PhysicalKey key:keys)if(key.contains(mx,my)){action.accept(key.action);return;}
                if(my<65)action.accept("HEADER");
            }
        });
    }
    public List<PhysicalKey> physicalKeys(){return java.util.Collections.unmodifiableList(keys);}
    public void setTypeScale(float scale){typeScale=Math.max(.85f,Math.min(1.40f,scale));repaint();}
    public float typeScale(){return typeScale;}
    public void setShiftLabelChoice(int i){
        if(i<0||i>2)throw new IllegalArgumentException("SHIFT legend choice");
        shiftLabelScale=new float[]{.85f,1f,1.15f}[i];repaint();
    }
    public void setOverlay(String title,String[] items,int selected){
        setOverlay(title,items,selected,new boolean[0]);
    }
    public void setOverlay(String title,String[] items,int selected,boolean[] children){
        overlayTitle=title;overlayItems=items==null?new String[0]:items.clone();
        overlayChildren=children==null?new boolean[0]:children.clone();
        overlaySelection=Math.max(0,Math.min(Math.max(0,overlayItems.length-1),selected));repaint();
    }
    public void clearOverlay(){overlayTitle=null;overlayItems=new String[0];overlayChildren=new boolean[0];homeGrid=false;esModeGrid=false;homeInfo=false;repaint();}
    public void setHomeGrid(boolean value){homeGrid=value;esModeGrid=false;homeInfo=false;repaint();}
    public boolean isHomeGrid(){return homeGrid;}
    public void setHomeInfo(boolean value){homeInfo=value;homeGrid=false;esModeGrid=false;repaint();}
    public void setEsModeGrid(boolean value){esModeGrid=value;homeGrid=false;homeInfo=false;repaint();}
    public boolean isEsModeGrid(){return esModeGrid;}
    public boolean isHomeInfo(){return homeInfo;}
    public void setWorkspacePreview(String title,String result){workspaceTitle=title;workspaceResult=result;repaint();}
    public void clearWorkspacePreview(){workspaceTitle=null;workspaceResult=null;repaint();}
    public void setHardwareView(HardwareModeSession.View view){hardwareView=view;repaint();}
    public void clearHardwareView(){hardwareView=null;repaint();}
    public String overlayTitle(){return overlayTitle;}
    public void refreshProfile(){rebuildKeys();repaint();}
    private void key(String id,int x,int y,int w,int h,boolean light){
        boolean cw=model.cwLayout();
        String shift=PhysicalKeyMap.shiftLegend(cw,id);
        String alpha=PhysicalKeyMap.alphaLegend(cw,id);
        String printed=id;
        if(id.equals("SETTINGS"))printed="SET";
        if(id.equals("VARIABLE"))printed="VAR";
        if(id.equals("FUNCTION"))printed="f(x)";
        if(id.equals("CATALOG"))printed="CAT";
        if(id.equals("BACK"))printed="↶";
        if(id.equals("SHIFT")&&cw)printed="⇧";
        if(id.equals("DEL")&&cw)printed="⌫";
        keys.add(new PhysicalKey(id,printed,shift,alpha,x,y,w,h,light));
    }
    private void row(String[] names,int y,int start,int width,int h,int gap,boolean light){
        int cap=(width-gap*(names.length-1))/names.length;
        for(int i=0;i<names.length;i++)key(names[i],start+i*(cap+gap),y,cap,h,light);
    }
    private void numberRows(int[] ys,boolean cw){
        String[][] groups=cw?new String[][]{
            {"7","8","9","DEL","AC"},{"4","5","6","×","÷"},
            {"1","2","3","+","−"},{"0",".","×10ˣ","FORMAT","EXE"}}
            :new String[][]{
            {"7","8","9","DEL","AC"},{"4","5","6","×","÷"},
            {"1","2","3","+","−"},{"0",".","×10ˣ","Ans","="}};
        for(int j=0;j<4;j++)row(groups[j],ys[j],25,370,cw?59:56,8,false);
    }
    private void rebuildKeys(){
        keys.clear();
        if(model.cwLayout()){
            key("ON",24,277,49,37,false);key("HOME",86,277,50,37,false);
            key("SETTINGS",24,326,49,38,false);key("BACK",86,326,50,38,false);
            key("SHIFT",22,380,51,43,false);key("VARIABLE",83,380,53,43,false);
            key("FUNCTION",145,380,54,43,false);key("CATALOG",281,380,57,43,false);
            key("TOOLS",347,380,52,43,false);
            row(new String[]{"x","a b/c","√","xʸ","x²","log□"},438,23,374,49,6,false);
            row(new String[]{"Ans","sin","cos","tan","(",")"},500,23,374,49,6,false);
            numberRows(new int[]{564,632,700,768},true);
        }else{
            key("SHIFT",22,286,58,46,false);key("ALPHA",90,286,58,46,false);
            key("MODE",284,286,54,46,false);key("ON",349,286,48,46,false);
            int gap=6,w=(370-gap*5)/6;
            String[] top={"CALC","∫","d/dx","log□"};int[] cols={0,1,4,5};
            for(int i=0;i<top.length;i++)key(top[i],25+cols[i]*(w+gap),353,w,43,true);
            row(new String[]{"a b/c","√","x²","xʸ","log","ln"},411,25,370,45,6,true);
            row(new String[]{"(-)","°′″","hyp","sin","cos","tan"},470,25,370,45,6,true);
            row(new String[]{"RCL","ENG","(",")","S⇔D","M+"},529,25,370,45,6,true);
            numberRows(new int[]{591,657,723,789},false);
        }
    }
    @Override protected void paintComponent(Graphics graphics){
        super.paintComponent(graphics);
        Graphics2D g=(Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        scale=Math.min(getWidth()/(float)FACE_W,getHeight()/(float)FACE_H);
        offsetX=(getWidth()-FACE_W*scale)/2;offsetY=(getHeight()-FACE_H*scale)/2;
        g.translate(offsetX,offsetY);g.scale(scale,scale);
        drawBody(g);drawLCD(g);drawCursorPad(g);
        for(PhysicalKey k:keys)drawKey(g,k);
        g.dispose();
    }
    private static void fill(Graphics2D g,Color color,int x,int y,int w,int h,int r){
        g.setColor(color);g.fillRoundRect(x,y,w,h,r,r);
    }
    private static void stroke(Graphics2D g,Color color,float width){g.setColor(color);g.setStroke(new BasicStroke(width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));}
    private void text(Graphics2D g,String text,int x,int baseline,float size,Color color,boolean bold,boolean centered){
        g.setFont(new Font(Font.SANS_SERIF,bold?Font.BOLD:Font.PLAIN,1).deriveFont(size));
        g.setColor(color);
        int px=centered?x-g.getFontMetrics().stringWidth(text)/2:x;
        g.drawString(text,px,baseline);
    }
    private void lcdText(Graphics2D g,String value,int x,int base,int maxWidth,int fontSize,boolean right){
        lcdText(g,value,x,base,maxWidth,fontSize,right,INK);
    }
    private void lcdText(Graphics2D g,String value,int x,int base,int maxWidth,int fontSize,boolean right,Color ink){
        if(value==null||value.isEmpty())return;
        int size=Math.max(9,(int)(fontSize*typeScale));
        Font f=new Font(Font.MONOSPACED,Font.PLAIN,size);
        g.setFont(f);g.setColor(ink);FontMetrics fm=g.getFontMetrics();
        String render=value;
        if(fm.stringWidth(render)>maxWidth){
            // No truncation of the stored answer: the view is paged elsewhere.
            while(render.codePointCount(0,render.length())>1 &&fm.stringWidth(render)>maxWidth){
                int end=render.offsetByCodePoints(0,render.codePointCount(0,render.length())-1);
                render=render.substring(0,end);
            }
        }
        g.drawString(render,right?x-fm.stringWidth(render):x,base);
    }
    private void drawBody(Graphics2D g){
        boolean cw=model.cwLayout();
        Color shell=cw?SHELL_CW:SHELL_ES;
        fill(g,new Color(8,10,13),3,3,414,869,40);
        // Soft satin housing and inner bevel emulate the full-screen Android APK face.
        g.setPaint(new GradientPaint(10,10,cw?new Color(53,57,62):new Color(137,148,164),
                407,857,cw?new Color(23,25,30):new Color(75,84,101)));
        g.fillRoundRect(9,8,402,858,cw?28:42,cw?28:42);
        stroke(g,cw?new Color(85,90,98):new Color(175,185,195),1.2f);
        g.drawRoundRect(13,12,393,847,cw?27:38,cw?27:38);
        fill(g,cw?new Color(37,41,46):new Color(80,91,108),17,15,386,260,cw?14:20);
        // The header remains part of the calculator, not a desktop toolbar.
        text(g,"ARC",35,43,25,WHITE,true,false);
        text(g,cw?"fx-991CW":"fx-991ES",333,38,14,new Color(222,225,228),true,true);
        text(g,model.enhanced()?"ADVANCED":cw?"CLASSWIZ STYLE":"NATURAL DISPLAY",333,55,10,GOLD,false,true);
        fill(g,cw?new Color(68,46,48):new Color(58,61,73),283,14,96,12,4);
        text(g,"SCIENTIFIC CALCULATOR",210,65,8,new Color(220,222,225),false,true);
        if(cw)text(g,"CLASSWIZ",210,266,10,new Color(225,227,229),true,true);
        else text(g,"REPLAY",216,267,10,new Color(228,232,232),true,true);
        text(g,"ArcMath Studio  •  AST",210,852,8,new Color(184,196,202),false,true);
    }
    private void drawLCD(Graphics2D g){
        boolean cw=model.cwLayout();
        fill(g,new Color(7,11,12),21,71,378,197,10);
        fill(g,new Color(95,111,105),25,75,370,184,5);
        g.setPaint(new GradientPaint(30,78,cw?new Color(225,231,220):new Color(205,220,196),
                   390,255,cw?LCD_CW:LCD_ES));
        g.fillRoundRect(28,78,364,178,3,3);
        stroke(g,new Color(126,147,136),.8f);g.drawRoundRect(29,79,362,176,3,3);
        g.setClip(31,80,357,174);
        if(!model.isPowered()){g.setClip(null);return;}
        String status= model.shift()?"S ":"";
        if(model.alpha())status+="A ";
        if(cw){
            List<String> flags=CwLcdIndicators.visible(model.shift(),true,model.angle().name(),model.format().mode(),false,
                        false,!model.history().isEmpty(),false);
            StringBuilder sb=new StringBuilder();
            for(String item:flags){if(sb.length()>0)sb.append("  ");sb.append(item.equals("MATH_IO")?"√□":item);}
            status=sb.toString();
        }else status+="Math  "+model.angle()+"  "+model.mode();
        lcdText(g,status,37,100,342,13,false);
        stroke(g,new Color(133,151,139),.65f);g.drawLine(36,106,383,106);
        if(graphPreview!=null){drawGraphPreview(g);g.setClip(null);return;}
        if(circleRadians!=null){drawCirclePreview(g);g.setClip(null);return;}
        if(overlayTitle!=null){if(homeGrid)drawHomeGrid(g);else if(esModeGrid)drawEsModeGrid(g);else if(homeInfo)drawHomeInfo(g);else drawOverlay(g);g.setClip(null);return;}
        if(hardwareView!=null){drawHardwareView(g);g.setClip(null);return;}
        if(workspaceTitle!=null){drawWorkspacePreview(g);g.setClip(null);return;}
        String expr=model.input();
        if(expr.isEmpty()&&!model.showingResult()){
            lcdText(g,model.mode(),42,137,320,16,false);
            lcdText(g,"_",42,172,320,19,false);
        }else{
            int max=Math.max(8,(int)(335.0/(12.0*typeScale)));
            int count=expr.codePointCount(0,expr.length());
            String visible=expr;
            if(count>max){visible="◀"+expr.substring(expr.offsetByCodePoints(0,count-max+1));}
            lcdText(g,visible,40,145,339,19,false);
            if(!model.showingResult()){
                lcdText(g,"▏",50,177,330,17,false);
            }else{
                LcdTextViewport.Page page=model.page(20,2);
                lcdText(g,page.lines[0],38,187,346,21,false);
                lcdText(g,page.lines[1],38,213,346,21,false);
                if(page.pages>1)lcdText(g,"◀  result "+(page.index+1)+" / "+page.pages+"  ▶",40,242,329,12,false);
            }
        }
        if(!model.status().isEmpty()){
            // Keep the mode hint at the bottom, independent of permanent LCD flags.
            lcdText(g,model.mode(),377,243,135,11,true);
        }
        g.setClip(null);
    }

    /** Single LCD viewport for all device-style mode controllers. No side editor. */
    private void drawHardwareView(Graphics2D g){
        HardwareModeSession.View v=hardwareView;
        if(v.grid!=null){drawAndroidStyleGrid(g,v);return;}
        if(v.menu){drawAndroidStyleMenu(g,v);return;}
        if(v.statisticsResults){drawAndroidStyleStatsResults(g,v);return;}
        lcdText(g,v.title,38,122,342,15,false);
        stroke(g,new Color(133,151,139),.7f);g.drawLine(36,130,381,130);
        int visible=4;
        if(model.enhanced()&&"Table".equals(model.mode()) && model.enhancedTableVisibleRows()>0)
            visible=model.enhancedTableVisibleRows()+1; // header + configured data rows
        int lineSpace=visible>4?Math.max(9,96/visible):21;
        int fontSize=visible>8?9:visible>4?11:15;
        int start=0;
        if(v.selected>=visible)start=v.selected-visible+1;
        if(v.lines.length-start<visible)start=Math.max(0,v.lines.length-visible);
        for(int i=start;i<Math.min(v.lines.length,start+visible);i++){
            int y=152+(i-start)*lineSpace;
            if(i==v.selected){fill(g,new Color(124,154,137),36,y-lineSpace+4,349,lineSpace,3);}
            String str=v.lines[i];
            if(v.horizontalOffset>0&&str.length()>v.horizontalOffset)str="◀"+str.substring(v.horizontalOffset);
            lcdText(g,str,41,y,340,fontSize,false);
        }
        if(v.lines.length>visible)lcdText(g,"▲ "+(v.selected+1)+"/"+v.lines.length+" ▼",38,247,90,10,false);
        lcdText(g,v.footer,379,250,342,11,true);
    }
    /** Android-style column/cell geometry for Table, STAT, Spreadsheet,
     * Distribution, coefficient editors and Math Box. Data comes directly from
     * the Android's NumberTable, StatisticsTable, CalculatorGrid, etc. */
    private void drawAndroidStyleGrid(Graphics2D g,HardwareModeSession.View view){
        HardwareModeSession.GridData t=view.grid;
        if(t.kind.equals("Ratio")){drawAndroidRatio(g,view);return;}
        if(t.kind.equals("Equation")){drawAndroidEquation(g,view);return;}
        int cols=t.headings.length;
        if(cols==0)return;
        boolean sheet=t.kind.equals("Spreadsheet");
        boolean table=t.kind.equals("Table")||sheet;
        int top=114,left=37,right=384,numW=sheet?23:26;
        int rowCount=t.values.length;
        int rowH=Math.min(19,Math.max(8,78/Math.max(1,rowCount)));
        int headerH=18,cellW=(right-left-numW)/cols;
        int gridRight=left+numW+cellW*cols;
        // Android model screens reserve the last LCD line for full selected value.
        lcdText(g,view.title,38,123,340,13,false);
        int yTop=129;
        fill(g,new Color(177,194,176),left,yTop,gridRight-left,headerH,0);
        if(sheet&&t.selectedColumn>=t.firstColumn&&t.selectedColumn<t.firstColumn+cols){
            fill(g,new Color(51,68,56),left+numW+(t.selectedColumn-t.firstColumn)*cellW+1,
                yTop+1,cellW-2,headerH-2,0);
        }
        for(int col=0;col<cols;col++){
            boolean chosen=sheet&&t.selectedColumn==t.firstColumn+col;
            lcdText(g,t.headings[col],left+numW+col*cellW+5,yTop+14,cellW-8,12,false,
                chosen?WHITE:INK);
        }
        for(int row=0;row<rowCount;row++){
            int actualRow=t.firstRow+row,y=yTop+headerH+row*rowH;
            if(sheet&&actualRow==t.selectedRow)fill(g,new Color(51,68,56),left+1,y+1,numW-2,rowH-2,0);
            lcdText(g,Integer.toString(actualRow+1),left+4,y+rowH-5,numW-6,10,false,
                sheet&&actualRow==t.selectedRow?WHITE:INK);
            for(int col=0;col<cols;col++){
                int x=left+numW+col*cellW;
                boolean selected=actualRow==t.selectedRow&&t.firstColumn+col==t.selectedColumn;
                if(selected)fill(g,new Color(49,66,55),x+1,y+1,cellW-2,rowH-2,0);
                String raw=t.values[row][col]==null?"":t.values[row][col];
                String compact=raw.isEmpty()?"·":LcdTextViewport.compactCell(raw,Math.max(4,cellW/8));
                lcdText(g,compact,x+4,y+rowH-3,cellW-7,rowH<13?9:raw.length()>9?10:12,false,
                    selected?WHITE:INK);
            }
        }
        // Continuous dividers are used by Android CW's NumberTable and Spreadsheet.
        if(table){
            stroke(g,INK,.85f);
            g.drawRect(left,yTop,gridRight-left,headerH+rowCount*rowH);
            for(int c=0;c<=cols;c++){
                int x=left+numW+c*cellW;
                g.drawLine(x,yTop,x,yTop+headerH+rowCount*rowH);
            }
            for(int r=0;r<=rowCount;r++){
                int y=yTop+headerH+r*rowH;
                g.drawLine(left,y,gridRight,y);
            }
        }
        stroke(g,new Color(105,128,112),.65f);g.drawLine(37,235,383,235);
        String detail=t.selectedValue;
        LcdTextViewport.Page page=LcdTextViewport.selectedValuePage(detail,32,Math.max(0,view.horizontalOffset));
        lcdText(g,page.lines[0],374,249,327,12,true);
        if(page.pages>1)lcdText(g,page.hasPrevious?"◀":"",39,248,12,9,false);
        if(page.pages>1)lcdText(g,page.hasNext?"▶":"",369,248,12,9,false);
    }
    /** The CW Ratio editor uses the physical A:B=X:D (or A:B=C:X) line,
     * not a coefficient spreadsheet. The same editable CalculatorGrid owns values. */
    private void drawAndroidRatio(Graphics2D g,HardwareModeSession.View v){
        HardwareModeSession.GridData t=v.grid;
        boolean numerator="D".equals(t.headings[2]);
        lcdText(g,"Ratio",168,137,130,16,false);
        int x0=37,w=347,y=191;
        for(int c=0;c<3;c++){
            float fraction=CwCoefficientScreen.ratioCenter(c,numerator);
            int center=x0+Math.round(fraction*w);
            boolean selected=t.selectedColumn==c;
            if(selected)fill(g,new Color(143,176,150),center-24,y-23,48,29,2);
            String raw=t.values[0][c];
            lcdText(g,raw,center+16,y,39,20,true);
        }
        lcdText(g,":",x0+Math.round(.27f*w),y,18,20,false);
        lcdText(g,"=",x0+Math.round(.50f*w),y,18,20,false);
        lcdText(g,":",x0+Math.round(.74f*w),y,18,20,false);
        lcdText(g,"X",x0+Math.round((numerator?.62f:.85f)*w),y,25,20,false);
        lcdText(g,"EXE next  ◀▶ select coefficient",44,245,330,10,false);
    }
    /** Android CW simultaneous, polynomial, and inequality coefficients are
     * displayed as editable mathematical terms with a visible =0 / sign. */
    private void drawAndroidEquation(Graphics2D g,HardwareModeSession.View v){
        HardwareModeSession.GridData t=v.grid;
        boolean simultaneous=CwCoefficientScreen.simultaneous(t.context);
        boolean inequality=CwCoefficientScreen.inequality(t.context);
        lcdText(g,simultaneous?"Simul Equation":inequality?"Inequality":"Polynomial",44,123,333,14,false);
        int rows=simultaneous?t.values.length:1;
        int cols=t.headings.length;
        int origin=43,width=simultaneous?331:282;
        int cellWidth=width/Math.max(1,cols);
        int step=Math.min(30,Math.max(19,76/Math.max(1,rows)));
        int y0=168;
        String[] symbols={"x","y","z","w"};
        for(int r=0;r<rows;r++)for(int c=0;c<cols;c++){
            int center=origin+Math.round(CwCoefficientScreen.expressionCenter(c,cols)*width);
            int y=y0+r*step;
            boolean selected=t.selectedRow==t.firstRow+r&&t.selectedColumn==t.firstColumn+c;
            if(selected)fill(g,new Color(145,175,151),center-cellWidth/2+1,y-17,cellWidth-2,23,2);
            String raw=t.values[r][c];
            String term;
            if(simultaneous)term=c==cols-1?"="+raw:(c==0?"":"+")+raw+symbols[Math.min(c,3)];
            else{
                int power=cols-1-c;
                term=(c==0?"":"+")+raw+(power==0?"":power==1?"x":"x"+power);
            }
            term=term.replace("+-","−");
            lcdText(g,term,center-cellWidth/2+3,y,cellWidth-5,cols>=5?11:13,false);
        }
        if(!simultaneous){
            String suffix=inequality?CwCoefficientScreen.inequalitySuffix(t.context):"=0";
            lcdText(g,suffix,332,y0,49,15,false);
        }
        lcdText(g,"EXE next / solve  ▲▼◀▶ coefficient",43,249,338,10,false);
    }
    private void drawAndroidStyleMenu(Graphics2D g,HardwareModeSession.View view){
        lcdText(g,view.title,37,122,344,14,false);
        int visible=Math.min(5,view.lines.length),first=0;
        if(view.selected>=visible)first=Math.min(view.selected-visible+1,view.lines.length-visible);
        for(int i=0;i<visible;i++){
            int at=first+i,y=137+i*19;
            if(at==view.selected)fill(g,new Color(145,174,150),37,y-13,346,18,2);
            String label=(model.cwLayout()?"":Integer.toString(at+1)+"  ")+view.lines[at];
            lcdText(g,label,46,y,310,14,false);
            if(at<view.menuChildren.length&&view.menuChildren[at])lcdText(g,"›",367,y,15,15,false);
        }
        stroke(g,new Color(118,139,125),.65f);g.drawLine(38,237,383,237);
        lcdText(g,model.cwLayout()?"↑↓ select  EXE/→ enter  ← BACK":"↑↓ select  1–9 direct  AC close",40,251,343,10,false);
    }
    private void drawAndroidStyleStatsResults(Graphics2D g,HardwareModeSession.View view){
        lcdText(g,view.title,38,123,340,15,false);
        int visible=Math.min(5,view.lines.length),first=0;
        if(view.selected>=visible)first=Math.min(view.selected-visible+1,view.lines.length-visible);
        for(int i=0;i<visible;i++){
            int at=first+i,y=143+i*19;
            String line=view.lines[at];int equals=line.indexOf(" = ");
            if(equals<0){lcdText(g,line,39,y,340,13,false);continue;}
            String label=line.substring(0,equals+2),value=line.substring(equals+3);
            lcdText(g,label,43,y,118,13,false);
            lcdText(g,value,378,y,212,13,true);
        }
        if(view.lines.length>visible)lcdText(g,"▲ "+(view.selected+1)+"/"+view.lines.length+" ▼",39,249,130,10,false);
    }
    private void drawWorkspacePreview(Graphics2D g){
        lcdText(g,workspaceTitle,38,130,338,16,false);
        stroke(g,new Color(133,151,139),.7f);g.drawLine(36,139,381,139);
        if(workspaceResult!=null&&!workspaceResult.isEmpty()){
            String[] lines=workspaceResult.split("\\R",-1);
            for(int i=0;i<Math.min(3,lines.length);i++){
                lcdText(g,lines[i],38,164+i*22,341,16,false);
            }
            if(lines.length>3)lcdText(g,"… see complete output in side editor",38,236,338,11,false);
        }
        lcdText(g,"EXE calculate  ·  HOME modes  ·  BACK close",38,249,341,11,false);
    }
    /** CW HOME > SETTINGS is a read-only Get Started page, not Calc Settings. */
    private void drawHomeInfo(Graphics2D g){
        lcdText(g,overlayTitle,39,125,342,15,false);
        stroke(g,new Color(120,146,131),.65f);g.drawLine(38,131,381,131);
        for(int i=0;i<Math.min(overlayItems.length,5);i++){
            lcdText(g,overlayItems[i],39,153+i*19,342,12,false);
        }
        lcdText(g,"BACK / AC close   HOME app grid",39,246,342,10,false);
    }
    /** Exact ES MODE content/order from Android CalculatorSkin.drawEsModeMenu.
     * The ES MODE screen is four rows of two numbered options, NOT a scrolling list.
     * Only physical number keys 1..8 select a mode (handled by SwingLauncher).
     */
    private void drawEsModeGrid(Graphics2D g){
        String[][] modes={{"1:COMP","2:CMPLX"},{"3:STAT","4:BASE-N"},
                         {"5:EQN","6:MATRIX"},{"7:TABLE","8:VECTOR"}};
        for(int row=0;row<4;row++){
            int baseline=126+row*30;
            lcdText(g,modes[row][0],45,baseline,155,16,false);
            lcdText(g,modes[row][1],218,baseline,165,16,false);
        }
    }
    /** CW HOME: Android source's three-column, two-row, paged launcher.
     * It uses the same app order, selection background, vector icon inventory,
     * and wrap navigation as CalculatorSkin.drawHome/drawHomeIcon.
     */
    private void drawHomeGrid(Graphics2D g){
        int page=overlaySelection/6,first=page*6;
        text(g,"HOME   PAGE "+(page+1)+" / 3",210,108,14,INK,true,true);
        for(int i=0;i<6&&first+i<overlayItems.length;i++){
            int row=i/3,col=i%3,idx=first+i;
            int x=39+col*116,y=117+row*64;
            boolean selected=idx==overlaySelection;
            if(selected)fill(g,new Color(39,61,49),x,y,110,60,5);
            Color ink=selected?new Color(242,248,240):INK;
            drawHomeIcon(g,idx,x+55,y+22,ink);
            String caption=overlayItems[idx];
            if(caption.length()>11)caption=caption.substring(0,10)+"…";
            text(g,caption,x+55,y+52,11,ink,selected,true);
        }
        text(g,"▲ ▼ ◀ ▶  •  EXE",210,251,11,INK,true,true);
    }
    private static void homeLine(Graphics2D g,Color ink,float width,float x1,float y1,float x2,float y2){
        stroke(g,ink,width);g.drawLine(Math.round(x1),Math.round(y1),Math.round(x2),Math.round(y2));
    }
    private static void homeOutline(Graphics2D g,Color ink,float x,float y,float w,float h){
        stroke(g,ink,1.4f);g.drawRoundRect(Math.round(x),Math.round(y),Math.round(w),Math.round(h),2,2);
    }
    private static void homeFill(Graphics2D g,Color ink,float x,float y,float w,float h){
        g.setColor(ink);g.fillRoundRect(Math.round(x),Math.round(y),Math.round(w),Math.round(h),1,1);
    }
    private void homeIconText(Graphics2D g,String value,float x,float baseline,int size,Color ink){
        text(g,value,Math.round(x),Math.round(baseline),size,ink,true,true);
    }
    /** Faithful Java2D rendering of Android v4.21.1's 13 vector HOME icons. */
    private void drawHomeIcon(Graphics2D g,int index,float cx,float cy,Color ink){
        float x=cx-18;
        switch(index){
            case 0:
                homeIconText(g,"×",cx-8,cy-4,16,ink);homeIconText(g,"÷",cx+8,cy-4,16,ink);
                homeIconText(g,"+",cx-8,cy+12,17,ink);homeIconText(g,"=",cx+8,cy+12,17,ink);break;
            case 1:
                homeLine(g,ink,1.6f,x+3,cy+12,x+33,cy+12);
                int[] heights={21,15,26,18,12};
                for(int j=0;j<heights.length;j++)homeOutline(g,ink,x+5+j*5.5f,cy+11-heights[j],5.2f,heights[j]);
                break;
            case 2:
                homeLine(g,ink,1.1f,x+2,cy+11,x+34,cy+11);
                for(int j=0;j<24;j++){
                    float a=(j-12)/4.5f,b=(j+1-12)/4.5f;
                    homeLine(g,ink,1.7f,x+2+j*1.33f,cy+10-25f*(float)Math.exp(-a*a*.5f),
                        x+2+(j+1)*1.33f,cy+10-25f*(float)Math.exp(-b*b*.5f));
                }break;
            case 3:
                homeOutline(g,ink,x+1,cy-13,35,26);homeFill(g,ink,x+2,cy-12,33,5);
                for(int j=1;j<4;j++)homeLine(g,ink,1f,x+1+j*8.75f,cy-13,x+1+j*8.75f,cy+13);
                for(int j=1;j<3;j++)homeLine(g,ink,1f,x+1,cy-13+j*8.7f,x+36,cy-13+j*8.7f);
                homeFill(g,ink,x+11,cy-2,6,6);break;
            case 4:
                homeOutline(g,ink,x+4,cy-13,29,26);homeFill(g,ink,x+5,cy-12,27,7);
                homeLine(g,ink,1f,x+18.5f,cy-13,x+18.5f,cy+13);
                homeLine(g,ink,1f,x+4,cy-4,x+33,cy-4);homeLine(g,ink,1f,x+4,cy+4,x+33,cy+4);break;
            case 5:homeIconText(g,"xy=0",cx,cy+6,17,ink);break;
            case 6:homeIconText(g,"xy>0",cx,cy+6,17,ink);break;
            case 7:
                homeOutline(g,ink,x+5,cy-12,29,25);
                homeLine(g,ink,1f,x+19,cy-12,x+19,cy+13);homeIconText(g,"i",x+12,cy+5,16,ink);
                homeLine(g,ink,1.5f,x+22,cy+8,x+31,cy-7);homeLine(g,ink,1f,x+22,cy+8,x+31,cy+8);break;
            case 8:
                homeIconText(g,"2 8",cx-10,cy-1,14,ink);homeIconText(g,"10",cx+6,cy+9,13,ink);
                homeIconText(g,"16",cx+17,cy-5,10,ink);break;
            case 9:
                homeLine(g,ink,1.9f,x+3,cy-13,x+3,cy+13);
                homeLine(g,ink,1.9f,x+3,cy-13,x+9,cy-13);homeLine(g,ink,1.9f,x+3,cy+13,x+9,cy+13);
                homeLine(g,ink,1.9f,x+34,cy-13,x+34,cy+13);
                homeLine(g,ink,1.9f,x+28,cy-13,x+34,cy-13);homeLine(g,ink,1.9f,x+28,cy+13,x+34,cy+13);
                for(int a=0;a<2;a++)for(int b=0;b<3;b++)homeFill(g,ink,x+12+a*8,cy-9+b*8,5,5);break;
            case 10:
                homeLine(g,ink,1.8f,x+7,cy+12,x+7,cy-12);homeLine(g,ink,1.8f,x+7,cy-12,x+3,cy-7);
                homeLine(g,ink,1.8f,x+7,cy-12,x+11,cy-7);homeLine(g,ink,1.8f,x+7,cy+12,x+32,cy+12);
                homeLine(g,ink,1.8f,x+32,cy+12,x+27,cy+8);homeLine(g,ink,1.8f,x+32,cy+12,x+27,cy+16);
                homeLine(g,ink,2.2f,x+7,cy+12,x+29,cy-9);homeLine(g,ink,2.2f,x+29,cy-9,x+21,cy-7);
                homeLine(g,ink,2.2f,x+29,cy-9,x+27,cy-1);break;
            case 11:
                homeOutline(g,ink,x+4,cy-9,11,15);homeOutline(g,ink,x+22,cy-9,11,15);
                homeFill(g,ink,cx-1.5f,cy-5,3,3);homeFill(g,ink,cx-1.5f,cy+1,3,3);break;
            case 12:
                homeOutline(g,ink,x+2,cy-9,17,17);homeFill(g,ink,x+9,cy-2,4,4);
                homeLine(g,ink,1.8f,x+27,cy-13,x+37,cy-3);homeLine(g,ink,1.8f,x+37,cy-3,x+27,cy+7);
                homeLine(g,ink,1.8f,x+27,cy+7,x+17,cy-3);homeLine(g,ink,1.8f,x+17,cy-3,x+27,cy-13);
                homeFill(g,ink,x+25,cy-5,4,4);break;
            default:throw new IllegalArgumentException("HOME icon index: "+index);
        }
    }
    private void drawOverlay(Graphics2D g){
        lcdText(g,overlayTitle,38,126,337,16,false);
        int visible=Math.min(6,overlayItems.length),start=0;
        if(overlaySelection>=visible)start=Math.min(overlaySelection-visible+1,overlayItems.length-visible);
        int line=0;
        for(int i=start;i<overlayItems.length&&line<visible;i++,line++){
            int y=148+line*16;
            if(i==overlaySelection){fill(g,new Color(66,92,77),38,y-13,340,16,2);}
            String label=(model.cwLayout()?"":(i+1)+"  ")+overlayItems[i];
            if(label.length()>48)label=label.substring(0,45)+"…";
            lcdText(g,label,46,y,model.cwLayout()?303:326,13,false);
            if(model.cwLayout()&&i<overlayChildren.length&&overlayChildren[i])
                lcdText(g,"›",369,y,12,15,false);
        }
        lcdText(g,model.cwLayout()?"↑↓ select  EXE/→ enter  ← BACK":"↑↓ select  1–9 direct  AC close",43,250,337,10,false);
    }
    /** Enhanced extras render inside the same calculator LCD, like Android. */
    private void drawGraphPreview(Graphics2D g){
        lcdText(g,"GRAPH  "+graphFormula,38,122,340,13,false);
        GraphMath.Series series=graphPreview;
        final int left=48,top=133,w=319,h=98;
        stroke(g,new Color(121,146,131),.6f);
        if(series.minY<=0&&series.maxY>=0){
            int axis=top+(int)Math.round(h*series.maxY/(series.maxY-series.minY));
            g.drawLine(left,axis,left+w,axis);
        }
        if(series.minX<=0&&series.maxX>=0){
            int axis=left+(int)Math.round(w*(-series.minX)/(series.maxX-series.minX));
            g.drawLine(axis,top,axis,top+h);
        }
        stroke(g,INK,1.35f);
        int lastX=-1,lastY=-1;
        for(int i=0;i<series.x.length;i++){
            double value=series.y[i];
            if(!Double.isFinite(value)){lastX=-1;continue;}
            int x=left+(int)Math.round(w*(series.x[i]-series.minX)/(series.maxX-series.minX));
            int y=top+(int)Math.round(h*(series.maxY-value)/(series.maxY-series.minY));
            if(lastX>=0&&Math.abs(y-lastY)<h*3)g.drawLine(lastX,lastY,x,y);
            lastX=x;lastY=y;
        }
        lcdText(g,"x:[-5,5]   BACK to close",45,249,337,11,false);
    }
    private void drawCirclePreview(Graphics2D g){
        lcdText(g,"UNIT CIRCLE   "+circleCaption,40,121,340,13,false);
        int cx=210,cy=182,r=45;
        stroke(g,INK,.8f);g.drawOval(cx-r,cy-r,2*r,2*r);
        g.drawLine(cx-r-14,cy,cx+r+14,cy);g.drawLine(cx,cy-r-9,cx,cy+r+8);
        int px=cx+(int)Math.round(r*Math.cos(circleRadians));
        int py=cy-(int)Math.round(r*Math.sin(circleRadians));
        stroke(g,INK,2f);g.drawLine(cx,cy,px,py);
        lcdText(g,"cos="+String.format(java.util.Locale.ROOT,"%.4f",Math.cos(circleRadians))+
            "  sin="+String.format(java.util.Locale.ROOT,"%.4f",Math.sin(circleRadians)),40,246,338,12,false);
    }
    private void drawCursorPad(Graphics2D g){
        boolean cw=model.cwLayout();
        fill(g,new Color(18,20,25),151,270,132,94,30);
        fill(g,cw?new Color(71,74,77):new Color(103,111,140),162,279,110,79,32);
        fill(g,cw?new Color(52,55,60):new Color(57,65,97),189,298,54,45,22);
        text(g,cw?"OK":"REPLAY",216,325,cw?11:9,WHITE,true,true);
        text(g,"▲",216,293,16,WHITE,true,true);
        text(g,"▼",216,354,14,WHITE,true,true);
        text(g,"◄",171,325,16,WHITE,true,true);
        text(g,"►",258,325,16,WHITE,true,true);
    }
    private void drawKey(Graphics2D g,PhysicalKey k){
        boolean cw=model.cwLayout();
        Color background,foreground;
        if(cw){
            background=k.action.equals("SHIFT")?new Color(208,176,87):
                k.action.equals("EXE")?new Color(101,110,117):
                k.action.equals("xʸ")?new Color(91,117,127):
                k.action.equals("AC")||k.action.equals("DEL")?new Color(100,109,116):
                new Color(73,77,83);
            foreground=WHITE;
        }else{
            background=k.action.equals("SHIFT")||k.action.equals("ALPHA")||k.action.equals("MODE")||k.action.equals("ON")?new Color(43,50,68):
                k.action.equals("DEL")||k.action.equals("AC")?new Color(157,70,85):
                k.action.equals("=")?new Color(52,65,113):
                k.light?new Color(219,226,226):new Color(54,64,83);
            foreground=k.light?new Color(22,33,39):WHITE;
        }
        fill(g,new Color(14,17,20),k.x,k.y+3,k.w,k.h, cw?Math.min(k.w,k.h):10);
        int radius=cw?Math.min(k.w-2,k.h-2):11;
        fill(g,background,k.x,k.y,k.w,k.h-2,radius);
        // Low-profile keycap highlight matches the Android vector keypad depth.
        stroke(g,new Color(255,255,255,48),.8f);
        g.drawLine(k.x+Math.min(5,k.w/5),k.y+3,k.x+k.w-Math.min(5,k.w/5),k.y+3);
        stroke(g,new Color(245,248,251,60),.7f);
        g.draw(new RoundRectangle2D.Float(k.x+1,k.y+1,k.w-2,k.h-4,radius,radius));
        String main=k.printed;
        float font=main.length()>6?9:main.length()>4?11:main.length()>2?13:17;
        if(k.action.equals("SHIFT")&&!cw)foreground=GOLD;
        if(k.action.equals("ALPHA"))foreground=PINK;
        if(k.action.equals("a b/c"))main="a/b";
        if(k.action.equals("xʸ"))main="xⁿ";
        if(k.action.equals("log□"))main="logₐ";
        text(g,main,k.x+k.w/2,k.y+k.h/2+(int)(font*.35),font,foreground,true,true);
        if(!k.shifted.isEmpty()){
            text(g,k.shifted,k.x+k.w/2,k.y-3,Math.min(11,k.w/(float)Math.max(3,k.shifted.length())*1.85f)*shiftLabelScale,GOLD,true,true);
        }
        if(!k.alpha.isEmpty()){
            text(g,k.alpha,k.x+k.w-7,k.y+k.h-7,10,PINK,true,true);
        }
    }
}
