import com.novacalc.app.math.*;
public final class V30PhysicalPathsTest {
  private static int checks=0;
  private static void eq(Object expected,Object actual){
    if(!java.util.Objects.equals(expected,actual))throw new AssertionError(expected+" != "+actual);
    checks++;
  }
  public static void main(String[] args){
    eq("nPr",PhysicalKeyMap.shiftToken(false,"×"));
    eq("nCr",PhysicalKeyMap.shiftToken(false,"÷"));
    eq("nPr",PhysicalKeyMap.shiftLegend(false,"×"));
    eq("nCr",PhysicalKeyMap.shiftLegend(false,"÷"));
    eq(null,PhysicalKeyMap.shiftToken(true,"×"));
    eq(null,PhysicalKeyMap.shiftToken(true,"÷"));
    eq("",PhysicalKeyMap.shiftLegend(true,"HOME"));
    eq("",PhysicalKeyMap.shiftLegend(true,"SETTINGS"));
    eq("π",PhysicalKeyMap.shiftToken(false,"×10ˣ"));
    eq("π",PhysicalKeyMap.shiftToken(true,"7"));
    eq("asin(",PhysicalKeyMap.shiftToken(false,"sin"));
    eq("asin(",PhysicalKeyMap.shiftToken(true,"sin"));
    eq("acos(",PhysicalKeyMap.shiftToken(false,"cos"));
    eq("acos(",PhysicalKeyMap.shiftToken(true,"cos"));
    eq("atan(",PhysicalKeyMap.shiftToken(false,"tan"));
    eq("atan(",PhysicalKeyMap.shiftToken(true,"tan"));
    eq("a",PhysicalKeyMap.alphaToken("(-)"));
    eq("x",PhysicalKeyMap.alphaToken(")"));
    eq("m",PhysicalKeyMap.alphaToken("M+"));
    eq(null,PhysicalKeyMap.alphaToken("×"));
    eq("a",PhysicalKeyMap.esMemoryLetter("(-)"));
    eq("x",PhysicalKeyMap.esMemoryLetter(")"));
    eq(null,PhysicalKeyMap.esMemoryLetter("×"));
    String[][] values=new String[30][2];
    for(int i=0;i<30;i++){values[i][0]=""+i;values[i][1]=""+(i*i);}
    NumberTable table=new NumberTable(values,NumberTable.F_ONLY);
    eq(30,table.rows());eq(2,table.columns());eq("x",table.header(0));
    eq("f(x)",table.header(1));table.select(29,0);eq(29,table.row());
    eq("841",table.value(29,1));
    System.out.println("PASS: "+checks+" v3.0 separate ES/CW SHIFT/ALPHA/table contract assertions");
  }
}
