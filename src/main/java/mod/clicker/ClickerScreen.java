package mod.clicker;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
public class ClickerScreen extends Screen {
 public ClickerScreen(){super(Text.literal("AutoClicker"));}
 protected void init(){int x=width/2-100,y=height/2-65;
 addDrawableChild(new SliderWidget(x,y,200,20,Text.literal("CPS: "+Clicker.cps),(Clicker.cps-1)/19.0){
 protected void updateMessage(){setMessage(Text.literal("CPS: "+Clicker.cps));}
 protected void applyValue(){Clicker.cps=1+(int)Math.round(value*19);Clicker.save();}
 });
 addDrawableChild(ButtonWidget.builder(Text.literal(Clicker.right?"Кнопка: ПКМ":"Кнопка: ЛКМ"),b->{Clicker.right=!Clicker.right;b.setMessage(Text.literal(Clicker.right?"Кнопка: ПКМ":"Кнопка: ЛКМ"));Clicker.save();}).dimensions(x,y+26,200,20).build());
 addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"),b->close()).dimensions(x,y+52,200,20).build());
 }
 public void render(DrawContext ctx,int mouseX,int mouseY,float delta){super.render(ctx,mouseX,mouseY,delta);ctx.drawCenteredTextWithShadow(textRenderer,title,width/2,height/2-88,0xFFFFFFFF);ctx.drawCenteredTextWithShadow(textRenderer,Text.literal("O — меню | K — вкл./выкл."),width/2,height/2+20,0xFFFFFFFF);}
}
