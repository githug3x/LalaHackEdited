package lalahack.util.gui;

import lalahack.mod.gui.text.LhGlyphMetrics;

@FunctionalInterface
public interface GlyphDrawCallback {
   void drawGlyph(LhGlyphMetrics lhGlyphMetrics, float amount, float amount2, int value);
}
