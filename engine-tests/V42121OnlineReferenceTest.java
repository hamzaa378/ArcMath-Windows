import com.novacalc.app.math.SheetMath;
import com.novacalc.app.math.CommercialCalculator;
/** Official published specification checks, not physical-device verification.
 * References: https://www.casio.com/in/scientific-calculators/product.FX-991CW/
 * and https://www.casio-intl.com/asia/en/calc/products/DJ-120D/
 * and https://www.casio-intl.com/asia/en/calc/products/MJ-12D/ .
 * User discussions inform Advanced UI usability tests, not hardware truth. */
public final class V42121OnlineReferenceTest {
  public static void main(String[]args){
    if(SheetMath.ROWS!=45||SheetMath.COLS!=5||SheetMath.LIMIT!=170)
      throw new AssertionError("Original CW spreadsheet online specification mismatch");
    if(CommercialCalculator.MAX_REVIEW_STEPS!=150)
      throw new AssertionError("DJ-120D and MJ-12D 150-step review specification mismatch");
    System.out.println("PASS: 4 online manufacturer reference constants (not physical-model acceptance)");
  }
}
