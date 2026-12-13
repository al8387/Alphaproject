# Activity 2: Onitama questions

Choose **צ׳אט על Onitama** from the three-dot navigation menu. It answers questions about the
base game's rules and strategy. It does not require location, change Firestore,
or play moves for the user. Its rules reference is the
[official Onitama rulebook](https://www.arcanewonders.com/wp-content/uploads/2021/05/Onitama-Rulebook.pdf).

The default build does not contact Gemini and shows a configuration message.
For an eligible, approved Gemini Developer API setup, configure Firebase AI
Logic for this Firebase Android app and select a currently supported model.
Use `-PalphaGeminiModel=MODEL_ID` on the debug build or set the model ID alone in the ignored project-root file `alpha-gemini-model.local`. Release builds leave Gemini disabled. The model ID is
not a credential. The Firebase AI Logic SDK connects via Firebase; do not
create or put a Gemini API key in the Android app, APK, or Git repository.

For debug devices, register App Check through the Firebase console using its
debug workflow. Keep the token private and out of Git. Production uses Play
Integrity instead of the debug provider. Do not disable App Check. This setup
does not change the Gemini assistant toggle in the Firebase console.
Google's [Gemini Developer API terms](https://aistudio.google.com/docs/terms#age-requirements)
apply separately from Firebase AI Logic. Do not activate the Developer API for
an ineligible developer or audience.

The question field uses Android's normal keyboard and requests Hebrew input.
Enable Hebrew under the device's keyboard language settings. For a physical
keyboard use the device's physical keyboard layout; the app does not translate,
filter or swap letters.
Gemini is instructed to answer in Hebrew in one or two short sentences, only
about Onitama's rules and strategy.

For a live smoke test on an eligible project, ask “מהן שתי הדרכים לנצח באוניטמה?”
and verify that Gemini mentions both wins in Hebrew. Then ask “תן לי מתכון לסלט.”
and verify the short refusal. The instrumentation test contacts Gemini only when
explicitly enabled with `runLiveGemini=true`; local unit tests do not.

