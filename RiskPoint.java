public class RiskPoint {
    double latitude;
    double longitude;
    String riskLevel;

    public RiskPoint(double latitude, double longitude, String riskLevel) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.riskLevel = riskLevel;
    }

    public String getColor() {
        switch (riskLevel.toLowerCase()) {
            case "high":
                return "red";
            case "medium":
                return "orange";
            default:
                return "green";
        }
    }
}
