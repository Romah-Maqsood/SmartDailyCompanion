package com.example.smartdailycompanion;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FavoriteQuoteAdapter extends RecyclerView.Adapter<FavoriteQuoteAdapter.QuoteViewHolder> {

    private List<String> favoriteQuotes;

    public FavoriteQuoteAdapter(List<String> favoriteQuotes) {
        this.favoriteQuotes = favoriteQuotes;
    }

    @NonNull
    @Override
    public QuoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_favorite_quote, parent, false);
        return new QuoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuoteViewHolder holder, int position) {
        String quote = favoriteQuotes.get(position);
        holder.quoteText.setText(quote);
    }

    @Override
    public int getItemCount() {
        return favoriteQuotes.size();
    }

    static class QuoteViewHolder extends RecyclerView.ViewHolder {
        TextView quoteText;

        public QuoteViewHolder(@NonNull View itemView) {
            super(itemView);
            quoteText = itemView.findViewById(R.id.quote_text);
        }
    }
}
