package com.example.alphaproject;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public final class CanvasAnimationActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_canvas_animation);
        ScreenMenu.bind(this, CanvasAnimationActivity.class);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.canvas_root), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            int padding = Math.round(16 * getResources().getDisplayMetrics().density);
            view.setPadding(bars.left + padding, bars.top + padding,
                    bars.right + padding, bars.bottom + padding);
            return insets;
        });

        MovingSquareView canvas = findViewById(R.id.animation_canvas);
        findViewById(R.id.start_canvas_animation).setOnClickListener(view -> canvas.start());
    }
}
