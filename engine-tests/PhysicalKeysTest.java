import com.novacalc.app.math.PhysicalKeyMap;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.Complex;
import java.util.HashMap;

public final class PhysicalKeysTest {
    private static int checks=0;
    private static void check(boolean value,String desc){checks++;if(!value)throw new AssertionError(desc);}
    private static void close(double actual,double expected,String desc){check(Math.abs(actual-expected)<1e-9,desc+": "+actual);}
    private static void token(boolean cw,String key,String expected){check(expected.equals(PhysicalKeyMap.shiftToken(cw,key)),(cw?"CW ":"ES ")+key);}
    public static void main(String[] args){
        for(boolean cw:new boolean[]{false,true}){
            token(cw,"sin","asin(");token(cw,"cos","acos(");token(cw,"tan","atan(");
            token(cw,"log","10^(");
            token(cw,"x²",cw?"log(":"^3");
            token(cw,"√",cw?"root(":"cbrt(");
            token(cw,"xʸ",cw?"^(-1)":"root(");
            check(PhysicalKeyMap.shiftLegend(cw,"tan").equals("tan⁻¹"),"tan inverse visible");
            check(PhysicalKeyMap.shiftLegend(cw,"sin").equals("sin⁻¹"),"sin inverse visible");
            check(PhysicalKeyMap.shiftLegend(cw,"cos").equals("cos⁻¹"),"cos inverse visible");
        }
        token(false,"×10ˣ","π");token(true,"7","π");token(true,"8","exp(1)");token(true,"9","i");
        String[][] cwVariables={{"4","a"},{"5","b"},{"6","c"},{"1","d"},{"2","e"},{"3","f"},
                {"0","x"},{".","y"},{"×10ˣ","z"}};
        String[] golden={"A","B","C","D","E","F","x","y","z"};
        for(int i=0;i<cwVariables.length;i++){
            token(true,cwVariables[i][0],cwVariables[i][1]);
            check(PhysicalKeyMap.shiftLegend(true,cwVariables[i][0]).equals(golden[i]),"CW visible VARIABLE letter "+i);
            if(i==8)check("π".equals(PhysicalKeyMap.shiftToken(false,cwVariables[i][0])),"ES exponent key has pi");
            else if(i==6)check("rnd(".equals(PhysicalKeyMap.shiftToken(false,"0")),"ES SHIFT 0 is Rnd");
            else if(i==7)check("rand".equals(PhysicalKeyMap.shiftToken(false,".")),"ES SHIFT dot is Ran#");
            else check(PhysicalKeyMap.shiftToken(false,cwVariables[i][0])==null,"Distinct ES/CW legend "+i);
        }
        String[][] esRegisters={{"(-)","a"},{"°′″","b"},{"hyp","c"},{"sin","d"},
                {"cos","e"},{"tan","f"},{")","x"},{"S⇔D","y"},{"M+","m"}};
        for(String[] entry:esRegisters)check(entry[1].equals(PhysicalKeyMap.esMemoryLetter(entry[0])),"ES RCL/STO letter "+entry[0]);
        check(PhysicalKeyMap.esMemoryLetter("7")==null,"ES RCL/STO ignores unmarked 7");
        check(PhysicalKeyMap.esMemoryLetter("DEL")==null,"ES RCL/STO ignores DEL");
        check(PhysicalKeyMap.shiftToken(true,"log□").equals("ln("),"CW secondary ln");
        check(PhysicalKeyMap.shiftLegend(false,"×10ˣ").equals("π"),"ES pi key legend");
        check(PhysicalKeyMap.shiftLegend(true,"7").equals("π"),"CW pi key legend");
        close(Expression.eval("atan(1)",Expression.Angle.DEG,new HashMap<String,Complex>()).re,45,"inverse tan degrees");
        close(Expression.eval("sin(30)",Expression.Angle.DEG,new HashMap<String,Complex>()).re,.5,"sin degrees");
        close(Expression.eval("π",Expression.Angle.RAD,new HashMap<String,Complex>()).re,Math.PI,"pi input");
        close(Expression.eval("sinh(0)",Expression.Angle.DEG,new HashMap<String,Complex>()).re,0,"hyperbolic sin");
        close(Expression.eval("asinh(0)",Expression.Angle.DEG,new HashMap<String,Complex>()).re,0,"inverse hyperbolic sin");
        System.out.println("PASS: "+checks+" physical-key legends, SHIFT token maps and trig calculations");
    }
}
