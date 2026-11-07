package net.buildabrowser.babbrowser.textshaping.j2dtext;

import java.awt.FontMetrics;

import net.buildabrowser.babbrowser.textshaping.core.FontIdentifier;
import net.buildabrowser.babbrowser.textshaping.core.ShapedText;
import net.buildabrowser.babbrowser.textshaping.core.TextShaper;

public class J2DTextShaper implements TextShaper {

  private final FontIdentifier fontIdentifier;
  private final FontMetrics fontMetrics;

  public J2DTextShaper(
    FontIdentifier fontIdentifier,
    FontMetrics fontMetrics
  ) {
    this.fontIdentifier = fontIdentifier;
    this.fontMetrics = fontMetrics;
  }

  @Override
  public ShapedText shapeText(String text) {
    return new ShapedText(
      null, null, null,
      fontMetrics.stringWidth(text), text, fontIdentifier);
  }
  
}
