import java.io.*;
import java.util.*;

/**
 * @author PUT YOUR NAME HERE
 * @date Fall 2025, Compsci 201
 * 
 * Find related words via cosine similarity
 * of associated word vectors
 */

public class FindSimilarities {

    // word -> embedding vector
    private Map<String, double[]> wordToVector;

    public FindSimilarities(){
        wordToVector = new HashMap<>();
    }

    /**
     * Find n words that are the closet/semantically similar to key
     * @param key is the word used for similarity search
     * @param n is number of words returned
     * @return top n WordDouble values (string and cosine similarity) ordered
     * by closeness (closest first in returned list)
     */
    public List<WordDouble> getSimilar(String key, int n) {
        double[] target = wordToVector.get(key);
        if (target == null) {
            return new ArrayList<>();
        }

        List<WordDouble> result = new ArrayList<>();

        for (Map.Entry<String, double[]> entry : wordToVector.entrySet()) {
            String word = entry.getKey();
            if (word.equals(key)) continue;

            double[] vec = entry.getValue();
            double sim = VectorUtils.cosineSimilarity(target, vec);
            result.add(new WordDouble(word, sim));
        }

        // sort by similarity descending
        result.sort((a, b) -> Double.compare(b.measure, a.measure));

        if (result.size() > n) {
            return new ArrayList<>(result.subList(0, n));
        }
        return result;
    }
    
    /**
     * Read the fileName which is in csv format, first value on a line
     * is a String, next N values are the vector for this word. Every line
     * in the file will be formatted with a String and then N values, all
     * comma separated.
     * 
     * Store values read in instance variables to make calling
     * getSimilar possible.
     * 
     * @param fileName contains properly formatted data
     * @throws IOException if file cannot be read
     */
    public void read(String fileName) throws IOException {
        wordToVector.clear();

        try (Scanner scanner = new Scanner(new File(fileName))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length < 2) continue;

                String word = parts[0].trim();
                int dim = parts.length - 1;
                double[] vec = new double[dim];

                for (int i = 1; i < parts.length; i++) {
                    String token = parts[i].trim();
                    if (!token.isEmpty()) {
                        vec[i - 1] = Double.parseDouble(token);
                    } else {
                        vec[i - 1] = 0.0;
                    }
                }

                wordToVector.put(word, vec);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        FindSimilarities rpp = new FindSimilarities();
        String fname = "data/w2vemo.csv";
        rpp.read(fname);
        List<WordDouble> list = rpp.getSimilar("worried", 3);
        System.out.println(list);
    }
}
