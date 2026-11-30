package com.adaptionsoft.games.uglytrivia;

import java.util.*;

import com.adaptionsoft.games.trivia.Output;
import com.adaptionsoft.games.trivia.ConsoleOutput;

public class Game {

	private static final int QUESTIONS_PER_CATEGORY = 50;
	private static final int COINS_TO_WIN = 6;
	private static final String[] CATEGORIES = {"Pop", "Science", "Sports", "Rock"};

    private final Output output;
	private final List<Player> players = new ArrayList<>();

	private Player current() {
		return players.get(currentPlayer);
	}

	private final Map<Category, LinkedList<String>> questions = new EnumMap<>(Category.class);
    
    int currentPlayer = 0;
    boolean isGettingOutOfPenaltyBox;
    
    public Game() {
        this(new ConsoleOutput());
    }

    public Game(Output output) {
        this.output = output;

		for (Category category : Category.values()) {
			LinkedList<String> list = new LinkedList<>();
			for (int i = 0; i < 50; i++) list.add(category + " Question " + i);
			questions.put(category, list);
		}
    }

	public boolean add(String playerName) {
		players.add(new Player(playerName));
	    output.write(playerName + " was added");
	    output.write("They are player number " + players.size());
		return true;
	}
	
	public int howManyPlayers() {
		return players.size();
	}

	public void roll(int roll) {
		output.write(current() + " is the current player");
		output.write("They have rolled a " + roll);

		if (current().isInPenaltyBox()) {
			isGettingOutOfPenaltyBox = roll % 2 != 0;
			if (!isGettingOutOfPenaltyBox) {
				output.write(current() + " is not getting out of the penalty box");
				return;
			}
			output.write(current() + " is getting out of the penalty box");
		}
		moveAndAsk(roll);
	}

	private void moveAndAsk(int roll) {
		current().move(roll);
		output.write(current() + "'s new location is " + current().getPlace());
		output.write("The category is " + currentCategory());
		askQuestion();
	}

	private void askQuestion() {
		output.write(questions.get(currentCategory()).removeFirst());
	}


	private Category currentCategory() {
		return Category.forPlace(current().getPlace());
	}

	public boolean wasCorrectlyAnswered() {
		if (current().isInPenaltyBox() && !isGettingOutOfPenaltyBox) {
			nextPlayer();
			return true;
		}
		// TYPO FROM TEST FILE
		String message = current().isInPenaltyBox() ? "Answer was correct!!!!" : "Answer was corrent!!!!";
		return rewardCurrentPlayer(message);
	}

	private boolean rewardCurrentPlayer(String message) {
		output.write(message);
		current().addCoin();
		output.write(current() + " now has " + current().getPurse() + " Gold Coins.");
		boolean winner = hasWon();
		nextPlayer();
		return winner;
	}
	
	public boolean wrongAnswer(){
		output.write("Question was incorrectly answered");
		output.write(current()+ " was sent to the penalty box");
		current().sendToPenaltyBox();
		
		nextPlayer();
		return true;
	}

	private void nextPlayer() {
		currentPlayer = (currentPlayer + 1) % players.size();
	}

	private boolean hasWon() {
		return !(current().getPurse() == COINS_TO_WIN);
	}
}
