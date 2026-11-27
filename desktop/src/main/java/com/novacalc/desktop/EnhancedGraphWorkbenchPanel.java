package com.novacalc.desktop;

import com.novacalc.app.math.EnhancedGraphWorkspace;
import com.novacalc.app.math.EnhancedGraphTable;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.Complex;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Embedded desktop adaptation of the Android 4.21.1 EnhancedGraphWorkspace.
 * All sampling, domain checks, tracing and table values use Android pure-Java
 * source; this class only draws the scene and dispatches controls. */
public final class EnhancedGraphWorkbenchPanel extends JPanel {
    private EnhancedGraphWorkspace graph;
    // All graph parameters are edited with the physical calculator keypad, in
    // its LCD. The graph side area contains visual output/actions, NOT textboxes.
    private final GraphKeypadEditor keypad;
    private final DesktopModel model;
    private final Runnable onInputChanged;
    private final JLabel editingHint=new JLabel("",JLabel.LEFT);
    private final JLabel status=new JLabel("Enhanced · original Android 4.21.1 AST graph workspace");
    private final JPanel graphCanvas;
    private EnhancedGraphWorkspace.Scene currentScene;
    private JTable table;
    private final JPanel tableHost=new JPanel(new BorderLayout());
    public EnhancedGraphWorkbenchPanel(DesktopModel model,Runnable onClose){
        this(model,onClose,()->{});
    }
    public EnhancedGraphWorkbenchPanel(DesktopModel model,Runnable onClose,Runnable onInputChanged){
        super(new BorderLayout(4,5));
        if(model==null||!model.enhanced())throw new IllegalArgumentException("Enhanced only");
        this.model=model;
        this.onInputChanged=onInputChanged;
        graph=new EnhancedGraphWorkspace(model.angle(),model.variables());
        keypad=new GraphKeypadEditor(this::executeCommand,()->{syncInputHint();this.onInputChanged.run();});
        setBorder(BorderFactory.createEmptyBorder(9,9,9,9));
        setPreferredSize(new Dimension(590,680));
        JPanel fields=new JPanel(new FlowLayout(FlowLayout.LEFT,3,5));
        editingHint.setFont(new Font(Font.SANS_SERIF,Font.BOLD,12));
        fields.add(editingHint);
        fields.add(button("Edit next field (EXE)",()->keypad.press("EXE")));
        fields.add(button("Graph tools (TOOLS)",()->keypad.press("TOOLS")));
        fields.add(button("Add curve",()->addCurve()));
        fields.add(button("Set X range",()->{graph.window(number(3),number(4));draw();}));
        fields.add(button("− Zoom",()->{graph.zoom(2.0);draw();}));
        fields.add(button("+ Zoom",()->{graph.zoom(.5);draw();}));
        fields.add(button("◀ Pan",()->{graph.pan(-.2);draw();}));
        fields.add(button("Pan ▶",()->{graph.pan(.2);draw();}));
        fields.add(button("Trace ◀",()->{graph.traceStep(-1);draw();}));
        fields.add(button("Trace ▶",()->{graph.traceStep(1);draw();}));
        fields.add(button("Trace extra",()->{
            graph.traceExtraMiddle(0);draw();
        }));
        fields.add(button("Trace extra ◀",()->{graph.stepExtraTrace(-1);draw();}));
        fields.add(button("Trace extra ▶",()->{graph.stepExtraTrace(1);draw();}));
        fields.add(button("Grid",()->{graph.toggleGrid();draw();}));
        fields.add(button("Root f1",()->{status.setText("Root x = "+graph.root(0));draw();}));
        fields.add(button("f1' at trace",()->{
            status.setText("Derivative: "+graph.derivative(0,graph.traceX()));draw();
        }));
        fields.add(button("∫ f1 range",()->{
            status.setText("Integral: "+graph.integral(0,graph.minX(),graph.maxX()));draw();
        }));
        fields.add(button("Graph value table",this::showValueTable));
        fields.add(button("Close graph",onClose));
        graphCanvas=new JPanel(){
            @Override protected void paintComponent(Graphics original){
                super.paintComponent(original);
                Graphics2D g=(Graphics2D)original.create();
                try{paintGraph(g,getWidth(),getHeight());}finally{g.dispose();}
            }
        };
        graphCanvas.setBackground(new Color(247,250,252));
        graphCanvas.setPreferredSize(new Dimension(560,295));
        status.setFont(status.getFont().deriveFont(12f));
        tableHost.setPreferredSize(new Dimension(560,170));
        JPanel center=new JPanel(new BorderLayout(3,5));
        center.add(graphCanvas,BorderLayout.CENTER);center.add(tableHost,BorderLayout.SOUTH);
        JScrollPane scroller=new JScrollPane(center);
        scroller.setBorder(BorderFactory.createEmptyBorder());
        add(new JScrollPane(fields,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_NEVER),BorderLayout.NORTH);
        add(scroller,BorderLayout.CENTER);
        add(status,BorderLayout.SOUTH);
        syncInputHint();
    }
    public EnhancedGraphWorkspace workspace(){return graph;}
    /** Adopt a validated Android graph workspace, preserving the live graph canvas. */
    public void adoptWorkspace(EnhancedGraphWorkspace next){
        if(next==null)throw new IllegalArgumentException("Graph required");
        // Android graph workspaces may be empty before the first Add action;
        // scene() correctly rejects such a view, so do not force sampling yet.
        boolean hasPlots=next.plotCount()>0||!next.inequalityLabels().isEmpty()||
            !next.regionLabels().isEmpty()||next.scatter()!=null;
        if(hasPlots)next.scene();
        graph=next;tableHost.removeAll();tableHost.revalidate();
        if(hasPlots)draw();else{currentScene=null;status.setText("Add a curve using the calculator LCD.");graphCanvas.repaint();}
    }
    public GraphKeypadEditor keypad(){return keypad;}
    public HardwareModeSession.View keypadView(){return keypad.view();}
    public void pressKey(String key){keypad.press(key);}
    public String input(int i){return keypad.field(i);}
    public void selectInput(int i){keypad.selectField(i);}
    private void syncInputHint(){
        if(editingHint!=null&&keypad!=null)
            editingHint.setText("Graph input on calculator LCD · selected: "+keypad.label(keypad.active()));
    }
    private void executeCommand(String action){
        try{
            switch(action){
                case "Add curve":addCurve();break;
                case "Set X range":graph.window(number(3),number(4));draw();break;
                case "Graph value table":showValueTable();break;
                case "Zoom in":graph.zoom(.5);draw();break;
                case "Zoom out":graph.zoom(2);draw();break;
                case "Pan left":graph.pan(-.2);draw();break;
                case "Pan right":graph.pan(.2);draw();break;
                case "Trace left":graph.traceStep(-1);draw();break;
                case "Trace right":graph.traceStep(1);draw();break;
                case "Toggle grid":graph.toggleGrid();draw();break;
                default:throw new IllegalArgumentException("Unknown graph action");
            }
            keypad.setError("");
        }catch(RuntimeException ex){
            keypad.setError(ex.getMessage());
            status.setText("ERROR: "+ex.getMessage());
        }
    }
    private JButton button(String text,Runnable action){
        JButton b=new JButton(text);
        b.addActionListener(e->{try{action.run();}catch(RuntimeException ex){
            keypad.setError(ex.getMessage());
            status.setText("ERROR: "+(ex.getMessage()==null?ex.getClass().getSimpleName():ex.getMessage()));
        }finally{onInputChanged.run();}});
        return b;
    }
    private double number(int index){
        Complex result=Expression.eval(keypad.field(index),model.angle(),model.variables());
        if(!result.finite()||Math.abs(result.im)>1e-10)
            throw new IllegalArgumentException("Graph range requires a finite real value");
        return result.re;
    }
    private void addCurve(){
        switch(keypad.kind()){
            case 0:graph.add(keypad.field(1));break;
            case 1:graph.addParametric(keypad.field(1),keypad.field(2),number(3),number(4));break;
            case 2:graph.addPolar(keypad.field(1),number(3),number(4));break;
            default:throw new IllegalStateException("Unknown graph kind");
        }
        draw();
    }
    private void draw(){
        currentScene=graph.scene();
        status.setText("Plots: "+currentScene.curves.size()+" / 4 · X ["+
            currentScene.minX+", "+currentScene.maxX+"] · trace="+currentScene.traceX);
        graphCanvas.repaint();
    }
    public List<EnhancedGraphTable.Row> graphValueTable(double from,double to,int rows){
        return EnhancedGraphTable.sample(graph,from,to,rows);
    }
    private void showValueTable(){
        int rows;
        try{rows=Integer.parseInt(keypad.field(5).trim());}
        catch(NumberFormatException ex){throw new IllegalArgumentException("Row count 2–21 required");}
        // The Android table is linked to the current plot window, not the entry-form bounds.
        List<EnhancedGraphTable.Row> values=graphValueTable(graph.minX(),graph.maxX(),rows);
        Object[] columnNames=new Object[graph.formulas().size()+1];columnNames[0]="x";
        for(int i=0;i<graph.formulas().size();i++)columnNames[i+1]="f"+(i+1)+"(x)";
        Object[][] matrix=new Object[values.size()][columnNames.length];
        for(int i=0;i<values.size();i++){
            matrix[i][0]=values.get(i).x;
            for(int j=1;j<columnNames.length;j++){
                double value=values.get(i).value(j-1);
                matrix[i][j]=Double.isFinite(value)?value:"undefined";
            }
        }
        table=new JTable(new DefaultTableModel(matrix,columnNames){
            @Override public boolean isCellEditable(int row,int col){return false;}
        });
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){
                graph.trace(values.get(table.getSelectedRow()).x);draw();
            }
        });
        tableHost.removeAll();tableHost.add(new JScrollPane(table),BorderLayout.CENTER);
        tableHost.revalidate();tableHost.repaint();draw();
    }
    private void paintGraph(Graphics2D g,int w,int h){
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        if(currentScene==null){g.setColor(Color.DARK_GRAY);
            g.drawString("Add a curve to graph. Android AST handles all mathematical sampling.",15,24);return;}
        var s=currentScene;
        double xSize=s.maxX-s.minX,ySize=s.maxY-s.minY;
        if(xSize<=0||ySize<=0)return;
        if(s.grid){
            g.setColor(new Color(226,233,240));
            for(int i=1;i<10;i++){
                int x=i*w/10,y=i*h/10;
                g.drawLine(x,0,x,h);g.drawLine(0,y,w,y);
            }
        }
        g.setColor(new Color(120,137,156));
        if(s.minX<=0&&s.maxX>=0){int x=(int)Math.round((0-s.minX)/xSize*w);g.drawLine(x,0,x,h);}
        if(s.minY<=0&&s.maxY>=0){int y=(int)Math.round((s.maxY-0)/ySize*h);g.drawLine(0,y,w,y);}
        Color[] colors={new Color(33,114,202),new Color(216,83,70),new Color(40,153,105),new Color(150,90,178)};
        int index=0;
        for(EnhancedGraphWorkspace.Curve curve:s.curves){
            g.setColor(colors[index++%colors.length]);g.setStroke(new BasicStroke(2f));
            for(int i=1;i<curve.x.length;i++){
                if(!curve.connect[i]||!Double.isFinite(curve.x[i-1])||!Double.isFinite(curve.y[i-1])||
                   !Double.isFinite(curve.x[i])||!Double.isFinite(curve.y[i]))continue;
                int x1=(int)Math.round((curve.x[i-1]-s.minX)/xSize*w);
                int x2=(int)Math.round((curve.x[i]-s.minX)/xSize*w);
                int y1=(int)Math.round((s.maxY-curve.y[i-1])/ySize*h);
                int y2=(int)Math.round((s.maxY-curve.y[i])/ySize*h);
                if(Math.abs(x1)>100000||Math.abs(x2)>100000||Math.abs(y1)>100000||Math.abs(y2)>100000)continue;
                g.drawLine(x1,y1,x2,y2);
            }
        }
        int cursor=(int)Math.round((s.traceX-s.minX)/xSize*w);
        if(cursor>=0&&cursor<=w){g.setColor(new Color(80,80,80,90));g.drawLine(cursor,0,cursor,h);}
        if(s.extraTrace!=null){
            int x=(int)Math.round((s.extraTrace.x-s.minX)/xSize*w);
            int y=(int)Math.round((s.maxY-s.extraTrace.y)/ySize*h);
            g.setColor(new Color(255,70,45));g.fillOval(x-5,y-5,10,10);
        }
    }
}
