import test from 'node:test';
import assert from 'node:assert/strict';
import {inspectPayload,inspectCasioUrl,inspectArcMathGraph,compileGraph} from '../interop-core.mjs';
const casio='http://wes.casio.com/math/index.php?q=I-234F+U-000000000000+M-X100000000+S-05099';
test('Casio example URL is recognized without claiming payload or checksum validation',()=>{
  const r=inspectPayload(casio);
  assert.equal(r.type,'casio-url');assert.equal(r.hasCommonFields,true);
  assert.equal(r.manufacturerPayloadVerified,false);assert.equal(r.fields.I,'234F');assert.equal(r.transport,'http');
});
test('alternate documented URL routes and encoded separators',()=>{
  assert.equal(inspectCasioUrl(casio.replace('/math/','/ncal/')).path,'/ncal/index.php');
  assert.equal(inspectCasioUrl(casio.replace('+U-','%20U-')).fields.U,'000000000000');
  assert.equal(inspectCasioUrl(casio.replace('+U-','%2BU-')).fields.U,'000000000000');
});
test('untrusted hosts and invalid URL payloads fail closed',()=>{
  for(const s of [casio.replace('wes.casio.com','wes.casio.com.attacker.example'),
    casio.replace('wes.casio.com','wes.casio.com@attacker.example'),
    casio.replace('http','javascript'),casio+'#fragment',casio+'&evil=1',
    casio.replace('q=','x='),casio.replace('I-234F','I-%3C'),casio.replace('+U-','+I-'),
    casio.replace('I-234F','I-234F+X-%0A')]) assert.throws(()=>inspectCasioUrl(s));
});
test('partial captured URL is not marked complete',()=>{
  const r=inspectCasioUrl(casio.replace('+M-X100000000+S-05099',''));
  assert.equal(r.hasCommonFields,false);
});
test('ArcMath v1 portable graph CRC verified with known fixture',()=>{
  const data='ARCMATH-GRAPH-1|RAD|sin%28x%29%2Bx%5E2|18578BF3';
  const parsed=inspectArcMathGraph(data);
  assert.equal(parsed.formula,'sin(x)+x^2');
  assert.equal(parsed.angle,'RAD');
  assert.throws(()=>inspectArcMathGraph(data.replace('18578BF3','18578BF2')));
});
test('safe math preview, with no arbitrary JS evaluation',()=>{
  assert.equal(compileGraph('x^2+1')(2),5);
  assert.ok(Math.abs(compileGraph('sin(x)','DEG')(90)-1)<1e-12);
  assert.equal(compileGraph('-(x^2)')(3),-9);
  assert.equal(compileGraph('sqrt(9)+log(100)')(0),5);
  for(const s of ['alert(1)','window.location','x;1','x**2','x()'])assert.throws(()=>compileGraph(s));
});
test('reject unknown and tampered barcode content',()=>{
  assert.throws(()=>inspectPayload('https://evil.example/foo?q=I-1234'));
  assert.throws(()=>inspectPayload('ARCMATH-GRAPH-1|RAD|x%5E2|AABBCCDD'));
});
