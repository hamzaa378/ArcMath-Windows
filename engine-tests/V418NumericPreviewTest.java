import com.novacalc.app.math.*;

/** Narrow-distribution-column numeric summaries and full-value recoverability. */
public final class V418NumericPreviewTest {
    private static int checks;
    private static void check(boolean value,String msg){checks++;if(!value)throw new AssertionError(msg);}
    private static void reconstruct(String original,int columns){
        LcdTextViewport.Page start=LcdTextViewport.selectedValuePage(original,columns,0);
        StringBuilder recovered=new StringBuilder();
        int begin=LcdNumericPreview.selectedSummary(original,columns)!=null?1:0;
        for(int i=begin;i<start.pages;i++){
            LcdTextViewport.Page page=LcdTextViewport.selectedValuePage(original,columns,i);
            check(page.index==i,"page index");
            check(page.hasPrevious==(i>0),"previous arrow");
            check(page.hasNext==(i<start.pages-1),"next arrow");
            check(page.lines[0].codePointCount(0,page.lines[0].length())<=columns,"page fits");
            recovered.append(page.lines[0]);
        }
        check(recovered.toString().equals(original),"every formatted digit must be recoverable");
        check(LcdTextViewport.selectedValuePage(original,columns,10000).index==start.pages-1,"page clamp");
    }
    public static void main(String[] args){
        String small="0.000000000000123456789123456";
        String negative="-0.00000000000000009456421";
        String exp="1.234567891234E-27";
        String a=LcdNumericPreview.compactCell(small,9);
        check(a.length()<=9,"compact probability bounded");
        check(a.contains("E-")&&!a.startsWith("…"),"small probability retains exponent");
        check(Double.parseDouble(a)>0&&Double.parseDouble(a)<1e-11,"approximate magnitude retained");
        check(LcdNumericPreview.compactCell(negative,12).startsWith("-"),"negative sign retained");
        check(LcdNumericPreview.compactCell(exp,8).contains("E-"),"existing scientific notation compacted");
        check("ERROR".equals(LcdNumericPreview.compactCell("ERROR",7)),"error remains legible");
        check(LcdNumericPreview.compactCell("reference_has_text",8).startsWith("…"),"non-numeric cells unchanged in concept");
        check("0.125".equals(LcdNumericPreview.compactCell("0.125",8)),"short numbers untouched");
        check(LcdNumericPreview.selectedSummary("P="+small,18).startsWith("P≈"),"selected probability preview labeled approximate");
        check(LcdNumericPreview.selectedSummary("x="+small,18).startsWith("x≈"),"selected x prefix retained");
        reconstruct("P="+small,16);
        reconstruct("P="+negative,9);
        reconstruct("P="+exp,10);
        reconstruct("x=123456789012345678901234567890123456",12);
        reconstruct("0.1234567899876543210987654321012345",14);
        reconstruct("π√∑−∞🙂αβγ9876543210123456789",8);
        DistributionList table=new DistributionList(DistributionList.Kind.BINOMIAL_PD);
        table.set(0,"15");table.calculateBinomial(20,.05,new DisplayFormat());
        String before=table.probabilityAt(0);
        check(before.length()>0,"calculated probability exists");
        LcdNumericPreview.compactCell(before,7);
        check(table.probabilityAt(0).equals(before),"previews never mutate probability data");
        table.selectColumn(1);
        check(Math.abs(table.selectedNumericValue()-ProbabilityMath.binomial(20,15,.05))<1e-26,"selection retains full calculation precision");
        System.out.println("PASS: "+checks+" v4.18 numeric previews and full-value paging checks");
    }
}
