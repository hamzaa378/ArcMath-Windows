package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
public class SpreadsheetArtworkAudit {
 static void testScreen(Path shots)throws Exception{
  test("CW original spreadsheet header, blank cells, visible rows and confirmed example",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");cap(a,"7","×","5","EXE","7","×","6","EXE","SHIFT","4","2","+","7","EXE");
   var t=TableSheetEnterAudit.grid(a);
   demand(t.firstRow==0&&t.selectedRow==3,"A4 selected with rows 1-4 still visible");
   demand(t.headings.length==4&&t.values.length==4,"four-column four-row grid");
   demand(t.values[0][0].equals("35")&&t.values[1][0].equals("42")&&t.values[2][0].equals("49"),"original screenshot data");
   demand(t.values[3][0].isEmpty()&&t.values[0][1].isEmpty(),"blank cell values");
   var g=LcdTouchMap.dataGrid(t,true);
   demand(g.top()==111&&g.y(1)-g.y(0)==20,"original data grid below status");
   for(int[] size:new int[][]{{540,590},{1100,790},{1500,1000}}){
    size(a,size[0],size[1]);
    // Dark header background at a point outside the glyph.
    demand(PhysicalLcdParityAudit.ink(a,g.x(1)+3,g.top()+3,g.x(1)+12,g.top()+11)>0,"shaded column header missing");
    for(int c=0;c<=4;c++)demand(PhysicalLcdParityAudit.rail(a,g.x(c),g.top(),g.y(4))>.70,"missing column rail "+c);
    demand(PhysicalLcdParityAudit.ink(a,g.x(2)+8,g.y(1)+5,g.x(2)+g.column()-8,g.y(1)+g.row()-5)==0,"empty cell has nonblank dots");
   }
   paintNamed(a,shots,"CW-spreadsheet-example1-A4");
   cap(a,"UP","UP","UP","RIGHT","SHIFT","(","SHIFT","4","1","+","7","EXE");
   t=TableSheetEnterAudit.grid(a);demand(t.firstRow==0&&t.selectedColumn==1&&t.selectedRow==1&&t.values[0][1].equals("42"),"B2 after formula B1");
   paintNamed(a,shots,"CW-spreadsheet-example1-B2");
  });
  test("CW sheet viewport scroll follows highlighted cell only at edges and pointer maps exact cell",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");
   cap(a,"DOWN","DOWN","DOWN");demand(TableSheetEnterAudit.grid(a).firstRow==0,"early viewport scroll");
   cap(a,"DOWN");demand(TableSheetEnterAudit.grid(a).firstRow==1,"scroll on bottom edge");
   cap(a,"UP");demand(TableSheetEnterAudit.grid(a).firstRow==1,"scroll did not retain visible rows");
   cap(a,"RIGHT","RIGHT","RIGHT","RIGHT");var t=TableSheetEnterAudit.grid(a);demand(t.firstColumn==1&&t.selectedColumn==4,"E column viewport");
   var g=LcdTouchMap.dataGrid(t,true);
   for(int r=0;r<4;r++)for(int c=0;c<4;c++){
    int rr=TableSheetEnterAudit.grid(a).firstRow,cc=TableSheetEnterAudit.grid(a).firstColumn;
    click(a.physicalFace(),g.x(c)+g.column()/2,g.y(r)+g.row()/2);
    TableSheetEnterAudit.at(a,rr+r,cc+c);
    // Repeated touch may start the inline editor; BACK must restore grid.
    if(a.hardwareSession().androidFlow().stage()==AndroidModeFlow.Stage.FORM)cap(a,"BACK");
   }
  });
  test("CW spreadsheet selected constant and formula in bottom edit box",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");cap(a,"3","5","EXE","UP");
   equalsText("35",TableSheetEnterAudit.grid(a).selectedValue);
   cap(a,"RIGHT","SHIFT","(","SHIFT","4","1","+","7","EXE","UP");
   demand(TableSheetEnterAudit.grid(a).selectedValue.startsWith("="),"formula displayed");
   paintNamed(a,shots,"CW-sheet-formula-selected");cap(a,"OK");
   demand(TableSheetEnterAudit.grid(a).selectedValue.contains("│"),"draft caret");paintNamed(a,shots,"CW-sheet-formula-edit");
  });
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
  SwingUtilities.invokeAndWait(()->{try{testScreen(shots);}catch(Exception ex){throw new RuntimeException(ex);}});
  System.out.println("SHEET ART "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
