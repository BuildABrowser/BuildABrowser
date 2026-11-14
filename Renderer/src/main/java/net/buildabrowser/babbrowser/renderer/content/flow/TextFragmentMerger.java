package net.buildabrowser.babbrowser.renderer.content.flow;

import net.buildabrowser.babbrowser.textshaping.core.ShapedText;
import net.buildabrowser.babbrowser.textshaping.core.TextRun;

public class TextFragmentMerger {
  
  private TextFragmentMerger() {}

  public static TextRun mergeTextRuns(TextRun textRuns) {
    if (textRuns == null || textRuns.next() == null) return textRuns;
    
    TextRun refRun = null;
    TextRun prevRun = null;
    TextRun nextRun = textRuns;
    StringBuilder fallbackTextBuilder = nextRun == null ? null : new StringBuilder();
    while (nextRun != null) {
      TextRun currentRun = nextRun;
      if (
        refRun != null
        && currentRun.shapedText().fontIdentifier()
          != refRun.shapedText().fontIdentifier()
      ) {
        TextRun newRun = mergeTextRuns(refRun, currentRun, fallbackTextBuilder);
        textRuns = addRun(textRuns, prevRun, newRun);
        prevRun = newRun;

        refRun = null;
      }
      if (refRun == null) {
        refRun = currentRun;
      }
      nextRun = nextRun.next();
    }

    if (refRun != null) {
      TextRun newRun = mergeTextRuns(refRun, null, fallbackTextBuilder);
      textRuns = addRun(textRuns, prevRun, newRun);
      prevRun = newRun;
    }

    return textRuns;
  }

  private static TextRun addRun(TextRun textRuns, TextRun prevRun, TextRun newRun) {
    if (prevRun == null) {
      return newRun;
    } else {
      prevRun.setNext(newRun);
      return textRuns;
    }
  }

  private static TextRun mergeTextRuns(
    TextRun startRun, TextRun stopRun,
    StringBuilder fallbackTextBuilder
  ) {
    if (startRun == stopRun || startRun.next() == stopRun) return startRun;
    float baseOffsetX = startRun.offsetX();
    float baseOffsetY = startRun.offsetY();

    // TODO: Handle glyphs null
    boolean useGlyphs = true;
    int glyphsSize = 0;
    int posSize = 0;
    float runSize = 0;
    int fallbackTextSize = 0;

    TextRun nextRun = startRun;
    while (nextRun != stopRun) {
      ShapedText currentShape = nextRun.shapedText();
      nextRun = nextRun.next();
      runSize += currentShape.runSize();
      fallbackTextSize += currentShape.fallbackText().length();

      if (currentShape.glyphs() == null) {
        useGlyphs = false;
      } else {
        glyphsSize += currentShape.glyphs().length;
        posSize += currentShape.positionsXYIntl().length;
      }
    }

    int glyphsPos = 0;
    int posPos = 0;
    short[] glyphs = useGlyphs ? new short[glyphsSize] : null;
    float[] positionXYIntl = useGlyphs ? new float[posSize] : null;
    fallbackTextBuilder.setLength(fallbackTextSize);
    fallbackTextBuilder.setLength(0);
    nextRun = startRun;
    while (nextRun != stopRun) {
      TextRun currentRun = nextRun;
      nextRun = nextRun.next();
      ShapedText currentShape = currentRun.shapedText();
      
      fallbackTextBuilder.append(currentShape.fallbackText());
      if (!useGlyphs) continue;

      int currentGlyphsLen = currentShape.glyphs().length;
      System.arraycopy(
        currentShape.glyphs(), 0,
        glyphs, glyphsPos,
        currentGlyphsLen);
      glyphsPos += currentGlyphsLen;

      float[] currentPosXY = currentShape.positionsXYIntl();
      float offsetX = currentRun.offsetX() - baseOffsetX;
      float offsetY = currentRun.offsetY() - baseOffsetY;
      for (int pos = 0; pos < currentPosXY.length; pos += 2) {
        positionXYIntl[posPos++] = currentPosXY[pos] + offsetX;
        positionXYIntl[posPos++] = currentPosXY[pos + 1] + offsetY;
      }
    }

    ShapedText newShape = new ShapedText(
      glyphs, positionXYIntl, runSize,
      fallbackTextBuilder.toString(),
      startRun.shapedText().fontIdentifier());
    TextRun newRun = new TextRun(baseOffsetX, baseOffsetY, newShape);
    newRun.setNext(nextRun);
    return newRun;
  }

}
