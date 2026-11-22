package com.novacalc.desktop;

import com.novacalc.app.math.AdvancedMathWorkbench;
import com.novacalc.app.math.Expression;
import java.util.Arrays;

/**
 * In-LCD desktop controller for the *existing Android* AdvancedMathWorkbench.
 * This class owns input/navigation only; computations are delegated unchanged.
 * It is inaccessible from the four physical calculator profiles.
 */
public final class AdvancedWorkbenchWorkflow {
    public enum Stage { GROUPS, OPERATIONS, FIELDS, RESULT, CLOSED }
    private static final String[] GROUP_LABELS={
        "Matrices", "Vectors", "Complex", "Equations", "Statistics", "Probability", "Number systems"};
    private final DesktopModel model;
    private Stage stage=Stage.GROUPS;
    private int groupIndex=0,operationIndex=0,fieldIndex=0,caret=0,resultLine=0;
    private AdvancedMathWorkbench.Operation operation;
    private String[] values=new String[0];
    private String result="",notice="";
    private boolean shift,alpha,overwriting;

    public AdvancedWorkbenchWorkflow(DesktopModel model){
        if(model==null||!model.enhanced())throw new IllegalStateException("ArcMath Advanced only");
        this.model=model;
    }
    public Stage stage(){return stage;}
    public boolean closed(){return stage==Stage.CLOSED;}
    public boolean shifted(){return shift;}
    public AdvancedMathWorkbench.Operation operation(){return operation;}
    public String result(){return result;}
    public String value(int index){return values[index];}
    public String notice(){return notice;}
    public String[] groups(){return GROUP_LABELS.clone();}
    private AdvancedMathWorkbench.Operation[] operations(){
        return AdvancedMathWorkbench.operations(AdvancedMathWorkbench.Group.values()[groupIndex]);
    }
    public void selectGroup(int index){
        if(index<0||index>=GROUP_LABELS.length)throw new IllegalArgumentException("Group index");
        groupIndex=index;operationIndex=0;stage=Stage.OPERATIONS;notice="";
    }
    public void selectOperation(int index){
        AdvancedMathWorkbench.Operation[] choices=operations();
        if(index<0||index>=choices.length)throw new IllegalArgumentException("Operation index");
        operationIndex=index;operation=choices[index];values=operation.defaults.clone();
        fieldIndex=0;caret=values[0].length();stage=Stage.FIELDS;overwriting=true;notice="";
    }
    private void moveField(int delta){
        fieldIndex=Math.max(0,Math.min(values.length-1,fieldIndex+delta));
        caret=values[fieldIndex].length();overwriting=true;
    }
    private void insert(String chars){
        if(chars.isEmpty())return;
        String value=values[fieldIndex];
        if(overwriting){value="";caret=0;overwriting=false;}
        if(value.length()+chars.length()>12000){notice="Input too long";return;}
        values[fieldIndex]=value.substring(0,caret)+chars+value.substring(caret);
        caret+=chars.length();notice="";
    }
    private String keyToken(String key){
        if(shift){shift=false;
            switch(key){
                case "0":return "x";
                case "1":return "y";
                case ".":return ";";
                case "π":return "π";
                default:break;
            }
        }
        if(alpha){alpha=false;if("0".equals(key))return "x";if("1".equals(key))return "y";}
        switch(key){
            case "×":return "*";case "÷":return "/";case "−":case "(-)":return "-";
            case "x²":return "^2";case "xʸ":return "^";case "√":return "sqrt(";
            case "sin":case "cos":case "tan":case "log":case "ln":return key+"(";
            case "π":return "π";case "Ans":return "ans";
            default:return key.length()==1 && "0123456789.,();+-*/^xyeE ".contains(key)?key:null;
        }
    }
    private void execute(){
        try{
            result=AdvancedMathWorkbench.evaluate(operation,values,model.angle(),model.variables());
            stage=Stage.RESULT;resultLine=0;notice="Result from Android AdvancedMathWorkbench";
        }catch(RuntimeException e){
            notice="ERROR: "+(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage());
        }
    }
    public void press(String key){
        if(key==null||closed())return;
        if("SHIFT".equals(key)){shift=!shift;alpha=false;return;}
        if("ALPHA".equals(key)){alpha=!alpha;shift=false;return;}
        if("BACK".equals(key)){
            switch(stage){
                case GROUPS:stage=Stage.CLOSED;break;
                case OPERATIONS:stage=Stage.GROUPS;break;
                case FIELDS:stage=Stage.OPERATIONS;break;
                case RESULT:stage=Stage.FIELDS;break;
                default:break;
            }
            notice="";return;
        }
        if("AC".equals(key)){
            if(stage==Stage.FIELDS){values[fieldIndex]="";caret=0;overwriting=false;}
            else if(stage==Stage.RESULT){stage=Stage.FIELDS;}
            else stage=Stage.CLOSED;
            return;
        }
        if(stage==Stage.GROUPS){
            if("UP".equals(key))groupIndex=Math.max(0,groupIndex-1);
            if("DOWN".equals(key))groupIndex=Math.min(GROUP_LABELS.length-1,groupIndex+1);
            if("EXE".equals(key)||"=".equals(key)||"OK".equals(key))selectGroup(groupIndex);
        }else if(stage==Stage.OPERATIONS){
            if("UP".equals(key))operationIndex=Math.max(0,operationIndex-1);
            if("DOWN".equals(key))operationIndex=Math.min(operations().length-1,operationIndex+1);
            if("EXE".equals(key)||"=".equals(key)||"OK".equals(key))selectOperation(operationIndex);
        }else if(stage==Stage.FIELDS){
            switch(key){
                case "UP":moveField(-1);return;
                case "DOWN":moveField(1);return;
                case "LEFT":caret=Math.max(0,caret-1);overwriting=false;return;
                case "RIGHT":caret=Math.min(values[fieldIndex].length(),caret+1);overwriting=false;return;
                case "DEL":case "BACKSPACE":
                    if(overwriting){values[fieldIndex]="";caret=0;overwriting=false;}
                    else if(caret>0){String x=values[fieldIndex];values[fieldIndex]=x.substring(0,caret-1)+x.substring(caret);caret--;}
                    return;
                case "EXE":case "=":case "OK":
                    if(fieldIndex==values.length-1)execute();else moveField(1);
                    return;
                default:break;
            }
            String token=keyToken(key);if(token!=null)insert(token);
        }else if(stage==Stage.RESULT){
            int max=Math.max(0,result.split("\\n",-1).length-1);
            if("DOWN".equals(key)||"RIGHT".equals(key))resultLine=Math.min(max,resultLine+1);
            if("UP".equals(key)||"LEFT".equals(key))resultLine=Math.max(0,resultLine-1);
            if("EXE".equals(key)||"=".equals(key))stage=Stage.FIELDS;
        }
    }
    public HardwareModeSession.View view(){
        if(stage==Stage.GROUPS)return new HardwareModeSession.View(
            "ARCMATH ADVANCED • WORKBENCH",groups(),groupIndex,0,"▲▼ group  EXE open  BACK exit");
        if(stage==Stage.OPERATIONS){
            AdvancedMathWorkbench.Operation[] ops=operations();String[] labels=new String[ops.length];
            for(int i=0;i<ops.length;i++)labels[i]=ops[i].label;
            return new HardwareModeSession.View("ADVANCED • "+GROUP_LABELS[groupIndex],labels,operationIndex,0,
                "▲▼ operation  EXE edit  BACK groups");
        }
        if(stage==Stage.FIELDS){
            String[] labels=new String[values.length];
            for(int i=0;i<labels.length;i++){
                String value=values[i];if(i==fieldIndex){
                    int cursor=Math.max(0,Math.min(caret,value.length()));
                    value=value.substring(0,cursor)+"▏"+value.substring(cursor);
                }
                labels[i]=operation.prompts[i]+": "+value;
            }
            return new HardwareModeSession.View("ADVANCED • "+operation.label,labels,fieldIndex,0,
                notice.isEmpty()?"Keypad input  ▲▼ field  EXE next/run  SHIFT+. = ;":notice);
        }
        if(stage==Stage.RESULT){
            String[] lines=result.split("\\n",-1);
            return new HardwareModeSession.View("ADVANCED • RESULT",lines,resultLine,0,
                "▲▼ scroll  EXE edit  BACK fields");
        }
        return new HardwareModeSession.View("ARCMATH ADVANCED",new String[]{"Closed"},0,0,"");
    }
}
