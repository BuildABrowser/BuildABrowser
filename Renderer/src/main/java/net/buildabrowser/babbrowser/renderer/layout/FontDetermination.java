package net.buildabrowser.babbrowser.renderer.layout;

import java.util.ArrayList;
import java.util.List;

import net.buildabrowser.babbrowser.common.util.CommonUtil;
import net.buildabrowser.babbrowser.cssbase.property.CSSProperty;
import net.buildabrowser.babbrowser.cssbase.property.CSSValue;
import net.buildabrowser.babbrowser.cssbase.property.PropertyContainer;
import net.buildabrowser.babbrowser.cssbase.property.PropertyValueParserUtil.ManyResult;
import net.buildabrowser.babbrowser.cssbase.property.font.FontFamilyValue;
import net.buildabrowser.babbrowser.cssbase.property.font.FontNameValue;
import net.buildabrowser.babbrowser.cssbase.property.font.FontNamedSizeValue;
import net.buildabrowser.babbrowser.cssbase.property.font.FontStyleValue;
import net.buildabrowser.babbrowser.cssbase.property.font.FontWeightValue;
import net.buildabrowser.babbrowser.cssbase.property.font.FontWeightValue.RelativeFontWeightValue;
import net.buildabrowser.babbrowser.renderer.content.common.SizingUtil;
import net.buildabrowser.babbrowser.textshaping.core.FontFamily;
import net.buildabrowser.babbrowser.textshaping.core.FontOptions;
import net.buildabrowser.babbrowser.textshaping.core.LoadedFont;
import net.buildabrowser.babbrowser.textshaping.core.FontOptions.FontStyle;

public final class FontDetermination {
  
  private FontDetermination() {}

  public static FontDeterminationContext determineFont(
    FontDeterminationContext parentDetermination,
    PropertyContainer properties,
    LayoutContext parentContext
  ) {
    float fontSize = parentDetermination.fontSize();
    if (!properties.wasInherited(CSSProperty.FONT_SIZE)) {
      fontSize = determineNewFontSize(fontSize, properties, parentContext);
    }

    int fontWeight = parentDetermination.fontWeight();
    if (!properties.wasInherited(CSSProperty.FONT_WEIGHT)) {
      fontWeight = determineNewFontWeight(fontWeight, properties);
    }

    FontStyle fontStyle = parentDetermination.fontStyle();
    if (!properties.wasInherited(CSSProperty.FONT_STYLE)) {
      fontStyle = determineNewFontStyle(properties);
    }

    ManyResult fontFamily = (ManyResult) properties.get(CSSProperty.FONT_FAMILY);

    boolean wasChanged =
      fontSize != parentDetermination.fontSize()
      || fontWeight != parentDetermination.fontWeight()
      || !fontFamily.equals(parentDetermination.fontFamily())
      || !fontStyle.equals(parentDetermination.fontStyle());

    LoadedFont font = parentDetermination.font();
    if (wasChanged) {
      List<FontFamily> fontFamilies = collectFamilies(fontFamily);
      FontOptions options = new FontOptions(fontFamilies, fontSize, fontWeight, fontStyle);
      font = CommonUtil.rethrow(() ->
        parentContext.global().fontCache().load(options));
    }

    return new FontDeterminationContext(
      font, fontSize, fontWeight, fontStyle, fontFamily);
  }

  private static float determineNewFontSize(
    float parentSize,
    PropertyContainer properties,
    LayoutContext parentContext
  ) {
    CSSValue fontSizeValue = properties.get(CSSProperty.FONT_SIZE);
    if (fontSizeValue instanceof FontNamedSizeValue fontNamedSizeValue) {
      if (fontNamedSizeValue.isAbsolute()) {
        return parentContext.rootMetrics().size() * fontNamedSizeValue.scaling();
      } else {
        // TODO: Check if it matches an absolute anyways
        return parentSize * fontNamedSizeValue.scaling();
      }
    } else {
      LayoutConstraint intendedSize = SizingUtil.evaluateBaseSize(
        parentContext, LayoutConstraint.of(parentSize), fontSizeValue);
      assert intendedSize.isBounded();
      return intendedSize.value();
    }
  }

  private static int determineNewFontWeight(
    int fontWeight,
    PropertyContainer properties
  ) {
    CSSValue fontWeightValue = properties.get(CSSProperty.FONT_WEIGHT);
    if (fontWeightValue.equals(RelativeFontWeightValue.BOLDER)) {
      return bolder(fontWeight);
    } else if (fontWeightValue.equals(RelativeFontWeightValue.LIGHTER)) {
      return lighter(fontWeight);
    }

    assert fontWeightValue instanceof FontWeightValue;
    return ((FontWeightValue) fontWeightValue).weight();
  }

  private static FontStyle determineNewFontStyle(PropertyContainer properties) {
    FontStyleValue fontStyleValue = (FontStyleValue) properties.get(CSSProperty.FONT_STYLE);
    return switch(fontStyleValue) {
      case NORMAL -> FontStyle.NORMAL;
      case ITALIC -> FontStyle.ITALIC;
      case LEFT -> FontStyle.LEFT;
      case RIGHT -> FontStyle.RIGHT;
      case OBLIQUE -> FontStyle.OBLIQUE;
      default -> throw new UnsupportedOperationException(
        "Unrecognized font style value: " + fontStyleValue);
    };
  }

  private static int bolder(int boldness) {
    if (boldness < 350) {
      return 400;
    } else if (boldness < 550) {
      return 700;
    } else if (boldness < 900) {
      return 900;
    } else {
      return boldness;
    }
  }

  private static int lighter(int boldness) {
    if (boldness < 100) {
      return boldness;
    } else if (boldness < 550) {
      return 100;
    } else if (boldness < 750) {
      return 400;
    } else {
      return 700;
    }
  }

  private static List<FontFamily> collectFamilies(ManyResult familyIds) {
    List<FontFamily> families = new ArrayList<>(familyIds.values().size());
    for (CSSValue value: familyIds.values()) {
      if (value instanceof FontNameValue fontNameValue) {
        families.add(FontFamily.named(fontNameValue.name()));
      } else if (value.equals(FontFamilyValue.MONOSPACE)) {
        families.add(FontFamily.MONOSPACE);
      } else if (value.equals(FontFamilyValue.SERIF)) {
        families.add(FontFamily.SERIF);
      } else if (value.equals(FontFamilyValue.SANS_SERIF)) {
        families.add(FontFamily.SANS_SERIF);
      } else {
        throw new UnsupportedOperationException("Don't recognize supplied CSS value!");
      }
    }

    // TODO: Replace this with a proper font loading system
    families.add(FontFamily.SANS_SERIF);
    return families;
  }

  public static record FontDeterminationContext(
    LoadedFont font,
    float fontSize,
    int fontWeight,
    FontStyle fontStyle,
    ManyResult fontFamily
  ) {}

}
