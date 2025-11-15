import java.util.Arrays;
import java.util.Scanner;

public class ConnectFour {
	public static final int MAX_NUM_ROWS = 6;
	public static final int MAX_NUM_COLUMNS = 7;
	public static final char[] checkers = { 'r', 'b' };
	public static final int[] deltaX = { 0, 1, 1, 1 };
	public static final int[] deltaY = { 1, 1, 0, -1 };

	public static void main(String[] args) {
		Scanner keyboard = new Scanner(System.in);
		String prompt = "";
		String player = "";
		intro();
		playGame(keyboard, player, prompt);
	}

	// Prints the intro
	public static void intro() {
		System.out.println("This program allows two people to play the");
		System.out.println("game of Connect four. Each player takes turns");
		System.out.println("dropping a checker in one of the open columns");
		System.out.println("on the board. The columns are numbered 1 to 7.");
		System.out.println("The first player to get four checkers in a row");
		System.out.println("horizontally, vertically, or diagonally wins");
		System.out.println("the game. If no player gets fours in a row and");
		System.out.println("and all spots are taken the game is a draw.");
		System.out.println("Player one's checkers will appear as r's and");
		System.out.println("player two's checkers will appear as b's.");
		System.out.println("Open spaces on the board will appear as .'s.\n");
	}

	/*
	 * Gets a valid integer from the player. Prompts the player using the keyboard and 
	 * tests if the integer is valid. Uses the string for the player name to continue prompting
	 * them until they type in a valid integer. Also uses the character board to check if the 
	 * position on the board is full.
	 */
	public static int getInt(Scanner keyboard, String player, char[][] board) {
		int result = -1;
		boolean invalidColumn = true;
		// While the column is invalid, keep pressing for an integer.
		while (invalidColumn) {
			// If the user does not enter an integer, press for another answer.
			if (!keyboard.hasNextInt()) {
				String notAnInt = keyboard.nextLine();
				System.out.println("\n" + notAnInt + " is not an integer.");
				System.out.print(player + ", enter the column to drop your checker: ");
				// In case the user does enter an integer, check for validity
			} else {
				result = keyboard.nextInt();
				keyboard.nextLine();
				// If result is NOT greater than or equal to 1 and less than or equal to 7
				if (!(result >= 1 && result <= 7)) {
					System.out.println("\n" + result + " is not a valid column.");
					System.out.print(player + ", enter the column to drop your checker: ");
					// Else if the board is FULL at that column, prompt them again
				} else if (board[0][result - 1] != '.') {
					System.out.println("\n" + result + " is not a legal column. "
							+ "That column is full");
					System.out.print(player + ", enter the column to drop your checker: ");
					// Finally getting a valid integer, so change the boolean to false.
				} else {
					invalidColumn = false;
				}
			}
		}
		// Return the valid integer
		return result;
	}

	/*
	 * Plays the game of Connect Four. Updates the player string to the current player. Updates
	 * the prompt string to print out which player's turn it is. Uses the keyboard we created in
	 * main to grab the player's input. This method handles creating the checker board, printing
	 * the board, finding the winner of the game, finding a potential draw, and counting the 
	 * rounds.
	*/
	public static void playGame(Scanner keyboard, String player, String prompt) {
		String p1 = getPlayer1(keyboard);
		String p2 = getPlayer2(keyboard);
		char[][] board = buildBoard();
		int rounds = 0;
		boolean foundWinner = false, foundDraw = false;
		// While we have not foundWinner AND the board contains free space AND no draw
		while (!foundWinner && Arrays.deepToString(board).contains(".") && !foundDraw) {
			System.out.println("\n" + "Current Board");
			printBoard(board);
			// If the modulo of rounds is even, it's player 1's turn
			if (rounds % 2 == 0) {
				prompt = p1 + " it is your turn.\nYour pieces are the r's.\n" + p1
						+ ", enter the column to drop your checker: ";
				player = p1;
				// On the odd rounds, it's player 2's turn
			} else {
				prompt = p2 + " it is your turn.\nYour pieces are the b's.\n" + p2
						+ ", enter the column to drop your checker: ";
				player = p2;
			}
			System.out.print(prompt);
			// Check for the user's integer
			int column = getInt(keyboard, player, board);
			placeChecker(board, column, rounds);
			foundWinner = checkForWinner(board, rounds);
			foundDraw = findDraw(board, foundWinner);
			rounds++;
		}
		printWinner(foundWinner, rounds, p1, p2);
		System.out.println("\n" +"Final Board");
		printBoard(board);
	}

	// A method to get the first player's name using keyboard.
	public static String getPlayer1(Scanner keyboard) {
		System.out.print("Player 1 enter your name: ");
		String p1 = keyboard.nextLine();
		System.out.println();
		// Return player 1
		return p1;
	}

	// A method to get the second player's name using keyboard.
	public static String getPlayer2(Scanner keyboard) {
		System.out.print("Player 2 enter your name: ");
		String p2 = keyboard.nextLine();
		// Return player 2
		return p2;
	}

	// A method to build the checker board for Connect Four. Returns the completed board.
	public static char[][] buildBoard() {
		char[][] board = new char[MAX_NUM_ROWS][MAX_NUM_COLUMNS];
		// For the array length
		for (int r = 0; r < board.length; r++) {
			// For the column length
			for (int c = 0; c < board[0].length; c++) {
				// Fill board with periods
				board[r][c] = '.';
			}
		}
		// Return board
		return board;
	}

	// Prints out the current version of the board using the 2d character array.
	public static void printBoard(char[][] board) {
		System.out.println("1 2 3 4 5 6 7  column numbers");
		// Standard traversal, for the entire length
		for (int r = 0; r < board.length; r++) {
			// For the length at each column
			for (int c = 0; c < board[0].length; c++) {
				System.out.print(board[r][c] + " ");
			}
			System.out.println();
		}
		System.out.println();
	}

	/*
	 * A method to place one checker down on the board. Uses the 2D board array, the valid
	 * column, and the current number of rounds to determine how to place the checker. The 
	 * column passed into this method will always be valid.
	*/
	public static void placeChecker(char[][] board, int column, int rounds) {
		int[] freeSpace = new int[MAX_NUM_COLUMNS];
		Arrays.fill(freeSpace, MAX_NUM_ROWS - 1);
		column--;
		// Iterate 5 times and check where the board has free space.
		for (int r = MAX_NUM_ROWS - 1; r > 0; r--) {
			// If the board is not open, decrement free space at this column and check again.
			if (board[r][column] != '.') {
				freeSpace[column]--;
			}
		}
		// Player 1's turn
		if (rounds % 2 == 0) {
			board[freeSpace[column]][column] = checkers[0];
			// Update player 2.
		} else {
			board[freeSpace[column]][column] = checkers[1];
		}
	}
	
	/*
	 * Checks for a winner after each round. Uses the entire board and rounds to determine
	 * which checker to analyze. Returns a boolean that tells the program someone won.
	*/
	public static boolean checkForWinner(char[][] board, int rounds) {
		int fourInARow;
		char pChecker;
		boolean winner = false;
		// If rounds is even, use 'r'
		if (rounds % 2 == 0) {
			pChecker = checkers[0];
			// Else use 'b'
		} else {
			pChecker = checkers[1];
		}
		// Standard traversal array going through the entire board length
		for (int r = 0; r < board.length; r++) {
			// Goes through each column
			for (int c = 0; c < board[0].length; c++) {
				// If board at current row and current column is equal to player checker
				if (board[r][c] == pChecker) {
					// Update temporary values
					int currentRow = r;
					int currentCol = c;
					// For all four directions, check each one.
					for (int i = 0; i < deltaX.length; i++) {
						// Update four in a row each time we break out of the while loop.
						fourInARow = 1;
						// While the sum of the temp value and current direction is in bounds,
						// AND the sum is equal to the current player checker
						while (inBounds(currentRow + deltaX[i], currentCol + deltaY[i]) && 
								board[currentRow + deltaX[i]][currentCol + deltaY[i]] == pChecker) {
							// ADD the direction so check the next one after. Increment counter.
							currentRow += deltaX[i];
							currentCol += deltaY[i];
							fourInARow++;
							// If our counter finally equals 4, break out the loop.
							if (fourInARow == 4) {
								winner = true;
							}
						}
					}
				}
			}
		}
		// Returns false.
		return winner;
	}

	// Checks if the current row and current column are in bounds using the method call
	// in "CheckWinner." (Also mainly it's own method because I was running out of lines..)
	public static boolean inBounds(int row, int col) {
		return row >= 0 && row < MAX_NUM_ROWS && col >= 0 && col < MAX_NUM_COLUMNS;
	}
	
	// Finds a draw in the program if a win isn't found. Uses the checker board and found
	// winner boolean from the playGame method.
	public static boolean findDraw (char[][] board, boolean foundWinner) {
		return (!Arrays.deepToString(board).contains(".") && foundWinner == false);
	}
	
	// Finally prints who won the game using the player names, boolean for the winner, and
	// rounds as parameters.
	public static void printWinner(boolean foundWinner, int rounds, String p1, String p2) {
		// Incrementing the rounds so that it counts the last round.
		rounds++;
		// Player 1 wins!
		if (foundWinner && rounds % 2 == 0) {
			System.out.println("\n" + p1 + " wins!!");
			// Player 2 wins!
		} else if (foundWinner && rounds % 2 != 0) {
			System.out.println("\n" + p2 + " wins!!");
			// Draw!
		} else {
			System.out.println("\nThe game is a draw.");
		}
	}
}
