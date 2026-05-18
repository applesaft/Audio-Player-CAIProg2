# Audio Player

A desktop audio player built in Java with a JavaFX user interface. Supports WAV, MP3, and OGG files, M3U playlists, multi-criteria sorting, and search filtering.

This project was developed as part of the *Programming 2* course (CAI_Prog2) in the Bachelor of Computer Science and Artificial Intelligence at Technische Hochschule Ingolstadt.

---

## Features

- Playback controls: **play**, **pause**, **stop**, and **next track**
- Live elapsed-time display, updated in real time on a dedicated timer thread
- Load playlists from `.m3u` files, or pick a custom playlist via a file chooser
- Supported audio formats: **WAV** (`.wav`), **MP3** (`.mp3`), **Ogg Vorbis** (`.ogg`)
- Sort the playlist by **Title**, **Author**, **Album**, **Duration**, or default order
- Real-time search/filter across track metadata
- Tabular song view with author, title, album, and duration columns

---

## Architecture

The codebase is organised into two packages, separating domain logic from the user interface.

### `studiplayer.audio` — Domain model

| Class | Role |
|---|---|
| `AudioFile` | Abstract base for all playable files. Defines the playback contract (`play`, `togglePause`, `stop`) and metadata parsing from pathnames. |
| `SampledFile` | Intermediate abstract class for sample-based audio. Holds duration and delegates playback to the `BasicPlayer` library. |
| `WavFile` | Concrete implementation for `.wav` files. Reads duration via `WavParamReader`. |
| `TaggedFile` | Concrete implementation for tagged formats (MP3, OGG). Extracts author/title/album/duration metadata via `TagReader`. |
| `AudioFileFactory` | Factory that inspects the file extension and returns the appropriate `AudioFile` subclass, or throws `NotPlayableException`. |
| `PlayList` | Iterable container of audio files. Loads from M3U, applies sort criteria, and exposes filtered iteration. |
| `ControllablePlayListIterator` | Custom `Iterator<AudioFile>` supporting forward and backward navigation through the playlist. |
| `SortCriterion` | Enum of available sort criteria (`DEFAULT`, `AUTHOR`, `TITLE`, `ALBUM`, `DURATION`). |
| `*Comparator.java` | One `Comparator<AudioFile>` per sortable field (`AuthorComparator`, `TitleComparator`, `AlbumComparator`, `DurationComparator`). |
| `NotPlayableException` | Custom checked exception carrying the offending pathname and underlying cause. |

### `studiplayer.ui` — JavaFX interface

| Class | Role |
|---|---|
| `Player` | Main `Application`. Builds the JavaFX scene graph, wires up button handlers, and owns the player and timer threads. |
| `SongTable` | `TableView<Song>` subclass that binds playlist data to the visual table and handles row selection. |
| `Song` | View-model row object holding the data shown for one track in the table. |

### Concurrency

Two worker threads, defined as inner classes inside `Player`:

- **`PlayerThread`** — drives playback of the current track without blocking the JavaFX application thread.
- **`TimerThread`** — periodically refreshes the elapsed-time label on the UI.

UI updates from worker threads are dispatched back to the JavaFX thread via `Platform.runLater(...)`.

## Project layout

```
studiplayer/
├── audio/
│   ├── AudioFile.java
│   ├── AudioFileFactory.java
│   ├── SampledFile.java
│   ├── WavFile.java
│   ├── TaggedFile.java
│   ├── PlayList.java
│   ├── ControllablePlayListIterator.java
│   ├── SortCriterion.java
│   ├── AlbumComparator.java
│   ├── AuthorComparator.java
│   ├── DurationComparator.java
│   ├── TitleComparator.java
│   └── NotPlayableException.java
└── ui/
    ├── Player.java        (main entry point)
    ├── SongTable.java
    └── Song.java
```
