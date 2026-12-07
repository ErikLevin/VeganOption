package squeek.veganoption.content;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import squeek.veganoption.content.modules.Basin;
import squeek.veganoption.content.modules.Bioplastic;
import squeek.veganoption.content.modules.Burlap;
import squeek.veganoption.content.modules.Composting;
import squeek.veganoption.content.modules.CreativeTabProxy;
import squeek.veganoption.content.modules.DollsEye;
import squeek.veganoption.content.modules.Egg;
import squeek.veganoption.content.modules.Ender;
import squeek.veganoption.content.modules.Feather;
import squeek.veganoption.content.modules.Fossils;
import squeek.veganoption.content.modules.FrozenBubble;
import squeek.veganoption.content.modules.Gunpowder;
import squeek.veganoption.content.modules.Ink;
import squeek.veganoption.content.modules.Jute;
import squeek.veganoption.content.modules.Kapok;
import squeek.veganoption.content.modules.MobHeads;
import squeek.veganoption.content.modules.PlantMilk;
import squeek.veganoption.content.modules.ProofOfSuffering;
import squeek.veganoption.content.modules.Resin;
import squeek.veganoption.content.modules.Seitan;
import squeek.veganoption.content.modules.Soap;
import squeek.veganoption.content.modules.StrawBed;
import squeek.veganoption.content.modules.Syrup;
import squeek.veganoption.content.modules.ToxicMushroom;
import squeek.veganoption.content.modules.VegetableOil;
import squeek.veganoption.content.modules.compat.CompatEnderBubble;

/**
 * Modules should only depend on eachother through the use of tags. If modules are more intertwined,
 * then only the intertwined parts should be put in compatModules instead <br>
 * This forces consistent and tested use of tags for maximum compatibility with other mods and for
 * potential configurable modularity down the line
 */
public class ContentModuleHandler {
  private static Map<String, IContentModule> modules = new LinkedHashMap<String, IContentModule>();
  // TODO: resolve dependent modules for compat modules
  private static Map<String, IContentModule> compatModules = new HashMap<String, IContentModule>();

  static {
    modules.put("CreativeTab", new CreativeTabProxy());
    modules.put("Bioplastic", new Bioplastic());
    modules.put("Burlap", new Burlap());
    modules.put("Composting", new Composting());
    modules.put("EggReplacers", new Egg());
    modules.put("Ender", new Ender());
    modules.put("Feather", new Feather());
    modules.put("Fossils", new Fossils());
    modules.put("FrozenBubble", new FrozenBubble());
    modules.put("Gunpowder", new Gunpowder());
    modules.put("Ink", new Ink());
    modules.put("Jute", new Jute());
    modules.put("Kapok", new Kapok());
    modules.put("MobHeads", new MobHeads());
    modules.put("PlantMilk", new PlantMilk());
    modules.put("Resin", new Resin());
    modules.put("Soap", new Soap());
    modules.put("StrawBed", new StrawBed());
    modules.put("ToxicMushroom", new ToxicMushroom());
    modules.put("VegetableOil", new VegetableOil());
    modules.put("ProofOfSuffering", new ProofOfSuffering());
    modules.put("DollsEye", new DollsEye());
    modules.put("Basin", new Basin());
    modules.put("Seitan", new Seitan());
    modules.put("Syrup", new Syrup());

    compatModules.put("EnderBubble", new CompatEnderBubble());
  }

  /**
   * Iterates over all modules, regular and compat, and performs the passed function on them.
   *
   * @param consumer passes an {@link IContentModule}
   */
  public static void iterateOverModules(Consumer<IContentModule> consumer) {
    modules.values().forEach(consumer);
    compatModules.values().forEach(consumer);
  }

  public static void init() {
    iterateOverModules(IContentModule::create);
  }

  public static void registerCapabilities() {
    iterateOverModules(IContentModule::registerCapabilities);
  }

  public static void registerNetworkPayloads() {
    iterateOverModules(IContentModule::registerNetworkPayloads);
  }

  /**
   * Runs the deferred finish stage. Deferred until a server is starting because item components are
   * only bound during resource loading; creating ItemStacks any earlier crashes in 26.2. Guarded so
   * it only runs once across server restarts.
   */
  public static void finishModules() {
    if (finished) return;
    finished = true;
    iterateOverModules(IContentModule::finish);
  }

  private static boolean finished = false;

  @Environment(EnvType.CLIENT)
  public static void initClient() {
    iterateOverModules(IContentModule::registerRenderers);
  }
}
