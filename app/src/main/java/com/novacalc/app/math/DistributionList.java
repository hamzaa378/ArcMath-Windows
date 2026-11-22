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
    private int row=0;
    /** 0 = x input, 1 = calculated P cell. */
    private int column=0;
    private boolean typing=false;
    private String draft="";
    private boolean calculated=false;
    private int n=5;
    private double p=.5,lambda=3;

    public DistributionList(Kind kind){
        if(kind==null)throw new IllegalArgumentException("Type required");
        this.kind=kind;inputs.add("");
    }
    public int row(){return row;}
    public int column(){return column;}
    public void selectColumn(int column){
        if(column<0||column>1||column==1&&!calculated)
            throw new IllegalArgumentException("Distribution P is not calculated");
        this.column=column;
    }
    /** Select the value displayed in the active x/P cell for CATALOG Store. */
    public double selectedNumericValue(){
        commit();
        if(column==0){
            if(inputs.get(row).isEmpty())throw new IllegalArgumentException("Selected x is blank");
            return Double.parseDouble(inputs.get(row));
        }
        if(!calculated||probabilityAt(row).equals("ERROR")||inputs.get(row).isEmpty())
            throw new IllegalArgumentException("Selected probability is not numeric");
        return probabilityFor(parseInteger(inputs.get(row)));
    }
    public int rows(){return inputs.size();}
    public int firstVisibleRow(){return Math.max(0,Math.min(row-1,Math.max(0,inputs.size()-4)));}
    public boolean typing(){return typing;}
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
        commit();row=index;
    }
    public void move(String direction){
        commit();
        if("UP".equals(direction))row=Math.max(0,row-1);
        else if("DOWN".equals(direction))row=Math.min(inputs.size()-1,row+1);
        else if("LEFT".equals(direction))column=0;
        else if("RIGHT".equals(direction)){if(calculated)column=1;}
        else throw new IllegalArgumentException("Direction");
    }
    public void insert(String character){
        if(character==null||character.isEmpty())return;
        if(column==1)throw new IllegalArgumentException("P values cannot be edited");
        if(!typing){draft="";typing=true;}
        if(draft.length()+character.length()>12)throw new IllegalArgumentException("Value too long");
        draft+=character;invalidateResults();
    }
    public void backspace(){
        if(!typing){draft=inputs.get(row);typing=true;}
        if(!draft.isEmpty())draft=draft.substring(0,draft.length()-1);
        invalidateResults();
    }
    public void commit(){
        if(typing){
            String value=draft.trim();
            if(!value.isEmpty())parseInteger(value);
            inputs.set(row,value);typing=false;draft="";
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
        return true;
    }
    public void set(int index,String value){
        select(index);insert(value);commit();
    }
    public void insertRow(){
        commit();if(inputs.size()>=MAX_ROWS)throw new IllegalArgumentException("Maximum 45 entries");
        inputs.add(row,"0");invalidateResults();
    }
    public void deleteRow(){
        commit();inputs.remove(row);
        if(inputs.isEmpty())inputs.add("");
        row=Math.min(row,inputs.size()-1);invalidateResults();
    }
    public void deleteAll(){inputs.clear();inputs.add("");probabilities.clear();row=0;column=0;typing=false;draft="";calculated=false;}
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
        if(trials<0||trials>10000||!Double.isFinite(success)||success<0||success>1)
            throw new IllegalArgumentException("N >= 0 and 0 <= p <= 1 required");
        n=trials;p=success;calculate(formatter);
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
            int x=parseInteger(s);
            try{
                // The CW keeps an invalid x in the list and prints ERROR
                // for that P row rather than rejecting the whole dataset.
                if(x<0||(binomial()&&x>n))throw new IllegalArgumentException("x out of distribution range");
                double result=probabilityFor(x);
                probabilities.add(Double.isFinite(result)?formatter.format(result):"ERROR");
            }catch(RuntimeException error){probabilities.add("ERROR");}
        }
        calculated=true;
    }
    private double probabilityFor(int x){
        if(x<0||(binomial()&&x>n))throw new IllegalArgumentException("x out of distribution range");
        switch(kind){
            case BINOMIAL_PD:return ProbabilityMath.binomial(n,x,p);
            case BINOMIAL_CD:return ProbabilityMath.binomialCdf(n,x,p);
            case POISSON_PD:return ProbabilityMath.poisson(x,lambda);
            default:return ProbabilityMath.poissonCdf(x,lambda);
        }
    }
    private void invalidateResults(){calculated=false;probabilities.clear();column=0;}
    private static int parseInteger(String text){
        try{
            double value=Double.parseDouble(text);
            if(!Double.isFinite(value)||value<Integer.MIN_VALUE||value>Integer.MAX_VALUE||value!=Math.rint(value))
                throw new IllegalArgumentException("x must be a whole number from 0 to 10000");
            return (int)value;
        }catch(NumberFormatException ex){throw new IllegalArgumentException("x must be an integer");}
    }
}
