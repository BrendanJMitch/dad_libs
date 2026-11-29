package com.brendan.dadlibs.ui.home;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.brendan.dadlibs.R;
import com.brendan.dadlibs.data.entity.Template;
import com.brendan.dadlibs.engine.DadLibEngine;
import com.brendan.dadlibs.ui.FadeOutText;
import com.brendan.dadlibs.ui.SearchableAdapter;

import java.util.List;

public class TemplateAdapter extends SearchableAdapter<Template, TemplateAdapter.TemplateViewHolder> {

    public static class TemplateViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView preview;
        ImageView menuButton;

        public TemplateViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.template_title);
            preview = itemView.findViewById(R.id.template_preview);
            menuButton = itemView.findViewById(R.id.template_menu);
            FadeOutText.apply(preview);
        }
    }

    public interface TemplateClickListener {
        void onCardClick(Template template);
        void onMenuClick(View v, Template template);
    }

    private final TemplateClickListener templateClickListener;
    private final HomeViewModel viewModel;

    public TemplateAdapter(HomeViewModel viewModel, TemplateClickListener templateClickListener) {
        super(template -> template.id, template -> template.name, TemplateAdapter::textWithoutBlanks);
        this.viewModel = viewModel;
        this.templateClickListener = templateClickListener;
    }


    @NonNull
    @Override
    public TemplateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.template_card, parent, false);
        return new TemplateViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TemplateViewHolder holder, int index) {
        Template template = getItem(index);

        holder.title.setText(template.name);
        holder.preview.setText(getPreview(template.text, holder.preview.getCurrentTextColor()));

        holder.itemView.setOnClickListener(v -> templateClickListener.onCardClick(template));
        holder.menuButton.setOnClickListener(v -> templateClickListener.onMenuClick(v, template));
    }

    public void setTemplates(List<Template> templates){
        setItems(templates);
    }

    public void addTemplates(List<Template> templates){
        addItems(templates);
    }

    public void removeTemplate(Template template){
        removeItem(template.id);
    }

    private CharSequence getPreview(String template, int color){
        List<Pair<Integer, Integer>> blanks = viewModel.getBlankIndices(template);
        SpannableStringBuilder builder = new SpannableStringBuilder(template);
        for (Pair<Integer, Integer> blank : blanks) {
            builder.setSpan(
                    new BlankSpan(color),
                    blank.first, blank.first + blank.second,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return builder;
    }

    private static String textWithoutBlanks(Template template){
        StringBuilder builder = new StringBuilder(template.text);
        List<Pair<Integer, Integer>> blanks = DadLibEngine.getAllReplacementIndices(template.text);
        for (int i = blanks.size() - 1; i >= 0; i--) {
            Pair<Integer, Integer> blank = blanks.get(i);
            builder.replace(blank.first, blank.first + blank.second, " ");
        }
        return builder.toString();
    }

}
