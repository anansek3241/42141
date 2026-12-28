package mod.clicker;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import mod.clicker.mixin.ClientInvoker;
public class Clicker implements ClientModInitializer {
 static boolean enabled=false, right=false;
 static int cps=8;
 static long next=0;
 static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("simpleautoclicker.properties");
 static void load(){try(var in=Files.newInputStream(FILE)){Properties p=new Properties();p.load(in);cps=Math.max(1,Math.min(20,Integer.parseInt(p.getProperty("cps","8"))));right=Boolean.parseBoolean(p.getProperty("right","false"));}catch(Exception ignored){}}
 static void save(){try(var out=Files.newOutputStream(FILE)){Properties p=new Properties();p.setProperty("cps",""+cps);p.setProperty("right",""+right);p.store(out,"Simple AutoClicker");}catch(Exception ignored){}}
 public void onInitializeClient(){load();
 KeyBinding menu=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.simpleautoclicker.menu",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_O,"category.simpleautoclicker"));
 KeyBinding toggle=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.simpleautoclicker.toggle",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_K,"category.simpleautoclicker"));
 ClientTickEvents.END_CLIENT_TICK.register(c->{
 while(menu.wasPressed()){enabled=false;c.setScreen(new ClickerScreen());}
 while(toggle.wasPressed()){if(c.world!=null&&c.currentScreen==null){enabled=!enabled;next=0;if(c.player!=null)c.player.sendMessage(Text.literal("AutoClicker: "+(enabled?"ON":"OFF")),true);}}
 if(c.world==null||c.player==null||c.currentScreen!=null||!c.isWindowFocused()){enabled=false;next=0;return;}
 if(enabled){long now=System.nanoTime();if(now>=next){ClientInvoker a=(ClientInvoker)c;if(right)a.clickerUse();else a.clickerAttack();next=now+1_000_000_000L/cps;}}
 });
 }
}
