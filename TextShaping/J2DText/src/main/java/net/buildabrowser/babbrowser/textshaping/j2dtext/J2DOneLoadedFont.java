package net.buildabrowser.babbrowser.textshaping.j2dtext;

import java.awt.Font;
import java.io.IOException;

import net.buildabrowser.babbrowser.textshaping.core.FontMetrics;
import net.buildabrowser.babbrowser.textshaping.core.OneLoadedFont;
import net.buildabrowser.babbrowser.textshaping.core.TextShaper;

public class J2DOneLoadedFont implements OneLoadedFont {

  private final Font font;
  private final TextShaper textShaper;
  private final FontMetrics fontMetrics;

  public J2DOneLoadedFont(
    Font font,
    TextShaper textShaper,
    FontMetrics fontMetrics
  ) {
    this.font = font;
    this.textShaper = textShaper;
    this.fontMetrics = fontMetrics;
  }

  @Override
  public FontMetrics metrics() {
    return this.fontMetrics;
  }

  @Override
  public TextShaper shaper() {
    return this.textShaper;
  }

  @Override
  public boolean supportsCodePoint(int codePoint) {
    return font.canDisplay(codePoint);
  }

  @Override
  public void close() throws IOException {
    // No-Op
  }
  
}
