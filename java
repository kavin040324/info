import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * ===========================================================
 *  REAL ESTATE DUE DILIGENCE AGENT - Mini Project (Single File)
 * ===========================================================
 * All classes are combined into this one file for easy
 * compilation/submission. Only Main is public (must match
 * the filename); the rest are package-private helper classes.
 *
 * Compile: javac RealEstateDueDiligenceAgent.java
 * Run    : java Main
 * ===========================================================
 */

// ---------------------------------------------------------
// Property: data model for the property under review
// ---------------------------------------------------------
class Property {
    private String propertyId;
    private String address;
    private String ownerName;
    private double marketValueINR;
    private String propertyType; // Residential, Commercial, Agricultural, Industrial
    private int ageInYears;

    public Property(String propertyId, String address, String ownerName,
                     double marketValueINR, String propertyType, int ageInYears) {
        this.propertyId = propertyId;
        this.address = address;
        this.ownerName = ownerName;
        this.marketValueINR = marketValueINR;
        this.propertyType = propertyType;
        this.ageInYears = ageInYears;
    }

    public String getPropertyId() { return propertyId; }
    public String getAddress() { return address; }
    public String getOwnerName() { return ownerName; }
    public double getMarketValueINR() { return marketValueINR; }
    public String getPropertyType() { return propertyType; }
    public int getAgeInYears() { return ageInYears; }

    @Override
    public String toString() {
        return String.format(
            "Property[id=%s, address=%s, owner=%s, type=%s, age=%d yrs, value=Rs.%.2f]",
            propertyId, address, ownerName, propertyType, ageInYears, marketValueINR);
    }
}

// ---------------------------------------------------------
// ChecklistItem: one due-diligence check
// ---------------------------------------------------------
class ChecklistItem {
    private String name;
    private String category;   // Legal, Financial, Physical, Regulatory
    private boolean verified;
    private int riskWeight;    // 1 (low) - 5 (critical) impact if NOT verified
    private String remarks;

    public ChecklistItem(String name, String category, boolean verified,
                          int riskWeight, String remarks) {
        this.name = name;
        this.category = category;
        this.verified = verified;
        this.riskWeight = riskWeight;
        this.remarks = remarks;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public boolean isVerified() { return verified; }
    public int getRiskWeight() { return riskWeight; }
    public String getRemarks() { return remarks; }

    @Override
    public String toString() {
        String status = verified ? "PASS" : "FLAGGED";
        return String.format("[%-8s] (%-10s) %-40s | %s", status, category, name, remarks);
    }
}

// ---------------------------------------------------------
// DueDiligenceChecklist: builds & holds the checklist
// ---------------------------------------------------------
class DueDiligenceChecklist {

    private List<ChecklistItem> items = new ArrayList<>();

    public void addItem(ChecklistItem item) {
        items.add(item);
    }

    public List<ChecklistItem> getItems() {
        return items;
    }

    public List<ChecklistItem> getFlaggedItems() {
        List<ChecklistItem> flagged = new ArrayList<>();
        for (ChecklistItem item : items) {
            if (!item.isVerified()) {
                flagged.add(item);
            }
        }
        return flagged;
    }

    /**
     * Sample / demo checklist generator. In a real system these booleans
     * would come from document scans, government API lookups (e.g. RERA,
     * encumbrance certificate portals), or manual verifier input.
     */
    public static DueDiligenceChecklist buildSampleChecklist() {
        DueDiligenceChecklist checklist = new DueDiligenceChecklist();

        checklist.addItem(new ChecklistItem("Title Deed Verification", "Legal", true, 5,
                "Original title deed matches registry records."));
        checklist.addItem(new ChecklistItem("Encumbrance Certificate (13 yrs)", "Legal", false, 5,
                "EC not furnished - possible undisclosed mortgage/lien."));
        checklist.addItem(new ChecklistItem("Property Tax Receipts", "Financial", true, 3,
                "Latest 3 years of tax receipts verified, no dues pending."));
        checklist.addItem(new ChecklistItem("Building Approval Plan", "Regulatory", true, 4,
                "Sanctioned plan matches constructed layout."));
        checklist.addItem(new ChecklistItem("Occupancy Certificate", "Regulatory", false, 4,
                "OC not issued by local municipal authority yet."));
        checklist.addItem(new ChecklistItem("RERA Registration", "Regulatory", true, 3,
                "Project registered under RERA, registration number valid."));
        checklist.addItem(new ChecklistItem("Structural Inspection", "Physical", true, 4,
                "No visible structural cracks or seepage reported."));
        checklist.addItem(new ChecklistItem("Litigation / Court Case Search", "Legal", true, 5,
                "No pending litigation found against property or owner."));
        checklist.addItem(new ChecklistItem("Utility Bill Clearance", "Financial", true, 2,
                "Electricity and water bills cleared, no arrears."));
        checklist.addItem(new ChecklistItem("Environmental Clearance", "Regulatory", false, 2,
                "Clearance certificate pending for commercial-use zoning."));

        return checklist;
    }
}

// ---------------------------------------------------------
// RiskAnalyzer: computes overall risk score from the checklist
// ---------------------------------------------------------
class RiskAnalyzer {

    static class RiskResult {
        public final int totalRiskPoints;
        public final int maxPossibleRiskPoints;
        public final double riskPercentage;
        public final String riskLevel;

        public RiskResult(int totalRiskPoints, int maxPossibleRiskPoints,
                           double riskPercentage, String riskLevel) {
            this.totalRiskPoints = totalRiskPoints;
            this.maxPossibleRiskPoints = maxPossibleRiskPoints;
            this.riskPercentage = riskPercentage;
            this.riskLevel = riskLevel;
        }
    }

    public static RiskResult analyze(DueDiligenceChecklist checklist) {
        List<ChecklistItem> items = checklist.getItems();

        int totalRisk = 0;
        int maxRisk = 0;

        for (ChecklistItem item : items) {
            maxRisk += item.getRiskWeight();
            if (!item.isVerified()) {
                totalRisk += item.getRiskWeight();
            }
        }

        double percentage = maxRisk == 0 ? 0 : (totalRisk * 100.0) / maxRisk;
        String level = classify(percentage);

        return new RiskResult(totalRisk, maxRisk, percentage, level);
    }

    private static String classify(double percentage) {
        if (percentage == 0) return "MINIMAL RISK";
        if (percentage <= 15) return "LOW RISK";
        if (percentage <= 35) return "MODERATE RISK";
        if (percentage <= 60) return "HIGH RISK";
        return "CRITICAL RISK";
    }
}

// ---------------------------------------------------------
// ReportGenerator: formats the final due diligence report
// ---------------------------------------------------------
class ReportGenerator {

    public static String generate(Property property,
                                   DueDiligenceChecklist checklist,
                                   RiskAnalyzer.RiskResult risk) {
        StringBuilder sb = new StringBuilder();
        String divider = "=".repeat(80);

        sb.append(divider).append("\n");
        sb.append("           REAL ESTATE DUE DILIGENCE REPORT\n");
        sb.append(divider).append("\n\n");

        sb.append("PROPERTY DETAILS\n");
        sb.append("-".repeat(80)).append("\n");
        sb.append("Property ID     : ").append(property.getPropertyId()).append("\n");
        sb.append("Address         : ").append(property.getAddress()).append("\n");
        sb.append("Owner           : ").append(property.getOwnerName()).append("\n");
        sb.append("Type            : ").append(property.getPropertyType()).append("\n");
        sb.append("Age             : ").append(property.getAgeInYears()).append(" years\n");
        sb.append(String.format("Market Value    : Rs. %,.2f%n%n", property.getMarketValueINR()));

        sb.append("CHECKLIST RESULTS\n");
        sb.append("-".repeat(80)).append("\n");
        for (ChecklistItem item : checklist.getItems()) {
            sb.append(item.toString()).append("\n");
        }
        sb.append("\n");

        List<ChecklistItem> flagged = checklist.getFlaggedItems();
        sb.append("FLAGGED ISSUES (").append(flagged.size()).append(")\n");
        sb.append("-".repeat(80)).append("\n");
        if (flagged.isEmpty()) {
            sb.append("None. All checklist items verified successfully.\n\n");
        } else {
            for (ChecklistItem item : flagged) {
                sb.append("- ").append(item.getName())
                  .append(" (Category: ").append(item.getCategory())
                  .append(", Impact Weight: ").append(item.getRiskWeight())
                  .append(")\n  Remarks: ").append(item.getRemarks()).append("\n");
            }
            sb.append("\n");
        }

        sb.append("RISK ASSESSMENT\n");
        sb.append("-".repeat(80)).append("\n");
        sb.append("Risk Points     : ").append(risk.totalRiskPoints)
          .append(" / ").append(risk.maxPossibleRiskPoints).append("\n");
        sb.append(String.format("Risk Percentage : %.1f%%%n", risk.riskPercentage));
        sb.append("Risk Level      : ").append(risk.riskLevel).append("\n\n");

        sb.append("RECOMMENDATION\n");
        sb.append("-".repeat(80)).append("\n");
        sb.append(recommendation(risk.riskLevel)).append("\n");

        sb.append(divider).append("\n");
        return sb.toString();
    }

    private static String recommendation(String riskLevel) {
        switch (riskLevel) {
            case "MINIMAL RISK":
            case "LOW RISK":
                return "Proceed with the transaction. No major red flags identified.";
            case "MODERATE RISK":
                return "Proceed with caution. Resolve flagged items before final agreement.";
            case "HIGH RISK":
                return "Do not proceed until all flagged legal/regulatory issues are resolved.";
            case "CRITICAL RISK":
                return "Transaction NOT recommended. Multiple critical issues require resolution "
                        + "and legal counsel review before any further action.";
            default:
                return "Insufficient data to generate a recommendation.";
        }
    }
}

// ---------------------------------------------------------
// Main: entry point / driver
// ---------------------------------------------------------
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Real Estate Due Diligence Agent ===");
        System.out.println("1. Enter property details manually");
        System.out.println("2. Run with sample demo property");
        System.out.print("Choose an option (1/2): ");
        String choice = scanner.nextLine().trim();

        Property property;

        if (choice.equals("1")) {
            System.out.print("Property ID: ");
            String id = scanner.nextLine();
            System.out.print("Address: ");
            String address = scanner.nextLine();
            System.out.print("Owner Name: ");
            String owner = scanner.nextLine();
            System.out.print("Property Type (Residential/Commercial/Agricultural/Industrial): ");
            String type = scanner.nextLine();
            System.out.print("Age of property (years): ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Market Value (INR): ");
            double value = Double.parseDouble(scanner.nextLine().trim());

            property = new Property(id, address, owner, value, type, age);
        } else {
            property = new Property(
                    "PROP-2026-0142",
                    "No. 24, Anna Nagar Main Road, Tirunelveli, Tamil Nadu",
                    "R. Kumaresan",
                    8_500_000,
                    "Residential",
                    12
            );
            System.out.println("\nRunning with sample demo property...\n");
        }

        // Step 1: Build the due diligence checklist for this property.
        // (In a real system, replace buildSampleChecklist() with logic that
        //  pulls verification status from document uploads / government APIs.)
        DueDiligenceChecklist checklist = DueDiligenceChecklist.buildSampleChecklist();

        // Step 2: Analyze risk based on flagged checklist items.
        RiskAnalyzer.RiskResult risk = RiskAnalyzer.analyze(checklist);

        // Step 3: Generate and display the final report.
        String report = ReportGenerator.generate(property, checklist, risk);
        System.out.println("\n" + report);

        scanner.close();
    }
}
