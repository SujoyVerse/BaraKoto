package bd.vara.data;

import bd.vara.model.LocationPoint;
import bd.vara.util.JsonUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Authoritative Bangladesh Transport Fare Knowledge Base:
 * - Official DMTCL Dhaka Metro Rail MRT-6 16x16 station fare table
 * - Curated Intercity Bus (Non-AC & AC), Railway (Shovon & Snigdha), and Launch fares
 * - Real Dhaka City Bus operator matching by corridor
 * - Bridge toll & Padma/Jamuna corridor detection
 */
public final class BangladeshFareKnowledgeBase {

    /**
     * Official Dhaka Metro Rail MRT Line-6 station-to-station Single Journey Ticket (SJT) matrix in BDT.
     * Order (0..15): Uttara North, Uttara Center, Uttara South, Pallabi, Mirpur 11, Mirpur 10,
     * Kazipara, Shewrapara, Agargaon, Bijoy Sarani, Farmgate, Kawran Bazar,
     * Shahbagh, Dhaka University, Bangladesh Secretariat, Motijheel.
     */
    private static final int[][] MRT6_FARE_MATRIX = {
            // 0    1    2    3    4    5    6    7    8    9   10   11   12   13   14   15
            {  0,  20,  20,  30,  30,  40,  40,  50,  60,  60,  70,  80,  80,  90,  90, 100}, // 0 Uttara North
            { 20,   0,  20,  20,  30,  30,  40,  40,  50,  60,  60,  70,  80,  80,  90,  90}, // 1 Uttara Center
            { 20,  20,   0,  20,  20,  30,  30,  40,  40,  50,  60,  60,  70,  70,  80,  90}, // 2 Uttara South
            { 30,  20,  20,   0,  20,  20,  20,  30,  30,  40,  50,  50,  60,  60,  70,  80}, // 3 Pallabi
            { 30,  30,  20,  20,   0,  20,  20,  20,  30,  40,  40,  50,  50,  60,  60,  70}, // 4 Mirpur 11
            { 40,  30,  30,  20,  20,   0,  20,  20,  20,  30,  40,  40,  50,  50,  60,  60}, // 5 Mirpur 10
            { 40,  40,  30,  20,  20,  20,   0,  20,  20,  30,  30,  40,  40,  50,  50,  60}, // 6 Kazipara
            { 50,  40,  40,  30,  20,  20,  20,   0,  20,  20,  30,  30,  40,  40,  50,  50}, // 7 Shewrapara
            { 60,  50,  40,  30,  30,  20,  20,  20,   0,  20,  20,  30,  30,  40,  40,  50}, // 8 Agargaon
            { 60,  60,  50,  40,  40,  30,  30,  20,  20,   0,  20,  20,  30,  30,  40,  40}, // 9 Bijoy Sarani
            { 70,  60,  60,  50,  40,  40,  30,  30,  20,  20,   0,  20,  20,  30,  30,  40}, // 10 Farmgate
            { 80,  70,  60,  50,  50,  40,  40,  30,  30,  20,  20,   0,  20,  20,  30,  30}, // 11 Kawran Bazar
            { 80,  80,  70,  60,  50,  50,  40,  40,  30,  30,  20,  20,   0,  20,  20,  30}, // 12 Shahbagh
            { 90,  80,  70,  60,  60,  50,  50,  40,  40,  30,  30,  20,  20,   0,  20,  20}, // 13 Dhaka University
            { 90,  90,  80,  70,  60,  60,  50,  50,  40,  40,  30,  30,  20,  20,   0,  20}, // 14 Secretariat
            {100,  90,  90,  80,  70,  60,  60,  50,  50,  40,  40,  30,  30,  20,  20,   0}  // 15 Motijheel
    };

    private static final String[] MRT6_STATION_NAMES_BN = {
            "উত্তরা উত্তর", "উত্তরা সেন্টার", "উত্তরা দক্ষিণ", "পল্লবী",
            "মিরপুর ১১", "মিরপুর ১০", "কাজীপাড়া", "শেওড়াপাড়া",
            "আগারগাঁও", "বিজয় সরণি", "ফার্মগেট", "কারওয়ান বাজার",
            "শাহবাগ", "ঢাকা বিশ্ববিদ্যালয়", "বাংলাদেশ সচিবালয়", "মতিঝিল"
    };

    public static List<double[]> getMetroViaductTrack(int fromStationIdx, int toStationIdx) {
        return DhakaMetroTrackData.getExactSegmentTrack(fromStationIdx, toStationIdx);
    }

    public record CuratedIntercityTariff(
            int nonAcBus,
            int acBus,
            int trainShovon,
            int trainSnigdha,
            int launchDeck,
            int launchCabin,
            List<String> busOperators,
            List<String> trainNames,
            List<String> launchNames
    ) {}

    public record QuickRoutePreset(
            String labelBn,
            String tagBn,
            String originId,
            String destinationId
    ) implements JsonUtil.JsonSerializable {
        @Override
        public String toJson() {
            return "{"
                    + "\"labelBn\":" + JsonUtil.quote(labelBn) + ","
                    + "\"tagBn\":" + JsonUtil.quote(tagBn) + ","
                    + "\"originId\":" + JsonUtil.quote(originId) + ","
                    + "\"destinationId\":" + JsonUtil.quote(destinationId)
                    + "}";
        }
    }

    private static final Map<String, CuratedIntercityTariff> CURATED_CORRIDORS = new HashMap<>();

    private static final Set<String> SOUTH_WEST_PADMA_DIVISIONS = Set.of("বরিশাল", "খুলনা");
    private static final Set<String> SOUTH_PADMA_DISTRICTS = Set.of("ফরিদপুর", "গোপালগঞ্জ", "মাদারীপুর", "শরীয়তপুর", "রাজবাড়ী");
    private static final Set<String> NORTH_JAMUNA_DIVISIONS = Set.of("রাজশাহী", "রংপুর");

    static {
        // Curated real-world market & official Bangladesh intercity ticket prices (in BDT)
        registerCorridor("ঢাকা", "চট্টগ্রাম", new CuratedIntercityTariff(
                680, 1450, 405, 777, 0, 0,
                List.of("গ্রিন লাইন", "সোহাগ পরিবহন", "হানিফ এন্টারপ্রাইজ", "শ্যামলী", "সৌদিয়া", "ইউনিক"),
                List.of("সুবর্ণ এক্সপ্রেস", "সোনার বাংলা এক্সপ্রেস", "মহানগর প্রভাতী", "তূর্ণা নিশীথা"),
                List.of()
        ));
        registerCorridor("ঢাকা", "কক্সবাজার", new CuratedIntercityTariff(
                1100, 2100, 695, 1325, 0, 0,
                List.of("গ্রিন লাইন", "সেন্টমার্টিন হুন্দাই", "সোহাগ", "হানিফ", "শ্যামলী", "এস আলম"),
                List.of("কক্সবাজার এক্সপ্রেস", "পর্যটক এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "সিলেট", new CuratedIntercityTariff(
                700, 1400, 375, 719, 0, 0,
                List.of("এনা পরিবহন", "গ্রিন লাইন", "হানিফ", "শ্যামলী", "লন্ডন এক্সপ্রেস"),
                List.of("পারাবত এক্সপ্রেস", "উপবন এক্সপ্রেস", "জয়ন্তিকা এক্সপ্রেস", "কালনী এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "রাজশাহী", new CuratedIntercityTariff(
                690, 1300, 405, 777, 0, 0,
                List.of("দেশ ট্রাভেলস", "ন্যাশনাল ট্রাভেলস", "গ্রামীণ ট্রাভেলস", "হানিফ"),
                List.of("সিল্কসিটি এক্সপ্রেস", "পদ্মা এক্সপ্রেস", "ধূমকেতু এক্সপ্রেস", "বনলতা এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "খুলনা", new CuratedIntercityTariff(
                750, 1400, 500, 960, 0, 0,
                List.of("সোহাগ পরিবহন", "গ্রিন লাইন", "টুঙ্গিপাড়া এক্সপ্রেস", "হানিফ", "ঈগল পরিবহন"),
                List.of("জাহানাবাদ এক্সপ্রেস", "সুন্দরবন এক্সপ্রেস", "চিত্রা এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "বরিশাল", new CuratedIntercityTariff(
                600, 1150, 0, 0, 400, 1400,
                List.of("সাকুরা পরিবহন", "গ্রিন লাইন", "হানিফ", "ইসলাম পরিবহন", "ব্যাপারী পরিবহন"),
                List.of(),
                List.of("সুন্দরবন নেভিগেশন", "সুরভী লঞ্চ", "পারাবত", "এমভি মানামী", "কীর্তনখোলা")
        ));
        registerCorridor("ঢাকা", "রংপুর", new CuratedIntercityTariff(
                850, 1550, 585, 1121, 0, 0,
                List.of("নাবিল পরিবহন", "এস আর ট্রাভেলস", "হানিফ", "এনা", "শ্যামলী"),
                List.of("রংপুর এক্সপ্রেস", "কুড়িগ্রাম এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "ময়মনসিংহ", new CuratedIntercityTariff(
                320, 550, 160, 305, 0, 0,
                List.of("এনা পরিবহন", "সৌখিন পরিবহন", "আলম এশিয়া"),
                List.of("তিস্তা এক্সপ্রেস", "অগ্নিবীণা এক্সপ্রেস", "ব্রহ্মপুত্র এক্সপ্রেস", "হাওর এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "কুমিল্লা", new CuratedIntercityTariff(
                280, 450, 185, 355, 0, 0,
                List.of("তিশা প্লাস", "এশিয়া লাইন", "রয়েল কোচ (এসি)", "মায়ামী এয়ারকন"),
                List.of("মহানগর গোধূলী", "উপকূল এক্সপ্রেস", "তূর্ণা এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "বগুড়া", new CuratedIntercityTariff(
                550, 1100, 415, 795, 0, 0,
                List.of("এস আর ট্রাভেলস", "শ্যামলী", "হানিফ", "নাবিল", "শাহ ফতেহ আলী"),
                List.of("লালমনি এক্সপ্রেস", "রংপুর এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "চাঁদপুর", new CuratedIntercityTariff(
                320, 500, 0, 0, 220, 800,
                List.of("পদ্মা এক্সপ্রেস বাস", "আল আরাফাহ"),
                List.of(),
                List.of("এমভি সোনার তরী", "ময়ূর-৭", "ঈগল লঞ্চ", "রফরফ")
        ));
        registerCorridor("ঢাকা", "পটুয়াখালী", new CuratedIntercityTariff(
                750, 1350, 0, 0, 500, 1600,
                List.of("সাকুরা পরিবহন", "গ্রিন লাইন", "হানিফ", "ইউনিক"),
                List.of(),
                List.of("এমভি সুন্দরবন", "এমভি সাত্তার খান", "এ আর খান")
        ));
        registerCorridor("ঢাকা", "ভোলা", new CuratedIntercityTariff(
                680, 1200, 0, 0, 380, 1300,
                List.of("ইলিশা ফেরি বাস সার্ভিস"),
                List.of(),
                List.of("গ্রিন লাইন ওয়াটারওয়েজ", "এমভি কর্ণফুলী", "তাসরিফ লঞ্চ")
        ));
        registerCorridor("ঢাকা", "দিনাজপুর", new CuratedIntercityTariff(
                900, 1650, 560, 1070, 0, 0,
                List.of("নাবিল পরিবহন", "হানিফ এন্টারপ্রাইজ", "শ্যামলী", "বাবলু এন্টারপ্রাইজ"),
                List.of("একতা এক্সপ্রেস", "দ্রুতযান এক্সপ্রেস", "পঞ্চগড় এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "যশোর", new CuratedIntercityTariff(
                650, 1300, 455, 870, 0, 0,
                List.of("সোহাগ পরিবহন", "গ্রিন লাইন", "হানিফ", "ঈগল পরিবহন"),
                List.of("বেনাপোল এক্সপ্রেস", "সুন্দরবন এক্সপ্রেস", "রূপসী বাংলা"),
                List.of()
        ));
        registerCorridor("ঢাকা", "নোয়াখালী", new CuratedIntercityTariff(
                480, 800, 265, 510, 0, 0,
                List.of("একুশে এক্সপ্রেস", "হিমাচল এক্সপ্রেস", "লাল সবুজ পরিবহন"),
                List.of("উপকূল এক্সপ্রেস"),
                List.of()
        ));
        registerCorridor("ঢাকা", "বান্দরবান", new CuratedIntercityTariff(
                950, 1800, 0, 0, 0, 0,
                List.of("শ্যামলী পরিবহন", "সৌদিয়া", "হানিফ", "সেন্টমার্টিন হুন্দাই"),
                List.of(),
                List.of()
        ));
        registerCorridor("ঢাকা", "রাঙ্গামাটি", new CuratedIntercityTariff(
                900, 1750, 0, 0, 0, 0,
                List.of("শ্যামলী পরিবহন", "হানিফ", "ইউনিক", "ডলফিন"),
                List.of(),
                List.of()
        ));
    }

    private BangladeshFareKnowledgeBase() {
    }

    private static void registerCorridor(String distA, String distB, CuratedIntercityTariff tariff) {
        CURATED_CORRIDORS.put(distA + "::" + distB, tariff);
        CURATED_CORRIDORS.put(distB + "::" + distA, tariff);
    }

    public static CuratedIntercityTariff lookupIntercityCorridor(String originDistrictBn, String destDistrictBn) {
        if (originDistrictBn == null || destDistrictBn == null) {
            return null;
        }
        return CURATED_CORRIDORS.get(originDistrictBn.trim() + "::" + destDistrictBn.trim());
    }

    public static int getMetroFare(int fromIndex, int toIndex) {
        if (fromIndex < 0 || fromIndex >= MRT6_FARE_MATRIX.length
                || toIndex < 0 || toIndex >= MRT6_FARE_MATRIX.length
                || fromIndex == toIndex) {
            return 0;
        }
        return MRT6_FARE_MATRIX[fromIndex][toIndex];
    }

    public static String getMetroStationNameBn(int index) {
        if (index >= 0 && index < MRT6_STATION_NAMES_BN.length) {
            return MRT6_STATION_NAMES_BN[index];
        }
        return "মেট্রো স্টেশন";
    }

    public static boolean crossesPadmaBridge(LocationPoint a, LocationPoint b) {
        boolean aSouthWest = isSouthWestOfPadma(a);
        boolean bSouthWest = isSouthWestOfPadma(b);
        return aSouthWest != bSouthWest;
    }

    public static boolean crossesJamunaBridge(LocationPoint a, LocationPoint b) {
        boolean aNorth = NORTH_JAMUNA_DIVISIONS.contains(a.divisionBn());
        boolean bNorth = NORTH_JAMUNA_DIVISIONS.contains(b.divisionBn());
        return aNorth != bNorth;
    }

    private static boolean isSouthWestOfPadma(LocationPoint p) {
        return SOUTH_WEST_PADMA_DIVISIONS.contains(p.divisionBn())
                || SOUTH_PADMA_DISTRICTS.contains(p.districtBn());
    }

    /**
     * Suggests actual Dhaka City Bus operators serving the given origin-destination pair.
     */
    public static List<String> suggestCityBusOperators(LocationPoint origin, LocationPoint dest) {
        if (!"ঢাকা".equals(origin.districtBn()) && !"গাজীপুর".equals(origin.districtBn()) && !"নারায়ণগঞ্জ".equals(origin.districtBn())) {
            if ("চট্টগ্রাম".equals(origin.districtBn()) || "চট্টগ্রাম".equals(dest.districtBn())) {
                return List.of("চট্টগ্রাম সিটি বাস (বিআরটিসি)", "মেট্রো সার্ভিস", "টাউন সার্ভিস ১০ নং");
            }
            return List.of("বিআরটিসি সিটি সার্ভিস", "স্থানীয় টাউন বাস");
        }

        String combined = (origin.nameEn() + " " + dest.nameEn()).toLowerCase();
        List<String> buses = new ArrayList<>();
        buses.add("বিআরটিসি (হাফ ভাড়া প্রযোজ্য)");

        if (combined.contains("uttara") || combined.contains("airport") || combined.contains("kuril")) {
            if (combined.contains("jatrabari") || combined.contains("sayedabad") || combined.contains("rampura") || combined.contains("badda")) {
                buses.add("রাইদা পরিবহন");
                buses.add("ভিক্টর ক্লাসিক");
                buses.add("অছিম পরিবহন");
                buses.add("তুরাগ");
            } else if (combined.contains("motijheel") || combined.contains("shahbagh") || combined.contains("farmgate")) {
                buses.add("বিআরটিসি আর্টিকুলেটেড");
                buses.add("গাজীপুর পরিবহন");
                buses.add("বলাকা");
            } else if (combined.contains("mirpur")) {
                buses.add("প্রজাপতি পরিবহন");
                buses.add("বসুমতি");
            }
        }
        if (combined.contains("mirpur") || combined.contains("pallabi") || combined.contains("kazipara") || combined.contains("shewrapara")) {
            if (combined.contains("motijheel") || combined.contains("shahbagh") || combined.contains("farmgate") || combined.contains("du")) {
                buses.add("বিহঙ্গ পরিবহন");
                buses.add("মিরপুর লিংক");
                buses.add("শিকড় পরিবহন");
                buses.add("বিকল্প অটো সার্ভিস");
            }
            if (combined.contains("azimpur") || combined.contains("new market") || combined.contains("science lab")) {
                buses.add("মিরপুর লিংক");
                buses.add("বিহঙ্গ");
                buses.add("সেফটি পরিবহন");
            }
            if (combined.contains("badda") || combined.contains("bashundhara") || combined.contains("rampura")) {
                buses.add("অছিম পরিবহন");
                buses.add("আলিফ (রুট ২)");
                buses.add("নূর-এ-মক্কা");
            }
        }
        if (combined.contains("savar") || combined.contains("jahangirnagar") || combined.contains("gabtoli") || combined.contains("shyamoli")) {
            buses.add("মৌমিতা পরিবহন");
            buses.add("ঠিকানা এক্সপ্রেস");
            buses.add("লাব্বাইক");
            buses.add("ওয়েলকাম");
        }
        if (combined.contains("dhanmondi") || combined.contains("science lab") || combined.contains("new market") || combined.contains("mohammadpur")) {
            buses.add("দেওয়ান পরিবহন");
            buses.add("রমজান পরিবহন");
            buses.add("তরঙ্গ প্লাস");
        }

        if (buses.size() == 1) {
            buses.add("দেওয়ান পরিবহন");
            buses.add("ভিক্টর ক্লাসিক");
            buses.add("মিরপুর লিংক");
        }
        return buses.size() > 5 ? buses.subList(0, 5) : buses;
    }

    public static List<QuickRoutePreset> getPopularPresets() {
        return List.of(
                new QuickRoutePreset("মিরপুর ১০ → ঢাকা বিশ্ববিদ্যালয়", "সরাসরি বাস ও মেট্রো", "dhk-mirpur-10", "dhk-du-tsc"),
                new QuickRoutePreset("মতিঝিল → চিটাগাং রোড / মেঘনা ঘাট", "হিমালয় / বোরাক / স্বদেশ", "dhk-motijheel", "nyg-meghnaghat"),
                new QuickRoutePreset("ধানমন্ডি ১৫ → উত্তরা উত্তর", "বাস ট্রান্সফার রুট", "dhk-dhanmondi-15", "dhk-uttara-north"),
                new QuickRoutePreset("মিরপুর ১০ → ইস্ট ওয়েস্ট (EWU)", "বাস + বাকি পথ রিকশা", "dhk-mirpur-10", "dhk-ewu"),
                new QuickRoutePreset("ফার্মগেট → বসুন্ধরা (NSU)", "বাস + ক্যাম্পাস রিকশা", "dhk-farmgate", "dhk-nsu"),
                new QuickRoutePreset("মোহাম্মদপুর → বসুন্ধরা গেট", "২-বাস পরিবর্তন", "dhk-mohammadpur", "dhk-bashundhara"),
                new QuickRoutePreset("উত্তরা উত্তর → মতিঝিল", "মেট্রো ও সিটি", "dhk-uttara-north", "dhk-motijheel"),
                new QuickRoutePreset("ঢাকা → সাজেক ভ্যালি", "কোচ + চান্দের গাড়ি", "dist-dhaka", "tour-sajek"),
                new QuickRoutePreset("ঢাকা → চট্টগ্রাম (ট্রেন ও বাস)", "সরকারি রেল ও কোচ", "dist-dhaka", "dist-chattogram"),
                new QuickRoutePreset("ঢাকা → কক্সবাজার", "দূরপাল্লা", "dist-dhaka", "dist-coxsbazar"),
                new QuickRoutePreset("সদরঘাট → বরিশাল", "নৌ ও পদ্মা সেতু", "dhk-sadarghat", "dist-barishal")
        );
    }
}
