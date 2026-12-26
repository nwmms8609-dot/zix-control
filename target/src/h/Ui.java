package h;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;

class Ui {
    static final String OTHER_URL = "https://github.com/nwmms8609-dot/zix-control/releases/download/v5.0/zix-control.apk";
    static final String OTHER_NAME = "הורדת אפליקציית השולט";
    static final String WHATSAPP = "https://chat.whatsapp.com/FS8F0z5ZsE6H2jDSX2zKdE?s=cl&p=a&iam=2";
    static final String TIKTOK = "https://www.tiktok.com/@.zix36";
    static final String SITE = "https://nwmms8609-dot.github.io/zix-apps/";
    static final int BG = 0xFF0B1220, CARD = 0xFF14213D, TEXT = 0xFFF2F6FF,
            MUTED = 0xFFA9BCD6, ACCENT = 0xFF14B8A6;

    static GradientDrawable round(int color, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(r); return g;
    }
    static LinearLayout page(Activity a) {
        ScrollView s = new ScrollView(a); s.setBackgroundColor(BG);
        LinearLayout l = new LinearLayout(a); l.setOrientation(1);
        l.setPadding(48, 64, 48, 48); s.addView(l);
        a.setContentView(s); return l;
    }
    static TextView title(Activity a, LinearLayout l, String t, String sub) {
        TextView x = new TextView(a); x.setText(t); x.setTextSize(30);
        x.setTextColor(TEXT); x.setTypeface(Typeface.DEFAULT_BOLD); l.addView(x);
        TextView y = new TextView(a); y.setText(sub); y.setTextSize(16);
        y.setTextColor(MUTED); y.setPadding(0, 8, 0, 28); l.addView(y);
        return x;
    }
    static LinearLayout card(Activity a, LinearLayout l) {
        LinearLayout c = new LinearLayout(a); c.setOrientation(1);
        c.setPadding(36, 32, 36, 32); c.setBackground(round(CARD, 36));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 28; l.addView(c, p); return c;
    }
    static Button button(Activity a, LinearLayout l, String t, boolean primary, View.OnClickListener c) {
        Button b = new Button(a); b.setText(t); b.setTextSize(17);
        b.setTextColor(primary ? 0xFFFFFFFF : TEXT);
        b.setBackground(round(primary ? ACCENT : 0xFF1D2F52, 30));
        b.setPadding(24, 26, 24, 26); b.setOnClickListener(c);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 14; l.addView(b, p); return b;
    }
    static EditText field(Activity a, LinearLayout l, String hint, int type) {
        EditText e = new EditText(a); e.setHint(hint); e.setInputType(type);
        e.setTextColor(TEXT); e.setHintTextColor(MUTED); e.setTextSize(18);
        e.setBackground(round(0xFF0D1830, 26)); e.setPadding(30, 28, 30, 28);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 14; l.addView(e, p); return e;
    }
    static TextView text(Activity a, LinearLayout l, String t, int size, int color) {
        TextView x = new TextView(a); x.setText(t); x.setTextSize(size);
        x.setTextColor(color); x.setPadding(0, 10, 0, 4); l.addView(x); return x;
    }
    static void open(Activity a, String url) {
        try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { Toast.makeText(a, "לא הצלחתי לפתוח את הקישור", 0).show(); }
    }
    static void links(final Activity a, LinearLayout l) {
        LinearLayout c = card(a, l);
        text(a, c, "קישורים", 19, TEXT);
        button(a, c, OTHER_NAME, true, new View.OnClickListener() {
            public void onClick(View v) { open(a, OTHER_URL); } });
        button(a, c, "קבוצת הוואטסאפ של Zix", false, new View.OnClickListener() {
            public void onClick(View v) { open(a, WHATSAPP); } });
        button(a, c, "טיקטוק Zix", false, new View.OnClickListener() {
            public void onClick(View v) { open(a, TIKTOK); } });
        button(a, c, "כל אפליקציות Zix", false, new View.OnClickListener() {
            public void onClick(View v) { open(a, SITE); } });
        text(a, c, "גרסה 5.0 · Created by Zix", 14, MUTED);
    }
}
