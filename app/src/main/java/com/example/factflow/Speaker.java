package com.example.factflow;

import android.content.Context;
import android.speech.tts.TextToSpeech;

public class Speaker {
    private static TextToSpeech tts;
    private static boolean ready;
    private static String pending;

    public static void say(Context c, String text) {
        if (ready) { tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "news"); return; }
        pending = text;
        if (tts != null) return;
        tts = new TextToSpeech(c.getApplicationContext(), status -> {
            ready = status == TextToSpeech.SUCCESS;
            if (ready && pending != null) tts.speak(pending, TextToSpeech.QUEUE_FLUSH, null, "news");
        });
    }

    public static void stop() {
        pending = null;
        if (tts != null) tts.stop();
    }
}
