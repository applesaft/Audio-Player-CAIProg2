package studiplayer.audio;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

public class PlayList implements Iterable<AudioFile> {

	private LinkedList<AudioFile> audioList;
	private String search;
	private SortCriterion sortCriterion;
	private ControllablePlayListIterator iterator;

	public PlayList() {
		audioList = new LinkedList<AudioFile>();
		sortCriterion = SortCriterion.DEFAULT;
		search = "";
		iterator = new ControllablePlayListIterator(audioList);
	}

	public PlayList(String m3uPathname) {
		audioList = new LinkedList<AudioFile>();
		sortCriterion = SortCriterion.DEFAULT;
		search = "";

		// Check if M3U file Exists before calling loadFromM3U
		File file = new File(m3uPathname);
		if (!(file.exists() || file.canRead())) {
			throw new RuntimeException();
		} else {
			loadFromM3U(m3uPathname);
		}
		iterator = new ControllablePlayListIterator(audioList, search, sortCriterion);
	}

	public void add(AudioFile file) {
		audioList.add(file);

		// first constructor is which initialises current index as -1,
		// when a playlist is just created however, index should be at 0 (Tests)
		// Also, otherwise, no need to re initialise the index
		if (audioList.size() == 1) {
			iterator = new ControllablePlayListIterator(audioList); // Reinitialize iterator
			iterator.next();
		}

	}

	public void remove(AudioFile file) {
		audioList.remove(file);

	}

	public int size() {
		return audioList.size();
	}

	public AudioFile currentAudioFile() {
		return iterator.currentAudioFile();
	}

	public void nextSong() {
		iterator.next();
	}

	public void loadFromM3U(String pathname) {
		if (audioList != null) {
			audioList.clear();
		}

		Scanner scanner = null;

		try {
			scanner = new Scanner(new File(pathname));
			while (scanner.hasNextLine()) {
				String line = scanner.nextLine().trim();

				// Performing checks as before
				if (line.isEmpty() || line.charAt(0) == '#') {
					continue;
				}

				int i = 0;
				boolean track = false;
				while (i < line.length()) {
					if (line.charAt(i) != ' ') {
						track = true;
					}
					i++;
				}

				if (!track) {
					continue;
				} else {
					File file = new File(line);
					if (file.exists() && file.canRead()) {
						try {
							// Create file if it exists
							AudioFile audioFile = AudioFileFactory.createAudioFile(line);
							audioList.add(audioFile);
						} catch (NotPlayableException e) {
							// Print the stack trace of the exception and not throw, then continue
							e.printStackTrace();
							continue;
						}

					} else {
						// Throw and catch the Exception immediately, to continue with next files
						try {
							throw new IOException();
						} catch (IOException e) {
							e.printStackTrace();
							continue;
						}
					}
				}
			}
		} catch (FileNotFoundException e1) {
			e1.printStackTrace();
		} finally {
			if (scanner != null) {
				scanner.close();
			}
		}
		// create an iterator from playlist created
		iterator = new ControllablePlayListIterator(audioList, search, sortCriterion);
	}

	public void saveAsM3U(String pathname) {
		FileWriter writer = null;
		String sep = System.getProperty("line.separator");

		try {
			writer = new FileWriter(pathname);

			for (int i = 0; i < audioList.size(); i++) {
				String line = audioList.get(i).getPathname();
				writer.write(line + sep);
			}

		} catch (IOException e) {
			throw new RuntimeException("Unable to write file " + pathname + "!");
		} finally {
			try {
				System.out.println("File " + pathname + " written!");
				writer.close();
			} catch (Exception e) {
				// ignore exception
			}
		}
	}

	public void jumpToAudioFile(AudioFile audioFile) {
		if (iterator != null) {
			iterator.jumpToAudioFile(audioFile);
		}
	}

	public List<AudioFile> getList() {
		return audioList;
	}

	@Override
	public Iterator<AudioFile> iterator() {
		return new ControllablePlayListIterator(audioList, search, sortCriterion);
	}

	public SortCriterion getSortCriterion() {
		return sortCriterion;

	}

	public void setSortCriterion(SortCriterion sort) {

		sortCriterion = sort;
		iterator = new ControllablePlayListIterator(audioList, search, sortCriterion);

	}

	public String getSearch() {
		return search;
	}

	public void setSearch(String value) {
		
		if (value != null) {
			search = value;
		} else {
			search = "";
		}

		iterator = new ControllablePlayListIterator(audioList, search, sortCriterion);
		

	}

	// used for display in the cert test
	@Override
	public String toString() {
		
		String display = "";
		display = display + "[";
		for (AudioFile audioFile : audioList) {
			display = display + audioFile.toString() + ", ";
		}
		// Remove last comma
		if (display.length() > 1) {
			display = display.substring(0, display.length() - 2);
		}
		display = display + "]";
		return display;
	}
}
