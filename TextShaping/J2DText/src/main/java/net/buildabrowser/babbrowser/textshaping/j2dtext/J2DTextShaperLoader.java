package net.buildabrowser.babbrowser.textshaping.j2dtext;

import java.awt.Canvas;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.io.IOException;
import java.io.InputStream;

import net.buildabrowser.babbrowser.common.util.BufferUtil;
import net.buildabrowser.babbrowser.textshaping.core.FontOptions;
import net.buildabrowser.babbrowser.textshaping.core.FontResource;
import net.buildabrowser.babbrowser.textshaping.core.OneLoadedFont;
import net.buildabrowser.babbrowser.textshaping.core.TextShaperLoader;

public class J2DTextShaperLoader implements TextShaperLoader {

  @Override
  public OneLoadedFont getOrLoad(
    FontResource resource, FontOptions fontOptions
  ) throws IOException {
    InputStream fontStream = BufferUtil.getBufferAsStream(resource.syncBuffer());
    Font font;
    if (resource.preload() instanceof Font preloadFont) {
      font = preloadFont;
    } else try {
      font = Font
        .createFont(Font.TRUETYPE_FONT, fontStream)
        .deriveFont(
          fontOptions.weight() > 550 ? Font.BOLD : Font.PLAIN,
          Math.round(fontOptions.size()));
    } catch (FontFormatException e) {
      throw new IOException(e);
    }
    
    FontMetrics fontMetrics = new Canvas().getFontMetrics(font);
    J2DTextShaper textShaper = new J2DTextShaper(resource.fontIdentifier(), fontMetrics);
    return new J2DOneLoadedFont(
      font, textShaper,
      new J2DFontMetrics(fontMetrics, fontOptions));
  }
  
}
