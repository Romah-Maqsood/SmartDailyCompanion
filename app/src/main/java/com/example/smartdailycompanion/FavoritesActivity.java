package com.example.smartdailycompanion;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView favoritesRecyclerView;
    private List<String> favoriteQuotes;
    private FavoriteQuoteAdapter adapter;
    private Gson gson;
    private SharedPreferences favoritesPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        gson = new Gson();
        favoritesPrefs = getSharedPreferences("FavoriteQuotes", MODE_PRIVATE);
        favoritesRecyclerView = findViewById(R.id.favorites_recyclerview);
        favoriteQuotes = new ArrayList<>();

        setupRecyclerView();
        loadFavoriteQuotes();

        Button clearButton = findViewById(R.id.clear_favorites_button);
        clearButton.setOnClickListener(v -> clearFavorites());
    }

    private void setupRecyclerView() {
        favoritesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FavoriteQuoteAdapter(favoriteQuotes);
        favoritesRecyclerView.setAdapter(adapter);
    }

    private void loadFavoriteQuotes() {
        String savedQuotesJson = favoritesPrefs.getString("quotes", "[]");
        Type type = new TypeToken<List<String>>(){}.getType();
        List<String> quotes = gson.fromJson(savedQuotesJson, type);

        favoriteQuotes.clear();
        if (quotes != null && !quotes.isEmpty()) {
            favoriteQuotes.addAll(quotes);
        } else {
            favoriteQuotes.add("No favorite quotes yet. Save some from the Daily Motivation screen!");
        }
        adapter.notifyDataSetChanged();
    }

    private void clearFavorites() {
        favoritesPrefs.edit().remove("quotes").apply();
        loadFavoriteQuotes();
        Toast.makeText(this, "All favorites cleared!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavoriteQuotes();
    }
}