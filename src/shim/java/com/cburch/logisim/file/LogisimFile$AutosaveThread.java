package com.cburch.logisim.file;

import com.cburch.logisim.util.UniquelyNamedThread;

/**
 * logisim-web-core shim'i: tarayici ortaminda otomatik kayit yok.
 *
 * <p>Onemli: {@code start()} bilincli olarak no-op'tur. TeaVM'de bir is parcacigi
 * baslatildiginda VM'in olay dongusu kalici olarak canli kalir ve tarayicida ana
 * is parcacigi mesgul olur (sayfa "yavaslatiyor" uyarisi, tiklanamayan arayuz).
 * Bu yuzden hic thread olusturmuyoruz.
 */
public class LogisimFile$AutosaveThread extends UniquelyNamedThread {
  public LogisimFile$AutosaveThread(LogisimFile file) {
    super("AutosaveThread-stub");
  }

  @Override
  public synchronized void start() {
    // no-op: tarayicida zamanlanmis otomatik kayit yok
  }

  @Override
  public void run() {
    // no-op
  }

  public void abort(boolean delete) {
    // no-op
  }
}
