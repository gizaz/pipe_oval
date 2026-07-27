# Оценка ремонтопригодности труб

Android-приложение на Kotlin + Jetpack Compose для расчетной оценки дефектов труб.

## Методы в приложении

- Овальность
- Поверхностные дефекты
- Вмятины

На первом экране отображается список методов оценки. Каждый метод открывает отдельный экран ввода данных, расчета и вывода результата.

## Где находится логика

- `app/src/main/java/com/example/pipeassessment/MainActivity.kt` - экраны приложения, поля ввода, кнопки и карточки результатов.
- `app/src/main/java/com/example/pipeassessment/OvalityCalculator.kt` - расчет овальности.
- `app/src/main/java/com/example/pipeassessment/SurfaceDefectCalculator.kt` - расчет поверхностных дефектов.
- `app/src/main/java/com/example/pipeassessment/DentCalculator.kt` - расчет вмятин.
- `app/src/main/res/drawable/` - иконка, фон главного экрана и логотип.
- `scripts/android-env.cmd` и `scripts/android-env.ps1` - настройка путей Android SDK, Java и Python.

Подробные пояснения по расчетам находятся в файле:

```text
docs/CALCULATIONS.md
```

## Сборка APK

Открой командную строку в папке проекта:

```bat
cd "C:\Users\user\Documents\Android app"
scripts\android-env.cmd
gradlew.bat assembleDebug
```

Готовый APK:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## Среда

Скрипт `scripts/android-env.cmd` прописывает:

- `ANDROID_HOME`
- `ANDROID_SDK_ROOT`
- `JAVA_HOME`
- `PYTHON_HOME`
- пути к `java`, `adb`, `python`, `py`

Проверка:

```bat
java -version
adb version
python --version
py --version
```
