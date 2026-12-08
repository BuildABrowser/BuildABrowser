package net.buildabrowser.babbrowser.cssbase.property.text;

import java.io.IOException;
import java.util.Map;

import net.buildabrowser.babbrowser.cssbase.parser.CSSTokenStream;
import net.buildabrowser.babbrowser.cssbase.property.CSSProperty;
import net.buildabrowser.babbrowser.cssbase.property.CSSValue;
import net.buildabrowser.babbrowser.cssbase.property.PropertyValueParser;
import net.buildabrowser.babbrowser.cssbase.property.PropertyValueParserUtil;
import net.buildabrowser.babbrowser.cssbase.property.PropertyValueParserUtil.ManyResult;

public class TextDecorationLineParser implements PropertyValueParser {

  private static final Map<String, CSSValue> TEXT_DECORATION_LINE_VALUES = Map.of(
    "none", CSSValue.NONE,
    "spelling-error", ManyResult.createSpaces(TextDecorationLineValue.SPELLING_ERROR),
    "grammar-error", ManyResult.createSpaces(TextDecorationLineValue.GRAMMAR_ERROR)
  );

  private static final Map<String, CSSValue> TEXT_DECORATION_LINE_MULTI_VALUES = Map.of(
    "underline", TextDecorationLineValue.UNDERLINE,
    "overline", TextDecorationLineValue.OVERLINE,
    "line-through", TextDecorationLineValue.LINE_THROUGH,
    "blink", TextDecorationLineValue.BLINK
  );

  @Override
  public CSSValue parse(CSSTokenStream stream) throws IOException {
    int mark = stream.mark();
    CSSValue singleValue = PropertyValueParserUtil.parseIdentMap(
      stream, TEXT_DECORATION_LINE_VALUES);
    if (!singleValue.isFailure()) {
      stream.discardMark();
      return singleValue;
    }

    stream.restoreMark(mark);
    return PropertyValueParserUtil.parseOneOrMore(
      stream, s -> PropertyValueParserUtil.parseIdentMap(s, TEXT_DECORATION_LINE_MULTI_VALUES));
  }

  @Override
  public CSSProperty relatedProperty() {
    return CSSProperty.TEXT_DECORATION_LINE;
  }
  
}
