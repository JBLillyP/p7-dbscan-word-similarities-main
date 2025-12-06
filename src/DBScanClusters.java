import java.io.IOException;
import java.util.*;

/**
 * @author PUT YOUR NAME HERE 
 * @date Fall 2025, Compsci 201
 * 
 * Use the DBSCAN algorithm to find clusters of
 * geographic data
 */

public class DBScanClusters {

    public DBScanClusters(){
        // no instance vars needed
    }

    /**
     * Return list of clusters, each cluster is a List<Person201> object
     * of core and connected points given parameters.
     * @param people is source of geographic data
     * @param epsilon is minimum distance from core points to others in cluster
     * @param minPoints is minimum number of points to create a cluster
     * @return List of each cluster, each cluster contains core and edge-connected points
     */
    public List<Set<Person201>> getClusters(Person201[] people, 
                                             double epsilon, int minPoints) {

        List<Set<Person201>> clusters = new ArrayList<>();
        Set<Person201> visited = new HashSet<>();

        for (Person201 p : people) {
            if (visited.contains(p)) continue;

            Set<Person201> neighborhood = epsilonNeighborhood(p, people, epsilon);

            if (neighborhood.size() < minPoints) {
                visited.add(p);
                continue;
            }

            Set<Person201> cluster = new HashSet<>(neighborhood);
            visited.addAll(neighborhood);

            Queue<Person201> queue = new LinkedList<>();
            for (Person201 q : neighborhood) {
                if (isCorePoint(q, people, epsilon, minPoints)) {
                    queue.add(q);
                }
            }

            expandCluster(cluster, queue, people, epsilon, minPoints, visited);
            clusters.add(cluster);
        }

        return clusters;
    }

    private void expandCluster(Set<Person201> cluster,
                               Queue<Person201> queue,
                               Person201[] people,
                               double epsilon,
                               int minPoints,
                               Set<Person201> visited) {

        while (!queue.isEmpty()) {
            Person201 p = queue.remove();
            Set<Person201> neighborhood = epsilonNeighborhood(p, people, epsilon);

            for (Person201 q : neighborhood) {
                if (!cluster.contains(q)) {
                    cluster.add(q);
                }
                if (!visited.contains(q)) {
                    visited.add(q);
                    if (isCorePoint(q, people, epsilon, minPoints)) {
                        queue.add(q);
                    }
                }
            }
        }
    }

    private boolean isCorePoint(Person201 p,
                                Person201[] people,
                                double epsilon,
                                int minPoints) {
        return epsilonNeighborhood(p, people, epsilon).size() >= minPoints;
    }

    private Set<Person201> epsilonNeighborhood(Person201 center,
                                               Person201[] people,
                                               double epsilon) {
        Set<Person201> result = new HashSet<>();
        for (Person201 p : people) {
            if (distance(center, p) <= epsilon) {
                result.add(p);
            }
        }
        return result;
    }

    private double distance(Person201 a, Person201 b) {
        // adjust this call if your utilities class uses a different method name
        return Person201Utilities.distance(a, b);
    }

    public static void main(String[] args) throws IOException {
        DBScanClusters ncc = new DBScanClusters();
        String fileName = "data/dataPerson201.txt";
        Person201[] people = Person201Utilities.readFile(fileName);
        
        System.out.printf("processing %d people\n",people.length);
        double epsilon = 100;
        int minPoints = 10;
        List<Set<Person201>> list = ncc.getClusters(people, epsilon, minPoints);
        for(int k=0; k < list.size(); k++) {
            Set<Person201> cluster = list.get(k);
            System.out.printf("%d:\t %d\n",k,cluster.size());
        }
        System.out.printf("----\n#clusters = %d\n",list.size());
    }
}
