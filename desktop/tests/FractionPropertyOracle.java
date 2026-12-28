package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.BigInteger;
import java.util.Random;
/** Deterministic independent rational oracle, not hardware samples. */
public final class FractionPropertyOracle {
 record Q(BigInteger n,BigInteger d){
  Q{if(d.signum()==0)throw new ArithmeticException();if(d.signum()<0){n=n.negate();d=d.negate();}BigInteger g=n.abs().gcd(d);n=n.divide(g);d=d.divide(g);}
  Q(long n,long d){this(BigInteger.valueOf(n),BigInteger.valueOf(d));}
  Q op(Q b,char op){return switch(op){case '+'->new Q(n.multiply(b.d).add(b.n.multiply(d)),d.multiply(b.d));case '-'->new Q(n.multiply(b.d).subtract(b.n.multiply(d)),d.multiply(b.d));case '*'->new Q(n.multiply(b.n),d.multiply(b.d));default->new Q(n.multiply(b.d),d.multiply(b.n));};}
  double decimal(){return n.doubleValue()/d.doubleValue();}
  String improper(){return d.equals(BigInteger.ONE)?n.toString():n+"/"+d;}
  String mixed(){
   if(d.equals(BigInteger.ONE)||n.abs().compareTo(d)<0)return improper().replace('-','−');
   BigInteger[] qr=n.abs().divideAndRemainder(d);
   return (n.signum()<0?"−":"")+qr[0]+" "+qr[1]+"/"+d;
  }
 }
 record Term(Q q,String source){}
 static Term term(Random r){
  int d=1+r.nextInt(1000),n=1+r.nextInt(d*2),w=r.nextInt(20),sign=r.nextBoolean()?1:-1;
  boolean mix=r.nextBoolean();
  Q q=new Q(sign*(mix?w*d+n:n),d);
  return new Term(q,(sign<0?"-":"")+(mix?w+"┘":"")+n+"┘"+d);
 }
 public static void main(String[] args){
  int count=args.length==0?10000:Integer.parseInt(args[0]);long seed=42623031;
  Random random=new Random(seed);long checks=0,exact=0,decimalOnly=0;
  for(int i=0;i<count;i++){
   Term a=term(random),b=term(random);char op="+-*/".charAt(random.nextInt(4));String source="("+a.source+")"+op+"("+b.source+")";
   Q expected=a.q.op(b.q,op);double actual=Expression.eval(source,Expression.Angle.DEG).re;
   if(Math.abs(actual-expected.decimal())>2e-12*Math.max(1,Math.abs(expected.decimal())))throw new AssertionError(source+" expected "+expected+" actual "+actual);
   checks++;
   String improper=SymbolicMath.format(source,Expression.Angle.DEG,actual,false),mixed=SymbolicMath.format(source,Expression.Angle.DEG,actual,true);
   boolean within=expected.d.equals(BigInteger.ONE)||expected.mixed().length()<=10;
   if(within){
    if(improper==null||!improper.replace('−','-').equals(expected.improper())||mixed==null||!mixed.replace('−','-').equals(expected.mixed().replace('−','-')))throw new AssertionError(source+" expected "+expected+" exact "+improper+" / "+mixed);
    exact+=2;
    if(!expected.d.equals(BigInteger.ONE)){
     String converted=FractionMath.convertExact(improper,true,null);
     if(converted==null||!converted.replace('−','-').equals(expected.mixed().replace('−','-')))throw new AssertionError("fraction conversion "+source);
     checks++;
    }
   }else{
    if(improper!=null||mixed!=null)throw new AssertionError("fraction display limit "+source+" "+improper+" "+mixed+" expected mixed length "+expected.mixed().length());
    decimalOnly+=2;
   }
   checks+=2;
  }
  System.out.println("FRACTION PROPERTY seed="+seed+" cases="+count+" checks="+checks+" exact-form comparisons="+exact+" decimal-only comparisons="+decimalOnly+" PASS");
 }
}
