package lalahack.util.misc.game;

public enum FakePlayerVisual {
   MANNEQUIN, BOX;
   private static final FakePlayerVisual[] fakePlayerVisualArray = getVisuals();

   private static FakePlayerVisual[] getVisuals() {
      return new FakePlayerVisual[]{MANNEQUIN, BOX};
   }
}
