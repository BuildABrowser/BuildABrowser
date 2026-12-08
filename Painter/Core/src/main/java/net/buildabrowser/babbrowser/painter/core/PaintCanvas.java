package net.buildabrowser.babbrowser.painter.core;

import java.util.function.Consumer;

import net.buildabrowser.babbrowser.textshaping.core.TextRun;

public interface PaintCanvas {

  void withPaint(Consumer<Paint> alterPaintFunc, Consumer<PaintCanvas> paintFunc);

  void withTransform(Consumer<Transform> alterTransformFunc, Consumer<PaintCanvas> paintFunc);

  void saveTransform(Consumer<PaintCanvas> paintFunc);

  void restoreTransform(Consumer<PaintCanvas> paintFunc);

  void withClip(float x, float y, float w, float h, Consumer<PaintCanvas> paintFunc);

  void withShapedClip(Consumer<ClipShapeSpec> shapeFunc, Consumer<PaintCanvas> paintFunc);

  void drawBox(float x, float y, float w, float h);

  void drawLine(float x, float y, float run, float drop);

  void drawCircle(float x, float y, float r);

  void drawText(float x, float y, TextRun text);

  void drawImage(float x, float y, LoadedImage image);

  void drawImage(float x, float y, float w, float h, LoadedImage image);

  void drawBitMap(float x, float y, PaintBitMap bitMap); 

  default void withPaintAndTransform(
    Consumer<Paint> alterPaintFunc,
    Consumer<Transform> alterTransformFunc,
    Consumer<PaintCanvas> paintFunc
  ) {
    withPaint(
      alterPaintFunc,
      c -> c.withTransform(
        alterTransformFunc,
        paintFunc));
  }

}
