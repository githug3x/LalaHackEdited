package lalahack.util.gui;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
public class DocumentChangeListener implements DocumentListener {
   final Runnable runnable;

   public DocumentChangeListener(Runnable action) {
      this.runnable = action;
   }

   @Override
   public void insertUpdate(DocumentEvent documentEvent) {
      this.runnable.run();
   }

   @Override
   public void removeUpdate(DocumentEvent documentEvent) {
      this.runnable.run();
   }

   @Override
   public void changedUpdate(DocumentEvent documentEvent) {
      this.runnable.run();
   }
}
