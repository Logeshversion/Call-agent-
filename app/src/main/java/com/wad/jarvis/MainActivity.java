
package com.wad.jarvis;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    TextView status, result;
    SpeechRecognizer speechRecognizer;
    TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 35, 25, 35);
        layout.setBackgroundColor(Color.rgb(5, 12, 28));

        TextView title = new TextView(this);
        title.setText("WAD JARVIS");
        title.setTextSize(32);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.CYAN);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("JARVIS SYSTEM READY");
        status.setTextSize(17);
        status.setTextColor(Color.GREEN);
        status.setGravity(Gravity.CENTER);

        result = new TextView(this);
        result.setText("வணக்கம்! நான் WAD JARVIS.");
        result.setTextSize(19);
        result.setTextColor(Color.WHITE);
        result.setGravity(Gravity.CENTER);

        Button voiceButton = new Button(this);
        voiceButton.setText("🎙 பேச தொடங்கு");

        layout.addView(title);
        layout.addView(status);
        layout.addView(result);
        layout.addView(voiceButton);

        setContentView(layout);

        tts = new TextToSpeech(this, code -> {
            if (code == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("ta", "IN"));
                speak("வணக்கம்! நான் WAD ஜார்விஸ்.");
            }
        });

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);

            speechRecognizer.setRecognitionListener(
                new RecognitionListener() {

                    @Override
                    public void onReadyForSpeech(Bundle params) {
                        status.setText("கேட்கிறேன்...");
                    }

                    @Override
                    public void onResults(Bundle data) {
                        ArrayList<String> matches =
                            data.getStringArrayList(
                                SpeechRecognizer.RESULTS_RECOGNITION
                            );

                        if (matches != null && !matches.isEmpty()) {
                            String command = matches.get(0);
                            result.setText(command);
                            status.setText("கட்டளை பெறப்பட்டது");
                            processCommand(command);
                        }
                    }

                    @Override
                    public void onError(int error) {
                        status.setText("மீண்டும் முயற்சி செய்");
                    }

                    @Override public void onBeginningOfSpeech() {}
                    @Override public void onRmsChanged(float rms) {}
                    @Override public void onBufferReceived(byte[] buffer) {}
                    @Override public void onEndOfSpeech() {}
                    @Override public void onPartialResults(Bundle b) {}
                    @Override public void onEvent(int t, Bundle b) {}
                }
            );
        }

        voiceButton.setOnClickListener(v -> startListening());
    }

    void startListening() {
        if (speechRecognizer == null) {
            status.setText("Speech recognition கிடைக்கவில்லை");
            return;
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ta-IN");

        speechRecognizer.startListening(intent);
    }

    void processCommand(String command) {
        String text = command.toLowerCase();

        if (text.contains("வணக்கம்") || text.contains("hello")) {
            speak("வணக்கம்! உங்களுக்கு எப்படி உதவ வேண்டும்?");
        } else {
            speak("உங்கள் கட்டளை கிடைத்தது. மேலும் வசதிகள் உருவாக்கப்படுகின்றன.");
        }
    }

    void speak(String message) {
        if (tts != null) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "JARVIS");
        }
    }

    @Override
    protected void onDestroy() {
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
