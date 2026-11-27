package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Indexed Advanced actions. IDs are the existing MainActivity dispatch indices;
 * changing a category or label must never silently change a mathematical action.
 * This registry is not exposed in any physical Casio-model HOME/CATALOG menu. */
public final class AdvancedTaskCatalog {
    private AdvancedTaskCatalog() {}
    public static final String ALL="All";
    public static final String[] CATEGORIES={ALL,"Graphing","Algebra & Calculus",
        "Statistics & Data","Geometry & 3D","Projects & Recovery","Utilities"};
    public static final class Task {
        public final int id;
        public final String label, category, aliases;
        private Task(int i,String l,String c,String a){id=i;label=l;category=c;aliases=a;}
    }
    private static Task t(int i,String label,String category,String aliases){
        return new Task(i,label,category,aliases);
    }
    public static final List<Task> TASKS=Collections.unmodifiableList(Arrays.asList(
        t(0,"Graph & Analyze","Graphing","plot function curves"),
        t(1,"Live Worksheet","Statistics & Data","spreadsheet table cells"),
        t(2,"Geometry Canvas","Geometry & 3D","points lines constraints"),
        t(3,"Symbolic CAS","Algebra & Calculus","algebra simplify"),
        t(4,"Math Programs","Utilities","script automation"),
        t(5,"Recent Results","Projects & Recovery","results shelf history"),
        t(6,"Copy Workspace","Projects & Recovery","backup export share"),
        t(7,"Save Workspace","Projects & Recovery","checkpoint persist"),
        t(8,"Restore Saved","Projects & Recovery","reload saved"),
        t(9,"Import Snapshot","Projects & Recovery","review validate"),
        t(10,"Undo Import","Projects & Recovery","rollback"),
        t(11,"More Tools","Utilities","scientific"),
        t(12,"Graph Explorer","Graphing","trace function intercept"),
        t(13,"3D Surface","Geometry & 3D","surface mesh"),
        t(14,"Graph ↔ Worksheet","Graphing","linked table synchronize"),
        t(15,"Open saved 3D","Geometry & 3D","surface project"),
        t(16,"3D Implicit Mesh","Geometry & 3D","implicit isosurface"),
        t(17,"Geometry Constraint Solver","Geometry & 3D","geometric constraint"),
        t(18,"CAS Extended","Algebra & Calculus","symbolic expand factor"),
        t(19,"Statistical Inference","Statistics & Data","hypothesis p value"),
        t(20,"Distributions & Graphs","Statistics & Data","normal binomial"),
        t(21,"Regression Models","Statistics & Data","linear statistics fit"),
        t(22,"Open saved implicit 3D","Geometry & 3D","mesh saved"),
        t(23,"Save History Checkpoint","Projects & Recovery","snapshot version"),
        t(24,"Undo History Checkpoint","Projects & Recovery","restore previous"),
        t(25,"Redo History Checkpoint","Projects & Recovery","restore next"),
        t(26,"Multiple Regression (X1, X2)","Statistics & Data","multivariate fit"),
        t(27,"Graph Function Editor (up to 10)","Graphing","functions plots"),
        t(28,"Animated Parameter Slider","Graphing","animation parameters"),
        t(29,"Named Advanced Projects","Projects & Recovery","save open projects"),
        t(30,"Linked Graph + Table","Graphing","trace table"),
        t(31,"Sensitivity & Uncertainty","Statistics & Data","derivative propagation"),
        t(32,"Review Snapshot Import","Projects & Recovery","preview import"),
        t(33,"Correlated X/Y Uncertainty","Statistics & Data","correlation covariance"),
        t(34,"Recovery Vault & Fingerprints","Projects & Recovery","restore checksum"),
        t(35,"Multivariable Calculus & Linear Algebra","Algebra & Calculus","gradient eigen matrix hessian"),
        t(36,"Batch Function Evaluator","Algebra & Calculus","repeat expression x csv export"),
        t(37,"Linked Parameter Study","Graphing","interactive parameter research linked worksheet report"),
        t(38,"Saved XY Dataset Library","Statistics & Data","named dataset import export recovery CSV"),
        t(39,"Advanced Integrity Audit","Projects & Recovery","offline graph worksheet datasets consistency sha256 diagnostic")
    ));
    public static Task byId(int id){
        if(id<0||id>=TASKS.size()||TASKS.get(id).id!=id)
            throw new IllegalArgumentException("Unknown Advanced task id: "+id);
        return TASKS.get(id);
    }
    public static List<Task> find(String query,String category,Set<Integer> favorites,List<Integer> recent){
        String q=query==null?"":query.trim().toLowerCase(Locale.ROOT);
        String cat=category==null?ALL:category;
        if(!Arrays.asList(CATEGORIES).contains(cat))throw new IllegalArgumentException("Unknown category");
        Set<Integer> fav=favorites==null?Collections.emptySet():favorites;
        List<Integer> rec=recent==null?Collections.emptyList():recent;
        List<Task> matches=new ArrayList<>();
        for(Task item:TASKS){
            if(!ALL.equals(cat)&&!item.category.equals(cat))continue;
            if(!q.isEmpty()&&!((item.label+" "+item.category+" "+item.aliases)
                    .toLowerCase(Locale.ROOT).contains(q)))continue;
            matches.add(item);
        }
        matches.sort((a,b)->{
            int aFav=fav.contains(a.id)?0:1,bFav=fav.contains(b.id)?0:1;
            if(aFav!=bFav)return Integer.compare(aFav,bFav);
            int ai=rec.indexOf(a.id),bi=rec.indexOf(b.id);
            if(ai!=bi)return Integer.compare(ai<0?999:ai,bi<0?999:bi);
            return Integer.compare(a.id,b.id);
        });
        return matches;
    }
    /** Safe, bounded preferences; rejects malformed IDs rather than running arbitrary handlers. */
    public static Set<Integer> parseFavorites(String source){
        Set<Integer> out=new LinkedHashSet<>();
        for(int id:parseIds(source,TASKS.size()))out.add(id);
        return out;
    }
    public static List<Integer> parseRecent(String source){return parseIds(source,8);}
    private static List<Integer> parseIds(String source,int max){
        List<Integer> out=new ArrayList<>();
        if(source==null||source.length()>2048)return out;
        for(String part:source.split(",")){
            if(out.size()>=max)break;
            try{int n=Integer.parseInt(part.trim());byId(n);if(!out.contains(n))out.add(n);}
            catch(IllegalArgumentException ignored){}
        }
        return out;
    }
    public static String encodeIds(Iterable<Integer> source,int max){
        StringBuilder result=new StringBuilder();int count=0;
        for(Integer id:source){if(id==null)continue;
            try{byId(id);}catch(IllegalArgumentException invalid){continue;}
            if(count++>=max)break;
            if(result.length()>0)result.append(',');result.append(id);
        }
        return result.toString();
    }
    public static List<Integer> pushRecent(List<Integer> existing,int added){
        byId(added);
        List<Integer> list=new ArrayList<>();list.add(added);
        if(existing!=null)for(Integer value:existing){
            if(value!=null && value!=added && list.size()<8){
                try{byId(value);if(!list.contains(value))list.add(value);}
                catch(IllegalArgumentException ignored){}
            }
        }
        return list;
    }
}
