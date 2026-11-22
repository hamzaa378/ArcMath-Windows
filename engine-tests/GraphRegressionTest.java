import com.novacalc.app.math.*;
import java.util.*;
public final class GraphRegressionTest {
    private static int checks=0;
    private static void verify(boolean pass){checks++;if(!pass)throw new AssertionError("Graph regression #"+checks);}
    private static void close(double x,double expected){verify(Math.abs(x-expected)<=1e-8*Math.max(1,Math.abs(expected)));}
    public static void main(String[] args){
        GraphMath.Series line=GraphMath.sample("2*x+1",-2,2,Expression.Angle.DEG,null,101);
        verify(line.x.length==101);close(line.y[0],-3);close(line.y[50],1);close(line.y[100],5);
        close(line.minX,-2);close(line.maxX,2);close(line.minY,-3);close(line.maxY,5);
        GraphMath.Series quad=GraphMath.sample("x^2",-3,3,Expression.Angle.DEG,null,121);
        close(quad.y[60],0);close(quad.y[0],9);close(quad.y[120],9);
        Map<String,Complex> mem=new HashMap<>();mem.put("a",Complex.real(3));
        GraphMath.Series variable=GraphMath.sample("a*x",0,4,Expression.Angle.DEG,mem,21);
        close(variable.y[20],12);verify(!mem.containsKey("x"));
        GraphMath.Series constant=GraphMath.sample("5",0,3,Expression.Angle.DEG,null,21);
        verify(constant.minY<5&&constant.maxY>5);
        GraphMath.Series domain=GraphMath.sample("sqrt(x)",-2,2,Expression.Angle.DEG,null,121);
        verify(Double.isNaN(domain.y[0]));close(domain.y[120],Math.sqrt(2));
        for(int i=21;i<=221;i+=20){GraphMath.Series s=GraphMath.sample("sin(x)",0,90,Expression.Angle.DEG,null,i);close(s.y[0],0);close(s.y[i-1],1);}
        invalid(()->GraphMath.sample("x",0,0,Expression.Angle.DEG,null,51));
        invalid(()->GraphMath.sample("x",2,1,Expression.Angle.DEG,null,51));
        invalid(()->GraphMath.sample("x",0,1,Expression.Angle.DEG,null,5));
        invalid(()->GraphMath.sample("x",0,1,Expression.Angle.DEG,null,600));
        invalid(()->GraphMath.sample("",0,1,Expression.Angle.DEG,null,51));
        invalid(()->GraphMath.sample("sqrt(-x^2-1)",-2,2,Expression.Angle.DEG,null,51));
        System.out.println("PASS: "+checks+" offline plot regression checks");
    }
    private interface Call{void run();}
    private static void invalid(Call r){boolean threw=false;try{r.run();}catch(IllegalArgumentException e){threw=true;}verify(threw);}
}
