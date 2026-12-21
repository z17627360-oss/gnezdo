package gnezdo;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

public class State extends PersistentState {
    public long lastDay, lairDay;
    public NbtCompound players = new NbtCompound();

    private static final PersistentState.Type<State> TYPE = new PersistentState.Type<>(State::new, State::read, null);

    public static State get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(TYPE, "gnezdo");
    }

    private static State read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        State s = new State();
        s.lastDay = nbt.getLong("lastDay");
        s.lairDay = nbt.getLong("lairDay");
        s.players = nbt.getCompound("players");
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        nbt.putLong("lastDay", lastDay);
        nbt.putLong("lairDay", lairDay);
        nbt.put("players", players);
        return nbt;
    }
}
