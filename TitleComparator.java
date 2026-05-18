package studiplayer.audio;

import java.util.Comparator;

public class TitleComparator implements Comparator<AudioFile> {

	@Override
	public int compare(AudioFile o1, AudioFile o2) {
		// Null check
		if (o1 == null || o2 == null || o1.getTitle() == null || o2.getTitle() == null) {
			throw new RuntimeException();
		}

		int minLength = Math.min(o1.getTitle().length(), o2.getTitle().length());
		// Checking each Character
		for (int i = 0; i < minLength; i++) {
			char c1 = o1.getTitle().charAt(i);
			char c2 = o2.getTitle().charAt(i);
			if (c1 != c2) {
				if (c1 < c2) { // [c1 < c2] - -ve int, [c1 > c2] - +ve int
					return -1;
				} else {
					return 1;
				}
			}

		}
		// If all characters are equal, compare lengths and return right int
		if (o1.getTitle().length() < o2.getTitle().length()) {
			return -1;
		} else {
			if (o1.getTitle().length() > o2.getTitle().length()) {
				return 1;
			} else {
				return 0;
			}
		}
	}

}
