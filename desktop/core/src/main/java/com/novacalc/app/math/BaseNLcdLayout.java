package com.novacalc.app.math;

/** Fixed-width LCD layout for original ClassWiz Base-N results.
 * This class owns only formatting, never changes the calculation's bit pattern.
 */
public final class BaseNLcdLayout {
    private BaseNLcdLayout(){}
    public static String radixHeading(String mode,boolean cw){
        String value=mode==null?"":mode.toLowerCase(java.util.Locale.ROOT);
        String name=value.endsWith("bin")?"Binary":value.endsWith("oct")?"Octal":
                    value.endsWith("hex")?"Hexadecimal":"Decimal";
        return cw?"["+name+"]":name.substring(0,3);
    }
    /** Returns one 16-bit row for ES or two 16-bit rows for CW 32-bit binary.
     * Spaces group the exact digits; concatenating the rows removes only spaces.
     */
    public static String[] binaryRows(String digits){
        if(digits==null || !(digits.length()==16||digits.length()==32))
            throw new IllegalArgumentException("16 or 32 binary digits required");
        for(int i=0;i<digits.length();i++)if(digits.charAt(i)!='0'&&digits.charAt(i)!='1')
            throw new IllegalArgumentException("Nonbinary digit");
        if(digits.length()==16)return new String[]{group(digits)};
        return new String[]{group(digits.substring(0,16)),group(digits.substring(16))};
    }
    private static String group(String digits){
        StringBuilder out=new StringBuilder(digits.length()+3);
        for(int i=0;i<digits.length();i++){
            if(i>0&&i%4==0)out.append(' ');
            out.append(digits.charAt(i));
        }
        return out.toString();
    }
    public static boolean binaryMode(String mode){
        return mode!=null&&mode.toLowerCase(java.util.Locale.ROOT).endsWith("bin");
    }
}
