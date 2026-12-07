package squeek.veganoption.content.modules;

import squeek.veganoption.content.IContentModule;

// todo: there is now an archaeology feature in vanilla. we may want to look into using that instead
// of a simple stone loot modifier.
public class Fossils implements IContentModule {
  @Override
  public void create() {
    // Only feature for this module is the stone-drops-bone loot modifier, loaded from
    // data/veganoption/loot_modifiers.
  }
}
