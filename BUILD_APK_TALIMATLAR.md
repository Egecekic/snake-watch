# APK Oluşturma Talimatları

## Yöntem 1: GitHub Actions (Kolay - 5 dakika)

### Adım 1: GitHub Hesabı Oluştur (varsa atla)
https://github.com/signup

### Adım 2: Yeni Repo Oluştur
- GitHub'da "New Repository" → İsim: `snake-watch`
- "Create repository"

### Adım 3: Dosyaları Yükle
GitHub web sitesinden veya komut satırından:

```bash
# Tüm snake-watch klasörünü zip'le, GitHub'a yükle
cd snake-watch
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/KULLANICI_ADIN/snake-watch.git
git push -u origin main
```

### Adım 4: Actions'ı Çalıştır
1. GitHub'da repo sayfasına git
2. **Actions** sekmesine tıkla
3. "Build APK" workflow'unu görürsün
4. Solda "Build APK" → Sağda **"Run workflow"** butonu → **Run**
5. 2-3 dakika bekle

### Adım 5: APK'yı İndir
1. Actions sekmesinde en üstteki çalıştırmaya tıkla
2. Aşağıda **"Artifacts"** bölümü
3. `snake-watch-apk` → Download
4. İnen ZIP'i aç → `app-debug.apk`

### Adım 6: Saate Yükle
```
adb connect SAAT_IP:5555
adb install app-debug.apk
```

---

## Yöntem 2: Online APK Derleyici (Hemen)

**APK Build Service:** https://buildozer.io veya https://appetize.io

1. Proje dosyalarını zip'le
2. Upload et
3. APK indir

---

## Yöntem 3: Termux (Telefonda) - Gelişmiş

Telefona Termux uygulamasını yükle:

```bash
pkg install openjdk-17 gradle
# APK derle...
```

Not: Bu karmaşık, GitHub Actions önerilir.

---

## Hızlı Linkler

GitHub Actions Workflow: `.github/workflows/build-apk.yml` (hazır)

Bu dosya otomatik olarak:
- Java 17 kurar
- Android SDK kurar
- Gradle ile derler
- APK'yı artifact olarak sunar

**Her şey hazır, sadece GitHub'a yükle ve Actions'ı çalıştır!**
