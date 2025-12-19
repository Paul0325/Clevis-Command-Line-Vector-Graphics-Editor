package hk.edu.polyu.comp.comp2021.clevis.model;
import java.awt.Graphics2D;



/**
 *
 *   An abstract base class for all shapes (Model).
 *  This replaces the Shape interface to comply with project constraints.
 *  It holds common properties like name, zIndex, and top-level status.
 */
public abstract class Shape {

    /**
     * //The unique name of the shape.
     */

    protected final String name;

    /**
     * The Z-order index. Higher numbers are "on top".
     */

    protected int zIndex;

    //True if the shape is a top-level shape (not in a group).

    /**
     * True if the shape is a top-level shape (not in a group).
     */
    protected boolean isTopLevel;

    /**
     * Constructor for a new Shape.
     * @param name   The unique name of the shape.
     * @param zIndex The z-order index to assign.
     */

    public Shape(String name, int zIndex) {
        this.name = name ;
        this.zIndex = zIndex;
        this.isTopLevel = true; // All shapes start as top-level
    }

    /**
     * Gets the shape's name.
     * @return The name.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the shape's Z-index.
     * @return The Z-index.
     */
    public int getZIndex () {
        return zIndex;
    }

    /**
     * Sets the shape's Z-index.
     * @param z The new Z-index.
     */
    public void setZIndex (int z) {
        this.zIndex = z;
    }

    /**
     * Checks if the shape is top-level.
     * @return True if top-level, false if in a group.
     */
    public boolean isTopLevel() {
        return isTopLevel;
    }

    /**
     * Sets the shape's top-level status.
     * @param topLevel True to set as top-level, false for in a group.
     */
    public void setTopLevel (boolean topLevel ) {
        this.isTopLevel = topLevel;
    }

    /**
     * Returns a string representation of the shape with indentation.
     * Used by listAll.
     * @param indentLevel The level of indentation.
     * @return A formatted string.
     */
    public String listInfoWithIndent(int indentLevel) {
        final String indent = "  "; // Indentation string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < indentLevel; i++) {
            sb.append(indent);
        }
        sb.append(listInfo());
        return sb.toString();
    }




    // Abstract Methods to be implemented by all concrete shapes


    /**
     * Calculates the minimum bounding box for the shape. [REQ9]
     * @return The BoundingBox object.
     */
    public abstract BoundingBox getBoundingBox();


    /**
     * Moves the shape by a given delta. [REQ10]
     * @param dx The change in x-coordinate.
     * @param dy The change in y-coordinate.
     */
    public abstract void move(double dx, double dy);


    /**
     * Checks if this shape's bounding box intersects with another's. [REQ12]
     * @param other The other shape to check against.
     * @return True if they intersect, false otherwise.
     */
    public abstract boolean intersects(Shape other);


    /**
     * Checks if a point is "covered" by the shape's outline. [REQ11]
     * @param x The x-coordinate of the point.
     * @param y The y-coordinate of the point.
     * @return True if the point is within COVERAGE_DISTANCE of the outline.
     */
    public abstract boolean coversPoint(double x,  double y);


    /**
     * Returns a string with basic info about the shape. [REQ13]
     * @return The info string.
     */
    public abstract String listInfo();

    /**
     * Draws the shape on a Swing Graphics context. [BON1]
     * @param g2d The Graphics2D context to draw on.
     */
    public abstract void draw(Graphics2D g2d);
}

