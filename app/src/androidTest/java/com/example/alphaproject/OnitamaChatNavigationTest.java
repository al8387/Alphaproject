package com.example.alphaproject;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.core.app.ActivityScenario;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.junit.Assume.assumeTrue;

@RunWith(AndroidJUnit4.class)
public class OnitamaChatNavigationTest {
    @Test
    public void opensChatAndReturnsToPhotoWithoutContactingGemini() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assumeTrue(context.getString(R.string.alpha_gemini_model).isEmpty());
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.screen_menu)).perform(click());
            onView(withText(R.string.chat_title)).perform(click());
            onView(withText("צ׳אט על Onitama")).check(matches(isDisplayed()));
            onView(withId(R.id.chat_send)).check(matches(withText("שליחה")));
            onView(withId(R.id.chat_question)).check(matches(isDisplayed()));
            onView(withId(R.id.chat_status)).check(matches(withText(R.string.chat_not_configured)));
            onView(withId(R.id.chat_send)).check(matches(not(isEnabled())));
            onView(withId(R.id.screen_menu)).perform(click());
            onView(withText(R.string.menu_photo_title)).perform(click());
            onView(withId(R.id.download_photo)).check(matches(isDisplayed()));
        }
    }
}
