package com.katza.carspotter.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class AddFriendsViewModel extends ViewModel {

    private final MutableLiveData<String> searchQuery = new MutableLiveData<String>("");

    public LiveData<String> getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }
}