package hk.edu.polyu.comp.comp2021.clevis.model;
import java.util.Stack;




/**
 *
 * //Manages the undo and redo stacks for the application (Model). [BON2]
 *  //It stores executable Command objects
 */
public class CommandHistory {

    //Stack for storing commands that can be undone.
    private final Stack<Command> undoStack ;

    //Stack for storing commands that have been undone and can be redone.

    private final Stack<Command> redoStack;


     //Constructor for CommandHistory.It initializes the empty undo and redo stacks.

    /**
     *  Constructor for CommandHistory.It initializes the empty undo and redo stacks.
     */
    public CommandHistory() {
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
    }

    /**
     * Pushes a new command onto the undo stack.
     * This action clears the redo stack.
     * @param cmd The command that was just executed.
     */

    // A new action clears the redo history
    public void push(Command cmd) {
        undoStack.push(cmd);
        redoStack.clear();
    }

    /**
     * Pops a command from the undo stack and moves it to the redo stack.
     * @return The command to be undone, or null if the undo stack is empty.
     */
    public Command popUndo() {
        if (undoStack.isEmpty() ) {
            return null;
        }
        Command cmd = undoStack.pop();
        redoStack.push(cmd);
        return cmd;
    }

    /**
     * Pops a command from the redo stack and moves it back to the undo stack.
     * @return The command to be redone, or null if the redo stack is empty.
     */
    public Command popRedo() {
        if (redoStack.isEmpty())  {
            return null;
        }
        Command cmd = redoStack.pop();
        undoStack.push(cmd) ;
        return cmd ;
    }
}

