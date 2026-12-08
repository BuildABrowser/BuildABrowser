package net.buildabrowser.babbrowser.painter.skija;

import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontHinting;
import io.github.humbleui.skija.FontMgr;
import io.github.humbleui.skija.FontSlant;
import io.github.humbleui.skija.FontStyle;
import io.github.humbleui.skija.FontWidth;
import io.github.humbleui.skija.Typeface;
import net.buildabrowser.babbrowser.painter.core.FontResourceLoader;
import net.buildabrowser.babbrowser.textshaping.core.FontFamily;
import net.buildabrowser.babbrowser.textshaping.core.FontIdentifier;
import net.buildabrowser.babbrowser.textshaping.core.FontOptions;
import net.buildabrowser.babbrowser.textshaping.core.FontResource;

public class SkijaFontResourceLoader implements FontResourceLoader {

  private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");
  private static final boolean IS_MAC = System.getProperty("os.name").toLowerCase().contains("mac");

  private static final FontMgr manager = FontMgr.getDefault();

  // TODO: Also a way to register a new font

  @Override
  public FontResource load(FontFamily family, FontOptions options) {
    // TODO: Respect the isGeneric flag. We need to distinguish between a generic monospace font, and a literal
    // font named "monospace", per the spec, so figure out how to do so in Skija
    FontStyle style = toFontStyle(options);
    Typeface typeface = manager.matchFamilyStyle(remapFamilyName(family), style);
    if (typeface == null) return null;

    return typefaceToFont(options, typeface);
  }

  private FontStyle toFontStyle(FontOptions options) {
    FontSlant slant = switch (options.fontStyle()) {
      case NORMAL -> FontSlant.UPRIGHT;
      // TODO: Properly support left, right, and angled
      case ITALIC, LEFT, RIGHT -> FontSlant.ITALIC;
      case OBLIQUE -> FontSlant.OBLIQUE;
      default -> throw new UnsupportedOperationException(
        "Unrecognized font style: " + options.fontStyle());
    };
    
    return new FontStyle(
      options.weight(), FontWidth.NORMAL, slant);
  }

  @Override
  public FontResource loadFallback(FontOptions options, int codepoint) {
    String[] prefFamilies = new String[options.families().size()];
    for (int i = 0; i < prefFamilies.length; i++) {
      prefFamilies[i] = remapFamilyName(options.families().get(i));
    }

    FontStyle style = toFontStyle(options);
    Typeface typeface = FontMgr.getDefault().matchFamiliesStyleCharacter(
      prefFamilies,
      style,
      null, // TODO: Use lang attribute
      codepoint
    );

    if (typeface == null) return null;

    return typefaceToFont(options, typeface);
  }

  private FontResource typefaceToFont(FontOptions options, Typeface typeface) {
    Font font = new Font(typeface, options.size());
    font.setSubpixel(true);
    font.setMetricsLinear(true);
    font.setHinting(FontHinting.NONE);

    FontIdentifier identifier = new SkijaFontIdentifier(font);
    return new SkijaFontResource(typeface, identifier);
  }

  private String remapFamilyName(FontFamily family) {
   return family.isGeneric() ?
      resolveGenericFamily(family.name()) :
      family.name();
  }

  private String resolveGenericFamily(String genericName) {
    if (IS_MAC) return switch (genericName.toLowerCase()) {
      case "sans-serif" -> "Helvetica";
      case "serif" -> "Times";
      case "monospace" -> "Courier";
      default -> "Helvetica";
    };

    if (IS_WINDOWS) {
      return switch (genericName.toLowerCase()) {
        case "sans-serif" -> "Segoe UI";
        case "serif" -> "Times New Roman";
        case "monospace" -> "Consolas";
        default -> "Segoe UI";
      };
    }

    return genericName;
  }
  
}
