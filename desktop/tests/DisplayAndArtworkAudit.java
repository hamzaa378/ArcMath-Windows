package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.math.DisplayFormat;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import static com.novacalc.desktop.StudioHardwareUseTest.*;

public final class DisplayAndArtworkAudit {
    interface Check {void run()throws Exception;}
    static int passed; static final List<String> failures=new ArrayList<>();
    static void test(String title,Check check){
        try{check.run();passed++;System.out.println("PASS | "+title);}
        catch(AssertionError|Exception e){failures.add(title+": "+e.getMessage());System.out.println("FAIL | "+title+" | "+e.getMessage());}
    }
    static void demand(boolean condition,String text){if(!condition)throw new AssertionError(text);}
    static void equalsText(String expected,String actual){
        demand(expected.equals(actual),"expected '"+expected+"', got '"+actual+"'");
    }
    static SwingLauncher fresh(CalculatorProfile profile){
        SwingLauncher app=SwingLauncher.offscreen(new DesktopModel());
        size(app,1040,720);select(app,profile);return app;
    }
    static void keys(SwingLauncher app,String... sequence){for(String key:sequence)app.pressKey(key);}
    static void number(SwingLauncher app,String value){for(char digit:value.toCharArray())cap(app,String.valueOf(digit));}
    static void selectMenuRow(SwingLauncher app,int row){app.pressKey("LCD_MENU_PICK:"+row);}
    static void cwFormat(SwingLauncher app,int row){
        cap(app,"FORMAT");selectMenuRow(app,row);
    }
    static void paintNamed(SwingLauncher app,Path shots,String name)throws Exception{if(shots!=null)paint(app,shots,name);}
    static <T> T first(Component root,Class<T> type){
        if(type.isInstance(root))return type.cast(root);
        if(root instanceof Container c)for(Component child:c.getComponents()){
            T hit=first(child,type);if(hit!=null)return hit;
        }
        return null;
    }
    static void business(CommercialDesktopPanel panel,String... commands){
        for(String key:commands)button(panel,"arcmath.business.key."+key,null);
    }
    static boolean hasLabel(Component root,String text){
        if(root instanceof JLabel label&&text.equals(label.getText()))return true;
        if(root instanceof Container c)for(Component child:c.getComponents())if(hasLabel(child,text))return true;
        return false;
    }
    static void checkCapWidth(AbstractButton b){
        int available=b.getWidth()-b.getInsets().left-b.getInsets().right;
        int expected=b.getFontMetrics(b.getFont()).stringWidth(b.getText());
        demand(expected<=available,"label clipped: "+b.getText()+" ("+expected+">"+available+")");
    }
    static void artwork(Path shots)throws Exception{
        for(CalculatorProfile cp:StudioShell.PROFILES){
            test("Artwork "+cp+" • 540×590 and 1100×790, 100%/150% raster",()->{
                SwingLauncher app=fresh(cp);
                for(int[] dimensions:new int[][]{{540,590},{1100,790}}){
                    size(app,dimensions[0],dimensions[1]);
                    Component face=cp.isCommercial()?app.commercialFace():app.physicalFace();
                    demand(face.getWidth()>=180&&face.getHeight()>=300,"face clipped at "+dimensions[0]);
                    if(!cp.isCommercial()){
                        PhysicalFacePanel p=app.physicalFace();var t=p.faceTransform();
                        demand(t.scale()==t.scaleY(),"non-uniform scientific artwork scale");
                        for(var key:p.physicalKeys()){
                            var a=t.componentPoint(key.x,key.y);var b=t.componentPoint(key.x+key.w,key.y+key.h);
                            demand(a.x>=0&&a.y>=0&&b.x<=p.getWidth()&&b.y<=p.getHeight(),"clipped key "+key.action);
                        }
                    }
                    if(cp.isCommercial()){
                        for(String id:new String[]{"AUTO REVIEW","CORRECT","▲","▼","DISP"}){
                            AbstractButton b=find(face,"arcmath.business.key."+id,null);
                            demand(b!=null&&b.getWidth()>0,"missing check/review cap "+id);
                            checkCapWidth(b);
                        }
                    }
                    if(cp==CalculatorProfile.ENHANCED){
                        for(String label:new String[]{"MATRIX","EQUATION","SYMBOLIC","Plot curve"})
                            checkCapWidth(find(app.graphWorkbench(),null,label));
                    }
                    int factor=dimensions[0]==540?150:100;
                    BufferedImage rendered=new BufferedImage(dimensions[0]*factor/100,dimensions[1]*factor/100,BufferedImage.TYPE_INT_RGB);
                    Graphics2D g=rendered.createGraphics();g.scale(factor/100.0,factor/100.0);app.studioRoot().paint(g);g.dispose();
                    int pale=0;
                    for(int y=0;y<rendered.getHeight();y+=3)for(int x=0;x<rendered.getWidth();x+=3){
                        int rgb=rendered.getRGB(x,y);
                        if((rgb>>8&255)>155&&(rgb>>8&255)>(rgb&255)+9)pale++;
                    }
                    demand(pale>180,"LCD surface did not paint");
                    if(shots!=null&&dimensions[0]==540)ImageIO.write(rendered,"png",shots.resolve(cp+"-compact-150.png").toFile());
                }
            });
        }
    }
    static void run(Path shots)throws Exception{
        artwork(shots);
        test("CW exact fraction → Decimal → Standard; Ans not rounded",()->{
            SwingLauncher app=fresh(CalculatorProfile.CW);
            cap(app,"1","÷","8","EXE");equalsText("1/8",app.model().fullResult());
            cwFormat(app,1);equalsText("0.125",app.model().fullResult());
            cwFormat(app,0);equalsText("1/8",app.model().fullResult());
            demand(app.model().answer().re==.125,"Ans changed");
            paintNamed(app,shots,"CW-fraction");
        });
        test("CW exact radical returns after changing to Decimal",()->{
            SwingLauncher app=fresh(CalculatorProfile.CW);
            cap(app,"√","2","EXE");equalsText("√2",app.model().fullResult());
            cwFormat(app,1);equalsText("1.414213562",app.model().fullResult());
            cwFormat(app,0);equalsText("√2",app.model().fullResult());
            paintNamed(app,shots,"CW-radical");
        });
        test("CW FORMAT on replay formats the recalled result, not latest Ans",()->{
            SwingLauncher app=fresh(CalculatorProfile.CW);
            cap(app,"1","÷","8","EXE","AC","7","EXE","UP","UP");
            equalsText("1/8",app.model().fullResult());
            cwFormat(app,1);equalsText("0.125",app.model().fullResult());
            demand(app.model().answer().re==7,"Ans changed");
        });
        test("CW Fix 2 with retained precision",()->{
            SwingLauncher app=fresh(CalculatorProfile.CW);
            cap(app,"SETTINGS");for(int index:new int[]{0,2,0,2})selectMenuRow(app,index);
            keys(app,"BACK","BACK","BACK");cap(app,"2","÷","3","EXE");
            equalsText("0.67",app.model().fullResult());
            demand(Math.abs(app.model().answer().re-2.0/3)<1e-15,"Ans rounded by display setting");
            paintNamed(app,shots,"CW-Fix-2");
        });
        test("CW SCI 4 renders four significant digits",()->{
            SwingLauncher app=fresh(CalculatorProfile.CW);
            cap(app,"SETTINGS");for(int index:new int[]{0,2,1,3})selectMenuRow(app,index);
            keys(app,"BACK","BACK","BACK");number(app,"12345");cap(app,"EXE");
            equalsText("1.235E+04",app.model().fullResult());
            paintNamed(app,shots,"CW-Sci-4");
        });
        test("CW angle setting: sin(30) in degrees",()->{
            SwingLauncher app=fresh(CalculatorProfile.CW);
            cap(app,"sin","3","0","EXE");
            demand(Math.abs(app.model().answer().re-.5)<1e-12,"degree result");
            equalsText("1/2",app.model().fullResult());cwFormat(app,1);equalsText("0.5",app.model().fullResult());
        });
        test("ES physical S⇔D switches fraction and decimal both ways",()->{
            SwingLauncher app=fresh(CalculatorProfile.ES);
            cap(app,"1","÷","8","=");equalsText("1/8",app.model().fullResult());
            cap(app,"S⇔D");equalsText("0.125",app.model().fullResult());paintNamed(app,shots,"ES-decimal");
            cap(app,"S⇔D");equalsText("1/8",app.model().fullResult());
        });
        test("ES SHIFT S⇔D switches mixed and improper without changing Ans",()->{
            SwingLauncher app=fresh(CalculatorProfile.ES);
            cap(app,"7","÷","4","=");equalsText("7/4",app.model().fullResult());
            cap(app,"SHIFT","S⇔D");equalsText("1 3/4",app.model().fullResult());
            cap(app,"SHIFT","S⇔D");equalsText("7/4",app.model().fullResult());
            demand(app.model().answer().re==1.75,"Ans changed");
        });
        test("ES Fix 2 and reciprocal/factorial",()->{
            SwingLauncher app=fresh(CalculatorProfile.ES);
            cap(app,"SHIFT","MODE","6","2","4","x⁻¹","=");equalsText("0.25",app.model().fullResult());
            cap(app,"AC","5","SHIFT","x⁻¹","=");equalsText("120.00",app.model().fullResult());
        });
        for(CalculatorProfile cp:new CalculatorProfile[]{CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D}){
            test(cp+" business separators, 12 digits and overflow",()->{
                SwingLauncher app=fresh(cp);var panel=app.commercialFace();
                panel.setDisplayPreset(false,CommercialCalculator.Grouping.A);
                panel.setDisplayPreset(true,CommercialCalculator.Grouping.INDIAN);
                business(panel,"AC","1","2","3","4","5","6","7",".","8","9","=");
                equalsText("1,234,567.89",panel.lcdText());business(panel,"DISP");equalsText("12,34,567.89",panel.lcdText());
                business(panel,"AC","1","2","3","4","5","6","7","8","9","0","1","2","=");
                demand(panel.lcdText().replaceAll("[^0-9]","").equals("123456789012"),"missing digit: "+panel.lcdText());
                size(app,540,590);paintNamed(app,shots,cp+"-12-digits");
                business(panel,"AC","9","9","9","9","9","9","9","9","9","9","9","9","+","1","=");
                equalsText(cp==CalculatorProfile.DJ_120D?"1.":"E",panel.lcdText());
                demand(panel.calculator().error(),"overflow must keep the E indicator");
            });
        }
        test("DJ selects FIX2 and 5/4 on the face",()->{
            SwingLauncher app=fresh(CalculatorProfile.DJ_120D);var panel=app.commercialFace();
            button(panel,"DJ_ROUND_5/4",null);button(panel,"DJ_DECIMAL_2",null);
            business(panel,"AC","1","÷","8","=");equalsText("0.13",panel.lcdText());
        });
        test("Advanced table suppresses floating-point noise without changing data",()->{
            SwingLauncher app=fresh(CalculatorProfile.ENHANCED);
            cap(app,"AC","0",".","1","+","0",".","2");
            button(app.graphWorkbench(),null,"Plot curve");
            button(app.graphWorkbench(),null,"Graph value table");
            JTable table=first(app.graphWorkbench(),JTable.class);
            demand(table!=null&&table.getRowCount()==11,"table not rendered");
            demand(table.getTableHeader().getParent()!=null,"missing X and f1(x) column headers");
            Object data=table.getValueAt(0,1);
            demand(data instanceof Number&&Math.abs(((Number)data).doubleValue()-.3)<1e-14,"raw sample changed");
            TableCellRenderer renderer=table.getCellRenderer(0,1);
            Component label=table.prepareRenderer(renderer,0,1);
            demand(label instanceof JLabel,"numeric cell did not paint text");
            equalsText("0.3",((JLabel)label).getText());
            paintNamed(app,shots,"Advanced-table");
        });
        test("Advanced derivative and integral outputs remain visible",()->{
            SwingLauncher app=fresh(CalculatorProfile.ENHANCED);
            cap(app,"AC","2");button(app.graphWorkbench(),null,"Plot curve");
            button(app.graphWorkbench(),null,"f1' at trace");
            demand(hasLabel(app.graphWorkbench(),"Derivative: 0"),"derivative message overwritten");
            button(app.graphWorkbench(),null,"∫ f1 range");
            demand(hasLabel(app.graphWorkbench(),"Integral: 40"),"integral message overwritten");
            paintNamed(app,shots,"Advanced-integral");
        });
    }
    public static void main(String[] args)throws Exception{
        System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-art-audit-").toString());
        Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception e){throw new RuntimeException(e);}});
        System.out.println(passed+" passed; "+failures.size()+" failed");
        if(!failures.isEmpty())throw new AssertionError(String.join(" | ",failures));
    }
}
