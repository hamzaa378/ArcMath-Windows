package com.novacalc.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import com.novacalc.app.math.AdvancedLinkedWorkbook;
import java.util.Locale;
import java.util.function.Consumer;

/** Scroll-page spreadsheet surface, exclusively for Advanced. Tapping a cell
 * invokes a native editor; repaint evaluates live graph-dependent formulas. */
public final class AdvancedSpreadsheetCanvas extends View {
    public static final int VISIBLE_COLS=4,VISIBLE_ROWS=12;
    private final Paint pen=new Paint(3);
    private AdvancedLinkedWorkbook sheet;
    private int startRow,startCol;
    private String selected="A1";
    private Consumer<String> edit;
    public AdvancedSpreadsheetCanvas(Context c,AdvancedLinkedWorkbook book){super(c);setSheet(book);
        setContentDescription("Linked graph spreadsheet, tap a cell to edit. Use page buttons to navigate.");}
    public void setSheet(AdvancedLinkedWorkbook book){if(book==null)throw new IllegalArgumentException("Workbook required");sheet=book;invalidate();}
    public void onCellSelected(Consumer<String> handler){edit=handler;}
    public void nextRows(){startRow=Math.min(AdvancedLinkedWorkbook.ROWS-VISIBLE_ROWS,startRow+VISIBLE_ROWS);invalidate();}
    public void previousRows(){startRow=Math.max(0,startRow-VISIBLE_ROWS);invalidate();}
    public void nextColumns(){startCol=Math.min(AdvancedLinkedWorkbook.COLS-VISIBLE_COLS,startCol+VISIBLE_COLS);invalidate();}
    public void previousColumns(){startCol=Math.max(0,startCol-VISIBLE_COLS);invalidate();}
    public String selectedCell(){return selected;}
    private String address(int r,int c){return ""+(char)('A'+c)+(r+1);}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);
        float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
        canvas.drawColor(0xff122138);
        int cols=VISIBLE_COLS+1,rows=VISIBLE_ROWS+1;
        float columnWidth=w/cols,rowHeight=h/rows;
        pen.setTextSize(Math.min(21,rowHeight*.50f));pen.setStrokeWidth(1.2f);
        for(int r=0;r<rows;r++)for(int c=0;c<cols;c++){
            float x=c*columnWidth,y=r*rowHeight;
            if(r==0||c==0)pen.setColor(0xff203853);
            else if(address(startRow+r-1,startCol+c-1).equals(selected))pen.setColor(0xff25655d);
            else pen.setColor(0xff142942);
            canvas.drawRect(x+1,y+1,x+columnWidth-1,y+rowHeight-1,pen);
            pen.setColor(0xffecf2fa);
            String value="";
            if(r==0&&c>0)value=String.valueOf((char)('A'+startCol+c-1));
            else if(c==0&&r>0)value=String.valueOf(startRow+r);
            else if(c>0&&r>0){
                String addr=address(startRow+r-1,startCol+c-1);
                if(!sheet.raw(addr).isEmpty())try{
                    value=String.format(Locale.US,"%.5g",sheet.evaluate(addr));
                }catch(RuntimeException ex){value="ERR";}
            }
            if(value.length()>10)value=value.substring(0,10);
            canvas.drawText(value,x+5,y+rowHeight*.63f,pen);
        }
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        if(event.getAction()==MotionEvent.ACTION_UP){
            if(getWidth()<=0||getHeight()<=0)return false;
            int c=(int)(event.getX()/(getWidth()/(float)(VISIBLE_COLS+1)))-1;
            int r=(int)(event.getY()/(getHeight()/(float)(VISIBLE_ROWS+1)))-1;
            if(c>=0&&c<VISIBLE_COLS&&r>=0&&r<VISIBLE_ROWS){
                selected=address(startRow+r,startCol+c);
                invalidate();performClick();if(edit!=null)edit.accept(selected);
            }
            return true;
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
