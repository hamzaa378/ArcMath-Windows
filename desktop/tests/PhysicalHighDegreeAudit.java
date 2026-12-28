package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.math.*;
import java.util.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.PhysicalEquationPrecisionAudit.fit;

public class PhysicalHighDegreeAudit {
    static BigDecimal d(String s){return new BigDecimal(s);}
    static BigDecimal[] p(String... s){return Arrays.stream(s).map(BigDecimal::new).toArray(BigDecimal[]::new);}
    static void close(double e,double v,String label){demand(Math.abs(e-v)<=Math.abs(e)*5e-13+1e-290,label+" expected "+e+" got "+v);}
    static void match(BigDecimal[] p,double[][] expected){
        Complex[] got=PhysicalPolynomialSolver.roots(p,false);
        demand(got.length==expected.length,"root count");
        boolean[] used=new boolean[got.length];
        for(double[] e:expected){
            int best=-1;double err=Double.POSITIVE_INFINITY,scale=Math.max(Math.hypot(e[0],e[1]),1e-280);
            for(int i=0;i<got.length;i++)if(!used[i]){
                double n=Math.hypot(got[i].re-e[0],got[i].im-e[1])/scale;
                if(n<err){err=n;best=i;}
            }
            demand(best>=0&&err<=5e-13,"root expected "+Arrays.toString(e)+" best error "+err+" polynomial "+Arrays.toString(p));
            used[best]=true;
        }
    }
    static String intervals(BigDecimal[] a,String op){
        // Convert unrounded decimal isolation bounds to ten significant digits
        // only for comparison in this independent test; topology is unchanged.
        String raw=PhysicalPolynomialSolver.inequality(a,op);
        var m=java.util.regex.Pattern.compile("-?[0-9]+(?:\\.[0-9]+)?(?:E[+-]?[0-9]+)?").matcher(raw);
        return m.replaceAll(x->new BigDecimal(x.group()).round(new MathContext(10)).stripTrailingZeros().toString());
    }
    static void run(Path shots){
        test("Cubic tiny real and imaginary pairs retain multiplicity and sign",()->{
            match(p("1","0","1e-60","0"),new double[][]{{0,0},{0,1e-30},{0,-1e-30}});
            match(p("1","0","-1e-60","0"),new double[][]{{0,0},{1e-30,0},{-1e-30,0}});
            demand(intervals(p("1","0","-1e-60","0"),">").equals("(-1E-30, 0) ∪ (1E-30, ∞)"),"distinct tiny bounds");
        });
        test("Quartic tiny roots, no-real case and four distinct tiny intervals",()->{
            match(p("1","0","0","0","-1e-80"),new double[][]{{1e-20,0},{-1e-20,0},{0,1e-20},{0,-1e-20}});
            double q=1e-20/Math.sqrt(2);
            match(p("1","0","0","0","1e-80"),new double[][]{{q,q},{q,-q},{-q,q},{-q,-q}});
            demand(intervals(p("1","0","0","0","1e-80"),">").equals("All Real Numbers"),"strict positive");
            demand(intervals(p("1","0","-5e-40","0","4e-80"),">").equals("(-∞, -2E-20) ∪ (-1E-20, 1E-20) ∪ (2E-20, ∞)"),"four tiny bounds");
        });
        test("Exact factor multiplicities, repeated irrational roots, isolated inequality points",()->{
            double q=Math.sqrt(2);
            match(p("1","0","-4","0","4"),new double[][]{{q,0},{q,0},{-q,0},{-q,0}});
            match(p("1","-4","6","-4","1"),new double[][]{{1,0},{1,0},{1,0},{1,0}});
            demand(intervals(p("1","-4","6","-4","1"),"<=").equals("{1}"),"point equality");
            demand(intervals(p("1","-4","6","-4","1"),">=").equals("All Real Numbers"),"nonnegative quartic");
            demand(intervals(p("1","-4","5","-2","0"),">=").contains("{1}"),"repeated midpoint");
        });
        test("Extreme scale roots within physical range and mixed-scale complex pair",()->{
            double a=Math.pow(10,160.0/3);
            match(p("1e-80","0","0","-1e80"),new double[][]{{a,0},{-a/2,a*Math.sqrt(3)/2},{-a/2,-a*Math.sqrt(3)/2}});
            match(p("1","-1e70","1","-1e-20"),new double[][]{{1e70,0},{5e-71,1e-45},{5e-71,-1e-45}});
            var e=PhysicalPolynomialSolver.cubicExtrema(p("1","0","-3e-60","0"));
            demand(e.size()==2&&!e.get(0).minimum()&&e.get(1).minimum(),"cubic extrema orientation");
            close(-1e-30,e.get(0).x().doubleValue(),"first x");
            close(2e-90,e.get(0).y().doubleValue(),"first y");
        });
        test("CW polynomial tiny three-real root key sequence and decimal extrema",()->{
            var a=cw("Equation");row(a,1);row(a,1);
            fit(a,new String[][]{{"1","0","-3e-60","0"}});
            demand(hw(a).view().lines[0].matches("x₁ = -1\\.732050808E-30"),"first x: "+hw(a).view().lines[0]);
            cap(a,"EXE");line(a,0,"x₂ = 1.732050808E-30");cap(a,"EXE");line(a,0,"x₃ = 0");
            cap(a,"EXE");line(a,0,"Local Max of y");line(a,1,"x = -1E-30");
            paintNamed(a,shots,"CW-cubic-tiny-maximum");
            cap(a,"EXE");line(a,1,"y = 2E-90");
            cap(a,"VARIABLE","OK","OK");close(2e-90,a.model().variable("A").re,"stored maximum");
        });
        test("ES cubic tiny complex roots, real root precedes imaginary pair",()->{
            var a=es(4);cap(a,"4");
            fit(a,new String[][]{{"1","0","1e-60","0"}});
            line(a,0,"X₁ = 0");cap(a,"=");line(a,0,"X₂ = 1E-30i");cap(a,"=");line(a,0,"X₃ = -1E-30i");
        });
        test("CW quartic inequality names all four distinct tiny bounds",()->{
            var a=cw("Inequality");row(a,2);row(a,0);
            fit(a,new String[][]{{"1","0","-5e-40","0","4e-80"}});
            String all=String.join(" ",hw(a).view().lines);
            demand(all.contains("-2E-20")&&all.contains("-1E-20")&&all.contains("1E-20")&&all.contains("2E-20"),"bounds: "+all);
            paintNamed(a,shots,"CW-quartic-four-tiny-bounds");
        });
    }
    static BigDecimal[] mul(BigDecimal[] p,BigDecimal[] q){
        BigDecimal[] a=new BigDecimal[p.length+q.length-1];Arrays.fill(a,BigDecimal.ZERO);
        for(int i=0;i<p.length;i++)for(int j=0;j<q.length;j++)a[i+j]=a[i+j].add(p[i].multiply(q[j]));
        return a;
    }
    static void property(){
        Random r=new Random(426231248);int cases=0,checks=0;
        for(int trial=0;trial<180;trial++){
            int[] types=switch(trial%6){case 0->new int[]{1,1,1};case 1->new int[]{1,2};case 2->new int[]{1,1,1,1};case 3->new int[]{1,1,2};case 4->new int[]{2,2};default->new int[]{1,1,1,1};};
            List<double[]> roots=new ArrayList<>();
            BigDecimal[] a={BigDecimal.ONE};
            for(int i=0;i<types.length;i++){
                BigDecimal scale=BigDecimal.ONE.scaleByPowerOfTen(trial<120?r.nextInt(13)-6:r.nextInt(41)-20);
                BigDecimal x=scale.multiply(BigDecimal.valueOf(r.nextInt(9)-4));
                if(trial%6==5&&i>0)x=BigDecimal.valueOf(roots.get(0)[0]);
                if(types[i]==1){
                    a=mul(a,new BigDecimal[]{BigDecimal.ONE,x.negate()});roots.add(new double[]{x.doubleValue(),0});
                }else{
                    BigDecimal y=scale.multiply(BigDecimal.valueOf(1+r.nextInt(5)));
                    a=mul(a,new BigDecimal[]{BigDecimal.ONE,x.multiply(BigDecimal.valueOf(-2)),x.pow(2).add(y.pow(2))});
                    roots.add(new double[]{x.doubleValue(),y.doubleValue()});roots.add(new double[]{x.doubleValue(),-y.doubleValue()});
                }
            }
            // Scope: finite decimal coefficients, within physical numeric range;
            // exact constructed factors are the reference, not firmware output.
            boolean valid=true;for(BigDecimal x:a)if(x.signum()!=0&&(x.precision()>100||Math.abs(x.precision()-x.scale()-1)>99))valid=false;
            if(!valid)continue;
            match(a,roots.toArray(double[][]::new));cases++;checks+=roots.size();
        }
        System.out.println("PASS independent factored cubic/quartic cases="+cases+"; roots="+checks);
    }
    public static void main(String[] args)throws Exception{
        Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->run(shots));
        property();
        System.out.println("Physical high degree "+passed+"/"+(passed+failures.size()));
        System.exit(failures.isEmpty()?0:1);
    }
}
