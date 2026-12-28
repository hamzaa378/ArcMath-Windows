package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.util.Map;

/** Original CW / ES PLUS Pol and Rec calculator-screen workflow.
 * Pair results are stored only after both real components are validated.
 * Kept separate from Advanced's complex-number pol(r,theta) function. */
final class PhysicalCoordinateExpression {
    record Pair(boolean polar,Complex firstValue,Complex secondValue){
        double first(){return firstValue.re;}
        double second(){return secondValue.re;}
        String display(DesktopModel model){
            String separator=!model.cwLayout()&&model.linearOutput()?"\n":model.format().decimalComma()?"; ":", ";
            return (polar?"r=":model.cwLayout()?"x=":"X=")+model.format().format(firstValue)+separator+
                (polar?"θ=":model.cwLayout()?"y=":"Y=")+model.format().format(secondValue);
        }
        void store(DesktopModel model){
            model.storeVariable("x",firstValue);model.storeVariable("y",secondValue);
        }
    }
    static Pair evaluate(String source,DesktopModel model,Map<String,Complex> variables){
        if(source==null||model.enhanced())return null;
        String raw=source.trim();
        boolean polar=raw.regionMatches(true,0,"Pol(",0,4);
        if(!polar&&!raw.regionMatches(true,0,"Rec(",0,4))return null;
        int depth=1,comma=-1,end=-1;
        for(int i=4;i<raw.length();i++){
            char ch=raw.charAt(i);
            if(ch=='(')depth++;
            else if(ch==')'){if(--depth==0){end=i;break;}}
            else if(ch==','&&depth==1){if(comma!=-1)throw new IllegalArgumentException("Syntax ERROR");comma=i;}
        }
        if(end>=0&&end<raw.length()-1)return null; // embedded expression
        if(end<0&&depth==1&&model.naturalInput())end=raw.length();
        if(end<0||comma<0||comma>=end)throw new IllegalArgumentException("Coordinate command requires two arguments");
        Complex a=real(raw.substring(4,comma),model,variables),b=real(raw.substring(comma+1,end),model,variables);
        PhysicalCoordinateMath.Pair converted=PhysicalCoordinateMath.convert(polar,a,b,model.angle(),!model.cwLayout(),comma+1);
        return new Pair(polar,converted.first(),converted.second());
    }
    private static Complex real(String expression,DesktopModel model,Map<String,Complex> variables){
        Complex value=Expression.evalPhysical(expression,model.angle(),variables,model.activeFunctionDefinitions(),true,!model.cwLayout(),model.format());
        if(!value.finite()||value.im!=0)throw new ArithmeticException("Finite real value required");
        return value;
    }
}
