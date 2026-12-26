package h;
import android.app.*;
import android.content.*;
import android.media.projection.*;
import android.os.*;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import java.net.*;
import java.util.*;

public class Main extends Activity {
    TextView t; String info = "";

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = Ui.page(this);
        Ui.title(this, l, "Zix Target · הנשלט",
                "שיתוף המסך לשליטה מהטלפון השני, באותה רשת Wi-Fi ורק בהסכמתך");
        LinearLayout c = Ui.card(this, l);
        t = Ui.text(this, c, status(), 17, Ui.TEXT);
        Ui.button(this, c, "1. הפעל הרשאת מגע (נגישות)", false, new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); } });
        Ui.button(this, c, "2. התחל שיתוף", true, new View.OnClickListener() {
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
                    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2);
                    t.setText("אשר התראות ולחץ שוב. אם לא הופיעה בקשה, הפעל התראות בהגדרות האפליקציה");
                    return;
                }
                startActivityForResult(((MediaProjectionManager)
                        getSystemService(MEDIA_PROJECTION_SERVICE)).createScreenCaptureIntent(), 1);
            } });
        Ui.button(this, c, "עצור שיתוף", false, new View.OnClickListener() {
            public void onClick(View v) {
                stopService(new Intent(Main.this, Share.class));
                info = ""; t.setText("השיתוף נעצר"); } });
        Ui.button(this, c, "העתק כתובת וקוד", false, new View.OnClickListener() {
            public void onClick(View v) {
                if (info.length() == 0) { toast("קודם התחל שיתוף"); return; }
                ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("Zix", info));
                toast("הועתק"); } });
        Ui.button(this, c, "שלח לשולט (כתובת, קוד והורדה)", false, new View.OnClickListener() {
            public void onClick(View v) {
                if (info.length() == 0) { toast("קודם התחל שיתוף"); return; }
                Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT,
                        "שליטה מרחוק Zix\nהתקן את אפליקציית השולט:\n" + Ui.OTHER_URL
                        + "\n\n" + info);
                startActivity(Intent.createChooser(i, "שלח לשולט")); } });
        Ui.button(this, c, "בדוק מצב חיבור", false, new View.OnClickListener() {
            public void onClick(View v) { t.setText(status()); } });
        Ui.button(this, c, "הסכם משתמש", false, new View.OnClickListener() {
            public void onClick(View v) { Terms.show(Main.this, false); } });
        Ui.links(this, l);
        Terms.show(this, true);
    }
    void toast(String s) { Toast.makeText(this, s, 0).show(); }
    String status() {
        String s = "הרשאת מגע: " + (Touch.me != null ? "פעילה ✓" : "כבויה — לחץ על כפתור 1")
                + "\nשיתוף: " + (Share.running ? "פעיל" : "כבוי")
                + "\nשולט מחובר: " + (Share.client != null && !Share.client.isClosed() ? "כן ✓" : "לא");
        return info.length() > 0 ? info + "\n\n" + s : s;
    }
    protected void onResume() { super.onResume(); if (t != null) t.setText(status()); }

    protected void onActivityResult(int q, int r, Intent d) {
        if (r != RESULT_OK) return;
        Share.code = String.valueOf(100000 + new java.security.SecureRandom().nextInt(900000));
        Intent i = new Intent(this, Share.class).putExtra("r", r).putExtra("d", d);
        stopService(new Intent(this, Share.class)); Share.running = false;
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        String ip = "";
        try {
            for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces()))
                for (InetAddress a : Collections.list(n.getInetAddresses()))
                    if (a instanceof Inet4Address && a.isSiteLocalAddress())
                        ip += a.getHostAddress() + "\n";
        } catch (Exception e) {}
        info = "כתובת:\n" + ip + "קוד: " + Share.code;
        t.setText(status());
    }
}
