package com.example.alphaproject;

import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;

final class OnitamaChatAppCheck {
    static void install(FirebaseAppCheck check) {
        check.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance());
    }
}

