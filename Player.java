package studiplayer.ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import studiplayer.audio.AudioFile;
import studiplayer.audio.NotPlayableException;
import studiplayer.audio.PlayList;
import studiplayer.audio.SortCriterion;
import javafx.stage.FileChooser;
import javafx.scene.control.TextField;
import java.io.File;
import java.net.URL;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Player extends Application {

	public static final String DEFAULT_PLAYLIST = "playlists/DefaultPlayList.m3u";
	private static final String PLAYLIST_DIRECTORY = "", INITIAL_PLAY_TIME_LABEL = "00:00", NO_CURRENT_SONG = " - ";

	private PlayList playList;
	private boolean useCertPlayList, playButtonState, pauseButtonState, stopButtonState, nextButtonState, isPlaying;
	private Button playButton, pauseButton, stopButton, nextButton, filterButton;
	private Label playListLabel, playTimeLabel, currentSongLabel;
	private ChoiceBox<String> sortChoiceBox;
	private TextField searchTextField;
	private SongTable songTable;

	private PlayerThread playerThread;
	private TimerThread timerThread;
	private AudioFile currentSong;
	
	private static final long TIMEOUT = 30000; // file chooser timer

	// default constructor
	public Player() {
		useCertPlayList = false;
		playButtonState = false;
		pauseButtonState = true;
		stopButtonState = true;
		nextButtonState = false;
		isPlaying = false;

	}

	public static void main(String[] args) {
		launch();
	}

	@Override
	public void start(Stage stage) throws Exception {

		BorderPane mainPane = new BorderPane();
		// <-- TOP SECTION -->

		playListLabel = new Label("Playlist: ");
		currentSongLabel = new Label("Current Song: ");
		playTimeLabel = new Label("Playtime: ");

		playListLabel.setText(PLAYLIST_DIRECTORY);
		currentSongLabel.setText(NO_CURRENT_SONG);
		playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL);

		if (useCertPlayList) {
			loadPlayList("playlists/playList.cert.m3u");
		} else {
			loadPlayList(fileChooser(stage));
		}

		// Set up the grid layout
		TitledPane gridTitlePane = new TitledPane();
		GridPane grid = new GridPane();
		grid.setPadding(new Insets(5, 5, 5, 5));
		grid.setVgap(4);
		grid.setHgap(10);

		// Define column constraints for fixed sizes, for the elements to not grow
		ColumnConstraints col1 = new ColumnConstraints();
		col1.setHgrow(Priority.NEVER);
		ColumnConstraints col2 = new ColumnConstraints();
		col2.setHgrow(Priority.NEVER);
		ColumnConstraints col3 = new ColumnConstraints();
		col3.setHgrow(Priority.NEVER);

		grid.getColumnConstraints().addAll(col1, col2, col3);

		// label and text field
		grid.add(new Label("Search Text"), 0, 0);
		searchTextField = new TextField();
		searchTextField.setPrefWidth(150); // Set a fixed width
		grid.add(searchTextField, 1, 0);

		// label and ChoiceBox
		grid.add(new Label("Sort by"), 0, 1);
		sortChoiceBox = new ChoiceBox<>();

		sortChoiceBox.getItems().addAll(SortCriterion.DEFAULT.toString(), SortCriterion.AUTHOR.toString(),
				SortCriterion.TITLE.toString(), SortCriterion.ALBUM.toString(), SortCriterion.DURATION.toString());

		sortChoiceBox.setValue(SortCriterion.DEFAULT.toString());
		sortChoiceBox.setPrefWidth(150);
		grid.add(sortChoiceBox, 1, 1);

		// display button
		filterButton = new Button("display");
		grid.add(filterButton, 2, 1);

		gridTitlePane.setText("Filter");
		gridTitlePane.setContent(grid);
		mainPane.setTop(gridTitlePane);

		// <-- CENTER SECTON -->
		songTable = new SongTable(playList);

		// Fit the columns to the width of the user's window always
		songTable.widthProperty().addListener((obs, oldWidth, newWidth) -> {
			double tableWidth = newWidth.doubleValue();
			double columnWidth = tableWidth / 4;

			for (TableColumn<?, ?> column : songTable.getColumns()) {
				column.setPrefWidth(columnWidth);
			}
		});

		// song table row selection, on click event
		songTable.setRowSelectionHandler(event -> {
			if (event.getClickCount() == 2) { // Double-click event
				Song selectedSong = songTable.getSelectionModel().getSelectedItem();
				if (selectedSong != null) {
					isPlaying = true;
					currentSong = selectedSong.getAudioFile();
					playList.jumpToAudioFile(currentSong);
					playSelectedSong(currentSong); // Play the selected song

					// Update button states
					playButtonState = true;
					pauseButtonState = false;
					stopButtonState = false;
					nextButtonState = false;
					setButtonStates();
				}
			}
		});

		// Selection change listener for song table row, during running of app

		songTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
			if (newValue != null && !newValue.equals(oldValue)) {
				currentSong = newValue.getAudioFile();
				if (playButtonState) {
					terminateThreads(false);
				}
				// Play the selected song
				playList.jumpToAudioFile(currentSong);
				playSelectedSong(currentSong);
				isPlaying = true;
				// Update button states
				playButtonState = true;
				pauseButtonState = false;
				stopButtonState = false;
				nextButtonState = false;
				setButtonStates();
			}
		});

		// Change the size of the center part based on the apllication window size
		VBox tableWrap = new VBox();
		tableWrap.getChildren().add(songTable);
		songTable.prefWidthProperty().bind(tableWrap.widthProperty());

		mainPane.setCenter(tableWrap);

		// <-- BOTTOM PART -->

		// bottomBox will have 2 parts, info and button both should be wrapped (vbox)
		VBox bottomBox = new VBox(20);

		// Use grid for the info part
		GridPane gridInfo = new GridPane();
		gridInfo.setPadding(new Insets(5, 5, 5, 5));
		gridInfo.setHgap(10);
		gridInfo.setVgap(5);

		// Add the labels and information to the GridPane
		gridInfo.add(new Label("Playlist:"), 0, 0);
		gridInfo.add(playListLabel, 1, 0);
		gridInfo.add(new Label("Current Song:"), 0, 1);
		gridInfo.add(currentSongLabel, 1, 1);
		gridInfo.add(new Label("Playtime:"), 0, 2);
		gridInfo.add(playTimeLabel, 1, 2);

		// Buttons
		HBox buttons = new HBox();
		buttons.setAlignment(Pos.CENTER);

		// Create buttons
		playButton = createButton("play.jpg");
		pauseButton = createButton("pause.jpg");
		stopButton = createButton("stop.jpg");
		nextButton = createButton("next.jpg");
		buttons.getChildren().addAll(playButton, pauseButton, stopButton, nextButton);
		setButtonStates();

		// put both parts in the bottomBox hbox
		bottomBox.setAlignment(Pos.CENTER);
		bottomBox.getChildren().addAll(gridInfo, buttons);

		// Set the bottom part of the root
		mainPane.setBottom(bottomBox);

		// Set the scene and show the primary stage
		Scene scene = new Scene(mainPane, 600, 400);
		stage.setTitle("APA Player");
		stage.setScene(scene);
		stage.show();

		filterButton.setOnAction(e -> {
			String searchText = searchTextField.getText();
			Object val = sortChoiceBox.getValue();
			Platform.runLater(() -> {
				SortCriterion sc = SortCriterion.getSortCriterion(val.toString());

				playList.setSearch(searchText);
				songTable.refresh();
				playList.setSortCriterion(sc);
			});

			songTable.refreshSongs();
		});

		eventHandler();

		stage.setOnCloseRequest(event -> {
			terminateThreads(false);
			System.exit(0);
		});
	}

	public void setUseCertPlayList(boolean value) {
		this.useCertPlayList = value;
	}

	public void setPlayList(String pathname) {
		loadPlayList(pathname);
	}

	public void loadPlayList(String pathname) {

		if (pathname == null || pathname.isEmpty()) {
			pathname = DEFAULT_PLAYLIST;
		}
		final String fPath = pathname;
		playList = new PlayList(fPath);
		Platform.runLater(() -> {
			playListLabel.setText(fPath);
		});
	}
	    

	    // Helper function
	    private String fileChooser(Stage stage) {
	        FileChooser fileChooser = new FileChooser();
	        fileChooser.setTitle("Select a Playlist");

	        // Starting the default directory when searching from Desktop
	        File desktopDirectory = new File(System.getProperty("user.home"), "Desktop");
	        if (desktopDirectory.exists()) {
	            fileChooser.setInitialDirectory(desktopDirectory);
	        }

	        // Add file extension filters to reduce error
	        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("M3U Files (*.m3u)", "*.m3u"));

	        // Timer to check for inactivity
	        Timer timer = new Timer();
	        timer.schedule(new TimerTask() {
	            @Override
	            public void run() {
	                Platform.runLater(() -> {
	                    System.out.println("No activity detected. Terminating program.");
	        			System.exit(0);
	                });
	            }
	        }, TIMEOUT);

	        // Show the open dialog and return the selected file
	        File selectedFile = fileChooser.showOpenDialog(stage);
	        timer.cancel(); // Cancel the timer if the user interacts with the file chooser

	        if (selectedFile != null) {
	            return selectedFile.getAbsolutePath();
	        } else {
	            // If the user clicks on cancel, it returns the DEFAULT_PLAYLIST
	            return DEFAULT_PLAYLIST;
	        }
	    }
	



	private Button createButton(String iconfile) {
		Button button = null;
		try {
			URL url = getClass().getResource("/icons/" + iconfile);
			Image icon = new Image(url.toString());
			ImageView imageView = new ImageView(icon);
			imageView.setFitHeight(20);
			imageView.setFitWidth(20);
			button = new Button("", imageView);
			button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
			button.setStyle("-fx-background-color: #fff;");
		} catch (Exception e) {
			System.out.println("Image " + "icons/" + iconfile + " not found!");
			System.exit(-1);
		}
		return button;
	}

	// Start threads - both
	private void startThreads(boolean onlyTimer) {
		// if not just timer, we create both the playerThread(enters loop) and
		// timerThread
		if (!onlyTimer && playerThread == null) {
			playerThread = new PlayerThread();
			playerThread.start();
		}
		timerThread = new TimerThread();
		timerThread.start();
	}

	// terminate threads - same explanation based on only Timer
	private void terminateThreads(boolean onlyTimer) {
		if (!onlyTimer && playerThread != null) {
			playerThread.terminate();
			playerThread = null;

		}
		if (timerThread != null) {
			timerThread.terminate();
			timerThread = null;

		}
	}

	// Method to play the selected song from selected rows after jumpToAudioFile
	private void playSelectedSong(AudioFile audioFile) {
		if (audioFile != null) {
			if (currentSong != null) {
				startThreads(false);
				updateSongInfo(currentSong);
			}
		}
	}

	// BUTTONS
	private void eventHandler() {

		playButton.setOnAction(e -> {

			startThreads(false); // Start player and timer threads
			isPlaying = true; // helper attribute to update the playbackTime after STOP
			AudioFile af = playList.currentAudioFile();
			updateSongInfo(af);

			// Update button states
			playButtonState = true;
			pauseButtonState = false;
			stopButtonState = false;
			nextButtonState = false;
			setButtonStates();
		});

		pauseButton.setOnAction(e -> {
			if (playButtonState) {
				playButtonState = true;
				pauseButtonState = false;
				if (currentSong != null) {
					currentSong.togglePause(); // toggle seems to be the easier way to implement it
				}
			} else {
				if (currentSong != null) {
					currentSong.togglePause();
				}
				playButtonState = true;
				pauseButtonState = false;
			}
			setButtonStates();

		});

		stopButton.setOnAction(e -> {
			Platform.runLater(() -> {
				terminateThreads(false);
				isPlaying = false; // Affects updatePlayTime and forces it to become 00:00
				playButtonState = false;
				pauseButtonState = true;
				stopButtonState = true;
				nextButtonState = false;

				currentSongLabel.setText(NO_CURRENT_SONG);
				setButtonStates();
			});
		});

		nextButton.setOnAction(e -> {
			terminateThreads(false); // Stop current song's threads
			playList.nextSong(); // Move to next song
			currentSong = playList.currentAudioFile();
			startThreads(false);
			updateSongInfo(currentSong);
			// Start the next song threads
			playButtonState = true;
			pauseButtonState = false;
			stopButtonState = false;
			nextButtonState = false;
			setButtonStates();
		});
	}

	private void setButtonStates() {
		playButton.setDisable(playButtonState);
		pauseButton.setDisable(pauseButtonState);
		stopButton.setDisable(stopButtonState);
		nextButton.setDisable(nextButtonState);
	}

	private void updatePlayTime() {

		Platform.runLater(() -> {
			// if it is playing, then update per usual, else, it means Stop was clicked
			// alternatively, relying on only stop did not update it as this method was
			// still running
			if (currentSong != null && isPlaying) {
				playTimeLabel.setText(currentSong.formatPosition());

			} else {
				playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL);
			}
		});

	}

	// Update song info on the UI
	private void updateSongInfo(AudioFile af) {
		Platform.runLater(() -> {
			if (af == null) {
				currentSongLabel.setText(NO_CURRENT_SONG);
				playTimeLabel.setText(INITIAL_PLAY_TIME_LABEL);
			} else {
				currentSongLabel.setText(af.toString());
			}
		});
	}

	// helper method for inner classes below
	private void stopMusic() {
		if (currentSong != null) {
			currentSong.stop();
		}
	}

	// INNER CLASSES FOR THREADS
	private class PlayerThread extends Thread {

		// outer while loop is needed to check if any interrupt occurs during the
		// playback of the song while the inner loop checks if the song has finished
		// playing or if an interruption has occurred.
		// here we check compare the position reached and duration to allow the next
		// song to play automatically
		private boolean stopped = false;

		@Override
		public void run() {
			while (!stopped) {
				isPlaying = true;
				try {
					if (Thread.interrupted()) {
						stopMusic();
						isPlaying = false;
						return;
					}
					if (currentSong != null) {
						currentSong.play();
					} else {
						terminate();
						timerThread.terminate();
					}
					while (!stopped) {
						if (currentSong != null) {
							if (timeStringToSeconds(currentSong
									.formatPosition()) >= (timeStringToSeconds(currentSong.formatDuration()) - 1)) {
								stopMusic();
								terminate();
								timerThread.terminate();
								stopped = true;
								
								// code to allow the player to move to next song automatically was deleted
								// because it lead to infinite loop
								break;
							}
						} else {
							terminate();
						}

						if (Thread.interrupted()) {
							stopMusic();
							timerThread.terminate();
							isPlaying = false;
							stopped = true;
							break;
						}

						// wait for the song to finish or until interrupted
						try {
							Thread.sleep(100); // Check every 100ms or so
						} catch (InterruptedException e) {
							// Suppress the interruption exception by resetting the interrupt flag, and ends
							// thread
							Thread.currentThread().interrupt();
							terminate();
							timerThread.terminate();
							break;
						}
					}

				} catch (NotPlayableException e) {
					terminate();
					timerThread.terminate();
					break;
				}
			}
		}

		public void terminate() {
			stopped = true;
			interrupt();
			stopMusic();
			playButtonState = false;
		}

		// helper method for time comparison - total time in sec
		private float timeStringToSeconds(String time) {
			String[] parts = time.split(":");
			return (Float.parseFloat(parts[0]) * 60) + Float.parseFloat(parts[1]);
		}
	}

	private class TimerThread extends Thread {

		// most terminating threads executions are already handled in PlayerThread as
		// during start or termination, they are both done simultaneously most times
		// bc paused is executed through toggle

		private boolean stopped = false;
		private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

		@Override
		public void run() {
			scheduler.scheduleAtFixedRate(() -> {
				if (stopped) {
					scheduler.shutdown();
					return;
				}

				try {
					if (currentSong != null) {
						updatePlayTime(); // Update play time
					} else {
						terminateThreads(false);
					}
				} catch (Exception e) {
					e.printStackTrace();
					terminateThreads(false);
				}
			}, 0, 500, TimeUnit.MILLISECONDS); // Schedule task every 500ms
		}

		public void terminate() {
			stopped = true;
			scheduler.shutdownNow();
			interrupt();
		}
	}

}
