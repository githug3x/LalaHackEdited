package lalahack.mod.settings.enums.player;

public enum VelocityAction {
   Cancel, Modify;
   private static final VelocityAction[] velocityActionArray = getActions();

   private static VelocityAction[] getActions() {
      return new VelocityAction[]{Cancel, Modify};
   }
}
