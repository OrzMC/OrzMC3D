package dev.orzmc.gate1;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Disposable runtime probe only. No production capture abstractions are introduced.
 * All Minecraft objects are read on the client thread; only copied primitive/string
 * records cross to the worker.
 */
final class ModelCaptureProbe {
    private static final Logger LOGGER = LoggerFactory.getLogger("OrzMC3D-Gate1-Capture");
    private static final long SEED = 0x4F727A4D433344L;

    private static final List<Fixture> FIXTURES = List.of(
        new Fixture("stone", Blocks.STONE),
        new Fixture("oak_stairs", Blocks.OAK_STAIRS),
        new Fixture("oak_fence", Blocks.OAK_FENCE),
        new Fixture("oak_door", Blocks.OAK_DOOR),
        new Fixture("glass", Blocks.GLASS),
        new Fixture("oak_leaves", Blocks.OAK_LEAVES),
        new Fixture("torch", Blocks.TORCH),
        new Fixture("oak_slab", Blocks.OAK_SLAB),
        new Fixture("grass_block", Blocks.GRASS_BLOCK),
        new Fixture("water", Blocks.WATER)
    );

    private ModelCaptureProbe() {}

    static void run(Minecraft client) {
        LOGGER.info("[OrzMC3D-Gate1-Capture] BEGIN model/quad probe on client thread={}",
            Thread.currentThread().getName());

        List<QuadData> first = capture(client);
        List<QuadData> second = capture(client);
        long firstHash = checksum(first);
        long secondHash = checksum(second);
        boolean deterministic = firstHash == secondHash;

        LOGGER.info("[OrzMC3D-Gate1-Capture] deterministic={} firstHash={} secondHash={} copiedQuads={}",
            deterministic, Long.toUnsignedString(firstHash, 16),
            Long.toUnsignedString(secondHash, 16), first.size());

        List<QuadData> immutableSnapshot = List.copyOf(first);
        long workerHash = CompletableFuture.supplyAsync(() -> {
            long hash = checksum(immutableSnapshot);
            LOGGER.info("[OrzMC3D-Gate1-Capture] worker computed snapshotHash={} workerThread={}",
                Long.toUnsignedString(hash, 16), Thread.currentThread().getName());
            return hash;
        }).join();
        boolean workerVerified = workerHash == firstHash;

        LOGGER.info("[OrzMC3D-Gate1-Capture] worker handoff verified={}", workerVerified);
        LOGGER.info("[OrzMC3D-Gate1-Capture] END model/quad probe");

        if (!deterministic || !workerVerified) {
            throw new IllegalStateException("Model capture probe invariant failed");
        }
    }

    private static List<QuadData> capture(Minecraft client) {
        var modelSet = client.getModelManager().getBlockStateModelSet();
        List<QuadData> copied = new ArrayList<>();

        for (Fixture fixture : FIXTURES) {
            BlockState state = fixture.block().defaultBlockState();
            if (state.getRenderShape() != RenderShape.MODEL) {
                LOGGER.info("[OrzMC3D-Gate1-Capture] fixture={} renderShape={} result=NOT_BAKED_MODEL",
                    fixture.name(), state.getRenderShape());
                continue;
            }

            BlockStateModel model = modelSet.get(state);
            List<BlockStateModelPart> parts = new ArrayList<>();
            model.collectParts(RandomSource.create(SEED), parts);

            int directionalCount = 0;
            int unculledCount = 0;
            for (BlockStateModelPart part : parts) {
                for (Direction direction : Direction.values()) {
                    List<BakedQuad> quads = part.getQuads(direction);
                    directionalCount += quads.size();
                    copyQuads(copied, quads, direction.name());
                }

                List<BakedQuad> unculled = part.getQuads(null);
                unculledCount += unculled.size();
                copyQuads(copied, unculled, "UNCULLED");
            }

            LOGGER.info(
                "[OrzMC3D-Gate1-Capture] fixture={} parts={} directionalQuads={} unculledQuads={} modelClass={}",
                fixture.name(), parts.size(), directionalCount, unculledCount, model.getClass().getName()
            );
        }
        return List.copyOf(copied);
    }

    private static void copyQuads(List<QuadData> output, List<BakedQuad> quads, String face) {
        for (BakedQuad quad : quads) {
            var material = quad.materialInfo();
            var sprite = material.sprite();
            List<VertexData> vertices = new ArrayList<>(4);
            for (int i = 0; i < 4; i++) {
                var position = quad.position(i);
                vertices.add(new VertexData(position.x(), position.y(), position.z(), quad.packedUV(i)));
            }
            output.add(new QuadData(
                face,
                sprite.contents().name().toString(),
                material.layer().toString(),
                material.tintIndex(),
                sprite.contents().width(),
                sprite.contents().height(),
                sprite.isAnimated(),
                List.copyOf(vertices)
            ));
        }
    }

    private static long checksum(List<QuadData> quads) {
        long hash = 0xcbf29ce484222325L;
        for (QuadData quad : quads) {
            hash = mix(hash, quad.face().hashCode());
            hash = mix(hash, quad.sprite().hashCode());
            hash = mix(hash, quad.layer().hashCode());
            hash = mix(hash, quad.tintIndex());
            hash = mix(hash, quad.textureWidth());
            hash = mix(hash, quad.textureHeight());
            hash = mix(hash, quad.animated() ? 1 : 0);
            for (VertexData vertex : quad.vertices()) {
                hash = mix(hash, Float.floatToIntBits(vertex.x()));
                hash = mix(hash, Float.floatToIntBits(vertex.y()));
                hash = mix(hash, Float.floatToIntBits(vertex.z()));
                hash = mix(hash, vertex.packedUv());
            }
        }
        return hash;
    }

    private static long mix(long hash, long value) {
        hash ^= value;
        return hash * 0x100000001b3L;
    }

    private record Fixture(String name, Block block) {}
    private record VertexData(float x, float y, float z, long packedUv) {}
    private record QuadData(
        String face,
        String sprite,
        String layer,
        int tintIndex,
        int textureWidth,
        int textureHeight,
        boolean animated,
        List<VertexData> vertices
    ) {}
}
