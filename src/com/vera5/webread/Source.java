// View Source
package com.vera5.webread;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

public class Source extends Activity {

  protected static final String TAG = "WebReadSource";

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.source);
		TextView view = (TextView) findViewById(R.id.srcview);
		view.setText(getIntent().getExtras().getString("src"));
 Log.d(TAG,getIntent().getExtras().getString("src"));
	}

}
