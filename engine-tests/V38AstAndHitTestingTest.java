import com.novacalc.app.math.*;
import java.util.*;

/** Independent MathIO AST, structural selection and 2D LCD hit-testing. */
public final class V38AstAndHitTestingTest {
    private static int assertions;
    private static void check(boolean pass,String reason){assertions++;if(!pass)throw new AssertionError(reason);}
    private static void eq(Object expected,Object actual,String reason){check(Objects.equals(expected,actual),reason+" expected="+expected+" actual="+actual);}
    private static void reject(Runnable action,String reason){
        boolean threw=false;try{action.run();}catch(IllegalArgumentException expected){threw=true;}
        check(threw,reason);
    }
    static void run(){
        String[] corpus={"", "2+3", "sqrt((1)/(2))", "(3)/(2)+sin(30)",
            "intg((2)/(3),0,1)", "mixed(3,1,2)", "logab(2,nroot(3,8))",
            "(sqrt(2))^(3)","diff(sqrt(x),2)","sigma(x,1,10)",
            "abs(-4)","sin(cos((1)/(2)))", "()^()", "2^(3)",
            "sqrt(sin())", "1+sqrt((7)/(6))+2", "1234567890".repeat(180)};
        for(String input:corpus){
            MathIODocument doc=MathIODocument.parse(input);
            eq(input,doc.serialize(),"AST source round-trip");
            check(doc.root().type==MathIODocument.Type.SEQUENCE,"AST root is sequence");
            check(doc.depth()>=0&&doc.depth()<80,"AST depth finite");
            for(int i=0;i<=input.length();i+=Math.max(1,input.length()/45)){
                int caret=doc.snap(i);
                check(caret>=0&&caret<=doc.length(),"snapped caret in bounds");
                MathIODocument.Range zero=doc.safeRange(i,i);
                eq(caret,zero.from,"empty selection follows logical caret");
            }
        }
        MathIODocument deep=MathIODocument.parse("1+sqrt((12)/(345))+2");
        check(deep.depth()>=4,"fractions and roots are genuinely nested AST nodes");
        MathIODocument.Range num=deep.safeRange(8,10);
        eq("1+sqrt((7)/(345))+2",deep.replace(num,"7").document.serialize(),"nested numerator replacement");
        eq("1+sqrt((sin(12))/(345))+2",deep.wrap(num,"sin").document.serialize(),"nested argument wrapping");
        MathIODocument.Range cross=deep.safeRange(10,14);
        check(cross.from<=7&&cross.to>=17,"crossed fraction syntax promoted to complete template");
        String removed=deep.replace(cross,"").document.serialize();
        eq("1+sqrt()+2",removed,"delete whole selected fraction without cutting syntax");
        MathIODocument.Range word=deep.selectAtom(9);
        eq("12",deep.serialize().substring(word.from,word.to),"visual atom selects number");
        MathIODocument grouped=MathIODocument.parse("(1+2)+f(3,4)");
        eq("(1+2)+f(3,4)",grouped.serialize(),"ordinary grouping and user functions round-trip");
        check(grouped.root().children.stream().anyMatch(n->n.type==MathIODocument.Type.GROUP),"group is an AST node");
        check(grouped.root().children.stream().anyMatch(n->n.type==MathIODocument.Type.FUNCTION),"user call is an AST node");
        MathIODocument.Range groupSplit=grouped.safeRange(0,2);
        eq(0,groupSplit.from,"partial group selected from opening delimiter");
        eq(5,groupSplit.to,"partial group expands to closing delimiter");
        eq("5+f(3,4)",grouped.replace(groupSplit,"5").document.serialize(),"group can be replaced atomically");
        MathIODocument.Range callSplit=grouped.safeRange(7,9);
        check(callSplit.from<=6&&callSplit.to>=12,"function header cannot be split by selection");
        MathIODocument fromTable=MathIODocument.parse("(1)/(2)+2^(3)+logab(2,8)");
        check(fromTable.root().children.size()>=3,"multiple templates are separate AST children");
        MathIODocument.Change change=fromTable.replace(new MathIODocument.Range(0,7),"sqrt(9)");
        eq("sqrt(9)+2^(3)+logab(2,8)",change.document.serialize(),"independent template replacement");
        check(change.document.depth()>=2,"replacement remains an AST");
        reject(()->deep.replace(new MathIODocument.Range(0,2),"x".repeat(4001)),"input-size bound");
        reject(()->deep.safeRange(-1,3),"negative selection rejected");
        reject(()->deep.safeRange(30,31),"out-of-bounds selection rejected");
        for(String source:new String[]{"(12)/(345)","logab(2,8)","sqrt((2)/(3))", "1+2^(3)","mixed(3,1,2)"}){
            for(int caret=0;caret<=source.length();caret++){
                NaturalMathLayout.Plan plan=NaturalMathLayout.layout(source,caret,22);
                check(plan.containsCaret(),"caret always rendered in 2D plan");
                check(!plan.stops.isEmpty(),"2D plan contains direct-touch anchors");
                for(NaturalMathLayout.Stop stop:plan.stops){
                    check(stop.sourceOffset>=0&&stop.sourceOffset<=source.length(),"anchor points at source");
                    check(Float.isFinite(stop.x)&&Float.isFinite(stop.y),"finite anchor coordinates");
                }
            }
        }
        NaturalMathLayout.Plan fraction=NaturalMathLayout.layout("(12)/(345)",2,24);
        int up=fraction.hitTest(findStop(fraction,2).x,findStop(fraction,2).y);
        int down=fraction.hitTest(findStop(fraction,8).x,findStop(fraction,8).y);
        check(up>=1&&up<=3,"numerator tap targets numerator");
        check(down>=7&&down<=10,"denominator tap targets denominator");
        check(fraction.selectionBounds(1,3,24)!=null,"selection rectangle for numerator");
        eq(-1,fraction.hitTest(Float.NaN,0),"non-finite tap rejected");
        // Bounded randomized AST edits: a structural replace must never lose
        // the original syntax or produce an out-of-range new cursor.
        Random random=new Random(42);
        MathIODocument document=MathIODocument.parse("sqrt((7)/(6))+sin(30)");
        for(int i=0;i<900;i++){
            String before=document.serialize();
            int pos=random.nextInt(before.length()+1);
            MathIODocument.Range range=document.selectAtom(pos);
            String inserted=random.nextBoolean()?"2":"sqrt(3)";
            MathIODocument.Change next=document.replace(range,inserted);
            document=next.document;
            check(next.cursor>=0&&next.cursor<=document.length(),"post-edit caret valid");
            eq(document.serialize(),MathIODocument.parse(document.serialize()).serialize(),"fuzz AST roundtrip");
            if(document.length()>250)document=MathIODocument.parse("sqrt((7)/(6))");
        }
        System.out.println("PASS: "+assertions+" v3.8 AST, visual cursor, selection and fuzz assertions");
    }
    private static NaturalMathLayout.Stop findStop(NaturalMathLayout.Plan plan,int offset){
        for(NaturalMathLayout.Stop stop:plan.stops)if(stop.sourceOffset==offset)return stop;
        throw new AssertionError("Missing visual stop: "+offset);
    }
    public static void main(String[] args){run();}
}
