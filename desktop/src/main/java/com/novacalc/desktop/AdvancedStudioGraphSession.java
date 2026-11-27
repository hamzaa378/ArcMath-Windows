package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/**
 * Desktop UI session for Android Advanced Studio's existing graph math.
 * Gallery, symbolic plotting and the three Android workspace slots delegate to
 * the original engine. Graph replacement and file operations are transactional.
 */
public final class AdvancedStudioGraphSession {
    private final DesktopModel model;
    private final Path slotsFile;
    private EnhancedGraphWorkspace graph;
    private AdvancedLinkedWorkbook notebook;
    private String previousGraph;
    private long revision;
    private AdvancedSurface3D surface;

    public AdvancedStudioGraphSession(DesktopModel model,Path slotsFile){
        if(model==null||!model.enhanced()||slotsFile==null)throw new IllegalArgumentException("Advanced profile and save location required");
        this.model=model;this.slotsFile=slotsFile;
        graph=new EnhancedGraphWorkspace(model.angle(),model.variables());
        Path notebookFile=slotsFile.resolveSibling("advanced-notebook.state");
        try{
            if(Files.isRegularFile(notebookFile)&&Files.size(notebookFile)<200000)
                notebook=AdvancedLinkedWorkbook.load(Files.readString(notebookFile),graph);
        }catch(IOException|RuntimeException invalid){notebook=null;}
        if(notebook==null)notebook=new AdvancedLinkedWorkbook(graph);
    }
    /** Install a prevalidated Advanced study without touching physical calculator modes. */
    public void installLinkedStudy(EnhancedGraphWorkspace nextGraph,AdvancedLinkedWorkbook nextSheet){
        if(nextGraph==null||nextSheet==null)throw new IllegalArgumentException("Study graph and worksheet required");
        String old=graph.saveState();
        nextSheet.attachGraph(nextGraph);
        graph=nextGraph;notebook=nextSheet;previousGraph=old;revision++;
    }
    public EnhancedGraphWorkspace graph(){return graph;}
    public AdvancedLinkedWorkbook notebook(){return notebook;}
    /** Save the existing Android workbook snapshot to per-user storage, atomically. */
    public void saveNotebook()throws IOException {
        Path file=slotsFile.resolveSibling("advanced-notebook.state");
        Path parent=file.toAbsolutePath().getParent();Files.createDirectories(parent);
        Path tmp=Files.createTempFile(parent,".arcmath-notebook-",".tmp");
        try{
            Files.writeString(tmp,notebook.save());
            try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp);}
    }
    public long revision(){return revision;}
    public Expression.Angle angle(){return model.angle();}
    public java.util.Map<String,Complex> variables(){return model.variables();}
    public AdvancedSurface3D surface(){return surface;}
    public void updateSurface(AdvancedSurface3D candidate){
        if(candidate==null)throw new IllegalArgumentException("3D surface is required");
        surface=candidate;revision++;
    }
    private static void checkSurfaceSlot(int slot){
        if(slot<1||slot>3)throw new IllegalArgumentException("3D project slot 1..3 required");
    }
    private Path surfaceFile(){return surfaceFile(1);}
    private Path surfaceFile(int slot){
        checkSurfaceSlot(slot);
        return slotsFile.resolveSibling(slot==1?"advanced-surface.state":
            "advanced-surface-slot"+slot+".state");
    }
    public void saveSurface() throws IOException {saveSurface(1);}
    public void saveSurface(int slot) throws IOException {
        checkSurfaceSlot(slot);
        if(surface==null)throw new IllegalArgumentException("Create a surface before saving");
        String snapshot=new AdvancedSurfaceProject(surface,35,28,1,true,-1,-1).save();
        Path path=surfaceFile(slot),dir=path.toAbsolutePath().getParent();Files.createDirectories(dir);
        Path temp=Files.createTempFile(dir,".surface-",".tmp");
        try{
            Files.writeString(temp,snapshot);
            try{Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException e){Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temp);}
    }
    public boolean loadSurface() throws IOException {return loadSurface(1);}
    public boolean loadSurface(int slot) throws IOException {
        Path path=surfaceFile(slot);if(!Files.isRegularFile(path))return false;
        if(Files.size(path)>100000)throw new IOException("3D project too large");
        AdvancedSurfaceProject candidate=AdvancedSurfaceProject.load(Files.readString(path));
        updateSurface(candidate.surface);return true;
    }
    /** Uses the original Android graph recipe and validates BEFORE committing. */
    public void recipe(int index,boolean add){
        AdvancedPlotRecipes.Recipe[] recipes=AdvancedPlotRecipes.Recipe.values();
        if(index<0||index>=recipes.length)throw new IllegalArgumentException("Example selection");
        EnhancedGraphWorkspace candidate;
        if(add){
            candidate=hasContent(graph)?EnhancedGraphWorkspace.restoreState(graph.saveState(),model.variables()):
                new EnhancedGraphWorkspace(model.angle(),model.variables());
            recipes[index].apply(candidate,candidate.angleUnit());
            candidate.scene();
        }else candidate=AdvancedPlotRecipes.create(recipes[index],model.angle(),model.variables());
        commit(candidate);
    }
    private static boolean hasContent(EnhancedGraphWorkspace g){
        return g.plotCount()>0 || g.scatter()!=null || !g.inequalityLabels().isEmpty() ||
            !g.regionLabels().isEmpty();
    }
    /** Transactional edit of any Android graph family; failure preserves the active graph. */
    public void editGraph(java.util.function.Consumer<EnhancedGraphWorkspace> edit){
        if(edit==null)throw new IllegalArgumentException("Graph action required");
        EnhancedGraphWorkspace candidate=hasContent(graph)?
            EnhancedGraphWorkspace.restoreState(graph.saveState(),model.variables()):
            new EnhancedGraphWorkspace(model.angle(),model.variables());
        edit.accept(candidate);
        if(hasContent(candidate))candidate.scene();
        commit(candidate);
    }
    public void sortScatter(){graph.sortScatterByX();revision++;}
    public void editScatterRow(int index,double x,double y){graph.editScatterObservation(index,x,y);revision++;}
    public void deleteScatterRow(int index){graph.deleteScatterObservation(index);revision++;}
    public void importScatter(String values,boolean append){
        graph.importScatterPairs(values,append);pendingScatterX=pendingScatterY=null;revision++;
    }
    public String scatterCsv(){return graph.scatterCsv();}
    public void appendScatter(double x,double y){
        if(!Double.isFinite(x)||!Double.isFinite(y))throw new IllegalArgumentException("Finite XY coordinates required");
        EnhancedScatterSeries old=graph.scatter();
        if(old==null){
            // Android scatter needs at least two pairs. A single point is retained as
            // a pending edit, and the graph is updated atomically after the second.
            if(pendingScatterX==null){pendingScatterX=x;pendingScatterY=y;return;}
            double firstX=pendingScatterX,firstY=pendingScatterY;
            graph.setScatter(new double[]{firstX,x},new double[]{firstY,y},false);
            pendingScatterX=pendingScatterY=null;
        }else graph.addScatterObservations(new double[]{x},new double[]{y});
        revision++;
    }
    private Double pendingScatterX,pendingScatterY;
    public void toggleScatterFit(){
        EnhancedScatterSeries old=graph.scatter();
        if(old==null)throw new IllegalArgumentException("Add at least two observations");
        graph.setScatterRegression(!old.regression);revision++;
    }
    public void clearScatter(){graph.clearScatter();pendingScatterX=pendingScatterY=null;revision++;}
    public void selectRegressionModel(int i){
        EnhancedRegression.Model[] modes=EnhancedRegression.Model.values();
        if(i<0||i>=modes.length)throw new IllegalArgumentException("Regression model");
        graph.selectRegressionModel(modes[i]);revision++;
    }
    public void setStatisticsView(int i){
        EnhancedGraphWorkspace.StatisticsView[] views=EnhancedGraphWorkspace.StatisticsView.values();
        if(i<0||i>=views.length)throw new IllegalArgumentException("Statistics view");
        graph.setStatisticsView(views[i]);revision++;
    }
    public void storeDataset(String name){graph.storeDataset(name);revision++;}
    public void activateDataset(String name){graph.activateDataset(name);revision++;}
    public void deleteDataset(String name){graph.deleteNamedDataset(name);revision++;}
    public String scatterSummary(){
        EnhancedScatterSeries s=graph.scatter();
        if(s==null)return pendingScatterX==null?"No XY observations. Add two or more pairs.":
            "First XY observation retained: ("+pendingScatterX+", "+pendingScatterY+"). Add another.";
        String base="XY observations: "+s.size()+"\nFit: "+(s.regression?"On":"Off")+
            "\nLinear trend: y="+s.intercept+" + ("+s.slope+")x\nR²="+s.rSquared;
        try{return base+"\n\n"+graph.regression().description();}
        catch(RuntimeException invalid){return base+"\n"+invalid.getMessage();}
    }
    public String datasetOverview(){
        StringBuilder b=new StringBuilder(scatterSummary());
        java.util.List<String> names=graph.namedDatasetNames();
        b.append("\nNamed datasets: ").append(names.isEmpty()?"none":String.join(", ",names));return b.toString();
    }
    public int curveCount(){return graph.formulas().size();}
    public static String[] galleryLabels(){
        AdvancedGraphGallery.Example[] choices=AdvancedGraphGallery.Example.values();
        String[] result=new String[choices.length];
        for(int i=0;i<result.length;i++)result[i]=choices[i].label();
        return result;
    }
    public static String[] symbolicLabels(){return new String[]{
        "Exact derivative and plot", "Exact antiderivative and plot",
        "Simplify polynomial (exact)", "Factor polynomial over rational roots",
        "Elementary derivative and plot (RAD only)"};
    }
    public static String[] fileLabels(){return new String[]{
        "Save current graph", "Load saved graph", "Delete saved graph",
        "Undo last example", "Starter graph examples", "Plot inventory / overview"};
    }
    private void commit(EnhancedGraphWorkspace candidate){
        if(hasContent(candidate))candidate.scene(); // empty editor is a valid in-progress graph
        String snapshot=graph.saveState();
        graph=candidate;notebook.attachGraph(graph);previousGraph=snapshot;revision++;
    }
    private EnhancedGraphWorkspace existingForTransform(){
        // The Android graph snapshot validator deliberately rejects an empty workspace;
        // the first Gallery/Symbolic addition must pass null to the Android math API.
        return graph.formulas().isEmpty() && graph.extraPlotLabels().isEmpty() &&
            graph.implicitLabels().isEmpty() && graph.piecewiseLabels().isEmpty() &&
            graph.sequenceLabels().isEmpty() && graph.inequalityLabels().isEmpty() &&
            graph.regionLabels().isEmpty() && graph.scatter()==null?null:graph;
    }
    public void gallery(int index,boolean replace){
        AdvancedGraphGallery.Example[] items=AdvancedGraphGallery.Example.values();
        if(index<0||index>=items.length)throw new IllegalArgumentException("Graph gallery selection");
        EnhancedGraphWorkspace next=AdvancedGraphGallery.apply(existingForTransform(),items[index],model.angle(),model.variables(),replace);
        commit(next);
    }
    /** Returns Android's exact symbolic result; plot actions update the current graph. */
    public String symbolic(int selection,String expression){
        if(selection<0||selection>=symbolicLabels().length)throw new IllegalArgumentException("Symbolic selection");
        if(expression==null||expression.isBlank())throw new IllegalArgumentException("Polynomial required");
        switch(selection){
            case 0:case 1:{
                AdvancedSymbolicPlot.Operation op=selection==0?
                    AdvancedSymbolicPlot.Operation.DERIVATIVE:AdvancedSymbolicPlot.Operation.ANTIDERIVATIVE;
                AdvancedSymbolicPlot.Result result=AdvancedSymbolicPlot.transform(expression,op);
                EnhancedGraphWorkspace next=AdvancedSymbolicPlot.plot(existingForTransform(),expression,op,model.angle(),model.variables(),false);
                commit(next);return result.exact+"\nNew graph: y = "+result.plotExpression;
            }
            case 2:return AdvancedPolynomialCas.solve("SIMPLIFY",expression,"");
            case 3:return AdvancedPolynomialCas.solve("FACTOR_RATIONAL",expression,"");
            case 4:{
                String exact=AdvancedSymbolicDerivative.derivative(expression);
                EnhancedGraphWorkspace next=AdvancedSymbolicPlot.plotElementary(existingForTransform(),expression,model.angle(),model.variables(),false);
                commit(next);return "Symbolic derivative (RAD): "+exact;
            }
            default:throw new AssertionError();
        }
    }
    public boolean undoLastReplacement(){
        if(previousGraph==null)return false;
        EnhancedGraphWorkspace prior=EnhancedGraphWorkspace.restoreState(previousGraph,model.variables());
        prior.scene();String now=graph.saveState();graph=prior;notebook.attachGraph(graph);previousGraph=now;revision++;return true;
    }
    public String inventory(){
        StringBuilder b=new StringBuilder();int i=1;
        for(String f:graph.formulas())b.append(i++).append(". y = ").append(f).append('\n');
        for(String f:graph.extraPlotLabels())b.append(i++).append(". ").append(f).append('\n');
        for(String f:graph.implicitLabels())b.append(i++).append(". contour ").append(f).append('\n');
        for(String f:graph.piecewiseLabels())b.append(i++).append(". ").append(f).append('\n');
        for(String f:graph.sequenceLabels())b.append(i++).append(". ").append(f).append('\n');
        for(String f:graph.inequalityLabels())b.append("Shade: ").append(f).append('\n');
        for(String f:graph.regionLabels())b.append("Region: ").append(f).append('\n');
        if(b.length()==0)b.append("No plots yet. Use Graph Gallery or Graph to begin.");
        b.append("\nX window: ").append(graph.minX()).append(" to ").append(graph.maxX());
        return b.toString();
    }
    private static void checkSlot(int slot){if(slot<0||slot>2)throw new IllegalArgumentException("Workspace slot 1–3 required");}
    private Properties readSlots()throws IOException {
        Properties p=new Properties();
        if(Files.exists(slotsFile)){
            if(Files.size(slotsFile)>128*1024)throw new IOException("Graph slots file too large");
            try(InputStream in=Files.newInputStream(slotsFile)){p.load(in);}
        }
        return p;
    }
    private void writeSlots(Properties p)throws IOException{
        Path dir=slotsFile.toAbsolutePath().getParent();Files.createDirectories(dir);
        Path tmp=Files.createTempFile(dir,".arcmath-graphs-",".tmp");
        try{
            try(OutputStream out=Files.newOutputStream(tmp)){p.store(out,"ArcMath Advanced Graph Workspaces");}
            try{Files.move(tmp,slotsFile,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,slotsFile,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp);}
    }
    public void save(int slot)throws IOException{checkSlot(slot);Properties p=readSlots();p.setProperty("slot"+slot,graph.saveState());writeSlots(p);}
    public boolean hasSlot(int slot)throws IOException{checkSlot(slot);return !readSlots().getProperty("slot"+slot,"").isEmpty();}
    public boolean load(int slot)throws IOException{
        checkSlot(slot);String saved=readSlots().getProperty("slot"+slot,"");if(saved.isEmpty())return false;
        EnhancedGraphWorkspace next=EnhancedGraphWorkspace.restoreState(saved,model.variables());commit(next);return true;
    }
    public void delete(int slot)throws IOException{checkSlot(slot);Properties p=readSlots();p.remove("slot"+slot);writeSlots(p);}
}
