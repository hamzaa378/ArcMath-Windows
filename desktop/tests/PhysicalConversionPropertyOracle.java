package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.util.*;
/** NIST SP811 unit relationships with independent literal rational factors.
 * Factors available only as published approximations are not hardware pins. */
public class PhysicalConversionPropertyOracle{
 static final MathContext GUARD=new MathContext(50,RoundingMode.HALF_UP);
 static final String[] FACTORS={"2.54","0.3048","0.9144","1.609344","1852","4046.8564224","3.785411784","4.54609","30856775814913.67","0.27777777777777777777777777777777777777777777777778","28.349523125","0.45359237","101325","133.322387415","0.7456998715822702","98066.5","9.80665","6.894757293168","0","0.2389029576195718853380496201442964317491996741492"};
 static final int[][] CW={{0,0},{0,2},{0,4},{0,6},{0,8},{1,0},{2,0},{2,2},{0,10},{4,0},{3,0},{3,2},{5,0},{5,2},{7,0},{5,4},{6,0},{5,6},{8,0},{6,2}};
 static final BigDecimal FIVE=BigDecimal.valueOf(5),NINE=BigDecimal.valueOf(9),OFF=BigDecimal.valueOf(32);
 static BigDecimal reference(BigDecimal v,int pair,boolean inverse){
  if(pair==18)return inverse?v.multiply(NINE).divide(FIVE,GUARD).add(OFF):v.subtract(OFF).multiply(FIVE).divide(NINE,GUARD);
  if(pair==19)return inverse?v.multiply(new BigDecimal("4.1858")):v.divide(new BigDecimal("4.1858"),GUARD);
  BigDecimal factor=new BigDecimal(FACTORS[pair]);
  return inverse?v.divide(factor,GUARD):v.multiply(factor);
 }
 static int checks;
 static void verify(String source,BigDecimal expected,boolean es){
  Complex c=Expression.evalPhysical(source,Expression.Angle.DEG,Map.of(),Map.of(),true,es,new DisplayFormat());
  BigDecimal actual=c.decimalValue()!=null?c.decimalValue():BigDecimal.valueOf(c.re);
  BigDecimal tol=expected.abs().max(BigDecimal.ONE.scaleByPowerOfTen(-70)).scaleByPowerOfTen(es?-13:-20);
  if(actual.subtract(expected).abs().compareTo(tol)>0)throw new AssertionError(source+" expected "+expected+" got "+actual+" (tol "+tol+")");
  checks++;
 }
 public static void main(String[] args){
  Random rng=new Random(4122623);
  for(int pair=0;pair<20;pair++)for(int inv=0;inv<2;inv++)for(boolean es:new boolean[]{false,true}){
   String tok=es?EsScientificToken.conversion(pair*2+1+inv):CwScientificToken.conversion(CW[pair][0],CW[pair][1]+inv);
   for(int i=0;i<80;i++){
    BigDecimal v=BigDecimal.valueOf(rng.nextInt(2000001)-1000000,3).scaleByPowerOfTen(rng.nextInt(21)-10);
    BigDecimal expected=reference(v,pair,inv==1);
    verify(v.toPlainString()+tok,expected,es);
   }
  }
  // NIST CODATA exact SI values and exact derived quantities.
  String[] tokens={CwScientificToken.constant(0,0),CwScientificToken.constant(0,2),CwScientificToken.constant(1,2),CwScientificToken.constant(3,1),CwScientificToken.constant(3,2),CwScientificToken.constant(3,3),CwScientificToken.constant(3,5)};
  String[] exact={"6.62607015e-34","299792458","1.602176634e-19","96485.3321233100184","6.02214076e23","1.380649e-23","8.31446261815324"};
  for(int i=0;i<tokens.length;i++)verify(tokens[i],new BigDecimal(exact[i]),false);
  System.out.println("PASS "+checks+" independent calculations across 40 CW and 40 ES unit commands and exact SI constants");
 }
}
