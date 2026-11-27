package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.*;
/** Java 17 portable checks for the authoritative Android 4.21.34 models. */
public final class V426Android42134ParityTest {
  private static int count;
  private static void yes(boolean condition,String why){count++;if(!condition)throw new AssertionError(why);}
  private static void same(Object actual,Object expected,String why){
    yes(Objects.equals(actual,expected),why+": expected "+expected+" got "+actual);
  }
  private static DesktopModel profile(CalculatorProfile p){
    DesktopModel m=new DesktopModel();m.switchCalculatorProfile(p);return m;
  }
  private static void inputOutputAndMenu(){
    DesktopModel cw=profile(CalculatorProfile.CW);
    DeviceMenuController ui=new DeviceMenuController(cw,x->{});
    ui.settings();ui.press("EXE");ui.press("EXE");
    same(ui.view().title,"CW • Input/Output","CW IO submenu source");
    same(Arrays.asList(ui.view().entries),Arrays.asList(PhysicalMenus.CW_IO),"Original four options");
    for(int n=0;n<4;n++){
      cw.selectInputOutput(n);
      PhysicalInputOutput.Choice source=PhysicalInputOutput.cw(n);
      same(cw.inputOutputChoice(),n,"CW choice "+n);
      same(cw.naturalInput(),source.naturalInput,"CW naturalInput "+n);
      same(cw.naturalOutput(),source.exactOutput,"CW exactOutput "+n);
      same(cw.linearOutput(),source.linearOutput,"CW linearOutput "+n);
      cw.selectMode("Calculate");cw.setInput("1/2");cw.evaluate();
      if(source.exactOutput)yes(cw.result().contains("1/2"),"Exact output fraction mode "+n+" result "+cw.result());
      else yes(!cw.result().contains("1/2"),"DecimalO forces decimal for "+n+" result "+cw.result());
    }
    cw.selectInputOutput(2);
    ui.close();ui.settings();ui.press("EXE");ui.press("EXE");
    // On the CW physical menu, choosing a highlighted option returns one level.
    ui.press("DOWN");ui.press("DOWN");ui.press("EXE");
    same(ui.view().title,"CW • Calc Settings","CW choice returns to parent");
    same(cw.inputOutputChoice(),2,"Selected LineI/LineO");
    yes(!cw.naturalInput()&&cw.naturalOutput()&&cw.linearOutput(),"LineIO exact linear fraction");
    ui.close();ui.settings();ui.press("DOWN");ui.press("EXE");
    same(ui.view().title,"CW • System Settings","CW System Settings submenu");
    for(int i=0;i<3;i++)ui.press("DOWN");
    ui.press("EXE");same(ui.view().title,"CW • QR Code","CW QR setting present");
    ui.press("DOWN");ui.press("EXE");
    same(cw.cwQrVersion(),11,"CW QR v11 selected");
    same(ui.view().title,"CW • System Settings","CW QR choice returns to parent");
    ui.press("UP");ui.press("UP");ui.press("EXE");
    same(ui.view().title,"CW • Auto Power Off","CW power submenu");
    ui.press("DOWN");ui.press("EXE");
    same(cw.autoPowerOffMinutes(),60,"Auto-power setting");
    same(ui.view().title,"CW • System Settings","CW power choice returns to parent");
    DesktopModel es=profile(CalculatorProfile.ES);
    DeviceMenuController esMenu=new DeviceMenuController(es,x->{});
    esMenu.settings();esMenu.press("1");esMenu.press("2");
    same(es.inputOutputChoice(),1,"ES MathI/LineO");
    yes(es.naturalInput()&&es.naturalOutput()&&es.linearOutput(),"ES exact LineO");
    esMenu.settings();esMenu.press("2");
    same(es.inputOutputChoice(),2,"ES LineIO choice");
    yes(!es.naturalInput()&&es.naturalOutput()&&es.linearOutput(),"ES LineIO exact");
  }
  private static void tableAndProfileState() throws Exception {
    DesktopModel m=profile(CalculatorProfile.CW);
    m.selectInputOutput(0);m.selectMode("Table");
    m.storedNumberTable=new NumberTable(new String[][]{{"1","2","3"}},NumberTable.BOTH);
    m.tableF="x+1";m.tableG="x+2";m.tableType=NumberTable.BOTH;
    m.tableStart=1;m.tableEnd=5;m.tableStep=2;
    m.selectInputOutput(0);
    yes(m.storedNumberTable!=null,"Same CW setting leaves Table intact");
    m.selectInputOutput(1);
    yes(m.storedNumberTable==null,"MathO -> DecimalO must clear Table rows");
    same(m.tableF,"","MathO -> DecimalO must clear f(x)");
    same(m.tableG,"","MathO -> DecimalO must clear g(x)");
    same(m.tableType,NumberTable.BOTH,"Table Type retained");
    same(m.tableStart,1.0,"Table Range start retained");
    m.selectInputOutput(2);m.switchCalculatorProfile(CalculatorProfile.ES);
    yes(m.naturalInput()&&m.naturalOutput()&&!m.linearOutput(),"ES restores independent MathO");
    m.selectInputOutput(1);m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
    yes(m.naturalInput()&&m.naturalOutput()&&!m.linearOutput(),"Advanced independent of ES/CW");
    m.selectInputOutput(3);m.switchCalculatorProfile(CalculatorProfile.CW);
    yes(!m.naturalInput()&&m.naturalOutput()&&m.linearOutput(),"CW preserved LineO choice");
    Path tmp=Files.createTempFile("arcmath-v426-",".properties");
    try {
      new DesktopStateStore(tmp).save(m);
      DesktopModel restored=new DesktopModel();new DesktopStateStore(tmp).load(restored);
      same(restored.inputOutputChoice(CalculatorProfile.CW),2,"CW persists");
      same(restored.inputOutputChoice(CalculatorProfile.ES),1,"ES persists");
      same(restored.inputOutputChoice(CalculatorProfile.ENHANCED),3,"Advanced persists");
      restored.switchCalculatorProfile(CalculatorProfile.ENHANCED);
      yes(!restored.naturalOutput()&&restored.linearOutput(),"Advanced decimal mode restored");
      same(restored.cwQrVersion(),3,"QR defaults on new model");
    } finally { Files.deleteIfExists(tmp); }
  }
  private static void tableHeadingAndOtherApps(){
    DesktopModel cw=profile(CalculatorProfile.CW);cw.selectMode("Table");
    HardwareModeSession session=new HardwareModeSession(cw,new DesktopModeService(cw));
    same(session.screen(),HardwareModeSession.Screen.ANDROID_TABLE,"Table opens on LCD");
    same(session.view().grid.headings.length,3,"CW f(x),g(x) headers");
    yes(session.touchTableHeader(1),"Tap f(x) enters editor");
    same(session.screen(),HardwareModeSession.Screen.ANDROID_FORM,"f(x) in-LCD input");
    same(session.view().title,"Define f(x)","f heading title");
    session.press("x");session.press("EXE");
    same(session.screen(),HardwareModeSession.Screen.RESULT,"f(x) editor acknowledges definition");
    session.press("BACK");
    same(session.screen(),HardwareModeSession.Screen.ANDROID_TABLE,"BACK from definition restores Table");
    same(cw.tableF,"x","f(x) stored from physical keys");
    yes(session.touchTableHeader(2),"Tap g(x) enters editor");
    same(session.view().title,"Define g(x)","g heading title");
    session.press("x");session.press("+");session.press("1");session.press("EXE");
    same(cw.tableG,"x+1","g(x) stored from physical keys");
    session.press("BACK");
    yes(!session.touchTableHeader(0),"x column has no formula editor");
    cw.selectMode("Spreadsheet");
    HardwareModeSession sheet=new HardwareModeSession(cw,new DesktopModeService(cw));
    yes(!sheet.touchTableHeader(1),"Spreadsheet header must not open Table function editor");
    DesktopModel es=profile(CalculatorProfile.ES);es.selectMode("TABLE");
    HardwareModeSession esTable=new HardwareModeSession(es,new DesktopModeService(es));
    yes(!esTable.touchTableHeader(1),"ES Table uses its own function/range wizard");
    DesktopModel adv=profile(CalculatorProfile.ENHANCED);adv.selectMode("Table");
    HardwareModeSession advanced=new HardwareModeSession(adv,new DesktopModeService(adv));
    yes(advanced.touchTableHeader(1),"Advanced retains CW heading workflow");
  }
  public static void main(String[] args)throws Exception{
    inputOutputAndMenu();tableAndProfileState();tableHeadingAndOtherApps();
    System.out.println("PASS: "+count+" Android 4.21.34 input-output/profile/table-heading parity assertions");
  }
}
