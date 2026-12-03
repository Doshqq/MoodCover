# Проект 4. MoodCover

Генератор атмосферных PNG-изображений на основе алгоритма **fractal flame**
и идеи **Chaos Game**. Такие картинки музыкальный сервис мог бы использовать
для обложек плейлистов или экрана «сейчас играет»:

```text
mood-cover --width 1920 --height 1080 --iterations 2500 --seed 42 --output result.png
```

Сначала делается однопоточный рендерер, который по конфигу рисует изображение.
Затем многопоточная версия и benchmark, который честно показывает, насколько
она быстрее.

Главное в этом проекте — не картинки, а **многопоточность на честной задаче**.
Генерация упирается в процессор: сделать корректную однопоточную версию,
распараллелить её без гонок и, самое важное, **измерить** результат.

Статья про алгоритм: <https://flam3.com/flame_draves.pdf>

Задание разбито на три merge request'а. Делай их по очереди.

---

## Быстрый старт

```bash
./gradlew run     # запустить программу
./gradlew check   # тесты и линтеры — ровно то, что проверяет CI
```

Нужен **JDK 25 или новее**. Gradle ставить не нужно — в проекте лежит `gradlew`,
он скачает нужную версию сам.

## Где что лежит

| Файл | О чём |
|---|---|
| [TASK.md](TASK.md) | Задание: этапы MR1–MR3, обязательные тесты, баллы |
| [HELP.md](HELP.md) | Работа с шаблоном: установка, команды, IDEA, линтеры, как сдавать |

Свой код складывай в `src/main/java/academy/moodcover/`.

**Этот файл — твой.** Опиши здесь, что получилось, как это запускать и какие
решения ты принял. Обновление README входит в чеклист каждого merge request'а.

## MR1

- Однопоточный пайплайн
- **CLI:** `Main` только запускает `CommandLineArgs`; опции `--width`, `--height`, `--iterations`, `--samples`, `--seed`, `--output`, плюс `--help/--version`.
- **Детерминизм:** один `SplittableRandom(seed)` задаёт Chaos Game; transforms приходят из конфига, а не из `TransformGenerator`.
- **Рендер:** `ChaosGame` делает 20 warm-up шагов, затем `samples` траекторий по `iterationCount` шагов; `Histogram` копит hits и цвет, `ToneMapper` применяет log/gamma.

## MR2

- **Конфиг:** пакет `academy.moodcover.config` — `JsonConfig` через Jackson, `CliOverrides`, `ConfigResolver` с приоритетом CLI -> JSON -> preset/defaults.
- **Пресеты и палитры:** `chill/energy/focus/party` задают размер, iterations, samples, palette и functions; `warm/cold/neon/pastel/mono` раздают цвета трансформациям по кругу.
- **CLI:** `--config`, `--preset`, `--palette`, `--functions name:weight,...`, `--affine-params a,b,c,d,e,f;...`, числовые опции и `--threads`; ошибки валидации выводятся как `Error: ...`.
- **Сборка:** `AppConfig.toRenderConfig` создаёт `Transform`: variation по имени, weight по умолчанию `1.0`, affine из `affineParams` или случайный contractive, цвет из палитры.

## MR3

- **Потоки:** `Renderer.render(config, random, threads)` делит `samples` на contiguous-чанки; у каждого потока своя `Histogram` и `SplittableRandom`, слияние через `Histogram.addAll` в конце — общей записи во время игры нет.
- **Детерминизм:** для фиксированных конфига, seed и числа потоков seed'ы воркеров выводятся из одного `RandomGenerator`, поэтому результат воспроизводим; при другом числе потоков PNG может отличаться.
- **Benchmark:** `mood-cover benchmark --config config.json --threads 1,2,4,8 --output benchmark.md` пишет Markdown-отчёт с конфигом, seed, временем и speedup для каждого числа потоков и путями к PNG `benchmark-threads-N.png`.
