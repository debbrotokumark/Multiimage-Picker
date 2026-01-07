package com.dkk.multipleimagepicker.Data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface UriDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(UriEntity uriEntity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<UriEntity> uriEntities);

    @Query("SELECT * FROM uri_table ORDER BY id DESC")
    List<UriEntity> getAll();

    @Query("DELETE FROM uri_table")
    int deleteAll();

    @Delete
    int delete(UriEntity uriEntity);

    @Query("DELETE FROM uri_table WHERE id = :id")
    int deleteById(int id);
    @Query("SELECT * FROM uri_table WHERE id = :id")
    UriEntity getById(int id);


}
