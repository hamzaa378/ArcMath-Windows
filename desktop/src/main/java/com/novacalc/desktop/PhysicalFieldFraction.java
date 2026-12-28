package com.novacalc.desktop;

import com.novacalc.app.math.LinearFractionInput;
import com.novacalc.app.math.PhysicalPowerToken;
import com.novacalc.app.math.MathIOEditingSession;
import com.novacalc.app.math.MathTemplateTree;

/** Shared physical MathI templates for all the data and function editors.
 * ES STAT, BASE-N, MATRIX and VECTOR retain the documented forced LineIO.
 * Advanced retains its separate editor policy. */
final class PhysicalFieldFraction {
    private PhysicalFieldFraction(){}
    static boolean linear(DesktopModel model){
        if(model.enhanced())return false;
        if(!model.naturalInput())return true;
        return !model.cwLayout()&&java.util.Set.of("STAT","BASE-N","MATRIX","VECTOR").contains(model.mode());
    }
    static boolean natural(DesktopModel model){return !model.enhanced()&&!linear(model);}
    static boolean template(String source){
        if(source==null||source.isEmpty())return false;
        String raw=source.replace("│","").replace("▏","");
        if(raw.contains("pow10(")||raw.contains("exp("))return true;
        return MathTemplateTree.parse(raw).templates().stream().anyMatch(t->t.kind!=MathTemplateTree.Kind.FUNCTION);
    }
    record Edit(String source,int caret){}
    private static MathIOEditingSession session(String source,int caret){
        MathIOEditingSession s=new MathIOEditingSession();s.loadLegacy(source,caret);return s;
    }
    private static Edit result(MathIOEditingSession s){return new Edit(s.source(),s.caret());}
    /** Insert an owned special-function template, matching the physical
     * Calculate document rather than a raw function prefix. */
    static Edit catalog(DesktopModel model,String source,int caret,String token){
        if(!natural(model))return null;
        MathIOEditingSession s;
        switch(token){
            case "^2":s=session(source,caret);s.fixedPower(2);break;
            case "^3":s=session(source,caret);s.fixedPower(3);break;
            case "10^(":case "pow10(":s=session(source,caret);s.insertTemplate("pow10()",6);break;
            case "exp(":s=session(source,caret);s.insertTemplate("exp()",4);break;
            case "logab(":s=session(source,caret);s.insertTemplate("logab(,)",6);break;
            case "root(":case "nroot(":s=session(source,caret);s.insertTemplate("nroot(,)",6);break;
            case "sqrt(":s=session(source,caret);s.insertTemplate("sqrt()",5);break;
            case "cbrt(":s=session(source,caret);s.insertTemplate("cbrt()",5);break;
            case "abs(":s=session(source,caret);s.insertTemplate("abs()",4);break;
            case "diff(":s=session(source,caret);s.derivative();break;
            case "intg(":s=session(source,caret);s.integral();break;
            case "sigma(":s=session(source,caret);s.summation();break;
            default:return null;
        }
        return result(s);
    }
    /** Return null when a key belongs to an enclosing form, not a MathI draft. */
    static Edit edit(DesktopModel model,String source,int caret,String key){
        if(!natural(model)||model.alpha())return null;
        boolean shifted=model.shift(),cw=model.cwLayout();
        boolean arrow=java.util.Set.of("LEFT","RIGHT","UP","DOWN").contains(key);
        if(template(source)&&(arrow||"DEL".equals(key)||")".equals(key)&&!shifted)){
            MathIOEditingSession s=session(source,caret);
            if("DEL".equals(key)){if(shifted)return null;s.backspace();}
            else if(")".equals(key))s.closeTemplate();
            else if(shifted&&("LEFT".equals(key)||"RIGHT".equals(key))){
                model.press("SHIFT");s.jumpOutside("RIGHT".equals(key));
            }else s.navigate(key);
            return result(s);
        }
        MathIOEditingSession s;
        if("a b/c".equals(key)){
            s=session(source,caret);
            if(shifted)s.insertTemplate("mixed(,,)",6);else s.fraction();
        }else if("x²".equals(key)&&(!shifted||!cw)){
            s=session(source,caret);s.fixedPower(shifted?3:2);
        }else if("xʸ".equals(key)&&!shifted){
            s=session(source,caret);s.power();
        }else {
            String command=null;
            if(!shifted){
                if("√".equals(key))command="sqrt(";
                else if("log□".equals(key))command="logab(";
                else if("∫".equals(key))command="intg(";
                else if("d/dx".equals(key))command="diff(";
            }else {
                if("√".equals(key))command=cw?"nroot(":"cbrt(";
                else if("xʸ".equals(key)&&!cw)command="nroot(";
                else if("log□".equals(key)&&!cw)command="sigma(";
                else if("∫".equals(key)&&!cw)command="diff(";
                else if("hyp".equals(key)&&!cw||"(-)".equals(key)&&cw)command="abs(";
                else if("log".equals(key))command="pow10(";
                else if("ln".equals(key))command="exp(";
            }
            if(command==null)return null;
            Edit edit=catalog(model,source,caret,command);
            if(shifted)model.press("SHIFT");
            return edit;
        }
        if(shifted)model.press("SHIFT");
        return result(s);
    }
    static String fixedKey(DesktopModel model,String key,boolean shifted){
        if(model.enhanced())return null;
        if(!shifted&&"x⁻¹".equals(key)||shifted&&model.cwLayout()&&"xʸ".equals(key))return PhysicalPowerToken.token(-1);
        if(linear(model)&&"x²".equals(key)&&(!shifted||!model.cwLayout()))return PhysicalPowerToken.token(shifted?3:2);
        return null;
    }
    static String linearKey(DesktopModel model,String key){
        String fixed=fixedKey(model,key,false);
        return fixed!=null?fixed:linear(model)&&"a b/c".equals(key)?LinearFractionInput.SEPARATOR:null;
    }
}
