package bd.vara.service;

import bd.vara.model.CommunityFareReport;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe service managing crowd-sourced Bangladesh commuter fare reports with local file persistence.
 */
public class CommunityFareService {

    private final CopyOnWriteArrayList<CommunityFareReport> reports = new CopyOnWriteArrayList<>();
    private final Path storagePath = Path.of("data", "community_fares.tsv");

    public CommunityFareService() {
        seedInitialReports();
        loadPersistedReports();
    }

    private void seedInitialReports() {
        reports.add(new CommunityFareReport(
                "seed-1", "মিরপুর ১০ গোলচত্বর", "ঢাকা বিশ্ববিদ্যালয় (টিএসসি)", "সিটি বাস (বিহঙ্গ)",
                15, true, "স্টুডেন্ট আইডি কার্ড দেখিয়ে হাফ ভাড়া ১৫ টাকা রেখেছে", "আজ সকাল ৯:২০"
        ));
        reports.add(new CommunityFareReport(
                "seed-2", "উত্তরা উত্তর", "মতিঝিল শাপলা চত্বর", "ঢাকা মেট্রোরেল",
                90, false, "র‍্যাপিড পাসে ১০% ছাড়ে ৯০ টাকায় ৩৩ মিনিটে পৌঁছেছি", "আজ সকাল ১০:০৫"
        ));
        reports.add(new CommunityFareReport(
                "seed-3", "ফার্মগেট", "বসুন্ধরা গেট (NSU)", "সিটি বাস (রাইদা/দেওয়ান)",
                15, true, "বসুন্ধরা গেট পর্যন্ত ছাত্র হাফ ভাড়া ১৫ টাকা", "গতকাল বিকাল ৪:৪০"
        ));
        reports.add(new CommunityFareReport(
                "seed-4", "ঢাকা", "কক্সবাজার", "বাংলাদেশ রেলওয়ে (কক্সবাজার এক্সপ্রেস)",
                695, false, "শোভন চেয়ার ৬৯৫ টাকা, সময়মতো পৌঁছেছে", "গতকাল রাত ১১:৩০"
        ));
    }

    private void loadPersistedReports() {
        if (!Files.exists(storagePath)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(storagePath, StandardCharsets.UTF_8);
            for (String line : lines) {
                String[] parts = line.split("\t");
                if (parts.length >= 8) {
                    reports.add(0, new CommunityFareReport(
                            parts[0],
                            parts[1],
                            parts[2],
                            parts[3],
                            Integer.parseInt(parts[4]),
                            Boolean.parseBoolean(parts[5]),
                            parts[6],
                            parts[7]
                    ));
                }
            }
        } catch (Exception ignored) {
        }
    }

    public List<CommunityFareReport> getRecentReports(int limit) {
        int end = Math.min(limit, reports.size());
        return Collections.unmodifiableList(new ArrayList<>(reports.subList(0, end)));
    }

    public CommunityFareReport addReport(
            String originBn,
            String destinationBn,
            String vehicleNameBn,
            int paidFare,
            boolean studentFare,
            String noteBn
    ) {
        String cleanOrigin = sanitize(originBn, "অজানা স্থান");
        String cleanDest = sanitize(destinationBn, "গন্তব্য");
        String cleanVehicle = sanitize(vehicleNameBn, "সিটি বাস");
        String cleanNote = sanitize(noteBn, studentFare ? "ছাত্র ভাড়া যাচাইকৃত" : "যাত্রী কর্তৃক যাচাইকৃত");
        int safeFare = Math.max(5, Math.min(25000, paidFare));

        CommunityFareReport report = new CommunityFareReport(
                "rep-" + UUID.randomUUID().toString().substring(0, 8),
                cleanOrigin,
                cleanDest,
                cleanVehicle,
                safeFare,
                studentFare,
                cleanNote,
                "এইমাত্র"
        );
        reports.add(0, report);
        persistReport(report);
        return report;
    }

    private void persistReport(CommunityFareReport r) {
        try {
            Files.createDirectories(storagePath.getParent());
            String row = String.join("\t",
                    r.id(), r.originBn(), r.destinationBn(), r.vehicleNameBn(),
                    String.valueOf(r.paidFare()), String.valueOf(r.studentFare()),
                    r.noteBn(), "সাম্প্রতিক") + System.lineSeparator();
            Files.writeString(storagePath, row, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }

    private String sanitize(String input, String fallback) {
        if (input == null || input.isBlank()) {
            return fallback;
        }
        String cleaned = input.replace("\t", " ").replace("\n", " ").replace("\r", " ").trim();
        return cleaned.length() > 120 ? cleaned.substring(0, 120) : cleaned;
    }
}
