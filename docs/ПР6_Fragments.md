# Практическая работа №6. Фрагменты

## 1. Цель

Изучить фрагменты Android: жизненный цикл, добавление через `FragmentManager`,
передачу аргументов через `Bundle`, обмен результатами между фрагментами и
организацию навигации с бэк-стеком. Практические задания выполнены в отдельных
модулях, контрольное задание — в приложении **Cybersport Tracker**.

Все три учебных приложения собраны в одном Gradle-проекте
`practical6/FragmentsPractice` и имеют собственные `applicationId` и
launcher-activity, то есть устанавливаются и запускаются независимо:

| Модуль                  | applicationId                            | Что показывает                                  |
|-------------------------|------------------------------------------|-------------------------------------------------|
| `FragmentApp`           | `ru.mirea.pavlovve.fragmentapp`          | Список дел и номер студента из `Bundle`          |
| `FragmentManagerApp`    | `ru.mirea.pavlovve.fragmentmanagerapp`   | Список стран и детали выбранной страны           |
| `ResultApiFragmentApp`  | `ru.mirea.pavlovve.resultapifragmentapp` | Передача текста из `DataFragment` в BottomSheet  |

Номер студента по списку — **16**, он записан в
`FragmentApp/src/main/res/values/config.xml` как `my_number_student`.

## 2. Фрагменты: минимум теории

**Фрагмент** — часть пользовательского интерфейса, которая живёт внутри
Activity, но имеет собственный жизненный цикл и собственный layout. Одна
Activity может показывать один, два или несколько фрагментов одновременно —
именно поэтому на планшетах список и детали располагают рядом, а на телефоне
заменяют друг другом.

Ключевые отличия от Activity:

* фрагмент не регистрируется в `AndroidManifest.xml`;
* фрагмент создаётся кодом (`new MyFragment()`) или тегом `<fragment>`
  в XML, но динамическое добавление предпочтительнее;
* фрагмент получает контекст через `requireContext()`, а Activity — через
  `requireActivity()`; после отсоединения эти вызовы бросают исключение;
* View из `onCreateView()` существует только между `onCreateView()` и
  `onDestroyView()`, поэтому ссылки на View нужно обнулять в `onDestroyView()`.

Основные этапы жизненного цикла фрагмента:

```
onAttach → onCreate → onCreateView → onViewCreated → onStart → onResume
         → onPause → onStop → onDestroyView → onDestroy → onDetach
```

Для подписки на `LiveData` во фрагменте используется
`getViewLifecycleOwner()`, а не `this`: иначе наблюдатель переживёт уничтожение
View и получит ссылку на несуществующий интерфейс.

### 2.1 FragmentManager и транзакции

`FragmentManager` управляет фрагментами: находит их по id/тегу, выполняет
транзакции и хранит бэк-стек. Типовая транзакция:

```java
getSupportFragmentManager()
        .beginTransaction()
        .setReorderingAllowed(true)
        .replace(R.id.fragmentContainer, new TeamsFragment(), "teams")
        .addToBackStack("teams")
        .commit();
```

* `replace` удаляет текущий фрагмент из контейнера и добавляет новый;
* `add` оставляет предыдущий фрагмент в контейнере (используется, когда
  несколько фрагментов видны одновременно);
* `addToBackStack` запоминает транзакцию, и системная кнопка «Назад»
  возвращает предыдущее состояние;
* `commit()` асинхронный, `commitNow()` — синхронный (нужен редко).

Для вложенных фрагментов используется `getChildFragmentManager()`. Это
отдельный менеджер внутри фрагмента-родителя: его бэк-стек и результаты
не смешиваются с менеджером Activity.

### 2.2 Аргументы фрагмента

Фрагмент не должен иметь конструктор с параметрами: система пересоздаёт его
через пустой конструктор. Данные передаются через `Bundle` и читаются через
`requireArguments()`:

```java
public static TodoListFragment newInstance(int studentNumber) {
    Bundle arguments = new Bundle();
    arguments.putInt(ARG_STUDENT_NUMBER, studentNumber);
    TodoListFragment fragment = new TodoListFragment();
    fragment.setArguments(arguments);
    return fragment;
}

int studentNumber = requireArguments().getInt(ARG_STUDENT_NUMBER, 0);
```

`requireArguments()` бросает исключение, если аргументов нет, — это защита от
неправильного создания фрагмента.

### 2.3 Fragment Result API

С версии Fragment 1.3 обмен данными между фрагментами делается без интерфейсов
и `setTargetFragment()`:

```java
// отправитель
Bundle result = new Bundle();
result.putString("key_message", text);
getChildFragmentManager().setFragmentResult("requestKey", result);

// получатель
getParentFragmentManager().setFragmentResultListener(
        "requestKey", this,
        (requestKey, bundle) -> show(bundle.getString("key_message")));
```

Важно, что отправитель и получатель используют **один и тот же**
`FragmentManager`. Результат сохраняется в нём до момента подписки, поэтому
BottomSheet получит данные, даже если откроется позже отправки.

## 3. Задание 1. FragmentApp

### 3.1 Структура

```
FragmentApp/src/main/
├── java/ru/mirea/pavlovve/fragmentapp/
│   ├── MainActivity.java
│   └── ui/TodoListFragment.java, TodoAdapter.java, TodoTask.java
└── res/layout/activity_main.xml, fragment_todo_list.xml, item_todo.xml
```

`activity_main.xml` содержит только `FragmentContainerView` — **без**
`android:name`. Фрагмент добавляется программно, что и требует задание:

```java
if (savedInstanceState == null) {
    TodoListFragment fragment = TodoListFragment.newInstance(
            getResources().getInteger(R.integer.my_number_student));
    getSupportFragmentManager().beginTransaction()
            .replace(R.id.fragmentContainer, fragment, TAG_LIST)
            .commit();
}
```

Проверка `savedInstanceState == null` не даёт добавить второй фрагмент поверх
восстановленного после поворота экрана.

### 3.2 Список дел

`TodoListFragment` читает номер студента из аргументов, выводит его в карточке
и заполняет `RecyclerView` пятью делами. Каждое дело хранит заголовок и признак
выполнения; по нажатию на строку `TodoAdapter.toggle()` меняет состояние,
зачёркивает заголовок и обновляет прогресс:

```java
int total = adapter.getItemCount();
int done = adapter.getDoneCount();
progressView.setText(getString(R.string.progress, done, total));
progressBar.setProgress(total == 0 ? 0 : done * 100 / total);
```

На экране видны номер по списку (16), счётчик «Выполнено N из 5», полоса
прогресса и статус каждого дела.

## 4. Задание 2. FragmentManagerApp

### 4.1 Два фрагмента на одном экране

В `activity_main.xml` оба фрагмента объявлены тегом `<fragment>`:

```xml
<fragment
    android:id="@+id/countryListFragment"
    android:name="ru.mirea.pavlovve.fragmentmanagerapp.ui.CountryListFragment"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />

<fragment
    android:id="@+id/countryDetailsFragment"
    android:name="ru.mirea.pavlovve.fragmentmanagerapp.ui.CountryDetailsFragment"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
```

Список занимает верхнюю часть экрана, детали — нижнюю. Так на телефоне видны
оба фрагмента одновременно, без перехода на отдельный экран.

### 4.2 Общий ViewModel

Фрагменты не обращаются друг к другу напрямую. Выбранная страна хранится в
`CountryViewModel` уровня Activity:

```java
public class CountryViewModel extends ViewModel {
    private final MutableLiveData<Country> selectedCountry =
            new MutableLiveData<>(CountryCatalog.all().get(0));

    public LiveData<Country> getSelectedCountry() { return selectedCountry; }
    public void select(Country country) { selectedCountry.setValue(country); }
}
```

Оба фрагмента получают его одинаково:

```java
CountryViewModel viewModel = new ViewModelProvider(requireActivity())
        .get(CountryViewModel.class);
```

`CountryListFragment` при клике вызывает `viewModel.select(country)` и
подсвечивает выбранную строку, `CountryDetailsFragment` наблюдает за
`LiveData` и перерисовывает код, название, столицу, регион, население, площадь,
язык, валюту и описание. Поворот экрана не сбрасывает выбор, потому что
ViewModel переживает пересоздание Activity.

## 5. Задание 3. ResultApiFragmentApp

`DataFragment` содержит `TextInputEditText` и кнопку. По нажатию текст
кладётся в `Bundle` и отправляется через `childFragmentManager`:

```java
Bundle result = new Bundle();
result.putString(KEY_MESSAGE, text);
getChildFragmentManager().setFragmentResult(REQUEST_KEY, result);

if (getChildFragmentManager().findFragmentByTag(TAG_SHEET) == null) {
    new BottomSheetFragment().show(getChildFragmentManager(), TAG_SHEET);
}
```

`BottomSheetFragment` наследует `BottomSheetDialogFragment` и подписывается на
тот же ключ в `onCreate()`:

```java
getParentFragmentManager().setFragmentResultListener(
        DataFragment.REQUEST_KEY, this,
        (requestKey, bundle) -> {
            receivedText = bundle.getString(DataFragment.KEY_MESSAGE);
            bindReceivedText();
        });
```

Полученный текст выводится в `TextView` внутри BottomSheet, а не только в
Logcat. Ниже показан `requestKey`, чтобы было видно, по какому ключу пришли
данные. Если текст не введён, `TextInputLayout` показывает ошибку и результат
не отправляется.

## 6. Контрольное задание в Cybersport Tracker

### 6.1 Activity как хост фрагментов

`MainActivity` больше не содержит список команд напрямую. Её layout — это
`FragmentContainerView` и `BottomNavigationView` с тремя вкладками:

```
┌──────────────────────────────┐
│  FragmentContainerView       │  ← Команды / Избранное / Профиль / Детали
├──────────────────────────────┤
│ Команды │ Избранное │ Профиль│
└──────────────────────────────┘
```

Переключение вкладки заменяет фрагмент в контейнере и очищает бэк-стек, чтобы
вкладки не накапливались:

```java
private void openTab(int itemId) {
    Class<? extends Fragment> target = tabFragment(itemId);
    FragmentManager fragmentManager = getSupportFragmentManager();
    Fragment current = fragmentManager.findFragmentById(R.id.fragmentContainer);
    if (current != null && target.isInstance(current)) {
        setBottomNavVisible(true);
        return;
    }
    fragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
    fragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainer, target, null)
            .commit();
    setBottomNavVisible(true);
}
```

После поворота экрана Activity не создаёт фрагмент заново, а только
синхронизирует подсветку вкладки с восстановленным фрагментом
(`syncBottomNavWithRestoredFragment()`), поэтому состояние не теряется.

### 6.2 Экран «Команды»

`TeamsFragment` — это прежний экран списка, перенесённый из Activity. Логика
поиска, фильтров по регионам, избранного и ошибок осталась в
`TeamsViewModel`, но ViewModel берётся в области Activity:

```java
viewModel = new ViewModelProvider(requireActivity(),
        new TeamsViewModelFactory(container)).get(TeamsViewModel.class);
```

Благодаря этому список из 1587 команд, поисковый запрос и выбранный фильтр
сохраняются при переходе на «Избранное» и обратно, а также при повороте.

### 6.3 Экран «Избранное»

`FavoritesFragment` показывает команды из Room через
`AppContainer.observeFavoriteTeams()`. Для гостя выводится карточка с
предложением войти, для авторизованного пользователя — список с кнопкой
удаления из избранного. Удаление выполняется в фоновом потоке через
`RemoveTeamFromFavoritesUseCase`.

### 6.4 Экран «Профиль»

`ProfileFragment` строится на данных авторизации: `GetUserProfileUseCase`
возвращает `User`, из которого берутся ник, e-mail и логин. Дополнительно
показывается количество избранных команд (`MediatorLiveData` над списком
Room). Для гостя отображается приглашение войти, для пользователя — кнопка
«Выйти из аккаунта», которая очищает сессию и открывает `LoginActivity`.

### 6.5 Карточка команды и бэк-стек

`TeamDetailsActivity` заменена на `TeamDetailsFragment`. Переход выполняется
транзакцией с `addToBackStack`:

```java
public void openTeamDetails(int teamId) {
    setBottomNavVisible(false);
    getSupportFragmentManager().beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainer,
                    TeamDetailsFragment.newInstance(teamId), DETAILS_TAG)
            .addToBackStack(DETAILS_TAG)
            .commit();
}
```

На экране деталей нижняя навигация скрывается, кнопка «Назад» и системная
кнопка возврата вызывают `getParentFragmentManager().popBackStack()` и
возвращают к списку. Идентификатор команды передаётся во фрагмент через
`Bundle` (`ARG_TEAM_ID`) и `requireArguments()` — тот же приём, что и в
`FragmentApp`.

## 7. Сборка и проверка

Сборка учебного проекта:

```powershell
$env:JAVA_HOME="D:\Android studio\jbr"
cd practical6\FragmentsPractice
.\gradlew.bat :FragmentApp:assembleDebug :FragmentManagerApp:assembleDebug `
              :ResultApiFragmentApp:assembleDebug --console=plain
```

Сборка трекера:

```powershell
$env:JAVA_HOME="D:\Android studio\jbr"
cd D:\Cybersport-tracker-git\Cybersport-tracker-git
.\gradlew.bat :app:assembleDebug --console=plain
```

Проверка на устройстве (`AR5FVB6326004341`, Android 15):

| Что проверялось                        | Результат                                                        |
|----------------------------------------|------------------------------------------------------------------|
| `FragmentApp`, номер студента          | «Номер по списку: 16», 5 дел, 2 выполнены                        |
| Отметка дела                           | После нажатия — «Выполнено 3 из 5», дело зачёркнуто              |
| `FragmentManagerApp`, старт             | Япония: столица Токио, регион, население, площадь, язык, валюта  |
| Выбор Германии                         | Детали обновились: Берлин, Западная Европа, 84 500 000, евро     |
| `ResultApiFragmentApp`                 | В BottomSheet отображается «Privet iz DataFragment 16»           |
| Трекер, список команд                  | 1587 команд, поиск Gen → 33 команды, открывается Gen.G Esports  |
| Карточка команды                       | Состав из 8 игроков, матчи, регион/лига, кнопка «В избранное»    |
| Кнопка «Назад»                         | Возврат к списку с сохранённым поиском, нижняя навигация снова видна |
| Избранное                              | Gen.G появился в списке, счётчик в профиле стал 1                |
| Удаление из избранного                 | Список снова пуст, профиль показывает 0                          |
| Профиль                                | admin, admin@test.ru, «Авторизованный пользователь», выход       |
| Выход и повторный вход                 | Открылся экран входа, после admin@test.ru / 123456 — снова список |

Скриншоты: `docs/screens/p6_fragmentapp.png`,
`p6_fragmentmanager.png`, `p6_resultapi.png`, `p6_teams.png`,
`p6_team_details.png`, `p6_favorites.png`, `p6_profile.png`.

## 8. Вывод

В ходе работы освоены:

* создание фрагмента и его добавление через `FragmentManager` без
  `android:name`;
* передача аргументов через `Bundle` и `requireArguments()`;
* совместная работа нескольких фрагментов на одном экране и общий
  Activity-scoped `ViewModel`;
* Fragment Result API с `requestKey`, `setFragmentResult` и
  `setFragmentResultListener`;
* навигация по фрагментам с бэк-стеком и сохранением состояния;
* перенос экранов существующего приложения с Activity на фрагменты без
  потери функциональности.

Контрольное задание показало, что фрагментная архитектура упрощает повторное
использование экранов: список команд, избранное и профиль стали независимыми
фрагментами, а карточка команды открывается поверх любой вкладки и корректно
закрывается кнопкой «Назад».
