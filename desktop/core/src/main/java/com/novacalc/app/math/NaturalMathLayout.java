package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Platform-independent two-dimensional mathematical layout for editable input.
 * Coordinates are in virtual LCD pixels, relative to the baseline of the input.
 * This is a renderer (not a CAS) and deliberately retains the existing source
 * expression and cursor. Fractions, mixed numbers, powers and radicals can nest.
 */
public final class NaturalMathLayout {
    private NaturalMathLayout() {}
    public static final class Glyph {
        public final String text;
        public final float x, y, size;
        public final boolean active;
        Glyph(String text,float x,float y,float size){this(text,x,y,size,true);}
        Glyph(String text,float x,float y,float size,boolean active){
            this.text=text;this.x=x;this.y=y;this.size=size;this.active=active;
        }
    }
    public static final class Rule {
        public final float x1,y1,x2,y2;
        Rule(float x1,float y1,float x2,float y2){this.x1=x1;this.y1=y1;this.x2=x2;this.y2=y2;}
    }
    /** Editor hit targets in the same virtual coordinates as the LCD drawing. */
    public static final class Stop {
        public final int sourceOffset;
        public final float x,y;
        Stop(int sourceOffset,float x,float y){this.sourceOffset=sourceOffset;this.x=x;this.y=y;}
    }
    public static final class Bounds {
        public final float left,top,right,bottom;
        Bounds(float left,float top,float right,float bottom){
            this.left=left;this.top=top;this.right=right;this.bottom=bottom;
        }
    }
    public static final class Plan {
        public final float width,top,bottom,caretX,caretY;
        public final List<Glyph> glyphs;
        public final List<Rule> rules;
        public final List<Stop> stops;
        Plan(Node node){
            width=node.width;top=node.top;bottom=node.bottom;
            float cx=Float.NaN,cy=Float.NaN;
            for(Glyph glyph:node.glyphs)if(glyph.text.indexOf('│')>=0){
                cx=glyph.x;cy=glyph.y;break;
            }
            caretX=cx;caretY=cy;
            glyphs=Collections.unmodifiableList(new ArrayList<>(node.glyphs));
            rules=Collections.unmodifiableList(new ArrayList<>(node.rules));
            stops=Collections.unmodifiableList(new ArrayList<>(node.stops));
        }
        /** The closest visible editable location, not a raw parser delimiter. */
        public int hitTest(float x,float y){
            if(!Float.isFinite(x)||!Float.isFinite(y)||stops.isEmpty())return -1;
            Stop nearest=null;float best=Float.POSITIVE_INFINITY;
            for(Stop stop:stops){
                float dx=stop.x-x,dy=(stop.y-y)*1.45f;
                float distance=dx*dx+dy*dy;
                if(distance<best){best=distance;nearest=stop;}
            }
            return nearest==null?-1:nearest.sourceOffset;
        }
        /** A bounded visual highlight for a structural MathIO selection. */
        public Bounds selectionBounds(int from,int to,float size){
            if(from>=to)return null;
            float l=Float.POSITIVE_INFINITY,r=Float.NEGATIVE_INFINITY;
            float t=Float.POSITIVE_INFINITY,b=Float.NEGATIVE_INFINITY;
            for(Stop stop:stops){
                if(stop.sourceOffset<from||stop.sourceOffset>to)continue;
                l=Math.min(l,stop.x);r=Math.max(r,stop.x);
                t=Math.min(t,stop.y-size*.95f);b=Math.max(b,stop.y+size*.32f);
            }
            if(!Float.isFinite(l))return null;
            return new Bounds(l-2,t-2,Math.max(l+5,r+2),b+2);
        }
        public int fractionBars(){return rules.size();}
        public boolean containsCaret(){for(Glyph g:glyphs)if(g.text.contains("│"))return true;return false;}
    }
    private static final class Node {
        float width,top,bottom;
        final List<Glyph> glyphs=new ArrayList<>();
        final List<Rule> rules=new ArrayList<>();
        final List<Stop> stops=new ArrayList<>();
        void dim(){
            for(int i=0;i<glyphs.size();i++){
                Glyph g=glyphs.get(i);
                glyphs.set(i,new Glyph(g.text,g.x,g.y,g.size,false));
            }
        }
        void add(Node n,float dx,float dy){
            for(Glyph g:n.glyphs)glyphs.add(new Glyph(g.text,g.x+dx,g.y+dy,g.size,g.active));
            for(Rule l:n.rules)rules.add(new Rule(l.x1+dx,l.y1+dy,l.x2+dx,l.y2+dy));
            for(Stop stop:n.stops)stops.add(new Stop(stop.sourceOffset,stop.x+dx,stop.y+dy));
            top=Math.min(top,n.top+dy);bottom=Math.max(bottom,n.bottom+dy);
        }
    }
    private static Node text(String value,float size){
        Node n=new Node();
        if(value.isEmpty())value="□";
        value=EsScientificToken.display(value);
        n.glyphs.add(new Glyph(value,0,0,size));
        // Screen-independent metric estimate. Canvas performs final glyph drawing.
        float units=0;
        for(int i=0;i<value.length();i++){
            char ch=value.charAt(i);
            units+=ch=='│'?.30f:ch=='□'?.70f:ch=='.'||ch==','?.29f:
                ch=='('||ch==')'?.35f:ch==' '?.31f:.56f;
        }
        n.width=Math.max(size*.4f,units*size);
        n.top=-size*.83f;n.bottom=size*.24f;
        return n;
    }
    private static Node row(List<Node> nodes){
        Node n=new Node();float x=0;
        for(Node child:nodes){n.add(child,x,0);x+=child.width;}
        n.width=x;return n;
    }
    private static Node fraction(Node numerator,Node denominator,float size){
        Node n=new Node();
        float pad=size*.21f;
        float bar=Math.max(numerator.width,denominator.width)+2*pad;
        // The fraction bar follows the numerator and denominator rather than
        // using a fixed LCD-centred rectangle.
        float up=-size*.24f-numerator.bottom-size*.19f;
        float down=size*.29f-denominator.top+size*.07f;
        n.add(numerator,(bar-numerator.width)/2,up);
        n.add(denominator,(bar-denominator.width)/2,down);
        n.rules.add(new Rule(0,0,bar,0));
        n.width=bar;n.top=Math.min(n.top,-size*.08f);n.bottom=Math.max(n.bottom,size*.08f);
        return n;
    }
    private static Node power(Node base,Node exponent,float size){
        Node n=new Node();n.add(base,0,0);
        float dy=Math.min(-size*.52f,-size*.18f-exponent.bottom);
        n.add(exponent,base.width+size*.06f,dy);
        n.width=base.width+size*.06f+exponent.width;
        return n;
    }
    private static Node radical(Node radicand,float size,boolean cube){
        Node sign=text(cube?"∛":"√",size*1.24f);
        Node n=new Node();
        n.add(sign,0,Math.min(0,radicand.bottom-sign.bottom));
        float x=sign.width+size*.05f;
        n.add(radicand,x,0);
        float barY=radicand.top-size*.10f;
        n.rules.add(new Rule(x,barY,x+radicand.width+size*.08f,barY));
        n.top=Math.min(n.top,barY-size*.05f);
        n.width=x+radicand.width+size*.08f;
        return n;
    }
    /** Logarithmic base is a true lower slot, not the literal string logab. */
    private static Node baseLog(Node base,Node argument,float size){
        Node sign=text("log",size);
        Node n=new Node();n.add(sign,0,0);
        n.add(base,sign.width+size*.03f,size*.40f);
        float argX=Math.max(sign.width+size*.03f+base.width,sign.width)+size*.14f;
        Node left=text("(",size*.80f),right=text(")",size*.80f);
        n.add(left,argX,0);n.add(argument,argX+left.width,0);
        n.add(right,argX+left.width+argument.width,0);
        n.width=argX+left.width+argument.width+right.width;
        return n;
    }
    private static Node indexedRoot(Node index,Node radicand,float size){
        Node root=radical(radicand,size,false);
        Node n=new Node();float indexArea=Math.max(size*.35f,index.width*.75f);
        n.add(index,0,-size*.53f);
        n.add(root,indexArea,0);
        n.width=indexArea+root.width;
        return n;
    }
    private static Node absolute(Node child,float size){
        Node bar=text("|",size*1.15f);
        Node n=new Node();n.add(bar,0,0);n.add(child,bar.width+size*.10f,0);
        n.add(bar,bar.width+size*.10f+child.width+size*.10f,0);
        n.width=2*bar.width+child.width+size*.20f;
        return n;
    }
    private static Node mixed(Node whole,Node numerator,Node denominator,float size){
        Node f=fraction(numerator,denominator,size*.85f);
        Node n=new Node();n.add(whole,0,0);n.add(f,whole.width+size*.20f,0);
        n.width=whole.width+size*.20f+f.width;return n;
    }
    private static Node calculus(String symbol,Node expression,Node a,Node b,float size){
        Node sign=text(symbol,size*1.32f);
        Node n=new Node();n.add(sign,0,0);
        float x=sign.width+size*.17f;
        // Function body occupies the ordinary baseline; bounds sit above
        // and below the operator, as on a natural mathematical display.
        if(b!=null){
            // Mathematical convention: the first evaluator argument is the
            // LOWER limit below the sign; the second is the UPPER limit above.
            n.add(a,size*.1f,size*.69f);
            n.add(b,size*.1f,-size*.86f);
        } else n.add(a,size*.1f,size*.65f);
        float leftWidth=Math.max(sign.width,Math.max(a.width,b==null?0:b.width))+size*.18f;
        n.add(expression,leftWidth,0);
        n.width=leftWidth+expression.width+size*.08f;
        return n;
    }
    private static Node derivative(Node expression,Node at,float size){
        Node n=new Node();
        Node d=text("d",size*.8f),dx=text("dx",size*.66f);
        Node fraction=fraction(d,dx,size*.8f);
        n.add(fraction,0,0);
        n.add(expression,fraction.width+size*.18f,0);
        Node where=text("|x=",size*.63f);
        float x=fraction.width+size*.18f+expression.width+size*.12f;
        n.add(where,x,size*.38f);n.add(at,x+where.width,size*.38f);
        n.width=x+where.width+at.width;
        return n;
    }

    private static final class Parser {
        final String source;final int caret;boolean caretWritten;
        Parser(String source,int caret){this.source=source;this.caret=caret;}
        private int close(int opening,int limit){
            if(opening>=limit||source.charAt(opening)!='(')return -1;
            int depth=0;
            for(int i=opening;i<limit;i++){
                char ch=source.charAt(i);
                if(ch=='(')depth++;
                else if(ch==')'&&--depth==0)return i;
            }
            return -1;
        }
        private static boolean infix(char ch){
            return ch=='+'||ch=='-'||ch=='−'||ch=='×'||ch=='÷'||ch=='*'||ch=='/'||ch=='=';
        }
        private Node textSegment(int a,int b,float size){
            Node rendered;
            if(!caretWritten&&caret>=a&&caret<=b){
                caretWritten=true;
                List<Node> spans=new ArrayList<>();
                if(caret>a)spans.add(text(source.substring(a,caret),size));
                spans.add(text("│",size));
                if(caret<b)spans.add(text(source.substring(caret,b),size));
                rendered=row(spans);
            }else rendered=text(source.substring(a,b),size);
            // Each source boundary becomes a physical LCD hit target. The
            // marker is part of display geometry, never part of the source.
            float markerWidth=text("│",size).width;
            float advance=0;
            for(int index=a;index<=b;index++){
                float px=index==a?0:Math.max(size*.4f,advance);
                if(caret>=a&&caret<=b&&index>caret)px+=markerWidth;
                rendered.stops.add(new Stop(index,px,0));
                if(index<b){
                    char ch=source.charAt(index);
                    advance+=size*(ch=='│'?.30f:ch=='□'?.70f:ch=='.'||ch==','?.29f:
                        ch=='('||ch==')'?.35f:ch==' '?.31f:.56f);
                }
            }
            return rendered;
        }
        private String mark(int a,int b){
            String s=source.substring(a,b);
            if(!caretWritten&&caret>=a&&caret<=b){
                caretWritten=true;
                return s.substring(0,caret-a)+"│"+s.substring(caret-a);
            }
            return s;
        }
        private Node slot(int from,int to,float size,int depth){
            Node field;
            if(from==to&&!caretWritten&&caret==from)field=text(mark(from,to),size);
            else field=sequence(from,to,size,depth);
            // On a physical MathI LCD the selected entry is dark and the
            // other fields of a template are lighter. Keep this information
            // with the glyphs, including nested slots, until Canvas draws.
            if(caret<from||caret>to)field.dim();
            // Empty slots have an on-screen placeholder, still selectable.
            if(field.stops.isEmpty())field.stops.add(new Stop(from,0,0));
            return field;
        }
        /** Returns the source boundary of a numeric EXP literal such as
         * 1.25E-3 (including an exponent still being typed), or -1.
         * This is presentation only: the AST remains the one evaluator.
         */
        private int scientificEnd(int start,int end){
            int j=start;
            boolean digits=false;
            while(j<end&&Character.isDigit(source.charAt(j))){j++;digits=true;}
            if(j<end&&source.charAt(j)=='.'){
                j++;
                while(j<end&&Character.isDigit(source.charAt(j))){j++;digits=true;}
            }
            if(!digits||j>=end||source.charAt(j)!='E')return -1;
            j++;
            if(j<end&&(source.charAt(j)=='-'||source.charAt(j)=='+'))j++;
            while(j<end&&Character.isDigit(source.charAt(j)))j++;
            return j;
        }
        /** The serializer uses parenthesized slots for all blank-base powers,
         * even for a single digit. Only hide those structural delimiters
         * when their contents are already a single visual/evaluation atom.
         * A negative or compound base needs the actual visible grouping. */
        private boolean powerBaseNeedsGrouping(int from,int to){
            String base=source.substring(from,to);
            if(base.isEmpty()||base.length()==1||base.equalsIgnoreCase("ans")||
               base.matches("[0-9]+(?:[.][0-9]*)?(?:E[+-]?[0-9]+)?")||
               base.matches("[.][0-9]+(?:E[+-]?[0-9]+)?"))return false;
            int open=base.indexOf('(');
            if(open>0&&base.substring(0,open).matches("[a-zA-Z][a-zA-Z0-9]*")&&close(from+open,to)==to-1)return false;
            if(base.startsWith("(")){
                int end=close(from,to);
                if(end==to-1)return false;
                if(end>=0&&end+2<to&&source.charAt(end+1)=='/'&&source.charAt(end+2)=='('&&close(end+2,to)==to-1)return false;
            }
            return true;
        }
        Node sequence(int begin,int end,float size,int depth){
            if(depth>40)return textSegment(begin,end,size);
            List<Node> parts=new ArrayList<>();int i=begin;
            while(i<end){
                // Template command names and separators are serializer-only.
                // When the caret lies at the start of a 2D template it must
                // appear before that template, not at the end of the LCD.
                if(i==caret&&!caretWritten){
                    parts.add(text("│",size));caretWritten=true;
                }
                int scientificEnd=scientificEnd(i,end);
                if(scientificEnd>=0){
                    int marker=i;
                    while(source.charAt(marker)!='E')marker++;
                    Node mantissa=textSegment(i,marker,size);
                    Node exponent=textSegment(marker+1,scientificEnd,size*.71f);
                    Node scientific=row(java.util.Arrays.asList(
                        mantissa,text("×",size),power(text("10",size*.88f),exponent,size)));
                    // E is stored as one ASCII source character, but its
                    // glyph is visually a multiplier followed by 10^slot.
                    // Both boundary positions remain physically hittable.
                    parts.add(scientific);i=scientificEnd;continue;
                }
                // Physical ES/CW MathI shows the infix operator P or C. n
                // and r are actual operands, not fixed template labels.
                // Do not alter the AST token; retain hit-test boundaries.
                boolean permutation=source.startsWith("nPr",i)||source.startsWith("npr",i);
                boolean combination=source.startsWith("nCr",i)||source.startsWith("ncr",i);
                if(permutation||combination){
                    Node op=text(permutation?"P":"C",size);
                    for(int k=i;k<=i+3;k++)op.stops.add(new Stop(k,k==i?0:op.width,0));
                    if(!caretWritten&&caret>i&&caret<i+3){
                        Node marker=text("│",size);
                        op=row(java.util.Arrays.asList(op,marker));
                        caretWritten=true;
                    }
                    parts.add(op);i+=3;continue;
                }
                String calc=source.startsWith("intg(",i)?"intg":
                    source.startsWith("sigma(",i)?"sigma":
                    source.startsWith("diff(",i)?"diff":null;
                if(calc!=null){
                    int open=i+calc.length(),closing=close(open,end);
                    if(closing>=0){
                        List<Integer> commas=new ArrayList<>();
                        for(int j=open+1;j<closing;j++){
                            if(source.charAt(j)=='('){int past=close(j,closing);if(past>=0){j=past;continue;}}
                            if(source.charAt(j)==',')commas.add(j);
                        }
                        if(commas.size()==(calc.equals("diff")?1:2)){
                            Node body=slot(open+1,commas.get(0),size*.81f,depth+1);
                            Node lower=slot(commas.get(0)+1,
                                calc.equals("diff")?closing:commas.get(1),size*.68f,depth+1);
                            if(calc.equals("diff"))parts.add(derivative(body,lower,size));
                            else{
                                Node upper=slot(commas.get(1)+1,closing,size*.68f,depth+1);
                                parts.add(calculus(calc.equals("intg")?"∫":"Σ",body,lower,upper,size));
                            }
                            i=closing+1;continue;
                        }
                    }
                }
                // Original MathI displays SHIFT-ln as e^(...) rather than
                // the implementation token exp(...), and SHIFT-trig as
                // sin⁻¹/cos⁻¹/tan⁻¹. Keep the argument a genuine editable slot.
                String exponential=source.startsWith("pow10(",i)?"pow10":source.startsWith("exp(",i)?"exp":null;
                if(exponential!=null){
                    int open=i+exponential.length(),closing=close(open,end);
                    if(closing>=0){
                        parts.add(power(text(exponential.equals("pow10")?"10":"e",size),slot(open+1,closing,size*.72f,depth+1),size));
                        i=closing+1;continue;
                    }
                }
                String inverse=source.startsWith("asin(",i)?"asin":
                    source.startsWith("acos(",i)?"acos":
                    source.startsWith("atan(",i)?"atan":null;
                if(inverse!=null){
                    int open=i+inverse.length(),closing=close(open,end);
                    if(closing>=0){
                        List<Node> invocation=new ArrayList<>();
                        invocation.add(text(inverse.substring(1)+"⁻¹",size*.94f));
                        invocation.add(text("(",size*.82f));
                        invocation.add(slot(open+1,closing,size*.94f,depth+1));
                        invocation.add(text(")",size*.82f));
                        parts.add(row(invocation));i=closing+1;continue;
                    }
                }
                // Two editable fields rendered as log_base(argument) and
                // an index above the radical for the original x-root key.
                String special=source.startsWith("logab(",i)?"logab":
                    source.startsWith("nroot(",i)?"nroot":
                    source.startsWith("root(",i)?"root":null;
                if(special!=null){
                    int open=i+special.length(),closing=close(open,end);
                    if(closing>=0){
                        int comma=-1;
                        for(int q=open+1;q<closing;q++){
                            if(source.charAt(q)=='('){int past=close(q,closing);if(past>=0){q=past;continue;}}
                            if(source.charAt(q)==','){comma=q;break;}
                        }
                        if(comma>=0){
                            Node first=slot(open+1,comma,size*.70f,depth+1);
                            Node second=slot(comma+1,closing,size*.94f,depth+1);
                            if(special.equals("logab"))parts.add(baseLog(first,second,size));
                            else if(special.equals("nroot"))parts.add(indexedRoot(first,second,size));
                            else parts.add(indexedRoot(second,first,size)); // legacy root(value,index)
                            i=closing+1;continue;
                        }
                    }
                }
                if(source.startsWith("abs(",i)){
                    int open=i+3,closing=close(open,end);
                    if(closing>=0){
                        parts.add(absolute(slot(open+1,closing,size*.96f,depth+1),size));
                        i=closing+1;continue;
                    }
                }
                if(source.startsWith("mixed(",i)){
                    int open=i+5,close=close(open,end);
                    if(close>=0){
                        int comma1=-1,comma2=-1;
                        for(int q=open+1;q<close;q++){
                            if(source.charAt(q)=='('){int past=close(q,close);if(past>=0){q=past;continue;}}
                            if(source.charAt(q)==','){if(comma1<0)comma1=q;else {comma2=q;break;}}
                        }
                        if(comma2>=0){
                            parts.add(mixed(slot(open+1,comma1,size,depth+1),
                                slot(comma1+1,comma2,size*.77f,depth+1),
                                slot(comma2+1,close,size*.77f,depth+1),size));
                            i=close+1;continue;
                        }
                    }
                }
                boolean isSqrt=source.startsWith("sqrt(",i),isCbrt=source.startsWith("cbrt(",i);
                if(isSqrt||isCbrt){
                    int open=i+(isSqrt?4:4),closing=close(open,end);
                    if(closing>=0){
                        parts.add(radical(slot(open+1,closing,size*.92f,depth+1),size,isCbrt));
                        i=closing+1;continue;
                    }
                }
                if(source.charAt(i)=='('){
                    int closing=close(i,end);
                    if(closing>=0){
                        if(closing+2<end&&source.charAt(closing+1)=='/'&&source.charAt(closing+2)=='('){
                            int last=close(closing+2,end);
                            if(last>=0){
                                Node top=slot(i+1,closing,size*.84f,depth+1);
                                Node bottom=slot(closing+3,last,size*.84f,depth+1);
                                parts.add(fraction(top,bottom,size));i=last+1;continue;
                            }
                        }
                        // A blank-base power starts as ()^(), but must appear
                        // as □^□ rather than a parenthesized square.
                        if(closing+2<end&&source.charAt(closing+1)=='^'&&source.charAt(closing+2)=='('){
                            int expEnd=close(closing+2,end);
                            if(expEnd>=0){
                                Node base=slot(i+1,closing,size,depth+1);
                                if(powerBaseNeedsGrouping(i+1,closing)){
                                    Node left=textSegment(i,i+1,size),right=textSegment(closing,closing+1,size);
                                    base=row(java.util.Arrays.asList(left,base,right));
                                }
                                Node exp=slot(closing+3,expEnd,size*.69f,depth+1);
                                parts.add(power(base,exp,size));i=expEnd+1;continue;
                            }
                        }
                        // Ordinary parentheses remain visible, while their interior
                        // can itself contain two-dimensional subexpressions.
                        Node inner=slot(i+1,closing,size,depth+1);
                        List<Node> grouped=new ArrayList<>();
                        grouped.add(text("(",size));grouped.add(inner);grouped.add(text(")",size));
                        parts.add(row(grouped));i=closing+1;continue;
                    }
                }
                if(source.startsWith("^(",i)){
                    int close=close(i+1,end);
                    if(close>=0){
                        Node exponent=slot(i+2,close,size*.69f,depth+1);
                        Node base=parts.isEmpty()?text("□",size):parts.remove(parts.size()-1);
                        parts.add(power(base,exponent,size));i=close+1;continue;
                    }
                }
                int next=i+1;
                while(next<end){
                    if(infix(source.charAt(i)) || infix(source.charAt(next)) ||
                       source.startsWith("nPr",next)||source.startsWith("nCr",next)||
                       source.startsWith("npr",next)||source.startsWith("ncr",next)||
                       source.charAt(next)=='('||source.startsWith("^(",next)||
                       source.startsWith("sqrt(",next)||source.startsWith("cbrt(",next)||
                       source.startsWith("mixed(",next)||source.startsWith("abs(",next)||source.startsWith("intg(",next)||
                       source.startsWith("diff(",next)||source.startsWith("sigma(",next))break;
                    next++;
                }
                // Separate arithmetic operators into their own nodes: in
                // 1+2^(3), only the 2 is the superscript base, NOT "1+2".
                parts.add(textSegment(i,next,size));i=next;
            }
            if(!caretWritten&&caret==end){parts.add(text("│",size));caretWritten=true;}
            if(parts.isEmpty())return text(mark(begin,end),size);
            return row(parts);
        }
    }
    public static Plan layout(String expression,int caret,float fontSize){
        if(expression==null||expression.length()>4000||caret<0||caret>expression.length()||
           !Float.isFinite(fontSize)||fontSize<5||fontSize>80)
            throw new IllegalArgumentException("Invalid MathIO input");
        Parser p=new Parser(expression,MathTemplateTree.parse(expression).snapCaret(caret));
        Node n=p.sequence(0,expression.length(),fontSize,0);
        if(!p.caretWritten){
            Node end=text("│",fontSize);
            n.add(end,n.width,0);n.width+=end.width;
        }
        return new Plan(n);
    }
    /** Natural two-dimensional output without the input insertion caret. */
    public static Plan layoutResult(String expression,float fontSize){
        if(expression==null||expression.length()>4000||!Float.isFinite(fontSize)||fontSize<5||fontSize>80)
            throw new IllegalArgumentException("Invalid symbolic result");
        Parser p=new Parser(expression,-1);
        return new Plan(p.sequence(0,expression.length(),fontSize,0));
    }
}
