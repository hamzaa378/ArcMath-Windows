package com.novacalc.desktop;

import com.novacalc.app.math.EnhancedGraphWorkspace;
import com.novacalc.app.math.EnhancedGraphTable;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.Complex;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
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
    private final JLabel status=StudioTheme.label("Graphing",11,StudioTheme.MUTED,false,false);
    private final java.awt.GridLayout modeLayout=new java.awt.GridLayout(0,6,3,3);
    private final JPanel modeStrip=new JPanel(modeLayout);
    private final java.awt.GridLayout controlLayout=new java.awt.GridLayout(0,4,4,3);
    private static final class ToolGrid extends JPanel implements Scrollable{
        ToolGrid(java.awt.GridLayout layout){super(layout);}
        @Override public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        @Override public int getScrollableUnitIncrement(java.awt.Rectangle visible,int orientation,int direction){return 21;}
        @Override public int getScrollableBlockIncrement(java.awt.Rectangle visible,int orientation,int direction){return Math.max(21,visible.height-21);}
        @Override public boolean getScrollableTracksViewportWidth(){return true;}
        @Override public boolean getScrollableTracksViewportHeight(){return false;}
    }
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
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(13,15,17,15));
        setPreferredSize(new Dimension(590,680));
        JPanel fields=new ToolGrid(controlLayout);fields.setOpaque(false);
        editingHint.setForeground(StudioTheme.MUTED);
        editingHint.setFont(new Font(Font.SANS_SERIF,Font.BOLD,12));

        fields.add(button("Next field",()->keypad.press("EXE")));
        fields.add(button("Graph tools",()->keypad.press("TOOLS")));
        // Keep the main action above the scrolled tool list at every width.
        fields.add(button("Set X range",()->{graph.window(number(3),number(4));draw();}));
        fields.add(button("− Zoom",()->{graph.zoom(2.0);draw();}));
        fields.add(button("+ Zoom",()->{graph.zoom(.5);draw();}));
        fields.add(button("Pan left",()->{graph.pan(-.2);draw();}));
        fields.add(button("Pan right",()->{graph.pan(.2);draw();}));
        fields.add(button("Trace left",()->{graph.traceStep(-1);draw();}));
        fields.add(button("Trace right",()->{graph.traceStep(1);draw();}));
        fields.add(button("Trace extra",()->{
            graph.traceExtraMiddle(0);draw();
        }));
        fields.add(button("Trace extra L",()->{graph.stepExtraTrace(-1);draw();}));
        fields.add(button("Trace extra R",()->{graph.stepExtraTrace(1);draw();}));
        fields.add(button("Grid",()->{graph.toggleGrid();draw();}));
        fields.add(button("Root f1",()->{
            double root=graph.root(0);draw();showGraphResult("Root x",root);
        }));
        fields.add(button("f1' at trace",()->{
            double derivative=graph.derivative(0,graph.traceX());draw();showGraphResult("Derivative",derivative);
        }));
        fields.add(button("∫ f1 range",()->{
            double integral=graph.integral(0,graph.minX(),graph.maxX());draw();showGraphResult("Integral",integral);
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
        graphCanvas.setBackground(StudioTheme.LCD);
        graphCanvas.setPreferredSize(new Dimension(490,290));
        graphCanvas.setBorder(BorderFactory.createLineBorder(new Color(20,28,25),3,true));
        status.setFont(status.getFont().deriveFont(12f));
        tableHost.setOpaque(false);
        tableHost.setPreferredSize(new Dimension(560,170));tableHost.setVisible(false);
        JPanel center=new JPanel(new BorderLayout(3,5));center.setOpaque(false);
        center.add(graphCanvas,BorderLayout.CENTER);center.add(tableHost,BorderLayout.SOUTH);
        JPanel heading=new JPanel(new BorderLayout(4,4));heading.setOpaque(false);
        heading.add(StudioTheme.label("ArcMath",23,StudioTheme.TEXT,false,true),BorderLayout.WEST);
        heading.add(StudioTheme.label("ADVANCED CONSOLE",10,StudioTheme.MUTED,true,false),BorderLayout.EAST);
        JPanel plotBar=new JPanel(new BorderLayout(6,0));plotBar.setOpaque(false);
        plotBar.add(editingHint,BorderLayout.CENTER);
        JButton plot=button("Plot curve",this::addCurve);plot.setToolTipText("Plot the displayed expression (Ctrl+Enter)");
        plotBar.add(plot,BorderLayout.EAST);heading.add(plotBar,BorderLayout.SOUTH);
        JScrollPane controls=new JScrollPane(fields,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        controls.setBorder(BorderFactory.createEmptyBorder());controls.setOpaque(false);controls.getViewport().setOpaque(false);
        controls.setPreferredSize(new Dimension(420,112));controls.getVerticalScrollBar().setUnitIncrement(14);
        JPanel bottom=new JPanel(new BorderLayout(2,6));bottom.setOpaque(false);
        modeStrip.setOpaque(false);
        bottom.add(modeStrip,BorderLayout.NORTH);bottom.add(controls,BorderLayout.CENTER);bottom.add(status,BorderLayout.SOUTH);
        add(heading,BorderLayout.NORTH);add(center,BorderLayout.CENTER);add(bottom,BorderLayout.SOUTH);
        syncInputHint();
    }
    @Override public void doLayout(){
        int usable=getWidth()-getInsets().left-getInsets().right;
        controlLayout.setColumns(usable>=445?4:usable>=320?3:2);
        modeLayout.setColumns(usable>=385?6:3);
        super.doLayout();
    }
    @Override protected void paintComponent(Graphics raw){
        super.paintComponent(raw);
        Graphics2D g=(Graphics2D)raw.create();
        StudioTheme.antialias(g);StudioTheme.body(g,3,3,getWidth()-7,getHeight()-12,26);g.dispose();
    }
    void setStudioActions(Runnable home,Runnable matrix,Runnable equation,Runnable symbolic,Runnable engineering,Runnable data){
        modeStrip.removeAll();
        String[] labels={"HOME","MATRIX","EQUATION","SYMBOLIC","ENG","DATA"};
        Runnable[] actions={home,matrix,equation,symbolic,engineering,data};
        for(int i=0;i<labels.length;i++)modeStrip.add(button(labels[i],actions[i]));
        modeStrip.revalidate();
    }
    void plotFromKeyboard(){
        try{addCurve();keypad.setError("");}
        catch(RuntimeException ex){keypad.setError(ex.getMessage());}
        onInputChanged.run();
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
        graph=next;tableHost.removeAll();tableHost.setVisible(false);tableHost.revalidate();
        if(hasPlots)draw();else{currentScene=null;status.setText("Add a curve using the calculator LCD.");graphCanvas.repaint();}
    }
    public GraphKeypadEditor keypad(){return keypad;}
    public HardwareModeSession.View keypadView(){return keypad.view();}
    public void pressKey(String key){keypad.press(key);}
    public String input(int i){return keypad.field(i);}
    public void selectInput(int i){keypad.selectField(i);}
    private void syncInputHint(){
        if(editingHint!=null&&keypad!=null){
            String field=keypad.label(keypad.active());
            editingHint.setText("Field: "+field);
            editingHint.setToolTipText("Edit "+field+" on the calculator LCD");
        }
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
        JButton b=StudioTheme.button(text,"Plot curve".equals(text)?StudioTheme.Key.SECONDARY:StudioTheme.Key.FUNCTION);
        b.setFont(b.getFont().deriveFont(10f));b.setToolTipText(text);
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
        String range="X ["+graphNumber(currentScene.minX)+", "+graphNumber(currentScene.maxX)+"]";
        status.setText(range+"   Trace: "+graphNumber(currentScene.traceX)+"   Plots: "+currentScene.curves.size()+"/4");
        status.setToolTipText(status.getText());
        graphCanvas.repaint();
    }
    private void showGraphResult(String title,double value){
        status.setText(title+": "+graphNumber(value));
        status.setToolTipText(title+": "+Double.toString(value));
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
        table.setBackground(new Color(218,228,212));table.setForeground(StudioTheme.INK);
        table.setGridColor(new Color(156,174,154));
        table.getTableHeader().setBackground(new Color(187,203,184));
        table.getTableHeader().setForeground(StudioTheme.INK);
        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override protected void setValue(Object value){
                setHorizontalAlignment(SwingConstants.RIGHT);setToolTipText(null);
                if(value instanceof Number n){
                    setText(graphNumber(n.doubleValue()));
                    setToolTipText(Double.toString(n.doubleValue()));
                }else super.setValue(value);
            }
        });
        for(int col=0;col<table.getColumnCount();col++)table.getColumnModel().getColumn(col).setPreferredWidth(122);
        table.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){
                graph.trace(values.get(table.getSelectedRow()).x);draw();
            }
        });
        JScrollPane tableScroll=new JScrollPane(table);
        tableScroll.setColumnHeaderView(table.getTableHeader());
        tableScroll.getViewport().setBackground(table.getBackground());
        tableHost.removeAll();tableHost.add(tableScroll,BorderLayout.CENTER);
        tableHost.setVisible(true);tableHost.revalidate();tableHost.repaint();draw();
    }
    static String graphNumber(double number){
        if(!Double.isFinite(number))return "undefined";
        if(number==0)return "0";
        var rounded=java.math.BigDecimal.valueOf(number)
            .round(new java.math.MathContext(12,java.math.RoundingMode.HALF_UP)).stripTrailingZeros();
        int exponent=rounded.precision()-rounded.scale()-1;
        return exponent>=10||exponent<=-7?
            rounded.scaleByPowerOfTen(-exponent).toPlainString()+"E"+(exponent>=0?"+":"")+exponent:
            rounded.toPlainString();
    }
    private void paintGraph(Graphics2D g,int w,int h){
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        StudioTheme.gradient(g,0,0,w,h,0,new Color(204,218,192),StudioTheme.LCD);
        if(currentScene==null){
            g.setColor(new Color(127,152,126,105));
            for(int i=1;i<10;i++){g.drawLine(i*w/10,0,i*w/10,h);g.drawLine(0,i*h/10,w,i*h/10);}
            g.setColor(new Color(72,101,78));g.drawLine(w/2,0,w/2,h);g.drawLine(0,h/2,w,h/2);
            g.setColor(StudioTheme.INK);g.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
            g.drawString("GRAPH READY",13,20);
            g.drawString("Edit the LCD expression.",13,39);
            g.drawString("Then select Plot curve.",13,57);
            return;
        }
        var s=currentScene;
        double xSize=s.maxX-s.minX,ySize=s.maxY-s.minY;
        if(xSize<=0||ySize<=0)return;
        if(s.grid){
            g.setColor(new Color(120,149,121,104));
            for(int i=1;i<10;i++){
                int x=i*w/10,y=i*h/10;
                g.drawLine(x,0,x,h);g.drawLine(0,y,w,y);
            }
        }
        g.setColor(new Color(76,105,81));
        if(s.minX<=0&&s.maxX>=0){int x=(int)Math.round((0-s.minX)/xSize*w);g.drawLine(x,0,x,h);}
        if(s.minY<=0&&s.maxY>=0){int y=(int)Math.round((s.maxY-0)/ySize*h);g.drawLine(0,y,w,y);}
        Color[] colors={new Color(36,65,47),new Color(120,58,42),new Color(42,81,104),new Color(104,59,116)};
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
        if(cursor>=0&&cursor<=w){g.setColor(new Color(58,82,61,130));g.drawLine(cursor,0,cursor,h);}
        String plots=String.join("  |  ",graph.formulas());
        if(!plots.isBlank()){
            g.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
            String title=model.angle()+"   /   "+plots;
            int tw=Math.min(w,g.getFontMetrics().stringWidth(title)+18);
            g.setColor(new Color(196,211,185,220));g.fillRoundRect(7,7,tw,21,6,6);
            g.setColor(StudioTheme.INK);g.drawString(title,15,22);
        }
        if(s.extraTrace!=null){
            int x=(int)Math.round((s.extraTrace.x-s.minX)/xSize*w);
            int y=(int)Math.round((s.maxY-s.extraTrace.y)/ySize*h);
            g.setColor(new Color(255,70,45));g.fillOval(x-5,y-5,10,10);
        }
    }
}
