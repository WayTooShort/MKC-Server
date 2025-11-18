package de.sopra.application;

import de.sopra.Main;
import de.sopra.util.Vars;
import org.apache.commons.cli.*;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

/**
 * Entry point for launching and managing the game server with configurable settings.
 *
 * This class serves as the entry point for the Sopra server application, handling initialization
 * based on command-line inputs using Apache Commons CLI and controlling the server's lifecycle.
 * It starts and stops the MKCServer, manages configurations, and ensures clean shutdown processes
 */


public abstract class SopraServerApplication {

    final static Logger logger = LoggerFactory.getLogger(Main.class);

    /**
     * Starts the server with the specified arguments. If no arguments are provided,
     * default values are used. The server is started with the specified port, paths
     * to game and board configuration files. It starts the server, and waits for input. Typing "exit"
     * terminates the server.
     *
     * @param args the command-line arguments
     */
    public static void start(String[] args) {
        try {
            logger.info("Initiating startup...");

            int port = 1992;
            String pathToGameConfig = "/var/lib/app/config/game.json";
            String pathToBoardConfig = "/var/lib/app/config/board.json";
            String pathToGameData = Vars.GAME_DATA_DIR.VALUE;
            String badWordsUrl = null;

            Option portArg = Option.builder("p").longOpt("PORT")
                    .argName("port")
                    .hasArg(true)
                    .optionalArg(true)
                    .build();
            Option gameConfigArg = Option.builder("g").longOpt("GAME_CONFIG")
                    .argName("gameConfig")
                    .hasArg(true)
                    .optionalArg(true)
                    .build();
            Option boardConfigArg = Option.builder("b").longOpt("BOARD_CONFIG")
                    .argName("boardConfig")
                    .hasArg(true)
                    .optionalArg(true)
                    .build();
            Option badWordsArg = Option.builder("bw").longOpt("BAD_WORDS_URL")
                    .argName("badWordsUrl")
                    .hasArg(true)
                    .optionalArg(true)
                    .build();

            Options options = new Options();
            options.addOption(portArg);
            options.addOption(gameConfigArg);
            options.addOption(boardConfigArg);
            options.addOption(badWordsArg);

            CommandLineParser parser = new DefaultParser();
            CommandLine cmd = parser.parse(options, args);

            if(cmd.hasOption("PORT")) {
                port = Integer.parseInt(cmd.getOptionValue("PORT"));
                logger.info("Changed port to: {}", port);
            } else {
                logger.info("No port argument found. Using default: {}", port);
            }
            if(cmd.hasOption("GAME_CONFIG")) {
                pathToGameConfig = cmd.getOptionValue("GAME_CONFIG");
                logger.info("Changed game config file path to: {}", pathToGameConfig);
            }else {
                logger.info("No game config file path argument found. Using default: {}", pathToGameConfig);
            }
            if(cmd.hasOption("BOARD_CONFIG")) {
                pathToBoardConfig = cmd.getOptionValue("BOARD_CONFIG");
                logger.info("Changed board config file path to: {}", pathToBoardConfig);
            }else {
                logger.info("No board config file path argument found. Using default: {}", pathToBoardConfig);
            }
            if(cmd.hasOption("BAD_WORDS_URL")) {
                badWordsUrl = cmd.getOptionValue("BAD_WORDS_URL");
                logger.info("Changed bad words url to: {}", badWordsUrl);
            }else {
                logger.info("No bad words url argument found. Using default: {}", badWordsUrl);
            }


            MKCServer.start(port, pathToGameConfig, pathToBoardConfig, badWordsUrl);

            final BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
            String command = input.readLine();
            if(command != null) {
                while(command != null &&!command.equals("exit")) {

                    command = input.readLine();
                }
                input.close();
                logger.info("Initiating shutdown...");
                MKCServer.exit();
                logger.info("Deleting game data storage");
                FileUtils.deleteDirectory(new File(pathToGameData));
                logger.info("Shutdown successful!");
                System.exit(0);
            } else {
                logger.error("No CLI found. Exit with default command.");
            }

        } catch (ParseException e) {
            logger.error("Parsing failed.  Reason: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Fatal Server Error: " + e.getClass() + ": " + e.getCause() + ": " + e.getMessage());
        }
    }
}
