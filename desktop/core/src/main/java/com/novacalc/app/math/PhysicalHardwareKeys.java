package com.novacalc.app.math;

/** Android keycode translation for external Bluetooth/USB keyboards.
 * Uses standard Android KeyEvent numeric constants to remain a pure-Java
 * reference tested without Android. Physical touch keymaps are unchanged.
 */
public final class PhysicalHardwareKeys {
    private PhysicalHardwareKeys() {}
    public static String translate(int code,boolean shifted,boolean ctrl,boolean commercial){
        // Ctrl+H and Ctrl+M are intentional navigation shortcuts. Ignore other
        // control chords so Android accessibility and system shortcuts still work.
        if(ctrl){
            if(code==36)return "HOME"; // H
            if(code==41)return commercial?"": "CATALOG"; // M is only an app shortcut
            return "";
        }
        if(shifted&&!commercial&&code==16)return "("; // Shift+9
        if(shifted&&!commercial&&code==7)return ")"; // Shift+0
        if(code>=7&&code<=16)return Integer.toString(code-7);
        if(code>=144&&code<=153)return Integer.toString(code-144);
        switch(code){
            case 56: case 158:return "."; // period / numpad period
            case 81: case 157:return "+";
            case 69: case 156:return commercial?"-":"−";
            case 17: case 155:return "×";
            case 76: case 154:return "÷";
            case 66: case 160: case 70: case 161:return commercial?"=":"EXE";
            case 67: case 112:return commercial?"C":"DEL";
            case 111: case 4:return commercial?"":"BACK";
            case 19:return commercial?"▲":"UP";
            case 20:return commercial?"▼":"DOWN";
            case 21:return commercial?"":"LEFT";
            case 22:return commercial?"":"RIGHT";
            case 71:return shifted&&!commercial?"(":"";
            case 72:return shifted&&!commercial?")":"";
            default:return "";
        }
    }
}
