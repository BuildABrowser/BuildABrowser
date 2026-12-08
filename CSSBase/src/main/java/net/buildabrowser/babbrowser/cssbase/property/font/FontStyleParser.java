package net.buildabrowser.babbrowser.cssbase.property.font;

import java.io.IOException;
import java.util.Map;

import net.buildabrowser.babbrowser.cssbase.parser.CSSTokenStream;
import net.buildabrowser.babbrowser.cssbase.property.CSSProperty;
import net.buildabrowser.babbrowser.cssbase.property.CSSValue;
import net.buildabrowser.babbrowser.cssbase.property.PropertyValueParser;
import net.buildabrowser.babbrowser.cssbase.property.PropertyValueParserUtil;

public class FontStyleParser implements PropertyValueParser {

  private static final Map<String, CSSValue> FONT_STYLE_VALUES = Map.of(
    "normal", FontStyleValue.NORMAL,
    "italic", FontStyleValue.ITALIC,
    "left", FontStyleValue.LEFT,
    "right", FontStyleValue.RIGHT,
    "oblique", FontStyleValue.OBLIQUE // TODO: Also include angles
  );

  @Override
  public CSSValue parse(CSSTokenStream stream) throws IOException {
    return PropertyValueParserUtil.parseIdentMap(stream, FONT_STYLE_VALUES);
  }

  @Override
  public CSSProperty relatedProperty() {
    return CSSProperty.FONT_STYLE;
  }
  
}
