package com.example.gestational_diabetes;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.ui.PlayerView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class VideoPlayerActivity extends AppCompatActivity {

    private static final String TAG = "VideoPlayer";
    private PlayerView playerView;
    private ExoPlayer player;
    private ProgressBar progressBar;
    private TextView errorTextView;
    private Button playButton;
    private boolean isPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        initializeViews();
        initializePlayer();
        setupNavigationButtons();
        fetchVideoData();
    }

    private void initializeViews() {
        playerView = findViewById(R.id.player_view);
        progressBar = findViewById(R.id.progressBar);
        errorTextView = findViewById(R.id.errorTextView);
        playButton = findViewById(R.id.playButton);
    }

    private void initializePlayer() {
        try {
            player = new ExoPlayer.Builder(this).build();
            playerView.setPlayer(player);

            player.addListener(new Player.Listener() {
                @Override
                public void onPlayerError(com.google.android.exoplayer2.PlaybackException error) {
                    runOnUiThread(() -> {
                        showError("Playback error: " + error.getMessage());
                        Log.e(TAG, "Player error: " + error.getMessage());
                    });
                }

                @Override
                public void onPlaybackStateChanged(int state) {
                    runOnUiThread(() -> {
                        if (state == Player.STATE_READY) {
                            progressBar.setVisibility(View.GONE);
                            playButton.setText("Pause Video");
                            isPlaying = true;
                        } else if (state == Player.STATE_ENDED) {
                            playButton.setText("Play Video");
                            isPlaying = false;
                        }
                    });
                }
            });

            playButton.setOnClickListener(v -> togglePlayback());

        } catch (Exception e) {
            Log.e(TAG, "Player initialization failed: " + e.getMessage());
            showError("Player initialization failed");
        }
    }

    private void setupNavigationButtons() {
        ImageButton homeButton = findViewById(R.id.homeButton);
        ImageButton profileButton = findViewById(R.id.profileButton);
        ImageButton settingsButton = findViewById(R.id.settingsButton);

        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(VideoPlayerActivity.this, PatientHomePage.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        profileButton.setOnClickListener(v -> {
            startActivity(new Intent(VideoPlayerActivity.this, PatientProfileActivity.class));
        });

        settingsButton.setOnClickListener(v -> {
            startActivity(new Intent(VideoPlayerActivity.this, SettingsActivity.class));
        });
    }

    private void fetchVideoData() {
        progressBar.setVisibility(View.VISIBLE);
        errorTextView.setVisibility(View.GONE);

        new Thread(() -> {
            HttpURLConnection connection = null;
            InputStream inputStream = null;

            try {
                URL url = new URL("http://192.168.110.171/gestational_diabetes/get_video.php");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int responseCode = connection.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new IOException("HTTP error code: " + responseCode);
                }

                inputStream = connection.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                JSONObject json = new JSONObject(response.toString());
                if (!json.getBoolean("success")) {
                    throw new Exception("Server returned unsuccessful response");
                }

                final String videoUrl = json.getString("video_url");
                runOnUiThread(() -> preparePlayer(videoUrl));

            } catch (JSONException e) {
                runOnUiThread(() -> showError("Invalid server response format"));
                Log.e(TAG, "JSON parsing error: " + e.getMessage());
            } catch (Exception e) {
                runOnUiThread(() -> showError("Failed to load video: " + e.getMessage()));
                Log.e(TAG, "Network error: " + e.getMessage());
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        Log.w(TAG, "Error closing input stream: " + e.getMessage());
                    }
                }
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    private void preparePlayer(String videoUrl) {
        try {
            if (videoUrl == null || videoUrl.isEmpty()) {
                throw new IllegalArgumentException("Empty video URL");
            }

            MediaItem mediaItem = MediaItem.fromUri(Uri.parse(videoUrl));
            player.setMediaItem(mediaItem);
            player.prepare();
            player.play();
            isPlaying = true;

        } catch (Exception e) {
            showError("Failed to play video: " + e.getMessage());
            Log.e(TAG, "Player preparation error: " + e.getMessage());
        }
    }

    private void togglePlayback() {
        try {
            if (isPlaying) {
                player.pause();
                playButton.setText("Play Video");
            } else {
                player.play();
                playButton.setText("Pause Video");
            }
            isPlaying = !isPlaying;
        } catch (Exception e) {
            showError("Playback control error");
            Log.e(TAG, "Playback toggle error: " + e.getMessage());
        }
    }

    private void showError(String message) {
        runOnUiThread(() -> {
            progressBar.setVisibility(View.GONE);
            errorTextView.setText(message);
            errorTextView.setVisibility(View.VISIBLE);
            Toast.makeText(VideoPlayerActivity.this, message, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (player != null) {
            player.pause();
            isPlaying = false;
            playButton.setText("Play Video");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}