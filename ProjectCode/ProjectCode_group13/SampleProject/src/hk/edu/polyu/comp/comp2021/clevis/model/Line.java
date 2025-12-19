package hk.edu.polyu.comp.comp2021.clevis.model;
import java.awt.Graphics2D;

/**
 *  //Represents a Line segment shape (Model). [REQ3], It extends the abstract SimpleShape class.
 */

public class Line extends SimpleShape {

    // The x-coordinate of the first endpoint.
    private double x1;
    // The y-coordinate of the first endpoint.
    private double y1;
    // The x-coordinate of the second endpoint.
    private double x2;
    // The y-coordinate of the second endpoint.
    private double y2;

    /**
     * Constructor for Line.
     * @param name   The shape's unique name.
     * @param zIndex The shape's z-order.
     * @param x1     The first x-coordinate.
     * @param y1     The first y-coordinate.
     * @param x2     The second x-coordinate.
     * @param y2     The second y-coordinate.
     */

    public Line(String name, int zIndex, double x1, double y1 , double x2 , double y2) {
        super(name, zIndex);
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BoundingBox getBoundingBox() {
        double x =  Math.min (x1, x2);
        double y = Math.min (y1, y2);
        double w =  Math.abs (x1 - x2);
        double h = Math.abs (y1 - y2);
        return new BoundingBox(x, y, w , h);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void move(double dx , double dy) {
        this.x1 +=  dx;
        this.y1 +=  dy;
        this.x2 +=  dx;
        this.y2 +=  dy;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean intersects(Shape other) {
        return this.getBoundingBox().intersects(other.getBoundingBox());
    }

    /**
     * {@inheritDoc}
     */

    @Override
    public boolean coversPoint(double x, double y) {
        // [REQ11] Calculate distance from point (x, y) to the line segment (x1, y1) - (x2, y2), Based on https://en.wikipedia.org/wiki/Distance_from_a_point_to_a_line
        double l2 = (x2 - x1) * (x2 - x1) +  (y2 - y1) * (y2 - y1);
        if (l2 == 0.0) { // It's a point
            return Math.hypot(x - x1, y -  y1)  < Clevis.COVERAGE_DISTANCE;
        }

        // t = projection of (p-a) onto (b-a), as a fraction of |b-a|^2
        double t = ((x - x1) * (x2 - x1) + (y - y1) * (y2 - y1)) / l2;
        t = Math.max(0.0, Math.min(1.0, t)); // Clamp t to [0, 1] for a segment

        // Find closest point on the segment
        double closestX = x1 + t *  (x2 - x1);
        double closestY = y1 + t *  (y2 - y1);
        double dist = Math.hypot(x - closestX, y - closestY);
        return dist < Clevis.COVERAGE_DISTANCE;
    }

    /**
     * {@inheritDoc}
     */

    @Override
    public String listInfo() {
        return String.format("Line: %s (From: %s, %s, To: %s, %s)", name, Util.round(x1), Util.round(y1), Util.round(x2), Util.round(y2));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void draw(Graphics2D g2d) {
        g2d.drawLine((int) Math.round(x1) , (int) Math.round(y1) ,
                (int) Math.round(x2), (int) Math.round(y2)) ;
    }
}


