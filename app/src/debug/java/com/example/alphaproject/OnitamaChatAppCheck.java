package com.example.alphaproject;

import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;

final class OnitamaChatAppCheck {
    static void install(FirebaseAppCheck check) {
        check.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance());
    }
}

