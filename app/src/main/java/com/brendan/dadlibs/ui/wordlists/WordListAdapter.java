package com.brendan.dadlibs.ui.wordlists;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.brendan.dadlibs.R;
import com.brendan.dadlibs.data.entity.Word;
import com.brendan.dadlibs.data.entity.WordList;
import com.brendan.dadlibs.ui.SearchableAdapter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class WordListAdapter extends SearchableAdapter<WordList, WordListAdapter.WordListViewHolder> {

    public static class WordListViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView preview;
        ImageView menuButton;

        public WordListViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.word_list_title);
            preview = itemView.findViewById(R.id.word_list_preview);
            menuButton = itemView.findViewById(R.id.word_list_menu);
        }
    }

    public interface WordListClickListener {
        void onCardClick(WordList wordList);
        void onMenuClick(View v, WordList wordList);
    }

    private final Map<Long, String> previews;
    private final WordListClickListener wordListClickListener;

    public WordListAdapter(Function<WordList, List<Word>> wordsOf,
                           WordListClickListener wordListClickListener) {
        // Joined with newlines so a query can't match across the name and singular name, or
        // across two words; the search field is single-line.
        super(wordList -> wordList.id,
                wordList -> wordList.name + "\n" + wordList.singularName,
                wordList -> wordsOf.apply(wordList).stream()
                        .map(word -> word.word)
                        .collect(Collectors.joining("\n")));
        this.wordListClickListener = wordListClickListener;
        this.previews = new HashMap<>();
    }


    @NonNull
    @Override
    public WordListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.word_list_card, parent, false);
        return new WordListViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull WordListViewHolder holder, int index) {
        WordList wordList = getItem(index);

        holder.title.setText(wordList.name);
        holder.preview.setText(previews.get(wordList.id));

        holder.itemView.setOnClickListener(v -> wordListClickListener.onCardClick(wordList));
        holder.menuButton.setOnClickListener(v -> wordListClickListener.onMenuClick(v, wordList));
    }

    public void setWordLists(List<WordList> wordLists, Map<Long, String> previews){
        this.previews.clear();
        this.previews.putAll(previews);
        setItems(wordLists);
    }

    public void removeWordList(WordList wordList){
        removeItem(wordList.id);
    }
}
