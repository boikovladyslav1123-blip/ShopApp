package com.boiko.shopapp.model

/**
 * ЛР3. Моделі даних каталогу.
 * Усі типи реалізують спільний інтерфейс, тому зберігаються в одному списку,
 * а для кожного типу в LazyColumn використовується своя розмітка.
 */
sealed interface CatalogItem {
    /** Унікальний ключ елемента в списку */
    val key: String
}

/** Рекламний банер акції */
data class PromoBanner(
    val id: Int,
    val title: String,
    val subtitle: String,
    val color: Long
) : CatalogItem {
    override val key: String get() = "banner_$id"
}

/** Стрічка категорій — горизонтальний список у вертикальному (завдання 9) */
data class CategoryStrip(
    val id: Int,
    val title: String,
    val categories: List<String>
) : CatalogItem {
    override val key: String get() = "strip_$id"
}
