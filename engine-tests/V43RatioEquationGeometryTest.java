import com.novacalc.app.math.CwCoefficientScreen;
public final class V43RatioEquationGeometryTest {
    public static void main(String[] args){
        int checks=0;
        for(boolean type:new boolean[]{false,true})for(int i=0;i<3;i++){
            if(CwCoefficientScreen.ratioHit(CwCoefficientScreen.ratioCenter(i,type),type)!=i)
                throw new AssertionError("Ratio hit mismatch "+type+" "+i);
            checks++;
        }
        for(int n=3;n<=5;n++)for(int i=0;i<n;i++){
            if(CwCoefficientScreen.expressionHit(CwCoefficientScreen.expressionCenter(i,n),n)!=i)
                throw new AssertionError("Equation hit mismatch");
            checks++;
        }
        if(!"9/2".equals(CwCoefficientScreen.exactRatio("3","8","12",true,false,"4.5")))
            throw new AssertionError("ratio exact fraction");
        checks++;
        System.out.println("PASS: "+checks+" physical coefficient layout and exact Ratio assertions");
    }
}
