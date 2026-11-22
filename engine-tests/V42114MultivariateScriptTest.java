import com.novacalc.app.math.*;
import java.util.*;
public final class V42114MultivariateScriptTest {
    private static int tests;
    static void check(boolean b,String m){tests++;if(!b)throw new AssertionError(m);}
    static void bad(String code,String reason){boolean failed=false;try{AdvancedMathScript.run(code,Expression.Angle.RAD,Collections.emptyMap());}catch(RuntimeException expected){failed=true;}check(failed,reason);}
    public static void main(String[] args){
        AdvancedMathScript.Result a=AdvancedMathScript.run("def sum(a,b)=a+b\nprint sum(2,3)",Expression.Angle.RAD,Collections.emptyMap());
        check(a.text.contains("5.0"),"two argument function");
        AdvancedMathScript.Result b=AdvancedMathScript.run(
            "def dot(a,b,c)=a*b+c\nprint dot(2,3,4)",Expression.Angle.RAD,Collections.emptyMap());
        check(b.text.contains("10.0"),"three argument function");
        AdvancedMathScript.Result c=AdvancedMathScript.run(
            "def mix(a,b)=a+b\ndef power(a,b)=a^b\nprint power(mix(1,1),3)",Expression.Angle.RAD,Collections.emptyMap());
        check(c.text.contains("7.999")||c.text.contains("8.0"),"nested user functions");
        AdvancedMathScript.Result d=AdvancedMathScript.run(
            "def f(a,b)=a-b\nlet b=11\nprint f(b,2)",Expression.Angle.RAD,Collections.emptyMap());
        check(d.text.contains("9.0"),"single-pass substitution does not rewrite argument");
        AdvancedMathScript.Result e=AdvancedMathScript.run(
            "def weighted(a,b,c,d)=a*b+c*d\nprint weighted(1,2,3,4)",Expression.Angle.RAD,Collections.emptyMap());
        check(e.text.contains("14.0"),"four argument function");
        bad("def sum(x,y)=x+y\nprint sum(1)","argument count checked");
        bad("def f(x,x)=x\nprint f(1,2)","duplicate parameters rejected");
        bad("def f(a,b,c,d,e)=a\nprint f(1,2,3,4,5)","five parameters rejected");
        bad("def f(x)=f(x)\nprint f(1)","recursive function guarded");
        System.out.println("PASS: "+tests+" v4.21.14 multi-argument scripting, nested calls and execution safety assertions");
    }
}
