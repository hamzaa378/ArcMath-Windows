package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.util.*;

/** ES CALC / SOLVE, using the shared AST and Newton solver. Prompts use real register values. */
final class ScalarWorkflow {
    enum Screen { ENTRY, RESULT, CANT_SOLVE, CLOSED }
    private final DesktopModel model;
    private final boolean solve;
    private final Map<String,Complex> pending=new HashMap<>();
    private final List<String> prompts=new ArrayList<>();
    private List<String> statements=List.of();
    private Screen screen=Screen.ENTRY;
    private String expression,target="x",draft="",notice="",result="";
    private int field,caret,statementIndex;
    private boolean replaceInitial=true,editingExpression,executeSelected,draftChanged,recallPending;
    private double currentIteration=Double.NaN;
    
    ScalarWorkflow(DesktopModel model,boolean solve){
        this.model=model;this.solve=solve;expression=model.input();
        if(expression.isBlank()){editingExpression=true;replaceInitial=false;}
        else try{prepare();}catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();editingExpression=true;draft=expression;caret=draft.length();}
    }
    boolean isClosed(){return screen==Screen.CLOSED;}
    Screen screen(){return screen;}
    String expression(){return expression;}
    String draft(){return draft;}
    String notice(){return notice;}
    String fullText(){return (solve?"ES SOLVE":"CALC")+"\n"+expression+"\n"+label()+" = "+draft+"\n"+result;}
    private String label(){return editingExpression?"Expression":prompts.isEmpty()?"Execute":prompts.get(field).toUpperCase(Locale.ROOT);}
    private void prepare(){
        pending.clear();pending.putAll(model.variables());prompts.clear();field=0;statementIndex=0;executeSelected=false;editingExpression=false;result="";
        if(solve){
            if(!model.mode().equals("COMP"))throw new IllegalArgumentException("SOLVE requires COMP");
            List<String> parts=PhysicalScalarExpression.split(expression,',');
            if(parts.size()>2)throw new IllegalArgumentException("Syntax ERROR");
            target=parts.size()==2?parts.get(1).toLowerCase(Locale.ROOT):"x";
            if(!target.matches("[abcdefxym]"))throw new IllegalArgumentException("Variable ERROR");
            List<String> names=PhysicalScalarExpression.variables(parts.get(0));
            if(!names.remove(target))throw new IllegalArgumentException("Variable ERROR");
            prompts.addAll(names);prompts.add(target);
        }else{
            statements=PhysicalScalarExpression.split(expression,':');
            if(statements.size()>20)throw new IllegalArgumentException("Maximum 20 statements");
            Set<String> assigned=new HashSet<>(),needed=new LinkedHashSet<>();
            for(String s:statements){
                if(s.isBlank())throw new IllegalArgumentException("Syntax ERROR");
                String destination=PhysicalScalarExpression.assignment(s);
                for(String name:PhysicalScalarExpression.variables(PhysicalScalarExpression.rhs(s)))if(!assigned.contains(name))needed.add(name);
                if(destination!=null)assigned.add(destination);
            }
            prompts.addAll(needed);
        }
        loadPrompt();
    }
    private void loadPrompt(){
        draft=prompts.isEmpty()?"":model.formatVariable(pending.getOrDefault(prompts.get(field),Complex.ZERO),model.format());
        caret=draft.length();replaceInitial=true;draftChanged=false;recallPending=false;
    }
    void press(String key){notice="";try{action(key);}catch(RuntimeException ex){notice="ERROR: "+ex.getMessage();}}
    private void action(String key){
        if("ON".equals(key)||"AC".equals(key)){screen=Screen.CLOSED;return;}
        if("BACK".equals(key)){
            if(screen==Screen.RESULT||screen==Screen.CANT_SOLVE){screen=Screen.ENTRY;prepare();}
            else screen=Screen.CLOSED;return;
        }
        boolean execute=Set.of("EXE","OK","=").contains(key);
        if(screen==Screen.RESULT){
            if(execute||(!solve&&"CALC".equals(key))){if(!solve&&statementIndex<statements.size())runNext();else{screen=Screen.ENTRY;prepare();}}return;
        }
        if(screen==Screen.CANT_SOLVE){
            // Original ES PLUS shows a direct "=" continuation / AC
            // cancel prompt, not an arrow-selected hidden menu.
            if(execute&&Double.isFinite(currentIteration))runSolve(currentIteration);
            return;
        }
        if(screen!=Screen.ENTRY)return;
        if(recallPending){
            recallPending=false;String letter=PhysicalKeyMap.esMemoryLetter(key);
            if(letter!=null)insert(letter.toLowerCase(Locale.ROOT));
            return;
        }
        if("SHIFT".equals(key)||"ALPHA".equals(key)){model.press(key);return;}
        if("RCL".equals(key)&&!model.shift()&&!model.alpha()){recallPending=true;return;}
        String modified=null;
        if(model.alpha()){model.press("ALPHA");modified="CALC".equals(key)?"=":PhysicalKeyMap.alphaToken(key);if(modified==null)return;}
        else if(model.shift()){model.press("SHIFT");modified=!model.enhanced()&&"x²".equals(key)?PhysicalPowerToken.token(3):PhysicalKeyMap.shiftToken(false,key);if(modified==null)return;}
        if(modified!=null){insert(modified);return;}
        switch(key){
            case "LEFT":beginEditExisting();caret=Math.max(0,caret-1);replaceInitial=false;return;
            case "RIGHT":beginEditExisting();caret=Math.min(draft.length(),caret+1);replaceInitial=false;return;
            case "DEL":beginEditExisting();if(caret>0){draft=draft.substring(0,caret-1)+draft.substring(caret);caret--;draftChanged=true;}replaceInitial=false;return;
            case "UP":if(!editingExpression&&field>0){storeDraft();field--;loadPrompt();}return;
            case "DOWN":if(!editingExpression&&field+1<prompts.size()){storeDraft();field++;loadPrompt();}return;
            default:break;
        }
        if(execute){
            if(editingExpression){expression=draft;prepare();return;}
            if(!prompts.isEmpty())storeDraft();
            if(field+1<prompts.size()){field++;loadPrompt();return;}
            if(solve)runSolve(Double.NaN);else runNext();return;
        }
        String token=token(key);if(token!=null)insert(token);
    }
    private void beginEditExisting(){
        if(!replaceInitial)return;
        if(!editingExpression&&!prompts.isEmpty()){
            Complex current=pending.getOrDefault(prompts.get(field),Complex.ZERO);
            if(current.im==0)draft=current.decimalValue()!=null?current.decimalValue().stripTrailingZeros().toString():Double.toString(current.re);
            else draft=Double.toString(current.re)+(current.im<0?"":"+")+Double.toString(current.im)+"*i";
            caret=draft.length();
        }
        replaceInitial=false;
    }
    private void insert(String token){
        if(replaceInitial){draft="";caret=0;replaceInitial=false;}
        if(draft.length()+token.length()>4000)throw new IllegalArgumentException("Expression too long");
        draft=draft.substring(0,caret)+token+draft.substring(caret);caret+=token.length();executeSelected=false;draftChanged=true;
    }
    private String token(String key){
        switch(key){
            case "×":return "*";case "÷":return "/";case "−":case "(-)":return "-";
            // The original ES manuals explicitly require Linear Display
            // procedures throughout CALC and SOLVE value entry.
            case "a b/c":return LinearFractionInput.SEPARATOR;
            case "∫":return "intg(";
            case "x²":return model.enhanced()?"^2":PhysicalPowerToken.token(2);case "xʸ":return "^";case "x⁻¹":return model.enhanced()?"^-1":PhysicalPowerToken.token(-1);
            case "√":return "sqrt(";case "sin":case "cos":case "tan":case "ln":case "log":return key+"(";
            case "ENG":return "CMPLX".equals(model.mode())?"i":null;case "Ans":return "ans";case "π":return "π";case "×10ˣ":return "E";
            default:return key.length()==1&&"0123456789.-+*/^(),:xyABCDEFabcdefmM".contains(key)?key:null;
        }
    }
    private Complex evaluate(String source){return !model.enhanced()?Expression.evalPhysical(PhysicalScalarExpression.normalize(source),model.angle(),pending,model.activeFunctionDefinitions(),"COMP".equals(model.mode())||"Calculate".equals(model.mode()),!model.cwLayout(),model.format()):Expression.eval(PhysicalScalarExpression.normalize(source),model.angle(),pending,model.activeFunctionDefinitions());}
    private void storeDraft(){
        if(!draftChanged)return; // untouched or merely navigated value must not be rounded back into memory
        Complex c=evaluate(draft);if(!c.finite()||(solve&&Math.abs(c.im)>1e-10))throw new IllegalArgumentException("Finite real value required");
        pending.put(prompts.get(field),c);
    }
    private void commitPrompts(){for(String name:prompts)model.storeVariable(name,pending.getOrDefault(name,Complex.ZERO));}
    private void runNext(){
        String statement=statements.get(statementIndex),destination=PhysicalScalarExpression.assignment(statement);
        Complex output=evaluate(PhysicalScalarExpression.rhs(statement));
        if(!output.finite())throw new ArithmeticException("Non-finite CALC result");
        commitPrompts();if(destination!=null){pending.put(destination,output);model.storeVariable(destination,output);}
        pending.put("ans",output);model.acceptModeComplex(output);statementIndex++;
        result="Result = "+model.formatVariable(output,model.format());screen=Screen.RESULT;
    }
    private void runSolve(double continuation){
        String equation=PhysicalScalarExpression.split(expression,',').get(0);
        double initial=Double.isFinite(continuation)?continuation:pending.getOrDefault(target,Complex.ZERO).re;
        String source=PhysicalScalarExpression.normalize(equation);
        // The shared solver accepts Z but ES has M instead. Bind a local alias
        // only for a requested M target, never modify the protected engine.
        String solverTarget=target;
        if(target.equals("m")){source=source.replaceAll("(?i)(?<![a-z_])m(?![a-z_0-9])","z");solverTarget="z";}
        EquationSolver.Result answer=EquationSolver.solvePhysical(source,solverTarget,initial,model.angle(),pending,100,true,model.format());
        if(!answer.converged){currentIteration=answer.root;screen=Screen.CANT_SOLVE;return;}
        commitPrompts();currentIteration=Double.NaN;model.storeVariable(target,Complex.real(answer.root));model.acceptModeScalar(answer.root);
        result=target.toUpperCase(Locale.ROOT)+" = "+model.format().format(answer.root)+"\nL-R = "+model.format().format(answer.residual);screen=Screen.RESULT;
    }
    HardwareModeSession.View view(){
        String title=solve?"ES • SOLVE":"CALC",footer="EXE confirm   AC exit";String[] lines;int selected=-1;
        switch(screen){
            case ENTRY:
                String prompt=solve&&!editingExpression&&!prompts.isEmpty()&&field==prompts.size()-1?"Solve for "+label():label();
                String visible=replaceInitial?draft:draft.substring(0,caret)+"▏"+draft.substring(caret);
                lines=new String[]{expression,prompt+" = "+visible,""};selected=1;break;
            case CANT_SOLVE:title="Can't Solve";lines=new String[]{"Continue: [=]","Cancel: [AC]"};footer="= continue   AC exit";break;
            case RESULT:title=solve?"SOLVE • RESULT":"CALC • RESULT";lines=solve?new String[]{expression,result.split("\n",-1)[0],result.split("\n",-1)[1]}:new String[]{expression,result.substring("Result = ".length())};footer="EXE next   AC exit";break;
            default:lines=new String[]{""};break;
        }
        if(!notice.isEmpty())footer=notice;else if(recallPending)footer="RCL";return new HardwareModeSession.View(title,lines,selected,0,footer);
    }
}
