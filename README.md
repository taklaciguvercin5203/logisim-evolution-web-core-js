# logisim-evolution-web-core-js

**Logisim-evolution 5.1.0** çekirdeğini [TeaVM](https://teavm.org/) ile tek dosya JavaScript çıktısına derleyen ve tarayıcıda çalışan minimal bir devre tasarım/simülasyon arayüzü sunan proje.

> Simülasyon mantığının tamamı gerçek Logisim-evolution Java çekirdeğinde (`Circuit`, `CircuitMutation`, `CircuitState`, `Propagator`) çalışır. `web/app.html` ve `web/app.js` yalnızca yerleştirme, çizim ve kullanıcı etkileşimini üstlenir arayüz özürlüsü olduğum için şiddetle arayüz geliştirmesi tavsiye edilir.

## Özellikler

- Logisim-evolution 5.1.0 simülasyon çekirdeğinin TeaVM (`0.16.0-SNAPSHOT`) ile tarayıcıya ve Node.js'e uygun tek bir JS dosyasına derlenmesi
- Başlıksız (headless) çalışma: `Simulator.automaticSimulationThread = false` ayarı ile arka plan thread'i kapatılır, böylece TeaVM olay döngüsü tarayıcıyı veya Node.js sürecini kilitlemez
- JSON tabanlı ince `@JSExport` API (`logisimweb.LogisimCore`)
- Masaüstü ve mobil uyumlu minimal HTML/Canvas arayüzü (`web/app.html`):
  - Giriş/çıkış pini ve kapı yerleştirme
  - 10 birimlik ızgaraya (grid) oturma
  - Kablo çizimi ve çakışmadan kaçınan dik (yatay/dikey) yönlendirme
  - Giriş pinlerine tıklayarak `0`/`1` değiştirme ve anlık simülasyon
  - Sürükle-bırak taşıma, orta tuşla kaydırma (pan), `Ctrl` + tekerlek veya düğmelerle yakınlaştırma (`25%`–`400%`)
  - Sağ tık özellikler paneli (`facing`, `size`, `inputs`, `width`, `label`, `type`, `behavior`, `out`, `xor`, `initial` vb. — bileşene göre)
  - Açık/koyu tema desteği (`prefers-color-scheme`)
  - Örnek devre yükleme ve temizleme
- Hızlı doğrulama sayfası (`web/index.html`) ve tek komutluk test script'i (`verify.sh`)
- `gzip` sıkıştırmalı ve önbelleksiz (no-cache) geliştirme sunucusu (`serve.sh` / `serve.py`)
- Mevcut JS çıktısı (`build/generated/teavm/js/logisim-evolution-web-core-js.js`): **733.713 B ham (~717 KB)** / **243.587 B `gzip -9` (~238 KB)**

## Gereksinimler

- [Logisim-evolution](https://github.com/logisim-evolution/logisim-evolution) 5.1.0 sürümü
- **Java 21** (Gradle toolchain `JavaLanguageVersion.of(21)`)
- **Gradle Wrapper** (`./gradlew`, proje Gradle `9.7.1` ile yapılandırılmıştır)
- **TeaVM `0.16.0-SNAPSHOT`** artefaktları (`settings.gradle.kts` ve `build.gradle.kts`, `mavenLocal()` deposunu kullanır; snapshot bağımlılıklarının yerel Maven deposunda kurulu olması gerekir)
- Önceden derlenmiş Logisim-evolution 5.1.0 sınıfları: `logisim-evolution-5.1.0/build/classes/java/main` (repoda mevcuttur)
- **Python 3** (`serve.py`, `serve.sh` ve `verify.sh` için)
- **Node.js** (`verify.sh` içindeki truth-table ve spin testleri için)

## Hızlı Başlangıç

### 1. Derleme ve test sunucusu

```bash
./serve.sh
```

Bu komut gerekirse `./gradlew generateJavaScript` çalıştırır, çıktıyı arayüzün beklediği `build/generated/teavm/js/logisim-web-core.js` adına kopyalar ve `8000` portunda sunucuyu başlatır.

Diğer seçenekler:

```bash
./serve.sh 8080        # Farklı port
./serve.sh --no-build  # Derlemeyi atlayarak doğrudan sun
```

Tarayıcı adresleri:

- Devre tasarım arayüzü: `http://localhost:8000/web/app.html`
- Çekirdek doğrulama sayfası: `http://localhost:8000/web/`
- Aynı ağdaki telefon için script çıktısında yerel LAN IP adresi de yazdırılır.
- Android USB için: `adb reverse tcp:8000 tcp:8000`

### 2. Manuel derleme

```bash
./gradlew generateJavaScript
cp build/generated/teavm/js/logisim-evolution-web-core-js.js build/generated/teavm/js/logisim-web-core.js
```

> **Not:** TeaVM çıktıyı `settings.gradle.kts` içindeki proje adıyla (`logisim-evolution-web-core-js.js`) üretir; `web/app.html` ve `web/index.html` ise `logisim-web-core.js` yolunu yükler. `serve.sh` ve `verify.sh` bu kopyalamayı otomatik yapar.

### 3. Otomatik doğrulama

```bash
./verify.sh
```

Şu 5 kontrolü sırayla çalıştırır:
1. `./gradlew generateJavaScript` derlemesi ve `logisim-web-core.js` kopyası
2. Node.js üzerinden `selfTest()` doğruluk tablosu kontrolü (`NOT truth table: 0→1, 1→0`)
3. **Spin testi:** Node.js sürecinin 8 saniye içinde kendiliğinden sonlanması
4. `web/app.html` içinde açılış perdesi (`id="boot"`) ile script sıralamasının doğrulanması
5. Ham ve `gzip -9` boyut ölçümü

### 4. Diğer Gradle görevleri

```bash
./gradlew runJava              # Aynı LogisimCore mantığını JVM üzerinde çalıştırır
./gradlew printTeavmClasspath  # TeaVM classpath içeriğini yazdırır
```

`build.gradle.kts` ayrıca `wasmGC` hedefi için de `mainClass = "logisimweb.LogisimCore"` yapılandırması içerir. Optimizasyon seviyesi `js` hedefinde `OptimizationLevel.BALANCED` olarak ayarlanmıştır (`build.gradle.kts` içindeki ölçüm notuna göre `AGGRESSIVE` seviyesinden daha küçük çıktı üretir).

## Proje Yapısı

```text
.
├── build.gradle.kts             # TeaVM + stub/shim/filter Gradle yapılandırması
├── settings.gradle.kts          # Gradle proje adı ve plugin repoları (mavenLocal)
├── serve.sh / serve.py          # Gzip + no-cache destekli yerel HTTP sunucusu
├── verify.sh                    # Derleme, truth-table, spin, arayüz ve boyut kontrolü
├── LICENSE                      # MIT Lisansı (bu depo / sarmalayıcı kod)
├── logisim-evolution-5.1.0/     # Gömülü Logisim-evolution 5.1.0 kaynağı ve sınıfları (GPL-3.0)
├── src/
│   ├── main/java/
│   │   ├── logisimweb/
│   │   │   └── LogisimCore.java # @JSExport ile dışa açılan JSON API
│   │   └── com/cburch/logisim/std/gates/
│   │       └── GateOptions.java # Paket-görünür kapı niteliklerini açan köprü sınıf
│   ├── shim/java/               # 7 adet Logisim sınıfı yer tutucusu (GUI/thread kesici)
│   └── stub/java/               # 115 adet JDK/kütüphane stub sınıfı (--release 8)
├── web/
│   ├── app.html                 # Devre tasarım arayüzü
│   ├── app.js                   # Canvas çizimi, yönlendirme ve çekirdek çağrıları
│   └── index.html               # selfTest() doğrulama sayfası
└── build/
    └── generated/teavm/js/
        └── logisim-evolution-web-core-js.js
```

## Mimari: 3 Katmanlı TeaVM Köprüsü

1. **JDK / Kütüphane Stub'ları (`src/stub/java/`, 115 dosya, `--release 8`):**
   JDK 21 modül kısıtlamalarını aşmak ve TeaVM'in JDK kütüphanelerinde bulunmayan sınıfları sağlamak için boş/minimal stub'lar içerir:
   - `java.awt` (49), `javax.swing` (28), `javax.xml` (9), `org.w3c.dom` (6), `com.formdev.flatlaf` (7)
   - `java.util.concurrent` (8), `java.util.prefs` (4), `java.beans` (2), `java.lang.ExceptionInInitializerError` (1), `javax.imageio.ImageIO` (1)

2. **Logisim Shim'leri (`src/shim/java/`, 7 dosya, `--release 8`):**
   Ağır GUI başlatma, dosya tarama ve arka plan thread'lerini devre dışı bırakır. `prepareLogisimCore` görevi, çakışmayı önlemek için bu sınıfları `build/classes/logisim-core-filtered` kopyasından fiziksel olarak çıkarır:
   - `Builtin` — yalnızca `BaseLibrary`, `GatesLibrary` ve `WiringLibrary` yüklenir
   - `IconsUtil` — ikon yüklemez (`null` döner)
   - `BoardList` ve `FpgaBoards` — boş FPGA kart listesi
   - `SocSimulationManager` — devre dışı bırakılmış SoC yöneticisi
   - `LogisimFile$AutosaveThread` — `start()` bilinçli olarak no-op'tur (event loop kilitlenmesini önler)
   - `LocaleManager` — `.properties` yüklemez, çeviri anahtarını olduğu gibi döner

3. **Web API Katmanı (`src/main/java/`):**
   - `GateOptions`: Logisim'in paket-görünür `GateAttributes` ve `NotGate` sabitlerini `LogisimCore` için erişilebilir kılar.
   - `LogisimCore`: `GatesLibrary`, `WiringLibrary`, `ArithmeticLibrary`, `MemoryLibrary`, `PlexersLibrary` ve `Pin.FACTORY` bileşenlerini kaydetmeyi dener (TeaVM'de sorun çıkaran kütüphaneleri sessizce atlar). `Attribute.parse` yerine sabit değer eşleştirmesi kullanarak `HexFile`/Swing gibi sınıfların çağrı grafiğine girmesini engeller.

## Dışa Aktarılan JavaScript API (`LogisimCore`)

Tüm `@JSExport` metodları (aksi belirtilmedikçe) JSON string döndürür.

| Fonksiyon | Açıklama |
| --- | --- |
| `version()` | Sürüm bilgisini düz metin olarak döner (`logisim-web-core 0.2 (...)`). |
| `catalog()` | Kayıtlı bileşen adlarını (`Pin` hariç) `{"gates":[...]}` biçiminde döner. |
| `reset()` | Oturumu, bileşenleri, kabloları ve simülasyon durumunu sıfırlar. |
| `place(factoryName, x, y)` | Verilen fabrika adını `(x, y)` konumuna yerleştirir. |
| `wire(aId, aPort, bId, bPort)` | İki bileşen portunu dik (yatay/dikey) segmentlerle bağlar. |
| `wirePoint(x1, y1, x2, y2)` | İki nokta arasına yatay veya dikey serbest kablo segmenti ekler. |
| `setInput(id, value)` | Giriş pininin başlangıç değerini (`0` veya `1`) günceller. |
| `setPinKind(id, input)` | Pini giriş (`true`) veya çıkış (`false`) olarak değiştirir. |
| `setLabel(id, label)` | Bileşenin `LABEL` niteliğini ayarlar. |
| `props(id)` | Bileşenin desteklenen ve düzenlenebilir niteliklerini (`choice`/`int`/`text`) listeler. |
| `setProp(id, key, value)` | Bir niteliği `CircuitMutation` üzerinden günceller ve bileşen bilgisini döner. |
| `simulate()` | Gerekirse `CircuitState` oluşturup `propagate()` çalıştırır ve anlık durum JSON'unu döner. |
| `snapshot()` | Yeniden simülasyon başlatmadan mevcut bileşen, kablo ve sayaç durumunu döner. |
| `saveCirc()` | Mevcut bileşen ve serbest kabloları Base64 kodlu JSON olarak döner. |
| `loadCirc(base64)` | `saveCirc()` çıktısını çözerek oturumu yeniden yükler. |
| `selfTest()` | `Pin → NOT Gate → Pin` devresi kurup `"NOT truth table: 0→1, 1→0"` döndürür. |

## Bilinen Notlar ve Sınırlamalar

- **Zararsız konsol uyarıları:** TeaVM erişilemeyen GUI sınıflarını elediği için konsolda `PinLogger is missing a no-arguments constructor` ve `ClockPoker is missing a no-arguments constructor` benzeri `[ERRO]` satırları görülmesi normaldir; simülasyonu etkilemez.
- **Özel `.circ` biçimi:** `saveCirc()` ve `loadCirc(base64)` Logisim'in yerel XML `.circ` formatını değil, Base64 kodlu özel bir JSON şemasını kullanır ve şu an `web/app.html` arayüzünde bu fonksiyonlara bağlı düğme yoktur. `loadCirc()` bileşen etiketlerini, pin yönünü (`input`/`output`) ve diğer nitelikleri geri yüklemez; ayrıca dönen `"wires"` sayısında `freeWires` yerine `wireDefs.size()` (`0`) döner.
- **Örnek devre düğmesi:** `web/app.html` içinde `"Örnek: yarım toplayıcı"` olarak etiketlenen düğmenin yüklediği `demo()` devresi aslında `XOR` + `NOT` ile `XNOR (S1)` ve `XOR (S2)` üretir.
- **Kısayollar ve arayüz kapsamı:** `web/app.js`, sağ tıkla `props`/`setProp` çağırır; `setLabel`, `wire`, `snapshot`, `saveCirc` ve `loadCirc` API üzerinden doğrudan kullanılabilir.
- **TeaVM bağımlılığı:** `build.gradle.kts` içinde `org.teavm:0.16.0-SNAPSHOT` kullanıldığından derleme için ilgili artefaktların yerel Maven önbelleğinde (`mavenLocal()`) bulunması gerekir.

## Lisans

- Bu deponun sarmalayıcı kodu ve yapılandırması **MIT Lisansı** altındadır (`LICENSE`, © 2026 taklaciguvercin5203).
- Depo içinde yer alan `logisim-evolution-5.1.0/` dizini **GNU General Public License v3.0 (GPL-3.0)** altındadır (`logisim-evolution-5.1.0/LICENSE.md`).
