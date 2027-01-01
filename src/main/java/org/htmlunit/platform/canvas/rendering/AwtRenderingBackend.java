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

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.TexturePaint;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.NoninvertibleTransformException;
import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.htmlunit.platform.image.ImageIOImageData;
import org.htmlunit.util.MimeType;
import org.htmlunit.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The default implementation of {@link RenderingBackend}.
 *
 * @author Ronald Brill
 */
public class AwtRenderingBackend implements RenderingBackend {

    private static final Logger LOG = LoggerFactory.getLogger(AwtRenderingBackend.class);
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger();

    private static final Map<String, Color> KNOWN_COLORS = new HashMap<>();

    // the width of the line around the edges of a path used to treat points on the path as inside
    private static final float EDGE_TOLERANCE = 0.002f;

    private final int id_;
    private final BufferedImage image_;
    private final Graphics2D graphics2D_;

    private AffineTransform transformation_;
    private float globalAlpha_;
    private float lineWidth_;
    private Color fillColor_;
    private Color strokeColor_;
    private AwtPattern fillPattern_;
    private AwtPattern strokePattern_;

    private double[] lineDash_;
    private double lineDashOffset_;

    private LineCap lineCap_;
    private LineJoin lineJoin_;
    private float miterLimit_;

    private TextAlign textAlign_;
    private TextBaseline textBaseline_;

    private final List<Path2D> subPaths_;
    private final Deque<SaveState> savedStates_;

    static {
        // see https://developer.mozilla.org/en-US/docs/Web/CSS/color_value

        // CSS Level 1
        KNOWN_COLORS.put("black", Color.decode("#000000"));
        KNOWN_COLORS.put("silver", Color.decode("#c0c0c0"));
        KNOWN_COLORS.put("gray", Color.decode("#808080"));
        KNOWN_COLORS.put("white", Color.decode("#ffffff"));
        KNOWN_COLORS.put("maroon", Color.decode("#800000"));
        KNOWN_COLORS.put("red", Color.decode("#ff0000"));
        KNOWN_COLORS.put("purple", Color.decode("#800080"));
        KNOWN_COLORS.put("fuchsia", Color.decode("#ff00ff"));
        KNOWN_COLORS.put("green", Color.decode("#008000"));
        KNOWN_COLORS.put("lime", Color.decode("#00ff00"));
        KNOWN_COLORS.put("olive", Color.decode("#808000"));
        KNOWN_COLORS.put("yellow", Color.decode("#ffff00"));
        KNOWN_COLORS.put("navy", Color.decode("#000080"));
        KNOWN_COLORS.put("blue", Color.decode("#0000ff"));
        KNOWN_COLORS.put("teal", Color.decode("#008080"));
        KNOWN_COLORS.put("aqua", Color.decode("#00ffff"));

        // CSS Level 2 (Revision 1)
        KNOWN_COLORS.put("orange", Color.decode("#ffa500"));

        // CSS Color Module Level 3
        KNOWN_COLORS.put("aliceblue", Color.decode("#f0f8ff"));
        KNOWN_COLORS.put("antiquewhite", Color.decode("#faebd7"));
        KNOWN_COLORS.put("aquamarine", Color.decode("#7fffd4"));
        KNOWN_COLORS.put("azure", Color.decode("#f0ffff"));
        KNOWN_COLORS.put("beige", Color.decode("#f5f5dc"));
        KNOWN_COLORS.put("bisque", Color.decode("#ffe4c4"));
        KNOWN_COLORS.put("blanchedalmond", Color.decode("#ffebcd"));
        KNOWN_COLORS.put("blueviolet", Color.decode("#8a2be2"));
        KNOWN_COLORS.put("brown", Color.decode("#a52a2a"));
        KNOWN_COLORS.put("burlywood", Color.decode("#deb887"));
        KNOWN_COLORS.put("cadetblue", Color.decode("#5f9ea0"));
        KNOWN_COLORS.put("chartreuse", Color.decode("#7fff00"));
        KNOWN_COLORS.put("chocolate", Color.decode("#d2691e"));
        KNOWN_COLORS.put("coral", Color.decode("#ff7f50"));
        KNOWN_COLORS.put("cornflowerblue", Color.decode("#6495ed"));
        KNOWN_COLORS.put("cornsilk", Color.decode("#fff8dc"));
        KNOWN_COLORS.put("crimson", Color.decode("#dc143c"));
        KNOWN_COLORS.put("cyan", Color.decode("#00ffff")); // synonym of aqua
        KNOWN_COLORS.put("darkblue", Color.decode("#00008b"));
        KNOWN_COLORS.put("darkcyan", Color.decode("#008b8b"));
        KNOWN_COLORS.put("darkgoldenrod", Color.decode("#b8860b"));
        KNOWN_COLORS.put("darkgray", Color.decode("#a9a9a9"));
        KNOWN_COLORS.put("darkgreen", Color.decode("#006400"));
        KNOWN_COLORS.put("darkgrey", Color.decode("#a9a9a9"));
        KNOWN_COLORS.put("darkkhaki", Color.decode("#bdb76b"));
        KNOWN_COLORS.put("darkmagenta", Color.decode("#8b008b"));
        KNOWN_COLORS.put("darkolivegreen", Color.decode("#556b2f"));
        KNOWN_COLORS.put("darkorange", Color.decode("#ff8c00"));
        KNOWN_COLORS.put("darkorchid", Color.decode("#9932cc"));
        KNOWN_COLORS.put("darkred", Color.decode("#8b0000"));
        KNOWN_COLORS.put("darksalmon", Color.decode("#e9967a"));
        KNOWN_COLORS.put("darkseagreen", Color.decode("#8fbc8f"));
        KNOWN_COLORS.put("darkslateblue", Color.decode("#483d8b"));
        KNOWN_COLORS.put("darkslategray", Color.decode("#2f4f4f"));
        KNOWN_COLORS.put("darkslategrey", Color.decode("#2f4f4f"));
        KNOWN_COLORS.put("darkturquoise", Color.decode("#00ced1"));
        KNOWN_COLORS.put("darkviolet", Color.decode("#9400d3"));
        KNOWN_COLORS.put("deeppink", Color.decode("#ff1493"));
        KNOWN_COLORS.put("deepskyblue", Color.decode("#00bfff"));
        KNOWN_COLORS.put("dimgray", Color.decode("#696969"));
        KNOWN_COLORS.put("dimgrey", Color.decode("#696969"));
        KNOWN_COLORS.put("dodgerblue", Color.decode("#1e90ff"));
        KNOWN_COLORS.put("firebrick", Color.decode("#b22222"));
        KNOWN_COLORS.put("floralwhite", Color.decode("#fffaf0"));
        KNOWN_COLORS.put("forestgreen", Color.decode("#228b22"));
        KNOWN_COLORS.put("gainsboro", Color.decode("#dcdcdc"));
        KNOWN_COLORS.put("ghostwhite", Color.decode("#f8f8ff"));
        KNOWN_COLORS.put("gold", Color.decode("#ffd700"));
        KNOWN_COLORS.put("goldenrod", Color.decode("#daa520"));
        KNOWN_COLORS.put("greenyellow", Color.decode("#adff2f"));
        KNOWN_COLORS.put("grey", Color.decode("#808080"));
        KNOWN_COLORS.put("honeydew", Color.decode("#f0fff0"));
        KNOWN_COLORS.put("hotpink", Color.decode("#ff69b4"));
        KNOWN_COLORS.put("indianred", Color.decode("#cd5c5c"));
        KNOWN_COLORS.put("indigo", Color.decode("#4b0082"));
        KNOWN_COLORS.put("ivory", Color.decode("#fffff0"));
        KNOWN_COLORS.put("khaki", Color.decode("#f0e68c"));
        KNOWN_COLORS.put("lavender", Color.decode("#e6e6fa"));
        KNOWN_COLORS.put("lavenderblush", Color.decode("#fff0f5"));
        KNOWN_COLORS.put("lawngreen", Color.decode("#7cfc00"));
        KNOWN_COLORS.put("lemonchiffon", Color.decode("#fffacd"));
        KNOWN_COLORS.put("lightblue", Color.decode("#add8e6"));
        KNOWN_COLORS.put("lightcoral", Color.decode("#f08080"));
        KNOWN_COLORS.put("lightcyan", Color.decode("#e0ffff"));
        KNOWN_COLORS.put("lightgoldenrodyellow", Color.decode("#fafad2"));
        KNOWN_COLORS.put("lightgray", Color.decode("#d3d3d3"));
        KNOWN_COLORS.put("lightgreen", Color.decode("#90ee90"));
        KNOWN_COLORS.put("lightgrey", Color.decode("#d3d3d3"));
        KNOWN_COLORS.put("lightpink", Color.decode("#ffb6c1"));
        KNOWN_COLORS.put("lightsalmon", Color.decode("#ffa07a"));
        KNOWN_COLORS.put("lightseagreen", Color.decode("#20b2aa"));
        KNOWN_COLORS.put("lightskyblue", Color.decode("#87cefa"));
        KNOWN_COLORS.put("lightslategray", Color.decode("#778899"));
        KNOWN_COLORS.put("lightslategrey", Color.decode("#778899"));
        KNOWN_COLORS.put("lightsteelblue", Color.decode("#b0c4de"));
        KNOWN_COLORS.put("lightyellow", Color.decode("#ffffe0"));
        KNOWN_COLORS.put("limegreen", Color.decode("#32cd32"));
        KNOWN_COLORS.put("linen", Color.decode("#faf0e6"));
        KNOWN_COLORS.put("magenta", Color.decode("#ff00ff")); // synonym of fuchsia
        KNOWN_COLORS.put("mediumaquamarine", Color.decode("#66cdaa"));
        KNOWN_COLORS.put("mediumblue", Color.decode("#0000cd"));
        KNOWN_COLORS.put("mediumorchid", Color.decode("#ba55d3"));
        KNOWN_COLORS.put("mediumpurple", Color.decode("#9370db"));
        KNOWN_COLORS.put("mediumseagreen", Color.decode("#3cb371"));
        KNOWN_COLORS.put("mediumslateblue", Color.decode("#7b68ee"));
        KNOWN_COLORS.put("mediumspringgreen", Color.decode("#00fa9a"));
        KNOWN_COLORS.put("mediumturquoise", Color.decode("#48d1cc"));
        KNOWN_COLORS.put("mediumvioletred", Color.decode("#c71585"));
        KNOWN_COLORS.put("midnightblue", Color.decode("#191970"));
        KNOWN_COLORS.put("mintcream", Color.decode("#f5fffa"));
        KNOWN_COLORS.put("mistyrose", Color.decode("#ffe4e1"));
        KNOWN_COLORS.put("moccasin", Color.decode("#ffe4b5"));
        KNOWN_COLORS.put("navajowhite", Color.decode("#ffdead"));
        KNOWN_COLORS.put("oldlace", Color.decode("#fdf5e6"));
        KNOWN_COLORS.put("olivedrab", Color.decode("#6b8e23"));
        KNOWN_COLORS.put("orangered", Color.decode("#ff4500"));
        KNOWN_COLORS.put("orchid", Color.decode("#da70d6"));
        KNOWN_COLORS.put("palegoldenrod", Color.decode("#eee8aa"));
        KNOWN_COLORS.put("palegreen", Color.decode("#98fb98"));
        KNOWN_COLORS.put("paleturquoise", Color.decode("#afeeee"));
        KNOWN_COLORS.put("palevioletred", Color.decode("#db7093"));
        KNOWN_COLORS.put("papayawhip", Color.decode("#ffefd5"));
        KNOWN_COLORS.put("peachpuff", Color.decode("#ffdab9"));
        KNOWN_COLORS.put("peru", Color.decode("#cd853f"));
        KNOWN_COLORS.put("pink", Color.decode("#ffc0cb"));
        KNOWN_COLORS.put("plum", Color.decode("#dda0dd"));
        KNOWN_COLORS.put("powderblue", Color.decode("#b0e0e6"));
        KNOWN_COLORS.put("rosybrown", Color.decode("#bc8f8f"));
        KNOWN_COLORS.put("royalblue", Color.decode("#4169e1"));
        KNOWN_COLORS.put("saddlebrown", Color.decode("#8b4513"));
        KNOWN_COLORS.put("salmon", Color.decode("#fa8072"));
        KNOWN_COLORS.put("sandybrown", Color.decode("#f4a460"));
        KNOWN_COLORS.put("seagreen", Color.decode("#2e8b57"));
        KNOWN_COLORS.put("seashell", Color.decode("#fff5ee"));
        KNOWN_COLORS.put("sienna", Color.decode("#a0522d"));
        KNOWN_COLORS.put("skyblue", Color.decode("#87ceeb"));
        KNOWN_COLORS.put("slateblue", Color.decode("#6a5acd"));
        KNOWN_COLORS.put("slategray", Color.decode("#708090"));
        KNOWN_COLORS.put("slategrey", Color.decode("#708090"));
        KNOWN_COLORS.put("snow", Color.decode("#fffafa"));
        KNOWN_COLORS.put("springgreen", Color.decode("#00ff7f"));
        KNOWN_COLORS.put("steelblue", Color.decode("#4682b4"));
        KNOWN_COLORS.put("tan", Color.decode("#d2b48c"));
        KNOWN_COLORS.put("thistle", Color.decode("#d8bfd8"));
        KNOWN_COLORS.put("tomato", Color.decode("#ff6347"));
        KNOWN_COLORS.put("turquoise", Color.decode("#40e0d0"));
        KNOWN_COLORS.put("violet", Color.decode("#ee82ee"));
        KNOWN_COLORS.put("wheat", Color.decode("#f5deb3"));
        KNOWN_COLORS.put("whitesmoke", Color.decode("#f5f5f5"));
        KNOWN_COLORS.put("yellowgreen", Color.decode("#9acd32"));
        // CSS Color Module Level 4
        KNOWN_COLORS.put("rebeccapurple", Color.decode("#663399"));
    }

    /**
     * Constructor.
     * @param imageWidth the width
     * @param imageHeight the height
     */
    public AwtRenderingBackend(final int imageWidth, final int imageHeight) {
        id_ = ID_GENERATOR.getAndIncrement();
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] AwtRenderingBackend(" + imageWidth + ", " + imageHeight + ")");
        }

        image_ = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
        graphics2D_ = image_.createGraphics();

        graphics2D_.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D_.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics2D_.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // without this AWT snaps strokes to pixel boundaries (hence the floor rounding).
        // With VALUE_STROKE_PURE, strokes are rendered at their exact fractional coordinates,
        // matching browser sub-pixel behavior.
        graphics2D_.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        // reset
        fillColor_ = Color.black;
        strokeColor_ = Color.black;
        lineWidth_ = 1;
        transformation_ = new AffineTransform();
        updateGlobalAlpha(1f);
        graphics2D_.setClip(null);

        final Font font = new Font("SansSerif", Font.PLAIN, 10);
        graphics2D_.setFont(font);

        graphics2D_.setBackground(new Color(0f, 0f, 0f, 0f));
        graphics2D_.setColor(Color.black);
        graphics2D_.clearRect(0, 0, imageWidth, imageHeight);

        lineCap_ = LineCap.BUTT;
        lineJoin_ = LineJoin.MITER;
        miterLimit_ = 10.0f;

        lineDash_ = new double[0];
        lineDashOffset_ = 0;

        textAlign_ = TextAlign.START;
        textBaseline_ = TextBaseline.ALPHABETIC;

        subPaths_ = new ArrayList<>();
        savedStates_ = new ArrayDeque<>();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getGlobalAlpha() {
        return globalAlpha_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setGlobalAlpha(final double globalAlpha) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setGlobalAlpha(" + globalAlpha + ")");
        }

        if (globalAlpha >= 0 && globalAlpha <= 1) {
            updateGlobalAlpha((float) globalAlpha);
        }
    }

    private void updateGlobalAlpha(final float globalAlpha) {
        globalAlpha_ = globalAlpha;
        final AlphaComposite composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha_);
        graphics2D_.setComposite(composite);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void beginPath() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] beginPath()");
        }
        subPaths_.clear();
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

        if (startAngle == endAngle) {
            return;
        }

        // the arc is built in user space; the transformation is applied to the whole shape
        // (a scaled or skewed context changes the radii, not only the center)
        final AffineTransform transformation = new AffineTransform(transformation_);
        transformation.rotate(rotation, x, y);

        double startAngleDegree = Math.toDegrees(startAngle);
        double endAngleDegree = Math.toDegrees(endAngle);

        double extendAngle = endAngleDegree - startAngleDegree;
        final Arc2D arc;
        // a whole turn (or more) in the drawing direction or a multiple of a whole turn
        // in the other direction draws the whole ellipse (like the browsers do)
        if ((!anticlockwise && extendAngle >= 360) || (anticlockwise && extendAngle <= -360)
                || (Math.abs(extendAngle) >= 360 && Math.abs(Math.IEEEremainder(extendAngle, 360)) < 1e-9)) {
            // start at the start angle and run in the drawing direction (this matters for
            // dashes and for the line connecting the current point with the start of the arc);
            // Arc2D angles are counterclockwise on the screen, the canvas angles clockwise
            arc = new Arc2D.Double(x - radiusX, y - radiusY, radiusX * 2, radiusY * 2,
                    reverseAngle(startAngleDegree), anticlockwise ? 360 : -360, Arc2D.OPEN);
        }
        else {
            startAngleDegree = reverseAngle(startAngleDegree);
            endAngleDegree = reverseAngle(endAngleDegree);

            // Arc2D angles are counterclockwise on the screen; the extent has to follow the given direction
            if (anticlockwise) {
                extendAngle = reverseAngle(startAngleDegree - endAngleDegree);
            }
            else {
                extendAngle = -reverseAngle(endAngleDegree - startAngleDegree);
            }

            arc = new Arc2D.Double(x - radiusX, y - radiusY, radiusX * 2, radiusY * 2,
                                            startAngleDegree, extendAngle, Arc2D.OPEN);
        }

        // connect=true only if there is already a current point (implicit lineTo behaviour);
        // connect=false when the subpath is new so we don't get a spurious line from (0,0)
        // or from the moveTo seed point to the arc's own geometric start.
        final boolean hasCurrentPoint;
        if (subPaths_.isEmpty()) {
            final Path2D subPath = new Path2D.Double();
            subPaths_.add(subPath);
            hasCurrentPoint = false;
        }
        else {
            hasCurrentPoint = subPaths_.get(subPaths_.size() - 1).getCurrentPoint() != null;
        }
        getCurrentSubPath().append(transformation.createTransformedShape(arc), hasCurrentPoint);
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

        final Point2D cp1 = transformation_.transform(new Point2D.Double(cp1x, cp1y), null);
        final Point2D cp2 = transformation_.transform(new Point2D.Double(cp2x, cp2y), null);
        final Point2D p = transformation_.transform(new Point2D.Double(x, y), null);

        getCurrentSubPath(cp1.getX(), cp1.getY())
                .curveTo(cp1.getX(), cp1.getY(), cp2.getX(), cp2.getY(), p.getX(), p.getY());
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

        ellipse(x, y, radius, radius, 0, startAngle, endAngle, anticlockwise);
    }

    private static double reverseAngle(final double degrees) {
        return ((-degrees % 360) + 360) % 360;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clearRect(final double x, final double y, final double w, final double h) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] clearRect(" + x + ", " + y + ", " + w + ", " + h + ")");
        }

        final Composite savedComposite = graphics2D_.getComposite();
        final Color savedColor = graphics2D_.getColor();

        try {
            graphics2D_.setComposite(AlphaComposite.Clear); // force transparent clear
            graphics2D_.fill(rectPath(x, y, w, h));
        }
        finally {
            graphics2D_.setComposite(savedComposite);
            graphics2D_.setColor(savedColor);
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

        try {
            final ImageReader imageReader = ((ImageIOImageData) imageData).getImageReader();

            if (imageReader.getNumImages(true) != 0) {
                final BufferedImage img = imageReader.read(0);

                final AffineTransform savedTransform = graphics2D_.getTransform();
                try {
                    graphics2D_.setTransform(transformation_);
                    graphics2D_.setColor(fillColor_);

                    final int sx2;
                    if (sWidth == null) {
                        sx2 = sx + img.getWidth();
                    }
                    else {
                        sx2 = sx + sWidth;
                    }

                    final int sy2;
                    if (sHeight == null) {
                        sy2 = sy + img.getHeight();
                    }
                    else {
                        sy2 = sy + sHeight;
                    }

                    int dx1 = dx;
                    final int dx2;
                    if (dWidth == null) {
                        dx2 = dx + img.getWidth();
                    }
                    else {
                        if (dWidth < 0) {
                            dx1 = dx1 + dWidth;
                            dx2 = dx1 - dWidth;
                        }
                        else {
                            dx2 = dx1 + dWidth;
                        }
                    }

                    int dy1 = dy;
                    final int dy2;
                    if (dHeight == null) {
                        dy2 = dy + img.getHeight();
                    }
                    else {
                        if (dHeight < 0) {
                            dy1 = dy1 + dHeight;
                            dy2 = dy1 - dHeight;
                        }
                        else {
                            dy2 = dy1 + dHeight;
                        }
                    }

                    // the image is already completely decoded (BufferedImage), therefore the drawing is done
                    // synchronously; no ImageObserver is needed
                    graphics2D_.drawImage(img, dx1, dy1, dx2, dy2, sx, sy, sx2, sy2, null);
                }
                finally {
                    graphics2D_.setTransform(savedTransform);
                }
            }
        }
        catch (final ClassCastException e) {
            LOG.error("[" + id_ + "] drawImage(..) failed", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String encodeToString(final String type) throws IOException {
        String imageType = type;
        if (imageType != null && imageType.startsWith("image/")) {
            imageType = imageType.substring(6);
        }
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ImageIO.write(image_, imageType, bos);

            final byte[] imageBytes = bos.toByteArray();
            return new String(Base64.getEncoder().encode(imageBytes), StandardCharsets.US_ASCII);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public byte[] encode(final String mimeType, final double quality) throws IOException {
        final Iterator<ImageWriter> writers = ImageIO.getImageWritersByMIMEType(mimeType);
        if (!writers.hasNext()) {
            return null;
        }

        BufferedImage image = image_;
        final boolean jpeg = MimeType.IMAGE_JPEG.equals(mimeType);
        if (jpeg) {
            // there is no alpha channel; like in the browsers the image is drawn on a black background
            image = new BufferedImage(image_.getWidth(), image_.getHeight(), BufferedImage.TYPE_INT_RGB);
            final Graphics2D graphics = image.createGraphics();
            graphics.drawImage(image_, 0, 0, null);
            graphics.dispose();
        }

        final ImageWriter writer = writers.next();
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
                ImageOutputStream ios = ImageIO.createImageOutputStream(bos)) {
            final ImageWriteParam param = writer.getDefaultWriteParam();
            if (jpeg) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality((float) quality);
            }
            writer.setOutput(ios);
            writer.write(null, new IIOImage(image, null, null), param);
            ios.flush();
            return bos.toByteArray();
        }
        finally {
            writer.dispose();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fill(final RenderingBackend.WindingRule windingRule) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] fill("
                    + (windingRule == RenderingBackend.WindingRule.EVEN_ODD ? "evenOdd" : "nonZero") + ")");
        }

        final int awtRule = (windingRule == RenderingBackend.WindingRule.EVEN_ODD)
                ? Path2D.WIND_EVEN_ODD
                : Path2D.WIND_NON_ZERO;

        // all sub paths together form one shape; filling them one by one
        // would ignore the winding rule (e.g. a hole made of a second rect)
        final Path2D shape = new Path2D.Double(awtRule);
        for (final Path2D path2d : subPaths_) {
            shape.append(path2d, false);
        }

        fillDeviceShape(shape);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fill(final RenderingBackend.WindingRule windingRule, final RecordedPath path) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] fill(path, "
                    + (windingRule == RenderingBackend.WindingRule.EVEN_ODD ? "evenOdd" : "nonZero") + ")");
        }

        withPath(path, () -> {
            fill(windingRule);
            return null;
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void stroke(final RecordedPath path) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] stroke(path)");
        }

        withPath(path, () -> {
            stroke();
            return null;
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void arcTo(final double x1, final double y1, final double x2, final double y2, final double radius) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] arcTo(" + x1 + ", " + y1 + ", " + x2 + ", " + y2 + ", " + radius + ")");
        }

        // the path is stored in device coordinates; the geometry of arcTo works in user coordinates
        final Point2D current = subPaths_.isEmpty() ? null : subPaths_.get(subPaths_.size() - 1).getCurrentPoint();
        if (current == null) {
            moveTo(x1, y1);
            return;
        }

        final Point2D p0;
        try {
            p0 = transformation_.inverseTransform(current, null);
        }
        catch (final NoninvertibleTransformException e) {
            // nothing visible can be drawn with this transformation
            return;
        }

        final double x0 = p0.getX();
        final double y0 = p0.getY();

        // the direction vectors from the corner (x1, y1) to the two other points
        final double v1x = x0 - x1;
        final double v1y = y0 - y1;
        final double v2x = x2 - x1;
        final double v2y = y2 - y1;
        final double len1 = Math.hypot(v1x, v1y);
        final double len2 = Math.hypot(v2x, v2y);
        final double cross = v1x * v2y - v1y * v2x;

        // same points, zero radius or collinear points: a straight line to (x1, y1)
        if (len1 == 0 || len2 == 0 || radius == 0 || Math.abs(cross) < 1e-12 * len1 * len2) {
            lineTo(x1, y1);
            return;
        }

        final double u1x = v1x / len1;
        final double u1y = v1y / len1;
        final double u2x = v2x / len2;
        final double u2y = v2y / len2;

        // half of the angle at the corner
        final double cos = Math.max(-1, Math.min(1, u1x * u2x + u1y * u2y));
        final double halfAngle = Math.acos(cos) / 2;
        final double tangentDistance = radius / Math.tan(halfAngle);
        final double centerDistance = radius / Math.sin(halfAngle);

        final double t1x = x1 + u1x * tangentDistance;
        final double t1y = y1 + u1y * tangentDistance;
        final double t2x = x1 + u2x * tangentDistance;
        final double t2y = y1 + u2y * tangentDistance;

        final double bisectorX = u1x + u2x;
        final double bisectorY = u1y + u2y;
        final double bisectorLength = Math.hypot(bisectorX, bisectorY);
        final double cx = x1 + bisectorX / bisectorLength * centerDistance;
        final double cy = y1 + bisectorY / bisectorLength * centerDistance;

        lineTo(t1x, t1y);
        arc(cx, cy, radius, Math.atan2(t1y - cy, t1x - cx), Math.atan2(t2y - cy, t2x - cx), cross > 0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isPointInPath(final RecordedPath path, final double x, final double y,
            final RenderingBackend.WindingRule windingRule) {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            return false;
        }

        return withPath(path, () -> {
            final Path2D shape = new Path2D.Double(windingRule == RenderingBackend.WindingRule.EVEN_ODD
                    ? Path2D.WIND_EVEN_ODD : Path2D.WIND_NON_ZERO);
            for (final Path2D path2d : subPaths_) {
                shape.append(path2d, false);
            }

            // points on the path are inside; Shape.contains() only includes some edges
            return shape.contains(x, y)
                    || new BasicStroke(EDGE_TOLERANCE).createStrokedShape(shape).contains(x, y);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isPointInStroke(final RecordedPath path, final double x, final double y) {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            return false;
        }

        return withPath(path, () -> {
            // the path is in device coordinates but the stroke is defined in user space
            // (e.g. scale(1, 4) makes horizontal lines four times thicker)
            final AffineTransform inverse;
            try {
                inverse = transformation_.createInverse();
            }
            catch (final NoninvertibleTransformException e) {
                return false;
            }
            final BasicStroke stroke = createStroke();

            for (final Path2D path2d : subPaths_) {
                if (hasSegments(path2d)) {
                    final Shape userPath = inverse.createTransformedShape(path2d);
                    final Shape strokedShape =
                            transformation_.createTransformedShape(stroke.createStrokedShape(userPath));
                    if (strokedShape.contains(x, y)
                            || new BasicStroke(EDGE_TOLERANCE).createStrokedShape(strokedShape).contains(x, y)) {
                        return true;
                    }
                }
            }
            return false;
        });
    }

    /**
     * Runs the action with the given path as current path (the current transformation is applied
     * to the path); the current path is restored afterwards.
     * @param <T> the result type
     * @param path the path or {@code null} to run the action on the current path
     * @param action the action
     * @return the result of the action
     */
    private <T> T withPath(final RecordedPath path, final Supplier<T> action) {
        if (path == null) {
            return action.get();
        }

        final List<Path2D> saved = new ArrayList<>(subPaths_);
        subPaths_.clear();
        try {
            path.replay(this);
            return action.get();
        }
        finally {
            subPaths_.clear();
            subPaths_.addAll(saved);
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

        fillDeviceShape(rectPath(x, y, w, h));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fillText(final String text, final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] fillText('" + text + "', "  + x + ", "  + y + ")");
        }

        if (fillPattern_ != null) {
            // drawString() can't restrict the pattern to the repetition area; use the outline of the text
            fillUserShape(textOutline(text, x, y), fillColor_, fillPattern_);
            return;
        }

        final AffineTransform savedTransform = graphics2D_.getTransform();
        try {
            graphics2D_.setTransform(transformation_);
            graphics2D_.setColor(fillColor_);

            final FontMetrics metrics = graphics2D_.getFontMetrics();
            final double drawX = x - textAlignOffset(metrics.getStringBounds(text, graphics2D_).getWidth());
            final double drawY = y + textBaselineOffset(metrics);
            graphics2D_.drawString(text, (float) drawX, (float) drawY);
        }
        finally {
            graphics2D_.setTransform(savedTransform);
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

        final byte[] array = new byte[width * height * 4];
        int index = 0;

        // Canvas ImageData order is row-major
        for (int y = sy; y < sy + height; y++) {
            for (int x = sx; x < sx + width; x++) {
                if (x < 0 || x >= image_.getWidth() || y < 0 || y >= image_.getHeight()) {
                    array[index++] = (byte) 0;
                    array[index++] = (byte) 0;
                    array[index++] = (byte) 0;
                    array[index++] = (byte) 0;
                }
                else {
                    final int color = image_.getRGB(x, y);
                    array[index++] = (byte) ((color >> 16) & 0xFF);  // R
                    array[index++] = (byte) ((color >> 8) & 0xFF);   // G
                    array[index++] = (byte) (color & 0xFF);          // B
                    array[index++] = (byte) ((color >>> 24) & 0xFF); // A
                }
            }
        }

        return array;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void lineTo(final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] lineTo(" + x + ", " + y + ")");
        }

        final Point2D p = transformation_.transform(new Point2D.Double(x, y), null);
        final Path2D subPath = getCurrentSubPath();
        if (subPath.getCurrentPoint() == null) {
            subPath.moveTo(p.getX(), p.getY());
        }
        else {
            subPath.lineTo(p.getX(), p.getY());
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

        final Point2D p = transformation_.transform(new Point2D.Double(x, y), null);

        if (!subPaths_.isEmpty()) {
            final Path2D last = subPaths_.get(subPaths_.size() - 1);
            if (!hasSegments(last)) {
                last.reset();
                last.moveTo(p.getX(), p.getY());
                return;
            }
        }

        final Path2D subPath = new Path2D.Double();
        subPath.moveTo(p.getX(), p.getY());
        subPaths_.add(subPath);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void putImageData(final ByteBuffer imageDataBuffer,
            final int imageDataWidth, final int imageDataHeight,
            final int dx, final int dy, final int dirtyX, final int dirtyY,
            final int dirtyWidth, final int dirtyHeight) {

        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] putImageData()");
        }
        if (imageDataBuffer == null || imageDataWidth <= 0 || imageDataHeight <= 0) {
            return;
        }

        // Normalize dirty rect (negative width/height)
        int sx = dirtyX;
        int sy = dirtyY;
        int sw = dirtyWidth;
        int sh = dirtyHeight;
        if (sw < 0) {
            sx += sw;
            sw = -sw;
        }
        if (sh < 0) {
            sy += sh;
            sh = -sh;
        }
        if (sw == 0 || sh == 0) {
            return;
        }

        // Clip dirty rect to source bounds
        final int srcStartX = Math.max(0, sx);
        final int srcStartY = Math.max(0, sy);
        final int srcEndX = Math.min(imageDataWidth, sx + sw);
        final int srcEndY = Math.min(imageDataHeight, sy + sh);
        if (srcStartX >= srcEndX || srcStartY >= srcEndY) {
            return;
        }

        final int srcWidth = srcEndX - srcStartX;
        final int srcHeight = srcEndY - srcStartY;

        final BufferedImage srcImage = new BufferedImage(srcWidth, srcHeight, BufferedImage.TYPE_INT_ARGB);
        for (int row = 0; row < srcHeight; row++) {
            for (int col = 0; col < srcWidth; col++) {
                final int byteIdx = ((srcStartY + row) * imageDataWidth + (srcStartX + col)) * 4;
                final int r = imageDataBuffer.get(byteIdx)     & 0xFF;
                final int g = imageDataBuffer.get(byteIdx + 1) & 0xFF;
                final int b = imageDataBuffer.get(byteIdx + 2) & 0xFF;
                final int a = imageDataBuffer.get(byteIdx + 3) & 0xFF;
                srcImage.setRGB(col, row, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }

        final Composite savedComposite = graphics2D_.getComposite();
        final AffineTransform savedTransform = graphics2D_.getTransform();
        try {
            graphics2D_.setComposite(AlphaComposite.Src);
            graphics2D_.setTransform(new AffineTransform());
            graphics2D_.drawImage(srcImage, dx + srcStartX, dy + srcStartY, null);
        }
        finally {
            graphics2D_.setComposite(savedComposite);
            graphics2D_.setTransform(savedTransform);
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

        final Point2D cp = transformation_.transform(new Point2D.Double(cpx, cpy), null);
        final Point2D p = transformation_.transform(new Point2D.Double(x, y), null);
        getCurrentSubPath(cp.getX(), cp.getY()).quadTo(cp.getX(), cp.getY(), p.getX(), p.getY());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void rect(final double x, final double y, final double w, final double h) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] rect(" + x + ", "  + y + ", "  + w + ", "  + h + ")");
        }

        final Point2D p0 = transformation_.transform(new Point2D.Double(x, y), null);
        subPaths_.add(rectPath(x, y, w, h));

        // Spec requires a fresh subpath seeded at (x, y) after the closed rect
        final Path2D nextPath = new Path2D.Double();
        nextPath.moveTo(p0.getX(), p0.getY());
        subPaths_.add(nextPath);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("PMD.NullAssignment") // a color replaces the pattern
    public void setFillStyle(final String fillStyle) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setFillStyle(" + fillStyle + ")");
        }

        final Color color = extractColor(fillStyle);
        if (color != null) {
            fillColor_ = color;
            fillPattern_ = null;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("PMD.NullAssignment") // a color replaces the pattern
    public void setStrokeStyle(final String strokeStyle) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setStrokeStyle(" + strokeStyle + ")");
        }

        final Color color = extractColor(strokeStyle);
        if (color != null) {
            strokeColor_ = color;
            strokePattern_ = null;
        }
    }

    private static Color extractColor(final String style) {
        final String tmpStyle = style.replaceAll("\\s", "");

        Color color = toAwtColor(StringUtils.findColorRGB(tmpStyle));
        if (color == null) {
            color = toAwtColor(StringUtils.findColorRGBA(tmpStyle));
        }
        if (color == null) {
            color = toAwtColor(StringUtils.findColorHSL(tmpStyle));
        }

        if (color == null) {
            if (tmpStyle.length() > 0 && tmpStyle.charAt(0) == '#') {
                color = toAwtColor(StringUtils.asColorHexadecimal(tmpStyle));
            }
            else {
                color = KNOWN_COLORS.get(tmpStyle.toLowerCase(Locale.ROOT));
            }
        }
        return color;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public float getLineWidth() {
        return lineWidth_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void restore() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] restore()");
        }

        if (savedStates_.isEmpty()) {
            return;
        }

        savedStates_.pop().applyOn(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void rotate(final double angle) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] rotate()");
        }

        transformation_.rotate(angle);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] save()");
        }

        savedStates_.push(new SaveState(this));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLineWidth(final float lineWidth) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setLineWidth(" + lineWidth + ")");
        }

        lineWidth_ = lineWidth;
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

        transformation_ = new AffineTransform(m11, m12, m21, m22, dx, dy);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void stroke() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] stroke()");
        }

        final Path2D shape = new Path2D.Double();
        for (final Path2D path2d : subPaths_) {
            if (hasSegments(path2d)) {
                shape.append(path2d, false);
            }
        }
        strokeDeviceShape(shape);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void strokeRect(final double x, final double y, final double w, final double h) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] strokeRect(" + x + ", "  + y + ", "  + w + ", "  + h + ")");
        }

        strokeDeviceShape(rectPath(x, y, w, h));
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

        transformation_.concatenate(new AffineTransform(m11, m12, m21, m22, dx, dy));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void translate(final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] translate()");
        }

        transformation_.translate(x, y);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clip(final RenderingBackend.WindingRule windingRule, final RecordedPath path) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] clip(" + windingRule + ", " + path + ")");
        }

        final Path2D clipPath = new Path2D.Double();

        final boolean hasSubPaths = withPath(path, () -> {
            for (final Path2D path2d : subPaths_) {
                if (hasSegments(path2d)) {
                    clipPath.append(path2d, false);
                }
            }
            return !subPaths_.isEmpty();
        });
        if (!hasSubPaths) {
            return;
        }

        if (windingRule == WindingRule.NON_ZERO) {
            clipPath.setWindingRule(Path2D.WIND_NON_ZERO);
        }
        else {
            clipPath.setWindingRule(Path2D.WIND_EVEN_ODD);
        }

        graphics2D_.clip(clipPath);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void closePath() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] closePath()");
        }

        if (subPaths_.isEmpty()) {
            return;
        }

        final Path2D current = subPaths_.get(subPaths_.size() - 1);

        // Extract the first point of the current subpath — this is where
        // the spec requires the new subpath to be seeded after closing.
        final PathIterator it = current.getPathIterator(null);
        if (it.isDone()) {
            return; // empty path, nothing to close
        }

        final double[] coords = new double[6];
        it.currentSegment(coords); // first segment is always SEG_MOVETO
        final double firstX = coords[0];
        final double firstY = coords[1];

        current.closePath();

        // Spec: "Create a new subpath with the same first point as the
        // previous subpath."
        final Path2D nextPath = new Path2D.Double();
        nextPath.moveTo(firstX, firstY);
        subPaths_.add(nextPath);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LineJoin getLineJoin() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] getLineJoin()");
        }
        return lineJoin_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLineJoin(final LineJoin lineJoin) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setLineJoin(" + lineJoin + ")");
        }
        lineJoin_ = lineJoin;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LineCap getLineCap() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] getLineCap()");
        }
        return lineCap_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLineCap(final LineCap lineCap) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setLineCap(" + lineCap + ")");
        }
        lineCap_ = lineCap;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TextAlign getTextAlign() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] getTextAlign()");
        }
        return textAlign_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setTextAlign(final TextAlign textAlign) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setTextAlign(" + textAlign + ")");
        }
        textAlign_ = textAlign;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TextBaseline getTextBaseline() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] getTextBaseline()");
        }
        return textBaseline_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setTextBaseline(final TextBaseline textBaseline) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setTextBaseline(" + textBaseline + ")");
        }
        textBaseline_ = textBaseline;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void strokeText(final String text, final double x, final double y) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] strokeText('" + text + "', "  + x + ", "  + y + ")");
        }

        strokeUserShape(textOutline(text, x, y));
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
            LOG.debug("[" + id_ + "] setLineDash(" + Arrays.toString(segments) + ")");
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

        try {
            final ImageReader imageReader = ((ImageIOImageData) imageData).getImageReader();
            if (imageReader.getNumImages(true) == 0) {
                return null;
            }

            final BufferedImage img = imageReader.read(0);
            final BufferedImage copy = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
            final Graphics2D graphics = copy.createGraphics();
            try {
                graphics.drawImage(img, 0, 0, null);
            }
            finally {
                graphics.dispose();
            }
            return new AwtPattern(copy, repetition);
        }
        catch (final ClassCastException e) {
            LOG.error("[" + id_ + "] createPattern(..) failed", e);
            return null;
        }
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

        final BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int index = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                final int r = rgba[index++] & 0xFF;
                final int g = rgba[index++] & 0xFF;
                final int b = rgba[index++] & 0xFF;
                final int a = rgba[index++] & 0xFF;
                image.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return new AwtPattern(image, repetition);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setFillPattern(final Pattern pattern) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("[" + id_ + "] setFillPattern()");
        }
        if (pattern instanceof AwtPattern awtPattern) {
            fillPattern_ = awtPattern;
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
        if (pattern instanceof AwtPattern awtPattern) {
            strokePattern_ = awtPattern;
        }
    }

    /**
     * Creates the stroke for the current line settings (width, cap, join, miter limit and dash);
     * the stroke has to be applied in user space.
     * @return the stroke
     */
    private BasicStroke createStroke() {
        final int cap = toAwtLineCap(lineCap_);
        final int join = toAwtLineJoin(lineJoin_);

        final float[] dash = new float[lineDash_.length];
        double total = 0;
        for (int i = 0; i < dash.length; i++) {
            dash[i] = (float) lineDash_[i];
            total += dash[i];
        }
        // all lengths zero (or no pattern at all) means a solid line
        if (total <= 0 || !Double.isFinite(total)) {
            return new BasicStroke(lineWidth_, cap, join, miterLimit_);
        }

        // AWT does not support a negative phase
        double phase = lineDashOffset_ % total;
        if (phase < 0) {
            phase += total;
        }
        return new BasicStroke(lineWidth_, cap, join, miterLimit_, dash, (float) phase);
    }

    /**
     * Fills the given shape (in device coordinates) with the current fill style.
     * @param deviceShape the shape
     */
    private void fillDeviceShape(final Shape deviceShape) {
        if (fillPattern_ == null) {
            graphics2D_.setColor(fillColor_);
            graphics2D_.fill(deviceShape);
            return;
        }

        // the pattern is defined in user space
        final AffineTransform inverse;
        try {
            inverse = transformation_.createInverse();
        }
        catch (final NoninvertibleTransformException e) {
            return;
        }
        fillUserShape(inverse.createTransformedShape(deviceShape), fillColor_, fillPattern_);
    }

    /**
     * Fills the given shape (in user coordinates) with the given color or pattern.
     * @param userShape the shape
     * @param color the color to use if there is no pattern
     * @param pattern the pattern or {@code null}
     */
    private void fillUserShape(final Shape userShape, final Color color, final AwtPattern pattern) {
        paintInUserSpace(color, pattern, () -> graphics2D_.fill(userShape));
    }

    /**
     * Strokes the given shape (in device coordinates) with the current stroke style;
     * the line width (and the dash pattern) is defined in user space, therefore a
     * scaled context draws thicker lines.
     * @param deviceShape the shape
     */
    private void strokeDeviceShape(final Shape deviceShape) {
        final AffineTransform inverse;
        try {
            inverse = transformation_.createInverse();
        }
        catch (final NoninvertibleTransformException e) {
            // nothing visible can be drawn with this transformation
            return;
        }
        strokeUserShape(inverse.createTransformedShape(deviceShape));
    }

    /**
     * Strokes the given shape (in user coordinates) with the current stroke style.
     * @param userShape the shape
     */
    private void strokeUserShape(final Shape userShape) {
        final BasicStroke stroke = createStroke();
        paintInUserSpace(strokeColor_, strokePattern_, () -> {
            graphics2D_.setStroke(stroke);
            graphics2D_.draw(userShape);
        });
    }

    /**
     * Runs the painting action with the current transformation as transformation of
     * the graphics and the given color or pattern as paint. The area painted with
     * a pattern is restricted based on the repetition of the pattern.
     * @param color the color to use if there is no pattern
     * @param pattern the pattern or {@code null}
     * @param action the painting
     */
    private void paintInUserSpace(final Color color, final AwtPattern pattern, final Runnable action) {
        final AffineTransform savedTransform = graphics2D_.getTransform();
        final Shape savedClip = graphics2D_.getClip();
        try {
            graphics2D_.setTransform(transformation_);
            if (pattern == null) {
                graphics2D_.setColor(color);
            }
            else {
                graphics2D_.setPaint(pattern.createPaint());
                final Shape region = pattern.getRegion(userBounds());
                if (region != null) {
                    graphics2D_.clip(region);
                }
            }
            action.run();
        }
        finally {
            graphics2D_.setTransform(savedTransform);
            graphics2D_.setClip(savedClip);
        }
    }

    /**
     * Returns the bounds of the whole canvas in user coordinates.
     * @return the bounds
     */
    private Rectangle2D userBounds() {
        try {
            return transformation_.createInverse()
                    .createTransformedShape(new Rectangle(0, 0, image_.getWidth(), image_.getHeight()))
                    .getBounds2D();
        }
        catch (final NoninvertibleTransformException e) {
            return new Rectangle2D.Double();
        }
    }

    /**
     * Returns the outline of the given text (in user coordinates) based on the
     * current font, text alignment and baseline.
     * @param text the text
     * @param x the x
     * @param y the y
     * @return the outline
     */
    private Shape textOutline(final String text, final double x, final double y) {
        final AffineTransform savedTransform = graphics2D_.getTransform();
        try {
            graphics2D_.setTransform(transformation_);

            final FontMetrics metrics = graphics2D_.getFontMetrics();
            final double drawX = x - textAlignOffset(metrics.getStringBounds(text, graphics2D_).getWidth());
            final double drawY = y + textBaselineOffset(metrics);

            final GlyphVector glyphs = graphics2D_.getFont()
                    .createGlyphVector(graphics2D_.getFontRenderContext(), text);
            return glyphs.getOutline((float) drawX, (float) drawY);
        }
        finally {
            graphics2D_.setTransform(savedTransform);
        }
    }

    private Path2D getCurrentSubPath() {
        if (subPaths_.isEmpty()) {
            final Path2D subPath = new Path2D.Double();
            subPaths_.add(subPath);
            return subPath;
        }
        return subPaths_.get(subPaths_.size() - 1);
    }

    private Path2D getCurrentSubPath(final double x, final double y) {
        if (subPaths_.isEmpty()) {
            final Path2D subPath = new Path2D.Double();
            subPaths_.add(subPath);
            subPath.moveTo(x, y);
            return subPath;
        }

        final Path2D subPath = subPaths_.get(subPaths_.size() - 1);
        if (subPath.getCurrentPoint() == null) {
            subPath.moveTo(x, y);
        }
        return subPath;
    }

    private Path2D rectPath(final double x, final double y, final double w, final double h) {
        // Build the four corners explicitly from the raw (possibly negative) w/h
        // so the winding matches the Canvas spec: (x,y) → (x+w,y) → (x+w,y+h) → (x,y+h)
        // Do NOT use Rectangle2D.Double — it normalises negative dimensions.
        final Path2D rectPath = new Path2D.Double();
        final Point2D p0 = transformation_.transform(new Point2D.Double(x, y), null);
        final Point2D p1 = transformation_.transform(new Point2D.Double(x + w, y), null);
        final Point2D p2 = transformation_.transform(new Point2D.Double(x + w, y + h), null);
        final Point2D p3 = transformation_.transform(new Point2D.Double(x, y + h), null);
        rectPath.moveTo(p0.getX(), p0.getY());
        rectPath.lineTo(p1.getX(), p1.getY());
        rectPath.lineTo(p2.getX(), p2.getY());
        rectPath.lineTo(p3.getX(), p3.getY());
        rectPath.closePath();

        return rectPath;
    }

    private static boolean hasSegments(final Path2D path) {
        final PathIterator it = path.getPathIterator(null);
        while (!it.isDone()) {
            if (it.currentSegment(new double[6]) != PathIterator.SEG_MOVETO) {
                return true;
            }
            it.next();
        }
        return false;
    }

    private static Color toAwtColor(final org.htmlunit.html.impl.Color color) {
        if (color == null) {
            return null;
        }
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    private static int toAwtLineJoin(final LineJoin lineJoin) {
        return switch (lineJoin) {
            case MITER -> BasicStroke.JOIN_MITER;
            case ROUND -> BasicStroke.JOIN_ROUND;
            case BEVEL -> BasicStroke.JOIN_BEVEL;
        };
    }

    private static int toAwtLineCap(final LineCap lineCap) {
        return switch (lineCap) {
            case ROUND -> BasicStroke.CAP_ROUND;
            case SQUARE -> BasicStroke.CAP_SQUARE;
            case BUTT -> BasicStroke.CAP_BUTT;
        };
    }

    /**
     * Returns the horizontal offset from the x position given to fillText() to the left
     * side of the text (as AWT draws the text starting at the left side).
     * Only left-to-right text is supported; start is left and end is right.
     *
     * @param textWidth the width of the text
     * @return the offset to subtract from x
     */
    private double textAlignOffset(final double textWidth) {
        return switch (textAlign_) {
            case CENTER -> textWidth / 2;
            case RIGHT, END -> textWidth;
            case LEFT, START -> 0;
        };
    }

    /**
     * Returns the vertical offset from the y position given to fillText() to the alphabetic
     * baseline (as AWT draws the text at the alphabetic baseline).
     *
     * @param metrics the metrics of the current font
     * @return the offset to add to y
     */
    private double textBaselineOffset(final FontMetrics metrics) {
        final int ascent = metrics.getAscent();
        final int descent = metrics.getDescent();
        return switch (textBaseline_) {
            case TOP, HANGING -> ascent;
            case MIDDLE -> (ascent - descent) / 2.0;
            case IDEOGRAPHIC, BOTTOM -> -descent;
            case ALPHABETIC -> 0;
        };
    }

    /**
     * A pattern; the image is repeated in user space starting at the origin.
     */
    private static final class AwtPattern implements Pattern {
        private final BufferedImage image_;
        private final PatternRepetition repetition_;

        AwtPattern(final BufferedImage image, final PatternRepetition repetition) {
            image_ = image;
            repetition_ = repetition;
        }

        TexturePaint createPaint() {
            return new TexturePaint(image_, new Rectangle2D.Double(0, 0, image_.getWidth(), image_.getHeight()));
        }

        /**
         * Returns the area (in user coordinates) covered by the pattern.
         * @param userBounds the bounds of the canvas in user coordinates
         * @return the area or {@code null} if the pattern covers everything
         */
        Shape getRegion(final Rectangle2D userBounds) {
            final double minX = Math.min(0, userBounds.getMinX()) - 1;
            final double minY = Math.min(0, userBounds.getMinY()) - 1;
            final double maxX = Math.max(image_.getWidth(), userBounds.getMaxX()) + 1;
            final double maxY = Math.max(image_.getHeight(), userBounds.getMaxY()) + 1;

            return switch (repetition_) {
                case REPEAT -> null;
                case REPEAT_X -> new Rectangle2D.Double(minX, 0, maxX - minX, image_.getHeight());
                case REPEAT_Y -> new Rectangle2D.Double(0, minY, image_.getWidth(), maxY - minY);
                case NO_REPEAT -> new Rectangle2D.Double(0, 0, image_.getWidth(), image_.getHeight());
            };
        }
    }

    private static final class SaveState {
        private final AffineTransform transformation_;
        private final float globalAlpha_;
        private final float lineWidth_;
        private final Color fillColor_;
        private final Color strokeColor_;
        private final AwtPattern fillPattern_;
        private final AwtPattern strokePattern_;
        private final Shape clip_;

        private final LineCap lineCap_;
        private final LineJoin lineJoin_;
        private final float miterLimit_;
        private final double[] lineDash_;
        private final double lineDashOffset_;

        private final Font font_;
        private final TextAlign textAlign_;
        private final TextBaseline textBaseline_;

        SaveState(final AwtRenderingBackend backend) {
            transformation_ = new AffineTransform(backend.transformation_);
            globalAlpha_ = backend.globalAlpha_;
            lineWidth_ = backend.lineWidth_;
            fillColor_ = backend.fillColor_;
            strokeColor_ = backend.strokeColor_;
            fillPattern_ = backend.fillPattern_;
            strokePattern_ = backend.strokePattern_;

            lineCap_ = backend.lineCap_;
            lineJoin_ = backend.lineJoin_;
            miterLimit_ = backend.miterLimit_;
            // setLineDash() always stores a new array, no copy needed
            lineDash_ = backend.lineDash_;
            lineDashOffset_ = backend.lineDashOffset_;

            // Defensive copy — getClip() can return a live mutable shape
            // on some Graphics2D implementations
            final Shape c = backend.graphics2D_.getClip();
            clip_ = (c == null) ? null : new Path2D.Double(c);

            // Font is immutable so no copy needed
            font_ = backend.graphics2D_.getFont();
            textAlign_ = backend.textAlign_;
            textBaseline_ = backend.textBaseline_;
        }

        void applyOn(final AwtRenderingBackend backend) {
            backend.transformation_ = new AffineTransform(transformation_);
            backend.lineWidth_ = lineWidth_;
            backend.fillColor_ = fillColor_;
            backend.strokeColor_ = strokeColor_;
            backend.fillPattern_ = fillPattern_;
            backend.strokePattern_ = strokePattern_;

            backend.updateGlobalAlpha(globalAlpha_);

            backend.lineCap_ = lineCap_;
            backend.lineJoin_ = lineJoin_;
            backend.miterLimit_ = miterLimit_;
            backend.lineDash_ = lineDash_;
            backend.lineDashOffset_ = lineDashOffset_;

            // Restore clip with another defensive copy so this SaveState
            // remains reusable if somehow applyOn is called more than once
            backend.graphics2D_.setClip((clip_ == null) ? null : new Path2D.Double(clip_));

            backend.graphics2D_.setFont(font_);
            backend.textAlign_ = textAlign_;
            backend.textBaseline_ = textBaseline_;
        }
    }
}
