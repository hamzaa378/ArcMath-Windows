package com.novacalc.desktop;

/** Rendering adapter only: display simple powers in the same template form
 * as NaturalMathLayout without changing stored expression or evaluator input. */
final class FunctionDefinitionLayout {
    record Input(String source,int caret){}
    static Input prepare(String prefix,String expression,int caret){
        int cursor=Math.max(0,Math.min(expression.length(),caret));
        StringBuilder out=new StringBuilder(prefix);
        int[] offsets=new int[expression.length()+1];
        for(int i=0;i<expression.length();){
            offsets[i]=out.length();char c=expression.charAt(i++);out.append(c);
            if(c=='^'&&i<expression.length()&&Character.isDigit(expression.charAt(i))){
                out.append('(');
                while(i<expression.length()&&Character.isDigit(expression.charAt(i))){
                    offsets[i]=out.length();out.append(expression.charAt(i++));
                }
                out.append(')');
            }
        }
        offsets[expression.length()]=out.length();
        return new Input(out.toString(),offsets[cursor]);
    }
}
