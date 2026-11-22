import com.novacalc.app.math.BaseNMath;
import com.novacalc.app.math.BaseNPhysical;
import com.novacalc.app.math.BaseNCalculator;
import com.novacalc.app.math.NumberTable;

public final class BaseNAndTableParityTest {
    static int count=0;
    static void check(boolean b,String title){count++;if(!b)throw new AssertionError(title);}
    static void fail(Runnable run,String title){count++;try{run.run();throw new AssertionError("Expected failure: "+title);}catch(ArithmeticException|IllegalArgumentException okay) {}}
    public static void main(String[] args){
        check(BaseNPhysical.bits(BaseNMath.Base.BIN,false)==16,"ES Bin = 16 bits");
        check(BaseNPhysical.bits(BaseNMath.Base.BIN,true)==32,"CW Bin = 32 bits");
        for(boolean cw:new boolean[]{false,true}){
            BaseNCalculator b=new BaseNCalculator(cw);
            check(b.base()==BaseNMath.Base.DEC,"default decimal");
            check(b.answer().equals("0"),"decimal zero");
            b.choose(BaseNMath.Base.BIN);
            check(b.answer().length()==(cw?32:16),"binary full LCD width");
            b.insert("1");b.insert("1");b.insert("+");b.insert("1");
            check(b.expression().equals("11+1"),"live input expression");
            check(b.execute()==4,"11b+1b = 100b");
            check(b.answer().endsWith("0100"),"binary answer padded");
            b.choose(BaseNMath.Base.HEX);
            check(b.answer().equals("00000004"),"binary converted to hexadecimal");
            b.clearEntry();b.insert("F");b.insert("F");b.insert("+");b.insert("1");
            check(b.execute()==256,"FF+1 hex");
            check(b.answer().equals("00000100"),"hex fixed-width");
            b.choose(BaseNMath.Base.DEC);check(b.answer().equals("256"),"dec convert");
            b.cycle();check(b.base()==BaseNMath.Base.HEX,"CW cycle stage 1");
            b.cycle();check(b.base()==BaseNMath.Base.BIN,"CW cycle stage 2");
            b.cycle();check(b.base()==BaseNMath.Base.OCT,"CW cycle stage 3");
            b.cycle();check(b.base()==BaseNMath.Base.DEC,"CW cycle stage 4");
            b.clearEntry();b.insert("2");b.insert("5");b.backspace();
            check(b.expression().equals("2"),"DEL edits input");
            b.clear();check(b.answer().equals("0"),"AC shows zero");
        }
        check(BaseNPhysical.pad(-1,BaseNMath.Base.HEX,false).equals("FFFFFFFF"),"twos complement hex");
        check(BaseNPhysical.pad(-1,BaseNMath.Base.BIN,false).equals("1111111111111111"),"negative ES Bin 16");
        check(BaseNPhysical.pad(-1,BaseNMath.Base.BIN,true).length()==32,"negative CW Bin 32");
        check(BaseNPhysical.pad(-1,BaseNMath.Base.OCT,false).equals("37777777777"),"negative oct 11");
        check(BaseNPhysical.word("8000",BaseNMath.Base.HEX,false)==32768,"hex word");
        check(BaseNPhysical.word("1111111111111111",BaseNMath.Base.BIN,false)==-1,"ES signed 16b");
        check(BaseNPhysical.word("1000000000000000",BaseNMath.Base.BIN,false)==-32768,"ES min signed");
        fail(()->BaseNPhysical.word("10000000000000000",BaseNMath.Base.BIN,false),"ES bin over 16 bits");
        check(BaseNPhysical.word("10000000000000000",BaseNMath.Base.BIN,true)==65536,"CW 17-bit number");
        fail(()->BaseNPhysical.checked(32768,BaseNMath.Base.BIN,false),"ES signed max");
        fail(()->BaseNPhysical.checked(2147483648L,BaseNMath.Base.DEC,true),"CW signed overflow");
        check(BaseNPhysical.evaluate("d(10)+h(10)+b(10)+o(10)",BaseNMath.Base.DEC,true)==36,"mixed base prefix");
        check(BaseNPhysical.evaluate("NOT(1010)",BaseNMath.Base.BIN,false)==-11,"ES logical not");
        check(BaseNPhysical.evaluate("1010 AND 1100",BaseNMath.Base.BIN,false)==8,"ES logical and");
        check(BaseNPhysical.evaluate("1011 OR 11010",BaseNMath.Base.BIN,true)==27,"CW logical or");
        check(BaseNPhysical.evaluate("1010 XOR 1100",BaseNMath.Base.BIN,false)==6,"xor");
        check(BaseNPhysical.evaluate("1111 XNOR 101",BaseNMath.Base.BIN,false)==-11,"xnor two complement");
        check(BaseNPhysical.evaluate("Neg(101101)",BaseNMath.Base.BIN,false)==-45,"Neg two complement");
        check(BaseNPhysical.evaluate("F/2",BaseNMath.Base.HEX,true)==7,"fraction truncated");
        fail(()->BaseNPhysical.evaluate("1/0",BaseNMath.Base.DEC,true),"division by zero");
        fail(()->BaseNPhysical.evaluate("1.5",BaseNMath.Base.DEC,true),"no fractional input");
        fail(()->BaseNPhysical.evaluate("2",BaseNMath.Base.BIN,false),"invalid binary digit");
        check(BaseNPhysical.evaluate("32767+1",BaseNMath.Base.DEC,true)==32768,"valid decimal arithmetic");
        fail(()->BaseNPhysical.evaluate("2147483647+1",BaseNMath.Base.DEC,true),"overflow");
        check(BaseNPhysical.evaluate("FF+1",BaseNMath.Base.HEX,false)==256,"hex direct expression");
        BaseNCalculator hexdigits=new BaseNCalculator(true);
        hexdigits.choose(BaseNMath.Base.HEX);
        for(String digit:new String[]{"A","B","C","D","E","F"})hexdigits.insert(digit);
        check(hexdigits.expression().equals("ABCDEF"),"hex A-F all accessible");
        check(hexdigits.execute()==0xABCDEF,"hex letter input evaluates");
        BaseNCalculator es=new BaseNCalculator(false);
        es.choose(BaseNMath.Base.BIN);fail(()->es.insert("2"),"invalid key in bin");
        fail(()->es.insert("."),"no decimals in base");
        es.insert("1");es.insert("0");es.execute();es.choose(BaseNMath.Base.DEC);
        check(es.value()==2,"same signed value after base change");
        es.clearEntry();es.insert("32768");es.execute();fail(()->es.choose(BaseNMath.Base.BIN),"ES bin conversion range");
        check(es.base()==BaseNMath.Base.DEC,"conversion error preserves original radix");
        String[][] table={{"0","1"},{"1","2"},{"2","5"},{"3","10"},{"4","17"},{"5","26"}};
        NumberTable t=new NumberTable(table,false);
        check(t.columns()==2&&!t.dual(),"ES single function table");
        check(t.rows()==6&&t.header(1).equals("f(x)"),"table header/count");
        t.move("DOWN");t.move("DOWN");t.move("DOWN");
        check(t.row()==3&&t.firstVisibleRow()==2,"scrolling table viewport");
        t.move("RIGHT");check(t.col()==1&&t.value(3,1).equals("10"),"select value");
        t.select(100,100);check(t.row()==5&&t.col()==1,"navigation clamps to last row");
        t.move("DOWN");check(t.row()==5,"last-row clamp");
        t.move("UP");check(t.row()==4,"moving up");
        String[][] duo={{"0","1","0"},{"1","2","1"}};
        NumberTable cw=new NumberTable(duo,true);
        check(cw.columns()==3&&cw.header(2).equals("g(x)"),"CW dual functions");
        cw.move("RIGHT");cw.move("RIGHT");check(cw.col()==2,"third column");
        fail(()->new NumberTable(duo,false),"ES cannot use second function column");
        fail(()->new NumberTable(new String[0][],true),"empty table");
        System.out.println("PASS: "+count+" Base-N and TABLE physical-mode assertions");
    }
}
