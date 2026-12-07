package squeek.veganoption.api.event;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * Events fired by this mod's piston mixins. Listeners can be registered statically from anywhere.
 */
public abstract class PistonEvent {
  private static final List<Consumer<TryExtend>> TRY_EXTEND_LISTENERS = new ArrayList<>();
  private static final List<Consumer<Extending>> EXTENDING_LISTENERS = new ArrayList<>();

  public static void onTryExtend(Consumer<TryExtend> listener) {
    TRY_EXTEND_LISTENERS.add(listener);
  }

  public static void onExtending(Consumer<Extending> listener) {
    EXTENDING_LISTENERS.add(listener);
  }

  public static void postTryExtend(TryExtend event) {
    for (Consumer<TryExtend> listener : TRY_EXTEND_LISTENERS) listener.accept(event);
  }

  public static void postExtending(Extending event) {
    for (Consumer<Extending> listener : EXTENDING_LISTENERS) listener.accept(event);
  }

  /**
   * Fired when a piston tries to extend. Note: The piston is not guaranteed to extend after this
   * event is fired.
   *
   * <p>This event is fired in PistonBaseBlock#moveBlocks.
   */
  public static class TryExtend extends PistonEvent {
    public final Level level;

    public final BlockPos basePos;

    public final Direction facing;

    public final BlockPos headPos;

    public TryExtend(Level level, BlockPos basePos, Direction direction) {
      this.level = level;
      this.basePos = basePos;
      this.facing = direction;
      this.headPos = basePos.relative(direction);
    }
  }

  /**
   * Fired every time a piston updates while extending.
   *
   * <p>This event is fired in PistonMovingBlockEntity#tick.
   */
  public static class Extending extends PistonEvent {
    public final Level level;

    public final BlockPos headPos;

    public final float progress;

    public Extending(Level level, BlockPos headPos, float progress) {
      this.level = level;
      this.headPos = headPos;
      this.progress = progress;
    }
  }
}
