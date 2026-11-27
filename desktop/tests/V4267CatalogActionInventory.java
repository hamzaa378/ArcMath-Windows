package com.novacalc.desktop;

import com.novacalc.app.math.CatalogModel;
import java.util.*;

/** Machine-readable source inventory; no optimistic parity claims for contextual actions. */
public final class V4267CatalogActionInventory {
    private static final String[] CW_MODES={"Calculate","Statistics","Distribution","Spreadsheet","Table","Equation",
       "Inequality","Complex","Base-N","Matrix","Vector","Ratio","Math Box"};
    private static String csv(String x){return "\""+(x==null?"":x).replace("\"","\"\"")+"\"";}
    private static String[] status(String mode,String action){
        boolean scalar=mode.equals("Calculate")||mode.equals("Complex");
        boolean stat=mode.equals("Statistics");
        if(!scalar&&!stat)return new String[]{"CONTEXTUAL_REVIEW","Mode-specific AndroidModeFlow/HardwareModeSession handlers; direct Catalog leaf screen parity not yet established"};
        if(stat){
            if(action.startsWith("STAT_VALUE:"))return new String[]{"IMPLEMENTED_CHECKED","Statistics Calc live-variable insertion; see v4266 tests"};
            if(action.equals("STAT_REG"))return new String[]{"IMPLEMENTED_CHECKED","CW regression-selection workflow; see v4266 tests"};
            if(action.equals("STAT_NORM")||action.equals("STAT_STANDARDIZE")||action.equals("STAT_ESTIMATE"))
                return new String[]{"UNPORTED_CONTEXTUAL","Statistics Catalog action currently returns unavailable"};
            if(action.startsWith("INSERT:")||action.startsWith("CAT_CONST:")||action.startsWith("CAT_CONVERT:")||
               action.equals("ROUND_OFF")||action.equals("RANDOM_INTEGER"))return new String[]{"IMPLEMENTED_CHECKED","Statistics Calc editor action with shared Android math"};
            return new String[]{"UNPORTED_CONTEXTUAL","Statistics Calc editor does not yet handle this semantic Catalog command"};
        }
        if(action.startsWith("INSERT:")||action.startsWith("CAT_CONST:")||action.startsWith("CAT_CONVERT:")||
           action.equals("RANDOM_INTEGER")||action.equals("ROUND_OFF"))
            return new String[]{"IMPLEMENTED_CHECKED","Shared Android token/constants/conversions and MathIO template paths"};
        if(action.equals("DERIVATIVE")||action.equals("INTEGRAL")||action.equals("SUMMATION"))
            return new String[]{"PARTIAL_MATHIO","Natural MathIO template works; Android linear-input parameter form is not ported"};
        if(action.equals("RECT_TO_POLAR")||action.equals("POLAR_TO_RECT")||action.equals("SEXAGESIMAL"))
            return new String[]{"UNPORTED_CONTEXTUAL","Android parameter form not yet ported to desktop"};
        return new String[]{"UNPORTED_CONTEXTUAL","Missing end-to-end catalog action path"};
    }
    private static int count;
    private static void visit(String mode,String path,CatalogModel.Item n){
        String here=path.isEmpty()?n.label:path+" > "+n.label;
        if(n.isGroup()){
            for(CatalogModel.Item child:n.children)visit(mode,here,child);
            return;
        }
        String[] state=status(mode,n.action);
        System.out.println(csv(mode)+","+csv(here)+","+csv(n.action)+","+csv(state[0])+","+csv(state[1]));
        count++;
    }
    public static void main(String[] args){
        System.out.println("CW_Mode,Android_Catalog_Path,Android_Action,Windows_Source_Status,Verification_Boundary");
        for(String mode:CW_MODES){
            CatalogModel.Item root=CatalogModel.root(mode,true,mode.equals("Statistics"));
            if(root.children.isEmpty()){
                System.out.println(csv(mode)+",\"CATALOG\",\"\",\"CONTEXTUAL_REVIEW\",\"CW Base-N uses its separate mode catalog\"");
                continue;
            }
            visit(mode,"",root);
        }
        // FUNCTION has a distinct key, not a root Catalog category.
        visit("Calculate","FUNCTION key",CatalogModel.functions());
        System.err.println("AUDIT: "+count+" Android CW catalog/function action leaves in source inventory");
    }
}
