// Taken from AFG MyGenerator
package com.vera5.webread;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.util.Log;
import java.lang.IllegalStateException;

public class Oscilator {

  private final Context context;
  private final int sampleRate = 48000;
  private final int sine=1, square=2, sawtooth=3;
  private int wave = sine;
  private AudioTrack track = null;
  protected boolean running = false;

  // Instance data
  private int periodSamples;
  private long sampleNumber;

	public Oscilator(Context context) {
		this.context = context;
	}

    public boolean play(float freq) {
		setTrack(getSamples(freq));
		track.play();
		running = true;
		return running;
    }

	public void stop() {
		if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING)
			try {
				track.stop();
				track.release();
				running = false;
			} catch (IllegalStateException e) {
				Log.e(Main.TAG,e.getMessage());
			}
	}

	private void setTrack(short[] buffer) {
		track = new AudioTrack(
			AudioManager.STREAM_MUSIC,
			sampleRate,
			AudioFormat.CHANNEL_OUT_MONO,
			AudioFormat.ENCODING_PCM_16BIT,
			buffer.length,
			AudioTrack.MODE_STATIC);
		track.write(buffer, 0, buffer.length);
		track.setPlaybackHeadPosition(0);
		track.setLoopPoints(0, loopEnd(buffer), -1);
	}

	private int loopEnd(short[] buffer) {
		int size = buffer.length / 2,
			end = (size / periodSamples) * periodSamples;
		if (end == 0) end = size;
		return end;
	}

	// @return Next oscillator sample
	protected double getSample() {
		double value, x = sampleNumber / (float) periodSamples;
		switch (wave) {
			default:
			case sine:
				value = Math.sin(2.0 * Math.PI * x);
				break;
			case square:
				value = sampleNumber < (periodSamples / 2) ? 1.0 : -1.0;
				break;
			case sawtooth:
				value = 2.0 * (x - Math.floor(x + 0.5));
				break;
		}
		sampleNumber = (sampleNumber + 1) % periodSamples;
		return value;
	}

	protected short[] getSamples(float frequency) {
		periodSamples = (int)(sampleRate / frequency);
		int size = buffSize(frequency);
		short[] buffer = new short[size];
		int index = 0;
		for (int i=0; i<size; i++) {
			double ds = getSample() * Short.MAX_VALUE;
			short ss = (short) Math.round(ds);
			buffer[index++] = ss;
		}
		return buffer;
	}

	private int buffSize(float freq) {
		// FIXME Logic?
		if(freq > 4) return sampleRate;
		if(freq > 2) return 2*sampleRate;
		return 4*sampleRate;
	}

}
