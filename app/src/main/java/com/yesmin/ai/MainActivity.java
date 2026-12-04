	package com.yesmin.ai;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.media.AudioManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    LinearLayout root, messages;
    EditText input;
    ScrollView scroll;
    TextToSpeech tts;
    AudioManager audio;
    static final int MIC_REQUEST = 101;
    static final int SPEECH_REQUEST = 102;

    int bg = Color.rgb(10, 15, 30);
    int panel = Color.rgb(20, 29, 49);
    int cyan = Color.rgb(0, 220, 255);
    int white = Color.WHITE;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        audio = (AudioManager) getSystemService(AUDIO_SERVICE);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.getDefault());
            }
        });

        showChat();
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(12, 10, 12, 10);
        return t;
    }

    Button makeButton(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(white);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel));
        return b;
    }

    void setup(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(14, 12, 14, 8);
        root.setBackgroundColor(bg);

        TextView heading = text("YESMIN AI", 27, cyan);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading);

        TextView subtitle = text(title, 13, white);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        setContentView(root);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
    }

    void showChat() {
        setup("Your personal AI assistant");

        scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(4, 12, 4, 12);
        scroll.addView(messages);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        addMessage("Hello! I am YESMIN. How can I help you today?", false);

        LinearLayout quick = new LinearLayout(this);
        quick.setOrientation(LinearLayout.HORIZONTAL);

        Button youtube = makeButton("YouTube");
        Button whatsapp = makeButton("WhatsApp");
        Button chrome = makeButton("Chrome");

        quick.addView(youtube, new LinearLayout.LayoutParams(0, -2, 1));
        quick.addView(whatsapp, new LinearLayout.LayoutParams(0, -2, 1));
        quick.addView(chrome, new LinearLayout.LayoutParams(0, -2, 1));

        root.addView(quick);

        youtube.setOnClickListener(v -> openApp("com.google.android.youtube"));
        whatsapp.setOnClickListener(v -> openApp("com.whatsapp"));
        chrome.setOnClickListener(v -> openApp("com.android.chrome"));

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);

        Button down = makeButton("Volume −");
        Button up = makeButton("Volume +");

        controls.addView(down, new LinearLayout.LayoutParams(0, -2, 1));
        controls.addView(up, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(controls);

        down.setOnClickListener(v ->
            audio.adjustVolume(AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
        );
        up.setOnClickListener(v ->
            audio.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
        );

        LinearLayout entry = new LinearLayout(this);
        entry.setOrientation(LinearLayout.HORIZONTAL);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(white);
        input.setHintTextColor(Color.LTGRAY);
        input.setHint("Message YESMIN...");
        input.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(cyan)
        );

        Button mic = makeButton("🎙");
        Button send = makeButton("Send");

        entry.addView(input, new LinearLayout.LayoutParams(0, -2, 1));
        entry.addView(mic);
        entry.addView(send);
        root.addView(entry);

        send.setOnClickListener(v -> sendMessage());
        input.setOnEditorActionListener((v, action, event) -> {
            sendMessage();
            return true;
        });
        mic.setOnClickListener(v -> startVoice());

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);

        Button home = makeButton("Home");
        Button chat = makeButton("Chat");
        Button settings = makeButton("Settings");

        nav.addView(home, new LinearLayout.LayoutParams(0, -2, 1));
        nav.addView(chat, new LinearLayout.LayoutParams(0, -2, 1));
        nav.addView(settings, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(nav);

        home.setOnClickListener(v -> showHome());
        chat.setOnClickListener(v -> showChat());
        settings.setOnClickListener(v -> showSettings());
    }

    void addMessage(String value, boolean user) {
        TextView message = text(
            (user ? "YOU: " : "YESMIN: ") + value,
            16,
            user ? cyan : white
        );
        message.setBackgroundColor(panel);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            -1, -2
        );
        p.setMargins(2, 6, 2, 6);
        messages.addView(message, p);
        if (scroll != null) scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    void sendMessage() {
        String message = input.getText().toString().trim();
        if (message.isEmpty()) return;

        input.setText("");
        ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(input.getWindowToken(), 0);

        addMessage(message, true);
        handleCommand(message);
    }

    void reply(String answer) {
        addMessage(answer, false);
        if (tts != null) tts.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "yesmin");
    }

    void handleCommand(String message) {
        String m = message.toLowerCase(Locale.ROOT);

        if (m.contains("open youtube") || m.contains("youtube kholo")) {
            openApp("com.google.android.youtube");
            reply("Opening YouTube.");
        } else if (m.contains("open whatsapp") || m.contains("whatsapp kholo")) {
            openApp("com.whatsapp");
            reply("Opening WhatsApp.");
        } else if (m.contains("open chrome") || m.contains("chrome kholo")) {
            openApp("com.android.chrome");
            reply("Opening Chrome.");
        } else if (m.contains("volume up") || m.contains("volume badhao")) {
            audio.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI);
            reply("I increased the volume.");
        } else if (m.contains("volume down") || m.contains("volume kam")) {
            audio.adjustVolume(AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI);
            reply("I decreased the volume.");
        } else if (m.contains("hello") || m.contains("hi") || m.contains("namaste")) {
            reply("Hello! I am here. What would you like me to do?");
        } else {
            reply("I received your message. Gemini AI connection is the next development step, so I cannot answer this with live AI yet.");
        }
    }

    void openApp(String packageName) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launch != null) {
            startActivity(launch);
        } else {
            Toast.makeText(this, "This app is not installed.", Toast.LENGTH_SHORT).show();
        }
    }

    void startVoice() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO},
                MIC_REQUEST
            );
            return;
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition is unavailable.", Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to YESMIN");

        try {
            startActivityForResult(intent, SPEECH_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this, "Voice input could not start.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);

        if (request == SPEECH_REQUEST && result == RESULT_OK && data != null) {
            ArrayList<String> results =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                input.setText(results.get(0));
                sendMessage();
            }
        }
    }

    void showHome() {
        setup("Your smart personal assistant");

        TextView welcome = text(
            "Welcome to YESMIN AI\n\nUse Chat to talk with me.\nUse the quick buttons to open your apps.\nUse the microphone to speak.",
            19, white
        );
        root.addView(welcome);

        Button go = makeButton("Start Chat");
        root.addView(go);
        go.setOnClickListener(v -> showChat());

        Button settings = makeButton("Settings");
        root.addView(settings);
        settings.setOnClickListener(v -> showSettings());
    }

    void showSettings() {
        setup("Settings");

        TextView info = text(
            "YESMIN AI SETTINGS\n\nVoice: Android text-to-speech\nSpeech input: Android speech recognition\nAI Brain: Gemini connection is not configured yet.\n\nA secure backend and Gemini API setup will be added next.",
            16, white
        );
        root.addView(info);

        Button back = makeButton("Back to Chat");
        root.addView(back);
        back.setOnClickListener(v -> showChat());
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
