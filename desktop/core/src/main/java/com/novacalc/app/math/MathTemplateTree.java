package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Immutable structural tree of MathIO template nodes, with source-preserving
 * spans and explicitly addressed, recursively nested slots.  The serialized
 * expression remains compatible with the numerical evaluator; callers must
 * never edit punctuation belonging to a template as if it were user text.
 */
public final class MathTemplateTree {
    public enum Kind { FRACTION, POWER, ROOT, CUBE_ROOT, MIXED, INTEGRAL, DERIVATIVE,
                       SUMMATION, LOG_BASE, INDEXED_ROOT, ABSOLUTE, FUNCTION }
    public static final class Template {
        public final Kind kind;
        public final int start,end;
        public final int[][] slots;
        private final List<Template> mutableChildren=new ArrayList<>();
        public final List<Template> children=Collections.unmodifiableList(mutableChildren);
        private Template parent;
        private Template(Kind kind,int start,int end,int[][] slots){
            this.kind=kind;this.start=start;this.end=end;this.slots=slots;
        }
        public Template parent(){return parent;}
        public boolean empty(String text){
            for(int[] s:slots)if(!text.substring(s[0],s[1]).trim().isEmpty())return false;
            return true;
        }
        public int slotAt(int caret){
            for(int i=0;i<slots.length;i++)if(caret>=slots[i][0]&&caret<=slots[i][1])return i;
            return -1;
        }
        public boolean contains(int caret){return caret>=start&&caret<=end;}
        public String serialize(String text){return text.substring(start,end);}
    }
    private final String input;
    private final List<Template> nodes;
    private final List<Template> roots;
    private MathTemplateTree(String input,List<Template> nodes,List<Template> roots){
        this.input=input;
        this.nodes=Collections.unmodifiableList(nodes);
        this.roots=Collections.unmodifiableList(roots);
    }
    public String serialize(){return input;}
    public List<Template> templates(){return nodes;}
    public List<Template> roots(){return roots;}
    private static int[][] slots(String expression,int open,int close,int[] mate){
        ArrayList<int[]> result=new ArrayList<>();int from=open+1;
        for(int j=from;j<close;j++){
            if(expression.charAt(j)=='('&&mate[j]>j){j=mate[j];continue;}
            if(expression.charAt(j)==','){result.add(new int[]{from,j});from=j+1;}
        }
        result.add(new int[]{from,close});return result.toArray(new int[0][]);
    }
    public static MathTemplateTree parse(String expression){
        if(expression==null||expression.length()>4000)throw new IllegalArgumentException("Invalid MathIO expression");
        int n=expression.length();int[] mate=new int[n];java.util.Arrays.fill(mate,-1);
        int[] stack=new int[n];int depth=0;
        for(int i=0;i<n;i++){
            if(expression.charAt(i)=='(')stack[depth++]=i;
            else if(expression.charAt(i)==')'&&depth>0){int j=stack[--depth];mate[i]=j;mate[j]=i;}
        }
        List<Template> templates=new ArrayList<>();
        String[] names={"sqrt","cbrt","mixed","intg","diff","sigma","logab","root","nroot","abs",
            "sin","cos","tan","sinh","cosh","tanh","asin","acos","atan",
            "asinh","acosh","atanh","ln","log","exp","pow10"};
        for(int i=0;i<n;i++){
            for(String name:names){
                if(!expression.startsWith(name+"(",i)||
                    (i>0&&(Character.isLetter(expression.charAt(i-1))||expression.charAt(i-1)=='_')))
                    continue;
                int open=i+name.length(),close=mate[open];if(close<0)continue;
                int[][] args=slots(expression,open,close,mate);
                int count=(name.equals("mixed")||name.equals("intg")||name.equals("sigma"))?3:
                    (name.equals("diff")||name.equals("logab")||name.equals("root")||name.equals("nroot"))?2:1;
                if(args.length!=count)continue;
                Kind kind=name.equals("sqrt")?Kind.ROOT:name.equals("cbrt")?Kind.CUBE_ROOT:
                    name.equals("mixed")?Kind.MIXED:name.equals("diff")?Kind.DERIVATIVE:
                    name.equals("intg")?Kind.INTEGRAL:name.equals("sigma")?Kind.SUMMATION:
                    name.equals("logab")?Kind.LOG_BASE:name.equals("abs")?Kind.ABSOLUTE:
                    (name.equals("root")||name.equals("nroot"))?Kind.INDEXED_ROOT:Kind.FUNCTION;
                templates.add(new Template(kind,i,close+1,args));
            }
            if(expression.charAt(i)=='('&&mate[i]>i){
                int end=mate[i];
                if(end+2<n&&expression.charAt(end+2)=='('&&mate[end+2]>end+2){
                    int close=mate[end+2];
                    if(expression.charAt(end+1)=='/')templates.add(new Template(Kind.FRACTION,i,close+1,
                        new int[][]{{i+1,end},{end+3,close}}));
                    if(expression.charAt(end+1)=='^')templates.add(new Template(Kind.POWER,i,close+1,
                        new int[][]{{i+1,end},{end+3,close}}));
                }
            }
            if(expression.charAt(i)=='^'&&i+1<n&&expression.charAt(i+1)=='('&&mate[i+1]>i+1){
                // The blank-base □^□ case already has a complete two-slot node.
                boolean blankBase=i>0&&expression.charAt(i-1)==')'&&mate[i-1]>=0;
                if(!blankBase)templates.add(new Template(Kind.POWER,i,mate[i+1]+1,
                    new int[][]{{i+2,mate[i+1]}}));
            }
        }
        templates.sort(Comparator.comparingInt((Template t)->t.end-t.start).thenComparingInt(t->t.start));
        List<Template> roots=new ArrayList<>();
        for(Template child:templates){
            Template container=null;
            for(Template candidate:templates){
                if(child==candidate)continue;
                if(candidate.start<=child.start&&child.end<=candidate.end&&
                   candidate.end-candidate.start>child.end-child.start&&
                   (container==null||candidate.end-candidate.start<container.end-container.start))
                    container=candidate;
            }
            child.parent=container;
            if(container==null)roots.add(child);else container.mutableChildren.add(child);
        }
        return new MathTemplateTree(expression,templates,roots);
    }
    public NaturalMathEditor.Edit deleteEmpty(int cursor){
        if(cursor<0||cursor>input.length())throw new IllegalArgumentException("Invalid MathIO caret");
        for(Template t:nodes){
            if(t.empty(input)&&t.slotAt(cursor)>=0)
                return new NaturalMathEditor.Edit(input.substring(0,t.start)+input.substring(t.end),t.start);
        }
        return null;
    }
    /** Template-specific SHIFT+arrow exit; ordinary arrows still travel through slots. */
    public int jumpOutside(int caret,boolean right){
        if(caret<0||caret>input.length())throw new IllegalArgumentException("Invalid MathIO caret");
        for(Template t:nodes){
            if(t.kind!=Kind.MIXED&&t.kind!=Kind.INTEGRAL&&t.kind!=Kind.SUMMATION)continue;
            if(caret>t.start&&caret<t.end)return right?t.end:t.start;
        }
        return caret;
    }
    /** Only transitions at template field boundaries are consumed. */
    public int navigate(int caret,String direction){
        if(caret<0||caret>input.length())throw new IllegalArgumentException("Invalid MathIO caret");
        for(Template t:nodes){
            for(int j=0;j<t.slots.length;j++){
                int[] s=t.slots[j];
                if(direction.equals("RIGHT")&&caret==s[1])return j+1<t.slots.length?t.slots[j+1][0]:t.end;
                if(direction.equals("LEFT")&&caret==s[0])return j>0?t.slots[j-1][1]:t.start;
                boolean stacked=t.kind==Kind.FRACTION||t.kind==Kind.MIXED;
                if(stacked&&direction.equals("DOWN")&&j==(t.kind==Kind.MIXED?1:0)&&caret>=s[0]&&caret<=s[1]){
                    int[] target=t.slots[j+1];return target[0]+Math.min(caret-s[0],target[1]-target[0]);
                }
                if(stacked&&direction.equals("UP")&&j==(t.kind==Kind.MIXED?2:1)&&caret>=s[0]&&caret<=s[1]){
                    int[] target=t.slots[j-1];return target[0]+Math.min(caret-s[0],target[1]-target[0]);
                }
                if((t.kind==Kind.INTEGRAL||t.kind==Kind.SUMMATION)&&t.slots.length==3&&caret>=s[0]&&caret<=s[1]){
                    if(direction.equals("DOWN")&&(j==0||j==2))return t.slots[1][0];
                    if(direction.equals("UP")&&(j==0||j==1))return t.slots[2][0];
                }
                if(t.kind==Kind.POWER&&t.slots.length==2){
                    if(direction.equals("UP")&&j==0&&caret>=s[0]&&caret<=s[1])return t.slots[1][0];
                    if(direction.equals("DOWN")&&j==1&&caret>=s[0]&&caret<=s[1])return t.slots[0][0];
                }
            }
        }
        return caret;
    }
    /**
     * Project a serialized-string position back onto the visible MathIO tree.
     * A raw index can land in hidden bytes such as "logab(" or the comma
     * between template slots (for example after an Undo or a history replay).
     * Never display the caret at an unrelated end-of-line position, or allow
     * an edit to corrupt those bytes. At boundaries outside a template the
     * cursor remains outside; inside a template we select its nearest slot.
     */
    public int snapCaret(int caret){
        if(caret<0||caret>input.length())throw new IllegalArgumentException("Invalid MathIO caret");
        for(Template t:nodes){
            if(caret<=t.start||caret>=t.end)continue;
            if(t.slotAt(caret)>=0)continue;
            int nearest=-1,best=Integer.MAX_VALUE;
            for(int[] slot:t.slots){
                for(int candidate:slot){
                    int distance=Math.abs(candidate-caret);
                    if(distance<best||(distance==best&&candidate>nearest)){
                        best=distance;nearest=candidate;
                    }
                }
            }
            // The position is inside this template but outside its visible
            // editable fields. A child may also contain the cursor: nodes are
            // ordered innermost-first so its field is considered first.
            if(nearest>=0)caret=nearest;
        }
        return caret;
    }
    /** Return the smallest editable subtree surrounding a source span. */
    public Template enclosing(int begin,int end){
        if(begin<0||end<begin||end>input.length())throw new IllegalArgumentException("Invalid MathIO selection");
        for(Template t:nodes)if(t.start<=begin&&end<=t.end)return t;
        return null;
    }
    /** Replace an entire template as one transaction, never only its hidden punctuation. */
    public NaturalMathEditor.Edit replaceTemplate(Template target,String replacement){
        if(target==null||replacement==null||input.length()-(target.end-target.start)+replacement.length()>4000)
            throw new IllegalArgumentException("Invalid MathIO subtree replacement");
        if(!nodes.contains(target))throw new IllegalArgumentException("Template belongs to another expression");
        String after=input.substring(0,target.start)+replacement+input.substring(target.end);
        return new NaturalMathEditor.Edit(after,target.start+replacement.length());
    }
    /** Locate the structurally smallest slot the cursor is editing. */
    public Template innermost(int caret){
        if(caret<0||caret>input.length())throw new IllegalArgumentException("Invalid MathIO caret");
        for(Template t:nodes)if(t.slotAt(caret)>=0)return t;
        return null;
    }
    /** Avoid deleting commas, parentheses, the fraction slash or the power marker. */
    public NaturalMathEditor.Edit structuralBackspace(int caret){
        if(caret<0||caret>input.length())throw new IllegalArgumentException("Invalid MathIO caret");
        NaturalMathEditor.Edit empty=deleteEmpty(caret);
        if(empty!=null)return empty;
        // Function/template deletion is atomic when the caret is directly after it.
        for(Template t:nodes)if(caret==t.end){
            return new NaturalMathEditor.Edit(input.substring(0,t.start)+input.substring(t.end),t.start);
        }
        // A slot's delimiter belongs to the template. DEL moves to the previous
        // slot instead of erasing structural syntax and corrupting the expression.
        for(Template t:nodes){
            for(int j=0;j<t.slots.length;j++){
                if(caret==t.slots[j][0]){
                    if(j>0)return new NaturalMathEditor.Edit(input,t.slots[j-1][1]);
                    if(caret>t.start)return new NaturalMathEditor.Edit(input,t.start);
                }
            }
        }
        return null;
    }
}
