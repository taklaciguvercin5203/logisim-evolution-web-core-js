package com.cburch.logisim.std;

import com.cburch.logisim.std.base.BaseLibrary;
import com.cburch.logisim.std.gates.GatesLibrary;
import com.cburch.logisim.std.wiring.WiringLibrary;
import com.cburch.logisim.tools.Library;
import com.cburch.logisim.tools.Tool;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * logisim-web-core shim'i: telefon/thin cihazlar icin yalnizca Base + Gates + Wiring
 * kutuphaneleri yuklenir. TTL/SOC/VHDL/TCL vb. bilincli olarak disarida birakilir
 * (UNIX minimalizmi: tek isi iyi yap).
 */
public class Builtin extends Library {
  public static final String _ID = "Builtin";

  private final List<Library> libraries;

  public Builtin() {
    libraries = Arrays.asList(new BaseLibrary(), new GatesLibrary(), new WiringLibrary());
  }

  @Override
  public String getDisplayName() {
    return "Builtin";
  }

  @Override
  public List<Library> getLibraries() {
    return libraries;
  }

  @Override
  public List<Tool> getTools() {
    return Collections.emptyList();
  }
}
