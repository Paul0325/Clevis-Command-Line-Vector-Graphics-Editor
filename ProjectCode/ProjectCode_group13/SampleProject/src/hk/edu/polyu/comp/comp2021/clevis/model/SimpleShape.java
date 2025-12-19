package hk.edu.polyu.comp.comp2021.clevis.model;

/**
An abstract base class for simple (non-group) shapes (Model).
 This class extends the base Shape class.
 All concrete simple shapes (Rectangle, Line, Circle) extend this.
 */
public abstract class SimpleShape extends Shape {

    /**
     * Constructor for a new SimpleShape.
     * @param name   The unique name of the shape.
     * @param zIndex The z-order index to assign.
     */
    public SimpleShape(String name, int zIndex) {
        super(name, zIndex);
    }

    // NOTE: This class doesn't need to implement any abstract methods
    // from Shape, as it is also abstract. The concrete classes
    // (Rectangle, Line, etc.) will implement them.
}

