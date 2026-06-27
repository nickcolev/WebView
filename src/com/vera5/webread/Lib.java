// Library (common functions)
package com.vera5.webread;

import android.util.Log;
import android.webkit.WebView;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.MalformedURLException;
import java.net.Socket;
import java.net.URL;

public class Lib {

	protected String errData (String msg) {
		return "<html><head><title>Error</title></head><body><p>"+msg+"</p></body></html>";
	}

	protected String getData (String surl) {
		String data = "";
		try {
			URL url = new URL(surl);
			BufferedReader in = new BufferedReader(new InputStreamReader(url.openStream()),8196);
			String s;
			while ((s = in.readLine()) != null) data += s;
			in.close();
		} catch (MalformedURLException me) {
			return errData("gd1: "+me.getMessage());
		} catch (IOException e) {
			return errData("gd2: "+e.getMessage());
		}
		return data;
	}

	protected static void getPage(final String url, final WebView wv) {
		Runnable r = new Runnable() {
			public void run() {
				Socket s = null;
				String header = "", content = "";
				try {
					URL u = new URL(url);
					int port = u.getPort();
					if (port == -1) port = 80;
Log.d("***", "getPage: "+url+"\n"+u.getHost()+":"+port+" "+u.getPath());
					s = new Socket(u.getHost(), port);
					BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()),8192);
					PrintWriter out = new PrintWriter(s.getOutputStream(), true);
					out.println("GET "+u.getPath()+" HTTP/1.1\r\nHost: "+u.getHost()+"\r\n");
					String row;
					// Headers
					while((row = br.readLine()) != null) {
						header += row + "\n";
						if (row.trim().length() == 0) {
							Log.d("***", "***End-of-Header***");
							break;
						}
					}
					// Contents
					while((row = br.readLine()) != null) {
						content += row + "\n";
					}
Log.d("***", "Header----------------------------------\n"+header);
Log.d("***", "Contents -------------------------------\n"+content);
						out.close();
						br.close();
						wv.loadData(content,"text/html",null);
				} catch (Exception e) {
					Log.e("***", e.getMessage());
					//response = e.getMessage();
				} finally {
					try {
						s.close();
					} catch (IOException e) { }
				}
			}
		};
		new Thread(r).start();
	}

	class cUrl {
		String host;
		String uri;
		int port = 80;
	}

}
