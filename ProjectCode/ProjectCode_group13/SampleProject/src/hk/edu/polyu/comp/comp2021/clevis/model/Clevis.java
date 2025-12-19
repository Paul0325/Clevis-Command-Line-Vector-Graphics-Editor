package hk.edu.polyu.comp.comp2021.clevis.model;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 This is the main model class. It holds all the shapes, manages the command history,
 and contains the core logic for processing user commands.
 */

public class Clevis {


    // Constants

    /**
     * Minimum distance for a point to be considered "covering" a shape's outline. [REQ11]
     */
    public static final double COVERAGE_DISTANCE = 0.05;

    // Minimum number of shapes required to form a group. [REQ6]

    private static final int MIN_GROUP_SIZE = 2;

    // Expected argument count for rectangle command (n, x, y, w, h).
    private static final int RECTANGLE_ARGS_LEN = 5;

    // Expected argument count for line command (n, x1, y1, x2, y2).
    private static final int LINE_ARGS_LEN  =  5 ;

    // Expected argument count for circle command (n, x, y, r).
    private static final int CIRCLE_ARGS_LEN = 4;

    // Expected argument count for square command (n, x, y, l).
    private static final int SQUARE_ARGS_LEN  = 4 ;

    //Expected argument count for delete command (command, n).
    private static final int DELETE_ARGS_LEN =  2;

    //Expected argument count for boundingbox command (command, n).
    private static final int BOUNDINGBOX_ARGS_LEN = 2;

    // Expected argument count for move command (command, n, dx, dy).
    private static final int MOVE_ARGS_LEN  =  4;

    // Expected argument count for shapeAt command (command, x, y).
    private static final int SHAPEAT_ARGS_LEN = 3;

    // Expected argument count for intersect command (command, n1, n2).
    private static final int INTERSECT_ARGS_LEN = 3;

    // Expected argument count for list command (command, n).
    private static final int LIST_ARGS_LEN = 2;

    // Expected argument count for listAll command (command).
    private static final int LISTALL_ARGS_LEN =  1;

    // Expected argument count for quit command (command).
    private static final int QUIT_ARGS_LEN  = 1;

    // Expected argument count for ungroup command (command, n).
    private static final int UNGROUP_ARGS_LEN =  2;

    //Expected argument count for undo command (command).
    private static final int UNDO_ARGS_LEN  = 1 ;

    // Expected argument count for redo command (command).
    private static final int REDO_ARGS_LEN = 1;

    // Minimum required arguments for group (command, g_name, n1, n2).
    private static final int MIN_GROUP_ARGS = 4;





    // Fields------------------------------------------------------------


    //Map storing all shapes, keyed by their unique name.
    private final Map<String, Shape> shapes;

    // Manages the undo/redo stacks. [BON2]
    private final CommandHistory commandHistory;

    // Logger for recording commands. [REQ1]
    private final Logger logger;

    //Counter to maintain the Z-order of shapes.
    private int nextZIndex = 0;

    /**
     * this is the Constructor for Clevis.
     *
     * start with Initializes the shape map, command history, and logger.
     * @param logger The logger instance for recording commands.
     */
    public Clevis(Logger logger) {
        this.shapes =  new HashMap<>();
        this.commandHistory = new CommandHistory();
        this.logger  = logger;
        this.nextZIndex = 0;
    }

    /**
     * Gets a list of all top-level shapes (not part of a group),
     * sorted by their Z-index in ascending order (for drawing).
     * @return A sorted list of top-level shapes.
     */
    public List<Shape> getTopLevelShapes() {
        return getShapes().values().stream()
                .filter(Shape::isTopLevel)
                .sorted((s1, s2) -> Integer.compare(s1.getZIndex(), s2.getZIndex()))
                .collect(Collectors.toList());
    }


    /**
     *  /Closes the logger resources. Should be called on application shutdown.
     */

    public void closeLogger() {
        if (logger != null) {
            logger.close() ;
        }
    }

    /**
     * The main command processing method.
     * It parses the command string and delegates to the appropriate method.
     * @param commandString The raw command string from the user.
     * @return A string result or error message.
     */
    public String processCommand(String commandString) {
        if (commandString == null || commandString.trim().isEmpty()) {
            return "Error: Command cannot be empty.";
        }

        // Log the raw command first [REQ1]
        logger.logCommand(commandString);
        String[] parts = commandString.trim().split("\\s+");
        String command = parts[0];
        Command cmd = null;
        String result;

        try {
            switch (command) {
                case "rectangle":
                    if (parts.length != RECTANGLE_ARGS_LEN +  1) { // +1 for command name
                        return "Error: Invalid command format. Usage: rectangle n x y w h";
                    }
                    cmd = new CreateRectangleCommand(parts[1], parts[2], parts[3], parts[4], parts[5]);
                    break;

                case "line":
                    if (parts.length !=  LINE_ARGS_LEN + 1) {
                        return "Error: Invalid command format. Usage: line n x1 y1 x2 y2";
                    }
                    cmd = new CreateLineCommand(parts[1], parts[2], parts[3], parts[4], parts[5]);
                    break;

                case "circle":
                    if (parts.length !=  CIRCLE_ARGS_LEN + 1) {
                        return "Error: Invalid command format. Usage: circle n x y r";
                    }
                    cmd = new CreateCircleCommand(parts[1], parts[2], parts[3], parts[4]);
                    break;

                case "square":
                    if (parts.length !=  SQUARE_ARGS_LEN + 1) {
                        return "Error: Invalid command format. Usage: square n x y l";
                    }
                    cmd = new CreateSquareCommand(parts[1], parts[2], parts[3], parts[4]);
                    break;

                case "group":
                    if (parts.length < MIN_GROUP_ARGS) {
                        return "Error: A group must contain at least 2 shapes. Usage: group n n1 n2 ...";
                    }
                    String[] shapeNames = Arrays.copyOfRange(parts, 2, parts.length);
                    cmd = new GroupCommand(parts[1], shapeNames);
                    break;

                case "ungroup":
                    if (parts.length != UNGROUP_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: ungroup n";
                    }
                    cmd = new UngroupCommand(parts[1]);
                    break;

                case "delete":
                    if (parts.length != DELETE_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: delete n";
                    }
                    cmd = new DeleteCommand(parts[1]);
                    break;

                case "move":
                    if (parts.length !=  MOVE_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: move n dx dy";
                    }
                    cmd = new MoveCommand(parts[1], parts[2], parts[3]);
                    break;

                case "boundingbox":
                    if (parts.length != BOUNDINGBOX_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: boundingbox n";
                    }
                    return handleBoundingBox(parts[1]); // Not undoable

                case "shapeAt":
                    if (parts.length != SHAPEAT_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: shapeAt x y";
                    }
                    return handleShapeAt(parts[1], parts[2]);  // Not undoable

                case "intersect":
                    if (parts.length != INTERSECT_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: intersect n1 n2";
                    }
                    return handleIntersect(parts[1], parts[2]);  // Not undoable

                case "list":
                    if (parts.length !=  LIST_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: list n";
                    }
                    return handleList(parts[1]);  // Not undoable

                case "listAll":
                    if (parts.length != LISTALL_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: listAll";
                    }
                    return handleListAll(); // Not undoable

                case "undo":
                    if (parts.length != UNDO_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: undo";
                    }
                    return handleUndo(); // Special case

                case "redo":
                    if (parts.length !=  REDO_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: redo";
                    }
                    return handleRedo(); // Special case

                case "quit":
                    if (parts.length != QUIT_ARGS_LEN) {
                        return "Error: Invalid command format. Usage: quit";
                    }
                    return "Application is quitting."; // Not undoable

                default:
                    return "Error: Unknown command '" + command + "'." ;
            }

            // Execute the command if it's an undoable one
            if (cmd != null) {
                cmd.execute(this);
                commandHistory.push(cmd);
                result =  cmd.toString(); //  Get success message from command
            } else {
                result = "Error: Unhandled command." ; // Should not happen
            }
            return result;

        } catch (NumberFormatException e) {
            return  "Error: Invalid number format. Please enter valid numbers.";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return "Error: " + e.getMessage();
        }
    }



    // ------part of Command Handler Methods---------------------

    /**
     * Handles the 'boundingbox' command. [REQ9]
     * @param name The name of the shape.
     * @return A string with the bounding box info or an error.
     */
    private String handleBoundingBox(String name) {
        Shape s = getShapes().get(name);
        if (s ==  null) {
            throw new IllegalArgumentException("Shape '" + name  + "' not found !");
        }
        return s.getBoundingBox().toString();
    }

    /**
     * Handles the 'shapeAt' command. [REQ11]
     * @param xStr The x-coordinate as a string.
     * @param yStr The y-coordinate as a string.
     * @return The name of the topmost shape covering the point, or an error.
     * @throws NumberFormatException if coordinates are not valid numbers.
     */
    private String handleShapeAt(String xStr, String yStr) {
        double x = Double.parseDouble(xStr);
        double y = Double.parseDouble(yStr);

        // Get all top-level shapes, sorted by Z-index descending (topmost first)
        List<Shape> topShapes = getShapes().values()
                .stream()
                .filter(Shape::isTopLevel)
                .sorted((s1, s2) -> Integer.compare(s2.getZIndex(), s1.getZIndex()))
                .collect(Collectors.toList());

        for (Shape s : topShapes) {
            if (s.coversPoint(x, y)) {
                return s.getName();
            }
        }
        return  "(No shape found)";
    }

    /**
     * Handles the 'intersect' command. [REQ12]
     * @param name1 Name of the first shape.
     * @param name2 Name of the second shape.
     * @return A string stating whether the shapes intersect, or an error.
     */

    private String handleIntersect(String name1, String name2) {
        Shape s1 = getShapes().get(name1);
        Shape s2 = getShapes().get(name2);
        if (s1 ==  null) {
            throw new IllegalArgumentException("Shape '" + name1 + "' not found:(");
        }
        if (s2 ==  null) {
            throw new IllegalArgumentException("Shape '" +  name2 + "' not found:(");
        }

        if (s1.intersects(s2)) {
            return "Shapes '" + name1  + "' and '" + name2 + "' intersect.";
        } else {
            return "Shapes '" + name1 + "' and '" + name2  + "' do NOT intersect.";
        }
    }

    /**
     * Handles the 'list' command. [REQ13]
     * @param name The name of the shape.
     * @return A string with the shape's info, or an error.
     */
    private String handleList(String name) {
        Shape s =  getShapes().get(name);
        if (s  == null) {
            throw new IllegalArgumentException("Shape '"  + name +  "' not found!!!");
        }
        return s.listInfo();
    }

    /**
     * Handles the 'listAll' command. [REQ14]
     * @return A string listing all shapes, or a message if none.
     */
    private String handleListAll() {
        if (getShapes().isEmpty()) {
            return "(No shapes to list)";
        }

        // Get all top-level shapes, sorted by Z-index descending
        List<Shape> topShapes = getShapes().values()
                .stream()
                .filter(Shape::isTopLevel)
                .sorted((s1, s2) -> Integer.compare(s2.getZIndex(), s1.getZIndex()))
                .collect(Collectors.toList());

        if (topShapes.isEmpty()) {
            return "(No shapes to list)";
        }

        StringBuilder sb = new StringBuilder();
        for (Shape s :  topShapes) {
            sb.append(s.listInfoWithIndent(0));
            sb.append("\n");
        }
        return sb.toString().trim();

    }

    /**
     * Handles the 'undo' command. [BON2]
     * @return  status message.
     */
    private String handleUndo() {
        Command cmd = commandHistory.popUndo() ;
        if (cmd == null) {
            return "Error: Nothing to undo:(";

        }
        cmd.undo(this);
        return "Undo successful.";
    }

    /**
     * Handles the 'redo' command. [BON2]
     * @return status message.
     */

    private String handleRedo() {
        Command cmd = commandHistory.popRedo() ;
        if (cmd == null) {
            return "Error: Nothing to redo:(";

        }
        cmd.execute(this);
        return "Redo successful.";
    }

    /**
     * @return shapes
     */
    public Map<String, Shape> getShapes() {
        return shapes;
    }

    /**
     * Allocates a new highest Z-index and returns it.
     * Only call this when a shape actually becomes visible (top-level) for the first time.
     */
    private int allocateNewZIndex() {
        return nextZIndex++;
    }


    // Private Static Inner Classes for Commands [BON2]
    // These replace anonymous classes to conform to inspection rules.

    /**
     * Command to create a Rectangle. [REQ2]
     */
    private static class CreateRectangleCommand implements Command {
        //The name of the shape.
        private final String name;

        // The x-coordinate
        private final double x;
        // The y-coordinate
        private final double y;

        // The width
        private final double w;
        // The height
        private final double h;



        /**
         * Constructor for CreateRectangleCommand.
         * @param n The name.
         * @param x The x-coordinate string.
         * @param y The y-coordinate string.
         * @param w The width string.
         * @param h The height string.
         */

        CreateRectangleCommand(String n, String x, String y, String w, String h) {
            this.name  = n;
            this.x  = Double.parseDouble(x);
            this.y = Double.parseDouble(y);
            this.w = Double.parseDouble(w);
            this.h = Double.parseDouble(h);
            if (this.w <= 0) {
                throw new IllegalArgumentException ("Width must be positive!!");
            }
            if (this.h <= 0) {
                throw new IllegalArgumentException ("Height must be positive!");
            }
        }

        @Override
        public void execute(Clevis clevis) {
            if (clevis.getShapes().containsKey(name)) {
                throw new IllegalArgumentException("Shape name '" +  name + "' already exists.");
            }
            Rectangle r = new Rectangle(name, clevis.allocateNewZIndex(), x, y, w, h);
            clevis.getShapes().put( name, r);
        }

        @Override
        public void undo(Clevis clevis) {
            clevis.getShapes().remove(name) ;
            // Note: zCounter is not decremented, which is standard for Z-indices
        }

        @Override
        public String toString() {
            return "Rectangle '" + name + "' created." ;
        }
    }


    //Command to create a Line. [REQ3]

    private static class CreateLineCommand implements Command {
        // The name of the shape.

        private final String name;
        // The x1-coordinate.
        private final double x1 ;
        // The y1-coordinate.
        private final double y1 ;


        // The x2-coordinate.
        private final double x2;
        // The y2-coordinate.
        private final double y2;

        /**
         * Constructor for CreateLineCommand.
         * @param n  The name.
         * @param x1 The x1-coordinate string.
         * @param y1 The y1-coordinate string.
         * @param x2 The x2-coordinate string.
         * @param y2 The y2-coordinate string.
         */

        CreateLineCommand(String n, String x1, String y1, String x2, String y2) {
            this.name = n;
            this.x1  = Double.parseDouble(x1);
            this.y1 = Double.parseDouble(y1);
            this.x2  = Double.parseDouble(x2);
            this.y2 = Double.parseDouble(y2);
        }

        @Override
        public void execute(Clevis clevis) {
            if (clevis.getShapes().containsKey(name)) {
                throw new IllegalArgumentException("Shape name '" + name + "' already exists.!!");
            }
            Line line =  new Line(name, clevis.allocateNewZIndex(), x1, y1, x2, y2);
            clevis.getShapes().put(name, line);
        }

        @Override
        public void undo(Clevis clevis) {
            clevis.getShapes().remove(name);
        }

        @Override
        public String toString() {
            return "Line '" + name + "' created.";
        }
    }


    //Command to create a Circle. [REQ4]

    private static class CreateCircleCommand implements Command {
        // The name of the shape
        private final String name;

        // The x-coordinate of the center
        private final double x;
        // The y-coordinate of the center.
        private final double y;

        // The radius
        private final double r;

        /**
         * Constructor for CreateCircleCommand.
         * @param n The name.
         * @param x The x-coordinate string.
         * @param y The y-coordinate string.
         * @param r The radius string.
         */
        CreateCircleCommand(String n, String x, String y, String r) {
            this.name = n;
            this.x  = Double.parseDouble(x);
            this.y = Double.parseDouble(y);
            this.r = Double.parseDouble(r);
            if (this.r <= 0) {
                throw new IllegalArgumentException("Radius must be positive.");
            }
        }

        @Override
        public void execute(Clevis clevis) {
            if (clevis.getShapes().containsKey(name)) {
                throw new IllegalArgumentException("Shape name '" + name + "' already exists.!!");
            }
            Circle c  = new Circle(name, clevis.allocateNewZIndex(), x, y, r);
            clevis.getShapes().put(name, c);
        }

        @Override
        public void undo(Clevis clevis) {
            clevis.getShapes().remove(name);
        }

        @Override
        public String toString() {
            return "Circle '"  + name + "' created.";
        }
    }


    //Command to create a Square. [REQ5]
    private static class CreateSquareCommand implements Command {
        //The name of the shape

        private final String name;
        // The x-coordinate
        private final double x;
        // The y-coordinate
        private final double y;

        // The side length
        private final double l;

        /**
         * Constructor for CreateSquareCommand.
         * @param n The name.
         * @param x The x-coordinate string.
         * @param y The y-coordinate string.
         * @param l The side length string.
         */

        CreateSquareCommand(String n, String x, String y, String l) {
            this.name = n;
            this.x = Double.parseDouble(x);
            this.y = Double.parseDouble(y);
            this.l = Double.parseDouble(l);
            if (this.l <=  0) {
                throw new IllegalArgumentException("Side length must be positive.");
            }
        }

        @Override
        public void execute(Clevis clevis) {
            if (clevis.getShapes().containsKey(name)) {
                throw new IllegalArgumentException("Shape name '"  + name + "' already exists.!!");
            }
            Square s = new Square(name, clevis.allocateNewZIndex(), x, y, l);
            clevis.getShapes().put(name, s) ;
        }

        @Override
        public void undo(Clevis clevis) {
            clevis.getShapes().remove(name);
        }

        @Override
        public String toString() {
            return "Square '" + name + "' created.";
        }
    }


    //Command to group shapes. [REQ6]
    private static class GroupCommand implements Command {
        // The name of the new group.
        private final String groupName;
        // The names of the members.
        private final String[] memberNames;

        /**
         * Constructor for GroupCommand.
         * @param groupName   The name for the new group.
         * @param memberNames An array of names for the member shapes.
         */
        GroupCommand(String groupName, String... memberNames) {
            this.groupName = groupName;
            this.memberNames = memberNames;
        }

        @Override
        public void execute(Clevis clevis) {
            if (clevis.getShapes().containsKey(groupName)) {
                throw new IllegalArgumentException("Shape name '" + groupName + "' already exists.");
            }

            List<Shape> members = new ArrayList<>();
            for (String name : memberNames) {
                Shape s = clevis.getShapes().get(name);
                if (s == null || !s.isTopLevel()) {
                    throw new IllegalArgumentException("Shape '" + name + "' not found or not top-level.");
                }
                members.add(s);
            }

            // Group gets a new highest Z-index
            Group g = new Group(groupName, clevis.allocateNewZIndex(), members);
            clevis.getShapes().put(groupName, g);
            for (Shape m : members) {
                m.setTopLevel(false);
            }
        }

        @Override
        public void undo (Clevis clevis) {
            Group g = (Group) clevis.getShapes().remove(groupName);
            if (g != null) {
                for (Shape m : g.getMembers()) {
                    m.setTopLevel(true);
                }
            }
        }

        @Override
        public String toString() {
            return "Group '" + groupName + "' created.";
        }
    }


    //Command to ungroup a group. [REQ7]
    private static class UngroupCommand implements Command {
        // The name of the group to ungroup.
        private final String groupName;

        // Backup of the group for redo.
        private Group backupGroup; // To restore on redo

        /**
         * Constructor for UngroupCommand.
         *
         * @param groupName The name of the group.
         */
        UngroupCommand(String groupName) {
            this.groupName = groupName;
        }

        @Override
        public void execute(Clevis clevis) {
            Shape s = clevis.getShapes().get(groupName);
            if (s == null) {
                throw new IllegalArgumentException("Shape '" + groupName +  "' is not found.!!!");
            }
            if (!(s instanceof Group)) {
                throw new IllegalArgumentException("'" +  groupName + "' is not a group.!!");
            }
            Group group = (Group) s;
            this.backupGroup = group;  // keep reference for redo

            clevis.getShapes().remove(groupName);

            for (Shape m : group.getMembers()) {
                m.setTopLevel(true);
                // DO NOT assign new Z-index! Keep the original one from when it was created
                // This preserves drawing order correctly
            }
        }

        @Override
        public void undo(Clevis clevis) {
            if (backupGroup != null) {
                clevis.getShapes().put(groupName, backupGroup);
                for (Shape m : backupGroup.getMembers()) {
                    m.setTopLevel(false);
                }
                // No need to touch nextZIndex – we didn't consume one on ungroup
            }
        }

        @Override
        public String toString() {
            return "Group '"  + groupName  + "' ungrouped.";
        }
    }


    //Command to delete a shape. [REQ8]
    private static class DeleteCommand implements Command {
        // The name of the shape to delete.

        private final String name;
        // Backup for undo.
        private Shape deletedShape;

        /**
         * Constructor for DeleteCommand.
         *
         * @param name The name of the shape.
         */
        DeleteCommand(String name) {
            this.name = name;
        }

        @Override
        public void execute(Clevis clevis) {
            deletedShape  = clevis.getShapes().get(name);
            if (deletedShape == null) {
                throw new IllegalArgumentException("Shape '"  + name + "' not found.");
            }
            // Delete this shape and all its children (if it's a group)
            deleteRecursive(clevis, deletedShape);
        }

        /**
         * Helper to recursively delete group members from the main map.
         *
         * @param clevis The Clevis model.
         * @param shape  The shape to delete.
         */
        private void deleteRecursive(Clevis clevis, Shape shape) {
            clevis.getShapes().remove(shape.getName());
            if (shape instanceof Group) {
                for  (Shape member : ((Group) shape).getMembers()) {
                    deleteRecursive(clevis, member);
                }
            }
        }

        @Override
        public void undo(Clevis clevis) {
            if (deletedShape != null) {
                // Restore this shape and all its children
                restoreRecursive(clevis, deletedShape);
            }
        }

        /**
         * Helper to recursively restore group members to the main map.
         *
         * @param clevis The Clevis model.
         * @param shape  The shape to restore.
         */
        private void restoreRecursive(Clevis clevis, Shape shape) {
            clevis.getShapes().put(shape.getName(), shape);
            if (shape instanceof  Group) {
                for (Shape member : ((Group) shape).getMembers()) {
                    restoreRecursive(clevis, member);
                }
            }
        }

        @Override
        public String toString() {
            return "Shape '" + name + "' deleted.";
        }
    }


    //Command to move a shape. [REQ10]
    private static class MoveCommand implements Command {
        //The name of the shape to move.
        private final String name;

        // The change in x.
        private final double dx;

        // The change in y.
        private final double dy;



        /**
         * Constructor for MoveCommand.
         *
         * @param name The name of the shape.
         * @param dx   The dx string.
         * @param dy   The dy string.
         */
        MoveCommand(String name, String dx, String dy) {
            this.name  = name;
            this.dx = Double.parseDouble(dx);
            this.dy = Double.parseDouble(dy);
        }

        @Override
        public void execute(Clevis clevis) {
            Shape s = clevis.getShapes().get(name);
            if (s ==  null) {
                throw new IllegalArgumentException("Shape '" + name + "' not found!");
            }
            s.move(dx, dy);
        }

        @Override
        public void undo(Clevis clevis) {
            Shape s = clevis.getShapes().get(name);
            if (s !=  null) {
                s.move(-dx, -dy); // Move back
            }
        }




        @Override
        public String toString() {
            return "Shape '"  + name + "' moved.";
        }
    }
}