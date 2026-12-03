package com.example.boutiquehotelbooking.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.boutiquehotelbooking.data.database.dao.CartItemDao;
import com.example.boutiquehotelbooking.data.database.dao.FavoriteDao;
import com.example.boutiquehotelbooking.data.database.dao.OrderDao;
import com.example.boutiquehotelbooking.data.database.dao.ProductDao;
import com.example.boutiquehotelbooking.data.database.dao.RoomTypeDao;
import com.example.boutiquehotelbooking.data.database.dao.UserDao;

import com.example.boutiquehotelbooking.data.database.entity.CartItem;
import com.example.boutiquehotelbooking.data.database.entity.Favorite;
import com.example.boutiquehotelbooking.data.database.entity.Order;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.data.database.entity.RoomType;
import com.example.boutiquehotelbooking.data.database.entity.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                User.class,
                Product.class,
                CartItem.class,
                Order.class,
                Favorite.class,
                RoomType.class
        },
        version = 8,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    private static final int NUMBER_OF_THREADS = 4;

    public static final ExecutorService databaseWriteExecutor =
            Executors.newSingleThreadExecutor();

    private static final ExecutorService databaseExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract UserDao userDao();

    public abstract ProductDao productDao();

    public abstract CartItemDao cartItemDao();

    public abstract OrderDao orderDao();

    public abstract FavoriteDao favoriteDao();

    public abstract RoomTypeDao roomTypeDao();


    // Миграция 5 -> 6:
    // добавляем поля для дат бронирования и количества ночей.
    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE orders " +
                            "ADD COLUMN checkInDate TEXT NOT NULL DEFAULT ''"
            );

            database.execSQL(
                    "ALTER TABLE orders " +
                            "ADD COLUMN checkOutDate TEXT NOT NULL DEFAULT ''"
            );

            database.execSQL(
                    "ALTER TABLE orders " +
                            "ADD COLUMN nights INTEGER NOT NULL DEFAULT 0"
            );
        }
    };


    // Миграция 6 -> 7:
    // создаём таблицу типов номеров и индекс по productId.
    static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {

            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS room_types (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "productId INTEGER NOT NULL, " +
                            "name TEXT, " +
                            "capacity INTEGER NOT NULL, " +
                            "pricePerNight REAL NOT NULL, " +
                            "quantity INTEGER NOT NULL" +
                            ")"
            );

            database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_room_types_productId " +
                            "ON room_types (productId)"
            );

            insertRoomType(
                    database,
                    "Бутик-отель «Старый город»",
                    "Стандартный номер",
                    2, 140.0, 5
            );

            insertRoomType(
                    database,
                    "Villa Rosa",
                    "Стандартный номер",
                    2, 240.0, 5
            );

            insertRoomType(
                    database,
                    "Отель «У озера»",
                    "Стандартный номер",
                    2, 155.0, 5
            );

            insertRoomType(
                    database,
                    "The Grand Boutique",
                    "Стандартный номер",
                    2, 290.0, 5
            );

            insertRoomType(
                    database,
                    "Дом на Немиге",
                    "Стандартный номер",
                    2, 160.0, 5
            );

            insertRoomType(
                    database,
                    "Браславская резиденция",
                    "Стандартный номер",
                    2, 195.0, 5
            );

            insertRoomType(
                    database,
                    "Royal Courtyard",
                    "Стандартный номер",
                    2, 265.0, 5
            );

            insertRoomType(
                    database,
                    "Лесная история",
                    "Стандартный номер",
                    2, 130.0, 5
            );
        }
    };

    static final Migration MIGRATION_7_8 = new Migration(7, 8) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE products " +
                            "ADD COLUMN isPublished INTEGER NOT NULL DEFAULT 0"
            );
        }
    };

    private static void insertRoomType(
            SupportSQLiteDatabase database,
            String hotelName,
            String roomName,
            int capacity,
            double price,
            int quantity
    ) {
        database.execSQL(
                "INSERT INTO room_types " +
                        "(productId, name, capacity, pricePerNight, quantity) " +
                        "SELECT id, ?, ?, ?, ? " +
                        "FROM products " +
                        "WHERE name = ? " +
                        "AND NOT EXISTS (" +
                        "SELECT 1 FROM room_types " +
                        "WHERE productId = products.id AND name = ?" +
                        ")",
                new Object[]{
                        roomName,
                        capacity,
                        price,
                        quantity,
                        hotelName,
                        roomName
                }
        );
    }


    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "warehouse_database"
                            )
                            .addMigrations(
                                    MIGRATION_5_6,
                                    MIGRATION_6_7,
                                    MIGRATION_7_8
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }

        return INSTANCE;
    }

    public void updateProductPrices() {
        databaseWriteExecutor.execute(() -> {
            ProductDao dao = productDao();

            dao.updatePriceByName(
                    "Бутик-отель «Старый город»", 140.0
            );

            dao.updatePriceByName(
                    "Villa Rosa", 240.0
            );

            dao.updatePriceByName(
                    "Отель «У озера»", 155.0
            );

            dao.updatePriceByName(
                    "The Grand Boutique", 290.0
            );

            dao.updatePriceByName(
                    "Дом на Немиге", 160.0
            );

            dao.updatePriceByName(
                    "Браславская резиденция", 195.0
            );

            dao.updatePriceByName(
                    "Royal Courtyard", 265.0
            );

            dao.updatePriceByName(
                    "Лесная история", 130.0
            );
        });
    }
}