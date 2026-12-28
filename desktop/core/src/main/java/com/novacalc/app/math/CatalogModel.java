package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Menu hierarchy based on Casio's published fx-570CW/fx-991CW Advanced Calculations
 * reference. This is a functional navigation model, not copied firmware.
 *
 * A leaf action is a supported NovaCalc instruction; the UI should not show a
 * non-working action merely because it is present on the physical calculator.
 */
public final class CatalogModel {
    private CatalogModel() {}
    public static final class Item {
        public final String label;
        public final String action;
        public final List<Item> children;
        private Item(String label,String action,List<Item> children) {
            this.label=label;this.action=action;
            this.children=Collections.unmodifiableList(children);
        }
        public boolean isGroup(){return !children.isEmpty();}
        public String[] entries(){String[] names=new String[children.size()];for(int i=0;i<names.length;i++)names[i]=children.get(i).label;return names;}
        public Item child(int index){return children.get(index);}
    }
    private static Item leaf(String label,String action){return new Item(label,action,Collections.<Item>emptyList());}
    private static Item group(String label,Item... children){return new Item(label,null,Arrays.asList(children));}
    private static Item insertion(String label,String token){return leaf(label,"INSERT:"+token);}
    public static Item root(String app){return root(app,true);}
    /** CW exposes fourth matrix/vector registers, whereas ES has A–C only. */
    public static Item root(String app,boolean cwProfile){return root(app,cwProfile,false);}
    public static Item root(String app,boolean cwProfile,boolean pairedStatistics){
        return root(app,cwProfile,pairedStatistics,null);
    }
    /** The physical STAT catalog exposes inline tokens, not Studio's convenience forms. */
    public static Item root(String app,boolean cwProfile,boolean pairedStatistics,String physicalRegression){
        String mode=app==null?"CALCULATE":app.toUpperCase(Locale.ROOT);
        // On the original CW, the general CATALOG commands are not offered in Base-N.
        if(mode.equals("BASE-N"))return group("CATALOG");
        List<Item> categories=new ArrayList<>();
        if(mode.equals("SPREADSHEET"))categories.add(group("Spreadsheet",
                insertion("Min(","Min("),insertion("Max(","Max("),
                insertion("Mean(","Mean("),insertion("Sum(","Sum("),
                insertion(":",":"),leaf("Grab","SHEET_GRAB"),insertion("$","$")));
        if(mode.equals("STATISTICS"))categories.add(group("Statistics",
                pairedStatistics ?
                    group("Summation",leaf("Σx","STAT_VALUE:sumX"),
                        leaf("Σx²","STAT_VALUE:sumX2"),leaf("Σy","STAT_VALUE:sumY"),
                        leaf("Σy²","STAT_VALUE:sumY2"),leaf("Σxy","STAT_VALUE:sumXY"),
                        leaf("Σx³","STAT_VALUE:sumX3"),leaf("Σx²y","STAT_VALUE:sumX2Y"),
                        leaf("Σx⁴","STAT_VALUE:sumX4")) :
                    group("Summation",leaf("Σx","STAT_VALUE:sumX"),
                        leaf("Σx²","STAT_VALUE:sumX2")),
                pairedStatistics ?
                    group("Mean/Var/Dev...",leaf("x̄","STAT_VALUE:meanX"),
                        leaf("σ²x","STAT_VALUE:popVarX"),leaf("σx","STAT_VALUE:popSdX"),
                        leaf("s²x","STAT_VALUE:sampleVarX"),leaf("sx","STAT_VALUE:sampleSdX"),
                        leaf("ȳ","STAT_VALUE:meanY"),leaf("σ²y","STAT_VALUE:popVarY"),
                        leaf("σy","STAT_VALUE:popSdY"),leaf("s²y","STAT_VALUE:sampleVarY"),
                        leaf("sy","STAT_VALUE:sampleSdY"),leaf("n","STAT_VALUE:n")) :
                    group("Mean/Var/Dev...",leaf("x̄","STAT_VALUE:meanX"),
                        leaf("σ²x","STAT_VALUE:popVarX"),leaf("σx","STAT_VALUE:popSdX"),
                        leaf("s²x","STAT_VALUE:sampleVarX"),leaf("sx","STAT_VALUE:sampleSdX"),
                        leaf("n","STAT_VALUE:n")),
                pairedStatistics ?
                    group("Min/Max",leaf("min(x)","STAT_VALUE:minX"),
                        leaf("min(y)","STAT_VALUE:minY"),leaf("max(x)","STAT_VALUE:maxX"),
                        leaf("max(y)","STAT_VALUE:maxY")) :
                    group("Min/Max/Quartile",leaf("min(x)","STAT_VALUE:minX"),
                        leaf("Q1","STAT_VALUE:q1"),leaf("Med","STAT_VALUE:median"),
                        leaf("Q3","STAT_VALUE:q3"),leaf("max(x)","STAT_VALUE:maxX")),
                pairedStatistics ?
                    (physicalRegression!=null?
                        (physicalRegression.equals("QUADRATIC")?
                            group("Regression",leaf("a","STAT_VALUE:regA"),leaf("b","STAT_VALUE:regB"),
                                leaf("c","STAT_VALUE:regC"),insertion("x̂₁","x̂₁"),insertion("x̂₂","x̂₂"),insertion("ŷ","ŷ")):
                            group("Regression",leaf("a","STAT_VALUE:regA"),leaf("b","STAT_VALUE:regB"),
                                leaf("r","STAT_VALUE:regR"),insertion("x̂","x̂"),insertion("ŷ","ŷ"))):
                    group("Regression",leaf("Results / change type","STAT_REG"),
                        leaf("a","STAT_VALUE:regA"),leaf("b","STAT_VALUE:regB"),
                        leaf("c","STAT_VALUE:regC"),leaf("r","STAT_VALUE:regR"),
                        leaf("ŷ / x̂","STAT_ESTIMATE"))) :
                    (physicalRegression!=null?group("Norm Dist",insertion("P(","P("),insertion("Q(","Q("),
                        insertion("R(","R("),insertion("→t","→t")):group("Norm Dist",insertion("P(","P("),insertion("Q(","Q("),
                        insertion("R(","R("),insertion("t(","statT("),
                        leaf("P/Q/R results","STAT_NORM"),
                        leaf("Standardize x","STAT_STANDARDIZE")))));
        if(mode.equals("COMPLEX"))categories.add(group("Complex",
                insertion("i","i"),insertion("Absolute Value","abs("),
                insertion("Argument","arg("),insertion("Conjugate","conj("),
                insertion("Real Part","re("),insertion("Imaginary Part","im("),
                insertion("Polar Form","∠")));
        if(mode.equals("MATRIX")){
            if(cwProfile)categories.add(group("Matrix",
                leaf("MatA","MATRIX_A"),leaf("MatB","MATRIX_B"),
                leaf("MatC","MATRIX_C"),leaf("MatD","MATRIX_D"),
                leaf("MatAns","MATRIX_ANS"),
                group("Matrix Calc",
                    leaf("Matrix Squared","MAT_SQUARED"),
                    leaf("Matrix Cubed","MAT_CUBED"),
                    leaf("Inverse Matrix","MAT_INVERSE"),
                    leaf("Determinant","MAT_DETERMINANT"),
                    leaf("Transposition","MAT_TRANSPOSE"),
                    leaf("Identity","MAT_IDENTITY"))));
            else categories.add(group("Matrix",leaf("Matrix Tools","MATRIX_TOOLS"),
                    leaf("MatA","MATRIX_A"),leaf("MatB","MATRIX_B"),
                    leaf("MatC","MATRIX_C"),leaf("MatAns","MATRIX_ANS")));
        }
        if(mode.equals("VECTOR")){
            List<Item> registers=new ArrayList<>(Arrays.asList(
                leaf("Vector Tools","VECTOR_TOOLS"),leaf("VctA","VECTOR_A"),
                leaf("VctB","VECTOR_B"),leaf("VctC","VECTOR_C")));
            if(cwProfile)registers.add(leaf("VctD","VECTOR_D"));
            registers.add(leaf("VctAns","VECTOR_ANS"));
            registers.add(insertion("Dot Product","dot("));
            registers.add(insertion("Cross Product","cross("));
            registers.add(insertion("Magnitude","norm("));
            registers.add(insertion("Unit Vector","unit("));
            registers.add(insertion("Angle Between","angle("));
            categories.add(group("Vector",registers.toArray(new Item[0])));
        }
        if(!mode.equals("COMPLEX"))
            categories.add(group("Func Analysis",
                    leaf("Derivative(d/dx)","DERIVATIVE"),leaf("Integration(∫)","INTEGRAL"),
                    leaf("Summation(Σ)","SUMMATION"),
                    insertion("Logarithm(logab)","logab("),insertion("Logarithm(log)","log("),
                    insertion("Natural Logarithm","ln(")));
        List<Item> probability=new ArrayList<>(Arrays.asList(
                insertion("%","%"),insertion("Factorial(!)","!"),
                insertion("Permutation(P)","nPr"),insertion("Combination(C)","nCr"),
                insertion("Random Number","rand"),leaf("Random Integer","RANDOM_INTEGER")));
        // The original CW omits % in Complex mode.
        if(mode.equals("COMPLEX"))probability.remove(0);
        categories.add(group("Probability",probability.toArray(new Item[0])));
        categories.add(group("Numeric Calc",insertion("Absolute Value","abs("),leaf("Round Off","ROUND_OFF")));
        categories.add(group("Angle/Coord/Sexa",
                insertion("Degrees","°"),insertion("Radians","ʳ"),
                insertion("Gradians","ᵍ"),insertion("Rect to Polar","Pol("),
                insertion("Polar to Rect","Rec("),insertion("Degs Mins Secs",SexagesimalMath.entry())));
        categories.add(group("Hyperbolic/Trig",
                insertion("sinh","sinh("),insertion("cosh","cosh("),insertion("tanh","tanh("),
                insertion("sinh⁻¹","asinh("),insertion("cosh⁻¹","acosh("),insertion("tanh⁻¹","atanh("),
                insertion("sin","sin("),insertion("cos","cos("),insertion("tan","tan("),
                insertion("sin⁻¹","asin("),insertion("cos⁻¹","acos("),insertion("tan⁻¹","atan(")));
        categories.add(group("Engineer Symbol",
                insertion("Milli","*1e-3"),insertion("Micro","*1e-6"),
                insertion("Nano","*1e-9"),insertion("Pico","*1e-12"),
                insertion("Femto","*1e-15"),insertion("Kilo","*1e3"),
                insertion("Mega","*1e6"),insertion("Giga","*1e9"),
                insertion("Tera","*1e12"),insertion("Peta","*1e15"),
                insertion("Exa","*1e18")));
        categories.add(constants());
        categories.add(conversions());
        categories.add(group("Other",
                insertion("Ans","ans"),insertion("π","π"),insertion("e",EsScientificToken.euler()),
                insertion("√(","sqrt("),insertion("x√(","root("),
                insertion("x⁻¹","^(-1)"),insertion("x²","^2"),insertion("^(","^("),
                insertion("Negative","-"),insertion(",",","),
                insertion("(","("),insertion(")",")")));
        return group("CATALOG",categories.toArray(new Item[0]));
    }
    /** Narrow the general/Advanced inventory to the documented physical
     * input screen and input family. Keep the underlying legacy inventory
     * intact: the desktop Advanced profile still offers its extensions. */
    public static Item physicalView(Item root,boolean naturalInput,boolean coordinateCalculation){
        Item result=physicalNode(root,naturalInput,coordinateCalculation,false);
        return result==null?group("CATALOG"):result;
    }
    private static Item physicalNode(Item item,boolean natural,boolean coord,boolean complexGroup){
        if(!item.isGroup()){
            if(item.action!=null&&item.action.startsWith("CAT_CONST:")){
                String[] parts=item.action.substring(10).split(":");String token=CwScientificToken.constant(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]));
                return insertion(CwScientificToken.label(token.charAt(0)),token);
            }
            if(item.action!=null&&item.action.startsWith("CAT_CONVERT:")){
                String[] parts=item.action.substring(12).split(":");return insertion(item.label,CwScientificToken.conversion(Integer.parseInt(parts[0]),Integer.parseInt(parts[1])));
            }
            if(item.action!=null&&item.action.startsWith("INSERT:*1e"))
                return insertion(item.label,EngineeringSymbols.token(Integer.parseInt(item.action.substring("INSERT:*1e".length()))));
            if("INSERT:rand".equals(item.action))return insertion(item.label,PhysicalRandomToken.token());
            if("INSERT:^(-1)".equals(item.action)||"INSERT:^-1".equals(item.action))return insertion(item.label,PhysicalPowerToken.token(-1));
            if(!natural&&"INSERT:^2".equals(item.action))return insertion(item.label,PhysicalPowerToken.token(2));
            if(!natural&&"INSERT:^3".equals(item.action))return insertion(item.label,PhysicalPowerToken.token(3));
            if(!natural&&"INSERT:logab(".equals(item.action))return null;
            if(!coord&&("INSERT:Pol(".equals(item.action)||"INSERT:Rec(".equals(item.action)))return null;
            if(complexGroup&&item.label.equals("Absolute Value"))return null;
            if(complexGroup&&item.label.equals("Polar Form"))return leaf("∠",item.action);
            return item;
        }
        List<Item> children=new ArrayList<>();
        for(Item child:item.children){
            Item next=physicalNode(child,natural,coord,item.label.equals("Complex"));
            if(next!=null)children.add(next);
        }
        return children.isEmpty()?null:group(item.label,children.toArray(new Item[0]));
    }
    /** Original CW Solver offers the Equation equals token; random and
     * summation are excluded, but derivative and integration remain available. */
    public static Item solver(){
        List<Item> items=new ArrayList<>();
        items.add(group("Equation",insertion("=","=")));
        for(Item category:root("Calculate",true).children){
            if(category.label.equals("Func Analysis")){
                items.add(group("Func Analysis",leaf("Derivative(d/dx)","DERIVATIVE"),leaf("Integration(∫)","INTEGRAL"),insertion("Logarithm(logab)","logab("),
                    insertion("Logarithm(log)","log("),insertion("Natural Logarithm","ln(")));
            }else if(category.label.equals("Probability")){
                List<Item> valid=new ArrayList<>();
                for(Item item:category.children)if(!item.label.startsWith("Random"))valid.add(item);
                items.add(group(category.label,valid.toArray(new Item[0])));
            }else if(category.label.equals("Angle/Coord/Sexa")){
                List<Item> valid=new ArrayList<>();
                for(Item item:category.children)if(!item.label.equals("Rect to Polar")&&!item.label.equals("Polar to Rect"))valid.add(item);
                items.add(group(category.label,valid.toArray(new Item[0])));
            }else items.add(category);
        }
        return group("CATALOG",items.toArray(new Item[0]));
    }
    /** Scalar calculation commands offered by the original CW across app-specific
     * input editors (manual Advanced Calculations). Coordinate-pair output and
     * separate sexagesimal formatting are not scalar editor inserts. */
    public static Item scalarEditor(){
        List<Item> out=new ArrayList<>();
        for(Item category:root("Calculate",true).children){
            if(category.label.equals("Angle/Coord/Sexa")){
                out.add(group(category.label,insertion("Degrees","°"),insertion("Radians","ʳ"),insertion("Gradians","ᵍ")));
            }else out.add(category);
        }
        return group("CATALOG",out.toArray(new Item[0]));
    }
    public static Item registerEditor(boolean matrix){
        List<Item> groups=new ArrayList<>();
        String prefix=matrix?"Mat":"Vct";
        List<Item> register=new ArrayList<>();
        for(String suffix:new String[]{"A","B","C","D","Ans"})register.add(insertion(prefix+suffix,prefix+suffix));
        if(matrix)register.add(group("Matrix Calc",
            insertion("Matrix Squared","^2"),insertion("Matrix Cubed","^3"),insertion("Inverse Matrix","^-1"),
            insertion("Determinant","Det("),insertion("Transposition","Trn("),insertion("Identity","Identity(")));
        else register.add(group("Vector Calc",insertion("Dot Product","·"),insertion("Cross Product","×"),
            insertion("Angle","Angle("),insertion("Unit Vector","UnitV(")));
        groups.add(group(matrix?"Matrix":"Vector",register.toArray(new Item[0])));
        for(Item category:root("Calculate",true).children){
            if(category.label.equals("Numeric Calc"))
                groups.add(group(category.label,insertion("Absolute Value","Abs("),leaf("Round Off","ROUND_OFF")));
            else groups.add(category);
        }
        return group("CATALOG",groups.toArray(new Item[0]));
    }
    public static Item functions(){return group("FUNCTION",
            leaf("Define f(x)","DEFINE_F"),leaf("Define g(x)","DEFINE_G"),
            insertion("f(x)","f("),insertion("g(x)","g("));}
    /** The original FUNCTION key offers only the opposite registered function
     * while a defining equation is being edited (to form a composite). */
    public static Item functionInsideDefinition(boolean editingF){
        return group("FUNCTION",editingF?insertion("g(x)","g("):insertion("f(x)","f("));
    }
    private static Item constants(){
        Item[] categories=new Item[CwCatalogData.CONSTANT_CATEGORIES.length];
        for(int i=0;i<categories.length;i++){
            Item[] children=new Item[CwCatalogData.CONSTANT_NAMES[i].length];
            for(int j=0;j<children.length;j++)children[j]=leaf(CwCatalogData.constantName(i,j),"CAT_CONST:"+i+":"+j);
            categories[i]=group(CwCatalogData.CONSTANT_CATEGORIES[i],children);
        }
        return group("Sci Constants",categories);
    }
    private static Item conversions(){
        Item[] categories=new Item[CwCatalogData.CONVERSION_CATEGORIES.length];
        for(int i=0;i<categories.length;i++){
            Item[] children=new Item[CwCatalogData.CONVERSION_NAMES[i].length];
            for(int j=0;j<children.length;j++)children[j]=leaf(CwCatalogData.conversionName(i,j),"CAT_CONVERT:"+i+":"+j);
            categories[i]=group(CwCatalogData.CONVERSION_CATEGORIES[i],children);
        }
        return group("Unit Conversions",categories);
    }
    public static boolean functionAllowed(String app){
        String mode=app==null?"CALCULATE":app.toUpperCase(Locale.ROOT);
        return !Arrays.asList("DISTRIBUTION","EQUATION","INEQUALITY","BASE-N","RATIO","MATH BOX").contains(mode);
    }
}
