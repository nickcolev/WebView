package com.vera5.webread;

import android.os.AsyncTask;
import android.util.Log;
import android.webkit.WebView;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.lang.Object;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;

public class HttpClient extends AsyncTask<String, Void, String> {

  private static final String TAG = "WebReadAT";
  private WebView wv;

	@Override
    protected String doInBackground(String... urls) {
        // params comes from the execute() call: params[0] is the url.
        try {
            String htm = downloadUrl(urls[0]);
            return htm;
        } catch (IOException e) {
            Log.e(TAG, e.getMessage());		// Unable to retrieve web page
        }
        return null;
    }

    protected void onProgressUpdate(Integer... progress) {
         //setProgressPercent(progress[0]);
     }

	@Override
    protected void onPostExecute(String result) {
       // Display the result
Log.d("***", "result:\n"+result);
		wv.loadData(result,"text/html",null);
    }

    private String downloadUrl(String myurl) throws IOException {
        InputStream is = null;
        //OutputStream os = null;
        // Only display the first 500 characters of the retrieved web page content
        int len = 500;
        HttpsURLConnection conn = null;
        try {
            URL url = new URL(myurl);
			conn = (HttpsURLConnection) url.openConnection();
			if(myurl.startsWith("https")) {
				conn.setHostnameVerifier(new HostnameVerifier() {
					@Override
					public boolean verify(String hostname, SSLSession session) {
						/** if it necessarry get url verfication */
						//return HttpsURLConnection.getDefaultHostnameVerifier().verify("your_domain.com", session);
						return true;
					}
				});
			}
            conn.setReadTimeout(10000 /* milliseconds */);
            conn.setConnectTimeout(15000 /* milliseconds */);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept-Encoding", "gzip,deflate");
Log.d("***", "accept: "+conn.getRequestProperty("Accept-Encoding"));
            conn.setDoInput(true);
            //conn.setDoOutput(true);
            // Starts the query
            conn.connect();
            int response = conn.getResponseCode();
Log.d(TAG, "The response is: " + response);
            is = conn.getInputStream();
            return readContent(is);		// Convert the InputStream into a string
        } finally {
            //if (is != null) is.close();
            if (conn != null) conn.disconnect();
        }
    }

    // Reads an InputStream and converts it to a String
    public String readContent(InputStream is) throws IOException, UnsupportedEncodingException {
		ByteArrayOutputStream os = new ByteArrayOutputStream();
        //Reader reader = null;
        //reader = new InputStreamReader(stream, "UTF-8");        
        byte[] buffer = new byte[4096];
        int cnt = 0;
        while ((cnt = is.read(buffer)) != -1)
			os.write(buffer,0,cnt);
        return os.toString();
    }

	protected void setView(WebView view) {
		this.wv = view;
	}

}
