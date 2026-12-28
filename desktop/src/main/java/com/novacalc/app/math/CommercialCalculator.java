package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/** Independent, top-level desk calculator engine. Never touches ES/CW or
 * Enhanced scientific expression state. Reference targets: 12-digit,
 * 150-step Casio DJ-120D and MJ-12D (not Plus or MJ-120D variants).
 * No Casio intellectual property assets are distributed here.
 */
public final class CommercialCalculator {
    public enum Model { DJ_120D, MJ_12D }
    // Preserve historical serialized names A/B/C/INDIAN. C is a legacy
    // compatibility preset, not a seventh physical DISP setting.
    public enum Grouping { A, B, C, INDIAN, RAISED, RAISED_INDIAN, RAISED_COMMA }
    private static final Grouping[] PHYSICAL_FORMATS={Grouping.RAISED,Grouping.A,
        Grouping.RAISED_INDIAN,Grouping.INDIAN,Grouping.RAISED_COMMA,Grouping.B};
    public static Grouping[] physicalFormats(){return PHYSICAL_FORMATS.clone();}
    private static boolean arithmetic(String op){return "+".equals(op)||"-".equals(op)||"×".equals(op)||"÷".equals(op);}
    public enum Round { F, CUT, UP, NEAREST }
    public static final int MAX_DIGITS=12;
    public static final int MAX_REVIEW_STEPS=150;
    private static final MathContext MC=new MathContext(28,RoundingMode.HALF_UP);
    public static final class Step {
        public final String value,key,result;
        public final boolean constantRepeat;
        public Step(String value,String key){this(value,key,value);}
        public Step(String value,String key,String result){this(value,key,result,false);}
        public Step(String value,String key,String result,boolean constantRepeat){this.value=value;this.key=key;this.result=result;this.constantRepeat=constantRepeat;}
        public String toString(){return ("=".equals(key)?result:value)+" "+key;}
    }
    private final Model model;
    private BigDecimal accumulator=BigDecimal.ZERO;
    private BigDecimal memory=BigDecimal.ZERO;
    private BigDecimal grandTotal=BigDecimal.ZERO;
    private BigDecimal lastOperand=BigDecimal.ZERO;
    private BigDecimal lastLeft=BigDecimal.ZERO;
    private BigDecimal markupCost=BigDecimal.ZERO;
    private BigDecimal markupProfit=BigDecimal.ZERO;
    private String entry="0";
    private String pending="";
    private String lastOperator="";
    private String error="";
    private boolean replaceEntry=true,finalized=false,hasInput=false,markingUp=false;
    private boolean gtLast=false,mrcLast=false,markupResult=false;
    private Grouping grouping=Grouping.A,alternateGrouping=Grouping.INDIAN;
    private boolean alternateDisplay=false;
    private Round rounding=Round.F;
    private int decimalPlaces=-1; // MJ has no mechanical selector; DJ initializes a concrete detent.
    private final List<Step> steps=new ArrayList<>();
    private int reviewIndex=-1;
    private boolean correcting=false;
    public enum CorrectionFocus { NONE, VALUE, COMMAND }
    private CorrectionFocus correctionFocus=CorrectionFocus.NONE;
    private boolean goToPending=false;
    private String goToDigits="";
    private String correctionEntry="", correctionOperation="";
    private int lastResultCount=0;
    private int totalSteps=0;
    // Register clear watermarks refer to the current tape, not previous AC-cleared tapes.
    private int gtSince=0,memorySince=0;
    private boolean detachedRecall=false;
    // Physical DISP format setup: AC, hold DISP, choose format with arrows,
    // DISP to commit first and second formats. It is independent per model.
    private boolean afterAc=false;
    private boolean displaySetup=false;
    private int displaySetupSlot=0;
    private Grouping displayCandidate=Grouping.A, firstDisplayCandidate=Grouping.A;

    public CommercialCalculator(Model model){if(model==null)throw new IllegalArgumentException("model");this.model=model;if(model==Model.DJ_120D)decimalPlaces=2;}
    public Model model(){return model;}
    public String entry(){return entry;}
    public String pending(){return pending;}
    public boolean error(){return !error.isEmpty();}
    public String errorMessage(){return error;}
    public BigDecimal value(){return numeric();}
    public BigDecimal memory(){return memory;}
    public BigDecimal grandTotal(){return grandTotal;}
    public int totalRecordedSteps(){return totalSteps;}
    public List<Step> reviewableSteps(){
        if(model==Model.MJ_12D&&totalSteps>MAX_REVIEW_STEPS)return Collections.emptyList();
        return Collections.unmodifiableList(steps.subList(0,Math.min(MAX_REVIEW_STEPS,steps.size())));
    }
    public int reviewIndex(){return reviewIndex;}
    public boolean correcting(){return correcting;}
    public CorrectionFocus correctionFocus(){return correcting?correctionFocus:CorrectionFocus.NONE;}
    public boolean awaitingGoTo(){return goToPending;}
    /** Review starts only after a completed calculation (Casio manual). */
    public boolean canReview(){return finalized && !error() && !reviewableSteps().isEmpty();}
    /** Software equivalent of the recessed rear MEMORY CLEAR button.
     * Unlike AC, this clears the independent memory and grand total too.
     * It affects only this commercial model instance. */
    public void resetRearMemoryButton(){
        clearAll();
        memory=BigDecimal.ZERO;
        grandTotal=BigDecimal.ZERO;
        markupCost=BigDecimal.ZERO;
        markupProfit=BigDecimal.ZERO;
        grouping=Grouping.A;
        alternateGrouping=Grouping.INDIAN;
        alternateDisplay=false;
        // Rounding and decimal selectors are mechanical: a rear memory
        // button cannot move them. Retain their physical positions.
        lastResultCount=0;
        displaySetup=false;displaySetupSlot=0;displayCandidate=Grouping.A;
        afterAc=false;
    }
    public boolean isDisplaySetup(){return displaySetup;}
    public int displaySetupSlot(){return displaySetup?displaySetupSlot:-1;}
    public Grouping displaySetupCandidate(){return displayCandidate;}
    public String indicator(){return indicator(true);}
    public String indicator(boolean showCommand){
        if(displaySetup)return "SET "+(displaySetupSlot+1)+" "+displayCandidate.name();
        if(error())return "E";
        if(goToPending)return "GO TO "+(goToDigits.isEmpty()?"___":goToDigits);
        if(reviewIndex>=0){
            Step reviewed=steps.get(reviewIndex);
            boolean answer="=".equals(reviewed.key)||"%".equals(reviewed.key);
            Step physical=activeStep();
            return String.format(java.util.Locale.US,"%02d REV%s%s%s%s%s",reviewIndex+1,
                    correcting?" CRT":"",answer?" ANS":"",
                    physical.key.isEmpty()||answer||!showCommand?"":" "+physical.key,
                    memory.signum()==0?"":" M",grandTotal.signum()==0?"":" GT");
        }
        // Once a result is finalized, the LCD identifies the result step
        // itself, not a fictitious next step. The next step number only
        // appears while entering a continuation.
        int shownStep=finalized&&totalSteps>0?totalSteps:totalSteps+1;
        return String.format(java.util.Locale.US,"%02d%s%s%s",Math.min(999,shownStep),
                pending.isEmpty()?"":" "+pending,memory.signum()==0?"":" M",grandTotal.signum()==0?"":" GT");
    }
    public Grouping grouping(){return alternateDisplay?alternateGrouping:grouping;}
    public Round rounding(){return rounding;}
    public int decimalPlaces(){return decimalPlaces;}
    public void setGrouping(Grouping g){if(g==null)throw new IllegalArgumentException(); grouping=g;alternateDisplay=false;}
    public void setAlternateGrouping(Grouping g){if(g==null)throw new IllegalArgumentException();alternateGrouping=g;}
    public void setRounding(Round r){if(model!=Model.DJ_120D||r==null)throw new IllegalArgumentException("DJ-only rounding switch");rounding=r;if(decimalPlaces==-1)decimalPlaces=2;}
    public void setDecimals(int n){
        if(model!=Model.DJ_120D||n < -2||n>4)throw new IllegalArgumentException("DJ decimals: ADD2=-2, 0..4");
        // Legacy programmatic F selected the equivalent rounding switch,
        // it was never a physical decimal-selector position.
        if(n==-1){rounding=Round.F;if(decimalPlaces==-1)decimalPlaces=2;return;}
        decimalPlaces=n;
    }
    public void press(String key){
        if(key==null)return;
        if("DISP HOLD".equals(key)){
            if(afterAc&&!error()){
                displaySetup=true;displaySetupSlot=0;displayCandidate=physicalPreset(grouping);
                afterAc=false;exitReview();
            }
            return;
        }
        if(displaySetup){
            if("▲".equals(key)||"▼".equals(key)){
                int step="▲".equals(key)?-1:1;
                int at=java.util.Arrays.asList(PHYSICAL_FORMATS).indexOf(displayCandidate);
                displayCandidate=PHYSICAL_FORMATS[Math.floorMod(at+step,PHYSICAL_FORMATS.length)];
            }else if("DISP".equals(key)){
                if(displaySetupSlot==0){
                    firstDisplayCandidate=displayCandidate;
                    displaySetupSlot=1;displayCandidate=physicalPreset(alternateGrouping);
                }else{
                    grouping=firstDisplayCandidate;alternateGrouping=displayCandidate;
                    alternateDisplay=false;displaySetup=false;
                }
            }else if("C".equals(key)||"AC".equals(key)){
                displaySetup=false;
                if("AC".equals(key))clearAll();
            }
            return;
        }
        if(!"AC".equals(key))afterAc=false;
        // Once a new calculation starts, = must not unexpectedly redisplay
        // the profit from a preceding MU calculation.
        if(markupResult&&!("=".equals(key)||"MU".equals(key)||"DISP".equals(key)))
            markupResult=false;
        // A second MRC or GT press clears that register only if it is consecutive.
        if(!"MRC".equals(key))mrcLast=false;
        if(!"GT".equals(key))gtLast=false;
        if(goToPending){
            if("GO TO".equals(key)){
                if(!goToDigits.isEmpty())goTo(Integer.parseInt(goToDigits));
                goToPending=false;goToDigits="";return;
            }
            if("C".equals(key)||"AC".equals(key)){goToPending=false;goToDigits="";if("C".equals(key))return;}
            else if(key.length()==1&&Character.isDigit(key.charAt(0))){
                if(goToDigits.length()<3)goToDigits+=key;
                return;
            }else{return;}
        }
        if(error()&&!"AC".equals(key)&&!"C".equals(key))return;
        if(key.matches("[0-9]+")&& key.length()<=3){
            if("000".equals(key)&&model==Model.MJ_12D)return;
            digit(key);return;
        }
        switch(key){
            case ".":point();break;
            case "00":digit("00");break;
            case "000":if(model==Model.DJ_120D)digit("000");break;
            case "C":clearEntry();break;
            case "AC":clearAll();break;
            case "▶":backspace();break;
            case "+/-":sign();break;
            case "+":case "-":case "×":case "÷":operator(key);break;
            case "=":equalsKey();break;
            case "%":percent();break;
            case "√":root();break;
            case "M+":case "M-":memoryAdd(key);break;
            case "MRC":recall();break;
            case "GT":grandTotalKey();break;
            case "MU":markup();break;
            case "DISP":alternateDisplay=!alternateDisplay;break;
            case "▲":reviewStep(-1);break;
            case "▼":reviewStep(1);break;
            case "AUTO REVIEW":reviewStep(1);break; // UI drives timed replay.
            case "GO TO":if(model==Model.DJ_120D&&!error()&&finalized&&!steps.isEmpty()){
                goToPending=true;goToDigits="";
            }break;
            case "CORRECT":toggleCorrection();break;
            default:throw new IllegalArgumentException("Unsupported commercial key: "+key);
        }
    }
    private void digit(String text){
        if(correcting){
            correctionFocus=CorrectionFocus.VALUE;
            if(enteredDigitCount(correctionEntry)+text.length()<=MAX_DIGITS)correctionEntry+=text;
            return;
        }
        exitReview();
        if(replaceEntry||finalized){entry="0";replaceEntry=false;finalized=false;hasInput=false;detachedRecall=false;}
        if(entry.equals("0")){
            if(text.matches("0+")){hasInput=true;return;}
            entry=text;
        } else if(entry.equals("-0"))entry="-"+text;
        else entry+=text;
        // The 12-digit physical input limit counts actual entered digits,
        // including zeros after a decimal point (not just significant digits).
        // Reject overflow without truncating a multi-zero key into a partial key.
        if(enteredDigitCount(entry)>MAX_DIGITS){entry=entry.substring(0,entry.length()-text.length());return;}
        hasInput=true;gtLast=false;mrcLast=false;
    }
    private void point(){
        if(correcting){correctionFocus=CorrectionFocus.VALUE;if(!correctionEntry.contains("."))correctionEntry+=(correctionEntry.isEmpty()?"0.":".");return;}
        exitReview();
        if(replaceEntry||finalized){entry="0";replaceEntry=false;finalized=false;detachedRecall=false;}
        if(!entry.contains("."))entry+=".";
        hasInput=true;
    }
    private void sign(){
        if(correcting){correctionFocus=CorrectionFocus.VALUE;correctionEntry=correctionEntry.startsWith("-")?correctionEntry.substring(1):"-"+correctionEntry;return;}
        exitReview();entry=entry.startsWith("-")?entry.substring(1):"-"+entry;replaceEntry=false;finalized=false;hasInput=true;
    }
    private void backspace(){
        if(correcting){correctionFocus=CorrectionFocus.VALUE;if(!correctionEntry.isEmpty())correctionEntry=correctionEntry.substring(0,correctionEntry.length()-1);return;}
        exitReview();if(finalized||replaceEntry&&!hasInput)return;
        if(entry.length()<=1||(entry.length()==2&&entry.startsWith("-")))entry="0";
        else entry=entry.substring(0,entry.length()-1);
        hasInput=!entry.equals("0");
    }
    private void clearEntry(){overflowDigits="";
        if(reviewIndex>=0){exitReview();return;}
        error="";entry="0";replaceEntry=false;finalized=false;hasInput=false;markingUp=false;
    }
    private void clearAll(){overflowDigits="";
        displaySetup=false;afterAc=true;
        error="";accumulator=BigDecimal.ZERO;entry="0";pending="";lastOperator="";
        lastOperand=BigDecimal.ZERO;lastLeft=BigDecimal.ZERO;replaceEntry=true;finalized=false;hasInput=false;markingUp=false;
        steps.clear();totalSteps=0;gtSince=memorySince=0;detachedRecall=false;exitReview();gtLast=false;mrcLast=false;markupResult=false;
        // Physical AC leaves independent memory and Grand Total intact.
    }
    private void operator(String op){
        if(correcting){correctionFocus=CorrectionFocus.COMMAND;correctionOperation=op;return;}
        exitReview();markingUp=false;
        BigDecimal right=numericFor(pending.isEmpty()?op:pending);
        if(pending.isEmpty()||finalized){
            accumulator=right;
            lastOperator="";lastOperand=BigDecimal.ZERO;lastLeft=BigDecimal.ZERO;
            // A fresh calculation records its initial operand; continuation
            // from a completed answer must not insert a duplicate operand
            // into the 150-step review ledger. The answer is already a step.
            if(!finalized||detachedRecall)record(raw(right),"");
            detachedRecall=false;
        }else if(hasInput){
            BigDecimal candidate=applyResultRounding(compute(accumulator,right,pending),pending);
            if(error()||!checkAndSet(candidate))return;
            lastLeft=accumulator;lastOperand=right;lastOperator=pending;
            record(raw(right),pending);accumulator=candidate;
        }
        if(error()||!checkAndSet(accumulator))return;
        entry=raw(accumulator);pending=op;replaceEntry=true;finalized=false;hasInput=false;gtLast=false;
    }
    private void equalsKey(){
        if(correcting)return; // Only CORRECT commits the physical edit.
        // Casio MU sequence: 120 MU 25 % = => selling price 160, then profit 40.
        // Profit inspection is not counted as a second sale in Grand Total.
        if(markupResult){
            entry=raw(markupProfit);replaceEntry=true;finalized=true;hasInput=false;
            markupResult=false;recordResult(entry,"=",markupProfit);
            return;
        }
        exitReview();String resultOp=pending.isEmpty()?lastOperator:pending;
        BigDecimal right=numericFor(resultOp);BigDecimal result=right;
        if(!pending.isEmpty()){
            if(hasInput){
                lastOperand=right;lastOperator=pending;lastLeft=accumulator;
                result=compute(accumulator,right,pending);
                if(error())return;
                record(raw(right),pending);
            }else{
                // A second command after a completed operand then = ends
                // the already calculated subtotal. Do not append an
                // imaginary zero or previous calculation's operand.
                result=accumulator;resultOp=lastOperator;
            }
        }else if(!lastOperator.isEmpty()&&(finalized||hasInput)){
                        // Real business calculators reuse the constant on subsequent '='.
            // For multiplication the left operand is constant; for +,-,/ the right is.
            if(finalized){
                if(detachedRecall){record(raw(right),"");record(raw(lastOperand),lastOperator);}
                result=compute(right,lastOperand,lastOperator);
            }else{
                result="×".equals(lastOperator)?compute(lastLeft,right,lastOperator):
                        compute(right,lastOperand,lastOperator);
                appendStep(new Step(raw(right),lastOperator,raw(right),true));
            }
        }else{record(raw(right),"");}
        result=applyResultRounding(result,resultOp);
        if(error()||!checkAndSet(result))return;
        BigDecimal nextGrand=grandTotal.add(result,MC);
        if(!checkRegister(nextGrand,"Grand Total"))return;
        recordResult(raw(result),"=",result);
        entry=raw(result);accumulator=result;pending="";replaceEntry=true;finalized=true;hasInput=false;detachedRecall=false;
        grandTotal=nextGrand;lastResultCount++;gtLast=false;markupResult=false;
    }
    private void percent(){
        if(correcting)return;
        exitReview();BigDecimal percentValue=numericFor("×");
        BigDecimal fraction=percentValue.divide(BigDecimal.valueOf(100),MC);
        BigDecimal result;
        switch(pending){
            case "+":result=accumulator.add(accumulator.multiply(fraction,MC),MC);break;
            case "-":result=accumulator.subtract(accumulator.multiply(fraction,MC),MC);break;
            case "×":result=accumulator.multiply(fraction,MC);break;
            case "÷":if(fraction.signum()==0){fail("Division by zero");return;}result=accumulator.divide(fraction,MC);break;
            default:result=fraction;
        }
        if(markingUp){
            BigDecimal margin=fraction;
            if(BigDecimal.ONE.subtract(margin).signum()==0){fail("MU margin 100%");return;}
            result=markupCost.divide(BigDecimal.ONE.subtract(margin),MC);
            markupProfit=result.subtract(markupCost,MC);markupResult=true;markingUp=false;
        }
        result=applyResultRounding(result,pending);
        if(!checkAndSet(result))return;
        BigDecimal nextGrand=grandTotal.add(result,MC);
        if(!checkRegister(nextGrand,"Grand Total"))return;
        if(!pending.isEmpty())record(raw(percentValue),pending);else record(raw(percentValue),"");
        recordResult(raw(result),"%",result);entry=raw(result);accumulator=result;pending="";replaceEntry=true;finalized=true;hasInput=false;detachedRecall=false;
        grandTotal=nextGrand;lastResultCount++;
    }
    private void markup(){
        if(markupResult){entry=raw(markupProfit);markupResult=false;replaceEntry=true;return;}
        if(markingUp){press("%");return;}
        markupCost=numeric();
        record(raw(markupCost),"MU");
        markingUp=true;replaceEntry=true;finalized=false;entry="0";hasInput=false;
    }
    private void root(){
        BigDecimal n=numeric();if(n.signum()<0){fail("Square root of negative value");return;}
        BigDecimal result=applyResultRounding(n.sqrt(MC),"√");
        if(!checkAndSet(result))return;
        if(!pending.isEmpty()){
            // Unary transform applies to the active right operand, not the
            // accumulator. The next command commits its transformed value.
            entry=raw(result);replaceEntry=true;finalized=false;hasInput=true;
            return;
        }
        lastOperator="";lastOperand=BigDecimal.ZERO;lastLeft=BigDecimal.ZERO;
        record(raw(n),"");recordResult(raw(result),"√",result);entry=raw(result);replaceEntry=true;finalized=true;hasInput=false;
    }
    private void memoryAdd(String key){
        BigDecimal n=numeric();
        if(!pending.isEmpty())n=compute(accumulator,n,pending);
        n=applyResultRounding(n,pending);
        if(error()||!checkAndSet(n))return;
        BigDecimal nextMemory=key.equals("M+")?memory.add(n,MC):memory.subtract(n,MC);
        if(!checkRegister(nextMemory,"Independent memory"))return;
        memory=nextMemory;
        record(raw(numeric()),pending);recordResult(raw(n),key,n);pending="";entry=raw(n);detachedRecall=false;mrcLast=false;replaceEntry=true;finalized=true;hasInput=false;
    }
    private void recall(){
        if(mrcLast){memory=BigDecimal.ZERO;memorySince=steps.size();mrcLast=false;entry="0";detachedRecall=pending.isEmpty();return;}
        if(!checkAndSet(memory))return;
        entry=raw(memory);replaceEntry=true;finalized=pending.isEmpty();hasInput=!pending.isEmpty();detachedRecall=finalized;mrcLast=true;
    }
    private void grandTotalKey(){
        if(gtLast){grandTotal=BigDecimal.ZERO;gtSince=steps.size();entry="0";detachedRecall=pending.isEmpty();gtLast=false;return;}
        if(!checkAndSet(grandTotal))return;
        entry=raw(grandTotal);replaceEntry=true;finalized=pending.isEmpty();hasInput=!pending.isEmpty();detachedRecall=finalized;gtLast=true;
    }
    private BigDecimal numeric(){return numericFor(pending);}
    private static boolean multiplyOrDivide(String operation){return "×".equals(operation)||"÷".equals(operation);}
    private BigDecimal numericFor(String operation){
        try{
            BigDecimal n=new BigDecimal(entry.isEmpty()?"0":entry);
            if(decimalPlaces==-2&&!multiplyOrDivide(operation)&&!entry.contains(".")&&!finalized&&!replaceEntry)return n.movePointLeft(2);
            return n;
        }catch(NumberFormatException e){return BigDecimal.ZERO;}
    }
    private BigDecimal compute(BigDecimal l,BigDecimal r,String operation){
        try{
            switch(operation){
                case "+":return l.add(r,MC);
                case "-":return l.subtract(r,MC);
                case "×":return l.multiply(r,MC);
                case "÷":if(r.signum()==0){fail("Division by zero");return BigDecimal.ZERO;}return l.divide(r,MC);
                default:return r;
            }
        }catch(ArithmeticException ex){fail("Arithmetic error");return BigDecimal.ZERO;}
    }
    /** DJ's physical selectors affect displayed and subsequently reused finalized values.
     * F is unrounded. ADD2 is a currency addition/subtraction mode, not a multiplicative scaling mode. */
    private BigDecimal applyResultRounding(BigDecimal value,String operation){
        // Explicit software safety horizon, far outside the 12-digit LCD.
        // Prevent arbitrarily large decimal scales during repeated division.
        if((long)value.precision()-value.scale() < -9970L)value=BigDecimal.ZERO;
        if(model!=Model.DJ_120D||rounding==Round.F||decimalPlaces==-2&&multiplyOrDivide(operation))return value;
        int places=decimalPlaces==-2?2:decimalPlaces;
        if(places<0)return value;
        RoundingMode rm=rounding==Round.CUT?RoundingMode.DOWN:
                rounding==Round.UP?RoundingMode.UP:RoundingMode.HALF_UP;
        return value.setScale(Math.min(places,availableDecimals(value)),rm);
    }
    private static int availableDecimals(BigDecimal n){
        return Math.max(0,MAX_DIGITS-Math.max(1,n.precision()-n.scale()));
    }
    private String overflowDigits="";
    private boolean checkAndSet(BigDecimal value){
        if(value.abs().compareTo(new BigDecimal("1000000000000"))>=0){
            fail("12-digit overflow");
            // Both original manuals show a scaled mantissa and a separate E
            // annunciator for 999999999999+1, not a bare E.
            overflowDigits=raw(value.movePointLeft(12).round(new MathContext(12,RoundingMode.DOWN)));
            if(!overflowDigits.contains("."))overflowDigits+=".";
            return false;
        }
        return true;
    }
    private boolean checkRegister(BigDecimal value,String register){
        if(checkAndSet(value))return true;
        // Generic manufacturer guidance documents E on register overflow;
        // exact post-error contents on original models are unverified. Keep
        // the last valid register, rather than silently storing 13 digits.
        error=register+" overflow";return false;
    }
    private void fail(String why){overflowDigits="";error=why;entry="0";pending="";replaceEntry=true;steps.clear();totalSteps=0;gtSince=memorySince=0;detachedRecall=false;exitReview();}
    private static int enteredDigitCount(String v){return v.replace("-","").replace(".","").length();}
    private static int significantDigitCount(String v){return v.replace("-","").replace(".","").replaceFirst("^0+(?!$)","").length();}
    private static String raw(BigDecimal n){
        BigDecimal v=n.stripTrailingZeros();
        // A nonzero result can be invisible on the physical LCD yet remain
        // in the internal arithmetic/GT/independent memory. The persisted
        // form must not expand hundreds of leading fractional zeros.
        long plainLength=(long)v.precision()+Math.max(0L,-(long)v.scale())+Math.max(0L,(long)v.scale()-v.precision())+3;
        return plainLength>120?v.toString():v.toPlainString();
    }
    private static BigDecimal stateDecimal(String s){
        BigDecimal v=new BigDecimal(s);
        if(v.precision()>128||v.scale()>10000||v.scale()<-128||v.precision()-(long)v.scale()>14)
            throw new NumberFormatException("Commercial decimal state outside supported representation");
        return v;
    }
    private void appendStep(Step step){
        if(totalSteps<Integer.MAX_VALUE)totalSteps++;
        if(steps.size()<MAX_REVIEW_STEPS)steps.add(step);
    }
    private void record(String value,String key){appendStep(new Step(value,key));}
    private void recordResult(String value,String key,BigDecimal result){appendStep(new Step(value,key,raw(result)));}
    private void exitReview(){reviewIndex=-1;correcting=false;correctionFocus=CorrectionFocus.NONE;correctionEntry="";correctionOperation="";goToPending=false;goToDigits="";}
    /** AUTO REVIEW always begins with the first historical step, even if
     * manual review was left on a later step. This mirrors the manual. */
    public void reviewFromFirst(){
        if(!canReview())return;
        reviewIndex=0;correcting=false;correctionEntry="";correctionOperation="";
        goToPending=false;goToDigits="";
    }
    public void reviewStep(int delta){
        if(!canReview())return;
        if(correcting){
            correctionFocus=correctionFocus==CorrectionFocus.VALUE&&!physicalOperation(reviewIndex).isEmpty()?CorrectionFocus.COMMAND:CorrectionFocus.VALUE;
            return;
        }
        if(reviewIndex<0){reviewIndex=delta<0?Math.min(149,steps.size()-1):0;}
        else reviewIndex=Math.max(0,Math.min(Math.min(149,steps.size()-1),reviewIndex+delta));
    }
    public void goTo(int step){
        if(model!=Model.DJ_120D)throw new IllegalArgumentException("GO TO is DJ-only");
        if(!canReview()||step<1)return;
        reviewIndex=Math.min(step,Math.min(MAX_REVIEW_STEPS,steps.size()))-1;correcting=false;goToPending=false;goToDigits="";
    }
    /** Ledger entries retain incoming operators for old saved states. The
     * physical review projection displays the outgoing operator on its operand. */
    public Step activeStep(){
        if(reviewIndex<0)return null;
        Step item=steps.get(reviewIndex);
        if("=".equals(item.key)||"%".equals(item.key)||"MU".equals(item.key))return item;
        String op=physicalOperation(reviewIndex);
        return new Step(correcting&&!correctionEntry.isEmpty()?correctionEntry:item.value,
            correcting&&!correctionOperation.isEmpty()?correctionOperation:op,item.result,item.constantRepeat);
    }
    private String physicalOperation(int index){
        if(index+1<steps.size()&&arithmetic(steps.get(index+1).key)&&!steps.get(index+1).constantRepeat)return steps.get(index+1).key;
        return "";
    }
    private static Grouping physicalPreset(Grouping g){return g==Grouping.C?Grouping.A:g;}
    public void toggleCorrection(){
        if(reviewIndex<0||error()||totalSteps>MAX_REVIEW_STEPS)return;
        if(correcting){finishCorrection();return;}
        Step current=steps.get(reviewIndex);
        if(java.util.Arrays.asList("=","%","√","M+","M-").contains(current.key))return;
        correcting=true;correctionFocus=CorrectionFocus.NONE;correctionEntry="";correctionOperation="";
    }
    public void correctStep(String number,String operation){
        if(!correcting||reviewIndex<0||totalSteps>MAX_REVIEW_STEPS)return;
        Step original=steps.get(reviewIndex);
        if(!operation.equals("+")&&!operation.equals("-")&&!operation.equals("×")&&!operation.equals("÷")&&
                !(operation.isEmpty()&&original.key.isEmpty())&&
                !("MU".equals(operation)&&"MU".equals(original.key)))return;
        String v=number==null||number.trim().isEmpty()?original.value:number.trim();
        try{
            new BigDecimal(v);
            if(enteredDigitCount(v)>MAX_DIGITS)return;
        }catch(NumberFormatException ex){return;}
        // Recalculate the affected sequence and adjust only the changed GT
        // contribution. A review correction must not leave the previous sale
        // amount invisibly accumulated in GT.
        BigDecimal before=ledgerFinalTotal(steps,gtSince);
        BigDecimal beforeMemory=ledgerMemoryTotal(steps,memorySince);
        Step old=steps.get(reviewIndex);
        steps.set(reviewIndex,new Step(v,operation,v,old.constantRepeat));correcting=false;
        if(!recomputeFromSteps()){
            if(!error())steps.set(reviewIndex,old);
        }else{
            BigDecimal delta=ledgerFinalTotal(steps,gtSince).subtract(before);
            BigDecimal nextGT=grandTotal.add(delta,MC);
            BigDecimal nextM=memory.add(ledgerMemoryTotal(steps,memorySince).subtract(beforeMemory),MC);
            if(!checkRegister(nextGT,"Grand Total")||!checkRegister(nextM,"Independent memory"))return;
            grandTotal=nextGT;memory=nextM;
        }
    }
    public void finishCorrection(){
        if(!correcting||reviewIndex<0)return;
        int index=reviewIndex;
        Step original=steps.get(index);
        String value=correctionEntry.isEmpty()?original.value:correctionEntry;
        String op=correctionOperation;
        correcting=false;correctionFocus=CorrectionFocus.NONE;correctionEntry="";correctionOperation="";
        if("=".equals(original.key)||"%".equals(original.key))return;
        try{new BigDecimal(value);if(enteredDigitCount(value)>MAX_DIGITS)return;}
        catch(NumberFormatException ex){return;}
        // Only change an arithmetic command if this physical operand owns
        // a following arithmetic step. Never replace a result marker.
        if(!op.isEmpty()&&(index+1>=steps.size()||!arithmetic(steps.get(index+1).key)||steps.get(index+1).constantRepeat))return;
        List<Step> before=new ArrayList<>(steps);
        BigDecimal oldTotal=ledgerFinalTotal(before,gtSince);
        BigDecimal oldMemory=ledgerMemoryTotal(before,memorySince);
        steps.set(index,new Step(value,original.key,value,original.constantRepeat));
        if(!op.isEmpty()){
            Step next=steps.get(index+1);
            steps.set(index+1,new Step(next.value,op,next.result,next.constantRepeat));
        }
        if(!recomputeFromSteps()){if(!error()){steps.clear();steps.addAll(before);}}
        else {
            BigDecimal nextGT=grandTotal.add(ledgerFinalTotal(steps,gtSince).subtract(oldTotal),MC);
            BigDecimal nextM=memory.add(ledgerMemoryTotal(steps,memorySince).subtract(oldMemory),MC);
            if(!checkRegister(nextGT,"Grand Total")||!checkRegister(nextM,"Independent memory"))return;
            grandTotal=nextGT;memory=nextM;
        }
        // The physical review remains on the corrected step. Down now
        // advances exactly one step, rather than restarting at step 1.
        if(!error())reviewIndex=index;
    }
    private static BigDecimal ledgerFinalTotal(List<Step> ledger,int since){
        BigDecimal sum=BigDecimal.ZERO;
        boolean pendingSale=false,profitNext=false;
        for(int i=0;i<ledger.size();i++){
            Step step=ledger.get(i);
            if("MU".equals(step.key)){pendingSale=true;profitNext=false;continue;}
            if("%".equals(step.key)){
                try{if(i>=since)sum=sum.add(new BigDecimal(step.result));}catch(NumberFormatException ignored){}
                profitNext=pendingSale;pendingSale=false;continue;
            }
            if("=".equals(step.key)){
                if(profitNext){profitNext=false;continue;}
                try{if(i>=since)sum=sum.add(new BigDecimal(step.result));}catch(NumberFormatException ignored){}
            }else profitNext=false;
        }
        return sum;
    }
    private static BigDecimal ledgerMemoryTotal(List<Step> ledger,int since){
        BigDecimal sum=BigDecimal.ZERO;
        for(int i=since;i<ledger.size();i++){
            Step st=ledger.get(i);
            if("M+".equals(st.key))sum=sum.add(new BigDecimal(st.result));
            else if("M-".equals(st.key))sum=sum.subtract(new BigDecimal(st.result));
        }
        return sum;
    }
    /** Preview the entire review ledger transactionally, including percent
     * and square-root terminals. A rejected correction keeps the old steps. */
    private boolean recomputeFromSteps(){
        List<Step> prior=new ArrayList<>(steps);
        List<Step> refreshed=new ArrayList<>();
        BigDecimal total=BigDecimal.ZERO;
        boolean haveValue=false;
        String lastOp="";
        BigDecimal lastRight=BigDecimal.ZERO,lastReplayLeft=BigDecimal.ZERO;
        BigDecimal muCost=BigDecimal.ZERO;
        boolean muProfitNext=false;
        boolean muMarginNext=false;
        boolean previousWasEquals=false;
        try{
            for(int i=0;i<prior.size();i++){
                Step current=prior.get(i);
                if("=".equals(current.key)||"%".equals(current.key)||"M+".equals(current.key)||"M-".equals(current.key)){
                    if("=".equals(current.key)&&muProfitNext){
                        total=total.subtract(muCost,MC);
                        muProfitNext=false;
                    }else if("=".equals(current.key)&&previousWasEquals&&!lastOp.isEmpty()){
                        // Each repeated '=' is a separate recorded result.
                        // Replaying a corrected ledger must also repeat the
                        // original constant, or later answers and GT diverge.
                        switch(lastOp){
                            case "+":total=total.add(lastRight,MC);break;
                            case "-":total=total.subtract(lastRight,MC);break;
                            case "×":total=total.multiply(lastRight,MC);break;
                            case "÷":if(lastRight.signum()==0){fail("Division by zero in correction");return false;}
                                     total=total.divide(lastRight,MC);break;
                            default:return false;
                        }
                    }
                    total=applyResultRounding(total,lastOp);
                    if(!checkAndSet(total))return false;
                    refreshed.add(new Step(raw(total),current.key,raw(total)));
                    previousWasEquals="=".equals(current.key);
                    continue;
                }
                previousWasEquals=false;
                muProfitNext=false; // a new operand/command ends the optional profit inspection
                if("√".equals(current.key)){
                    if(total.signum()<0){fail("Negative square root in correction");return false;}
                    total=applyResultRounding(total.sqrt(MC),"√");
                    refreshed.add(new Step(raw(total),"√",raw(total)));
                    continue;
                }
                BigDecimal next=new BigDecimal(current.value);
                if("MU".equals(current.key)){
                    muCost=next;total=next;haveValue=true;muMarginNext=true;
                    refreshed.add(current);continue;
                }
                boolean percentNext=i+1<prior.size()&&"%".equals(prior.get(i+1).key);
                BigDecimal beforeOperand=total;
                if(current.constantRepeat){
                    if(!arithmetic(lastOp))return false;
                    total="×".equals(lastOp)?compute(lastReplayLeft,next,lastOp):compute(next,lastRight,lastOp);
                    if(error())return false;
                    total=applyResultRounding(total,lastOp);
                    if(!checkAndSet(total))return false;
                    refreshed.add(new Step(current.value,lastOp,current.result,true));
                    haveValue=true;
                    continue;
                }
                if(!haveValue){
                    total=percentNext?next.movePointLeft(2):next;
                    haveValue=true;
                }else if(percentNext){
                    BigDecimal fraction=next.movePointLeft(2);
                    if(muMarginNext){
                        BigDecimal denominator=BigDecimal.ONE.subtract(fraction);
                        if(denominator.signum()==0){fail("MU margin 100% in correction");return false;}
                        total=muCost.divide(denominator,MC);
                        muMarginNext=false;muProfitNext=true;
                    }else switch(current.key){
                        case "+":total=total.add(total.multiply(fraction,MC),MC);break;
                        case "-":total=total.subtract(total.multiply(fraction,MC),MC);break;
                        case "×":total=total.multiply(fraction,MC);break;
                        case "÷":if(fraction.signum()==0){fail("Division by zero in correction");return false;}
                                 total=total.divide(fraction,MC);break;
                        default:total=fraction;
                    }
                }else{
                    switch(current.key){
                        case "+":total=total.add(next,MC);break;
                        case "-":total=total.subtract(next,MC);break;
                        case "×":total=total.multiply(next,MC);break;
                        case "÷":if(next.signum()==0){fail("Division by zero in correction");return false;}total=total.divide(next,MC);break;
                        case "":total=next;break; // start of a new finalized calculation
                        default:return false; // don't invent MU/M+/memory semantics
                    }
                }
                if(!current.key.isEmpty()||percentNext)total=applyResultRounding(total,current.key);
                if(!checkAndSet(total))return false;
                if(arithmetic(current.key)){lastOp=current.key;lastRight=next;lastReplayLeft=beforeOperand;}
                refreshed.add(current);
            }
        }catch(ArithmeticException|NumberFormatException ex){return false;}
        steps.clear();steps.addAll(refreshed);
        entry=raw(total);accumulator=total;pending="";
        if(!lastOp.isEmpty()){lastOperator=lastOp;lastOperand=lastRight;lastLeft=lastReplayLeft;}
        replaceEntry=true;finalized=true;hasInput=false;detachedRecall=false;reviewIndex=-1;
        return true;
    }
    private BigDecimal shownValue(){
        if(reviewIndex>=0){
            if(correcting&&!correctionEntry.isEmpty())try{return new BigDecimal(correctionEntry);}catch(NumberFormatException ignored){}
            try{return new BigDecimal(steps.get(reviewIndex).result);}catch(NumberFormatException e){return BigDecimal.ZERO;}
        }
        return numeric();
    }
    public String display(){
        if(displaySetup)return separateFormatted("8888888888",displayCandidate)+decimalMark(displayCandidate);
        if(error())return overflowDigits.isEmpty()?"E":overflowDigits.replace(".",decimalMark());
        if(goToPending)return goToDigits.isEmpty()?"0":goToDigits;
        if(correcting&&!correctionEntry.isEmpty()){
            String[] parts=correctionEntry.split("\\.",-1);
            return separate(parts[0])+decimalMark()+(parts.length==2?parts[1]:"");
        }
        if(reviewIndex<0&&!replaceEntry&&!finalized&&hasInput&&decimalPlaces!=-2){
            String[] parts=entry.split("\\.",-1);
            return separate(parts[0])+decimalMark()+(parts.length==2?parts[1]:"");
        }
        BigDecimal n=shownValue();
        if(model==Model.DJ_120D&&rounding!=Round.F&&decimalPlaces>=0){
            RoundingMode rm=rounding==Round.CUT?RoundingMode.DOWN:rounding==Round.UP?RoundingMode.UP:RoundingMode.HALF_UP;
            n=n.setScale(decimalPlaces,rm);
        }else if(model==Model.DJ_120D&&rounding!=Round.F&&decimalPlaces==-2&&!multiplyOrDivide(pending.isEmpty()&&finalized?lastOperator:pending)){n=n.setScale(2,rounding==Round.CUT?RoundingMode.DOWN:rounding==Round.UP?RoundingMode.UP:RoundingMode.HALF_UP);}
        else if(n.precision()-n.scale()>12)n=n.round(new MathContext(12,RoundingMode.HALF_UP));
        else if(n.scale()>0){int integer=Math.max(1,n.precision()-n.scale());n=n.setScale(Math.min(11,Math.max(0,12-integer)),model==Model.DJ_120D?RoundingMode.DOWN:RoundingMode.HALF_UP).stripTrailingZeros();}
        int available=availableDecimals(n);
        if(n.scale()>available)n=n.setScale(available,RoundingMode.DOWN);
        if(n.abs().compareTo(new BigDecimal("1000000000000"))>=0 && shownValue().abs().compareTo(new BigDecimal("1000000000000"))<0)
            n=shownValue().setScale(availableDecimals(shownValue()),RoundingMode.DOWN);
        String s=n.toPlainString();
        if(s.contains(".")){
            String[] pair=s.split("\\.",-1);
            return separate(pair[0])+decimalMark()+pair[1];
        }
        return separate(s)+decimalMark();
    }
    private String decimalMark(){return decimalMark(grouping());}
    private static String decimalMark(Grouping g){return g==Grouping.B||g==Grouping.RAISED_COMMA?",":".";}
    private static String separateFormatted(String number,Grouping style){
        boolean negative=number.startsWith("-");String n=negative?number.substring(1):number;
        int last=3;
        boolean raised=style==Grouping.RAISED||style==Grouping.RAISED_INDIAN||style==Grouping.RAISED_COMMA;
        String separator=raised?"'":style==Grouping.B?".":style==Grouping.C?" ":",";
        StringBuilder s=new StringBuilder();
        int count=0;for(int i=n.length()-1;i>=0;i--){
            if(count==last){s.insert(0,separator);count=0;if(style==Grouping.INDIAN||style==Grouping.RAISED_INDIAN)last=2;}
            s.insert(0,n.charAt(i));count++;
        }
        return negative?"-"+s:s.toString();
    }
    private String separate(String number){return separateFormatted(number,grouping());}
    /** Bounded, versioned snapshot for process recreation. Never shared with
     * another profile or the scientific calculator. */
    public String saveState(){
        Properties p=new Properties();
        p.setProperty("version","1");p.setProperty("model",model.name());
        p.setProperty("entry",entry);p.setProperty("pending",pending);
        p.setProperty("accumulator",raw(accumulator));p.setProperty("memory",raw(memory));
        p.setProperty("grandTotal",raw(grandTotal));p.setProperty("lastOperand",raw(lastOperand));
        p.setProperty("lastLeft",raw(lastLeft));p.setProperty("lastOperator",lastOperator);
        p.setProperty("markupCost",raw(markupCost));p.setProperty("markupProfit",raw(markupProfit));
        p.setProperty("replaceEntry",Boolean.toString(replaceEntry));
        p.setProperty("finalized",Boolean.toString(finalized));p.setProperty("hasInput",Boolean.toString(hasInput));
        p.setProperty("markingUp",Boolean.toString(markingUp));p.setProperty("markupResult",Boolean.toString(markupResult));
        p.setProperty("mrcLast",Boolean.toString(mrcLast));p.setProperty("gtLast",Boolean.toString(gtLast));
        p.setProperty("error",error);p.setProperty("overflowDigits",overflowDigits);p.setProperty("grouping",grouping.name());
        p.setProperty("alternateGrouping",alternateGrouping.name());
        p.setProperty("alternateDisplay",Boolean.toString(alternateDisplay));
        p.setProperty("rounding",rounding.name());p.setProperty("decimalPlaces",Integer.toString(decimalPlaces));
        p.setProperty("totalSteps",Integer.toString(totalSteps));
        p.setProperty("gtSince",Integer.toString(gtSince));p.setProperty("memorySince",Integer.toString(memorySince));
        p.setProperty("detachedRecall",Boolean.toString(detachedRecall));
        p.setProperty("reviewIndex",Integer.toString(reviewIndex));
        p.setProperty("steps",Integer.toString(steps.size()));
        for(int i=0;i<steps.size();i++){
            Step st=steps.get(i);p.setProperty("s"+i+"v",st.value);
            p.setProperty("s"+i+"k",st.key);p.setProperty("s"+i+"r",st.result);
            if(st.constantRepeat)p.setProperty("s"+i+"c","true");
        }
        try{
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            p.store(out,"NovaCalc commercial state");
            return java.util.Base64.getEncoder().encodeToString(out.toByteArray());
        }catch(java.io.IOException impossible){throw new IllegalStateException(impossible);}
    }
    public boolean restoreState(String snapshot){
        if(snapshot==null||snapshot.length()>120_000||snapshot.isEmpty())return false;
        try{
            byte[] bytes=java.util.Base64.getDecoder().decode(snapshot);
            Properties p=new Properties();p.load(new ByteArrayInputStream(bytes));
            if(!"1".equals(p.getProperty("version"))||!model.name().equals(p.getProperty("model")))return false;
            int count=Integer.parseInt(p.getProperty("steps","-1"));
            int countAll=Integer.parseInt(p.getProperty("totalSteps","-1"));
            int selected=Integer.parseInt(p.getProperty("reviewIndex","-1"));
            int dec=Integer.parseInt(p.getProperty("decimalPlaces","-1"));
            if(count<0||count>MAX_REVIEW_STEPS||countAll<count||countAll>1000000||
                    selected < -1||selected>=count||dec < -2||dec>4||
                    (model==Model.MJ_12D&&dec!=-1))return false;
            int newGTs=Integer.parseInt(p.getProperty("gtSince","0")),newMs=Integer.parseInt(p.getProperty("memorySince","0"));
            if(newGTs<0||newGTs>count||newMs<0||newMs>count)return false;
            List<Step> loaded=new ArrayList<>();
            for(int i=0;i<count;i++){
                String v=p.getProperty("s"+i+"v");
                String k=p.getProperty("s"+i+"k");
                String r=p.getProperty("s"+i+"r");
                if(v==null||k==null||r==null||v.length()>128||r.length()>128||
                        !(k.isEmpty()||k.equals("+")||k.equals("-")||k.equals("×")||k.equals("÷")||
                          k.equals("=")||k.equals("%")||k.equals("√")||k.equals("MU")||
                          k.equals("M+")||k.equals("M-")))return false;
                stateDecimal(v);stateDecimal(r);
                boolean repeat=Boolean.parseBoolean(p.getProperty("s"+i+"c","false"));
                if(repeat&&!arithmetic(k))return false;
                loaded.add(new Step(v,k,r,repeat));
            }
            String savedEntry=p.getProperty("entry");
            if(savedEntry==null||savedEntry.length()>128)return false;
            BigDecimal newEntry=stateDecimal(savedEntry);
            BigDecimal newAcc=stateDecimal(p.getProperty("accumulator"));
            BigDecimal newMemory=stateDecimal(p.getProperty("memory"));
            BigDecimal newGT=stateDecimal(p.getProperty("grandTotal"));
            BigDecimal newOperand=stateDecimal(p.getProperty("lastOperand"));
            BigDecimal newLeft=stateDecimal(p.getProperty("lastLeft"));
            BigDecimal newMarkupCost=stateDecimal(p.getProperty("markupCost"));
            BigDecimal newMarkupProfit=stateDecimal(p.getProperty("markupProfit"));
            Grouping g=Grouping.valueOf(p.getProperty("grouping"));
            Grouping ag=Grouping.valueOf(p.getProperty("alternateGrouping"));
            Round r=Round.valueOf(p.getProperty("rounding"));
            if(model==Model.MJ_12D&&r!=Round.F)return false;
            if(model==Model.DJ_120D&&dec==-1){r=Round.F;dec=2;} // migrate old virtual F detent
            String savedPending=p.getProperty("pending","");
            String savedOperator=p.getProperty("lastOperator","");
            if(!(savedPending.isEmpty()||savedPending.equals("+")||savedPending.equals("-")||
                 savedPending.equals("×")||savedPending.equals("÷")) ||
               !(savedOperator.isEmpty()||savedOperator.equals("+")||savedOperator.equals("-")||
                 savedOperator.equals("×")||savedOperator.equals("÷")))return false;
            // Commit only once every field validates. Corrupt/mismatched states
            // never partially mutate the model.
            entry=p.getProperty("entry");accumulator=newAcc;memory=newMemory;grandTotal=newGT;
            lastOperand=newOperand;lastLeft=newLeft;lastOperator=p.getProperty("lastOperator","");
            markupCost=newMarkupCost;markupProfit=newMarkupProfit;
            pending=p.getProperty("pending","");error=p.getProperty("error","");overflowDigits=p.getProperty("overflowDigits","");
            replaceEntry=Boolean.parseBoolean(p.getProperty("replaceEntry"));
            finalized=Boolean.parseBoolean(p.getProperty("finalized"));
            hasInput=Boolean.parseBoolean(p.getProperty("hasInput"));
            markingUp=Boolean.parseBoolean(p.getProperty("markingUp"));
            markupResult=Boolean.parseBoolean(p.getProperty("markupResult"));
            gtLast=Boolean.parseBoolean(p.getProperty("gtLast"));
            mrcLast=Boolean.parseBoolean(p.getProperty("mrcLast"));
            grouping=g;alternateGrouping=ag;rounding=r;decimalPlaces=dec;
            alternateDisplay=Boolean.parseBoolean(p.getProperty("alternateDisplay"));
            totalSteps=countAll;gtSince=newGTs;memorySince=newMs;detachedRecall=Boolean.parseBoolean(p.getProperty("detachedRecall","false"));steps.clear();steps.addAll(loaded);
            reviewIndex=model==Model.MJ_12D&&countAll>MAX_REVIEW_STEPS?-1:selected;correcting=false;correctionEntry="";correctionOperation="";
            goToPending=false;goToDigits="";
            displaySetup=false;displaySetupSlot=0;afterAc=false;
            displayCandidate=grouping;
            return true;
        }catch(RuntimeException|java.io.IOException ignored){return false;}
    }

}
