package net.buildabrowser.babbrowser.textshaping.core;

public record ShapedText(
  short[] glyphs,
  float[] positionsXYIntl,
  float runSize,
  String fallbackText,
  FontIdentifier fontIdentifier
) {
  
}
