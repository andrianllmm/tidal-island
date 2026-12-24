package io.tidalisland.engine;

import io.tidalisland.config.Config;
import java.awt.Frame;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * The game window.
 */
public class GameWindow extends Frame {

  private final GameCanvas canvas;
  private final GraphicsDevice graphicsDevice;
  private boolean isFullscreen = false;

  /**
   * Creates a new game window.
   */
  public GameWindow(Game game, GameCanvas canvas) {
    super("Tidal Island");
    this.canvas = canvas;
    this.graphicsDevice = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();

    try {
      Image icon = ImageIO.read(getClass().getResource("/icon.png"));
      setIconImage(icon);
    } catch (IOException | IllegalArgumentException e) {
      System.err.println("Failed to load icon: " + e.getMessage());
    }

    add(canvas);
    pack();
    canvas.requestFocus();
    canvas.requestFocusInWindow();
    canvas.setOnToggleFullscreen(this::toggleFullscreen);

    setResizable(true);
    setLocationRelativeTo(null);

    // Handle closing the window
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        exitFullscreen();
        if (game != null) {
          game.stop();
        }
        dispose();
        System.exit(0);
      }
    });

    // Keep the viewport in sync with the actual canvas size, windowed or fullscreen
    canvas.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        syncViewport();
      }
    });
  }

  /**
   * Toggles fullscreen mode.
   */
  public void toggleFullscreen() {
    if (isFullscreen) {
      exitFullscreen();
    } else {
      enterFullscreen();
    }
  }

  /**
   * Enters fullscreen mode.
   */
  private void enterFullscreen() {
    if (!graphicsDevice.isFullScreenSupported()) {
      System.err.println("Fullscreen not supported on this device");
      return;
    }

    try {
      isFullscreen = true; // set first so a failure below can be rolled back

      dispose();
      setUndecorated(true);
      setResizable(false);

      graphicsDevice.setFullScreenWindow(this);

      validate();
      repaint();

      setVisible(true);
      syncViewport();
      canvas.requestFocus();
      canvas.requestFocusInWindow();
    } catch (Exception e) {
      System.err.println("Failed to enter fullscreen: " + e.getMessage());
      exitFullscreen();
    }
  }

  /**
   * Exits fullscreen mode.
   */
  private void exitFullscreen() {
    if (isFullscreen) {
      try {
        graphicsDevice.setFullScreenWindow(null);
        dispose();
        setUndecorated(false);
        setResizable(true);

        validate();
        repaint();

        isFullscreen = false;

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        syncViewport(); // no resize event is sent on exit
        canvas.requestFocus();
        canvas.requestFocusInWindow();
      } catch (Exception e) {
        System.err.println("Failed to exit fullscreen: " + e.getMessage());
      }
    }
  }

  /**
   * Updates the viewport to the current canvas size.
   */
  private void syncViewport() {
    Config.get().updateScreenDimensions(canvas.getWidth(), canvas.getHeight());
  }

  public boolean isFullscreen() {
    return isFullscreen;
  }
}
