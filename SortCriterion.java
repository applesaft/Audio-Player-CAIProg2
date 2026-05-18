package studiplayer.audio;

public enum SortCriterion {
	DEFAULT, AUTHOR, TITLE, ALBUM, DURATION;

	private static final String[] criteria = { "Default", "Author", "Title", "Album", "Duration" };

	public static SortCriterion getSortCriterion(String criteriaText) {
		for (int i = 0; i < criteria.length; i++) {
			if (criteria[i].equals(criteriaText)) {
				return SortCriterion.values()[i];
			}
		}
		// Return default if no match found
		return SortCriterion.DEFAULT;
	}

	@Override
	public String toString() {
		return criteria[ordinal()]; // Use ordinal to get the correct label
	}
}
