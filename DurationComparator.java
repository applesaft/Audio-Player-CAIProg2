package studiplayer.audio;

import java.util.Comparator;

public class DurationComparator implements Comparator<AudioFile> {
	long duration1, duration2;

	@Override
	public int compare(AudioFile o1, AudioFile o2) {
		// null check of object first
		if (o1 == null || o2 == null) {
			throw new RuntimeException();
		}

		// check if objects are specifically of type SampledFile, then we cast the
		// AudioFile as SampledFile
		if ((o1 instanceof SampledFile)) {
			duration1 = ((SampledFile) o1).getDuration();
		} else {
			duration1 = 0; // facilitates sorting as these would be on top
		}

		if ((o2 instanceof SampledFile)) {
			duration2 = ((SampledFile) o2).getDuration();
		} else {
			duration2 = 0;
		}

		if (duration1 < duration2) {
			return -1;
		} else if (duration1 > duration2) {
			return 1;
		} else {
			return 0;
		}
	}
}
