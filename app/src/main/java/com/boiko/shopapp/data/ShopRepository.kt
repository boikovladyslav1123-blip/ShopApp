package com.boiko.shopapp.data

import com.boiko.shopapp.model.CatalogItem
import com.boiko.shopapp.model.CategoryStrip
import com.boiko.shopapp.model.Product
import com.boiko.shopapp.model.PromoBanner

/**
 * ЛР3. Репозиторій каталогу з тестовими даними.
 * Для ViewModel це єдине джерело даних — пізніше його можна замінити на БД чи мережу.
 */
class ShopRepository {

    private val products = listOf(
        Product(1, "Навушники Sonic X", "Аудіо", 1299.0, 4.7, "Бездротові навушники з шумозаглушенням і 30 годинами роботи."),
        Product(2, "Колонка BoomBox Mini", "Аудіо", 899.0, 4.4, "Компактна Bluetooth-колонка із захистом від води IPX7."),
        Product(3, "Павербанк 20 000 мА·год", "Аксесуари", 749.0, 4.8, "Швидка зарядка 22,5 Вт, два порти USB-A і один USB-C."),
        Product(4, "Чохол для смартфона", "Аксесуари", 299.0, 4.2, "Силіконовий чохол з мікрофіброю всередині."),
        Product(5, "Смарт-годинник Pulse", "Гаджети", 2499.0, 4.6, "Пульсометр, крокомір, сповіщення та 7 днів автономності."),
        Product(6, "Фітнес-браслет Move", "Гаджети", 999.0, 4.3, "Легкий браслет з моніторингом сну та тренувань."),
        Product(7, "Кабель USB-C 2 м", "Аксесуари", 199.0, 4.5, "Плетений кабель з підтримкою швидкої зарядки 60 Вт."),
        Product(8, "Мікрофон StreamCast", "Аудіо", 1899.0, 4.9, "USB-мікрофон для стрімів і подкастів з кардіоїдною діаграмою."),
    )

    fun getCatalog(): List<CatalogItem> = listOf(
        PromoBanner(100, "Чорна п'ятниця", "Знижки до −40 % на аудіо", 0xFFE65100),
        CategoryStrip(200, "Категорії", listOf("Аудіо", "Аксесуари", "Гаджети", "Ігри", "Фото", "Дім")),
        products[0],
        products[1],
        products[2],
        PromoBanner(101, "Безкоштовна доставка", "При замовленні від 1000 ₴", 0xFF00796B),
        products[3],
        products[4],
        products[5],
        CategoryStrip(201, "Популярні бренди", listOf("Sonic", "Pulse", "BoomBox", "Move", "StreamCast")),
        products[6],
        products[7],
    )

    fun getFeaturedProduct(): Product = products[4]

    fun findProduct(id: Int): Product? = products.firstOrNull { it.id == id }
}
