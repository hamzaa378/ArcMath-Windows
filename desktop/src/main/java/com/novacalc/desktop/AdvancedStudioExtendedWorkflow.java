package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Android-derived Advanced Studio workflows, operated entirely by the calculator
 * keys and LCD. All numerical work delegates to Android math classes.
 */
public final class AdvancedStudioExtendedWorkflow {
    public enum Area { ANALYZE, SURFACE, DATA, EXAMPLES, PLOTS }
    public enum Stage { MENU, CURVE, EXTRA_CURVE, PLOT_ITEM, FORM, EXAMPLE_ACTION, DATA_MODEL, DATA_VIEW, DATA_MANAGE, DATA_ROWS, DATA_NAMED, RESULT, CLOSED }
    private static final String[] ANALYZE={
        "Trace selected curve", "Find root", "Find intersection", "Slope at trace",
        "Definite integral", "Local minimum", "Local maximum", "Arc length",
        "Area between curves", "Tangent and normal", "Curved plot trace",
        "Parametric / polar length", "Parametric / polar tangent", "Graph table / Analysis Lab"
    };
    private static final String[] SURFACE={"New 3D surface", "Probe at x,y", "Section at fixed y", "Section at fixed x",
        "Surface summary", "Save 3D project", "Open saved 3D project",
        "Automatic surface contours", "Custom contour heights", "Surface integral / volume / area",
        "Export XYZ CSV", "Save 3D project slot 2", "Open 3D project slot 2",
        "Save 3D project slot 3", "Open 3D project slot 3"};
    private static final String[] DATA={"Add XY observations", "Manage XY datasets", "Statistics / regression summary",
        "Choose regression model", "Statistical plot", "Graph values table", "Toggle fitted curve", "Clear XY observations"};
    private static final String[] EXAMPLE_ACTION={"About this example", "Open as new graph", "Add to current graph"};
    private static final String[] DATA_MANAGE={
        "View observation rows", "Edit observation", "Delete observation", "Sort by x",
        "Replace pairs (x,y;...)", "Append pairs (x,y;...)", "Copy CSV", "Import CSV / paste pairs",
        "Toggle fitted regression", "Clear dataset", "Save named dataset", "Load named dataset", "Delete named dataset"};
    private static final String[] PLOTS={
        "Add y=f(x)", "Edit y=f(x)", "Remove y=f(x)", "Add parametric x(t),y(t)",
        "Add polar r(theta)", "Remove parametric/polar", "Shade y relation to f(x)",
        "Remove shaded inequality", "Add 2-branch piecewise", "Add 3-branch piecewise",
        "Remove piecewise plot", "Add implicit F(x,y)=0", "Remove implicit contour",
        "Add explicit sequence", "Add recursive sequence", "Remove sequence",
        "Add 2D region", "Remove 2D region", "Add 2D region AND", "Add 2D region OR",
        "Set X window", "Set Y window", "Auto fit Y", "Toggle equal axes",
        "Toggle grid", "Reset graph window", "Graph inventory"};
    private final AdvancedStudioGraphSession session;
    private final Area area;
    private Stage stage=Stage.MENU;
    private int selected,action,curveIndex,recipeIndex,fieldIndex,caret,plotIndex,dataRowIndex,dataRowAction;
    private String[] fieldLabels=new String[0],fields=new String[0];
    private boolean overwrite,shift,alpha;
    private String result="",error="";
    public AdvancedStudioExtendedWorkflow(AdvancedStudioGraphSession session,Area area){
        if(session==null||area==null)throw new IllegalArgumentException("Advanced session and area required");
        this.session=session;this.area=area;
    }
    public Area area(){return area;}
    public Stage stage(){return stage;}
    public boolean closed(){return stage==Stage.CLOSED;}
    public String result(){return result;}
    public String error(){return error;}
    public boolean shifted(){return shift;}
    public int selected(){return selected;}
    public String[] fields(){return fields.clone();}
    public String[] choices(){
        switch(stage){
            case MENU:
                switch(area){
                    case ANALYZE:return ANALYZE.clone();
                    case SURFACE:return SURFACE.clone();
                    case DATA:return DATA.clone();
                    case PLOTS:return PLOTS.clone();
                    case EXAMPLES:{AdvancedPlotRecipes.Recipe[] values=AdvancedPlotRecipes.Recipe.values();
                        String[] labels=new String[values.length];for(int i=0;i<labels.length;i++)labels[i]=values[i].label();return labels;}
                }
            case CURVE:{List<String> formulas=session.graph().formulas();String[] labels=new String[formulas.size()];
                for(int i=0;i<labels.length;i++)labels[i]="f"+(i+1)+"(x) = "+formulas.get(i);return labels;}
            case EXTRA_CURVE:return session.graph().extraPlotLabels().toArray(new String[0]);
            case PLOT_ITEM:return plotItems().toArray(new String[0]);
            case DATA_ROWS:{EnhancedScatterSeries scatter=session.graph().scatter();
                if(scatter==null)return new String[0];String[] labels=new String[scatter.size()];
                for(int i=0;i<labels.length;i++)labels[i]=(i+1)+": "+num(scatter.x(i))+", "+num(scatter.y(i));
                return labels;}
            case DATA_NAMED:return session.graph().namedDatasetNames().toArray(new String[0]);
            case EXAMPLE_ACTION:return EXAMPLE_ACTION.clone();
            case DATA_MODEL:{EnhancedRegression.Model[] m=EnhancedRegression.Model.values();
                String[] labels=new String[m.length];for(int i=0;i<m.length;i++)labels[i]=m[i].name();return labels;}
            case DATA_VIEW:{EnhancedGraphWorkspace.StatisticsView[] v=EnhancedGraphWorkspace.StatisticsView.values();
                String[] labels=new String[v.length];for(int i=0;i<v.length;i++)labels[i]=v[i].name().replace('_',' ');return labels;}
            case DATA_MANAGE:return DATA_MANAGE.clone();
            default:return new String[0];
        }
    }
    private List<String> plotItems(){
        EnhancedGraphWorkspace g=session.graph();
        switch(action){
            case 1:case 2:return g.formulas();
            case 5:return g.extraPlotLabels();
            case 7:return g.inequalityLabels();
            case 10:return g.piecewiseLabels();
            case 12:return g.implicitLabels();
            case 15:return g.sequenceLabels();
            case 17:return g.regionLabels();
            default:return List.of();
        }
    }
    public void select(int i){if(i<0||i>=choices().length)throw new IllegalArgumentException("Selection out of range");selected=i;}
    private void transition(Stage next){stage=next;selected=0;shift=alpha=false;error="";}
    private void form(String[] labels,String... initial){
        fieldLabels=labels.clone();fields=initial.clone();fieldIndex=0;caret=fields[0].length();overwrite=true;transition(Stage.FORM);
    }
    private double doubleField(int i){return Double.parseDouble(fields[i].trim());}
    private int intField(int i){return Integer.parseInt(fields[i].trim());}
    private void show(String text){result=text==null?"":text;transition(Stage.RESULT);}
    private void fail(Exception ex){error=ex.getMessage()==null?ex.getClass().getSimpleName():ex.getMessage();}
    private void enterMenu(){action=selected;try{
        switch(area){
            case ANALYZE:
                if(action>=10&&action<=12){
                    if(session.graph().extraPlotLabels().isEmpty()){show("Add a parametric or polar curve in EDIT FUNCTIONS first.");return;}
                    transition(Stage.EXTRA_CURVE);return;
                }
                if(session.graph().formulas().isEmpty()){show("Add an ordinary y=f(x) curve in GRAPH first.");return;}
                if(action==2||action==8){if(session.graph().formulas().size()<2){show("Two ordinary functions are needed.");return;}}
                if(action==2){show("Intersection x ≈ "+num(session.graph().intersection(0,1)));return;}
                if(action==8){form(new String[]{"Start x", "End x"},num(session.graph().minX()),num(session.graph().maxX()));return;}
                transition(Stage.CURVE);break;
            case SURFACE:
                if(action==0)form(new String[]{"z = expression in x,y", "X minimum", "X maximum", "Y minimum", "Y maximum", "Grid (9..65)"},
                    "sin(x)*cos(y)","-5","5","-5","5","33");
                else if(action>=1&&action<=3){if(session.surface()==null){show("Create or open a 3D surface first.");return;}
                    if(action==1)form(new String[]{"Probe x", "Probe y"},"0","0");
                    else form(new String[]{"Fixed coordinate", "Samples (2..63)"},"0","21");}
                else if(action==4)show(session.surface()==null?"Create a 3D surface first.":session.surface().summary());
                else if(action==5){session.saveSurface();show("3D surface project saved to user data.");}
                else if(action==6){show(session.loadSurface()?"Saved 3D surface restored.\n"+session.surface().summary():"No saved 3D project.");}
                else if(action>=7){
                    if(action==11||action==13){int slot=action==11?2:3;
                        session.saveSurface(slot);show("3D project saved in slot "+slot+".");break;}
                    if(action==12||action==14){int slot=action==12?2:3;
                        show(session.loadSurface(slot)?"3D slot "+slot+" restored.\n"+session.surface().summary():
                            "No saved 3D project in slot "+slot+".");break;}
                    if(session.surface()==null){show("Create or open a 3D surface first.");break;}
                    if(action==7)show(AdvancedSurfaceContours.automatic(session.surface(),5).report());
                    else if(action==8)form(new String[]{"Contour heights (comma-separated)"},"0,1,2");
                    else if(action==9)form(new String[]{"Quadrature subdivisions (8..65)"},"25");
                    else if(action==10)show(session.surface().csv());
                }
                break;
            case DATA:
                switch(action){
                    case 0:form(new String[]{"X observation", "Y observation"},"0","0");break;
                    case 1:transition(Stage.DATA_MANAGE);break;
                    case 2:show(session.scatterSummary());break;
                    case 3:transition(Stage.DATA_MODEL);break;
                    case 4:transition(Stage.DATA_VIEW);break;
                    case 5:show(session.inventory());break;
                    case 6:session.toggleScatterFit();show(session.scatterSummary());break;
                    case 7:session.clearScatter();show("XY observations cleared.");break;
                }break;
            case PLOTS:openPlotAction();break;
            case EXAMPLES:recipeIndex=selected;transition(Stage.EXAMPLE_ACTION);break;
        }
    }catch(IOException|RuntimeException ex){fail(ex);}}
    private void openPlotAction(){
        EnhancedGraphWorkspace g=session.graph();
        switch(action){
            case 0:form(new String[]{"f(x)"},"x^2-4");break;
            case 1:case 2:case 5:case 7:case 10:case 12:case 15:case 17:
                if(plotItems().isEmpty()){show("No matching plots to edit or remove.");return;}
                transition(Stage.PLOT_ITEM);break;
            case 3:form(new String[]{"x(t)","y(t)","t start","t end"},"cos(t)","sin(t)","0",session.angle()==Expression.Angle.DEG?"360":
                session.angle()==Expression.Angle.GRAD?"400":"6.283185307179586");break;
            case 4:form(new String[]{"r(theta)","theta start","theta end"},"2+sin(theta)","0",
                session.angle()==Expression.Angle.DEG?"360":session.angle()==Expression.Angle.GRAD?"400":"6.283185307179586");break;
            case 6:form(new String[]{"Boundary f(x)","Relation > >= < <="},"x^2",">=");break;
            case 8:form(new String[]{"Left branch","Cut a","Right branch"},"x+2","0","x^2");break;
            case 9:form(new String[]{"First branch","Cut a","Middle branch","Cut b","Last branch"},"x+2","-1","x^2","2","-x+4");break;
            case 11:form(new String[]{"Implicit F(x,y)"},"x^2+y^2-25");break;
            case 13:case 14:form(new String[]{"Expression in n (or a)","Start n","Term count","Previous seed"},
                action==13?"n^2":"a+1","0","8",action==13?"0":"1");break;
            case 16:form(new String[]{"F(x,y)","Relation > >= < <="},"x^2+y^2-25","<=");break;
            case 18:case 19:form(new String[]{"First F(x,y)","First relation","Second G(x,y)","Second relation"},
                "x^2+y^2-25","<=","y-x",">=");break;
            case 20:form(new String[]{"X minimum","X maximum"},num(g.minX()),num(g.maxX()));break;
            case 21:form(new String[]{"Y minimum","Y maximum"},"-10","10");break;
            case 22:session.editGraph(EnhancedGraphWorkspace::autoFit);show("Y auto fit enabled.");break;
            case 23:session.editGraph(EnhancedGraphWorkspace::toggleEqualAxes);show("Equal axes: "+session.graph().equalAxes());break;
            case 24:session.editGraph(EnhancedGraphWorkspace::toggleGrid);show("Grid visibility changed.");break;
            case 25:session.editGraph(EnhancedGraphWorkspace::reset);show("Graph window reset.");break;
            case 26:show(session.inventory());break;
            default:throw new IllegalArgumentException("Plot action out of range");
        }
    }
    private static EnhancedGraphWorkspace.RegionRelation relation(String text){
        switch(text.trim()){
            case "<":return EnhancedGraphWorkspace.RegionRelation.LT;
            case "<=":case "≤":return EnhancedGraphWorkspace.RegionRelation.LE;
            case ">":return EnhancedGraphWorkspace.RegionRelation.GT;
            case ">=":case "≥":return EnhancedGraphWorkspace.RegionRelation.GE;
            default:throw new IllegalArgumentException("Enter <, <=, > or >=");
        }
    }
    private void selectPlotItem(){
        plotIndex=selected;
        if(action==1){form(new String[]{"Edit f(x)"},session.graph().formulas().get(plotIndex));return;}
        session.editGraph(g->{switch(action){
            case 2:g.remove(plotIndex);break;
            case 5:g.removeExtraPlot(plotIndex);break;
            case 7:g.removeInequality(plotIndex);break;
            case 10:g.removePiecewise(plotIndex);break;
            case 12:g.removeImplicit(plotIndex);break;
            case 15:g.removeSequence(plotIndex);break;
            case 17:g.removeRegion(plotIndex);break;
            default:throw new IllegalArgumentException("Not a remove operation");
        }});
        show("Plot removed.\n"+session.inventory());
    }
    private void selectExtraCurve(){
        curveIndex=selected;double[] d=session.graph().extraParameterDomain(curveIndex);
        if(action==11)form(new String[]{"Parameter start","Parameter end"},Double.toString(d[0]),Double.toString(d[1]));
        else form(new String[]{"Parameter"},Double.toString(d[0]+(d[1]-d[0])*.5));
    }
    private void selectDataRow(){
        dataRowIndex=selected;EnhancedScatterSeries scatter=session.graph().scatter();
        if(dataRowAction==0){show("Row "+(selected+1)+"\nx="+num(scatter.x(selected))+"\ny="+num(scatter.y(selected)));return;}
        if(dataRowAction==1){form(new String[]{"x","y"},num(scatter.x(selected)),num(scatter.y(selected)));return;}
        session.deleteScatterRow(selected);show("XY observation deleted.\n"+session.scatterSummary());
    }
    private void selectCurve(){curveIndex=selected;try{
        switch(action){
            case 0:case 3:case 9:form(new String[]{"X coordinate"},num(session.graph().traceX()));break;
            case 1:show("Root x ≈ "+num(session.graph().root(curveIndex)));break;
            case 4:case 7:case 13:form(new String[]{"Start x", "End x", "Rows (Analysis Lab)"},
                num(session.graph().minX()),num(session.graph().maxX()),"11");break;
            case 5:case 6:{EnhancedGraphWorkspace.Extremum e=session.graph().extremum(curveIndex,action==6);
                show((action==6?"Maximum":"Minimum")+"\nx = "+num(e.x)+"\ny = "+num(e.y));break;}
            default:show("Use the Advanced graph editor for this operation.");
        }
    }catch(RuntimeException ex){fail(ex);}}
    private void applyForm(){try{
        switch(area){
            case ANALYZE:{EnhancedGraphWorkspace graph=session.graph();
                switch(action){
                    case 0:graph.trace(doubleField(0));show("Trace x="+num(graph.traceX())+"\ny="+num(graph.value(curveIndex,graph.traceX())));break;
                    case 3:show("Slope ≈ "+num(graph.derivative(curveIndex,doubleField(0))));break;
                    case 4:show("Integral ≈ "+num(graph.integral(curveIndex,doubleField(0),doubleField(1))));break;
                    case 7:show("Arc length ≈ "+num(graph.arcLength(curveIndex,doubleField(0),doubleField(1))));break;
                    case 8:show("Area between curves ≈ "+num(graph.areaBetween(0,1,doubleField(0),doubleField(1))));break;
                    case 9:{double x=doubleField(0),y=graph.value(curveIndex,x),m=graph.derivative(curveIndex,x);
                        show("Tangent slope ≈ "+num(m)+"\nAt ("+num(x)+", "+num(y)+")\nNormal slope ≈ "+(Math.abs(m)<1e-12?"vertical":num(-1/m)));break;}
                    case 10:{EnhancedGraphWorkspace.ExtraTrace t=graph.traceExtra(curveIndex,doubleField(0));
                        show((t.polar?"θ":"t")+"="+num(t.parameter)+"\nx="+num(t.x)+"\ny="+num(t.y));break;}
                    case 11:show("Arc length ≈ "+num(graph.extraArcLength(curveIndex,doubleField(0),doubleField(1))));break;
                    case 12:{EnhancedGraphWorkspace.CurveGeometry t=graph.extraGeometry(curveIndex,doubleField(0));
                        show("Parameter="+num(t.parameter)+"\nx="+num(t.x)+"\ny="+num(t.y)+
                            "\ndx/dt="+num(t.dx)+"\ndy/dt="+num(t.dy)+
                            "\nTangent slope="+(t.verticalTangent()?"vertical":num(t.slope)));break;}
                    case 13:show(AdvancedAnalysisLab.analyze(graph,curveIndex,doubleField(0),doubleField(1),intField(2)).readable());break;
                    default:throw new IllegalArgumentException("Unsupported analysis operation");
                }break;}
            case SURFACE:
                if(action==0){AdvancedSurface3D surface=AdvancedSurface3D.sample(fields[0],doubleField(1),doubleField(2),
                    doubleField(3),doubleField(4),intField(5),session.angle(),session.variables());
                    session.updateSurface(surface);show(surface.summary());}
                else if(action==1)show(session.surface().probe(doubleField(0),doubleField(1)).report());
                else if(action==2)show(session.surface().sectionAtY(doubleField(0),intField(1)).summary());
                else if(action==3)show(session.surface().sectionAtX(doubleField(0),intField(1)).summary());
                else if(action==8)show(AdvancedSurfaceContours.generate(session.surface(),
                    AdvancedSurfaceContours.parseLevels(fields[0])).report());
                else if(action==9)show(AdvancedSurfaceMeasure.integrate(session.surface(),intField(0)).report());
                break;
            case DATA:
                if(action==0){session.appendScatter(doubleField(0),doubleField(1));show(session.scatterSummary());}
                else if(action==1){
                    if(dataRowAction==1)session.editScatterRow(dataRowIndex,doubleField(0),doubleField(1));
                    show(session.scatterSummary());
                }else if(action==4||action==5||action==7){
                    session.importScatter(fields[0],action==5);show(session.scatterSummary());
                }else if(action==10){session.storeDataset(fields[0].trim());show("Named dataset saved: "+fields[0].trim());}
                break;
            case PLOTS:applyPlotForm();break;
            default:break;
        }
    }catch(RuntimeException ex){fail(ex);}}
    private void applyPlotForm(){
        session.editGraph(g->{switch(action){
            case 0:g.add(fields[0]);break;
            case 1:g.replace(plotIndex,fields[0]);break;
            case 3:g.addParametric(fields[0],fields[1],doubleField(2),doubleField(3));break;
            case 4:g.addPolar(fields[0],doubleField(1),doubleField(2));break;
            case 6:{EnhancedGraphWorkspace.RegionRelation r=relation(fields[1]);
                g.addInequality(fields[0],r==EnhancedGraphWorkspace.RegionRelation.GT||r==EnhancedGraphWorkspace.RegionRelation.GE,
                    r==EnhancedGraphWorkspace.RegionRelation.LE||r==EnhancedGraphWorkspace.RegionRelation.GE);break;}
            case 8:g.addPiecewise(new String[]{fields[0],fields[2]},new double[]{doubleField(1)},new boolean[]{false});break;
            case 9:g.addPiecewise(new String[]{fields[0],fields[2],fields[4]},
                new double[]{doubleField(1),doubleField(3)},new boolean[]{false,false});break;
            case 11:g.addImplicit(fields[0]);break;
            case 13:case 14:g.addSequence(fields[0],action==14,intField(1),intField(2),doubleField(3));break;
            case 16:g.addRegion(fields[0],relation(fields[1]),null,null,EnhancedGraphWorkspace.RegionJoin.SINGLE);break;
            case 18:case 19:g.addRegion(fields[0],relation(fields[1]),fields[2],relation(fields[3]),
                action==18?EnhancedGraphWorkspace.RegionJoin.AND:EnhancedGraphWorkspace.RegionJoin.OR);break;
            case 20:g.window(doubleField(0),doubleField(1));break;
            case 21:g.yWindow(doubleField(0),doubleField(1));break;
            default:throw new IllegalArgumentException("Unexpected graph input");
        }});
        show("Graph updated.\n"+session.inventory());
    }
    private void execute(){
        if(stage==Stage.MENU)enterMenu();
        else if(stage==Stage.CURVE)selectCurve();
        else if(stage==Stage.EXTRA_CURVE){try{selectExtraCurve();}catch(RuntimeException ex){fail(ex);}}
        else if(stage==Stage.PLOT_ITEM){try{selectPlotItem();}catch(RuntimeException ex){fail(ex);}}
        else if(stage==Stage.DATA_ROWS){try{selectDataRow();}catch(RuntimeException ex){fail(ex);}}
        else if(stage==Stage.DATA_NAMED){try{String name=choices()[selected];
            if(action==11)session.activateDataset(name);else session.deleteDataset(name);
            show((action==11?"Loaded: ":"Deleted: ")+name+"\n"+session.datasetOverview());
            }catch(RuntimeException ex){fail(ex);}}
        else if(stage==Stage.FORM){if(fieldIndex<fields.length-1){fieldIndex++;caret=fields[fieldIndex].length();overwrite=true;}
            else applyForm();}
        else if(stage==Stage.DATA_MODEL){try{session.selectRegressionModel(selected);
            show("Regression model: "+session.graph().regressionModel()+"\n"+session.scatterSummary());}
            catch(RuntimeException ex){fail(ex);}}
        else if(stage==Stage.DATA_VIEW){try{session.setStatisticsView(selected);
            show("Statistical plot: "+session.graph().statisticsView());}catch(RuntimeException ex){fail(ex);}}
        else if(stage==Stage.DATA_MANAGE){try{
            action=selected;
            switch(selected){
                case 0:case 1:case 2:
                    if(session.graph().scatter()==null){show("No XY observations available.");break;}
                    dataRowAction=selected;transition(Stage.DATA_ROWS);break;
                case 3:session.sortScatter();show("XY dataset sorted by x.");break;
                case 4:case 5:case 7:form(new String[]{"x,y; x,y; ... (CSV)"},"0,1;1,3;2,5");break;
                case 6:show(session.scatterCsv().isEmpty()?"No XY observations to export.":session.scatterCsv());break;
                case 8:session.toggleScatterFit();show(session.scatterSummary());break;
                case 9:session.clearScatter();show("XY observations cleared.");break;
                case 10:form(new String[]{"Dataset name"},"Dataset 1");break;
                case 11:case 12:
                    if(session.graph().namedDatasetNames().isEmpty()){show("No named datasets saved.");break;}
                    transition(Stage.DATA_NAMED);break;
            }
        }catch(RuntimeException ex){fail(ex);}}
        else if(stage==Stage.EXAMPLE_ACTION){try{
            AdvancedPlotRecipes.Recipe recipe=AdvancedPlotRecipes.Recipe.values()[recipeIndex];
            if(selected==0)show(recipe.title+"\n"+recipe.explanation);
            else {session.recipe(recipeIndex,selected==2);show("Example: "+recipe.title+"\n"+session.inventory());}
        }catch(RuntimeException ex){fail(ex);}}
        else if(stage==Stage.RESULT)transition(Stage.MENU);
    }
    private void back(){
        switch(stage){
            case MENU:transition(Stage.CLOSED);break;
            case CURVE:case EXTRA_CURVE:case PLOT_ITEM:case RESULT:case EXAMPLE_ACTION:case DATA_MODEL:case DATA_VIEW:case DATA_MANAGE:transition(Stage.MENU);break;
            case DATA_ROWS:case DATA_NAMED:transition(Stage.DATA_MANAGE);break;
            case FORM:if(fieldIndex>0){fieldIndex--;caret=fields[fieldIndex].length();overwrite=true;}else transition(Stage.MENU);break;
            default:break;
        }
    }
    private static String num(double x){return String.format(Locale.ROOT,"%.9g",x);}
    private String token(String key){
        if(shift){shift=false;if("0".equals(key))return "x";if("1".equals(key))return "y";}
        if(alpha){alpha=false;if("0".equals(key))return "x";if("1".equals(key))return "y";}
        switch(key){
            case "×":return "*";case "÷":return "/";case "−":case "(-)":return "-";
            case "x²":return "^2";case "xʸ":return "^";case "√":return "sqrt(";
            case "sin":case "cos":case "tan":case "log":case "ln":return key+"(";
            default:return key.length()==1&&(Character.isLetterOrDigit(key.charAt(0))||
                ".^+-*/(),; <>=_".contains(key))?key:null;
        }
    }
    private void insert(String t){
        String current=fields[fieldIndex];if(overwrite){current="";caret=0;overwrite=false;}
        int limit=area==Area.DATA&&(action==4||action==5||action==7)?4096:160;
        if(current.length()+t.length()>limit){error="Input field too long";return;}
        fields[fieldIndex]=current.substring(0,caret)+t+current.substring(caret);caret+=t.length();error="";
    }
    /** Optional desktop keyboard paste. Input still belongs to the LCD form and the
     * original Android graph/dataset validators. Never run clipboard contents as code. */
    public boolean pasteField(String input){
        if(stage!=Stage.FORM)return false;
        if(input==null){error="Clipboard has no text";return false;}
        if(input.indexOf('\0')>=0){error="Invalid clipboard data";return false;}
        String value=input.replace("\r\n","\n").replace('\r','\n');
        int limit=area==Area.DATA&&(action==4||action==5||action==7)?4096:160;
        if(value.length()>limit){error="Input field too long (max "+limit+")";return false;}
        fields[fieldIndex]=value;caret=value.length();overwrite=false;error="";return true;
    }
    public void press(String key){
        if(key==null||closed())return;
        if("SHIFT".equals(key)){shift=!shift;alpha=false;return;}
        if("ALPHA".equals(key)){alpha=!alpha;shift=false;return;}
        if("BACK".equals(key)){back();return;}
        if(stage==Stage.FORM){
            switch(key){
                case "UP":if(fieldIndex>0){fieldIndex--;caret=fields[fieldIndex].length();overwrite=true;}return;
                case "DOWN":if(fieldIndex<fields.length-1){fieldIndex++;caret=fields[fieldIndex].length();overwrite=true;}return;
                case "LEFT":caret=Math.max(0,caret-1);overwrite=false;return;
                case "RIGHT":caret=Math.min(fields[fieldIndex].length(),caret+1);overwrite=false;return;
                case "DEL":if(overwrite){fields[fieldIndex]="";caret=0;overwrite=false;}
                    else if(caret>0){String s=fields[fieldIndex];fields[fieldIndex]=s.substring(0,caret-1)+s.substring(caret);caret--;}return;
                case "AC":fields[fieldIndex]="";caret=0;overwrite=false;return;
                case "EXE":case "=":case "OK":execute();return;
                default:break;
            }
            String t=token(key);if(t!=null)insert(t);return;
        }
        if(stage==Stage.RESULT){
            if("DOWN".equals(key))selected=Math.min(Math.max(0,result.split("\\n",-1).length-1),selected+1);
            else if("UP".equals(key))selected=Math.max(0,selected-1);
            else if("EXE".equals(key)||"OK".equals(key)||"=".equals(key)||"AC".equals(key))execute();
            return;
        }
        if("UP".equals(key)||"LEFT".equals(key))selected=Math.max(0,selected-1);
        else if("DOWN".equals(key)||"RIGHT".equals(key))selected=Math.min(choices().length-1,selected+1);
        else if("EXE".equals(key)||"OK".equals(key)||"=".equals(key))execute();
        else if("AC".equals(key))back();
    }
    public HardwareModeSession.View view(){
        String title="ADVANCED • "+area.name();
        String[] rows;
        if(stage==Stage.FORM){rows=new String[fields.length];
            for(int i=0;i<rows.length;i++)rows[i]=fieldLabels[i]+": "+(i==fieldIndex?fields[i].substring(0,caret)+"▏"+fields[i].substring(caret):fields[i]);}
        else if(stage==Stage.RESULT)rows=result.split("\\n",-1);
        else rows=choices();
        String hint=!error.isEmpty()?"ERROR: "+error:
            stage==Stage.FORM?"▲▼ field • EXE next • Ctrl+V paste • BACK previous":
            stage==Stage.RESULT?"▲▼ scroll • Ctrl+C copy • EXE menu":
            "▲▼ select • EXE confirm • BACK previous";
        return new HardwareModeSession.View(title,rows,stage==Stage.FORM?fieldIndex:selected,0,hint);
    }
}
