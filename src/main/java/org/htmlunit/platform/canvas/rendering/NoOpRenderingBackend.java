/*
 * Copyright (c) 2002-2026 Gargoyle Software Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.htmlunit.platform.canvas.rendering;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * The default implementation of {@link RenderingBackend}.
 *
 * @author Ronald Brill
 */
public class NoOpRenderingBackend implements RenderingBackend {

    private static final Log LOG = LogFactory.getLog(NoOpRenderingBackend.class);

    private static final AtomicInteger ID_GENERATOR = new AtomicInteger();
    private final int id_;
    private double[] lineDash_ = new double[0];
    private double lineDashOffset_;

    /**
     * Constructor.
     * @param imageWidth the width
     * @param imageHeight the height
     */
    public NoOpRenderingBackend(final int imageWidth, final int imageHeight) {
        id_ = ID_GENERATOR.getAndIncrement();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getGlobalAlpha() {
        return 1.0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setGlobalAlpha(final double globalAlpha) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setGlobalAlpha(" + globalAlpha + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void beginPath() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] beginPath()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void ellipse(final double x, final double y,
            final double radiusX, final double radiusY,
            final double rotation, final double startAngle, final double endAngle,
            final boolean anticlockwise) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] ellipse()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void bezierCurveTo(final double cp1x, final double cp1y,
            final double cp2x, final double cp2y, final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] bezierCurveTo()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void arc(final double x, final double y, final double radius, final double startAngle,
            final double endAngle, final boolean anticlockwise) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] arc()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clearRect(final double x, final double y, final double w, final double h) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] clearRect(" + x + ", " + y + ", " + w + ", " + h + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void drawImage(final org.htmlunit.platform.image.ImageData imageData,
            final int sx, final int sy, final Integer sWidth, final Integer sHeight,
            final int dx, final int dy, final Integer dWidth, final Integer dHeight) throws IOException {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] drawImage(" + sx + ", " + sy + ", " + sWidth + ", " + sHeight
                    + "," + dx + ", " + dy + ", " + dWidth + ", " + dHeight + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String encodeToString(final String type) throws IOException {
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fill(final WindingRule windingRule) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] fill()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fill(final WindingRule windingRule, final RecordedPath path) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] fill(path)");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fillRect(final double x, final double y, final double w, final double h) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] fillRect(" + x + ", "  + y + ", "  + w + ", "  + h + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fillText(final String text, final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] fillText('" + text + "', "  + x + ", "  + y + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public byte[] getBytes(final int width, final int height, final int sx, final int sy) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] getBytes(" + width + ", " + height + ", " + sx + ", " + sy + ")");
        }

        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void lineTo(final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] lineTo(" + x + ", " + y + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void moveTo(final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] moveTo(" + x + ", " + y + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void putImageData(
            final ByteBuffer imageDataBytes, final int imageDataHeight, final int imageDataWidth,
            final int dx, final int dy, final int dirtyX, final int dirtyY,
            final int dirtyWidth, final int dirtyHeight) {

        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] putImageData()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void quadraticCurveTo(final double cpx, final double cpy,
                    final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] quadraticCurveTo()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void rect(final double x, final double y, final double w, final double h) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] rect()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setFillStyle(final String fillStyle) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setFillStyle(" + fillStyle + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setStrokeStyle(final String strokeStyle) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setStrokeStyle(" + strokeStyle + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public float getLineWidth() {
        return 1f;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void restore() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] restore()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void rotate(final double angle) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] rotate()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] save()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLineWidth(final float lineWidth) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setLineWidth(" + lineWidth + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setTransform(final double m11, final double m12,
                    final double m21, final double m22, final double dx, final double dy) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setTransform("
                        + m11 + ", "  + m12 + ", "  + m21 + ", "  + m22 + ", "  + dx + ", "  + dy + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void stroke() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] stroke()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void stroke(final RecordedPath path) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] stroke(path)");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void arcTo(final double x1, final double y1, final double x2, final double y2, final double radius) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] arcTo()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isPointInPath(final RecordedPath path, final double x, final double y,
            final WindingRule windingRule) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] isPointInPath()");
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isPointInStroke(final RecordedPath path, final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] isPointInStroke()");
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void strokeRect(final double x, final double y, final double w, final double h) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] strokeRect(" + x + ", "  + y + ", "  + w + ", "  + h + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void transform(final double m11, final double m12,
                    final double m21, final double m22, final double dx, final double dy) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] transform()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void translate(final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] translate()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clip(final RenderingBackend.WindingRule windingRule, final RecordedPath path) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] clip(" + windingRule + ", " + path + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void closePath() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] closePath()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LineJoin getLineJoin() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] getLineJoin()");
        }
        return LineJoin.MITER;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLineJoin(final LineJoin lineJoin) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setLineJoin(" + lineJoin + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LineCap getLineCap() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] getLineCap()");
        }
        return LineCap.BUTT;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLineCap(final LineCap lineCap) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setLineCap(" + lineCap + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TextAlign getTextAlign() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] getTextAlign()");
        }
        return TextAlign.START;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setTextAlign(final TextAlign textAlign) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setTextAlign(" + textAlign + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TextBaseline getTextBaseline() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] getTextBaseline()");
        }
        return TextBaseline.ALPHABETIC;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setTextBaseline(final TextBaseline textBaseline) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setTextBaseline(" + textBaseline + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void strokeText(final String text, final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] strokeText('" + text + "', " + x + ", " + y + ")");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double[] getLineDash() {
        return lineDash_.clone();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLineDash(final double[] segments) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setLineDash()");
        }
        lineDash_ = segments.clone();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getLineDashOffset() {
        return lineDashOffset_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLineDashOffset(final double lineDashOffset) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setLineDashOffset(" + lineDashOffset + ")");
        }
        lineDashOffset_ = lineDashOffset;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Pattern createPattern(final org.htmlunit.platform.image.ImageData imageData,
            final PatternRepetition repetition) throws IOException {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] createPattern(image, " + repetition + ")");
        }
        return new Pattern() { };
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Pattern createPattern(final byte[] rgba, final int width, final int height,
            final PatternRepetition repetition) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] createPattern(" + width + ", " + height + ", " + repetition + ")");
        }
        return new Pattern() { };
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setFillPattern(final Pattern pattern) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setFillPattern()");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setStrokePattern(final Pattern pattern) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setStrokePattern()");
        }
    }
}
