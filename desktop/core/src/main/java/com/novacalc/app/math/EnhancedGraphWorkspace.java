package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Base64;

/**
 * Enhanced-profile-only graph session. The existing Expression/MathIO AST owns
 * expression evaluation; graphing NEVER stores x, changes Ans, or mutates memory.
 * Pure Java so Android, Windows and Linux can share identical curve/analysis data.
 */
public final class EnhancedGraphWorkspace {
    public static final int MAX_CURVES=10, POINTS=241;
    private static final double MIN_SPAN=1e-9,MAX_SPAN=1e9;
    private final ArrayList<String> formulas=new ArrayList<>();
    /** Non-function curves are kept separate: f(x) analysis applies only to real y=f(x). */
    private final ArrayList<ExtraPlot> extraPlots=new ArrayList<>();
    private EnhancedScatterSeries scatter;
    private EnhancedRegression.Model regressionModel=EnhancedRegression.Model.LINEAR;
    public enum StatisticsView { XY_GRAPH, HISTOGRAM, BOXPLOT, RESIDUALS, NORMAL_QQ }
    private StatisticsView statisticsView=StatisticsView.XY_GRAPH;
    public StatisticsView statisticsView(){return statisticsView;}
    public void setStatisticsView(StatisticsView view){
        if(view==null)throw new IllegalArgumentException("Statistics view required");
        if(view!=StatisticsView.XY_GRAPH&&scatter==null)
            throw new IllegalArgumentException("Add an XY dataset to display statistical plots");
        if(view==StatisticsView.RESIDUALS)regression();
        StatisticsView previous=statisticsView;
        statisticsView=view;
        try{if(view!=StatisticsView.XY_GRAPH)statisticsScene();}
        catch(RuntimeException ex){statisticsView=previous;throw ex;}
    }
    private final LinkedHashMap<String,EnhancedScatterSeries> namedDatasets=new LinkedHashMap<>();
    public List<String> namedDatasetNames(){
        return Collections.unmodifiableList(new ArrayList<>(namedDatasets.keySet()));
    }
    private static String checkedDatasetName(String name){
        if(name==null||name.length()>30||!name.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,29}"))
            throw new IllegalArgumentException("Dataset name: 1–30 letters, digits, spaces, '_' or '-'");
        return name;
    }
    /** Store an immutable snapshot, not a live alias to the active XY editor. */
    public void storeDataset(String name){
        checkedDatasetName(name);
        if(scatter==null)throw new IllegalArgumentException("No active dataset to save");
        if(!namedDatasets.containsKey(name)&&namedDatasets.size()>=4)
            throw new IllegalArgumentException("Maximum four named datasets");
        namedDatasets.put(name,scatter);
    }
    public void activateDataset(String name){
        EnhancedScatterSeries found=namedDatasets.get(checkedDatasetName(name));
        if(found==null)throw new IllegalArgumentException("Dataset name not found");
        setScatter(found.xs(),found.ys(),found.regression);
    }
    public void deleteNamedDataset(String name){
        if(namedDatasets.remove(checkedDatasetName(name))==null)
            throw new IllegalArgumentException("Dataset name not found");
    }

    /** Changing the regression model is transactional; disabled fit remains a valid dataset. */
    public EnhancedRegression.Model regressionModel(){return regressionModel;}
    public EnhancedRegression regression(){
        if(scatter==null)throw new IllegalArgumentException("Add an XY dataset first");
        return EnhancedRegression.fit(scatter,regressionModel);
    }
    public void selectRegressionModel(EnhancedRegression.Model model){
        if(model==null)throw new IllegalArgumentException("Regression model is required");
        if(scatter!=null){
            EnhancedRegression candidate=EnhancedRegression.fit(scatter,model);
            if(scatter.regression)requireFittedVisible(candidate);
        }
        regressionModel=model;
    }
    private void requireFittedVisible(EnhancedRegression fitted){
        int visible=0;
        for(int i=0;i<POINTS;i++){
            double x=minX+(maxX-minX)*i/(POINTS-1.0);
            double y=fitted.predict(x);
            if(Double.isFinite(y)&&Math.abs(y)<=1e12)visible++;
        }
        if(visible<2)throw new IllegalArgumentException("Regression has no stable visible line");
    }

    public static final int MAX_SHADES=2, MAX_PIECEWISE=2;
    private final ArrayList<ShadeSpec> shades=new ArrayList<>();
    private final ArrayList<PiecewiseSpec> piecewise=new ArrayList<>();
    private final ArrayList<String> implicit=new ArrayList<>();
    /** Two-dimensional regions use independent expressions of x and y, not only y=f(x). */
    public static final int MAX_REGIONS=2, REGION_GRID=48;
    public enum RegionRelation { LT, LE, GT, GE }
    public enum RegionJoin { SINGLE, AND, OR }
    private static final class RegionSpec {
        final String first,second;
        final RegionRelation firstRelation,secondRelation;
        final RegionJoin join;
        RegionSpec(String first,RegionRelation firstRelation,String second,
                   RegionRelation secondRelation,RegionJoin join){
            this.first=first;this.firstRelation=firstRelation;
            this.second=second;this.secondRelation=secondRelation;this.join=join;
        }
        String label(){
            String a=first+" "+relationSymbol(firstRelation)+" 0";
            return join==RegionJoin.SINGLE?a:a+" "+join.name()+" "+second+" "+relationSymbol(secondRelation)+" 0";
        }
    }
    public static final class RegionMask {
        public final String label;
        public final int width,height,insideCount;
        /** Row zero covers the bottom of the mathematical Y window. */
        private final boolean[] inside;
        RegionMask(String label,int width,int height,boolean[] inside,int insideCount){
            this.label=label;this.width=width;this.height=height;
            this.inside=inside.clone();this.insideCount=insideCount;
        }
        public boolean inside(int col,int row){
            if(col<0||col>=width||row<0||row>=height)throw new IndexOutOfBoundsException();
            return inside[row*width+col];
        }
    }
    private final ArrayList<RegionSpec> regions=new ArrayList<>();
    private static String relationSymbol(RegionRelation r){
        switch(r){case LT:return "<";case LE:return "≤";case GT:return ">";default:return "≥";}
    }
    private static boolean relationMatch(double value,RegionRelation relation){
        if(!Double.isFinite(value))return false;
        switch(relation){case LT:return value<0;case LE:return value<=0;
            case GT:return value>0;default:return value>=0;}
    }
    public List<String> regionLabels(){
        ArrayList<String> names=new ArrayList<>();for(RegionSpec r:regions)names.add(r.label());
        return Collections.unmodifiableList(names);
    }
    /** Atomic add: a malformed, non-real, or blank region never mutates the existing scene. */
    public void addRegion(String first,RegionRelation op1,String second,RegionRelation op2,RegionJoin join){
        if(regions.size()>=MAX_REGIONS)throw new IllegalArgumentException("Maximum two combined 2D regions");
        if(op1==null||join==null||join!=RegionJoin.SINGLE&&op2==null)
            throw new IllegalArgumentException("Select valid inequalities and AND/OR");
        String left=formula(first);
        String right=join==RegionJoin.SINGLE?"":formula(second);
        RegionSpec candidate=new RegionSpec(left,op1,right,op2,join);
        regions.add(candidate);
        try{scene();}catch(RuntimeException failure){regions.remove(candidate);throw failure;}
    }
    public void removeRegion(int index){
        if(index<0||index>=regions.size())throw new IllegalArgumentException("Invalid region index");
        regions.remove(index);
    }
    private RegionMask sampleRegion(RegionSpec spec,double yMin,double yMax){
        boolean[] pixels=new boolean[REGION_GRID*REGION_GRID];int inside=0,finite=0;
        for(int row=0;row<REGION_GRID;row++)for(int col=0;col<REGION_GRID;col++){
            double x=minX+(col+.5)*(maxX-minX)/REGION_GRID;
            double y=yMin+(row+.5)*(yMax-yMin)/REGION_GRID;
            double a=evalXY(spec.first,x,y);
            if(!Double.isFinite(a))continue;
            boolean left=relationMatch(a,spec.firstRelation),matched=left;
            if(spec.join!=RegionJoin.SINGLE){
                double b=evalXY(spec.second,x,y);
                if(!Double.isFinite(b))continue;
                matched=spec.join==RegionJoin.AND?(left&&relationMatch(b,spec.secondRelation)):
                        (left||relationMatch(b,spec.secondRelation));
            }
            finite++;
            if(matched){pixels[row*REGION_GRID+col]=true;inside++;}
        }
        if(finite==0)throw new IllegalArgumentException("2D region has no finite samples in the Y window");
        return new RegionMask(spec.label(),REGION_GRID,REGION_GRID,pixels,inside);
    }

    public static final class SequencePoint {
        public final int sequence,index;
        public final double value;
        SequencePoint(int series,int index,double value){this.sequence=series;this.index=index;this.value=value;}
    }
    private static final class SequenceSpec {
        final String expression;
        final int start,count;
        final double seed;
        final boolean recursive;
        SequenceSpec(String expr,int start,int count,double seed,boolean recursive){
            this.expression=expr;this.start=start;this.count=count;this.seed=seed;this.recursive=recursive;
        }
        String label(){return (recursive?"Recursive ":"Explicit ")+expression+" ("+start+".."+(start+count-1)+")";}
    }
    private final ArrayList<SequenceSpec> sequences=new ArrayList<>();
    public List<String> sequenceLabels(){
        ArrayList<String> labels=new ArrayList<>();
        for(SequenceSpec s:sequences)labels.add(s.label());
        return Collections.unmodifiableList(labels);
    }
    public void addSequence(String expression,boolean recursive,int start,int count,double seed){
        if(plotCount()>=MAX_CURVES||sequences.size()>=2)
            throw new IllegalArgumentException("Maximum two sequences and four total plots");
        if(start<0||start>10000||count<2||count>100||start+count>10100||
                !Double.isFinite(seed)||Math.abs(seed)>1e9)
            throw new IllegalArgumentException("Use start ≥ 0, 2–100 terms and a finite seed");
        SequenceSpec proposal=new SequenceSpec(formula(expression),start,count,seed,recursive);
        List<SequencePoint> preview=calculateSequence(proposal,sequences.size());
        boolean visible=false;
        for(SequencePoint p:preview)if(p.index>=minX&&p.index<=maxX)visible=true;
        if(!visible)throw new IllegalArgumentException("Sequence has no terms inside the X window");
        sequences.add(proposal);
        try{scene();}catch(RuntimeException ex){sequences.remove(proposal);throw ex;}
    }
    public void removeSequence(int at){
        if(at<0||at>=sequences.size())throw new IllegalArgumentException("Invalid sequence index");
        sequences.remove(at);
    }
    private List<SequencePoint> calculateSequence(SequenceSpec spec,int id){
        ArrayList<SequencePoint> result=new ArrayList<>();
        double previous=spec.seed;
        for(int k=0;k<spec.count;k++){
            int n=spec.start+k;
            Map<String,Complex> scoped=new HashMap<>(bindings);
            scoped.put("n",Complex.real(n));scoped.put("a",Complex.real(previous));
            scoped.put("x",Complex.real(n));
            try{
                Complex output=MathIOEvaluator.eval(compiled(spec.expression),angle,scoped,Collections.emptyMap());
                if(output==null||!output.finite()||!Double.isFinite(output.re)||
                        Math.abs(output.im)>1e-10*Math.max(1,Math.abs(output.re))||
                        Math.abs(output.re)>1e12)
                    throw new IllegalArgumentException("Invalid sequence term at n="+n);
                previous=output.re;
                result.add(new SequencePoint(id,n,previous));
            }catch(ArithmeticException e){throw new IllegalArgumentException("Undefined sequence term n="+n,e);}
        }
        return result;
    }
    public List<SequencePoint> sequenceTable(int index){
        if(index<0||index>=sequences.size())throw new IllegalArgumentException("Invalid sequence index");
        return Collections.unmodifiableList(calculateSequence(sequences.get(index),index));
    }

    public List<String> implicitLabels(){return Collections.unmodifiableList(new ArrayList<>(implicit));}
    public void addImplicit(String source){
        if(plotCount()>=MAX_CURVES||implicit.size()>=2)
            throw new IllegalArgumentException("Maximum two implicit plots and ten total curves");
        String clean=formula(source);
        if(implicit.contains(clean))throw new IllegalArgumentException("Implicit plot already exists");
        // Verify the expression is meaningful with both independent variables.
        if(!Double.isFinite(evalXY(clean,0,0))&&!Double.isFinite(evalXY(clean,1,1)))
            throw new IllegalArgumentException("Expression must evaluate to a real scalar F(x,y)");
        implicit.add(clean);
        try{scene();}catch(RuntimeException ex){implicit.remove(clean);throw ex;}
    }
    public void removeImplicit(int index){
        if(index<0||index>=implicit.size())throw new IllegalArgumentException("Invalid contour index");
        implicit.remove(index);
    }
    private double evalXY(String expr,double x,double y){
        Map<String,Complex> scoped=new HashMap<>(bindings);
        scoped.put("x",Complex.real(x));scoped.put("y",Complex.real(y));
        try{
            Complex output=MathIOEvaluator.eval(compiled(expr),angle,scoped,Collections.emptyMap());
            if(output!=null&&output.finite()&&Double.isFinite(output.re)&&
                    Math.abs(output.im)<1e-9*Math.max(1,Math.abs(output.re)))return output.re;
        }catch(ArithmeticException|IllegalArgumentException ignored){}
        return Double.NaN;
    }

    private static final class ShadeSpec {
        final String expression;
        final boolean above,inclusive;
        ShadeSpec(String expression,boolean above,boolean inclusive){
            this.expression=expression;this.above=above;this.inclusive=inclusive;
        }
        String label(){return "y "+(above?(inclusive?"≥":">"):(inclusive?"≤":"<"))+" "+expression;}
    }
    private static final class PiecewiseSpec {
        final String[] expressions;
        final double[] cuts;
        final boolean[] leftClosed;
        PiecewiseSpec(String[] expressions,double[] cuts,boolean[] leftClosed){
            this.expressions=expressions.clone();this.cuts=cuts.clone();this.leftClosed=leftClosed.clone();
        }
        int branch(double x){
            for(int i=0;i<cuts.length;i++){
                if(x<cuts[i]||(x==cuts[i]&&leftClosed[i]))return i;
            }
            return expressions.length-1;
        }
    }
    public static final class ShadedRegion {
        public final String label;
        public final boolean above,inclusive;
        public final Curve boundary;
        private ShadedRegion(ShadeSpec spec,Curve boundary){
            this.label=spec.label();this.above=spec.above;this.inclusive=spec.inclusive;this.boundary=boundary;
        }
    }
    public static final class PiecewiseEndpoint {
        public final double x,y;
        public final boolean closed;
        public final int curveIndex;
        private PiecewiseEndpoint(double x,double y,boolean closed,int curveIndex){
            this.x=x;this.y=y;this.closed=closed;this.curveIndex=curveIndex;
        }
    }
    public List<String> inequalityLabels(){
        ArrayList<String> result=new ArrayList<>();for(ShadeSpec p:shades)result.add(p.label());
        return Collections.unmodifiableList(result);
    }
    public List<String> piecewiseLabels(){
        ArrayList<String> result=new ArrayList<>();
        for(int i=0;i<piecewise.size();i++)result.add("Piecewise "+(i+1)+" ("+piecewise.get(i).expressions.length+" branches)");
        return Collections.unmodifiableList(result);
    }
    public void addInequality(String expression,boolean above,boolean inclusive){
        if(shades.size()>=MAX_SHADES)throw new IllegalArgumentException("Maximum two shaded inequalities");
        ShadeSpec spec=new ShadeSpec(formula(expression),above,inclusive);
        if(!hasVisibleValues(spec.expression))throw new IllegalArgumentException("Inequality boundary has no real values in the X window");
        shades.add(spec);
        try{scene();}catch(RuntimeException ex){shades.remove(spec);throw ex;}
    }
    public void removeInequality(int index){
        if(index<0||index>=shades.size())throw new IllegalArgumentException("Invalid inequality index");
        shades.remove(index);
    }
    public void addPiecewise(String[] branches,double[] cuts,boolean[] leftClosed){
        if(plotCount()>=MAX_CURVES||piecewise.size()>=MAX_PIECEWISE)
            throw new IllegalArgumentException("Maximum ten curves, including two piecewise plots");
        if(branches==null||cuts==null||leftClosed==null||branches.length<2||branches.length>3||
                cuts.length!=branches.length-1||leftClosed.length!=cuts.length)
            throw new IllegalArgumentException("Piecewise plot requires two or three branches and matching cuts");
        String[] clean=new String[branches.length];
        for(int i=0;i<branches.length;i++)clean[i]=formula(branches[i]);
        for(int i=0;i<cuts.length;i++){
            if(!Double.isFinite(cuts[i])||Math.abs(cuts[i])>1e9||
                    (i>0&&!(cuts[i]>cuts[i-1])))
                throw new IllegalArgumentException("Piecewise cuts must be finite and strictly increasing");
        }
        PiecewiseSpec proposal=new PiecewiseSpec(clean,cuts,leftClosed);
        if(!hasVisiblePiecewise(proposal))
            throw new IllegalArgumentException("Piecewise plot has no real values in the X window");
        piecewise.add(proposal);
        try{scene();}catch(RuntimeException ex){piecewise.remove(proposal);throw ex;}
    }
    public void removePiecewise(int index){
        if(index<0||index>=piecewise.size())throw new IllegalArgumentException("Invalid piecewise plot index");
        piecewise.remove(index);
    }
    public double piecewiseValue(int index,double x){
        if(index<0||index>=piecewise.size()||!Double.isFinite(x))throw new IllegalArgumentException("Invalid piecewise query");
        PiecewiseSpec p=piecewise.get(index);return eval(p.expressions[p.branch(x)],x);
    }
    private boolean hasVisibleValues(String expression){
        for(int i=0;i<POINTS;i++){
            double x=minX+(maxX-minX)*i/(POINTS-1.0);
            if(Double.isFinite(eval(expression,x)))return true;
        }
        return false;
    }
    private boolean hasVisiblePiecewise(PiecewiseSpec spec){
        for(int i=0;i<POINTS;i++){
            double x=minX+(maxX-minX)*i/(POINTS-1.0);
            if(Double.isFinite(eval(spec.expressions[spec.branch(x)],x)))return true;
        }
        for(double cut:spec.cuts)if(cut>=minX&&cut<=maxX &&
                Double.isFinite(eval(spec.expressions[spec.branch(cut)],cut)))return true;
        return false;
    }
    public EnhancedScatterSeries scatter(){return scatter;}
    /** Atomic replacement; a failed fit never overwrites the existing observations. */
    public void setScatter(double[] x,double[] y,boolean fit){
        EnhancedScatterSeries proposal=EnhancedScatterSeries.create(x,y,fit);
        requireScatterVisible(proposal);
        if(proposal.regression)requireFittedVisible(EnhancedRegression.fit(proposal,regressionModel));
        EnhancedScatterSeries old=scatter;scatter=proposal;
        try{if(statisticsView!=StatisticsView.XY_GRAPH)statisticsScene();}
        catch(RuntimeException ex){scatter=old;throw ex;}
    }
    private void requireScatterVisible(EnhancedScatterSeries candidate){
        boolean visible=false;
        for(int i=0;i<candidate.size();i++)
            if(candidate.x(i)>=minX&&candidate.x(i)<=maxX)visible=true;
        if(!visible)throw new IllegalArgumentException("Set an X window containing at least one scatter point");
        if(candidate.regression){
            double lo=candidate.intercept+candidate.slope*minX;
            double hi=candidate.intercept+candidate.slope*maxX;
            if(!Double.isFinite(lo)||!Double.isFinite(hi)||
               !Double.isFinite(hi-lo)||hi-lo>MAX_SPAN||lo-hi>MAX_SPAN)
                throw new IllegalArgumentException("Regression line exceeds graph Y window limits");
        }
    }
    public void addScatterObservations(double[] x,double[] y){
        if(scatter==null)setScatter(x,y,true);
        else{
            EnhancedScatterSeries proposed=scatter.append(x,y);
            requireScatterVisible(proposed);
            scatter=proposed;
        }
    }
    public void clearScatter(){scatter=null;statisticsView=StatisticsView.XY_GRAPH;}
    public void replaceScatterObservations(double[] x,double[] y){
        setScatter(x,y,scatter!=null&&scatter.regression);
    }
    public void editScatterObservation(int index,double x,double y){
        if(scatter==null||index<0||index>=scatter.size())throw new IllegalArgumentException("Invalid scatter row");
        double[] xx=scatter.xs(),yy=scatter.ys();xx[index]=x;yy[index]=y;
        setScatter(xx,yy,scatter.regression);
    }
    public void deleteScatterObservation(int index){
        if(scatter==null||index<0||index>=scatter.size())throw new IllegalArgumentException("Invalid scatter row");
        if(scatter.size()<=2)throw new IllegalArgumentException("At least two points required; clear the dataset instead");
        double[] xx=new double[scatter.size()-1],yy=new double[xx.length];
        for(int i=0,j=0;i<scatter.size();i++)if(i!=index){xx[j]=scatter.x(i);yy[j]=scatter.y(i);j++;}
        setScatter(xx,yy,scatter.regression);
    }
    public void sortScatterByX(){
        if(scatter==null)throw new IllegalArgumentException("No scatter dataset");
        Integer[] order=new Integer[scatter.size()];for(int i=0;i<order.length;i++)order[i]=i;
        java.util.Arrays.sort(order,(a,b)->Double.compare(scatter.x(a),scatter.x(b)));
        double[] xx=new double[order.length],yy=new double[order.length];
        for(int i=0;i<order.length;i++){xx[i]=scatter.x(order[i]);yy[i]=scatter.y(order[i]);}
        setScatter(xx,yy,scatter.regression);
    }
    /** Import x,y pairs separated by semicolons or newlines. No partial import on error. */
    public void importScatterPairs(String text,boolean append){
        if(text==null||text.length()>4096||text.trim().isEmpty())
            throw new IllegalArgumentException("Enter x,y pairs separated by semicolons");
        String[] rows=text.trim().split("[;\\r\\n]+",-1);
        int offset=rows.length>0&&rows[0].trim().equalsIgnoreCase("x,y")?1:0;
        if(rows.length-offset<1||rows.length-offset>EnhancedScatterSeries.MAX_POINTS)
            throw new IllegalArgumentException("Dataset must have 1 to 64 pairs per import");
        double[] xx=new double[rows.length-offset],yy=new double[rows.length-offset];
        for(int i=0;i<xx.length;i++){
            String[] pair=rows[i+offset].trim().split(",",-1);
            if(pair.length!=2)throw new IllegalArgumentException("Row "+(i+1)+" must contain x,y");
            try{xx[i]=Double.parseDouble(pair[0].trim());yy[i]=Double.parseDouble(pair[1].trim());}
            catch(NumberFormatException ex){throw new IllegalArgumentException("Invalid numeric pair on row "+(i+1));}
        }
        if(append&&scatter!=null)addScatterObservations(xx,yy);
        else setScatter(xx,yy,scatter!=null&&scatter.regression);
    }
    public String scatterCsv(){
        if(scatter==null)return "";
        StringBuilder result=new StringBuilder("x,y\n");
        for(int i=0;i<scatter.size();i++)
            result.append(scatter.x(i)).append(',').append(scatter.y(i)).append('\n');
        return result.toString();
    }
    public String scatterPairs(){
        if(scatter==null)return "";
        StringBuilder result=new StringBuilder();
        for(int i=0;i<scatter.size();i++){
            if(i>0)result.append(';');
            result.append(scatter.x(i)).append(',').append(scatter.y(i));
        }
        return result.toString();
    }
    public void setScatterRegression(boolean enabled){
        if(scatter==null)throw new IllegalArgumentException("Add XY observations first");
        EnhancedScatterSeries proposed=scatter.withFit(enabled);
        requireScatterVisible(proposed);
        if(enabled)requireFittedVisible(EnhancedRegression.fit(proposed,regressionModel));
        scatter=proposed;
    }

    private static final class ExtraPlot {
        final boolean polar;
        final String a,b;
        final double from,to;
        ExtraPlot(boolean polar,String a,String b,double from,double to){
            this.polar=polar;this.a=a;this.b=b;this.from=from;this.to=to;
        }
        String label(){return polar?"Polar r(θ) = "+a:"Parametric ("+a+", "+b+")";}
    }
    private final HashMap<String,Complex> bindings;
    // Compile once per graph expression. A region mask samples thousands of
    // points: reparsing the AST at every pixel would stall older Android devices.
    // Bounded access-order cache: retain hot plots as users pan/trace/animate.
    // Unlike clearing all 24 entries at once, LRU avoids reparsing every curve
    // when a large mixed Advanced graph exceeds the older cache capacity.
    private final LinkedHashMap<String,MathIODocument> compiledExpressions=
        new LinkedHashMap<String,MathIODocument>(64,.75f,true){
            @Override protected boolean removeEldestEntry(Map.Entry<String,MathIODocument> entry){
                return size()>64;
            }
        };
    private MathIODocument compiled(String expression){
        MathIODocument existing=compiledExpressions.get(expression);
        if(existing!=null)return existing;
        MathIODocument parsed=MathIODocument.parse(expression);
        compiledExpressions.put(expression,parsed);
        return parsed;
    }
    private final Expression.Angle angle;
    private double minX=-10,maxX=10,traceX=0;
    private ExtraTrace extraTrace=null;
    private double manualMinY=-10,manualMaxY=10;
    private boolean manualY=false,grid=true,equalAxes=false;

    /** Immutable, Enhanced-only parameter trace; never writes to Ans or variables. */
    public static final class ExtraTrace {
        public final int plotIndex;
        public final boolean polar;
        public final double parameter,x,y;
        public final String label;
        private ExtraTrace(int plotIndex,ExtraPlot plot,double parameter,double x,double y){
            this.plotIndex=plotIndex;this.polar=plot.polar;
            this.parameter=parameter;this.x=x;this.y=y;this.label=plot.label();
        }
    }
    public ExtraTrace selectedExtraTrace(){return extraTrace;}
    /** Trace an exact parameter value, rejecting undefined results and out-of-domain input. */
    public ExtraTrace traceExtra(int index,double parameter){
        if(index<0||index>=extraPlots.size())throw new IllegalArgumentException("Invalid curve index");
        ExtraPlot plot=extraPlots.get(index);
        if(!Double.isFinite(parameter)||parameter<plot.from||parameter>plot.to)
            throw new IllegalArgumentException("Trace parameter must be within the curve domain");
        double[] point=extraPoint(plot,parameter);
        if(!Double.isFinite(point[0])||!Double.isFinite(point[1]))
            throw new IllegalArgumentException("Curve is undefined at this parameter");
        extraTrace=new ExtraTrace(index,plot,parameter,point[0],point[1]);
        return extraTrace;
    }
    /** Select a visible, real point nearest the middle of the requested curve domain. */
    public ExtraTrace traceExtraMiddle(int index){
        if(index<0||index>=extraPlots.size())throw new IllegalArgumentException("Invalid curve index");
        ExtraPlot plot=extraPlots.get(index);
        int center=(POINTS-1)/2;
        for(int offset=0;offset<POINTS;offset++){
            for(int side=0;side<(offset==0?1:2);side++){
                int i=center+(side==0?offset:-offset);
                if(i<0||i>=POINTS)continue;
                double t=plot.from+(plot.to-plot.from)*i/(POINTS-1.0);
                double[] p=extraPoint(plot,t);
                if(Double.isFinite(p[0])&&Double.isFinite(p[1])&&p[0]>=minX&&p[0]<=maxX)
                    return traceExtra(index,t);
            }
        }
        throw new IllegalArgumentException("No visible real point to trace on this curve");
    }
    /** LEFT/RIGHT advance the active polar or parametric parameter, not x. */
    public ExtraTrace stepExtraTrace(int direction){
        if(extraTrace==null)throw new IllegalStateException("Select a curve to trace first");
        if(direction!=1&&direction!=-1)throw new IllegalArgumentException("Direction must be +1 or -1");
        ExtraTrace current=extraTrace;
        ExtraPlot plot=extraPlots.get(current.plotIndex);
        double step=(plot.to-plot.from)/(POINTS-1.0);
        for(int i=1;i<=POINTS;i++){
            double candidate=current.parameter+direction*i*step;
            if(candidate<plot.from||candidate>plot.to)break;
            double[] p=extraPoint(plot,candidate);
            if(Double.isFinite(p[0])&&Double.isFinite(p[1]))
                return traceExtra(current.plotIndex,candidate);
        }
        return current; // stop at domain boundary without losing last valid trace
    }
    public void clearExtraTrace(){extraTrace=null;}

    public static final class Curve {
        public final String formula;
        public final double[] x,y;
        /** connect[i] is true iff the segment (i-1,i) is considered safe to draw. */
        public final boolean[] connect;
        private Curve(String formula,double[] x,double[] y,boolean[] connect){
            this.formula=formula;this.x=x;this.y=y;this.connect=connect;
        }
    }
    public static final class Scene {
        public final List<Curve> curves;
        public final double minX,maxX,minY,maxY,traceX;
        public final boolean grid,equalAxes;
        public final ExtraTrace extraTrace;
        public final EnhancedScatterSeries scatter;
        public final List<ShadedRegion> shades;
        public final List<RegionMask> regions;
        public final List<PiecewiseEndpoint> piecewiseEndpoints;
        public final List<SequencePoint> sequencePoints;
        public final List<String> sequenceLabels;
        private Scene(List<Curve> curves,double minX,double maxX,double minY,double maxY,
                      double traceX,boolean grid,boolean equalAxes,ExtraTrace extraTrace,
                      EnhancedScatterSeries scatter,List<ShadedRegion> shades,
                      List<RegionMask> regions,List<PiecewiseEndpoint> piecewiseEndpoints,
                      List<SequencePoint> sequencePoints,List<String> sequenceLabels){
            this.curves=Collections.unmodifiableList(curves);
            this.sequencePoints=Collections.unmodifiableList(sequencePoints);
            this.sequenceLabels=Collections.unmodifiableList(sequenceLabels);
            this.shades=Collections.unmodifiableList(shades);
            this.regions=Collections.unmodifiableList(regions);
            this.piecewiseEndpoints=Collections.unmodifiableList(piecewiseEndpoints);
            this.minX=minX;this.maxX=maxX;this.minY=minY;this.maxY=maxY;
            this.traceX=traceX;this.grid=grid;this.equalAxes=equalAxes;this.extraTrace=extraTrace;
            this.scatter=scatter;
        }
    }
    /** Parameter units used by this graph, retained by NCG1–NCG5 snapshots. */
    public Expression.Angle angleUnit(){return angle;}
    public EnhancedGraphWorkspace(Expression.Angle angle,Map<String,Complex> memory){
        if(angle==null)throw new IllegalArgumentException("Angle unit required");
        this.angle=angle;
        this.bindings=memory==null?new HashMap<>():new HashMap<>(memory);
    }
    /**
     * Portable, versioned, bounded snapshot for Enhanced-only user workspaces.
     * No calculator memory/Ans is included or modified. Saving is side effect free.
     * Restore validates into a NEW session before the caller replaces the live graph.
     */
    public String saveState(){
        try{
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            DataOutputStream out=new DataOutputStream(data);
            boolean advanced=!shades.isEmpty()||!piecewise.isEmpty();
            boolean modelExtension=regressionModel!=EnhancedRegression.Model.LINEAR;
            boolean fifth=!regions.isEmpty();
            boolean fourth=fifth||modelExtension||!implicit.isEmpty()||!sequences.isEmpty()||
                    !namedDatasets.isEmpty()||statisticsView!=StatisticsView.XY_GRAPH;
            out.writeInt(fifth?0x4e434735:fourth?0x4e434734:(advanced?0x4e434733:0x4e434732));
            // NCG4 adds a regression-model tag; NCG1/2/3 remain supported
            out.writeUTF(angle.name());
            out.writeDouble(minX);out.writeDouble(maxX);out.writeDouble(traceX);
            out.writeBoolean(manualY);out.writeDouble(manualMinY);out.writeDouble(manualMaxY);
            out.writeBoolean(grid);out.writeBoolean(equalAxes);
            out.writeInt(formulas.size());
            for(String f:formulas)out.writeUTF(f);
            out.writeInt(extraPlots.size());
            for(ExtraPlot p:extraPlots){
                out.writeBoolean(p.polar);out.writeUTF(p.a);
                out.writeUTF(p.b==null?"":p.b);
                out.writeDouble(p.from);out.writeDouble(p.to);
            }
            out.writeBoolean(extraTrace!=null);
            if(extraTrace!=null){
                out.writeInt(extraTrace.plotIndex);
                out.writeDouble(extraTrace.parameter);
            }
            out.writeBoolean(scatter!=null);
            if(scatter!=null){
                out.writeInt(scatter.size());
                out.writeBoolean(scatter.regression);
                for(int i=0;i<scatter.size();i++){
                    out.writeDouble(scatter.x(i));out.writeDouble(scatter.y(i));
                }
            }
            if(advanced||fourth){
                out.writeInt(piecewise.size());
                for(PiecewiseSpec p:piecewise){
                    out.writeInt(p.expressions.length);
                    for(String expression:p.expressions)out.writeUTF(expression);
                    for(int i=0;i<p.cuts.length;i++){
                        out.writeDouble(p.cuts[i]);out.writeBoolean(p.leftClosed[i]);
                    }
                }
                out.writeInt(shades.size());
                for(ShadeSpec p:shades){
                    out.writeUTF(p.expression);out.writeBoolean(p.above);out.writeBoolean(p.inclusive);
                }
            }
            if(fourth){
                out.writeUTF(regressionModel.name());
                out.writeInt(implicit.size());
                for(String expression:implicit)out.writeUTF(expression);
                out.writeInt(sequences.size());
                for(SequenceSpec spec:sequences){
                    out.writeUTF(spec.expression);
                    out.writeBoolean(spec.recursive);out.writeInt(spec.start);
                    out.writeInt(spec.count);out.writeDouble(spec.seed);
                }
                out.writeInt(namedDatasets.size());
                for(Map.Entry<String,EnhancedScatterSeries> named:namedDatasets.entrySet()){
                    out.writeUTF(named.getKey());
                    EnhancedScatterSeries dataset=named.getValue();
                    out.writeInt(dataset.size());out.writeBoolean(dataset.regression);
                    for(int i=0;i<dataset.size();i++){
                        out.writeDouble(dataset.x(i));out.writeDouble(dataset.y(i));
                    }
                }
                out.writeUTF(statisticsView.name());
            }
            if(fifth){
                out.writeInt(regions.size());
                for(RegionSpec spec:regions){
                    out.writeUTF(spec.first);out.writeUTF(spec.firstRelation.name());
                    out.writeUTF(spec.join.name());
                    if(spec.join!=RegionJoin.SINGLE){
                        out.writeUTF(spec.second);out.writeUTF(spec.secondRelation.name());
                    }
                }
            }
            out.flush();
            if(data.size()>16000)throw new IllegalArgumentException("Graph workspace too large to save");
            return Base64.getUrlEncoder().withoutPadding().encodeToString(data.toByteArray());
        }catch(IOException ex){throw new IllegalStateException("Unable to encode graph workspace",ex);}
    }
    public static EnhancedGraphWorkspace restoreState(String state,Map<String,Complex> memory){
        if(state==null||state.isEmpty()||state.length()>24000)
            throw new IllegalArgumentException("No valid saved graph workspace");
        try{
            byte[] bytes=Base64.getUrlDecoder().decode(state);
            if(bytes.length>16000)throw new IllegalArgumentException("Graph workspace too large");
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
            int version=in.readInt();
            if(version!=0x4e434731 && version!=0x4e434732 && version!=0x4e434733 && version!=0x4e434734 && version!=0x4e434735)
                throw new IllegalArgumentException("Unknown graph workspace version");
            Expression.Angle savedAngle=Expression.Angle.valueOf(in.readUTF());
            double x0=in.readDouble(),x1=in.readDouble(),cursor=in.readDouble();
            boolean manually=in.readBoolean();
            double y0=in.readDouble(),y1=in.readDouble();
            boolean showGrid=in.readBoolean(),equal=in.readBoolean();
            int n=in.readInt();
            if(n<0||n>MAX_CURVES)throw new IllegalArgumentException("Invalid saved function count");
            EnhancedGraphWorkspace restored=new EnhancedGraphWorkspace(savedAngle,memory);
            restored.window(x0,x1);
            for(int i=0;i<n;i++)restored.add(in.readUTF());
            int m=in.readInt();
            if(m<0||n+m>MAX_CURVES)throw new IllegalArgumentException("Invalid saved curve count");
            for(int i=0;i<m;i++){
                boolean polar=in.readBoolean();String a=in.readUTF(),b=in.readUTF();
                double from=in.readDouble(),to=in.readDouble();
                if(polar)restored.addPolar(a,from,to);
                else restored.addParametric(a,b,from,to);
            }
            // Scatter follows trace in NCG2. Legacy NCG1 sessions omit it. 
            if(manually)restored.yWindow(y0,y1);
            if(!showGrid)restored.toggleGrid();
            restored.setEqualAxes(equal);
            restored.trace(cursor);
            if(in.readBoolean())restored.traceExtra(in.readInt(),in.readDouble());
            if(version!=0x4e434731 && in.readBoolean()){
                int points=in.readInt();
                if(points<2||points>EnhancedScatterSeries.MAX_POINTS)
                    throw new IllegalArgumentException("Invalid scatter count");
                boolean fit=in.readBoolean();
                double[] xx=new double[points],yy=new double[points];
                for(int i=0;i<points;i++){xx[i]=in.readDouble();yy[i]=in.readDouble();}
                restored.setScatter(xx,yy,fit);
            }
            if(version==0x4e434733||version==0x4e434734||version==0x4e434735){
                int pCount=in.readInt();
                if(pCount<0||pCount>MAX_PIECEWISE||restored.plotCount()+pCount>MAX_CURVES)
                    throw new IllegalArgumentException("Invalid saved piecewise count");
                for(int i=0;i<pCount;i++){
                    int branches=in.readInt();
                    if(branches<2||branches>3)throw new IllegalArgumentException("Invalid piecewise branches");
                    String[] expr=new String[branches];double[] cuts=new double[branches-1];
                    boolean[] closed=new boolean[branches-1];
                    for(int j=0;j<branches;j++)expr[j]=in.readUTF();
                    for(int j=0;j<cuts.length;j++){cuts[j]=in.readDouble();closed[j]=in.readBoolean();}
                    restored.addPiecewise(expr,cuts,closed);
                }
                int shadeCount=in.readInt();
                if(shadeCount<0||shadeCount>MAX_SHADES)throw new IllegalArgumentException("Invalid saved inequality count");
                for(int i=0;i<shadeCount;i++)
                    restored.addInequality(in.readUTF(),in.readBoolean(),in.readBoolean());
            }
            if(version==0x4e434734||version==0x4e434735){
                restored.selectRegressionModel(EnhancedRegression.Model.valueOf(in.readUTF()));
                int count=in.readInt();
                if(count<0||count>2||restored.plotCount()+count>MAX_CURVES)
                    throw new IllegalArgumentException("Invalid saved contour count");
                for(int i=0;i<count;i++)restored.addImplicit(in.readUTF());
                int seqCount=in.readInt();
                if(seqCount<0||seqCount>2||restored.plotCount()+seqCount>MAX_CURVES)
                    throw new IllegalArgumentException("Invalid saved sequence count");
                for(int i=0;i<seqCount;i++){
                    String expr=in.readUTF();boolean recursive=in.readBoolean();
                    int start=in.readInt(),terms=in.readInt();double seed=in.readDouble();
                    restored.addSequence(expr,recursive,start,terms,seed);
                }
                int datasetCount=in.readInt();
                if(datasetCount<0||datasetCount>4)
                    throw new IllegalArgumentException("Invalid saved dataset count");
                for(int i=0;i<datasetCount;i++){
                    String name=checkedDatasetName(in.readUTF());
                    int length=in.readInt();boolean fit=in.readBoolean();
                    if(length<2||length>EnhancedScatterSeries.MAX_POINTS)
                        throw new IllegalArgumentException("Invalid saved dataset length");
                    double[] x=new double[length],y=new double[length];
                    for(int j=0;j<length;j++){x[j]=in.readDouble();y[j]=in.readDouble();}
                    if(restored.namedDatasets.containsKey(name))
                        throw new IllegalArgumentException("Duplicate saved dataset name");
                    restored.namedDatasets.put(name,EnhancedScatterSeries.create(x,y,fit));
                }
                restored.setStatisticsView(StatisticsView.valueOf(in.readUTF()));
            }
            if(version==0x4e434735){
                int regions=in.readInt();
                if(regions<0||regions>MAX_REGIONS)throw new IllegalArgumentException("Invalid 2D region count");
                for(int i=0;i<regions;i++){
                    String first=in.readUTF();
                    RegionRelation op1=RegionRelation.valueOf(in.readUTF());
                    RegionJoin join=RegionJoin.valueOf(in.readUTF());
                    String second="";RegionRelation op2=null;
                    if(join!=RegionJoin.SINGLE){second=in.readUTF();op2=RegionRelation.valueOf(in.readUTF());}
                    restored.addRegion(first,op1,second,op2,join);
                }
            }
            if(restored.plotCount()==0 && restored.scatter==null && restored.shades.isEmpty() && restored.regions.isEmpty())
                throw new IllegalArgumentException("Saved workspace is empty");
            if(in.available()!=0)throw new IllegalArgumentException("Unexpected trailing workspace data");
            restored.scene();
            return restored;
        }catch(IOException|IllegalArgumentException ex){
            throw new IllegalArgumentException("Invalid saved graph workspace",ex);
        }
    }
    public List<String> formulas(){return Collections.unmodifiableList(formulas);}
    public List<String> extraPlotLabels(){
        ArrayList<String> labels=new ArrayList<>();
        for(ExtraPlot spec:extraPlots)labels.add(spec.label());
        return Collections.unmodifiableList(labels);
    }
    public int plotCount(){return formulas.size()+extraPlots.size()+piecewise.size()+implicit.size()+sequences.size();}
    public void removeExtraPlot(int index){
        if(index<0||index>=extraPlots.size())throw new IllegalArgumentException("Invalid extra plot index");
        extraPlots.remove(index);
        extraTrace=null; // never retain an index into a modified curve list
    }
    /** Parameter t is evaluated in a scoped copy of variables, never the user's memory. */
    public void addParametric(String xExpression,String yExpression,double from,double to){
        if(plotCount()>=MAX_CURVES)throw new IllegalArgumentException("Maximum ten graph curves");
        range(from,to);
        ExtraPlot spec=new ExtraPlot(false,formula(xExpression),formula(yExpression),from,to);
        requireExtraVisible(spec);
        extraPlots.add(spec);
        try{scene();}catch(RuntimeException failure){extraPlots.remove(spec);throw failure;}
    }
    /** Radius expression uses θ (or theta). The domain is in the active angle unit. */
    public void addPolar(String radius,double from,double to){
        if(plotCount()>=MAX_CURVES)throw new IllegalArgumentException("Maximum ten graph curves");
        range(from,to);
        ExtraPlot spec=new ExtraPlot(true,formula(radius),null,from,to);
        requireExtraVisible(spec);
        extraPlots.add(spec);
        try{scene();}catch(RuntimeException failure){extraPlots.remove(spec);throw failure;}
    }
    /** Read-only physical Cartesian point for polar or parametric Advanced plots. */
    public double[] extraCoordinates(int index,double parameter){
        if(index<0||index>=extraPlots.size())throw new IllegalArgumentException("Invalid curved plot index");
        ExtraPlot spec=extraPlots.get(index);
        if(!Double.isFinite(parameter)||parameter<spec.from||parameter>spec.to)
            throw new IllegalArgumentException("Parameter is outside the selected curve domain");
        double[] point=extraPoint(spec,parameter);
        return finitePoint(point)?point:new double[]{Double.NaN,Double.NaN};
    }
    public double[] extraParameterDomain(int index){
        if(index<0||index>=extraPlots.size())throw new IllegalArgumentException("Invalid curve index");
        ExtraPlot plot=extraPlots.get(index);
        return new double[]{plot.from,plot.to};
    }
    private double evalVariable(String text,String name,double at){
        Map<String,Complex> scoped=new HashMap<>(bindings);
        scoped.put(name,Complex.real(at));
        if("theta".equals(name))scoped.put("θ",Complex.real(at));
        try{
            Complex output=MathIOEvaluator.eval(compiled(text),angle,scoped,Collections.emptyMap());
            if(output!=null&&output.finite()&&Double.isFinite(output.re)&&
                    Math.abs(output.im)<=1e-10*Math.max(1,Math.abs(output.re)))return output.re;
        }catch(ArithmeticException|IllegalArgumentException ignored){/* invalid real domain */}
        return Double.NaN;
    }
    private double[] extraPoint(ExtraPlot p,double parameter){
        if(p.polar){
            double r=evalVariable(p.a,"theta",parameter);
            double rad=angle==Expression.Angle.DEG?Math.toRadians(parameter):
                    angle==Expression.Angle.GRAD?parameter*Math.PI/200:parameter;
            return new double[]{r*Math.cos(rad),r*Math.sin(rad)};
        }
        return new double[]{evalVariable(p.a,"t",parameter),evalVariable(p.b,"t",parameter)};
    }
    public static final class CurveGeometry {
        public final double parameter,x,y,dx,dy,slope;
        private CurveGeometry(double t,double x,double y,double dx,double dy){
            this.parameter=t;this.x=x;this.y=y;this.dx=dx;this.dy=dy;
            this.slope=Math.abs(dx)<1e-12?Double.NaN:dy/dx;
        }
        public boolean verticalTangent(){return Math.abs(dx)<1e-12;}
    }
    /** Returns physical-space derivatives dx/dt,dy/dt for polar or parametric curves. */
    public CurveGeometry extraGeometry(int index,double t){
        if(index<0||index>=extraPlots.size())throw new IllegalArgumentException("Invalid curve index");
        ExtraPlot plot=extraPlots.get(index);
        if(!Double.isFinite(t)||t<plot.from||t>plot.to)
            throw new IllegalArgumentException("Parameter is outside the curve domain");
        double h=Math.max((plot.to-plot.from)*1e-5,1e-8*Math.max(1,Math.abs(t)));
        h=Math.min(h,(plot.to-plot.from)*.1);
        double a=Math.max(plot.from,t-h),b=Math.min(plot.to,t+h);
        double[] left=extraPoint(plot,a),right=extraPoint(plot,b),center=extraPoint(plot,t);
        if(!finitePoint(left)||!finitePoint(right)||!finitePoint(center)||!(b>a))
            throw new IllegalArgumentException("Curve geometry undefined around parameter");
        double dx=(right[0]-left[0])/(b-a),dy=(right[1]-left[1])/(b-a);
        if(!Double.isFinite(dx)||!Double.isFinite(dy)||Math.hypot(dx,dy)<1e-11)
            throw new IllegalArgumentException("Curve has a stationary or undefined tangent");
        // Reject severe jumps that indicate a pole or break in the parameterization.
        double[] mid=extraPoint(plot,(a+b)*.5);
        if(!finitePoint(mid)||Math.hypot(mid[0]-(left[0]+right[0])*.5,
                mid[1]-(left[1]+right[1])*.5)>Math.max(1e-6,.2*Math.hypot(right[0]-left[0],right[1]-left[1])))
            throw new IllegalArgumentException("Curve tangent is unstable near a discontinuity");
        return new CurveGeometry(t,center[0],center[1],dx,dy);
    }
    private static boolean finitePoint(double[] p){
        return Double.isFinite(p[0])&&Double.isFinite(p[1])&&Math.abs(p[0])<1e12&&Math.abs(p[1])<1e12;
    }
    /** Refined polygonal arc length in the parameter domain. Does not bridge non-finite points. */
    public double extraArcLength(int index,double from,double to){
        if(index<0||index>=extraPlots.size())throw new IllegalArgumentException("Invalid curve index");
        ExtraPlot curve=extraPlots.get(index);
        if(!Double.isFinite(from)||!Double.isFinite(to)||from<curve.from||to>curve.to||!(to>from))
            throw new IllegalArgumentException("Arc interval must be inside the parameter domain");
        double previous=curveLength(curve,from,to,256);
        double refined=curveLength(curve,from,to,1024);
        if(!Double.isFinite(refined)||Math.abs(refined-previous)>3e-4*Math.max(1,refined))
            throw new IllegalArgumentException("Arc length failed refinement; check sharp corners or poles");
        return refined;
    }
    private double curveLength(ExtraPlot curve,double from,double to,int slices){
        double[] prev=extraPoint(curve,from);
        if(!finitePoint(prev))throw new IllegalArgumentException("Undefined curve endpoint");
        double sum=0;
        for(int i=1;i<=slices;i++){
            double t=from+(to-from)*i/slices;
            double[] current=extraPoint(curve,t);
            double[] middle=extraPoint(curve,from+(to-from)*(i-.5)/slices);
            if(!finitePoint(current)||!finitePoint(middle))
                throw new IllegalArgumentException("Undefined curve interval");
            double chord=Math.hypot(current[0]-prev[0],current[1]-prev[1]);
            double split=Math.hypot(middle[0]-prev[0],middle[1]-prev[1])+Math.hypot(current[0]-middle[0],current[1]-middle[1]);
            if(!Double.isFinite(split)||split>1e12||split>Math.max(1e-9,3*chord+1e-7))
                throw new IllegalArgumentException("Curve arc is unstable near a discontinuity");
            sum+=split;prev=current;
        }
        return sum;
    }

    private void requireExtraVisible(ExtraPlot plot){
        for(int i=0;i<POINTS;i++){
            double t=plot.from+(plot.to-plot.from)*i/(POINTS-1.0);
            double[] p=extraPoint(plot,t);
            if(Double.isFinite(p[0])&&Double.isFinite(p[1])&&p[0]>=minX&&p[0]<=maxX)return;
        }
        throw new IllegalArgumentException("Plot has no real visible points within the X window");
    }
    private Curve sampleExtra(ExtraPlot plot){
        double[] xs=new double[POINTS],ys=new double[POINTS];
        boolean[] links=new boolean[POINTS];
        for(int i=0;i<POINTS;i++){
            double t=plot.from+(plot.to-plot.from)*i/(POINTS-1.0);
            double[] point=extraPoint(plot,t);
            xs[i]=point[0];ys[i]=point[1];
        }
        for(int i=1;i<POINTS;i++){
            if(!Double.isFinite(xs[i-1])||!Double.isFinite(ys[i-1])||
                    !Double.isFinite(xs[i])||!Double.isFinite(ys[i]))continue;
            double t=plot.from+(plot.to-plot.from)*(i-.5)/(POINTS-1.0);
            double[] midpoint=extraPoint(plot,t);
            if(!Double.isFinite(midpoint[0])||!Double.isFinite(midpoint[1]))continue;
            double jump=Math.hypot(xs[i]-xs[i-1],ys[i]-ys[i-1]);
            double departure=Math.hypot(midpoint[0]-(xs[i]+xs[i-1])*.5,
                    midpoint[1]-(ys[i]+ys[i-1])*.5);
            // Reject unknown poles and long teleport-like segments; never connect
            // across a missing or non-finite midpoint.
            links[i]=Double.isFinite(jump)&&Double.isFinite(departure)&&
                    jump<Math.max(5,(maxX-minX)*.9)&&
                    departure<=Math.max(1e-7,.35*Math.max(jump,1e-6));
        }
        return new Curve(plot.label(),xs,ys,links);
    }
    private Curve sampleFunction(String expression){
        double[] x=new double[POINTS],y=new double[POINTS];
        boolean[] connect=new boolean[POINTS];
        for(int i=0;i<POINTS;i++){
            x[i]=minX+(maxX-minX)*i/(POINTS-1.0);y[i]=eval(expression,x[i]);
        }
        for(int i=1;i<POINTS;i++)connect[i]=safeSegment(expression,x[i-1],y[i-1],x[i],y[i]);
        return new Curve(expression,x,y,connect);
    }
    private boolean safeSegment(String expression,double x0,double y0,double x1,double y1){
        if(!Double.isFinite(y0)||!Double.isFinite(y1))return false;
        double mid=eval(expression,x0+(x1-x0)/2);
        if(!Double.isFinite(mid))return false;
        double scale=Math.max(1,Math.max(Math.max(Math.abs(y0),Math.abs(y1)),Math.abs(mid)));
        return Math.abs(mid-(y0+y1)/2)<=.30*scale;
    }
    private Curve samplePiecewise(PiecewiseSpec spec,int index,int curveIndex,List<PiecewiseEndpoint> marks){
        ArrayList<Double> xs=new ArrayList<>(),ys=new ArrayList<>();
        ArrayList<Boolean> links=new ArrayList<>();
        for(int branch=0;branch<spec.expressions.length;branch++){
            double start=Math.max(minX,branch==0?minX:spec.cuts[branch-1]);
            double end=Math.min(maxX,branch==spec.cuts.length?maxX:spec.cuts[branch]);
            if(end<start)continue;
            String expr=spec.expressions[branch];
            int steps=Math.max(1,(int)Math.ceil(POINTS*(end-start)/(maxX-minX)));
            for(int i=0;i<=steps;i++){
                double x=i==steps?end:start+(end-start)*i/steps;
                double y=eval(expr,x);
                boolean link=i>0&&safeSegment(expr,xs.get(xs.size()-1),ys.get(ys.size()-1),x,y);
                xs.add(x);ys.add(y);links.add(link);
            }
        }
        for(int j=0;j<spec.cuts.length;j++){
            double x=spec.cuts[j];if(x<minX||x>maxX)continue;
            double left=eval(spec.expressions[j],x),right=eval(spec.expressions[j+1],x);
            if(Double.isFinite(left))marks.add(new PiecewiseEndpoint(x,left,spec.leftClosed[j],curveIndex));
            if(Double.isFinite(right))marks.add(new PiecewiseEndpoint(x,right,!spec.leftClosed[j],curveIndex));
        }
        double[] x=new double[xs.size()],y=new double[ys.size()];boolean[] connect=new boolean[links.size()];
        for(int i=0;i<x.length;i++){x[i]=xs.get(i);y[i]=ys.get(i);connect[i]=links.get(i);}
        return new Curve("Piecewise "+(index+1),x,y,connect);
    }
    public boolean showGrid(){return grid;}
    public void toggleGrid(){grid=!grid;}
    public double traceX(){return traceX;}
    public double minX(){return minX;}
    public double maxX(){return maxX;}
    private static void range(double a,double b){
        double width=b-a;
        if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(width)||
                width<MIN_SPAN||width>MAX_SPAN||!(a<b)||a+width/POINTS==a||b-width/POINTS==b)
            throw new IllegalArgumentException("Finite increasing range; width 10^-9 to 10^9 required");
    }
    private static String formula(String source){
        if(source==null||source.trim().isEmpty()||source.length()>160)
            throw new IllegalArgumentException("Function must contain 1–160 characters");
        String clean=source.trim();
        String lower=clean.toLowerCase(Locale.ROOT);
        if(lower.contains("ran#")||lower.contains("ranint")||lower.contains("random"))
            throw new IllegalArgumentException("Random-valued functions cannot be plotted deterministically");
        // Require a complete single scalar expression, not an equation or
        // the MathIO editor's temporarily incomplete virtual parentheses.
        if(clean.indexOf('=')>=0||clean.indexOf(';')>=0||clean.indexOf(':')>=0)
            throw new IllegalArgumentException("Enter the expression for y only (for example x^2)");
        int depth=0;
        for(int i=0;i<clean.length();i++){
            char ch=clean.charAt(i);
            if(ch=='(')depth++;
            else if(ch==')'&&--depth<0)throw new IllegalArgumentException("Unbalanced parentheses");
        }
        if(depth!=0)throw new IllegalArgumentException("Missing closing parenthesis");
        // Compile/check syntax via the existing AST parser, never a graph parser.
        MathIODocument.parse(clean);
        return clean;
    }
    public void add(String source){
        if(plotCount()>=MAX_CURVES)throw new IllegalArgumentException("Maximum ten graph curves");
        String clean=formula(source);
        if(formulas.contains(clean))throw new IllegalArgumentException("Function already plotted");
        // Syntax and representative-domain validation is deferred to scene();
        // domain-restricted functions are allowed even when x=0 is undefined.
        formulas.add(clean);
    }
    public void replace(int at,String source){
        if(at<0||at>=formulas.size())throw new IllegalArgumentException("Invalid function index");
        String clean=formula(source);
        if(!formulas.get(at).equals(clean)&&formulas.contains(clean))
            throw new IllegalArgumentException("Function already plotted");
        formulas.set(at,clean);
    }
    public void remove(int at){
        if(at<0||at>=formulas.size())throw new IllegalArgumentException("Invalid function index");
        formulas.remove(at);
    }
    public void window(double lower,double upper){
        range(lower,upper);minX=lower;maxX=upper;
        traceX=Math.max(lower,Math.min(upper,traceX));
        manualY=false;
    }
    public void yWindow(double lower,double upper){range(lower,upper);manualMinY=lower;manualMaxY=upper;manualY=true;}
    /** Equal screen-pixel scale for one x unit and one y unit, Enhanced-only. */
    public boolean equalAxes(){return equalAxes;}
    public void setEqualAxes(boolean enabled){equalAxes=enabled;}
    public void toggleEqualAxes(){equalAxes=!equalAxes;}
    public void autoFit(){manualY=false;}
    public void reset(){minX=-10;maxX=10;traceX=0;manualY=false;extraTrace=null;}
    public void zoom(double factor){
        if(!Double.isFinite(factor)||factor<=0)throw new IllegalArgumentException("Positive zoom factor required");
        double half=(maxX-minX)*factor/2;
        double middle=traceX;
        double lower=middle-half,upper=middle+half;
        range(lower,upper);minX=lower;maxX=upper;
        manualY=false;
    }
    public void pan(double relative){
        if(!Double.isFinite(relative)||Math.abs(relative)>10)
            throw new IllegalArgumentException("Invalid pan amount");
        double step=(maxX-minX)*relative;
        double lower=minX+step,upper=maxX+step;
        range(lower,upper);
        minX=lower;maxX=upper;traceX+=step;
    }
    public void trace(double at){
        if(!Double.isFinite(at))throw new IllegalArgumentException("Finite trace position required");
        traceX=Math.max(minX,Math.min(maxX,at));extraTrace=null;
    }
    public void traceStep(int direction){trace(traceX+direction*(maxX-minX)/40);}
    private double eval(String text,double at){
        Map<String,Complex> scoped=new HashMap<>(bindings);
        scoped.put("x",Complex.real(at));
        try{
            Complex output=MathIOEvaluator.eval(compiled(text),angle,scoped,Collections.emptyMap());
            if(output!=null&&output.finite()&&Double.isFinite(output.re)&&
               Math.abs(output.im)<=1e-10*Math.max(1,Math.abs(output.re)))return output.re;
        }catch(ArithmeticException|IllegalArgumentException ignored){/* domain or pole: gap */}
        return Double.NaN;
    }
    public double value(int index,double at){
        if(index<0||index>=formulas.size())throw new IllegalArgumentException("Invalid function index");
        if(!Double.isFinite(at))throw new IllegalArgumentException("Finite x required");
        return eval(formulas.get(index),at);
    }
    /** A newly edited graph must contribute at least one real sample in the
     * current visible window. Otherwise the UI must offer correction rather
     * than silently show an empty-colored legend for an unusable function. */
    public void requireVisible(int index){
        if(index<0||index>=formulas.size())throw new IllegalArgumentException("Invalid function index");
        for(int i=0;i<POINTS;i++){
            double at=minX+(maxX-minX)*i/(POINTS-1.0);
            if(Double.isFinite(value(index,at)))return;
        }
        throw new IllegalArgumentException("Function has no real values in the current X window");
    }
    public Scene scene(){
        if(statisticsView!=StatisticsView.XY_GRAPH)return statisticsScene();
        if(plotCount()==0 && scatter==null && shades.isEmpty() && regions.isEmpty())
            throw new IllegalArgumentException("Add a function, contour, inequality, piecewise plot, or scatter series");
        ArrayList<Curve> curves=new ArrayList<>();
        ArrayList<Double> values=new ArrayList<>();
        ArrayList<ShadedRegion> renderedShades=new ArrayList<>();
        ArrayList<PiecewiseEndpoint> marks=new ArrayList<>();
        ArrayList<SequencePoint> sequencePoints=new ArrayList<>();
        for(String expression:formulas){
            Curve sampled=sampleFunction(expression);curves.add(sampled);
            for(double y:sampled.y)if(Double.isFinite(y))values.add(y);
        }
        for(int i=0;i<piecewise.size();i++){
            Curve sampled=samplePiecewise(piecewise.get(i),i,curves.size(),marks);curves.add(sampled);
            for(double y:sampled.y)if(Double.isFinite(y))values.add(y);
        }
        for(ShadeSpec shade:shades){
            Curve boundary=sampleFunction(shade.expression);
            renderedShades.add(new ShadedRegion(shade,boundary));
            for(double y:boundary.y)if(Double.isFinite(y))values.add(y);
        }
        // Isolines are sampled against the selected Y window, or a bounded
        // symmetric Y view when automatic Y fitting has no ordinary function.
        double contourY0=manualY?manualMinY:-Math.max(10,(maxX-minX)*.5);
        double contourY1=manualY?manualMaxY:Math.max(10,(maxX-minX)*.5);
        for(String contour:implicit){
            EnhancedImplicitContour.Result data=EnhancedImplicitContour.sample(
                    (x,y)->evalXY(contour,x,y),minX,maxX,contourY0,contourY1,52);
            if(data.segmentCount()==0)throw new IllegalArgumentException(
                    "Implicit equation has no zero contour in the current window");
            curves.add(new Curve("F(x,y)=0: "+contour,data.x,data.y,data.connect));
            for(double y:data.y)if(Double.isFinite(y))values.add(y);
        }
        for(int i=0;i<sequences.size();i++){
            for(SequencePoint point:calculateSequence(sequences.get(i),i)){
                sequencePoints.add(point);
                if(point.index>=minX&&point.index<=maxX)values.add(point.value);
            }
        }
        for(ExtraPlot plot:extraPlots){
            Curve sampled=sampleExtra(plot);
            curves.add(sampled);
            for(int i=0;i<sampled.x.length;i++){
                if(Double.isFinite(sampled.x[i])&&Double.isFinite(sampled.y[i])&&
                        sampled.x[i]>=minX&&sampled.x[i]<=maxX)values.add(sampled.y[i]);
            }
        }
        if(scatter!=null){
            for(int i=0;i<scatter.size();i++){
                if(scatter.x(i)>=minX&&scatter.x(i)<=maxX)values.add(scatter.y(i));
            }
            if(scatter.regression){
                if(regressionModel==EnhancedRegression.Model.LINEAR){
                    double y0=scatter.intercept+scatter.slope*minX;
                    double y1=scatter.intercept+scatter.slope*maxX;
                    curves.add(new Curve("Linear fit",new double[]{minX,maxX},new double[]{y0,y1},
                            new boolean[]{false,true}));
                    values.add(y0);values.add(y1);
                }else{
                EnhancedRegression fitted=EnhancedRegression.fit(scatter,regressionModel);
                double[] xs=new double[POINTS],ys=new double[POINTS];
                boolean[] connected=new boolean[POINTS];
                for(int i=0;i<POINTS;i++){
                    xs[i]=minX+(maxX-minX)*i/(POINTS-1.0);
                    ys[i]=fitted.predict(xs[i]);
                    if(Double.isFinite(ys[i])&&Math.abs(ys[i])<=1e12){
                        values.add(ys[i]);
                        if(i>0&&Double.isFinite(ys[i-1])&&
                                Math.abs(ys[i]-ys[i-1])<MAX_SPAN)connected[i]=true;
                    }
                }
                curves.add(new Curve(regressionModel.name()+" fit",xs,ys,connected));
                }
            }
        }
        if(values.isEmpty()&&regions.isEmpty())throw new IllegalArgumentException("No real-valued samples in the selected range");
        double lo,hi;
        if(manualY){lo=manualMinY;hi=manualMaxY;}
        else{
            // Trim extreme samples so a single pole does not flatten the plot.
            Collections.sort(values);
            int n=values.size();
            if(n==0){lo=-Math.max(10,(maxX-minX)*.5);hi=-lo;}
            else{
            lo=values.get((int)Math.floor((n-1)*.015));
            hi=values.get((int)Math.ceil((n-1)*.985));
            if(!(hi>lo)){lo=values.get(0);hi=values.get(n-1);}
            if(!(hi>lo)){
                double padding=Math.max(1,Math.abs(lo)*.1);lo-=padding;hi+=padding;
            }else{
                double margin=(hi-lo)*.08;
                lo-=margin;hi+=margin;
            }
            }
        }
        range(lo,hi);
        ArrayList<RegionMask> masks=new ArrayList<>();
        for(RegionSpec spec:regions)masks.add(sampleRegion(spec,lo,hi));
        return new Scene(curves,minX,maxX,lo,hi,traceX,grid,equalAxes,extraTrace,scatter,
                renderedShades,masks,marks,sequencePoints,sequenceLabels());
    }
    /** Dedicated statistical graphics; never modifies the mathematical X window. */
    private Scene statisticsScene(){
        if(scatter==null)throw new IllegalArgumentException("No active statistical dataset");
        double[] ordered=scatter.ys();java.util.Arrays.sort(ordered);
        int n=ordered.length;
        double min=ordered[0],max=ordered[n-1],delta=max-min;
        if(!(delta>0))delta=Math.max(1,Math.abs(min)*.1);
        ArrayList<Curve> curves=new ArrayList<>();
        EnhancedScatterSeries markers=null;
        double x0=-1,x1=1,y0=0,y1=1;
        if(statisticsView==StatisticsView.HISTOGRAM){
            int bins=Math.min(12,Math.max(3,(int)Math.round(Math.sqrt(n))));
            double low=min-delta*.01,high=max+delta*.01,step=(high-low)/bins;
            double[] frequency=new double[bins];
            for(double value:ordered){
                int index=Math.max(0,Math.min(bins-1,(int)((value-low)/step)));
                frequency[index]++;
            }
            double top=0;for(double count:frequency)top=Math.max(top,count);
            double[] x=new double[8*bins],y=new double[x.length];boolean[] connect=new boolean[x.length];
            for(int j=0;j<bins;j++){
                int k=8*j;double left=low+step*j,right=left+step;
                double h=frequency[j];
                x[k]=left;y[k]=0; x[k+1]=left;y[k+1]=h;
                x[k+2]=left;y[k+2]=h; x[k+3]=right;y[k+3]=h;
                x[k+4]=right;y[k+4]=h;x[k+5]=right;y[k+5]=0;
                x[k+6]=right;y[k+6]=0;x[k+7]=left;y[k+7]=0;
                connect[k+1]=connect[k+3]=connect[k+5]=connect[k+7]=true;
            }
            curves.add(new Curve("HISTOGRAM (Y)",x,y,connect));
            x0=low;x1=high;y0=-Math.max(.1,top*.05);y1=top*1.15;
        }else if(statisticsView==StatisticsView.BOXPLOT){
            double q1=percentile(ordered,.25),median=percentile(ordered,.5),q3=percentile(ordered,.75);
            double[] x={-.6,-.6, -.6,.6, .6,.6, .6,-.6,
                    -.6,.6, 0,0, 0,0, -.18,.18, -.18,.18};
            double[] y={q1,q3, q3,q3, q3,q1, q1,q1,
                    median,median, min,q1, q3,max, min,min, max,max};
            boolean[] connect=new boolean[x.length];
            for(int j=1;j<x.length;j+=2)connect[j]=true;
            curves.add(new Curve("Y BOXPLOT",x,y,connect));
            x0=-1;x1=1;y0=min-delta*.2;y1=max+delta*.2;
        }else{
            double[] x=new double[n],y=new double[n];
            if(statisticsView==StatisticsView.RESIDUALS){
                EnhancedRegression fit=regression();
                for(int i=0;i<n;i++){x[i]=scatter.x(i);y[i]=scatter.y(i)-fit.predict(x[i]);}
                // Zero reference is added after finding the measured X range.
            }else{
                for(int i=0;i<n;i++){
                    x[i]=CWMath.inverseNormal((i+.5)/n,0,1);
                    y[i]=ordered[i];
                }
            }
            markers=EnhancedScatterSeries.create(x,y,false);
            x0=x[0];x1=x[0];y0=y[0];y1=y[0];
            for(int i=1;i<n;i++){
                x0=Math.min(x0,x[i]);x1=Math.max(x1,x[i]);
                y0=Math.min(y0,y[i]);y1=Math.max(y1,y[i]);
            }
            if(!(x1>x0)){x0-=1;x1+=1;}
            if(!(y1>y0)){y0-=1;y1+=1;}
            double xmargin=(x1-x0)*.1,ymargin=(y1-y0)*.1;
            x0-=xmargin;x1+=xmargin;y0-=ymargin;y1+=ymargin;
            if(statisticsView==StatisticsView.RESIDUALS)
                curves.add(new Curve("ZERO RESIDUAL",new double[]{x0,x1},
                        new double[]{0,0},new boolean[]{false,true}));
        }
        if(!Double.isFinite(x0+x1+y0+y1)||!(x1>x0)||!(y1>y0))
            throw new IllegalArgumentException("Statistical plot exceeds numeric limits");
        return new Scene(curves,x0,x1,y0,y1,Math.max(x0,Math.min(x1,traceX)),grid,false,
                null,markers,Collections.emptyList(),Collections.emptyList(),Collections.emptyList(),
                Collections.emptyList(),Collections.emptyList());
    }
    private static double percentile(double[] ordered,double p){
        double at=(ordered.length-1)*p;int lo=(int)Math.floor(at),hi=(int)Math.ceil(at);
        return ordered[lo]*(1-(at-lo))+ordered[hi]*(at-lo);
    }
    private static double bisect(EnhancedGraphWorkspace graph,int left,int right,double a,double b){
        double fa=graph.difference(left,right,a),fb=graph.difference(left,right,b);
        if(!Double.isFinite(fa)||!Double.isFinite(fb)||fa*fb>0)
            throw new IllegalArgumentException("No bracketed root in this interval");
        if(fa==0)return a;
        if(fb==0)return b;
        for(int i=0;i<75;i++){
            double mid=a+(b-a)/2;
            if(mid==a||mid==b)break;
            double fm=graph.difference(left,right,mid);
            if(!Double.isFinite(fm))throw new IllegalArgumentException("Discontinuity encountered; not a root");
            if(fm==0)return mid;
            if(Math.signum(fm)==Math.signum(fa)){a=mid;fa=fm;}else{b=mid;fb=fm;}
        }
        double solution=a+(b-a)/2;
        double residual=graph.difference(left,right,solution);
        // Reject zero crossings at poles and badly conditioned jumps.
        double tolerance=1e-6*Math.max(1,Math.max(Math.abs(graph.value(left,solution)),
                right<0?0:Math.abs(graph.value(right,solution))));
        if(!Double.isFinite(residual)||Math.abs(residual)>tolerance)
            throw new IllegalArgumentException("No finite root: discontinuity or no convergence");
        return solution;
    }
    private double difference(int a,int b,double x){
        double one=value(a,x),two=b<0?0:value(b,x);
        return Double.isFinite(one)&&Double.isFinite(two)?one-two:Double.NaN;
    }
    private double rootOrIntersection(int first,int second){
        if(first<0||first>=formulas.size()||second>=formulas.size()||second==first)
            throw new IllegalArgumentException("Invalid functions for analysis");
        double best=Double.NaN,distance=Double.POSITIVE_INFINITY;
        // Sample an unmodified real-valued difference. The signed pass detects
        // crossing roots; the second pass refines even-multiplicity tangencies.
        final int steps=480;
        double[] xs=new double[steps+1],ys=new double[steps+1];
        for(int i=0;i<=steps;i++){
            xs[i]=minX+(maxX-minX)*i/steps;
            ys[i]=difference(first,second,xs[i]);
        }
        for(int i=0;i<=steps;i++){
            double v=ys[i],x=xs[i];
            if(!Double.isFinite(v))continue;
            if(Math.abs(v)<=1e-14 && Math.abs(x-traceX)<distance){
                best=x;distance=Math.abs(x-traceX);
            }
            if(i==0||!Double.isFinite(ys[i-1])||Math.signum(ys[i-1])==Math.signum(v))continue;
            try{
                double found=bisect(this,first,second,xs[i-1],x);
                double delta=Math.abs(found-traceX);
                if(delta<distance){best=found;distance=delta;}
            }catch(IllegalArgumentException ignored){/* pole is not a root */}
        }
        for(int i=1;i<steps;i++){
            double a=ys[i-1],mid=ys[i],b=ys[i+1];
            if(!Double.isFinite(a)||!Double.isFinite(mid)||!Double.isFinite(b))continue;
            if(!(Math.abs(mid)<Math.abs(a)&&Math.abs(mid)<Math.abs(b)))continue;
            double left=xs[i-1],right=xs[i+1];
            final double ratio=(Math.sqrt(5)-1)/2;
            double p=right-ratio*(right-left),q=left+ratio*(right-left);
            double fp=Math.abs(difference(first,second,p)),fq=Math.abs(difference(first,second,q));
            boolean valid=Double.isFinite(fp)&&Double.isFinite(fq);
            for(int k=0;k<78&&valid;k++){
                if(fp<fq){right=q;q=p;fq=fp;p=right-ratio*(right-left);
                    fp=Math.abs(difference(first,second,p));valid=Double.isFinite(fp);}
                else{left=p;p=q;fp=fq;q=left+ratio*(right-left);
                    fq=Math.abs(difference(first,second,q));valid=Double.isFinite(fq);}
            }
            if(!valid)continue;
            double candidate=(left+right)*.5, residual=Math.abs(difference(first,second,candidate));
            // A positive extremum (e.g. x² + 0.001) is not a root. This is a
            // numeric approximation, not a proof for sub-machine-precision offsets.
            double tolerance=2e-13*Math.max(1,Math.max(Math.abs(a),Math.abs(b)));
            double xdist=Math.abs(candidate-traceX);
            if(Double.isFinite(residual)&&residual<=tolerance&&xdist<distance){
                best=candidate;distance=xdist;
            }
        }
        if(!Double.isFinite(best))
            throw new IllegalArgumentException("No verified numerical root in the current X window");
        return best;
    }
    /** Root closest to cursor, within the visible X window (bracketing only). */
    public double root(int index){return rootOrIntersection(index,-1);}
    public double intersection(int a,int b){return rootOrIntersection(a,b);}
    public double derivative(int index,double at){
        if(!Double.isFinite(at))throw new IllegalArgumentException("Finite x required");
        double h=Math.max(1e-6,Math.abs(at)*1e-5);
        double a=value(index,at-h),b=value(index,at+h),center=value(index,at);
        if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(center))
            throw new IllegalArgumentException("Derivative undefined near this point");
        double left=(center-a)/h,right=(b-center)/h;
        if(Math.abs(left-right)>0.01*Math.max(1,Math.abs((b-a)/(2*h))))
            throw new IllegalArgumentException("Derivative unstable near a corner or discontinuity");
        return (b-a)/(2*h);
    }
    /** Numeric definite integral; Enhanced only. Reject undefined intervals,
     * poles and results that fail the refinement convergence check. This is
     * NOT a symbolic antiderivative and does not change calculator memory. */
    public double integral(int index,double lower,double upper){
        if(!Double.isFinite(lower)||!Double.isFinite(upper)||!(lower<upper))
            throw new IllegalArgumentException("Integration bounds must be finite and increasing");
        double span=upper-lower;
        if(!Double.isFinite(span)||span<MIN_SPAN||span>MAX_SPAN)
            throw new IllegalArgumentException("Integration interval is outside the supported range");
        double coarse=simpson(index,lower,upper,256);
        double fine=simpson(index,lower,upper,1024);
        double tolerance=2e-6*Math.max(1,Math.max(Math.abs(coarse),Math.abs(fine)));
        if(!Double.isFinite(fine)||Math.abs(fine-coarse)>tolerance)
            throw new IllegalArgumentException("Integral did not converge; check discontinuities and interval");
        return fine;
    }
    /** Length of a smooth y=f(x) curve on an interval, via adaptive Simpson refinement. */
    public double arcLength(int index,double lower,double upper){
        return integrateAnalysis(index,-1,lower,upper,0);
    }
    /** Geometric unsigned area between two y=f(x) graphs. */
    public double areaBetween(int first,int second,double lower,double upper){
        return integrateAnalysis(first,second,lower,upper,1);
    }
    private double integrateAnalysis(int first,int second,double lower,double upper,int mode){
        if(first<0||first>=formulas.size()||
                (mode==1&&(second<0||second>=formulas.size()||second==first)))
            throw new IllegalArgumentException("Select valid graph functions");
        if(!Double.isFinite(lower)||!Double.isFinite(upper)||!(lower<upper)||
                !Double.isFinite(upper-lower)||(upper-lower)>MAX_SPAN||(upper-lower)<MIN_SPAN)
            throw new IllegalArgumentException("Select a finite increasing interval");
        double coarse=analysisSimpson(first,second,lower,upper,256,mode);
        double fine=analysisSimpson(first,second,lower,upper,1024,mode);
        if(!Double.isFinite(fine)||Math.abs(fine-coarse)>1e-4*Math.max(1,Math.abs(fine)))
            throw new IllegalArgumentException("Analysis did not converge: change interval or inspect a corner");
        return fine;
    }
    private double analysisSimpson(int first,int second,double a,double b,int slices,int mode){
        double step=(b-a)/slices,sum=0;
        for(int i=0;i<=slices;i++){
            double at=i==slices?b:a+step*i;
            double value;
            if(mode==0){double slope=derivative(first,at);value=Math.hypot(1,slope);}
            else{
                double yy=value(first,at),zz=value(second,at);
                value=Math.abs(yy-zz);
            }
            if(!Double.isFinite(value)||value>1e12)
                throw new IllegalArgumentException("Undefined analysis interval");
            sum+=(i==0||i==slices?1:i%2==0?2:4)*value;
        }
        return sum*step/3;
    }
    private double simpson(int index,double a,double b,int slices){
        double h=(b-a)/slices;
        double sum=0;
        double previous=Double.NaN;
        for(int i=0;i<=slices;i++){
            double x=i==slices?b:a+i*h;
            double y=value(index,x);
            if(!Double.isFinite(y))throw new IllegalArgumentException("Undefined point in integration interval");
            if(i>0){
                double mid=value(index,(x+(i==1?a:a+(i-1)*h))*.5);
                if(!Double.isFinite(mid))throw new IllegalArgumentException("Discontinuity in integration interval");
                // Avoid integrating through an unresolved pole between samples.
                double localScale=Math.max(1,Math.max(Math.abs(previous),Math.abs(y)));
                if(Math.abs(mid-(previous+y)*.5)>Math.max(1e5,100*localScale))
                    throw new IllegalArgumentException("Sharp discontinuity in integration interval");
            }
            sum+=(i==0||i==slices?1:(i%2==0?2:4))*y;
            previous=y;
        }
        double result=sum*h/3;
        if(!Double.isFinite(result))throw new IllegalArgumentException("Integral overflow");
        return result;
    }
    public static final class Extremum {
        public final double x,y;
        public final boolean maximum;
        private Extremum(double x,double y,boolean maximum){this.x=x;this.y=y;this.maximum=maximum;}
    }
    /** Find a sampled, isolated interior local extremum nearest the cursor.
     * Uses golden-section refinement; flat functions and endpoint extrema
     * are intentionally not reported as local extrema. */
    public Extremum extremum(int index,boolean maximum){
        double step=(maxX-minX)/480.;
        double bestX=Double.NaN,bestDistance=Double.POSITIVE_INFINITY;
        int bestI=-1;
        for(int i=1;i<480;i++){
            double x=minX+i*step;
            double a=value(index,x-step),b=value(index,x),c=value(index,x+step);
            if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(c))continue;
            double scale=Math.max(1,Math.max(Math.abs(a),Math.max(Math.abs(b),Math.abs(c))));
            double epsilon=1e-12*scale;
            boolean candidate=maximum?(b>=a&&b>=c&&b>a+epsilon&&b>c+epsilon):
                    (b<=a&&b<=c&&b<a-epsilon&&b<c-epsilon);
            if(candidate&&Math.abs(x-traceX)<bestDistance){bestX=x;bestDistance=Math.abs(x-traceX);bestI=i;}
        }
        if(bestI<0)throw new IllegalArgumentException("No isolated interior "+(maximum?"maximum":"minimum")+" in visible X window");
        double a=bestX-step,b=bestX+step;
        final double golden=(Math.sqrt(5)-1)/2;
        double x1=b-golden*(b-a),x2=a+golden*(b-a);
        double f1=value(index,x1),f2=value(index,x2);
        for(int j=0;j<75;j++){
            if(!Double.isFinite(f1)||!Double.isFinite(f2))
                throw new IllegalArgumentException("Extremum lies near undefined values");
            if((maximum?f1>f2:f1<f2)){
                b=x2;x2=x1;f2=f1;x1=b-golden*(b-a);f1=value(index,x1);
            }else{
                a=x1;x1=x2;f1=f2;x2=a+golden*(b-a);f2=value(index,x2);
            }
        }
        double x=a+(b-a)*.5,y=value(index,x);
        if(!Double.isFinite(y))throw new IllegalArgumentException("Extremum evaluation failed");
        return new Extremum(x,y,maximum);
    }

}
