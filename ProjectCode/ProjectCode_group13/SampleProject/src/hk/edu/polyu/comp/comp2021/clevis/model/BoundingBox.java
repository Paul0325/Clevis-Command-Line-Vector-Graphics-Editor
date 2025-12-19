package hk.edu.polyu.comp.comp2021.clevis.model;

/**
 *
 */
/*
 Represents a minimum bounding box (Model). [REQ9]
 This is an immutable class.
 Defined by its top-left corner (x, y), width (w), and height (h).
 */
public final class BoundingBox {


    private final double x;  //The top-left x-coordinate.

    private final double y; // The top-left y-coordinate.

    private final  double w; // The width.

    private final double h;     // The height.

    /**
     * Constructor for BoundingBox.
     * @param x Top-left x-coordinate
     * @param y Top-left y-coordinate
     * @param w Width
     * @param h Height
     */

    public BoundingBox(double x, double y, double w, double h) {
        this.x = x;
        this.y  =  y;
        this.w  =  w;
        this.h = h;
    }

    /**
     * Gets the top-left x-coordinate.
     * @return x-coordinate
     */
    public double  getX() {
        return x;
    }

    /**
     * Gets the top-left y-coordinate.
     * @return y-coordinate
     */
    public double getY() {
        return  y;
    }

    /**
     * Gets the width.
     * @return width
     */
    public double getW() {
        return w;
    }

    /**
     * Gets the height
     * @return height
     */
    public double getH() {
        return h;
    }

    /**
     * Checks if this bounding box intersects with another. [REQ12]
     * @param other The other BoundingBox to check against.
     * @return True if they share any internal points, false otherwise
     */

    public boolean intersects(BoundingBox other) {

            if (this.getX() >=  other.getX() + other.getW()) {
            return false;  // Check if this box is to the right of the other's right edge
        }

            if (this.getX() + this.getW() <= other.getX()) {
            return false;  // Check if this box is to the left of the other's left edge
        }
            if (this.getY() >= other.getY() + other.getH()) {
            return false;         // Check if this box is below the other's bottom edge

            }
            if (this.getY() + this.getH() <= other.getY()) {
            return false;         // Check if this box is above the other's top edge

            }
        // If none of the above, they must intersect
            return true;
    }

    /**
     * Returns the bounding box info as a formatted string. [REQ9]
     *
     * @return Formatted string "x y w h"
     */

    @Override
    public String toString() {
        return String.format("%s %s %s %s",
                Util.round(getX()), Util.round(getY()), Util.round(getW()), Util.round(getH()));
    }
}

