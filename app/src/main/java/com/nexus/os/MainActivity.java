package com.nexus.os;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {

    int neon = Color.rgb(0, 229, 255);
    int bg = Color.rgb(5, 10, 20);
    LinearLayout root;
    TextView clock, battery;
    Handler handler = new Handler();

    Runnable update = new Runnable() {
        public void run() {
            clock.setText(new SimpleDateFormat(
                "HH:mm", Locale.getDefault()
            ).format(new Date()));

            BatteryManager bm = (BatteryManager)
                getSystemService(BATTERY_SERVICE);

            battery.setText("POWER: " +
                bm.getIntProperty(
                BatteryManager.BATTERY_PROPERTY_CAPACITY
                ) + "%");

            handler.postDelayed(this, 1000);
        }
    };

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        home();
        handler.post(update);
    }

    int dp(int value) {
        return (int)(value *
            getResources().getDisplayMetrics().density);
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(neon);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.MONOSPACE);
        t.setPadding(dp(8), dp(12), dp(8), dp(12));
        return t;
    }

    void button(String name, Runnable action) {
        TextView b = text(name, 16);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(12, 25, 40));
        shape.setCornerRadius(dp(14));
        shape.setStroke(dp(1), neon);
        b.setBackground(shape);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(5), 0, dp(5));

        root.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    void home() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg);
        scroll.setFitsSystemWindows(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));

        scroll.addView(root);
        setContentView(scroll);

        root.addView(text("N E X U S   O S", 26));
        root.addView(text("SYSTEM ONLINE // V1.0", 12));

        clock = text("00:00", 68);
        root.addView(clock);

        battery = text("POWER", 15);
        root.addView(battery);

        root.addView(text(
            "◈  NEXUS CORE ACTIVE  ◈", 19));

        button("▦  ALL APPLICATIONS", () -> apps());
        button("◉  CAMERA", () -> launch(
            new Intent("android.media.action.STILL_IMAGE_CAMERA")));
        button("☎  PHONE", () -> launch(
            new Intent(Intent.ACTION_DIAL)));
        button(">_  TERMINAL", () -> terminal());
        button("⚙  SYSTEM SETTINGS", () -> launch(
            new Intent(Settings.ACTION_SETTINGS)));
        button("◈  CHANGE THEME", () -> theme());
        button("⌂  CHANGE LAUNCHER", () -> launch(
            new Intent(Settings.ACTION_HOME_SETTINGS)));

        root.addView(text("NEXUS SYSTEMS", 12));

        root.setAlpha(0f);
        root.animate().alpha(1f).setDuration(600).start();
    }

    void launch(Intent intent) {
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this,
                "Application unavailable",
                Toast.LENGTH_SHORT).show();
        }
    }

    void apps() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();

        List<ResolveInfo> list =
            pm.queryIntentActivities(intent, 0);

        Collections.sort(list,
            new ResolveInfo.DisplayNameComparator(pm));

        String[] names = new String[list.size()];

        for (int i = 0; i < list.size(); i++) {
            names[i] = list.get(i).loadLabel(pm).toString();
        }

        new AlertDialog.Builder(this)
            .setTitle("NEXUS APPLICATIONS")
            .setItems(names, (d, i) -> {
                ResolveInfo app = list.get(i);
                Intent open = new Intent(Intent.ACTION_MAIN);
                open.addCategory(Intent.CATEGORY_LAUNCHER);
                open.setClassName(
                    app.activityInfo.packageName,
                    app.activityInfo.name);
                open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                launch(open);
            }).show();
    }

    void theme() {
        String[] colors = {
            "CYBER BLUE", "MATRIX GREEN",
            "NEON RED", "ULTRA PURPLE", "GOLD"
        };

        int[] values = {
            0xff00e5ff, 0xff00ff66,
            0xffff3355, 0xffbb66ff, 0xffffcc33
        };

        new AlertDialog.Builder(this)
            .setTitle("SELECT SYSTEM COLOR")
            .setItems(colors, (d, i) -> {
                neon = values[i];
                home();
            }).show();
    }

    void terminal() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Enter command");

        new AlertDialog.Builder(this)
            .setTitle("NEXUS TERMINAL")
            .setMessage("Commands: help, info, apps, settings, theme")
            .setView(input)
            .setPositiveButton("EXECUTE", (d, w) -> {
                String cmd = input.getText().toString()
                    .trim().toLowerCase(Locale.ROOT);

                switch (cmd) {
                    case "apps": apps(); break;
                    case "settings":
                        launch(new Intent(Settings.ACTION_SETTINGS));
                        break;
                    case "theme": theme(); break;
                    case "info":
                        message(Build.MODEL + "\nAndroid " +
                            Build.VERSION.RELEASE);
                        break;
                    case "help":
                        message("help / info / apps / settings / theme");
                        break;
                    default:
                        message("Unknown command");
                }
            }).setNegativeButton("CANCEL", null).show();
    }

    void message(String value) {
        new AlertDialog.Builder(this)
            .setTitle("NEXUS OUTPUT")
            .setMessage(value)
            .setPositiveButton("OK", null).show();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(update);
        super.onDestroy();
    }
}
