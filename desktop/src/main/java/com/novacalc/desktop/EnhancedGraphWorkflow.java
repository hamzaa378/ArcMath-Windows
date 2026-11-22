package com.novacalc.desktop;

import com.novacalc.app.math.Complex;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.GraphMath;
import com.novacalc.app.math.PhysicalKeyMap;

/** Android v4.18.3 Enhanced > CALC extras > Offline graph form.
 * The graph is entered and validated in the calculator LCD; no desktop-only
 * fixed range, graph parser or modal input dialog is used.
 */
final class EnhancedGraphWorkflow {
    private final DesktopModel model;
    private final String[] fields;
    private int selected;
    private int caret;
    private String error="";
    private boolean closed;
    private GraphMath.Series graph;
    EnhancedGraphWorkflow(DesktopModel model) {
        if(model==null||!model.enhanced())throw new IllegalArgumentException("Enhanced profile required");
        this.model=model;
        fields=new String[]{model.tableF,"-5","5"};
        caret=fields[0].length();
        
    }
    String value(int index){return fields[index];}
    int selected(){return selected;}
    boolean isClosed(){return closed;}
    boolean isReady(){return graph!=null;}
    GraphMath.Series graph(){if(graph==null)throw new IllegalStateException("Graph not evaluated");return graph;}
    String error(){return error;}
    private double numeric(String expression){
        Complex value=Expression.eval(expression,model.angle(),model.variables());
        if(!value.finite()||Math.abs(value.im)>1e-10)throw new IllegalArgumentException("Finite real range required");
        return value.re;
    }
    void press(String key){
        if(closed||graph!=null)return;
        error="";
        if("SHIFT".equals(key)||"ALPHA".equals(key)){model.press(key);return;}
        if(model.shift()||model.alpha()){
            boolean shifted=model.shift();
            model.press(shifted?"SHIFT":"ALPHA"); // consume active modifier, never enter ordinary Calculate
            String replacement=shifted?PhysicalKeyMap.shiftToken(model.cwLayout(),key):PhysicalKeyMap.alphaToken(key);
            if(replacement!=null)insert(replacement);
            return;
        }
        switch(key){
            case "BACK":
                if(selected==0)closed=true;
                else {selected--;caret=fields[selected].length();}
                return;
            case "UP":selected=Math.max(0,selected-1);caret=fields[selected].length();return;
            case "DOWN":selected=Math.min(2,selected+1);caret=fields[selected].length();return;
            case "LEFT":caret=Math.max(0,caret-1);return;
            case "RIGHT":caret=Math.min(fields[selected].length(),caret+1);return;
            case "AC":fields[selected]="";caret=0;return;
            case "DEL":
                if(caret>0){fields[selected]=fields[selected].substring(0,caret-1)+fields[selected].substring(caret);caret--;}
                return;
            case "EXE":case "OK":case "=":
                if(selected<2){selected++;caret=fields[selected].length();return;}
                try{
                    if(fields[0].isBlank())throw new IllegalArgumentException("f(x) expression required");
                    double minimum=numeric(fields[1]),maximum=numeric(fields[2]);
                    graph=GraphMath.sample(fields[0],minimum,maximum,model.angle(),model.variables(),201);
                }catch(RuntimeException ex){error=ex.getMessage()==null?"Invalid graph parameters":ex.getMessage();}
                return;
            default:break;
        }
        String token=token(key);
        if(token!=null)insert(token);
    }
    private void insert(String token){
        fields[selected]=fields[selected].substring(0,caret)+token+fields[selected].substring(caret);
        caret+=token.length();
    }
    private String token(String key){
        switch(key){
            case "×":return "*";case "÷":return "/";
            case "−":case "(-)":return "-";
            case "√":return "sqrt(";case "x²":return "^2";case "xʸ":return "^";
            case "sin":case "cos":case "tan":return key+"(";
            case "log":return "log(";case "ln":return "ln(";
            case "π":return "π";case "Ans":return "ans";
            default:return key.length()==1&&"0123456789.xX+-*/^()E".contains(key)?key:null;
        }
    }
    HardwareModeSession.View view(){
        String[] labels={"f(x) expression","Minimum x","Maximum x"};
        String[] rows=new String[4];
        for(int i=0;i<3;i++)rows[i]=(i==selected?"[":"")+labels[i]+": "+fields[i]+(i==selected?"▏]":"");
        rows[3]="EXE plot after Max x";
        return new HardwareModeSession.View("ADVANCED • FUNCTION PLOT",rows,selected,0,
                error.isEmpty()?"▲▼ choose field  EXE next/plot  BACK": "ERROR: "+error);
    }
}
