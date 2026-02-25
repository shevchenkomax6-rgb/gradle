# 🔧 Turbocharger Mod — Minecraft Fabric 1.20.1

## Як встановити

1. Встанови **Fabric Loader 0.14.22** для Minecraft 1.20.1
2. Встанови **Fabric API** (`fabric-api-0.87.2+1.20.1.jar`)
3. Поклади `turbocharger-mod-1.0.0.jar` в папку `mods/`
4. Запусти гру!

> Щоб зібрати з вихідного коду: виконай `./gradlew build` — файл `.jar` з'явиться в `build/libs/`

---

## 🚀 Як працює турбіна

### Крафт
Рецепт: **Залізний блок** (3×3 залізних злитки), але **по центру — залізний самородок** (nugget):

```
[ I ][ I ][ I ]
[ I ][ N ][ I ]
[ I ][ I ][ I ]

I = Залізний злиток
N = Залізний самородок
```

### Механіка
| Дія | Ефект |
|---|---|
| Тримай турбіну в руці + ПКМ | Активується турбіна |
| Рухаєшся вперед/вбік | Кожну секунду: швидкість, гучність, тряска × +0.1 |
| Максимум | × 2.0 |
| Зупинився (x/z → 0) | Все скидається |
| Стрибки | **Не рахуються за зупинку!** |

### HUD
Зверху по центру екрана:
- `Турбо: 1.5x` — поточний множник
- Кольорова шкала:
  - 🟢 Зелена = 1.0–1.4x
  - 🟡 Жовта = 1.5–1.9x
  - 🔴 Червона = 2.0x (максимум)

---

## Файлова структура

```
src/main/java/com/turbomod/
  TurboMod.java              ← Реєстрація предмету
  TurboModClient.java        ← Клієнтська частина
  item/
    TurbochargerItem.java    ← Вся логіка турбіни
  mixin/
    InGameHudMixin.java      ← HUD з турбо-шкалою

src/main/resources/
  fabric.mod.json
  turbomod.mixins.json
  assets/turbomod/
    textures/item/turbocharger.png   ← Твоя текстура
    models/item/turbocharger.json
    lang/uk_ua.json
    lang/en_us.json
  data/turbomod/recipes/
    turbocharger.json                ← Крафт рецепт
```
