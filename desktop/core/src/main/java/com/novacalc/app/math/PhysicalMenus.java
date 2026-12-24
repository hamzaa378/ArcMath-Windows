package com.novacalc.app.math;

/**
 * Original fx-991CW SETTINGS hierarchy, including the QR version setting; ArcMath QR payloads remain independent.
 * ES uses numbered MODE / SHIFT MODE routes and must not reuse these lists.
 * Extensions are clearly labelled and placed after physical items.
 */
public final class PhysicalMenus {
    private PhysicalMenus() {}
    public static final String[] CW_SETTINGS={"Calc Settings","System Settings","Reset","Get Started"};
    public static final String[] CW_CALC={"Input/Output","Angle Unit","Number Format","Engineer Symbol",
        "Fraction Result","Complex Result","Decimal Mark","Digit Separator"};
    public static final String[] CW_SYSTEM={"Contrast","Auto Power Off","MultiLine Font","QR Code"};
    public static final String[] CW_RESET={"Settings & Data","Variable Memory","Initialize All"};
    public static final String[] CW_NUMBER_FORMAT={"Fix","Sci","Norm"};
    public static final String[] CW_IO={"MathI/MathO","MathI/DecimalO","LineI/LineO","LineI/DecimalO"};
    public static final String[] ES_MODES={"COMP","CMPLX","STAT","BASE-N","EQN","MATRIX","TABLE","VECTOR"};
    public static boolean cwCanOpenWithRight(String page,int index){
        if(index<0)return false;
        if(page.equals("CW • SETTINGS"))return index<3;
        if(page.equals("CW • Calc Settings"))return index<CW_CALC.length;
        if(page.equals("CW • System Settings"))return index<CW_SYSTEM.length;
        if(page.equals("CW • Reset"))return index<CW_RESET.length;
        if(page.equals("CW • Number Format"))return index<3;
        if(page.equals("TABLE • TOOLS"))return index==1||index==2||index==3;
        // In the original CW, RIGHT and EXE both open rows that bear a
        // submenu chevron.  These lists were previously missing the chevrons,
        // causing RIGHT to appear unresponsive although EXE worked.
        if(page.equals("STATISTICS • TOOLS"))return index<3;
        if(page.equals("STATISTICS • Edit"))return index==1;
        if(page.equals("SPREADSHEET • TOOLS")||page.startsWith("CW • SPREADSHEET • "))return index==6||index==7||index==8;
        if(page.equals("DISTRIBUTION"))return index==0||index==1||index==5||index==6;
        if(page.equals("DISTRIBUTION • TOOLS"))return index==0;
        if(page.equals("CW • MATH BOX"))return index<2;
        if(page.equals("INEQUALITY • DEGREE"))return index<3;
        if(page.equals("EQUATION"))return index==0||index==1;
        if(page.equals("BASE-N • CATALOG"))return index<3;
        return false;
    }
    /** The original CW returns from a selected radio option to the parent
     * settings page, retaining the highlighted option. An action such as a
     * reset confirmation or an app change should not use this rule. */
    public static boolean cwSettingChoiceReturnsToParent(String title){
        return title.equals("CW • Input/Output")||title.equals("CW • Angle Unit")||
            title.equals("CW • Fix")||title.equals("CW • Sci")||title.equals("CW • Norm")||
            title.equals("CW • Engineer Symbol")||title.equals("CW • Fraction Result")||
            title.equals("CW • Complex Result")||title.equals("CW • Decimal Mark")||
            title.equals("CW • Digit Separator")||title.equals("CW • Auto Power Off")||
            title.equals("CW • MultiLine Font")||title.equals("CW • QR Code");
    }
    public static boolean[] cwMenuChildren(String title,int count){
        boolean[] children=new boolean[count];
        for(int i=0;i<count;i++)children[i]=cwCanOpenWithRight(title,i);
        return children;
    }
    public static boolean esUsesNumberShortcut(){return true;}
    public static boolean cwUsesNumberShortcut(){return false;}
}
