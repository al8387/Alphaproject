package com.example.alphaproject;

import android.os.SystemClock;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicReference;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

@RunWith(AndroidJUnit4.class)
public class OnitamaLiveChatTest {
    @Test
    public void answersInHebrewWithLiveGemini() {
        String answer = askGemini("מהן שתי הדרכים לנצח באוניטמה?");
        assertTrue("Reply lacks Hebrew text", answer.matches("(?s).*[א-ת]{2,}.*"));
        assertTrue("Reply should be short", answer.length() <= 360);
        assertTrue("Reply should mention both victory conditions. Got: " + answer,
                answer.matches("(?s).*(לתפוס|ללכוד|להכות|הכאה|לכיד|לוכד|תפיס|תופס|אכיל|לאכול|שובה|שבי).*")
                        && answer.matches("(?s).*(מקדש|שער).*"));
    }

    @Test
    public void declinesUnrelatedQuestion() {
        String answer = askGemini("תן לי מתכון לסלט.");
        assertTrue("Expected a brief Onitama-only refusal",
                answer.trim().equals("אני עונה רק על שאלות על אוניטמה."));
    }

    private String askGemini(String question) {
        assumeTrue("true".equals(InstrumentationRegistry.getArguments().getString("runLiveGemini")));
        try (ActivityScenario<OnitamaChatActivity> scenario =
                     ActivityScenario.launch(OnitamaChatActivity.class)) {
            onView(withId(R.id.chat_question)).perform(replaceText(question));
            onView(withId(R.id.chat_send)).perform(click());
            long deadline = SystemClock.uptimeMillis() + 30000;
            AtomicReference<String> reply = new AtomicReference<>("");
            AtomicReference<String> status = new AtomicReference<>("");
            while (SystemClock.uptimeMillis() < deadline && reply.get().isEmpty()) {
                scenario.onActivity(activity -> {
                    TextView message = activity.findViewById(R.id.chat_conversation);
                    TextView label = activity.findViewById(R.id.chat_status);
                    reply.set(message.getText().toString());
                    status.set(label.getText().toString());
                });
                if (status.get().startsWith("לא התקבלה תשובה")) break;
                if (reply.get().isEmpty()) SystemClock.sleep(250);
            }
            String marker = "התשובה של Gemini: ";
            int start = reply.get().indexOf(marker);
            assertTrue("Live reply missing. App status: " + status.get(), start >= 0);
            return reply.get().substring(start + marker.length());
        }
    }
}

