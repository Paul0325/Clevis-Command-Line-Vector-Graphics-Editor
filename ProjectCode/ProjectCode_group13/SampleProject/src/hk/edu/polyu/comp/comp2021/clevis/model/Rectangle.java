package hk.edu.polyu.comp.comp2021.clevis.model;

import java.awt.Graphics2D;



/**
 * // Represents a Rectangle shape (Model). [REQ2] It extends the abstract SimpleShape class.
 *
 */
public class Rectangle extends SimpleShape {

    /**
      The top-left x-coordinate.
     Protected so Square can access it for listInfo.
     */
    protected double x;

    /**
     The top-left y-coordinate.
     Protected so Square can access it for listInfo.
     */
    protected double y;

    /**
     The width of the rectangle.
     Protected so Square can access it for listInfo.
     */

    protected double w;
    /**
    // The height of the rectangle.
     */
    protected double h;

    /**
     * Constructor for Rectangle.
     * @param name   The shape's unique name.
     * @param zIndex The shape's z-order.
     * @param x      The top-left x-coordinate.
     * @param y      The top-left y-coordinate.
     * @param w      The width.
     * @param h      The height.
     */

    public Rectangle(String name, int zIndex, double x, double y, double w, double h) {
        super(name, zIndex);
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;

    }




    /**
     * {@inheritDoc}
     */
    @Override
    public BoundingBox getBoundingBox() {
        return new BoundingBox(x, y, w,h);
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
        return this.getBoundingBox().intersects(other.getBoundingBox());}

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean coversPoint(double px, double py) {
        // [REQ11] Check 4 sides
        boolean onTop = (px >= x && px <= x + w) && (Math.abs(py - y) < Clevis.COVERAGE_DISTANCE);   // Top: y=this.y, from x to x+w
        boolean onBottom = (px >= x && px <= x + w) && (Math.abs(py - (y + h)) < Clevis.COVERAGE_DISTANCE);  // Bottom: y=this.y+h, from x to x+w
        boolean onLeft = (py >= y && py <= y + h) && (Math.abs(px - x) < Clevis.COVERAGE_DISTANCE);  // Left: x=this.x, from y to y+h
        boolean onRight = (py >= y && py <= y + h) && (Math.abs(px - (x + w)) < Clevis.COVERAGE_DISTANCE);  // Right: x=this.x+w, from y to y+h

        return onTop || onBottom || onLeft || onRight;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String listInfo() {
        return String.format("Rectangle: %s (Top-Left: %s, %s, Width: %s, Height: %s)",
                name, Util.round(x), Util.round(y), Util.round(w), Util.round(h)) ;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void draw(Graphics2D g2d) {
        g2d.drawRect((int) Math.round(x), (int) Math.round(y),
                (int) Math.round(w), (int) Math.round(h)) ;
    }
}


