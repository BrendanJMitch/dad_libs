package com.brendan.dadlibs.ui;

import android.annotation.SuppressLint;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

/**
 * Adapter base that keeps the full item list and shows only the items matching the current
 * search query. Items whose title matches are listed before items that only match in the body.
 */
public abstract class SearchableAdapter<T, VH extends RecyclerView.ViewHolder>
        extends RecyclerView.Adapter<VH> {

    private final Function<T, Object> idOf;
    private final Function<T, String> titleOf;
    @Nullable private final Function<T, String> bodyOf;

    private final List<T> allItems = new ArrayList<>();
    private List<T> visibleItems = new ArrayList<>();
    private String query = "";
    @Nullable private Runnable onResultsChanged;
    @Nullable private RecyclerView recyclerView;

    protected SearchableAdapter(Function<T, Object> idOf, Function<T, String> titleOf,
                                @Nullable Function<T, String> bodyOf) {
        this.idOf = idOf;
        this.titleOf = titleOf;
        this.bodyOf = bodyOf;
    }

    protected T getItem(int position) {
        return visibleItems.get(position);
    }

    @Override
    public int getItemCount() {
        return visibleItems.size();
    }

    public void setItems(List<T> items) {
        allItems.clear();
        allItems.addAll(items);
        update();
    }

    public void addItems(List<T> items) {
        allItems.addAll(items);
        update();
    }

    public void addItem(T item) {
        allItems.add(item);
        update();
    }

    public void replaceItem(T item) {
        for (int i = 0; i < allItems.size(); i++) {
            if (sameItem(allItems.get(i), item)) {
                allItems.set(i, item);
                break;
            }
        }
        update();
    }

    public void removeItem(Object id) {
        allItems.removeIf(item -> Objects.equals(idOf.apply(item), id));
        update();
    }

    /** Re-applies the search and rebinds every row, for items that were edited in place. */
    @SuppressLint("NotifyDataSetChanged")
    public void refresh() {
        visibleItems = filter();
        notifyDataSetChanged();
        notifyResultsChanged();
    }

    public void setQuery(String query) {
        String normalized = normalize(query);
        if (normalized.equals(this.query))
            return;
        this.query = normalized;
        update();
        if (recyclerView != null)
            recyclerView.scrollToPosition(0);
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.recyclerView = recyclerView;
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
        this.recyclerView = null;
    }

    public boolean hasNoMatches() {
        return !query.isEmpty() && visibleItems.isEmpty();
    }

    public void setOnResultsChangedListener(@Nullable Runnable listener) {
        this.onResultsChanged = listener;
    }

    private void update() {
        List<T> oldItems = visibleItems;
        List<T> newItems = filter();
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() { return oldItems.size(); }

            @Override
            public int getNewListSize() { return newItems.size(); }

            @Override
            public boolean areItemsTheSame(int oldPosition, int newPosition) {
                return sameItem(oldItems.get(oldPosition), newItems.get(newPosition));
            }

            @Override
            public boolean areContentsTheSame(int oldPosition, int newPosition) {
                return oldItems.get(oldPosition) == newItems.get(newPosition);
            }
        });
        visibleItems = newItems;
        diff.dispatchUpdatesTo(this);
        notifyResultsChanged();
    }

    private List<T> filter() {
        if (query.isEmpty())
            return new ArrayList<>(allItems);
        List<T> titleMatches = new ArrayList<>();
        List<T> bodyMatches = new ArrayList<>();
        for (T item : allItems) {
            if (normalize(titleOf.apply(item)).contains(query))
                titleMatches.add(item);
            else if (bodyOf != null && normalize(bodyOf.apply(item)).contains(query))
                bodyMatches.add(item);
        }
        titleMatches.addAll(bodyMatches);
        return titleMatches;
    }

    private boolean sameItem(T a, T b) {
        Object idA = idOf.apply(a);
        return idA == null ? a == b : idA.equals(idOf.apply(b));
    }

    private void notifyResultsChanged() {
        if (onResultsChanged != null)
            onResultsChanged.run();
    }

    @NonNull
    private static String normalize(@Nullable String text) {
        if (text == null)
            return "";
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }
}
