package com.brendan.dadlibs.ui.wordlists;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.AndroidViewModel;

import com.brendan.dadlibs.data.dao.InflectionDao;
import com.brendan.dadlibs.data.dao.WordDao;
import com.brendan.dadlibs.data.dao.WordListDao;
import com.brendan.dadlibs.data.db.AppDatabase;
import com.brendan.dadlibs.data.entity.Word;
import com.brendan.dadlibs.data.entity.WordList;
import com.brendan.dadlibs.data.relation.WordListWithWords;
import com.brendan.dadlibs.repository.WordListRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public class WordListsViewModel extends AndroidViewModel {

    private final WordListDao wordListDao;
    private final WordDao wordDao;
    private final InflectionDao inflectionDao;
    private final WordListRepository wordListRepository;
    private final Map<Long, List<Word>> wordsByListId;

    public interface DataLoadedCallback {
        void onLoaded(List<WordList> wordLists);
    }

    public WordListsViewModel(Application application) {
        super(application);
        wordListDao = AppDatabase.getDatabase(application).wordListDao();
        wordDao = AppDatabase.getDatabase(application).wordDao();
        inflectionDao = AppDatabase.getDatabase(application).inflectionDao();
        wordListRepository = new WordListRepository(AppDatabase.getDatabase(application));
        wordsByListId = new HashMap<>();
    }

    public void getAllWordLists(DataLoadedCallback callback){
        AppDatabase.executor.execute(() -> {
            List<WordList> wordLists = wordListDao.getAll();
            for (WordList wordList : wordLists){
                this.wordsByListId.put(wordList.id, wordDao.getAllFromList(wordList.id));
            }
            new Handler(Looper.getMainLooper()).post(() -> callback.onLoaded(wordLists));
        });
    }

    public void updateWordList(WordList wordList){
        AppDatabase.executor.execute(() -> wordListDao.update(wordList));
    }

    public void copyWordList(WordList original, String newName, String newSingularName, DataLoadedCallback callback){
        WordList copy = new WordList(newName, newSingularName, false, original.partOfSpeech);
        AppDatabase.executor.execute(() -> {
            long newId = wordListRepository.deepCopyWordList(original, newName, newSingularName);
            List<Word> words = wordDao.getAllFromList(newId);
            this.wordsByListId.put(newId, words);
            List<WordList> wordLists = wordListDao.getAll();
            new Handler(Looper.getMainLooper()).post(() -> callback.onLoaded(wordLists));
        });
    }

    public void insertWordList(WordList wordList, DataLoadedCallback callback){;
        AppDatabase.executor.execute(() -> {
            long newId = wordListDao.insert(wordList);
            this.wordsByListId.put(newId, new ArrayList<>());
            List<WordList> wordLists = wordListDao.getAll();
            new Handler(Looper.getMainLooper()).post(() -> callback.onLoaded(wordLists));
        });
    }

    public void getWordListWithWords(Long wordListId, Consumer<WordListWithWords> callback) {
        AppDatabase.executor.execute(() -> {
            WordListWithWords list = wordListDao.getWordListWithWords(wordListId);
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(list));
        });
    }

    public void deleteWordList(WordList wordList){
        AppDatabase.executor.execute(() -> wordListDao.delete(wordList));
        wordsByListId.remove(wordList.id);
    }

    public List<Word> getWords(WordList wordList){
        List<Word> words = wordsByListId.get(wordList.id);
        return words != null ? words : new ArrayList<>();
    }

    public boolean isEmpty(WordList wordList){
        return Objects.requireNonNull(wordsByListId.get(wordList.id)).isEmpty();
    }

    public String getPreview(WordList wordList){
        StringBuilder preview = new StringBuilder();
        for (Word word : Objects.requireNonNull(wordsByListId.get(wordList.id))){
            preview.append(word.word).append(", ");
            if (preview.length() > 100)
                break;
        }
        return preview.toString();
    }

}