package com.fivefold.lock;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

/** Per-dimension storage of all locks: block position -> lock id + locked flag. */
public class LockData extends PersistentState {
    public static class Entry {
        public final String id;
        public boolean locked;

        Entry(String id, boolean locked) {
            this.id = id;
            this.locked = locked;
        }
    }

    public static final PersistentState.Type<LockData> TYPE =
            new PersistentState.Type<>(LockData::new, LockData::fromNbt, null);

    private final Map<Long, Entry> map = new HashMap<>();

    public LockData() {}

    public static LockData get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(TYPE, "fivefold_locks");
    }

    public static LockData fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        LockData data = new LockData();
        NbtList list = nbt.getList("locks", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound c = list.getCompound(i);
            data.map.put(c.getLong("pos"), new Entry(c.getString("id"), c.getBoolean("locked")));
        }
        return data;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtList list = new NbtList();
        for (Map.Entry<Long, Entry> e : map.entrySet()) {
            NbtCompound c = new NbtCompound();
            c.putLong("pos", e.getKey());
            c.putString("id", e.getValue().id);
            c.putBoolean("locked", e.getValue().locked);
            list.add(c);
        }
        nbt.put("locks", list);
        return nbt;
    }

    public Entry find(List<BlockPos> positions) {
        for (BlockPos p : positions) {
            Entry e = map.get(p.asLong());
            if (e != null) return e;
        }
        return null;
    }

    public void put(List<BlockPos> positions, String id, boolean locked) {
        for (BlockPos p : positions) map.put(p.asLong(), new Entry(id, locked));
        markDirty();
    }

    public void setLocked(List<BlockPos> positions, boolean locked) {
        for (BlockPos p : positions) {
            Entry e = map.get(p.asLong());
            if (e != null) e.locked = locked;
        }
        markDirty();
    }

    public void remove(BlockPos pos) {
        map.remove(pos.asLong());
        markDirty();
    }

    public void removeAll(List<BlockPos> positions) {
        for (BlockPos p : positions) map.remove(p.asLong());
        markDirty();
    }
}
