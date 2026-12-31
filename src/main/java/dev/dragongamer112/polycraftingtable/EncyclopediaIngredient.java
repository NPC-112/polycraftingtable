package dev.dragongamer112.polycraftingtable;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.stream.Stream;

/**
 * Matches only Booklet's main Encyclopedia, not other guidebooks.
 *
 * <p>Do not replace this with {@code fabric:components}: Polymer removes Booklet's page component
 * from network data, so a client would receive an empty component list and disconnect.
 * This ingredient therefore sends no data; the page is only checked on the server.
 */
public final class EncyclopediaIngredient implements CustomIngredient {
    private static final EncyclopediaIngredient INSTANCE = new EncyclopediaIngredient();
    private static final Identifier GUIDEBOOK_ID = Identifier.fromNamespaceAndPath("booklet", "guidebook");
    private static final Identifier PAGE_COMPONENT_ID = Identifier.fromNamespaceAndPath("booklet", "page");
    private static final Identifier INDEX_PAGE_ID = Identifier.fromNamespaceAndPath("booklet", "index");

    static final CustomIngredientSerializer<EncyclopediaIngredient> SERIALIZER =
            new CustomIngredientSerializer<>() {
                private final Identifier id =
                        Identifier.fromNamespaceAndPath(PolyCraftingTableMod.MOD_ID, "encyclopedia");

                @Override
                public Identifier getIdentifier() {
                    return this.id;
                }

                @Override
                public MapCodec<EncyclopediaIngredient> getCodec() {
                    return MapCodec.unit(INSTANCE);
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, EncyclopediaIngredient> getStreamCodec() {
                    return StreamCodec.unit(INSTANCE);
                }
            };

    private EncyclopediaIngredient() {
    }

    @Override
    public boolean test(ItemStack stack) {
        var pageComponent = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(PAGE_COMPONENT_ID);
        return pageComponent != null
                && GUIDEBOOK_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))
                && INDEX_PAGE_ID.equals(stack.get(pageComponent));
    }

    @Override
    public Stream<Holder<Item>> items() {
        return BuiltInRegistries.ITEM.get(GUIDEBOOK_ID).stream().map(item -> (Holder<Item>) item);
    }

    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
