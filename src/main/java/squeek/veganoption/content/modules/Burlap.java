package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import squeek.veganoption.content.ContentHelper;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Burlap implements IContentModule {
  public static DeferredHolder<Item, Item> burlap;
  public static DeferredHolder<Item, Item> burlapHelmet;
  public static DeferredHolder<Item, Item> burlapChestplate;
  public static DeferredHolder<Item, Item> burlapLeggings;
  public static DeferredHolder<Item, Item> burlapBoots;

  @Override
  public void create() {
    burlap =
        REGISTER_ITEMS.register("burlap", () -> new Item(RegistrationContext.itemProperties()));
    // TODO: reimplement walking on powder snow with burlap boots; vanilla 26.2 hardcodes leather
    // boots in PowderSnowBlock
    burlapBoots =
        REGISTER_ITEMS.register(
            "burlap_boots",
            () ->
                new Item(
                    RegistrationContext.itemProperties()
                        .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.BOOTS)));
    burlapLeggings =
        REGISTER_ITEMS.register(
            "burlap_leggings",
            () ->
                new Item(
                    RegistrationContext.itemProperties()
                        .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.LEGGINGS)));
    burlapChestplate =
        REGISTER_ITEMS.register(
            "burlap_chestplate",
            () ->
                new Item(
                    RegistrationContext.itemProperties()
                        .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.CHESTPLATE)));
    burlapHelmet =
        REGISTER_ITEMS.register(
            "burlap_helmet",
            () ->
                new Item(
                    RegistrationContext.itemProperties()
                        .humanoidArmor(ArmorMaterials.LEATHER, ArmorType.HELMET)));
    // TODO: reimplement item colors (dyeing burlap armor); tints are data-driven in 26.2 and need a
    // tint source + item model JSONs
  }

  @Override
  public void finish() {
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.LEATHER),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.LEATHER));
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.LEATHER_BOOTS),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.LEATHER_BOOTS));
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.LEATHER_LEGGINGS),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.LEATHER_LEGGINGS));
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.LEATHER_CHESTPLATE),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.LEATHER_CHESTPLATES));
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.LEATHER_HELMET),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.LEATHER_HELMETS));

    Modifiers.recipes.excludeOutput(Items.LEATHER_BOOTS);
    Modifiers.recipes.excludeOutput(Items.LEATHER_LEGGINGS);
    Modifiers.recipes.excludeOutput(Items.LEATHER_CHESTPLATE);
    Modifiers.recipes.excludeOutput(Items.LEATHER_HELMET);
  }
}
