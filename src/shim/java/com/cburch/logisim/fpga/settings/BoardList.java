package com.cburch.logisim.fpga.settings;

import java.util.ArrayList;

/** logisim-web-core shim'i: bos board listesi; dosya/zip taranmaz. */
public class BoardList {
  private final ArrayList<String> boards = new ArrayList<>();

  public BoardList() {}

  public static String getBoardName(String boardIdentifier) {
    if (boardIdentifier == null) return "";
    final String[] parts = boardIdentifier.contains("/")
        ? boardIdentifier.split("/")
        : boardIdentifier.split(java.io.File.separator);
    return parts[parts.length - 1].replace(".xml", "");
  }

  public ArrayList<String> getAllBoards() {
    return boards;
  }

  public ArrayList<String> getBoards() {
    return boards;
  }

  public boolean addExternalBoard(String fileName) {
    return false;
  }
}
