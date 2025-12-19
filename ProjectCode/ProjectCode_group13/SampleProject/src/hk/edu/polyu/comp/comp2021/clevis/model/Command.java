package hk.edu.polyu.comp.comp2021.clevis.model;

/**
 An abstract base class for all undoable commands (Model). [BON2]
  This replaces the Command interface to comply with project constraints.
 Each concrete command knows how to execute and undo itself.
 */
public interface Command {

    /**
     * Executes the command.
     * This method should perform the action and change the model state.
     *
     *
     * @param clevis The main Clevis model instance.
     * @throws IllegalArgumentException If the command is invalid (e.g., shape not found).
     * @throws IllegalStateException    If the command cannot be executed in the current state.
     */
    void execute(Clevis clevis);

    /**
     * Undoes the command.
     * This method should revert the model state to what it was before execute() was called.
     *
     *
     * @param clevis The main Clevis model instance.
     */
    void undo(Clevis clevis);

    /**
     * Provides a success message for the command.
     *
     *
     * @return A string describing the successful operation.
     */
    @Override
    String  toString();
}

