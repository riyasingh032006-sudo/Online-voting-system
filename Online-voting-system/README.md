# Secure Online Voting System (Java MVP)

A lightweight, local-first backend system written in Java designed to process secure election ballots, handle data mutation logic via optimized collections, and handle crash-resilient local disk logging.

---

## 🚀 Key Features

* **O(1) Anti-Fraud Check:** Utilizes a decoupled in-memory `HashSet` infrastructure to instantly query and flag double-voting attempts in constant time.
* **Key-Value State Engine:** Tracks live dynamic candidate tallies via an optimized map representation (`HashMap`).
* **Admin Guard Configuration:** Integrates a secure programmatic password barrier (`Admin@2026`) to shield real-time analytics from standard voter paths.
* **Persistent Transaction Syncing:** Automatically preserves state to `voters.txt` and `election_results.txt` upon runtime finalization using sequential file append loops.

---

## 🛠️ Technical Architecture & Data Design

### 🔒 Privacy-First Engineering
The application separates identity tracking from ballot choices by design:
1. **The Identity Ledger (`voters.txt`):** Logs unique voter identification markers sequentially to guarantee registration integrity.
2. **The Results Ledger (`election_results.txt`):** Holds decoupled, aggregated candidate counts. 

Because ballot tallies are completely abstracted away from individual voter rows in memory, a voter's specific choice cannot be reverse-engineered from the results file—ensuring absolute ballot secrecy.

### 📊 Data Flow
```text
User Input (Terminal) ──► [ HashSet Memory Check ] ──► [ HashMap State Mutation ] ──► [ Local File IO Sync ]