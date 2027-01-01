package mod;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;

public final class KeyCategories {
    private KeyCategories() {}
    public static final KeyBinding.Category MAIN =
        KeyBinding.Category.create(Identifier.of("unified_client_tools", "main"));
}
