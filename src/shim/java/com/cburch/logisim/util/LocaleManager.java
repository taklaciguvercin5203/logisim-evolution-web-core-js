package com.cburch.logisim.util;

import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * logisim-web-core shim'i: kaynak paketleri yuklenmez; ceviri anahtarlari oldugu gibi dondurulur.
 * Tarayici ortaminda dinamik asama-adli .properties yukleme TeaVM ile mumkun olmadigindan,
 * minimalist yaklasimla anahtar-kaynak kullanilir (UNIX minimalizmi).
 */
public class LocaleManager {

  public static final SimpleDateFormat PARSER_SDF = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ");

  private final String dirName;
  private final String fileStart;

  public LocaleManager(String dirName, String fileStart) {
    this.dirName = dirName;
    this.fileStart = fileStart;
  }

  public static Locale getLocale() {
    return Locale.getDefault();
  }

  public static void setLocale(Locale loc) {
    // no-op
  }

  public static void addLocaleListener(LocaleListener l) {}

  public static void removeLocaleListener(LocaleListener l) {}

  public javax.swing.JComponent createLocaleSelector() {
    return null;
  }

  public String get(String key) {
    return key == null ? "" : key;
  }

  public String get(String key, Object... args) {
    return key == null ? "" : key;
  }

  public String fmt(String key, Object... args) {
    return key == null ? "" : key;
  }

  public Locale[] getLocaleOptions() {
    return new Locale[] {Locale.ENGLISH};
  }

  public Locale[] getAvailableLocales() {
    return new Locale[] {Locale.ENGLISH};
  }

  public StringGetter getter(final String key) {
    return new StringGetter() {
      @Override
      public String toString() {
        return key;
      }
    };
  }

  public StringGetter getter(final String key, final String... args) {
    return getter(key);
  }

  public StringGetter getter(final String key, final StringGetter arg) {
    return new StringGetter() {
      @Override
      public String toString() {
        return key + "(" + arg + ")";
      }
    };
  }

  public StringGetter fixedString(final String value) {
    return new StringGetter() {
      @Override
      public String toString() {
        return value;
      }
    };
  }
}
