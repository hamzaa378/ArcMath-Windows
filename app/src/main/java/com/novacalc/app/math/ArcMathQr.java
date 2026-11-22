package com.novacalc.app.math;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Self-contained ISO/IEC 18004 QR byte-mode encoder, error-correction level L.
 * Supports QR version 3 and 11 only; neither Casio's proprietary ClassPad
 * payload format nor a manufacturer identification token is generated.
 * All output is ordinary scannable UTF-8 text/URLs labelled ArcMath.
 */
public final class ArcMathQr {
    private ArcMathQr() {}
    public static final String OFFICIAL_CW_MANUAL =
        "https://support.casio.com/global/en/calc/manual/fx-570CW_991CW_en/";
    public static final int V3_MAX_BYTES=53, V11_MAX_BYTES=321;

    public static final class Symbol {
        public final int version, size;
        private final boolean[][] modules;
        private Symbol(int v,boolean[][] m){version=v;size=m.length;modules=m;}
        public boolean dark(int x,int y){if(x<0||y<0||x>=size||y>=size)
            throw new IllegalArgumentException("QR coordinate");return modules[y][x];}
        public boolean[][] matrix(){boolean[][] out=new boolean[size][size];
            for(int i=0;i<size;i++)out[i]=modules[i].clone();return out;}
    }

    public static String payload(String mode,String expression,String result){
        String m=mode==null?"Calculate":mode.trim();
        String e=expression==null?"":expression.trim();
        String r=result==null?"":result.trim();
        if(m.length()>38||e.length()>128||r.length()>128)
            throw new IllegalArgumentException("QR expression/result is too long");
        String data="ArcMath Studio | fx-991CW\n"+m+"\n"+e+(r.isEmpty()?"":"\n="+r);
        if(data.getBytes(StandardCharsets.UTF_8).length>V11_MAX_BYTES)
            throw new IllegalArgumentException("QR contains more than 321 UTF-8 bytes");
        return data;
    }
    public static Symbol encode(String text,int version){
        if(text==null)throw new IllegalArgumentException("QR text is missing");
        if(version!=3&&version!=11)throw new IllegalArgumentException("QR version must be 3 or 11");
        byte[] utf8=text.getBytes(StandardCharsets.UTF_8);
        int dataLength=version==3?55:324;
        int eccLen=version==3?15:20;
        int blockCount=version==3?1:4;
        int max=version==3?V3_MAX_BYTES:V11_MAX_BYTES;
        if(utf8.length>max)throw new IllegalArgumentException("QR Version "+version+
            " supports up to "+max+" UTF-8 bytes; select Version 11 or shorten text");
        // Byte-mode header: 4-bit mode, then 8/16-bit byte count.
        int[] bits=new int[dataLength*8]; int pos=0;
        pos=put(bits,pos,0b0100,4);
        pos=put(bits,pos,utf8.length,version<10?8:16);
        for(byte b:utf8)pos=put(bits,pos,b&255,8);
        pos=Math.min(bits.length,pos+4); // terminator, already zero-filled
        pos=(pos+7)&~7;
        int idx=0;while(pos+8<=bits.length){pos=put(bits,pos,idx++%2==0?0xEC:0x11,8);}
        byte[] data=new byte[dataLength];
        for(int i=0;i<bits.length;i++)data[i>>>3]|=(byte)(bits[i]<<(7-(i&7)));
        byte[][] blocks=new byte[blockCount][];
        for(int i=0;i<blockCount;i++){
            byte[] piece=Arrays.copyOfRange(data,i*(dataLength/blockCount),(i+1)*(dataLength/blockCount));
            byte[] parity=rsRemainder(piece,eccLen);
            blocks[i]=new byte[piece.length+eccLen];
            System.arraycopy(piece,0,blocks[i],0,piece.length);
            System.arraycopy(parity,0,blocks[i],piece.length,eccLen);
        }
        byte[] all=new byte[version==3?70:404];int z=0;
        int perBlock=dataLength/blockCount;
        for(int j=0;j<perBlock;j++)for(byte[] block:blocks)all[z++]=block[j];
        for(int j=0;j<eccLen;j++)for(byte[] block:blocks)all[z++]=block[perBlock+j];
        if(z!=all.length)throw new AssertionError("QR interleave");
        int size=version*4+17;
        boolean[][] modules=new boolean[size][size],reserved=new boolean[size][size];
        finder(modules,reserved,3,3);finder(modules,reserved,size-4,3);finder(modules,reserved,3,size-4);
        for(int i=8;i<size-8;i++){
            set(modules,reserved,6,i,i%2==0);
            set(modules,reserved,i,6,i%2==0);
        }
        int[] align=version==3?new int[]{6,22}:new int[]{6,30,54};
        for(int x:align)for(int y:align){
            if((x==6&&y==6)||(x==6&&y==size-7)||(x==size-7&&y==6))continue;
            for(int dy=-2;dy<=2;dy++)for(int dx=-2;dx<=2;dx++)
                set(modules,reserved,x+dx,y+dy,Math.max(Math.abs(dx),Math.abs(dy))!=1);
        }
        // Reserve format bits, including the fixed dark module.
        for(int i=0;i<=8;i++){
            if(i!=6){reserve(reserved,8,i);reserve(reserved,i,8);}
        }
        for(int i=0;i<8;i++){
            reserve(reserved,size-1-i,8);reserve(reserved,8,size-1-i);
        }
        reserve(reserved,8,size-8);
        // Version BCH bits, duplicated near top-right and bottom-left.
        if(version>=7){
            int rem=version;
            for(int i=0;i<12;i++)rem=(rem<<1)^(((rem>>>11)&1)*0x1F25);
            int versionBits=(version<<12)|rem;
            for(int i=0;i<18;i++){
                boolean bit=((versionBits>>>i)&1)!=0;
                int a=size-11+(i%3),b=i/3;
                set(modules,reserved,a,b,bit);
                set(modules,reserved,b,a,bit);
            }
        }
        int bit=0;
        for(int right=size-1;right>=1;right-=2){
            if(right==6)right=5;
            for(int vertical=0;vertical<size;vertical++){
                int y=((right+1)&2)==0?size-1-vertical:vertical;
                for(int dx=0;dx<2;dx++){
                    int x=right-dx;
                    if(reserved[y][x])continue;
                    boolean value=bit<all.length*8&&((all[bit>>>3]>>>(7-(bit&7)))&1)!=0;
                    // QR mask 0, guaranteed valid; dark cells are not smoothed.
                    modules[y][x]=value^((x+y)%2==0);
                    bit++;
                }
            }
        }
        if(bit<all.length*8)throw new AssertionError("QR capacity pattern missing bits: "+bit);
        // Level L (binary 01), mask 0; BCH error protection and XOR mask.
        int formatData=(1<<3);
        int rem=formatData;
        for(int i=0;i<10;i++)rem=(rem<<1)^(((rem>>>9)&1)*0x537);
        int format=((formatData<<10)|rem)^0x5412;
        for(int i=0;i<=5;i++)modules[i][8]=((format>>>i)&1)!=0;
        modules[7][8]=((format>>>6)&1)!=0;
        modules[8][8]=((format>>>7)&1)!=0;
        modules[8][7]=((format>>>8)&1)!=0;
        for(int i=9;i<15;i++)modules[8][14-i]=((format>>>i)&1)!=0;
        for(int i=0;i<8;i++)modules[8][size-1-i]=((format>>>i)&1)!=0;
        for(int i=8;i<15;i++)modules[size-15+i][8]=((format>>>i)&1)!=0;
        modules[size-8][8]=true;
        return new Symbol(version,modules);
    }
    private static int put(int[] bits,int pos,int value,int count){
        if(pos+count>bits.length)throw new IllegalArgumentException("QR payload too long");
        for(int i=count-1;i>=0;i--)bits[pos++]=(value>>>i)&1;
        return pos;
    }
    private static void reserve(boolean[][] f,int x,int y){f[y][x]=true;}
    private static void set(boolean[][] m,boolean[][] f,int x,int y,boolean color){
        m[y][x]=color;f[y][x]=true;
    }
    private static void finder(boolean[][] m,boolean[][] f,int cx,int cy){
        for(int dy=-4;dy<=4;dy++)for(int dx=-4;dx<=4;dx++){
            int x=cx+dx,y=cy+dy;if(x<0||y<0||x>=m.length||y>=m.length)continue;
            int dist=Math.max(Math.abs(dx),Math.abs(dy));
            set(m,f,x,y,dist==3||dist<=1);
        }
    }
    private static int multiply(int a,int b){
        int result=0;
        for(int i=7;i>=0;i--){result=(result<<1)^(((result>>>7)&1)*0x11D);
            result^=(((b>>>i)&1)*a);}
        return result;
    }
    private static byte[] rsRemainder(byte[] data,int degree){
        int[] divisor=new int[degree];divisor[degree-1]=1;
        int root=1;
        for(int i=0;i<degree;i++){
            for(int j=0;j<degree;j++){
                divisor[j]=multiply(divisor[j],root);
                if(j+1<degree)divisor[j]^=divisor[j+1];
            }
            root=multiply(root,2);
        }
        int[] result=new int[degree];
        for(byte b:data){
            int factor=(b&255)^result[0];
            System.arraycopy(result,1,result,0,degree-1);result[degree-1]=0;
            for(int i=0;i<degree;i++)result[i]^=multiply(divisor[i],factor);
        }
        byte[] out=new byte[degree];for(int i=0;i<degree;i++)out[i]=(byte)result[i];
        return out;
    }
}
