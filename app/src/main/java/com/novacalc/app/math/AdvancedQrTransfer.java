package com.novacalc.app.math;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.zip.CRC32;

/** Advanced-only portable graph function text for offline QR/clipboard sharing.
 * This protocol is independent of the proprietary ClassPad QR format. */
public final class AdvancedQrTransfer {
    private static final String PREFIX="ARCMATH-GRAPH-1|";
    private AdvancedQrTransfer(){}
    public static final class Graph {
        public final String function;
        public final Expression.Angle angle;
        private Graph(String function,Expression.Angle angle){this.function=function;this.angle=angle;}
    }
    private static String check(String data){
        CRC32 crc=new CRC32();crc.update(data.getBytes(StandardCharsets.UTF_8));
        return String.format(Locale.ROOT,"%08X",crc.getValue());
    }
    public static String encode(String expression,Expression.Angle angle){
        if(angle==null||expression==null||expression.trim().isEmpty()||expression.length()>190)
            throw new IllegalArgumentException("Graph QR requires a supported function and angle unit");
        String plain=PREFIX+angle.name()+"|"+URLEncoder.encode(expression.trim(),StandardCharsets.UTF_8);
        String data=plain+"|"+check(plain);
        if(data.getBytes(StandardCharsets.UTF_8).length>ArcMathQr.V11_MAX_BYTES)
            throw new IllegalArgumentException("Expression exceeds the QR sharing limit");
        return data;
    }
    public static Graph decode(String data,Expression.Angle expectedAngle){
        if(data==null||!data.startsWith(PREFIX)||data.length()>390)
            throw new IllegalArgumentException("Clipboard does not contain ArcMath Graph QR data");
        String[] parts=data.substring(PREFIX.length()).split("\\|",-1);
        if(parts.length!=3||parts[1].isEmpty()||!parts[2].matches("[0-9A-F]{8}"))
            throw new IllegalArgumentException("Invalid graph transfer");
        String plain=PREFIX+parts[0]+"|"+parts[1];
        if(!check(plain).equals(parts[2]))
            throw new IllegalArgumentException("Graph QR checksum mismatch");
        Expression.Angle angle;
        try{angle=Expression.Angle.valueOf(parts[0]);}
        catch(IllegalArgumentException ex){throw new IllegalArgumentException("Unrecognized graph angle unit");}
        if(angle!=expectedAngle)
            throw new IllegalArgumentException("Graph angle unit differs: source uses "+angle+", current uses "+expectedAngle);
        String formula;
        try{formula=URLDecoder.decode(parts[1],StandardCharsets.UTF_8);}catch(RuntimeException bad){
            throw new IllegalArgumentException("Invalid encoded graph expression");
        }
        if(formula.trim().isEmpty()||formula.length()>190||formula.indexOf('\n')>=0)
            throw new IllegalArgumentException("Invalid graph expression");
        return new Graph(formula,angle);
    }
}
