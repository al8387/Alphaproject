package com.example.alphaproject;

import android.os.SystemClock;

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
import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class SoundEffectTest {
    @Test
    public void opensSoundScreenFromMenu() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.screen_menu)).perform(click());
            onView(withText(R.string.sound_title)).perform(click());
            onView(withId(R.id.play_sound)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void buttonStartsSoundAndAllowsReplay() {
        try (ActivityScenario<SoundEffectActivity> scenario =
                     ActivityScenario.launch(SoundEffectActivity.class)) {
            awaitPlayback(scenario, false);
            onView(withId(R.id.play_sound)).perform(click());
            awaitPlayback(scenario, true);
            awaitPlayback(scenario, false);
            onView(withId(R.id.play_sound)).perform(click());
            awaitPlayback(scenario, true);
            awaitPlayback(scenario, false);
        }
    }

    private static void awaitPlayback(ActivityScenario<SoundEffectActivity> scenario, boolean expected) {
        AtomicBoolean playing = new AtomicBoolean();
        long deadline = SystemClock.uptimeMillis() + 3000;
        do {
            scenario.onActivity(activity -> playing.set(activity.isSoundPlaying()));
            if (playing.get() == expected) return;
            SystemClock.sleep(30);
        } while (SystemClock.uptimeMillis() < deadline);
        assertEquals("Audio playback state", expected, playing.get());
    }
}
