package com.brendan.dadlibs.ui.stories;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.brendan.dadlibs.R;
import com.brendan.dadlibs.data.entity.SavedStory;
import com.brendan.dadlibs.ui.FadeOutText;
import com.brendan.dadlibs.ui.SearchableAdapter;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class SavedStoryAdapter extends SearchableAdapter<SavedStory, SavedStoryAdapter.SavedStoryViewHolder> {

    public static class SavedStoryViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView preview;
        TextView date;
        ImageView menuButton;

        public SavedStoryViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.story_title);
            date = itemView.findViewById(R.id.story_date);
            preview = itemView.findViewById(R.id.story_preview);
            menuButton = itemView.findViewById(R.id.story_menu);
            FadeOutText.apply(preview);
        }
    }

    public interface SavedStoryClickListener {
        void onCardClick(SavedStory savedStory);
        void onMenuClick(View v, SavedStory savedStory);
    }

    private final SavedStoryClickListener savedStoryClickListener;
    private final SavedStoriesViewModel viewModel;

    public SavedStoryAdapter(SavedStoriesViewModel viewModel, SavedStoryClickListener savedStoryClickListener) {
        super(story -> story.id, story -> story.name, story -> story.text);
        this.viewModel = viewModel;
        this.savedStoryClickListener = savedStoryClickListener;
    }


    @NonNull
    @Override
    public SavedStoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.saved_story_card, parent, false);
        return new SavedStoryViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull SavedStoryViewHolder holder, int index) {
        SavedStory savedStory = getItem(index);

        holder.title.setText(savedStory.name);
        holder.preview.setText(savedStory.text);
        java.util.Date date = new java.util.Date(savedStory.timestamp*1000);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd yyyy", Locale.US);
        String dateString = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .format(formatter);
        holder.date.setText(dateString);

        holder.itemView.setOnClickListener(v -> savedStoryClickListener.onCardClick(savedStory));
        holder.menuButton.setOnClickListener(v -> savedStoryClickListener.onMenuClick(v, savedStory));
    }

    public void setSavedStories(List<SavedStory> savedStorys){
        setItems(savedStorys);
    }

    public void addSavedStorys(List<SavedStory> savedStorys){
        addItems(savedStorys);
    }

    public void removeSavedStory(SavedStory savedStory){
        removeItem(savedStory.id);
    }
}
