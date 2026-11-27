package com.novacalc.app.math;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Collections;

/** Validated Advanced-only graph family gallery. Every application is transactional.
 * Symbolic and analytical operations are implemented separately, never as fake plots.
 */
public final class AdvancedGraphGallery {
  private AdvancedGraphGallery(){}
  public enum Kind { CARTESIAN, IMPLICIT, POLAR, PARAMETRIC, INEQUALITY, PIECEWISE, SEQUENCE }
  public enum Example {
    CUBIC("Cubic with turning points",Kind.CARTESIAN),
    EXPONENTIAL("Exponential growth",Kind.CARTESIAN),
    GAUSSIAN("Gaussian bell curve",Kind.CARTESIAN),
    SINC("Sinc wave and removable hole",Kind.CARTESIAN),
    SQRT("Square root domain",Kind.CARTESIAN),
    ABSOLUTE("Absolute value",Kind.CARTESIAN),
    RATIONAL("Rational curve and asymptotes",Kind.CARTESIAN),
    LOGARITHMIC("Natural logarithm",Kind.CARTESIAN),
    LOGISTIC("Logistic growth",Kind.CARTESIAN),
    HARMONIC("Beating waves",Kind.CARTESIAN),
    CIRCLE("Circle",Kind.IMPLICIT),
    IMPLICIT_PARABOLA("Sideways parabola",Kind.IMPLICIT),
    LEMNISCATE("Lemniscate of Bernoulli",Kind.IMPLICIT),
    HYPERBOLA("Rectangular hyperbola",Kind.IMPLICIT),
    CONIC("Rotated conic",Kind.IMPLICIT),
    POLAR_CARDIOID("Cardioid",Kind.POLAR),
    POLAR_LIMACON("Polar limaçon",Kind.POLAR),
    POLAR_LOG_SPIRAL("Logarithmic spiral",Kind.POLAR),
    POLAR_SPIRAL("Archimedean spiral",Kind.POLAR),
    POLAR_FLOWER("Five-petal polar flower",Kind.POLAR),
    LISSAJOUS("Lissajous curve",Kind.PARAMETRIC),
    ASTROID("Four-cusped astroid",Kind.PARAMETRIC),
    HYPOTROCHOID("Hypotrochoid",Kind.PARAMETRIC),
    CYCLOID("Cycloid",Kind.PARAMETRIC),
    ELLIPSE("Parametric ellipse",Kind.PARAMETRIC),
    PIECEWISE_ABS("Absolute value, piecewise",Kind.PIECEWISE),
    PIECEWISE_SIGN("Sign function, piecewise",Kind.PIECEWISE),
    REGION_DISK("Disk inequality",Kind.INEQUALITY),
    REGION_HALF_DISK("Disk and half-plane intersection",Kind.INEQUALITY),
    SHADE_PARABOLA("Shaded parabolic inequality",Kind.INEQUALITY),
    SEQUENCE_SQUARES("Square-number sequence",Kind.SEQUENCE),
    SEQUENCE_GEOMETRIC("Geometric sequence",Kind.SEQUENCE);
    public final String title;public final Kind kind;
    Example(String title,Kind kind){this.title=title;this.kind=kind;}
    public String label(){return title+"  ·  "+kind.name().toLowerCase(java.util.Locale.ROOT);}
  }
  public static List<String> catalog(){
    ArrayList<String> out=new ArrayList<>();for(Example e:Example.values())out.add(e.label());
    return Collections.unmodifiableList(out);
  }
  public static EnhancedGraphWorkspace apply(EnhancedGraphWorkspace current,Example example,
                                              Expression.Angle angle,Map<String,Complex> variables,
                                              boolean replace){
    if(example==null||angle==null)throw new IllegalArgumentException("Select an Advanced graph example");
    // Create a new graph or clone the current session. Invalid plots never change current.
    EnhancedGraphWorkspace copy=replace||current==null?
      new EnhancedGraphWorkspace(angle,variables):
      EnhancedGraphWorkspace.restoreState(current.saveState(),variables);
    Expression.Angle activeAngle=replace||current==null?angle:current.angleUnit();
    double period=activeAngle==Expression.Angle.DEG?360:activeAngle==Expression.Angle.GRAD?400:2*Math.PI;
    switch(example){
      case CUBIC:copy.add("x^3-3*x");break;
      case EXPONENTIAL:copy.add("exp(x/3)");break;
      case GAUSSIAN:copy.add("exp(-x*x/2)");break;
      case SINC:copy.add("sin(x)/x");break;
      case SQRT:copy.add("sqrt(x)");break;
      case ABSOLUTE:copy.add("sqrt(x^2)");break;
      case RATIONAL:copy.add("(x^2-1)/(x-1)");break;
      case LOGARITHMIC:copy.add("ln(x)");break;
      case LOGISTIC:copy.add("1/(1+exp(-x))");break;
      case HARMONIC:copy.add("sin(x)+sin(1.1*x)");break;
      case CIRCLE:copy.addImplicit("x^2+y^2-16");break;
      case IMPLICIT_PARABOLA:copy.addImplicit("y^2-4*x");break;
      case LEMNISCATE:copy.addImplicit("(x^2+y^2)^2-16*(x^2-y^2)");break;
      case HYPERBOLA:copy.addImplicit("x*y-4");break;
      case CONIC:copy.addImplicit("x^2+2*x*y+3*y^2-12");break;
      case POLAR_CARDIOID:copy.addPolar("2*(1+cos(theta))",0,period);break;
      case POLAR_LIMACON:copy.addPolar("2+3*cos(theta)",0,period);break;
      case POLAR_LOG_SPIRAL:copy.addPolar("exp(theta/"+Double.toString(period)+")",0,2*period);break;
      case POLAR_SPIRAL:copy.addPolar("theta/6",0,4*period);break;
      case POLAR_FLOWER:copy.addPolar("3*cos(5*theta)",0,period);break;
      case LISSAJOUS:copy.addParametric("4*sin(3*t)","3*sin(2*t)",0,period);break;
      case ASTROID:copy.addParametric("4*cos(t)^3","4*sin(t)^3",0,period);break;
      case HYPOTROCHOID:copy.addParametric("3*cos(t)+2*cos(3*t)","3*sin(t)-2*sin(3*t)",0,period);break;
      case CYCLOID:copy.addParametric("t-sin(t)","1-cos(t)",0,period);break;
      case ELLIPSE:copy.addParametric("5*cos(t)","3*sin(t)",0,period);break;
      case PIECEWISE_ABS:copy.addPiecewise(new String[]{"-x","x"},new double[]{0},new boolean[]{true});break;
      case PIECEWISE_SIGN:copy.addPiecewise(new String[]{"-1","1"},new double[]{0},new boolean[]{true});break;
      case REGION_HALF_DISK:copy.addRegion("x^2+y^2-16",EnhancedGraphWorkspace.RegionRelation.LE,
          "y",EnhancedGraphWorkspace.RegionRelation.GE,EnhancedGraphWorkspace.RegionJoin.AND);break;
      case SHADE_PARABOLA:copy.addInequality("x^2-4",true,true);break;
      case REGION_DISK:copy.addRegion("x^2+y^2-16",EnhancedGraphWorkspace.RegionRelation.LE,
          null,null,EnhancedGraphWorkspace.RegionJoin.SINGLE);break;
      case SEQUENCE_SQUARES:copy.addSequence("n^2",false,0,15,0);break;
      case SEQUENCE_GEOMETRIC:copy.addSequence("(1/2)^n",false,0,15,0);break;
      default:throw new IllegalArgumentException("Unsupported graph example");
    }
    copy.scene();return copy;
  }
}
