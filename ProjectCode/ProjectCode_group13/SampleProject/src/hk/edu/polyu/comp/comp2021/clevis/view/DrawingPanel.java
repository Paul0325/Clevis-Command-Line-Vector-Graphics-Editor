package hk.edu.polyu.comp.comp2021.clevis.view;
import hk.edu.polyu.comp.comp2021.clevis.model.Clevis;
import hk.edu.polyu.comp.comp2021.clevis.model.Shape;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.AffineTransform;

/**
 * DrawingPanel class (View). [BON1]
 * This JPanel is responsible for rendering all the shapes from the Clevis model.
 * It also handles zooming. Panning is handled by the parent JScrollPane.
 */
public class DrawingPanel extends JPanel {


    // Constants

    //The amount to change scale on each zoom tick.
    private static final double ZOOM_FACTOR  =  0.1;

    // The minimum allowed zoom scale.
    private static final double MIN_SCALE =  .1;

    // The base stroke width for drawing lines.
    private static final float STROKE_WIDTH =  1.0f;

    // The length of the coordinate axes to draw.
    private static final int AXIS_LINE_LENGTH =  1000;

    // The x-coordinate of the world origin (0,0) on the panel.
    private static final int PANEL_CENTER_X = 1000;
    // The y-coordinate of the world origin (0,0) on the panel.
    private static final int PANEL_CENTER_Y =  1000;
    /**
     * color code
     */
    public static final int INT = 0xFF000000;


    // Fields


    //Reference to the Clevis model.
    private final Clevis clevis;

    //Current zoom level.
    private double scale =  1.0;

    /**
     * Constructor for DrawingPanel.
     * @param clevis The Clevis model instance.
     */
    public DrawingPanel(Clevis clevis) {
        this.clevis = clevis ;
        // Add mouse listeners for zooming
        addMouseWheelListener(this::handleMouseWheel);
    }

    /**
     * Handles mouse wheel scrolling for zooming.
     * @param e The mouse wheel event.
     */
    private void handleMouseWheel(MouseWheelEvent e) {
        if (e.getWheelRotation() < 0) {
            // Zoom in
            scale +=  ZOOM_FACTOR;
        } else {
            // Zoom out
            scale = Math.max(MIN_SCALE, scale - ZOOM_FACTOR); // IMPORTANT: Don't zoom out too much
        }
        repaint();
    }

    /**
     * The main rendering method.
     * This is called by Swing whenever the panel needs to be repainted.
     * @param g The Graphics object to draw on.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d =  (Graphics2D) g;

        // Save the original transform
        AffineTransform oldTransform = g2d.getTransform();

        // Set rendering hints for better quality
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints. VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints. KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        // 1. Apply zoom (scale) around the center of the viewport

        Rectangle visibleRect = getVisibleRect();
        double zoomCenterX =  visibleRect.getCenterX();
        double zoomCenterY =  visibleRect.getCenterY() ;

        g2d.translate(zoomCenterX, zoomCenterY);
        g2d.scale(scale, scale);
        g2d.translate(-zoomCenterX, -zoomCenterY) ;

        /* 2. Translate to the world origin (center of our 2000x2000 panel)
        All coordinates are now relative to this "world" origin.*/

        g2d.translate(PANEL_CENTER_X, PANEL_CENTER_Y);

        // 3. Set a scaled stroke, so that lines remain 1px thick regardless of zoom
        g2d.setStroke (new BasicStroke(STROKE_WIDTH / (float) scale));

        // Draw a simple origin axis (at world 0,0)
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawLine(-AXIS_LINE_LENGTH, 0, AXIS_LINE_LENGTH, 0); // X-axis
        g2d.drawLine(0, -AXIS_LINE_LENGTH, 0, AXIS_LINE_LENGTH); // Y-axis

        // Get the list of shapes from the model
        // The list is already in Z-order, so we just iterate and draw
        try {
            for (Shape shape : clevis.getTopLevelShapes())  {
                // Set color for this shape
                int colorHash =  shape.getName().hashCode() ;
                g2d.setColor(new Color(colorHash | INT, true)); // Use hash for unique color

                // Tell the shape to draw itself
                shape.draw(g2d);
            }
        } catch (Exception e) {
            // Handle potential concurrent modification if commands run on other threads
            e.printStackTrace() ;
        }

        // Restore the original transform
        g2d.setTransform(oldTransform) ;
    }
}

