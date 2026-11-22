package com.novacalc.app.math;

import java.util.ArrayDeque;

/** Bounded MathIO editing undo/redo. Captures expression and caret position. */
public final class ExpressionUndo {
    public static final class State {
        public final String expression;
        public final int cursor;
        public State(String expression,int cursor){
            if(expression==null||cursor<0||cursor>expression.length())
                throw new IllegalArgumentException("Invalid editor state");
            this.expression=expression;this.cursor=cursor;
        }
    }
    private final ArrayDeque<State> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
    public void record(String text,int cursor){
        State item=new State(text,cursor);
        if(!undo.isEmpty()&&undo.peek().expression.equals(text)&&undo.peek().cursor==cursor)return;
        undo.push(item);if(undo.size()>100)undo.removeLast();
        redo.clear();
    }
    public boolean canUndo(){return !undo.isEmpty();}
    public boolean canRedo(){return !redo.isEmpty();}
    public State undo(String text,int cursor){
        if(undo.isEmpty())throw new IllegalArgumentException("Nothing to undo");
        redo.push(new State(text,cursor));return undo.pop();
    }
    public State redo(String text,int cursor){
        if(redo.isEmpty())throw new IllegalArgumentException("Nothing to redo");
        undo.push(new State(text,cursor));return redo.pop();
    }
    public void clear(){undo.clear();redo.clear();}
}
