package studiplayer.audio;

import java.util.Comparator;

public class AlbumComparator implements Comparator<AudioFile> {

	@Override
	public int compare(AudioFile o1, AudioFile o2) {
		String album1, album2;

		// null check object first
		if (o1 == null || o2 == null) {
			throw new RuntimeException();
		}

		// Special case of comparing Wav and Tagged file (PlayListTest)
		if (o1 instanceof WavFile) {
			if (o2 instanceof WavFile) {
				return 0; // Both are WavFile, treat as equal
			}
			return -1; // WavFile come before any other type
		} else if (o2 instanceof WavFile) {
			return 1; // o2 is WavFile, it comes after o1
		}

		// Normal Comparison
		if ((o1 instanceof TaggedFile)) {
			album1 = ((TaggedFile) o1).getAlbum();
		} else {
			album1 = ""; // facilitates sorting as missing Albums would be on top

		}

		if ((o2 instanceof TaggedFile)) {
			album2 = ((TaggedFile) o2).getAlbum();
		} else {
			album2 = "";
		}

		int minLength = Math.min(album1.length(), album2.length());
		// Checking each Character
		for (int i = 0; i < minLength; i++) {
			char c1 = album1.charAt(i);
			char c2 = album2.charAt(i);
			if (c1 != c2) { // [c1 < c2] - -ve int, [c1 > c2] - +ve int
				if (c1 < c2) {
					return -1;
				} else {
					return 1;
				}

			}

		}
		// If all characters are equal, compare lengths and return right int
		if (album1.length() < album2.length()) {
			return -1;
		} else {
			if (album1.length() > album2.length()) {
				return 1;
			} else {
				return 0;

			}
		}

	}
}
