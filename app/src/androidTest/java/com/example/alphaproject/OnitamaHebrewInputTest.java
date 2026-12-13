package com.example.alphaproject;

import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class OnitamaHebrewInputTest {
    @Test
    public void usesNativeHebrewInputWithoutChangingCharacters() {
        try (ActivityScenario<OnitamaChatActivity> scenario =
                     ActivityScenario.launch(OnitamaChatActivity.class)) {
            onView(withId(R.id.chat_question)).perform(click(), replaceText(""));
            scenario.onActivity(activity -> {
                EditText field = activity.findViewById(R.id.chat_question);
                EditorInfo info = new EditorInfo();
                assertTrue(field.getShowSoftInputOnFocus());
                field.onCreateInputConnection(info).commitText("שלום", 1);
                assertTrue(info.hintLocales.toLanguageTags().contains("he-IL"));
            });
            onView(withId(R.id.chat_question)).check(matches(withText("שלום")))
                    .perform(replaceText("איך משחקים Onitama?"))
                    .check(matches(withText("איך משחקים Onitama?")));
        }
    }
}

