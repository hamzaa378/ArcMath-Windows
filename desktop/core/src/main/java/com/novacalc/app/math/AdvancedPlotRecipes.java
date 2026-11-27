package com.novacalc.app.math;

import java.util.Map;

/** Original, offline example plots for Advanced only. Never exposed in physical modes.
 * Every recipe is applied to a candidate graph before the UI commits it. */
public final class AdvancedPlotRecipes {
    private AdvancedPlotRecipes() {}
    public enum Kind { FUNCTION, PARAMETRIC, POLAR, IMPLICIT, SHADE, REGION }
    public enum Recipe {
        QUADRATIC("Parabola and roots", "Solve y=x²−4 visually; roots near ±2", Kind.FUNCTION),
        WAVE("Sine wave", "Amplitude two; explore trace, extrema and period", Kind.FUNCTION),
        DAMPED("Damped oscillation", "Model an exponentially damped wave", Kind.FUNCTION),
        ASYMPTOTE("Rational asymptote", "Explore the discontinuity at x=2", Kind.FUNCTION),
        GAUSSIAN("Bell-shaped curve", "Compare a smooth peak and its derivatives", Kind.FUNCTION),
        PROJECTILE("Projectile trajectory", "A simple position versus time model", Kind.FUNCTION),
        CIRCLE("Implicit circle", "Contour x²+y²=25 without solving for y", Kind.IMPLICIT),
        ELLIPSE("Implicit ellipse", "Contour x²/16+y²/9=1", Kind.IMPLICIT),
        PARAMETRIC_ELLIPSE("Parametric ellipse", "Trace x(t), y(t) around a closed curve", Kind.PARAMETRIC),
        POLAR_ROSE("Polar rose", "Explore an angle-dependent polar curve", Kind.POLAR),
        ABOVE_PARABOLA("Above a parabola", "Shade y ≥ x²−4", Kind.SHADE),
        OUTSIDE_CIRCLE("Outside a circle", "Shade x²+y² ≥ 25", Kind.REGION),
        HALF_DISK("Intersected half disk", "Shade points inside a disk AND above y=x", Kind.REGION);

        public final String title, explanation;
        public final Kind kind;
        Recipe(String title,String explanation,Kind kind){
            this.title=title;this.explanation=explanation;this.kind=kind;
        }
        public String label(){return title+"  ·  "+kind.name().toLowerCase(java.util.Locale.US);}
        public void apply(EnhancedGraphWorkspace target,Expression.Angle angle){
            if(target==null||angle==null)throw new IllegalArgumentException("Select a graph and angle mode");
            double period=angle==Expression.Angle.DEG?360.0:angle==Expression.Angle.GRAD?400.0:2*Math.PI;
            switch(this){
                case QUADRATIC: target.add("x^2-4");break;
                case WAVE: target.add("2*sin(x)");break;
                case DAMPED: target.add("exp(-x/4)*sin(2*x)");break;
                case ASYMPTOTE: target.add("1/(x-2)");break;
                case GAUSSIAN: target.add("exp(-x*x/8)");break;
                case PROJECTILE: target.add("-0.08*x^2+1.2*x+2");break;
                case CIRCLE: target.addImplicit("x^2+y^2-25");break;
                case ELLIPSE: target.addImplicit("x^2/16+y^2/9-1");break;
                case PARAMETRIC_ELLIPSE:
                    target.addParametric("4*cos(t)","2*sin(t)",0,period);break;
                case POLAR_ROSE: target.addPolar("3*cos(3*theta)",0,period);break;
                case ABOVE_PARABOLA: target.addInequality("x^2-4",true,true);break;
                case OUTSIDE_CIRCLE: target.addRegion("x^2+y^2-25",
                    EnhancedGraphWorkspace.RegionRelation.GE,null,null,
                    EnhancedGraphWorkspace.RegionJoin.SINGLE);break;
                case HALF_DISK: target.addRegion("x^2+y^2-25",
                    EnhancedGraphWorkspace.RegionRelation.LE,"y-x",
                    EnhancedGraphWorkspace.RegionRelation.GE,
                    EnhancedGraphWorkspace.RegionJoin.AND);break;
                default:throw new IllegalStateException("Unsupported Advanced graph recipe");
            }
        }
    }
    public static EnhancedGraphWorkspace create(Recipe recipe,Expression.Angle angle,
                                                Map<String,Complex> variables){
        if(recipe==null)throw new IllegalArgumentException("Select a graph example");
        EnhancedGraphWorkspace candidate=new EnhancedGraphWorkspace(angle,variables);
        recipe.apply(candidate,angle);
        candidate.scene();
        return candidate;
    }
}
