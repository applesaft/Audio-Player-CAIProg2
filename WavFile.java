package studiplayer.audio;

import studiplayer.basic.WavParamReader;

public class WavFile extends SampledFile {

	public WavFile() {
		super();
	}

	// Exception thrown but handled by at the calling Method higher inthe call stack
	public WavFile(String path) throws NotPlayableException {
		super(path);
		readAndSetDurationFromFile();
	}

	public void readAndSetDurationFromFile() throws NotPlayableException {
		try {
			WavParamReader.readParams(pathname);
		} catch (Exception e) {
			throw new NotPlayableException(pathname, "Parameters cannot be read", e);
		}

		long numberOfFrames = WavParamReader.getNumberOfFrames();
		float frameRate = WavParamReader.getFrameRate();
		duration = computeDuration(numberOfFrames, frameRate);

	}

	public static long computeDuration(long numberOfFrames, float frameRate) {
		return (long) ((numberOfFrames / frameRate) * 1000000);
	}

	public String toString() {
		String display = "";

		if (author.isEmpty() || author.equals(null)) {
			display = display + title;
		} else {
			display = display + author + " - " + title;
		}

		if (formatDuration() != null) {
			display = display + " - " + formatDuration();
		}

		return display;

	}

}
