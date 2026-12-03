
package com.example.boutiquehotelbooking.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.boutiquehotelbooking.data.database.entity.RoomType;

import java.util.List;

@Dao
public interface RoomTypeDao {

    @Insert
    long insert(RoomType roomType);

    @Insert
    void insertAll(List<RoomType> roomTypes);

    @Update
    int update(RoomType roomType);

    @Delete
    int delete(RoomType roomType);

    @Query("SELECT * FROM room_types WHERE productId = :productId ORDER BY capacity ASC, name ASC")
    LiveData<List<RoomType>> getRoomTypesByProduct(int productId);

    @Query("SELECT * FROM room_types WHERE productId = :productId ORDER BY capacity ASC, name ASC")
    List<RoomType> getRoomTypesByProductSync(int productId);

    @Query("SELECT * FROM room_types WHERE id = :roomTypeId LIMIT 1")
    RoomType getRoomTypeByIdSync(int roomTypeId);

    @Query("SELECT * FROM room_types ORDER BY productId ASC, capacity ASC, name ASC")
    List<RoomType> getAllRoomTypesSync();

    @Query("DELETE FROM room_types WHERE productId = :productId")
    int deleteByProductId(int productId);


}
