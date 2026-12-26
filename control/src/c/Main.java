package c;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Main extends Activity {
    Socket s; DataOutputStream out; ImageView img; Bitmap bm;
    float x0, y0; long t0; boolean full;
    LinearLayout bars;
    final ExecutorService q = Executors.newSingleThreadExecutor();

    protected void onCreate(Bundle b) { super.onCreate(b); login(); }

    void login() {
        LinearLayout l = Ui.page(this);
        Ui.title(this, l, "Zix Control · השולט",
                "שליטה בטלפון אחר באותה רשת Wi-Fi, רק בהסכמת בעליו");
        LinearLayout c = Ui.card(this, l);
        Ui.text(this, c, "התחברות לנשלט", 20, Ui.TEXT);
        Ui.text(this, c, "פתח את אפליקציית הנשלט בטלפון השני, והעתק לכאן את הכתובת והקוד שמופיעים שם.", 15, Ui.MUTED);
        final EditText ip = Ui.field(this, c, "כתובת, למשל 192.168.1.20", 1);
        final EditText code = Ui.field(this, c, "קוד בן 6 ספרות", 2);
        ip.setText(getSharedPreferences("zix", 0).getString("ip", ""));
        Ui.button(this, c, "התחבר", true, new View.OnClickListener() {
            public void onClick(View v) {
                String a = ip.getText().toString().trim();
                getSharedPreferences("zix", 0).edit().putString("ip", a).apply();
                connect(a, code.getText().toString().trim());
            } });
        Ui.button(this, c, "הסכם משתמש", false, new View.OnClickListener() {
            public void onClick(View v) { Terms.show(Main.this, false); } });
        Ui.links(this, l);
        Terms.show(this, true);
    }

    Button key(LinearLayout l, String t, final int k) {
        Button b = new Button(this); b.setText(t); b.setTextSize(14);
        b.setTextColor(Ui.TEXT); b.setBackground(Ui.round(0xFF1D2F52, 24));
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { send("K " + k); } });
        l.addView(b, new LinearLayout.LayoutParams(0, -2, 1)); return b;
    }
    Button act(LinearLayout l, String t, View.OnClickListener c) {
        Button b = new Button(this); b.setText(t); b.setTextSize(14);
        b.setTextColor(Ui.TEXT); b.setBackground(Ui.round(0xFF1D2F52, 24));
        b.setOnClickListener(c);
        l.addView(b, new LinearLayout.LayoutParams(0, -2, 1)); return b;
    }

    void screen() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(1);
        l.setBackgroundColor(Ui.BG);
        img = new ImageView(this);
        l.addView(img, new LinearLayout.LayoutParams(-1, 0, 1));
        bars = new LinearLayout(this); bars.setOrientation(1);
        LinearLayout r1 = new LinearLayout(this);
        key(r1, "חזרה", 1); key(r1, "בית", 2); key(r1, "אחרונים", 3);
        key(r1, "התראות", 4);
        LinearLayout r2 = new LinearLayout(this);
        key(r2, "נעילה", 8); key(r2, "צילום שם", 9);
        act(r2, "שמור צילום", new View.OnClickListener() {
            public void onClick(View v) { saveShot(); } });
        act(r2, "מסך מלא", new View.OnClickListener() {
            public void onClick(View v) { full = !full; bars.setVisibility(full ? 8 : 0); } });
        LinearLayout r3 = new LinearLayout(this);
        act(r3, "איכות חסכונית", quality(35));
        act(r3, "איכות רגילה", quality(55));
        act(r3, "איכות חדה", quality(80));
        act(r3, "ניתוק", new View.OnClickListener() {
            public void onClick(View v) { try { s.close(); } catch (Exception e) {} } });
        bars.addView(r1); bars.addView(r2); bars.addView(r3);
        l.addView(bars);
        img.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                if (bm == null) return true;
                Matrix inv = new Matrix(); img.getImageMatrix().invert(inv);
                float[] p = {e.getX(), e.getY()}; inv.mapPoints(p);
                float x = p[0] / bm.getWidth(), y = p[1] / bm.getHeight();
                if (e.getAction() == 0) { x0 = x; y0 = y; t0 = e.getEventTime(); }
                else if (e.getAction() == 1 && x0 >= 0 && x0 <= 1 && y0 >= 0 && y0 <= 1)
                    send("S " + x0 + " " + y0 + " " + x + " " + y + " " + (e.getEventTime() - t0));
                return true;
            } });
        setContentView(l);
    }
    View.OnClickListener quality(final int n) {
        return new View.OnClickListener() {
            public void onClick(View v) { send("Q " + n); } };
    }
    void saveShot() {
        if (bm == null) return;
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.Images.Media.DISPLAY_NAME, "zix-" + System.currentTimeMillis() + ".jpg");
            v.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            if (Build.VERSION.SDK_INT >= 29)
                v.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ZixControl");
            Uri u = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            OutputStream o = getContentResolver().openOutputStream(u);
            bm.compress(Bitmap.CompressFormat.JPEG, 92, o); o.close();
            Toast.makeText(this, "הצילום נשמר בגלריה", 0).show();
        } catch (Exception e) { Toast.makeText(this, "שמירת הצילום נכשלה", 0).show(); }
    }
    void send(final String m) {
        q.execute(new Runnable() { public void run() {
            try { out.writeUTF(m); out.flush(); } catch (Exception e) {} } });
    }
    void connect(final String ip, final String code) {
        Toast.makeText(this, "מתחבר...", 0).show();
        new Thread(new Runnable() { public void run() {
            String err = "החיבור נותק";
            try {
                s = new Socket(); s.setTcpNoDelay(true);
                s.connect(new InetSocketAddress(ip, 5599), 5000);
                out = new DataOutputStream(s.getOutputStream());
                DataInputStream in = new DataInputStream(s.getInputStream());
                out.writeUTF(code); out.flush();
                if (!in.readBoolean()) err = "קוד שגוי";
                else {
                    runOnUiThread(new Runnable() { public void run() { screen(); } });
                    while (true) {
                        int n = in.readInt(); if (n <= 0 || n > 4000000) break;
                        byte[] f = new byte[n]; in.readFully(f);
                        BitmapFactory.Options o = new BitmapFactory.Options();
                        o.inPreferredConfig = Bitmap.Config.RGB_565;
                        final Bitmap x = BitmapFactory.decodeByteArray(f, 0, n, o);
                        runOnUiThread(new Runnable() { public void run() {
                            bm = x; if (img != null) img.setImageBitmap(x); send("A"); } });
                    }
                }
            } catch (Exception e) { err = "לא הצלחתי להתחבר. בדוק ששני הטלפונים באותו Wi-Fi ושהשיתוף פעיל"; }
            try { s.close(); } catch (Exception e) {}
            final String m = err;
            runOnUiThread(new Runnable() { public void run() {
                if (!isDestroyed()) { bm = null; login(); Toast.makeText(Main.this, m, 1).show(); } } });
        } }).start();
    }
    protected void onDestroy() {
        super.onDestroy(); try { s.close(); } catch (Exception e) {}
    }
}
