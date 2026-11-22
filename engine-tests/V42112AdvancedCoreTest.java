import com.novacalc.app.math.*;
import java.util.*;

public final class V42112AdvancedCoreTest {
    private static int checks;
    private static void ok(boolean v,String message){checks++;if(!v)throw new AssertionError(message);}
    private static void near(double got,double expected,double tolerance,String message){
        ok(Double.isFinite(got)&&Math.abs(got-expected)<=tolerance,message+": "+got+" vs "+expected);
    }
    private static void reject(Runnable op,String message){
        checks++;try{op.run();}catch(RuntimeException expected){return;}throw new AssertionError("Expected rejection: "+message);
    }
    private static void cas(){
        ok(AdvancedPolynomialCas.parse("(x+1)^2-x^2").format().equals("2x + 1"),"simplify square");
        ok(AdvancedPolynomialCas.solve("INTEGRATE","6*x^2+2*x","").contains("2x^3 + x^2"),"exact integral");
        ok(AdvancedPolynomialCas.solve("DIFFERENTIATE","1/3*x^3","").contains("x^2"),"exact rational derivative");
        ok(AdvancedPolynomialCas.solve("DIVIDE","x^3-1","x-1").contains("x^2 + x + 1"),"long division");
        ok(AdvancedPolynomialCas.solve("ROOTS","x^2-5*x+6","").contains("2.0"),"quadratic roots");
        ok(AdvancedPolynomialCas.solve("ROOTS","x-3","").contains("3"),"linear root");
        near(AdvancedPolynomialCas.parse("(x+2)*(x-1)").evaluate(3),10,1e-10,"evaluation");
        reject(()->AdvancedPolynomialCas.parse("sin(x)"),"unsupported transcendental");
        reject(()->AdvancedPolynomialCas.parse("x^13"),"bounded degree");
        reject(()->AdvancedPolynomialCas.parse("1/(x+1)"),"rational expression unsupported");
        reject(()->AdvancedPolynomialCas.parse("x^(-1)"),"negative exponent");
        reject(()->AdvancedPolynomialCas.parse("((x)"),"missing paren");
        Random random=new Random(42112);
        for(int i=0;i<700;i++){
            int a=random.nextInt(20)-10,b=random.nextInt(20)-10,c=random.nextInt(20)-10;
            AdvancedPolynomialCas.Poly p=AdvancedPolynomialCas.parse(a+"*x^2+"+b+"*x+"+c);
            double x=(random.nextDouble()-.5)*10;
            near(p.evaluate(x),a*x*x+b*x+c,1e-8,"polynomial evaluation "+i);
            near(p.derivative().evaluate(x),2*a*x+b,1e-8,"polynomial derivative "+i);
            near(p.antiderivative().derivative().evaluate(x),p.evaluate(x),1e-8,"polynomial integral "+i);
        }
    }
    private static void derivatives(){
        ok(AdvancedSymbolicDerivative.derivative("sin(x^2)").contains("cos"),"trig chain rule");
        near(AdvancedSymbolicDerivative.at("sin(x^2)",1),2*Math.cos(1),1e-9,"chain derivative");
        near(AdvancedSymbolicDerivative.at("exp(2*x)+log(x)",2),
            2*Math.exp(4)+1/(2*Math.log(10)),1e-8,"exp and base-10 logarithm");
        near(AdvancedSymbolicDerivative.at("(x^2+1)/(x+2)",1),
            ((2*1)*(1+2)-(1+1)*1)/(3.0*3),1e-8,"quotient rule");
        near(AdvancedSymbolicDerivative.at("sqrt(x^2+4)",2),2/Math.sqrt(8),1e-9,"sqrt chain");
        near(AdvancedSymbolicDerivative.at("ln(x)",3),1/3.0,1e-9,"natural log derivative");
        reject(()->AdvancedSymbolicDerivative.derivative("unknown(x)"),"unsupported function");
        reject(()->AdvancedSymbolicDerivative.derivative("sin(x"),"unclosed expression");
        Random random=new Random(5512);
        String[] functions={"sin(x^2)","cos(x)","exp(x)","ln(x+3)","sqrt(x+5)",
            "(x^2+1)/(x+4)","tan(x/3)","atan(x)"};
        for(int i=0;i<400;i++){
            String f=functions[i%functions.length];double x=random.nextDouble()*3;
            double h=1e-5;
            Map<String,Complex> variables=new HashMap<>();variables.put("x",Complex.real(x+h));
            double plus=Expression.eval(f,Expression.Angle.RAD,variables).re;
            variables.put("x",Complex.real(x-h));
            double minus=Expression.eval(f,Expression.Angle.RAD,variables).re;
            near(AdvancedSymbolicDerivative.at(f,x),(plus-minus)/(2*h),1e-5,"numeric derivative cross-check "+i);
        }
    }
    private static void scripts(){
        AdvancedMathScript.Result sample=AdvancedMathScript.run(AdvancedMathScript.example(),Expression.Angle.RAD,Collections.emptyMap());
        ok(sample.plots.size()==1,"script emits a plot");
        ok(AdvancedMathScript.run("plot 1/x",Expression.Angle.RAD,null).plots.size()==1,
                "plot tolerates an isolated undefined point");
        ok(AdvancedMathScript.run("plot sqrt(x)",Expression.Angle.RAD,null).plots.size()==1,
                "plot tolerates a restricted real domain");
        reject(()->AdvancedMathScript.run("plot completely_unknown(x)",Expression.Angle.RAD,null),
                "invalid graph expressions are rejected");
        ok(sample.plots.get(0).contains("(2.0)"),"plot freezes local program values");
        AdvancedMathScript.Result conditional=AdvancedMathScript.run(
            "let q = 0\nif 2 > 3\nlet q = 11\nelse\nlet q = 19\nend\nprint q",
            Expression.Angle.RAD,Collections.emptyMap());
        near(conditional.variables.get("q"),19,1e-10,"conditional else branch");
        AdvancedMathScript.Result nestedIf=AdvancedMathScript.run(
            "let v = 0\nfor i from 1 to 5 step 1\nif i >= 3\nlet v = v+i\nend\nend\nprint v",
            Expression.Angle.RAD,Collections.emptyMap());
        near(nestedIf.variables.get("v"),12,1e-10,"if inside for");
        reject(()->AdvancedMathScript.run("if 1\nprint 2",Expression.Angle.RAD,null),"unclosed if");
        ok(sample.tableCsv.split("\n").length>=6,"script emits CSV");
        ok(sample.text.contains("a*i = 10.0"),"loop result");
        AdvancedMathScript.Result nested=AdvancedMathScript.run(
            "let t = 0\nfor i from 1 to 3 step 1\nfor j from 1 to 2 step 1\nlet t = t+1\nend\nend\nprint t",
            Expression.Angle.RAD,Collections.emptyMap());
        near(nested.variables.get("t"),6,1e-10,"nested loop iterations");
        reject(()->AdvancedMathScript.run("for i from 1 to 800 step 1\nprint i\nend",Expression.Angle.RAD,null),"bounded loops");
        reject(()->AdvancedMathScript.run("for i from 1 to 2 step 1\nprint i",Expression.Angle.RAD,null),"unclosed loop");
        reject(()->AdvancedMathScript.run("print 1\nend",Expression.Angle.RAD,null),"stray end");
        reject(()->AdvancedMathScript.run("import java.io.File",Expression.Angle.RAD,null),"no arbitrary commands");
        reject(()->AdvancedMathScript.run("assert 0",Expression.Angle.RAD,null),"assertion");
        reject(()->AdvancedMathScript.run("table x from 0 to 9000 step 1",Expression.Angle.RAD,null),"table output bound");
        Map<String,Complex> seed=new HashMap<>();seed.put("z",Complex.real(13));
        AdvancedMathScript.run("let z = 15\nprint z",Expression.Angle.RAD,seed);
        near(seed.get("z").re,13,1e-10,"scripts cannot mutate caller variables");
    }
    private static void geometry(){
        AdvancedGeometryScene scene=new AdvancedGeometryScene();
        scene.putPoint("A",0,0);scene.putPoint("B",4,0);scene.putPoint("C",0,3);scene.putPoint("D",4,3);
        scene.addSegment("A","B");scene.addCircle("A",2);
        near(scene.distance("A","C"),3,1e-10,"distance");
        near(scene.angle("B","A","C"),90,1e-10,"right angle");
        near(scene.triangleArea("A","B","C"),6,1e-10,"triangle area");
        AdvancedGeometryScene.Point middle=scene.midpoint("A","B","M");
        near(middle.x,2,1e-10,"midpoint x");
        scene.addConstructed(middle);
        near(scene.centroid("A","B","C","G").y,1,1e-10,"centroid y");
        near(scene.lineIntersection("A","D","B","C","I").x,2,1e-10,"intersection x");
        near(scene.lineIntersection("A","D","B","C","I").y,1.5,1e-10,"intersection y");
        near(scene.rotate("B","A",90,"R").y,4,1e-9,"rotation");
        near(scene.translate("A",2,5,"T").y,5,1e-10,"translation");
        scene.constructMidpoint("A","B","J");
        near(scene.point("J").x,2,1e-10,"derived midpoint first position");
        scene.putPoint("B",8,0);near(scene.distance("A","B"),8,1e-10,"dependent segment moves");
        near(scene.point("J").x,4,1e-10,"derived midpoint recalculated after drag");
        ok(scene.derivedCount()==1,"derived construction count");
        scene.constructIntersection("A","D","B","C","I");
        AdvancedGeometryScene.Point intersectionBefore=scene.point("I");
        reject(()->scene.putPoint("D",4,-1.5),"parallel intersection should fail atomically");
        near(scene.point("D").y,3,1e-10,"atomic base-point rollback");
        near(scene.point("I").x,intersectionBefore.x,1e-10,"dependent intersection preserved on rollback");
        reject(()->scene.putPoint("J",100,100),"cannot directly drag calculated midpoint");
        ok(scene.segments().get(0).end.equals("B"),"segment retains point reference");
        String saved=scene.save();AdvancedGeometryScene restored=AdvancedGeometryScene.load(saved);
        ok(restored.save().equals(saved),"geometry save roundtrip");
        restored.putPoint("B",10,0);near(restored.point("J").x,5,1e-10,"derived point still live after restore");
        reject(()->restored.addSegment("A","NONEXISTENT"),"no missing refs");
        reject(()->restored.putPoint("A",Double.NaN,5),"finite checks");
        reject(()->restored.addCircle("A",0),"radius validation");
        reject(()->AdvancedGeometryScene.load("AGG1\nP,A,NaN,0\n"),"bad snapshot rejects");
        restored.removePoint("A");ok(restored.circles().isEmpty(),"dependent circle removed");
    }
    private static void workbook(){
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        graph.add("x^2");graph.scene();
        AdvancedLinkedWorkbook sheet=new AdvancedLinkedWorkbook(graph);
        sheet.sampleGraph(0,2,3);
        near(sheet.evaluate("B3"),1,1e-10,"linked x=1");
        sheet.put("A3","3");near(sheet.evaluate("B3"),9,1e-10,"x change updates graphf");
        graph.replace(0,"x^3");near(sheet.evaluate("B3"),27,1e-10,"graph change updates sheet");
        sheet.put("C3","=B3*2");near(sheet.evaluate("C3"),54,1e-10,"calculated column");
        sheet.put("D3","=C3+A3");near(sheet.evaluate("D3"),57,1e-10,"chained references");
        String original=sheet.raw("C3");
        reject(()->sheet.put("C3","=C3+1"),"reject cycle");
        ok(sheet.raw("C3").equals(original),"failed edit rolls back");
        reject(()->sheet.put("D3","=B100"),"invalid reference");
        ok(sheet.raw("D3").equals("=C3+A3"),"bad reference retains old");
        reject(()->sheet.put("D3","not-a-number"),"reject invalid numeric literals atomically");
        ok(sheet.raw("D3").equals("=C3+A3"),"bad numeric input retains old");
        sheet.put("D3"," =C3 + A3 ");near(sheet.evaluate("D3"),57,1e-10,
                "whitespace-normalized formula is validated and usable");
        reject(()->sheet.put("D3"," =D3+1 "),"detect cycles after trimming");
        sheet.put("D3","=C3+A3");
        String serialized=sheet.save();
        AdvancedLinkedWorkbook loaded=AdvancedLinkedWorkbook.load(serialized,graph);
        near(loaded.evaluate("D3"),57,1e-10,"snapshot roundtrip and reattach graph");
        reject(()->AdvancedLinkedWorkbook.load(serialized.substring(0,serialized.length()-2)+"AA",graph),"checksum tamper");
        ok(loaded.csv(4,3).startsWith("A,B,C"),"csv headers");
        ok(loaded.publishXY("A","B",2,4)==3,"publish edited XY into scatter");
        ok(graph.scatter()!=null&&graph.scatter().size()==3,"graph scatter updated");
        reject(()->loaded.put("A2","=B2"),"circular graphf dependency");
        AdvancedLinkedWorkbook graphLinked=AdvancedLinkedWorkbook.load(serialized,graph);
        AdvancedGeometryScene geometry=new AdvancedGeometryScene();
        geometry.putPoint("P",3,4);geometry.putPoint("Q",0,0);
        loaded.attachGeometry(geometry);
        ok(loaded.linkGeometry(geometry)==2,"link geometry to worksheet");
        near(loaded.evaluate("A2"),3,1e-10,"live geometry X");
        near(loaded.evaluate("B2"),4,1e-10,"live geometry Y");
        near(loaded.evaluate("C2"),5,1e-10,"live geometry point radius");
        geometry.putPoint("P",6,8);
        near(loaded.evaluate("C2"),10,1e-10,"geometry drag updates worksheet automatically");
        AdvancedLinkedWorkbook geoLoaded=AdvancedLinkedWorkbook.load(loaded.save(),graph);
        geoLoaded.attachGeometry(geometry);
        near(geoLoaded.evaluate("A2"),6,1e-10,"live geometry link persists through save");
        ok(geoLoaded.importXYcsv("x,y\n0,1\n2,3\n4,5")==3,"import program XY data");
        near(geoLoaded.evaluate("B3"),3,1e-10,"program CSV import values");
        String beforeBad=geoLoaded.save();
        reject(()->geoLoaded.importXYcsv("x,y\n1,2\ninvalid,3"),"invalid CSV rejects transactionally");
        ok(geoLoaded.save().equals(beforeBad),"bad CSV preserves old workbook");
        Random random=new Random(312);
        for(int i=0;i<500;i++){
            double x=(random.nextDouble()-.5)*12;
            graphLinked.put("A3",Double.toString(x));
            near(graphLinked.evaluate("B3"),x*x*x,1e-7,"live-linked sample "+i);
        }
    }
    public static void main(String[] args){
        cas();derivatives();scripts();geometry();workbook();
        System.out.println("PASS: "+checks+" v4.21.12 symbolic / geometry / scripts / linked notebook assertions");
    }
}
