package com.leval.errlevaps2;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {
    private static final int PICK_GAME = 10;
    private static final int PICK_BIOS = 11;
    private LinearLayout root;
    private TextView status;
    private TextView gameInfo;
    private TextView biosInfo;
    private boolean controllerVisible = true;
    private String gameName = "";
    private String biosName = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        showBoot();
    }

    private void showBoot() {
        LinearLayout boot = new LinearLayout(this);
        boot.setOrientation(LinearLayout.VERTICAL);
        boot.setGravity(Gravity.CENTER);
        boot.setBackgroundColor(Color.rgb(12, 24, 48));
        TextView logo = new TextView(this);
        logo.setText("ERRLeva\nPS2");
        logo.setTextColor(Color.WHITE);
        logo.setGravity(Gravity.CENTER);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        logo.setTextSize(42);
        boot.addView(logo);
        TextView sub = new TextView(this);
        sub.setText("A new console experience");
        sub.setTextColor(Color.rgb(120, 190, 255));
        sub.setTextSize(14);
        boot.addView(sub);
        setContentView(boot);
        boot.postDelayed(new Runnable() {
            @Override public void run() { showMain(); }
        }, 1400);
    }

    private void showMain() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(22));
        root.setBackgroundColor(Color.rgb(238, 244, 250));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("ERRLeva PS2");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.rgb(18, 45, 86));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("LЁVA L  •  Android edition 0.1.0");
        subtitle.setTextColor(Color.rgb(75, 99, 130));
        subtitle.setTextSize(13);
        root.addView(subtitle);

        status = section("SYSTEM READY");
        status.setTextColor(Color.rgb(22, 120, 75));
        addButton("Choose game image (ISO / CHD / CSO)", new View.OnClickListener() {
            @Override public void onClick(View v) { pick(PICK_GAME); }
        });
        gameInfo = info("No game image selected");
        root.addView(gameInfo);

        addButton("Choose BIOS file", new View.OnClickListener() {
            @Override public void onClick(View v) { pick(PICK_BIOS); }
        });
        biosInfo = info("No BIOS selected");
        root.addView(biosInfo);

        addButton("Start emulation", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (gameName.length() == 0) {
                    message("Choose a game image first");
                } else {
                    status.setText("FRONTEND READY — EMULATION CORE NOT INCLUDED");
                    message("Image selected. This preview does not run PS2 games yet.");
                }
            }
        });
        addButton("Touch controller: show / hide", new View.OnClickListener() {
            @Override public void onClick(View v) {
                controllerVisible = !controllerVisible;
                controller.setVisibility(controllerVisible ? View.VISIBLE : View.GONE);
            }
        });
        addButton("About / project status", new View.OnClickListener() {
            @Override public void onClick(View v) {
                message("ERRLeva PS2 Lite 0.1.0\nInterface prototype. PS2 emulation core is not integrated yet.");
            }
        });

        controller = makeController();
        root.addView(controller);
        TextView footer = info("This is an early, honest preview build. It can open file pickers and display the virtual controller, but it cannot boot PS2 games yet. Use only game images and BIOS files you are legally entitled to use.");
        footer.setPadding(0, dp(18), 0, 0);
        root.addView(footer);
        setContentView(scroll);
    }

    private LinearLayout controller;

    private LinearLayout makeController() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(10), dp(12), dp(10), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(220, 230, 244));
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), Color.rgb(165, 185, 210));
        panel.setBackgroundDrawable(bg);
        TextView label = new TextView(this);
        label.setText("VIRTUAL DUALSHOCK-STYLE CONTROLLER");
        label.setTextColor(Color.rgb(30, 55, 90));
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextSize(12);
        panel.addView(label);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        String[] keys = {"↑", "△", "□", "○", "×", "↓", "←", "→", "START", "SELECT"};
        for (int i = 0; i < keys.length; i++) {
            Button b = new Button(this);
            b.setText(keys[i]);
            b.setTextSize(10);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    message("Controller input: " + ((Button)v).getText());
                }
            });
            row.addView(b, new LinearLayout.LayoutParams(0, dp(52), 1));
        }
        panel.addView(row);
        TextView note = new TextView(this);
        note.setText("Preview controls — input is not connected to an emulator core yet.");
        note.setTextColor(Color.rgb(80, 95, 115));
        note.setTextSize(11);
        panel.addView(note);
        return panel;
    }

    private TextView section(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(12);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(18), 0, dp(6));
        root.addView(t);
        return t;
    }

    private TextView info(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(Color.rgb(75, 90, 110));
        t.setTextSize(13);
        t.setPadding(dp(4), dp(5), dp(4), dp(10));
        return t;
    }

    private void addButton(String text, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(listener);
        root.addView(b, new LinearLayout.LayoutParams(-1, dp(52)));
    }

    private void pick(int request) {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, request == PICK_GAME ? "Choose game image" : "Choose BIOS file"), request);
        } catch (Exception e) {
            message("File picker is not available on this device.");
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String name = displayName(uri);
        if (request == PICK_GAME) {
            gameName = name;
            gameInfo.setText("Selected: " + name + "\nURI: " + uri.toString());
            status.setText("GAME IMAGE SELECTED — CORE NOT AVAILABLE");
        } else if (request == PICK_BIOS) {
            biosName = name;
            biosInfo.setText("Selected: " + name + "\nBIOS file is not loaded by an emulator core in this build.");
        }
    }

    private String displayName(Uri uri) {
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) return c.getString(i);
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }
        return uri.getLastPathSegment() == null ? "Selected file" : uri.getLastPathSegment();
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void message(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}
