#!/usr/bin/env python3
"""Static removal gate: the Expression compatibility API is not a parser."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
expr=(root/'app/src/main/java/com/novacalc/app/math/Expression.java').read_text()
ast=(root/'app/src/main/java/com/novacalc/app/math/MathIOEvaluator.java').read_text()
ui=(root/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
checks={
    'No old recursive-descent sum parser': 'private Complex sum()' not in expr,
    'No old recursive-descent term parser': 'private Complex term()' not in expr,
    'No old string scanner position': 'private int pos;' not in expr,
    'No old atom lexer': 'private Complex atom()' not in expr,
    'LineIO delegates to AST evaluator': 'MathIOEvaluator.eval(MathIODocument.parse(source)' in expr,
    'Statement chain delegates to AST evaluator': 'MathIOEvaluator.evalStatements(source,angle,vars,definitions)' in expr,
    'No string fallback from MathIO': 'Expression.eval(NaturalMathEditor.completeForEvaluation' not in ast,
    'Registered f/g use the AST evaluator': 'new Evaluator(angle,bound,definitions,recursion+1,registered)' in ast,
    'Production scalar equation uses AST statements': 'MathIOEvaluator.evalStatements(evaluated,angle' in ui,
    'No production legacy statement call': 'Expression.evalStatements(evaluated' not in ui,
}
for label,good in checks.items():
    print(('PASS' if good else 'FAIL')+': '+label)
if not all(checks.values()):raise SystemExit(1)
