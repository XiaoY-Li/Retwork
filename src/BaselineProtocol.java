import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BaselineProtocol {

    public static class BaselineResult {
        public final boolean[][] graph;
        public final Map<String, Set<String>> tagSets;
        public final long inventoryTimeMs;
        public final long totalTimeMs;

        public BaselineResult(
                boolean[][] graph,
                Map<String, Set<String>> tagSets,
                long inventoryTimeMs,
                long totalTimeMs
        ) {
            this.graph = graph;
            this.tagSets = tagSets;
            this.inventoryTimeMs = inventoryTimeMs;
            this.totalTimeMs = totalTimeMs;
        }
    }

    public BaselineResult discoverTopologyByFullInventory(List<VirtualAlienReader> readers) throws Exception {
        int n = readers.size();
        boolean[][] graph = new boolean[n][n];
        Map<String, Set<String>> tagSets = new HashMap<>();

        System.out.println("========== Baseline: Full Inventory + Set Intersection ==========");
        System.out.println("Virtual reader number: " + n);
        System.out.println();

        long inventoryTime = 0;
        for (VirtualAlienReader r : readers) {
            long start = System.currentTimeMillis();
            Set<String> tags = r.inventoryAllTags();
            long elapsed = System.currentTimeMillis() - start;

            tagSets.put(r.getName(), tags);
            inventoryTime += elapsed;

            System.out.println("[INVENTORY] " + r + " | tags=" + tags.size() + " | time=" + elapsed + " ms");
        }
        System.out.println();
        System.out.println("Pairwise set intersection:");

        long totalTime = inventoryTime;
        for (int i = 0; i < n; i++) {
            graph[i][i] = false;

            for (int j = i + 1; j < n; j++) {
                long start = System.currentTimeMillis();
                VirtualAlienReader ri = readers.get(i);
                VirtualAlienReader rj = readers.get(j);

                Set<String> si = tagSets.get(ri.getName());
                Set<String> sj = tagSets.get(rj.getName());

                Set<String> intersection = new HashSet<>(si);
                intersection.retainAll(sj);

                boolean connected = !intersection.isEmpty();

                graph[i][j] = connected;
                graph[j][i] = connected;
                long elapsed = System.currentTimeMillis() - start;
                totalTime += elapsed;

                System.out.println("[PAIR] " + ri + " <-> " + rj + " | connected=" + connected
                                + " | commonTags=" + intersection.size());
            }
        }

        System.out.println();
        System.out.println("Baseline inventory time: " + inventoryTime + " ms");
        System.out.println("Baseline total time: " + totalTime + " ms");
        System.out.println("===============================================================");
        System.out.println();

        return new BaselineResult(graph, tagSets, inventoryTime, totalTime);
    }

    public void printAdjacencyMatrix(List<VirtualAlienReader> readers, boolean[][] graph) {
        System.out.println("Baseline Adjacency Matrix:");

        System.out.print("       ");
        for (VirtualAlienReader r : readers) {
            System.out.printf("%8s", r.getName());
        }
        System.out.println();

        for (int i = 0; i < graph.length; i++) {
            System.out.printf("%7s", readers.get(i).getName());

            for (int j = 0; j < graph[i].length; j++) {
                System.out.printf("%8d", graph[i][j] ? 1 : 0);
            }
            System.out.println();
        }
    }
}