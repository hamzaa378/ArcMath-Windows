import java.util.*;
import com.novacalc.app.math.*;

/** Source-level regression fixtures against the original fx-991CW menu and TABLE rules.
 * These do not replace Android screen-path or calculator-on-desk tests. */
public final class V33CatalogFunctionTableTest {
    private static int count=0;
    static void yes(boolean ok,String name){count++;if(!ok)throw new AssertionError(name);}
    static void eq(Object expected,Object actual,String name){yes(Objects.equals(expected,actual),name+" expected="+expected+" got="+actual);}
    static void close(double a,double b,String name){yes(Double.isFinite(a)&&Math.abs(a-b)<Math.max(1,Math.abs(b))*1e-10,name+" was "+a+" expected "+b);}
    static CatalogModel.Item find(CatalogModel.Item parent,String name){
        for(CatalogModel.Item child:parent.children)if(name.equals(child.label))return child;
        throw new AssertionError(parent.label+" missing "+name);
    }
    static void nestedCatalog(){
        CatalogModel.Item base=CatalogModel.root("CALCULATE",true);
        eq(9,base.children.size(),"CW common catalog groups");
        CatalogModel.Item constants=find(base,"Sci Constants");
        CatalogModel.Item units=find(base,"Unit Conversions");
        eq(6,constants.children.size(),"six CW constant categories");
        eq(9,units.children.size(),"nine CW conversion categories");
        eq(47,CwCatalogData.totalConstants(),"47 physical CW scientific constants");
        eq(40,CwCatalogData.totalConversions(),"40 physical CW conversion commands");
        for(int c=0;c<CwCatalogData.CONSTANT_CATEGORIES.length;c++){
            CatalogModel.Item group=find(constants,CwCatalogData.CONSTANT_CATEGORIES[c]);
            eq(CwCatalogData.CONSTANT_NAMES[c].length,group.children.size(),"const category size "+c);
            for(int j=0;j<CwCatalogData.CONSTANT_NAMES[c].length;j++){
                eq("CAT_CONST:"+c+":"+j,group.child(j).action,"constant action "+c+" "+j);
                yes(Double.isFinite(CwCatalogData.constant(c,j)),"finite scientific constant "+c+" "+j);
            }
        }
        for(int c=0;c<CwCatalogData.CONVERSION_CATEGORIES.length;c++){
            CatalogModel.Item group=find(units,CwCatalogData.CONVERSION_CATEGORIES[c]);
            eq(CwCatalogData.CONVERSION_NAMES[c].length,group.children.size(),"conversion category size "+c);
            for(int j=0;j<CwCatalogData.CONVERSION_NAMES[c].length;j++){
                eq("CAT_CONVERT:"+c+":"+j,group.child(j).action,"conversion action "+c+" "+j);
                yes(Double.isFinite(CwCatalogData.convert(c,j,2)),"finite conversion "+c+" "+j);
            }
        }
        eq("INSERT:nPr",find(find(base,"Probability"),"Permutation(P)").action,"CW permutation is infix");
        eq("INSERT:nCr",find(find(base,"Probability"),"Combination(C)").action,"CW combination is infix");
        close(5040,Expression.eval("10nPr4",Expression.Angle.DEG).re,"CW permutation mathematical result");
        close(210,Expression.eval("10nCr4",Expression.Angle.DEG).re,"CW combination mathematical result");
        yes(CatalogModel.root("BASE-N",true).children.isEmpty(),"Base-N does not inherit general scientific catalog");
        yes(find(CatalogModel.root("STATISTICS",true),"Statistics").isGroup(),"statistics has own top-level group");
        yes(find(CatalogModel.root("MATRIX",true),"Matrix").isGroup(),"matrix catalog context");
        yes(find(CatalogModel.root("VECTOR",true),"Vector").isGroup(),"vector catalog context");
    }
    static void conversions(){
        close(2.54,CwCatalogData.convert(0,0,1),"inches into cm");
        close(5/2.54,CwCatalogData.convert(0,1,5),"centimeters into in");
        close(1852,CwCatalogData.convert(0,8,1),"nautical mile into meters");
        close(3.6,CwCatalogData.convert(4,1,1),"m/s into km/h");
        close(0,CwCatalogData.convert(8,0,32),"F to C freezing");
        close(212,CwCatalogData.convert(8,1,100),"C to F boiling");
        eq("((32)-32)*5/9",CwCatalogData.applyExpression(8,0,"32"),"affine conversion expression");
        close(0,Expression.eval(CwCatalogData.applyExpression(8,0,"32"),Expression.Angle.DEG).re,"affine conversion can evaluate");
        close(5/2.54,Expression.eval(CwCatalogData.applyExpression(0,1,"5"),Expression.Angle.DEG).re,"conversion command remains composable");
        try{CwCatalogData.applyExpression(0,1,"");throw new AssertionError("empty input allowed");}
        catch(IllegalArgumentException expected){count++;}
        for(int c=0;c<CwCatalogData.CONVERSION_CATEGORIES.length;c++)for(int j=0;j<CwCatalogData.CONVERSION_NAMES[c].length;j+=2){
            double value=12.5;
            close(value,CwCatalogData.convert(c,j+1,CwCatalogData.convert(c,j,value)),"conversion inverse "+c+" "+j);
        }
    }
    static void definitions(){
        CatalogModel.Item regular=CatalogModel.functions();
        eq(4,regular.children.size(),"FUNCTION has four entries in normal app");
        CatalogModel.Item f=CatalogModel.functionInsideDefinition(true);
        CatalogModel.Item g=CatalogModel.functionInsideDefinition(false);
        eq(1,f.children.size(),"only g available in f definition");
        eq(1,g.children.size(),"only f available in g definition");
        eq("INSERT:g(",f.child(0).action,"f editor inserts g");
        eq("INSERT:f(",g.child(0).action,"g editor inserts f");
        Map<String,String> defs=new HashMap<>();defs.put("f","x^2+1");defs.put("g","f(x)*2-x");
        close(47,Expression.eval("g(5)",Expression.Angle.DEG,new HashMap<>(),defs).re,"registered composite function");
        defs.clear();
        try{Expression.eval("f(2)",Expression.Angle.DEG,new HashMap<>(),defs);throw new AssertionError("undefined function accepted");}
        catch(IllegalArgumentException expected){yes(expected.getMessage().contains("Define"),"undefined function guard");}
        close(1,Expression.eval("rnd(1.0000000001)",Expression.Angle.DEG).re,"Rnd numeric function");
        for(int k=0;k<32;k++){
            double d=Expression.eval("ranint(3,7)",Expression.Angle.DEG).re;
            yes(d>=3&&d<=7&&d==Math.rint(d),"RanInt integer range");
            double random=Expression.eval("rand",Expression.Angle.DEG).re;
            yes(random>=0&&random<1&&random*1000==Math.rint(random*1000),"Ran# three-digit grid");
        }
    }
    static void tables(){
        eq(30,TableRange.maxRows(false,NumberTable.F_ONLY),"original ES table capacity");
        eq(30,TableRange.maxRows(true,NumberTable.BOTH),"original CW paired table capacity");
        eq(45,TableRange.maxRows(true,NumberTable.F_ONLY),"original CW single f table capacity");
        eq(45,TableRange.maxRows(true,NumberTable.G_ONLY),"original CW single g table capacity");
        eq(500,TableDisplayOptions.maximumRows(true,NumberTable.BOTH,500),"NovaCalc extension is explicitly requested");
        eq(0,TableDisplayOptions.AUTO,"automatic visible-row choice exists");
        for(int n:new int[]{4,6,8,10})yes(TableDisplayOptions.visibleRows(n,210)==n,"selected screen row count "+n);
        eq(30,TableRange.values(1,30,1,true,NumberTable.BOTH).length,"paired boundary");
        eq(45,TableRange.values(1,45,1,true,NumberTable.G_ONLY).length,"single boundary");
        NumberTable t=new NumberTable(new String[][]{{"","",""}},NumberTable.BOTH);
        eq("",t.value(0,0),"CW Table can start with blank x row");
        t.replaceRow(0,new String[]{"2","5",""});
        eq("",t.value(0,2),"undefined g stays empty, not a fabricated result");
        t.insertRow(1,new String[]{"","",""},30);
        t.select(1,0);eq(2,t.rows(),"row insertion");
        t.deleteRow(1);eq(1,t.rows(),"row deletion");
        try{t.deleteRow(0);throw new AssertionError("removed last row");}
        catch(IllegalArgumentException ok){count++;}
    }
    public static void main(String[] args){nestedCatalog();conversions();definitions();tables();
        System.out.println("PASS: "+count+" v3.3 CW CATALOG, FUNCTION, constants, conversions, TABLE regression checks");}
}
