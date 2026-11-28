package com.financetracker.features.transaction.service;

import com.financetracker.features.transaction.model.Transaction;
import com.financetracker.features.transaction.model.TransactionCategory;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.user.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Statistical, zero-hardcode transaction category matching service.
 * Uses Dynamic Inverse Document Frequency (TF-IDF) and Character Trigram matching
 * to automatically discover category-defining keywords while naturally filtering
 * recurring banking noise without maintaining static word dictionaries.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionCategoryMatchingService {

    /**
     * Minimum confidence score required to auto-assign a category.
     * A score >= 1.0 requires at least one strong matching informative segment or keyword.
     */
    public static final double CONFIDENCE_THRESHOLD = 1.0;

    /**
     * Size of historical transactions to build the user's statistical language model.
     */
    private static final int CORPUS_SIZE_LIMIT = 300;

    /**
     * Minimum document frequency for a term before it can ever be considered recurring boilerplate.
     */
    private static final int MIN_DOCS_FOR_BOILERPLATE = 3;

    /**
     * Ratio threshold above which a term/segment is considered recurring channel boilerplate
     * (e.g. "Transfer", "BCA", "QRIS", "Rekening") and dynamically down-weighted to near-zero.
     */
    private static final double BOILERPLATE_FREQUENCY_THRESHOLD = 0.08;

    private static final Pattern DELIMITER_PATTERN = Pattern.compile("\\s*[-/,|]\\s*");
    private static final Pattern WORD_PATTERN = Pattern.compile("[a-zA-Z0-9]+");
    private static final Pattern NON_ALPHANUMERIC_PATTERN = Pattern.compile("[^a-zA-Z0-9]+");

    private final TransactionRepository transactionRepository;

    public Optional<TransactionCategory> findMatchingCategory(User user, String description) {
        if (user == null || user.getId() == null || description == null || description.isBlank()) {
            return Optional.empty();
        }
        return createBatchMatcher(user).match(description);
    }

    /**
     * Creates an optimized BatchMatcher for performing high-throughput category matching
     * across a batch of transactions (e.g. import preview or bulk insert).
     * Pre-fetches recent transaction history once and computes IDF frequencies once.
     */
    public BatchMatcher createBatchMatcher(User user) {
        if (user == null || user.getId() == null) {
            return new BatchMatcher(null, Collections.emptyList(), Collections.emptyMap());
        }

        List<Transaction> candidates = transactionRepository.findRecentCategorizedTransactions(
                user.getId(), PageRequest.of(0, CORPUS_SIZE_LIMIT)
        );

        Map<String, Integer> docFrequency = computeDocFrequency(candidates);
        return new BatchMatcher(user, candidates, docFrequency);
    }

    public Map<String, Integer> computeDocFrequency(List<Transaction> candidates) {
        Map<String, Integer> docFrequency = new HashMap<>();
        for (Transaction candidate : candidates) {
            if (candidate.getDescription() == null || candidate.getDescription().isBlank()) continue;
            Set<String> seenInDoc = new HashSet<>();

            List<String> segs = extractSegments(candidate.getDescription());
            for (String s : segs) {
                String clean = cleanAlphanumeric(s);
                if (clean.length() >= 2 && seenInDoc.add(clean)) {
                    docFrequency.merge(clean, 1, Integer::sum);
                }
            }

            List<String> words = extractWords(candidate.getDescription());
            for (String w : words) {
                if (seenInDoc.add(w)) {
                    docFrequency.merge(w, 1, Integer::sum);
                }
            }
        }
        return docFrequency;
    }

    public class BatchMatcher {
        private final User user;
        private final List<Transaction> candidates;
        private final Map<String, Integer> docFrequency;
        private final Map<String, Optional<TransactionCategory>> memoizedMatches = new HashMap<>();

        public BatchMatcher(User user, List<Transaction> candidates, Map<String, Integer> docFrequency) {
            this.user = user;
            this.candidates = candidates != null ? candidates : Collections.emptyList();
            this.docFrequency = docFrequency != null ? docFrequency : Collections.emptyMap();
        }

        public Optional<TransactionCategory> match(String description) {
            if (user == null || description == null || description.isBlank()) {
                return Optional.empty();
            }

            String trimmedDescription = description.trim();
            if (memoizedMatches.containsKey(trimmedDescription)) {
                return memoizedMatches.get(trimmedDescription);
            }

            // 1. Direct in-memory candidate exact match check (fastest, no DB roundtrip)
            for (Transaction candidate : candidates) {
                if (candidate.getDescription() != null &&
                        candidate.getDescription().trim().equalsIgnoreCase(trimmedDescription)) {
                    if (candidate.getCategory() != null && !candidate.getCategory().isDeleted()) {
                        log.info("Found exact category match for '{}' from recent candidates: category '{}'",
                                trimmedDescription, candidate.getCategory().getName());
                        Optional<TransactionCategory> res = Optional.of(candidate.getCategory());
                        memoizedMatches.put(trimmedDescription, res);
                        return res;
                    }
                }
            }

            // 2. Direct exact match check from DB (in case older than recent candidate limit)
            List<Transaction> exactMatches = transactionRepository.findFirstByUserIdAndDescriptionExact(
                    user.getId(), trimmedDescription, PageRequest.of(0, 1)
            );
            if (!exactMatches.isEmpty()) {
                Transaction matched = exactMatches.get(0);
                if (matched.getCategory() != null && !matched.getCategory().isDeleted()) {
                    log.info("Found exact category match for '{}' from DB: category '{}'",
                            trimmedDescription, matched.getCategory().getName());
                    Optional<TransactionCategory> res = Optional.of(matched.getCategory());
                    memoizedMatches.put(trimmedDescription, res);
                    return res;
                }
            }

            if (candidates.isEmpty()) {
                memoizedMatches.put(trimmedDescription, Optional.empty());
                return Optional.empty();
            }

            // 3. Statistical candidate scoring (TF-IDF + trigram Dice)
            Transaction bestCandidate = null;
            double highestScore = 0.0;
            int totalDocs = candidates.size();

            for (Transaction candidate : candidates) {
                if (candidate.getCategory() == null || candidate.getCategory().isDeleted()) {
                    continue;
                }
                if (candidate.getDescription() == null || candidate.getDescription().isBlank()) {
                    continue;
                }

                double score = scoreCandidate(trimmedDescription, candidate.getDescription().trim(), docFrequency, totalDocs);
                if (score > highestScore) {
                    highestScore = score;
                    bestCandidate = candidate;
                }
            }

            if (bestCandidate != null && highestScore >= CONFIDENCE_THRESHOLD) {
                log.info("Found statistical match for '{}' with candidate '{}' (score: {}): category '{}'",
                        trimmedDescription, bestCandidate.getDescription(), highestScore, bestCandidate.getCategory().getName());
                Optional<TransactionCategory> res = Optional.of(bestCandidate.getCategory());
                memoizedMatches.put(trimmedDescription, res);
                return res;
            }

            memoizedMatches.put(trimmedDescription, Optional.empty());
            return Optional.empty();
        }
    }

    public double scoreCandidate(String query, String candidateDesc, Map<String, Integer> docFrequency, int totalDocs) {
        String qClean = cleanAlphanumeric(query);
        String cClean = cleanAlphanumeric(candidateDesc);
        if (qClean.equals(cClean)) {
            return 10.0;
        }

        List<String> qSegs = extractSegments(query);
        List<String> cSegs = extractSegments(candidateDesc);
        List<String> qWords = extractWords(query);
        List<String> cWords = extractWords(candidateDesc);

        double maxSegScore = 0.0;

        // Segment-to-segment comparison weighted by dynamic IDF
        for (String qs : qSegs) {
            String qsClean = cleanAlphanumeric(qs);
            double qsIdf = calculateIdf(qsClean, docFrequency, totalDocs);
            if (qsIdf <= 0.1) continue; // Dynamically discount common boilerplate

            for (String cs : cSegs) {
                String csClean = cleanAlphanumeric(cs);
                double csIdf = calculateIdf(csClean, docFrequency, totalDocs);
                if (csIdf <= 0.1) continue;

                double sim = trigramDice(qsClean, csClean);
                if (sim >= 0.60) {
                    double pairScore = sim * Math.min(qsIdf, csIdf) * 2.0;
                    if (pairScore > maxSegScore) {
                        maxSegScore = pairScore;
                    }
                }
            }

            // Segment vs full candidate description
            double simFull = trigramDice(qsClean, cClean);
            if (simFull >= 0.60) {
                double fullScore = simFull * qsIdf * 2.0;
                if (fullScore > maxSegScore) {
                    maxSegScore = fullScore;
                }
            }
        }

        // Word-level token overlap weighted by dynamic IDF
        Set<String> commonWords = new HashSet<>(qWords);
        commonWords.retainAll(cWords);

        double wordScore = 0.0;
        for (String w : commonWords) {
            double idf = calculateIdf(w, docFrequency, totalDocs);
            if (idf > 0.1) {
                wordScore += idf;
            }
        }

        return Math.max(maxSegScore, wordScore);
    }

    public double calculateIdf(String term, Map<String, Integer> docFrequency, int totalDocs) {
        if (totalDocs <= 0 || term == null || term.isBlank()) {
            return 0.0;
        }
        int df = docFrequency.getOrDefault(term, 1);

        // Boilerplate requires BOTH sufficient occurrences (at least 3 documents)
        // AND high percentage of documents (> 8%)
        if (df >= MIN_DOCS_FOR_BOILERPLATE && ((double) df / totalDocs) > BOILERPLATE_FREQUENCY_THRESHOLD) {
            return 0.05;
        }

        return Math.log((totalDocs + 1.0) / (df + 1.0)) + 1.0;
    }

    public double trigramDice(String s1Clean, String s2Clean) {
        if (s1Clean == null || s2Clean == null || s1Clean.isEmpty() || s2Clean.isEmpty()) {
            return 0.0;
        }
        if (s1Clean.equals(s2Clean)) {
            return 1.0;
        }

        int minLen = Math.min(s1Clean.length(), s2Clean.length());
        int maxLen = Math.max(s1Clean.length(), s2Clean.length());
        if (minLen >= 3 && (s1Clean.contains(s2Clean) || s2Clean.contains(s1Clean))) {
            return 0.75 + 0.25 * ((double) minLen / maxLen);
        }

        if (s1Clean.length() < 3 || s2Clean.length() < 3) {
            return 0.0;
        }

        Map<String, Integer> t1 = extractTrigrams(s1Clean);
        Map<String, Integer> t2 = extractTrigrams(s2Clean);

        int intersection = 0;
        for (Map.Entry<String, Integer> entry : t1.entrySet()) {
            Integer count2 = t2.get(entry.getKey());
            if (count2 != null) {
                intersection += Math.min(entry.getValue(), count2);
            }
        }

        int total = (s1Clean.length() - 2) + (s2Clean.length() - 2);
        return total > 0 ? (2.0 * intersection) / total : 0.0;
    }

    private Map<String, Integer> extractTrigrams(String str) {
        Map<String, Integer> trigrams = new HashMap<>();
        for (int i = 0; i <= str.length() - 3; i++) {
            String tri = str.substring(i, i + 3);
            trigrams.merge(tri, 1, Integer::sum);
        }
        return trigrams;
    }

    public List<String> extractSegments(String text) {
        String[] raw = DELIMITER_PATTERN.split(text);
        List<String> segments = new ArrayList<>();
        for (String s : raw) {
            String trimmed = s.trim();
            if (trimmed.length() >= 2 && !isPureNumeric(trimmed)) {
                segments.add(trimmed);
            }
        }
        if (segments.isEmpty() && !text.isBlank()) {
            segments.add(text.trim());
        }
        return segments;
    }

    public List<String> extractWords(String text) {
        Matcher matcher = WORD_PATTERN.matcher(text.toLowerCase());
        List<String> words = new ArrayList<>();
        while (matcher.find()) {
            String w = matcher.group();
            if (w.length() >= 2 && !isPureNumeric(w)) {
                words.add(w);
            }
        }
        return words;
    }

    public String cleanAlphanumeric(String s) {
        return NON_ALPHANUMERIC_PATTERN.matcher(s).replaceAll("").toLowerCase();
    }

    private boolean isPureNumeric(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
