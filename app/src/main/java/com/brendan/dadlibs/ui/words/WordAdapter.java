package com.brendan.dadlibs.ui.words;

import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.brendan.dadlibs.R;
import com.brendan.dadlibs.data.entity.Word;
import com.brendan.dadlibs.ui.SearchableAdapter;

import java.util.List;

public class WordAdapter extends SearchableAdapter<Word, WordAdapter.WordViewHolder> {

    public static class WordViewHolder extends RecyclerView.ViewHolder {

        TextView word;

        public WordViewHolder(@NonNull View itemView) {
            super(itemView);
            word = itemView.findViewById(R.id.word_text);
        }
    }

    public interface OnWordClickListener {
        void onClick(Word word);
    }

    private final OnWordClickListener wordClickListener;

    public WordAdapter(OnWordClickListener wordClickListener) {
        super(word -> word.id, word -> word.word, null);
        this.wordClickListener = wordClickListener;
    }


    @NonNull
    @Override
    public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.word_card, parent, false);
        return new WordViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull WordViewHolder holder, int index) {
        Word word = getItem(index);

        holder.word.setText(word.word);

        TypedValue typedValue = new TypedValue();
        boolean found = holder.word.getContext().getTheme()
                .resolveAttribute(
                        com.google.android.material.R.attr.textAppearanceTitleMedium,
                        typedValue,
                        true);

        if (found) {
            int styleResId = typedValue.resourceId;
            holder.word.setTextAppearance(styleResId);
        }

        holder.itemView.setOnClickListener(v -> wordClickListener.onClick(word));
    }

    public void setWords(List<Word> words){
        setItems(words);
    }

    public void addWord(Word word){
        addItem(word);
    }

    public void updateWord(Word word) {
        replaceItem(word);
    }

    public void deleteWord(Long wordId) {
        removeItem(wordId);
    }
}
