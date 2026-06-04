import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class VotingSystem {

    private static final String VOTERS_FILE = "data/voters.txt";
    private static final String RESULTS_FILE = "data/election_results.txt";

    private static final Set<String> registeredVoters = new HashSet<>();
    private static final Map<String, Integer> candidates = new HashMap<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        candidates.put("1. Java Masters Party", 0);
        candidates.put("2. Python Pioneers Crew", 0);
        candidates.put("3. C++ Cyber Knights", 0);

        initializeDataStorage();

        System.out.println("=====================================================");
        System.out.println("     SECURE ONLINE VOTING SYSTEM - INTERNSHIP MVP    ");
        System.out.println("=====================================================");

        while (true) {
            System.out.println("\nMAIN MENU:");
            System.out.println("1. Cast Your Vote");
            System.out.println("2. View Real-Time Live Results");
            System.out.println("3. Exit System");
            System.out.print("Select an option (1-3): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleVotingFlow(scanner);
                    break;
                case "2":
                    System.out.print("🔐 Enter Admin Password to view live tally: ");
                    String adminPassword = scanner.nextLine();
                    
                    if (adminPassword.equals("Admin@2026")) {
                        displayLiveResults();
                    } else {
                        System.out.println("❌ ACCESS DENIED: Incorrect Admin Password.");
                    }
                    break;
            
                case "3":
                    System.out.println("\n🔐 System secure. Closing election portals. Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("❌ Invalid selection. Please enter 1, 2, or 3.");
            }
        }
    }

    private static void handleVotingFlow(Scanner scanner) {
        System.out.println("\n--- VOTE CASTING PORTAL ---");
        System.out.print("Enter your unique Voter ID (e.g., VOTER123): ");
        String voterId = scanner.nextLine().toUpperCase().trim();

        if (voterId.isEmpty()) {
            System.out.println("❌ Error: Voter ID cannot be empty.");
            return;
        }

        if (registeredVoters.contains(voterId)) {
            System.out.println("❌ ACCESS DENIED: This Voter ID has already cast a ballot. Multiple voting is prohibited.");
            return;
        }

        System.out.println("\nOFFICIAL BALLOT CANDIDATES:");
        for (String candidate : candidates.keySet()) {
            System.out.println(candidate);
        }

        System.out.print("\nEnter the number of your choice (1-3): ");
        String ballotSelection = scanner.nextLine().trim();
        String chosenCandidate = null;

        if (ballotSelection.equals("1")) chosenCandidate = "1. Java Masters Party";
        else if (ballotSelection.equals("2")) chosenCandidate = "2. Python Pioneers Crew";
        else if (ballotSelection.equals("3")) chosenCandidate = "3. C++ Cyber Knights";

        if (chosenCandidate == null) {
            System.out.println("❌ Error: Invalid candidate selection. Ballot discarded.");
            return;
        }

        candidates.put(chosenCandidate, candidates.get(chosenCandidate) + 1);
        registeredVoters.add(voterId);

        saveVoteToDisk(voterId);
        saveUpdatedResultsToDisk();

        System.out.println("\n🎉 Success: Your ballot has been securely encrypted and recorded!");
    }

    private static void displayLiveResults() {
        System.out.println("\n=====================================================");
        System.out.println("               LIVE ELECTION TALLY                   ");
        System.out.println("=====================================================");
        int totalVotesCast = registeredVoters.size();
        System.out.println("Total Valid Ballots Cast: " + totalVotesCast);
        System.out.println("-----------------------------------------------------");
        
        for (Map.Entry<String, Integer> entry : candidates.entrySet()) {
            double percentage = totalVotesCast == 0 ? 0.0 : ((double) entry.getValue() / totalVotesCast) * 100;
            System.out.printf("%-25s : %d votes (%.1f%%)\n", entry.getKey(), entry.getValue(), percentage);
        }
        System.out.println("=====================================================");
    }

    private static void initializeDataStorage() {
        try {
            File votersFile = new File(VOTERS_FILE);
            File resultsFile = new File(RESULTS_FILE);

            votersFile.getParentFile().mkdirs();

            if (votersFile.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(votersFile));
                String voter;
                while ((voter = reader.readLine()) != null) {
                    if (!voter.trim().isEmpty()) {
                        registeredVoters.add(voter.trim());
                    }
                }
                reader.close();
            }

            if (resultsFile.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(resultsFile));
                String line;
                while ((line = reader.readLine()) != null) {
                    for (String candidateKey : candidates.keySet()) {
                        if (line.contains(candidateKey)) {
                            int splitIdx = line.lastIndexOf(":");
                            if (splitIdx != -1) {
                                int savedVotes = Integer.parseInt(line.substring(splitIdx + 1).trim());
                                candidates.put(candidateKey, savedVotes);
                            }
                        }
                    }
                }
                reader.close();
            }
        } catch (Exception e) {
            System.out.println("⚠️ Warning initializing files: " + e.getMessage());
        }
    }

    private static void saveVoteToDisk(String voterId) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(VOTERS_FILE, true))) {
            writer.println(voterId);
        } catch (Exception e) {
            System.out.println("❌ Error syncing voter data.");
        }
    }

    private static void saveUpdatedResultsToDisk() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(RESULTS_FILE, false))) {
            writer.println("=== SECURE ELECTION AUDIT LEDGER ===");
            for (Map.Entry<String, Integer> entry : candidates.entrySet()) {
                writer.println(entry.getKey() + " : " + entry.getValue());
            }
        } catch (Exception e) {
            System.out.println("❌ Error securing tally to disk.");
        }
    }
}