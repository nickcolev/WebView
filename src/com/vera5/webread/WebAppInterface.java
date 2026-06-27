package com.vera5.webread;

import android.content.Context;
import android.content.Intent;
import android.media.AsyncPlayer;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.widget.Toast;
import java.lang.Thread;
import java.lang.InterruptedException;

public class WebAppInterface {

  protected static final String TAG = "WebReadAndroid";
  final Context ctx;
  AsyncPlayer asyncPlayer = null;
  Oscilator pOsc = null;
  // JNI htmreads
  public native String htmreads(String htm);
  public native String jniecho(String s);
  static { System.loadLibrary("htmreads"); }

	WebAppInterface(Context c) {
		ctx = c;
 //Log.d(TAG, jniecho("Hello from Java"));
	}

	@JavascriptInterface
	public void source(String htm) {
		Intent src = new Intent(".Source");
		src.putExtra("src", htm);
		ctx.startActivity(src);
	}

	@JavascriptInterface
	public void speakContent(final String htm) {
		Runnable r = new Runnable() {
			public void run() {
				// Filter contents to be read
				//htmlParser parser = new htmlParser();
				//String contents = parser.filter(htm);
				String contents = htmreads(htm);
				if(contents == null) {
					String errMsg = "Failed to parse or filter HTML content";
					Log.e(TAG, "speakContent: failed to parse HTML content");
					mHandler.sendMessage(mkMessage(errMsg));
				} else {
					// Handle and speak contents
					String[] row = contents.split("\n");
					String s;
					for(int i=0; i<row.length; i++) {
						if(row[i].length() > 0) {
							// Strip HTML tags
							s = row[i].replaceAll("\\<[^>]*>","");
							// Strip [n]
							s = s.replaceAll("\\[[0-9]+\\]","");
							speak(s);
							speakPause(1700);
						}
					}
				}
			}
		};
		new Thread(r).start();
	}

	@JavascriptInterface
	public void speak(String s) {
		Main.tts.speak(s, TextToSpeech.QUEUE_ADD, null);
	}

	@JavascriptInterface
	public void speakPause(final long ms) {
		Main.tts.playSilence(ms, TextToSpeech.QUEUE_ADD, null);
	}

	@JavascriptInterface
	public void speakStop() {
		Main.tts.stop();
	}

	@JavascriptInterface
	public void beep() {
		ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_NOTIFICATION,ToneGenerator.MAX_VOLUME);
		tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200);
	}

	@JavascriptInterface
	public void DTMF(final int type, final int volume, final int ms) {
		ToneGenerator tg = new ToneGenerator(8,volume);	// 8 is AudioManager.STREAM_DTMF
		tg.startTone(type,ms);
	}

	@JavascriptInterface
	public void midiOn(final float f) {		// Frequency
		pOsc = new Oscilator(ctx);
		pOsc.play(f);
	}
	@JavascriptInterface
	public void midiOff() {
		if(pOsc != null) {
			pOsc.stop();
			pOsc = null;
		}
	}

	@JavascriptInterface
	public void midi(final float[] f, final int t) {		// Frequency, Time in ms
		int i;
		pOsc = new Oscilator(ctx);
		for(i=0; i<f.length; i++) {
			pOsc.play(f[i]);
		}
		pOsc.stop();
		pOsc = null;
	}

	@JavascriptInterface
	public void frequency(final float f,final int t) {		// Frequency, Time in ms
		Runnable r = new Runnable() {
			public void run() {
				Oscilator osc = new Oscilator(ctx);
				osc.play(f);
				try {
					Thread.sleep(t);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				osc.stop();
			}
		};
		new Thread(r).start();
	}

	@JavascriptInterface
	public void playmp3(String url) {
		if(asyncPlayer == null) asyncPlayer= new AsyncPlayer("WebReadPlayer");
		Uri uri = Uri.parse(url);
		asyncPlayer.play(ctx, uri, false, 3);
	}
	@JavascriptInterface
	public void stopmp3() {
		if(asyncPlayer != null)
			asyncPlayer.stop();
	}

	// FIXME Use Main.Tooltip()
	public void Tooltip(String s) {
		Toast.makeText(ctx, s, Toast.LENGTH_SHORT).show();
	}

	@JavascriptInterface
	public void vibrate(int t) {
		Vibrator v = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
		v.vibrate(t);	// ms
	}

	private Message mkMessage(String s) {
		Bundle b = new Bundle();
		b.putString("msg", s);
		Message msg = new Message();
		msg.setData(b);
		return msg;
	}

	final Handler mHandler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			Bundle b = msg.getData();
			String m = b.getString("msg");
			Tooltip(m);		// This doesn't seems to fire
			speak(m);
		}
	};

}
