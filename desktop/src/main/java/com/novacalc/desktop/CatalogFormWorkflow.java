package com.novacalc.desktop;

import com.novacalc.app.math.Complex;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.ProbabilityMath;
import com.novacalc.app.math.StatisticsTable;
import java.util.HashMap;
import java.util.Map;

/**
 * Android MainActivity catalog form equivalents on the physical desktop LCD.
 * There is deliberately no desktop numeric engine: Expression, ProbabilityMath
 * and StatisticsTable are the SAME implementation shipped in Android.
 */
final class CatalogFormWorkflow {
    enum Stage { MENU, REGRESSION_TYPES, FIELDS, RESULT, CLOSED }
    private final DesktopModel model;
    private final StatisticsTable stats;
    private final String action;
    private final String title;
    private final String[] labels;
    private final String[] fields;
    private Stage stage=Stage.FIELDS;
    private int field, caret, choice, regressionTypeIndex;
    private boolean coefficientResult;
    private boolean replaceInitial=true;
    private String notice="", output="";
    private String regression;
    private String subAction="";
    private boolean insideFunction;

    CatalogFormWorkflow(DesktopModel model,String action,StatisticsTable stats,String regression){
        this.model=model;this.action=action;this.stats=stats;this.regression=regression==null?"LINEAR":regression;
        if(action.startsWith("EDIT_VAR:")){
            title="Edit "+action.substring(9);labels=new String[]{action.substring(9)+" ="};
            fields=new String[]{""};return;
        }
        switch(action){
            case "DEFINE_F":case "DEFINE_G":
                insideFunction=true;
                title=action.equals("DEFINE_F")?"Define f(x)":"Define g(x)";
                labels=new String[]{"Expression containing x"};
                fields=new String[]{action.equals("DEFINE_F")?model.tableF:model.tableG};break;
            case "RECT_TO_POLAR":
                title="Pol( • Rect to Polar";labels=new String[]{"x","y"};fields=new String[]{"3","4"};break;
            case "POLAR_TO_RECT":
                title="Rec( • Polar to Rect";labels=new String[]{"r","θ"};fields=new String[]{"3","4"};break;
            case "SEXAGESIMAL":
                title="DMS • degrees / minutes / seconds";
                labels=new String[]{"Decimal degrees OR d,m,s","Type: decimal or dms"};
                fields=new String[]{"12.5","decimal"};break;
            case "STAT_NORM":
                title="STAT • Normal P/Q/R";labels=new String[]{"Standardized t"};fields=new String[]{"-1.96"};break;
            case "STAT_STANDARDIZE":
                if(stats==null||stats.paired)throw new IllegalArgumentException("1-variable STAT required");
                double sd=stats.summary().popSdX;
                if(!(sd>0))throw new IllegalArgumentException("Standard deviation must be positive");
                title="STAT • z score";labels=new String[]{"Value x"};
                fields=new String[]{model.format().format(stats.summary().meanX)};break;
            case "STAT_ESTIMATE":
                if(stats==null||!stats.paired)throw new IllegalArgumentException("2-variable STAT required");
                title="STAT • Regression";labels=new String[]{"Input"};fields=new String[]{"1"};stage=Stage.MENU;break;
            default:throw new IllegalArgumentException("Unknown Android Catalog form: "+action);
        }
        field=0;caret=fields[0].length();
    }
    Stage stage(){return stage;}
    boolean closed(){return stage==Stage.CLOSED;}
    boolean editingFunction(){return insideFunction&&stage==Stage.FIELDS;}
    boolean editingScalar(){return stage==Stage.FIELDS&&(insideFunction||action.startsWith("EDIT_VAR:"));}
    boolean editingF(){return action.equals("DEFINE_F");}
    boolean committedFunction(){
        return stage==Stage.RESULT&&(action.equals("DEFINE_F")||action.equals("DEFINE_G"));
    }
    String notice(){return notice;}
    String result(){return output;}
    String[] values(){return fields.clone();}
    void setField(int index,String value){
        if(stage!=Stage.FIELDS||index<0||index>=fields.length||value==null)throw new IllegalArgumentException("Active form field required");
        fields[index]=value;field=index;caret=value.length();replaceInitial=false;
    }
    /** LCD touch selection uses the same menu-index semantics as the keypad. */
    void selectMenuRow(int row){
        if(stage==Stage.MENU){if(row<0||row>3)return;choice=row;choose();}
        else if(stage==Stage.REGRESSION_TYPES){
            if(row<0||row>=StatisticsTable.REGRESSIONS.length)return;
            regressionTypeIndex=row;showCoefficients();
        }
    }
    void insert(String text){
        if(stage!=Stage.FIELDS||text==null||text.isEmpty())return;
        String old=fields[field];
        if(replaceInitial){old="";caret=0;}
        caret=Math.max(0,Math.min(caret,old.length()));
        var edit=PhysicalFieldFraction.catalog(model,old,caret,text);
        if(edit!=null){fields[field]=edit.source();caret=edit.caret();replaceInitial=false;return;}
        fields[field]=old.substring(0,caret)+text+old.substring(caret);
        caret+=text.length();replaceInitial=false;
    }
    boolean catalogAction(String command){
        if(!editingScalar()||model.enhanced())return false;
        if(command.startsWith("INSERT:")){insert(command.substring(7));return true;}
        if(command.startsWith("CONVERT:")){
            String[] parts=command.substring(8).split(":");
            String source=replaceInitial?"":fields[field];
            setField(field,com.novacalc.app.math.CwCatalogData.applyExpression(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]),source));
            return true;
        }
        String token=switch(command){
            case "DERIVATIVE" -> "diff(";case "INTEGRAL" -> "intg(";case "SUMMATION" -> "sigma(";
            case "ROUND_OFF" -> "rnd(";case "RANDOM_INTEGER" -> "ranint(";default -> null;
        };
        if(token!=null){insert(token);return true;}
        return false;
    }
    void press(String key){
        notice="";
        try{keyAction(key);}catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();}
    }
    private void keyAction(String key){
        if("ON".equals(key)){stage=Stage.CLOSED;return;}
        if("BACK".equals(key)){
            if(stage==Stage.RESULT){
                stage=action.equals("STAT_ESTIMATE")?(coefficientResult?Stage.REGRESSION_TYPES:Stage.FIELDS):Stage.FIELDS;return;
            }
            if(action.equals("STAT_ESTIMATE")&&stage==Stage.REGRESSION_TYPES){stage=Stage.MENU;return;}
            if(action.equals("STAT_ESTIMATE")&&stage==Stage.FIELDS){stage=Stage.MENU;return;}
            stage=Stage.CLOSED;return;
        }
        if(stage==Stage.RESULT){if("AC".equals(key))stage=Stage.CLOSED;return;}
        if(stage==Stage.MENU||stage==Stage.REGRESSION_TYPES){
            if("AC".equals(key)){stage=Stage.CLOSED;return;}
            boolean regressionMenu=stage==Stage.REGRESSION_TYPES;
            int current=regressionMenu?regressionTypeIndex:choice;
            int maximum=regressionMenu?StatisticsTable.REGRESSIONS.length-1:3;
            if("UP".equals(key)||"LEFT".equals(key))current=Math.max(0,current-1);
            else if("DOWN".equals(key)||"RIGHT".equals(key))current=Math.min(maximum,current+1);
            else if(isExecute(key)){
                if(regressionMenu)showCoefficients();else choose();return;
            }
            if(regressionMenu)regressionTypeIndex=current;else choice=current;
            return;
        }
        if(stage!=Stage.FIELDS)return;
        var fractionEdit=PhysicalFieldFraction.edit(model,replaceInitial?"":fields[field],replaceInitial?0:caret,key);
        if(fractionEdit!=null){fields[field]=fractionEdit.source();caret=fractionEdit.caret();replaceInitial=false;return;}
        switch(key){
            case "PAGE_UP":case "PAGE_DOWN":caret=key.equals("PAGE_DOWN")?fields[field].length():0;replaceInitial=false;return;
            case "UP":field=Math.max(0,field-1);caret=fields[field].length();replaceInitial=false;return;
            case "DOWN":field=Math.min(fields.length-1,field+1);caret=fields[field].length();replaceInitial=false;return;
            case "LEFT":
                if(action.equals("SEXAGESIMAL")&&field==1){fields[1]="decimal";return;}
                caret=Math.max(0,caret-1);replaceInitial=false;return;
            case "RIGHT":
                if(action.equals("SEXAGESIMAL")&&field==1){fields[1]="dms";return;}
                caret=Math.min(fields[field].length(),caret+1);replaceInitial=false;return;
            case "AC":fields[field]="";caret=0;replaceInitial=false;return;
            case "DEL":if(caret>0){String s=fields[field];fields[field]=s.substring(0,caret-1)+s.substring(caret);caret--;}
                replaceInitial=false;return;
            case "EXE":case "OK":case "=":
                if(field+1<fields.length){field++;caret=fields[field].length();replaceInitial=true;}
                else finish();return;
            default:break;
        }
        if(editingScalar()&&("SHIFT".equals(key)||"ALPHA".equals(key))){model.press(key);return;}
        String token;
        if(editingScalar()&&model.shift()){
            String fixed=PhysicalFieldFraction.fixedKey(model,key,true);model.press("SHIFT");token=fixed!=null?fixed:com.novacalc.app.math.PhysicalKeyMap.shiftToken(model.cwLayout(),key);
        }else {String fraction=PhysicalFieldFraction.linearKey(model,key);token=fraction!=null?fraction:token(key);}
        if(token==null)return;
        if(replaceInitial){fields[field]="";caret=0;}
        insert(token);
    }
    private boolean isExecute(String k){return "EXE".equals(k)||"OK".equals(k)||"=".equals(k);}
    private static String token(String key){
        switch(key){
            case "×":return "*";case "÷":case "a b/c":return "/";case "−":case "(-)":return "-";
            case "x²":return "^2";case "xʸ":return "^";
            case "√":return "sqrt(";case "Ans":return "ans";case "π":return "π";
            case "sin":case "cos":case "tan":case "ln":case "log":return key+"(";case "×10ˣ":return "E";
            default:return key.length()==1&&"0123456789.-+*/^(),xyfgr".contains(key)?key:null;
        }
    }
    private double value(String source){
        Map<String,Complex> variables=new HashMap<>(model.variables());
        Map<String,String> functions=new HashMap<>();
        if(!model.tableF.isBlank())functions.put("f",model.tableF);
        if(!model.tableG.isBlank())functions.put("g",model.tableG);
        Complex result=model.enhanced()?Expression.eval(source,model.angle(),variables,functions):Expression.evalPhysical(source,model.angle(),variables,functions,true,!model.cwLayout(),model.format());
        if(!result.finite()||Math.abs(result.im)>1e-10)throw new IllegalArgumentException("Finite real value required");
        return result.re;
    }
    private String n(double d){return model.format().format(d);}
    private void choose(){
        if(choice==0||choice==3){
            // Android statEstimateMenu dispatches both choices to the 7-item
            // statRegressionMenu. Selecting a result does not overwrite the
            // regression type chosen for the active observation editor.
            regressionTypeIndex=0;stage=Stage.REGRESSION_TYPES;return;
        }
        subAction=choice==1?"ESTIMATE_Y":"ESTIMATE_X";
        coefficientResult=false;
        field=0;fields[0]="1";caret=1;replaceInitial=true;stage=Stage.FIELDS;
    }
    private void showCoefficients(){
        String type=StatisticsTable.REGRESSIONS[regressionTypeIndex];
        double[] coefficients=stats.regression(type);
        output="a = "+n(coefficients[0])+"\nb = "+n(coefficients[1])+
            "\n"+("QUADRATIC".equals(type)?"c":"r")+" = "+n(coefficients[2]);
        coefficientResult=true;stage=Stage.RESULT;
    }
    private void finish(){
        if(action.startsWith("EDIT_VAR:")){
            Complex result=model.enhanced()?Expression.eval(fields[0],model.angle(),model.variables(),model.activeFunctionDefinitions()):Expression.evalPhysical(fields[0],model.angle(),model.variables(),model.activeFunctionDefinitions(),!model.mode().equals("Complex")&&!model.mode().equals("CMPLX"),!model.cwLayout(),model.format());
            model.storeVariableExact(action.substring(9),model.physicalNumericValue(result),model.exactVariableResult(fields[0],result));
            stage=Stage.CLOSED;return;
        }
        switch(action){
            case "DEFINE_F":case "DEFINE_G":
                model.defineFunction(action.equals("DEFINE_F"),fields[0]);
                output=(action.equals("DEFINE_F")?"f(x)":"g(x)")+" = "+fields[0];break;
            case "RECT_TO_POLAR":{
                double x=value(fields[0]),y=value(fields[1]);
                double radians=Math.atan2(y,x);
                double theta=model.angle()==Expression.Angle.DEG?Math.toDegrees(radians):
                    model.angle()==Expression.Angle.GRAD?radians*200/Math.PI:radians;
                double r=Math.hypot(x,y);
                model.storeVariable("x",Complex.real(r));model.storeVariable("y",Complex.real(theta));
                output="r="+n(r)+"   θ="+n(theta);break;
            }
            case "POLAR_TO_RECT":{
                double r=value(fields[0]),theta=value(fields[1]);
                double radians=model.angle()==Expression.Angle.DEG?Math.toRadians(theta):
                    model.angle()==Expression.Angle.GRAD?theta*Math.PI/200:theta;
                double x=r*Math.cos(radians),y=r*Math.sin(radians);
                model.storeVariable("x",Complex.real(x));model.storeVariable("y",Complex.real(y));
                output="x="+n(x)+"   y="+n(y);break;
            }
            case "SEXAGESIMAL":{
                if(fields[1].equalsIgnoreCase("decimal")){
                    double x=value(fields[0]);double abs=Math.abs(x);long d=(long)Math.floor(abs);
                    double minutes=(abs-d)*60;long m=(long)Math.floor(minutes);
                    double seconds=(minutes-m)*60;
                    output=(x<0?"−":"")+d+"° "+m+"′ "+n(seconds)+"″";
                }else if(fields[1].equalsIgnoreCase("dms")){
                    String[] parts=fields[0].split(",",-1);
                    if(parts.length!=3)throw new IllegalArgumentException("Enter d,m,s separated by commas");
                    double degrees=value(parts[0]),mins=value(parts[1]),secs=value(parts[2]);
                    if(mins<0||mins>=60||secs<0||secs>=60)throw new IllegalArgumentException("0 ≤ minutes,seconds < 60");
                    output="Degrees = "+n(Math.copySign(Math.abs(degrees)+mins/60+secs/3600,degrees));
                }else throw new IllegalArgumentException("Type must be decimal or dms");
                break;
            }
            case "STAT_NORM":{
                double t=value(fields[0]);
                output="P(t) = "+n(ProbabilityMath.p(t))+"; Q(t) = "+n(ProbabilityMath.q(t))+
                    "; R(t) = "+n(ProbabilityMath.r(t));break;
            }
            case "STAT_STANDARDIZE":{
                StatisticsTable.Summary s=stats.summary();
                output="z = "+n(ProbabilityMath.standardize(value(fields[0]),s.meanX,s.popSdX));break;
            }
            case "STAT_ESTIMATE":{
                if("ESTIMATE_Y".equals(subAction))output="ŷ = "+n(stats.estimateY(regression,value(fields[0])));
                else if("ESTIMATE_X".equals(subAction)){
                    double[] x=stats.estimateX(regression,value(fields[0]));
                    output=x.length==1?"x̂ = "+n(x[0]):"x̂1 = "+n(x[0])+"\nx̂2 = "+n(x[1]);
                }else throw new IllegalArgumentException("Choose an estimation operation");
                break;
            }
            default:throw new IllegalArgumentException("Unrecognized Catalog action");
        }
        stage=Stage.RESULT;
    }
    HardwareModeSession.View view(){
        String footer="▲▼ fields   EXE next/execute   BACK return";
        String[] lines;int selected=-1;
        if(stage==Stage.MENU){lines=new String[]{"Regression coefficients","Estimate ŷ from x","Estimate x̂ from y","Select regression type"};selected=choice;
            footer="▲▼ choose   EXE select   BACK cancel";
        }else if(stage==Stage.REGRESSION_TYPES){
            lines=new String[]{"y = a + bx","y = a + bx + cx²","y=a+b·ln(x)",
                "y=a·e^(bx)","y = a b^x","y = a x^b","y = a + b/x"};
            selected=regressionTypeIndex;footer="▲▼ select regression   EXE results";
        }else if(stage==Stage.FIELDS){
            lines=new String[labels.length];
            for(int i=0;i<labels.length;i++){
                String v=fields[i];int c=Math.max(0,Math.min(v.length(),caret));
                lines[i]=labels[i]+": "+(i==field?v.substring(0,c)+"▏"+v.substring(c):v);
            }
            selected=field;
            if(action.equals("SEXAGESIMAL"))footer="▲▼ fields   ◀ decimal  ▶ dms   EXE";
        }else if(stage==Stage.RESULT){lines=output.split("\\n",-1);footer="BACK edit / return";}
        else lines=new String[]{""};
        if(!notice.isEmpty())footer=notice;
        return new HardwareModeSession.View(stage==Stage.REGRESSION_TYPES?"STAT • REG RESULTS":title,
            lines,selected,0,footer,null,stage==Stage.MENU||stage==Stage.REGRESSION_TYPES,new boolean[0],false);
    }
}
