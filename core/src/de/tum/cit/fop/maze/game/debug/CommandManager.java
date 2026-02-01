package de.tum.cit.fop.maze.game.debug;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import de.tum.cit.fop.maze.entities.Player;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.screens.GameScreen;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class CommandManager {
    private final Map<String, ConsoleCommand> commands;
    private de.tum.cit.fop.maze.game.DebugConsole console;

    public CommandManager(de.tum.cit.fop.maze.game.DebugConsole console) {
        this.console = console;
        commands = new HashMap<>();
        registerAllCommands();
    }

    public void handleCommand(MazeRunnerGame game, String input) {
        if (input == null || input.trim().isEmpty())
            return;

        String[] parts = input.trim().split("\\s+");
        String commandName = parts[0];
        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, args.length);

        ConsoleCommand cmd = commands.get(commandName);
        if (cmd != null) {
            try {
                cmd.execute(game, args);
            } catch (Exception e) {
                output("Error: " + e.getMessage());
            }
        } else {
            // Fallback to GameScreen commands
            boolean handled = false;
            if (game.getScreen() instanceof GameScreen) {
                handled = ((GameScreen) game.getScreen()).handleConsoleCommand(input);
            }
            
            if (!handled) {
                output("Unknown command: " + commandName + ". Type 'help' for a list of commands.");
            }
        }
    }

    /**
     * Output text to the console display.
     */
    public void output(String text) {
        if (console != null) {
            console.appendOutput(text);
        } else {
            Gdx.app.log("Console", text);
        }
    }

    private void register(String name, ConsoleCommand command) {
        commands.put(name, command);
    }

    private void registerAllCommands() {
        // --- Player Commands ---
        register("player.set.stress", new IntPlayerCommand((p, val) -> p.setStress(val)));
        register("player.modify.stress", new IntPlayerCommand((p, val) -> p.setStress(p.getStress() + val)));
        register("player.set.health", new IntPlayerCommand((p, val) -> p.setHealth(val)));
        register("player.modify.health", new IntPlayerCommand((p, val) -> p.setHealth((100 - p.getStress()) + val)));
        register("player.set.stamina", new IntPlayerCommand((p, val) -> p.setCurrentStamina(val)));
        register("player.state.kill", new VoidPlayerCommand(Player::kill));

        // --- Inventory Commands ---
        register("inventory.add.key", new IntPlayerCommand((p, val) -> {
            for (int i = 0; i < val; i++)
                p.collectKey();
        }));
        // Remove key not directly supported by Player yet, but we can simulate logic or
        // add method.
        // For now, let's assume removing key means setting hasKey to false if val > 0
        register("inventory.remove.key", new IntPlayerCommand((p, val) -> {
            if (val > 0)
                p.setHasKey(false);
        }));

        // --- Score Commands ---
        register("score.set.value", new CommandWithGameScreen((screen, args, game) -> {
            if (args.length < 1)
                return;
            try {
                int val = Integer.parseInt(args[0]);
                game.getScoreManager().setScore(val, screen.getHUD().getElapsedTime());
            } catch (NumberFormatException ignored) {
            }
        }));

        register("score.add.value", new CommandWithGameScreen((screen, args, game) -> {
            if (args.length < 1)
                return;
            try {
                int val = Integer.parseInt(args[0]);
                game.getScoreManager().addScore(val);
            } catch (NumberFormatException ignored) {
            }
        }));

        // --- Time Commands ---
        register("time.set.elapsed", new CommandWithGameScreen((screen, args, game) -> {
            if (args.length < 1)
                return;
            try {
                float val = Float.parseFloat(args[0]);
                screen.getHUD().setElapsedTime(val);
            } catch (NumberFormatException ignored) {
            }
        }));

        register("time.reset.elapsed", new CommandWithGameScreen((screen, args, game) -> {
            screen.getHUD().setElapsedTime(0f);
        }));

        // --- Game Flow Commands ---
        register("game.state.win", (game, args) -> {
            float time = 0;
            String map = "maps/level-1.properties";
            if (game.getScreen() instanceof GameScreen) {
                GameScreen gs = (GameScreen) game.getScreen();
                time = gs.getHUD().getElapsedTime();
                map = gs.getMapPath();
            }
            game.showVictory(map, game.getScoreManager().calculateFinalScore(time), time);
        });

        register("game.state.lose", (game, args) -> {
            String map = "maps/level-1.properties";
            if (game.getScreen() instanceof GameScreen) {
                map = ((GameScreen) game.getScreen()).getMapPath();
            }
            game.showGameOver(map);
        });

        register("game.level.reload", (game, args) -> {
            if (game.getScreen() instanceof GameScreen) {
                String map = ((GameScreen) game.getScreen()).getMapPath();
                game.goToGame(map);
            }
        });

        register("game.state.pause", (game, args) -> game.goToPauseMenu());
        register("game.state.resume", (game, args) -> game.resumeGame());

        // --- Fog Commands ---
        register("game.fog.toggle", new CommandWithGameScreen((screen, args, game) -> {
            boolean newState = !screen.isFogEnabled();
            screen.setFogEnabled(newState);
            Gdx.app.log("Console", "Fog enabled: " + newState);
        }));

        register("game.fog.set", new CommandWithGameScreen((screen, args, game) -> {
            if (args.length < 1)
                return;
            String arg = args[0].toLowerCase();
            if (arg.equals("true") || arg.equals("false") || arg.equals("on") || arg.equals("off")) {
                boolean val = Boolean.parseBoolean(arg) || arg.equals("on");
                screen.setFogEnabled(val);
                Gdx.app.log("Console", "Fog enabled: " + val);
            } else {
                try {
                    float radius = Float.parseFloat(arg);
                    screen.setFogRadius(radius);
                    if (!screen.isFogEnabled()) {
                        screen.setFogEnabled(true);
                        Gdx.app.log("Console", "Fog enabled automatically.");
                    }
                    Gdx.app.log("Console", "Fog radius set to: " + radius);
                } catch (NumberFormatException e) {
                    Gdx.app.log("Console", "Invalid argument. Use true/false/on/off or a number.");
                }
            }
        }));

        // --- World Commands (Partial Implementation) ---
        // world.enemies.spawn -> Requires logic to add enemy to map data in GameScreen
        // world.enemies.remove.all -> Requires accessing mapData in GameScreen
        register("world.enemies.remove.all", new CommandWithGameScreen((screen, args, game) -> {
            screen.removeAllEnemies();
            Gdx.app.log("Console", "All enemies removed.");
        }));

        register("world.enemies.count", new CommandWithGameScreen((screen, args, game) -> {
            Gdx.app.log("Console", "Enemies count: " + screen.getEnemyCount());
        }));

        register("world.enemies.spawn", new CommandWithGameScreen((screen, args, game) -> {
            // Spawn near player
            if (screen.getPlayer() != null) {
                float x = screen.getPlayer().getPosition().x + 32;
                float y = screen.getPlayer().getPosition().y;
                // Note: We need to add it to the mapData.enemies list.
                // We don't have direct access to mapData from here unless we expose it or add a
                // spawnEnemy method to GameScreen.
                // For now, logging.
                Gdx.app.log("Console", "Spawn enemy command received. (Implementation pending GameScreen support)");
            }
        }));

        // --- Help Command ---
        register("help", (game, args) -> {
            output("=== Debug Console Help ===");
            output("Commands are case-sensitive.");
            output("");
            output("General: help, clear");
            output("Game: endless [seed] [diff], level <id/path>, finish (spawn exit)");
            output("Player: god (toggle), kill (suicide), give all (items)");
            output("");
            output("Debug Commands (Advanced):");
            output("Player: player.set.stress <val>, player.state.kill");
            output("Score: score.set.value <val>");
            output("Time: time.set.elapsed <sec>");
            output("Visuals: game.fog.toggle");
            output("World: world.enemies.remove.all");
            output("");
        });

        // --- Clear Command ---
        register("clear", (game, args) -> {
            if (console != null) {
                console.clearOutput();
            }
        });
    }

    // --- Helper Classes to Avoid Repetition ---

    private abstract static class BaseGameScreenCommand implements ConsoleCommand {
        @Override
        public void execute(MazeRunnerGame game, String[] args) {
            Screen screen = game.getScreen();
            if (screen instanceof GameScreen) {
                execute((GameScreen) screen, args, game);
            } else {
                Gdx.app.log("Console", "Command requires GameScreen active.");
            }
        }

        protected abstract void execute(GameScreen screen, String[] args, MazeRunnerGame game);
    }

    // Simplifies registration for simple GameScreen actions
    private static class CommandWithGameScreen extends BaseGameScreenCommand {
        private final GameScreenConsumer consumer;

        public CommandWithGameScreen(GameScreenConsumer consumer) {
            this.consumer = consumer;
        }

        @Override
        protected void execute(GameScreen screen, String[] args, MazeRunnerGame game) {
            consumer.accept(screen, args, game);
        }
    }

    @FunctionalInterface
    interface GameScreenConsumer {
        void accept(GameScreen screen, String[] args, MazeRunnerGame game);
    }

    private static class IntPlayerCommand extends BaseGameScreenCommand {
        private final BiConsumer<Player, Integer> action;

        public IntPlayerCommand(BiConsumer<Player, Integer> action) {
            this.action = action;
        }

        @Override
        protected void execute(GameScreen screen, String[] args, MazeRunnerGame game) {
            if (args.length < 1) {
                Gdx.app.log("Console", "Missing integer argument.");
                return;
            }
            try {
                int value = Integer.parseInt(args[0]);
                if (screen.getPlayer() != null) {
                    action.accept(screen.getPlayer(), value);
                }
            } catch (NumberFormatException e) {
                Gdx.app.log("Console", "Invalid integer argument.");
            }
        }
    }

    private static class VoidPlayerCommand extends BaseGameScreenCommand {
        private final Consumer<Player> action;

        public VoidPlayerCommand(Consumer<Player> action) {
            this.action = action;
        }

        @Override
        protected void execute(GameScreen screen, String[] args, MazeRunnerGame game) {
            if (screen.getPlayer() != null) {
                action.accept(screen.getPlayer());
            }
        }
    }
}
