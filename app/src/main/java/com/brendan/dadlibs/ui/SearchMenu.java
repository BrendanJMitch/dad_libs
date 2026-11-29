package com.brendan.dadlibs.ui;

import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

import com.brendan.dadlibs.R;

import java.util.function.Consumer;

/** Adds a search action to the toolbar for as long as the fragment's view exists. */
public class SearchMenu {

    @Nullable private MenuItem searchItem;
    private String query;

    public SearchMenu(Fragment fragment, @StringRes int hint, String initialQuery,
                      Consumer<String> onQueryChanged) {
        this.query = initialQuery != null ? initialQuery : "";
        LifecycleOwner viewOwner = fragment.getViewLifecycleOwner();

        // Rebuilding the toolbar menu (e.g. when navigating away) collapses the search view,
        // which reports an empty query. Only accept changes while this screen is showing, so
        // the query survives the round trip.
        Consumer<String> accept = newQuery -> {
            if (!viewOwner.getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.STARTED))
                return;
            query = newQuery;
            onQueryChanged.accept(newQuery);
        };

        fragment.requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.menu_search, menu);
                searchItem = menu.findItem(R.id.action_search);
                SearchView searchView = (SearchView) searchItem.getActionView();
                searchView.setQueryHint(fragment.getString(hint));
                searchView.setMaxWidth(Integer.MAX_VALUE);

                if (!query.isEmpty()) {
                    searchItem.expandActionView();
                    searchView.setQuery(query, false);
                    searchView.clearFocus();
                }

                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String submitted) {
                        searchView.clearFocus();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        accept.accept(newText);
                        return true;
                    }
                });
                searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
                    @Override
                    public boolean onMenuItemActionExpand(@NonNull MenuItem item) {
                        return true;
                    }

                    @Override
                    public boolean onMenuItemActionCollapse(@NonNull MenuItem item) {
                        accept.accept("");
                        return true;
                    }
                });
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                return false;
            }
        }, viewOwner);
    }

    /** Closes the search, which also clears the query. */
    public void clear() {
        if (searchItem != null && searchItem.isActionViewExpanded())
            searchItem.collapseActionView();
    }
}
