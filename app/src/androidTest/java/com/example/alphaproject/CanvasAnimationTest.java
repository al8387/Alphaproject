package com.example.alphaproject;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicBoolean;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class CanvasAnimationTest {
    @Test
    public void opensCanvasFromMenuAndReturnsToPhoto() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.screen_menu)).perform(click());
            onView(withText(R.string.canvas_title)).perform(click());
            onView(withId(R.id.animation_canvas)).check(matches(isDisplayed()));
            onView(withId(R.id.start_canvas_animation)).check(matches(isDisplayed()));
            onView(withId(R.id.screen_menu)).perform(click());
            onView(withText(R.string.menu_photo_title)).perform(click());
            onView(withId(R.id.download_photo)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void squareIsDrawnAtStartMovesThroughCenterAndEndsAtBottomLeft() {
        try (ActivityScenario<CanvasAnimationActivity> scenario =
                     ActivityScenario.launch(CanvasAnimationActivity.class)) {
            onView(withId(R.id.animation_canvas)).check(matches(isDisplayed()));
            scenario.onActivity(activity -> {
                View canvas = activity.findViewById(R.id.animation_canvas);
                int color = activity.getColor(R.color.canvas_square);
                assertFalse(isSquareAt(canvas, canvas.getWidth() - 3, 3, color));
                activity.findViewById(R.id.start_canvas_animation).performClick();
                assertTrue(isSquareAt(canvas, canvas.getWidth() - 3, 3, color));
                assertFalse(isSquareAt(canvas, 3, canvas.getHeight() - 3, color));
            });

            AtomicBoolean centerWasDrawn = new AtomicBoolean();
            AtomicBoolean destinationWasDrawn = new AtomicBoolean();
            long deadline = SystemClock.uptimeMillis() + 3500;
            while (!destinationWasDrawn.get() && SystemClock.uptimeMillis() < deadline) {
                scenario.onActivity(activity -> {
                    View canvas = activity.findViewById(R.id.animation_canvas);
                    int color = activity.getColor(R.color.canvas_square);
                    if (isSquareAt(canvas, canvas.getWidth() / 2, canvas.getHeight() / 2, color)) {
                        centerWasDrawn.set(true);
                    }
                    destinationWasDrawn.set(
                            isSquareAt(canvas, 3, canvas.getHeight() - 3, color));
                });
                if (!destinationWasDrawn.get()) SystemClock.sleep(16);
            }
            assertTrue("Square did not move through the canvas center", centerWasDrawn.get());
            assertTrue("Square did not reach the bottom left", destinationWasDrawn.get());

            scenario.onActivity(activity -> {
                View canvas = activity.findViewById(R.id.animation_canvas);
                int color = activity.getColor(R.color.canvas_square);
                assertFalse(isSquareAt(canvas, canvas.getWidth() - 3, 3, color));
                activity.findViewById(R.id.start_canvas_animation).performClick();
                assertTrue(isSquareAt(canvas, canvas.getWidth() - 3, 3, color));
            });
        }
    }

    private static boolean isSquareAt(View view, int x, int y, int squareColor) {
        Bitmap pixel = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(pixel);
            canvas.translate(-x, -y);
            view.draw(canvas);
            return pixel.getPixel(0, 0) == squareColor;
        } finally {
            pixel.recycle();
        }
    }
}
