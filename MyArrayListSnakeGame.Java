import java.util.Random;
import java.util.Scanner;

class MyArrayListHM<E> {
    private int size;
    private E[] data;
    private final int MAX_ELEMENTS = 100;

    @SuppressWarnings("unchecked")
    public MyArrayListHM() {
        data = (E[]) new Object[MAX_ELEMENTS];
        size = 0;
    }

    public boolean isFull() {
        return size >= MAX_ELEMENTS;
    }

    public void add(int index, E element) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Invalid index: " + index);
        }
        for (int i = size - 1; i >= index; i--) {
            data[i + 1] = data[i];
        }
        data[index] = element;
        size++;
    }

    public boolean contains(Object element) {
        for (int i = 0; i < size; i++) {
            if (element.equals(data[i])) return true;
        }
        return false;
    }

    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Invalid index: " + index);
        }
        return data[index];
    }

    public E remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Invalid index: " + index);
        }
        E removedElement = data[index];

        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }

        data[size - 1] = null;
        size--;
        return removedElement;
    }

    public void clear() {
        size = 0;
    }

    public int getSize() {
        return size;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            builder.append(data[i]);
            if (i < size - 1) {
                builder.append(", ");
            }
        }
        builder.append("]");
        return builder.toString();
    }
}


class Point {
    int row;
    int col;

    public Point(int row, int col) {
        this.row = row;
        this.col = col;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Point)) return false;

        Point that = (Point) other;
        return this.row == that.row && this.col == that.col;
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}

public class SnakeGame {

    private static final int GRID_SIZE = 10;

    private MyArrayListHM<Point> snake;
    private Point food;
    private char direction;
    private int score;
    private boolean gameOver;

    private final Random random = new Random();
    private final Scanner scanner = new Scanner(System.in);

    public SnakeGame() {
        snake = new MyArrayListHM<>();
        resetGame();
    }

    // Starts or restarts the game
    private void resetGame() {
        snake.clear();
        int startRow = GRID_SIZE / 2;
        int startCol = GRID_SIZE / 2;
        snake.add(0, new Point(startRow, startCol));

        direction = 'D'; // initial direction: Right
        score = 0;
        gameOver = false;

        placeFood();
    }

    // Place food randomly, avoiding the snake's current location
    private void placeFood() {
        while (true) {
            int randomRow = random.nextInt(GRID_SIZE);
            int randomCol = random.nextInt(GRID_SIZE);
            Point potentialFood = new Point(randomRow, randomCol);

            if (!isOccupiedBySnake(potentialFood)) {
                food = potentialFood;
                break;
            }
        }
    }

    // Check if a point lies on the snake body (including head)
    private boolean isOccupiedBySnake(Point point) {
        for (int i = 0; i < snake.getSize(); i++) {
            if (snake.get(i).equals(point)) {
                return true;
            }
        }
        return false;
    }

    // Draw the current game grid in the console
    private void drawGrid() {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                Point current = new Point(row, col);

                if (snake.get(0).equals(current)) {
                    System.out.print("H ");    // Head of the snake
                } else if (isBodySegment(current)) {
                    System.out.print("b ");    // Body segment
                } else if (food.equals(current)) {
                    System.out.print("* ");    // Food
                } else {
                    System.out.print(". ");    // Empty space
                }
            }
            System.out.println();
        }
        System.out.println("Score: " + score);
    }

    // Check if given point is a body segment (not head)
    private boolean isBodySegment(Point point) {
        for (int i = 1; i < snake.getSize(); i++) {
            if (snake.get(i).equals(point)) {
                return true;
            }
        }
        return false;
    }

    // Read user input to update direction if valid
    private void getInput() {
        System.out.print("Move (WASD): ");
        String input = scanner.nextLine().trim().toUpperCase();

        if (!input.isEmpty()) {
            char newDirection = input.charAt(0);

            // Disallow 180-degree turns
            boolean isOpposite = (direction == 'W' && newDirection == 'S') ||
                                 (direction == 'S' && newDirection == 'W') ||
                                 (direction == 'A' && newDirection == 'D') ||
                                 (direction == 'D' && newDirection == 'A');

            if (!isOpposite && "WASD".indexOf(newDirection) != -1) {
                direction = newDirection;
            }
        }
    }

    // Update the game state: move snake, check collisions, handle food
    private void update() {
        Point head = snake.get(0);

        Point newHead;

        
        switch (direction) {
            case 'W' -> newHead = new Point((head.row - 1 + GRID_SIZE) % GRID_SIZE, head.col);   // Up
            case 'S' -> newHead = new Point((head.row + 1) % GRID_SIZE, head.col);               // Down
            case 'A' -> newHead = new Point(head.row, (head.col - 1 + GRID_SIZE) % GRID_SIZE);   // Left
            case 'D' -> newHead = new Point(head.row, (head.col + 1) % GRID_SIZE);               // Right
            default  -> newHead = head; // No movement if direction invalid
        }

        // End game if snake runs into itself (except head)
        for (int i = 1; i < snake.getSize(); i++) {
            if (snake.get(i).equals(newHead)) {
                gameOver = true;
                return;
            }
        }

        // Add new head at front of snake
        snake.add(0, newHead);

        // If snake eats food, increment score and place new food
        if (newHead.equals(food)) {
            score++;
            placeFood();
        } else {
        
            snake.remove(snake.getSize() - 1);
        }
    }

    
    public void run() {

        System.out.println("Welcome to the Snake Game!");

        boolean playAgain = true;

        while (playAgain) {
            resetGame();

            while (!gameOver) {
                drawGrid();
                getInput();
                update();
            }

            System.out.println("\nOops! You crashed.");
            System.out.println("Your final snake length was: " + snake.getSize());
            System.out.println("Nice job! You scored: " + score);
            System.out.print("Would you like to play another round? (Y/n): ");

            String response = scanner.nextLine().trim();

            playAgain = response.isEmpty() || response.equalsIgnoreCase("Y");
        }

        System.out.println("Thanks for playing! Goodbye.");
        scanner.close();
    }

    public static void main(String[] args) {
        new SnakeGame().run();
    }
}
