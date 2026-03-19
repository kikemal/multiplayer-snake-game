// File: Snake.java
// Reusable snake model for both players in local multiplayer.

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Snake {
    private final LinkedList<Point> body = new LinkedList<>();
    private char direction;
    private boolean shouldGrow = false;
    private boolean alive = true;

    public Snake(int startX, int startY, int initialLength, char initialDirection, int unitSize) {
        this.direction = initialDirection;
        for (int i = 0; i < initialLength; i++) {
            switch (initialDirection) {
                case 'L':
                    body.add(new Point(startX + (i * unitSize), startY));
                    break;
                case 'U':
                    body.add(new Point(startX, startY + (i * unitSize)));
                    break;
                case 'D':
                    body.add(new Point(startX, startY - (i * unitSize)));
                    break;
                default: // 'R'
                    body.add(new Point(startX - (i * unitSize), startY));
                    break;
            }
        }
    }

    public synchronized void setDirection(char newDirection) {
        if ((direction == 'U' && newDirection == 'D')
                || (direction == 'D' && newDirection == 'U')
                || (direction == 'L' && newDirection == 'R')
                || (direction == 'R' && newDirection == 'L')) {
            return;
        }
        direction = newDirection;
    }

    public synchronized void move(int unitSize) {
        if (!alive) {
            return;
        }
        Point next = getHead();
        switch (direction) {
            case 'U':
                next.y -= unitSize;
                break;
            case 'D':
                next.y += unitSize;
                break;
            case 'L':
                next.x -= unitSize;
                break;
            default:
                next.x += unitSize;
                break;
        }
        body.addFirst(next);
        if (!shouldGrow) {
            body.removeLast();
        } else {
            shouldGrow = false;
        }
    }

    public synchronized void grow() {
        shouldGrow = true;
    }

    public synchronized Point getHead() {
        return new Point(body.getFirst());
    }

    public synchronized boolean occupies(Point point) {
        return body.contains(point);
    }

    public synchronized boolean hitsItself() {
        Point head = body.getFirst();
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i))) {
                return true;
            }
        }
        return false;
    }

    public synchronized List<Point> getBodyCopy() {
        return new ArrayList<>(body);
    }

    public synchronized void setAlive(boolean alive) {
        this.alive = alive;
    }

    public synchronized boolean isAlive() {
        return alive;
    }

    public synchronized void draw(Graphics g, Color color, int unitSize) {
        g.setColor(color);
        for (Point part : body) {
            g.fillRect(part.x, part.y, unitSize, unitSize);
        }
    }
}
