import com.novacalc.app.math.*;
import java.util.*;

/** Independent numerical and negative-path checks for the Advanced-only hub. */
public class V42111AdvancedMathWorkbenchTest {
    private static int checks=0;
    private static final Random RANDOM=new Random(42111);
    private static void ok(boolean pass,String message){checks++;if(!pass)throw new AssertionError(message);}
    private static void close(double expected,double found,double epsilon,String message){
        ok(Double.isFinite(found)&&Math.abs(found-expected)<=epsilon*Math.max(1,Math.abs(expected)),
                message+" expected="+expected+" actual="+found);
    }
    private static String eval(AdvancedMathWorkbench.Operation op,String... values){
        return AdvancedMathWorkbench.evaluate(op,values,Expression.Angle.RAD,Collections.emptyMap());
    }
    private static void has(String output,String fragment,String label){ok(output.contains(fragment),label+" actual="+output);}
    private static void rejects(AdvancedMathWorkbench.Operation op,String... values){
        boolean threw=false;
        try{eval(op,values);}catch(IllegalArgumentException|ArithmeticException ex){threw=true;}
        ok(threw,"Expected rejection: "+op+" "+Arrays.toString(values));
    }
    private static void groupCoverage(){
        int total=0;
        for(AdvancedMathWorkbench.Group g:AdvancedMathWorkbench.Group.values()){
            AdvancedMathWorkbench.Operation[] ops=AdvancedMathWorkbench.operations(g);
            ok(ops.length>=2,g+" group nonempty");
            for(AdvancedMathWorkbench.Operation op:ops){
                ok(op.group==g,"group assignment");
                ok(op.prompts.length==op.defaults.length&&op.prompts.length>=1,"operation form fields");
                ok(!op.label.isEmpty()&&!op.help.isEmpty(),"operation help metadata");
                total++;
            }
        }
        ok(total==AdvancedMathWorkbench.Operation.values().length,"all operations visible");
        ok(total>=24,"substantial operation coverage");
    }
    private static void matrices(){
        has(eval(AdvancedMathWorkbench.Operation.MAT_DET,"1,2;3,4"),"-2","determinant");
        has(eval(AdvancedMathWorkbench.Operation.MAT_INV,"2,1;1,1"),"[1, -1]","inverse");
        has(eval(AdvancedMathWorkbench.Operation.MAT_MUL,"1,2;3,4","2,0;1,2"),"[4, 4]","product");
        has(eval(AdvancedMathWorkbench.Operation.MAT_RANK,"1,2;2,4"),"1","rank");
        has(eval(AdvancedMathWorkbench.Operation.MAT_TRANSPOSE,"1,2,3;4,5,6"),"[1, 4]","transpose");
        has(eval(AdvancedMathWorkbench.Operation.MAT_SOLVE,"2,1;1,-1","7,2"),"[3, 1]","linear system");
        has(eval(AdvancedMathWorkbench.Operation.MAT_SOLVE,"1,1;2,2","2,4"),"Infinitely","infinite solution");
        has(eval(AdvancedMathWorkbench.Operation.MAT_SOLVE,"1,1;2,2","2,5"),"No solution","inconsistent solution");
        rejects(AdvancedMathWorkbench.Operation.MAT_INV,"1,2;2,4");
        rejects(AdvancedMathWorkbench.Operation.MAT_DET,"1,2;3");
        rejects(AdvancedMathWorkbench.Operation.MAT_DET,"1,2,3;4,5,6");
        rejects(AdvancedMathWorkbench.Operation.MAT_MUL,"1,2,3","2,4");
        rejects(AdvancedMathWorkbench.Operation.MAT_SOLVE,"1,2;3,4","1,2,3");
        has(eval(AdvancedMathWorkbench.Operation.MAT_DET,"sqrt(4), 0; 0, pi/pi"),"2","expressions in numeric fields");
        for(int t=0;t<350;t++){
            int a=RANDOM.nextInt(15)-7,b=RANDOM.nextInt(15)-7,c=RANDOM.nextInt(15)-7,d=RANDOM.nextInt(15)-7;
            String output=eval(AdvancedMathWorkbench.Operation.MAT_DET,a+","+b+";"+c+","+d);
            close(a*d-b*c,Double.parseDouble(output.substring(output.indexOf('=')+1).trim()),1e-11,"2x2 det");
        }
    }
    private static void vectors(){
        has(eval(AdvancedMathWorkbench.Operation.VEC_DOT,"1,2,3","4,5,6"),"32","dot");
        has(eval(AdvancedMathWorkbench.Operation.VEC_CROSS,"1,0,0","0,1,0"),"[0, 0, 1]","cross");
        has(eval(AdvancedMathWorkbench.Operation.VEC_UNIT,"3,4"),"[0.600000000000, 0.800000000000]","unit");
        has(eval(AdvancedMathWorkbench.Operation.VEC_ANGLE,"1,0","0,1"),"90","angle");
        has(eval(AdvancedMathWorkbench.Operation.VEC_PROJECTION,"3,4","1,0"),"[3, 0]","projection");
        has(eval(AdvancedMathWorkbench.Operation.VEC_RESULTANT,"3,4","-1,2"),"[2, 6]","resultant");
        rejects(AdvancedMathWorkbench.Operation.VEC_CROSS,"1,2","2,3");
        rejects(AdvancedMathWorkbench.Operation.VEC_ANGLE,"0,0","2,4");
        rejects(AdvancedMathWorkbench.Operation.VEC_PROJECTION,"2,3","0,0");
        rejects(AdvancedMathWorkbench.Operation.VEC_DOT,"1,2","1,2,3");
        for(int i=0;i<350;i++){
            int a=RANDOM.nextInt(15)-7,b=RANDOM.nextInt(15)-7,c=RANDOM.nextInt(15)-7,d=RANDOM.nextInt(15)-7;
            String out=eval(AdvancedMathWorkbench.Operation.VEC_DOT,a+","+b,c+","+d);
            close(a*c+b*d,Double.parseDouble(out.substring(out.indexOf('=')+1).trim()),1e-11,"vector dot");
        }
    }
    private static void complexAndEquations(){
        has(eval(AdvancedMathWorkbench.Operation.CPLX_SUM,"2","3","4","-1"),"6 + 2i","complex sum");
        has(eval(AdvancedMathWorkbench.Operation.CPLX_PRODUCT,"1","1","1","-1"),"2","complex product");
        has(eval(AdvancedMathWorkbench.Operation.CPLX_DIVIDE,"1","1","1","-1"),"i","complex division");
        has(eval(AdvancedMathWorkbench.Operation.CPLX_POLAR,"3","4"),"|z| = 5","polar");
        has(eval(AdvancedMathWorkbench.Operation.CPLX_SQRT,"-4","0"),"2i","complex sqrt");
        rejects(AdvancedMathWorkbench.Operation.CPLX_DIVIDE,"1","2","0","0");
        has(eval(AdvancedMathWorkbench.Operation.EQ_QUADRATIC,"1","-3","2"),"x₁ = 2","roots");
        has(eval(AdvancedMathWorkbench.Operation.EQ_QUADRATIC,"1","0","1"),"i","complex roots");
        has(eval(AdvancedMathWorkbench.Operation.EQ_QUADRATIC,"1","2","1"),"Repeated root = -1","duplicate root");
        has(eval(AdvancedMathWorkbench.Operation.EQ_NUMERIC,"x^2=9","4"),"x = 3","numeric solver");
        rejects(AdvancedMathWorkbench.Operation.EQ_QUADRATIC,"0","1","2");
        rejects(AdvancedMathWorkbench.Operation.EQ_NUMERIC,"y=2","0");
        for(int t=0;t<200;t++){
            int root=RANDOM.nextInt(40)-20;
            int second=RANDOM.nextInt(40)-20;
            double a=1,b=-root-second,c=root*second;
            String result=eval(AdvancedMathWorkbench.Operation.EQ_QUADRATIC,Double.toString(a),Double.toString(b),Double.toString(c));
            ok(result.contains("x₁ = ")||result.contains("Repeated root"),"real quadratic results");
        }
    }
    private static void statisticsAndBases(){
        has(eval(AdvancedMathWorkbench.Operation.STATS_SUMMARY,"1,2,3,4,5,6"),"Mean = 3.50000000000","mean");
        has(eval(AdvancedMathWorkbench.Operation.STATS_LIN_REG,"0,1,2,3","1,3,5,7"),"R² = 1","linear fit");
        has(eval(AdvancedMathWorkbench.Operation.STATS_QUAD_REG,"0,1,2,3","1,2,5,10"),"R² = 1","quadratic fit");
        has(eval(AdvancedMathWorkbench.Operation.BASE_DEC_TO,"255","16"),"FF","base hex");
        has(eval(AdvancedMathWorkbench.Operation.BASE_TO_DEC,"-FF","16"),"-255","negative hex");
        rejects(AdvancedMathWorkbench.Operation.BASE_TO_DEC,"G","16");
        rejects(AdvancedMathWorkbench.Operation.BASE_DEC_TO,"19.2","2");
        rejects(AdvancedMathWorkbench.Operation.BASE_DEC_TO,"42","1");
        rejects(AdvancedMathWorkbench.Operation.STATS_LIN_REG,"1,1,1","2,3,4");
        rejects(AdvancedMathWorkbench.Operation.STATS_QUAD_REG,"1,2","3,4");
        rejects(AdvancedMathWorkbench.Operation.STATS_SUMMARY,"NaN");
        for(int t=0;t<420;t++){
            long value=RANDOM.nextLong()>>>1;
            int base=2+RANDOM.nextInt(35);
            String digits=eval(AdvancedMathWorkbench.Operation.BASE_DEC_TO,Long.toString(value),Integer.toString(base));
            String raw=digits.substring(digits.indexOf('=')+1).trim();
            String dec=eval(AdvancedMathWorkbench.Operation.BASE_TO_DEC,raw,Integer.toString(base));
            ok(dec.endsWith(Long.toString(value)),"arbitrary base roundtrip");
        }
    }
    private static void probability(){
        has(eval(AdvancedMathWorkbench.Operation.PROB_NORMAL,"0","0","1"),"0.500000000000","normal median");
        has(eval(AdvancedMathWorkbench.Operation.PROB_BINOMIAL,"10","3","0.5"),"0.117187500000","binomial PMF");
        has(eval(AdvancedMathWorkbench.Operation.PROB_POISSON,"0","0"),"P(X = 0) = 1","zero-rate Poisson");
        has(eval(AdvancedMathWorkbench.Operation.PROB_COMB,"10","3"),"120","10 choose 3");
        has(eval(AdvancedMathWorkbench.Operation.PROB_PERM,"10","3"),"720","10 permute 3");
        rejects(AdvancedMathWorkbench.Operation.PROB_NORMAL,"1","0","0");
        rejects(AdvancedMathWorkbench.Operation.PROB_BINOMIAL,"2","5","0.5");
        rejects(AdvancedMathWorkbench.Operation.PROB_BINOMIAL,"10","3","1.1");
        rejects(AdvancedMathWorkbench.Operation.PROB_POISSON,"-1","2");
        rejects(AdvancedMathWorkbench.Operation.PROB_COMB,"9","10");
        for(int n=0;n<=55;n++)for(int k=0;k<=n;k++){
            String val=eval(AdvancedMathWorkbench.Operation.PROB_COMB,Integer.toString(n),Integer.toString(k));
            String mirrored=eval(AdvancedMathWorkbench.Operation.PROB_COMB,Integer.toString(n),Integer.toString(n-k));
            ok(val.equals(mirrored),"combination symmetry");
        }
    }
    private static void guard(){
        rejects(AdvancedMathWorkbench.Operation.MAT_RANK,"");
        rejects(AdvancedMathWorkbench.Operation.MAT_RANK,"1,2;3,foo");
        rejects(AdvancedMathWorkbench.Operation.VEC_DOT,"1,2","");
        rejects(AdvancedMathWorkbench.Operation.VEC_UNIT,"1,2;3");
        rejects(AdvancedMathWorkbench.Operation.EQ_QUADRATIC,"1","2");
        rejects(AdvancedMathWorkbench.Operation.BASE_TO_DEC,"ABC","999");
        rejects(AdvancedMathWorkbench.Operation.MAT_DET,"1,2,3,4,5,6");
        rejects(AdvancedMathWorkbench.Operation.MAT_RANK,"1,2;3,4;5,6;7,8;9,10;11,12");
        for(int i=0;i<50;i++){
            int a=RANDOM.nextInt(10)-5;
            ok(!eval(AdvancedMathWorkbench.Operation.STATS_SUMMARY,Integer.toString(a)).contains("NaN"),"singleton stats");
        }
    }
    public static void main(String[] args){
        groupCoverage();matrices();vectors();complexAndEquations();statisticsAndBases();probability();guard();
        System.out.println("PASS: "+checks+" v4.21.11 Advanced Math Workbench numeric, random and error-path assertions");
    }
}
