package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Physical-style fx-991CW Statistics results sequence. The model contains
 * unrounded numbers; all display rounding is deferred to DisplayFormat.
 * The fx-991ES uses menu-based individual STAT commands instead.
 */
public final class StatisticsResultLayout {
    private StatisticsResultLayout() {}
    public static final class Row {
        public final String label;
        public final double value;
        Row(String label,double value){this.label=label;this.value=value;}
    }
    private static void add(List<Row> out,String label,double value){
        if(Double.isFinite(value))out.add(new Row(label,value));
    }
    /** Exact CW 1-Var / 2-Var results row order from the fx-991CW user guide. */
    public static List<Row> cw(StatisticsTable.Summary s,boolean paired){
        if(s==null)throw new IllegalArgumentException("Statistics summary required");
        List<Row> rows=new ArrayList<>();
        add(rows,"x̄",s.meanX);
        add(rows,"Σx",s.sumX);
        add(rows,"Σx²",s.sumX2);
        add(rows,"σ²x",s.popVarX);
        add(rows,"σx",s.popSdX);
        add(rows,"s²x",s.sampleVarX);
        add(rows,"sx",s.sampleSdX);
        add(rows,"n",s.n);
        if(paired){
            add(rows,"ȳ",s.meanY);
            add(rows,"Σy",s.sumY);
            add(rows,"Σy²",s.sumY2);
            add(rows,"σ²y",s.popVarY);
            add(rows,"σy",s.popSdY);
            add(rows,"s²y",s.sampleVarY);
            add(rows,"sy",s.sampleSdY);
            add(rows,"Σxy",s.sumXY);
            add(rows,"Σx³",s.sumX3);
            add(rows,"Σx²y",s.sumX2Y);
            add(rows,"Σx⁴",s.sumX4);
            add(rows,"min(x)",s.minX);
            add(rows,"max(x)",s.maxX);
            add(rows,"min(y)",s.minY);
            add(rows,"max(y)",s.maxY);
        }else{
            add(rows,"min(x)",s.minX);
            add(rows,"Q1",s.q1);
            add(rows,"Med",s.median);
            add(rows,"Q3",s.q3);
            add(rows,"max(x)",s.maxX);
        }
        return Collections.unmodifiableList(rows);
    }
    /** CW calculator-key state: EXE saves a typed cell, or opens result options. */
    public static boolean openOptionsOnExe(boolean cwProfile,boolean typing){
        return cwProfile && !typing;
    }
}
