import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import android.graphics.RectF;
import java.lang.reflect.*;
import java.util.*;

/** Source-level key/geometry/overflow checks. Android LCD pixels remain device acceptance. */
public final class V416LongValuesEsUiTest {
    static int count;
    static void check(boolean ok,String message){count++;if(!ok)throw new AssertionError(message);}
    static Object field(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    static Object invoke(Object target,String name,Class<?>[] types,Object...args)throws Exception{
        Method m=target.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{return m.invoke(target,args);}catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
    }
    static final class Device {
        final MainActivity app=new MainActivity();final CalculatorSkin lcd;
        Device(boolean cw)throws Exception{
            invoke(app,"onCreate",new Class<?>[]{android.os.Bundle.class},new Object[]{null});
            lcd=(CalculatorSkin)field(app,"skin");key(cw?"PROFILE:CW":"PROFILE:ES");
        }
        void key(String...keys)throws Exception{
            for(String key:keys)invoke(app,"onKey",new Class<?>[]{String.class},key);
        }
    }
    static void pager(String value,int cols,int rows){
        StringBuilder all=new StringBuilder();
        LcdTextViewport.Page first=LcdTextViewport.page(value,cols,rows,0);
        for(int i=0;i<first.pages;i++){
            LcdTextViewport.Page p=LcdTextViewport.page(value,cols,rows,i);
            check(p.index==i,"page index");
            check(p.hasPrevious==(i>0),"previous indicator");
            check(p.hasNext==(i<first.pages-1),"next indicator");
            for(String line:p.lines){check(line.codePointCount(0,line.length())<=cols,"row bounded");all.append(line);}
        }
        check(all.toString().equals(value),"every long value codepoint remains recoverable");
        check(LcdTextViewport.page(value,cols,rows,9999).index==first.pages-1,"page clamp");
    }
    @SuppressWarnings("unchecked")
    public static void main(String[] args)throws Exception{
        pager("12345678901234567890123456789012345678901234567890",23,2);
        pager("−3.14159265358979323846264338327950288419716939937510582",19,2);
        pager("1234567890123456789E−1234567890123456789E+99",12,2);
        pager("π√∑−∞🙂αβγ9876543210123456789",8,2);
        check(LcdTextViewport.compactCell("123",6).equals("123"),"short cell retained");
        check(LcdTextViewport.compactCell("123456789",5).equals("…6789"),"cell marker retains suffix");
        Device es=new Device(false);
        ArrayList<?> keys=(ArrayList<?>)field(es.lcd,"keys");
        float scientificWidth=-1;
        int top=0,numeric=0;float numericHeight=-1;
        for(Object key:keys){
            String action=(String)field(key,"action");
            RectF rect=(RectF)field(key,"area");
            if(rect.top==411f){scientificWidth=rect.width();}
            if(rect.top==353f){top++;check(Math.abs(rect.width()-((370-5*6)/6f))<.01f,"equal ES science key width "+action);}
            if(rect.top==591f){numeric++;if(numericHeight<0)numericHeight=rect.height();check(rect.height()==numericHeight,"numeric row height "+action);}
            if(action.equals("×"))check("nPr".equals(field(key,"shifted")),"ES complete nPr function");
            if(action.equals("÷"))check("nCr".equals(field(key,"shifted")),"ES complete nCr function");
        }
        check(top==4,"four ES top keys retained");
        check(numeric==5,"five equal ES numeric keys");
        check(Math.abs(scientificWidth-((370-5*6)/6f))<.01f,"top and science widths agree");
        es.key("MODE","3","MENU_PICK:0","1","=","2","=");
        check(es.lcd.isStatisticsOpen(),"first execute stores data; does not exit prematurely");
        es.key("=");
        check(!es.lcd.isStatisticsOpen(),"execute on empty trailing ES row now enters calculation");
        check(Boolean.TRUE.equals(field(es.app,"statCalcActive")),"ES STAT calculation activated");
        check(field(es.app,"statTable")!=null,"ES STAT data retained");
        es.key("SHIFT","1");
        check(es.lcd.isMenuOpen(),"SHIFT+1 remains available from calculation screen");
        Device esAc=new Device(false);
        esAc.key("MODE","3","MENU_PICK:0","4","=","AC");
        check(Boolean.TRUE.equals(field(esAc.app,"statCalcActive")),"original physical AC path preserved");
        Device cw=new Device(true);
        String veryLong="112233445566778899001122334455667788990011223344556677889900";
        cw.lcd.update("1+1",veryLong,"CALCULATE","DEG",false,false,true,false,3,false,false);
        check(field(cw.lcd,"result").equals(veryLong),"never mutate long numerical answer");
        invoke(cw.lcd,"turnLcdValuePage",new Class<?>[]{int.class},1);
        check((Integer)field(cw.lcd,"lcdValuePage")==1,"answer can paginate forward");
        invoke(cw.lcd,"turnLcdValuePage",new Class<?>[]{int.class},-1);
        check((Integer)field(cw.lcd,"lcdValuePage")==0,"answer can paginate backward");
        cw.lcd.update("2+2","4","CALCULATE","DEG",false,false,true,false,3,false,false);
        check((Integer)field(cw.lcd,"lcdValuePage")==0,"new result resets previous page");
        invoke(cw.lcd,"drawSelectedValue",new Class<?>[]{android.graphics.Canvas.class,String.class,int.class},
                new android.graphics.Canvas(),veryLong,0xff002211);
        check(field(cw.lcd,"lcdSelectedIdentity").equals(veryLong),"selected result keeps original value");
        invoke(cw.lcd,"turnSelectedValuePage",new Class<?>[]{int.class},1);
        check((Integer)field(cw.lcd,"lcdSelectedPage")==1,"selected long cell supports horizontal paging");
        invoke(cw.lcd,"drawSelectedValue",new Class<?>[]{android.graphics.Canvas.class,String.class,int.class},
                new android.graphics.Canvas(),veryLong,0xff002211);
        check((Integer)field(cw.lcd,"lcdSelectedPage")==1,"repaint retains selected cell page");
        invoke(cw.lcd,"drawSelectedValue",new Class<?>[]{android.graphics.Canvas.class,String.class,int.class},
                new android.graphics.Canvas(),"other value",0xff002211);
        check((Integer)field(cw.lcd,"lcdSelectedPage")==0,"new selected cell resets to first page");
        System.out.println("PASS: "+count+" v4.16 overflow, ES keyboard and cross-profile readability assertions");
    }
}
