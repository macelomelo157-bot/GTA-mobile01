package com.lifecity.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

public class GameView extends View {
    private final Paint p = new Paint(3);
    private float px=420, py=360, vx=0, vy=0, camX=0, camY=0;
    private float joyX=105, joyY=0, touchX=0, touchY=0;
    private boolean joystick=false, driving=false;
    private long last=System.nanoTime();
    private int carX=650, carY=390;
    private final int road=0xff343941, grass=0xff47734b, building=0xffb7a58b, white=0xfff3f0dc;
    public GameView(Context c){ super(c); setFocusable(true); }

    private void paint(Canvas c,int color){p.setColor(color);p.setStyle(Paint.Style.FILL);}
    private void text(Canvas c,String s,float x,float y,float size,int color){paint(c,color);p.setTextSize(size);c.drawText(s,x,y,p);}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float dt=Math.min(.04f,(System.nanoTime()-last)/1e9f); last=System.nanoTime();
        if(joystick){float dx=(touchX-joyX)/48f,dy=(touchY-joyY)/48f;float len=(float)Math.hypot(dx,dy);if(len>1){dx/=len;dy/=len;}vx=dx;vy=dy;}else{vx*=.75f;vy*=.75f;}
        if(driving){carX+=vx*260*dt;carY+=vy*260*dt;px=carX;py=carY;}else{px+=vx*190*dt;py+=vy*190*dt;}
        camX=px-getWidth()/2f;camY=py-getHeight()/2f;
        c.save();c.translate(-camX,-camY);
        paint(c,grass);c.drawRect(camX,camY,camX+getWidth(),camY+getHeight(),p);
        // City grid: long roads, blocks and storefronts.
        for(int x=-600;x<2600;x+=520) for(int y=-600;y<2200;y+=440){
            paint(c,road);c.drawRect(x+175,y,x+345,y+440,p);c.drawRect(x,y+145,x+520,y+295,p);
            paint(c,0xffd7c28c);for(int k=0;k<5;k++){float yy=y+20+k*24;c.drawRect(x+253,yy,x+267,yy+10,p);c.drawRect(x+253,yy+330,x+267,yy+340,p);}
            building(c,x+25,y+25,125,95,0xffa88c72);building(c,x+370,y+25,120,95,0xff8d9b9e);
            building(c,x+25,y+320,125,95,0xffc1a078);building(c,x+370,y+320,120,95,0xffa5a0bd);
            paint(c,0xff4b545c);c.drawRect(x+45,y+45,x+130,y+85,p);c.drawRect(x+390,y+45,x+470,y+85,p);
        }
        // parked vehicle and player
        paint(c,0xffe2b83f);c.drawRoundRect(new RectF(carX-27,carY-15,carX+27,carY+15),7,7,p);
        paint(c,0xff20252b);c.drawRect(carX-17,carY-12,carX+14,carY+12,p);
        if(!driving){paint(c,0xff293b58);c.drawCircle(px,py,13,p);paint(c,0xffffd2a1);c.drawCircle(px,py-17,8,p);}
        c.restore();
        // HUD
        paint(c,0xdd111820);c.drawRoundRect(new RectF(14,12,270,68),12,12,p);
        text(c,"LIFECITY  •  BAIRRO CENTRAL",27,35,14,white);
        text(c,driving?"DIRIGINDO  •  toque SAIR":"A PÉ  •  aproxime-se do carro",27,55,12,0xffb8d8c0);
        // joystick
        paint(c,0x665c6570);c.drawCircle(joyX, getHeight()-92,58,p);
        paint(c,0xaae8edf0);c.drawCircle(joyX+(joystick?(touchX-joyX)*.35f:0),getHeight()-92+(joystick?(touchY-(getHeight()-92))*.35f:0),25,p);
        paint(c,0xdd1e2934);c.drawRoundRect(new RectF(getWidth()-140,getHeight()-105,getWidth()-24,getHeight()-30),22,22,p);
        text(c,driving?"SAIR":"ENTRAR",getWidth()-116,getHeight()-60,18,white);
        text(c,"Explore a cidade • encontre o carro",getWidth()/2f-115, getHeight()-22,13,white);
        postInvalidateDelayed(16);
    }
    private void building(Canvas c,float x,float y,float w,float h,int color){paint(c,color);c.drawRoundRect(new RectF(x,y,x+w,y+h),8,8,p);paint(c,0xff52616a);for(int i=0;i<3;i++)c.drawRect(x+12+i*34,y+18,x+30+i*34,y+42,p);}
    @Override public boolean onTouchEvent(MotionEvent e){
        float x=e.getX(),y=e.getY();int a=e.getActionMasked();
        if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_MOVE){
            if(x<getWidth()*.48f && y>getHeight()*.48f){joystick=true;joyX=105;joyY=getHeight()-92;touchX=x;touchY=y;}
            if(a==MotionEvent.ACTION_DOWN && x>getWidth()-155 && y>getHeight()-130){
                if(driving){driving=false;px=carX+55;py=carY+30;}else if(Math.hypot(px-carX,py-carY)<115){driving=true;}
            }
        }else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){joystick=false;touchX=joyX;touchY=joyY;}
        return true;
    }
}
