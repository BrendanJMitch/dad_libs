package com.brendan.dadlibs.ui.words;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.brendan.dadlibs.R;
import com.brendan.dadlibs.data.entity.Word;
import com.brendan.dadlibs.engine.Inflection;
import com.brendan.dadlibs.ui.SearchMenu;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Map;

public class WordsFragment extends Fragment {

    private long wordListId;
    private WordAdapter wordAdapter;
    private WordsViewModel viewModel;
    private RecyclerView wordRecycler;
    private FloatingActionButton newWordButton;
    private SearchMenu searchMenu;
    private String searchQuery = "";

    private static final String KEY_SEARCH_QUERY = "search_query";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            wordListId = getArguments().getLong("word_list_id");
        }
        if (savedInstanceState != null)
            searchQuery = savedInstanceState.getString(KEY_SEARCH_QUERY, "");
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_SEARCH_QUERY, searchQuery);
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View fragment = inflater.inflate(R.layout.fragment_words, container, false);
        wordRecycler = fragment.findViewById(R.id.word_recycler);
        newWordButton = fragment.findViewById(R.id.new_word_button);
        viewModel = new ViewModelProvider(this).get(WordsViewModel.class);

        wordAdapter = new WordAdapter(word -> {
            WordDialog.OnSaveCallback saveCallback = (String wordStr, Map<Inflection, String> inflectedForms) ->
                    updateWord(word.id, wordStr, inflectedForms);
            EditWordDialog.OnDeleteCallback deleteCallback = () ->
                    deleteWord(word.id);
            new EditWordDialog(requireContext(), viewModel, saveCallback, deleteCallback, word).show();
        });
        wordRecycler.setLayoutManager(new LinearLayoutManager(getActivity()));
        wordRecycler.setAdapter(wordAdapter);

        viewModel.loadWords(wordListId, this::updateWords);

        newWordButton.setOnClickListener(v ->
            new WordDialog(requireContext(), viewModel, this::saveWord).show());

        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView noMatches = view.findViewById(R.id.no_matches_text);
        wordAdapter.setOnResultsChangedListener(() -> noMatches.setVisibility(
                wordAdapter.hasNoMatches() ? View.VISIBLE : View.GONE));
        wordAdapter.setQuery(searchQuery);
        searchMenu = new SearchMenu(this, R.string.search_words, searchQuery, query -> {
            searchQuery = query;
            wordAdapter.setQuery(query);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    private void updateWords(List<Word> words){
        wordAdapter.setWords(words);
    }

    private void saveWord(String word, Map<Inflection, String> inflectedForms){
        Word newWord = new Word(word, wordListId);
        searchMenu.clear();
        viewModel.saveWord(newWord, inflectedForms, (w) ->
            wordAdapter.addWord(newWord));
    }

    private void updateWord(Long wordID, String word, Map<Inflection, String> inflectedForms){
        viewModel.saveWord(new Word(wordID, word, wordListId), inflectedForms, (newWord) ->
                wordAdapter.updateWord(newWord));
    }

    private void deleteWord(Long wordId){
        wordAdapter.deleteWord(wordId);
        viewModel.deleteWord(wordId);
    }
}