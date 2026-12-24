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
    private int ans=0;
    private boolean result=true;
    public BaseNCalculator(boolean cw){this.cw=cw;}
    public BaseNMath.Base base(){return base;}
    public String indicator(){switch(base){case BIN:return "Bin";case OCT:return "Oct";case HEX:return "Hex";default:return "Dec";}}
    public String expression(){return input.toString();}
    public BaseNMath.Base typingBase(){return result?base:operandBase();}
    public boolean showingResult(){return result;}
    public int value(){return ans;}
    public String answer(){return BaseNPhysical.pad(ans,base,cw);}
    public void clear(){input.setLength(0);result=true;ans=0;}
    public void clearEntry(){clear();}
    public void backspace(){if(result){input.setLength(0);result=false;return;}if(input.length()>0){int n=input.length();if(!cw&&n>=2&&input.charAt(n-1)==':')input.delete(n-2,n);else input.deleteCharAt(n-1);}}
    public void choose(BaseNMath.Base next){
        if(next==null)throw new IllegalArgumentException("Number base required");
        if(result)BaseNPhysical.checked(ans,next,cw);
        base=next;
        if(!result)input.setLength(0);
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
        int existing=result?continued.length():input.length();
        if(existing+token.length()>180)throw new IllegalArgumentException("Input is too long");
        if(result){
            input.setLength(0);
            if(op)input.append(continued);
            result=false;
        }
        input.append(value);
    }
    private BaseNMath.Base operandBase(){
        java.util.ArrayDeque<BaseNMath.Base> scopes=new java.util.ArrayDeque<>();
        BaseNMath.Base current=base;
        String text=input.toString().toUpperCase(Locale.ROOT);
        if(!cw){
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
        if(input.length()==0){result=true;return ans;}
        // Strict physical-calculator evaluation rather than the legacy extended
        // expression evaluator, which accepts non-Casio operators and wraparound.
        ans=BaseNPhysical.evaluate(input.toString(),base,cw,rememberedAnswer);
        result=true;
        return ans;
    }
}
