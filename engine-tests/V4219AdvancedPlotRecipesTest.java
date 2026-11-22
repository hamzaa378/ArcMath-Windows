import com.novacalc.app.math.*;
import java.util.*;

/** Deterministic Advanced-only graph recipes; every example must render, serialize and restore. */
public final class V4219AdvancedPlotRecipesTest {
    private static int tests=0;
    private static void ok(boolean condition,String label){
        tests++;if(!condition)throw new AssertionError(label);
    }
    private static void close(double expected,double actual,double tol,String msg){
        ok(Double.isFinite(actual)&&Math.abs(expected-actual)<=tol,msg+" result="+actual);
    }
    public static void main(String[] args){
        EnumSet<AdvancedPlotRecipes.Recipe> seen=EnumSet.noneOf(AdvancedPlotRecipes.Recipe.class);
        for(Expression.Angle unit:Expression.Angle.values()){
            for(AdvancedPlotRecipes.Recipe recipe:AdvancedPlotRecipes.Recipe.values()){
                EnhancedGraphWorkspace graph=AdvancedPlotRecipes.create(recipe,unit,new HashMap<>());
                ok(graph!=null,recipe+" candidate exists");
                ok(seen.add(recipe)||unit!=Expression.Angle.DEG,recipe+" registered once");
                ok(graph.scene()!=null,recipe+" scene available in "+unit);
                String persisted=graph.saveState();
                EnhancedGraphWorkspace restored=EnhancedGraphWorkspace.restoreState(persisted,new HashMap<>());
                ok(restored.scene()!=null,recipe+" NCG5 persisted in "+unit);
                ok(persisted.equals(restored.saveState()),recipe+" round trip is byte stable");
                ok(recipe.label().contains(recipe.title),recipe+" meaningful menu label");
                ok(!recipe.explanation.isBlank(),recipe+" explanation");
                ok(graph.plotCount()>0||!graph.regionLabels().isEmpty()||
                    !graph.inequalityLabels().isEmpty(),recipe+" nonempty example");
            }
        }
        ok(seen.size()==AdvancedPlotRecipes.Recipe.values().length,"all recipes tested");
        EnhancedGraphWorkspace graph=AdvancedPlotRecipes.create(
                AdvancedPlotRecipes.Recipe.QUADRATIC,Expression.Angle.RAD,new HashMap<>());
        ok(graph.formulas().get(0).equals("x^2-4"),"simple recipe exact syntax");
        AdvancedPlotRecipes.Recipe.WAVE.apply(graph,Expression.Angle.RAD);
        ok(graph.formulas().size()==2,"add recipe retains previous plot");
        EnhancedGraphWorkspace restoredDegrees=AdvancedPlotRecipes.create(
            AdvancedPlotRecipes.Recipe.QUADRATIC,Expression.Angle.DEG,new HashMap<>());
        EnhancedGraphWorkspace restoredDegreesAgain=EnhancedGraphWorkspace.restoreState(
            restoredDegrees.saveState(),new HashMap<>());
        AdvancedPlotRecipes.Recipe.PARAMETRIC_ELLIPSE.apply(restoredDegreesAgain,
            restoredDegreesAgain.angleUnit());
        close(360,restoredDegreesAgain.extraParameterDomain(0)[1],1e-9,
            "added recipe uses persisted degree-based graph units");
        String before=graph.saveState();
        try{AdvancedPlotRecipes.Recipe.WAVE.apply(graph,Expression.Angle.RAD);
            throw new AssertionError("duplicate recipe should fail");
        }catch(IllegalArgumentException expected){tests++;}
        ok(before.equals(graph.saveState()),"duplicate add leaves plot untouched");
        try{AdvancedPlotRecipes.create(null,Expression.Angle.RAD,new HashMap<>());
            throw new AssertionError("null recipe should fail");
        }catch(IllegalArgumentException expected){tests++;}
        System.out.println("PASS: "+tests+" v4.21.9 graph recipes / persistence / angle units assertions");
    }
}
