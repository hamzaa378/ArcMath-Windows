package com.novacalc.app.math;

import java.util.Locale;

/** Offline Base-N application model, independently testable without Android.
 * ES: 16-bit binary / 32-bit other bases; CW: 32-bit all bases.
 * The calculator display and all keypresses are managed here rather than in a modal form.
 */
public final class BaseNCalculator {
    private final boolean cw;
    private BaseNMath.Base base=BaseNMath.Base.DEC;
    private final StringBuilder input=new StringBuilder();
    private int ans=0,cursor=0,historyIndex=-1;
    private record History(String expression,int result,BaseNMath.Base base){}
    private final java.util.ArrayList<History> history=new java.util.ArrayList<>();
    public int cursor(){return cursor;}
    public int historyIndex(){return historyIndex<0?history.size():historyIndex;}
    public int historySize(){return history.size();}
    public void clearHistory(){history.clear();historyIndex=-1;}
    public String displayExpression(){
        String raw=result?input.toString():input.substring(0,cursor)+(inputLimitWarning()?"■":"│")+input.substring(cursor);
        return raw.replace("D:","d").replace("H:","h").replace("B:","b").replace("O:","o")
            .replace("@X","x").replace("@Y","y").replace("@Z","z").replace("@","")
            .replace("NOT(","Not(").replace("NEG(","Neg(").replace("ANS","Ans")
            .replace(" AND "," and ").replace(" OR "," or ").replace(" XOR "," xor ").replace(" XNOR "," xnor ")
            .replace("*","×").replace("/","÷");
    }
    private static final String[] ATOMIC={" AND "," OR "," XOR "," XNOR ","NOT(","NEG(","ANS"};
    /** Calculator command count; prefix and register tokens are not two Java bytes.
     * Replay storage is only an estimate because the actual firmware encoding
     * is not documented. The ES calculation input bound itself is 99 bytes. */
    static int inputBytes(String value){
        int units=0;
        for(int p=0;p<value.length();){
            int consumed=0;
            for(String token:ATOMIC)if(value.regionMatches(true,p,token,0,token.length())){consumed=token.length();break;}
            if(consumed==0&&p+1<value.length()&&(value.charAt(p)=='@'||value.charAt(p+1)==':'))consumed=2;
            if(consumed!=0){units++;p+=consumed;}
            else {if(!Character.isWhitespace(value.charAt(p)))units++;p++;}
        }
        return units;
    }
    public boolean inputLimitWarning(){return !cw&&inputBytes(input.toString())>=89;}
    private int left(int p){
        for(String token:ATOMIC)if(p>=token.length()&&input.substring(p-token.length(),p).equals(token))return p-token.length();
        return p>=2&&(input.charAt(p-1)==':'||input.charAt(p-2)=='@')?p-2:Math.max(0,p-1);
    }
    private int right(int p){
        for(String token:ATOMIC)if(input.indexOf(token,p)==p)return p+token.length();
        return p+1<input.length()&&(input.charAt(p)=='@'||input.charAt(p+1)==':')?p+2:Math.min(input.length(),p+1);
    }
    public void jump(boolean end){if(!result)cursor=end?input.length():0;}
    public void move(int direction){
        if(result){result=false;cursor=direction<0?input.length():0;return;}
        cursor=direction<0?left(cursor):right(cursor);
    }
    public boolean replay(int direction){
        if(history.isEmpty())return false;
        int next=historyIndex<0?(direction<0?history.size()-1:0):Math.max(0,Math.min(history.size()-1,historyIndex+direction));
        History h=history.get(next);historyIndex=next;input.setLength(0);input.append(h.expression());
        cursor=input.length();ans=h.result();base=h.base();result=true;return true;
    }
    private boolean result=true;
    public BaseNCalculator(boolean cw){this.cw=cw;}
    public BaseNMath.Base base(){return base;}
    public String indicator(){switch(base){case BIN:return "Bin";case OCT:return "Oct";case HEX:return "Hex";default:return "Dec";}}
    public String expression(){return input.toString();}
    public BaseNMath.Base typingBase(){return result?base:operandBase();}
    public boolean showingResult(){return result;}
    public int value(){return ans;}
    public String answer(){return BaseNPhysical.pad(ans,base,cw);}
    public void clear(){input.setLength(0);cursor=0;historyIndex=-1;result=true;ans=0;}
    public void clearEntry(){clear();}
    public void backspace(){
        if(result){result=false;cursor=input.length();}
        if(cursor>0){int start=left(cursor);input.delete(start,cursor);cursor=start;}
    }
    public void choose(BaseNMath.Base next){
        if(next==null)throw new IllegalArgumentException("Number base required");
        if(result)BaseNPhysical.checked(ans,next,cw);
        base=next;
        if(!result){input.setLength(0);cursor=0;}
        result=true;
    }
    public void cycle(){
        switch(base){case DEC:choose(BaseNMath.Base.HEX);break;
            case HEX:choose(BaseNMath.Base.BIN);break;
            case BIN:choose(BaseNMath.Base.OCT);break;
            default:choose(BaseNMath.Base.DEC);}
    }
    public void insert(String token){insert(token,true);}
    /** Idle CW entry has no prior displayed result to continue. */
    public void insert(String token,boolean continueResult){
        if(token==null||token.isEmpty())return;
        String value=token.toUpperCase(Locale.ROOT);
        if(value.equals(".")||value.equals("×10ˣ")||value.equals("^"))
            throw new IllegalArgumentException("Fractions and exponents are not supported in Base-N");
        // Mixed-base prefix operands use their own radix, not the active LCD base.
        // Example: binary 11 + h(10) must accept the hex digits within h(...).
        BaseNMath.Base typingBase=typingBase();
        if(value.length()==1&&Character.digit(value.charAt(0),16)>=0&&
                Character.digit(value.charAt(0),typingBase.radix)<0)
            throw new IllegalArgumentException("Digit "+value+" is not valid in "+typingBase);
        boolean op=value.equals("+")||value.equals("-")||value.equals("*")||value.equals("/")||
                value.equals(" AND ")||value.equals(" OR ")||value.equals(" XOR ")||value.equals(" XNOR ");
        // Reject an overlong key token before changing the result flag or
        // replacing the previous calculation. Failed input is atomic.
        String continued=result&&op&&continueResult?answer():"";
        if(!cw){
            String prior=result?continued:input.toString();
            // As on the ordinary ES expression editor, a key beyond the
            // documented limit is ignored and the existing draft remains usable.
            if(inputBytes(prior)+inputBytes(value)>99)return;
        }else{
            // Retain the existing CW software guard; total firmware byte
            // capacity is not explicitly stated by the target CW manual.
            int existing=result?continued.length():input.length();
            if(existing+token.length()>180)throw new IllegalArgumentException("Input is too long");
        }
        if(result){
            input.setLength(0);
            if(op)input.append(continued);
            cursor=input.length();result=false;
        }
        input.insert(cursor,value);cursor+=value.length();historyIndex=-1;
    }
    private BaseNMath.Base operandBase(){
        java.util.ArrayDeque<BaseNMath.Base> scopes=new java.util.ArrayDeque<>();
        BaseNMath.Base current=base;
        String text=input.substring(0,cursor).toUpperCase(Locale.ROOT);
        {
            int p=text.lastIndexOf(':');
            if(p>0){
                BaseNMath.Base prefix=switch(text.charAt(p-1)){case 'D'->BaseNMath.Base.DEC;case 'H'->BaseNMath.Base.HEX;case 'B'->BaseNMath.Base.BIN;case 'O'->BaseNMath.Base.OCT;default->base;};
                boolean digits=true;for(int i=p+1;i<text.length();i++)if(Character.digit(text.charAt(i),prefix.radix)<0){digits=false;break;}
                if(digits)return prefix;
            }
        }
        for(int i=0;i<text.length();i++){
            char ch=text.charAt(i);
            if(ch=='('){
                scopes.push(current);
                if(i>0){
                    char prefix=text.charAt(i-1);
                    if(prefix=='D')current=BaseNMath.Base.DEC;
                    else if(prefix=='H')current=BaseNMath.Base.HEX;
                    else if(prefix=='B')current=BaseNMath.Base.BIN;
                    else if(prefix=='O')current=BaseNMath.Base.OCT;
                }
            }else if(ch==')'&&!scopes.isEmpty())current=scopes.pop();
        }
        return current;
    }
    public int execute(){return execute(ans);}
    public int execute(Integer rememberedAnswer){
        return execute(rememberedAnswer,java.util.Map.of());
    }
    public int execute(Integer rememberedAnswer,java.util.Map<String,Complex> vars){
        if(input.length()==0){result=true;return ans;}
        // Strict physical-calculator evaluation rather than the legacy extended
        // expression evaluator, which accepts non-Casio operators and wraparound.
        ans=BaseNPhysical.evaluate(input.toString(),base,cw,rememberedAnswer,vars);
        result=true;
        history.add(new History(input.toString(),ans,base));
        if(!cw){
            int bytes=0;for(History h:history)bytes+=inputBytes(h.expression())+5;
            while(history.size()>1&&bytes>200){bytes-=inputBytes(history.remove(0).expression())+5;}
        }else if(history.size()>50)history.remove(0);
        historyIndex=history.size()-1;
        return ans;
    }
}
