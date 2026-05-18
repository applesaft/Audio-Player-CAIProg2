package studiplayer.audio;

import java.io.File;

public class AudioFileFactory {

	public static AudioFile createAudioFile(String path) throws NotPlayableException {

		if (!path.contains(".")) {
			// Change from Runtime to NotPlayableException
			throw new NotPlayableException(path, "No file extension found for AudioFile: " + path);
		} else {

			String extension = path.substring(path.lastIndexOf(".") + 1).trim().toLowerCase();

			// Order of checks should be 'Valid suffix' -> 'readable', validation is done
			// Checks for unknown extension and throws the NotPlayableException here as they
			// are recognised
			if (!extension.equals("ogg") && !extension.equals("mp3") && !extension.equals("wav")) {
				throw new NotPlayableException(path, "Unknown suffix for AudioFile \"" + path + "\"");

			} else {

				File file = new File(path);
				if (!file.canRead()) {
					// Change from Runtime to NotPlayableException
					throw new NotPlayableException(path, "Cannot read file: " + path);

				} else {

					// Validated, thus proceed to create objects
					if (extension.equals("ogg") || extension.equals("mp3")) {
						return new TaggedFile(path);

					} else if (extension.equals("wav")) {
						return new WavFile(path);

					} else {
						return null; // Should never reach here due to prior validation
					}
				}

			}

		}

	}
}
