package rbasamoyai.ritchiesprojectilelib.chunkloading;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Arrays;
import java.util.stream.LongStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;
import rbasamoyai.ritchiesprojectilelib.config.RPLConfigs;

/** Loads the chunks projectiles fly through for a few ticks at a time. */
public class ChunkManager extends SavedData {
    private static final Codec<ChunkManager> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG_STREAM.fieldOf("LoadedChunks").forGetter(m -> Arrays.stream(m.chunks.toLongArray()))
    ).apply(instance, (LongStream stream) -> new ChunkManager(new LongOpenHashSet(stream.toArray()))));

    public static final SavedDataType<ChunkManager> TYPE = new SavedDataType<>(
            RitchiesProjectileLib.resource("chunk_manager"), ChunkManager::new, CODEC, null);

    private final LongOpenHashSet chunks;
    private final LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
    private final LongOpenHashSet inQueue;
    private final Long2IntOpenHashMap loaded = new Long2IntOpenHashMap();

    public ChunkManager() {
        this(new LongOpenHashSet());
    }

    public ChunkManager(LongOpenHashSet chunks) {
        this.chunks = chunks;
        this.inQueue = new LongOpenHashSet(chunks);
        for (long packedPos : chunks) {
            this.queue.enqueue(packedPos);
        }
    }

    /** Use {@link RitchiesProjectileLib#queueForceLoad}. */
    public void queueForceLoad(ChunkPos pos) {
        long packedPos = pos.pack();
        if (this.inQueue.add(packedPos)) {
            this.queue.enqueue(packedPos);
            this.chunks.add(packedPos);
            this.setDirty();
        }
    }

    public void tick(ServerLevel level) {
        if (this.queue.isEmpty() && this.loaded.isEmpty()) {
            return;
        }
        LongSet vanillaForcedChunks = level.getForceLoadedChunks();
        int maxSize = RPLConfigs.server().maxChunksForceLoaded.get();
        if (maxSize <= 0) {
            maxSize = Integer.MAX_VALUE;
        }
        int maxProcessed = RPLConfigs.server().maxChunksLoadedEachTick.get();
        int defaultAge = RPLConfigs.server().projectileChunkAge.get();
        int timeoutAge = -RPLConfigs.server().entityLoadTimeout.get() - 1;

        LongOpenHashSet expired = new LongOpenHashSet();
        for (Long2IntMap.Entry entry : this.loaded.long2IntEntrySet()) {
            long packedPos = entry.getLongKey();
            int age = entry.getIntValue();
            if (age <= -1) {
                ChunkPos pos = ChunkPos.unpack(packedPos);
                BlockPos block = new BlockPos(SectionPos.sectionToBlockCoord(pos.x()), 0, SectionPos.sectionToBlockCoord(pos.z()));
                if (level.isPositionEntityTicking(block)) {
                    age = defaultAge;
                }
            }
            int newAge = age - 1;
            entry.setValue(newAge);
            if (newAge == 0 || newAge <= timeoutAge) {
                expired.add(packedPos);
            }
        }
        int freeSlots = Math.max(0, maxSize - this.loaded.size());
        int pollCount = Math.min(Math.min(maxProcessed, freeSlots + expired.size()), this.queue.size());
        for (int i = 0; i < pollCount && !this.queue.isEmpty(); ++i) {
            long packedPos = this.queue.dequeueLong();
            this.inQueue.remove(packedPos);
            ChunkPos pos = ChunkPos.unpack(packedPos);
            if (this.loaded.containsKey(packedPos) && this.loaded.get(packedPos) > -1) {
                this.loaded.put(packedPos, defaultAge);
                expired.remove(packedPos);
            } else if (!vanillaForcedChunks.contains(packedPos) && load(level, pos)) {
                this.loaded.put(packedPos, -1);
                level.getChunkSource().updateChunkForced(pos, true);
            } else {
                this.chunks.remove(packedPos);
            }
        }
        for (long packedPos : expired) {
            level.getChunkSource().updateChunkForced(ChunkPos.unpack(packedPos), false);
            this.loaded.remove(packedPos);
            if (!this.inQueue.contains(packedPos)) {
                this.chunks.remove(packedPos);
            }
        }
        this.loaded.trim();
        this.inQueue.trim();
        this.queue.trim();
        this.chunks.trim();
        this.setDirty();
    }

    private static boolean load(ServerLevel level, ChunkPos pos) {
        return level.getChunkSource().getChunk(pos.x(), pos.z(), ChunkStatus.FULL, true) instanceof LevelChunk;
    }
}
