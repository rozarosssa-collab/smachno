# Смачно

Крос-платформний клієнт тестового REST API [dummyjson](https://dummyjson.com/),
галузь - рецепти. Проєкт на Kotlin Multiplatform + Compose Multiplatform,
збирається під Android, iOS і десктоп (JVM).

## Модулі

* `shared` - спільний код: тема, ресурси, екрани, логіка;
* `androidApp` - точка входу для Android;
* `desktopApp` - точка входу для десктопа.

## Запуск

```
./gradlew :desktopApp:run
```

Для Android - конфігурація `androidApp` в Android Studio.

## Лабораторні роботи

### Лабораторна 4

* новий KMP проєкт з трьома модулями;
* кастомна тема: кольори згенеровані будівельником тем (Material Theme Builder)
  з базового кольору `#B4502B`, шрифти Unbounded (заголовки) та Inter (текст);
* бібліотека kermit для логування (`core/logging/AppLogger.kt`);
* бібліотека multiplatform-settings для налаштувань (`data/settings/AppSettings.kt`);
* екран онбордінгу на компоненті `HorizontalPager`, 4 слайди, картинки намальовані
  на `Canvas` (`ui/onboarding/`);
* локалізація двома мовами: `composeResources/values` (англійська) та
  `composeResources/values-uk` (українська).

### Лабораторна 5

* бібліотека Navigation 3 (`navigation3-ui` + `lifecycle-viewmodel-navigation3`),
  граф у `App.kt`: ключі `Onboarding` та `Login`, стек переживає поворот екрана
  завдяки `SavedStateConfiguration`;
* бібліотека Koin для ін'єкції залежностей, модулі розбиті по рівнях
  (`di/AppModule.kt`), запуск - `di/KoinInit.kt`;
* онбордінг переведено на MVI: `OnboardingAction`, `OnboardingEvent`,
  `OnboardingViewModel`; завершення онбордінгу зберігається варіантом
  використання `MarkOnboardingPassedUseCase` через `PreferencesRepository`;
* `AppViewModel` через `IsOnboardingPassedUseCase` обирає стартовий екран:
  якщо онбордінг уже проходили, застосунок одразу відкриває вхід;
* екран входу з власною MVI-архітектурою: валідація імені користувача
  (від 3 символів) і пароля (від 6), дія клавіатури в полі імені переводить
  фокус на пароль, а в полі пароля виконує вхід.

### Лабораторна 6

* бібліотеки ktor (клієнт, Auth, ContentNegotiation, Logging) та KSafe
  для безпечного зберігання токенів;
* мережевий стек авторизації: запити `LoginRequest`/`RefreshRequest`,
  відповіді `LoginResponse`/`RefreshResponse`, сервіс `AppAuthApiService`,
  репозиторій `AppAuthRepository`, варіанти використання `LoginUseCase`,
  `IsSignedInUseCase`, `SignOutUseCase`, `SignedInUsernameUseCase`;
* власний тип `Result` з `map`, `onSuccess`, `onFailure` і обгорткою
  `safeRequest`, щоб мережеві винятки не виходили за рівень даних;
* токени зберігаються через KSafe (Keystore на Android, Keychain на iOS,
  зашифрований файл на десктопі), оновлення токена підвішене на
  `refreshTokens` плагіна Auth і спрацьовує автоматично;
* екран входу з'єднано з `LoginUseCase`, помилки показуються спливним
  повідомленням через одноразові події;
* порожній домашній екран `ui/home/`;
* `AppViewModel` обирає стартовий екран з урахуванням того, чи є збережений
  токен: домашній -> вхід -> онбордінг.

API: `https://dummyjson.com`. Свої акаунти там не реєструються, тому на екрані
входу є підказка з тестовим користувачем `emilys` / `emilyspass` і кнопка
«Підставити», яка заповнює обидва поля.

### Лабораторна 7

Адаптивна розмітка онбордінгу та екрана входу на `WindowSizeClass`:

* `ui/common/WindowLayout.kt` - перевірка ширини вікна
  (`currentWindowAdaptiveInfoV2().windowSizeClass.isWidthAtLeastBreakpoint`),
  поріг `WIDTH_DP_MEDIUM_LOWER_BOUND`, тобто 600 dp;
* `ui/common/CenteredScrollColumn.kt` - колонка, яка центрує вміст, поки він
  вміщається, і прокручується, коли місця бракує;
* онбордінг: на вузькому вікні картинка, текст і керування йдуть однією
  колонкою, на широкому - картинка займає ліву половину, а текст поточного
  слайда з кнопками стоїть праворуч;
* вхід: на вузькому вікні форма по центру екрана, на широкому - ліворуч
  кольорова заставка з назвою застосунку, праворуч сама форма.

Стан екранів при цьому один і той самий, змінюється лише розмітка.

### Лабораторна 8

Домашній екран з динамічним списком рецептів, який гортається сторінками,
і адаптивна розмітка «список — деталі».

Пагінація на бібліотеці Paging 3 (`paging-common` + `paging-compose`
у `commonMain`):

* `data/recipes/service/` — сервіс просить одну сторінку парою `limit`/`skip`,
  у відповіді `RecipesResponse` приходить ще й `total`;
* `data/recipes/model/RecipePage.kt` — обгортка сторінки: рецепти, загальна
  кількість і зміщення наступної порції (`null` — даних більше немає);
* `data/recipes/AppRecipeRepository.kt` — звичайна suspend-функція, яка віддає
  `Result<RecipePage>`. Типів Paging у рівнях даних і домену немає зовсім:
  вони не знають, хто і як гортатиме список;
* `domain/recipes/ObtainRecipePageUseCase.kt` — варіант використання на одну
  сторінку, зареєстрований у Koin;
* `ui/home/RecipePagingSource.kt` — `PagingSource<Int, Recipe>` у шарі
  представлення: ключ сторінки — зміщення `skip`, помилка рівня даних
  загортається в `LoadResult.Error`, `getRefreshKey` повертає `null`,
  тобто після оновлення список читається з першої сторінки;
* `ui/home/HomeViewModel.kt` — `Pager` з `PagingConfig` (сторінка 10,
  перше завантаження 20, `prefetchDistance` 4, плейсхолдери вимкнені)
  і фабрикою, яка щоразу створює новий `PagingSource`; потік віддається
  назовні через `cachedIn(viewModelScope)`;
* `ui/home/HomeScreen.kt` — `collectAsLazyPagingItems()`, сітка зі стабільними
  ключами `itemKey { it.id }`. Стан `refresh` — індикатор або повідомлення
  з кнопкою «Спробувати ще» (`retry()`), стан `append` — індикатор чи та сама
  кнопка в підвалі списку.

Адаптивна розмітка «список — деталі» на `ListDetailPaneScaffold`
(`material3-adaptive-layout` + `material3-adaptive-navigation`):

* на широкому вікні список і картка рецепта стоять поруч, вибраний рецепт
  підсвічується кольором;
* на вузькому — видно щось одне, а повернення до списку працює і кнопкою
  на панелі, і системною кнопкою «назад»;
* `ui/home/RecipeDetailPane.kt` — права панель: оцінка з кількістю відгуків,
  час підготовки й готування, порції, калорійність, інгредієнти, кроки
  приготування і теги. Окремого запиту за деталями немає, рецепт береться
  з уже завантажених сторінок;
* кількість стовпців у списку рахується від ширини самої панелі
  (`GridCells.Adaptive`), тому сітка однаково доречна і на телефоні,
  і на половині екрана десктопа.

Список лежить за захищеною адресою `/auth/recipes`, тому заголовок
`Authorization` туди підставляє плагін Auth із збереженого токена — рецепти
видно лише після справжнього входу.

### Лабораторна 9

Локальна база даних на Room 3 (KMP): рецепти з мережі можна зберегти і
відкрити без зв'язку. Структуру таблиць виведено з JSON, який приходить
з `/auth/recipes` у лабораторній 8.

Залежності (`gradle/libs.versions.toml`, `shared/build.gradle.kts`):
`room3-runtime` 3.0.3 і `sqlite-bundled` 2.7.1 у `commonMain`, плагіни KSP
і `androidx.room3`, компілятор Room окремо для `kspAndroid`, `kspIosArm64`,
`kspIosSimulatorArm64` і `kspJvm`, каталог схем `shared/schemas`.

Шар даних (`data/local/`):

* сутності: `RecipeEntity` (таблиця `recipes`, ключ - id із dummyjson),
  `RecipeStatsEntity` (`recipe_stats`, оцінка і кількість відгуків),
  `IngredientEntity` (`ingredients`). Зовнішні ключі з `CASCADE`, індекс на
  `ingredients.recipe_id`;
* DAO: `RecipeDao` (`insert`, `delete`, `deleteById`, `observeAll`,
  `observeIds` та два запити зі зв'язками), `RecipeStatsDao`, `IngredientDao`.
  Читання - `Flow`, запис - `suspend`;
* зв'язки в запитах із `@Transaction`: `RecipeWithStats` (1:1, `@Embedded` +
  `@Relation`, оцінка може бути `null`) з `observeRecipesWithStats()` та
  `RecipeWithIngredients` (1:N, список інгредієнтів) з
  `observeRecipesWithIngredients()`;
* `AppDatabase`: `@Database(entities = [...], version = 1)`, `@ConstructedBy`,
  `expect object AppDatabaseConstructor` (реалізацію генерує Room) і
  `getRoomDatabase(builder)` з `BundledSQLiteDriver` та `Dispatchers.IO`;
* `getDatabaseBuilder()` у `androidMain`, `iosMain` і `jvmMain` - відрізняється
  лише місце файлу `smachno.db`, його віддає `platformModule` у Koin. База в
  застосунку лише одна.

Де лежить файл: Android - каталог баз застосунку, iOS - `Documents`,
десктоп - `~/.smachno/smachno.db`. Щоб почати з нуля, достатньо його видалити.

Репозиторій і варіанти використання:

* `domain/recipes/SavedRecipeRepository.kt` + реалізація
  `data/recipes/AppSavedRecipeRepository.kt`. Збереження пише три таблиці
  однією транзакцією (`withWriteTransaction`), видалення спирається на каскад;
* `ObserveSavedRecipesUseCase`, `ObserveSavedRecipeIdsUseCase`,
  `SaveRecipeUseCase`, `RemoveSavedRecipeUseCase`;
* два запити зі зв'язками зливаються в картку `SavedRecipe` у
  `data/local/mapper/RecipeMapper.kt`; береться перетин рецептів з обох
  запитів, щоб між двома оновленнями не мигала картка з порожнім складом.

Інтерфейс:

* нижня навігація з двома сторінками: «Рецепти» - результат HTTP-запиту
  з лабораторної 8, «Збережені» - результат запиту до бази;
* біля кожної картки з мережі стоїть серце: заповнене - рецепт у базі,
  контурне - ні. Натиск зберігає рецепт, повторний натиск видаляє його;
  іконка береться з множини `savedIds`, яку `HomeViewModel` отримує з
  `observeIds()`, тому після перезапуску вона одразу правильна;
* на другій вкладці картки з назвою, оцінкою, часом, порціями, калорійністю і
  складом; серце там прибирає рецепт, а стан прокрутки списку з мережі при
  перемиканні вкладок не губиться.

Тести (`shared/src/jvmTest`, справжній SQLite в пам'яті): DAO і каскади,
зв'язки 1:1 та 1:N, транзакційне збереження в репозиторії, злиття карток,
збирання графа Koin, а також `HomeViewModel` разом з базою - від натиску на
серце до нового стану екрана.

```
./gradlew :shared:jvmTest
```

### Лабораторна 10

Міграції бази Room: схема росте від версії 1 до 4, а дані, створені в старих
версіях, лишаються на місці. Правило: одна зміна - одна версія - один коміт
зі своїм файлом схеми `shared/schemas/.../<N>.json`.

| Версія | Зміна | Міграція |
|---|---|---|
| 1 → 2 | у `recipes` новий обов'язковий стовпець `source` зі значенням `dummyjson` | автоматична |
| 2 → 3 | `recipes.calories` перейменовано на `calories_per_serving` | автоматична + `AutoMigrationSpec` |
| 3 → 4 | `ingredients.text` розділено на `name` і `note` | ручна `MIGRATION_3_4` |

**1 → 2, новий стовпець.** `@ColumnInfo(name = "source", defaultValue = "dummyjson")`,
`version = 2`, `AutoMigration(from = 1, to = 2)`. Стовпець обов'язковий, тож без
значення за замовчуванням міграція неможлива: Room не знав би, що писати в
уже наявні рядки. На другій вкладці під карткою з'явився рядок «Джерело».

**2 → 3, перейменування.** Спершу `AutoMigration(2, 3)` без специфікації - збірка
падає з повідомленням `AutoMigration Failure: Please declare an interface
extending 'AutoMigrationSpec', and annotate with the @RenameColumn or
@DeleteColumn annotation`: Room не відрізняє перейменування від пари «видалити
стовпець, додати новий», а це втрата даних. Виправлення -
`@RenameColumn(...) class Migration2To3 : AutoMigrationSpec`
(`data/local/Migrations.kt`) і `AutoMigration(from = 2, to = 3, spec = Migration2To3::class)`.

**3 → 4, перенесення даних.** Рядок інгредієнта з мережі
(`"Fresh mozzarella cheese, sliced"`) ділиться за першою комою на `name`
(`Fresh mozzarella cheese`) і `note` (`sliced`). Room таке автоматично не вміє,
тому `MIGRATION_3_4` пише SQL вручну:

1. `CREATE TABLE ingredients_new` - текст береться з `4.json`;
2. `INSERT INTO ingredients_new ... SELECT` з перетворенням (`instr`, `substr`,
   `trim`); `id` і `recipe_id` переносяться без змін;
3. `DROP TABLE ingredients`, `ALTER TABLE ingredients_new RENAME TO ingredients`;
4. `CREATE INDEX index_ingredients_recipe_id`.

Міграцію зареєстровано в `getRoomDatabase()`: `builder.addMigrations(MIGRATION_3_4)`.
Автоматичні міграції 1 → 2 → 3 підхоплюються з анотації `@Database`, тому
база будь-якої версії від 1 доходить до 4 одним ланцюжком. Те саме правило поділу
існує і в Kotlin (`splitIngredient()` для нових рецептів), тест порівнює їх.

**Тести** (`MigrationTest`, база старої версії будується з експортованих JSON
через `MigrationTestHelper`):

* `migrate1To2_oldRowsGetTheDefaultSource` - старі рядки отримали значення за замовчуванням;
* `migrate2To3_renamedColumnKeepsItsValuesAndRelations` - значення в перейменованому стовпці та зв'язані рядки на місці;
* `migrate3To4_splitsTextIntoNameAndNote_keepsKeysAndLinks` - текст розділено, `id` не змінились, зв'язки з `recipes` збереглись, тимчасової таблиці немає;
* `migrate3To4_followsTheSameRuleAsSplitIngredient` - SQL і Kotlin ділять однаково;
* `migrateAll_from1To4_keepsEverythingCreatedInVersion1` - наскрізний тест від версії 1 до 4;
* `appConfiguration_opensVersion1File_andTheNewVersionKeepsWorking` - файл версії 1
  відкривається через `getRoomDatabase()` і справжні DAO, після міграції
  працюють каскад і автоінкремент. Прибрати `addMigrations(MIGRATION_3_4)` -
  тест падає з `IllegalStateException`.

**Перевірити руками на десктопі.** Зберегти кілька рецептів на гілці `lab-09`
(файл `~/.smachno/smachno.db`), перемкнутись на `lab-10` і запустити знову без
видалення файла: збережені рецепти на місці, з'явився рядок «Джерело:
dummyjson», а склад показано як і раніше. Назад на нижчу версію з тим самим
файлом переходити не можна: Room відмовиться відкривати базу новішої версії,
тому перед поверненням файл треба видалити.

```
./gradlew :shared:jvmTest
./gradlew :shared:jvmTest --tests "*MigrationTest*"
```

### Лабораторна 11

Unit-тести та інструментальні тести.

- **Mappers** - `RecipeMapperTest` (перетворення `Recipe` у записи трьох таблиць і
  назад, поділ інгредієнта на назву й уточнення) та `RecipePageMappingTest`
  (відповідь сервера у сторінку списку, функція `Result.map`).
- **ViewModel** - тести всіх чотирьох моделей: `AppViewModelTest`,
  `OnboardingViewModelTest`, `LoginViewModelTest`, `HomeViewModelTest`.
  Замість мережі й бази - підробні репозиторії з `Fakes.kt`.
- **Інструментальні тести бази** - `shared/src/androidDeviceTest`,
  `RecipeDatabaseInstrumentedTest`: запис і читання з трьох таблиць, збереження
  даних після повторного відкриття файлу, відсутність дублікатів, каскадне видалення.

```bash
./gradlew :shared:jvmTest
```

Для інструментальних потрібен запущений емулятор або телефон:

```bash
./gradlew :shared:connectedAndroidDeviceTest
```
