import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        // Load dataset
        List<RiskPoint> dataset = loadDataset("data.csv");

        System.out.println("Enter Latitude:");
        double lat = sc.nextDouble();

        System.out.println("Enter Longitude:");
        double lon = sc.nextDouble();

        // Find the nearest point in dataset
        RiskPoint nearest = findNearest(lat, lon, dataset);

        System.out.println("Nearest risk level: " + nearest.riskLevel);

        // Generate HTML map
        generateMap(lat, lon, nearest);

        System.out.println("✅ Map generated! Open 'map.html' in browser.");
    }

    // Load CSV dataset
    private static List<RiskPoint> loadDataset(String filePath) throws Exception {
        List<RiskPoint> list = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        String line;
        br.readLine(); // skip header
        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            double lat = Double.parseDouble(parts[0]);
            double lon = Double.parseDouble(parts[1]);
            String risk = parts[2];
            list.add(new RiskPoint(lat, lon, risk));
        }
        br.close();
        return list;
    }

    // Find nearest dataset point
    private static RiskPoint findNearest(double lat, double lon, List<RiskPoint> dataset) {
        RiskPoint nearest = dataset.get(0);
        double minDist = distance(lat, lon, nearest.latitude, nearest.longitude);
        for (RiskPoint rp : dataset) {
            double d = distance(lat, lon, rp.latitude, rp.longitude);
            if (d < minDist) {
                minDist = d;
                nearest = rp;
            }
        }
        return nearest;
    }

    // Haversine formula for distance
    private static double distance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371; // Earth radius km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    // Generate Leaflet Map
    private static void generateMap(double lat, double lon, RiskPoint nearest) throws Exception {
        String color = nearest.getColor();
        String html = "<!DOCTYPE html>\n<html>\n<head>\n"
                + "<meta charset='utf-8' />\n"
                + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>\n"
                + "<link rel='stylesheet' href='https://unpkg.com/leaflet/dist/leaflet.css' />\n"
                + "<script src='https://unpkg.com/leaflet/dist/leaflet.js'></script>\n"
                + "</head>\n<body>\n"
                + "<div id='map' style='height: 600px;'></div>\n"
                + "<script>\n"
                + "var map = L.map('map').setView([" + lat + "," + lon + "], 6);\n"
                + "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n"
                + "    maxZoom: 19,\n"
                + "    attribution: '© OpenStreetMap'\n"
                + "}).addTo(map);\n"
                + "L.circle([" + lat + "," + lon + "], {color: '" + color + "', fillColor: '" + color + "', fillOpacity: 0.5, radius: 50000}).addTo(map)\n"
                + ".bindPopup('Risk Level: " + nearest.riskLevel + "');\n"
                + "</script>\n</body>\n</html>";
        FileWriter fw = new FileWriter("map.html");
        fw.write(html);
        fw.close();
    }
}
