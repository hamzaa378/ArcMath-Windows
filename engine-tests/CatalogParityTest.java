import java.util.*;
import com.novacalc.app.math.*;

/** Fixture checks for the published CW CATALOG hierarchy and registered f/g. */
public final class CatalogParityTest {
    private static int total=0;
    private static void ok(boolean test,String message){total++;if(!test)throw new AssertionError(message);}
    private static CatalogModel.Item find(CatalogModel.Item node,String label){
        for(CatalogModel.Item item:node.children)if(item.label.equals(label))return item;
        throw new AssertionError("Missing menu entry: "+label+" in "+node.label);
    }
    private static double calc(String expr,Map<String,String> functions){
        return Expression.eval(expr,Expression.Angle.DEG,new HashMap<String,Complex>(),functions).re;
    }
    public static void main(String[] args){
        CatalogModel.Item calculate=CatalogModel.root("calculate");
        ok(calculate.children.size()==9,"exact common CW category count");
        String[] labels={"Func Analysis","Probability","Numeric Calc","Angle/Coord/Sexa","Hyperbolic/Trig", "Engineer Symbol","Sci Constants","Unit Conversions","Other"};
        for(int i=0;i<labels.length;i++)ok(calculate.child(i).label.equals(labels[i]),"CATALOG root order "+i);
        String[] func={"Derivative(d/dx)","Integration(∫)","Summation(Σ)","Logarithm(logab)","Logarithm(log)","Natural Logarithm"};
        CatalogModel.Item analyze=find(calculate,"Func Analysis");
        ok(analyze.children.size()==func.length,"analysis count");
        for(int i=0;i<func.length;i++)ok(analyze.child(i).label.equals(func[i]),"analysis order "+i);
        CatalogModel.Item prob=find(calculate,"Probability");
        ok(prob.children.size()==6,"probability count");
        for(String label:new String[]{"%","Factorial(!)","Permutation(P)","Combination(C)","Random Number","Random Integer"})find(prob,label);
        CatalogModel.Item hyper=find(calculate,"Hyperbolic/Trig");
        ok(hyper.children.size()==12,"trigonometry and inverse count");
        for(String label:new String[]{"sinh","cosh","tanh","sinh⁻¹","cosh⁻¹","tanh⁻¹","sin","cos","tan","sin⁻¹","cos⁻¹","tan⁻¹"})find(hyper,label);
        ok(find(calculate,"Engineer Symbol").children.size()==11,"engineering symbols");
        ok(find(calculate,"Other").children.size()==12,"other tokens");
        ok(find(find(calculate,"Other"),"e").action.equals("INSERT:exp(1)"),"e constant not shadowed by E memory");
        CatalogModel.Item complex=CatalogModel.root("complex");
        ok(complex.children.get(0).label.equals("Complex"),"complex-specific category");
        ok(find(complex,"Probability").children.size()==5,"no percent in complex");
        ok(CatalogModel.root("base-n").children.isEmpty(),"no general catalog in base-n");
        CatalogModel.Item statistics=find(CatalogModel.root("statistics"),"Statistics");
        ok(statistics.isGroup(),"statistics-specific group");
        ok(find(statistics,"Summation").isGroup(),"statistics sums");
        ok(find(statistics,"Mean/Var/Dev...").isGroup(),"statistics dispersion");
        ok(find(statistics,"Min/Max/Quartile").isGroup(),"statistics min/max");
        ok(find(find(statistics,"Summation"),"Σx").action.equals("STAT_VALUE:sumX"),"statistics sum action");
        ok(find(find(statistics,"Mean/Var/Dev..."),"x̄").action.equals("STAT_VALUE:meanX"),"statistics mean action");
        ok(find(CatalogModel.root("matrix"),"Matrix").isGroup(),"matrix-specific group");
        ok(find(CatalogModel.root("vector"),"Vector").isGroup(),"vector-specific group");
        CatalogModel.Item cwMat=find(CatalogModel.root("matrix",true),"Matrix");
        CatalogModel.Item esMat=find(CatalogModel.root("matrix",false),"Matrix");
        ok(find(cwMat,"MatD").action.equals("MATRIX_D"),"CW fourth matrix register");
        ok(find(cwMat,"MatAns").action.equals("MATRIX_ANS"),"CW matrix answer register");
        ok(esMat.children.stream().noneMatch(item->item.label.equals("MatD")),"ES omits MatD");
        CatalogModel.Item cwVec=find(CatalogModel.root("vector",true),"Vector");
        CatalogModel.Item esVec=find(CatalogModel.root("vector",false),"Vector");
        ok(find(cwVec,"VctD").action.equals("VECTOR_D"),"CW fourth vector register");
        ok(find(cwVec,"VctAns").action.equals("VECTOR_ANS"),"CW vector answer register");
        ok(esVec.children.stream().noneMatch(item->item.label.equals("VctD")),"ES omits VctD");
        CatalogModel.Item memory=CatalogModel.functions();
        ok(memory.children.size()==4,"FUNCTION only four physical-style entries");
        for(String label:new String[]{"Define f(x)","Define g(x)","f(x)","g(x)"})find(memory,label);
        for(String mode:new String[]{"DISTRIBUTION","EQUATION","INEQUALITY","BASE-N","RATIO","MATH BOX"})ok(!CatalogModel.functionAllowed(mode),"FUNCTION blocked "+mode);
        ok(CatalogModel.functionAllowed("CALCULATE"),"FUNCTION available in calculate");
        ok(CatalogModel.functionAllowed("SPREADSHEET"),"FUNCTION available spreadsheet");
        Map<String,String> defs=new HashMap<>();defs.put("f","x^2+1");defs.put("g","f(x)*2-x");
        ok(Math.abs(calc("logab(2,16)",defs)-4)<1e-10,"CW log base first");
        ok(Math.abs(calc("logb(16,2)",defs)-4)<1e-10,"legacy log unchanged");
        ok(Math.abs(calc("f(5)",defs)-26)<1e-10,"f(5)=26");
        ok(Math.abs(calc("g(5)",defs)-47)<1e-10,"composite g(5)=47");
        ok(Math.abs(calc("f(3)+g(2)",defs)-18)<1e-10,"combined function calls");
        ok(Math.abs(calc("sin(30)+f(0)",defs)-1.5)<1e-10,"trig and f(x)");
        Complex[] multi=Expression.evalStatements("f(2):g(2)",Expression.Angle.DEG,new HashMap<String,Complex>(),defs);
        ok(multi.length==2&&Math.abs(multi[0].re-5)<1e-10&&Math.abs(multi[1].re-8)<1e-10,"multiple statements");
        try{defs.put("f","g(x)+1");defs.put("g","f(x)+1");calc("f(0)",defs);throw new AssertionError("circular recursion not detected");}
        catch(IllegalArgumentException ex){ok(ex.getMessage().contains("Circular"),"circular recursion error");}
        System.out.println("PASS: "+total+" catalog category, context, f/g expression checks");
    }
}
