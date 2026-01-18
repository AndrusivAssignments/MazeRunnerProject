package de.tum.cit.fop.maze.game.debug;

import de.tum.cit.fop.maze.game.MazeRunnerGame;

/**
 * Interface for all console commands.
 */
public interface ConsoleCommand {
    /**
     * Executes the command.
     *
     * @param game The game instance.
     * @param args The arguments passed to the command (excluding the command name itself).
     */
    void execute(MazeRunnerGame game, String[] args);
}
