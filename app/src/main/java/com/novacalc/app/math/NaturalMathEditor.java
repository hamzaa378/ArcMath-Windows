package com.novacalc.app.math;

/**
 * Text-backed natural-entry templates. The Java calculation engine continues to
 * receive plain expressions; the editor only supplies structurally safe key
 * insertion and calculator-style cursor travel through template slots.
 *
 * All edits are immutable and testable without an Android device.
 */
public final class NaturalMathEditor {
    private NaturalMathEditor(){}
    public static final class Edit {
        public final String text;
        public final int cursor;
        public Edit(String text,int cursor){
            if(text==null||cursor<0||cursor>text.length())throw new IllegalArgumentException("Invalid mathematical edit");
            this.text=text;this.cursor=cursor;
        }
    }
    private static Edit insert(String source,int cursor,String token,int move){
        if(source==null||cursor<0||cursor>source.length())throw new IllegalArgumentException("Cursor outside expression");
        return new Edit(source.substring(0,cursor)+token+source.substring(cursor),cursor+move);
    }
    /** CW MathI INS captures the preceding complete mathematical atom. */
    public static Edit wrapPreviousInRoot(String source,int caret){
        return wrapPreviousInFunction(source,caret,"sqrt");
    }
    /** CW SHIFT + left/right: jump outside mixed, integral or sum templates.
     * Ordinary cursor movement remains in move(), including fractions.
     */
    public static int jumpOutsideTemplate(String source,int caret,String direction){
        if(!"LEFT".equals(direction)&&!"RIGHT".equals(direction))
            throw new IllegalArgumentException("Expected LEFT or RIGHT");
        return MathTemplateTree.parse(source).jumpOutside(caret,"RIGHT".equals(direction));
    }

    /** Create a two-slot stacked fraction: type numerator, RIGHT, denominator. */
    public static Edit fraction(String source,int cursor){
        if(source==null||cursor<0||cursor>source.length())throw new IllegalArgumentException("Invalid cursor");
        // When a number, variable, or complete function precedes the fraction key,
        // it becomes the numerator, matching calculator-style 3 [fraction] 4.
        int begin=cursor;
        if(cursor>0 && source.charAt(cursor-1)==')'){
            int[] mates=parentheses(source);
            int open=mates[cursor-1];
            if(open>=0){begin=open;
                while(begin>0&&Character.isLetter(source.charAt(begin-1)))begin--;
            }
        }else{
            while(begin>0&&(Character.isLetterOrDigit(source.charAt(begin-1))||
                    source.charAt(begin-1)=='.'||source.charAt(begin-1)=='π'))begin--;
        }
        if(begin<cursor){
            String atom=source.substring(begin,cursor);
            String replacement="("+atom+")/()";
            String next=source.substring(0,begin)+replacement+source.substring(cursor);
            return new Edit(next,begin+replacement.length()-1);
        }
        return insert(source,cursor,"()/()",1);
    }
    /** Three editable slots: integer, numerator, denominator. */
    public static Edit mixed(String source,int cursor){return insert(source,cursor,"mixed(,,)",6);}
    /** Source-preserving base-first logarithm with independently editable fields. */
    public static Edit logBase(String source,int cursor){return insert(source,cursor,"logab(,)",6);}
    /** The root index is entered before the radicand, as a 2D index-root. */
    public static Edit indexedRoot(String source,int cursor){return insert(source,cursor,"nroot(,)",6);}
    /** Natural MathI single-argument function with its closing delimiter owned
     * by the template. Unlike LineI, this is not an unfinished raw prefix.
     */
    public static boolean isFunctionPrefix(String token){
        if(token==null||!token.endsWith("("))return false;
        String name=token.substring(0,token.length()-1);
        return java.util.Arrays.asList("sin","cos","tan","sinh","cosh","tanh",
            "asin","acos","atan","asinh","acosh","atanh","ln","log","exp").contains(name);
    }
    public static Edit function(String source,int cursor,String name){
        if(!isFunctionPrefix(name+"("))throw new IllegalArgumentException("Not a MathIO function");
        if(source==null||cursor<0||cursor>source.length())throw new IllegalArgumentException("Invalid MathIO caret");
        cursor=MathTemplateTree.parse(source).snapCaret(cursor);
        return insert(source,cursor,name+"()",name.length()+1);
    }
    /** Insert text at an editable glyph boundary, never into hidden punctuation. */
    public static Edit insertText(String source,int cursor,String value){
        if(value==null||source==null||cursor<0||cursor>source.length()||
                source.length()+value.length()>4000)
            throw new IllegalArgumentException("Invalid MathIO insertion");
        cursor=MathTemplateTree.parse(source).snapCaret(cursor);
        return MathIODocument.parse(source).replace(new MathIODocument.Range(cursor,cursor),value).asEdit();
    }
    /** Replace a complete structurally selected template, preserving other terms. */
    public static Edit replaceSubtree(String source,int position,String replacement){
        MathTemplateTree tree=MathTemplateTree.parse(source);
        MathTemplateTree.Template t=tree.innermost(position);
        if(t==null)throw new IllegalArgumentException("No editable template at position");
        return tree.replaceTemplate(t,replacement);
    }
    /**
     * Closing parentheses immediately before EXE may be omitted on both
     * reference calculators. Complete only unmatched opening parentheses for
     * EVALUATION, leaving the visible input and undo history untouched.
     * Blank fields, unmatched closing parentheses and trailing operators are
     * rejected by the normal evaluator rather than silently given values.
     */
    public static String completeForEvaluation(String source){
        if(source==null||source.isEmpty()||source.length()>4000)
            throw new IllegalArgumentException("Invalid MathIO expression");
        int depth=0;
        for(int i=0;i<source.length();i++){
            char c=source.charAt(i);
            if(c=='(')depth++;
            if(c==')'&&--depth<0)throw new IllegalArgumentException("Unbalanced parentheses");
        }
        char last=source.charAt(source.length()-1);
        if("(,+-×÷*/^−:".indexOf(last)>=0)return source;
        if(depth==0)return source;
        if(source.length()+depth>4000)throw new IllegalArgumentException("Expression too long");
        StringBuilder result=new StringBuilder(source);
        for(int i=0;i<depth;i++)result.append(')');
        return result.toString();
    }
    /**
     * Safely replace an arbitrary selected range, or a complete template,
     * without cutting through a fraction bar, function prefix, slot separator,
     * parentheses owned by a template or a nested child template. This is
     * also suitable for future direct LCD selection and expression replay.
     */
    public static Edit replaceSelection(String source,int begin,int end,String replacement){
        if(source==null||replacement==null||begin<0||end<begin||end>source.length()||
            source.length()-(end-begin)+replacement.length()>4000)
            throw new IllegalArgumentException("Invalid MathIO selection");
        MathTemplateTree tree=MathTemplateTree.parse(source);
        if(begin==end){
            begin=tree.snapCaret(begin);end=begin;
        }else{
            for(MathTemplateTree.Template t:tree.templates()){
                if(begin>=t.end||end<=t.start)continue;
                boolean whole=begin<=t.start&&end>=t.end;
                boolean inOneSlot=false;
                for(int[] slot:t.slots){
                    if(begin>=slot[0]&&end<=slot[1]){inOneSlot=true;break;}
                }
                if(!whole&&!inOneSlot)
                    throw new IllegalArgumentException("Selection splits protected MathIO syntax");
            }
        }
        String updated=source.substring(0,begin)+replacement+source.substring(end);
        return new Edit(updated,begin+replacement.length());
    }
    /** Enclose a selected number, function, fraction or nested subtree in f(...). */
    public static Edit wrapSelection(String source,int begin,int end,String function){
        if(function==null||!function.matches("[a-zA-Z][a-zA-Z0-9]*"))
            throw new IllegalArgumentException("Invalid wrapper function");
        if(source==null||begin<0||end<begin||end>source.length())
            throw new IllegalArgumentException("Invalid MathIO selection");
        return replaceSelection(source,begin,end,function+"("+source.substring(begin,end)+")");
    }
    /** Closing a fully entered template moves the caret outside, without
     * appending a second parenthesis to its internal serializer.
     */
    public static Edit closeTemplate(String source,int cursor){
        if(source==null||cursor<0||cursor>source.length())throw new IllegalArgumentException("Invalid MathIO cursor");
        for(MathTemplateTree.Template t:MathTemplateTree.parse(source).templates()){
            int[] last=t.slots[t.slots.length-1];
            if(cursor==last[1])return new Edit(source,t.end);
        }
        return insertText(source,cursor,")");
    }
    /** INS (argument capture) supports functions beyond square root, while
     * preserving the exact previous nested mathematical atom.
     */
    public static Edit wrapPreviousInFunction(String source,int cursor,String function){
        if(function==null||!function.matches("[a-zA-Z][a-zA-Z0-9]*"))
            throw new IllegalArgumentException("Invalid function for INS");
        if(source==null||cursor<0||cursor>source.length())throw new IllegalArgumentException("Invalid cursor");
        int begin=previousAtomStart(source,cursor);
        if(begin==cursor)return insert(source,cursor,function+"()",function.length()+1);
        String atom=source.substring(begin,cursor);
        String wrapper=function+"("+atom+")";
        return new Edit(source.substring(0,begin)+wrapper+source.substring(cursor),begin+wrapper.length());
    }
    private static int previousAtomStart(String source,int caret){
        int begin=caret;
        for(MathTemplateTree.Template t:MathTemplateTree.parse(source).templates())
            if(t.end==caret&&t.start<begin)begin=t.start;
        if(begin<caret)return begin;
        if(caret>0&&source.charAt(caret-1)==')'){
            int[] mate=parentheses(source);
            int open=mate[caret-1];
            if(open>=0){begin=open;
                while(begin>0&&(Character.isLetterOrDigit(source.charAt(begin-1))||source.charAt(begin-1)=='_'))begin--;
                if(begin>0&&source.charAt(begin-1)=='^'){
                    begin--;while(begin>0&&(Character.isLetterOrDigit(source.charAt(begin-1))||source.charAt(begin-1)=='π'))begin--;
                }
                return begin;
            }
        }
        while(begin>0&&(Character.isLetterOrDigit(source.charAt(begin-1))||
                source.charAt(begin-1)=='.'||source.charAt(begin-1)=='π'))begin--;
        return begin;
    }
    /** 10ˣ is a genuine exponent field, rather than a dangling "10^(". */
    public static Edit tenPower(String source,int cursor){
        cursor=MathTemplateTree.parse(source).snapCaret(cursor);
        return insert(source,cursor,"10^()",4);
    }
    /** Fixed cube power with superscript numeral. */
    public static Edit cube(String source,int cursor){
        cursor=MathTemplateTree.parse(source).snapCaret(cursor);
        return insert(source,cursor,"^(3)",4);
    }
    /** Squaring is inserted as a power whose exponent is already filled. */
    public static Edit square(String source,int cursor){return insert(source,cursor,"^(2)",4);}
    /** Create a superscript slot after the existing base, without a dangling exponent. */
    public static Edit power(String source,int cursor){
        if(source==null||cursor<0||cursor>source.length())throw new IllegalArgumentException("Invalid cursor");
        if(cursor==0||"+−-*/×÷(".indexOf(source.charAt(cursor-1))>=0)
            return insert(source,cursor,"()^()",1);
        return insert(source,cursor,"^()",2);
    }
    /** Numeric calculus templates are editable in-place, not separate Android forms.
     * The expression evaluator recognizes these same function names.
     * RIGHT advances between argument slots; LEFT and UP return to the earlier slot.
     */
    public static Edit integral(String source,int cursor){return insert(source,cursor,"intg(,,)",5);}
    public static Edit derivative(String source,int cursor){return insert(source,cursor,"diff(,)",5);}
    public static Edit summation(String source,int cursor){return insert(source,cursor,"sigma(,,)",6);}

    /** Absolute value has its own editable slot and rendered vertical bars. */
    public static Edit absolute(String source,int cursor){return insert(source,cursor,"abs()",4);}
    /** Insert a square-root radicand slot. */
    public static Edit squareRoot(String source,int cursor){return insert(source,cursor,"sqrt()",5);}
    /** Insert a cube-root radicand slot. */
    public static Edit cubeRoot(String source,int cursor){return insert(source,cursor,"cbrt()",5);}

    private static final class Slot {
        final int begin,end; // contents, excluding its surrounding parentheses
        final int delimiter;
        Slot(int begin,int end,int delimiter){this.begin=begin;this.end=end;this.delimiter=delimiter;}
        boolean contains(int pos){return pos>=begin&&pos<=end;}
    }
    /** Complete parenthesis pair map. Unclosed expressions remain valid editor states. */
    private static int[] parentheses(String text){
        int[] mate=new int[text.length()];java.util.Arrays.fill(mate,-1);
        int[] stack=new int[text.length()];int depth=0;
        for(int i=0;i<text.length();i++){
            if(text.charAt(i)=='(')stack[depth++]=i;
            else if(text.charAt(i)==')'&&depth>0){int j=stack[--depth];mate[i]=j;mate[j]=i;}
        }
        return mate;
    }
    private static java.util.List<Slot[]> fractions(String text,int[] mate){
        java.util.List<Slot[]> out=new java.util.ArrayList<>();
        for(int slash=0;slash<text.length();slash++){
            if(text.charAt(slash)!='/')continue;
            int left=slash-1,right=slash+1;
            if(left>=0&&right<text.length()&&text.charAt(left)==')'&&text.charAt(right)=='('&&mate[left]>=0&&mate[right]>=0){
                int lStart=mate[left]+1,rEnd=mate[right];
                out.add(new Slot[]{new Slot(lStart,left,slash),new Slot(right+1,rEnd,slash)});
            }
        }
        return out;
    }
    private static java.util.List<Slot[]> mixedSlots(String text,int[] mate){
        java.util.List<Slot[]> out=new java.util.ArrayList<>();
        for(int i=0;i<text.length()-6;i++){
            if(!text.startsWith("mixed(",i))continue;
            int open=i+5,close=mate[open];if(close<0)continue;
            int comma1=-1,comma2=-1;
            for(int j=open+1;j<close;j++){
                if(text.charAt(j)=='('&&mate[j]>j){j=mate[j];continue;}
                if(text.charAt(j)==','){
                    if(comma1<0)comma1=j;else if(comma2<0)comma2=j;
                }
            }
            if(comma1>=0&&comma2>=0)
                out.add(new Slot[]{new Slot(open+1,comma1,comma1),
                       new Slot(comma1+1,comma2,comma2),new Slot(comma2+1,close,close)});
        }
        return out;
    }
    private static java.util.List<Slot[]> calculusSlots(String text,int[] mate){
        java.util.List<Slot[]> out=new java.util.ArrayList<>();
        for(int i=0;i<text.length();i++){
            String name=text.startsWith("intg(",i)?"intg":
                text.startsWith("diff(",i)?"diff":text.startsWith("sigma(",i)?"sigma":null;
            if(name==null)continue;
            int open=i+name.length(),close=mate[open];if(close<0)continue;
            java.util.List<Slot> slots=new java.util.ArrayList<>();int begin=open+1;
            for(int j=begin;j<close;j++){
                if(text.charAt(j)=='('&&mate[j]>j){j=mate[j];continue;}
                if(text.charAt(j)==','){slots.add(new Slot(begin,j,j));begin=j+1;}
            }
            slots.add(new Slot(begin,close,close));
            if(slots.size()==(name.equals("diff")?2:3))out.add(slots.toArray(new Slot[0]));
        }
        return out;
    }
    private static java.util.List<Slot[]> powerSlots(String text,int[] mate){
        java.util.List<Slot[]> out=new java.util.ArrayList<>();
        for(int i=0;i<text.length()-3;i++){
            if(text.charAt(i)!='('||mate[i]<0)continue;
            int end=mate[i];if(end+2>=text.length()||text.charAt(end+1)!='^'||text.charAt(end+2)!='(')continue;
            int expEnd=mate[end+2];if(expEnd<0)continue;
            out.add(new Slot[]{new Slot(i+1,end,end),new Slot(end+3,expEnd,expEnd)});
        }
        return out;
    }

    /** LEFT/RIGHT skip over template delimiters; UP/DOWN switch fraction slots. */
    public static int move(String text,int caret,String direction){
        if(text==null||caret<0||caret>text.length())throw new IllegalArgumentException("Invalid cursor");
        MathTemplateTree tree=MathTemplateTree.parse(text);
        int structured=tree.navigate(caret,direction);
        if(structured!=caret)return structured;
        int[] mate=parentheses(text);
        java.util.List<Slot[]> fractions=fractions(text,mate);
        // Treat □^□ and the integral/differential/summation editors as
        // genuine multi-slot fields instead of cursor-walking punctuation.
        for(Slot[] slots:powerSlots(text,mate)){
            if(("RIGHT".equals(direction)||"UP".equals(direction))&&caret==slots[0].end)
                return slots[1].begin;
            if(("LEFT".equals(direction)||"DOWN".equals(direction))&&caret==slots[1].begin)
                return slots[0].end;
        }
        for(Slot[] slots:calculusSlots(text,mate)){
            for(int j=0;j<slots.length;j++){
                if(("RIGHT".equals(direction)||"DOWN".equals(direction))&&caret==slots[j].end)
                    return j+1<slots.length?slots[j+1].begin:slots[j].end+1;
                if(("LEFT".equals(direction)||"UP".equals(direction))&&caret==slots[j].begin)
                    return j>0?slots[j-1].end:Math.max(0,slots[j].begin-5);
            }
        }
        // A power key pressed before a base creates two slots, □^□.
        for(int i=0;i+4<text.length();i++){
            if(text.startsWith("()^()",i)){
                if("RIGHT".equals(direction)&&caret==i+1)return i+4;
                if("LEFT".equals(direction)&&caret==i+4)return i+1;
                if("RIGHT".equals(direction)&&caret==i+4)return i+5;
            }
        }
        for(Slot[] slots:mixedSlots(text,mate)){
            for(int index=0;index<3;index++){
                Slot s=slots[index];
                if("RIGHT".equals(direction)&&caret==s.end)
                    return index==2?s.end+1:slots[index+1].begin;
                if("LEFT".equals(direction)&&caret==s.begin)
                    return index==0?Math.max(0,s.begin-6):slots[index-1].end;
                if("DOWN".equals(direction)&&index==1&&s.contains(caret))return slots[2].begin;
                if("UP".equals(direction)&&index==2&&s.contains(caret))return slots[1].begin;
            }
        }
        if("UP".equals(direction)||"DOWN".equals(direction)){
            // Innermost matching fraction gets priority for nested templates.
            Slot[] chosen=null;int extent=Integer.MAX_VALUE;
            for(Slot[] pair:fractions){
                Slot from="UP".equals(direction)?pair[1]:pair[0];
                if(from.contains(caret)){
                    int size=pair[1].end-pair[0].begin;
                    if(size<extent){extent=size;chosen=pair;}
                }
            }
            if(chosen==null)return caret;
            Slot from="UP".equals(direction)?chosen[1]:chosen[0];
            Slot to="UP".equals(direction)?chosen[0]:chosen[1];
            return Math.min(to.end,to.begin+Math.max(0,caret-from.begin));
        }
        // Move into/out of mathematical templates as single display objects
        // instead of requiring the user to walk over the raw "sqrt(" and "^(".
        // Fraction and mixed-number navigation above has priority inside nests.
        if("RIGHT".equals(direction)||"LEFT".equals(direction)){
            boolean right="RIGHT".equals(direction);
            for(int i=0;i<text.length();i++){
                int open=-1;
                if(text.startsWith("sqrt(",i))open=i+4;
                else if(text.startsWith("cbrt(",i))open=i+4;
                else if(text.startsWith("^(" ,i))open=i+1;
                if(open<0||mate[open]<0)continue;
                int close=mate[open];
                if(right){
                    if(caret==i)return open+1;
                    if(caret==close)return close+1;
                    if(caret==open+1&&close==open+1)return close+1;
                }else{
                    if(caret==open+1)return i;
                    if(caret==close+1)return close;
                }
            }
        }
        if("RIGHT".equals(direction)){
            for(Slot[] pair:fractions){
                if(caret==pair[0].end)return pair[1].begin;
                if(caret==pair[1].end)return pair[1].end+2;
            }
            if(caret>0&&caret<text.length()&&text.charAt(caret)==')'&&mate[caret]>=0) return caret+1;
            return Math.min(text.length(),caret+1);
        }
        if("LEFT".equals(direction)){
            for(Slot[] pair:fractions){
                if(caret==pair[1].begin)return pair[0].end;
                if(caret==pair[0].begin)return Math.max(0,pair[0].begin-1);
            }
            if(caret>0&&text.charAt(caret-1)=='('&&mate[caret-1]>=0)return caret-1;
            return Math.max(0,caret-1);
        }
        return caret;
    }
    /** When deleting an empty template, remove the whole placeholder rather than orphan delimiters. */
    public static Edit backspace(String source,int cursor){
        if(source==null||cursor<0||cursor>source.length())throw new IllegalArgumentException("Invalid cursor");
        if(cursor==0)return new Edit(source,cursor);
        cursor=MathTemplateTree.parse(source).snapCaret(cursor);
        if(cursor==0)return new Edit(source,cursor);
        NaturalMathEditor.Edit whole=MathTemplateTree.parse(source).structuralBackspace(cursor);
        if(whole!=null)return whole;
        int[] mate=parentheses(source);
        for(int i=0;i+4<source.length();i++){
            if(source.startsWith("()^()",i)&& (cursor==i+1||cursor==i+4))
                return new Edit(source.substring(0,i)+source.substring(i+5),i);
        }
        for(Slot[] pair:mixedSlots(source,mate)){
            if(pair[0].begin==pair[0].end&&pair[1].begin==pair[1].end&&pair[2].begin==pair[2].end&&
                (cursor==pair[0].begin||cursor==pair[1].begin||cursor==pair[2].begin)){
                int start=pair[0].begin-6,end=pair[2].end+1;
                return new Edit(source.substring(0,start)+source.substring(end),start);
            }
        }
        for(Slot[] pair:fractions(source,mate)){
            int leftOpen=pair[0].begin-1,rightClose=pair[1].end;
            if(pair[0].begin==pair[0].end&&pair[1].begin==pair[1].end&&
                    (cursor==pair[0].begin||cursor==pair[1].begin)){
                return new Edit(source.substring(0,leftOpen)+source.substring(rightClose+1),leftOpen);
            }
        }
        if(cursor<source.length()&&source.charAt(cursor)==')'&&source.charAt(cursor-1)=='('){
            int begin=cursor-1;for(String prefix:new String[]{"sqrt","cbrt"}){
                if(begin>=prefix.length()&&source.substring(begin-prefix.length(),begin).equals(prefix)){
                    int start=begin-prefix.length();return new Edit(source.substring(0,start)+source.substring(cursor+1),start);
                }
            }
            if(begin>=1&&source.charAt(begin-1)=='^'){
                int start=begin-1;return new Edit(source.substring(0,start)+source.substring(cursor+1),start);
            }
        }
        return new Edit(source.substring(0,cursor-1)+source.substring(cursor),cursor-1);
    }
}
