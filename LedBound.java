import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class LedBound extends JPanel {
    private Color color;
    private boolean on;
    private PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    public LedBound() {
        this.color = Color.RED;
        this.on = false;
        setPreferredSize(new Dimension(50, 50));
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        Color old = this.color;
        this.color = color;
        pcs.firePropertyChange("color", old, color);
        repaint();
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        boolean old = this.on;
        this.on = on;
        pcs.firePropertyChange("on", old, on);
        repaint();
    }

    public void inverse() {
        setOn(!on);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (on) {
            g.setColor(color);
        } else {
            g.setColor(Color.GRAY);
        }
        g.fillOval(5, 5, getWidth() - 10, getHeight() - 10);
    }
}