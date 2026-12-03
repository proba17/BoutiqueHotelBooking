package com.example.boutiquehotelbooking.data.database;

import com.example.boutiquehotelbooking.data.database.dao.ProductDao;
import com.example.boutiquehotelbooking.data.database.dao.RoomTypeDao;
import com.example.boutiquehotelbooking.data.database.entity.Product;
import com.example.boutiquehotelbooking.data.database.entity.RoomType;

import java.util.Arrays;
import java.util.List;

public final class HotelSeeder {

    private HotelSeeder() {
    }

    private static class HotelData {
        final String name;
        final String description;
        final double price;
        final int quantity;
        final String category;
        final String imageUrl;
        final RoomData[] rooms;

        HotelData(
                String name,
                String description,
                double price,
                int quantity,
                String category,
                String imageUrl,
                RoomData... rooms
        ) {
            this.name = name;
            this.description = description;
            this.price = price;
            this.quantity = quantity;
            this.category = category;
            this.imageUrl = imageUrl;
            this.rooms = rooms;
        }
    }

    private static class RoomData {
        final String name;
        final int capacity;
        final double price;
        final int quantity;

        RoomData(String name, int capacity, double price, int quantity) {
            this.name = name;
            this.capacity = capacity;
            this.price = price;
            this.quantity = quantity;
        }
    }

    public static void seed(AppDatabase database) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            ProductDao productDao = database.productDao();
            RoomTypeDao roomTypeDao = database.roomTypeDao();

            List<HotelData> hotels = Arrays.asList(

                    new HotelData(
                            "Zalkind Hotel",
                            "Дизайнерский отель в историческом здании XIX века в центре Минска.",
                            300, 26, "Бутик-отели",
                            "zalkind_hotel",
                            new RoomData("Стандартный одноместный", 1, 220, 4),
                            new RoomData("Стандартный двухместный", 2, 300, 12),
                            new RoomData("Делюкс", 2, 380, 6),
                            new RoomData("Студия", 2, 450, 4)
                    ),

                    new HotelData(
                            "Kronon Park Hotel",
                            "Небольшой отель в лесном массиве Гродно с индивидуальными интерьерами и рестораном.",
                            350, 15, "Бутик-отели",
                            "kronon_park_hotel",
                            new RoomData("Стандартный номер", 2, 350, 3),
                            new RoomData("Улучшенный номер", 2, 420, 2),
                            new RoomData("Делюкс", 2, 500, 4),
                            new RoomData("Люкс", 2, 650, 3),
                            new RoomData("Президентский люкс", 4, 900, 1)
                    ),

                    new HotelData(
                            "The Basilian Minsk",
                            "Дизайнерский отель Минска из коллекции Curio Collection by Hilton.",
                            400, 30, "Бутик-отели",
                            "the_basilian_minsk",
                            new RoomData("Стандартный номер", 2, 400, 12),
                            new RoomData("Номер повышенной комфортности", 2, 500, 10),
                            new RoomData("Люкс", 3, 750, 6),
                            new RoomData("Представительский люкс", 4, 1000, 2)
                    ),

                    new HotelData(
                            "Novy Svet Boutique-Hotel",
                            "Бутик-отель в историческом районе Новы Свет города Гродно.",
                            200, 10, "Бутик-отели",
                            "novy_svet_boutique",
                            new RoomData("Стандартный номер", 2, 200, 4),
                            new RoomData("Улучшенный номер", 2, 270, 3),
                            new RoomData("Люкс", 3, 350, 2),
                            new RoomData("Семейный номер", 4, 400, 1)
                    ),

                    new HotelData(
                            "Boutique Hotel Status",
                            "Бутик-отель в Бресте с дизайнерскими номерами.",
                            180, 10, "Бутик-отели",
                            "boutique_status",
                            new RoomData("Стандартный номер", 2, 180, 4),
                            new RoomData("Улучшенный номер", 2, 240, 3),
                            new RoomData("Семейный номер", 4, 320, 2),
                            new RoomData("Люкс", 3, 380, 1)
                    ),

                    new HotelData(
                            "Boutique Hotel Buta",
                            "Бутик-отель в центре Минска с индивидуальными интерьерами.",
                            380, 35, "Бутик-отели",
                            "boutique_buta",
                            new RoomData("Стандарт", 2, 380, 12),
                            new RoomData("Бизнес", 2, 450, 10),
                            new RoomData("Полулюкс", 2, 550, 8),
                            new RoomData("Королевский люкс", 2, 850, 5)
                    ),

                    new HotelData(
                            "VS Design Hotel",
                            "Дизайн-отель в Гродно с современными интерьерами.",
                            250, 12, "Бутик-отели",
                            "vs_design_hotel",
                            new RoomData("Стандарт", 2, 250, 4),
                            new RoomData("Улучшенный", 2, 320, 4),
                            new RoomData("Делюкс", 2, 420, 3),
                            new RoomData("Люкс", 3, 550, 1)
                    ),

                    new HotelData(
                            "Бутик-отель «Культура»",
                            "Бутик-отель в историческом центре Гродно на Советской улице.",
                            300, 14, "Бутик-отели",
                            "kultura_boutique",
                            new RoomData("Стандарт", 2, 300, 5),
                            new RoomData("Улучшенный номер", 2, 380, 5),
                            new RoomData("Делюкс", 2, 480, 3),
                            new RoomData("Люкс", 3, 650, 1)
                    ),

                    new HotelData(
                            "The Cult Boutique Hotel & Restaurant",
                            "Бутик-отель с рестораном в исторической части Гродно.",
                            280, 10, "Бутик-отели",
                            "the_cult_hotel",
                            new RoomData("Стандарт", 2, 280, 4),
                            new RoomData("Улучшенный номер", 2, 360, 3),
                            new RoomData("Делюкс", 2, 460, 2),
                            new RoomData("Люкс", 3, 600, 1)
                    ),

                    new HotelData(
                            "Smart Boutique Hotel Vitebsk",
                            "Бутик-отель в Витебске вблизи исторического центра города.",
                            220, 12, "Бутик-отели",
                            "smart_boutique_vitebsk",
                            new RoomData("Стандарт", 2, 220, 5),
                            new RoomData("Комфорт", 2, 290, 4),
                            new RoomData("Делюкс", 2, 380, 2),
                            new RoomData("Люкс", 3, 480, 1)
                    ),

                    new HotelData(
                            "Imperial Palace Hotel",
                            "Отель в Минске с классическими интерьерами и номерами повышенной комфортности.",
                            320, 30, "Бутик-отели",
                            "imperial_palace",
                            new RoomData("Стандарт", 2, 320, 12),
                            new RoomData("Улучшенный номер", 2, 400, 10),
                            new RoomData("Делюкс", 2, 520, 6),
                            new RoomData("Люкс", 3, 700, 2)
                    ),

                    new HotelData(
                            "Бутик-отель Великого княжества Сула",
                            "Размещение на территории исторического парка Великое княжество Сула.",
                            260, 10, "Бутик-отели",
                            "sula_boutique",
                            new RoomData("Стандартный номер", 2, 260, 4),
                            new RoomData("Улучшенный номер", 2, 340, 3),
                            new RoomData("Семейный номер", 4, 440, 2),
                            new RoomData("Люкс", 3, 600, 1)
                    )
            );

            productDao.hideAllByCategory("Бутик-отели");
            List<Product> existingProducts = productDao.getAllProductsSync();

            for (HotelData hotel : hotels) {
                Product product = null;

                for (Product existing : existingProducts) {
                    if (hotel.name.equals(existing.getName())) {
                        product = existing;
                        break;
                    }
                }

                int productId;

                if (product == null) {
                    product = new Product(
                            hotel.name,
                            hotel.description,
                            hotel.price,
                            hotel.quantity,
                            hotel.category,
                            hotel.imageUrl
                    );

                    product.setPublished(true);
                    productId = (int) productDao.insert(product);

                    // Добавляем новый товар в локальный список,
                    product.setId(productId);
                    existingProducts.add(product);

                } else {
                    product.setDescription(hotel.description);
                    product.setPrice(hotel.price);
                    product.setQuantity(hotel.quantity);
                    product.setCategory(hotel.category);
                    product.setImageUrl(hotel.imageUrl);
                    product.setPublished(true);

                    productDao.update(product);
                    productId = product.getId();
                }

                productDao.setPublished(productId, true);

                if (roomTypeDao.getRoomTypesByProductSync(productId).isEmpty()) {
                    for (RoomData room : hotel.rooms) {
                        roomTypeDao.insert(new RoomType(
                                productId,
                                room.name,
                                room.capacity,
                                room.price,
                                room.quantity
                        ));
                    }
                }
            }
        });
    }
}