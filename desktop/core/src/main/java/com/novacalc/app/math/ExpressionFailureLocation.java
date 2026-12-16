package com.novacalc.app.math;
/** Source offsets carried by the AST evaluator, without changing error categories. */
public final class ExpressionFailureLocation {
    private ExpressionFailureLocation(){}
    public static final class Syntax extends IllegalArgumentException {
        public final int offset;
        public Syntax(String message,int offset){super(message);this.offset=offset;}
    }
    public static final class Math extends ArithmeticException {
        public final int offset;
        public Math(String message,int offset){super(message);this.offset=offset;}
    }
    public static int offset(Throwable failure){
        if(failure instanceof Syntax s)return s.offset;
        if(failure instanceof Math m)return m.offset;
        return -1;
    }
}
