package com.virtualapplications.play;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {
    private static final int PICK_GAME = 10;
    private static final String PREFS = "errleva_ps2";
    private static final String KEY_GAME_URI = "game_uri";
    private static final String KEY_GAME_NAME = "game_name";

    private String gameUri = "";
    private String gameName = "";
    private MediaPlayer bootPlayer;
    private boolean nativeReady = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR);
        getWindow().setStatusBarColor(Color.rgb(5, 14, 38));
        getWindow().setNavigationBarColor(Color.rgb(5, 14, 38));

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        gameUri = prefs.getString(KEY_GAME_URI, "");
        gameName = prefs.getString(KEY_GAME_NAME, "");

        initializePlayCore();
        showSetup();
    }

    private void initializePlayCore() {
        try {
            NativeInterop.setFilesDirPath(getFilesDir().getAbsolutePath());
            NativeInterop.setCacheDirPath(getCacheDir().getAbsolutePath());
            NativeInterop.setAssetManager(getAssets());
            NativeInterop.setContentResolver(getContentResolver());
            if (!NativeInterop.isVirtualMachineCreated()) {
                NativeInterop.createVirtualMachine();
            }
            nativeReady = true;
        } catch (Throwable error) {
            nativeReady = false;
            Toast.makeText(this, "Play! core initialization failed: " + error.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private GradientDrawable rounded(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(14));
        d.setStroke(dp(1), stroke);
        return d;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setBackgroundDrawable(rounded(Color.rgb(24, 48, 91), Color.rgb(85, 125, 190)));
        return b;
    }

    private LinearLayout.LayoutParams fullButton() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(56));
        p.setMargins(0, dp(7), 0, dp(7));
        return p;
    }

    private LinearLayout page() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setGravity(Gravity.CENTER_HORIZONTAL);
        p.setPadding(dp(18), dp(22), dp(18), dp(24));
        p.setBackgroundColor(Color.rgb(8, 17, 43));
        return p;
    }

    private void showSetup() {
        LinearLayout p = page();
        p.addView(text("ERRLeva PS2", 30, Color.WHITE, true),
                new LinearLayout.LayoutParams(-1, dp(66)));
        p.addView(text("Play! engine • built-in HLE BIOS • no BIOS file required",
                13, Color.rgb(160, 190, 235), false),
                new LinearLayout.LayoutParams(-1, dp(48)));

        Button disc = button("INSERT DISC  •  " +
                (gameName.length() == 0 ? "EMPTY" : gameName));
        disc.setOnClickListener(v -> pickGame());
        p.addView(disc, fullButton());

        TextView hint = text("Choose a PS2 disc image. ERRLeva PS2 will boot to its browser first; tap the disc icon there to launch the game.",
                13, Color.rgb(170, 190, 220), false);
        hint.setPadding(dp(8), dp(18), dp(8), dp(22));
        p.addView(hint, new LinearLayout.LayoutParams(-1, -2));

        Button start = button("START PLAYSTATION 2");
        start.setTextSize(17);
        start.setOnClickListener(v -> startConsole());
        p.addView(start, fullButton());

        TextView footer = text("ERRLeva PS2  •  powered by Play! core",
                11, Color.rgb(105, 130, 175), false);
        footer.setPadding(0, dp(28), 0, 0);
        p.addView(footer);
        setContentView(p);
    }

    private void pickGame() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(intent, PICK_GAME);
        } catch (Exception e) {
            Toast.makeText(this, "File picker is not available.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_GAME || result != RESULT_OK || data == null ||
                data.getData() == null) return;

        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) { }

        gameUri = uri.toString();
        gameName = displayName(uri);
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString(KEY_GAME_URI, gameUri)
                .putString(KEY_GAME_NAME, gameName)
                .apply();
        showSetup();
    }

    private String displayName(Uri uri) {
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                int index = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) return c.getString(index);
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }
        String path = uri.getLastPathSegment();
        return path == null ? "Selected disc image" : path;
    }

    private void startConsole() {
        showBoot();
    }

    private void showBoot() {
        final File bootFile = new File(getCacheDir(), "errleva-ps2-boot.mp4");
        try {
            if (!bootFile.exists() || bootFile.length() == 0) {
                InputStream in = getAssets().open("ps2-boot.mp4");
                FileOutputStream out = new FileOutputStream(bootFile);
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                in.close();
                out.close();
            }
        } catch (Exception e) {
            afterBoot();
            return;
        }

        final SurfaceView surface = new SurfaceView(this);
        surface.setBackgroundColor(Color.BLACK);
        setContentView(surface);
        surface.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override
            public void surfaceCreated(SurfaceHolder holder) {
                releaseBootPlayer();
                MediaPlayer player = new MediaPlayer();
                bootPlayer = player;
                try {
                    player.setDisplay(holder);
                    player.setDataSource(bootFile.getAbsolutePath());
                    player.setOnPreparedListener(mp -> {
                        try {
                            mp.setLooping(false);
                            mp.setScreenOnWhilePlaying(true);
                            mp.start();
                        } catch (Exception e) {
                            releaseBootPlayer();
                            afterBoot();
                        }
                    });
                    player.setOnCompletionListener(mp -> {
                        releaseBootPlayer();
                        afterBoot();
                    });
                    player.setOnErrorListener((mp, what, extra) -> {
                        releaseBootPlayer();
                        afterBoot();
                        return true;
                    });
                    player.prepareAsync();
                } catch (Exception e) {
                    releaseBootPlayer();
                    afterBoot();
                }
            }

            @Override public void surfaceChanged(SurfaceHolder h, int f, int w, int he) { }
            @Override public void surfaceDestroyed(SurfaceHolder h) { releaseBootPlayer(); }
        });
    }

    private void afterBoot() {
        if (gameUri.length() == 0) showNoData();
        else showBrowser();
    }

    private void releaseBootPlayer() {
        if (bootPlayer != null) {
            try { bootPlayer.reset(); } catch (Exception ignored) { }
            try { bootPlayer.release(); } catch (Exception ignored) { }
            bootPlayer = null;
        }
    }

    private void showNoData() {
        LinearLayout screen = page();
        screen.setGravity(Gravity.CENTER);
        screen.setBackgroundColor(Color.rgb(3, 8, 28));
        screen.addView(text("PlayStation 2", 28, Color.rgb(150, 190, 255), true));
        TextView message = text("There is no data.", 19, Color.WHITE, false);
        message.setPadding(0, dp(30), 0, dp(30));
        screen.addView(message);
        screen.addView(text("Insert a disc image to continue.",
                12, Color.rgb(115, 145, 195), false));
        Button back = button("BACK");
        back.setOnClickListener(v -> showSetup());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(190), dp(52));
        params.setMargins(0, dp(28), 0, 0);
        screen.addView(back, params);
        setContentView(screen);
    }

    private void showBrowser() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout p = page();
        p.setBackgroundColor(Color.rgb(3, 9, 31));
        scroll.addView(p);

        p.addView(text("PlayStation 2", 27, Color.rgb(170, 205, 255), true));
        TextView subtitle = text("Browser", 14, Color.rgb(120, 155, 210), false);
        subtitle.setPadding(0, dp(4), 0, dp(22));
        p.addView(subtitle);

        LinearLayout icons = new LinearLayout(this);
        icons.setGravity(Gravity.CENTER);
        icons.setOrientation(LinearLayout.HORIZONTAL);

        Button memory = button("▣\nMemory Card");
        memory.setOnClickListener(v -> showInfo("Memory Card",
                "Memory-card management will be added to ERRLeva PS2."));
        icons.addView(memory, new LinearLayout.LayoutParams(0, dp(118), 1));

        Button disc = button(gameName.length() == 0 ? "○\nNo Disc" : "◉\n" + gameName);
        disc.setEnabled(gameName.length() != 0);
        disc.setAlpha(gameName.length() == 0 ? 0.55f : 1f);
        disc.setOnClickListener(v -> launchDisc());
        icons.addView(disc, new LinearLayout.LayoutParams(0, dp(118), 1));
        p.addView(icons);

        TextView prompt = text(gameName.length() == 0 ? "There is no data." :
                "Select the disc icon to start the game",
                14, Color.WHITE, false);
        prompt.setPadding(0, dp(22), 0, dp(22));
        p.addView(prompt);

        Button change = button("Change Disc");
        change.setOnClickListener(v -> pickGame());
        p.addView(change, fullButton());

        Button back = button("Return to ERRLeva PS2");
        back.setOnClickListener(v -> showSetup());
        p.addView(back, fullButton());

        p.addView(text("ERRLeva PS2 • Play! HLE core",
                11, Color.rgb(90, 120, 175), false));
        setContentView(scroll);
    }

    // Compatibility entry point used by Play!'s existing game-list helpers.
    // The ERRLeva frontend normally launches the selected SAF URI directly.
    public void launchGame(Bootable game) {
        if (game == null || game.path == null || game.path.isEmpty()) return;
        if (!nativeReady) initializePlayCore();
        if (!nativeReady) {
            showInfo("Core unavailable",
                    "The Play! core could not be initialized on this device.");
            return;
        }
        VirtualMachineManager.launchGame(this, game.path, null);
    }

    private void launchDisc() {
        if (gameUri.length() == 0) return;
        if (!nativeReady) {
            initializePlayCore();
        }
        if (!nativeReady) {
            showInfo("Core unavailable",
                    "The Play! core could not be initialized on this device.");
            return;
        }
        VirtualMachineManager.launchGame(this, gameUri, null);
    }

    private void showInfo(String title, String body) {
        new android.app.AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(body)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        releaseBootPlayer();
        super.onDestroy();
    }
}
