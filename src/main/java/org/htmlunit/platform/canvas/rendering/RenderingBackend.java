/*
 * Copyright (c) 2002-2027 Gargoyle Software Inc.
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
import java.util.Base64;

import org.htmlunit.util.StringUtils;

/**
 * Interface to the rendering context used by
 * {@link org.htmlunit.javascript.host.canvas.CanvasRenderingContext2D}.
 *
 * @author Ronald Brill
 */
public interface RenderingBackend {

    /**
     * WindingRule to be used while rendering.
     */
    enum WindingRule {
        /** WindingRule.NON_ZERO. */
        NON_ZERO,
        /** WindingRule.EVEN_ODD. */
        EVEN_ODD
    }

    /**
     * LineJoin to be used while rendering.
     */
    enum LineJoin {
        /** LineJoin.MITER. */
        MITER,
        /** LineJoin.ROUND. */
        ROUND,
        /** LineJoin.BEVEL. */
        BEVEL
    }

    /**
     * The text alignment used when drawing text.
     */
    enum TextAlign {
        /** TextAlign.START (same as LEFT for left-to-right text). */
        START,
        /** TextAlign.END (same as RIGHT for left-to-right text). */
        END,
        /** TextAlign.LEFT. */
        LEFT,
        /** TextAlign.RIGHT. */
        RIGHT,
        /** TextAlign.CENTER. */
        CENTER
    }

    /**
     * The text baseline used when drawing text.
     */
    enum TextBaseline {
        /** TextBaseline.TOP. */
        TOP,
        /** TextBaseline.HANGING. */
        HANGING,
        /** TextBaseline.MIDDLE. */
        MIDDLE,
        /** TextBaseline.ALPHABETIC. */
        ALPHABETIC,
        /** TextBaseline.IDEOGRAPHIC. */
        IDEOGRAPHIC,
        /** TextBaseline.BOTTOM. */
        BOTTOM
    }

    /**
     * The repetition of a pattern.
     */
    enum PatternRepetition {
        /** PatternRepetition.REPEAT (both directions). */
        REPEAT,
        /** PatternRepetition.REPEAT_X (horizontal only). */
        REPEAT_X,
        /** PatternRepetition.REPEAT_Y (vertical only). */
        REPEAT_Y,
        /** PatternRepetition.NO_REPEAT. */
        NO_REPEAT
    }

    /**
     * A pattern created by one of the {@code createPattern()} methods; to be used
     * as fill or stroke style of the backend that created it.
     */
    interface Pattern {
    }

    /**
     * LineCap to be used while rendering.
     */
    enum LineCap {
        /** LineCap.BUTT. */
        BUTT,
        /** LineCap.ROUND. */
        ROUND,
        /** LineCap.SQUARE. */
        SQUARE
    }

    /**
     * Starts a new path by emptying the list of sub-paths.
     */
    void beginPath();

    /**
     * Adds a cubic Bézier curve to the current sub-path. It requires
     * three points: the first two are control points and the third one
     * is the end point. The starting point is the latest point in the
     * current path, which can be changed using moveTo() before
     * creating the Bézier curve.
     * @param cp1x the cp1x
     * @param cp1y the cp1y
     * @param cp2x the cp2x
     * @param cp2y the cp2y
     * @param x the x
     * @param y the y
     */
    void bezierCurveTo(double cp1x, double cp1y, double cp2x, double cp2y,
            double x, double y);

    /**
     * Adds a circular arc to the current sub-path.
     * @param x the x
     * @param y the y
     * @param radius the radius
     * @param startAngle the start angle
     * @param endAngle the end angle
     * @param anticlockwise is anti-clockwise
     */
    void arc(double x, double y, double radius, double startAngle,
                double endAngle, boolean anticlockwise);

    /**
     * Paints the specified rectangular area.
     * @param x the x
     * @param y the y
     * @param w the width
     * @param h the height
     */
    void clearRect(double x, double y, double w, double h);

    /**
     * Draws images onto the context.
     *
     * @param imageData the reader to read the image from 8the first one)
     * @param sx the X coordinate of the top left corner of the sub-rectangle of the source image
     *        to draw into the destination context
     * @param sy the Y coordinate of the top left corner of the sub-rectangle of the source image
     *        to draw into the destination context
     * @param sWidth the width of the sub-rectangle of the source image to draw into the destination context
     * @param sHeight the height of the sub-rectangle of the source image to draw into the destination context
     * @param dx the X coordinate in the destination canvas at which to place the top-left corner of the source image
     * @param dy the Y coordinate in the destination canvas at which to place the top-left corner of the source image
     * @param dWidth the width to draw the image in the destination canvas. This allows scaling of the drawn image
     * @param dHeight the height to draw the image in the destination canvas. This allows scaling of the drawn image
     * @throws IOException in case o problems
     */
    void drawImage(org.htmlunit.platform.image.ImageData imageData,
            int sx, int sy, Integer sWidth, Integer sHeight,
            int dx, int dy, Integer dWidth, Integer dHeight) throws IOException;

    /**
     * Constructs a base64 encoded string out of the image data.
     *
     * @param type the name of the image format
     * @return the base64 encoded string
     * @throws IOException in case o problems
     */
    String encodeToString(String type) throws IOException;

    /**
     * Encodes the image data.
     *
     * @param mimeType the mime type of the image format
     * @param quality the quality (between 0 and 1) for formats with lossy compression
     * @return the bytes of the image or {@code null} if the image can't be encoded
     * @throws IOException in case of problems
     */
    default byte[] encode(final String mimeType, final double quality) throws IOException {
        final String encoded = encodeToString(mimeType);
        return StringUtils.isEmptyOrNull(encoded) ? null : Base64.getDecoder().decode(encoded);
    }

    /**
     * Creates an elliptical arc centered at (x, y) with the radii radiusX and radiusY.
     * The path starts at startAngle and ends at endAngle, and travels in the direction
     * given by anticlockwise (defaulting to clockwise).
     * @param x the x
     * @param y the y
     * @param radiusX the radiusX
     * @param radiusY the radiusY
     * @param rotation the rotation
     * @param startAngle the start angle
     * @param endAngle the end angle
     * @param anticlockwise is anti-clockwise
     */
    void ellipse(double x, double y,
            double radiusX, double radiusY,
            double rotation, double startAngle, double endAngle,
            boolean anticlockwise);

    /**
     * Fills the current path with the current fillStyle.
     * @param windingRule the {@link WindingRule}
     */
    void fill(RenderingBackend.WindingRule windingRule);

    /**
     * Fills the given path with the current fillStyle; the current transformation
     * is applied to the path, the current path is not changed.
     * @param windingRule the {@link WindingRule}
     * @param path the path
     */
    void fill(RenderingBackend.WindingRule windingRule, RecordedPath path);

    /**
     * Paints the specified rectangular area.
     * @param x the x
     * @param y the y
     * @param w the width
     * @param h the height
     */
    void fillRect(double x, double y, double w, double h);

    /**
     * Fills a given text at the given (x, y) position.
     * @param text the text
     * @param x the x
     * @param y the y
     */
    void fillText(String text, double x, double y);

    /**
     * Creates a byte array containing the (4) color values of all pixels.
     *
     * @param width the width
     * @param height the height
     * @param sx start point x
     * @param sy start point y
     * @return the bytes
     */
    byte[] getBytes(int width, int height, int sx, int sy);

    /**
     * Adds a straight line to the current sub-path by connecting the
     * sub-path's last point to the specified (x, y) coordinates.
     * @param x the x
     * @param y the y
     */
    void lineTo(double x, double y);

    /**
     * Begins a new sub-path at the point specified
     * by the given (x, y) coordinates.
     * @param x the x
     * @param y the y
     */
    void moveTo(double x, double y);

    /**
     * Paints data from the given ImageData object onto the canvas.
     * @param imageDataBytes an array of pixel values
     * @param imageDataWidth the width of the imageData
     * @param imageDataHeight the height of the imageData
     * @param dx horizontal position (x coordinate) at which to place the image data in the destination canvas
     * @param dy vertical position (y coordinate) at which to place the image data in the destination canvas
     * @param dirtyX horizontal position (x coordinate) of the top-left corner
     *        from which the image data will be extracted. Defaults to 0.
     * @param dirtyY vertical position (y coordinate) of the top-left corner
     *        from which the image data will be extracted. Defaults to 0.
     * @param dirtyWidth width of the rectangle to be painted.
     *        Defaults to the width of the image data.
     * @param dirtyHeight height of the rectangle to be painted.
     *        Defaults to the height of the image data.
     */
    void putImageData(ByteBuffer imageDataBytes, int imageDataWidth, int imageDataHeight,
            int dx, int dy, int dirtyX, int dirtyY, int dirtyWidth, int dirtyHeight);

    /**
     * Adds a quadratic Bézier curve to the current sub-path. It requires
     * two points: the first one is a control point and the second one is
     * the end point. The starting point is the latest point in the
     * current path, which can be changed using moveTo() before
     * creating the quadratic Bézier curve.
     * @param cpx the cpx
     * @param cpy the cpy
     * @param x the x
     * @param y the y
     */
    void quadraticCurveTo(double cpx, double cpy, double x, double y);

    /**
     * Adds a rectangle to the current path.
     * @param x the x
     * @param y the y
     * @param w the width
     * @param h the height
     */
    void rect(double x, double y, double w, double h);

    /**
     * Restores the most recently saved canvas state by popping the top
     * entry in the drawing state stack. If there is no saved state,
     * this method does nothing.
     */
    void restore();

    /**
     * Adds a rotation to the transformation matrix.
     * @param angle the angle
     */
    void rotate(double angle);

    /**
     * Saves the entire state of the canvas by pushing
     * the current state onto a stack.
     */
    void save();

    /**
     * Sets the {@code fillStyle} property.
     * @param fillStyle the {@code fillStyle} property
     */
    void setFillStyle(String fillStyle);

    /**
     * Sets the {@code strokeStyle} property.
     * @param strokeStyle the {@code strokeStyle} property
     */
    void setStrokeStyle(String strokeStyle);

    /**
     * Returns the {@code lineWidth} property.
     * @return the {@code lineWidth} property
     */
    float getLineWidth();

    /**
     * Sets the {@code lineWidth} property.
     * @param lineWidth the {@code lineWidth} property
     */
    void setLineWidth(float lineWidth);

    /**
     * Resets (overrides) the current transformation to the identity matrix,
     * and then invokes a transformation described by the arguments of this method.
     * This lets you scale, rotate, translate (move), and skew the context.
     * @param m11 Horizontal scaling. A value of 1 results in no scaling
     * @param m12 Vertical skewing
     * @param m21 Horizontal skewing
     * @param m22 Vertical scaling. A value of 1 results in no scaling
     * @param dx Horizontal translation (moving)
     * @param dy Vertical translation (moving).
     */
    void setTransform(double m11, double m12, double m21, double m22, double dx, double dy);

    /**
     * Strokes (outlines) the current path with the current stroke style.
     */
    void stroke();

    /**
     * Strokes (outlines) the given path with the current stroke style; the current transformation
     * is applied to the path, the current path is not changed.
     * @param path the path
     */
    void stroke(RecordedPath path);

    /**
     * Adds an arc with the given control points and radius to the current path,
     * connected to the previous point by a straight line (see {@code arcTo()} of the canvas).
     * @param x1 the x of the first control point
     * @param y1 the y of the first control point
     * @param x2 the x of the second control point
     * @param y2 the y of the second control point
     * @param radius the radius (not negative)
     */
    void arcTo(double x1, double y1, double x2, double y2, double radius);

    /**
     * Checks whether the given point is inside the current or the given path
     * (points on the path are inside).
     * @param path the path or {@code null} for the current path
     * @param x the x of the point (not affected by the current transformation)
     * @param y the y of the point (not affected by the current transformation)
     * @param windingRule the {@link WindingRule}
     * @return whether the point is inside the path
     */
    boolean isPointInPath(RecordedPath path, double x, double y, RenderingBackend.WindingRule windingRule);

    /**
     * Checks whether the given point is inside the area covered by the stroke of the current or the given path
     * (using the current line width, line cap, line join and miter limit).
     * @param path the path or {@code null} for the current path
     * @param x the x of the point (not affected by the current transformation)
     * @param y the y of the point (not affected by the current transformation)
     * @return whether the point is inside the stroke
     */
    boolean isPointInStroke(RecordedPath path, double x, double y);

    /**
     * Paints the specified rectangular area.
     * @param x the x
     * @param y the y
     * @param w the width
     * @param h the height
     */
    void strokeRect(double x, double y, double w, double h);

    /**
     * Multiplies the current transformation with the matrix described by the
     * arguments of this method. This lets you scale, rotate, translate (move),
     * and skew the context.
     * @param m11 Horizontal scaling. A value of 1 results in no scaling
     * @param m12 Vertical skewing
     * @param m21 Horizontal skewing
     * @param m22 Vertical scaling. A value of 1 results in no scaling
     * @param dx Horizontal translation (moving)
     * @param dy Vertical translation (moving).
     */
    void transform(double m11, double m12, double m21, double m22, double dx, double dy);

    /**
     * Adds a translation transformation to the current matrix.
     * @param x the x
     * @param y the y
     */
    void translate(double x, double y);

    /**
     * Turns the current or given path into the current clipping region.
     * It replaces any previous clipping region.
     * @param windingRule the RenderingBackend.WindingRule {@link WindingRule}
     *        to be used
     * @param path the path or null if the current path should be used
     */
    void clip(RenderingBackend.WindingRule windingRule, RecordedPath path);

    /**
     * Attempts to add a straight line from the current point to the start of the current sub-path.
     * If the shape has already been closed or has only one point, this function does nothing.
     */
    void closePath();

    /**
     * Returns the alpha (transparency) value that is applied to shapes and images
     *         before they are drawn onto the canvas.
     *
     * @return the alpha (transparency) value that is applied to shapes and images
     *         before they are drawn onto the canvas.
     */
    double getGlobalAlpha();

    /**
     * Specifies the alpha (transparency) value that is applied to shapes and images
     * before they are drawn onto the canvas.
     * @param globalAlpha the new alpha
     */
    void setGlobalAlpha(double globalAlpha);

    /**
     * Returns the the shape used to join two line segments where they meet.
     * There are three possible values for this property: "round", "bevel",
     * and "miter". The default is "miter".
     *
     * @return the the shape used to join two line segments
     */
    LineJoin getLineJoin();

    /**
     * Sets the {@code lineJoin} property.
     * @param lineJoin the {@code lineJoin} property value
     */
    void setLineJoin(LineJoin lineJoin);

    /**
     * Returns the shape used to draw the end points of lines.
     *
     * @return the shape used to draw the end points of lines.
     */
    LineCap getLineCap();

    /**
     * Sets the {@code lineCap} property.
     * @param lineCap the {@code lineCap} property value
     */
    void setLineCap(LineCap lineCap);

    /**
     * Returns the text alignment used when drawing text.
     *
     * @return the text alignment
     */
    TextAlign getTextAlign();

    /**
     * Sets the text alignment used when drawing text.
     * @param textAlign the text alignment
     */
    void setTextAlign(TextAlign textAlign);

    /**
     * Returns the text baseline used when drawing text.
     *
     * @return the text baseline
     */
    TextBaseline getTextBaseline();

    /**
     * Sets the text baseline used when drawing text.
     * @param textBaseline the text baseline
     */
    void setTextBaseline(TextBaseline textBaseline);

    /**
     * Strokes the outlines of the characters of the given text at the given (x, y) position.
     * @param text the text
     * @param x the x
     * @param y the y
     */
    void strokeText(String text, double x, double y);

    /**
     * Returns the current line dash pattern.
     *
     * @return a copy of the line dash pattern (empty for solid lines)
     */
    double[] getLineDash();

    /**
     * Sets the line dash pattern; the caller has to validate the values
     * (finite, not negative) and to make the length even.
     * @param segments the dash and gap lengths (empty for solid lines)
     */
    void setLineDash(double[] segments);

    /**
     * Returns the line dash offset.
     *
     * @return the line dash offset
     */
    double getLineDashOffset();

    /**
     * Sets the line dash offset.
     * @param lineDashOffset the line dash offset
     */
    void setLineDashOffset(double lineDashOffset);

    /**
     * Creates a pattern from the (first) image of the given image data.
     *
     * @param imageData the image
     * @param repetition the repetition
     * @return the pattern
     * @throws IOException in case of problems reading the image
     */
    Pattern createPattern(org.htmlunit.platform.image.ImageData imageData, PatternRepetition repetition)
            throws IOException;

    /**
     * Creates a pattern from the given pixels (e.g. the content of another canvas).
     *
     * @param rgba the color values (red, green, blue, alpha) of all pixels, row by row
     * @param width the width
     * @param height the height
     * @param repetition the repetition
     * @return the pattern
     */
    Pattern createPattern(byte[] rgba, int width, int height, PatternRepetition repetition);

    /**
     * Uses the given pattern (created by this backend) to fill shapes and text.
     * @param pattern the pattern
     */
    void setFillPattern(Pattern pattern);

    /**
     * Uses the given pattern (created by this backend) to stroke shapes and text.
     * @param pattern the pattern
     */
    void setStrokePattern(Pattern pattern);
}
