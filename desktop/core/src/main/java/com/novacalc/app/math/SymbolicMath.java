package com.novacalc.app.math;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Conservative exact-result evaluator for the natural display. This is NOT a
 * general CAS: rational algebra, selected nested surds, rational logarithms,
 * reference-angle trigonometry and bounded combinatorics are admitted.
 * Unsupported expressions return null and must use the normal numeric engine.
 * In particular, a decimal approximation is never promoted to an exact surd.
 */
public final class SymbolicMath {
    private SymbolicMath() {}
    private static final class Unsupported extends RuntimeException { private static final long serialVersionUID=1L; }
    public static final class Rational {
        public final BigInteger n,d;
        public Rational(long n,long d){this(BigInteger.valueOf(n),BigInteger.valueOf(d));}
        Rational(BigInteger a,BigInteger b){
            if(b.signum()==0)throw new Unsupported();
            if(b.signum()<0){a=a.negate();b=b.negate();}
            BigInteger g=a.gcd(b);n=a.divide(g);d=b.divide(g);
            if(n.abs().toString().length()>45||d.toString().length()>45)throw new Unsupported();
        }
        Rational add(Rational x){return new Rational(n.multiply(x.d).add(x.n.multiply(d)),d.multiply(x.d));}
        Rational neg(){return new Rational(n.negate(),d);}
        Rational mul(Rational x){return new Rational(n.multiply(x.n),d.multiply(x.d));}
        Rational div(Rational x){return new Rational(n.multiply(x.d),d.multiply(x.n));}
        boolean zero(){return n.signum()==0;}
        boolean one(){return n.equals(d);}
        boolean integer(){return d.equals(BigInteger.ONE);}
        double decimal(){return n.doubleValue()/d.doubleValue();}
        @Override public String toString(){return integer()?n.toString():n+"/"+d;}
    }
    private static final Rational ZERO=new Rational(0,1),ONE=new Rational(1,1);
    /** Kind 0: rational; 1: multiple of pi; 2: multiple of sqrt(radicand). */
    private static final class Term implements Comparable<Term> {
        final int kind,radicand;
        Term(int kind,int radical){this.kind=kind;radicand=radical;}
        @Override public int compareTo(Term x){int c=Integer.compare(kind,x.kind);return c!=0?c:Integer.compare(radicand,x.radicand);}
    }
    private static final Term CONST=new Term(0,1),PI=new Term(1,1);
    private static final class Value {
        final TreeMap<Term,Rational> pieces=new TreeMap<>();
        Value addTerm(Term t,Rational r){
            if(!r.zero()){
                Rational old=pieces.get(t);Rational next=old==null?r:old.add(r);
                if(next.zero())pieces.remove(t);else pieces.put(t,next);
            }
            if(pieces.size()>8)throw new Unsupported();
            return this;
        }
        Value copy(){Value v=new Value();v.pieces.putAll(pieces);return v;}
        Value plus(Value x){Value v=copy();for(Map.Entry<Term,Rational> e:x.pieces.entrySet())v.addTerm(e.getKey(),e.getValue());return v;}
        Value neg(){Value v=new Value();for(Map.Entry<Term,Rational> e:pieces.entrySet())v.addTerm(e.getKey(),e.getValue().neg());return v;}
        Value minus(Value x){return plus(x.neg());}
        Value times(Value x){
            Value v=new Value();for(Map.Entry<Term,Rational> a:pieces.entrySet())for(Map.Entry<Term,Rational> b:x.pieces.entrySet()){
                Term t;Rational factor=ONE;
                if(a.getKey().kind==0)t=b.getKey();
                else if(b.getKey().kind==0)t=a.getKey();
                else if(a.getKey().kind==2&&b.getKey().kind==2){
                    long product=(long)a.getKey().radicand*b.getKey().radicand;
                    if(product>1_000_000_000L)throw new Unsupported();
                    int[] root=factorSquare((int)product);
                    t=root[1]==1?CONST:new Term(2,root[1]);factor=new Rational(root[0],1);
                } else throw new Unsupported(); // pi squared and pi times a surd not normalized
                v.addTerm(t,a.getValue().mul(b.getValue()).mul(factor));
            }return v;
        }
        Rational rational(){if(pieces.isEmpty())return ZERO;
            if(pieces.size()==1&&pieces.firstKey().kind==0)return pieces.firstEntry().getValue();
            throw new Unsupported();
        }
        Value divide(Value x){
            if(x.pieces.size()==1){
                Map.Entry<Term,Rational> denominator=x.pieces.firstEntry();
                Term term=denominator.getKey();Rational coefficient=denominator.getValue();
                if(term.kind==2){
                    // Rationalize a single square-root denominator exactly,
                    // including √2/√8 and 1/(2√3).
                    return times(radical(term.radicand)).divide(
                        constant(coefficient.mul(new Rational(term.radicand,1))));
                }
                if(term.kind==1){
                    if(pieces.size()==1&&pieces.containsKey(PI))
                        return constant(pieces.get(PI).div(coefficient));
                    throw new Unsupported();
                }
            }
            // Rationalize the conjugate of a two-term surd sum, including
            // denominators such as sqrt(3)+sqrt(2), not just 1+sqrt(2).
            if(x.pieces.size()==2){
                java.util.Iterator<Map.Entry<Term,Rational>> iter=x.pieces.entrySet().iterator();
                Map.Entry<Term,Rational> left=iter.next(),right=iter.next();
                if(left.getKey().kind<=2&&right.getKey().kind==2){
                    Value first=new Value().addTerm(left.getKey(),left.getValue());
                    Value second=new Value().addTerm(right.getKey(),right.getValue());
                    Value conjugate=first.minus(second);
                    Value denominator=x.times(conjugate);
                    if(denominator.pieces.size()==1&&denominator.pieces.firstKey().kind==0)
                        return times(conjugate).divide(denominator);
                }
            }
            // Three-term quadratic surd denominators are reduced in two
            // algebraic conjugations. For a+b√p+c√q, first multiply through
            // by a+b√p-c√q, then rationalize the remaining two-term factor.
            // No floating-point rational reconstruction is ever used.
            if(x.pieces.size()==3 && x.pieces.containsKey(CONST)){
                Value first=new Value(),last=new Value();
                int radicalCount=0;
                for(Map.Entry<Term,Rational> e:x.pieces.entrySet()){
                    if(e.getKey().kind==1)throw new Unsupported();
                    if(e.getKey().kind==2){
                        radicalCount++;
                        if(radicalCount==2){last.addTerm(e.getKey(),e.getValue());continue;}
                    }
                    first.addTerm(e.getKey(),e.getValue());
                }
                if(radicalCount==2){
                    Value conjugate=first.minus(last);
                    Value reduced=x.times(conjugate);
                    if(reduced.pieces.size()<3)
                        return times(conjugate).divide(reduced);
                }
            }
            Rational divisor=x.rational();Value v=new Value();
            for(Map.Entry<Term,Rational> e:pieces.entrySet())v.addTerm(e.getKey(),e.getValue().div(divisor));return v;
        }
        Value integerPower(int exp){if(exp< -10||exp>10)throw new Unsupported();
            Value x=exp<0?constant(ONE).divide(this):this;
            Value out=constant(ONE);for(int i=0;i<Math.abs(exp);i++)out=out.times(x);return out;
        }
        /** Prove the sign of a bounded quadratic-surd sum by enclosing every
         * square root between consecutive integers at increasing precision.
         * All arithmetic, including comparisons, uses BigInteger bounds.
         * Ambiguous or unsupported π combinations are never guessed from
         * double precision (that can reverse a near-zero comparison). */
        int provenSign(){
            if(pieces.isEmpty())return 0;
            if(pieces.size()==1)return pieces.firstEntry().getValue().n.signum();
            for(Term term:pieces.keySet())if(term.kind==1)throw new Unsupported();
            BigInteger denominator=BigInteger.ONE;
            for(Rational r:pieces.values())denominator=denominator.multiply(r.d);
            for(int decimals:new int[]{12,20,32,48,72,110}){
                BigInteger scale=BigInteger.TEN.pow(decimals);
                BigInteger minimum=BigInteger.ZERO,maximum=BigInteger.ZERO;
                for(Map.Entry<Term,Rational> entry:pieces.entrySet()){
                    Term t=entry.getKey();Rational r=entry.getValue();
                    BigInteger coefficient=r.n.multiply(denominator.divide(r.d));
                    if(t.kind==0){
                        BigInteger contribution=coefficient.multiply(scale);
                        minimum=minimum.add(contribution);maximum=maximum.add(contribution);
                    }else if(t.kind==2){
                        BigInteger squared=BigInteger.valueOf(t.radicand).multiply(scale.pow(2));
                        BigInteger floor=squareIntegerRoot(squared);
                        BigInteger ceiling=floor.multiply(floor).equals(squared)?floor:floor.add(BigInteger.ONE);
                        minimum=minimum.add(coefficient.multiply(coefficient.signum()<0?ceiling:floor));
                        maximum=maximum.add(coefficient.multiply(coefficient.signum()<0?floor:ceiling));
                    }else throw new Unsupported();
                }
                if(minimum.signum()>0)return 1;
                if(maximum.signum()<0)return -1;
            }
            throw new Unsupported();
        }
        /** Obtain an integer part only after rigorous sign comparisons on
         * both sides of the candidate integer. Floating point supplies a
         * starting point, never the mathematical decision. */
        BigInteger provenFloor(){
            double approximate=decimal();
            if(!Double.isFinite(approximate)||Math.abs(approximate)>1e12)throw new Unsupported();
            long initial=(long)Math.floor(approximate);
            for(long delta=-3;delta<=3;delta++){
                long integer=initial+delta;
                Value bottom=minus(constant(new Rational(integer,1)));
                Value top=minus(constant(new Rational(integer+1,1)));
                if(bottom.provenSign()>=0&&top.provenSign()<0)return BigInteger.valueOf(integer);
            }
            throw new Unsupported();
        }
        double decimal(){double v=0;for(Map.Entry<Term,Rational> e:pieces.entrySet()){
            double x=e.getValue().decimal();Term t=e.getKey();
            v+=x*(t.kind==0?1:t.kind==1?Math.PI:Math.sqrt(t.radicand));
        }return v;}
        String displayPhysical(boolean mixed){
            boolean hasSurd=pieces.keySet().stream().anyMatch(t->t.kind==2);
            if(!hasSurd)return display(mixed);
            // Both target manuals: up to two terms; each reduced a√b/c
            // has |a|<100, b<1000, c<100. Integer second term counts too.
            if(pieces.size()>2)throw new Unsupported();
            for(Map.Entry<Term,Rational> e:pieces.entrySet()){
                Term t=e.getKey();Rational r=e.getValue();
                if(t.kind==1||t.kind==2&&(t.radicand<=1||t.radicand>=1000)||
                    r.n.abs().compareTo(BigInteger.valueOf(100))>=0||r.d.compareTo(BigInteger.valueOf(100))>=0)
                    throw new Unsupported();
            }
            // The manuals' two-surd examples put the larger radicand first.
            java.util.List<Map.Entry<Term,Rational>> terms=new java.util.ArrayList<>(pieces.entrySet());
            terms.sort((a,b)->{int cmp=Integer.compare(a.getKey().kind,b.getKey().kind);return cmp!=0?cmp:Integer.compare(b.getKey().radicand,a.getKey().radicand);});
            StringBuilder out=new StringBuilder();
            for(Map.Entry<Term,Rational> item:terms){
                Rational r=item.getValue();Term t=item.getKey();
                if(out.length()!=0)out.append(r.n.signum()<0?"−":"+");else if(r.n.signum()<0)out.append('−');
                Rational magnitude=new Rational(r.n.abs(),r.d);
                if(t.kind==0){out.append(magnitude);continue;}
                if(!magnitude.n.equals(BigInteger.ONE))out.append(magnitude.n);
                out.append("√").append(t.radicand);
                if(!magnitude.d.equals(BigInteger.ONE))out.append('/').append(magnitude.d);
            }
            return out.toString();
        }
        String display(boolean mixed){
            if(pieces.isEmpty())return "0";
            if(pieces.size()==1&&pieces.firstKey().kind==0){
                Rational r=pieces.firstEntry().getValue();
                String improper=r.toString(),mixedText=improper;
                if(r.d.compareTo(BigInteger.ONE)>0&&r.n.abs().compareTo(r.d)>0){
                    BigInteger[] qr=r.n.abs().divideAndRemainder(r.d);
                    if(qr[1].signum()!=0)mixedText=(r.n.signum()<0?"−":"")+qr[0]+" "+qr[1]+"/"+r.d;
                }
                // Casio's limit is the mixed-number digit/separator count
                // even when displaying an improper fraction (manual 123457/123456).
                if(r.d.compareTo(BigInteger.ONE)>0&&mixedText.length()>10)throw new Unsupported();
                return mixed?mixedText:improper;
            }
            StringBuilder out=new StringBuilder();
            for(Map.Entry<Term,Rational> e:pieces.entrySet()){
                Rational r=e.getValue();boolean negative=r.n.signum()<0;
                if(out.length()!=0)out.append(negative?"−":"+");else if(negative)out.append('−');
                Rational a=new Rational(r.n.abs(),r.d);Term t=e.getKey();
                if(t.kind==0){out.append(a);continue;}
                if(!a.n.equals(BigInteger.ONE))out.append(a.n);
                out.append(t.kind==1?"π":"√"+t.radicand);
                if(!a.d.equals(BigInteger.ONE))out.append('/').append(a.d);
            }
            if(out.length()>90)throw new Unsupported();
            return out.toString();
        }
    }
    private static Value constant(Rational r){return new Value().addTerm(CONST,r);}
    private static Value radical(int n){return new Value().addTerm(new Term(2,n),ONE);}
    private static int[] factorSquare(int value){
        int outside=1,inside=value;
        for(int i=2;(long)i*i<=inside;i++){
            int sq=i*i;
            while(inside%sq==0){outside*=i;inside/=sq;}
        }return new int[]{outside,inside};
    }
    /** Exact rational powers require a proved q-th root, never a float-to-
     * fraction guess. The symbolic display is deliberately bounded. */
    private static Value rationalPower(Value base,Rational exponent){
        if(!exponent.d.equals(BigInteger.ONE)){
            if(exponent.d.compareTo(BigInteger.valueOf(9))>0)throw new Unsupported();
            int degree=exponent.d.intValueExact();
            Value root=degree==2?squareRoot(base):integerRoot(base,degree);
            if(exponent.n.abs().compareTo(BigInteger.valueOf(10))>0)throw new Unsupported();
            return root.integerPower(exponent.n.intValueExact());
        }
        if(exponent.n.abs().compareTo(BigInteger.valueOf(10))>0)throw new Unsupported();
        return base.integerPower(exponent.n.intValueExact());
    }
    private static Value integerRoot(Value value,int degree){
        if(degree<1||degree>9)throw new Unsupported();
        if(degree==1)return value;
        Rational r=value.rational();
        if(r.n.signum()<0&&degree%2==0)throw new Unsupported();
        if(r.n.abs().compareTo(BigInteger.valueOf(1_000_000_000L))>0||
           r.d.compareTo(BigInteger.valueOf(1_000_000_000L))>0)throw new Unsupported();
        long a=r.n.abs().longValueExact(),b=r.d.longValueExact();
        long x=Math.round(Math.pow(a,1d/degree)),y=Math.round(Math.pow(b,1d/degree));
        if(!BigInteger.valueOf(x).pow(degree).equals(BigInteger.valueOf(a))||
           !BigInteger.valueOf(y).pow(degree).equals(BigInteger.valueOf(b)))throw new Unsupported();
        return constant(new Rational(r.n.signum()<0?-x:x,y));
    }
    private static Rational rationalSquareRoot(Rational r){
        if(r.n.signum()<0)throw new Unsupported();
        BigInteger a=squareIntegerRoot(r.n),b=squareIntegerRoot(r.d);
        if(!a.multiply(a).equals(r.n)||!b.multiply(b).equals(r.d))throw new Unsupported();
        return new Rational(a,b);
    }
    private static BigInteger squareIntegerRoot(BigInteger input){
        if(input.signum()==0)return BigInteger.ZERO;
        BigInteger x=BigInteger.ONE.shiftLeft((input.bitLength()+1)/2);
        for(;;){BigInteger next=x.add(input.divide(x)).shiftRight(1);
            if(next.compareTo(x)>=0)return x;x=next;}
    }
    private static Value squareRoot(Value x){
        if(x.pieces.isEmpty())return constant(ZERO);
        if(x.pieces.size()==2&&x.pieces.containsKey(CONST)){
            // sqrt(A+B sqrt(d)) can be sqrt(u) +/- sqrt(v) if
            // discriminant A²-B² d is a rational perfect square.
            Map.Entry<Term,Rational> other=null;
            for(Map.Entry<Term,Rational> entry:x.pieces.entrySet())
                if(entry.getKey().kind==2)other=entry;
            if(other!=null){
                Rational a=x.pieces.get(CONST),b=other.getValue();
                Rational disc=a.mul(a).add(b.mul(b).mul(
                    new Rational(other.getKey().radicand,1)).neg());
                Rational root=rationalSquareRoot(disc);
                Rational u=a.add(root).div(new Rational(2,1));
                Rational v=a.add(root.neg()).div(new Rational(2,1));
                if(u.n.signum()<0||v.n.signum()<0)throw new Unsupported();
                Value candidate=squareRoot(constant(u)).plus(
                    b.n.signum()<0?squareRoot(constant(v)).neg():squareRoot(constant(v)));
                if(candidate.times(candidate).minus(x).pieces.isEmpty())return candidate;
                throw new Unsupported();
            }
        }
        Rational r=x.rational();if(r.n.signum()<0)throw new Unsupported();
        if(r.zero())return constant(ZERO);
        if(r.n.compareTo(BigInteger.valueOf(1_000_000_000L))>0||r.d.compareTo(BigInteger.valueOf(1_000_000_000L))>0)throw new Unsupported();
        long v=r.n.longValueExact()*r.d.longValueExact();if(v>1_000_000_000L)throw new Unsupported();
        int[] parts=factorSquare((int)v);
        return (parts[1]==1?constant(new Rational(parts[0],1)):radical(parts[1]).times(constant(new Rational(parts[0],1))))
            .divide(constant(new Rational(r.d,BigInteger.ONE)));
    }
    /** Prime-exponent vectors prove exact logarithms including fractional
     * answers: log_4(2)=1/2 and log_(1/2)(8)=-3. */
    private static Rational exactLog(Value base,Value argument){
        Rational b=base.rational(),a=argument.rational();
        if(b.n.signum()<=0||a.n.signum()<=0||b.one())throw new Unsupported();
        Map<Long,Integer> baseFactors=factors(b),argFactors=factors(a);
        java.util.Set<Long> primes=new java.util.HashSet<>(baseFactors.keySet());
        primes.addAll(argFactors.keySet());Rational result=null;
        for(long prime:primes){
            int x=baseFactors.containsKey(prime)?baseFactors.get(prime):0;
            int y=argFactors.containsKey(prime)?argFactors.get(prime):0;
            if(x==0){if(y!=0)throw new Unsupported();continue;}
            Rational proportion=new Rational(y,x);
            if(result==null)result=proportion;
            else if(!result.n.multiply(proportion.d).equals(proportion.n.multiply(result.d)))
                throw new Unsupported();
        }
        return result==null?ZERO:result;
    }
    private static Map<Long,Integer> factors(Rational r){
        if(r.n.abs().compareTo(BigInteger.valueOf(1_000_000_000L))>0||
           r.d.compareTo(BigInteger.valueOf(1_000_000_000L))>0)throw new Unsupported();
        Map<Long,Integer> out=new HashMap<>();
        addFactors(r.n.abs().longValueExact(),1,out);
        addFactors(r.d.longValueExact(),-1,out);return out;
    }
    private static void addFactors(long value,int sign,Map<Long,Integer> output){
        for(long p=2;p*p<=value;p+=(p==2?1:2)){
            while(value%p==0){output.put(p,output.getOrDefault(p,0)+sign);value/=p;}
        }
        if(value>1)output.put(value,output.getOrDefault(value,0)+sign);
    }
    private static Value exactCombinatoric(String op,Value left,Value right){
        Rational a=left.rational(),b=right.rational();
        if(!a.integer()||!b.integer()||a.n.signum()<0||b.n.signum()<0||
           a.n.compareTo(BigInteger.valueOf(100))>0||b.n.compareTo(a.n)>0)throw new Unsupported();
        int n=a.n.intValueExact(),k=b.n.intValueExact();
        BigInteger value=BigInteger.ONE;
        int terms=op.equals("ncr")?Math.min(k,n-k):k;
        for(int i=0;i<terms;i++)value=value.multiply(BigInteger.valueOf(n-i));
        if(op.equals("ncr"))for(int i=2;i<=terms;i++)value=value.divide(BigInteger.valueOf(i));
        return constant(new Rational(value,BigInteger.ONE));
    }
    private static Value exactFactorial(Value value){
        Rational r=value.rational();
        if(!r.integer()||r.n.signum()<0||r.n.compareTo(BigInteger.valueOf(100))>0)throw new Unsupported();
        BigInteger n=BigInteger.ONE;
        for(int i=2;i<=r.n.intValueExact();i++)n=n.multiply(BigInteger.valueOf(i));
        return constant(new Rational(n,BigInteger.ONE));
    }
    private static Value standardTrig(String function,Value angle,Expression.Angle mode){
        double degrees;
        if(mode==Expression.Angle.RAD){
            // A trig argument expressed as a rational multiple of π is exact:
            // never try to divide a pi-valued term by a rational-only divisor.
            if(angle.pieces.size()!=1||!angle.pieces.containsKey(PI))throw new Unsupported();
            degrees=angle.pieces.get(PI).decimal()*180;
        }else degrees=angle.rational().decimal()*(mode==Expression.Angle.GRAD?.9:1);
        double rounded=Math.rint(degrees/15)*15;
        if(Math.abs(degrees-rounded)>1e-10)throw new Unsupported();
        int d=((int)Math.round(rounded)%360+360)%360;
        // Exact 15-degree combinations follow from the addition identities,
        // never from rational reconstruction of a floating-point result.
        if(d%15!=0)throw new Unsupported();
        if(function.equals("tan")&&(d==90||d==270))throw new Unsupported();
        Value s=trigComponent(d,true),c=trigComponent(d,false);
        if(function.equals("sin"))return s;
        if(function.equals("cos"))return c;
        // Exact 15/30/45/60/75 degree tangents, with quadrant signs.
        int tangentReference=d%180;
        boolean tangentNegative=tangentReference>90;
        int acute=tangentNegative?180-tangentReference:tangentReference;
        Value tangent;
        switch(acute){
            case 0:tangent=constant(ZERO);break;
            case 15:tangent=constant(new Rational(2,1)).minus(radical(3));break;
            case 30:tangent=radical(3).divide(constant(new Rational(3,1)));break;
            case 45:tangent=constant(ONE);break;
            case 60:tangent=radical(3);break;
            case 75:tangent=constant(new Rational(2,1)).plus(radical(3));break;
            default:throw new Unsupported();
        }
        return tangentNegative?tangent.neg():tangent;
    }
    private static Value trigComponent(int deg,boolean sine){
        int reference=deg%180;int q=reference>90?180-reference:reference;
        if(!sine)q=90-q;
        Value v;
        switch(q){
            case 0:v=constant(ZERO);break;
            case 15:v=radical(6).minus(radical(2)).divide(constant(new Rational(4,1)));break;
            case 30:v=constant(new Rational(1,2));break;
            case 45:v=radical(2).divide(constant(new Rational(2,1)));break;
            case 60:v=radical(3).divide(constant(new Rational(2,1)));break;
            case 75:v=radical(6).plus(radical(2)).divide(constant(new Rational(4,1)));break;
            case 90:v=constant(ONE);break;
            default:throw new Unsupported();
        }
        boolean negative=sine?deg>180:deg>90&&deg<270;
        return negative?v.neg():v;
    }
    private static final class Parser {
        final String text;final Expression.Angle angle;int pos;
        Parser(String value,Expression.Angle a){text=value.replace('×','*').replace('÷','/').replace('−','-');angle=a;}
        void space(){while(pos<text.length()&&Character.isWhitespace(text.charAt(pos)))pos++;}
        boolean take(char c){space();if(pos<text.length()&&text.charAt(pos)==c){pos++;return true;}return false;}
        boolean has(String word){space();if(text.regionMatches(true,pos,word,0,word.length())){pos+=word.length();return true;}return false;}
        boolean starts(){space();return pos<text.length()&&(text.charAt(pos)=='('||text.charAt(pos)=='π'||Character.isLetter(text.charAt(pos)));}
        Value sum(){Value a=term();while(true){if(take('+'))a=a.plus(term());else if(take('-'))a=a.minus(term());else return a;}}
        Value term(){Value a=unary();while(true){if(take('*'))a=a.times(unary());else if(take('/'))a=a.divide(unary());else if(starts())a=a.times(unary());else return a;}}
        Value unary(){if(take('+'))return unary();if(take('-'))return unary().neg();return power();}
        Value power(){Value a=atom();if(take('^')){
            Rational exp=unary().rational();
            return rationalPower(a,exp);
        }return a;}
        Value atom(){
            if(take('(')){Value x=sum();if(!take(')'))throw new Unsupported();return x;}
            if(take('π'))return new Value().addTerm(PI,ONE);
            space();if(pos<text.length()&&Character.isDigit(text.charAt(pos))){
                int begin=pos;while(pos<text.length()&&Character.isDigit(text.charAt(pos)))pos++;
                int wholeEnd=pos;
                int places=0;
                if(pos<text.length()&&text.charAt(pos)=='.'){
                    pos++;
                    int fractional=pos;
                    while(pos<text.length()&&Character.isDigit(text.charAt(pos)))pos++;
                    places=pos-fractional;
                    if(places==0)throw new Unsupported();
                }
                // Bounded exact decimal / scientific-notation input. A user's
                // literal 0.125 is 1/8, but a calculated 0.3333333333 is NOT
                // guessed to be 1/3.
                int exp=0;
                if(pos<text.length()&&(text.charAt(pos)=='E'||text.charAt(pos)=='e')){
                    pos++;boolean negative=false;
                    if(pos<text.length()&&(text.charAt(pos)=='+'||text.charAt(pos)=='-'))
                        negative=text.charAt(pos++)=='-';
                    int startExp=pos;
                    while(pos<text.length()&&Character.isDigit(text.charAt(pos)))pos++;
                    if(pos==startExp||pos-startExp>2)throw new Unsupported();
                    exp=Integer.parseInt(text.substring(startExp,pos))*(negative?-1:1);
                }
                if(Math.abs(exp)>18||pos-begin>25)throw new Unsupported();
                String digits=text.substring(begin,wholeEnd)+
                    (places>0?text.substring(wholeEnd+1,wholeEnd+1+places):"");
                BigInteger numerator=new BigInteger(digits);
                int scale=places-exp;
                if(scale>=0)return constant(new Rational(numerator,BigInteger.TEN.pow(scale)));
                return constant(new Rational(numerator.multiply(BigInteger.TEN.pow(-scale)),BigInteger.ONE));
            }
            int start=pos;while(pos<text.length()&&Character.isLetter(text.charAt(pos)))pos++;
            if(start==pos)throw new Unsupported();
            String name=text.substring(start,pos).toLowerCase(java.util.Locale.ROOT);
            if(name.equals("pi")||name.equals("p"))return new Value().addTerm(PI,ONE);
            if(!take('('))throw new Unsupported();
            if(name.equals("sqrt")){
                Value arg=sum();if(!take(')'))throw new Unsupported();return squareRoot(arg);
            }
            if(name.equals("abs")){
                Value arg=sum();if(!take(')'))throw new Unsupported();
                return arg.provenSign()<0?arg.neg():arg;
            }
            if(name.equals("cbrt")){
                Rational arg=sum().rational();if(!take(')'))throw new Unsupported();
                if(arg.n.abs().compareTo(BigInteger.valueOf(1_000_000_000L))>0||
                    arg.d.compareTo(BigInteger.valueOf(1_000_000_000L))>0)throw new Unsupported();
                long n=arg.n.abs().longValueExact(),d=arg.d.longValueExact();
                long root=Math.round(Math.cbrt(n)),den=Math.round(Math.cbrt(d));
                if(root*root*root!=n||den*den*den!=d)throw new Unsupported();
                return constant(new Rational(arg.n.signum()<0?-root:root,den));
            }
            if(name.equals("logab")||name.equals("nroot")){
                Value base=sum();if(!take(','))throw new Unsupported();
                Value argument=sum();if(!take(')'))throw new Unsupported();
                if(name.equals("logab"))return constant(exactLog(base,argument));
                Rational degree=base.rational();
                if(!degree.integer())throw new Unsupported();
                return degree.n.intValueExact()==2?squareRoot(argument):integerRoot(argument,degree.n.intValueExact());
            }
            if(name.equals("mixed")){
                Rational whole=sum().rational();if(!take(','))throw new Unsupported();
                Rational numerator=sum().rational();if(!take(','))throw new Unsupported();
                Rational denominator=sum().rational();if(!take(')'))throw new Unsupported();
                Value f=constant(numerator.div(denominator));
                return constant(whole).plus(whole.n.signum()<0?f.neg():f);
            }
            if(name.equals("sin")||name.equals("cos")||name.equals("tan")){
                Value x=sum();if(!take(')'))throw new Unsupported();return standardTrig(name,x,angle);
            }
            throw new Unsupported();
        }
    }

    /** Inverse trigonometry is exact only when a supported reference angle
     * reproduces the exact input. No nearest-angle approximation is allowed. */
    private static Value inverseTrig(String operation,Value value,Expression.Angle angle){
        int low=operation.equals("acos")?0:operation.equals("atan")?-75:-90;
        int high=operation.equals("acos")?180:operation.equals("atan")?75:90;
        String reference=operation.equals("asin")?"sin":operation.equals("acos")?"cos":"tan";
        for(int degree=low;degree<=high;degree+=15){
            try{
                Value candidate=standardTrig(reference,constant(new Rational(degree,1)),Expression.Angle.DEG);
                if(candidate.minus(value).pieces.isEmpty()){
                    if(angle==Expression.Angle.RAD)
                        return new Value().addTerm(PI,new Rational(degree,180));
                    if(angle==Expression.Angle.GRAD)
                        return constant(new Rational(degree*10,9));
                    return constant(new Rational(degree,1));
                }
            }catch(Unsupported unsupported){/* Reference angle not defined. */}
        }
        throw new Unsupported();
    }
    private static Rational floorRational(Rational r){
        BigInteger[] result=r.n.divideAndRemainder(r.d);
        if(r.n.signum()<0&&result[1].signum()!=0)result[0]=result[0].subtract(BigInteger.ONE);
        return new Rational(result[0],BigInteger.ONE);
    }
    private static Value exactRealFunction(String operation,Value input){
        if(operation.equals("sign"))return constant(new Rational(input.provenSign(),1));
        if(operation.equals("abs"))return input.provenSign()<0?input.neg():input;
        // Preserve the previous exact BigInteger rational path. Introducing
        // algebraic sign bounds must not weaken large-rational coverage.
        if(input.pieces.isEmpty()||(input.pieces.size()==1&&input.pieces.containsKey(CONST))){
            Rational rational=input.rational(),rounded;
            switch(operation){
                case "floor":rounded=floorRational(rational);break;
                case "ceil":rounded=floorRational(rational.neg()).neg();break;
                case "trunc":rounded=new Rational(rational.n.divide(rational.d),BigInteger.ONE);break;
                case "round":rounded=floorRational(rational.add(new Rational(1,2)));break;
                case "frac":rounded=rational.add(floorRational(rational).neg());break;
                default:throw new Unsupported();
            }
            return constant(rounded);
        }
        // floor/ceil/trunc/round/frac of surds use an integer certified by
        // a real-algebraic sign test. The approximation is never the proof.
        BigInteger integer;
        switch(operation){
            case "floor": integer=input.provenFloor();break;
            case "ceil": integer=input.neg().provenFloor().negate();break;
            case "trunc": integer=input.provenSign()<0?
                    input.neg().provenFloor().negate():input.provenFloor();break;
            case "round": integer=input.plus(constant(new Rational(1,2))).provenFloor();break;
            case "frac":return input.minus(constant(new Rational(input.provenFloor(),BigInteger.ONE)));
            default:throw new Unsupported();
        }
        return constant(new Rational(integer,BigInteger.ONE));
    }
    /** Exact output evaluated from the editor's structural AST, without
     * serializing and re-parsing the full user expression. Unsupported
     * expressions return null so the caller can use the numeric result.
     * No entire-expression string parser is called for MathI exact output.
     */
    public static String format(MathIODocument document,Expression.Angle angle,double expected,boolean mixed){
        return formatInternal(document,angle,expected,mixed,false);
    }
    public static String formatPhysical(MathIODocument document,Expression.Angle angle,double expected,boolean mixed){
        return formatInternal(document,angle,expected,mixed,true);
    }
    private static String formatInternal(MathIODocument document,Expression.Angle angle,double expected,boolean mixed,boolean physical){
        if(document==null||!Double.isFinite(expected))return null;
        try{
            if(document.sourceText().contains(LinearFractionInput.SEPARATOR))
                document=MathIODocument.parse(LinearFractionInput.normalize(document.sourceText()));
            Value exact=exactNode(document.root(),angle,physical);
            if(!Double.isFinite(exact.decimal())||
               Math.abs(exact.decimal()-expected)>1e-10*Math.max(1,Math.abs(expected)))return null;
            return physical?exact.displayPhysical(mixed):exact.display(mixed);
        }catch(RuntimeException unsupported){
            return null; // no serialized-expression fallback in MathI exact mode
        }
    }
    private static final class ExactToken {
        final String symbol;
        final Value value;
        ExactToken(String symbol,Value value){this.symbol=symbol;this.value=value;}
    }
    /** Lex the contents of an AST text leaf into exact operands/operators.
     * This keeps nPr/nCr and adjacent numbers structural; no full-expression
     * serialization or approximate numeric reconstruction is involved. */
    private static void exactTextTokens(String raw,Expression.Angle angle,
                                        java.util.List<ExactToken> into){
        java.util.regex.Matcher operation=java.util.regex.Pattern.compile("(?i)npr|ncr|[\uE1A0-\uE1A2]").matcher(raw);
        int start=0;
        while(operation.find()){
            String left=raw.substring(start,operation.start()).trim();
            if(!left.isEmpty())into.add(new ExactToken(null,exactLiteral(left,angle)));
            String symbol=operation.group().toLowerCase(java.util.Locale.ROOT);
            if(symbol.length()==1&&PhysicalPowerToken.isToken(symbol.charAt(0)))
                into.add(new ExactToken("owned-power",constant(new Rational(PhysicalPowerToken.exponent(symbol.charAt(0)),1))));
            else into.add(new ExactToken(symbol,null));
            start=operation.end();
        }
        String last=raw.substring(start).trim();
        if(!last.isEmpty())into.add(new ExactToken(null,exactLiteral(last,angle)));
    }
    private static Value exactLiteral(String text,Expression.Angle angle){
        Parser parser=new Parser(text,angle);
        Value result=parser.sum();parser.space();
        if(parser.pos!=parser.text.length())throw new Unsupported();
        return result;
    }
    private static Value exactNode(MathIODocument.Node node,Expression.Angle angle,boolean physical){
        if(node.type==MathIODocument.Type.TEXT){
            java.util.ArrayList<ExactToken> tokens=new java.util.ArrayList<>();
            exactTextTokens(node.literal,angle,tokens);
            return new ExactInfix(tokens).evaluate();
        }
        if(node.type==MathIODocument.Type.GROUP){
            if(node.children.size()!=1)throw new Unsupported();
            return exactNode(node.children.get(0),angle,physical);
        }
        if(node.type==MathIODocument.Type.SEQUENCE){
            java.util.ArrayList<ExactToken> tokens=new java.util.ArrayList<>();
            for(MathIODocument.Node child:node.children){
                if(child.type==MathIODocument.Type.TEXT){
                    exactTextTokens(child.literal,angle,tokens);
                }else if(child.type==MathIODocument.Type.OPERATOR){
                    tokens.add(new ExactToken(child.literal,null));
                }else if(child.type==MathIODocument.Type.TEMPLATE&&
                        child.templateKind==MathTemplateTree.Kind.POWER&&child.children.size()==1){
                    Value exponent=exactNode(child.children.get(0),angle,physical);
                    if(physical)tokens.add(new ExactToken("owned-power",exponent));
                    else {tokens.add(new ExactToken("^",null));tokens.add(new ExactToken(null,exponent));}
                }else tokens.add(new ExactToken(null,exactNode(child,angle,physical)));
            }
            return new ExactInfix(tokens).evaluate();
        }
        if(node.type!=MathIODocument.Type.FUNCTION&&node.type!=MathIODocument.Type.TEMPLATE)
            throw new Unsupported();
        if(node.type==MathIODocument.Type.TEMPLATE){
            switch(node.templateKind){
                case FRACTION:
                    if(node.children.size()!=2)throw new Unsupported();
                    return exactNode(node.children.get(0),angle,physical).divide(exactNode(node.children.get(1),angle,physical));
                case POWER:
                    if(node.children.size()!=2)throw new Unsupported();
                    return rationalPower(exactNode(node.children.get(0),angle,physical),
                        exactNode(node.children.get(1),angle,physical).rational());
                case MIXED:{
                    if(node.children.size()!=3)throw new Unsupported();
                    Rational w=exactNode(node.children.get(0),angle,physical).rational();
                    Rational n=exactNode(node.children.get(1),angle,physical).rational();
                    Rational d=exactNode(node.children.get(2),angle,physical).rational();
                    if(!w.integer()||!n.integer()||!d.integer()||n.n.signum()<0||
                       d.n.signum()<=0)throw new Unsupported();
                    Rational fraction=n.div(d);
                    return constant(w.n.signum()<0?w.add(fraction.neg()):w.add(fraction));
                }
                default:break;
            }
        }
        String heading=node.punctuation.length==0?"":node.punctuation[0];
        String name=heading.endsWith("(")?heading.substring(0,heading.length()-1):heading;
        if(node.children.size()==1){
            Value argument=exactNode(node.children.get(0),angle,physical);
            switch(name){
                case "sqrt":return squareRoot(argument);
                case "sin":case "cos":case "tan":return standardTrig(name,argument,angle);
                case "abs":return exactRealFunction("abs",argument);
                case "cbrt":{
                    Rational r=argument.rational();
                    if(r.n.abs().compareTo(BigInteger.valueOf(1_000_000_000L))>0||
                       r.d.compareTo(BigInteger.valueOf(1_000_000_000L))>0)throw new Unsupported();
                    long n=r.n.abs().longValueExact(),d=r.d.longValueExact();
                    long a=Math.round(Math.cbrt(n)),b=Math.round(Math.cbrt(d));
                    if(a*a*a!=n||b*b*b!=d)throw new Unsupported();
                    return constant(new Rational(r.n.signum()<0?-a:a,b));
                }
                case "ln":if(argument.rational().one())return constant(ZERO);throw new Unsupported();
                case "log":return constant(exactLog(constant(new Rational(10,1)),argument));
                case "logtwo":return constant(exactLog(constant(new Rational(2,1)),argument));
                case "asin":case "acos":case "atan":return inverseTrig(name,argument,angle);
                case "floor":case "ceil":case "trunc":case "round":case "frac":case "sign":
                    return exactRealFunction(name,argument);
                case "exp":if(argument.rational().zero())return constant(ONE);throw new Unsupported();
                case "pow10":return rationalPower(constant(new Rational(10,1)),argument.rational());
                default:throw new Unsupported();
            }
        }
        if(node.children.size()==2){
            Value first=exactNode(node.children.get(0),angle,physical);
            Value second=exactNode(node.children.get(1),angle,physical);
            if(name.equals("nroot")||name.equals("root")){
                Rational degree=first.rational();
                if(!degree.integer())throw new Unsupported();
                return degree.n.intValueExact()==2?squareRoot(second):integerRoot(second,degree.n.intValueExact());
            }
            if(name.equals("logab")||name.equals("log"))return constant(exactLog(first,second));
            if(name.equals("logb"))return constant(exactLog(second,first));
            if(name.equals("pow"))return rationalPower(first,second.rational());
            if(name.equals("gcd")||name.equals("lcm")||name.equals("mod")){
                Rational a=first.rational(),b=second.rational();
                if(!a.integer()||!b.integer())throw new Unsupported();
                if(a.n.abs().toString().length()>35||b.n.abs().toString().length()>35)
                    throw new Unsupported();
                if(name.equals("mod")){
                    if(b.n.signum()==0)throw new Unsupported();
                    // Java's integer remainder matches the numeric engine's
                    // truncation-toward-zero remainder, including negatives.
                    return constant(new Rational(a.n.remainder(b.n),BigInteger.ONE));
                }
                BigInteger gcd=a.n.abs().gcd(b.n.abs());
                if(name.equals("gcd"))return constant(new Rational(gcd,BigInteger.ONE));
                BigInteger lcm=gcd.signum()==0?BigInteger.ZERO:
                    a.n.divide(gcd).multiply(b.n).abs();
                return constant(new Rational(lcm,BigInteger.ONE));
            }
            if(name.equals("min")||name.equals("max")){
                int comparison=first.minus(second).provenSign();
                return (name.equals("min")?comparison<=0:comparison>=0)?first:second;
            }
        }
        throw new Unsupported();
    }
    private static final class ExactInfix {
        final java.util.List<ExactToken> tokens;int at;
        ExactInfix(java.util.List<ExactToken> tokens){this.tokens=tokens;}
        boolean take(String symbol){
            if(at<tokens.size()&&tokens.get(at).value==null&&tokens.get(at).symbol.equalsIgnoreCase(symbol)){
                at++;return true;
            }return false;
        }
        Value evaluate(){Value result=sum();if(at!=tokens.size())throw new Unsupported();return result;}
        Value sum(){Value a=term();for(;;){
            if(take("+"))a=a.plus(term());
            else if(take("-")||take("−"))a=a.minus(term());
            else return a;
        }}
        Value term(){Value a=permutation();for(;;){
            if(take("*")||take("×"))a=a.times(permutation());
            else if(take("/")||take("÷"))a=a.divide(permutation());
            else return a;
        }}
        Value permutation(){Value a=implicit();for(;;){
            if(take("npr"))a=exactCombinatoric("npr",a,implicit());
            else if(take("ncr"))a=exactCombinatoric("ncr",a,implicit());
            else return a;
        }}
        Value implicit(){Value a=unary();
            while(at<tokens.size()&&tokens.get(at).value!=null&&tokens.get(at).symbol==null)a=a.times(unary());
            return a;
        }
        Value unary(){if(take("+"))return unary();if(take("-")||take("−"))return unary().neg();return power();}
        Value power(){Value a=postfix();if(take("^"))return rationalPower(a,unary().rational());return a;}
        Value postfix(){Value a=atom();for(;;){
            if(at<tokens.size()&&"owned-power".equals(tokens.get(at).symbol))a=rationalPower(a,tokens.get(at++).value.rational());
            else if(take("!"))a=exactFactorial(a);
            else if(take("%"))a=a.times(constant(new Rational(1,100)));
            else return a;
        }}
        Value atom(){if(at>=tokens.size()||tokens.get(at).value==null||tokens.get(at).symbol!=null)throw new Unsupported();return tokens.get(at++).value;}
    }

    public static String formatPhysical(String expression,Expression.Angle angle,double expected,boolean mixed){
        if(expression==null||expression.length()>256||!Double.isFinite(expected))return null;
        try{return formatPhysical(MathIODocument.parse(expression),angle,expected,mixed);}
        catch(RuntimeException unsupported){return null;}
    }
    /** Returns a verified exact form, or null when exactness cannot be proved. */
    public static String format(String expression,Expression.Angle angle,double expected,boolean mixed){
        if(expression==null||expression.length()>256||!Double.isFinite(expected))return null;
        try{return format(MathIODocument.parse(expression),angle,expected,mixed);}
        catch(RuntimeException unsupported){return null;}
    }
}
