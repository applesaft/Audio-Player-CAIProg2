package studiplayer.audio;

import java.util.Map;

import studiplayer.basic.TagReader;

public class TaggedFile extends SampledFile {
	protected String album;

	public TaggedFile() {
		super();
		album = "";

	}

	// Exception thrown but handled by at the calling Method higher inthe call stack
	public TaggedFile(String path) throws NotPlayableException {
		super(path);
		readAndStoreTags();
	}

	public void readAndStoreTags() throws NotPlayableException {
		// try for any tags, when exception occurs -> catch NotPlayableException
		try {
			Map<String, Object> tagMap = TagReader.readTags(pathname);

			if (tagMap.get("title") != null) {
				title = ((String) tagMap.get("title")).trim();
			}

			if (tagMap.get("author") != null) {
				author = ((String) tagMap.get("author")).trim();
			}

			if (tagMap.get("album") != null) {
				album = ((String) tagMap.get("album")).trim();
			} else {
				album = "";
			}

			if (tagMap.get("duration") != null) {
				duration = (long) tagMap.get("duration");
			} else {
				duration = 0L;
			}
		} catch (Exception e) {
			throw new NotPlayableException(pathname, "Tags cannot be read", e);
		}
	}

	public String getAlbum() {
		return album;
	}

	public String toString() {
		String display = "";

		if (author.isEmpty() || author.equals(null)) {
			display = display + title;
		} else {
			display = display + author + " - " + title;
		}

		if (!album.equals("") && !album.equals(null)) {
			display = display + " - " + album + " - " + formatDuration();
		} else {
			if (formatDuration() != null) {
				display = display + " - " + formatDuration();
			}
		}

		return display;
	}
}
