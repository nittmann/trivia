package com.adaptionsoft.games.uglytrivia;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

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

	private final Map<String, LinkedList<String>> questions = Map.of(
			"Pop", new LinkedList<>(),
			"Science", new LinkedList<>(),
			"Sports", new LinkedList<>(),
			"Rock", new LinkedList<>());
    
    int currentPlayer = 0;
    boolean isGettingOutOfPenaltyBox;
    
    public Game() {
        this(new ConsoleOutput());
    }

    public Game(Output output) {
        this.output = output;

		for (int i = 0; i < QUESTIONS_PER_CATEGORY; i++) {
			for (String category : CATEGORIES) {
				questions.get(category).addLast(category + " Question " + i);
			}
		}
    }

	public String createRockQuestion(int index){
		return "Rock Question " + index;
	}
	
	public boolean isPlayable() {
		return (howManyPlayers() >= 2);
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
			if (roll % 2 != 0) {
				isGettingOutOfPenaltyBox = true;
				
				output.write(current() + " is getting out of the penalty box");

				current().move(roll);
				
				output.write(current()
						+ "'s new location is " 
						+ current().getPlace());
				output.write("The category is " + currentCategory());
				askQuestion();
			} else {
				output.write(current() + " is not getting out of the penalty box");
				isGettingOutOfPenaltyBox = false;
				}
			
		} else {
		
			current().move(roll);
			
			output.write(current()
					+ "'s new location is " 
					+ current().getPlace());
			output.write("The category is " + currentCategory());
			askQuestion();
		}
		
	}

	private void askQuestion() {
		output.write(questions.get(currentCategory()).removeFirst());
	}
	
	
	private String currentCategory() {
		return CATEGORIES[current().getPlace() % CATEGORIES.length];
	}

	public boolean wasCorrectlyAnswered() {
		if (current().isInPenaltyBox()){
			if (isGettingOutOfPenaltyBox) {
				output.write("Answer was correct!!!!");
				current().addCoin();
				output.write(current()
						+ " now has "
						+ current().getPurse()
						+ " Gold Coins.");
				
				boolean winner = hasWon();
				nextPlayer();
				
				return winner;
			} else {
				nextPlayer();
				return true;
			}
			
			
			
		} else {
		
			output.write("Answer was corrent!!!!");
			current().addCoin();
			output.write(current()
					+ " now has "
					+ current().getPurse()
					+ " Gold Coins.");
			
			boolean winner = hasWon();
			nextPlayer();
			
			return winner;
		}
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
