package com.novacalc.app.math;
/** Two-way Advanced-only graph/worksheet synchronization.
 * Graph edits validate a candidate worksheet first. Roll back the function
 * if any computation or worksheet update fails; never touch physical modes. */
public final class AdvancedGraphTableBridge {
    private final EnhancedGraphWorkspace graph;
    private final AdvancedLinkedWorkbook workbook;
    public AdvancedGraphTableBridge(EnhancedGraphWorkspace graph,AdvancedLinkedWorkbook sheet){
        if(graph==null||sheet==null)throw new IllegalArgumentException("Graph and worksheet required");
        this.graph=graph;workbook=sheet;workbook.attachGraph(graph);
    }
    public void editFunction(int index,String expression){
        String old=graph.formulas().get(index);
        try{
            graph.replace(index,expression);
            graph.requireVisible(index);
            graph.scene();
        }catch(RuntimeException failure){graph.replace(index,old);throw failure;}
    }
    public void resample(double start,double end,int rows){
        workbook.sampleGraph(start,end,rows);
    }
    /** Atomic from user viewpoint: successful edit and new live sample table,
     * otherwise original expression AND worksheet cells are preserved. */
    public void editAndResample(int index,String expression,double start,double end,int rows){
        String old=graph.formulas().get(index);
        try{
            editFunction(index,expression);
            workbook.sampleGraph(start,end,rows);
        }catch(RuntimeException failure){graph.replace(index,old);throw failure;}
    }
    /** Editing a worksheet x value changes the graph trace, with no
     * expression rewriting. Invalid cells keep the previous trace. */
    public double traceAtCell(String address){
        double x=workbook.evaluate(address);
        if(!Double.isFinite(x))throw new IllegalArgumentException("Trace requires a finite spreadsheet value");
        graph.trace(x);return graph.traceX();
    }
    public String status(String cell){
        return "Graph f1="+(graph.formulas().isEmpty()?"(none)":graph.formulas().get(0))+" | trace x="+graph.traceX()+
            " | "+cell+"="+workbook.evaluate(cell)+" | sheet revision="+workbook.revision();
    }
}
