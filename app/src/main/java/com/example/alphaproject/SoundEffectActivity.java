package com.example.alphaproject;

import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public final class SoundEffectActivity extends AppCompatActivity {
    private Button playButton;
    private MediaPlayer player;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_sound_effect);
        ScreenMenu.bind(this, SoundEffectActivity.class);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.sound_root), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            int pad = Math.round(16 * getResources().getDisplayMetrics().density);
            view.setPadding(bars.left + pad, bars.top + pad, bars.right + pad, bars.bottom + pad);
            return insets;
        });

        playButton = findViewById(R.id.play_sound);
        playButton.setOnClickListener(view -> {
            if (player == null) {
                showPlaybackError();
            } else if (player.isPlaying()) {
                player.seekTo(0);
            } else {
                player.start();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        player = MediaPlayer.create(this, R.raw.alpha_sound_effect);
        if (player != null) {
            player.setOnErrorListener((mediaPlayer, what, extra) -> {
                releasePlayer();
                showPlaybackError();
                return true;
            });
        }
    }

    @Override
    protected void onStop() {
        releasePlayer();
        super.onStop();
    }

    boolean isSoundPlaying() {
        return player != null && player.isPlaying();
    }

    private void releasePlayer() {
        if (player != null) {
            player.release();
            player = null;
        }
    }

    private void showPlaybackError() {
        Toast.makeText(this, R.string.sound_playback_error, Toast.LENGTH_SHORT).show();
    }
}
