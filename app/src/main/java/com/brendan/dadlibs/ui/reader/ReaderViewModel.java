package com.brendan.dadlibs.ui.reader;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.SavedStateHandle;

import com.brendan.dadlibs.data.dao.SavedStoryDao;
import com.brendan.dadlibs.data.dao.TemplateDao;
import com.brendan.dadlibs.data.dao.WordDao;
import com.brendan.dadlibs.data.dao.WordListDao;
import com.brendan.dadlibs.data.db.AppDatabase;
import com.brendan.dadlibs.data.entity.SavedStory;
import com.brendan.dadlibs.data.entity.Template;
import com.brendan.dadlibs.data.entity.WordList;
import com.brendan.dadlibs.engine.DadLibEngine;

public class ReaderViewModel extends AndroidViewModel {

    private static final String KEY_NAME = "story_name";
    private static final String KEY_TEMPLATE_ID = "story_template_id";
    private static final String KEY_TEXT = "story_text";

    private final SavedStateHandle savedState;
    private final TemplateDao templateDao;
    private final WordListDao wordListDao;
    private final WordDao wordDao;
    private final SavedStoryDao savedStoryDao;
    private final DadLibEngine engine;
    private volatile SavedStory story;
    private boolean isInitialized = false;

    public interface TemplateLoadedCallback {
        void onLoaded(SavedStory story);
    }

    public ReaderViewModel(Application application, SavedStateHandle savedState) {
        super(application);
        this.savedState = savedState;
        AppDatabase db = AppDatabase.getDatabase(application);
        templateDao = db.templateDao();
        wordListDao = db.wordListDao();
        wordDao = db.wordDao();
        savedStoryDao = db.savedStoryDao();
        this.engine = new DadLibEngine((word, inflectionType) ->
                db.inflectionDao().getInflection(word.id, inflectionType));
    }

    public void updateTemplate(long templateId, TemplateLoadedCallback callback){
        if (story == null && savedState.contains(KEY_TEXT)) {
            // Restoring after the process was killed in the background.
            story = new SavedStory(
                    savedState.get(KEY_NAME),
                    savedState.get(KEY_TEMPLATE_ID),
                    savedState.get(KEY_TEXT),
                    null, null);
        }
        if (story != null) {
            callback.onLoaded(story);
            return;
        }
        generateStory(templateId, callback);
    }

    public void regenerateStory(long templateId, TemplateLoadedCallback callback){
        generateStory(templateId, callback);
    }

    private void generateStory(long templateId, TemplateLoadedCallback callback){
        AppDatabase.executor.execute(() -> {
            if (!isInitialized) {
                for (WordList list : wordListDao.getAll()){
                    engine.addWordList(list, wordDao.getAllFromList(list.id));
                }
                isInitialized = true;
            }
            Template template = templateDao.getById(templateId);
            SavedStory newStory = engine.create(template);
            story = newStory;
            new Handler(Looper.getMainLooper()).post(() -> {
                savedState.set(KEY_NAME, newStory.name);
                savedState.set(KEY_TEMPLATE_ID, newStory.templateId);
                savedState.set(KEY_TEXT, newStory.text);
                callback.onLoaded(newStory);
            });
        });
    }

    public SavedStory getStory(){
        return story;
    }

    public void saveStory(SavedStory newStory){
        AppDatabase.executor.execute(() -> savedStoryDao.insert(newStory));
    }

}
