# Практическая работа №7. Navigation Component и распознавание логотипов на TensorFlow Lite

## 1. Состав работы

| Часть | Где находится | Что реализовано |
|---|---|---|
| Задание 5 | `practical7/BottomNavigationApp` | Отдельное приложение с Bottom Navigation и Navigation Component |
| Задание 6 | `practical7/NavigationDrawerApp` | Отдельное приложение с Navigation Drawer и Navigation Component |
| Контрольное задание | корневой проект `app` | Navigation Component + Bottom Navigation во всём приложении Cybersport Tracker |
| Распознавание логотипов | `data`, `app/src/main/.../presentation/logos` | Реальная TFLite-модель MobileNetV3-Small через MediaPipe ImageEmbedder |

Практические задания 5 и 6 вынесены в самостоятельный Gradle-проект
`practical7`, чтобы не смешивать их с контрольным заданием. Контрольное
задание выполнено в исходном приложении из практической работы №1.

---

## 2. Задание 5. BottomNavigationApp

Модуль: `practical7/BottomNavigationApp`.

Концепция: киберспортивный хаб с четырьмя равноправными разделами.

Разделы:

1. Главная — описание приложения и подсказка по навигации.
2. Матчи — ближайшие встречи команд.
3. Рейтинг — мировой рейтинг команд.
4. Профиль — данные игрока.

Реализация:

- `MainActivity` получает `NavController` из `NavHostFragment`;
- `BottomNavigationView` связывается с контроллером через
  `NavigationUI.setupWithNavController(...)`;
- идентификаторы пунктов меню (`menu/menu_bottom.xml`) совпадают с
  идентификаторами destinations в `navigation/nav_bottom.xml`;
- для каждой вкладки создан отдельный пункт графа, содержимое экрана
  выбирается по `destination.id`;
- обновлены цвета: тёмный графитовый фон, бирюзовый акцент, собственные
  vector-иконки вкладок и индикатор активного пункта.

Сборка проверена:

```powershell
cd practical7
$env:JAVA_HOME='D:\Android studio\jbr'
.\gradlew.bat :BottomNavigationApp:assembleDebug
```

APK: `practical7/BottomNavigationApp/build/outputs/apk/debug/BottomNavigationApp-debug.apk`.

---

## 3. Задание 6. NavigationDrawerApp

Модуль: `practical7/NavigationDrawerApp`.

Концепция: тот же киберспортивный хаб, но навигация вынесена в боковое меню.

Разделы:

1. Главная.
2. Турниры.
3. Команды.
4. О приложении.

Реализация:

- `DrawerLayout` + `NavigationView` + `MaterialToolbar`;
- `NavHostFragment` с графом `navigation/nav_drawer.xml`;
- `NavigationUI.setupActionBarWithNavController(...)` отвечает за кнопку-гамбургер,
  заголовок и стрелку «наверх»;
- `NavigationUI.setupWithNavController(navigationView, navController)` связывает
  пункты меню с destinations;
- при открытом меню системная кнопка «Назад» закрывает drawer, а не выходит из
  приложения: для этого зарегистрирован `OnBackPressedCallback`, который
  включается в `onDrawerOpened` и выключается в `onDrawerClosed`;
- обновлены цвета и иконки меню (оранжевый акцент).

Проверено на устройстве: открытие меню, переходы между разделами, закрытие
меню кнопкой Back, сохранение активности приложения после закрытия drawer.

Сборка:

```powershell
.\gradlew.bat :NavigationDrawerApp:assembleDebug
```

APK: `practical7/NavigationDrawerApp/build/outputs/apk/debug/NavigationDrawerApp-debug.apk`.

---

## 4. Контрольное задание в приложении Cybersport Tracker

### 4.1. Что было до работы

В `MainActivity` навигация выполнялась вручную через `FragmentManager`:
фрагменты заменялись транзакциями, нижняя панель обрабатывала нажатия вручную,
а экран деталей команды скрывал/показывал панель прямыми вызовами.

### 4.2. Что сделано

- Добавлены зависимости Navigation Component:
  `androidx.navigation:navigation-fragment:2.8.9` и `navigation-ui:2.8.9`.
- Создан граф `app/src/main/res/navigation/nav_main.xml`:
  - `teamsFragment` — стартовый экран;
  - `favoritesFragment`;
  - `logosFragment` — новый экран распознавания логотипов;
  - `profileFragment`;
  - `teamDetailsFragment` с аргументом `teamId`;
  - действия `action_teams_to_details` и `action_favorites_to_details`.
- `activity_main.xml` переведён на `NavHostFragment`; нижняя панель осталась
  `BottomNavigationView` и связана с `NavController` через `NavigationUI`.
- `MainActivity`:
  - получает `NavController`;
  - настраивает `AppBarConfiguration` с четырьмя top-level destinations;
  - скрывает нижнюю панель и разделитель на вложенном экране деталей;
  - реализует `onSupportNavigateUp()`.
- `TeamsFragment` и `FavoritesFragment` перешли с прямых вызовов Activity на
  `NavController.navigate(...)`.
- `TeamDetailsFragment` использует `NavController.navigateUp()` вместо
  `FragmentManager.popBackStack()`.
- В нижнее меню добавлена четвёртая вкладка «Логотипы».

Проверено на устройстве Honor (Android):

- переходы между всеми четырьмя вкладками;
- открытие карточки команды;
- скрытие нижней панели на экране деталей;
- возврат назад к списку команд с восстановлением панели;
- работа нового экрана распознавания логотипов.

---

## 5. Распознавание логотипов на TensorFlow Lite

### 5.1. Анализ рассмотренных моделей

Для задачи использовались только готовые (pretrained) TFLite-модели без
дообучения. Рассматривались варианты:

| Модель | Размер | Выход | Плюсы | Минусы / решение |
|---|---:|---|---|---|
| **MobileNetV3-Small float32** (MediaPipe ImageEmbedder) | 4,1 МБ | embedding 1024 | Быстрый CPU-инференс, малый размер, хорошие эмбеддинги | Выбрана |
| MobileNetV3-Large float32 (ImageEmbedder) | ~8,5 МБ | embedding 1280 | Выше точность признаков | Крупнее и медленнее, для 39 эталонов избыточна |
| MobileNetV2 float32 (ImageEmbedder) | ~8,9 МБ | embedding 1280 | Стабильная классическая архитектура | Больше и медленнее MobileNetV3-Small |
| EfficientNet-Lite0 float32 | ~4,7 МБ | embedding 1280 | Точнее на сложных изображениях | Заметно дороже по CPU на телефоне |
| MobileNetV1/V2 classifier (ImageNet, 1000 классов) | 3,5–4 МБ | вероятности классов | Готовая классификация | Классы ImageNet не соответствуют командам; без дообучения не подходит |
| Специализированные OCR/logo-детекторы | разное | bounding boxes | Находят логотип на фото | Не дают названия команды; требуют отдельного классификатора |

Итоговый выбор: **MobileNetV3-Small float32** из MediaPipe ImageEmbedder.

Причины:

- модель уже обучена и не требует собственного датасета;
- 4,1 МБ приемлемо для мобильного APK;
- инференс на устройстве занимает 11–19 мс на протестированном телефоне;
- выход — L2-нормированный вектор из 1024 чисел, который удобно сравнивать по
  косинусному сходству;
- MediaPipe сам выполняет ресайз, нормализацию и подготовку входа `1×224×224×3`.

### 5.2. Как работает распознавание

Файлы:

- `data/src/main/assets/mobilenet_v3_small.tflite` — модель;
- `data/src/main/assets/logo_refs/` — 40 эталонных изображений (39 тегов,
  включая официальные логотипы команд и пять встроенных демонстрационных);
- `data/src/main/assets/logo_refs/manifest.json` — соответствие файлов командам;
- `data/.../source/TfliteLogoDataSource.java` — инференс и сравнение.

Пайплайн:

1. Изображение из галереи, камеры или встроенного примера декодируется в
   `Bitmap` с ограничением размера.
2. Прозрачный фон заменяется тёмным, чтобы белые логотипы не терялись.
3. Выполняется центральный кроп 72 % — это уменьшает влияние полей и подложки.
4. Для каждого эталонного логотипа заранее считаются эмбеддинги нескольких
   вариантов: исходный, brighter/darker, поворот ±5°, лёгкое размытие.
5. Эмбеддинг выбранного изображения сравнивается со всеми эталонами через
   `ImageEmbedder.cosineSimilarity(...)`.
6. Для каждого тега берётся лучший результат, сортировка по убыванию, топ-5
   выводится в интерфейс.
7. Если лучший результат ≥ 0,88 — логотип считается распознанным, иначе
   показывается «Логотип не распознан» и ближайшие варианты.

Ключевые настройки MediaPipe:

```java
BaseOptions.builder().setModelAssetPath("mobilenet_v3_small.tflite")
ImageEmbedder.ImageEmbedderOptions.builder()
    .setBaseOptions(baseOptions)
    .setRunningMode(RunningMode.IMAGE)
    .setL2Normalize(true)
    .setQuantize(false)
    .build();
```

Зависимость: `com.google.mediapipe:tasks-vision:0.10.35`.

### 5.3. Экран приложения

Новый экран `LogosFragment` (вкладка «Логотипы»):

- выбор изображения из галереи (`ActivityResultContracts.GetContent`);
- съёмка камерой (`ActivityResultContracts.TakePicture` + `FileProvider`);
- пять встроенных примеров: NAVI, G2, FaZe, Spirit, Vitality;
- индикатор обработки;
- карточка результата: статус, команда, уверенность, топ-3 ближайших команды,
  время инференса и название модели;
- блок с описанием используемой модели.

Инференс выполняется в фоновом `ExecutorService` внутри `LogosViewModel`,
поэтому интерфейс не блокируется.

### 5.4. Результаты проверки на устройстве

Устройство: Honor `AR5FVB6326004341`.

| Изображение | Результат | Уверенность | Время |
|---|---|---:|---:|
| NAVI (встроенный пример) | NAVI | 100 % | 19 мс |
| G2 (встроенный пример) | G2 Esports | 100 % | 11 мс |

Ближайшие варианты для NAVI: NAVI 100 %, FaZe Clan 72,9 %, Team Vitality 72,7 %.
Для G2: G2 Esports 100 %, NRG 74,0 %, Team Spirit 69,0 %.

Порог 0,88 выбран после экспериментов с косинусным сходством: одинаковые
эталоны дают 1,0, варианты одного логотипа — 0,99+, а межкомандные максимумы
в тестовом наборе не превышали ~0,84.

### 5.5. Ограничения

- Модель общая (ImageNet), а не специализированная logo-модель, поэтому
  распознавание опирается на визуальное сходство с эталонами.
- Сильно искажённые, обрезанные или частично закрытые логотипы могут не
  преодолеть порог.
- Список команд ограничен содержимым `logo_refs`; для новой команды достаточно
  добавить изображение и запись в `manifest.json`.
- Камера требует разрешения и работает через системное приложение камеры.

---

## 6. Итоговые команды

```powershell
# Контрольное задание
$env:JAVA_HOME='D:\Android studio\jbr'
.\gradlew.bat :app:assembleDebug

# Практические задания 5 и 6
cd practical7
.\gradlew.bat :BottomNavigationApp:assembleDebug :NavigationDrawerApp:assembleDebug
```

Устройство для проверки:

```powershell
$adb='C:\Users\vadim\AppData\Local\Android\Sdk\platform-tools\adb.exe'
& $adb devices
& $adb install -r app\build\outputs\apk\debug\app-debug.apk
```
