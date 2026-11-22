#!/usr/bin/env python3
"""Hardware fidelity: original engines and keymaps remain immutable.
Only commercial Android UI feedback additions are allowed.
"""
from pathlib import Path
import hashlib
ROOT=Path(__file__).resolve().parent.parent
EXPECTED={}
for row in (ROOT/'docs/V4219_PHYSICAL_MODE_HASHES.sha256').read_text(encoding='utf-8').splitlines():
    if row.strip():
        sha,path=row.split('  ',1)
        EXPECTED[path]=sha
ui='app/src/main/java/com/novacalc/app/ui/CommercialCalculatorScreen.java'
for rel,expected in EXPECTED.items():
    if rel == ui:continue
    if hashlib.sha256((ROOT/rel).read_bytes()).hexdigest()!=expected:
        raise SystemExit('FAIL: physical engine/keymap changed: '+rel)
s=(ROOT/ui).read_text(encoding='utf-8')
changes=[
('Button b=new FeedbackButton(activity);','Button b=new Button(activity);'),
('final String[] core=djModel?', 'final String[] items=djModel?'),
('''        final String[] items=java.util.Arrays.copyOf(core,core.length+2);
        items[core.length]="App touch vibration: "+(activity.getPreferences(0).getBoolean("haptic",true)?"On":"Off");
        items[core.length+1]="App key sound: "+(activity.getPreferences(0).getBoolean("keySound",false)?"On":"Off");
''',''),
('''                    if(which==core.length){
                        boolean enabled=!activity.getPreferences(0).getBoolean("haptic",true);
                        activity.getPreferences(0).edit().putBoolean("haptic",enabled).apply();
                        showOptions();return;
                    }
                    if(which==core.length+1){
                        boolean enabled=!activity.getPreferences(0).getBoolean("keySound",false);
                        activity.getPreferences(0).edit().putBoolean("keySound",enabled).apply();
                        showOptions();return;
                    }
''','')]
for new,old in changes:
    if s.count(new)!=1:raise SystemExit('FAIL: commercial feedback patch missing or unexpected: '+new[:60])
    s=s.replace(new,old,1)
if hashlib.sha256(s.encode('utf-8')).hexdigest()!=EXPECTED[ui]:
    raise SystemExit('FAIL: commercial screen has changes beyond approved feedback/UI settings')
main=(ROOT/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text(encoding='utf-8')
skin=(ROOT/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text(encoding='utf-8')
assert 'activeForm!=null && enhancedProfile' in main
assert 'if(enhancedProfile&&entryOpen' in skin
assert 'if(!enhancedProfile || calculatorProfile!=CalculatorProfile.ENHANCED)return;' in main
assert 'NOVACALC_QUICK_TOOLS' not in skin
assert 'KeyFeedback.emit(this,vibration,sound)' in skin
print('PASS: 5 historical physical engine/keymap files byte-identical')
print('PASS: commercial UI contains exactly the approved feedback/settings additions')
print('PASS: Advanced-to-physical feature isolation retained')
