#!/usr/bin/env python3
"""Source-level proof of renderer/wiring paths. Not a substitute for phone tests."""
from pathlib import Path
r=Path(__file__).resolve().parent.parent
ui=(r/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text()
main=(r/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
tests=[
 ('new layout invoked for natural input', 'naturalDisplay&&drawNaturalMath(c,expression,ink)' in ui),
 ('natural input anchored to LCD left', 'float left=lcd.left+13,right=lcd.right-12;' in ui),
 ('natural input clipped to LCD', 'c.clipRect(left-1,top-1,right+1,bottom+2);' in ui),
 ('cursor-following horizontal scrolling', 'caretX-visible*.72f' in ui),
 ('fraction answer respects Math/Decimal output setting', 'naturalOutput&&' in ui and 'drawFractionAnswer(c,result,ink)||drawSymbolicAnswer(c,result,ink)' in ui),
 ('statistics values follow labels inline', 'statisticsResultsLabels[at]+" = "+statisticsResultsValues[at]' in ui),
 ('no right-edge statistics value column', 'right(c,"= "+statisticsResultsValues[at]' not in ui),
 ('statistic values scale to width', 'textWidth(text,size)>maximum' in ui),
 ('CW digit separator configurable', 'display.setDigitSeparator(j==0)' in main),
 ('CW decimal mark configurable', 'display.setDecimalComma(j==1)' in main),
 ('CW complex result configurable', 'complexPolar=j==1' in main),
 ('CW MathI/DecimalO configured separately', 'naturalInputOutput(j<2,j==0||j==2)' in main),
 ('ES MthIO LineO configured separately', 'naturalInputOutput(true,j==0)' in main),
 ('stat calculator EXE option route retained', 'StatisticsResultLayout.openOptionsOnExe(cwProfile,statTyping)' in main),
 ('split stats tools retained', 'private void statsTools()' in main),
 ('first launch style chooser retained', 'skin.showProfileChooser()' in main),
 ('separate nav pad touch and drawing geometry', 'NavigationPad.select' in ui and 'pressedNav.equals' in ui),
 ('nav press has visible feedback', 'pressedNav=' in ui and 'invalidate();return true;' in ui),
 ('LCD swipe navigation for tables', 'lcd.contains(touchDownX,touchDownY)' in ui),
 ('CW HOME rendered in 3 by 2 tiles', 'int row=i/3,col=i%3' in ui),
 ('CW HOME tap uses 3 columns', 'int idx=page*6+row*3+col' in ui),
 ('Math Box list/relative-frequency drawings', 'private void drawMathBox' in ui),
 ('Math Box keypad actions routed', 'if(skin.isMathBoxOpen())' in main),
 ('Math Box result-type menu actually wired', 'showMathBoxResultType(s)' in main),
]
for description,pass_ in tests:
    if not pass_:raise AssertionError(description)
print(f'PASS: {len(tests)} v2.0 LCD geometry, format settings and app workflow source contracts')
print('NOTE: Static source assertions, not visual or touchscreen device tests.')
