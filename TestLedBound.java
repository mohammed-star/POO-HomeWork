import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class TestLedBound {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Leds Synchronisées");
        LedBound ledA = new LedBound();
        LedBound ledB = new LedBound();

        ledA.setColor(Color.RED);
        ledB.setColor(Color.RED);
        ledA.setOn(true);
        ledB.setOn(false);

        ledA.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                if ("on".equals(evt.getPropertyName())) {
                    ledB.setOn(!ledA.isOn());
                }
            }
        });

        JButton toggleButton = new JButton("Inverser A");
        toggleButton.addActionListener(e -> ledA.inverse());

        frame.setLayout(new FlowLayout());
        frame.add(ledA);
        frame.add(ledB);
        frame.add(toggleButton);

        frame.setSize(300, 150);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}