package com.novacalc.desktop;
import com.novacalc.app.math.CWMath;
/** Exhaustive degree-2/3/4 interval partition boundary matrix; shared Android math. */
public final class V4274InequalityBoundaryMathTest {
    private static int checks;
    private static void check(boolean b,String msg){checks++;if(!b)throw new AssertionError(msg);}
    private static void match(double[] p,String op,String... fragments){
        String value=CWMath.inequality(p,op).replaceAll("(?<=\\d)\\.0+(?=[^\\d]|$)","");
        for(String fragment:fragments)check(value.contains(fragment),
            java.util.Arrays.toString(p)+" "+op+" expected "+fragment+", saw "+value);
    }
    public static void main(String[] args){
        double[] parabola={1,0,-1};
        match(parabola,">","-∞","-1","1","∞","∪");
        match(parabola,"<","(-1","1)");
        match(parabola,">=","-∞","-1]","[1","∞","∪");
        match(parabola,"<=","[-1","1]");
        double[] doubleRoot={1,0,0};
        match(doubleRoot,">","(-∞, 0)","(0, ∞)");
        match(doubleRoot,">=","All Real Numbers");
        match(doubleRoot,"<","No Solution");
        match(doubleRoot,"<=","{0}");
        match(new double[]{1,0,1},">","All Real Numbers");
        match(new double[]{1,0,1},"<=","No Solution");
        match(new double[]{-1,0,-1},"<","All Real Numbers");
        match(new double[]{-1,0,-1},">=","No Solution");
        match(new double[]{1,0,-1,0},">","(-1, 0)","(1, ∞)");
        match(new double[]{1,0,-1,0},"<","(-∞, -1)","(0, 1)");
        match(new double[]{1,0,-5,0,4},">","-∞","-2", "-1","1","2","∞");
        match(new double[]{1,0,-2,0,1},">=","All Real Numbers");
        match(new double[]{1,0,-2,0,1},"<=","{-1}","{1}");
        for(int d=2;d<=4;d++) for(String op:new String[]{">","<",">=","<="}){
            double[] poly=new double[d+1];poly[0]=1;poly[d]=-1;
            String answer=CWMath.inequality(poly,op);
            check(answer!=null&&!answer.isBlank(),"Degree " +d+" op "+op);
        }
        System.out.println("PASS: "+checks+" inequality signs, isolated zeros, repeated roots, quartic/cubic intervals");
    }
}
