package com.novacalc.app.math;

import java.util.LinkedHashSet;
import java.util.Set;

/** Character-level field comparisons; no undocumented payload semantics inferred. */
public final class CasioPayloadDiff {
    private CasioPayloadDiff(){}
    public static final class FieldDiff {
        public final String field;
        public final int leftLength,rightLength,commonPrefix,commonSuffix;
        public final boolean added,removed,changed;
        FieldDiff(String field,String a,String b){
            this.field=field;added=a==null;removed=b==null;
            String x=a==null?"":a,y=b==null?"":b;
            leftLength=x.length();rightLength=y.length();changed=!x.equals(y)||added||removed;
            int prefix=0;while(prefix<Math.min(x.length(),y.length())&&x.charAt(prefix)==y.charAt(prefix))prefix++;
            int suffix=0;while(suffix<Math.min(x.length(),y.length())-prefix&&
                x.charAt(x.length()-1-suffix)==y.charAt(y.length()-1-suffix))suffix++;
            commonPrefix=prefix;commonSuffix=suffix;
        }
        public String summary(){return field+": "+(added?"added":removed?"removed":changed?"changed":"identical")+
            ", lengths "+leftLength+" → "+rightLength+", common prefix "+commonPrefix+
            ", common suffix "+commonSuffix;}
    }
    public static String compare(String first,String second){
        var a=CasioClassWizLink.inspect(first);
        var b=CasioClassWizLink.inspect(second);
        StringBuilder out=new StringBuilder("ClassWiz captured-envelope differential\n"
            +"Only field-level byte changes; no proprietary opcode claims.\n");
        out.append("Routes: ").append(a.route).append(" → ").append(b.route).append('\n');
        Set<String> keys=new LinkedHashSet<>(a.fields.keySet());keys.addAll(b.fields.keySet());
        for(String key:keys){
            FieldDiff diff=new FieldDiff(key,a.fields.get(key),b.fields.get(key));
            out.append(diff.summary()).append('\n');
        }
        return out.toString();
    }
}
