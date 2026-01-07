package com.dkk.multipleimagepicker.Data;

import android.content.Context;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UriRepository {

    private final UriDao uriDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public UriRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        uriDao = db.uriDao();
    }

    // Callback for results
    public interface ResultCallback<T> {
        void onResult(T data);
    }

    public void insert(String uriString, ResultCallback<Long> callback) {
        executor.execute(() -> {
            long id = uriDao.insert(new UriEntity(uriString));
            if (callback != null) callback.onResult(id);
        });
    }

    public void insertAll(List<UriEntity> list, ResultCallback<List<Long>> callback) {
        executor.execute(() -> {
            List<Long> ids = uriDao.insertAll(list);
            if (callback != null) callback.onResult(ids);
        });
    }

    public void getAll(ResultCallback<List<UriEntity>> callback) {
        executor.execute(() -> {
            List<UriEntity> list = uriDao.getAll();
            if (callback != null) callback.onResult(list);
        });
    }

    public void delete(UriEntity entity, ResultCallback<Integer> callback) {
        executor.execute(() -> {
            int rows = uriDao.delete(entity);
            if (callback != null) callback.onResult(rows);
        });
    }

    public void deleteById(int id, ResultCallback<Integer> callback) {
        executor.execute(() -> {
            int rows = uriDao.deleteById(id);
            if (callback != null) callback.onResult(rows);
        });
    }


    public void deleteAll(ResultCallback<Integer> callback) {
        executor.execute(() -> {
            int rows = uriDao.deleteAll();
            if (callback != null) callback.onResult(rows);
        });
    }

}
