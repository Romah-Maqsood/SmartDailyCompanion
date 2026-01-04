package com.example.smartdailycompanion;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONException;
import java.util.Random;

public class MotivationActivity extends BaseActivity {

    private TextView quoteTextView, authorTextView, tipTextView;
    private Button refreshButton, saveButton;
    private RequestQueue requestQueue;
    private SharedPreferences prefs;
    private Gson gson;
    private String currentQuote = "";
    private String currentAuthor = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_motivation);

        requestQueue = Volley.newRequestQueue(this);
        prefs = getSharedPreferences("DailyMotivation", MODE_PRIVATE);
        gson = new Gson();

        initializeViews();
        loadDailyContent();
        setupClickListeners();
        // The bottom navigation is likely not present in this layout, but the call won't cause harm.
        // If it were present, it would now work correctly.
        setupBottomNavigation(); 
    }

    @Override
    protected int getNavigationMenuItemId() {
        // This activity is not on the main bottom bar, so return 0.
        return 0;
    }

    private void initializeViews() {
        quoteTextView = findViewById(R.id.quote_textview);
        authorTextView = findViewById(R.id.author_textview);
        tipTextView = findViewById(R.id.tip_textview);
        refreshButton = findViewById(R.id.refresh_button);
        saveButton = findViewById(R.id.save_button);
    }

    private void loadDailyContent() {
        loadNewQuoteFromAPI();
        loadDailyTip();
    }

    private void setupClickListeners() {
        refreshButton.setOnClickListener(v -> loadNewQuoteFromAPI());

        saveButton.setOnClickListener(v -> {
            if (currentQuote != null && !currentQuote.isEmpty() && currentAuthor != null && !currentAuthor.isEmpty()) {
                saveQuoteToFavorites(currentQuote, currentAuthor);
            } else {
                Toast.makeText(this, "No quote to save!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadNewQuoteFromAPI() {
        String url = "https://api.quotable.io/random";
        quoteTextView.setText("Loading...");
        authorTextView.setText("");

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        currentQuote = response.getString("content");
                        currentAuthor = response.getString("author");
                        quoteTextView.setText("\"" + currentQuote + "\"");
                        authorTextView.setText("- " + currentAuthor);
                    } catch (JSONException e) {
                        loadFallbackQuote();
                    }
                },
                error -> loadFallbackQuote());

        requestQueue.add(request);
    }

    private void loadFallbackQuote() {
        String[] fallbackQuotes = {
            "Believe you can and you're halfway there.",
            "The only way to do great work is to love what you do.",
            "The future belongs to those who believe in the beauty of their dreams."
        };
        String[] fallbackAuthors = {"Theodore Roosevelt", "Steve Jobs", "Eleanor Roosevelt"};
        int index = new Random().nextInt(fallbackQuotes.length);
        currentQuote = fallbackQuotes[index];
        currentAuthor = fallbackAuthors[index];
        quoteTextView.setText("\"" + currentQuote + "\"");
        authorTextView.setText("- " + currentAuthor);
    }

    private void loadDailyTip() {
        String[] tips = {
            "Start your day with 3 things you're grateful for.",
            "Take 5-minute breaks every hour to stay fresh.",
            "Drink a glass of water first thing in the morning."
        };
        String tip = tips[new Random().nextInt(tips.length)];
        tipTextView.setText(tip);
    }

    private void saveQuoteToFavorites(String quote, String author) {
        SharedPreferences favoritesPrefs = getSharedPreferences("FavoriteQuotes", MODE_PRIVATE);
        String savedQuotesJson = favoritesPrefs.getString("quotes", "[]");
        Type type = new TypeToken<List<String>>() {}.getType();
        List<String> favorites = gson.fromJson(savedQuotesJson, type);
        if (favorites == null) {
            favorites = new ArrayList<>();
        }
        String quoteWithAuthor = "\"" + quote + "\"\n- " + author;
        if (!favorites.contains(quoteWithAuthor)) {
            favorites.add(quoteWithAuthor);
            String updatedJson = gson.toJson(favorites);
            favoritesPrefs.edit().putString("quotes", updatedJson).apply();
            Toast.makeText(this, "Quote saved!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Quote already in favorites!", Toast.LENGTH_SHORT).show();
        }
    }
}
