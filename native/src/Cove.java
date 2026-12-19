package org.water.home;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Random;

/** Static artwork, rendered once per size change. */
final class Cove extends View {
    Cove(Context c){super(c);}
    Bitmap art;
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    void fill(Canvas c,int color,String data){
        Path path=new Path();
        java.util.Scanner s=new java.util.Scanner(data.replaceAll("([A-Z])"," $1 "));
        int x=0,y=0,a=0,b=0;
        while(s.hasNext()){
            switch(s.next()){
                case "M":path.moveTo(x=s.nextInt(),y=s.nextInt());break;
                case "L":path.lineTo(x=s.nextInt(),y=s.nextInt());break;
                case "H":path.lineTo(x=s.nextInt(),y);break;
                case "V":path.lineTo(x,y=s.nextInt());break;
                case "Q":path.quadTo(a=s.nextInt(),b=s.nextInt(),x=s.nextInt(),y=s.nextInt());break;
                case "T":path.quadTo(a=2*x-a,b=2*y-b,x=s.nextInt(),y=s.nextInt());break;
                case "Z":path.close();
            }
        }
        s.close();p.setShader(null);p.setColor(color);c.drawPath(path,p);
    }
    protected void onSizeChanged(int w,int h,int oldW,int oldH){
        if(w*h==0)return;
        art=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(art);c.scale(w/1280f,h/800f);
        p.setShader(new LinearGradient(130,0,1150,530,new int[]{0xff0b2544,0xff276d8b,0xff80ceca,0xffffcf96},null,Shader.TileMode.CLAMP));
        c.drawRect(0,0,1280,800,p);
        p.setShader(new RadialGradient(934,284,257,0xbbfff1bc,0x00ffdf99,Shader.TileMode.CLAMP));
        c.drawCircle(934,284,257,p);p.setShader(null);
        p.setColor(0xfffff2cf);c.drawCircle(934,284,95,p);
        fill(c,0xff5696a0,"M0 390 Q300 210 532 302 T810 322 Q875 305 965 345 Q1080 282 1280 246 V800 H0Z");
        fill(c,0xff28687d,"M0 284 Q175 260 350 337 T623 353 Q678 332 799 376 L1010 420 Q1135 289 1280 315 V800 H0Z");
        fill(c,0xff11445e,"M0 330 Q180 318 390 382 T772 443 L830 466 Q1150 382 1280 355 V800 H0Z");
        p.setShader(new LinearGradient(0,438,0,800,0xff42a6ac,0xff0a334e,Shader.TileMode.CLAMP));
        c.drawRect(0,438,1280,800,p);p.setShader(null);
        Random rand=new Random(21);
        for(int i=0;i<210;i++){
            float y=440+rand.nextFloat()*190;
            float x=934+(float)rand.nextGaussian()*(24+(y-440)*.65f);
            p.setColor(Color.argb((int)((640-y)*rand.nextFloat()),255,231,174));
            c.drawOval(x-8,y,x+rand.nextFloat()*62,y+1+rand.nextFloat()*3,p);
        }
        fill(c,0xff0c344d,"M0 382 Q94 366 313 444 L725 509 L470 521 L855 653 L0 783Z");
        fill(c,0xff09283e,"M1280 404 L1050 479 L1180 488 Q1130 535 870 592 L1280 648Z");
        fill(c,0xff071e32,"M0 478 Q202 469 501 598 T1280 555 V800 H0Z");
        p.setShader(new LinearGradient(0,0,830,0,0x55041a32,0x00041a32,Shader.TileMode.CLAMP));c.drawRect(0,0,1280,800,p);
    }
    protected void onDraw(Canvas c){if(art!=null)c.drawBitmap(art,0,0,null);}
}
