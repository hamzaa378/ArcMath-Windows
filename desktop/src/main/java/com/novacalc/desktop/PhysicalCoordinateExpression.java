package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.util.Map;

/** Original CW / ES PLUS Pol and Rec calculator-screen workflow.
 * Pair results are stored only after both real components are validated.
 * Kept separate from Advanced's complex-number pol(r,theta) function.
 */
final class PhysicalCoordinateExpression {
    record Pair(boolean polar, double first, double second){
        String display(DesktopModel model){
            return (polar?"r=":model.cwLayout()?"x=":"X=")+model.format().format(first)+", "+
                (polar?"θ=":model.cwLayout()?"y=":"Y=")+model.format().format(second);
        }
        void store(DesktopModel model){
            model.storeVariable("x",Complex.real(first));model.storeVariable("y",Complex.real(second));
        }
    }
    static Pair evaluate(String source,DesktopModel model,Map<String,Complex> variables){
        if(source==null)return null;
        String raw=source.trim();
        boolean polar=raw.startsWith("Pol(");
        if(!polar&&!raw.startsWith("Rec("))return null;
        int depth=1,comma=-1,end=-1;
        for(int i=4;i<raw.length();i++){
            char ch=raw.charAt(i);
            if(ch=='(')depth++;
            else if(ch==')'){if(--depth==0){end=i;break;}}
            else if(ch==','&&depth==1){if(comma!=-1)throw new IllegalArgumentException("Syntax ERROR");comma=i;}
        }
        if(end<0||comma<0||comma>=end||end!=raw.length()-1)
            throw new IllegalArgumentException("Coordinate command requires two arguments");
        double a=real(raw.substring(4,comma),model,variables),b=real(raw.substring(comma+1,end),model,variables);
        double x,y;
        if(polar){
            if(a==0&&b==0)throw new ArithmeticException("Pol domain");
            x=Math.hypot(a,b);
            double angle=Math.atan2(b,a);
            y=model.angle()==Expression.Angle.DEG?Math.toDegrees(angle):model.angle()==Expression.Angle.GRAD?angle*200/Math.PI:angle;
        }else{
            if(a<0)throw new ArithmeticException("Rec domain");
            double angle=model.angle()==Expression.Angle.DEG?Math.toRadians(b):model.angle()==Expression.Angle.GRAD?b*Math.PI/200:b;
            x=a*Math.cos(angle);y=a*Math.sin(angle);
            // Suppress only floating-point residuals at exact quadrature.
            if(Math.abs(x)<=Math.abs(a)*1e-15)x=0;
            if(Math.abs(y)<=Math.abs(a)*1e-15)y=0;
        }
        x=model.physicalNumericValue(Complex.real(x)).re;y=model.physicalNumericValue(Complex.real(y)).re;
        return new Pair(polar,x,y);
    }
    private static double real(String expression,DesktopModel model,Map<String,Complex> variables){
        Complex value=Expression.evalReal(expression,model.angle(),variables,model.activeFunctionDefinitions());
        if(!value.finite()||value.im!=0)throw new ArithmeticException("Finite real value required");
        return value.re;
    }
}
