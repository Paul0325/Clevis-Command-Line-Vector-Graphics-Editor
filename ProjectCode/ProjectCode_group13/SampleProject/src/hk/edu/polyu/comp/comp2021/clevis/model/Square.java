package hk.edu.polyu.comp.comp2021.clevis.model;

import java.awt.Graphics2D;

/**
Represents a Square shape (Model). [REQ5]
just like the rectangle
 -> square is other case of a Rectangle.
 */

public class Square extends Rectangle {

    /**
     * Constructor for Square.
     * @param name   The shape's unique name.
     * @param zIndex The shape's z-order.
     * @param x      The top-left x-coordinate.
     * @param y      The top-left y-coordinate.
     * @param l      The side length.
     */

    public Square(String name, int zIndex,  double x, double y,  double l) {
        super(name, zIndex, x, y, l, l);         // Call the Rectangle constructor with width = height = l

    }

    /**
     * {@inheritDoc}
     */

    @Override
    public String listInfo() {
        return String.format("Square: %s (Top-Left: %s, %s, Side: %s)",
                name, Util.round(x), Util.round(y), Util.round(w));
        // w and h are equal, just use w (protected field from Rectangle)

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void draw(Graphics2D g2d) {
        super.draw(g2d); // Use Rectangle's draw method
    }
}

