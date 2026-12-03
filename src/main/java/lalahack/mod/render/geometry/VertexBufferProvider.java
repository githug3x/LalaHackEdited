package lalahack.mod.render.geometry;

import net.minecraft.client.render.VertexConsumer;
public interface VertexBufferProvider {
   VertexConsumer getVertexConsumer(boolean flag);
}
