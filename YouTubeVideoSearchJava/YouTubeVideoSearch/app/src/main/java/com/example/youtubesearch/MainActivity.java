package com.example.youtubesearch;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class MainActivity extends AppCompatActivity {
    private EditText query; private Button search; private Spinner sort; private ProgressBar loading;
    private TextView status; private RecyclerView results; private VideoAdapter adapter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Future<?> pending; private int requestId = 0;
    private static final String[] ORDERS = {"relevance", "date", "viewCount", "rating"};
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_main);
        query=findViewById(R.id.query); search=findViewById(R.id.searchButton); sort=findViewById(R.id.sortSpinner);
        loading=findViewById(R.id.loading); status=findViewById(R.id.status); results=findViewById(R.id.results);
        adapter=new VideoAdapter(); results.setLayoutManager(new LinearLayoutManager(this)); results.setAdapter(adapter);
        search.setOnClickListener(v -> search());
        query.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_SEARCH || action == EditorInfo.IME_ACTION_DONE || (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER && event.getAction() == android.view.KeyEvent.ACTION_DOWN)) { search(); return true; }
            return false;
        });
    }
    private void search() {
        String q=query.getText().toString().trim();
        if (q.isEmpty()) { query.setError("Enter a search term"); return; }
        if (BuildConfig.YOUTUBE_API_KEY.trim().isEmpty()) { status.setText("Missing API key. Add youtube.api.key to local.properties and rebuild."); return; }
        InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(query.getWindowToken(), 0);
        String order=ORDERS[sort.getSelectedItemPosition()];
        int id=++requestId; if (pending != null) pending.cancel(true);
        adapter.replace(Collections.emptyList()); loading.setVisibility(View.VISIBLE); status.setVisibility(View.GONE);
        search.setEnabled(false); sort.setEnabled(false);
        pending=executor.submit(() -> {
            try {
                List<Video> videos=YouTubeApi.search(q, order, BuildConfig.YOUTUBE_API_KEY);
                runOnUiThread(() -> { if (!active(id)) return; finishLoading(); adapter.replace(videos);
                    status.setText(videos.isEmpty() ? "No results found. Try another search." : "Found " + videos.size() + " videos");
                    status.setVisibility(View.VISIBLE); results.scrollToPosition(0); });
            } catch (Exception e) {
                String message;
                if (e instanceof YouTubeApi.ApiException) {
                    int code=((YouTubeApi.ApiException)e).status;
                    message=code == 400 || code == 401 ? "Invalid API key or request. Check your key." : code == 403 ? "API access denied. Check key restrictions, API enablement and quota." : "YouTube API error (" + code + "). Try again later.";
                } else if (e instanceof IOException) message="Network error. Check your internet connection and try again.";
                else message="Could not read the response. Please try again.";
                final String text=message;
                runOnUiThread(() -> { if (!active(id)) return; finishLoading(); status.setText(text); status.setVisibility(View.VISIBLE); });
            }
        });
    }
    private boolean active(int id) { return id == requestId && !isFinishing() && !isDestroyed(); }
    private void finishLoading() { loading.setVisibility(View.GONE); search.setEnabled(true); sort.setEnabled(true); }
    @Override protected void onDestroy() { requestId++; if (pending != null) pending.cancel(true); executor.shutdownNow(); super.onDestroy(); }
}
