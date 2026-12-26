package h;
import android.app.*; import android.content.*; import android.graphics.*; import android.hardware.display.*; import android.media.*; import android.media.projection.*; import android.os.*; import android.util.DisplayMetrics; import android.view.*;
import java.io.*; import java.net.*; import java.nio.ByteBuffer;
public class Share extends Service {
 static String code; static boolean running; static volatile int quality = 55;
 MediaProjection mp; VirtualDisplay vd; ImageReader ir; ServerSocket ss; static volatile Socket client; volatile byte[] frame; volatile int seq; int fails; volatile int pending; Bitmap bm;
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int f,int id){
  if(i==null||"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
  if(running)return START_NOT_STICKY; running=true;
  NotificationManager n=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26)n.createNotificationChannel(new NotificationChannel("s","שיתוף",NotificationManager.IMPORTANCE_DEFAULT));
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"s"):new Notification.Builder(this);
  PendingIntent stop=PendingIntent.getService(this,0,new Intent(this,Share.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
  startForeground(1,b.setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("המסך משותף לשליטה מרחוק").setContentText("לחץ כאן כדי לעצור").setContentIntent(stop).build());
  mp=((MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE)).getMediaProjection(i.getIntExtra("r",0),(Intent)i.getParcelableExtra("d"));
  mp.registerCallback(new MediaProjection.Callback(){public void onStop(){stopSelf();}},new Handler());
  DisplayMetrics m=new DisplayMetrics(); ((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(m);
  final int w=432,h=432*m.heightPixels/m.widthPixels;
  ir=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,2);
  HandlerThread t=new HandlerThread("f"); t.start();
  ir.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener(){public void onImageAvailable(ImageReader r){
   Image im=r.acquireLatestImage(); if(im==null)return;
   try{ Image.Plane p=im.getPlanes()[0]; int rw=p.getRowStride()/p.getPixelStride(); if(bm==null)bm=Bitmap.createBitmap(rw,h,Bitmap.Config.ARGB_8888); ByteBuffer bb=p.getBuffer(); bm.copyPixelsFromBuffer(bb);
    ByteArrayOutputStream o=new ByteArrayOutputStream(); Bitmap.createBitmap(bm,0,0,w,h).compress(Bitmap.CompressFormat.JPEG,quality,o); frame=o.toByteArray(); seq++;
   }finally{im.close();}
  }},new Handler(t.getLooper()));
  vd=mp.createVirtualDisplay("s",w,h,m.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,ir.getSurface(),null,null);
  new Thread(new Runnable(){public void run(){serve();}}).start();
  return START_NOT_STICKY;
 }
 void serve(){
  try{ ss=new ServerSocket(5599);
   while(running){ final Socket s=ss.accept();
    try{ s.setSoTimeout(5000); final DataInputStream in=new DataInputStream(s.getInputStream()); final DataOutputStream out=new DataOutputStream(s.getOutputStream());
     if(!in.readUTF().equals(code)){out.writeBoolean(false);s.close();Thread.sleep(1000);if(++fails>=5){stopSelf();}continue;}
     out.writeBoolean(true); s.setSoTimeout(0); s.setTcpNoDelay(true); client=s; pending=0;
     Thread send=new Thread(new Runnable(){public void run(){int sent=0;try{while(!s.isClosed()){if(seq!=sent&&pending<2){sent=seq;byte[] f=frame;synchronized(Share.this){pending++;}out.writeInt(f.length);out.write(f);out.flush();}Thread.sleep(5);}}catch(Exception e){close(s);}}});
     send.start();
     while(true){String[] a=in.readUTF().split(" "); if(a[0].equals("A")){synchronized(Share.this){pending--;}continue;} if(a[0].equals("Q")){quality=Math.max(20,Math.min(90,Integer.parseInt(a[1])));continue;} Touch tc=Touch.me; if(tc==null)continue;
      if(a[0].equals("S"))tc.swipe(Float.parseFloat(a[1]),Float.parseFloat(a[2]),Float.parseFloat(a[3]),Float.parseFloat(a[4]),Long.parseLong(a[5]));
      else if(a[0].equals("K"))tc.performGlobalAction(Integer.parseInt(a[1]));}
    }catch(Exception e){}finally{close(s);}
   }
  }catch(Exception e){stopSelf();}
 }
 static void close(Closeable c){try{if(c!=null)c.close();}catch(Exception e){}}
 public void onDestroy(){running=false;close(ss);close(client);if(vd!=null)vd.release();if(ir!=null)ir.close();if(mp!=null)mp.stop();}
}
