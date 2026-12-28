package com.novacalc.app.math;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Authoritative MathIO editing state. The immutable document tree, selection,
 * caret and undo snapshots are retained between keypresses; the string shown
 * by the legacy LCD and saved in history is only an output adapter.
 *
 * In a mixed-mode application, {@link #loadLegacy} is deliberately explicit:
 * only a state change made outside the MathIO editor needs to be parsed back.
 */
public final class MathIOEditingSession {
    private static final int UNDO_LIMIT=100;
    private static final class State {
        final MathIODocument document;
        final int caret,from,to;
        State(MathIODocument document,int caret,int from,int to){
            this.document=document;this.caret=caret;this.from=from;this.to=to;
        }
    }
    private MathIODocument document=MathIODocument.parse("");
    private int caret,from=-1,to=-1;
    private final Deque<State> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
    public MathIODocument document(){return document;}
    public String source(){return document.serialize();}
    public int caret(){return caret;}
    public boolean hasSelection(){return from>=0&&to>from;}
    public MathIODocument.Range selection(){return hasSelection()?document.safeRange(from,to):new MathIODocument.Range(caret,caret);}
    public void loadLegacy(String source,int cursor){
        if(source==null)throw new IllegalArgumentException("Missing MathIO expression");
        document=MathIODocument.parse(source);
        caret=document.snap(Math.max(0,Math.min(cursor,source.length())));
        from=to=-1;
        undo.clear();redo.clear();
    }
    private State snapshot(){return new State(document,caret,from,to);}
    private void restore(State state){
        document=state.document;caret=state.caret;from=state.from;to=state.to;
    }
    private void pushHistory(){
        undo.addLast(snapshot());if(undo.size()>UNDO_LIMIT)undo.removeFirst();redo.clear();
    }
    public void commit(MathIODocument.Change change){commit(change,change.cursor);}
    public void commit(MathIODocument.Change change,int requestedCaret){
        if(change==null)throw new IllegalArgumentException("Missing MathIO change");
        pushHistory();document=change.document;
        caret=document.snap(Math.max(0,Math.min(requestedCaret,document.length())));
        from=to=-1;
    }
    public void insert(String value){
        if(value==null)throw new IllegalArgumentException("Missing token");
        commit(document.replace(selection(),value));
    }
    public void insertTemplate(String source,int slotOffset){
        if(source==null||slotOffset<0||slotOffset>source.length())
            throw new IllegalArgumentException("Invalid template");
        MathIODocument.Range at=selection();
        MathIODocument.Change change=document.replace(at,source);
        commit(change,at.from+slotOffset);
    }
    public void wrap(String function){commit(document.wrap(selection(),function));}
    public void fraction(){
        MathIODocument.Range selected=hasSelection()?selection():document.previousAtom(caret);
        commit(document.fraction(selected));
    }
    public void power(){
        if(hasSelection()){
            commit(document.wrapTemplate(selection(),MathTemplateTree.Kind.POWER));
        }else{
            boolean hasBase=!document.previousAtom(caret).empty();
            commit(document.insertOwnedTemplate(selection(),MathTemplateTree.Kind.POWER,
                hasBase?-1:-2));
        }
    }

    /** MathI INS capture operates on the preceding owned tree atom, not a
     * string slice. It preserves nested functions and their template children. */
    public void wrapPrevious(String function){
        MathIODocument.Range target=hasSelection()?selection():document.previousAtom(caret);
        commit(document.wrap(target,function));
    }
    public void wrapPreviousTemplate(MathTemplateTree.Kind kind){
        MathIODocument.Range target=hasSelection()?selection():document.previousAtom(caret);
        commit(document.wrapTemplate(target,kind));
    }
    public void wrapNext(String function){
        MathIODocument.Range target=hasSelection()?selection():document.nextAtom(caret);
        commit(document.wrap(target,function));
    }
    public void wrapNextTemplate(MathTemplateTree.Kind kind){
        MathIODocument.Range target=hasSelection()?selection():document.nextAtom(caret);
        commit(document.wrapTemplate(target,kind));
    }
    /** Result of the closing-parenthesis key: leave an existing template's
     * final slot before inserting an unmatched literal delimiter. */
    public void closeTemplate(){
        int outside=document.templateExit(caret);
        if(outside>=0){placeCaret(outside);return;}
        MathIODocument.Change closed=document.closeIncompleteGroup(caret);
        if(closed!=null){commit(closed);return;}
        insert(")");
    }
    public void fixedPower(int exponent){
        if(exponent<0||exponent>9)throw new IllegalArgumentException("Unsupported fixed exponent");
        commit(document.insertOwnedTemplate(selection(),MathTemplateTree.Kind.POWER,exponent));
    }
    public void tenPower(){commit(document.insertTenPower(selection()));}
    public void integral(){commit(document.insertOwnedTemplate(selection(),MathTemplateTree.Kind.INTEGRAL,-1));}
    public void derivative(){commit(document.insertOwnedTemplate(selection(),MathTemplateTree.Kind.DERIVATIVE,-1));}
    public void summation(){commit(document.insertOwnedTemplate(selection(),MathTemplateTree.Kind.SUMMATION,-1));}
    public void deleteSelection(){
        if(hasSelection())commit(document.replace(selection(),""));
    }
    public boolean navigate(String direction){
        int next=document.navigate(caret,direction);
        if(next==caret)return false;
        placeCaret(next);return true;
    }
    public void jumpOutside(boolean right){placeCaret(document.jumpOutside(caret,right));}
    public void placeCaret(int position){
        caret=document.snap(Math.max(0,Math.min(position,document.length())));
        from=to=-1;
    }
    public void select(int begin,int end){
        MathIODocument.Range safe=document.safeRange(Math.min(begin,end),Math.max(begin,end));
        from=safe.from;to=safe.to;caret=to;
    }
    public void selectAtom(int position){
        MathIODocument.Range range=document.selectAtom(position);
        from=range.from;to=range.to;caret=to;
    }
    /** A backward delete modifies only real leaf nodes. Protected template
     * punctuation is never deleted one character at a time. */
    public void backspace(){
        if(hasSelection()){deleteSelection();return;}
        if(caret==0)return;
        MathIODocument.Change emptyTemplate=document.deleteEmptyTemplateAt(caret);
        if(emptyTemplate!=null){commit(emptyTemplate);return;}
        if(document.isSlotStart(caret)){
            int previousSlot=document.previousSlotEnd(caret);
            if(previousSlot>=0)caret=previousSlot;
            return;
        }
        int previous=caret-1;
        MathIODocument.Range safe=document.safeRange(previous,caret);
        // The protected punctuation belongs to the complete owning template;
        // deleting it alone would corrupt its AST. A normal character is
        // removed directly from its leaf, without a whole-expression parse.
        commit(document.replace(safe,""));
    }
    public boolean undo(){
        if(undo.isEmpty())return false;
        redo.addLast(snapshot());restore(undo.removeLast());return true;
    }
    public boolean redo(){
        if(redo.isEmpty())return false;
        undo.addLast(snapshot());restore(redo.removeLast());return true;
    }
    public int undoDepth(){return undo.size();}
}
