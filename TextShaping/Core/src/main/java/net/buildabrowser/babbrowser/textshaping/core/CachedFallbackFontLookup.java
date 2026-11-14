package net.buildabrowser.babbrowser.textshaping.core;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Set;

public class CachedFallbackFontLookup implements FallbackFontLookup {
  
  private final Set<OneLoadedFont> loadedFonts = new LinkedHashSet<>(1);
  private final FallbackFontLookup innerLookup;

  public CachedFallbackFontLookup(FallbackFontLookup innerLookup) {
    this.innerLookup = innerLookup;
  }

  @Override
  public OneLoadedFont lookupFallback(int codepoint) throws IOException {
    for (OneLoadedFont fallback: loadedFonts) {
      if (fallback.supportsCodePoint(codepoint)) {
        return fallback;
      }
    }

    OneLoadedFont loadedFont = innerLookup.lookupFallback(codepoint);
    if (loadedFont != null) {
      loadedFonts.add(loadedFont);
    }

    return loadedFont;
  }

}
