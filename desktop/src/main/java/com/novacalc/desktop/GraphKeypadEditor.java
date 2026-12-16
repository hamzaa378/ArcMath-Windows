package com.novacalc.desktop;

import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Calculator-key-only editor for the Enhanced graph workspace. The editable
 * expression, range, and table fields live on the physical calculator LCD.
 * This is a presentation/input state machine, NOT a mathematical parser.
 */
public final class GraphKeypadEditor {
    static final String TITLE="ENHANCED • GRAPH INPUT";
    private static final String[] LABELS={"Plot type","f(x) / x(t) / r(θ)","y(t)","From","To","Table rows"};
    private static final String[] KINDS={"y=f(x)","Parametric x(t),y(t)","Polar r(θ)"};
    private final String[] values={KINDS[0],"x^2","sin(t)","-5","5","11"};
    private final Consumer<String> command;
    private final Runnable changed;
    private int active,caret,kind,menuIndex;
    private boolean overwriting=false,menu=false,shift=false,alpha=false;
    private String error="";
    private static final String[] COMMANDS={"Add curve","Set X range","Graph value table",
        "Zoom in","Zoom out","Pan left","Pan right","Trace left","Trace right","Toggle grid"};

    public GraphKeypadEditor(Consumer<String> command,Runnable changed){
        this.command=command;this.changed=changed;active=1;caret=values[active].length();
    }
    public String field(int i){return values[i];}
    public String label(int i){return LABELS[i];}
    public int active(){return active;}
    public int kind(){return kind;}
    public boolean isMenuOpen(){return menu;}
    public boolean isShifted(){return shift;}
    public void selectField(int index){
        if(index<0||index>=values.length)throw new IllegalArgumentException("Graph input index");
        active=index;caret=values[active].length();overwriting=false;error="";menu=false;changed.run();
    }
    void chooseCommand(int index){
        if(!menu||index<0||index>=COMMANDS.length)return;
        menuIndex=index;press("EXE");
    }
    public void setError(String message){error=message==null?"":message;changed.run();}
    private void move(int delta){
        active=Math.max(0,Math.min(values.length-1,active+delta));
        caret=values[active].length();overwriting=false;changed.run();
    }
    private void cycle(int d){
        kind=Math.floorMod(kind+d,KINDS.length);values[0]=KINDS[kind];overwriting=false;changed.run();
    }
    private void insert(String value){
        if(active==0||value==null||value.isEmpty())return;
        if(overwriting){values[active]="";caret=0;overwriting=false;}
        values[active]=values[active].substring(0,caret)+value+values[active].substring(caret);
        caret+=value.length();changed.run();
    }
    public void press(String key){
        if(key==null)return;
        if("SHIFT".equals(key)){shift=!shift;alpha=false;changed.run();return;}
        if("ALPHA".equals(key)){alpha=!alpha;shift=false;changed.run();return;}
        if(menu){
            if("UP".equals(key)){menuIndex=Math.max(0,menuIndex-1);}
            else if("DOWN".equals(key)){menuIndex=Math.min(COMMANDS.length-1,menuIndex+1);}
            else if("TOOLS".equals(key)||"BACK".equals(key)||"AC".equals(key)){menu=false;}
            else if("EXE".equals(key)||"=".equals(key)||"OK".equals(key)){
                String action=COMMANDS[menuIndex];menu=false;command.accept(action);
            }
            changed.run();return;
        }
        if("TOOLS".equals(key)){menuIndex=0;menu=true;changed.run();return;}
        if("UP".equals(key)){move(-1);return;}
        if("DOWN".equals(key)){move(1);return;}
        if("EXE".equals(key)||"=".equals(key)||"OK".equals(key)){
            if(active==values.length-1)command.accept("Add curve");else move(1);
            changed.run();return;
        }
        if(active==0){
            if("LEFT".equals(key))cycle(-1);
            else if("RIGHT".equals(key))cycle(1);
            return;
        }
        if("LEFT".equals(key)){caret=Math.max(0,caret-1);overwriting=false;changed.run();return;}
        if("RIGHT".equals(key)){caret=Math.min(values[active].length(),caret+1);overwriting=false;changed.run();return;}
        if("AC".equals(key)){values[active]="";caret=0;overwriting=false;changed.run();return;}
        if("DEL".equals(key)){
            if(caret>0){values[active]=values[active].substring(0,caret-1)+values[active].substring(caret);caret--;}
            overwriting=false;changed.run();return;
        }
        String t=token(key);
        if(t!=null)insert(t);
    }
    private String token(String key){
        if(shift){shift=false;
            if("0".equals(key))return "x";
            if("1".equals(key))return "t";
            if("π".equals(key))return "π";
        }
        if(alpha){alpha=false;
            if("0".equals(key))return "x";
            if("1".equals(key))return "t";
        }
        switch(key){
            case "×":return "*";case "÷":return "/";case "−":case "(-)":return "-";
            case "x²":return "^2";case "xʸ":return "^";case "√":return "sqrt(";
            case "sin":case "cos":case "tan":case "log":case "ln":return key+"(";
            case "π":return "π";case "×10ˣ":return "E";case "Ans":return "ans";
            default:
                return key.length()==1 && "0123456789.,()^-+*/%xytθ".contains(key) ? key : null;
        }
    }
    public HardwareModeSession.View view(){
        if(menu)return new HardwareModeSession.View("ENHANCED GRAPH • TOOLS",COMMANDS.clone(),menuIndex,0,
                "▲▼ choose  EXE run  BACK cancel",null,true,new boolean[0],false);
        String[] lines=new String[LABELS.length];
        for(int i=0;i<lines.length;i++){
            String value=values[i];
            if(i==active&&i>0){
                int cursor=Math.max(0,Math.min(caret,value.length()));
                value=value.substring(0,cursor)+"▏"+value.substring(cursor);
            }
            lines[i]=LABELS[i]+": "+value;
        }
        return new HardwareModeSession.View(TITLE,lines,active,0,
                error.isEmpty()?"▲▼ Field   EXE Next   Ctrl+Enter Plot":error);
    }
}
