package com.cburch.logisim.prefs;

/** logisim-web-core shim'i: FPGA board listesi bos tutulur; Swing yok. */
public class FpgaBoards {
  public FpgaBoards() {}

  public boolean contains(String entry) { return false; }
  public void insert(String entry) {}
  public int indexOf(String entry) { return -1; }
  public void remove(String entry) {}
  public int nrOfExternalBoards() { return 0; }
  public String get(int index) { return null; }
  public int getSize() { return 0; }
  public String getElementAt(int index) { return null; }
}
