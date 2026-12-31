package com.cburch.logisim.soc.data;

import com.cburch.logisim.comp.Component;

/**
 * logisim-web-core shim'i: SoC sim yoneticisi bos birakilir; tarayici cekirdeginde
 * SoC bus/register izleme devre disi (UNIX minimalizmi). Imzalar cagiranlarla uyumludur.
 */
public class SocSimulationManager {

  public SocSimulationManager() {}

  public boolean registerComponent(Component c) { return false; }

  public boolean removeComponent(Component c) { return false; }
}
