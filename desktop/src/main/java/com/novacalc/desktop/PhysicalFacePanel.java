package com.novacalc.desktop;
import com.novacalc.app.math.EsScientificToken;
import com.novacalc.app.math.DisplayFormat;

import com.novacalc.app.math.CwCoefficientScreen;
import com.novacalc.app.math.CwLcdIndicators;
import com.novacalc.app.math.GraphMath;
import com.novacalc.app.math.LcdTextViewport;
import com.novacalc.app.math.PhysicalKeyMap;
import com.novacalc.app.math.PhysicalTouchPolicy;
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
    private PhysicalKey pendingKey;
    private boolean studioSkin;
    private String pendingPad;
    void setStudioSkin(boolean enabled){studioSkin=enabled;rebuildKeys();repaint();}
    private float pendingX,pendingY;
    private long pressedAt;
    static final int CW_POWER_HOLD_MS=250;
    private String workspaceTitle;
    private String workspaceResult;
    private String overlayTitle;
    private String[] overlayItems=new String[0];
    private int overlaySelection;
    private boolean[] overlayChildren=new boolean[0];
    private boolean homeGrid;
    private boolean esModeGrid;
    private boolean homeInfo;
    // Recompute from the actual component size for both painting and input.
    // A resize can precede the next paint on Windows/HiDPI displays.
    record FaceTransform(float scale,float scaleY,float offsetX,float offsetY) {
        float logicalX(int x){return (x-offsetX)/scale;}
        float logicalY(int y){return (y-offsetY)/scaleY;}
        java.awt.Point componentPoint(double x,double y){
            return new java.awt.Point((int)Math.round(offsetX+x*scale),(int)Math.round(offsetY+y*scaleY));
        }
    }
    FaceTransform faceTransform(){
        float inset=studioSkin?14:0;
        // Keep text, key caps, the LCD and hit targets on the same square-pixel scale.
        float scale=Math.max(.01f,Math.min((getWidth()-inset)/(float)FACE_W,(getHeight()-inset)/(float)FACE_H));
        return new FaceTransform(scale,scale,(getWidth()-FACE_W*scale)/2,(getHeight()-FACE_H*scale)/2);
    }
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
    private static final Color INK=new Color(28,43,40), WHITE=new Color(241,242,244);
    private static final Color GOLD=new Color(233,195,95),PINK=new Color(233,140,167);

    public PhysicalFacePanel(DesktopModel model,Consumer<String> action){
        this.model=model;this.action=action;
        setOpaque(true);setBackground(StudioTheme.CANVAS);
        setPreferredSize(new Dimension(420,875));
        // A physical keypad click should own subsequent native keyboard input.
        setFocusable(true);
        setRequestFocusEnabled(true);
        setToolTipText("Calculator keypad");
        getAccessibleContext().setAccessibleName("Scientific calculator keypad. Ctrl+K opens the keyboard-accessible key list.");
        rebuildKeys();
        // Windows wheel navigation stands in for Android's vertical LCD swipes.
        // Limit work to visible LCD screens; a wheel over physical keys is inert.
        addMouseWheelListener(e->{
            FaceTransform t=faceTransform();
                float mx=t.logicalX(e.getX()),my=t.logicalY(e.getY());
            if(mx>=27&&mx<=393&&my>=110&&my<=261&&
                (overlayTitle!=null||hardwareView!=null)){
                String direction=e.getWheelRotation()<0?"UP":"DOWN";
                for(int i=0;i<Math.min(6,Math.abs(e.getWheelRotation()));i++)action.accept(direction);
            }
        });
        addMouseListener(new MouseAdapter(){
            @Override public void mousePressed(MouseEvent e){
                if(!javax.swing.SwingUtilities.isLeftMouseButton(e)&&(studioSkin||e.getButton()!=MouseEvent.NOBUTTON))return;
                pendingKey=null;pendingPad=null;
                FaceTransform t=faceTransform();
                float mx=t.logicalX(e.getX()),my=t.logicalY(e.getY());
                if(mx<0||my<0||mx>FACE_W||my>FACE_H)return;
                requestFocusInWindow();
                if(my>=68&&my<=261&&mx>27&&mx<393){
                    // Visual priority matches the Android skin: HOME, nested menus,
                    // device grids and result lists own LCD taps before generic EXE.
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
                    if(esModeGrid){
                        int row=(int)Math.floor((my-107)/30f);
                        if(row>=0&&row<4&&mx>=38&&mx<383)
                            action.accept("LCD_MENU_PICK:"+(2*row+(mx>=208?1:0)));
                        return;
                    }
                    if(overlayTitle!=null&&!homeInfo){
                        int at=physicalCW()?CwLcdPolicy.rowAt((int)mx,(int)my,overlaySelection,overlayItems.length):esPhysicalOverlay()?esNumberedAt(overlayTitle,overlayItems.length,(int)mx,(int)my):LcdTouchMap.menuRow((int)my,overlaySelection,overlayItems.length,false);
                        if(at>=0){action.accept("LCD_MENU_PICK:"+at);return;}
                        // A header/footer tap must not execute a highlighted entry.
                        return;
                    }
                    if(hardwareView!=null){
                        if(physicalCW()&&"base-error".equals(hardwareView.footer)){
                            if(my>=218&&my<248&&mx>=38&&mx<378)action.accept("BACK");
                            return;
                        }
                        if(GraphKeypadEditor.TITLE.equals(hardwareView.title)){
                            int field=((int)my-136)/17;
                            if(my>=136&&field<hardwareView.lines.length)action.accept("GRAPH_FIELD:"+field);
                            return;
                        }
                        if(hardwareView.menu){
                            int at=physicalCW()?(cwDimension(hardwareView.title)?cwDimensionRow((int)mx,(int)my,hardwareView.lines.length):CwLcdPolicy.rowAt((int)mx,(int)my,hardwareView.selected,hardwareView.lines.length)):
                                isEsStatisticsMenu(hardwareView)?LcdTouchMap.esStatisticsMenuRow((int)mx,(int)my,hardwareView.lines.length):
                                    esRegisterMenu(hardwareView)?esRegisterMenuAt(hardwareView,(int)mx,(int)my):
                                    !model.enhanced()?esNumberedAt(hardwareView.title,hardwareView.lines.length,(int)mx,(int)my):LcdTouchMap.menuRow((int)my,hardwareView.selected,hardwareView.lines.length,true);
                            if(at>=0){action.accept("LCD_MENU_PICK:"+at);return;}
                            return;
                        }
                        if(hardwareView.grid!=null){
                            HardwareModeSession.GridData table=hardwareView.grid;
                            if(model.cwLayout()&&"Table".equals(table.kind)){
                                int col=LcdTouchMap.tableHeader((int)mx,(int)my,table,!model.enhanced());
                                if(col>=0){action.accept("TABLE_HEADER:"+col);return;}
                            }
                            if("Ratio".equals(table.kind)){
                                if(my>=160&&my<=208){
                                    int col=com.novacalc.app.math.CwCoefficientScreen.ratioHitValue(
                                        (mx-37)/347f,"D".equals(table.headings[2]));
                                    if(col>=0){action.accept("LCD_GRID_PICK:0:"+col);return;}
                                }
                            }else if("Equation".equals(table.kind)){
                                boolean simult=com.novacalc.app.math.CwCoefficientScreen.simultaneous(table.context);
                                int row=simult?Math.round((my-168)/Math.min(30,Math.max(19,76/Math.max(1,table.values.length)))):0;
                                int width=simult?331:282;
                                if(mx>=43&&mx<43+width&&my>=145&&my<=239&&
                                    row>=0&&row<table.values.length){
                                    int col=com.novacalc.app.math.CwCoefficientScreen.expressionHit((mx-43)/width,
                                        table.headings.length);
                                    action.accept("LCD_GRID_PICK:"+(table.firstRow+row)+":"+(table.firstColumn+col));return;
                                }
                            }else{
                                int[] cell=LcdTouchMap.cell((int)mx,(int)my,table,!model.enhanced());
                                if(cell!=null){
                                    action.accept(("Table".equals(table.kind)?"TABLE_CELL:":"LCD_GRID_PICK:")+
                                        cell[0]+":"+cell[1]);return;
                                }
                            }
                            return;
                        }
                        if(hardwareView.statisticsResults){
                            if(physicalCW()){
                                if(mx>=374)action.accept("PAGE_DOWN");
                                return;
                            }
                            int at=LcdTouchMap.statisticsResultRow((int)my,hardwareView.selected,hardwareView.lines.length);
                            if(at>=0)action.accept("LCD_STAT_RESULT:"+at);
                            else action.accept("STAT_RESULTS_NEXT");
                            return;
                        }
                        // Advanced Studio list taps select the displayed item.
                        if(hardwareView.title.startsWith("ADVANCED")||
                           hardwareView.title.startsWith("ARCMATH ADVANCED")){
                            int at=LcdTouchMap.listRow((int)my,hardwareView.selected,hardwareView.lines.length);
                            if(at>=0){action.accept("LCD_LIST_PICK:"+at);return;}
                            return;
                        }
                    }
                    if(physicalCW()&&model.errorState()!=null){
                        if(my>=218&&my<248&&mx>=38&&mx<378)action.accept("BACK");
                        return;
                    }
                    action.accept("LCD");return;
                }
                // Central REPLAY / cursor pad, same hit box as the Android drawing.
                if(mx>=148&&mx<=280&&my>=270&&my<=365){
                    String dir=studioSkin?studioPadAction(mx,my):padAction(mx,my);
                    if(studioSkin){
                        if(!insideStudioPad(mx,my))return;
                        pendingPad=dir;repaint();
                    }
                    else action.accept(dir);
                    return;
                }
                for(PhysicalKey key:keys)if(key.contains(mx,my)){
                    pendingKey=key;pendingX=mx;pendingY=my;pressedAt=e.getWhen();repaint();return;
                }
                if(!studioSkin&&my<65)action.accept("HEADER");
            }
            @Override public void mouseReleased(MouseEvent e){
                if(!javax.swing.SwingUtilities.isLeftMouseButton(e)&&(studioSkin||e.getButton()!=MouseEvent.NOBUTTON))return;
                PhysicalKey key=pendingKey;pendingKey=null;
                String pad=pendingPad;pendingPad=null;repaint();
                if(key==null&&pad==null)return;
                FaceTransform t=faceTransform();
                float mx=t.logicalX(e.getX()),my=t.logicalY(e.getY());
                if(pad!=null){if(insideStudioPad(mx,my)&&pad.equals(studioPadAction(mx,my)))action.accept(pad);return;}
                String released="";
                for(PhysicalKey other:keys)if(other.contains(mx,my)){released=other.action;break;}
                if(PhysicalTouchPolicy.acceptKey(key.action,released,pendingX,pendingY,mx,my)){
                    if(studioSkin&&physicalCW()&&!model.isPowered()&&"ON".equals(key.action)&&
                            e.getWhen()-pressedAt<CW_POWER_HOLD_MS)return;
                    action.accept(key.action);
                }
            }
        });
    }
    @Override public String getToolTipText(MouseEvent e){
        FaceTransform t=faceTransform();
        float x=t.logicalX(e.getX()),y=t.logicalY(e.getY());
        for(var key:keys)if(key.contains(x,y)){
            String tip=physicalCW()&&"ON".equals(key.action)?"ON: hold briefly when off (or press F5)":key.action;
            if(!key.shifted.isEmpty())tip+="  |  SHIFT: "+key.shifted;
            if(!key.alpha.isEmpty())tip+="  |  ALPHA: "+key.alpha;
            return tip;
        }
        if(studioSkin&&physicalCW()&&x>=341&&x<395&&y>=274&&y<367)
            return y<320?"Page up":"Page down";
        if(insideStudioPad(x,y))return switch(studioPadAction(x,y)){
            case "UP" -> "Previous item or calculation";case "DOWN" -> "Next item or calculation";
            case "LEFT" -> "Move left / edit";case "RIGHT" -> "Move right / edit";default -> "OK / REPLAY";};
        return null;
    }
    private static boolean insideStudioPad(float x,float y){
        double nx=(x-216)/45,ny=(y-317)/47;return nx*nx+ny*ny<=1;
    }
    private static String studioPadAction(float x,float y){
        double nx=(x-216)/22,ny=(y-317)/22;
        if(nx*nx+ny*ny<=1)return "OK";
        double dx=(x-216)/45,dy=(y-317)/47;
        return Math.abs(dx)>Math.abs(dy)?(dx<0?"LEFT":"RIGHT"):(dy<0?"UP":"DOWN");
    }
    private static String padAction(float x,float y){
        if(x<148||x>280||y<270||y>365)return "";
        if(y<299)return "UP";if(y>336)return "DOWN";
        if(x<188)return "LEFT";if(x>239)return "RIGHT";return "OK";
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
        if(studioSkin)printed=switch(id){
            case "SETTINGS" -> "SETTINGS";case "CATALOG" -> "CATALOG";case "VARIABLE" -> "VARIABLE";
            case "BACK" -> "BACK";case "DEL" -> "DEL";case "SHIFT" -> "SHIFT";
            case "PAGE_UP" -> "⇈";case "PAGE_DOWN" -> "⇊";
            case "a b/c" -> "▭/▭";case "(-)" -> "(−)";case "log□" -> "logₐ";
            default -> printed;};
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
            key("SETTINGS",24,326,54,38,false);key("BACK",86,326,50,38,false);
            if(studioSkin&&physicalCW()){
                key("PAGE_UP",341,274,54,45,false);key("PAGE_DOWN",341,320,54,45,false);
            }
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
            String[] top={"CALC","∫",studioSkin?"x⁻¹":"d/dx","log□"};int[] cols={0,1,4,5};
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
        FaceTransform t=faceTransform();
        g.translate(t.offsetX(),t.offsetY());g.scale(t.scale(),t.scaleY());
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
        String render=EsScientificToken.display(value);
        if(fm.stringWidth(render)>maxWidth){
            // The full text remains in the model/result inspector; use a visible
            // overflow glyph rather than displaying a misleading exact-looking value.
            while(render.codePointCount(0,render.length())>1 &&
                fm.stringWidth(render+"…")>maxWidth){
                int end=render.offsetByCodePoints(0,render.codePointCount(0,render.length())-1);
                render=render.substring(0,end);
            }
            if(fm.stringWidth(render+"…")<=maxWidth)render+="…";
        }
        g.drawString(render,right?x-fm.stringWidth(render):x,base);
    }
    private boolean physicalCW(){return model.profile()==DesktopModel.Profile.CW;}
    /** Numeric lines must never use the label ellipsis path. Fit the complete
     * pre-paged line to the viewport, including at enlarged type scale. */
    private void numericLine(Graphics2D g,String value,int x,int baseline,int maxWidth,int fontSize,boolean right){
        if(value==null||value.isEmpty())return;
        value=EsScientificToken.display(value);
        Font f=new Font(Font.MONOSPACED,Font.PLAIN,1).deriveFont(Math.max(9f,fontSize*typeScale));
        float width=g.getFontMetrics(f).stringWidth(value);
        if(width>maxWidth)f=f.deriveFont(f.getSize2D()*maxWidth/(width+2f));
        while(g.getFontMetrics(f).stringWidth(value)>maxWidth&&f.getSize2D()>1f)f=f.deriveFont(f.getSize2D()*.98f);
        g.setFont(f);g.setColor(INK);
        g.drawString(value,right?x-g.getFontMetrics().stringWidth(value):x,baseline);
    }
    private void blankCwCaret(Graphics2D g,int x,int y){stroke(g,INK,1.6f);g.drawLine(x,y,x,y+21);}
    private void drawBody(Graphics2D g){
        boolean cw=model.cwLayout();
        if(studioSkin){
            StudioTheme.body(g,6,5,408,859,29);
            text(g,"ArcMath",31,43,27,WHITE,true,false);
            text(g,model.enhanced()?"ADVANCED  /  CONSOLE":cw?"SCIENTIFIC  /  MENU":"SCIENTIFIC  /  CLASSIC",32,60,10,StudioTheme.MUTED,true,false);
            if(!model.enhanced())StudioTheme.solar(g,286,29,101,24);
            else text(g,"NATURAL DISPLAY",335,46,10,StudioTheme.MUTED,false,true);
            for(int x:new int[]{22,395}){
                fill(g,new Color(114,122,121),x,844,4,5,4);
                stroke(g,new Color(37,42,43),.7f);g.drawLine(x+1,845,x+3,848);
            }
            return;
        }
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
        g.setPaint(new GradientPaint(30,78,studioSkin?new Color(205,219,193):cw?new Color(225,231,220):new Color(205,220,196),
                   390,255,studioSkin?StudioTheme.LCD:cw?LCD_CW:LCD_ES));
        g.fillRoundRect(28,78,364,178,3,3);
        if(!model.enhanced()&&model.cwContrast()!=4){
            int offset=model.cwContrast()-4;
            var glow=g.create();
            glow.setColor(offset>0?new Color(13,33,22,offset*17):new Color(255,255,250,-offset*20));
            glow.fillRoundRect(28,78,364,178,3,3);glow.dispose();
        }
        stroke(g,new Color(126,147,136),.8f);g.drawRoundRect(29,79,362,176,3,3);
        java.awt.Shape previousClip=g.getClip();
        g.clipRect(31,80,357,174);
        if(!model.isPowered()){g.setClip(previousClip);return;}
        String status= model.shift()?"S ":"";
        if(model.alpha())status+="A ";
        if(cw){
            List<String> flags=CwLcdIndicators.visible(model.shift(),model.naturalInput(),model.angle().name(),model.format().mode(),
                        model.engineeringSymbols(),false,model.replayPrevious()||!model.history().isEmpty(),model.replayNext());
            StringBuilder sb=new StringBuilder();
            for(String item:flags){if(sb.length()>0)sb.append("  ");sb.append(item.equals("MATH_IO")?"√□":item);}
            status=sb.toString();
        }else {
            String mode=model.mode();
            boolean linear=java.util.Set.of("STAT","BASE-N","MATRIX","VECTOR").contains(mode);
            status+=(model.variable("m").abs()!=0?"M  ":"")+(model.naturalInput()&&!linear?"Math  ":"")+
                switch(model.angle()){case DEG->"D";case RAD->"R";case GRAD->"G";};
            if(model.format().mode()==DisplayFormat.Mode.FIX)status+="  FIX";
            if(model.format().mode()==DisplayFormat.Mode.SCI)status+="  SCI";
            status+=switch(mode){case "MATRIX"->"  MAT";case "VECTOR"->"  VCT";case "STAT","CMPLX"->"  "+mode;default->"";};
            if(model.replayPrevious())status+="  ▲";if(model.replayNext())status+="  ▼";
        }
        lcdText(g,status,37,100,342,13,false);
        stroke(g,new Color(133,151,139),.65f);g.drawLine(36,106,383,106);
        if(graphPreview!=null){drawGraphPreview(g);g.setClip(previousClip);return;}
        if(circleRadians!=null){drawCirclePreview(g);g.setClip(previousClip);return;}
        if(overlayTitle!=null){if(homeGrid)drawHomeGrid(g);else if(esModeGrid)drawEsModeGrid(g);else if(homeInfo)drawHomeInfo(g);else drawOverlay(g);g.setClip(previousClip);return;}
        if(hardwareView!=null){drawHardwareView(g);g.setClip(previousClip);return;}
        if(workspaceTitle!=null){drawWorkspacePreview(g);g.setClip(previousClip);return;}
        if(!model.enhanced()&&model.errorState()!=null){if(physicalCW())drawCwError(g,model.errorState().label());else drawEsError(g,model.errorState().label());g.setClip(previousClip);return;}
        if(physicalCW()&&!model.naturalInput()&&
                java.util.Set.of("Calculate","Complex").contains(model.mode())){
            drawLinearCalculation(g);g.setClip(previousClip);return;
        }
        String expr=model.lcdInput();
        if(!model.enhanced())expr=expr.replace("*","×").replace("/","÷");
        if(expr.isEmpty()&&!model.showingResult()){
            if(physicalCW())blankCwCaret(g,42,119);
            else{lcdText(g,"▏",42,133,320,19,false);}
        }else{
            int max=Math.max(8,(int)(335.0/(12.0*typeScale)));
            int count=expr.codePointCount(0,expr.length());
            String visible=expr;
            if(count>max){visible="◀"+expr.substring(expr.offsetByCodePoints(0,count-max+1));}
            boolean structured=!model.enhanced()&&model.naturalInput()&&(model.lcdInput().equals(model.input())||EsScientificToken.contains(model.input()))&&drawNaturalInput(g);
            if(!structured){
                if(!model.cwLayout()&&!model.enhanced()&&!model.showingResult())drawLinearDraft(g,134,19);
                else lcdText(g,visible,40,145,339,19,false);
            }
            if(!model.showingResult()){
                if(!structured&&model.cwLayout())lcdText(g,"▏",50,177,330,17,false);
            }else if(!drawNaturalResult(g,model.fullResult())){
                if(physicalCW()){
                    LcdTextViewport.Page page=model.cwResultPage();
                    if(page.lines[1].isEmpty())numericLine(g,page.lines[0],374,231,334,23,true);
                    else{numericLine(g,page.lines[0],374,198,334,21,true);numericLine(g,page.lines[1],374,231,334,21,true);}
                    if(page.pages>1)lcdText(g,(page.hasPrevious?"◀ ":"")+(page.index+1)+"/"+page.pages+(page.hasNext?" ▶":""),40,250,329,11,false);
                }else{
                    LcdTextViewport.Page page=model.page(20,2);
                    if(studioSkin){
                        if(page.lines[1].isEmpty())numericLine(g,lcdNumber(page.lines[0]),374,226,334,26,true);
                        else{numericLine(g,page.lines[0],374,191,334,21,true);numericLine(g,page.lines[1],374,224,334,21,true);}
                    }else{
                        lcdText(g,page.lines[0],38,187,346,21,false);
                        lcdText(g,page.lines[1],38,213,346,21,false);
                    }
                    if(page.pages>1)lcdText(g,"◀  result "+(page.index+1)+" / "+page.pages+"  ▶",40,242,329,12,false);
                }
            }
        }
        if(!physicalCW()&&model.enhanced()&&!model.status().isEmpty()){
            // Keep the mode hint at the bottom, independent of permanent LCD flags.
            lcdText(g,model.mode(),377,243,135,11,true);
        }
        g.setClip(previousClip);
    }

    int linearRowCapacity(){return model.smallLineFont()?6:4;}
    private void drawLinearCalculation(Graphics2D g){
        int rows=linearRowCapacity(),step=rows==6?23:34,size=rows==6?15:20;
        String expression=lcdExpression(model.lcdInput());
        boolean result=model.showingResult();
        boolean empty=expression.isEmpty()&&!result;
        if(empty&&model.previousLinearPairs(1).isEmpty()){blankCwCaret(g,42,119);return;}
        int bottom=244;
        var previous=model.previousLinearPairs((rows-(result?2:1))/2);
        int offset=result?2:1;
        for(var pair:previous){
            numericLine(g,lcdNumber(pair.formattedResult).replace('\n',' '),374,bottom-step*offset,334,size,true);
            numericLine(g,lcdExpression(pair.expression),40,bottom-step*(offset+1),334,size,false);
            offset+=2;
        }
        if(result){
            var page=model.cwResultPage();
            numericLine(g,expression,40,bottom-step,333,size,false);
            String join=model.fullResult().contains("\n")?" ":"";
            numericLine(g,lcdNumber(page.lines[0]+(page.lines[1].isEmpty()?"":join+page.lines[1])),374,bottom,331,size,true);
            if(page.pages>1)
                lcdText(g,(page.hasPrevious?"◀ ":"")+(page.index+1)+"/"+page.pages+(page.hasNext?" ▶":""),40,253,100,9,false);
        }else drawLinearDraft(g,bottom,size);
    }
    private void drawLinearDraft(Graphics2D g,int baseline,int size){
        String raw=EsScientificToken.contains(model.input())?model.input():model.lcdInput();
        int at=Math.max(0,Math.min(raw.length(),model.cursor()));
        if(at>0&&at<raw.length()&&Character.isLowSurrogate(raw.charAt(at)))at--;
        int budget=Math.max(8,(int)(333/(size*.65f*typeScale))-3);
        int leftCount=raw.codePointCount(0,at),rightCount=raw.codePointCount(at,raw.length());
        int start=raw.offsetByCodePoints(at,-Math.min(leftCount,Math.max(budget/2,budget-rightCount)));
        int end=raw.offsetByCodePoints(start,Math.min(budget,raw.codePointCount(start,raw.length())));
        numericLine(g,(start>0?"◀":"")+lcdExpression(raw.substring(start,at))+"│"+
            lcdExpression(raw.substring(at,end))+(end<raw.length()?"▶":""),40,baseline,333,size,false);
    }
    private void drawEsError(Graphics2D g,String label){
        lcdText(g,label,40,138,334,22,false);
        lcdText(g,"[AC] :Cancel",42,204,332,19,false);
        lcdText(g,"[◀][▶]:Goto",42,232,332,19,false);
    }
    private void drawCwError(Graphics2D g,String label){
        lcdText(g,label,40,133,334,22,false);
        stroke(g,INK,2f);int[] xs={210,186,234},ys={150,195,195};g.drawPolygon(xs,ys,3);
        g.drawLine(210,164,210,181);g.fillOval(208,186,4,4);
        fill(g,new Color(49,66,55),38,218,340,30,0);
        lcdText(g,"Back",47,239,320,18,false,WHITE);
    }
    private boolean drawNaturalInput(Graphics2D g){
        try{
            var plan=model.showingResult()?com.novacalc.app.math.NaturalMathLayout.layoutResult(model.input(),22f*typeScale):
                com.novacalc.app.math.NaturalMathLayout.layout(model.input(),model.cursor(),22f*typeScale);
            if(plan.width<=0)return false;
            float scale=Math.min(1f,Math.min(336f/plan.width,57f/Math.max(1,plan.bottom-plan.top)));
            if(scale<.55f)return false;
            Graphics2D c=(Graphics2D)g.create();
            try{c.clipRect(37,112,342,66);c.translate(40,116-plan.top*scale);c.scale(scale,scale);
                c.setColor(INK);
                for(var glyph:plan.glyphs){c.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,1).deriveFont(glyph.size));c.drawString(glyph.text.replace("*","×").replace("/","÷"),glyph.x,glyph.y);}
                stroke(c,INK,1.3f);for(var rule:plan.rules)c.draw(new java.awt.geom.Line2D.Float(rule.x1,rule.y1,rule.x2,rule.y2));
            }finally{c.dispose();}return true;
        }catch(RuntimeException ex){return false;}
    }

    private static String naturalTerm(String value){
        String source=java.util.regex.Pattern.compile("√([0-9]+)").matcher(value.replace('−','-')).replaceAll("sqrt($1)");
        int slash=source.lastIndexOf('/');
        return slash>0?"("+source.substring(0,slash)+")/("+source.substring(slash+1)+")":source;
    }

    /** Android-style structured mathematical output: stacked fractional values and
     * radical/pi glyph rules occupy the same LCD result region. Purely visual;
     * all underlying answer digits remain in the shared math model. */
    private boolean drawNaturalResult(Graphics2D g,String value){
        if(physicalCW()&&value!=null&&value.contains("\n")&&model.mode().equals("Complex")){
            String[] parts=value.split("\n",2);numericLine(g,lcdNumber(parts[0]),374,189,334,22,true);
            numericLine(g,lcdNumber(parts[1]),374,231,334,22,true);return true;
        }
        if(model.engineeringConversion())lcdText(g,"◀▶",383,249,80,11,true);
        if(physicalCW()&&value!=null&&value.matches("[−-]?[0-9][0-9.,]*E[+-]?[0-9]+")){
            int e=value.indexOf('E');String mantissa=value.substring(0,e)+"×10";
            String exponent=value.substring(e+1);
            try{exponent=Integer.toString(Integer.parseInt(exponent));}catch(NumberFormatException ignored){}
            Font main=new Font(Font.MONOSPACED,Font.PLAIN,Math.round(23*typeScale)),small=new Font(Font.MONOSPACED,Font.PLAIN,Math.round(15*typeScale));
            int mw=g.getFontMetrics(main).stringWidth(mantissa),ew=g.getFontMetrics(small).stringWidth(exponent);
            if(mw+ew<=334){g.setFont(main);g.setColor(INK);g.drawString(mantissa,374-mw-ew,231);g.setFont(small);g.drawString(exponent,374-ew,214);return true;}
        }
        if(!model.naturalOutput()||model.linearOutput()||value==null||value.length()>45||
            value.startsWith("ERROR")||value.indexOf('\n')>=0)return false;
        if(value.matches("[−-]?[0-9]+(?: [0-9]+)?/[0-9]+")){
            int slash=value.indexOf('/'),space=value.lastIndexOf(' ',slash);
            String whole=space<0?"":value.substring(0,space);
            String numerator=value.substring(space+1,slash);
            String denominator=value.substring(slash+1);
            if(space<0&&(numerator.startsWith("-")||numerator.startsWith("−"))){
                whole="−";numerator=numerator.substring(1);
            }
            Font small=new Font(Font.SANS_SERIF,Font.PLAIN,Math.round(18*typeScale));
            Font big=new Font(Font.SANS_SERIF,Font.PLAIN,Math.round(23*typeScale));
            FontMetrics metrics=g.getFontMetrics(small);
            int fWidth=Math.max(metrics.stringWidth(numerator),metrics.stringWidth(denominator))+12;
            int wholeWidth=whole.isEmpty()?0:g.getFontMetrics(big).stringWidth(whole)+8;
            if(fWidth+wholeWidth>334){
                float fit=332f/(fWidth+wholeWidth);
                small=small.deriveFont(small.getSize2D()*fit);big=big.deriveFont(big.getSize2D()*fit);
                metrics=g.getFontMetrics(small);
                fWidth=Math.max(metrics.stringWidth(numerator),metrics.stringWidth(denominator))+12;
                wholeWidth=whole.isEmpty()?0:g.getFontMetrics(big).stringWidth(whole)+8;
                if(fWidth+wholeWidth>334)return false;
            }
            int right=370,cx=right-fWidth/2;
            if(!whole.isEmpty())text(g,whole,right-fWidth-wholeWidth,225,big.getSize2D(),INK,false,false);
            text(g,numerator,cx,212,small.getSize2D(),INK,false,true);
            stroke(g,INK,1.6f);g.drawLine(cx-fWidth/2,217,cx+fWidth/2,217);
            text(g,denominator,cx,217+Math.round(small.getSize2D()+2),small.getSize2D(),INK,false,true);
            return true;
        }
        String source;
        var complex=java.util.regex.Pattern.compile("([−-]?[0-9]*(?:√[0-9]+)?(?:/[0-9]+)?) ([+−-]) ([0-9]*(?:√[0-9]+)?(?:/[0-9]+)?)i").matcher(value);
        if(complex.matches()&&(!complex.group(1).isEmpty()||!complex.group(3).isEmpty())&&(value.contains("√")||value.contains("/"))){
            source=naturalTerm(complex.group(1))+complex.group(2).replace('−','-')+naturalTerm(complex.group(3))+"i";
        }else{
            if(!value.matches("[−-]?(?:[0-9]+)?(?:√[0-9]+|π)(?:/[0-9]+)?"))return false;
            source=naturalTerm(value);
        }
        com.novacalc.app.math.NaturalMathLayout.Plan plan;
        try{plan=com.novacalc.app.math.NaturalMathLayout.layoutResult(source,25f*typeScale);}
        catch(RuntimeException ex){return false;}
        if(plan.width<=0)return false;
        float scale=Math.min(1f,Math.min(330f/plan.width,57f/Math.max(1f,plan.bottom-plan.top)));
        if(scale<.6f)return false;
        Graphics2D child=(Graphics2D)g.create();
        try{
            child.clipRect(37,175,342,65);
            child.translate(368-plan.width*scale,228-plan.bottom*scale);
            child.scale(scale,scale);
            for(com.novacalc.app.math.NaturalMathLayout.Glyph glyph:plan.glyphs){
                child.setFont(new Font(Font.SANS_SERIF,Font.BOLD,1).deriveFont(glyph.size));
                child.setColor(INK);child.drawString(glyph.text,glyph.x,glyph.y);
            }
            stroke(child,INK,1.6f);
            for(com.novacalc.app.math.NaturalMathLayout.Rule rule:plan.rules)
                child.draw(new java.awt.geom.Line2D.Float(rule.x1,rule.y1,rule.x2,rule.y2));
        }finally{child.dispose();}
        return true;
    }
    /** Single LCD viewport for all device-style mode controllers. No side editor. */
    private void drawHardwareView(Graphics2D g){
        HardwareModeSession.View v=hardwareView;
        if(v.grid!=null){drawAndroidStyleGrid(g,v);return;}
        if(v.menu){drawAndroidStyleMenu(g,v);return;}
        if(v.statisticsResults){drawAndroidStyleStatsResults(g,v);return;}
        if(!model.cwLayout()&&!model.enhanced()&&java.util.Set.of("CALC","ES • SOLVE","CALC • RESULT","SOLVE • RESULT","Can't Solve").contains(v.title)){drawEsScalarPrompt(g,v);return;}
        if(!model.enhanced()&&v.title.equals("STAT • Calculation")){drawStatisticsCalc(g,v);return;}
        if(!model.enhanced()&&v.resultPage){drawModeAnswer(g,v);return;}
        if(physicalCW()&&v.selected>=0&&v.lines.length>1&&v.lines[v.lines.length-1].replace("[","").replace("]","").equals("Execute")){
            drawParameterSheet(g,v);return;
        }
        if(!model.enhanced()&&v.lines.length==1&&v.selected==0&&
                (v.title.equals("ES • TABLE")||v.title.startsWith("TABLE • x(")||v.title.equals("SOLVER • Equation"))){
            drawModePrompt(g,v);return;
        }
        if(model.cwLayout()&&!model.enhanced()&&v.lines.length==1&&v.selected==0&&
                (v.title.equals("Define f(x)")||v.title.equals("Define g(x)"))){
            drawFunctionDefinition(g,v);return;
        }
        if(physicalCW()&&v.title.startsWith("BASE-N • ")&&!v.menu&&v.lines.length==2){
            String value=v.lines[1];
            lcdText(g,com.novacalc.app.math.BaseNLcdLayout.radixHeading(v.title,true),38,127,342,17,false);
            if("base-error".equals(v.footer)){drawCwError(g,value);return;}
            if("base-idle".equals(v.footer)){
                blankCwCaret(g,42,143);lcdText(g,"Press FORMAT to change format",40,237,340,15,false);return;
            }
            if("base-edit".equals(v.footer)){numericLine(g,v.lines[0].replace("*","×").replace("/","÷")+"│",40,163,340,18,false);return;}
            if(!v.lines[0].isEmpty())numericLine(g,v.lines[0].replace("*","×").replace("/","÷"),40,163,340,18,false);
            if(value.matches("[01]{32}")&&com.novacalc.app.math.BaseNLcdLayout.binaryMode(v.title)){
                String[] rows=com.novacalc.app.math.BaseNLcdLayout.binaryRows(value);
                numericLine(g,rows[0],374,194,334,21,true);numericLine(g,rows[1],374,231,334,21,true);
            }else numericLine(g,value,374,231,334,23,true);
            return;
        }
        if(GraphKeypadEditor.TITLE.equals(v.title)){
            lcdText(g,"GRAPH INPUT",38,122,342,15,false);
            for(int i=0;i<v.lines.length;i++){
                int y=136+17*i;
                if(v.selected==i)fill(g,new Color(123,153,134),36,y,347,17,2);
                lcdText(g,v.lines[i],40,y+13,339,13,false);
            }
            lcdText(g,v.footer,381,252,340,10,true);
            return;
        }
        if(v.title.startsWith("BASE-N • ")&&!v.menu&&v.lines.length==2){
            lcdText(g,v.title,38,122,342,13,false);
            lcdText(g,v.lines[0].replace("D:","d").replace("H:","h").replace("B:","b").replace("O:","o"),40,164,340,20,false);
            lcdText(g,v.lines[1],379,222,340,24,true);
            return;
        }
        if(physicalCW()&&(v.title.equals("MATRIX")||v.title.equals("VECTOR"))&&v.lines.length==2&&v.lines[0].startsWith("Press VARIABLE")){
            blankCwCaret(g,42,122);lcdText(g,"Press TOOLS to define a "+(v.title.equals("MATRIX")?"matrix":"vector"),40,237,340,14,false);return;
        }
        if(!model.enhanced()&&v.lines.length==2&&(v.title.equals("MATRIX")||v.title.equals("VECTOR"))&&v.lines[0].contains("│")){
            numericLine(g,lcdExpression(v.lines[0]),40,131,334,21,false);
            if(!model.cwLayout())numericLine(g,"0",374,246,334,24,true);
            if(!v.footer.isBlank())lcdText(g,v.footer,374,231,334,14,true);
            return;
        }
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
        lcdText(g,v.footer,379,250,v.lines.length>visible?247:342,11,true);
    }
    private static final String SUPER="⁰¹²³⁴⁵⁶⁷⁸⁹";
    private static String lcdNumber(String value){
        if(!value.matches("[−-]?[0-9][0-9.,]*[Ee][+-]?[0-9]+"))return value.replace('-', '−');
        int at=Math.max(value.indexOf('E'),value.indexOf('e'));
        try{
            String exponent=Integer.toString(Integer.parseInt(value.substring(at+1)));
            StringBuilder shown=new StringBuilder(value.substring(0,at).replace('-', '−')).append("×10");
            for(char c:exponent.toCharArray())shown.append(c=='-'?'⁻':SUPER.charAt(c-'0'));
            return shown.toString();
        }catch(NumberFormatException e){return value;}
    }
    private static String lcdExpression(String value){
        return EsScientificToken.display(value).replace("meanX","x̄").replace("meanY","ȳ").replace("sumX2Y","Σx²y")
            .replace("sumXY","Σxy").replace("sumX2","Σx²").replace("sumX3","Σx³").replace("sumX4","Σx⁴")
            .replace("sumX","Σx").replace("sumY2","Σy²").replace("sumY","Σy")
            .replace("sigma2X","σ²x").replace("sigma2Y","σ²y").replace("sigmaX","σx").replace("sigmaY","σy")
            .replace("s2X","s²x").replace("s2Y","s²y").replace("regA","A").replace("regB","B")
            .replace("regC","C").replace("regR","r").replace("ans","Ans")
            .replace("sqrt(","√(").replace("^2","²").replace("^3","³")
            .replace("statt(","t(").replaceAll("(?<=\\d)E(?=[+−-]?\\d|▏)","ᴇ").replace('*','×').replace('/','÷').replace('-','−');
    }
    private void drawParameterSheet(Graphics2D g,HardwareModeSession.View v){
        boolean range=v.title.equals("TABLE • Range");
        lcdText(g,range?"Table Range":v.title,40,124,335,15,false);
        int step=range?29:22;
        int start=range&&v.selected>=3?1:0;
        for(int i=start;i<Math.min(v.lines.length,start+(range?3:5));i++){
            String row=v.lines[i];int split=row.indexOf(": ");
            int y=range?154+(i-start)*step:146+i*step;
            boolean selected=i==v.selected;
            if(split<0){
                if(selected)fill(g,new Color(49,66,55),38,y-18,340,25,0);
                lcdText(g,"▷Execute",43,y,330,17,false,selected?WHITE:INK);
                continue;
            }
            lcdText(g,row.substring(0,split)+(range?" :":""),43,y,108,range?18:14,false);
            if(selected)fill(g,new Color(162,187,166),144,y-16,233,20,1);
            numericLine(g,lcdExpression(row.substring(split+2)),range?149:369,y,218,range?18:16,!range);
        }
        if(v.footer.startsWith("ERROR"))lcdText(g,v.footer,376,252,332,10,true);
    }
    private void drawModePrompt(Graphics2D g,HardwareModeSession.View v){
        String row=v.lines[0];int split=row.indexOf(": ");
        if(row.startsWith("f(X)=")){row="f(x): "+row.substring(5);split=row.indexOf(": ");}
        String label=split<0?v.title:row.substring(0,split);
        String value=split<0?row:row.substring(split+2);
        String prefix=label.equals("f(x)")?(model.cwLayout()?"f(x)=":"f(X)="):label.equals("x value")?"x=":label;
        if(prefix.endsWith("=")){
            int rawCaret=value.indexOf('▏');
            String raw=value.replace("▏","");
            if(!(model.naturalInput()&&drawModeNaturalInput(g,prefix,raw,rawCaret)))
                numericLine(g,prefix+lcdExpression(value),40,151,334,20,false);
        }else{
            lcdText(g,prefix,40,132,336,17,false);
            numericLine(g,lcdExpression(value),374,190,333,23,true);
        }
        if(v.footer.startsWith("ERROR"))lcdText(g,v.footer,376,249,336,11,true);
    }
    private boolean drawModeNaturalInput(Graphics2D g,String prefix,String raw,int caret){
        try{
            var input=FunctionDefinitionLayout.prepare(prefix,raw,Math.max(0,caret));
            var plan=com.novacalc.app.math.NaturalMathLayout.layout(input.source(),input.caret(),24f);
            float factor=Math.min(1f,Math.min(332f/Math.max(1,plan.width),80f/Math.max(1,plan.bottom-plan.top)));
            if(factor<.5f)return false;
            Graphics2D c=(Graphics2D)g.create();
            try{
                c.clipRect(37,111,343,118);c.translate(40,126-plan.top*factor);c.scale(factor,factor);c.setColor(INK);
                for(var glyph:plan.glyphs){c.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,1).deriveFont(glyph.size));c.drawString(glyph.text.replace("*","×"),glyph.x,glyph.y);}
                stroke(c,INK,1.4f);
                for(var rule:plan.rules)c.draw(new java.awt.geom.Line2D.Float(rule.x1,rule.y1,rule.x2,rule.y2));
            }finally{c.dispose();}
            return true;
        }catch(RuntimeException ignored){return false;}
    }
    private void drawStatisticsCalc(Graphics2D g,HardwareModeSession.View v){
        if(physicalCW()&&v.footer.startsWith("stat-idle:")){
            blankCwCaret(g,41,116);
            lcdText(g,"Statistics",374,219,330,21,true);
            lcdText(g,v.footer.substring("stat-idle:".length()),374,245,330,21,true);
            return;
        }
        boolean previous=physicalCW()&&v.lines.length>=4;
        if(previous){
            numericLine(g,lcdExpression(v.lines[2]),40,133,337,19,false);
            numericLine(g,lcdNumber(v.lines[3]),374,159,334,19,true);
        }
        if(v.lines.length>0)numericLine(g,lcdExpression(v.lines[0]),40,previous?189:144,337,20,false);
        if(v.lines.length>1){
            String answer=v.lines[1].startsWith("= ")?v.lines[1].substring(2):v.lines[1];
            if(physicalCW())numericLine(g,lcdNumber(answer),374,previous?216:171,334,20,true);
            else if(!drawNaturalResult(g,answer))numericLine(g,lcdNumber(answer),374,231,334,24,true);
        }
        if(v.footer.startsWith("ERROR"))lcdText(g,v.footer,376,250,338,11,true);
    }
    private void drawModeAnswer(Graphics2D g,HardwareModeSession.View v){
        if(v.lines.length==0)return;
        String last=v.lines[v.lines.length-1];
        int eq=last.indexOf(" = ");
        String label=eq>=0?last.substring(0,eq)+"=":"";
        String value=eq>=0?last.substring(eq+3):last;
        if(v.lines.length>1){
            if(!v.title.startsWith("SOLVER"))lcdText(g,v.lines[0],40,126,334,14,false);
            if(v.title.startsWith("SOLVER")){
                // The root and L−R residual occupy separate rows; neither is footer text.
                String root=v.lines[v.lines.length-2];
                if(v.lines.length>=3)numericLine(g,lcdExpression(v.lines[0]),41,136,330,18,false);
                int first=root.indexOf(" = ");
                if(first>=0){
                    lcdText(g,root.substring(0,first)+"=",41,177,98,17,false);
                    numericLine(g,lcdNumber(root.substring(first+3)),374,177,250,21,true);
                }
                lcdText(g,label.replace('-', '−'),41,201,104,16,false);
                numericLine(g,lcdNumber(value),374,229,285,21,true);
                return;
            }
        }
        if(value.matches("(?i).*(?:error|no solution|infinite solution|no local|no real roots).*")&&label.isEmpty()){
            lcdText(g,value,42,160,330,19,false);
        }else{
            lcdText(g,label.isEmpty()&&(v.title.equals("VctAns")||v.title.equals("AVAILABLE MEMORY"))?v.title:label,41,v.lines.length>1?149:130,330,17,false);
            if(!drawNaturalResult(g,value))numericLine(g,lcdNumber(value),374,231,334,23,true);
        }
        if(v.footer.matches("^[0-9]+ / [2-9][0-9]*.*"))
            lcdText(g,v.footer.substring(0,v.footer.indexOf("  ")),42,252,120,10,false);
    }
    /** Physical CW function registration: equation prefix, natural input and real caret,
     * not the generic desktop parameter-form highlight. */
    private void drawFunctionDefinition(Graphics2D g,HardwareModeSession.View v){
        String raw=v.lines[0];int colon=raw.indexOf(": ");
        raw=colon<0?raw:raw.substring(colon+2);
        int cursor=raw.indexOf('▏');if(cursor<0)cursor=raw.length();
        String expression=raw.replace("▏","");
        String prefix=v.title.equals("Define f(x)")?"f(x)=":"g(x)=";
        if(model.naturalInput()){
            try{
                FunctionDefinitionLayout.Input display=FunctionDefinitionLayout.prepare(prefix,expression,cursor);
                var plan=com.novacalc.app.math.NaturalMathLayout.layout(display.source(),display.caret(),26f);
                float scale=Math.min(1f,Math.min(338f/Math.max(1,plan.width),91f/Math.max(1,plan.bottom-plan.top)));
                if(scale>=.55f){
                    Graphics2D child=(Graphics2D)g.create();
                    try{child.clipRect(37,110,342,125);child.translate(40,116-plan.top*scale);child.scale(scale,scale);child.setColor(INK);
                        for(var glyph:plan.glyphs){child.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,1).deriveFont(glyph.size));child.drawString(glyph.text.replace("*","×"),glyph.x,glyph.y);}
                        stroke(child,INK,1.4f);for(var rule:plan.rules)child.draw(new java.awt.geom.Line2D.Float(rule.x1,rule.y1,rule.x2,rule.y2));
                    }finally{child.dispose();}
                    if(v.footer.startsWith("ERROR"))lcdText(g,v.footer,379,250,342,11,true);
                    return;
                }
            }catch(RuntimeException ignored){/* keep linear editable fallback */}
        }
        lcdText(g,prefix+expression.substring(0,cursor)+"▏"+expression.substring(cursor),40,153,340,21,false);
        if(v.footer.startsWith("ERROR"))lcdText(g,v.footer,379,250,342,11,true);
    }
    /** Android-style column/cell geometry for Table, STAT, Spreadsheet,
     * Distribution, coefficient editors and Math Box. Data comes directly from
     * the Android's NumberTable, StatisticsTable, CalculatorGrid, etc. */
    private void drawAndroidStyleGrid(Graphics2D g,HardwareModeSession.View view){
        HardwareModeSession.GridData t=view.grid;
        if(t.kind.equals("Ratio")){drawAndroidRatio(g,view);return;}
        if(t.kind.equals("Equation")){drawAndroidEquation(g,view);return;}
        if(LcdTouchMap.registerGrid(t,!model.enhanced())){drawPhysicalRegisterGrid(g,view);return;}
        if(LcdTouchMap.compactPhysicalData(t,!model.enhanced())){drawPhysicalDataGrid(g,view);return;}
        int cols=t.headings.length;
        if(cols==0)return;
        boolean sheet=t.kind.equals("Spreadsheet");
        boolean statistics=t.kind.equals("Statistics");
        boolean table=t.kind.equals("Table")||sheet;
        var grid=LcdTouchMap.dataGrid(t,false);
        int left=grid.left(),numW=grid.index();
        int rowCount=t.values.length;
        int rowH=grid.row(),headerH=grid.heading(),cellW=grid.column();
        int gridRight=left+numW+cellW*cols;
        // Android model screens reserve the last LCD line for full selected value.
        lcdText(g,view.title,38,123,340,13,false);
        int yTop=grid.top();
        // Android Statistics has unboxed, unshaded heading columns; unlike
        // Table and Spreadsheet its editor is not a spreadsheet-style grid.
        boolean physicalCwTable=t.kind.equals("Table")&&model.cwLayout()&&!model.enhanced();
        if(!statistics&&!physicalCwTable)fill(g,new Color(177,194,176),left,yTop,gridRight-left,headerH,0);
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
                if(selected)fill(g,statistics?new Color(149,178,157):new Color(49,66,55),
                    x+1,y+1,cellW-2,rowH-2,statistics?2:0);
                String raw=t.values[row][col]==null?"":t.values[row][col];
                String compact=raw.isEmpty()?((!model.enhanced()&&(statistics||t.kind.equals("Table")))?"":"·"):LcdTextViewport.compactCell(raw,Math.max(4,cellW/8));
                boolean numeric=(statistics||table||t.kind.equals("Distribution"))&&!raw.endsWith("│");
                if(numeric)compact=lcdNumber(compact);
                lcdText(g,compact,numeric?x+cellW-4:x+4,y+rowH-3,cellW-8,rowH<13?9:raw.length()>9?10:12,numeric,
                    statistics?INK:selected?WHITE:INK);
            }
        }
        // Continuous dividers are used by Android CW's NumberTable and Spreadsheet.
        if(table){
            stroke(g,INK,.85f);
            if(!physicalCwTable)g.drawRect(left,yTop,gridRight-left,headerH+rowCount*rowH);
            for(int c=0;c<=cols;c++){
                int x=left+numW+c*cellW;
                g.drawLine(x,yTop,x,yTop+headerH+rowCount*rowH);
            }
            if(!physicalCwTable)for(int r=0;r<=rowCount;r++){
                int y=yTop+headerH+r*rowH;
                g.drawLine(left,y,gridRight,y);
            }
        }
        stroke(g,new Color(105,128,112),.65f);
        g.drawLine(37,statistics?237:235,383,statistics?237:235);
        String detail=t.selectedValue;
        if(!physicalCwTable&&"Table".equals(t.kind)&&(detail==null||detail.isEmpty())){
            String heading=t.headings[t.selectedColumn-t.firstColumn];
            detail=t.selectedColumn==0?"Not Defined":heading+": Not Defined";
        }
        if(view.footer.startsWith("ERROR")){
            lcdText(g,view.footer,378,250,337,11,true);
        }else if(physicalCwTable&&detail!=null&&detail.endsWith(":None")){
            lcdText(g,detail,39,249,340,13,false);
        }else if(statistics&&(detail==null||detail.isEmpty())){
            lcdText(g,model.cwLayout()?"EXE: results • TOOLS: edit":"AC: STAT Calc • SHIFT 1: menu",
                379,250,342,10,true);
        }else{
            if(statistics)detail=t.headings[t.selectedColumn-t.firstColumn]+"="+detail;
            LcdTextViewport.Page page=LcdTextViewport.selectedValuePage(detail,32,Math.max(0,view.horizontalOffset));
            numericLine(g,lcdNumber(page.lines[0]),368,249,322,13,true);
            if(page.pages>1)lcdText(g,page.hasPrevious?"◀":"",39,248,12,9,false);
            if(page.pages>1)lcdText(g,page.hasNext?"▶":"",369,248,12,9,false);
        }
    }
    private void drawPhysicalRegisterGrid(Graphics2D g,HardwareModeSession.View v){
        var t=v.grid;
        var grid=LcdTouchMap.registerGridMetrics(t);
        int n=t.headings.length,rows=t.values.length;
        String label=t.context.split(" ")[0];
        if(!physicalCW())label=label.endsWith("Ans")?"Ans":label.substring(label.length()-1);
        lcdText(g,label+(physicalCW()?"=":""),40,122,334,15,false);
        int left=grid.x(0)-5,right=grid.x(n)+2,top=grid.y(0),bottom=grid.y(rows)-2;
        stroke(g,INK,2f);
        g.drawLine(left,top,left,bottom);g.drawLine(left,top,left+6,top);g.drawLine(left,bottom,left+6,bottom);
        g.drawLine(right,top,right,bottom);g.drawLine(right-6,top,right,top);g.drawLine(right-6,bottom,right,bottom);
        for(int r=0;r<rows;r++)for(int c=0;c<n;c++){
            int x=grid.x(c),y=grid.y(r);
            boolean selected=t.selectedRow==t.firstRow+r&&t.selectedColumn==t.firstColumn+c;
            String value=t.values[r][c]==null?"":t.values[r][c];
            boolean editing=selected&&t.selectedValue.endsWith("│");
            if(selected)fill(g,new Color(49,66,55),x+1,y+2,grid.column()-2,grid.row()-4,0);
            if(!editing)lcdText(g,lcdNumber(com.novacalc.app.math.LcdNumericPreview.compactCell(value,8)),
                x+grid.column()-4,y+grid.row()-7,grid.column()-7,16,true,selected?WHITE:INK);
        }
        if(v.footer.startsWith("ERROR")||v.footer.endsWith("ERROR"))
            lcdText(g,v.footer,374,246,334,13,true);
        else if(t.selectedValue.endsWith("│"))numericLine(g,lcdExpression(t.selectedValue),40,246,334,21,false);
        else numericLine(g,lcdNumber(t.selectedValue),374,246,334,22,true);
    }
    /** Both real profiles use vertical rails, not spreadsheet boxes. The
     * rails bound the row gutter and every data column even for empty cells. */
    private void drawPhysicalDataGrid(Graphics2D g,HardwareModeSession.View v){
        var t=v.grid;var grid=LcdTouchMap.dataGrid(t,true);
        int visibleRows=physicalCW()?4:3;
        int lastY=grid.y(visibleRows);
        int count=t.headings.length;
        Color reverse=new Color(49,66,55);
        for(int col=0;col<count;col++){
            int x=grid.x(col);
            String label=t.headings[col];
            if(!physicalCW())label=label.toUpperCase(java.util.Locale.ROOT);
            text(g,label,x+grid.column()/2,grid.y(0)-5,13,INK,false,true);
        }
        boolean editing=t.selectedValue.contains("│");
        for(int i=0;i<t.values.length;i++){
            int row=t.firstRow+i,y=grid.y(i),b=y+grid.row()-5;
            lcdText(g,Integer.toString(row+1),grid.x(0)-4,b,grid.index()-4,12,true);
            for(int c=0;c<count;c++){
                int x=grid.x(c);
                boolean selected=row==t.selectedRow&&t.firstColumn+c==t.selectedColumn;
                if(selected)fill(g,reverse,x+4,y+2,grid.column()-8,grid.row()-5,0);
                String value=t.values[i][c];
                if(value==null||value.contains("│"))value="";
                if(!value.isEmpty()){
                    String display=lcdNumber(com.novacalc.app.math.LcdNumericPreview.compactCell(value,physicalCW()?8:9));
                    lcdText(g,display,x+grid.column()-6,b,grid.column()-12,13,true,selected?WHITE:INK);
                }
            }
        }
        stroke(g,INK,1.65f);
        for(int col=0;col<=count;col++)g.drawLine(grid.x(col),grid.top(),grid.x(col),lastY);
        String val=t.selectedValue;
        if(v.footer.startsWith("ERROR"))lcdText(g,v.footer,374,247,334,11,true);
        else if(editing)numericLine(g,lcdExpression(val),40,246,334,20,false);
        else if(val.endsWith(":None"))lcdText(g,val,40,246,334,18,false);
        else if(!val.isEmpty())numericLine(g,lcdNumber(val),374,247,334,22,true);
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
                term=(c==0?"":"+")+raw+(power==0?"":power==1?"x":"x"+(physicalCW()?"²³⁴".substring(power-2,power-1):Integer.toString(power)));
            }
            term=term.replace("+-","−");
            lcdText(g,term,center-cellWidth/2+3,y,cellWidth-5,cols>=5?11:13,false);
        }
        if(!simultaneous){
            String suffix=inequality?CwCoefficientScreen.inequalitySuffix(t.context):"=0";
            lcdText(g,suffix,332,y0,49,15,false);
        }
        if(!physicalCW())lcdText(g,"EXE next / solve  ▲▼◀▶ coefficient",43,249,338,10,false);
    }
    private static boolean cwDimension(String title){return title.contains("MATRIX SIZE?")||title.contains("Dimension?");}
    private static int cwDimensionRow(int x,int y,int count){
        if(x<38||x>=380||y<132||y>=246)return -1;
        int at=(y-132)/36;return at<count?at:-1;
    }
    private void drawCwMenu(Graphics2D g,String title,String[] items,int selected,boolean[] children){
        // Titles are retained only for parameter/setup screens. Ordinary CW
        // category menus use the available LCD area for four readable rows.
        boolean dimension=title.contains("MATRIX SIZE?")||title.contains("Dimension?");
        if(dimension)lcdText(g,title.contains("MATRIX SIZE?")?"Matrix Size?":"Vector Dimension?",38,124,342,16,false);
        int active=DeviceMenuController.activeCwRadio(model,title);
        int first=CwLcdPolicy.firstRow(selected,items.length);
        int n=Math.min(CwLcdPolicy.MENU_ROWS,items.length);
        for(int row=0;row<n;row++){
            int at=first+row,top=dimension?132+row*36:CwLcdPolicy.MENU_TOP+row*CwLcdPolicy.MENU_STEP;
            boolean on=at==selected;Color ink=on?WHITE:INK;
            if(on)fill(g,new Color(49,66,55),CwLcdPolicy.MENU_LEFT,top,CwLcdPolicy.MENU_RIGHT-CwLcdPolicy.MENU_LEFT,CwLcdPolicy.MENU_STEP,0);
            String label=items[at];
            if(active!=-2){
                stroke(g,ink,1.3f);
                g.drawOval(47,top+9,12,12);
                if(at==active){g.setColor(ink);g.fillOval(50,top+12,7,7);}
            }
            lcdText(g,label,active==-2?46:67,top+20,active==-2?310:289,17,false,ink);
            if(at<children.length&&children[at])lcdText(g,"›",367,top+20,12,17,false,ink);
        }
        if("CW • QR Code".equals(title))lcdText(g,"QR generation not supported",46,239,330,13,false);
        if(items.length>n){int travel=CwLcdPolicy.MENU_ROWS*CwLcdPolicy.MENU_STEP;
            int thumb=Math.max(7,travel*n/items.length);
            fill(g,new Color(105,124,112),382,CwLcdPolicy.MENU_TOP+(travel-thumb)*first/(items.length-n),3,thumb,0);
        }
    }
    private boolean isEsStatisticsMenu(HardwareModeSession.View v){
        return !model.cwLayout()&&v.menu&&(v.title.startsWith("STAT •")||v.title.equals("SHIFT 1 • STAT"));
    }
    private void drawEsStatisticsMenu(Graphics2D g,HardwareModeSession.View v){
        String[] types={"1-VAR","A+BX","_+CX²","ln X","e^X","A·B^X","A·X^B","1/X"};
        boolean models=v.title.equals("STAT • Type");
        for(int i=0;i<Math.min(8,v.lines.length);i++){
            int x=i%2==0?42:213,y=136+31*(i/2);
            String name=models?types[i]:v.lines[i];
            lcdText(g,(i+1)+":"+name,x,y,163,19,false);
        }
    }
    private boolean esRegisterMenu(HardwareModeSession.View v){
        return !model.cwLayout()&&v.menu&&(model.mode().equals("MATRIX")||model.mode().equals("VECTOR"))&&
            (v.title.contains("SIZE")||v.title.contains("SELECT")||v.title.equals("MATRIX")||v.title.equals("VECTOR")||
                v.title.equals("Dim")||v.title.equals("Data"));
    }
    private boolean registerPickTitle(HardwareModeSession.View v){
        return v.title.contains("SIZE")||v.title.contains("SELECT")||v.title.equals("Dim")||v.title.equals("Data");
    }
    private int esRegisterMenuAt(HardwareModeSession.View v,int x,int y){
        int start=registerPickTitle(v)?132:109,step=30,cols=v.lines.length==9?3:2;
        if(x<38||x>=380||y<start)return -1;
        int i=cols*((y-start)/step)+Math.min(cols-1,(x-38)*cols/342);
        return i<v.lines.length?i:-1;
    }
    private void drawEsRegisterMenu(Graphics2D g,HardwareModeSession.View v){
        boolean heading=registerPickTitle(v);
        if(heading){
            String title=v.title.contains("SIZE")?"Dimension?":model.mode().equals("MATRIX")?"Matrix?":"Vector?";
            lcdText(g,title,40,123,334,18,false);
        }
        int step=30,cols=v.lines.length==9?3:2;
        for(int i=0;i<v.lines.length;i++){
            String item=v.lines[i].replace(" dimensions","");
            if(v.title.contains("SELECT"))item=item.split(" ")[0];
            lcdText(g,(i+1)+":"+item,40+(i%cols)*(342/cols),
                (heading?149:127)+step*(i/cols),342/cols-5,18,false);
        }
    }
    private void drawAndroidStyleMenu(Graphics2D g,HardwareModeSession.View view){
        if(isEsStatisticsMenu(view)){drawEsStatisticsMenu(g,view);return;}
        if(esRegisterMenu(view)){drawEsRegisterMenu(g,view);return;}
        if(physicalCW()){drawCwMenu(g,view.title,view.lines,view.selected,view.menuChildren);return;}
        if(!model.enhanced()){drawEsNumbered(g,view.title,view.lines);return;}
        lcdText(g,view.title,37,122,344,14,false);
        // Share the exact viewport with LCD hit-testing. Selected rows are
        // reverse-video, so arrow movement is visible without a mouse.
        int visible=Math.min(5,view.lines.length);
        int first=LcdTouchMap.firstVisible(view.selected,view.lines.length,visible);
        for(int i=0;i<visible;i++){
            int at=first+i,y=137+i*19;
            boolean selected=at==view.selected;
            Color ink=selected?WHITE:INK;
            if(selected)fill(g,new Color(49,66,55),38,y-13,340,18,0);
            String label=(model.cwLayout()?"":Integer.toString(at+1)+"  ")+view.lines[at];
            lcdText(g,label,46,y,310,14,false,ink);
            if(at<view.menuChildren.length&&view.menuChildren[at])lcdText(g,"›",367,y,15,15,false,ink);
        }
        if(view.lines.length>visible){
            int travel=95, thumb=Math.max(7,travel*visible/view.lines.length);
            int top=124+(travel-thumb)*first/Math.max(1,view.lines.length-visible);
            fill(g,new Color(105,124,112),381,top,2,thumb,0);
        }
        stroke(g,new Color(118,139,125),.65f);g.drawLine(38,237,383,237);
        lcdText(g,model.cwLayout()?"↑↓ select  EXE/→ enter  ← BACK":"↑↓ select  1–9 direct  AC close",40,251,343,10,false);
    }
    private void drawAndroidStyleStatsResults(Graphics2D g,HardwareModeSession.View view){
        if(physicalCW()){drawPhysicalStatPage(g,view);return;}
        lcdText(g,view.title.isEmpty()?(view.lines.length>13?"2-Var Results":"1-Var Results"):view.title,38,123,340,15,false);
        // Android paints a scrolling page without a selected-result highlight.
        int visible=Math.min(6,view.lines.length);
        int first=Math.max(0,Math.min(view.selected,Math.max(0,view.lines.length-visible)));
        for(int i=0;i<visible;i++){
            int at=first+i,y=143+i*19;
            String line=view.lines[at];int equals=line.indexOf(" = ");
            if(equals<0){lcdText(g,line,39,y,340,13,false);continue;}
            String label=line.substring(0,equals),value=line.substring(equals+3);
            // Android computes the equals column from the widest result label,
            // with a 21–38% width limit. Preserve readable Q1 / variance labels.
            int labelWidth=112;
            for(String entry:view.lines){
                int split=entry.indexOf(" = ");
                if(split>0)labelWidth=Math.max(labelWidth,Math.min(128,entry.substring(0,split).length()*9+8));
            }
            labelWidth=Math.max(72,Math.min(128,labelWidth));
            lcdText(g,label,43,y,labelWidth,13,false);
            lcdText(g,"=",43+labelWidth+3,y,14,13,false);
            numericLine(g,lcdNumber(value),369,y,302-labelWidth,14,true);
        }
        if(view.lines.length>visible){
            // Android draws a slender proportional scrollbar, not a row counter.
            float trackTop=130f,trackHeight=111f;
            float section=trackHeight*visible/view.lines.length;
            float travel=trackHeight-section;
            int max=Math.max(1,view.lines.length-visible);
            fill(g,new Color(110,124,114),378,
                Math.round(trackTop+travel*first/max),3,Math.max(8,Math.round(section)),1);
        }
    }
    private void drawPhysicalStatPage(Graphics2D g,HardwareModeSession.View view){
        int first=Math.max(0,view.selected);
        boolean regression=!view.title.isEmpty();
        int y=126;
        if(regression){lcdText(g,view.title,101,y,276,17,false);y+=19;}
        for(int at=first;at<Math.min(first+6,view.lines.length);at++,y+=19){
            String line=view.lines[at];
            int split=line.indexOf(" = ");
            if(split<0){lcdText(g,line,102,y,270,14,false);continue;}
            String label=line.substring(0,split),value=line.substring(split+3);
            lcdText(g,label,regression?152:102,y,regression?24:66,15,false);
            numericLine(g,"="+lcdNumber(value),regression?177:174,y,196,16,false);
        }
        int pages=(view.lines.length+5)/6;
        if(pages>1){
            int size=114/pages,top=114+size*(first/6);
            fill(g,INK,378,top,2,size-3,0);
        }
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
        if(!physicalCW())text(g,"HOME   PAGE "+(page+1)+" / 3",210,108,14,INK,true,true);
        for(int i=0;i<6&&first+i<overlayItems.length;i++){
            int row=i/3,col=i%3,idx=first+i;
            int x=39+col*116,y=117+row*64;
            boolean selected=idx==overlaySelection;
            if(selected)fill(g,new Color(39,61,49),x,y,110,60,5);
            Color ink=selected?new Color(242,248,240):INK;
            drawHomeIcon(g,idx,x+55,y+22,ink);
            String caption=overlayItems[idx];
            if(!physicalCW()&&caption.length()>11)caption=caption.substring(0,10)+"…";
            text(g,caption,x+55,y+52,11,ink,selected,true);
        }
        if(!physicalCW())text(g,"▲ ▼ ◀ ▶  •  EXE",210,251,11,INK,true,true);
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
    private boolean esPhysicalOverlay(){
        return !model.cwLayout()&&!model.enhanced()&&(overlayTitle.startsWith("ES • ")||overlayTitle.equals("CMPLX")||overlayTitle.startsWith("STO •")||overlayTitle.startsWith("RCL •"));
    }
    private static boolean esEqn(String title){return title.equals("EQN • TYPE");}
    private static int esColumns(String title){return esEqn(title)?1:2;}
    private static int esNumberedAt(String title,int count,int x,int y){
        if(x<38||x>=380||y<109||y>=249||title.startsWith("STO •")||title.startsWith("RCL •")||title.startsWith("ES • CLR ")||title.equals("ES • FIX")||title.equals("ES • SCI")||title.equals("ES • CONST")||title.equals("ES • CONV")||title.equals("ES • CONTRAST"))return -1;
        int cols=esColumns(title),at=(y-109)/31*cols+(cols==2&&x>=210?1:0);
        return at<count?at:-1;
    }
    private void drawEsNumbered(Graphics2D g,String title,String[] entries){
        if(title.startsWith("STO •")||title.startsWith("RCL •")){
            lcdText(g,title.startsWith("STO")?"STO":"RCL",41,133,330,20,false);
            numericLine(g,lcdExpression(model.lcdInput()),41,178,334,18,false);return;
        }
        if(title.startsWith("ES • CLR ")){
            lcdText(g,title.substring(9)+"?",41,135,334,19,false);
            lcdText(g,"[=] : Yes",41,183,334,19,false);lcdText(g,"[AC] : Cancel",41,225,334,19,false);return;
        }
        if(title.equals("ES • CONST")||title.equals("ES • CONV")){
            lcdText(g,title.substring(5)+" 01~40?",41,133,330,20,false);
            numericLine(g,entries[0]+"▏",42,184,330,21,false);return;
        }
        if(title.equals("ES • FIX")||title.equals("ES • SCI")){
            lcdText(g,title.substring(5).equals("FIX")?"Fix 0~9?":"Sci 0~9?",41,133,330,20,false);return;
        }
        int cols=esColumns(title);
        for(int i=0;i<entries.length&&i<8;i++){
            int x=cols==1?42:i%2==0?42:213,y=133+31*(i/cols);
            lcdText(g,(i+1)+":"+entries[i],x,y,cols==1?333:163,19,false);
        }
        if(title.equals("ES • SHIFT MODE SETUP")||title.equals("ES • BASE"))lcdText(g,"▼",375,113,19,12,true);
        if(title.equals("ES • SETUP PAGE 2")||title.equals("ES • BASE PREFIX"))lcdText(g,"▲",375,113,19,12,true);
    }
    private void drawEsScalarPrompt(Graphics2D g,HardwareModeSession.View v){
        if(v.title.equals("Can't Solve")){
            lcdText(g,"Continue: [=]",42,145,334,19,false);lcdText(g,"Cancel: [AC]",42,196,334,18,false);return;
        }
        if(v.title.endsWith("RESULT")){
            numericLine(g,lcdExpression(v.lines[0]),40,135,334,18,false);
            if(v.title.equals("SOLVE • RESULT")){
                for(int i=1;i<v.lines.length;i++){
                    int cut=v.lines[i].indexOf(" = ");
                    if(cut>=0){lcdText(g,v.lines[i].substring(0,cut)+"=",42,181+43*(i-1),95,19,false);numericLine(g,lcdNumber(v.lines[i].substring(cut+3)),374,181+43*(i-1),225,22,true);}
                }
            }else numericLine(g,lcdNumber(v.lines[1]),374,231,334,24,true);
        }else{
            int cut=v.lines[1].indexOf(" = ");
            if(cut>=0){
                String prompt=v.lines[1].substring(0,cut);
                // The published ES screen presents only the variable prompt
                // at the upper-left and saved/current value at lower-right.
                String caption=prompt.startsWith("Solve for ")||prompt.equals("Expression")||prompt.equals("Execute")?prompt:prompt+"?";
                lcdText(g,caption,41,137,334,22,false);
                numericLine(g,lcdExpression(v.lines[1].substring(cut+3)),374,232,333,23,true);
            }
        }
        if(v.footer.startsWith("ERROR"))lcdText(g,v.footer,375,249,334,11,true);
    }
    private void drawOverlay(Graphics2D g){
        if((physicalCW()&&"CW • Contrast".equals(overlayTitle))||"ES • CONTRAST".equals(overlayTitle)){
            lcdText(g,"Contrast",40,136,337,22,false);
            lcdText(g,"LIGHT    ◀   ▶    DARK",54,175,323,15,false);
            for(int i=0;i<=8;i++){
                int x=56+i*36;stroke(g,INK,1);g.drawRect(x,193,26,19);
                if(i==model.cwContrast())fill(g,INK,x+3,196,21,14,1);
            }
            if(physicalCW())lcdText(g,"OK / BACK",42,241,332,14,false);return;
        }
        if(physicalCW()){drawCwMenu(g,overlayTitle,overlayItems,overlaySelection,overlayChildren);return;}
        if(esPhysicalOverlay()){drawEsNumbered(g,overlayTitle,overlayItems);return;}
        lcdText(g,overlayTitle,38,126,337,16,false);
        int visible=Math.min(6,overlayItems.length),start=0;
        if(overlaySelection>=visible)start=Math.min(overlaySelection-visible+1,overlayItems.length-visible);
        int line=0;
        for(int i=start;i<overlayItems.length&&line<visible;i++,line++){
            int y=148+line*16;
            if(i==overlaySelection){fill(g,new Color(66,92,77),38,y-13,340,16,2);}
            String label=(model.cwLayout()?"":(i+1)+"  ")+overlayItems[i];
            if(label.length()>48)label=label.substring(0,45)+"…";
            lcdText(g,label,46,y,model.cwLayout()?303:326,13,false,i==overlaySelection?WHITE:INK);
            if(model.cwLayout()&&i<overlayChildren.length&&overlayChildren[i])
                lcdText(g,"›",369,y,12,15,false,i==overlaySelection?WHITE:INK);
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
        if(studioSkin){
            g.setPaint(new GradientPaint(216,270,new Color(122,132,132),216,367,new Color(56,65,66)));
            g.setColor(new Color(13,17,18));g.fillOval(170,273,92,92);
            g.setPaint(new GradientPaint(216,270,new Color(122,132,132),216,362,new Color(56,65,66)));
            g.fillOval(170,270,92,92);g.setColor(new Color(152,162,160));g.drawOval(170,270,92,92);
            g.setColor("OK".equals(pendingPad)?new Color(25,31,32):new Color(53,62,63));
            g.fillOval(194,295,44,44);g.setColor(new Color(40,47,48));g.drawOval(194,295,44,44);
            text(g,cw?"OK":"REPLAY",216,321,cw?11:8,"OK".equals(pendingPad)?GOLD:WHITE,true,true);
            text(g,"▴",216,289,12,"UP".equals(pendingPad)?GOLD:WHITE,true,true);
            text(g,"▾",216,350,12,"DOWN".equals(pendingPad)?GOLD:WHITE,true,true);
            text(g,"◂",185,321,12,"LEFT".equals(pendingPad)?GOLD:WHITE,true,true);
            text(g,"▸",247,321,12,"RIGHT".equals(pendingPad)?GOLD:WHITE,true,true);
            return;
        }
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
        StudioTheme.Key kind=switch(k.action){
            case "ON","AC","DEL","EXE","=" -> StudioTheme.Key.ACCENT;
            case "SHIFT" -> StudioTheme.Key.SECONDARY;case "ALPHA" -> StudioTheme.Key.ALPHA;
            default -> k.y>=564?StudioTheme.Key.NUMERIC:StudioTheme.Key.FUNCTION;
        };
        int radius=studioSkin&&physicalCW()&&k.y>=380?Math.min(k.w,k.h)-2:studioSkin?11:10;
        StudioTheme.key(g,k.x,k.y,k.w,k.h,radius,kind,k==pendingKey);
        Color foreground=WHITE;
        String main=k.printed;
        float font=main.length()>6?12:main.length()>4?13:main.length()>2?15:k.y>=564?25:18;
        FontMetrics metrics=g.getFontMetrics(new Font(Font.SANS_SERIF,Font.BOLD,(int)font));
        if(metrics.stringWidth(main)>k.w-8)font*=((k.w-8f)/metrics.stringWidth(main));
        if(k.action.equals("SHIFT")&&!cw)foreground=GOLD;
        if(k.action.equals("ALPHA"))foreground=PINK;
        if(k.action.equals("a b/c")&&!studioSkin)main="a/b";
        if(k.action.equals("xʸ"))main="xʸ";
        if(k.action.equals("log□"))main="logₐ";
        text(g,main,k.x+k.w/2,k.y+k.h/2+(int)(font*.28)+(k==pendingKey?2:0),font,foreground,true,true);
        if(!k.shifted.isEmpty()){
            text(g,k.shifted,k.x+k.w/2,k.y-3,Math.min(11,k.w/(float)Math.max(3,k.shifted.length())*1.85f)*shiftLabelScale,GOLD,true,true);
        }
        if(!k.alpha.isEmpty()){
            text(g,k.alpha,k.x+k.w-7,k.y+k.h-7,10,PINK,true,true);
        }
    }
}
