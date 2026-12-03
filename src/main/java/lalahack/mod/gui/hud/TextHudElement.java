package lalahack.mod.gui.hud;

import java.awt.Color;
import org.joml.Vector2f;
import lalahack.api.events.render.Render2DEvent;
import lalahack.util.gui.FontRendererUtil;
import lalahack.util.types.settings.Setting;
public abstract class TextHudElement extends DraggableHudElement {
   public final Setting<Color> colorSetting = this.addColor("Color", Color.WHITE);
   public final Setting<Boolean> shadowSetting = this.addBoolean("Shadow", true);

   protected TextHudElement(String text2, String text3, float value, float value2) {
      super(text2, text3, 80.0F, 10.0F);
      super.positionSetting.setValueSilently(new Vector2f(value, value2));
   }

   @Override
   protected void render(Render2DEvent event) {
      super.render(event);
      String text2 = this.text();
      if (text2 != null && !text2.isBlank()) {
         FontRendererUtil.drawText(
            event.getContext(),
            text2,
            (double)this.getResolvedX(),
            (double)this.getResolvedY(),
            ((Color)this.colorSetting.getValue()).getRGB(),
            (Boolean)this.shadowSetting.getValue()
         );
         this.setAmount3((float)FontRendererUtil.getWidth(text2));
         this.setAmount4((float)FontRendererUtil.getFontHeight());
      }
   }

   protected abstract String text();
}
