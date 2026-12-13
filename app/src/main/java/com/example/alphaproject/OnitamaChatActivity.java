package com.example.alphaproject;

import android.os.Bundle;
import android.os.LocaleList;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.FirebaseApp;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.ai.java.ChatFutures;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.appcheck.FirebaseAppCheck;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class OnitamaChatActivity extends AppCompatActivity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private TextView status;
    private TextView conversation;
    private EditText question;
    private Button send;
    private ScrollView history;
    private ChatFutures chat;
    private String modelName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_onitama_chat);
        ScreenMenu.bind(this, OnitamaChatActivity.class);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.chat_root), (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            int pad = (int) (16 * getResources().getDisplayMetrics().density);
            view.setPadding(safe.left + pad, safe.top + pad,
                    safe.right + pad, safe.bottom + pad);
            return insets;
        });
        status = findViewById(R.id.chat_status);
        conversation = findViewById(R.id.chat_conversation);
        question = findViewById(R.id.chat_question);
        question.setImeHintLocales(new LocaleList(Locale.forLanguageTag("he-IL")));
        send = findViewById(R.id.chat_send);
        history = findViewById(R.id.chat_history);
        send.setOnClickListener(view -> sendQuestion());

        modelName = getString(R.string.alpha_gemini_model);
        if (modelName.isEmpty() || FirebaseApp.getApps(this).isEmpty()) {
            status.setText(R.string.chat_not_configured);
            send.setEnabled(false);
            return;
        }

        try {
            OnitamaChatAppCheck.install(FirebaseAppCheck.getInstance());
            chat = startChat();
            status.setText(R.string.chat_ready);
        } catch (RuntimeException e) {
            status.setText(R.string.chat_not_configured);
            send.setEnabled(false);
        }
    }

    private ChatFutures startChat() {
        return GenerativeModelFutures.from(FirebaseAI.getInstance(GenerativeBackend.googleAI())
                .generativeModel(modelName, null, null, null, null,
                        new Content.Builder().addText(OnitamaChatPrompt.systemInstruction()).build()))
                .startChat(java.util.Collections.emptyList());
    }

    private void sendQuestion() {
        String input = question.getText().toString().trim();
        if (input.isEmpty()) return;
        send.setEnabled(false);
        status.setText(R.string.chat_thinking);
        worker.execute(() -> {
            ListenableFuture<GenerateContentResponse> request = null;
            try {
                if (chat == null) chat = startChat();
                Content message = new Content.Builder().setRole("user")
                        .addText(input).build();
                request = chat.sendMessage(message);
                String reply = request.get(25, TimeUnit.SECONDS).getText();
                if (reply == null || reply.trim().isEmpty()) {
                    throw new IllegalStateException("No text returned");
                }
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing()) return;
                    if (conversation.length() != 0) conversation.append("\n\n");
                    conversation.append(getString(R.string.chat_exchange, input, reply));
                    if (question.getText().toString().trim().equals(input)) question.setText("");
                    history.post(() -> history.fullScroll(ScrollView.FOCUS_DOWN));
                    status.setText(R.string.chat_ready);
                    send.setEnabled(true);
                });
            } catch (Exception e) {
                if (request != null) request.cancel(true);
                chat = null;
                if (e instanceof InterruptedException) Thread.currentThread().interrupt();
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing()) return;
                    status.setText(R.string.chat_request_failed);
                    send.setEnabled(true);
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}

