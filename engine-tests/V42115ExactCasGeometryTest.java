import com.novacalc.app.math.*;
import java.util.*;
public final class V42115ExactCasGeometryTest {
    private static int checks;
    static void yes(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
    static void near(double a,double b,double tol,String why){yes(Double.isFinite(a)&&Math.abs(a-b)<=tol,why+" expected "+b+", got "+a);}
    static void bad(Runnable r,String why){boolean threw=false;try{r.run();}catch(RuntimeException ex){threw=true;}yes(threw,why);}
    public static void main(String[] args){
        for(String polynomial:new String[]{"x^2-1","(x-1)^2","x^2-0.25","2*x^2+4*x+2","x^3-x","x^2+1"}){
            String factor=AdvancedPolynomialCas.solve("FACTOR_RATIONAL",polynomial,"");
            yes(factor.length()>0&&factor.contains("Exact rational factors"),"factor output "+polynomial);
        }
        yes(AdvancedPolynomialCas.factorRational(AdvancedPolynomialCas.parse("(x-1)^2")).contains("(x - 1) * (x - 1)"),"multiplicity");
        yes(AdvancedPolynomialCas.factorRational(AdvancedPolynomialCas.parse("x^2+1")).contains("no rational"),"real-irreducible quadratic");
        yes(AdvancedPolynomialCas.factorRational(AdvancedPolynomialCas.parse("x^2-0.25")).contains("1/2"),"rational roots");
        yes(AdvancedPolynomialCas.factorRational(AdvancedPolynomialCas.parse("x^3-x")).contains("(x)"),"zero root");
        bad(()->AdvancedPolynomialCas.solve("FACTOR_RATIONAL","1000001*x+1",""),"bounded search rejects giant endpoints");
        Random random=new Random(42115);
        for(int i=0;i<125;i++){
            int a=random.nextInt(11)-5,b=random.nextInt(11)-5,c=random.nextInt(11)-5;
            int leading=random.nextBoolean()?1:2;
            String polynomial=leading+"*(x-("+a+"))*(x-("+b+"))*(x-("+c+"))";
            AdvancedPolynomialCas.Poly source=AdvancedPolynomialCas.parse(polynomial);
            String factored=AdvancedPolynomialCas.factorRational(source);
            AdvancedPolynomialCas.Poly rebuilt=AdvancedPolynomialCas.parse(factored);
            for(int j=-3;j<=3;j++)near(source.evaluate(j),rebuilt.evaluate(j),1e-11,
                "exact rational factor roundtrip case "+i+" at x="+j);
        }
        AdvancedGeometryScene geo=new AdvancedGeometryScene();
        geo.putPoint("A",0,0);geo.putPoint("B",-3,0);geo.putPoint("C",3,0);
        geo.constructCircleLineIntersection("A","B","C",2,1,"I");
        geo.constructCircleLineIntersection("A","B","C",2,-1,"J");
        near(geo.point("I").x,2,1e-10,"positive line branch");
        near(geo.point("J").x,-2,1e-10,"negative line branch");
        yes(!geo.isEditablePoint("I"),"dependent point locked");
        geo.putPoint("A",0,1);
        near(geo.point("I").x,Math.sqrt(3),1e-10,"moving circle center updates line intersection");
        String stable=geo.save();
        bad(()->geo.putPoint("A",0,4),"disjoint geometry move rejected");
        yes(stable.equals(geo.save()),"invalid move rolls back every dependent position");
        yes(stable.startsWith("AGG3"),"new version for advanced geometry");
        AdvancedGeometryScene restored=AdvancedGeometryScene.load(stable);
        yes(stable.equals(restored.save()),"new geometry save/load exact");
        restored.putPoint("A",0,0);
        near(restored.point("I").x,2,1e-10,"restored derived line intersection live");
        AdvancedGeometryScene tangent=new AdvancedGeometryScene();
        tangent.putPoint("O",0,0);tangent.putPoint("P",-3,2);tangent.putPoint("Q",3,2);
        tangent.constructCircleLineIntersection("O","P","Q",2,1,"T");
        near(tangent.point("T").y,2,1e-10,"circle line tangent");
        AdvancedGeometryScene circles=new AdvancedGeometryScene();
        circles.putPoint("A",0,0);circles.putPoint("B",4,0);
        circles.constructCircleCircleIntersection("A","B",3,3,1,"U");
        circles.constructCircleCircleIntersection("A","B",3,3,-1,"V");
        near(circles.point("U").x,2,1e-10,"circle intersection x");
        near(circles.point("U").y,Math.sqrt(5),1e-10,"circle + branch y");
        near(circles.point("V").y,-Math.sqrt(5),1e-10,"circle - branch y");
        circles.putPoint("B",5,0);
        near(circles.point("U").x,2.5,1e-10,"moving circle center updates derived point");
        String cc=circles.save();
        yes(AdvancedGeometryScene.load(cc).save().equals(cc),"circle-circle snapshotted");
        bad(()->circles.putPoint("B",7,0),"disjoint moving circles guarded");
        yes(circles.save().equals(cc),"circle move rollback");
        bad(()->circles.constructCircleCircleIntersection("A","B",3,3,0,"W"),"invalid branch guarded");
        AdvancedGeometryScene legacy=new AdvancedGeometryScene();legacy.putPoint("A",0,0);legacy.putPoint("B",2,2);
        legacy.constructMidpoint("A","B","M");
        String legacySave=legacy.save();
        yes(legacySave.startsWith("AGG2"),"original geometry format retained for legacy rules");
        yes(legacySave.equals(AdvancedGeometryScene.load(legacySave).save()),"older geometry roundtrip");
        System.out.println("PASS: "+checks+" v4.21.15 exact CAS factors and dependent circle geometry assertions");
    }
}
