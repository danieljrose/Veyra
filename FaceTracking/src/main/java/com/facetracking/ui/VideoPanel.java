
package com.facetracking.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

public class VideoPanel extends JPanel {

    private static final String PLACEHOLDER = "Camera is off. Press Start Camera.";

    private BufferedImage currentFrame;

    public VideoPanel() {
        setBackground(Color.BLACK);
    }

    public void updateFrame(BufferedImage image) {
        currentFrame = image;
        repaint();
    }

    /** Returns to the placeholder, so a stopped camera is not a frozen picture. */
    public void clear() {
        currentFrame = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        try {
            if (currentFrame == null) {
                drawPlaceholder(g);
            } else {
                drawFrame(g);
            }

        } finally {
            g.dispose();
        }
    }

    /** Scales the frame to fit, keeping its aspect ratio (letterboxing). */
    private void drawFrame(Graphics2D g) {

        int imageWidth = currentFrame.getWidth();
        int imageHeight = currentFrame.getHeight();

        double scale = Math.min(
                (double) getWidth() / imageWidth,
                (double) getHeight() / imageHeight
        );

        int drawWidth = (int) Math.round(imageWidth * scale);
        int drawHeight = (int) Math.round(imageHeight * scale);

        int x = (getWidth() - drawWidth) / 2;
        int y = (getHeight() - drawHeight) / 2;

        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g.drawImage(currentFrame, x, y, drawWidth, drawHeight, this);
    }

    private void drawPlaceholder(Graphics2D g) {

        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        g.setColor(Color.GRAY);
        g.setFont(getFont().deriveFont(Font.PLAIN, 18f));

        FontMetrics metrics = g.getFontMetrics();

        int x = (getWidth() - metrics.stringWidth(PLACEHOLDER)) / 2;
        int y = (getHeight() + metrics.getAscent()) / 2;

        g.drawString(PLACEHOLDER, x, y);
    }
}
