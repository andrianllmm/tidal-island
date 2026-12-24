package io.tidalisland.input;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Canvas;
import java.awt.event.KeyEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KeyHandlerTest {

  private KeyHandler keys;

  @BeforeEach
  void setup() {
    keys = new KeyHandler();
  }

  @Test
  void justReleasedOnlyOnReleaseFrame() {
    keys.keyPressed(event(KeyEvent.KEY_PRESSED));
    assertThat(keys.isJustReleased(Action.TOGGLE_FULLSCREEN)).isFalse();

    keys.keyReleased(event(KeyEvent.KEY_RELEASED));
    assertThat(keys.isJustReleased(Action.TOGGLE_FULLSCREEN)).isTrue();

    keys.endFrame();
    assertThat(keys.isJustReleased(Action.TOGGLE_FULLSCREEN)).isFalse();
  }

  @Test
  void releaseWithoutPressIsIgnored() {
    keys.keyReleased(event(KeyEvent.KEY_RELEASED));
    assertThat(keys.isJustReleased(Action.TOGGLE_FULLSCREEN)).isFalse();
  }

  @Test
  void nextPressRegistersAfterMissedRelease() {
    keys.keyPressed(event(KeyEvent.KEY_PRESSED));
    keys.endFrame();

    keys.releaseAll();
    assertThat(keys.isDown(Action.TOGGLE_FULLSCREEN)).isFalse();

    keys.keyPressed(event(KeyEvent.KEY_PRESSED));
    assertThat(keys.isJustPressed(Action.TOGGLE_FULLSCREEN)).isTrue();
  }

  private KeyEvent event(int id) {
    return new KeyEvent(new Canvas(), id, 0, 0, KeyEvent.VK_F, 'f');
  }
}
