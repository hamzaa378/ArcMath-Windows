import com.novacalc.app.math.*;
import java.util.List;
public class V25PolynomialParityTest {
    private static int n=0;
    private static void check(boolean cond,String why){n++;if(!cond)throw new AssertionError(why);}
    private static void close(double a,double b,String why){check(Math.abs(a-b)<1e-8,why+": "+a+" != "+b);}
    public static void main(String[]args){
        List<PolynomialExtrema.Point> v=PolynomialExtrema.forCoefficients(1,2,-2);
        check(v.size()==1,"Quadratic has one vertex");
        check(v.get(0).kind==PolynomialExtrema.Kind.MINIMUM,"Upward quadratic minimum");
        close(v.get(0).x,-1,"CW quadratic minimum x");
        close(v.get(0).y,-3,"CW quadratic minimum y");
        v=PolynomialExtrema.forCoefficients(2,-4,-30);
        close(v.get(0).x,1,"Casio quadratic example x");
        close(v.get(0).y,-32,"Casio quadratic example y");
        v=PolynomialExtrema.forCoefficients(-2,4,30);
        check(v.get(0).kind==PolynomialExtrema.Kind.MAXIMUM,"Downward quadratic maximum");
        close(v.get(0).x,1,"Maximum x");
        close(v.get(0).y,32,"Maximum y");
        v=PolynomialExtrema.forCoefficients(1,0,-3,0); // x^3-3x
        check(v.size()==2,"Two cubic turning points");
        close(v.get(0).x,-1,"Cubic maximum x");
        close(v.get(0).y,2,"Cubic maximum y");
        check(v.get(0).kind==PolynomialExtrema.Kind.MAXIMUM,"First point local max");
        close(v.get(1).x,1,"Cubic minimum x");
        close(v.get(1).y,-2,"Cubic minimum y");
        check(v.get(1).kind==PolynomialExtrema.Kind.MINIMUM,"Second point local min");
        check(PolynomialExtrema.forCoefficients(1,0,0,0).isEmpty(),"Stationary inflection is not an extremum");
        check(PolynomialExtrema.forCoefficients(1,0,3,1).isEmpty(),"Monotonic cubic has no extrema");
        close(PolynomialExtrema.forCoefficients(1,0,0).get(0).x,0,"Symmetric quadratic vertex x");
        close(PolynomialExtrema.forCoefficients(1,0,0).get(0).y,0,"Symmetric quadratic vertex y");
        Complex[] quad=PolynomialMath.roots(1,2,-2);
        String[] cwPages=PolynomialResultSequence.compose(new double[]{1,2,-2},quad,true,Double::toString);
        check(cwPages.length==4,"CW quadratic: two roots and vertex x/y");
        check(cwPages[2].contains("Min of y")&&cwPages[2].contains("x = -1.0"),"CW Min x label");
        check(cwPages[3].contains("Min of y")&&cwPages[3].contains("y = -3.0"),"CW Min y label");
        String[] esPages=PolynomialResultSequence.compose(new double[]{1,2,-2},quad,false,Double::toString);
        check(esPages[2].startsWith("X-Value Minimum")&&esPages[3].startsWith("Y-Value Minimum"),"ES vertex labels");
        String[] cubicCw=PolynomialResultSequence.compose(new double[]{1,0,-3,0},
                PolynomialMath.roots(1,0,-3,0),true,Double::toString);
        check(cubicCw.length==7,"CW cubic: three roots and two extrema x/y");
        check(cubicCw[3].contains("Local Max")&&cubicCw[5].contains("Local Min"),"Cubic extrema in ascending x order");
        String[] cubicEs=PolynomialResultSequence.compose(new double[]{1,0,-3,0},
                PolynomialMath.roots(1,0,-3,0),false,Double::toString);
        check(cubicEs.length==3,"ES cubic must not acquire CW-only extrema pages");
        String[] monotonic=PolynomialResultSequence.compose(new double[]{1,0,0,0},
                PolynomialMath.roots(1,0,0,0),true,Double::toString);
        check(monotonic[monotonic.length-1].equals("No Local Max/Min"),"CW cubic no extrema message");
        String[] quartic=PolynomialResultSequence.compose(new double[]{1,0,-5,0,4},
                PolynomialMath.roots(1,0,-5,0,4),true,Double::toString);
        check(quartic.length==4,"CW quartic results: roots only");
        StatisticsTable t=new StatisticsTable(true,true,false);
        // min(y) is a separate 2-variable Statistics feature, not a polynomial result.
        t.set(0,0,1);t.set(0,1,-7);
        t.set(1,0,2);t.set(1,1,8);
        check(t.summary().minY==-7,"2-var STAT min(y) still present");
        boolean hasMinY=false;
        for(StatisticsResultLayout.Row r:StatisticsResultLayout.cw(t.summary(),true))
            if(r.label.equals("min(y)")){hasMinY=true;close(r.value,-7,"CW stats min(y) result");}
        check(hasMinY,"min(y) in CW results pages");
        System.out.println("PASS: "+n+" polynomial-vertex and statistics min(y) assertions");
    }
}
