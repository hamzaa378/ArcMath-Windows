package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * LCD menu controller using the same immutable physical menu definitions as Android.
 * No alternate expression grammar or numerical implementation lives here.
 * All actions update the existing DesktopModel / AST state.
 */
public final class DeviceMenuController {
    private static final class Page {
        final String title;
        final String[] entries;
        final IntConsumer action;
        int selected;
        boolean[] children;
        final boolean wrap;
        Page(String title,String[] entries,IntConsumer action) {
            this.title=title;this.entries=entries.clone();this.action=action;
            this.children=PhysicalMenus.cwMenuChildren(title,entries.length);
            this.wrap=!title.toUpperCase(Locale.ROOT).contains("STAT");
        }
    }
    public static final class View {
        public final String title;
        public final String[] entries;
        public final int selected;
        public final String notice;
        public final boolean[] children;
        View(String title,String[] entries,int selected,String notice){
            this(title,entries,selected,notice,PhysicalMenus.cwMenuChildren(title,entries.length));
        }
        View(String title,String[] entries,int selected,String notice,boolean[] children){
            this.title=title;this.entries=entries;this.selected=selected;this.notice=notice;
            this.children=children.clone();
        }
    }
    private final DesktopModel model;
    private final Consumer<String> action;
    private final Deque<Page> history=new ArrayDeque<>();
    private Page current;
    private String notice="";
    private String pendingEsFormat="";
    private String esCode="";
    public DeviceMenuController(DesktopModel model,Consumer<String> action){this.model=model;this.action=action;}
    public boolean isOpen(){return current!=null||!pendingEsFormat.isEmpty();}
    public boolean awaitingEsFormat(){return !pendingEsFormat.isEmpty();}
    public String notice(){return notice;}
    public View view(){
        if(!pendingEsFormat.isEmpty())return new View("ES • "+pendingEsFormat, pendingEsFormat.equals("NORM")?new String[]{"Norm 1","Norm 2"}:
            pendingEsFormat.equals("CONST")||pendingEsFormat.equals("CONV")?new String[]{esCode}:new String[]{"0~9?"},0,notice);
        return current==null?null:new View(current.title,current.entries.clone(),current.selected,notice,current.children);
    }
    public void close(){current=null;history.clear();notice="";pendingEsFormat="";esCode="";}
    private void start(String title,String[] entries,IntConsumer select){close();current=new Page(title,entries,select);}
    private void start(String title,IntConsumer select,String... options){start(title,options,select);}
    private void push(String title,String[] entries,IntConsumer select){
        if(current!=null)history.push(current);
        current=new Page(title,entries,select);
    }
    private void push(String title,IntConsumer select,String... options){push(title,options,select);}
    public void back(){
        if(!history.isEmpty())current=history.pop();
        else current=null;
        notice="";
    }
    public void press(String key){
        if(!pendingEsFormat.isEmpty()){
            if("AC".equals(key)||"ON".equals(key)||"BACK".equals(key)){close();return;}
            if(key.matches("[0-9]")){
                if(pendingEsFormat.equals("CONST")||pendingEsFormat.equals("CONV")){
                    esCode+=key;
                    if(esCode.length()==2){
                        int code=Integer.parseInt(esCode);
                        if(code>=1&&code<=40){
                            if(pendingEsFormat.equals("CONST"))action.accept("INSERT:"+EsScientificToken.constant(code));
                            else action.accept("ES_METRIC_CODE:"+code);
                            close();
                        }else{esCode="";notice="Range ERROR";}
                    }
                    return;
                }
                int n=Integer.parseInt(key);
                if(pendingEsFormat.equals("NORM")&&(n<1||n>2))return;
                switch(pendingEsFormat){
                    case "FIX":model.setFormat(DisplayFormat.Mode.FIX,n);break;
                    case "SCI":model.setFormat(DisplayFormat.Mode.SCI,n==0?10:n);break;
                    case "NORM":model.setFormat(n==1?DisplayFormat.Mode.NORM1:DisplayFormat.Mode.NORM2,4);break;
                }
                close();
            }
            return;
        }
        if(current==null)return;
        if(model.calculatorProfile()==CalculatorProfile.CW&&CwLcdPolicy.variableGrid(current.title,current.entries.length)){
            if(java.util.Set.of("UP","DOWN","LEFT","RIGHT").contains(key)){
                current.selected=CwLcdPolicy.variableMove(current.selected,key,current.entries.length);return;
            }
            if(key.matches("[0-9.]")){
                String name=new String[]{"A","B","C","D","E","F","x","y","z"}[current.selected];
                action.accept("EDIT_VAR_START:"+name+":"+key);close();return;
            }
        }
        if(!model.cwLayout()&&(current.title.startsWith("STO •")||current.title.startsWith("RCL •"))){
            if("AC".equals(key)||"BACK".equals(key)){close();return;}
            String letter=PhysicalKeyMap.esMemoryLetter(key);
            if(letter!=null)activate("abcdefxym".indexOf(letter));
            return;
        }
        if(current.title.startsWith("ES • CLR ")&&!current.title.equals("ES • CLR")){
            if("=".equals(key)||"EXE".equals(key)||"OK".equals(key))activate(0);
            else if("AC".equals(key)||"BACK".equals(key))close();
            return;
        }
        if("ES • CONTRAST".equals(current.title)){
            if("LEFT".equals(key))model.setCwContrast(model.cwContrast()-1);
            else if("RIGHT".equals(key))model.setCwContrast(model.cwContrast()+1);
            else if("AC".equals(key)||"=".equals(key)||"OK".equals(key)||"BACK".equals(key))close();
            return;
        }
        if("CW • Contrast".equals(current.title)){
            if("LEFT".equals(key))model.setCwContrast(model.cwContrast()-1);
            else if("RIGHT".equals(key))model.setCwContrast(model.cwContrast()+1);
            else if("OK".equals(key)||"EXE".equals(key)||"=".equals(key)||"BACK".equals(key))back();
            else if("AC".equals(key)||"HOME".equals(key))close();
            return;
        }
        if("AC".equals(key)||"HOME".equals(key)){close();return;}
        if("BACK".equals(key)){back();return;}
        if("DOWN".equals(key) && !model.cwLayout() &&
                "ES • SHIFT MODE SETUP".equals(current.title)){
                esSetupSecondPage();return;
            }
            if("UP".equals(key) && !model.cwLayout() &&
                "ES • SETUP PAGE 2".equals(current.title)){
                back();return;
            }
            if(!model.cwLayout()&&current.title.startsWith("ES • ")&&!current.title.equals("ES • CONV")&&!key.matches("[1-9]"))return;
        if("UP".equals(key)||"DOWN".equals(key)){
            int delta="UP".equals(key)?-1:1;
            current.selected=current.wrap?Math.floorMod(current.selected+delta,current.entries.length):
                Math.max(0,Math.min(current.entries.length-1,current.selected+delta));
            return;
        }
        if("LEFT".equals(key)){
            if(model.cwLayout())back();
            else current.selected=current.wrap?Math.floorMod(current.selected-1,current.entries.length):Math.max(0,current.selected-1);
            return;
        }
        if("RIGHT".equals(key)){
            if(model.cwLayout()){
                if(current.children[current.selected])activate(current.selected);
            }else current.selected=current.wrap?(current.selected+1)%current.entries.length:
                Math.min(current.entries.length-1,current.selected+1);
            return;
        }
        if("OK".equals(key)||"EXE".equals(key)||"=".equals(key)){
            activate(current.selected);return;
        }
        // ES has numbered menu selection; original CW requires cursor selection.
        if(!model.cwLayout()&&key.matches("[1-9]")){
            int selected=Integer.parseInt(key)-1;
            if(selected<current.entries.length)activate(selected);
        }
    }
    /** LCD tap selects a visible row. The Android controller highlights the row
     * before entering; keep that selection when a submenu is dismissed. */
    public void choose(int index){
        if(pendingEsFormat.equals("NORM")&&index>=0&&index<2){press(Integer.toString(index+1));return;}
        if(current!=null&&index>=0&&index<current.entries.length){
            current.selected=index;activate(index);
        }
    }
    private void activate(int index){
        Page page=current;
        if(page==null||index<0||index>=page.entries.length)return;
        try{notice="";page.action.accept(index);}catch(RuntimeException e){
            notice="ERROR: "+(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage());
        }
    }
    public void settings(){
        if(model.cwLayout())start("CW • SETTINGS",PhysicalMenus.CW_SETTINGS,i->{
            switch(i){
                case 0:cwCalculation();break;
                case 1:cwSystem();break;
                case 2:cwReset();break;
                case 3:notice="HOME → choose calculator app → EXE. CATALOG: math symbols. VARIABLE: nine registers. TOOLS: app operations.";break;
            }
        });
        else start("ES • SHIFT MODE SETUP",i->{
            switch(i){
                case 0:push("ES • MthIO",j->{selectInputOutput(j);close();},"MathO","LineO");break;
                case 1:selectInputOutput(2);close();break;
                case 2:case 3:case 4:model.setAngle(Expression.Angle.values()[i-2]);close();break;
                case 5:pendingEsFormat="FIX";current=null;history.clear();break;
                case 6:pendingEsFormat="SCI";current=null;history.clear();break;
                case 7:pendingEsFormat="NORM";current=null;history.clear();break;
            }
        },"MthIO","LineIO","Deg","Rad","Gra","Fix","Sci","Norm");
    }
    /** Original non-PLUS fx-991ES second SHIFT MODE setup page from Android 4.21.27. */
    private void esSetupSecondPage(){
        push("ES • SETUP PAGE 2",new String[]{
            "ab/c","d/c","CMPLX","STAT","Disp","◀CONT▶"
        },i->{
            switch(i){
                case 0:model.setMixedFractions(true);close();break;
                case 1:model.setMixedFractions(false);close();break;
                case 2:push("ES • CMPLX FORMAT",new String[]{"a+bi","r∠θ"},j->{model.setComplexPolar(j==1);model.reformatResult();close();});break;
                case 3:push("ES • STAT FORMAT",new String[]{"On","Off"},j->{model.setStatFrequencyDefault(j==0);close();});break;
                case 4:push("ES • DISP",new String[]{"Dot (.)","Comma (,)"},j->{model.setDecimalComma(j==1);model.reformatResult();close();});break;
                case 5:push("ES • CONTRAST",new String[]{"◀  LIGHT       DARK  ▶"},j->{close();});break;
                default:throw new IllegalArgumentException("ES setup selection");
            }
        });
    }
    private void esDigits(DisplayFormat.Mode mode){
        String[] choices=new String[10];for(int j=0;j<10;j++)choices[j]=Integer.toString(j);
        push("ES • "+mode,i->{model.setFormat(mode,mode==DisplayFormat.Mode.SCI?(i==0?10:i):i);close();},choices);
    }
    /** Active radio value, independently of the highlight/cursor; -2 means no radios. */
    static int activeCwRadio(DesktopModel model,String title){
        var format=model.format();
        return switch(title){
            case "CW • Input/Output" -> model.inputOutputChoice();
            case "CW • Angle Unit" -> model.angle().ordinal();
            case "CW • Engineer Symbol" -> model.engineeringSymbols()?0:1;
            case "CW • Fraction Result" -> model.mixedFractions()?0:1;
            case "CW • Complex Result" -> model.complexPolar()?1:0;
            case "CW • Decimal Mark" -> format.decimalComma()?1:0;
            case "CW • Digit Separator" -> format.digitSeparator()?0:1;
            case "CW • Fix" -> format.mode()==DisplayFormat.Mode.FIX?format.digits():-1;
            case "CW • Sci" -> format.mode()==DisplayFormat.Mode.SCI?format.digits()-1:-1;
            case "CW • Norm" -> format.mode()==DisplayFormat.Mode.NORM1?0:format.mode()==DisplayFormat.Mode.NORM2?1:-1;
            case "CW • Auto Power Off" -> model.autoPowerOffMinutes()==60?1:0;
            case "CW • MultiLine Font" -> model.smallLineFont()?1:0;
            case "CW • QR Code" -> model.cwQrVersion()==11?1:0;
            default -> -2;
        };
    }
    private void cwCalculation(){
        push("CW • Calc Settings",PhysicalMenus.CW_CALC,i->{
            switch(i){
                case 0:push("CW • Input/Output",PhysicalMenus.CW_IO,j->{selectInputOutput(j);back();});break;
                case 1:push("CW • Angle Unit",j->{model.setAngle(Expression.Angle.values()[j]);back();},"Degree","Radian","Gradian");break;
                case 2:cwNumberFormat();break;
                case 3:push("CW • Engineer Symbol",j->{model.setEngineeringSymbols(j==0);back();},"On","Off");break;
                case 4:push("CW • Fraction Result",j->{model.setMixedFractions(j==0);back();},"Mixed Fraction","Improp Fraction");break;
                case 5:push("CW • Complex Result",j->{model.setComplexPolar(j==1);back();},"a+bi","r∠θ");break;
                case 6:push("CW • Decimal Mark",j->{model.setDecimalComma(j==1);back();},"Dot","Comma");break;
                case 7:push("CW • Digit Separator",j->{model.setDigitSeparator(j==0);back();},"On","Off");break;
            }
        });
    }
    private void cwNumberFormat(){
        push("CW • Number Format",PhysicalMenus.CW_NUMBER_FORMAT,j->{
            switch(j){
                case 0:case 1:{
                    final DisplayFormat.Mode mode=j==0?DisplayFormat.Mode.FIX:DisplayFormat.Mode.SCI;
                    String[] digits=new String[10];for(int i=0;i<10;i++)digits[i]=""+(j==0?i:i+1);
                    push("CW • "+(j==0?"Fix":"Sci"),digits,k->{model.setFormat(mode,j==0?k:k+1);back();});break;
                }
                case 2:push("CW • Norm",k->{model.setFormat(k==0?DisplayFormat.Mode.NORM1:DisplayFormat.Mode.NORM2,4);back();},"Norm 1","Norm 2");break;
            }
        });
    }
    private void cwSystem(){
        push("CW • System Settings",PhysicalMenus.CW_SYSTEM,i->{
            switch(i){
                case 0:push("CW • Contrast",j->back(),"◀  Lighter       Darker  ▶");break;
                case 1:push("CW • Auto Power Off",j->{model.setAutoPowerOffMinutes(j==0?10:60);back();},"10 Min.","60 Min.");break;
                case 2:push("CW • MultiLine Font",j->{model.setSmallLineFont(j==1);back();},"Normal Font","Small Font");break;
                case 3:push("CW • QR Code",j->{model.setCwQrVersion(j==0?3:11);back();},"Version 3","Version 11");break;
            }
        });
    }
    private void cwReset(){
        push("CW • Reset",PhysicalMenus.CW_RESET,i->{
            final int kind=i;
            push("Reset • Confirm",j->{
                if(j==1){model.reset(kind);close();action.accept("CW_RESET:"+kind);}
                else back();
            },"No","Yes");
        });
    }
    public void catalog(boolean statisticsPaired){
        CatalogModel.Item root=CatalogModel.root(model.mode(),model.cwLayout(),statisticsPaired);
        if(model.calculatorProfile()==CalculatorProfile.CW)root=CatalogModel.physicalView(root,model.naturalInput(),
            java.util.Set.of("Calculate","Statistics","Matrix","Vector").contains(model.mode()));
        if(root.children.isEmpty()){notice="CATALOG unavailable in Base-N";close();return;}
        openCatalog(root,true);
    }
    public void catalogForScalarEditor(){
        CatalogModel.Item root="Complex".equals(model.mode())?CatalogModel.root("Complex",true,false):CatalogModel.scalarEditor();
        openCatalog(CatalogModel.physicalView(root,model.naturalInput(),false),true);
    }
    private void openCatalog(CatalogModel.Item node,boolean root){
        if(!node.isGroup()){
            catalogAction(node.action);return;
        }
        if(root)start((model.cwLayout()?"CW • ":"")+node.label,node.entries(),i->openCatalog(node.child(i),false));
        else push(node.label,node.entries(),i->openCatalog(node.child(i),false));
        // CATALOG knows which entries are nested groups; RIGHT should enter only
        // those entries, exactly as the original CW menu's child indicators do.
        boolean[] children=new boolean[node.entries().length];
        for(int i=0;i<children.length;i++)children[i]=node.child(i).isGroup();
        if(current!=null)current.children=children;
    }
    private void catalogAction(String command){
        if(command==null)return;
        if(command.startsWith("INSERT:")){action.accept("INSERT:"+command.substring(7));close();return;}
        if(command.startsWith("CAT_CONST:")){
            String[] tokens=command.substring(10).split(":");
            double constant=CwCatalogData.constant(Integer.parseInt(tokens[0]),Integer.parseInt(tokens[1]));
            action.accept("INSERT:"+Double.toString(constant));close();return;
        }
        if(command.startsWith("CAT_CONVERT:")){
            String[] tokens=command.substring(12).split(":");
            action.accept("CONVERT:"+tokens[0]+":"+tokens[1]);close();return;
        }
        action.accept(command);close();
    }
    /** Android ES SHIFT+8 CONV: insert command in the expression and use
     * implicit Ans when the input is empty. No made-up default operand. */
    public void esClear(){
        start("ES • CLR",i->push("ES • CLR "+new String[]{"Setup","Memory","All"}[i],j->{
            if(j==0){
                model.reset(i);
                if(i!=1)model.selectMode("COMP");
                action.accept("ES_RESET:"+i);close();
            }else close();
        },"Yes","Cancel"),"Setup","Memory","All");
    }
    public void esAngleUnit(){
        String[] units={"°","ʳ","ᵍ"};start("ES • DRG",i->{action.accept("INSERT:"+units[i]);close();},units);
    }
    public void esHyperbolic(){
        String[] names={"sinh","cosh","tanh","sinh⁻¹","cosh⁻¹","tanh⁻¹"};
        start("ES • hyp",i->{action.accept("INSERT:"+new String[]{"sinh(","cosh(","tanh(","asinh(","acosh(","atanh("}[i]);close();},names);
    }
    public void esConstants(){close();pendingEsFormat="CONST";}
    public void esConversions(){
        close();pendingEsFormat="CONV";
    }
    public void functions(){
        openCatalog(CatalogModel.functions(),true);
    }
    /** Android function key inside Define f/g offers ONLY the opposite function. */
    public void functionsInsideDefinition(boolean editingF){
        openCatalog(CatalogModel.functionInsideDefinition(editingF),true);
    }
    public void variables(){
        final String[] vars=model.cwLayout()?new String[]{"A","B","C","D","E","F","x","y","z"}:
                new String[]{"A","B","C","D","E","F","X","Y","M"};
        String[] labels=vars.clone();
        if(model.cwLayout())for(int i=0;i<labels.length;i++)labels[i]+="= "+model.formatStoredVariable(vars[i],new DisplayFormat());
        start("VARIABLE",i->{
            String variable=vars[i];
            if(model.cwLayout()){
                boolean calculated=model.validResultForFormat();
                String[] options=calculated?new String[]{"Store","Recall","Edit"}:new String[]{"Recall","Edit"};
                push("VARIABLE • "+variable,j->{
                    switch(options[j]){
                        case "Store": model.storeVariableExact(variable,model.visibleScalar(),model.exactVisibleForm());break;
                        case "Recall": action.accept("INSERT:"+variable.toLowerCase(Locale.ROOT));break;
                        default: action.accept("EDIT_VAR:"+variable);
                    }
                    close();
                },options);
            }else{action.accept("INSERT:"+variable.toLowerCase(Locale.ROOT));close();}
        },labels);
    }
    private void selectInputOutput(int choice){
        int prior=model.inputOutputChoice();
        model.selectInputOutput(choice);
        if(prior!=model.inputOutputChoice())action.accept("IO_CHANGED:"+prior+":"+model.inputOutputChoice());
    }
    /** Physical RCL and SHIFT+RCL (STO), using Android's nine memory labels. */
    public void memory(boolean store){
        memory(store,false);
    }
    public void memory(boolean store,boolean contextual){
        String[] ids={"A","B","C","D","E","F","X","Y","M"};
        start(store?"STO • store answer in":"RCL • recall memory",ids,i->{
            if(contextual){action.accept((store?"ES_STORE:":"ES_RECALL:")+ids[i]);close();return;}
            if(store){
                if(!model.showingResult()&&!model.input().isBlank())model.evaluate();
                if(!model.input().isBlank()&&!model.validResultForFormat()){close();return;}
                model.storeVariable(ids[i],model.answer());
            }
            else if(model.showingResult()||model.input().isBlank()){
                model.setInput(ids[i].toLowerCase(Locale.ROOT));model.evaluate();
            }else action.accept("INSERT:"+ids[i].toLowerCase(Locale.ROOT));
            close();
        });
    }
    /** Android CW TOOLS in Calculate/Complex includes Undo, not a desktop batch editor. */
    public void scalarTools(){
        start(model.mode().toUpperCase(Locale.ROOT)+" • TOOLS",new String[]{"Undo"},i->{
            model.undo();close();
        });
    }
    public void format(){
        if(!model.cwLayout()||!model.validResultForFormat())return;
        int[] actions=model.enhanced()?CwFormatMenu.actions(model.visibleScalar(),"Complex".equals(model.mode())):CwFormatMenu.physicalActions(model.visibleScalar(),model.mode().toUpperCase(java.util.Locale.ROOT),model.exactVisibleForm());
        if(actions.length==0)return;
        start("CW • FORMAT",CwFormatMenu.labels(actions),i->{
            action.accept("FORMAT:"+actions[i]);close();
        });
    }
}
