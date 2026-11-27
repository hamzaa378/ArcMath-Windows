package com.novacalc.app.math;

import java.util.LinkedHashMap;
import java.util.Map;

/** Explicit, locally generated support report. No device IDs, personal files,
 * full history, remote URLs or personal data are read by this class. */
public final class PhysicalDiagnosticReport {
    private PhysicalDiagnosticReport(){}
    public static String create(String version,String profile,String app,String angle,
        String ioMode,String expression,int cursor,String result,String errorLabel,
        String menuPath){
        if(cursor<0)throw new IllegalArgumentException("Negative cursor");
        Map<String,String> fields=new LinkedHashMap<>();
        fields.put("ArcMath version",version);
        fields.put("Calculator profile",profile);
        fields.put("Calculator app",app);
        fields.put("Angle unit",angle);
        fields.put("Input/Output setting",ioMode);
        fields.put("Menu path (visible)",menuPath);
        fields.put("Expression preview",limit(expression,128));
        fields.put("Cursor",Integer.toString(cursor));
        fields.put("Displayed result preview",limit(result,128));
        fields.put("LCD error",limit(errorLabel,60));
        StringBuilder report=new StringBuilder("ArcMath local fidelity diagnostic\n");
        for(Map.Entry<String,String> field:fields.entrySet()){
            report.append(field.getKey()).append(": ")
                .append(clean(field.getValue())).append('\n');
        }
        report.append("Device comparison: NOT VERIFIED\n")
            .append("No logs, files or identifiers uploaded automatically.\n");
        return report.toString();
    }
    private static String limit(String text,int max){
        if(text==null)return "(none)";
        return text.length()<=max?text:text.substring(0,max)+"…";
    }
    private static String clean(String source){
        return source.replace('\r',' ').replace('\n',' ')
                .replace('\u0000',' ');
    }
}
