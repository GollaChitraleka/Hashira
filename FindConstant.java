import java.io.*;
import java.util.*;
import java.math.BigInteger;

public class FindConstant {

    // Convert value string in given base into double and compute log
    public static double logBase(int base, String valueStr) {
        BigInteger bigVal = new BigInteger(valueStr, base); // parse in that base
        double value = bigVal.doubleValue(); // may lose precision if very large
        return Math.log(value) / Math.log(base);
    }

    // Lagrange interpolation at x=0 (constant term)
    public static double lagrangeAtZero(List<double[]> points) {
        int k = points.size();
        double result = 0.0;

        for (int i = 0; i < k; i++) {
            double xi = points.get(i)[0];
            double yi = points.get(i)[1];

            double Li0 = 1.0;
            for (int j = 0; j < k; j++) {
                if (j != i) {
                    double xj = points.get(j)[0];
                    Li0 *= (0 - xj) / (xi - xj);
                }
            }
            result += yi * Li0;
        }
        return result;
    }

    public static void main(String[] args) {
        try {
            // Open roots1.json from the same folder
            File file = new File("roots1.json");
            BufferedReader br = new BufferedReader(new FileReader(file));

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line.trim());
            }
            br.close();
            String json = sb.toString();

            // Extract k
            int kIndex = json.indexOf("\"k\"");
            int colon = json.indexOf(":", kIndex);
            int comma = json.indexOf("}", colon);
            int k = Integer.parseInt(json.substring(colon + 1, comma).trim());

            // Extract entries
            List<double[]> points = new ArrayList<>();
            String[] parts = json.split("\\},");
            int count = 0;

            for (String part : parts) {
                part = part.replace("{", "").replace("}", "").replace("\"", "").trim();
                if (part.startsWith("keys")) continue;

                String[] tokens = part.split(",");
                String key = tokens[0].split(":")[0].trim();
                if (key.isEmpty() || !Character.isDigit(key.charAt(0))) continue;

                double x = Double.parseDouble(key);

                String baseStr = "";
                String valueStr = "";
                for (String tok : tokens) {
                    tok = tok.trim();
                    if (tok.startsWith("base")) {
                        baseStr = tok.split(":")[1].trim();
                    } else if (tok.startsWith("value")) {
                        valueStr = tok.split(":")[1].trim();
                    }
                }

                int base = Integer.parseInt(baseStr);
                double y = logBase(base, valueStr);

                points.add(new double[]{x, y});
                count++;
                if (count == k) break;
            }

            // Compute constant
            double c = lagrangeAtZero(points);
            System.out.println("Constant term c: " + c);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
