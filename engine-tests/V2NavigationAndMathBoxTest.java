import com.novacalc.app.math.*;
import java.util.*;
/** Android-independent contracts for physical four-way navigation and CW Math Box. */
public final class V2NavigationAndMathBoxTest {
    static int checks=0;
    static void eq(Object got,Object expected,String why){checks++;if(!Objects.equals(got,expected))throw new AssertionError(why+": expected "+expected+" got "+got);}
    static void yes(boolean test,String why){checks++;if(!test)throw new AssertionError(why);}
    static void fails(Runnable f,String why){checks++;try{f.run();}catch(IllegalArgumentException expected){return;}throw new AssertionError(why);}
    public static void main(String[] a){
        for(boolean cw:new boolean[]{false,true}){
            eq(NavigationPad.select(.5f,.06f,cw),"UP","top sector");
            eq(NavigationPad.select(.94f,.5f,cw),"RIGHT","right sector");
            eq(NavigationPad.select(.5f,.96f,cw),"DOWN","bottom sector");
            eq(NavigationPad.select(.04f,.5f,cw),"LEFT","left sector");
            eq(NavigationPad.select(.50f,.5f,cw),cw?"OK":"","CW center and ES replay");
            eq(NavigationPad.select(-.5f,.5f,cw),"","outside reject");
            eq(NavigationPad.select(Float.NaN,.5f,cw),"","NaN reject");
            for(int i=0;i<4;i++){
                float[][] centers={{.5f,.18f},{.83f,.5f},{.5f,.82f},{.17f,.5f}};
                for(float dx:new float[]{-.04f,0,.04f})
                    for(float dy:new float[]{-.035f,0,.035f}){
                        eq(NavigationPad.select(centers[i][0]+dx,centers[i][1]+dy,cw),NavigationPad.DIRECTIONS[i],"finger jitter on sector "+i);
                    }
            }
        }
        eq(NavigationPad.swipe(30,1,100,70),"RIGHT","right swipe");
        eq(NavigationPad.swipe(-30,1,100,70),"LEFT","left swipe");
        eq(NavigationPad.swipe(2,30,100,70),"DOWN","down swipe");
        eq(NavigationPad.swipe(2,-30,100,70),"UP","up swipe");
        eq(NavigationPad.swipe(2,1,100,70),"","ignore accidental small motion");
        for(int[] viewport:new int[][]{{280,500},{320,568},{360,640},{390,844},{412,915},{600,800},{768,1024},{800,1280},{900,600},{1080,720},{1280,800},{1920,1080},{2208,1840}}){
            boolean wide=viewport[0]>viewport[1]*1.23f;
            int virtualW=wide?900:420,virtualH=wide?480:875;
            float navW=wide?128:130,navH=wide?134:77;
            float physicalW=NavigationPad.physicalWidth(navW,viewport[0],virtualW);
            float physicalH=NavigationPad.physicalHeight(navH,viewport[1],virtualH);
            yes(physicalW>0&&physicalH>0&&Float.isFinite(physicalW)&&Float.isFinite(physicalH),"valid screen/nav sizes");
            for(int col=0;col<4;col++){
                float x=col%2==0?.18f:.82f;
                String d=NavigationPad.select(x,.5f,true);
                yes(!d.isEmpty(),"nav hit mapping on aspect ratio");
            }
        }
        CWMath.Simulation dice2=CWMath.simulate(true,2,37,new Random(101));
        MathBoxTable list=new MathBoxTable(dice2,MathBoxTable.View.LIST);
        eq(list.rows(),37,"trial list length");eq(list.columns(),5,"2 dice 5 columns");
        eq(list.heading(0),"No.","row index label");eq(list.heading(3),"Sum","sum label");eq(list.heading(4),"Diff","difference label");
        int[] sum=new int[11],diff=new int[6];
        for(int r=0;r<37;r++){
            int aNum=Integer.parseInt(list.value(r,1)),bNum=Integer.parseInt(list.value(r,2));
            eq(list.value(r,3),""+(aNum+bNum),"per-row sum");
            eq(list.value(r,4),""+Math.abs(aNum-bNum),"per-row diff");
            sum[aNum+bNum-2]++;diff[Math.abs(aNum-bNum)]++;
        }
        MathBoxTable freqSum=new MathBoxTable(dice2,MathBoxTable.View.FREQUENCY_SUM);
        MathBoxTable freqDiff=new MathBoxTable(dice2,MathBoxTable.View.FREQUENCY_DIFF);
        eq(freqSum.rows(),11,"sum frequencies include outcomes 2..12");
        eq(freqDiff.rows(),6,"difference frequencies include outcomes 0..5");
        for(int i=0;i<11;i++){eq(freqSum.value(i,0),""+(i+2),"sum frequency label");eq(freqSum.value(i,1),""+sum[i],"sum frequency counts");}
        for(int i=0;i<6;i++){eq(freqDiff.value(i,0),""+i,"difference category");eq(freqDiff.value(i,1),""+diff[i],"difference frequency counts");}
        for(int i=0;i<99;i++)list.move("DOWN");eq(list.row(),36,"table clamps at last row");
        for(int i=0;i<99;i++)list.move("RIGHT");eq(list.column(),4,"table clamps at last column");
        yes(list.firstVisibleRow(4)<=33&&list.firstVisibleRow(4)>=0,"row scroller follows selection");
        CWMath.Simulation coin3=CWMath.simulate(false,3,10,new Random(5));
        MathBoxTable cList=new MathBoxTable(coin3,MathBoxTable.View.LIST);
        eq(cList.columns(),5,"3 coins with number, A, B, C and count");
        MathBoxTable cFreq=new MathBoxTable(coin3,MathBoxTable.View.FREQUENCY_SUM);
        eq(cFreq.rows(),4,"0..3 heads categories");
        eq(cFreq.heading(0),"Heads","coin frequency heading");
        fails(()->new MathBoxTable(coin3,MathBoxTable.View.FREQUENCY_DIFF),"Difference only supports two dice");
        CWMath.Simulation single=CWMath.simulate(true,1,7,new Random(7));
        eq(new MathBoxTable(single,MathBoxTable.View.LIST).columns(),2,"one die has no redundant Sum column");
        eq(MathBoxTable.formatFraction(1,4),"0.25","frequency formatting");
        eq(MathBoxTable.formatFraction(0,250),"0","zero frequency formatting");
        System.out.println("PASS: "+checks+" v2.0 navigation, viewport and Math Box table assertions");
    }
}
