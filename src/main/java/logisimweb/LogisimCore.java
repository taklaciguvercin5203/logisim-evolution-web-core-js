package logisimweb;

import com.cburch.logisim.circuit.Circuit;
import com.cburch.logisim.circuit.CircuitMutation;
import com.cburch.logisim.circuit.CircuitState;
import com.cburch.logisim.circuit.Wire;
import com.cburch.logisim.comp.Component;
import com.cburch.logisim.comp.ComponentFactory;
import com.cburch.logisim.comp.EndData;
import com.cburch.logisim.data.Attribute;
import com.cburch.logisim.data.AttributeOption;
import com.cburch.logisim.data.AttributeSet;
import com.cburch.logisim.data.BitWidth;
import com.cburch.logisim.data.Bounds;
import com.cburch.logisim.data.Direction;
import com.cburch.logisim.data.Location;
import com.cburch.logisim.data.Value;
import com.cburch.logisim.file.Loader;
import com.cburch.logisim.file.LogisimFile;
import com.cburch.logisim.instance.Instance;
import com.cburch.logisim.instance.StdAttr;
import com.cburch.logisim.proj.Project;
import com.cburch.logisim.std.gates.GatesLibrary;
import com.cburch.logisim.std.gates.GateOptions;
import com.cburch.logisim.std.wiring.Pin;
import com.cburch.logisim.std.wiring.WiringLibrary;
import com.cburch.logisim.std.arith.ArithmeticLibrary;
import com.cburch.logisim.std.memory.MemoryLibrary;
import com.cburch.logisim.std.plexers.PlexersLibrary;
import com.cburch.logisim.tools.AddTool;
import com.cburch.logisim.tools.Tool;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.teavm.jso.JSExport;

/**
 * Logisim-evolution 5.1.0 çekirdeği üzerine JSON tabanlı ince web API.
 * Tarayıcı yerleştirir, çekirdek gerçek Logisim devre modelini kurar ve simüle eder.
 */
public class LogisimCore {
  private static Loader loader;
  private static LogisimFile file;
  private static Project project;
  private static Circuit circuit;
  private static CircuitState state;

  private static final Map<Integer, Component> components = new LinkedHashMap<>();
  private static final List<int[]> wireDefs = new ArrayList<>();
  private static final List<int[]> freeWires = new ArrayList<>();
  private static final Map<String, ComponentFactory> factories = new LinkedHashMap<>();
  private static int nextId = 1;

  static {
    // Web/AOT hedefi: arka plan simülasyon thread'i yok (yoksa sonsuz döngü).
    com.cburch.logisim.circuit.Simulator.automaticSimulationThread = false;
    resetSession();
  }

  private static void resetSession() {
    loader = new Loader(null);
    file = LogisimFile.createNew(loader, null);
    project = new Project(file);
    circuit = file.getMainCircuit();
    circuit.setProject(project);
    project.setCurrentCircuit(circuit);
    components.clear();
    wireDefs.clear();
    freeWires.clear();
    state = null;
    nextId = 1;
    if (factories.isEmpty()) {
      registerFactories();
    }
  }

  private static void registerFactories() {
    registerLibrary(new GatesLibrary());
    registerLibrary(new WiringLibrary());
    registerLibrary(new ArithmeticLibrary());
    registerLibrary(new MemoryLibrary());
    registerLibrary(new PlexersLibrary());
    factories.put("Pin", Pin.FACTORY);
  }

  /** Bir kütüphanedeki tüm AddTool factory'lerini kaydeder (tekrar edenleri atlar). */
  private static void registerLibrary(com.cburch.logisim.tools.Library lib) {
    try {
      for (final Tool tool : lib.getTools()) {
        if (tool instanceof AddTool) {
          final var factory = ((AddTool) tool).getFactory();
          final var name = factory.getName();
          if (!factories.containsKey(name)) {
            factories.put(name, factory);
          }
        }
      }
    } catch (Throwable t) {
      // Bazı kütüphaneler TeaVM'de tam desteklenmeyebilir; sessize geç
    }
  }

  @JSExport
  public static String version() {
    return "logisim-web-core 0.2 (logisim-evolution 5.1.0, TeaVM)";
  }

  @JSExport
  public static String catalog() {
    final var sb = new StringBuilder("{\"gates\":[");
    var first = true;
    for (final var name : factories.keySet()) {
      if ("Pin".equals(name)) {
        continue;
      }
      if (!first) {
        sb.append(',');
      }
      first = false;
      sb.append('"').append(esc(name)).append('"');
    }
    sb.append("]}");
    return sb.toString();
  }

  @JSExport
  public static String reset() {
    resetSession();
    return "{\"ok\":true}";
  }

  @JSExport
  public static String place(String factoryName, int x, int y) {
    try {
      final var factory = factories.get(factoryName);
      if (factory == null) {
        return err("bilinmeyen bilesen: " + factoryName);
      }
      final var attrs = factory.createAttributeSet();
      final var comp = factory.createComponent(Location.create(x, y, true), attrs);
      final var mutation = new CircuitMutation(circuit);
      mutation.add(comp);
      mutation.execute();
      final var id = nextId++;
      components.put(id, comp);
      state = null;
      final var sb = new StringBuilder("{\"ok\":true,\"component\":");
      appendComponent(sb, id, comp);
      sb.append('}');
      return sb.toString();
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  @JSExport
  public static String wire(int aId, int aPort, int bId, int bPort) {
    try {
      final var a = components.get(aId);
      final var b = components.get(bId);
      if (a == null || b == null) {
        return err("bilesen bulunamadi");
      }
      final var la = a.getEnd(aPort).getLocation();
      final var lb = b.getEnd(bPort).getLocation();
      if (la.equals(lb)) {
        return err("portlar ayni noktada");
      }
      final var pts = route(la, lb);
      final var mutation = new CircuitMutation(circuit);
      for (var i = 0; i + 1 < pts.size(); i++) {
        mutation.add(Wire.create(pts.get(i), pts.get(i + 1)));
      }
      mutation.execute();
      for (var i = 0; i + 1 < pts.size(); i++) {
        freeWires.add(new int[] {
            pts.get(i).getX(), pts.get(i).getY(), pts.get(i + 1).getX(), pts.get(i + 1).getY()});
      }
      state = null;
      return "{\"ok\":true}";
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  /** İki nokta arasında yalnızca yatay/dikey parçalardan oluşan yol. */
  private static List<Location> route(Location a, Location b) {
    final var pts = new ArrayList<Location>();
    pts.add(a);
    if (a.getX() != b.getX() && a.getY() != b.getY()) {
      final var midX = (a.getX() + b.getX()) / 2 / 10 * 10;
      pts.add(Location.create(midX, a.getY(), true));
      pts.add(Location.create(midX, b.getY(), true));
    }
    pts.add(b);
    return pts;
  }

  /** Serbest noktalar arasında kablo (T bağlantısı / fan-out için). */
  @JSExport
  public static String wirePoint(int x1, int y1, int x2, int y2) {
    try {
      final var la = Location.create(x1, y1, true);
      final var lb = Location.create(x2, y2, true);
      if (la.equals(lb)) {
        return err("noktalar ayni");
      }
      if (x1 != x2 && y1 != y2) {
        return err("kablo yatay veya dikey olmali");
      }
      final var mutation = new CircuitMutation(circuit);
      mutation.add(Wire.create(la, lb));
      mutation.execute();
      freeWires.add(new int[] {x1, y1, x2, y2});
      state = null;
      return "{\"ok\":true}";
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  @JSExport
  public static String setInput(int id, int value) {
    try {
      final var comp = components.get(id);
      if (comp == null) {
        return err("bilesen bulunamadi");
      }
      final var mutation = new CircuitMutation(circuit);
      mutation.set(comp, Pin.ATTR_INITIAL, value == 0 ? 0L : 1L);
      mutation.execute();
      state = null;
      return "{\"ok\":true}";
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  @JSExport
  public static String setPinKind(int id, boolean input) {
    try {
      final var comp = components.get(id);
      if (comp == null) {
        return err("bilesen bulunamadi");
      }
      final var mutation = new CircuitMutation(circuit);
      mutation.set(comp, Pin.ATTR_TYPE, input ? Pin.INPUT : Pin.OUTPUT);
      mutation.execute();
      state = null;
      final var sb = new StringBuilder("{\"ok\":true,\"component\":");
      appendComponent(sb, id, comp);
      sb.append('}');
      return sb.toString();
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  @JSExport
  public static String setLabel(int id, String label) {
    try {
      final var comp = components.get(id);
      if (comp == null) {
        return err("bilesen bulunamadi");
      }
      comp.getAttributeSet().setValue(StdAttr.LABEL, label == null ? "" : label);
      return "{\"ok\":true}";
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  // ---- özellikler (sağ tık paneli) ----------------------------------------

  /** UI'ya sunulmayacak nitelikler: yazı tipi/renk yerleşimi gibi görsel ayrıntılar. */
  private static final List<String> SKIP_ATTRS =
      List.of("labelfont", "labelcolor", "labelloc", "mapinfo", "appearance", "radix");

  /**
   * Bir niteliğin seçenek listesi (standart dizgiler) — nitelik kimliğine göre.
   *
   * <p>Neden {@code Attribute.parse} kullanmıyoruz: sanal çağrı TeaVM'de tüm ayrıştırıcıları
   * (örn. Rom içerikleri → HexFile → Swing) çağrı grafiğine sokuyor ve tarayıcı hedefinde
   * bulunmayan sınıflar isteniyor. Bunun yerine değerler doğrudan Logisim sabitlerinden kurulur.
   */
  private static String[] choicesOf(Attribute<?> attr) {
    if (attr == StdAttr.FACING) {
      return new String[] {"east", "north", "west", "south"};
    }
    if (attr == Pin.ATTR_TYPE) {
      return new String[] {"input", "output"};
    }
    if (attr == Pin.ATTR_BEHAVIOR) {
      return new String[] {"simple", "tristate", "pulldown", "pullup"};
    }
    if (attr == GateOptions.GATE_SIZE_ATTR) {
      return new String[] {"30", "50", "70"};
    }
    if (attr == GateOptions.NOT_GATE_SIZE_ATTR) {
      return new String[] {"20", "30"};
    }
    if (attr == GateOptions.OUTPUT_ATTR) {
      return new String[] {"01", "0Z", "Z1"};
    }
    if (attr == GateOptions.XOR_ATTR) {
      return new String[] {"1", "odd"};
    }
    return null;
  }

  /** Sayısal aralık taşıyan nitelikler: {min, max}; yoksa null. */
  private static int[] rangeOf(Attribute<?> attr) {
    if (attr == StdAttr.WIDTH) {
      return new int[] {1, 32};
    }
    if (attr == GateOptions.INPUTS_ATTR) {
      return new int[] {2, 8};
    }
    if (attr == Pin.ATTR_INITIAL) {
      return new int[] {0, 15};
    }
    return null;
  }

  /**
   * Bileşenin düzenlenebilir Logisim nitelikleri.
   * Değerler her zaman "standart dizgi" biçimindedir; {@link #setProp} aynen geri alır.
   */
  @JSExport
  public static String props(int id) {
    final var comp = components.get(id);
    if (comp == null) {
      return err("bilesen bulunamadi");
    }
    try {
      final var set = comp.getAttributeSet();
      final var sb = new StringBuilder("{\"ok\":true,\"id\":").append(id)
          .append(",\"name\":\"").append(esc(comp.getFactory().getName()))
          .append("\",\"kind\":\"").append(kindOf(comp)).append("\",\"items\":[");
      var first = true;
      final var attrs = set.getAttributes();
      if (attrs != null) {
        for (final var attr : attrs) {
          if (attr == null || SKIP_ATTRS.contains(attr.getName())) {
            continue;
          }
          if (attr.isHidden() || set.isReadOnly(attr)) {
            continue;
          }
          if (choicesOf(attr) == null && rangeOf(attr) == null && attr != StdAttr.LABEL) {
            continue;
          }
          final Object value;
          try {
            value = set.getValue(attr);
          } catch (Throwable t) {
            continue;
          }
          if (!first) {
            sb.append(',');
          }
          first = false;
          appendProp(sb, attr, value);
        }
      }
      sb.append("]}");
      return sb.toString();
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  private static void appendProp(StringBuilder sb, Attribute<?> attr, Object value) {
    final var raw = standardOf(value);
    sb.append("{\"key\":\"").append(esc(attr.getName()))
        .append("\",\"id\":").append(attrId(attr))
        .append(",\"type\":\"");
    final var choices = choicesOf(attr);
    final var range = rangeOf(attr);
    if (choices != null) {
      sb.append("choice\",\"value\":\"").append(esc(raw)).append("\",\"choices\":[");
      for (var i = 0; i < choices.length; i++) {
        if (i > 0) {
          sb.append(',');
        }
        sb.append('"').append(esc(choices[i])).append('"');
      }
      sb.append(']');
    } else if (range != null) {
      sb.append("int\",\"value\":\"").append(esc(raw)).append("\",\"min\":").append(range[0])
          .append(",\"max\":").append(range[1]);
    } else {
      sb.append("text\",\"value\":\"").append(esc(raw)).append('"');
    }
    sb.append('}');
  }

  /** Niteliğin değerini, {@link #setProp} ile geri okunabilir standart dizgiye çevirir. */
  private static String standardOf(Object value) {
    if (value == null) {
      return "";
    }
    if (value instanceof BitWidth width) {
      return String.valueOf(width.getWidth());
    }
    if (value instanceof Number num) {
      return String.valueOf(num.longValue());
    }
    return String.valueOf(value);
  }

  /** Nitelik kimliği: aynı ada ("size") sahip farklı nitelikleri ayırt etmek için. */
  private static int attrId(Attribute<?> attr) {
    if (attr == GateOptions.GATE_SIZE_ATTR) {
      return 1;
    }
    if (attr == GateOptions.NOT_GATE_SIZE_ATTR) {
      return 2;
    }
    if (attr == GateOptions.OUTPUT_ATTR) {
      return 3;
    }
    if (attr == GateOptions.XOR_ATTR) {
      return 4;
    }
    if (attr == Pin.ATTR_TYPE) {
      return 5;
    }
    if (attr == Pin.ATTR_BEHAVIOR) {
      return 6;
    }
    if (attr == StdAttr.FACING) {
      return 7;
    }
    if (attr == StdAttr.WIDTH) {
      return 8;
    }
    if (attr == StdAttr.LABEL) {
      return 9;
    }
    if (attr == Pin.ATTR_INITIAL) {
      return 10;
    }
    if (attr == GateOptions.INPUTS_ATTR) {
      return 11;
    }
    return 0;
  }

  /** Desteklenmeyen nitelik işareti (null'dan ayrı: null geçerli bir etiket değeri olabilir). */
  private static final Object NOT_SUPPORTED = new Object();

  /** Standart dizgiyi niteliğin beklediği somut Java değerine çevirir. */
  private static Object valueOf(Attribute<?> attr, String raw) {
    final var v = raw == null ? "" : raw;
    if (attr == StdAttr.LABEL) {
      return v;
    }
    if (attr == StdAttr.FACING) {
      return Direction.parse(v);
    }
    if (attr == StdAttr.WIDTH) {
      return BitWidth.create(Integer.parseInt(v.trim()));
    }
    if (attr == GateOptions.INPUTS_ATTR) {
      return Integer.valueOf(v.trim());
    }
    if (attr == Pin.ATTR_INITIAL) {
      return Long.valueOf(Long.parseLong(v.trim()));
    }
    if (attr == Pin.ATTR_TYPE) {
      return "output".equals(v) ? Pin.OUTPUT : Pin.INPUT;
    }
    if (attr == Pin.ATTR_BEHAVIOR) {
      if ("tristate".equals(v)) {
        return Pin.TRISTATE;
      }
      if ("pulldown".equals(v)) {
        return Pin.PULL_DOWN;
      }
      if ("pullup".equals(v)) {
        return Pin.PULL_UP;
      }
      return Pin.SIMPLE;
    }
    if (attr == GateOptions.GATE_SIZE_ATTR) {
      if ("30".equals(v)) {
        return GateOptions.SIZE_NARROW;
      }
      if ("70".equals(v)) {
        return GateOptions.SIZE_WIDE;
      }
      return GateOptions.SIZE_MEDIUM;
    }
    if (attr == GateOptions.NOT_GATE_SIZE_ATTR) {
      return "20".equals(v) ? GateOptions.NOT_GATE_SIZE_NARROW : GateOptions.NOT_GATE_SIZE_WIDE;
    }
    if (attr == GateOptions.OUTPUT_ATTR) {
      if ("0Z".equals(v)) {
        return GateOptions.OUT_0Z;
      }
      if ("Z1".equals(v)) {
        return GateOptions.OUT_Z1;
      }
      return GateOptions.OUT_01;
    }
    if (attr == GateOptions.XOR_ATTR) {
      return "odd".equals(v) ? GateOptions.XOR_ODD : GateOptions.XOR_ONE;
    }
    return NOT_SUPPORTED;
  }

  /** Bir niteliği değiştirir; yapısal değişiklikleri (yön, giriş sayısı) Logisim'e bırakır. */
  @JSExport
  public static String setProp(int id, String key, String value) {
    try {
      final var comp = components.get(id);
      if (comp == null) {
        return err("bilesen bulunamadi");
      }
      final var attr = attributeOf(comp, key);
      if (attr == null) {
        return err("bu bilesen '" + key + "' ozelligini desteklemiyor");
      }
      final Object parsed;
      try {
        parsed = valueOf(attr, value);
      } catch (Throwable t) {
        return err("gecersiz deger: " + value);
      }
      if (parsed == NOT_SUPPORTED) {
        return err("'" + key + "' ozelligi bu arayuzden degistirilemez");
      }
      final var mutation = new CircuitMutation(circuit);
      mutation.set(comp, attr, parsed);
      mutation.execute();
      state = null;
      final var sb = new StringBuilder("{\"ok\":true,\"component\":");
      appendComponent(sb, id, comp);
      sb.append('}');
      return sb.toString();
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  /** Bileşenin kendi nitelik kümesinde ada göre arama (kimlik karşılaştırması gerekmez). */
  private static Attribute<?> attributeOf(Component comp, String key) {
    if (key == null) {
      return null;
    }
    final var attrs = comp.getAttributeSet().getAttributes();
    if (attrs == null) {
      return null;
    }
    for (final var attr : attrs) {
      if (attr != null && key.equals(attr.getName())) {
        return attr;
      }
    }
    return null;
  }

  @JSExport
  public static String simulate() {
    try {
      ensureState();
      return snapshotJson();
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  @JSExport
  public static String snapshot() {
    try {
      return snapshotJson();
    } catch (Throwable t) {
      return err(t.getClass().getSimpleName() + ": " + t.getMessage());
    }
  }

  private static void ensureState() {
    if (state == null) {
      state = CircuitState.createRootState(project, circuit, Thread.currentThread());
      final var prop = state.getPropagator();
      prop.propagate();
      prop.propagate();
    }
  }

  private static String snapshotJson() {
    final var sb = new StringBuilder("{\"ok\":true,\"components\":[");
    var first = true;
    for (final var entry : components.entrySet()) {
      if (!first) {
        sb.append(',');
      }
      first = false;
      appendComponent(sb, entry.getKey(), entry.getValue());
    }
    sb.append("],\"wires\":[");
    first = true;
    for (final var w : wireDefs) {
      final var a = components.get(w[0]);
      final var b = components.get(w[2]);
      if (a == null || b == null) {
        continue;
      }
      final var la = a.getEnd(w[1]).getLocation();
      final var lb = b.getEnd(w[3]).getLocation();
      if (!first) {
        sb.append(',');
      }
      first = false;
      sb.append("{\"a\":").append(w[0])
          .append(",\"ap\":").append(w[1])
          .append(",\"b\":").append(w[2])
          .append(",\"bp\":").append(w[3])
          .append(",\"x1\":").append(la.getX())
          .append(",\"y1\":").append(la.getY())
          .append(",\"x2\":").append(lb.getX())
          .append(",\"y2\":").append(lb.getY())
          .append('}');
    }
    for (final var fw : freeWires) {
      if (!first) {
        sb.append(',');
      }
      first = false;
      sb.append("{\"x1\":").append(fw[0])
          .append(",\"y1\":").append(fw[1])
          .append(",\"x2\":").append(fw[2])
          .append(",\"y2\":").append(fw[3])
          .append(",\"free\":true}");
    }
    sb.append("],\"counts\":{\"components\":").append(components.size())
        .append(",\"wires\":").append(wireDefs.size() + freeWires.size()).append("}}");
    return sb.toString();
  }

  private static void appendComponent(StringBuilder sb, int id, Component comp) {
    final var inst = Instance.getInstanceFor(comp);
    final var loc = inst == null ? null : inst.getLocation();
    final var factory = comp.getFactory();
    final var attrs = comp.getAttributeSet();
    final var bounds = safeBounds(factory, attrs);
    final var baseX = loc == null ? 0 : loc.getX();
    final var baseY = loc == null ? 0 : loc.getY();
    sb.append("{\"id\":").append(id)
        .append(",\"name\":\"").append(esc(factory.getName())).append('"')
        .append(",\"kind\":\"").append(kindOf(comp)).append('"')
        .append(",\"cx\":").append(baseX)
        .append(",\"cy\":").append(baseY)
        .append(",\"x\":").append(bounds == null ? baseX : baseX + bounds.getX())
        .append(",\"y\":").append(bounds == null ? baseY : baseY + bounds.getY())
        .append(",\"w\":").append(bounds == null ? 30 : bounds.getWidth())
        .append(",\"h\":").append(bounds == null ? 30 : bounds.getHeight())
        .append(",\"value\":\"").append(esc(valueOfComponent(comp))).append('"')
        .append(",\"ports\":[");
    var first = true;
    final var ends = comp.getEnds();
    for (var i = 0; i < ends.size(); i++) {
      final var end = ends.get(i);
      if (!first) {
        sb.append(',');
      }
      first = false;
      sb.append("{\"i\":").append(i)
          .append(",\"x\":").append(end.getLocation().getX())
          .append(",\"y\":").append(end.getLocation().getY())
          .append(",\"dir\":\"").append(dirOf(end.getType())).append("\"}");
    }
    sb.append("]}");
  }

  private static String dirOf(int type) {
    if (type == EndData.INPUT_ONLY) {
      return "in";
    }
    if (type == EndData.OUTPUT_ONLY) {
      return "out";
    }
    return "io";
  }

  private static String kindOf(Component comp) {
    if (comp.getFactory() instanceof Pin) {
      final var v = comp.getAttributeSet().getValue(Pin.ATTR_TYPE);
      return v == Pin.INPUT ? "input" : "output";
    }
    return "gate";
  }

  private static Bounds safeBounds(ComponentFactory factory, AttributeSet attrs) {
    try {
      return factory.getOffsetBounds(attrs);
    } catch (Throwable t) {
      return null;
    }
  }

  private static String valueOfComponent(Component comp) {
    if (state == null || !(comp.getFactory() instanceof Pin)) {
      return "";
    }
    try {
      return String.valueOf(Pin.FACTORY.getValue(state.getInstanceState(comp)));
    } catch (Throwable t) {
      return "";
    }
  }

  private static String valueOf(int id) {
    final var comp = components.get(id);
    return comp == null ? "?" : valueOfComponent(comp);
  }

  // ---- .circ dosya içe/dışa aktarım ---------------------------------------

  /** Mevcut modeli JSON olarak Base64 ile döndürür (.circ dosyası olarak kaydedilebilir). */
  @JSExport
  public static String saveCirc() {
    try {
      final var sb = new StringBuilder("{\"comps\":[");
      var first = true;
      for (final var entry : components.entrySet()) {
        if (!first) { sb.append(','); }
        first = false;
        final var comp = entry.getValue();
        final var loc = comp.getLocation();
        final var attrs = comp.getAttributeSet();
        final var label = attrs != null ? attrs.getValue(StdAttr.LABEL) : "";
        sb.append("{\"id\":" + entry.getKey()
            + ",\"name\":\"" + esc(comp.getFactory().getName())
            + "\",\"x\":" + loc.getX()
            + ",\"y\":" + loc.getY()
            + ",\"label\":\"" + esc(label == null ? "" : String.valueOf(label)) + "\"}");
      }
      sb.append("],\"wires\":[");
      first = true;
      for (final var w : freeWires) {
        if (!first) { sb.append(','); }
        first = false;
        sb.append("{\"x1\":" + w[0] + ",\"y1\":" + w[1]
            + ",\"x2\":" + w[2] + ",\"y2\":" + w[3] + "}");
      }
      sb.append("]}");
      final var json = sb.toString();
      final var base64 = Base64.getEncoder().encodeToString(json.getBytes("UTF-8"));
      return "{\"ok\":true,\"data\":\"" + esc(base64) + "\",\"name\":\"circuit.circ\"}";
    } catch (Throwable t) {
      return err(".circ kaydetme hatasi: " + t.getMessage());
    }
  }

  /** Base64 kodlu .circ (JSON) içeriğini yükler; mevcut oturumu değiştirir. */
  @JSExport
  public static String loadCirc(String base64) {
    try {
      final var bytes = Base64.getDecoder().decode(base64);
      final var json = new String(bytes, "UTF-8");

      final var compsStart = json.indexOf("\"comps\":[");
      final var wiresStart = json.indexOf("\"wires\":[");
      if (compsStart < 0 || wiresStart < 0) {
        return err(".circ dosyasi gecersiz: comps/wires yok");
      }
      final var compsEnd = findClosingBracket(json, compsStart);
      final var wiresEnd = findClosingBracket(json, wiresStart);
      if (compsEnd < 0 || wiresEnd < 0) {
        return err(".circ dosyasi gecersiz: kapanis yok");
      }

      // Mevcut oturumu sıfırla
      resetSession();
      state = null;
      nextId = 1;

      // Bileşenleri parse et ve yerleştir
      final var compsArray = json.substring(compsStart + 9, compsEnd); // after "comps":[
      final var compItems = splitTopLevel(compsArray);
      for (final var item : compItems) {
        final var name = parseStringField(item, "\"name\"");
        final var x = parseIntField(item, "\"x\"");
        final var y = parseIntField(item, "\"y\"");
        if (name == null || x == null || y == null) { continue; }
        final var res = place(name, x, y);
        if (!res.startsWith("{\"ok\"")) { continue; }
      }

      // Kabloları parse et ve ekle (koordinat bazlı wirePoint)
      final var wiresArray = json.substring(wiresStart + 9, wiresEnd); // after "wires":[
      final var wireItems = splitTopLevel(wiresArray);
      for (final var item : wireItems) {
        final var x1 = parseIntField(item, "\"x1\"");
        final var y1 = parseIntField(item, "\"y1\"");
        final var x2 = parseIntField(item, "\"x2\"");
        final var y2 = parseIntField(item, "\"y2\"");
        if (x1 == null || y1 == null || x2 == null || y2 == null) { continue; }
        wirePoint(x1, y1, x2, y2);
      }

      return "{\"ok\":true,\"components\":\"" + components.size() + "\",\"wires\":\"" + wireDefs.size() + "\"}";
    } catch (Throwable t) {
      return err(".circ yukleme hatasi: " + t.getMessage());
    }
  }

  /** JSON dizisindeki en üst seviyedeki nesneleri ayır (iç içe objeler korunur). */
  private static String[] splitTopLevel(String arr) {
    final var items = new ArrayList<String>();
    var depth = 0;
    final var sb = new StringBuilder();
    for (var i = 0; i < arr.length(); i++) {
      final var c = arr.charAt(i);
      if (c == '{') { depth++; }
      if (c == '}') { depth--; }
      sb.append(c);
      if (c == ',' && depth == 0) {
        final var s = sb.toString().trim();
        if (s.endsWith(",")) { items.add(s.substring(0, s.length() - 1).trim()); }
        else { items.add(s.trim()); }
        sb.setLength(0);
      }
    }
    final var last = sb.toString().trim();
    if (!last.isEmpty()) { items.add(last); }
    return items.toArray(new String[0]);
  }

  /** JSON objesinden tamsayı alanını çıkar (örneğin "id":5). */
  private static Integer parseIntField(String obj, String field) {
    final var idx = obj.indexOf(field);
    if (idx < 0) { return null; }
    var p = idx + field.length();
    while (p < obj.length() && (obj.charAt(p) == ' ' || obj.charAt(p) == ':')) { p++; }
    final var start = p;
    while (p < obj.length() && Character.isDigit(obj.charAt(p))) { p++; }
    if (start == p) { return null; }
    return Integer.parseInt(obj.substring(start, p));
  }

  /** JSON objesinden dize alanını çıkar (örneğin "name":"Pin"). */
  private static String parseStringField(String obj, String field) {
    final var idx = obj.indexOf(field);
    if (idx < 0) { return null; }
    var p = idx + field.length();
    while (p < obj.length() && (obj.charAt(p) == ' ' || obj.charAt(p) == ':')) { p++; }
    if (p >= obj.length() || obj.charAt(p) != '"') { return null; }
    p++;
    final var start = p;
    while (p < obj.length() && obj.charAt(p) != '"') { p++; }
    if (p >= obj.length()) { return null; }
    return obj.substring(start, p);
  }

  /** JSON dizisindeki kapanış parantezini bul (eşleşmeyi doğru sayar). */
  private static int findClosingBracket(String json, int start) {
    var depth = 0;
    var inString = false;
    for (var i = start; i < json.length(); i++) {
      final var c = json.charAt(i);
      if (inString) {
        if (c == '\\') { i++; continue; }
        if (c == '"') { inString = false; }
        continue;
      }
      if (c == '"') { inString = true; continue; }
      if (c == '[') { depth++; continue; }
      if (c == ']') { depth--; if (depth == 0) { return i; } }
    }
    return -1;
  }

  /** Geriye dönük uyumluluk: hızlı NOT truth-table doğrulaması. */
  @JSExport
  public static String selfTest() {
    try {
      reset();
      final var inId = 1;
      final var outId = 2;
      final var gateId = 3;
      place("Pin", 100, 100);
      place("Pin", 320, 100);
      setPinKind(inId, true);
      setPinKind(outId, false);
      place("NOT Gate", 200, 100);
      wire(inId, 0, gateId, 1);
      wire(gateId, 0, outId, 0);
      setInput(inId, 0);
      simulate();
      final var r0 = valueOf(outId);
      setInput(inId, 1);
      simulate();
      final var r1 = valueOf(outId);
      return "NOT truth table: 0\u2192" + r0 + ", 1\u2192" + r1;
    } catch (Throwable t) {
      return "selfTest HATA: " + t.getClass().getSimpleName() + ": " + t.getMessage();
    }
  }

  private static String err(String message) {
    return "{\"ok\":false,\"error\":\"" + esc(message) + "\"}";
  }

  private static String esc(String s) {
    if (s == null) {
      return "";
    }
    final var sb = new StringBuilder(s.length() + 16);
    for (var i = 0; i < s.length(); i++) {
      final var c = s.charAt(i);
      switch (c) {
        case '"' -> sb.append("\\\"");
        case '\\' -> sb.append("\\\\");
        case '\n' -> sb.append("\\n");
        case '\r' -> sb.append("\\r");
        case '\t' -> sb.append("\\t");
        default -> {
          if (c < 0x20) {
            sb.append("\\u00");
            final var hex = "0123456789abcdef";
            sb.append(hex.charAt((c >> 4) & 0xF)).append(hex.charAt(c & 0xF));
          } else {
            sb.append(c);
          }
        }
      }
    }
    return sb.toString();
  }
}