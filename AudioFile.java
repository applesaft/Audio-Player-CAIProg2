package studiplayer.audio;

import java.io.File;

public abstract class AudioFile {

	protected String pathname, filename, author, title;

	private boolean isWindows() {
		return System.getProperty("os.name").toLowerCase().indexOf("win") >= 0;
	}

	public AudioFile() {
		pathname = "";
		filename = "";
		author = "";
		title = "";
	}

	public AudioFile(String path) throws NotPlayableException {
		parsePathname(path);

		File file = new File(pathname);
		if (!file.canRead()) {
			// uses Constructor without cause
			throw new NotPlayableException(pathname, "File is not readable");
		}

		parseFilename(filename);

	}

	public void parsePathname(String path) {

		pathname = "";

		if (path == null || path == "") {
			pathname = "";
			filename = "";
		}

		char separator;
		if (!isWindows()) {
			separator = '/';

		} else {
			separator = '\\';

		}

		path = path.trim();
		int i = 0;

		String restOfPath = "";
		int pathLength;

		if (path.contains("/") || path.contains("\\")) {

			if (path.lastIndexOf("/") > path.lastIndexOf("\\")) {
				pathLength = path.lastIndexOf("/") + 1;
				restOfPath = path.substring(path.lastIndexOf("/") + 1);
			} else {
				pathLength = path.lastIndexOf("\\") + 1;
				restOfPath = path.substring(path.lastIndexOf("\\") + 1);
			}

			boolean tracker = false;
			while (i < pathLength) {
				char current = path.charAt(i);

				if (current == ' ') {
					i++;
					continue;
				}

				if (current == '/' || current == '\\') {
					if (tracker == false) {
						tracker = true;
						pathname = pathname + separator;

						i++;
						continue;
					} else {
						i++;
						continue;
					}

				} else {
					tracker = false;
					pathname = pathname + current;
					i++;
					continue;
				}

			}

			pathname = pathname + restOfPath;

			if (pathname.contains(":") && !isWindows()) {
				String driveLetter = pathname.substring(0, 1);
				pathname = "/" + driveLetter + pathname.substring(2);

			}

			if (pathname.startsWith("/") || pathname.startsWith("\\")) {
				String tempPath = pathname.substring(1);
				int temp_separator = tempPath.indexOf(separator);

				if (temp_separator == 1 && isWindows()) {
					String driveLetter = pathname.substring(1, 2);
					pathname = driveLetter + ":" + pathname.substring(3);
				}
			}

			int last_separator = pathname.lastIndexOf(separator);
			pathname = pathname.trim();
			filename = pathname.substring(last_separator + 1).trim();

		} else {
			pathname = path.trim();
			filename = pathname;
		}

	}

	public void parseFilename(String filename) {
		author = "";
		title = "";

		if (filename.contains(" - ")) {
			if (filename.contains(".")) {

				filename.indexOf(" - ");
				author = filename.substring(0, filename.indexOf(" - ")).trim();
				title = filename.substring(filename.indexOf(" - ") + 3, filename.lastIndexOf(".")).trim();

			}

		} else if (filename.contains(".")) {
			author = "";
			title = filename.substring(0, filename.lastIndexOf(".")).trim();

		} else {
			author = "";
			title = filename.trim();

		}

	}

	public String getPathname() {
		return pathname;
	}

	public String getFilename() {
		return filename;
	}

	public String getAuthor() {
		return author;
	}

	public String getTitle() {
		return title;
	}

	public String toString() {
		if (author.isEmpty() || author.equals(null)) {
			return title;
		} else {
			return author + " - " + title;
		}

	}

	public abstract void play() throws NotPlayableException;

	public abstract void togglePause();

	public abstract void stop();

	public abstract String formatDuration();

	public abstract String formatPosition();
}
