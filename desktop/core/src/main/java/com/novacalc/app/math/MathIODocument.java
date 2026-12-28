package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable, hierarchical MathIO document. The AST owns editable template
 * slots; serialization is used for display, persistence and interchange,
 * never to select a competing numeric parser. No Android dependency.
 *
 * The parser recognizes the calculator's native two-dimensional templates,
 * preserves unsupported legacy tokens as exact text leaves, and refuses edits
 * that would break a template's delimiters. Every operation round-trips via
 * node serialization, not direct mutation of a string-backed UI field.
 */
public final class MathIODocument {
    public static final int MAX_SOURCE_UNITS=4000;
    public enum Type { SEQUENCE, TEXT, OPERATOR, GROUP, FUNCTION, TEMPLATE }
    public static final class Node {
        public final Type type;
        public final MathTemplateTree.Kind templateKind;
        public final int start,end;
        public final String[] punctuation;
        public final String literal;
        public final List<Node> children;
        private Node(Type type,MathTemplateTree.Kind kind,int start,int end,
                     String literal,String[] punctuation,List<Node> children){
            this.type=type;this.templateKind=kind;this.start=start;this.end=end;
            this.literal=literal;this.punctuation=punctuation==null?new String[0]:punctuation.clone();
            this.children=Collections.unmodifiableList(new ArrayList<>(children));
        }
        public String serialize(){
            if(type==Type.TEXT||type==Type.OPERATOR)return literal;
            StringBuilder b=new StringBuilder();
            for(int i=0;i<children.size();i++){
                if(type==Type.TEMPLATE||type==Type.GROUP||type==Type.FUNCTION)b.append(punctuation[i]);
                b.append(children.get(i).serialize());
            }
            if(type==Type.TEMPLATE||type==Type.GROUP||type==Type.FUNCTION)b.append(punctuation[children.size()]);
            return b.toString();
        }
        public int depth(){int depth=0;for(Node c:children)depth=Math.max(depth,c.depth()+1);return depth;}
    }
    public static final class Range {
        public final int from,to;
        public Range(int from,int to){if(from<0||to<from)throw new IllegalArgumentException("Invalid range");this.from=from;this.to=to;}
        public boolean empty(){return from==to;}
    }
    public static final class Change {
        public final MathIODocument document;
        public final int cursor;
        private Change(MathIODocument document,int cursor){this.document=document;this.cursor=cursor;}
        public NaturalMathEditor.Edit asEdit(){return new NaturalMathEditor.Edit(document.serialize(),cursor);}
    }
    private final Node root;
    private final String source;
    private final MathTemplateTree templates;
    private MathIODocument(String source,Node root,MathTemplateTree templates){
        this.source=source;this.root=root;this.templates=templates;
        if(!root.serialize().equals(source))throw new IllegalStateException("MathIO document lost source data");
    }
    public static MathIODocument parse(String source){
        MathTemplateTree parsed=MathTemplateTree.parse(source);
        Node root=build(source,0,source.length(),parsed.roots());
        return new MathIODocument(source,root,parsed);
    }
    /** Build both visual templates and their enclosing ordinary groups from
     * the same immutable hierarchy. A function like f(sqrt(x)+1) is now a
     * FUNCTION node containing the ROOT template, not three loose text leaves.
     * Template nodes take priority over the equivalent plain function syntax.
     */
    private static Node build(String text,int begin,int end,List<MathTemplateTree.Template> childTemplates){
        ArrayList<Node> children=new ArrayList<>();int at=begin;
        ArrayList<MathTemplateTree.Template> ordered=new ArrayList<>();
        for(MathTemplateTree.Template t:childTemplates)if(t.start>=begin&&t.end<=end)ordered.add(t);
        ordered.sort((a,b)->Integer.compare(a.start,b.start));
        while(at<end){
            MathTemplateTree.Template chosen=null;
            for(MathTemplateTree.Template t:ordered){
                if(t.start==at){chosen=t;break;}
            }
            if(chosen!=null){
                ArrayList<Node> slots=new ArrayList<>();String[] punctuation=new String[chosen.slots.length+1];
                int prev=chosen.start;
                for(int i=0;i<chosen.slots.length;i++){
                    int[] slot=chosen.slots[i];
                    punctuation[i]=text.substring(prev,slot[0]);
                    slots.add(build(text,slot[0],slot[1],chosen.children));
                    prev=slot[1];
                }
                punctuation[slots.size()]=text.substring(prev,chosen.end);
                children.add(new Node(Type.TEMPLATE,chosen.kind,chosen.start,chosen.end,null,punctuation,slots));
                at=chosen.end;continue;
            }
            int opening=-1;
            if(text.charAt(at)=='(')opening=at;
            else if(Character.isLetter(text.charAt(at))||text.charAt(at)=='_'){
                int nameEnd=at+1;
                while(nameEnd<end&&(Character.isLetterOrDigit(text.charAt(nameEnd))||text.charAt(nameEnd)=='_'))nameEnd++;
                if(nameEnd<end&&text.charAt(nameEnd)=='(')opening=nameEnd;
            }
            if(opening>=0){
                int close=matchingParen(text,opening,end);
                // An unfinished ordinary function or parenthesized group is
                // still an AST node. Its implicit closing parenthesis exists
                // semantically during evaluation, but not in editable source.
                // This avoids serializing/reparsing input like sin(30 at EXE.
                boolean complete=close>=0;
                if(!complete)close=end;
                ArrayList<Node> arguments=new ArrayList<>();ArrayList<String> separators=new ArrayList<>();
                int partStart=opening+1,depth=0;
                separators.add(text.substring(at,partStart));
                for(int j=partStart;j<close;j++){
                    char ch=text.charAt(j);
                    if(ch=='('){depth++;continue;}
                    if(ch==')'&&depth>0){depth--;continue;}
                    if(ch==','&&depth==0){
                        arguments.add(build(text,partStart,j,ordered));
                        separators.add(",");partStart=j+1;
                    }
                }
                arguments.add(build(text,partStart,close,ordered));
                separators.add(complete?")":"");
                children.add(new Node(opening==at?Type.GROUP:Type.FUNCTION,null,at,complete?close+1:close,
                    null,separators.toArray(new String[0]),arguments));
                at=complete?close+1:close;continue;
            }
            int until=at+1;
            while(until<end){
                boolean atTemplate=false;
                for(MathTemplateTree.Template t:ordered)if(t.start==until){atTemplate=true;break;}
                if(atTemplate||text.charAt(until)=='(')break;
                if(Character.isLetter(text.charAt(until))||text.charAt(until)=='_'){
                    int j=until+1;
                    while(j<end&&(Character.isLetterOrDigit(text.charAt(j))||text.charAt(j)=='_'))j++;
                    if(j<end&&text.charAt(j)=='(')break;
                }
                until++;
            }
            appendPlain(text,at,until,children);
            at=until;
        }
        return new Node(Type.SEQUENCE,null,begin,end,null,null,children);
    }
    /** Lexical AST for non-template tokens: variables, operators, ordinary
     * parentheses and arbitrary user-defined function calls are not opaque
     * strings. Unfinished calls remain tree-owned, with a virtual closing
     * bracket only for evaluation and no invented source character.
     */
    /** Preserve the sign in a scientific-notation exponent as part of the
     * number atom, rather than treating it as a subtraction operator. The
     * exponent is allowed to be temporarily incomplete during key entry. */
    private static boolean exponentSign(String text,int at,int begin){
        if(at<=begin+1||!(text.charAt(at)=='+'||text.charAt(at)=='-'))return false;
        if(text.charAt(at-1)!='E'&&text.charAt(at-1)!='e')return false;
        int j=at-2;boolean digits=false;
        while(j>=begin&&(Character.isDigit(text.charAt(j))||text.charAt(j)=='.')){
            if(Character.isDigit(text.charAt(j)))digits=true;
            j--;
        }
        return digits;
    }
    private static void appendPlain(String text,int from,int until,List<Node> out){
        int at=from;
        while(at<until){
            int open=-1;
            if(text.charAt(at)=='(')open=at;
            else if(Character.isLetter(text.charAt(at))||text.charAt(at)=='_'){
                int j=at+1;
                while(j<until&&(Character.isLetterOrDigit(text.charAt(j))||text.charAt(j)=='_'))j++;
                if(j<until&&text.charAt(j)=='(')open=j;
            }
            if(open>=0){
                int close=matchingParen(text,open,until);
                boolean complete=close>=0;
                if(!complete)close=until;
                if(close>open){
                    ArrayList<Node> arguments=new ArrayList<>();
                    ArrayList<String> punctuation=new ArrayList<>();
                    int cursor=open+1,segmentStart=cursor;
                    punctuation.add(text.substring(at,cursor));
                    int depth=0;
                    for(;cursor<close;cursor++){
                        if(text.charAt(cursor)=='('){depth++;continue;}
                        if(text.charAt(cursor)==')'&&depth>0){depth--;continue;}
                        if(text.charAt(cursor)==','&&depth==0){
                            arguments.add(build(text,segmentStart,cursor,Collections.emptyList()));
                            punctuation.add(",");segmentStart=cursor+1;
                        }
                    }
                    arguments.add(build(text,segmentStart,close,Collections.emptyList()));
                    punctuation.add(complete?")":"");
                    out.add(new Node(open==at?Type.GROUP:Type.FUNCTION,null,at,complete?close+1:close,
                        null,punctuation.toArray(new String[0]),arguments));
                    at=complete?close+1:close;continue;
                }
            }
            char ch=text.charAt(at);
            if("+-−×÷*/^=:%;!ʳᵍ".indexOf(ch)>=0&&!exponentSign(text,at,from)){
                out.add(new Node(Type.OPERATOR,null,at,at+1,String.valueOf(ch),null,Collections.emptyList()));
                at++;continue;
            }
            int end=at+1;
            while(end<until){
                char next=text.charAt(end);
                if(next=='('||("+-−×÷*/^=:%;!ʳᵍ".indexOf(next)>=0&&!exponentSign(text,end,from)))break;
                end++;
            }
            out.add(new Node(Type.TEXT,null,at,end,text.substring(at,end),null,Collections.emptyList()));
            at=end;
        }
    }
    private static int matchingParen(String text,int at,int bound){
        int depth=0;
        for(int i=at;i<bound;i++){
            if(text.charAt(i)=='(')depth++;
            else if(text.charAt(i)==')'&&--depth==0)return i;
        }
        return -1;
    }
    public Node root(){return root;}
    public String serialize(){return root.serialize();}
    String sourceText(){return source;}
    public int depth(){return root.depth();}
    public int length(){return source.length();}
    public int snap(int at){return templates.snapCaret(at);}
    /** Natural-input navigation over the retained AST. Template boundaries are
     * resolved from this document's already-built structure rather than
     * reparsing a mutable expression for every arrow press. Navigation does
     * not mutate the document or create an undo state.
     *
     * A vertical key not associated with a stacked template leaves the caret
     * unchanged; MainActivity can then browse calculation history.
     */
    public int navigate(int caret,String direction){
        if(caret<0||caret>source.length())throw new IllegalArgumentException("Invalid MathIO caret");
        if(!direction.equals("LEFT")&&!direction.equals("RIGHT")&&
           !direction.equals("UP")&&!direction.equals("DOWN"))
            throw new IllegalArgumentException("Invalid MathIO direction");
        int moved=templates.navigate(caret,direction);
        if(moved!=caret)return snap(moved);
        if(direction.equals("UP")||direction.equals("DOWN"))return caret;
        boolean right=direction.equals("RIGHT");
        // Innermost grouped or function argument owns its separators. This
        // rule covers nested ordinary calls, not just display templates.
        Node owner=null;
        for(Node node:allNodes()){
            if(node.type!=Type.GROUP&&node.type!=Type.FUNCTION&&node.type!=Type.TEMPLATE)
                continue;
            if(node.children.isEmpty())continue;
            if(caret<node.start||caret>node.end)continue;
            if(owner==null||node.end-node.start<owner.end-owner.start)owner=node;
        }
        if(owner!=null){
            if(right){
                if(caret==owner.start)return snap(owner.children.get(0).start);
                for(int i=0;i<owner.children.size();i++){
                    Node slot=owner.children.get(i);
                    if(caret==slot.end)
                        return snap(i+1<owner.children.size()?owner.children.get(i+1).start:owner.end);
                }
            }else{
                if(caret==owner.end)return snap(owner.children.get(owner.children.size()-1).end);
                for(int i=0;i<owner.children.size();i++){
                    Node slot=owner.children.get(i);
                    if(caret==slot.start)
                        return snap(i==0?owner.start:owner.children.get(i-1).end);
                }
            }
        }
        return snap(right?Math.min(source.length(),caret+1):Math.max(0,caret-1));
    }
    /** Jump out of a mixed-number, integral or summation template, based on
     * this retained document's bounds rather than reparsing display text. */
    public int jumpOutside(int caret,boolean right){return templates.jumpOutside(caret,right);}

    /** Exit the current closing MathIO field without altering the AST.
     * Prefer the innermost matching template so nested closures are stable. */
    /** DEL at the beginning of a protected field must be a no-op, not
     * silently remove the enclosing fraction or radical. */
    /** Physical LEFT/DEL traversal from an empty right-hand field revisits
     * the preceding editable field without touching punctuation. */
    /** A completely empty nested function/template is removed as one AST
     * node. This is deliberately tested before field-boundary traversal. */
    public Change deleteEmptyTemplateAt(int caret){
        for(MathTemplateTree.Template template:templates.templates())
            if(template.empty(source)&&template.slotAt(caret)>=0)
                return replace(new Range(template.start,template.end),"");
        return null;
    }
    public int previousSlotEnd(int caret){
        int previous=-1;
        for(MathTemplateTree.Template template:templates.templates())
            for(int i=1;i<template.slots.length;i++)
                if(caret==template.slots[i][0])
                    previous=Math.max(previous,template.slots[i-1][1]);
        return previous;
    }
    public boolean isSlotStart(int caret){
        for(MathTemplateTree.Template template:templates.templates())
            for(int[] slot:template.slots)
                if(caret==slot[0])return true;
        return false;
    }
    /** Close an incomplete ordinary function or group by changing its own
     * AST punctuation, not inserting a literal ')' into an argument leaf.
     * Nested groups are closed innermost first; editing afterward appends
     * outside the now-closed group. This is a calculator-key operation.
     */
    public Change closeIncompleteGroup(int caret){
        Node chosen=null;
        for(Node node:allNodes()){
            if((node.type!=Type.GROUP&&node.type!=Type.FUNCTION)||node.children.isEmpty()||
                node.punctuation.length==0||
                !node.punctuation[node.punctuation.length-1].isEmpty())continue;
            if(node.children.get(node.children.size()-1).end!=caret)continue;
            if(chosen==null||node.end-node.start<chosen.end-chosen.start)chosen=node;
        }
        if(chosen==null)return null;
        Node edited=reindex(closeGroup(root,chosen),0);
        String next=edited.serialize();
        if(next.length()>MAX_SOURCE_UNITS)
            throw new IllegalArgumentException("MathIO input exceeds "+MAX_SOURCE_UNITS+" source units");
        MathIODocument result=new MathIODocument(next,edited,MathTemplateTree.parse(next));
        return new Change(result,result.snap(Math.min(next.length(),caret+1)));
    }
    private static Node closeGroup(Node node,Node target){
        if(node==target){
            String[] punctuation=node.punctuation.clone();
            punctuation[punctuation.length-1]=")";
            return new Node(node.type,node.templateKind,node.start,node.end,node.literal,
                punctuation,node.children);
        }
        if(node.children.isEmpty())return node;
        ArrayList<Node> children=new ArrayList<>();
        for(Node child:node.children)children.add(closeGroup(child,target));
        return cloneWithChildren(node,children);
    }
    public int templateExit(int caret){
        MathTemplateTree.Template winner=null;
        for(MathTemplateTree.Template t:templates.templates()){
            if(t.slots.length==0)continue;
            int[] last=t.slots[t.slots.length-1];
            if(caret==last[1]&&(winner==null||t.end-t.start<winner.end-winner.start))winner=t;
        }
        return winner==null?-1:winner.end;
    }

    /**
     * Promote a drag selection that crosses a protected bar, comma, function
     * header or delimiter to a whole-template selection. Repeat since a
     * widened child may also intersect its parent header.
     */
    public Range safeRange(int from,int to){
        if(from<0||to<from||to>source.length())throw new IllegalArgumentException("Invalid MathIO range");
        if(from==to){int caret=snap(from);return new Range(caret,caret);}
        boolean changed;
        do{
            changed=false;
            for(MathTemplateTree.Template t:templates.templates()){
                if(from>=t.end||to<=t.start)continue;
                boolean whole=from<=t.start&&to>=t.end;
                boolean inOneSlot=false;
                for(int[] slot:t.slots)if(from>=slot[0]&&to<=slot[1]){inOneSlot=true;break;}
                if(!whole&&!inOneSlot){
                    int nextFrom=Math.min(from,t.start),nextTo=Math.max(to,t.end);
                    if(from!=nextFrom||to!=nextTo){from=nextFrom;to=nextTo;changed=true;}
                }
            }
            // Ordinary grouped expressions and user-defined functions own
            // their parentheses and commas too, even when the graphical
            // MathIO template parser does not have a special glyph for them.
            for(Node n:allNodes()){
                if(n.type!=Type.GROUP&&n.type!=Type.FUNCTION)continue;
                if(from>=n.end||to<=n.start)continue;
                boolean whole=from<=n.start&&to>=n.end;
                boolean oneSlot=false;
                for(Node child:n.children)if(from>=child.start&&to<=child.end){oneSlot=true;break;}
                if(!whole&&!oneSlot){
                    int a=Math.min(from,n.start),b=Math.max(to,n.end);
                    if(a!=from||b!=to){from=a;to=b;changed=true;}
                }
            }
        }while(changed);
        return new Range(from,to);
    }
    private List<Node> allNodes(){
        ArrayList<Node> result=new ArrayList<>();
        collect(root,result);return result;
    }
    private static void collect(Node n,List<Node> result){
        result.add(n);for(Node child:n.children)collect(child,result);
    }
    /** Scientific EXP notation is one numeric atom for both selection and
     * INS capture. In particular, the minus of 1E-3 is not a subtraction
     * operator and must not split a fraction/root argument into just 3. */
    private static Range scientificNumber(Node n,int sourcePosition){
        if(n.type!=Type.TEXT||sourcePosition<n.start||sourcePosition>n.end)return null;
        java.util.regex.Matcher matcher=java.util.regex.Pattern.compile(
            "(?i)(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)E[+-]?[0-9]+"
        ).matcher(n.literal);
        while(matcher.find()){
            int start=n.start+matcher.start(),end=n.start+matcher.end();
            if(sourcePosition>=start&&sourcePosition<=end&&
               (matcher.start()==0||!isAtomCharacter(n.literal.charAt(matcher.start()-1))))
                return new Range(start,end);
        }
        return null;
    }
    /** Select a meaningful visual atom at a screen position for long-press. */
    public Range selectAtom(int position){
        if(position<0||position>source.length())throw new IllegalArgumentException("Invalid MathIO caret");
        int caret=snap(position);
        if(source.isEmpty())return new Range(0,0);
        int index=caret==source.length()?caret-1:caret;
        for(Node n:allNodes()){
            Range scientific=scientificNumber(n,caret);
            if(scientific!=null)return safeRange(scientific.from,scientific.to);
        }
        if(index>=0&&index<source.length()&&isAtomCharacter(source.charAt(index))){
            int a=index,b=index+1;
            while(a>0&&isAtomCharacter(source.charAt(a-1)))a--;
            while(b<source.length()&&isAtomCharacter(source.charAt(b)))b++;
            return safeRange(a,b);
        }
        MathTemplateTree.Template innermost=templates.innermost(caret);
        if(innermost!=null)return new Range(innermost.start,innermost.end);
        if(index>=0)return safeRange(index,index+1);
        return new Range(0,0);
    }
    private static boolean isAtomCharacter(char ch){return Character.isLetterOrDigit(ch)||ch=='.'||ch=='π'||ch=='_';}
    /**
     * Immutable structural splice. A slot, group or function is rebuilt by
     * replacing its child nodes, never by editing its serialized punctuation.
     * Source offsets are recomputed from the new tree after the transaction.
     * Serialization remains a boundary adapter for legacy consumers only.
     */
    public Change replace(Range selection,String replacement){
        if(selection==null||replacement==null)throw new IllegalArgumentException("Invalid replacement");
        Range safe=safeRange(selection.from,selection.to);
        if(source.length()-(safe.to-safe.from)+replacement.length()>MAX_SOURCE_UNITS)
            throw new IllegalArgumentException("MathIO input exceeds "+MAX_SOURCE_UNITS+" source units");
        List<Node> replacementNodes=parse(replacement).root.children;
        Change result=replaceNodes(safe,replacementNodes);
        // An ordinary parenthesis is not an independent editable function
        // template. Inserting it before an existing suffix can change which
        // expressions belong to the group. Rebuild ordinary lexical ownership
        // from the resulting source, otherwise the visible text says (2+3
        // while the retained tree still thinks it contains empty () plus 2+3.
        // Owned MathIO templates continue to use the structural splice above.
        if("(".equals(replacement)||")".equals(replacement)){
            MathIODocument regrouped=parse(result.document.serialize());
            return new Change(regrouped,regrouped.snap(result.cursor));
        }
        return result;
    }
    /** Edit a document by splicing existing AST nodes, never parsing the
     * original input or modifying a serialized representation. Used by
     * MathIO session transactions and structural wrapping. */
    private Change replaceNodes(Range selection,List<Node> replacementNodes){
        Range safe=safeRange(selection.from,selection.to);
        Node edited=splice(root,safe.from,safe.to,replacementNodes);
        // Key-by-key typing creates separate leaf nodes. Coalesce neighboring
        // text fragments before evaluation so 3 then 0 means 30, not 3×0.
        Node indexed=reindex(normalizeSequences(edited),0);
        String next=indexed.serialize();
        // All edits, including wrapping, fractions, powers and INS, must
        // obey the same limit. Failure happens before committing history.
        if(next.length()>MAX_SOURCE_UNITS)
            throw new IllegalArgumentException("MathIO input exceeds "+MAX_SOURCE_UNITS+" source units");
        // Template cursor/navigation metadata is derived from the finished AST,
        // but does not own any part of the edit itself.
        MathIODocument result=new MathIODocument(next,indexed,MathTemplateTree.parse(next));
        int insertedLength=0;
        for(Node node:replacementNodes)insertedLength+=node.serialize().length();
        return new Change(result,result.snap(Math.min(next.length(),safe.from+insertedLength)));
    }
    private static Node cloneWithChildren(Node n,List<Node> children){
        return new Node(n.type,n.templateKind,n.start,n.end,n.literal,n.punctuation,children);
    }
    private static Node fragment(Node n,int from,int to){
        if(n.type!=Type.TEXT&&n.type!=Type.OPERATOR)
            throw new IllegalArgumentException("Cannot split a MathIO template");
        String value=n.literal.substring(from-n.start,to-n.start);
        return new Node(n.type,null,from,to,value,null,Collections.emptyList());
    }
    private static Node splice(Node node,int from,int to,List<Node> inserted){
        if(node.type!=Type.SEQUENCE){
            if(node.type==Type.TEXT||node.type==Type.OPERATOR){
                List<Node> pieces=new ArrayList<>();
                if(node.start<from)pieces.add(fragment(node,node.start,from));
                pieces.addAll(inserted);
                if(node.end>to)pieces.add(fragment(node,to,node.end));
                return new Node(Type.SEQUENCE,null,node.start,node.end,null,null,pieces);
            }
            // Unknown / user-entered functions are allowed to have their
            // names edited. Demote just that lexical invocation to a leaf
            // if the caret is in its (non-template) prefix.
            if(node.type==Type.FUNCTION&&from==to&&from>node.start&&
                    from<node.start+node.punctuation[0].length()){
                Node raw=new Node(Type.TEXT,null,node.start,node.end,node.serialize(),null,
                                  Collections.emptyList());
                return splice(raw,from,to,inserted);
            }
            ArrayList<Node> children=new ArrayList<>(node.children);
            for(int i=0;i<children.size();i++){
                Node child=children.get(i);
                if(from>=child.start&&to<=child.end){
                    children.set(i,splice(child,from,to,inserted));
                    return cloneWithChildren(node,children);
                }
            }
            throw new IllegalArgumentException("Selection crosses MathIO template syntax: node="+node.serialize()+" "+node.start+":"+node.end+" range="+from+":"+to);
        }
        // When a caret or range lies inside a nested template, mutate that
        // template's actual slot. Do not replace the template's header text.
        for(int i=0;i<node.children.size();i++){
            Node child=node.children.get(i);
            boolean inside=from>=child.start&&to<=child.end;
            // An incomplete ordinary group ends exactly at its editable child.
            // At that shared offset, the next typed character belongs INSIDE
            // the group, not after it. Closed groups still append outside.
            boolean openGroup=(from==to&&from==child.end&&
                (child.type==Type.GROUP||child.type==Type.FUNCTION)&&
                child.punctuation.length>0&&
                child.punctuation[child.punctuation.length-1].isEmpty());
            boolean interior=(from>child.start&&to<child.end)||child.start==child.end||openGroup;
            if(inside&&interior){
                List<Node> children=new ArrayList<>(node.children);
                Node edited=splice(child,from,to,inserted);
                if(edited.type==Type.SEQUENCE&&child.type!=Type.SEQUENCE){
                    children.remove(i);children.addAll(i,edited.children);
                }else children.set(i,edited);
                return cloneWithChildren(node,children);
            }
        }
        ArrayList<Node> out=new ArrayList<>();boolean placed=false;
        for(Node child:node.children){
            if(child.end<=from){out.add(child);continue;}
            if(child.start>=to){
                if(!placed){out.addAll(inserted);placed=true;}
                out.add(child);continue;
            }
            if(child.start<from)out.add(fragment(child,child.start,from));
            if(!placed){out.addAll(inserted);placed=true;}
            if(child.end>to)out.add(fragment(child,to,child.end));
        }
        if(!placed)out.addAll(inserted);
        return cloneWithChildren(node,out);
    }
    private static Node normalizeSequences(Node node){
        if(node.type==Type.TEXT||node.type==Type.OPERATOR)return node;
        ArrayList<Node> normalized=new ArrayList<>();
        for(Node child:node.children){
            Node next=normalizeSequences(child);
            if(node.type==Type.SEQUENCE&&next.type==Type.SEQUENCE){
                for(Node nested:next.children)appendNormalized(normalized,nested);
            }else if(node.type==Type.SEQUENCE)appendNormalized(normalized,next);
            else normalized.add(next);
        }
        // A streamed comma is a separator owned by the surrounding ordinary
        // function, not a character in the numeric child. Preserve nested
        // nodes while splitting only top-level leaf commas. This makes
        // ranint(1,6), Pol/Rec and all other multi-argument calls identical
        // whether entered one key at a time or loaded from existing text.
        if(node.type==Type.FUNCTION||node.type==Type.GROUP){
            ArrayList<Node> arguments=new ArrayList<>();
            ArrayList<String> punctuation=new ArrayList<>();
            punctuation.add(node.punctuation[0]);
            for(int k=0;k<normalized.size();k++){
                Node arg=normalized.get(k);
                ArrayList<Node> part=new ArrayList<>();
                for(Node child:arg.children){
                    String value=child.literal;
                    if((child.type==Type.TEXT||child.type==Type.OPERATOR)&&value!=null&&value.indexOf(',')>=0){
                        int from=0;
                        for(int j=0;j<value.length();j++)if(value.charAt(j)==','){
                            if(j>from)part.add(new Node(child.type,null,child.start+from,child.start+j,value.substring(from,j),null,Collections.emptyList()));
                            arguments.add(cloneWithChildren(arg,part));punctuation.add(",");
                            part=new ArrayList<>();from=j+1;
                        }
                        if(from<value.length())part.add(new Node(child.type,null,child.start+from,child.end,value.substring(from),null,Collections.emptyList()));
                    }else part.add(child);
                }
                arguments.add(cloneWithChildren(arg,part));
                punctuation.add(node.punctuation[k+1]);
            }
            return new Node(node.type,node.templateKind,node.start,node.end,node.literal,punctuation.toArray(new String[0]),arguments);
        }
        return cloneWithChildren(node,normalized);
    }
    private static void appendNormalized(List<Node> nodes,Node next){
        // EXP key input is streamed as 1, E, -, 3. Join the exponent sign
        // into the numeric leaf even before the final digit is entered.
        if(!nodes.isEmpty()&&next.type==Type.OPERATOR&&
           ("-".equals(next.literal)||"+".equals(next.literal))){
            Node previous=nodes.get(nodes.size()-1);
            if(previous.type==Type.TEXT&&
               exponentSign(previous.literal+next.literal,
                            previous.literal.length(),0)){
                nodes.remove(nodes.size()-1);
                nodes.add(new Node(Type.TEXT,null,previous.start,next.end,
                    previous.literal+next.literal,null,Collections.emptyList()));
                return;
            }
        }
        if(!nodes.isEmpty()&&next.type==Type.TEXT&&nodes.get(nodes.size()-1).type==Type.TEXT){
            Node previous=nodes.remove(nodes.size()-1);
            nodes.add(new Node(Type.TEXT,null,previous.start,next.end,
                previous.literal+next.literal,null,Collections.emptyList()));
        }else nodes.add(next);
    }
    private static Node reindex(Node node,int start){
        if(node.type==Type.TEXT||node.type==Type.OPERATOR)
            return new Node(node.type,node.templateKind,start,start+node.literal.length(),
                            node.literal,node.punctuation,Collections.emptyList());
        int at=start;
        List<Node> children=new ArrayList<>();
        for(int i=0;i<node.children.size();i++){
            if(node.type!=Type.SEQUENCE)at+=node.punctuation[i].length();
            Node child=reindex(node.children.get(i),at);
            children.add(child);at=child.end;
        }
        if(node.type!=Type.SEQUENCE)at+=node.punctuation[node.children.size()].length();
        return new Node(node.type,node.templateKind,start,at,node.literal,node.punctuation,children);
    }
    /** Obtain fully owned nodes from a selection. A template may be moved
     * intact or children of a sequence may be moved, but punctuation cannot
     * be split. This works on node identity, not a reconstructed string. */
    private static List<Node> selectedNodes(Node node,int from,int to){
        if(from==to)return Collections.emptyList();
        if(node.type!=Type.SEQUENCE){
            if(from==node.start&&to==node.end)return Collections.singletonList(node);
            if(node.type==Type.TEXT||node.type==Type.OPERATOR)
                return Collections.singletonList(fragment(node,from,to));
            for(Node child:node.children)
                if(from>=child.start&&to<=child.end)return selectedNodes(child,from,to);
            throw new IllegalArgumentException("Selection splits a protected MathIO node");
        }
        for(Node child:node.children){
            if(from>=child.start&&to<=child.end)return selectedNodes(child,from,to);
        }
        ArrayList<Node> out=new ArrayList<>();
        for(Node child:node.children){
            if(child.end<=from||child.start>=to)continue;
            int a=Math.max(from,child.start),b=Math.min(to,child.end);
            if(a==child.start&&b==child.end)out.add(child);
            else if(child.type==Type.TEXT||child.type==Type.OPERATOR)out.add(fragment(child,a,b));
            else throw new IllegalArgumentException("Selection splits a protected MathIO node");
        }
        return out;
    }
    /** Insert a calculator template as owned AST nodes. The token grammar
     * never has to parse a string such as "intg(,,)" to construct the slots;
     * serialization is only used by the display and compatibility boundary.
     * The final source-length guard runs transactionally before history commits.
     */
    public Change insertOwnedTemplate(Range selection,MathTemplateTree.Kind kind,int powerExponent){
        if(selection==null||kind==null)throw new IllegalArgumentException("Invalid MathIO template");
        Range safe=safeRange(selection.from,selection.to);
        ArrayList<Node> inserted=new ArrayList<>();
        ArrayList<Node> slots=new ArrayList<>();
        String[] punctuation;int offset;
        switch(kind){
            case POWER:
                if(powerExponent==-2){ // stand-alone box base and exponent
                    slots.add(emptySlot());slots.add(emptySlot());
                    punctuation=new String[]{"(",")^(",")"};offset=1;
                }else{
                    slots.add(powerExponent<0?emptySlot():textSlot(Integer.toString(powerExponent)));
                    punctuation=new String[]{"^(",")"};offset=powerExponent<0?2:4;
                }
                break;
            case INTEGRAL:
                slots.add(emptySlot());slots.add(emptySlot());slots.add(emptySlot());
                punctuation=new String[]{"intg(",",",",",")"};offset=5;break;
            case DERIVATIVE:
                slots.add(emptySlot());slots.add(emptySlot());
                punctuation=new String[]{"diff(",",",")"};offset=5;break;
            case SUMMATION:
                slots.add(emptySlot());slots.add(emptySlot());slots.add(emptySlot());
                punctuation=new String[]{"sigma(",",",",",")"};offset=6;break;
            default:throw new IllegalArgumentException("Unsupported native AST template: "+kind);
        }
        Node template=new Node(Type.TEMPLATE,kind,safe.from,safe.to,null,punctuation,slots);
        inserted.add(template);
        Change changed=replaceNodes(safe,inserted);
        return new Change(changed.document,changed.document.snap(safe.from+offset));
    }
    private static Node emptySlot(){return new Node(Type.SEQUENCE,null,0,0,null,null,Collections.emptyList());}
    private static Node textSlot(String value){
        Node leaf=new Node(Type.TEXT,null,0,value.length(),value,null,Collections.emptyList());
        return new Node(Type.SEQUENCE,null,0,value.length(),null,null,Collections.singletonList(leaf));
    }
    /** 10^(□) is two owned nodes (numeric base and power template). */
    public Change insertTenPower(Range selection){
        Range safe=safeRange(selection.from,selection.to);
        Node base=new Node(Type.TEXT,null,0,2,"10",null,Collections.emptyList());
        Node exponent=new Node(Type.TEMPLATE,MathTemplateTree.Kind.POWER,0,0,null,
            new String[]{"^(",")"},Collections.singletonList(emptySlot()));
        Change changed=replaceNodes(safe,java.util.Arrays.asList(base,exponent));
        return new Change(changed.document,changed.document.snap(safe.from+4));
    }
    /** Direct AST fraction construction. The selected nodes become the
     * numerator; the empty denominator is a separate child slot. */
    public Change fraction(Range selection){
        Range safe=safeRange(selection.from,selection.to);
        List<Node> numerator=selectedNodes(root,safe.from,safe.to);
        int length=0;for(Node part:numerator)length+=part.serialize().length();
        Node first=new Node(Type.SEQUENCE,null,safe.from,safe.to,null,null,numerator);
        Node second=new Node(Type.SEQUENCE,null,safe.to,safe.to,null,null,Collections.emptyList());
        Node fraction=new Node(Type.TEMPLATE,MathTemplateTree.Kind.FRACTION,
            safe.from,safe.to,null,new String[]{"(",")/(",")"},java.util.Arrays.asList(first,second));
        Change changed=replaceNodes(safe,Collections.singletonList(fraction));
        int inside=length==0?safe.from+1:safe.from+length+4;
        return new Change(changed.document,changed.document.snap(inside));
    }
    /** Wrap a visual selection using owned AST nodes, including empty native
     * template slots. Unlike a string substitution this preserves nested
     * function and radical child structure through the entire transaction. */
    public Change wrapTemplate(Range selection,MathTemplateTree.Kind kind){
        if(selection==null||kind==null)throw new IllegalArgumentException("Invalid MathIO template");
        if(kind==MathTemplateTree.Kind.FRACTION)return fraction(selection);
        Range safe=safeRange(selection.from,selection.to);
        List<Node> selected=selectedNodes(root,safe.from,safe.to);
        Node content=new Node(Type.SEQUENCE,null,safe.from,safe.to,null,null,selected);
        Node empty=new Node(Type.SEQUENCE,null,safe.from,safe.from,null,null,Collections.emptyList());
        Node wrapper;
        int target=-1;
        switch(kind){
            case ROOT:
                wrapper=new Node(Type.TEMPLATE,kind,safe.from,safe.to,null,
                    new String[]{"sqrt(",")"},Collections.singletonList(content));
                if(safe.empty())target=safe.from+5;
                break;
            case CUBE_ROOT:
                wrapper=new Node(Type.TEMPLATE,kind,safe.from,safe.to,null,
                    new String[]{"cbrt(",")"},Collections.singletonList(content));
                if(safe.empty())target=safe.from+5;
                break;
            case ABSOLUTE:
                wrapper=new Node(Type.TEMPLATE,kind,safe.from,safe.to,null,
                    new String[]{"abs(",")"},Collections.singletonList(content));
                if(safe.empty())target=safe.from+4;
                break;
            case POWER:
                wrapper=new Node(Type.TEMPLATE,kind,safe.from,safe.to,null,
                    new String[]{"(",")^(",")"},java.util.Arrays.asList(content,empty));
                target=safe.from+selectedLength(selected)+4;
                break;
            case LOG_BASE:
                wrapper=new Node(Type.TEMPLATE,kind,safe.from,safe.to,null,
                    new String[]{"logab(",",",")"},java.util.Arrays.asList(empty,content));
                target=safe.from+6;
                break;
            case INDEXED_ROOT:
                wrapper=new Node(Type.TEMPLATE,kind,safe.from,safe.to,null,
                    new String[]{"nroot(",",",")"},java.util.Arrays.asList(empty,content));
                target=safe.from+6;
                break;
            default:throw new IllegalArgumentException("Unsupported structural wrapper: "+kind);
        }
        Change change=replaceNodes(safe,Collections.singletonList(wrapper));
        return target<0?change:new Change(change.document,change.document.snap(target));
    }
    private static int selectedLength(List<Node> nodes){
        int total=0;for(Node n:nodes)total+=n.serialize().length();return total;
    }
    /** Capture the preceding atom entirely from the existing syntax tree.
     * A closed fraction, function, or ordinary group is one atom even when it
     * contains nested parentheses. No substring or full-document parser is
     * involved in deciding what should be wrapped by INS or a fraction key.
     */
    public Range previousAtom(int position){
        if(position<0||position>source.length())throw new IllegalArgumentException("Invalid caret");
        if(position==0)return new Range(0,0);
        // Prefer the complete outermost structural atom ending at the caret.
        Node structural=null;
        for(Node n:allNodes()){
            if(n.end!=position||n.start>=position)continue;
            if(n.type!=Type.TEMPLATE&&n.type!=Type.GROUP&&n.type!=Type.FUNCTION)continue;
            if(structural==null||n.start<structural.start)structural=n;
        }
        if(structural!=null)return new Range(structural.start,structural.end);
        for(Node n:allNodes()){
            Range scientific=scientificNumber(n,position);
            if(scientific!=null&&scientific.to==position)return scientific;
        }
        // For a text leaf, only select the trailing identifier/number run.
        // Leaf-level scanning is lexical, not navigation through serialized
        // template punctuation.
        for(Node n:allNodes()){
            if(n.type!=Type.TEXT||position<=n.start||position>n.end)continue;
            int local=position-n.start;
            if(!isAtomCharacter(n.literal.charAt(local-1)))break;
            int begin=local-1;
            while(begin>0&&isAtomCharacter(n.literal.charAt(begin-1)))begin--;
            return new Range(n.start+begin,position);
        }
        return new Range(position,position);
    }
    /** Original physical MathI INS applies the function to the visual
     * argument on the right. A fraction's numerator-end caret reached by
     * the manual two-left sequence denotes the complete stacked fraction. */
    public Range nextAtom(int position){
        if(position<0||position>source.length())throw new IllegalArgumentException("Invalid caret");
        if(position==source.length())return new Range(position,position);
        Node structural=null;
        for(Node n:allNodes()){
            if(n.type!=Type.TEMPLATE&&n.type!=Type.GROUP&&n.type!=Type.FUNCTION)continue;
            boolean fractionEdge=n.type==Type.TEMPLATE&&n.templateKind==MathTemplateTree.Kind.FRACTION
                &&!n.children.isEmpty()&&n.children.get(0).end==position;
            if(n.start!=position&&!fractionEdge)continue;
            if(structural==null||n.end-n.start>structural.end-structural.start)structural=n;
        }
        if(structural!=null)return new Range(structural.start,structural.end);
        for(Node n:allNodes()){
            Range scientific=scientificNumber(n,position);
            if(scientific!=null&&scientific.from==position)return scientific;
        }
        for(Node n:allNodes()){
            if(n.type!=Type.TEXT||position<n.start||position>=n.end)continue;
            int local=position-n.start;
            if(!isAtomCharacter(n.literal.charAt(local))&&!EsScientificToken.isConstant(n.literal.charAt(local))&&!EsScientificToken.contains(String.valueOf(n.literal.charAt(local))))break;
            int end=local+1;
            while(end<n.literal.length()&&isAtomCharacter(n.literal.charAt(end)))end++;
            return new Range(position,n.start+end);
        }
        return new Range(position,position);
    }
    /** Wrap selected AST nodes in a function node without serializing and
     * re-parsing the selected expression. The existing child objects survive
     * the edit and are only reindexed on transaction commit. */
    public Change wrap(Range selection,String function){
        if(function==null||!function.matches("[a-zA-Z][a-zA-Z0-9]*"))
            throw new IllegalArgumentException("Invalid wrapper");
        Range safe=safeRange(selection.from,selection.to);
        List<Node> nodes=selectedNodes(root,safe.from,safe.to);
        Node argument=new Node(Type.SEQUENCE,null,safe.from,safe.to,null,null,nodes);
        Node wrapper=new Node(Type.FUNCTION,null,safe.from,safe.to,null,
            new String[]{function+"(",")"},Collections.singletonList(argument));
        Change changed=replaceNodes(safe,Collections.singletonList(wrapper));
        if(safe.empty())return new Change(changed.document,
            changed.document.snap(safe.from+function.length()+1));
        return changed;
    }
}
