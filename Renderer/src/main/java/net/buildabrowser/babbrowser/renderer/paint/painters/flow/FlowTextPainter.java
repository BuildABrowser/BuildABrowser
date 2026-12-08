package net.buildabrowser.babbrowser.renderer.paint.painters.flow;

import net.buildabrowser.babbrowser.cssbase.property.CSSProperty;
import net.buildabrowser.babbrowser.cssbase.property.CSSValue;
import net.buildabrowser.babbrowser.cssbase.property.PropertyContainer;
import net.buildabrowser.babbrowser.cssbase.property.PropertyValueParserUtil.ManyResult;
import net.buildabrowser.babbrowser.cssbase.property.text.TextDecorationLineValue;
import net.buildabrowser.babbrowser.cssbase.util.PropertiesUtil;
import net.buildabrowser.babbrowser.dom.Text;
import net.buildabrowser.babbrowser.painter.core.PaintCanvas;
import net.buildabrowser.babbrowser.renderer.box.ElementBox;
import net.buildabrowser.babbrowser.renderer.content.flow.FlowUtil;
import net.buildabrowser.babbrowser.renderer.context.SelectionContext;
import net.buildabrowser.babbrowser.renderer.fragment.BoxFragment;
import net.buildabrowser.babbrowser.renderer.fragment.LayoutFragment.Measurement;
import net.buildabrowser.babbrowser.renderer.fragment.TextFragment;
import net.buildabrowser.babbrowser.renderer.paint.PaintLineUtil;
import net.buildabrowser.babbrowser.textshaping.core.FontMetrics;
import net.buildabrowser.babbrowser.textshaping.core.LoadedFont;
import net.buildabrowser.babbrowser.textshaping.core.TextRun;
import net.buildabrowser.babbrowser.textshaping.core.TextRuns;

public final class FlowTextPainter {

  private static final byte TEXT_DECOR_UNDERLINE = 1;
  private static final byte TEXT_DECOR_OVERLINE = 1 << 1;
  private static final byte TEXT_DECOR_LINE_THROUGH = 1 << 2;
  
  private FlowTextPainter() {}

  public static void paintTextFragment(
    PaintCanvas canvas,
    BoxFragment<?> refFragment,
    TextFragment textFragment
  ) {
    ElementBox box = refFragment.box();
    PropertyContainer properties = box.properties();
    SelectionContext selectionContext = box
      .layoutContext().global()
      .selectionContext();
    TextRun allText = textFragment.textRuns();

    ResolvedTextDecorations textDecorations = resolveTextDecorations(refFragment.box());
    float textWidth = textFragment.width(Measurement.CONTENT);
    float textHeight = textFragment.height(Measurement.CONTENT);
    LoadedFont font = refFragment.box().layoutContext().font();
    TextOptions textOptions = new TextOptions(
      0, 0, textWidth, font, allText);

    boolean isSelected =
      textFragment.sourceNode() instanceof Text
      && selectionContext.selected(textFragment.sourceNode());
    if (isSelected) {
      int selectionStart = (int) selectionContext.selectionStart(textFragment.sourceNode());
      int selectionEnd = (int) selectionContext.selectionEnd(textFragment.sourceNode());
      int firstCharPos = textFragment.textIndex(selectionStart);
      int lastCharPos = textFragment.textIndex(selectionEnd);

      float selectionStartOffset = TextRuns.posForOffset(allText, firstCharPos);
      float selectionEndOffset = TextRuns.posForOffset(allText, lastCharPos);
      float selectionLength = selectionEndOffset - selectionStartOffset;

      if (selectionStartOffset != 0) {
        canvas.withClip(
          0, 0,
          selectionStartOffset, textHeight,
          c -> drawText(c, textDecorations, textOptions));
      }

      int selectionFgColor = PropertiesUtil.selectionFgColor(properties);
      int selectionBgColor = PropertiesUtil.selectionBgColor(properties);
      canvas.withPaint(
        // TODO: Move to PropertiesUtil
        p -> p.setColor(selectionBgColor),
        c -> c.drawBox(
          selectionStartOffset, 0,
          selectionLength, textHeight));
      canvas.withClip(
        selectionStartOffset, 0,
        selectionLength, textHeight,
        c -> c.withPaint(
          // TODO: Move to PropertiesUtil
          p -> p.setColor(selectionFgColor),
          c2 -> drawText(c2, textDecorations, textOptions)));
      canvas.withClip(
        selectionEndOffset, 0,
        textWidth - selectionEndOffset, textHeight,
        c -> drawText(c, textDecorations, textOptions));
    } else {
      drawText(canvas, textDecorations, textOptions);
    }
  }

  private static void drawText(
    PaintCanvas canvas,
    ResolvedTextDecorations textDecorations,
    TextOptions textOptions
  ) {
    float x = textOptions.x();
    float y = textOptions.y();
    float textWidth = textOptions.textWidth();
    FontMetrics fontMetrics = textOptions.textFont().metrics();
    float baseline = textOptions.text().offsetY();
    byte decor = textDecorations.decorFlags();
    if ((decor & TEXT_DECOR_OVERLINE) != 0) {
      float yStart = y + baseline + fontMetrics.ascent();
      PaintLineUtil.paintLine(
        canvas, x, yStart, textWidth, 0);
    }
    if ((decor & TEXT_DECOR_UNDERLINE) != 0) {
      float yStart = y + baseline + 2;
      PaintLineUtil.paintLine(
        canvas, x, yStart, textWidth, 0);
    }
    if ((decor & TEXT_DECOR_LINE_THROUGH) != 0) {
      // TODO: This math is probably not great
      float adjustedOverline = baseline + fontMetrics.descent() + fontMetrics.ascent();
      float yStart = y + (baseline + adjustedOverline) / 2 + 2;
      PaintLineUtil.paintLine(
        canvas, x, yStart, textWidth, 0);
    }
    canvas.drawText(x, y, textOptions.text());
  }

  // TODO: This might be slow while painting
  private static ResolvedTextDecorations resolveTextDecorations(ElementBox box) {
    byte decorFlags = 0;
    while (box != null) {
      decorFlags |= boxDecorFlags(box);
      if (!FlowUtil.isInFlow(box)) break;
      if (!(box.parentBox() instanceof ElementBox parentBox)) break;
      box = parentBox;
    }

    return new ResolvedTextDecorations(decorFlags);
  }

  private static byte boxDecorFlags(ElementBox box) {
    CSSValue textDecorLine = box.properties().get(CSSProperty.TEXT_DECORATION_LINE);
    if (textDecorLine.equals(CSSValue.NONE)) return 0;
    
    byte decorFlags = 0;
    for (CSSValue value: ((ManyResult) textDecorLine).values()) {
      switch (value) {
        case TextDecorationLineValue.UNDERLINE -> decorFlags |= TEXT_DECOR_UNDERLINE;
        case TextDecorationLineValue.OVERLINE -> decorFlags |= TEXT_DECOR_OVERLINE;
        case TextDecorationLineValue.LINE_THROUGH -> decorFlags |= TEXT_DECOR_LINE_THROUGH;
        // TODO: Support other values
        default -> {}
      }
    }

    return decorFlags;
  }

  private static record TextOptions(
    int x, int y,
    float textWidth,
    LoadedFont textFont,
    TextRun text
  ) {}

  private static record ResolvedTextDecorations(
    byte decorFlags
  ) {}

}
