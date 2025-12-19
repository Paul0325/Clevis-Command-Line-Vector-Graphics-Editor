package hk.edu.polyu.comp.comp2021.clevis.model;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 Represents a Group of shapes (Model). [REQ6]
  A Group is itself a Shape and can contain other Shapes (including other Groups).
  It Extends the abstract Shape class.
 */
public class Group extends Shape {


    private static final String INDENT = "  "; //The string used for one level of indentation.


    private final List<Shape> members;     //List of shapes that are members of this group.


    /**
     * Constructor for Group.
     *
     * @param name    The group's unique name.
     * @param zIndex  The group's z-order.
     * @param members A list of shapes to be included in this group.
     */

    public Group(String name, int zIndex, List<Shape> members) {
        super(name, zIndex);
        this.members = new ArrayList<>(members);
    }

    /**
     * Gets an unmodifiable list of the members of this group.
     *
     * @return The list of member shapes.
     */
    public List<Shape> getMembers () {
        return Collections.unmodifiableList(members);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BoundingBox getBoundingBox() {
        if (members.isEmpty()) {
            return new BoundingBox(0, 0, 0, 0);
        }

        // Get bounding box of the first member to initialize
        BoundingBox bb = members.get(0).getBoundingBox();
        double minX = bb.getX();
        double minY = bb.getY();
        double maxX = bb.getX() + bb.getW();
        double maxY = bb.getY() + bb.getH();

        // Expand box to include all other members
        for (int i = 1; i < members.size(); i++) {
            bb = members.get(i).getBoundingBox();
            minX = Math.min(minX, bb.getX());
            minY = Math.min(minY, bb.getY());
            maxX = Math.max(maxX, bb.getX() + bb.getW());
            maxY = Math.max(maxY, bb.getY() + bb.getH());
        }

        return new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void move(double dx, double dy) {
        // Move all members of the group
        for (Shape member : members) {
            member.move(dx, dy);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean intersects(Shape other) {
        // A group intersects if its bounding box intersects.
        // This is per [REQ12]
        return this.getBoundingBox().intersects(other.getBoundingBox());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean coversPoint(double x, double y) {
        // [REQ11] A group covers a point if any of its members cover it.
        for (Shape member : members) {
            if (member.coversPoint(x, y)) {
                return  true;
            }
        }
        return  false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String listInfo() {
        StringBuilder sb =  new StringBuilder();
        sb.append(String.format("Group: %s", name));
        // [REQ13] For a group, list names of shapes directly contained
        for (Shape member : members) {
            sb.append("\n");
            sb.append(member.listInfoWithIndent(1));// Use listInfoWithIndent to show hierarchy
        }
        return  sb.toString() ;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String listInfoWithIndent(int indentLevel) {
        StringBuilder sb = new StringBuilder();
        // Indent the group itself
        for (int i = 0; i < indentLevel; i++) {
            sb.append(INDENT);
        }
        sb.append(String.format("Group: %s", name));

        // [REQ14] Add members, indented one level deeper
        for (Shape member : members) {
            sb.append("\n");
            sb.append(member.listInfoWithIndent(indentLevel + 1));
        }
        return sb.toString();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    // Draw all members
    public void draw(Graphics2D g2d) {
        for (Shape member : members) {
            member.draw(g2d);
        }
    }
}

