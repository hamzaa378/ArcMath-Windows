package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.Random;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;

public class PhysicalEquationPrecisionAudit {
    static BigDecimal d(String n){return new BigDecimal(n);}
    static void nearDecimal(BigDecimal expected,BigDecimal got,String label){
        demand(expected.compareTo(got)==0,label+": "+expected+" vs "+got);
    }
    static void fit(SwingLauncher a,String[][] data){
        CalculatorGrid g=hw(a).androidFlow().grid();
        for(int r=0;r<data.length;r++)for(int c=0;c<data[r].length;c++)g.set(r,c,data[r][c]);
        cap(a,a.model().cwLayout()?"EXE":"=");
    }
    static void run(Path shots){
        test("CW simultaneous equation solves widely differing row scales and large RHS",()->{
            var a=cw("Equation");row(a,0);row(a,0);
            fit(a,new String[][]{{"1e-90","0","1e-70"},{"0","1e90","2e90"}});
            line(a,0,"x = 1E+20");cap(a,"EXE");line(a,0,"y = 2");
            paintNamed(a,shots,"CW-equation-scaled");
        });
        test("CW near dependent exact decimal equations retain the small independent coefficient",()->{
            var a=cw("Equation");row(a,0);row(a,0);
            fit(a,new String[][]{{"1","1","2"},{"1","1.00000000000000000001","2.00000000000000000001"}});
            line(a,0,"x = 1");cap(a,"EXE");line(a,0,"y = 1");
        });
        test("CW singular system distinguishes no solution and infinite solutions",()->{
            var a=cw("Equation");row(a,0);row(a,0);
            fit(a,new String[][]{{"1","1","2"},{"2","2","5"}});
            line(a,0,"No Solution");cap(a,"BACK");
            fit(a,new String[][]{{"1","1","2"},{"2","2","4"}});
            line(a,0,"Infinite Solution");
        });
        test("CW Ratio saves original 23-digit result and does not round the working value",()->{
            var a=cw("Ratio");row(a,0);
            sequence(a,"EXE","100000000000000000001","1","1");
            cap(a,"EXE","VARIABLE","OK","OK");
            nearDecimal(d("100000000000000000001"),a.model().variable("A").decimalValue(),"Ratio stored A");
        });
        test("CW quadratic tiny distinct real roots stay separate",()->{
            var a=cw("Equation");row(a,1);row(a,0);
            fit(a,new String[][]{{"1","0","-1e-60"}});
            line(a,0,"x₁ = 1E-30");cap(a,"EXE");line(a,0,"x₂ = -1E-30");
        });
        test("CW quadratic tiny imaginary roots are not rounded away",()->{
            var a=cw("Equation");row(a,1);row(a,0);
            fit(a,new String[][]{{"1","0","1e-60"}});
            line(a,0,"x₁ = 1E-30i");cap(a,"EXE");line(a,0,"x₂ = -1E-30i");
        });
        test("CW polynomial complex default polar format and rectangular conversion",()->{
            var a=cw("Equation");a.model().setComplexPolar(true);row(a,1);row(a,0);
            sequence(a,"EXE","1","0","1");cap(a,"EXE");
            demand(hw(a).view().lines[0].contains("1∠90"),"polar output: "+hw(a).view().lines[0]);
            paintNamed(a,shots,"CW-polynomial-polar-default");
            cap(a,"FORMAT");row(a,0);line(a,0,"x₁ = i");
            cap(a,"FORMAT");row(a,1);demand(hw(a).view().lines[0].contains("1∠90"),"toggle polar");
        });
        test("ES manual repeated surd root is provably repeated rather than a spurious complex pair",()->{
            var a=es(4);cap(a,"3");sequence(a,"=","1");
            cap(a,"(-)","2","√","2",")","=","2","=","=");
            demand(hw(a).view().lines[0].equals("X = √2"),"manual repeated root: "+hw(a).view().lines[0]);
            paintNamed(a,shots,"ES-proven-repeated-root");
        });
        test("ES manual cubic example follows documented root-page sequence",()->{
            var a=es(4);cap(a,"4");sequence(a,"=","1","-2","-1","2");cap(a,"=");
            line(a,0,"X₁ = -1");cap(a,"=");line(a,0,"X₂ = 2");cap(a,"=");line(a,0,"X₃ = 1");
        });
        test("CW cubic repeated roots appear once, with the two distinct real solutions",()->{
            var a=cw("Equation");row(a,1);row(a,1);sequence(a,"EXE","1","-8","21","-18");cap(a,"EXE");
            line(a,0,"x₁ = 2");cap(a,"EXE");line(a,0,"x₂ = 3");
            cap(a,"EXE");demand(!hw(a).view().lines[0].startsWith("x₃"),"duplicate cubic root page");
        });
        test("CW inequality with tiny separate roots and small nonzero imaginary pair",()->{
            var a=cw("Inequality");row(a,0);row(a,1);
            fit(a,new String[][]{{"1","0","-1e-60"}});
            demand(String.join(" ",hw(a).view().lines).contains("-1E-30")&&String.join(" ",hw(a).view().lines).contains("1E-30"),"distinct bounds "+String.join(" | ",hw(a).view().lines));
            paintNamed(a,shots,"CW-small-inequality-bounds");
            cap(a,"BACK");fit(a,new String[][]{{"1","0","1e-60"}});
            demand(String.join(" ",hw(a).view().lines).contains("No Solution"),"positive polynomial has no x with y<0");
        });
    }
    static void property(){
        Random r=new Random(426231228);int comparisons=0;
        for(int t=0;t<400;t++){
            int n=2+r.nextInt(3);
            BigDecimal[][] a=new BigDecimal[n][n];BigDecimal[] b=new BigDecimal[n],x=new BigDecimal[n];
            for(int i=0;i<n;i++)x[i]=BigDecimal.valueOf(r.nextInt(19)-9);
            for(int i=0;i<n;i++){
                BigDecimal rowScale=BigDecimal.ONE.scaleByPowerOfTen(r.nextInt(181)-90);
                b[i]=BigDecimal.ZERO;
                for(int j=0;j<n;j++){
                    int k=i==j?1+r.nextInt(7):j>i?r.nextInt(9)-4:0;
                    a[i][j]=rowScale.multiply(BigDecimal.valueOf(k));
                    b[i]=b[i].add(a[i][j].multiply(x[j]));
                }
            }
            var solved=EquationMath.solveDecimal(a,b);
            demand(solved.type()==EquationMath.Solution.Type.UNIQUE,"known invertible triangular system");
            for(int i=0;i<n;i++){nearDecimal(x[i],solved.values()[i],"trial "+t+" root "+i);comparisons++;}
        }
        for(int t=0;t<500;t++){
            BigDecimal scale=BigDecimal.ONE.scaleByPowerOfTen(r.nextInt(81)-40);
            int x=1+r.nextInt(100),y=x+1+r.nextInt(100),a=1+r.nextInt(9);
            BigDecimal u=scale.multiply(BigDecimal.valueOf(x)),v=scale.multiply(BigDecimal.valueOf(y)),lead=BigDecimal.valueOf(a);
            var sol=PolynomialMath.quadraticDecimal(lead,lead.multiply(u.add(v)).negate(),lead.multiply(u).multiply(v),false);
            demand(!sol.repeated(),"distinct constructed roots");
            nearDecimal(v,sol.roots()[0].decimalValue(),"quadratic high root");nearDecimal(u,sol.roots()[1].decimalValue(),"quadratic low root");comparisons+=2;
        }
        System.out.println("PASS independent constructed equation roots: "+comparisons);
    }
    public static void main(String[] args)throws Exception{
        Path shots=args.length>0?Files.createDirectories(Path.of(args[0])):null;
        SwingUtilities.invokeAndWait(()->run(shots));
        property();
        System.out.println("Physical equation "+passed+"/"+(passed+failures.size()));
        System.exit(failures.isEmpty()?0:1);
    }
}
