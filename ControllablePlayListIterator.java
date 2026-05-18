package studiplayer.audio;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

// Iterator Interface is Generic interface, so specify type
public class ControllablePlayListIterator implements Iterator<AudioFile> {

	private List<AudioFile> files;
	private int currentIndex; // index of the current song

	// Constructor
	public ControllablePlayListIterator(List<AudioFile> files) {

		if (files != null) {
			this.files = files;
		} else {
			this.files = new LinkedList<>();
		}
		currentIndex = -1;

	}

	// Constructor with search and sortCriterion
	public ControllablePlayListIterator(List<AudioFile> list, String search, SortCriterion sort) {
		List<AudioFile> searchedList = new LinkedList<>();
		search = search.toLowerCase();

		// First apply the search filter
		if (list != null) {
			if (search == null || search.isEmpty()) {
				// If there is no search, all of the list proceeds to Sort part
				searchedList = list;
			} else {
				// Apply the search filter individually for files
				for (AudioFile file : list) {
					
					if ((file.getAuthor().toLowerCase()).contains(search)
							|| (file.getTitle().toLowerCase()).contains(search)) {
						
						searchedList.add(file);
					} else {
						if (file instanceof SampledFile) {
							SampledFile f = (SampledFile) file;
							if (String.valueOf(f.getDuration()).contains(search)) {
								searchedList.add(file);
							}
						}

						if (file instanceof TaggedFile) {
							TaggedFile f = (TaggedFile) file;
							if (String.valueOf(f.getAlbum().toLowerCase()).contains(search)) {
								searchedList.add(file);
							}
						}
					}
				}
			}
		}

		// Search completed -> Sort the list based on criterion and using Comparators
		List<AudioFile> sortedList = new LinkedList<>(searchedList);
		for (int i = 0; i < sortedList.size(); i++) {
			for (int j = i + 1; j < sortedList.size(); j++) {
				AudioFile file1 = sortedList.get(i);
				AudioFile file2 = sortedList.get(j);
				if (sort == SortCriterion.AUTHOR) {
					if (new AuthorComparator().compare(file1, file2) > 0) {
						sortedList.set(i, file2);
						sortedList.set(j, file1);
					}
				}

				if (sort == SortCriterion.TITLE) {
					if (new TitleComparator().compare(file1, file2) > 0) {
						sortedList.set(i, file2);
						sortedList.set(j, file1);
					}
				}

				if (sort == SortCriterion.ALBUM) {
					if (new AlbumComparator().compare(file1, file2) > 0) {
						sortedList.set(i, file2);
						sortedList.set(j, file1);
					}
				}

				if (sort == SortCriterion.DURATION) {
					if (new DurationComparator().compare(file1, file2) > 0) {
						sortedList.set(i, file2);
						sortedList.set(j, file1);
					}
				}
				// no need to do anything for default
			}
		}
		// Local linked list assigned back to attribute
		files = sortedList;
		currentIndex = -1; // Start before the first element
	}

	@Override
	public boolean hasNext() {
		// documentation: return true if iteration has more elements
		return currentIndex + 1 < files.size();
	}

	@Override
	public AudioFile next() {
		// documentation: return the next element in the iteration
		if (files.isEmpty()) {
			currentIndex = -1; // invalid index
			return null; // Return null for an empty playlist
		}
		if (!hasNext()) {
			currentIndex = 0; // Restart at the beginning of the list
		} else {
			currentIndex++;
		}
		return files.get(currentIndex);
	}

	public AudioFile jumpToAudioFile(AudioFile file) {
		int i = files.indexOf(file);
		if (i != -1) {
			currentIndex = i;
			return files.get(i);
		} else {
			return null; // File not found
		}
	}

	public AudioFile currentAudioFile() {
		// For a special case in one of the tests, where current is called from a list
		// directly
		if (currentIndex == -1 && (files.size() > 0)) {
			currentIndex++;
		}

		if (currentIndex < 0 || currentIndex >= files.size()) {
			return null; // Return null if no valid current song
		} else {
			return files.get(currentIndex);
		}
	}

	// Main method to test the iterator was checked but deleted for submission

}
