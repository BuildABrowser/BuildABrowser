package net.buildabrowser.babbrowser.textshaping.core;

import java.util.List;

public record FontOptions(
  List<FontFamily> families, float size, int weight, FontStyle fontStyle
) {
  
  public static enum FontStyle {
    NORMAL, ITALIC, LEFT, RIGHT, OBLIQUE
  }

}