package homework.DZ_16.src.main;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Animatable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.progressindicator.LinearProgressIndicator;

public class SplashActivity extends Activity {
    private static final long SPLASH_DURATION_MS = 900L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ImageView icon;
    private TextView title;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash_screen);

        icon = findViewById(R.id.splash_icon);
        title = findViewById(R.id.splash_title);
        progress = findViewById(R.id.splash_progress);

        if (title != null) {
            title.setText(R.string.splash_note);
        }

        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(400);
        icon.startAnimation(fadeIn);
        title.startAnimation(fadeIn);
        progress.setIndeterminate(true);
        findViewById(R.id.splash_root).setOnClickListener(v -> goToMain());
        handler.postDelayed(this::goToMain, SPLASH_DURATION_MS);
    }

    private void goToMain() {
        if (isFinishing()) {
            return;
        }
        handler.removeCallbacksAndMessages(null);
        View root = findViewById(R.id.splash_root);
        root.animate().alpha(0f).setDuration(150).setInterpolator(new AccelerateDecelerateInterpolator()).withEndAction(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
            finish();
        }).start();
    }
}
