
package com.facetracking.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;

import com.facetracking.detection.DetectionSettings;

public class MainWindow {

    private final JFrame window;
    private final VideoPanel videoPanel;
    private final JButton startButton;
    private final JButton stopButton;
    private final JLabel statusLabel;

    public MainWindow(DetectionSettings settings) {

        window = new JFrame("Face Tracking");
        window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        videoPanel = new VideoPanel();
        videoPanel.setPreferredSize(new Dimension(800, 600));

        startButton = new JButton("Start Camera");
        stopButton = new JButton("Stop Camera");
        stopButton.setEnabled(false);

        JCheckBox mirrorCheckBox = new JCheckBox("Mirror", settings.isMirrored());
        mirrorCheckBox.setToolTipText("Flip the picture like a mirror.");
        mirrorCheckBox.addActionListener(event ->
                settings.setMirrored(mirrorCheckBox.isSelected())
        );

        JLabel strictnessLabel = new JLabel(
                "Strictness: " + settings.getStrictness()
        );

        JSlider strictnessSlider = new JSlider(
                DetectionSettings.MIN_STRICTNESS,
                DetectionSettings.MAX_STRICTNESS,
                settings.getStrictness()
        );
        strictnessSlider.setToolTipText(
                "Low finds more faces (and more false alarms). "
                        + "High is pickier."
        );
        strictnessSlider.addChangeListener(event -> {
            settings.setStrictness(strictnessSlider.getValue());
            strictnessLabel.setText("Strictness: " + strictnessSlider.getValue());
        });

        statusLabel = new JLabel("Camera stopped");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 12, 6, 12));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        controls.add(startButton);
        controls.add(stopButton);
        controls.add(mirrorCheckBox);
        controls.add(strictnessLabel);
        controls.add(strictnessSlider);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(controls, BorderLayout.NORTH);
        bottom.add(statusLabel, BorderLayout.SOUTH);

        window.setLayout(new BorderLayout());
        window.add(videoPanel, BorderLayout.CENTER);
        window.add(bottom, BorderLayout.SOUTH);

        window.setMinimumSize(new Dimension(520, 400));
        window.pack();
        window.setLocationRelativeTo(null);
    }

    public void show() {
        window.setVisible(true);
    }

    public VideoPanel getVideoPanel() {
        return videoPanel;
    }

    public JButton getStartButton() {
        return startButton;
    }

    public JButton getStopButton() {
        return stopButton;
    }

    public void setStatus(String status) {
        statusLabel.setText(status);
    }

    /** Enables whichever button makes sense for the current camera state. */
    public void setCameraRunning(boolean running) {
        startButton.setEnabled(!running);
        stopButton.setEnabled(running);
    }

    public void addWindowListener(java.awt.event.WindowListener listener) {
        window.addWindowListener(listener);
    }

    public void close() {
        window.dispose();
    }
}
