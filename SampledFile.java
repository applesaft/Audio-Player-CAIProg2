package studiplayer.audio;

import studiplayer.basic.BasicPlayer;

public abstract class SampledFile extends AudioFile {

	protected long duration;
	BasicPlayer player = new BasicPlayer();

	public SampledFile() {
		super();
		duration = 0L;
	}

	// Exception thrown but handled by at the calling Method higher inthe call stack
	public SampledFile(String path) throws NotPlayableException {
		super(path);
	}

	public void play() throws NotPlayableException {
		try {
			BasicPlayer.play(pathname);
		} catch (Exception e) { // Catches the Exception e, then passes it as the throwable
			throw new NotPlayableException(pathname, e);
		}
	}

	public void togglePause() {
		BasicPlayer.togglePause();
	}

	public void stop() {
		BasicPlayer.stop();
	}

	public String formatDuration() {

		return timeFormatter(duration);
	}

	public String formatPosition() {

		return timeFormatter(BasicPlayer.getPosition());
	}

	public static String timeFormatter(long timeInMicroSeconds) {

		if (timeInMicroSeconds < 0) {
			throw new RuntimeException("Invalid Value for Time");
		}

		long min = ((timeInMicroSeconds / 1000000) / 60);
		long sec = ((timeInMicroSeconds / 1000000) % 60);

		if (min >= 100) {
			throw new RuntimeException("Invalid Value: Time does not respect mm:ss format");
		}

		return String.format("%02d:%02d", min, sec);

	}

	public long getDuration() {
		return duration;
	}
}
