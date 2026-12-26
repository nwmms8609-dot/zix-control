package h;
import android.accessibilityservice.*; import android.graphics.*; import android.util.DisplayMetrics; import android.view.*; import android.view.accessibility.AccessibilityEvent;
public class Touch extends AccessibilityService {
 static Touch me;
 protected void onServiceConnected(){me=this;}
 public boolean onUnbind(android.content.Intent i){me=null;return false;}
 public void onAccessibilityEvent(AccessibilityEvent e){} public void onInterrupt(){}
 void swipe(float x1,float y1,float x2,float y2,long ms){
  DisplayMetrics m=new DisplayMetrics(); ((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(m);
  Path p=new Path(); p.moveTo(c(x1)*(m.widthPixels-1),c(y1)*(m.heightPixels-1)); p.lineTo(c(x2)*(m.widthPixels-1),c(y2)*(m.heightPixels-1));
  dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,Math.max(1,Math.min(ms,5000)))).build(),null,null);
 }
 static float c(float v){return Math.max(0,Math.min(1,v));}
}
