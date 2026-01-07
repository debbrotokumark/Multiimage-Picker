package com.dkk.multipleimagepicker.Data;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

public class UriViewModel extends AndroidViewModel {

    private final UriRepository repository;

    // LiveData for UI
    private final MutableLiveData<List<UriEntity>> allUris = new MutableLiveData<>();

    public UriViewModel(@NonNull Application application) {
        super(application);
        repository = new UriRepository(application);

        // load first time
        refresh();
    }

    public MutableLiveData<List<UriEntity>> getAllUris() {
        return allUris;
    }

    // ✅ Refresh list from DB
    public void refresh() {
        repository.getAll(list -> allUris.postValue(list));
    }
    public void insert(String uriString) {
        repository.insert(uriString, id -> refresh());
    }
    public void getAll() {
        return;
    }

    public void insertAll(List<UriEntity> list) {
        repository.insertAll(list, ids -> refresh());
    }

    public void delete(UriEntity entity) {
        repository.delete(entity, rows -> refresh());
    }

    public void deleteById(int id) {
        repository.deleteById(id, rows -> refresh());
    }
    public void getById(int id) {
        repository.deleteById(id, rows -> refresh());
    }

    public void deleteAll() {
        repository.deleteAll(rows -> refresh());
    }
}

// ✅ Write
