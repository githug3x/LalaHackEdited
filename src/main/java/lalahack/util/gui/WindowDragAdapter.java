package lalahack.util.gui;

import java.awt.Component;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;
public class WindowDragAdapter extends MouseAdapter {
   private final Component component;
   private Point point;

   public WindowDragAdapter(Component component2) {
      this.component = component2;
   }

   @Override
   public void mousePressed(MouseEvent mouseEvent) {
      if (SwingUtilities.isLeftMouseButton(mouseEvent)) {
         this.point = new Point(mouseEvent.getXOnScreen() - this.component.getX(), mouseEvent.getYOnScreen() - this.component.getY());
      }
   }

   @Override
   public void mouseDragged(MouseEvent mouseEvent) {
      if (this.point != null && (mouseEvent.getModifiersEx() & 1024) != 0) {
         this.component.setLocation(mouseEvent.getXOnScreen() - this.point.x, mouseEvent.getYOnScreen() - this.point.y);
      }
   }

   @Override
   public void mouseReleased(MouseEvent mouseEvent) {
      this.point = null;
   }
}
