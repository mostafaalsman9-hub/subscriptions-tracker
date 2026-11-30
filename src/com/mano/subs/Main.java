package com.mano.subs;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0B0A1C"), CARD = Color.parseColor("#1B1840"), PU = Color.parseColor("#C084FC"), TXT = Color.parseColor("#F5F0FF"), SUB = Color.parseColor("#A59CD0"), GRN = Color.parseColor("#4ADE80"), RED = Color.parseColor("#F87171"), AMB = Color.parseColor("#FBBF24");
    SharedPreferences sp; JSONArray subs; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    void save() { sp.edit().putString("s", subs.toString()).apply(); render(); }
    long dayNow() { Calendar c = Calendar.getInstance(); return (c.getTimeInMillis() + c.getTimeZone().getOffset(c.getTimeInMillis())) / 86400000L; }
    long dayOf(int y, int m, int d) { Calendar c = Calendar.getInstance(); c.clear(); c.set(y, m, d, 12, 0, 0); return (c.getTimeInMillis() + c.getTimeZone().getOffset(c.getTimeInMillis())) / 86400000L; }

    /** next renewal day (in epoch days) rolled forward past today */
    long next(JSONObject o) {
        long d = o.optLong("d"), now = dayNow(); boolean yr = o.optInt("c") == 1;
        if (d >= now) return d;
        Calendar c = Calendar.getInstance(); c.setTimeInMillis(d * 86400000L + 43200000L);
        int guard = 0; while ((c.getTimeInMillis() / 86400000L) < now && guard++ < 1000) c.add(yr ? Calendar.YEAR : Calendar.MONTH, 1);
        return c.getTimeInMillis() / 86400000L;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { subs = new JSONArray(sp.getString("s", "[]")); } catch (Exception e) { subs = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); body.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(body); setContentView(sv); render();
    }

    void render() {
        body.removeAllViews(); body.addView(tv("🔁 اشتراكاتي", 30, PU, true)); body.addView(tv("اعرف بتدفع كام وإمتى بيتجدد كل اشتراك", 14, SUB, false));
        double mon = 0; List<JSONObject> list = new ArrayList<>(); for (int i = 0; i < subs.length(); i++) { JSONObject o = subs.optJSONObject(i); list.add(o); mon += o.optInt("c") == 1 ? o.optDouble("p") / 12 : o.optDouble("p"); }
        Collections.sort(list, (a, b) -> Long.compare(next(a), next(b)));
        LinearLayout t = new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL); t.setPadding(dp(16), dp(16), dp(16), dp(16)); t.setBackground(bg(Color.parseColor("#4C1D95"), 20));
        t.addView(tv(subs.length() + " اشتراك", 13, SUB, false)); t.addView(tv(String.format(Locale.US, "%,.0f", mon) + " ج.م / شهر", 26, TXT, true));
        t.addView(tv("يعني " + String.format(Locale.US, "%,.0f", mon * 12) + " ج.م في السنة", 14, AMB, true), lp(2)); body.addView(t, lp(14));
        if (subs.length() == 0) { TextView e = tv("📭\nأضف نتفلكس، شاهد، انترنت، تطبيقات...\nوشوف مجموع اللي بتدفعه.", 15, SUB, false); e.setGravity(Gravity.CENTER); body.addView(e, lp(30)); }
        for (final JSONObject o : list) {
            long n = next(o), days = n - dayNow(); int k = indexOf(o);
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(12), dp(16), dp(12)); c.setBackground(bg(CARD, 16));
            c.addView(tv(o.optString("n") + "   " + String.format(Locale.US, "%,.0f", o.optDouble("p")) + " ج.م " + (o.optInt("c") == 1 ? "سنوي" : "شهري"), 16, TXT, true));
            c.addView(tv(days == 0 ? "⚠️ يتجدد النهاردة" : days == 1 ? "⏰ يتجدد بكرة" : "يتجدد بعد " + days + " يوم", 13, days <= 3 ? RED : days <= 7 ? AMB : GRN, true), lp(3));
            c.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setMessage("حذف " + o.optString("n") + "؟").setPositiveButton("حذف", (d, w) -> { subs.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(c, lp(8));
        }
        TextView add = tv("＋ اشتراك جديد", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(16), dp(14), dp(16), dp(14)); add.setBackground(bg(PU, 18)); add.setOnClickListener(v -> add()); body.addView(add, lp(14));
        body.addView(tv("ضغطة طويلة على الاشتراك للحذف.", 12, SUB, false), lp(8));
    }
    int indexOf(JSONObject o) { for (int i = 0; i < subs.length(); i++) if (subs.optJSONObject(i) == o) return i; return -1; }

    void add() {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText n = new EditText(this); n.setHint("اسم الاشتراك"); n.setSingleLine(true); final EditText p = new EditText(this); p.setHint("السعر (جنيه)"); p.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        final RadioGroup rg = new RadioGroup(this); rg.setOrientation(LinearLayout.HORIZONTAL); String[] cn = {"شهري", "سنوي"}; for (int i = 0; i < 2; i++) { RadioButton r = new RadioButton(this); r.setText(cn[i]); r.setId(300 + i); rg.addView(r); } rg.check(300);
        TextView dl = new TextView(this); dl.setText("تاريخ التجديد القادم:"); final DatePicker dp = new DatePicker(this); dp.setCalendarViewShown(false); dp.setSpinnersShown(true);
        f.addView(n); f.addView(p); f.addView(rg); f.addView(dl); f.addView(dp); ScrollView sv = new ScrollView(this); sv.addView(f);
        new AlertDialog.Builder(this).setTitle("اشتراك جديد").setView(sv).setPositiveButton("حفظ", (d, w) -> {
            try { if (n.getText().toString().trim().isEmpty()) return; JSONObject o = new JSONObject(); o.put("n", n.getText().toString().trim()); o.put("p", Double.parseDouble(p.getText().toString())); o.put("c", rg.getCheckedRadioButtonId() - 300); o.put("d", dayOf(dp.getYear(), dp.getMonth(), dp.getDayOfMonth())); subs.put(o); save(); }
            catch (Exception e) { Toast.makeText(this, "اكتب سعر صحيح", Toast.LENGTH_SHORT).show(); } }).setNegativeButton("إلغاء", null).show();
    }
}
