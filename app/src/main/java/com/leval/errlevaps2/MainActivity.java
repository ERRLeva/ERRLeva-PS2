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
import android.widget.ImageView;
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
    private LinearLayout controller;
    private TextView status;
    private TextView gameInfo;
    private TextView biosInfo;
    private boolean controllerVisible = true;
    private String gameName = "";
    private String biosName = "";

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        showBoot(false);
    }

    private void showBoot(final boolean discInserted) {
        LinearLayout boot = new LinearLayout(this);
        boot.setOrientation(LinearLayout.VERTICAL);
        boot.setGravity(Gravity.CENTER);
        boot.setPadding(dp(20), dp(20), dp(20), dp(20));
        boot.setBackgroundColor(Color.rgb(7, 15, 39));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ps2_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        boot.addView(logo, new LinearLayout.LayoutParams(dp(250), dp(250)));

        TextView sub = new TextView(this);
        sub.setText(discInserted ? "Reading disc image..." : "Starting system...");
        sub.setTextColor(Color.rgb(145, 190, 255));
        sub.setTextSize(15);
        sub.setGravity(Gravity.CENTER);
        boot.addView(sub);

        TextView small = new TextView(this);
        small.setText("ERRLeva PS2 • Lite preview");
        small.setTextColor(Color.rgb(105, 130, 175));
        small.setTextSize(11);
        small.setPadding(0, dp(14), 0, 0);
        boot.addView(small);

        setContentView(boot);
        boot.postDelayed(new Runnable() {
            @Override
            public void run() {
                showMain(discInserted);
            }
        }, discInserted ? 1900 : 1400);
    }

    private void showPurgatoryBoot() {
        LinearLayout boot = new LinearLayout(this);
        boot.setOrientation(LinearLayout.VERTICAL);
        boot.setGravity(Gravity.CENTER);
        boot.setPadding(dp(20), dp(20), dp(20), dp(20));
        boot.setBackgroundColor(Color.BLACK);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ps2_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        boot.addView(logo, new LinearLayout.LayoutParams(dp(230), dp(230)));

        TextView text = new TextView(this);
        text.setText("Starting PlayStation 2...");
        text.setTextColor(Color.WHITE);
        text.setTextSize(16);
        text.setGravity(Gravity.CENTER);
        boot.addView(text);

        setContentView(boot);
        boot.postDelayed(new Runnable() {
            @Override
            public void run() {
                showPurgatory();
            }
        }, 2200);
    }

    private void showPurgatory() {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setGravity(Gravity.CENTER);
        screen.setPadding(dp(24), dp(24), dp(24), dp(24));
        screen.setBackgroundColor(Color.rgb(255, 220, 0));

        TextView title = new TextView(this);
        title.setText("THE YELLOW SCREEN\nOF PURGATORY");
        title.setTextColor(Color.BLACK);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        screen.addView(title);

        TextView detail = new TextView(this);
        detail.setText("No disc or BIOS was selected.\nThe system cannot continue.");
        detail.setTextColor(Color.rgb(45, 35, 0));
        detail.setTextSize(15);
        detail.setGravity(Gravity.CENTER);
        detail.setPadding(0, dp(22), 0, dp(26));
        screen.addView(detail);

        Button restart = new Button(this);
        restart.setText("RESTART");
        restart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBoot(false);
            }
        });
        screen.addView(restart, new LinearLayout.LayoutParams(-1, dp(54)));
        setContentView(screen);
    }

    private void showMain(final boolean discInserted) {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(22));
        root.setBackgroundColor(Color.rgb(232, 240, 250));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("PlayStation 2");
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.rgb(18, 45, 86));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Browser   •   System Configuration");
        subtitle.setTextColor(Color.rgb(75, 99, 130));
        subtitle.setTextSize(13);
        subtitle.setPadding(0, dp(3), 0, dp(8));
        root.addView(subtitle);

        status = section(discInserted ? "READING DISC..." : "SYSTEM READY");
        status.setTextColor(discInserted ? Color.rgb(30, 90, 160) : Color.rgb(22, 120, 75));

        addButton("Browser — choose disc image (ISO / CHD / CSO)", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pick(PICK_GAME);
            }
        });
        gameInfo = info(gameName.length() == 0
                ? "No disc inserted"
                : "Disc: " + gameName + "\nDetected by the virtual PS2 browser");
        root.addView(gameInfo);

        addButton("System Configuration — choose BIOS", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pick(PICK_BIOS);
            }
        });
        biosInfo = info(biosName.length() == 0
                ? "No BIOS selected"
                : "BIOS file: " + biosName);
        root.addView(biosInfo);

        addButton("Start selected disc", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (gameName.length() == 0 && biosName.length() == 0) {
                    showPurgatoryBoot();
                } else if (gameName.length() == 0 || biosName.length() == 0) {
                    status.setText("DISC OR BIOS MISSING");
                    message("For this startup sequence, leave BOTH the disc and BIOS unselected.");
                } else {
                    status.setText("DISC READY — EMULATION CORE NOT INCLUDED");
                    message("Disc detected: " + gameName
                            + "\\nThis version simulates the PS2 menu and disc reading. The game-running core is not integrated yet.");
                }
            }
        });

        addButton("Touch controller: show / hide", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                controllerVisible = !controllerVisible;
                if (controller != null) {
                    controller.setVisibility(controllerVisible ? View.VISIBLE : View.GONE);
                }
            }
        });

        addButton("About / project status", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                message("ERRLeva PS2 Lite 0.2.0\nPS2-style startup, browser and disc-reading preview. A real PS2 emulation core is not integrated yet.");
            }
        });

        controller = makeController();
        root.addView(controller);

        TextView footer = info("This is a frontend preview: it can show the startup sequence, dashboard, selected disc and virtual controller, but it cannot run PS2 games yet. Use only files you are legally entitled to use.");
        footer.setPadding(0, dp(18), 0, 0);
        root.addView(footer);

        setContentView(scroll);

        if (discInserted) {
            root.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (status != null) {
                        status.setText("DISC READY — " + gameName);
                        status.setTextColor(Color.rgb(22, 120, 75));
                    }
                }
            }, 2600);
        }
    }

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
                @Override
                public void onClick(View v) {
                    message("Controller preview: " + ((Button) v).getText());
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
            startActivityForResult(Intent.createChooser(
                    intent,
                    request == PICK_GAME ? "Choose PS2 disc image" : "Choose BIOS file"
            ), request);
        } catch (Exception e) {
            message("File picker is not available on this device.");
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) {
            return;
        }

        Uri uri = data.getData();
        String name = displayName(uri);

        if (request == PICK_GAME) {
            gameName = name;
            showBoot(true);
        } else if (request == PICK_BIOS) {
            biosName = name;
            if (biosInfo != null) {
                biosInfo.setText("BIOS file: " + biosName
                        + "\nThis preview stores the selection only; no emulator core loads it yet.");
            }
            if (status != null) {
                status.setText("BIOS FILE SELECTED — CORE NOT INCLUDED");
            }
        }
    }

    private String displayName(Uri uri) {
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) {
                    return c.getString(i);
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return uri.getLastPathSegment() == null ? "Selected file" : uri.getLastPathSegment();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void message(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}
