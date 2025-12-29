import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.sound.sampled.*;

public class ClockAndTimerApp extends JFrame {

    private JLabel clockLabel, countdownLabel;
    private JTextField countdownInput;
    private JButton startCountdown, toggleButton;
    private Timer clockTimer, countdownTimer, colorTimer;
    private boolean is24Hour = true;
    private int timeLeft;
    private Color baseColor = Color.WHITE;

    public ClockAndTimerApp() {
        setTitle("Digital Clock & Countdown Timer");
        setSize(400, 400);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(baseColor);

        clockLabel = new JLabel();
        clockLabel.setFont(new Font("Consolas", Font.BOLD, 36));
        clockLabel.setBounds(80, 40, 250, 50);

        toggleButton = new JButton("Switch to 12-Hour");
        toggleButton.setBounds(110, 100, 160, 30);
        toggleButton.addActionListener(e -> toggleClockMode());

        countdownLabel = new JLabel("Countdown: ");
        countdownLabel.setFont(new Font("Consolas", Font.BOLD, 24));
        countdownLabel.setBounds(100, 170, 250, 40);

        countdownInput = new JTextField("10");
        countdownInput.setBounds(100, 220, 60, 30);

        startCountdown = new JButton("Start Countdown");
        startCountdown.setBounds(180, 220, 150, 30);
        startCountdown.addActionListener(e -> startCountdownTimer());

        add(clockLabel);
        add(toggleButton);
        add(countdownLabel);
        add(countdownInput);
        add(startCountdown);

        startClock();
        setVisible(true);
    }

    private void startClock() {
        clockTimer = new Timer(1000, e -> {
            String pattern = is24Hour ? "HH:mm:ss" : "hh:mm:ss a";
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            clockLabel.setText(sdf.format(new Date()));
        });
        clockTimer.start();
    }

    private void toggleClockMode() {
        is24Hour = !is24Hour;
        toggleButton.setText(is24Hour ? "Switch to 12-Hour" : "Switch to 24-Hour");
    }

    private void startCountdownTimer() {
        try {
            timeLeft = Integer.parseInt(countdownInput.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number of seconds.");
            return;
        }

        countdownLabel.setText("Countdown: " + timeLeft);
        if (countdownTimer != null && countdownTimer.isRunning()) countdownTimer.stop();

        countdownTimer = new Timer(1000, e -> {
            if (timeLeft > 0) {
                timeLeft--;
                countdownLabel.setText("Countdown: " + timeLeft);
            } else {
                ((Timer) e.getSource()).stop();
                countdownLabel.setText("Time’s Up!");
                playSound("alert.wav");
                animateBackground();
            }
        });
        countdownTimer.start();
    }

    private void playSound(String fileName) {
        try {
            File soundFile = new File(fileName);
            if (!soundFile.exists()) {
                System.out.println("Sound file not found, skipping sound alert.");
                return;
            }
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(soundFile));
            clip.start();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void animateBackground() {
        if (colorTimer != null && colorTimer.isRunning()) colorTimer.stop();
        colorTimer = new Timer(200, new ActionListener() {
            int counter = 0;
            boolean toggle = false;
            public void actionPerformed(ActionEvent e) {
                getContentPane().setBackground(toggle ? Color.RED : Color.ORANGE);
                toggle = !toggle;
                counter++;
                if (counter > 10) {
                    ((Timer) e.getSource()).stop();
                    getContentPane().setBackground(baseColor);
                }
            }
        });
        colorTimer.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClockAndTimerApp::new);
    }
}
