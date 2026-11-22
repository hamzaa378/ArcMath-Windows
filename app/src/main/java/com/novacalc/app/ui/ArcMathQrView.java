package com.novacalc.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import com.novacalc.app.math.ArcMathQr;

/** QR rasterizer with a mandatory four-module white quiet zone. */
public final class ArcMathQrView extends View {
    private final ArcMathQr.Symbol symbol;
    private final Paint ink=new Paint(0);
    public ArcMathQrView(Context context,ArcMathQr.Symbol qr){
        super(context);if(qr==null)throw new IllegalArgumentException("QR data required");
        symbol=qr;setContentDescription("Scannable ArcMath Studio QR, version "+qr.version);
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        int width=getWidth(),height=getHeight();
        canvas.drawColor(Color.WHITE);
        int total=symbol.size+8;
        int cell=Math.max(1,Math.min(width,height)/total);
        int ox=(width-cell*total)/2+4*cell,oy=(height-cell*total)/2+4*cell;
        ink.setColor(0xff000000);
        for(int y=0;y<symbol.size;y++)for(int x=0;x<symbol.size;x++){
            if(symbol.dark(x,y))canvas.drawRect(ox+x*cell,oy+y*cell,
                ox+(x+1)*cell,oy+(y+1)*cell,ink);
        }
    }
}
