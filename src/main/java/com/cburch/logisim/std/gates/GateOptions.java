/*
 * Logisim Web — köprü sınıfı.
 *
 * `GateAttributes` ve `NotGate` içindeki seçenek sabitleri (size / out / xor) paket-görünürlüğünde
 * veya sınıf paket-görünürlüğünde olduğu gibi dışarıdan erişilemez. Bu sınıf aynı pakette
 * olduğu için bunları okuyup public olarak yeniden açar.
 */
package com.cburch.logisim.std.gates;

import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeOption;

public final class GateOptions {
  private GateOptions() {}

  // Nitelik nesneleri (UI'da kimlik karşılaştırması için)
  public static final Attribute<AttributeOption> GATE_SIZE_ATTR = GateAttributes.ATTR_SIZE;
  public static final Attribute<AttributeOption> OUTPUT_ATTR = GateAttributes.ATTR_OUTPUT;
  public static final Attribute<AttributeOption> XOR_ATTR = GateAttributes.ATTR_XOR;
  public static final Attribute<Integer> INPUTS_ATTR = GateAttributes.ATTR_INPUTS;

  // NotGate'ın kendi ATTR_SIZE'ı (farklı bir Attribute nesnesi; 20/30)
  public static final Attribute<AttributeOption> NOT_GATE_SIZE_ATTR = NotGate.ATTR_SIZE;

  // GateAttributes.ATTR_SIZE seçenekleri (30 / 50 / 70)
  public static final AttributeOption SIZE_NARROW = GateAttributes.SIZE_NARROW;
  public static final AttributeOption SIZE_MEDIUM = GateAttributes.SIZE_MEDIUM;
  public static final AttributeOption SIZE_WIDE = GateAttributes.SIZE_WIDE;

  // NotGate.ATTR_SIZE seçenekleri (20 / 30)
  public static final AttributeOption NOT_GATE_SIZE_NARROW = NotGate.SIZE_NARROW;
  public static final AttributeOption NOT_GATE_SIZE_WIDE = NotGate.SIZE_WIDE;

  // GateAttributes.ATTR_OUTPUT seçenekleri
  public static final AttributeOption OUT_01 = GateAttributes.OUTPUT_01;
  public static final AttributeOption OUT_0Z = GateAttributes.OUTPUT_0Z;
  public static final AttributeOption OUT_Z1 = GateAttributes.OUTPUT_Z1;

  // GateAttributes.ATTR_XOR seçenekleri
  public static final AttributeOption XOR_ONE = GateAttributes.XOR_ONE;
  public static final AttributeOption XOR_ODD = GateAttributes.XOR_ODD;
}