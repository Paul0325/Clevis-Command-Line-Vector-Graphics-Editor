package hk.edu.polyu.comp.comp2021.clevis.model;

import java.awt.Graphics2D;

/**
 * Represents a Circle shape (Model). [REQ4]
 * Extends the abstract SimpleShape class.
 */
public class Circle extends SimpleShape {


    private double x; // The x-coordinate of the center

    private double  y; // The y-coordinate of the center

    //The radius
    private double  r;

    /**
     * Constant for diameter calculation.
     */
    private static final int DIAMETER_MULTIPLIER = 2;

    /**
     * Constructor for Circle.
     *
     * @param name   The shape's unique name.
     * @param zIndex The shape's z-order.
     * @param x      The center x-coordinate.
     * @param y      The center y-coordinate.
     * @param r      The radius.
     */


    public Circle(String name, int  zIndex, double x, double y, double r) {
        super(name, zIndex);
        this.x = x;
        this.y = y;
        this.r = r;
    }

    /**
     * {@inheritDoc}
     */

    @Override
    public BoundingBox  getBoundingBox() {
        return new BoundingBox(x - r , y -  r, DIAMETER_MULTIPLIER * r, DIAMETER_MULTIPLIER * r);
    }

    /**
     * {@inheritDoc}
     */

    @Override
    public void move(double dx, double dy) {
        this.x +=  dx;
        this.y +=  dy;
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
    public boolean coversPoint (double px, double py) {
        double dist = Math.hypot(px - x, py - y);  // [REQ11] Distance from point to center
        return Math.abs(dist -  r) < Clevis.COVERAGE_DISTANCE; // Check if distance is close to the radius
    }



    /**
     * {@inheritDoc}
     */

    @Override
    public String listInfo() {
        return String.format("Circle: %s (Center: %s, %s, Radius: %s)", name, Util.round(x), Util.round(y), Util.round(r));
    }

    /**
     * {@inheritDoc}
     */

    @Override
    public void draw(Graphics2D g2d) {
        // g.drawOval takes top-left corner, width, and height
        int topLeftX = (int) Math.round(x - r);
        int topLeftY = (int) Math.round(y - r);
        int diameter = (int) Math.round(DIAMETER_MULTIPLIER * r);
        g2d.drawOval(topLeftX, topLeftY, diameter, diameter);
    }
}


