import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Led extends JPanel {
    private Color color;
    private boolean on;

    public Led() {
        this.color = Color.RED;
        this.on = false;
        setPreferredSize(new Dimension(50, 50));
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
        repaint();
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
        repaint();
    }

    public void inverse() {
        this.on = !this.on;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        if (on) {
            g.setColor(color);
        } else {
            g.setColor(Color.GRAY);
        }
        g.fillOval(5, 5, getWidth() - 10, getHeight() - 10);
    }
}