import java.util.*;

public class BranchNetwork {
    int size;
    String[] branchNames;
    int[][] adjMatrix;

    public BranchNetwork(String[] branchNames) {
        this.branchNames = branchNames;
        this.size = branchNames.length;
        this.adjMatrix = new int[size][size];
    }

    public void addRoute(int u, int v, int minutes) {
        adjMatrix[u][v] = minutes;
        adjMatrix[v][u] = minutes;
    }

    // BFS: Rute dengan jumlah transit (stops) paling sedikit
    public void findFewestStopsBFS(int start, int dest) {
        boolean[] visited = new boolean[size];
        int[] prev = new int[size];
        Arrays.fill(prev, -1);

        Queue<Integer> queue = new LinkedList<>();
        visited[start] = true;
        queue.add(start);

        while (!queue.isEmpty()) {
            int curr = queue.poll();
            if (curr == dest) {
                break;
            }

            for (int next = 0; next < size; next++) {
                if (adjMatrix[curr][next] > 0 && !visited[next]) {
                    visited[next] = true;
                    prev[next] = curr;
                    queue.add(next);
                }
            }
        }

        if (!visited[dest]) {
            System.out.println("  [BFS] Rute tidak tersedia.");
            return;
        }

        List<Integer> path = buildPath(prev, start, dest);
        int totalTime = calculatePathTime(path);
        System.out.print("  [BFS - Transit Paling Sedikit] : ");
        printPath(path);
        System.out.println("  -> Jumlah Transit: " + (path.size() - 1) + " cabang | Estimasi Waktu: " + totalTime + " menit");
    }

    // Dijkstra: Rute dengan waktu tempuh tercepat (minimum minutes)
    public void findFastestRouteDijkstra(int start, int dest) {
        int[] dist = new int[size];
        int[] prev = new int[size];
        boolean[] visited = new boolean[size];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[start] = 0;

        for (int i = 0; i < size; i++) {
            int u = -1;
            int min = Integer.MAX_VALUE;
            for (int j = 0; j < size; j++) {
                if (!visited[j] && dist[j] < min) {
                    min = dist[j];
                    u = j;
                }
            }
            if (u == -1) {
                break;
            }
            visited[u] = true;

            for (int v = 0; v < size; v++) {
                if (adjMatrix[u][v] > 0 && !visited[v]) {
                    int newDist = dist[u] + adjMatrix[u][v];
                    if (newDist < dist[v]) {
                        dist[v] = newDist;
                        prev[v] = u;
                    }
                }
            }
        }

        if (dist[dest] == Integer.MAX_VALUE) {
            System.out.println("  [Dijkstra] Rute tidak tersedia.");
            return;
        }

        List<Integer> path = buildPath(prev, start, dest);
        System.out.print("  [Dijkstra - Waktu Tercepat]    : ");
        printPath(path);
        System.out.println("  -> Jumlah Transit: " + (path.size() - 1) + " cabang | Estimasi Waktu: " + dist[dest] + " menit");
    }

    private List<Integer> buildPath(int[] prev, int start, int dest) {
        LinkedList<Integer> path = new LinkedList<>();
        for (int at = dest; at != -1; at = prev[at]) {
            path.addFirst(at);
            if (at == start) {
                break;
            }
        }
        return path;
    }

    private int calculatePathTime(List<Integer> path) {
        int total = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            total += adjMatrix[path.get(i)][path.get(i + 1)];
        }
        return total;
    }

    private void printPath(List<Integer> path) {
        for (int i = 0; i < path.size(); i++) {
            System.out.print(branchNames[path.get(i)]);
            if (i < path.size() - 1) {
                System.out.print(" -> ");
            }
        }
        System.out.println();
    }
}