package com.novacalc.desktop;

import java.io.IOException;
import com.novacalc.app.math.AdvancedGraphGallery;

/** LCD/keypad workflow for Android Advanced Gallery, Symbolic Lab and Files.
 * No additional calculator parser, second editor window or non-Advanced menus. */
public final class AdvancedStudioParityWorkflow {
    public enum Stage { GALLERY, GALLERY_CONFIRM, SYMBOLIC_MENU, SYMBOLIC_INPUT, FILES_MENU,
        FILES_SLOTS, DELETE_CONFIRM, RESULT, CLOSED }
    private static final String[] SLOTS={"Workspace 1","Workspace 2","Workspace 3"};
    private final AdvancedStudioGraphSession session;
    private Stage stage;
    private int selected, galleryIndex, symbolicIndex, fileAction, previousSelection, caret;
    private String expression="x^3-3*x",result="",error="";
    private boolean overwrite=true,shift,alpha;
    public AdvancedStudioParityWorkflow(AdvancedStudioGraphSession session,Stage initial){
        if(session==null||!(initial==Stage.GALLERY||initial==Stage.SYMBOLIC_MENU||initial==Stage.FILES_MENU))
            throw new IllegalArgumentException("Advanced Studio action required");
        this.session=session;stage=initial;
    }
    public Stage stage(){return stage;}
    public boolean closed(){return stage==Stage.CLOSED;}
    public String result(){return result;}
    public String error(){return error;}
    public int selected(){return selected;}
    public void select(int index){String[] labels=choices();if(index<0||index>=labels.length)throw new IllegalArgumentException("Selection");selected=index;}
    public String[] choices(){
        switch(stage){
            case GALLERY:return AdvancedStudioGraphSession.galleryLabels();
            case GALLERY_CONFIRM:return new String[]{"Add to current workspace", "Replace current workspace", "Cancel"};
            case SYMBOLIC_MENU:return AdvancedStudioGraphSession.symbolicLabels();
            case FILES_MENU:return AdvancedStudioGraphSession.fileLabels();
            case FILES_SLOTS:return SLOTS.clone();
            case DELETE_CONFIRM:return new String[]{"Cancel", "Delete saved workspace"};
            default:return new String[0];
        }
    }
    private void transition(Stage next){stage=next;selected=0;error="";shift=false;alpha=false;}
    private void fail(Exception ex){error=ex.getMessage()==null?ex.getClass().getSimpleName():ex.getMessage();}
    private void execute(){
        error="";
        try{
            switch(stage){
                case GALLERY:galleryIndex=selected;transition(Stage.GALLERY_CONFIRM);break;
                case GALLERY_CONFIRM:
                    if(selected==2){transition(Stage.GALLERY);break;}
                    session.gallery(galleryIndex,selected==1);
                    result="Added: "+AdvancedGraphGallery.Example.values()[galleryIndex].title+"\n"+session.inventory();
                    transition(Stage.RESULT);break;
                case SYMBOLIC_MENU:symbolicIndex=selected;overwrite=true;caret=expression.length();transition(Stage.SYMBOLIC_INPUT);break;
                case SYMBOLIC_INPUT:result=session.symbolic(symbolicIndex,expression);transition(Stage.RESULT);break;
                case FILES_MENU:
                    fileAction=selected;
                    if(selected==3){result=session.undoLastReplacement()?"Restored previous graph workspace":"No graph to restore";transition(Stage.RESULT);}
                    else if(selected==4){transition(Stage.GALLERY);}
                    else if(selected==5){result=session.inventory();transition(Stage.RESULT);}
                    else transition(Stage.FILES_SLOTS);
                    break;
                case FILES_SLOTS:
                    previousSelection=selected;
                    if(fileAction==0){session.save(selected);result=SLOTS[selected]+" saved on this device.";transition(Stage.RESULT);}
                    else if(fileAction==1){result=session.load(selected)?SLOTS[selected]+" restored.":SLOTS[selected]+" is empty.";transition(Stage.RESULT);}
                    else {transition(Stage.DELETE_CONFIRM);}
                    break;
                case DELETE_CONFIRM:
                    if(selected==1){session.delete(previousSelection);result=SLOTS[previousSelection]+" deleted.";transition(Stage.RESULT);}
                    else transition(Stage.FILES_SLOTS);
                    break;
                case RESULT:transition(Stage.CLOSED);break;
                default:break;
            }
        }catch(IOException|RuntimeException ex){fail(ex);}
    }
    private void back(){
        switch(stage){
            case GALLERY:case SYMBOLIC_MENU:case FILES_MENU:transition(Stage.CLOSED);break;
            case GALLERY_CONFIRM:transition(Stage.GALLERY);selected=galleryIndex;break;
            case SYMBOLIC_INPUT:transition(Stage.SYMBOLIC_MENU);selected=symbolicIndex;break;
            case FILES_SLOTS:transition(Stage.FILES_MENU);selected=fileAction;break;
            case DELETE_CONFIRM:transition(Stage.FILES_SLOTS);selected=previousSelection;break;
            case RESULT:transition(Stage.CLOSED);break;
            default:break;
        }
    }
    private void insert(String s){
        if(overwrite){expression="";caret=0;overwrite=false;}
        if(expression.length()+s.length()>12000){error="Input too long";return;}
        expression=expression.substring(0,caret)+s+expression.substring(caret);caret+=s.length();error="";
    }
    public void press(String key){
        if(key==null||closed())return;
        if("BACK".equals(key)){back();return;}
        if("SHIFT".equals(key)){shift=!shift;alpha=false;return;}
        if("ALPHA".equals(key)){alpha=!alpha;shift=false;return;}
        if(stage==Stage.SYMBOLIC_INPUT){
            switch(key){
                case "UP":case "DOWN":return;
                case "LEFT":caret=Math.max(0,caret-1);overwrite=false;return;
                case "RIGHT":caret=Math.min(expression.length(),caret+1);overwrite=false;return;
                case "DEL":if(overwrite){expression="";caret=0;overwrite=false;}else if(caret>0){expression=expression.substring(0,caret-1)+expression.substring(caret);caret--;}return;
                case "AC":expression="";caret=0;overwrite=false;return;
                case "EXE":case "=":case "OK":execute();return;
                default:break;
            }
            String token=token(key);if(token!=null)insert(token);return;
        }
        if("UP".equals(key)||"LEFT".equals(key))selected=Math.max(0,selected-1);
        else if("DOWN".equals(key)||"RIGHT".equals(key))selected=Math.min(choices().length-1,selected+1);
        else if("EXE".equals(key)||"=".equals(key)||"OK".equals(key))execute();
        else if("AC".equals(key))back();
    }
    private String token(String key){
        if(shift){shift=false;if("0".equals(key))return "x";}
        if(alpha){alpha=false;if("0".equals(key))return "x";}
        switch(key){
            case "×":return "*";case "÷":return "/";case "−":case "(-)":return "-";
            case "x²":return "^2";case "xʸ":return "^";case "√":return "sqrt(";
            case "sin":case "cos":case "tan":case "log":case "ln":return key+"(";
            default:return key.length()==1&&"0123456789xX.^+-*/()".contains(key)?key:null;
        }
    }
    public HardwareModeSession.View view(){
        String title="ADVANCED • ";
        switch(stage){
            case GALLERY:title+="GRAPH GALLERY";break;
            case GALLERY_CONFIRM:title+="GRAPH ACTION";break;
            case SYMBOLIC_MENU:case SYMBOLIC_INPUT:title+="SYMBOLIC GRAPH LAB";break;
            case FILES_MENU:case FILES_SLOTS:case DELETE_CONFIRM:title+="WORKSPACES";break;
            case RESULT:title+="RESULT";break;
            default:title+="STUDIO";break;
        }
        String[] items=stage==Stage.RESULT?result.split("\\n",-1):
            stage==Stage.SYMBOLIC_INPUT?new String[]{"Polynomial in x",expression.substring(0,caret)+"▏"+expression.substring(caret)}:choices();
        return new HardwareModeSession.View(title,items,stage==Stage.RESULT?0:stage==Stage.SYMBOLIC_INPUT?1:selected,0,
            !error.isEmpty()?"ERROR: "+error:
            stage==Stage.SYMBOLIC_INPUT?"Use calculator keys • EXE evaluate • BACK cancel":
            stage==Stage.RESULT?"EXE/BACK returns to Studio":"▲▼ select • EXE confirm • BACK previous");
    }
}
