package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.util.*;
/** Independent literal and standard-library oracles for HF10; no native input claims. */
public final class HF10ModelRegressionTest {
    static int n;
    static void ok(boolean b,String label){n++;if(!b)throw new AssertionError(label);}
    static void near(double a,double b,String label){ok(Math.abs(a-b)<1e-9,label+": "+a+" != "+b);}
    static DesktopModel cw(){DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);return m;}
    static void keys(AndroidModeFlow f,String... ks){for(String k:ks)f.press(k);}
    static void type(AndroidModeFlow f,String s){for(char c:s.toCharArray())f.press(String.valueOf(c));}
    static void eval(DesktopModel m,String s){m.setInput(s);m.evaluate();}
    static AndroidModeFlow flow(DesktopModel m,String mode){m.selectMode(mode);return new AndroidModeFlow(m);}
    static void base(){
        DesktopModel m=cw();
        for(int value:new int[]{0,1,10,555,-1,-10,Integer.MAX_VALUE,Integer.MIN_VALUE}){
            AndroidModeFlow f=flow(m,"Base-N");ok(f.view().footer.equals("base-idle"),"base idle");
            type(f,Integer.toString(value));ok(f.view().footer.equals("base-edit"),"base edit");keys(f,"EXE");
            ok(f.view().lines[1].equals(Integer.toString(value)),"decimal "+value);
            keys(f,"FORMAT");ok(f.view().lines[1].equals(String.format(Locale.ROOT,"%08X",value)),"hex "+value);
            keys(f,"FORMAT");String bits=String.format("%32s",Integer.toBinaryString(value)).replace(' ','0');
            ok(f.view().lines[1].equals(bits),"binary "+value);
            String[] rows=BaseNLcdLayout.binaryRows(f.view().lines[1]);ok(rows.length==2&&String.join("",rows).replace(" ","").equals(bits),"complete binary rows "+value);
            keys(f,"FORMAT");ok(f.view().lines[1].equals(String.format(Locale.ROOT,"%011o",Integer.toUnsignedLong(value))),"octal "+value);
            keys(f,"FORMAT");ok(f.view().lines[1].equals(Integer.toString(value)),"decimal roundtrip "+value);
        }
        AndroidModeFlow b=flow(m,"Base-N");type(b,"2147483647");keys(b,"EXE","+","1","EXE");
        ok(b.view().footer.equals("base-error")&&b.view().lines[1].equals("Math ERROR"),"overflow error");
        keys(b,"BACK");ok(b.view().footer.equals("base-edit"),"overflow back keeps entry");keys(b,"DEL","0","EXE");ok(b.view().lines[1].equals("2147483647"),"overflow correction");
        keys(b,"FORMAT","FORMAT","2");ok(b.view().footer.equals("base-error"),"invalid digit error");keys(b,"BACK");ok(b.view().lines[1].equals("01111111111111111111111111111111"),"invalid entry preserves result");
        keys(b,"AC");ok(b.view().footer.equals("base-idle"),"AC returns idle");
        m.switchCalculatorProfile(CalculatorProfile.ES);b=flow(m,"BASE-N");type(b,"10");keys(b,"=","log");ok(b.view().lines[1].equals("0000000000001010"),"ES remains 16 bit");ok(!b.view().footer.startsWith("base-"),"ES display policy unchanged");
    }
    static void viewport(){
        DesktopModel m=cw();eval(m,"7");String original="1234567890".repeat(12)+"123456789";m.presentResult(original);
        StringBuilder recovered=new StringBuilder();for(int i=0;i<4;i++){var p=m.cwResultPage();ok(p.index==i&&p.pages==4,"page navigation "+i);recovered.append(String.join("",p.lines));m.stepPage(1);}
        ok(recovered.toString().equals(original),"no missing formatted digits");ok(m.resultPageIndex()==3,"last page clamped");ok(m.answer().re==7,"scroll leaves Ans");
        m.stepPage(-1);ok(m.resultPageIndex()==2,"previous page");
        for(int count:new int[]{1,3,4,5,6,13})for(int selected=0;selected<count;selected++){
            int first=CwLcdPolicy.firstRow(selected,count);ok(first<=selected&&selected<first+4,"selection visible");
            for(int r=0;r<4;r++){int idx=CwLcdPolicy.rowAt(60,CwLcdPolicy.MENU_TOP+r*CwLcdPolicy.MENU_STEP+10,selected,count);ok(idx==(first+r<count?first+r:-1),"exact hit");}
            ok(CwLcdPolicy.rowAt(60,CwLcdPolicy.MENU_TOP-1,selected,count)==-1,"header not clickable");ok(CwLcdPolicy.rowAt(381,160,selected,count)==-1,"scrollbar not row");
        }
    }
    static void errors(){
        DesktopModel m=cw();eval(m,"7");m.storeVariable("A",Complex.real(19));
        for(String recovery:new String[]{"LEFT","RIGHT","BACK","EXE"}){
            eval(m,"14/0*2");var e=m.errorState();ok(e!=null&&e.label().equals("Math ERROR")&&e.parserLocated()&&e.caret()==3,"math span "+recovery);ok(m.answer().re==7&&m.variable("A").re==19,"error memory preserved");
            m.press(recovery);ok(m.errorState()==null&&!m.showingResult()&&m.cursor()==3&&m.input().equals("14/0*2"),"recover "+recovery);m.press("1");m.press("EXE");near(m.answer().re,2.8,"corrected expression");eval(m,"7");
        }
        eval(m,"9/0");ok(m.errorState().caret()==2,"trailing zero caret");m.press("RIGHT");m.press("RIGHT");m.press("DEL");m.press("3");m.press("EXE");near(m.answer().re,3,"historical trailing error replacement route");
        eval(m,"7");eval(m,"2+*3");ok(m.errorState().label().equals("Syntax ERROR")&&m.errorState().parserLocated()&&m.errorState().caret()==2,"interior syntax span");m.press("BACK");m.press("RIGHT");m.press("DEL");m.press("EXE");near(m.answer().re,5,"syntax corrected");
        eval(m,"2+");ok(m.errorState().parserLocated()&&m.errorState().caret()==2,"incomplete expression end");m.press("AC");ok(m.input().isEmpty()&&m.errorState()==null&&m.answer().re==5,"AC preserves answer");
        eval(m,"14/(2-2)*2");ok(m.errorState()!=null&&m.errorState().parserLocated()&&m.errorState().caret()==4,"nested divisor span");m.press("BACK");ok(m.input().equals("14/(2-2)*2")&&m.cursor()==4,"nested structure preserved");
        eval(m,"2+3)");ok(m.errorState()!=null&&m.errorState().label().equals("Syntax ERROR"),"unmatched closing paren");
        eval(m,"2+sqrt(1+*2)*3");ok(m.errorState()!=null&&m.errorState().parserLocated()&&m.errorState().caret()==9,"nested malformed operator span");
        eval(m,"2+sin()");ok(m.errorState()!=null&&m.errorState().label().equals("Syntax ERROR"),"empty nested argument error");
        eval(m,"2+ln(0)*3");ok(m.errorState()!=null,"domain error classified");System.out.println("Domain location parserLocated="+m.errorState().parserLocated()+" caret="+m.errorState().caret());
        eval(m,"2+sin(30");near(m.answer().re,2.5,"virtual closure is valid by existing MathIO semantics");
        ok(m.variable("A").re==19,"variable remains intact");
        m.switchCalculatorProfile(CalculatorProfile.ES);eval(m,"9/0");ok(m.errorState()!=null&&m.errorState().caret()==3,"ES manual error prompt and caret after zero");m.press("RIGHT");ok(m.errorState()==null&&m.cursor()==3,"ES recovers the original editable expression");
        m.switchCalculatorProfile(CalculatorProfile.ENHANCED);eval(m,"9/0");ok(m.errorState()==null,"Advanced does not adopt physical CW error state");
    }
    static void dimensionsAndLegacy(){
        DesktopModel m=cw();AndroidModeFlow f=flow(m,"Matrix");keys(f,"VARIABLE");ok(f.view().lines.length==4,"four matrix registers");keys(f,"EXE");ok(Arrays.equals(f.view().lines,new String[]{"Rows :2","Columns :2","Confirm"}),"default matrix size");ok(f.menuChildren()[0]&&f.menuChildren()[1]&&!f.menuChildren()[2],"matrix submenu indicators");keys(f,"RIGHT");ok(f.view().title.equals("Rows"),"RIGHT enters rows");keys(f,"BACK","DOWN","DOWN","EXE");ok(f.grid().rows==2&&f.grid().columns==2,"matrix confirm 2x2");
        f=flow(m,"Vector");keys(f,"VARIABLE");ok(f.view().lines.length==4,"four vector registers");keys(f,"EXE");ok(f.view().lines[0].equals("Dimensions :2"),"visible 2D default");ok(f.menuChildren()[0]&&!f.menuChildren()[1],"vector dimension submenu indicator");keys(f,"RIGHT");ok(f.view().title.equals("Dimensions"),"RIGHT opens dimension submenu");keys(f,"BACK");keys(f,"DOWN","EXE","1","EXE","0","EXE");ok(Arrays.equals(m.storedVectors.get("VctA"),new double[]{1,0}),"VctA stored");
        keys(f,"BACK","VARIABLE","DOWN","EXE","DOWN","EXE","0","EXE","1","EXE");ok(Arrays.equals(m.storedVectors.get("VctB"),new double[]{0,1}),"VctB stored");
        keys(f,"AC","CATALOG","EXE","MENU_PICK:5","MENU_PICK:2","CATALOG","EXE","MENU_PICK:0");m.press("SHIFT");keys(f,")","CATALOG","EXE","MENU_PICK:1",")","EXE");near(m.answer().re,90,"contextual angle in degrees");
        m.setAngle(Expression.Angle.RAD);keys(f,"AC","CATALOG","EXE","MENU_PICK:5","MENU_PICK:2","CATALOG","EXE","MENU_PICK:0");m.press("SHIFT");keys(f,")","CATALOG","EXE","MENU_PICK:1",")","EXE");near(m.answer().re,Math.PI/2,"contextual angle radians");
        for(int setting:new int[]{0,1,2,3}){
            m.selectInputOutput(setting);f=flow(m,"Inequality");keys(f,"MENU_PICK:0","MENU_PICK:0","1","EXE","0","EXE","(-)","4","EXE","EXE");
            String result=String.join("\n",f.resultPages());ok(result.contains("x<a, b<x"),"interval shape");
            if(setting==0)ok(result.contains("x<-2, 2<x"),"MathI/MathO integer bounds");else ok(result.contains("a=-2")&&result.contains("b=2"),"setting-specific named bounds "+setting+": "+result);
        }
    }
    static void coefficientEditors(){
        DesktopModel m=cw();
        for(String mode:new String[]{"Equation","Inequality"})for(int degree=2;degree<=4;degree++){
            AndroidModeFlow f=flow(m,mode);
            if(mode.equals("Equation"))keys(f,"MENU_PICK:1","MENU_PICK:"+(degree-2));else keys(f,"MENU_PICK:"+(degree-2),"MENU_PICK:0");
            var grid=f.tableView();ok(grid.headings.length==degree+1&&grid.firstColumn==0,"all coefficients visible "+mode+" degree "+degree);
            keys(f,"GRID_PICK:0:"+degree,"9");ok(f.grid().text(0,degree).equals("9"),"last coefficient reachable "+mode+" degree "+degree);
            ok(f.tableView().headings.length==degree+1,"degree remains visible after selection");
        }
    }
    static void table(){
        DesktopModel m=cw();m.defineFunction(true,"x^2+1/2");m.defineFunction(false,"x^2-1/2");AndroidModeFlow f=flow(m,"Table");keys(f,"TOOLS","MENU_PICK:0");
        keys(f,"AC","-","1","EXE","AC","1","EXE","AC",".","5","EXE","EXE");
        ok(f.stage()==AndroidModeFlow.Stage.TABLE,"actual range execute: "+f.stage()+" "+f.notice());NumberTable t=f.numberTable();ok(t.rows()==5,"five rows");
        for(int r=0;r<5;r++){double x=-1+r*.5;near(Double.parseDouble(t.value(r,0)),x,"range x");near(Double.parseDouble(t.value(r,1)),x*x+.5,"range f");near(Double.parseDouble(t.value(r,2)),x*x-.5,"range g");}
        keys(f,"TABLE_CELL:0:0","2","EXE");near(Double.parseDouble(t.value(0,1)),4.5,"x edit recomputes f");near(Double.parseDouble(t.value(0,2)),3.5,"x edit recomputes g");
    }
    public static void main(String[] args){base();viewport();errors();dimensionsAndLegacy();coefficientEditors();table();System.out.println("PASS: "+n+" HF10 independent model and geometry assertions");}
}
