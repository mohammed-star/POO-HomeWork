import javax.swing.*;
import java.awt.*;

public class TestLed {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Test Led");
        Led led = new Led();
        led.setColor(Color.RED);
        led.setOn(true);

        JButton toggleButton = new JButton("On/Off");
        toggleButton.addActionListener(e -> led.inverse());

        frame.setLayout(new FlowLayout());
        frame.add(led);
        frame.add(toggleButton);

        frame.setSize(200, 150);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}