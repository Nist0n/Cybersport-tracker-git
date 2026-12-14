# Практическая работа №7

Отдельный Gradle-проект с двумя приложениями:

- `BottomNavigationApp` — Navigation Component + Bottom Navigation;
- `NavigationDrawerApp` — Navigation Component + Navigation Drawer.

## Сборка

```powershell
$env:JAVA_HOME='D:\Android studio\jbr'
.\gradlew.bat :BottomNavigationApp:assembleDebug :NavigationDrawerApp:assembleDebug
```

APK появятся в:

- `BottomNavigationApp/build/outputs/apk/debug/BottomNavigationApp-debug.apk`
- `NavigationDrawerApp/build/outputs/apk/debug/NavigationDrawerApp-debug.apk`

## Что проверять

`BottomNavigationApp`: четыре вкладки (Главная, Матчи, Рейтинг, Профиль),
переключение через нижнюю панель, выделение активного пункта.

`NavigationDrawerApp`: боковое меню (Главная, Турниры, Команды, О приложении),
открытие по кнопке-гамбургеру, закрытие системной кнопкой «Назад» без выхода
из приложения.

Подробный отчёт: `../docs/PR7_Navigation_TFLite.md`.
