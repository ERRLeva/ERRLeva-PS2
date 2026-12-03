package com.leval.errlevaps2;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.view.TextureView;
import android.view.Surface;
import android.graphics.SurfaceTexture;
import android.os.Build;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.VideoView;
import android.media.MediaPlayer;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {
    private static final int PICK_GAME = 10;
    private static final int PICK_BIOS = 11;
    private String gameName = "";
    private String biosName = "";
    private LinearLayout root;
    private TextView status;
    private MediaPlayer bootPlayer;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        showSetup();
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
        d.setCornerRadius(dp(12));
        d.setStroke(dp(1), stroke);
        return d;
    }

    private void showSetup() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(22));
        page.setBackgroundColor(Color.rgb(8, 17, 43));

        TextView title = text("ERRLeva PS2", 28, Color.WHITE, true);
        page.addView(title, new LinearLayout.LayoutParams(-1, dp(58)));
        TextView hint = text("Insert a BIOS and (optionally) a disc image", 14, Color.rgb(160,190,235), false);
        page.addView(hint, new LinearLayout.LayoutParams(-1, dp(42)));

        Button bios = button("SELECT BIOS  •  " + (biosName.length()==0 ? "NOT SELECTED" : biosName));
        bios.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pick(PICK_BIOS); }
        });
        page.addView(bios, fullButton());

        Button game = button("INSERT DISC IMAGE  •  " + (gameName.length()==0 ? "EMPTY" : gameName));
        game.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pick(PICK_GAME); }
        });
        page.addView(game, fullButton());

        TextView note = text("A disc can be inserted before or after selecting BIOS. The console always boots to its browser first.", 13, Color.rgb(170,190,220), false);
        note.setPadding(dp(8), dp(18), dp(8), dp(22));
        page.addView(note, new LinearLayout.LayoutParams(-1, -2));

        Button start = button("START PLAYSTATION 2");
        start.setTextSize(17);
        start.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startConsole(); }
        });
        page.addView(start, fullButton());

        TextView footer = text("Lite preview • real PS2 emulation core not integrated", 11, Color.rgb(105,130,175), false);
        footer.setPadding(0, dp(28), 0, 0);
        page.addView(footer);
        setContentView(page);
    }

    private LinearLayout.LayoutParams fullButton() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(56));
        p.setMargins(0, dp(7), 0, dp(7));
        return p;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundDrawable(rounded(Color.rgb(24,48,91), Color.rgb(85,125,190)));
        return b;
    }

    private void startConsole() {
        showBoot(biosName.length() == 0);
    }

    private void showBoot(final boolean noBios) {
        final File bootFile = new File(getCacheDir(), "ps2-boot.mp4");
        try {
            if (!bootFile.exists() || bootFile.length() == 0) {
                InputStream input = getAssets().open("ps2-boot.mp4");
                FileOutputStream output = new FileOutputStream(bootFile);
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                input.close();
                output.close();
            }
        } catch (IOException error) {
            if (noBios) showNoData(); else showBrowser();
            return;
        }

        // TextureView avoids the black VideoView surface seen on some newer devices.
        // Android versions older than API 14 keep the original VideoView fallback.
        if (Build.VERSION.SDK_INT >= 14) {
            final TextureView texture = new TextureView(this);
            texture.setBackgroundColor(Color.BLACK);
            setContentView(texture);
            texture.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
                public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int width, int height) {
                    final MediaPlayer player = new MediaPlayer();
                    bootPlayer = player;
                    try {
                        player.setDataSource(bootFile.getAbsolutePath());
                        player.setSurface(new Surface(surfaceTexture));
                        player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                            public void onPrepared(MediaPlayer mp) {
                                mp.setLooping(false);
                                mp.setScreenOnWhilePlaying(true);
                                mp.start();
                            }
                        });
                        player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                            public void onCompletion(MediaPlayer mp) {
                                releaseBootPlayer();
                                if (noBios) showNoData(); else showBrowser();
                            }
                        });
                        player.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                            public boolean onError(MediaPlayer mp, int what, int extra) {
                                releaseBootPlayer();
                                if (noBios) showNoData(); else showBrowser();
                                return true;
                            }
                        });
                        player.prepareAsync();
                    } catch (Exception error) {
                        releaseBootPlayer();
                        if (noBios) showNoData(); else showBrowser();
                    }
                }

                public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) { }
                public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                    releaseBootPlayer();
                    return true;
                }
                public void onSurfaceTextureUpdated(SurfaceTexture surface) { }
            });
        } else {
            final VideoView video = new VideoView(this);
            video.setBackgroundColor(Color.BLACK);
            setContentView(video);
            video.setVideoPath(bootFile.getAbsolutePath());
            video.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                public void onPrepared(MediaPlayer player) {
                    player.setLooping(false);
                    video.start();
                }
            });
            video.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                public void onCompletion(MediaPlayer player) {
                    if (noBios) showNoData(); else showBrowser();
                }
            });
            video.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                public boolean onError(MediaPlayer player, int what, int extra) {
                    if (noBios) showNoData(); else showBrowser();
                    return true;
                }
            });
        }
    }

    private void releaseBootPlayer() {
        if (bootPlayer != null) {
            try { bootPlayer.reset(); } catch (Exception ignored) { }
            try { bootPlayer.release(); } catch (Exception ignored) { }
            bootPlayer = null;
        }
    }

    private void showNoData() {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setGravity(Gravity.CENTER);
        screen.setPadding(dp(22), dp(22), dp(22), dp(22));
        screen.setBackgroundColor(Color.rgb(3, 8, 28));

        TextView title = text("PlayStation 2", 28, Color.rgb(150,190,255), true);
        screen.addView(title);
        TextView message = text("There is no data.", 18, Color.WHITE, false);
        message.setPadding(0, dp(30), 0, dp(30));
        screen.addView(message);
        TextView hint = text("No BIOS selected", 12, Color.rgb(115,145,195), false);
        screen.addView(hint);
        Button back = button("BACK");
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showSetup(); }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(190), dp(52));
        p.setMargins(0, dp(28), 0, 0);
        screen.addView(back, p);
        setContentView(screen);
    }

    private void showBrowser() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(24));
        page.setBackgroundColor(Color.rgb(3, 9, 31));
        scroll.addView(page);

        page.addView(text("PlayStation 2", 26, Color.rgb(170,205,255), true));
        TextView subtitle = text("Browser", 14, Color.rgb(120,155,210), false);
        subtitle.setPadding(0, dp(4), 0, dp(22));
        page.addView(subtitle);

        LinearLayout icons = new LinearLayout(this);
        icons.setGravity(Gravity.CENTER);
        icons.setOrientation(LinearLayout.HORIZONTAL);

        Button memory = iconButton("▣", "Memory Card");
        memory.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showInfo("Memory Card", "No memory card data is available in this Lite preview."); }
        });
        icons.addView(memory, new LinearLayout.LayoutParams(0, dp(118), 1));

        Button disc = iconButton(gameName.length()==0 ? "○" : "◉", gameName.length()==0 ? "No Disc" : "Disc");
        disc.setEnabled(gameName.length()!=0);
        disc.setAlpha(gameName.length()==0 ? 0.55f : 1f);
        disc.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { launchDisc(); }
        });
        icons.addView(disc, new LinearLayout.LayoutParams(0, dp(118), 1));
        page.addView(icons);

        TextView prompt = text(gameName.length()==0 ? "There is no data." : "Select the disc icon to start the game", 14, Color.WHITE, false);
        prompt.setPadding(0, dp(22), 0, dp(22));
        page.addView(prompt);

        Button config = button("System Configuration");
        config.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showInfo("System Configuration", "BIOS: " + biosName + "\n\nThis preview displays the console menu. System settings are not yet emulated."); }
        });
        page.addView(config, fullButton());

        Button eject = button("Return to setup");
        eject.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showSetup(); }
        });
        page.addView(eject, fullButton());

        TextView footer = text("ERRLeva PS2 Lite • Browser simulation", 11, Color.rgb(90,120,175), false);
        footer.setPadding(0, dp(20), 0, 0);
        page.addView(footer);
        setContentView(scroll);
    }

    private Button iconButton(String symbol, String label) {
        Button b = new Button(this);
        b.setText(symbol + "\n" + label);
        b.setTextSize(16);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundDrawable(rounded(Color.rgb(15,31,66), Color.rgb(65,105,170)));
        return b;
    }

    private void launchDisc() {
        if (gameName.length()==0) return;
        showInfo("PlayStation 2", "Disc selected: " + gameName + "\n\nThe disc icon is selectable, but actual gameplay needs a PS2 emulation core, which is not integrated in this Lite build yet.");
    }

    private void showInfo(String title, String body) {
        new android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(body)
            .setPositiveButton("OK", null)
            .show();
    }

    private void pick(int request) {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent,
                request == PICK_GAME ? "Choose PS2 disc image" : "Choose PS2 BIOS"), request);
        } catch (Exception e) {
            Toast.makeText(this, "File picker is not available.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        String name = displayName(data.getData());
        if (request == PICK_GAME) gameName = name;
        if (request == PICK_BIOS) biosName = name;
        showSetup();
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
}
