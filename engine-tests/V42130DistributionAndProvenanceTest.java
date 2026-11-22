import com.novacalc.app.math.*;
import java.util.Arrays;
public final class V42130DistributionAndProvenanceTest {
    static int checks;
    static void ok(boolean pass,String reason){checks++;if(!pass)throw new AssertionError(reason);}
    static void near(double x,double y,double tol,String reason){ok(Math.abs(x-y)<=tol,reason+" "+x+" vs "+y);}
    static void reject(Runnable fn,String reason){try{fn.run();throw new AssertionError("Accepted "+reason);}catch(IllegalArgumentException expected){checks++;}}
    public static void main(String[] ignored){
        double[] inputs=new double[200];for(int i=0;i<inputs.length;i++)inputs[i]=i-99.5;
        AdvancedUncertaintyDistribution histogram=new AdvancedUncertaintyDistribution(inputs,20);
        int sum=0;for(int i=0;i<20;i++){
            sum+=histogram.count(i);ok(histogram.count(i)>=0,"nonnegative count "+i);
            ok(histogram.end(i)>histogram.start(i),"valid interval "+i);
            ok(histogram.binSummary(i).contains("relative frequency"),"inspect description "+i);
        }
        ok(sum==200,"no samples lost");
        near(histogram.percentile(.5),0,1e-12,"symmetric median");
        near(histogram.cdfAt(-100),0,1e-12,"CDF lower");
        near(histogram.cdfAt(100),1,1e-12,"CDF upper");
        near(histogram.cdfAt(0),.5,1e-12,"CDF midpoint");
        ok(histogram.csv().split("\n").length==21,"bin CSV length");
        int running=0;
        for(String line:histogram.csv().split("\n"))if(line.startsWith("bin,"))running++;
        ok(running==1,"CSV header present only once");
        AdvancedUncertaintyDistribution constant=new AdvancedUncertaintyDistribution(new double[]{3,3,3,3},8);
        ok(constant.min<3&&constant.max>3,"constant output auto expands display");
        ok(constant.count(4)>0||constant.count(3)>0,"constant values represented");
        near(constant.percentile(.5),3,1e-12,"constant median");
        double[] a={1,2,3};AdvancedUncertaintyDistribution snapshot=new AdvancedUncertaintyDistribution(a,8);
        a[0]=Double.NaN;ok(snapshot.cdfAt(1)>0,"input sample copied");
        reject(()->new AdvancedUncertaintyDistribution(new double[]{1,Double.NaN},8),"nan histogram data");
        reject(()->new AdvancedUncertaintyDistribution(new double[]{1,2},7),"too few bins");
        reject(()->new AdvancedUncertaintyDistribution(new double[]{1,2},41),"too many bins");
        reject(()->histogram.percentile(-.1),"negative percentile");
        reject(()->histogram.count(20),"out of range bin");
        String saved=AdvancedWorkspaceArchive.pack("g","geo","sheet","script","last");
        String hash=AdvancedSnapshotFingerprint.sha256(saved);
        ok(hash.matches("[0-9a-f]{64}"),"sha256 fingerprint format");
        ok(hash.equals(AdvancedSnapshotFingerprint.sha256(saved)),"hash reproducibility");
        ok(AdvancedSnapshotFingerprint.description(saved).contains(hash),"provenance includes fingerprint");
        ok(!hash.equals(AdvancedSnapshotFingerprint.sha256(AdvancedWorkspaceArchive.pack("g2","geo","sheet","script","last"))),"changed archive changes fingerprint");
        reject(()->AdvancedSnapshotFingerprint.sha256(saved+"corrupted"),"corrupted AWS");
        System.out.println("PASS: "+checks+" v4.21.30 histogram/CDF, constant samples, CSV and recovery fingerprint assertions");
    }
}
