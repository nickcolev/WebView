package com.vera5.webread;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.SharedPreferences;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.ClipboardManager;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnLongClickListener;
import android.webkit.HttpAuthHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewDatabase;
import android.webkit.WebSettings;
import android.webkit.WebSettings.*;
import android.webkit.SslErrorHandler;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;
import java.lang.Thread;
import java.io.*;
import java.net.*;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;


public class Main extends Activity {

  protected static final String TAG = "WebRead";
  protected final Activity activity = this;
  protected final String myRealm = "V5 Cloud";
  protected final String usr = "nick";
  protected final String pin = "9314";
  protected SharedPreferences sp;
  protected WebView myWebView;
  protected ClipboardManager clipboard;
  protected ProgressBar progress;
  protected WebViewDatabase wvdb;
  protected int X1 = 0, X2 = 0, Y1 = 0, Y2 = 0;
  protected long t1 = 0;
  protected static TextToSpeech tts = null;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		clipboard = (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
		sp = PreferenceManager.getDefaultSharedPreferences(this);
		wvdb = WebViewDatabase.getInstance(this);
		setContentView(R.layout.main);
		myWebView = (WebView) findViewById(R.id.webview);
		progress = (ProgressBar) findViewById(R.id.progress_bar);
		myWebView.addJavascriptInterface(new WebAppInterface(this), "Android");
		Setup(myWebView.getSettings());
		myWebView.setWebViewClient(new WebViewClient() {
			@Override
			public boolean shouldOverrideUrlLoading(WebView view, String url) {
				if (Build.VERSION.SDK_INT > 7) {	// API 8+
					Map<String,String> map = new HashMap<String,String>();
					map.put("Accept-Encoding", "gzip");
					myWebView.loadUrl(url,map);
				} else
					myWebView.loadUrl(url);
				return true;
			}
			@Override
			public void onPageFinished(WebView view, String url) {
				if(tts == null) initTTS();
				else if(tts.isSpeaking()) tts.stop();
			}
			@Override
			public void onReceivedHttpAuthRequest(WebView view, HttpAuthHandler handler, String host, String realm) {
				wvdb.clearHttpAuthUsernamePassword();
                /*  Security threat -- if someone set his realm to myRealm (V5 Cloud)
                 *  we'll be fooled to send our credentials (username and password) */
				if (realm.equals(myRealm))
					handler.proceed(usr,pin);
				else
					handler.cancel();
			}
			@Override
			public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
				// TODO Extend the logic
				handler.proceed(); // Ignore SSL certificate errors
			}
		});
		myWebView.setWebChromeClient(new WebChromeClient() {
			@Override
			public void onReceivedTitle(WebView view, String title) {
				activity.setTitle(title);
			}
			@Override
			public void onProgressChanged(WebView view, int newProgress) {
				progress.setProgress(newProgress);
			}
		});
		myWebView.setOnTouchListener(new View.OnTouchListener() {
			@Override
			public boolean onTouch(View view, MotionEvent e) {
				switch (e.getAction()) {
					case MotionEvent.ACTION_DOWN:
						if ((System.currentTimeMillis() - t1) < 180)	// Double-click (adjust if necessary)
							setZoom(myWebView.getSettings());
						t1 = System.currentTimeMillis();
						break;
					case MotionEvent.ACTION_UP:
						if (e.getY() < 4.12) {
							clipboard.setText(myWebView.getUrl());
							Tooltip("Copied to the clipboard");
						}
						break;
				}
				return false;
			}
		});
		home();
	}

	@Override
	public void onResume() {
		super.onResume();
		if(tts == null) initTTS();
	}

	@Override
	public void onDestroy() {
		// Releases the resources used by the TTS engine
		if(tts != null) {
			tts.stop();
			tts.shutdown();
		}
		super.onDestroy();
	}

	private void http_get(final String sUrl) {
		Runnable r = new Runnable() {
			public void run() {
				HttpURLConnection conn = null;
				String htm = "";
				try {
					URL url = new URL(sUrl);
					conn = (HttpURLConnection) url.openConnection();
					conn.connect();
					int code = conn.getResponseCode();
 Log.d("***", ""+code+", Content-Length: "+conn.getContentLength());
					if (code == 200) {
						InputStream in = new BufferedInputStream(conn.getInputStream(),8192);
						int cnt = 0, size = conn.getContentLength();
						if (size == -1)
							size = conn.getHeaderFieldInt("Content-Length", 1024*1024);
						byte[] buff = new byte[size];
						cnt = in.read(buff);
						htm = new String(buff);
					}
				} catch (Exception e) {
					Tooltip(e.getMessage());
				} finally {
					 conn.disconnect();
				}
				if (htm.startsWith("data")) {
					int p = htm.indexOf(",");
					if (p != -1)
						htm = htm.substring(0,p);
				}
				myWebView.loadData(htm,"text/html",null);
			}
		};
		new Thread(r).start();
	}

	private void home() {
		String url = "https://" + sp.getString("appHost", "vera5.tk") + "/~npk/bm.htm";
		myWebView.loadUrl(url);
	}

	private void inet() {
		String url = "https://" + sp.getString("inetHost", "opd.lan") + "/mindmap.htm";
		myWebView.loadUrl(url);
	}

	private void initTTS() {
		Runnable r = new Runnable() {
			public void run() {
				tts = new TextToSpeech(getApplicationContext(), new TextToSpeech.OnInitListener() {
					@Override
					public void onInit(int status) {
						if(status == TextToSpeech.SUCCESS)
							tts.setLanguage(Locale.US);
						else {
							String msg = "TTS init failed";
							Log.e(TAG, msg);
							Tooltip(msg);
						}
					}
				});
			}
		};
		new Thread(r).start();
    }

	private String jsGetSource (String method) {
		// Implementation in WebAppIntercase
		return
			"javascript:(function () {" +
				"window.Android." + method + "(document.documentElement.outerHTML);" +
			"})()";
	}

	private String jsInject () {
		return
			"javascript:(function () {" +
				"var css = 'a { color: #ffa; } body { background-color: #020; color: #eee; }'," +
				"head = document.getElementsByTagName('head')[0]," +
				"style = document.createElement('style');" +
				"style.type = 'text/css';" +
				"style.appendChild(document.createTextNode(css));" +
				"head.appendChild(style);" +
			"})()";
	}

	// http://developer.android.com/guide/webapps/webview.html
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if ((keyCode == KeyEvent.KEYCODE_BACK) && myWebView.canGoBack()) {
			myWebView.goBack();
			return true;
		}
		return super.onKeyDown(keyCode, event);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		MenuInflater inflater = getMenuInflater();
		inflater.inflate(R.menu.main, menu);
		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case R.id.home:
				home();
				Tooltip(version());
				return true;
			case R.id.inet:
				inet();
				Tooltip(version());
				return true;
			case R.id.reload:
				myWebView.clearCache(true);
				myWebView.loadUrl(myWebView.getUrl());
				return true;
			case R.id.night:
				myWebView.loadUrl(jsInject());
				return true;
			case R.id.read:		// in WebAppInterface
				myWebView.loadUrl(jsGetSource("speakContent"));
				return true;
			case R.id.source:	// in WebAppInterface
				myWebView.loadUrl(jsGetSource("source"));
				return true;
			case R.id.cpurl:
				clipboard.setText(myWebView.getUrl());
				Tooltip("Copied to the clipboard");
				return true;
			case R.id.psurl:
				if(clipboard.hasText()) {
					String s = clipboard.getText().toString();
					if(s.startsWith("http"))
						myWebView.loadUrl(s);
					else
						Tooltip("Doesn't look like URL");
				} else
					Tooltip("Clipboard empty");
				return true;
			case R.id.setup:
				Intent intent = new Intent("com.vera5.webread.Settings");
				startActivity(intent);
				return true;
			case R.id.exit:
				this.finish();
				return true;
			/*
			case R.id.open:
				Tooltip("Under development");
				return true;
			*/
			default:
				return super.onOptionsItemSelected(item);
		}
	}

	private void Setup(WebSettings ws) {
		ws.setJavaScriptEnabled(true);			// Nice to disable JS but ViewSource use JS
		//ws.setLoadsImagesAutomatically(true);	// setBlockNetworkImage(true)
		ws.setBuiltInZoomControls(true);
		ws.setGeolocationEnabled(false);
		ws.setUseWideViewPort(false);
		ws.setRenderPriority(RenderPriority.HIGH);
		// Fix audio play -- https://stackoverflow.com/questions/10540716/html-audio-in-android-webview
		//ws.setMediaPlaybackRequiresUserGesture(false);
		// Commented stmt above -- crash Android 2.x (unknown method)
	}

	private void setZoom(WebSettings ws) {
		int zoom = ws.getTextZoom(), defaultZoom = 115;
		ws.setTextZoom(zoom == defaultZoom ? 100 : defaultZoom);
	}

	protected void Tooltip(String s) {
		Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
	}

	private String version() {
		try {
			String ver = this.getPackageManager().getPackageInfo(this.getPackageName(), 0).versionName;
			return ver;
		} catch (PackageManager.NameNotFoundException e) {
			Log.e(TAG, "Get app version failed with "+e.getMessage());
			return "?";
		}
	}

}
