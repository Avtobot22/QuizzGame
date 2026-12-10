# QuizzGame

Квиз для компании друзей с приложениями для Android TV и Android-телефонов. Ведущий запускает игру на телевизоре, участники подключаются с телефонов по QR-коду комнаты.

Ведущий может создать комнату на TV. На телефоне можно войти гостем по PIN или QR, отметить готовность и покинуть комнату. Игровые раунды в разработке.

## Запуск

Нужны Android Studio с JDK 21 для Gradle, Android SDK Platform 37.1 и Build Tools 36.0.0. Для запуска подойдут телефон или Android TV с Android 8.0 (API 26) и выше, либо соответствующий эмулятор.

1. Настрой доступ к GitHub Packages по инструкции ниже. Обычного клонирования достаточно.
2. Открой корень проекта в Android Studio, выбери JDK 21 для Gradle и выполни Sync.
3. Выбери `app/mobile` для телефона или `app/tv` для телевизора, укажи устройство и нажми Run.

Сборка обоих debug APK из терминала

```sh
./gradlew :app:mobile:assembleDebug :app:tv:assembleDebug
```

В Windows используй `gradlew.bat`.

## Доступ к GitHub Packages

QuizzGame скачивает [Feature Flags SDK](https://github.com/Avtobot22/feature-flags#подключение-через-github-packages) и [Android Mock Server](https://github.com/Avtobot22/android-mock-server#подключение) из GitHub Packages. Версии обоих SDK задаются в [Version Catalog](gradle/libs.versions.toml). Android Mock Server входит только в debug-сборки.

Создай personal access token (classic) со scope `read:packages` для аккаунта с доступом к пакетам. [Создать токен на GitHub](https://github.com/settings/tokens/new)

Добавь логин и токен в пользовательский файл `~/.gradle/gradle.properties` или `%USERPROFILE%\.gradle\gradle.properties` в Windows.

```properties
githubPackagesUsername=YOUR_GITHUB_LOGIN
githubPackagesPassword=YOUR_TOKEN
```

Для запуска из терминала можно передать те же значения через переменные окружения `ORG_GRADLE_PROJECT_githubPackagesUsername` и `ORG_GRADLE_PROJECT_githubPackagesPassword`. Храни токен вне рабочей копии.

### GitHub Actions и Dependabot

В настройках `Avtobot22/QuizzGame` добавь секрет `SDK_PACKAGES_TOKEN` с PAT classic от `Avtobot22` и scope `read:packages` в двух разделах **Secrets and variables**. Секрет в **Actions** нужен обычным запускам CI, секрет в **Dependabot** нужен проверке обновлений и CI для PR от Dependabot. GitHub не передаёт этот секрет в workflow для PR из стороннего форка.

## Разработка SDK из исходников

Для совместных правок приложения и SDK установи также JDK 17 и загрузи закреплённые исходники.

```sh
git submodule update --init --recursive
./gradlew -PuseLocalSdks=true :app:mobile:assembleDebug :app:tv:assembleDebug
```

Для Gradle Sync в Android Studio можно задать `useLocalSdks=true` в пользовательском `gradle.properties`. Gradle подставит проекты SDK по тем же Maven-координатам, и доступ к GitHub Packages для сборки не понадобится. Чтобы вернуться к Maven, убери свойство или передай `-PuseLocalSdks=false`.
