package com.hokbentoto.phishingdetector;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView status, progress, activity;
    private Button start, stop;
    private final int gold = Color.rgb(255, 196, 0);
    private final int white = Color.WHITE;
    private final int muted = Color.rgb(190, 195, 207);
    private final int navy = Color.rgb(12, 13, 20);

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        root.setBackgroundColor(navy);
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = text("♛  HOKBENTOTO", 27, gold, true);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand, match());
        TextView title = text("PHISHING DETECTOR", 20, white, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, match());
        TextView subtitle = text("BRAND PROTECTION MONITOR", 11, muted, true);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle, match());

        space(24);
        status = panel("MONITORING STATUS", "READY");
        space(14);
        progress = panel("SCAN PROGRESS", "0 / 10 RANK");
        space(18);

        start = new Button(this);
        start.setText("▶  START SCANNING");
        start.setTextColor(Color.BLACK);
        start.setTextSize(16);
        start.setAllCaps(false);
        start.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));
        root.addView(start, match());

        stop = new Button(this);
        stop.setText("■  STOP");
        stop.setAllCaps(false);
        stop.setEnabled(false);
        root.addView(stop, match());

        space(20);
        root.addView(text("HASIL PEMERIKSAAN", 16, white, true));
        activity = text("Belum ada hasil. Layanan scanner server belum dikonfigurasi.", 13, muted, false);
        root.addView(activity, match());

        start.setOnClickListener(v -> {
            status.setText("MENUNGGU SERVER SCANNER");
            progress.setText("0 / 10 RANK");
            activity.setText("Tampilan aplikasi berjalan. Pemindaian Google belum aktif karena server scanner dan API pencarian belum dikonfigurasi. Tidak ada situs yang sedang dipindai atau dinyatakan phishing.");
            start.setEnabled(false);
            stop.setEnabled(true);
        });
        stop.setOnClickListener(v -> {
            status.setText("STOPPED");
            activity.setText("Sesi dihentikan. Tidak ada pemindaian server yang berjalan.");
            start.setEnabled(true);
            stop.setEnabled(false);
        });
    }

    private TextView panel(String label, String value) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18, 16, 18, 16);
        box.setBackgroundColor(Color.rgb(31, 32, 43));
        TextView a = text(label, 11, muted, true);
        TextView b = text(value, 22, gold, true);
        box.addView(a);
        box.addView(b);
        root.addView(box, match());
        return b;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, 5, 0, 5);
        return t;
    }

    private void space(int h) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(1, h));
    }

    private LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
}
