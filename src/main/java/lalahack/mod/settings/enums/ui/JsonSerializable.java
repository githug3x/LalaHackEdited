package lalahack.mod.settings.enums.ui;

public interface JsonSerializable {
   boolean isActive();

   void enableSilently();

   void syncState();

   default void toggle() {
      if (this.isActive()) {
         this.syncState();
      } else {
         this.enableSilently();
      }
   }

   default void setEnabled(boolean flag) {
      if (this.isActive() != flag) {
         this.toggle();
      }
   }
}
