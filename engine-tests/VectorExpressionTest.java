import com.novacalc.app.math.*;
import java.util.*;
public final class VectorExpressionTest {
    static int checks=0;
    static void ok(boolean good){checks++;if(!good)throw new AssertionError("Vector expression check "+checks);}
    static void close(Object value,double expected){ok(value instanceof Double&&Math.abs((Double)value-expected)<1e-9);}
    static void close(double[] actual,double... expected){ok(actual.length==expected.length);for(int i=0;i<expected.length;i++)ok(Math.abs(actual[i]-expected[i])<1e-9);}
    static Object eval(String expression,Map<String,double[]> vars){return VectorExpression.evaluate(expression,vars,Expression.Angle.DEG);}
    static void fail(String expression,Map<String,double[]> vars){try{eval(expression,vars);throw new AssertionError("Should fail: "+expression);}catch(IllegalArgumentException|ArithmeticException expected){checks++;}}
    public static void main(String[] args){
        Map<String,double[]> vars=new HashMap<>();vars.put("VctA",new double[]{1,2,3});
        vars.put("VctB",new double[]{4,5,6});vars.put("VctC",new double[]{3,4});
        vars.put("VctD",new double[]{-1,0,2});
        close((double[])eval("VctA+VctB",vars),5,7,9);
        close((double[])eval("VctB-VctA",vars),3,3,3);
        close((double[])eval("2*VctA",vars),2,4,6);
        close((double[])eval("VctA*3",vars),3,6,9);
        close((double[])eval("VctB/2",vars),2,2.5,3);
        close((double[])eval("-VctD",vars),1,0,-2);
        close((double[])eval("(VctA+VctB)*2",vars),10,14,18);
        close(eval("dot(VctA,VctB)",vars),32);
        close((double[])eval("cross(VctA,VctB)",vars),-3,6,-3);
        close(eval("norm(VctC)",vars),5);
        close(eval("abs(VctC)",vars),5);
        close(eval("angle(VctC,VctC)",vars),0);
        close(eval("angle(VctA,VctB)",vars),12.933154491899135);
        close((double[])eval("unit(VctC)",vars),0.6,0.8);
        close((double[])eval("VctD+VctA",vars),0,2,5);
        close(eval("1+2*3",vars),7);
        fail("VctA+VctC",vars);fail("VctE",vars);fail("VctA*VctB",vars);
        fail("cross(VctC,VctC)",vars);fail("VctA/0",vars);fail("dot(VctA)",vars);
        fail("dot(VctA,2)",vars);fail("norm(VctA,VctB)",vars);
        System.out.println("PASS: "+checks+" direct vector-register expression checks");
    }
}
