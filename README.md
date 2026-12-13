# Alpha project

## Activity 1: Profile photo proof of concept

Take a photo using the device camera. The app stores a small JPEG preview in
Cloud Firestore at `alphaProfilePhotos/{uid}`. Download photo fetches that same
document from the server and shows the image. No profile screen is included.

### Firebase setup

1. In the Firebase Console use an Alpha test project. Register Android app
   `com.example.alphaproject`, download its `google-services.json` and put it in
   `app/google-services.json`. It is ignored by Git. Do not use a service-account
   file or a Gemini key in the Android app.
2. Enable **Anonymous** in Authentication > Sign-in method. This is only for
   the Alpha test, with no sign-in UI.
3. Create a Cloud Firestore database in production mode. If this is a new test
   database, publish the contents of `firestore.rules` in the Firestore Rules tab.
   For an existing project, merge the `alphaProfilePhotos` match block into your
   current rules rather than replacing unrelated rules; check there is no broader
   permissive rule that also applies.
4. In Android Studio sync and run on a phone or a camera-enabled emulator.
   Take a non-sensitive test photo, wait for the save confirmation, then tap
   Download photo. Close and reopen the app and download again. Before taking
   the first photo, Download photo should display the empty-state message.

The project can be built without Firebase configuration; uploads and downloads
require that file and the console setup. Keep real profile photos out of the
public repository.
