package lalahack.mod.gui.clickgui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.SecondaryLoop;
import java.awt.Toolkit;
import java.awt.GraphicsDevice.WindowTranslucency;
import java.awt.Window.Type;
import java.awt.event.ActionEvent;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import lalahack.mod.gui.components.LoginWindowButton;
import lalahack.mod.gui.text.CheckBoxIcon;
import lalahack.util.gui.PanelRepaintFocusListener;
import lalahack.util.gui.WindowBlurUtil;
import lalahack.util.gui.WindowDragAdapter;
import lalahack.util.security.LoginWindowCloseAdapter;
import lalahack.util.security.LoginWindowCloseListener;

public final class AuthLoginWindow extends JFrame {
   private static final Color color = new Color(237, 242, 255);
   public static final Color textColor = new Color(202, 208, 220);
   public static final Color accentColor = new Color(150, 166, 255);
   private final JTextField jTextField = new JTextField();
   public final JPasswordField jPasswordField = new JPasswordField();
   private final JCheckBox jCheckBox = new JCheckBox("Remember me (encrypted locally)");
   private final LoginWindowButton loginWindowButton = new LoginWindowButton("Sign in  \u2192", true);
   private final LoginWindowButton copyHwidButton = new LoginWindowButton("Copy HWID", false);
   private final LoginWindowButton passwordToggleButton = new LoginWindowButton("Show", false);
   private final LoginWindowButton cancelAutoSignInButton = new LoginWindowButton("Cancel auto sign-in", false);
   private final LoginWindowButton pinToggleButton = new LoginWindowButton("Pin: On", false);
   private final JTextArea jTextArea = new JTextArea("", 2, 20);
   public final JProgressBar jProgressBar = new JProgressBar();
   private final LoginBackdropPanel loginBackdropPanel = new LoginBackdropPanel();
   private final char character;
   private boolean flagValue;
   private boolean windowBlurEnabled;

   public AuthLoginWindow(String text) {
      super("lalahack.LaLaHack \u00b7 Sign in");
      this.setType(Type.NORMAL);
      this.setDefaultCloseOperation(2);
      this.setUndecorated(true);
      this.setResizable(false);
      this.setIconImages(List.of(createRoundedIconImage(32), createRoundedIconImage(64), createRoundedIconImage(128)));
      if (this.getGraphicsConfiguration().getDevice().isWindowTranslucencySupported(WindowTranslucency.PERPIXEL_TRANSLUCENT)) {
         this.setBackground(new Color(0, 0, 0, 0));
      }

      this.loginBackdropPanel.setLayout(new BorderLayout(0, 16));
      this.loginBackdropPanel.setBorder(new EmptyBorder(12, 22, 16, 22));
      JPanel jPanel = createPanel(new BorderLayout());
      jPanel.setName("login-titlebar");
      jPanel.setPreferredSize(new Dimension(1, 28));
      JLabel jLabel = createLabel("LALAHACK", 13, 1, color);
      jPanel.add(jLabel, "West");
      JPanel jPanel2 = createPanel(new FlowLayout(2, 4, 0));
      this.pinToggleButton.setPreferredSize(new Dimension(66, 26));
      LoginWindowButton loginWindowButton6 = new LoginWindowButton("\u2014", false);
      loginWindowButton6.setPreferredSize(new Dimension(27, 26));
      loginWindowButton6.setToolTipText("Minimize to taskbar");
      loginWindowButton6.getAccessibleContext().setAccessibleName("Minimize");
      LoginWindowButton loginWindowButton7 = new LoginWindowButton("\u00d7", false);
      loginWindowButton7.setPreferredSize(new Dimension(27, 26));
      loginWindowButton7.setToolTipText("Cancel sign-in and close");
      loginWindowButton7.getAccessibleContext().setAccessibleName("Close login window");
      this.pinToggleButton.addActionListener(this::toggleAlwaysOnTop);
      loginWindowButton6.addActionListener(this::minimizeToTaskbar);
      loginWindowButton7.addActionListener(this::closeWindowAction);
      jPanel2.add(this.pinToggleButton);
      jPanel2.add(loginWindowButton6);
      jPanel2.add(loginWindowButton7);
      jPanel.add(jPanel2, "East");
      this.loginBackdropPanel.add(jPanel, "North");
      this.attachDragListener(jPanel);
      this.attachDragListener(jLabel);
      this.attachDragListener(jPanel2);
      this.attachDragListener(this.loginBackdropPanel);
      JPanel jPanel3 = createPanel(new GridBagLayout());
      GridBagConstraints gridBagConstraints = new GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.weightx = 1.0;
      gridBagConstraints.fill = 2;
      gridBagConstraints.anchor = 18;
      int count = 0;
      JLabel jLabel2 = createLabel("Sign in", 23, 1, color);
      this.attachDragListener(jLabel2);
      addRow(jPanel3, gridBagConstraints, count++, jLabel2, 0, 5);
      addRow(jPanel3, gridBagConstraints, count++, createLabel("Sign in to continue to lalahack.LaLaHack.", 12, 0, textColor), 0, 17);
      styleTextField(this.jTextField);
      styleTextField(this.jPasswordField);
      this.jTextField.getAccessibleContext().setAccessibleName("Username");
      this.jPasswordField.getAccessibleContext().setAccessibleName("Password");
      this.character = 9679;
      this.jPasswordField.setEchoChar(this.character);
      JLabel jLabel3 = createLabel("Username", 11, 0, textColor);
      jLabel3.setLabelFor(this.jTextField);
      addRow(jPanel3, gridBagConstraints, count++, jLabel3, 0, 5);
      addRow(jPanel3, gridBagConstraints, count++, buildSearchFieldPanel(this.jTextField, null), 0, 12);
      JLabel jLabel4 = createLabel("Password", 11, 0, textColor);
      jLabel4.setLabelFor(this.jPasswordField);
      addRow(jPanel3, gridBagConstraints, count++, jLabel4, 0, 5);
      this.passwordToggleButton.setPreferredSize(new Dimension(51, 25));
      this.passwordToggleButton.setToolTipText("Show or hide password");
      this.passwordToggleButton.addActionListener(this::togglePasswordVisibility);
      addRow(jPanel3, gridBagConstraints, count++, buildSearchFieldPanel(this.jPasswordField, this.passwordToggleButton), 0, 12);
      this.jCheckBox.setOpaque(false);
      this.jCheckBox.setForeground(textColor);
      this.jCheckBox.setFont(createFont(11, 0));
      this.jCheckBox.setFocusPainted(false);
      this.jCheckBox.setIcon(new CheckBoxIcon(false));
      this.jCheckBox.setSelectedIcon(new CheckBoxIcon(true));
      this.jCheckBox.setIconTextGap(7);
      this.jCheckBox.setBorder(new EmptyBorder(0, 0, 0, 0));
      addRow(jPanel3, gridBagConstraints, count++, this.jCheckBox, 0, 16);
      this.loginWindowButton.setPreferredSize(new Dimension(300, 39));
      addRow(jPanel3, gridBagConstraints, count++, this.loginWindowButton, 0, 8);
      this.jProgressBar.setOpaque(false);
      this.jProgressBar.setBorderPainted(false);
      this.jProgressBar.setForeground(accentColor);
      this.jProgressBar.setBackground(new Color(35, 42, 60));
      this.jProgressBar.setPreferredSize(new Dimension(1, 2));
      this.jProgressBar.setVisible(false);
      addRow(jPanel3, gridBagConstraints, count++, this.jProgressBar, 0, 5);
      this.jTextArea.setFont(createFont(11, 0));
      this.jTextArea.setForeground(textColor);
      this.jTextArea.setOpaque(false);
      this.jTextArea.setEditable(false);
      this.jTextArea.setFocusable(false);
      this.jTextArea.setLineWrap(true);
      this.jTextArea.setWrapStyleWord(true);
      this.jTextArea.setBorder(null);
      this.jTextArea.setPreferredSize(new Dimension(300, 32));
      addRow(jPanel3, gridBagConstraints, count++, this.jTextArea, 0, 0);
      this.cancelAutoSignInButton.setPreferredSize(new Dimension(128, 23));
      this.cancelAutoSignInButton.setVisible(false);
      JPanel jPanel4 = createPanel(new FlowLayout(0, 0, 0));
      jPanel4.add(this.cancelAutoSignInButton);
      jPanel4.setPreferredSize(new Dimension(300, 23));
      addRow(jPanel3, gridBagConstraints, count++, jPanel4, 0, 0);
      gridBagConstraints.gridy = count;
      gridBagConstraints.weighty = 1.0;
      jPanel3.add(Box.createVerticalGlue(), gridBagConstraints);
      this.loginBackdropPanel.add(jPanel3, "Center");
      this.attachDragListener(jPanel3);
      JPanel jPanel5 = createPanel(new BorderLayout());
      String text2 = text == null ? "" : text;
      String text3 = text2.length() > 12 ? text2.substring(0, 6) + " \u00b7\u00b7\u00b7 " + text2.substring(text2.length() - 6) : text2;
      JLabel jLabel5 = createLabel("HWID  " + text3, 10, 0, textColor);
      jLabel5.setToolTipText("Device ID preview. Copy the full HWID with the button.");
      jPanel5.add(jLabel5, "West");
      this.copyHwidButton.setPreferredSize(new Dimension(78, 24));
      jPanel5.add(this.copyHwidButton, "East");
      this.loginBackdropPanel.add(jPanel5, "South");
      this.attachDragListener(jPanel5);
      this.attachDragListener(jLabel5);
      this.setContentPane(this.loginBackdropPanel);
      this.getRootPane().setDefaultButton(this.loginWindowButton);
      this.getRootPane().registerKeyboardAction(this::closeWindowOnEscape, KeyStroke.getKeyStroke(27, 0), 2);
      this.loginBackdropPanel.setPreferredSize(new Dimension(420, 460));
      this.pack();
      Rectangle rectangle = new Rectangle(this.getGraphicsConfiguration().getBounds());
      Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(this.getGraphicsConfiguration());
      rectangle.x = rectangle.x + insets.left;
      rectangle.y = rectangle.y + insets.top;
      rectangle.width = rectangle.width - (insets.left + insets.right);
      rectangle.height = rectangle.height - (insets.top + insets.bottom);
      this.setLocation(rectangle.x + Math.max(0, (rectangle.width - this.getWidth()) / 2), rectangle.y + Math.max(0, (rectangle.height - this.getHeight()) / 2));
      this.addWindowListener(new LoginWindowCloseAdapter(this));
   }

   public JTextField getJTextField() {
      return this.jTextField;
   }

   public JPasswordField getJPasswordField() {
      return this.jPasswordField;
   }

   public JCheckBox getJCheckBox() {
      return this.jCheckBox;
   }

   public JButton getLoginWindowButton() {
      return this.loginWindowButton;
   }

   public JButton getLoginWindowButton2() {
      return this.copyHwidButton;
   }

   public JButton getLoginWindowButton4() {
      return this.cancelAutoSignInButton;
   }

   public boolean isFlagValue2() {
      return this.windowBlurEnabled;
   }

   public void setExtraButtonVisible(boolean flag) {
      this.cancelAutoSignInButton.setVisible(flag);
   }

   public void setStatus(String text, boolean flag) {
      String text2 = text == null ? "" : text;
      this.jTextArea.setText(text2.length() > 240 ? text2.substring(0, 240) + "\u2026" : text2);
      this.jTextArea.setForeground(flag ? new Color(255, 154, 166) : textColor);
      this.jTextArea.setCaretPosition(0);
   }

   public void setControlsEnabled(boolean flag) {
      this.loginWindowButton.setEnabled(!flag);
      this.copyHwidButton.setEnabled(!flag);
      this.jCheckBox.setEnabled(!flag);
      this.jTextField.setEditable(!flag);
      this.jPasswordField.setEditable(!flag);
      this.passwordToggleButton.setEnabled(!flag);
      this.loginWindowButton.setText(flag ? "Signing in\u2026" : "Sign in  \u2192");
      this.jProgressBar.setVisible(flag);
      this.jProgressBar.setIndeterminate(flag);
   }

   public void showLoginWindow() {
      this.applyAlwaysOnTop(true);
      this.setVisible(true);
      this.windowBlurEnabled = this.getBackground().getAlpha() < 255 && WindowBlurUtil.apply(this);
      this.loginBackdropPanel.flagValue = this.windowBlurEnabled && this.getBackground().getAlpha() < 255;
      this.loginBackdropPanel.repaint();
      this.toFront();
      this.requestFocus();
   }

   private void applyAlwaysOnTop(boolean flag) {
      try {
         this.setAlwaysOnTop(flag);
      } catch (UnsupportedOperationException | SecurityException securityException) {
      }

      this.pinToggleButton.setText(this.isAlwaysOnTop() ? "Pin: On" : "Pin: Off");
      this.pinToggleButton.setToolTipText(this.isAlwaysOnTop() ? "Unpin this window" : "Keep this window on top");
   }

   public void runLoginLoop() {
      if (!SwingUtilities.isEventDispatchThread()) {
         throw new IllegalStateException("Login window must run on EDT");
      } else {
         SecondaryLoop secondaryLoop = Toolkit.getDefaultToolkit().getSystemEventQueue().createSecondaryLoop();
         LoginWindowCloseListener loginWindowCloseListener = new LoginWindowCloseListener(this, secondaryLoop);
         this.addWindowListener(loginWindowCloseListener);

         try {
            this.showLoginWindow();
            if (this.isDisplayable() && !secondaryLoop.enter()) {
               throw new IllegalStateException("Login event loop did not start");
            }
         } finally {
            this.removeWindowListener(loginWindowCloseListener);
            if (this.isDisplayable()) {
               this.dispose();
            }
         }
      }
   }

   private void attachDragListener(Component component) {
      WindowDragAdapter windowDragAdapter = new WindowDragAdapter(this);
      component.addMouseListener(windowDragAdapter);
      component.addMouseMotionListener(windowDragAdapter);
   }

   public static Font createFont(int index, int index2) {
      return new Font("Segoe UI", index2, index);
   }

   private static JLabel createLabel(String text, int index, int index2, Color color) {
      JLabel jLabel = new JLabel(text);
      jLabel.setFont(createFont(index, index2));
      jLabel.setForeground(color);
      return jLabel;
   }

   private static JPanel createPanel(LayoutManager layoutManager) {
      JPanel jPanel = new JPanel(layoutManager);
      jPanel.setOpaque(false);
      return jPanel;
   }

   private static void addRow(JPanel jPanel, GridBagConstraints gridBagConstraints, int index, Component component, int index2, int index3) {
      gridBagConstraints.gridy = index;
      gridBagConstraints.insets = new Insets(index2, 0, index3, 0);
      jPanel.add(component, gridBagConstraints);
   }

   private static void styleTextField(JTextField jTextField2) {
      jTextField2.setOpaque(false);
      jTextField2.setBorder(new EmptyBorder(0, 2, 0, 2));
      jTextField2.setFont(createFont(15, 0));
      jTextField2.setForeground(color);
      jTextField2.setCaretColor(accentColor);
      jTextField2.setSelectionColor(new Color(83, 97, 154));
      jTextField2.setSelectedTextColor(Color.WHITE);
   }

   private static JPanel buildSearchFieldPanel(JTextField jTextField2, Component component) {
      RoundedSearchFieldPanel roundedSearchFieldPanel = new RoundedSearchFieldPanel(jTextField2);
      roundedSearchFieldPanel.setOpaque(false);
      roundedSearchFieldPanel.setBorder(new EmptyBorder(6, 11, 6, 7));
      roundedSearchFieldPanel.setPreferredSize(new Dimension(300, 40));
      roundedSearchFieldPanel.add(jTextField2, "Center");
      if (component != null) {
         roundedSearchFieldPanel.add(component, "East");
      }

      jTextField2.addFocusListener(new PanelRepaintFocusListener(roundedSearchFieldPanel));
      return roundedSearchFieldPanel;
   }

   public static Graphics2D createAntialiasedGraphics(Graphics graphics) {
      Graphics2D graphics2D = (Graphics2D)graphics.create();
      graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      return graphics2D;
   }

   private static BufferedImage createRoundedIconImage(int index) {
      BufferedImage bufferedImage = new BufferedImage(index, index, 2);
      Graphics2D graphics2D = bufferedImage.createGraphics();
      Graphics2D graphics2D2 = createAntialiasedGraphics(graphics2D);
      graphics2D.dispose();
      graphics2D2.setColor(new Color(24, 31, 52));
      graphics2D2.fillRoundRect(0, 0, index, index, index / 4, index / 4);
      graphics2D2.setColor(accentColor);
      graphics2D2.setFont(new Font("Segoe UI", 1, Math.round((float)index * 0.67F)));
      FontMetrics fontMetrics = graphics2D2.getFontMetrics();
      graphics2D2.drawString("L", (index - fontMetrics.stringWidth("L")) / 2, (index - fontMetrics.getHeight()) / 2 + fontMetrics.getAscent());
      graphics2D2.dispose();
      return bufferedImage;
   }

   private void closeWindowOnEscape(ActionEvent actionEvent) {
      this.dispatchEvent(new WindowEvent(this, 201));
   }

   private void togglePasswordVisibility(ActionEvent actionEvent) {
      this.flagValue = !this.flagValue;
      this.jPasswordField.setEchoChar(this.flagValue ? '\u0000' : this.character);
      this.passwordToggleButton.setText(this.flagValue ? "Hide" : "Show");
   }

   private void closeWindowAction(ActionEvent actionEvent) {
      this.dispatchEvent(new WindowEvent(this, 201));
   }

   private void minimizeToTaskbar(ActionEvent actionEvent) {
      this.setState(1);
   }

   private void toggleAlwaysOnTop(ActionEvent actionEvent) {
      this.applyAlwaysOnTop(!this.isAlwaysOnTop());
   }
}
