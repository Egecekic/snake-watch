# Yılan - Samsung Wear Oyunu

Samsung Galaxy Watch ve diğer Wear OS saatler için yılan oyunu.

## Özellikler
- Fiziksel döner bezel (çerçeve) ile kontrol
- Saat yönünde çevir = sağa dön
- Saat yönünün tersine çevir = sola dön
- Yılan sürekli hareket eder, sadece yön değiştirirsiniz

## Kurulum

### Gereksinimler
- Android Studio Arctic Fox veya üstü
- Wear OS SDK
- Minimum API 30 (Android 11)

### Adımlar

1. Android Studio'da "Open Project" ile bu klasörü aç
2. Build → Make Project (Ctrl+F9)
3. Wear OS saatinizin USB ile bağlı veya WiFi ADB ile bağlı olduğundan emin olun
4. Run → Run 'app' (Shift+F10)

## APK Oluşturma

```
Build → Build Bundle(s) / APK(s) → Build APK(s)
```

Oluşan APK'yı saate yükleyin:
```
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Kontroller

| İşlem | Eylem |
|-------|-------|
| Saat yönünde çevir | Sağa dön (90°) |
| Saat yönünün tersine çevir | Sola dön (90°) |
| Üst düğmeye bas | Sağa dön |
| Alt düğmeye bas | Sola dön |

## Lisans
MIT
