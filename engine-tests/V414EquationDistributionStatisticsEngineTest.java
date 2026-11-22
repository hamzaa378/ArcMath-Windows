import com.novacalc.app.math.*;
import java.util.*;

/** Deterministic boundary cases; calculations never touch a legacy parser. */
public final class V414EquationDistributionStatisticsEngineTest {
    static int checks;
    static void ok(boolean b,String message){checks++;if(!b)throw new AssertionError(message);}
    static void near(double actual,double expected,double tolerance,String message){
        ok(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,
            message+" expected="+expected+" actual="+actual);
    }
    static void error(Runnable task,String message){
        try{task.run();throw new AssertionError("Expected error: "+message);}
        catch(IllegalArgumentException expected){checks++;}
    }
    static String glyphs(NaturalMathLayout.Plan plan){StringBuilder b=new StringBuilder();
        for(NaturalMathLayout.Glyph glyph:plan.glyphs)b.append(glyph.text);return b.toString();}
    public static void main(String[] args){
        Map<String,Complex> memory=new HashMap<>();
        memory.put("y",Complex.real(2));memory.put("c",Complex.real(-6));
        EquationSolver.Result implicit=EquationSolver.solve("xy+C=0","x",1,Expression.Angle.DEG,memory,100);
        ok(implicit.converged,"solver adjacent variables converge through AST");
        near(implicit.root,3,1e-8,"solver adjacent variables value");
        near(implicit.residual,0,1e-8,"solver left-minus-right residual");
        EquationSolver.Result impossible=EquationSolver.solve("x^2+1=0","x",1,
            Expression.Angle.DEG,memory,100);
        ok(!impossible.converged,"no invented real root for x²+1");
        ok(Double.isFinite(impossible.root),"failure retains a finite iterate");
        error(()->EquationSolver.solve("x=1=2","x",1,Expression.Angle.DEG,memory,100),"reject two equals signs");
        error(()->EquationSolver.solve("x^2-1","w",1,Expression.Angle.DEG,memory,100),"unsupported target");
        near(CWMath.normalPdf(36,35,2),Math.exp(-.125)/(2*Math.sqrt(2*Math.PI)),1e-12,"Normal PD");
        near(CWMath.normalCdf(-1.96,1.96,0,1),.9500042,1e-5,"Normal CD");
        near(CWMath.inverseNormal(.975,0,1),1.9599639845,1e-5,"Inverse normal left-tail");
        error(()->CWMath.normalPdf(1,0,0),"zero standard deviation");
        error(()->CWMath.inverseNormal(-.1,0,1),"invalid inverse area");
        error(()->CWMath.normalCdf(2,1,0,1),"reversed normal bounds");
        DistributionList list=new DistributionList(DistributionList.Kind.BINOMIAL_CD);
        for(String item:new String[]{"2.0","3","4","5"})list.set(list.rows()-1,item);
        // Data rows are appended automatically by EXE, so use a clean list for a four-row example.
        DistributionList table=new DistributionList(DistributionList.Kind.BINOMIAL_CD);
        for(String item:new String[]{"2.0","3","4","5"}){table.insert(item);table.exe();}
        ok(table.values().equals(Arrays.asList(2,3,4,5)),"four integer-equivalent x-values retained");
        table.calculateBinomial(5,.5,new DisplayFormat());
        for(int i=0;i<4;i++)near(Double.parseDouble(table.probabilityAt(i)),
            new double[]{.5,.8125,.96875,1}[i],1e-10,"binomial CD row "+i);
        table.select(0);table.insert("-1");table.exe();
        table.calculateBinomial(5,.5,new DisplayFormat());
        ok("ERROR".equals(table.probabilityAt(0)),"invalid x reports ERROR in its own P cell");
        ok(Double.parseDouble(table.probabilityAt(1))>.8,"valid rows still calculated");
        StatisticsTable stats=new StatisticsTable(true,false,true);
        stats.set(0,0,2);stats.set(0,1,3);stats.set(1,0,4);stats.set(1,1,1);
        near(stats.summary().n,4,0,"frequency-weighted count");
        near(stats.summary().meanX,2.5,1e-12,"frequency-weighted mean");
        stats.select(0,0);stats.deleteRow();
        near(stats.value(0,0),4,1e-12,"DEL removes entire observation row");
        near(stats.summary().meanX,4,1e-12,"stats recomputed after row delete");
        StatisticsTable pair=new StatisticsTable(true,true,false);
        pair.set(0,0,1);pair.set(0,1,3);
        pair.set(1,0,2);pair.set(1,1,5);
        pair.set(2,0,3);pair.set(2,1,7);
        double[] reg=pair.regression("LINEAR");
        near(reg[0],1,1e-12,"linear regression intercept");
        near(reg[1],2,1e-12,"linear regression slope");
        near(reg[2],1,1e-12,"linear regression r");
        ok(glyphs(NaturalMathLayout.layoutResult("exp(1)",22)).equals("e"),"e constant glyph");
        ok(glyphs(NaturalMathLayout.layoutResult("exp(3)",22)).contains("3"),"e power exponent retained");
        ok(NaturalMathLayout.layout("exp(1)",4,22).stops.size()>0,"constant editable caret anchors");
        ok(glyphs(NaturalMathLayout.layoutResult("2E-3",22)).contains("10"),"scientific ten power glyph");
        near(Expression.eval("exp(1)",Expression.Angle.DEG).re,Math.E,1e-12,"Euler source still evaluated with AST");
        near(Expression.eval("10^(3)",Expression.Angle.DEG).re,1000,1e-12,"base-ten power still AST");
        System.out.println("PASS: "+checks+" v4.14 numerical, statistics and LCD-symbol engine assertions");
    }
}
