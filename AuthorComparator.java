package studiplayer.audio;

import java.util.Comparator;

public class AuthorComparator implements Comparator<AudioFile> {

	@Override
	public int compare(AudioFile o1, AudioFile o2) {
		// Null check
		if (o1 == null || o2 == null || o1.getAuthor() == null || o2.getAuthor() == null) {
			throw new RuntimeException(); // Exception comparator does not permit null arguments comparisons
		}

		int minLength = Math.min(o1.getAuthor().length(), o2.getAuthor().length());
		// Checking each Character
		for (int i = 0; i < minLength; i++) {
			char c1 = o1.getAuthor().charAt(i);
			char c2 = o2.getAuthor().charAt(i);
			if (c1 != c2) {
				if (c1 < c2) { // [c1 < c2] - -ve int, [c1 > c2] - +ve int
					return -1;
				} else {
					return 1;
				}
			}

		}

		// If all characters are equal, compare lengths and return right int
		if (o1.getAuthor().length() < o2.getAuthor().length()) {
			return -1;
		} else {
			if (o1.getAuthor().length() > o2.getAuthor().length()) {
				return 1;
			} else {
				return 0;
			}
		}

	}

}
