package com.cburch.logisim.util;

import com.cburch.logisim.data.Direction;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/** logisim-web-core shim'i: tarayici ortaminda ikon yukleme yok; null ikon dondurulur. */
public final class IconsUtil {
  private IconsUtil() {}

  public static ImageIcon getIcon(String name) {
    return null;
  }

  public static void paintRotated(
      java.awt.Graphics g, int x, int y, Direction dir, Icon icon, java.awt.Component dest) {}
}
