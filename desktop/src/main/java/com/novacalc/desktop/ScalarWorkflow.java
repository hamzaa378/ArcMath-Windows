package com.novacalc.desktop;

import com.novacalc.app.math.Complex;
import com.novacalc.app.math.EquationSolver;
import com.novacalc.app.math.Expression;
import java.util.HashMap;
import java.util.Map;

/** ES physical CALC / SHIFT+CALC SOLVE controller, rendered in the same LCD.
 * Uses Android's original Expression and EquationSolver mathematical engine.
 * No Swing, no new expression parser, and no external dialog required.
 */
final class ScalarWorkflow {
    enum Screen { ENTRY, RESULT, CANT_SOLVE, CLOSED }
    private final DesktopModel model;
    private final boolean solve;
    private Screen screen=Screen.ENTRY;
    private final String[] values;
    private int field,caret;
    private boolean replaceInitial=true;
    private boolean executeSelected;
    private String notice="";
    private String result="";
    private double currentIteration=Double.NaN;
    private int cantSolveChoice;
    ScalarWorkflow(DesktopModel model,boolean solve){
        this.model=model;this.solve=solve;
        if(solve){
            values=new String[]{model.input().isBlank()?"x^2-2":model.input(),"1"};
            field=1;caret=values[1].length();
        }else{
            values=new String[]{model.input().isBlank()?"x^2+1":model.input(),"2"};
            field=0;caret=values[0].length();
        }
    }
    boolean isClosed(){return screen==Screen.CLOSED;}
    Screen screen(){return screen;}
    String expression(){return values[0];}
    String draft(){return values[field];}
    String notice(){return notice;}
    String fullText(){return (solve?"ES SOLVE":"CALC")+"\n"+values[0]+"\nX = "+values[1]+"\n"+result;}
    void press(String key){
        notice="";
        try{action(key);}catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();}
    }
    private void action(String key){
        if("BACK".equals(key)){
            if(screen==Screen.RESULT||screen==Screen.CANT_SOLVE){screen=Screen.ENTRY;executeSelected=false;field=1;caret=values[1].length();}
            else screen=Screen.CLOSED;
            return;
        }
        if("ON".equals(key)){screen=Screen.CLOSED;return;}
        if(screen==Screen.RESULT){
            if("AC".equals(key)){screen=Screen.CLOSED;return;}
            if("EXE".equals(key)||"OK".equals(key)||"=".equals(key)){
                screen=Screen.ENTRY;executeSelected=false;field=solve?1:0;caret=values[field].length();return;
            }
            return;
        }
        if(screen==Screen.CANT_SOLVE){
            if("UP".equals(key)||"DOWN".equals(key))cantSolveChoice=1-cantSolveChoice;
            if("EXE".equals(key)||"OK".equals(key)||"=".equals(key)){
                if(cantSolveChoice==0&&Double.isFinite(currentIteration))runSolve(currentIteration);
                else {screen=Screen.ENTRY;field=1;caret=values[1].length();executeSelected=false;}
            }
            return;
        }
        if(screen!=Screen.ENTRY)return;
        switch(key){
            case "UP":
                if(solve)executeSelected=false;
                else {field=Math.max(0,field-1);caret=values[field].length();}
                return;
            case "DOWN":
                if(solve)executeSelected=true;
                else {field=Math.min(values.length-1,field+1);caret=values[field].length();}
                return;
            case "LEFT":caret=Math.max(0,caret-1);replaceInitial=false;return;
            case "RIGHT":caret=Math.min(values[field].length(),caret+1);replaceInitial=false;return;
            case "AC":values[field]="";caret=0;replaceInitial=false;return;
            case "DEL":
                if(caret>0){values[field]=values[field].substring(0,caret-1)+values[field].substring(caret);caret--;}
                replaceInitial=false;return;
            case "EXE":case "OK":case "=":
                if(!solve&&field==0){field=1;caret=values[1].length();replaceInitial=true;return;}
                if(solve&&!executeSelected){executeSelected=true;return;}
                if(solve){runSolve(Double.NaN);}else runCalc();return;
            default:break;
        }
        String token=token(key);
        if(token==null)return;
        if(replaceInitial&&token.matches("[-+0-9.]+")){
            values[field]="";caret=0;
        }
        replaceInitial=false;
        caret=Math.max(0,Math.min(caret,values[field].length()));
        values[field]=values[field].substring(0,caret)+token+values[field].substring(caret);
        caret+=token.length();
    }
    private String token(String key){
        switch(key){
            case "×":return "*";case "÷":return "/";case "−":case "(-)":return "-";
            case "x²":return "^2";case "xʸ":return "^";
            case "√":return "sqrt(";case "sin":case "cos":case "tan":return key+"(";
            case "ln":return "ln(";case "log":return "log(";
            case "Ans":return "ans";case "π":return "π";
            default:if(key.length()==1&&"0123456789.-+*/^()=xyABCDEF".contains(key))return key;
                return null;
        }
    }
    private double real(String expression){
        Complex c=Expression.eval(expression,model.angle(),model.variables());
        if(!c.finite()||Math.abs(c.im)>1e-10)throw new IllegalArgumentException("Finite real value required");
        return c.re;
    }
    private void runCalc(){
        if(values[0].isBlank())throw new IllegalArgumentException("Expression required");
        double x=real(values[1]);
        Map<String,Complex> vars=new HashMap<>(model.variables());vars.put("x",Complex.real(x));
        Complex output=Expression.eval(values[0],model.angle(),vars);
        if(!output.finite())throw new ArithmeticException("Non-finite CALC result");
        model.acceptModeComplex(output);
        result="Result = "+model.format().complex(output);
        screen=Screen.RESULT;
    }
    private void runSolve(double continuation){
        String equation=values[0].isBlank()?"x^2-2":values[0];
        double start=Double.isFinite(continuation)?continuation:real(values[1]);
        EquationSolver.Result answer=EquationSolver.solve(equation,"x",start,
                                    model.angle(),model.variables(),100);
        if(!answer.converged){
            currentIteration=answer.root;cantSolveChoice=0;screen=Screen.CANT_SOLVE;return;
        }
        currentIteration=Double.NaN;
        model.storeVariable("x",Complex.real(answer.root));
        model.acceptModeScalar(answer.root);
        result="X = "+model.format().format(answer.root)+"\nL-R = "+model.format().format(answer.residual);
        screen=Screen.RESULT;
    }
    HardwareModeSession.View view(){
        String title=solve?"ES • SOLVE":"CALC • substitute X";
        String[] lines;
        int selected=-1;
        String footer="▲▼ choose field   EXE execute   BACK return";
        switch(screen){
            case ENTRY:
                if(solve){
                    lines=new String[]{"Equation  "+values[0],"X = ["+values[1]+"]",executeSelected?"[Execute]":"Execute"};
                    selected=executeSelected?2:1;
                }else{
                    lines=new String[]{"Expression  "+values[0]+(field==0?"▏":""),
                                       "X = "+values[1]+(field==1?"▏":""),"Execute"};
                    selected=field;
                }
                break;
            case CANT_SOLVE:
                title="Can't Solve";
                lines=new String[]{"Continue","Exit"};selected=cantSolveChoice;
                footer="EXE continue or exit";break;
            case RESULT:
                title=solve?"SOLVE • RESULT":"CALC • RESULT";
                lines=result.split("\\n",-1);
                footer="BACK initial value   EXE new calculation";break;
            default:lines=new String[]{""};break;
        }
        if(!notice.isEmpty())footer=notice;
        return new HardwareModeSession.View(title,lines,selected,0,footer);
    }
}
