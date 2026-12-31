package io.github.realyusufismail.harrypotter.alley;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.blocks.ShopName;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Locale;

public record AlleyLayout(List<Template> templates, BoundingBox bounds, Arch arch, BlockPos arrival,
                          List<BlockPos> entrances, List<BlockPos> lane, Keeper ollivander, List<Shop> shops) {
    public static final ResourceLocation FILE =
            ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "alley/street.json");

    private static final Codec<BoundingBox> BOX = RecordCodecBuilder.create(box -> box.group(
            BlockPos.CODEC.fieldOf("min").forGetter(b -> new BlockPos(b.minX(), b.minY(), b.minZ())),
            BlockPos.CODEC.fieldOf("max").forGetter(b -> new BlockPos(b.maxX(), b.maxY(), b.maxZ()))
    ).apply(box, BoundingBox::fromCorners));

    private static final Codec<AlleyLayout> CODEC = RecordCodecBuilder.create(street -> street.group(
            Template.CODEC.listOf().fieldOf("templates").forGetter(AlleyLayout::templates),
            BOX.fieldOf("bounds").forGetter(AlleyLayout::bounds),
            Arch.CODEC.fieldOf("arch").forGetter(AlleyLayout::arch),
            BlockPos.CODEC.fieldOf("arrival").forGetter(AlleyLayout::arrival),
            BlockPos.CODEC.listOf().fieldOf("entrances").forGetter(AlleyLayout::entrances),
            BlockPos.CODEC.listOf().fieldOf("lane").forGetter(AlleyLayout::lane),
            Keeper.CODEC.fieldOf("ollivander").forGetter(AlleyLayout::ollivander),
            Shop.CODEC.listOf().fieldOf("shops").forGetter(AlleyLayout::shops)
    ).apply(street, AlleyLayout::new));

    private static ResourceManager readFrom;
    private static AlleyLayout read;

    public static AlleyLayout of(MinecraftServer server) {
        return of(server.getResourceManager());
    }

    public static AlleyLayout of(ResourceManager resources) {
        if (resources != readFrom) {
            try {
                read = load(resources);
            } catch (IllegalStateException e) {
                if (read == null) {
                    throw e;
                }
                HarryPotterMod.LOGGER.error("Diagon Alley keeps the street it had", e);
            }
            readFrom = resources;
        }
        return read;
    }

    public static void forget() {
        readFrom = null;
        read = null;
    }

    public Vec3 arrivalSpot() {
        return Vec3.atBottomCenterOf(arrival);
    }

    public float arrivalYaw() {
        return arch.facing().toYRot();
    }

    private static AlleyLayout load(ResourceManager resources) {
        try (Reader reader = resources.openAsReader(FILE)) {
            return CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                    .getOrThrow(error -> new IllegalStateException(FILE + " is broken: " + error));
        } catch (IOException | JsonParseException e) {
            throw new IllegalStateException("Could not read " + FILE + ", which Diagon Alley is built from", e);
        }
    }

    public record Template(ResourceLocation id, BlockPos pos) {
        private static final Codec<Template> CODEC = RecordCodecBuilder.create(template -> template.group(
                ResourceLocation.CODEC.fieldOf("id").forGetter(Template::id),
                BlockPos.CODEC.fieldOf("pos").forGetter(Template::pos)
        ).apply(template, Template::new));
    }

    public record Arch(BlockPos cell, Direction facing) {
        private static final Codec<Arch> CODEC = RecordCodecBuilder.create(arch -> arch.group(
                BlockPos.CODEC.fieldOf("cell").forGetter(Arch::cell),
                Direction.CODEC.fieldOf("facing").forGetter(Arch::facing)
        ).apply(arch, Arch::new));
    }

    public record Keeper(BlockPos cell, Direction facing, BoundingBox box) {
        private static final Codec<Keeper> CODEC = RecordCodecBuilder.create(keeper -> keeper.group(
                BlockPos.CODEC.fieldOf("cell").forGetter(Keeper::cell),
                Direction.CODEC.fieldOf("facing").forGetter(Keeper::facing),
                BOX.fieldOf("box").forGetter(Keeper::box)
        ).apply(keeper, Keeper::new));
    }

    public record Counter(BlockPos cell, Direction facing) {
        private static final Codec<Counter> CODEC = RecordCodecBuilder.create(counter -> counter.group(
                BlockPos.CODEC.fieldOf("cell").forGetter(Counter::cell),
                Direction.CODEC.fieldOf("facing").forGetter(Counter::facing)
        ).apply(counter, Counter::new));
    }

    public record Shop(String name, BlockPos door, BlockPos window, Counter counter) {
        private static final Codec<Shop> CODEC = RecordCodecBuilder.create(shop -> shop.group(
                Codec.STRING.fieldOf("name").forGetter(Shop::name),
                BlockPos.CODEC.fieldOf("door").forGetter(Shop::door),
                BlockPos.CODEC.fieldOf("window").forGetter(Shop::window),
                Counter.CODEC.fieldOf("counter").forGetter(Shop::counter)
        ).apply(shop, Shop::new));

        public ShopName id() {
            return ShopName.valueOf(name.toUpperCase(Locale.ROOT).replace("'", "").replace("&", "AND")
                    .replace(' ', '_'));
        }

        public BlockPos doorstep() {
            return door.relative(counter.facing());
        }
    }
}
