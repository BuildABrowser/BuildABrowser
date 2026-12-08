package net.buildabrowser.babbrowser.renderer.paint;

import net.buildabrowser.babbrowser.painter.core.PaintCanvas;

public final class PaintLineUtil {
  
  private PaintLineUtil() {}

  public static void paintLine(
    PaintCanvas canvas, float x, float y, float run, float drop
  ) {
    canvas.drawLine(x, y, run, drop);
  }

}
