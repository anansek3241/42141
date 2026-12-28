package mod.clicker.mixin;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(MinecraftClient.class)
public interface ClientInvoker {
 @Invoker("doAttack") boolean clickerAttack();
 @Invoker("doItemUse") void clickerUse();
}
