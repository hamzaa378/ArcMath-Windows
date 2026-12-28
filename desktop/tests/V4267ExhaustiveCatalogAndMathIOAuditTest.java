package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.util.*;

/** Source-driven exhaustive Catalog leaf inventory and action dispatch parity gate.
 * This validates the real Android CatalogModel and desktop menu controller;
 * it does not substitute for a real Android activity/UI trace. */
public final class V4267ExhaustiveCatalogAndMathIOAuditTest {
    private static int assertions,leafChecks;
    private static void check(boolean yes,String why){assertions++;if(!yes)throw new AssertionError(why);}
    private static final String[] MODES={
        "Calculate","Statistics","Distribution","Spreadsheet","Table", "Equation",
        "Inequality","Complex","Base-N","Matrix","Vector","Ratio","Math Box",
        "COMP","CMPLX","STAT","BASE-N","EQN","MATRIX","TABLE","VECTOR"};
    private static String normalize(String action){
        if(action.startsWith("CAT_CONST:")){
            String[] p=action.substring(10).split(":");
            return "INSERT:"+Double.toString(CwCatalogData.constant(Integer.parseInt(p[0]),Integer.parseInt(p[1])));
        }
        if(action.startsWith("CAT_CONVERT:"))return "CONVERT:"+action.substring(12);
        return action;
    }
    private static CatalogModel.Item reference(DesktopModel m){
        CatalogModel.Item n=CatalogModel.root(m.mode(),m.cwLayout(),false);
        return m.calculatorProfile()==CalculatorProfile.CW?CatalogModel.physicalView(n,m.naturalInput(),Set.of("Calculate","Statistics","Matrix","Vector").contains(m.mode())):n;
    }
    private static int leaves(CatalogModel.Item n){
        if(!n.isGroup())return 1;
        int sum=0;for(CatalogModel.Item c:n.children)sum+=leaves(c);return sum;
    }
    private static void walk(DesktopModel m,CatalogModel.Item node,ArrayList<Integer> path){
        if(node.isGroup()){
            for(int i=0;i<node.children.size();i++){
                path.add(i);walk(m,node.child(i),path);path.remove(path.size()-1);
            }
            return;
        }
        final List<String> actions=new ArrayList<>();
        DeviceMenuController menu=new DeviceMenuController(m,actions::add);
        menu.catalog(false);
        CatalogModel.Item reference=reference(m);
        for(int depth=0;depth<path.size();depth++){
            check(menu.isOpen(),"Catalog remains open for path " + path);
            CatalogModel.Item next=reference.child(path.get(depth));
            check(Arrays.equals(menu.view().entries,reference.entries()),"Profile menu order "+reference.label);
            check(menu.view().children[path.get(depth)]==next.isGroup(),"Profile child indicator "+next.label);
            menu.choose(path.get(depth));reference=next;
        }
        check(!menu.isOpen(),"Catalog leaf closes after selection "+node.label);
        check(actions.size()==1,"One action per Catalog leaf "+node.label);
        check(normalize(node.action).equals(actions.get(0)),"Action mismatch "+node.action+" / "+actions);
        leafChecks++;
    }
    private static void templates(){
        String[] tokens={"10^(","logab(","root(","nroot(","sqrt(","cbrt(","abs("};
        for(String token:tokens){
            DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);
            MathIOEditingSession source=new MathIOEditingSession();
            switch(token){
                case "10^(":source.insertTemplate("pow10()",6);break;
                case "logab(":source.insertTemplate("logab(,)",6);break;
                case "root(":case "nroot(":source.insertTemplate("nroot(,)",6);break;
                case "sqrt(":source.insertTemplate("sqrt()",5);break;
                case "cbrt(":source.insertTemplate("cbrt()",5);break;
                case "abs(":source.insertTemplate("abs()",4);break;
            }
            m.insertCatalogToken(token);
            check(source.source().equals(m.input()),"Android MathIO token serialization "+token);
            check(source.caret()==m.cursor(),"Android MathIO editable caret "+token);
            m.undo();check(m.input().isEmpty(),"Android MathIO template undo "+token);
        }
        for(String action:new String[]{"DERIVATIVE","INTEGRAL","SUMMATION"}){
            DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);
            MathIOEditingSession expected=new MathIOEditingSession();
            if(action.equals("DERIVATIVE"))expected.derivative();
            else if(action.equals("INTEGRAL"))expected.integral();
            else expected.summation();
            check(m.insertCatalogCalculus(action),"Natural Catalog action accepted "+action);
            check(expected.source().equals(m.input()),"Android calculus MathIO document "+action);
            check(expected.caret()==m.cursor(),"Android calculus caret "+action);
            m.undo();check(m.input().isEmpty(),"Calculus template undo "+action);
        }
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);
        check(!m.insertCatalogCalculus("UNKNOWN"),"Unknown calculus action does not mutate input");
    }
    private static void conversions(){
        int total=0;
        for(int category=0;category<CwCatalogData.CONVERSION_NAMES.length;category++){
            for(int entry=0;entry<CwCatalogData.CONVERSION_NAMES[category].length;entry++){
                DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);
                m.setInput("6.25");m.insertCwConversion(category,entry);
                check(m.lcdInput().equals(CwCatalogData.presentation(category,entry,"6.25")),"CW conversion screen label "+category+":"+entry);
                m.evaluate();
                double expected=CwCatalogData.convert(category,entry,6.25);
                double actual=m.answer().re;
                check(Double.isFinite(actual)&&Math.abs(expected-actual)<=1e-9*Math.max(1,Math.abs(expected)),
                    "CW conversion value mismatch "+category+":"+entry+" expected="+expected+" actual="+actual);
                total++;
            }
        }
        check(total==CwCatalogData.totalConversions(),"All Android conversion entries exercised");
        for(int category=0;category<CwCatalogData.CONSTANT_NAMES.length;category++){
            for(int entry=0;entry<CwCatalogData.CONSTANT_NAMES[category].length;entry++){
                check(Double.isFinite(CwCatalogData.constant(category,entry)),"Finite Android constant "+category+":"+entry);
            }
        }
    }
    public static void main(String[] args){
        for(boolean cw:new boolean[]{false,true}){
            DesktopModel model=new DesktopModel();model.switchCalculatorProfile(cw?CalculatorProfile.CW:CalculatorProfile.ES);
            for(String mode:MODES){
                if(!Arrays.asList(model.modes()).contains(mode))continue;
                model.selectMode(mode);
                CatalogModel.Item root=reference(model);
                check(root.isGroup()||root.children.isEmpty(),"Catalog root type "+mode);
                if(root.children.isEmpty())continue;
                walk(model,root,new ArrayList<>());
                check(leaves(root)>0,"Catalog inventory "+mode);
            }
        }
        templates();conversions();
        System.out.println("PASS: "+assertions+" assertions; "+leafChecks+
            " Profile-filtered CatalogModel leaves traversed in Desktop menu; 7 MathIO tokens, 3 calculus templates, "+
            CwCatalogData.totalConversions()+" conversions and "+CwCatalogData.totalConstants()+" constants audited");
    }
}
