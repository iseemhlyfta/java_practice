import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Random;

public class Main {
    static final int SIZE = 10;
    static final int CELLS = SIZE * SIZE;
    static final int GOAL = CELLS - 1;
    static final int LIMIT = 150;
    static final int[] DR = {-1, 0, 1, 0};
    static final int[] DC = {0, 1, 0, -1};
    static final double GAMMA = 0.95;

    static int move(boolean[] open, int cell, int action) {
        int row = cell / SIZE + DR[action];
        int col = cell % SIZE + DC[action];
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            return cell;
        }
        int next = row * SIZE + col;
        return open[next] ? next : cell;
    }

    static int[] bfs(boolean[] open) {
        int[] distance = new int[CELLS];
        Arrays.fill(distance, -1);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(GOAL);
        distance[GOAL] = 0;
        while (!queue.isEmpty()) {
            int cell = queue.remove();
            for (int action = 0; action < 4; action++) {
                int next = move(open, cell, action);
                if (distance[next] == -1) {
                    distance[next] = distance[cell] + 1;
                    queue.add(next);
                }
            }
        }
        return distance;
    }

    static boolean[] maze(int seed) {
        Random random = new Random(seed);
        while (true) {
            boolean[] open = new boolean[CELLS];
            for (int cell = 0; cell < CELLS; cell++) {
                open[cell] = random.nextDouble() >= 0.28;
            }
            open[0] = true;
            open[GOAL] = true;
            int[] distance = bfs(open);
            if (distance[0] >= 0) {
                for (int cell = 0; cell < CELLS; cell++) {
                    open[cell] = distance[cell] >= 0;
                }
                return open;
            }
        }
    }

    static int[] bfsPolicy(boolean[] open, int[] distance) {
        int[] policy = new int[CELLS];
        for (int cell = 0; cell < GOAL; cell++) {
            if (!open[cell]) continue;
            for (int action = 0; action < 4; action++) {
                int next = move(open, cell, action);
                if (distance[next] == distance[cell] - 1) {
                    policy[cell] = action;
                    break;
                }
            }
        }
        return policy;
    }

    static double reward(int next) {
        return next == GOAL ? 100 : -1;
    }

    static int valueIteration(boolean[] open, int[] policy) {
        double[] values = new double[CELLS];
        int sweeps = 0;
        double change;
        do {
            double[] updated = new double[CELLS];
            change = 0;
            for (int cell = 0; cell < GOAL; cell++) {
                if (!open[cell]) continue;
                double best = Double.NEGATIVE_INFINITY;
                for (int action = 0; action < 4; action++) {
                    int next = move(open, cell, action);
                    double score = reward(next) + GAMMA * values[next];
                    if (score > best) {
                        best = score;
                        policy[cell] = action;
                    }
                }
                updated[cell] = best;
                change = Math.max(change, Math.abs(best - values[cell]));
            }
            values = updated;
            sweeps++;
        } while (change > 0.000001);
        return sweeps;
    }

    static int bestAction(double[] scores) {
        int best = 0;
        for (int action = 1; action < 4; action++) {
            if (scores[action] > scores[best]) best = action;
        }
        return best;
    }

    static int randomStart(boolean[] open, Random random) {
        int cell;
        do {
            cell = random.nextInt(GOAL);
        } while (!open[cell]);
        return cell;
    }

    static int qLearning(boolean[] open, int[] policy, int seed) {
        Random random = new Random(seed);
        double[][] q = new double[CELLS][4];
        int steps = 0;
        for (int episode = 0; episode < 180; episode++) {
            int cell = randomStart(open, random);
            for (int i = 0; i < LIMIT && cell != GOAL; i++) {
                int action = bestAction(q[cell]);
                if (random.nextDouble() < 0.25) action = random.nextInt(4);
                int next = move(open, cell, action);
                double target = reward(next) + GAMMA * q[next][bestAction(q[next])];
                q[cell][action] += 0.3 * (target - q[cell][action]);
                cell = next;
                steps++;
            }
        }
        for (int cell = 0; cell < GOAL; cell++) {
            policy[cell] = bestAction(q[cell]);
        }
        return steps;
    }

    static int pathLength(boolean[] open, int[] policy, int start) {
        int cell = start;
        for (int steps = 0; steps <= LIMIT; steps++) {
            if (cell == GOAL) return steps;
            if (steps < LIMIT) cell = move(open, cell, policy[cell]);
        }
        return -1;
    }

    static void report(int seed, String method, boolean[] open, int[] policy,
                       int[] starts, int steps, int sweeps) {
        int wins = 0;
        for (int start : starts) {
            if (pathLength(open, policy, start) >= 0) wins++;
        }
        int length = pathLength(open, policy, 0);
        String path = length < 0 ? "—" : Integer.toString(length);
        System.out.printf("| %d | %s | %s | %d | %d | %d/100 |%n",
                seed, method, path, steps, sweeps, wins);
    }

    public static void main(String[] args) {
        System.out.println("| Seed | Метод | Длина пути | Шаги обучения | Проходы VI | Успехи |");
        System.out.println("|---:|---|---:|---:|---:|---:|");
        for (int seed : new int[]{7, 24, 42, 75, 101}) {
            boolean[] open = maze(seed);
            int[] starts = new int[100];
            Random random = new Random(1000 + seed);
            for (int i = 0; i < starts.length; i++) {
                starts[i] = randomStart(open, random);
            }
            int[] distance = bfs(open);
            int[] bfs = bfsPolicy(open, distance);
            int[] vi = new int[CELLS];
            int sweeps = valueIteration(open, vi);
            int[] q = new int[CELLS];
            int steps = qLearning(open, q, 2000 + seed);
            for (int cell = 0; cell < CELLS; cell++) {
                if (!open[cell]) continue;
                assert pathLength(open, bfs, cell) == distance[cell];
                assert pathLength(open, vi, cell) == distance[cell];
                int length = pathLength(open, q, cell);
                assert length == -1 || length >= distance[cell];
            }
            report(seed, "BFS", open, bfs, starts, 0, 0);
            report(seed, "Value Iteration", open, vi, starts, 0, sweeps);
            report(seed, "Q-learning", open, q, starts, steps, 0);
        }
    }
}
