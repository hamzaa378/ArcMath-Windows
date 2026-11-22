import com.novacalc.app.math.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/** Emits app-generated QR matrices for inspection by independent scanners. */
public final class V42133QrFixture {
    public static void main(String[] args) throws Exception {
        if(args.length!=1)throw new IllegalArgumentException("output directory required");
        Path out=Path.of(args[0]);Files.createDirectories(out);
        String[] texts={
            ArcMathQr.OFFICIAL_CW_MANUAL,
            "Hello, QR 123",
            "x".repeat(ArcMathQr.V3_MAX_BYTES),
            "x".repeat(ArcMathQr.V11_MAX_BYTES),
            "x²+π=5 ∑ € 東京",
            AdvancedQrTransfer.encode("sin(x)+a*x^2",Expression.Angle.RAD)
        };
        int[] versions={11,3,3,11,11,11};
        for(int index=0;index<texts.length;index++){
            ArcMathQr.Symbol qr=ArcMathQr.encode(texts[index],versions[index]);
            StringBuilder modules=new StringBuilder();
            for(int y=0;y<qr.size;y++){
                for(int x=0;x<qr.size;x++)modules.append(qr.dark(x,y)?'1':'0');
                modules.append('\n');
            }
            String name="qr_"+index;
            Files.writeString(out.resolve(name+".txt"),modules,StandardCharsets.US_ASCII);
            Files.writeString(out.resolve(name+".payload"),texts[index],StandardCharsets.UTF_8);
        }
    }
}
