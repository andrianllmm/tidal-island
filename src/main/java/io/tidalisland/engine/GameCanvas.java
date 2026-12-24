package io.tidalisland.engine;

import io.tidalisland.config.Config;
import io.tidalisland.input.Action;
import io.tidalisland.input.KeyHandler;
import io.tidalisland.input.MouseHandler;
import io.tidalisland.states.GameStateManager;
import io.tidalisland.states.TitleState;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * The game canvas.
 */
public class GameCanvas extends Canvas {

  private KeyHandler keys;
  private MouseHandler mouse;
  private GameStateManager gsm;

  private Runnable onToggleFullscreen;

  /**
   * Initializes the canvas.
   */
  public GameCanvas() {
    setPreferredSize(new Dimension(Config.screenWidth(), Config.screenHeight()));
    setMinimumSize(new Dimension(Config.screenWidth() / 2, Config.screenHeight() / 2));
    setBackground(Color.BLACK);
    setIgnoreRepaint(true);

    keys = new KeyHandler();
    mouse = new MouseHandler();

    addKeyListener(keys);
    addMouseListener(mouse);
    addMouseMotionListener(mouse);
    addMouseWheelListener(mouse);

    setFocusable(true);
    requestFocus();
    requestFocusInWindow();

    gsm = new GameStateManager();
    gsm.push(new TitleState(gsm, keys, mouse));
  }

  /**
   * Updates the game.
   */
  public void update() {
    gsm.update();
    // Toggling recreates the window, which can drop key releases. Wait for the toggle key's release
    // and clear any other held keys so none get stuck.
    if (keys.isJustReleased(Action.TOGGLE_FULLSCREEN) && onToggleFullscreen != null) {
      onToggleFullscreen.run();
      keys.releaseAll();
    }
  }

  /**
   * Renders the game.
   */
  protected void render(Graphics g) {
    Graphics2D g2 = (Graphics2D) g;
    gsm.render(g2);
  }

  /**
   * Called at the end of each frame.
   */
  public void endFrame() {
    keys.endFrame();
    mouse.endFrame();
  }

  public void setOnToggleFullscreen(Runnable callback) {
    this.onToggleFullscreen = callback;
  }
}
