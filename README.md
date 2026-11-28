# ShopApp — лабораторні роботи з дисципліни «Розробка мобільних застосунків»

**Виконав:** Бойко Владислав, група КТ-23
**Стек:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, Room 3, Retrofit 3

Застосунок інтернет-магазину з вкладками **Каталог**, **Кошик**, **Профіль**, **Склад**.

## Лабораторна робота №1. Налаштування Android Studio, перший проєкт

Проєкт створено на основі шаблону **Navigation UI Activity**. Елементи навігації замінено на власні (`enum class ShopTab`). Застосовано власну тему (помаранчевий + бірюзовий).

| Вкладка | Розмітка | Мітка і кнопка | Збереження стану |
|---|---|---|---|
| Каталог | `Column`, зверху зліва | Назва магазину й текст акції, кнопка «Акція дня» змінює текст | `rememberSaveable` |
| Кошик | `Box` + картка по центру, круглі кнопки 64 dp | Кількість товару й сума, кнопки «−» і «+» | `remember` і `rememberSaveable` |
| Профіль | `Column`, внизу справа, кнопка на 70 % ширини | Бонуси й рівень покупця, кнопка «Отримати бонус +50» | `ViewModel` |

**Поворот екрана:** у кошику кількість на `remember` скидається до 1, на `rememberSaveable` зберігається. Бонуси в профілі (ViewModel) зберігаються і при повороті, і при перемиканні вкладок.

## Лабораторна робота №2. Навігація

На вкладці **Каталог** — `NavHost` з двома підекранами (`navigation/CatalogNavHost.kt`):

| Підекран | Маршрут | Вміст |
|---|---|---|
| Головний | `catalog_home` | Розмітка з ЛР1 + кнопка **«Товар дня →»** |
| Картка товару | `product/{productId}` | Велике «фото», опис, ціна, кнопка «Додати в кошик» |

Перехід вперед — `navController.navigate("product/$id")` (з аргументом), назад — кнопка «← До каталогу» (`popBackStack()`), системна кнопка або жест.

## Лабораторна робота №3. Список LazyColumn

Під кнопками головного підекрану каталогу — `LazyColumn`, що займає весь вільний простір (`Modifier.weight(1f)`).

- **Моделі** (`model/Product.kt`, `model/CatalogItem.kt`): `Product`, `PromoBanner`, `CategoryStrip` — спільний `sealed interface CatalogItem`.
- **Репозиторій** `data/ShopRepository.kt` з тестовими даними → **ViewModel** `viewmodel/CatalogViewModel.kt`.
- **Розмітки** (`ui/components/CatalogList.kt`): `ProductCard`, `PromoBannerCard`, `CategoryStripRow` — **горизонтальний `LazyRow` у вертикальному списку** (додаткове завдання).
- Натискання на товар відкриває його картку (навігація з ЛР2).

## Лабораторна робота №4. Room

Вкладка **Склад** — локальна БД SQLite `shop.db` на **Room 3** (`room3-runtime` 3.0.3, KSP, `AndroidSQLiteDriver`).

| Таблиця | Стовпці | Зв'язок |
|---|---|---|
| `categories` | `id` (PK), `name` (унікальний) | батьківська |
| `products` | `id` (PK), `categoryId` (FK), `name`, `price`, `quantity`, `remoteId` | `categoryId → categories.id`: **ON DELETE RESTRICT**, **ON UPDATE CASCADE** |

- **Додавання:** «+ Категорія», «+» у категорії (діалог: назва, ціна, кількість).
- **Зміна:** «✎» (перейменування категорії / редагування товару), «−» / «+» — кількість на складі.
- **Видалення:** «✕». Категорію з товарами видалити не можна — спрацьовує `ON DELETE RESTRICT`, користувач бачить повідомлення.
- **Спільний список:** `JOIN` двох таблиць у DAO → `combine` у `WarehouseViewModel` → категорія (кількість і вартість товарів), під нею товари.

## Лабораторна робота №5. Зовнішнє API

Кнопка **«⇣ Імпорт з API»** на вкладці «Склад» завантажує товари з **DummyJSON** через **Retrofit + Gson**:
`GET https://dummyjson.com/products?limit=20&select=title,category,price,stock`

- `network/DummyJsonApi.kt` — запит з параметрами `@Query`; `network/ProductDto.kt` — DTO (`ProductsResponseDto`, `RemoteProductDto`) і перетворення в `ProductEntity`; `network/NetworkModule.kt` — Retrofit.
- `WarehouseRepository.importFromApi()` створює відсутні категорії, видаляє раніше імпортовані товари (`remoteId IS NOT NULL`) і зберігає нові — без дублікатів.
- Імпортовані товари відображаються в спільному списку з позначкою «з API».
- У `AndroidManifest.xml` — дозвіл `INTERNET`.
