import com.novacalc.app.math.*;
/** Boundary failures must be atomic and recoverable for both original modes. */
public final class BaseNCrashEdgeTest {
    static int count;
    static void ok(boolean v,String why){count++;if(!v)throw new AssertionError(why);}
    static void throwsRuntime(Runnable r,String why){
        boolean raised=false;try{r.run();}catch(RuntimeException expected){raised=true;}
        ok(raised,why);
    }
    public static void main(String[] a){
        for(boolean cw:new boolean[]{false,true}){
            BaseNCalculator b=new BaseNCalculator(cw);
            b.insert("100");ok(b.execute()==100,"integer calculation");
            String previous=b.answer();
            throwsRuntime(()->b.insert("8".repeat(181)),"overlong token rejected");
            ok(previous.equals(b.answer())&&b.showingResult(),"invalid input did not erase Ans");
            b.insert("+");b.insert("1");ok(b.execute()==101,"continuation after failed key");
            b.clear();b.insert("2147483647");b.insert("+");b.insert("1");
            throwsRuntime(b::execute,"signed overflow signalled");
            ok(!b.showingResult()&&b.expression().endsWith("1"),"overflow preserves correctable input");
            b.clear();b.insert("1");b.insert("/");b.insert("0");
            throwsRuntime(b::execute,"division by zero signalled");
            b.clear();b.choose(BaseNMath.Base.HEX);b.insert("FF");
            ok(b.execute()==255,"hex valid");
            throwsRuntime(()->b.insert("Z".repeat(190)),"oversize hex expression rejected");
            ok(b.value()==255&&b.showingResult(),"hex result persists");
            b.choose(BaseNMath.Base.BIN);
            ok(b.value()==255,"valid binary conversion");
            String binary=b.answer();
            ok(binary.length()==(cw?32:16),"physical binary digit width");
            throwsRuntime(()->b.insert("2"),"binary rejects digit 2");
            ok(binary.equals(b.answer())&&b.showingResult(),"invalid binary digit does not modify result");
            b.clear();b.insert("1");ok(b.execute()==1,"recovers from prior errors");
            b.choose(BaseNMath.Base.DEC);b.clear();b.insert("-2147483648");
            ok(b.execute()==Integer.MIN_VALUE,"signed decimal minimum");
            if(cw){b.choose(BaseNMath.Base.BIN);ok(b.base()==BaseNMath.Base.BIN,"CW binary uses 32-bit word");}
            else{throwsRuntime(()->b.choose(BaseNMath.Base.BIN),"ES binary rejects out-of-range signed result");
                ok(b.base()==BaseNMath.Base.DEC,"failed base switch leaves prior base active");}
        }
        System.out.println("PASS: "+count+" Base-N boundaries, atomic-input and recovery checks");
    }
}
