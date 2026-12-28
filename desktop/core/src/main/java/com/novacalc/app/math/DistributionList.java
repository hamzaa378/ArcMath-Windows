package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** fx-991CW-style distribution x/P list, max 45 x entries.
 * Entire state is platform independent so key-entry behavior can be regression tested.
 */
public final class DistributionList {
    public enum Kind { BINOMIAL_PD, BINOMIAL_CD, POISSON_PD, POISSON_CD }
    public static final int MAX_ROWS=45;
    public final Kind kind;
    private final List<String> inputs=new ArrayList<>();
    private final List<String> probabilities=new ArrayList<>();
    private int row=0,firstRow=0;
    private final java.util.function.ToDoubleFunction<String> evaluateInput;
    private final java.util.function.Function<String,Complex> exactEvaluator;
    private java.math.BigDecimal exactP;
    /** 0 = x input, 1 = calculated P cell. */
    private int column=0;
    private boolean typing=false;
    private String draft="";
    private int caret;
    private boolean calculated=false;
    private int n=5;
    private double p=.5,lambda=3;

    public DistributionList(Kind kind){this(kind,null);}
    /** Physical editor supplies the live variable/angle-aware scalar evaluator.
     * The legacy generic list retains its stricter integer-only input. */
    public DistributionList(Kind kind,java.util.function.ToDoubleFunction<String> evaluator){this(kind,evaluator,null);}
    public static DistributionList physical(Kind kind,java.util.function.Function<String,Complex> evaluator){
        return new DistributionList(kind,null,java.util.Objects.requireNonNull(evaluator));
    }
    private DistributionList(Kind kind,java.util.function.ToDoubleFunction<String> evaluator,java.util.function.Function<String,Complex> exact){
        if(kind==null)throw new IllegalArgumentException("Type required");
        this.kind=kind;this.evaluateInput=evaluator;this.exactEvaluator=exact;inputs.add("");
    }
    private boolean physical(){return evaluateInput!=null||exactEvaluator!=null;}
    public int row(){return row;}
    public int column(){return column;}
    public void selectColumn(int column){
        if(column<0||column>1||column==1&&!calculated)
            throw new IllegalArgumentException("Distribution P is not calculated");
        this.column=column;
    }
    /** Select the value displayed in the active x/P cell for CATALOG Store. */
    public double selectedNumericValue(){return selectedComplex().re;}
    public Complex selectedComplex(){
        commit();
        if(column==0){
            if(inputs.get(row).isEmpty())throw new IllegalArgumentException("Selected x is blank");
            return exactEvaluator!=null?Complex.physicalDecimal(new java.math.BigDecimal(inputs.get(row)),false):Complex.real(Double.parseDouble(inputs.get(row)));
        }
        if(!calculated||probabilityAt(row).equals("ERROR")||inputs.get(row).isEmpty())
            throw new IllegalArgumentException("Selected probability is not numeric");
        Complex result=Complex.real(probabilityFor(parseInteger(inputs.get(row))));
        return physical()?PhysicalRangePolicy.checked(result,0):result;
    }
    public int rows(){return inputs.size();}
    public int firstVisibleRow(){return !physical()?Math.max(0,Math.min(row-1,Math.max(0,inputs.size()-4))):firstRow;}
    private void keepVisible(){
        if(row<firstRow)firstRow=row;
        if(row>=firstRow+4)firstRow=row-3;
        firstRow=Math.max(0,Math.min(firstRow,Math.max(0,inputs.size()-4)));
    }
    public boolean typing(){return typing;}
    public int caret(){return caret;}
    public String draftDisplay(){return draft.substring(0,caret)+"│"+draft.substring(caret);}
    public void replaceDraft(String value,int position){
        if(column==1)throw new IllegalArgumentException("P values cannot be edited");
        if(value.length()>(physical()?99:12))throw new IllegalArgumentException("Value too long");
        draft=value;caret=Math.max(0,Math.min(position,draft.length()));typing=true;invalidateResults();
    }
    public boolean calculated(){return calculated;}
    public boolean binomial(){return kind==Kind.BINOMIAL_PD||kind==Kind.BINOMIAL_CD;}
    public String title(){return kind.name().replace('_',' ');}
    public String inputAt(int index){return index==row&&typing?draft:inputs.get(index);}
    public String probabilityAt(int index){return calculated&&index<probabilities.size()?probabilities.get(index):"";}
    public int trials(){return n;}
    public double successProbability(){return p;}
    public double mean(){return lambda;}
    public void select(int index){
        if(index<0||index>=inputs.size())throw new IllegalArgumentException("Invalid distribution row");
        commit();row=index;keepVisible();
    }
    public void move(String direction){
        commit();
        if("UP".equals(direction))row=Math.max(0,row-1);
        else if("DOWN".equals(direction))row=Math.min(inputs.size()-1,row+1);
        else if("LEFT".equals(direction))column=0;
        else if("RIGHT".equals(direction)){if(calculated)column=1;}
        else throw new IllegalArgumentException("Direction");
        keepVisible();
    }
    public void insert(String character){
        if(character==null||character.isEmpty())return;
        if(column==1)throw new IllegalArgumentException("P values cannot be edited");
        if(!typing){draft="";caret=0;typing=true;}
        replaceDraft(draft.substring(0,caret)+character+draft.substring(caret),caret+character.length());
    }
    public void backspace(){
        if(!typing){draft=inputs.get(row);caret=draft.length();typing=true;}
        if(caret>0)replaceDraft(draft.substring(0,caret-1)+draft.substring(caret),caret-1);
        else invalidateResults();
    }
    public void commit(){
        if(typing){
            String value=draft.trim();
            if(!value.isEmpty()){
                if(exactEvaluator!=null){
                    Complex calculated=exactEvaluator.apply(value);
                    if(!calculated.finite()||calculated.im!=0)throw new ArithmeticException("Math ERROR");
                    value=PhysicalDistributionMath.editable(calculated);
                }else if(evaluateInput==null)parseInteger(value);
                else{
                    double n=evaluateInput.applyAsDouble(value);
                    if(!Double.isFinite(n))throw new ArithmeticException("Math ERROR");
                    value=PhysicalDistributionMath.editable(Complex.real(n));
                }
            }
            inputs.set(row,value);typing=false;draft="";caret=0;
        }
    }
    /** EXE after typing stores x and moves to the next available row.
     * EXE on a non-typing row opens the parameter editor (handled by UI).
     */
    public boolean exe(){
        if(!typing)return false;
        commit();
        if(row==inputs.size()-1&&inputs.size()<MAX_ROWS){inputs.add("");row++;}
        else if(row<inputs.size()-1)row++;
        keepVisible();return true;
    }
    public void set(int index,String value){
        select(index);insert(value);commit();
    }
    public void insertRow(){
        commit();if(inputs.size()>=MAX_ROWS)throw new IllegalArgumentException("Maximum 45 entries");
        inputs.add(row,"0");invalidateResults();keepVisible();
    }
    public void deleteRow(){
        commit();inputs.remove(row);
        if(inputs.isEmpty())inputs.add("");
        row=Math.min(row,inputs.size()-1);invalidateResults();keepVisible();
    }
    public void deleteAll(){inputs.clear();inputs.add("");probabilities.clear();row=0;firstRow=0;column=0;typing=false;draft="";caret=0;calculated=false;}
    public int dataRows(){
        int count=0;
        for(String s:inputs)if(!s.isEmpty())count++;
        return count;
    }
    public List<Integer> values(){
        commit();List<Integer> result=new ArrayList<>();
        for(String s:inputs)if(!s.isEmpty())result.add(parseInteger(s));
        return Collections.unmodifiableList(result);
    }
    public void calculateBinomial(int trials,double success,DisplayFormat formatter){
        if(!binomial())throw new IllegalStateException("Expected Poisson parameters");
        if(trials<0||trials>ProbabilityMath.MAX_DISCRETE_COUNT||!Double.isFinite(success)||success<0||success>1)
            throw new IllegalArgumentException("N >= 0 and 0 <= p <= 1 required");
        n=trials;p=success;exactP=null;calculate(formatter);
    }
    public void calculateBinomial(int trials,java.math.BigDecimal success,DisplayFormat formatter){
        if(!binomial())throw new IllegalStateException("Expected Poisson parameters");
        if(trials<0||trials>ProbabilityMath.MAX_DISCRETE_COUNT||success.signum()<0||success.compareTo(java.math.BigDecimal.ONE)>0)
            throw new IllegalArgumentException("N >= 0 and 0 <= p <= 1 required");
        n=trials;p=success.doubleValue();exactP=success;calculate(formatter);
    }
    public void calculatePoisson(double mean,DisplayFormat formatter){
        if(binomial())throw new IllegalStateException("Expected Binomial parameters");
        if(!Double.isFinite(mean)||mean<0)throw new IllegalArgumentException("λ must be positive");
        lambda=mean;calculate(formatter);
    }
    private void calculate(DisplayFormat formatter){
        if(formatter==null)throw new IllegalArgumentException("Format required");
        commit();if(dataRows()==0)throw new IllegalArgumentException("Enter at least one x value");
        probabilities.clear();
        for(String s:inputs){
            if(s.isEmpty()){probabilities.add("");continue;}
            try{
                int x=parseInteger(s);
                // The CW keeps an invalid x in the list and prints ERROR
                // for that P row rather than rejecting the whole dataset.
                if(x<0||(binomial()&&x>n))throw new IllegalArgumentException("x out of distribution range");
                double result=probabilityFor(x);
                if(physical())result=PhysicalRangePolicy.checked(Complex.real(result),0).re;
                probabilities.add(Double.isFinite(result)?formatter.format(result):"ERROR");
            }catch(RuntimeException error){probabilities.add("ERROR");}
        }
        calculated=true;
        // Original manual result screen returns to the first x cell.
        if(physical()){row=0;column=0;firstRow=0;}
    }
    private double probabilityFor(int x){
        if(x<0||(binomial()&&x>n))throw new IllegalArgumentException("x out of distribution range");
        switch(kind){
            case BINOMIAL_PD:return exactP!=null?PhysicalDistributionMath.binomial(n,x,exactP,false):ProbabilityMath.binomial(n,x,p);
            case BINOMIAL_CD:return exactP!=null?PhysicalDistributionMath.binomial(n,x,exactP,true):ProbabilityMath.binomialCdf(n,x,p);
            case POISSON_PD:return ProbabilityMath.poisson(x,lambda);
            default:return ProbabilityMath.poissonCdf(x,lambda);
        }
    }
    private void invalidateResults(){calculated=false;probabilities.clear();column=0;}
    private static int parseInteger(String text){
        try{return new java.math.BigDecimal(text).intValueExact();}
        catch(NumberFormatException|ArithmeticException ex){throw new IllegalArgumentException("x must be a whole number within the distribution range");}
    }
}
