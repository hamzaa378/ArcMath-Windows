"""Independent Python Decimal context for physical arithmetic approximation."""
from decimal import Decimal, localcontext, ROUND_HALF_UP
from pathlib import Path
import csv,random
rng=random.Random(42623127)
rows=[]
def make():
    return Decimal(str(rng.randrange(-9999999999999999999999999,9999999999999999999999999))+"E"+str(rng.randint(-35,20)))
for digits in [15,23]:
    with localcontext() as ctx:
        ctx.prec=digits
        ctx.rounding=ROUND_HALF_UP
        for _ in range(1300):
            # input literals intentionally exceed selected precision
            ar=make();br=make();cr=make()
            # Use exact lexical inputs; round each to device context.
            a,b,c=+ar,+br,+cr
            if b==0: b=Decimal(1);br=Decimal(1)
            expr=rng.choice(["cancel","divide","product","difference"])
            if expr=="cancel": text=f"({ar}+({br}))-({ar})";value=(a+b)-a
            elif expr=="divide": text=f"({ar}/({br}))*({cr})";value=(a/b)*c
            elif expr=="product": text=f"({ar}*({br}))+({cr})";value=(a*b)+c
            else: text=f"({ar}-({br}))/({cr if cr else 1})";value=(a-b)/(c if c else 1)
            if abs(value)>Decimal("9.999999999E99"):continue
            if abs(value)<Decimal("1E-99"):value=Decimal(0)
            rows.append((digits,text,str(value)))
path=Path(__file__).resolve().parents[1]/"desktop/tests/fixtures/decimal_reference.csv"
with path.open("w",newline="") as f:
    w=csv.writer(f,lineterminator="\n")
    w.writerow(["digits","expression","value"])
    w.writerows(rows)
print(f"{len(rows)} Python Decimal expectations; seed 42623127")
