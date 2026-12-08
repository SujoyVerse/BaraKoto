package bd.vara.data;

import bd.vara.model.BusRouteLine;
import bd.vara.model.BusRouteLine.BusSegmentDetail;
import bd.vara.model.LocationPoint;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Comprehensive database of 70+ Dhaka Metropolitan, Flyover, Signboard–Chittagong Road–Meghna Ghat,
 * Narayanganj, Bhulta–Gausia, Demra, Keraniganj, Savar, Gazipur–Chandra, and Chattogram City Bus lines
 * with ordered stoppages.
 */
public class BangladeshBusRouteRepository {

    private final BangladeshLocationRepository locationRepo;
    private final List<BusRouteLine> busLines;
    private final Set<String> activeBusStopIds;

    public BangladeshBusRouteRepository(BangladeshLocationRepository locationRepo) {
        this.locationRepo = locationRepo;
        List<BusRouteLine> lines = new ArrayList<>(75);

        // =====================================================================
        // 1. MOTIJHEEL / GULISTAN / HANIF FLYOVER -> SHANIR AKHRA -> SIGNBOARD
        //    -> CHITTAGONG ROAD -> KANCHPUR -> MADANPUR -> SONARGAON -> MEGHNA GHAT / BHULTA
        // =====================================================================
        lines.add(new BusRouteLine("bus-himaloy", "হিমালয় ট্রান্সপোর্ট (হানিফ ফ্লাইওভার)",
                "মতিঝিল / গুলিস্তান ⇄ মেয়র হানিফ ফ্লাইওভার ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ কাঁচপুর ⇄ মদনপুর ⇄ মেঘনা ঘাট",
                "ফ্লাইওভার সিটিং সার্ভিস", true,
                List.of("dhk-motijheel", "dhk-paltan", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-rayerbag",
                        "dhk-matuail", "dhk-signboard", "dhk-sanarpar", "dhk-chittagong-road", "nyg-kanchpur",
                        "nyg-madanpur", "nyg-sonargaon", "nyg-meghnaghat")));

        lines.add(new BusRouteLine("bus-borak", "বোরাক এসি / নন-এসি পরিবহন",
                "পলাশী / গুলিস্তান / মতিঝিল ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ সোনারগাঁও ⇄ মেঘনা ঘাট",
                "এসি ও নন-এসি সিটিং", false,
                List.of("dhk-buet", "dhk-paltan", "dhk-motijheel", "dhk-jatrabari", "dhk-shanir-akhra",
                        "dhk-rayerbag", "dhk-matuail", "dhk-signboard", "dhk-sanarpar", "dhk-chittagong-road",
                        "nyg-kanchpur", "nyg-madanpur", "nyg-sonargaon", "nyg-meghnaghat")));

        lines.add(new BusRouteLine("bus-swadesh", "স্বদেশ পরিবহন",
                "গুলিস্তান / মতিঝিল ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ কাঁচপুর ⇄ মদনপুর ⇄ সোনারগাঁও",
                "সেমি-সিটিং সার্ভিস", true,
                List.of("dhk-paltan", "dhk-motijheel", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-rayerbag",
                        "dhk-matuail", "dhk-signboard", "dhk-sanarpar", "dhk-chittagong-road", "nyg-kanchpur",
                        "nyg-madanpur", "nyg-sonargaon")));

        lines.add(new BusRouteLine("bus-doel", "দোয়েল পরিবহন",
                "গুলিস্তান / মতিঝিল ⇄ যাত্রাবাড়ী ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ কাঁচপুর ⇄ সোনারগাঁও",
                "সিটিং সার্ভিস", true,
                List.of("dhk-paltan", "dhk-motijheel", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-signboard",
                        "dhk-chittagong-road", "nyg-kanchpur", "nyg-madanpur", "nyg-sonargaon")));

        lines.add(new BusRouteLine("bus-meghla", "মেঘলা ট্রান্সপোর্ট",
                "গুলিস্তান / মতিঝিল ⇄ সায়েদাবাদ ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ কাঁচপুর ⇄ ভুলতা গাউছিয়া",
                "সিটিং ও লোকাল", true,
                List.of("dhk-paltan", "dhk-motijheel", "dhk-sayedabad", "dhk-jatrabari", "dhk-shanir-akhra",
                        "dhk-rayerbag", "dhk-matuail", "dhk-signboard", "dhk-sanarpar", "dhk-chittagong-road",
                        "nyg-kanchpur", "nyg-bhulta-gausia")));

        lines.add(new BusRouteLine("bus-shrabon", "শ্রাবণ পরিবহন",
                "গুলিস্তান / মতিঝিল ⇄ সায়েদাবাদ ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ কাঁচপুর ⇄ মদনপুর",
                "লোকাল ও সেমি-সিটিং", true,
                List.of("dhk-paltan", "dhk-motijheel", "dhk-sayedabad", "dhk-jatrabari", "dhk-shanir-akhra",
                        "dhk-rayerbag", "dhk-matuail", "dhk-signboard", "dhk-chittagong-road", "nyg-kanchpur",
                        "nyg-madanpur")));

        lines.add(new BusRouteLine("bus-meshkat", "মেশকাত / রজনীগন্ধা পরিবহন",
                "মোহাম্মদপুর / ধানমন্ডি ২৭ ⇄ শাহবাগ ⇄ গুলিস্তান ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ কাঁচপুর",
                "সিটিং সার্ভিস", true,
                List.of("dhk-mohammadpur", "dhk-dhanmondi-27", "dhk-kalabagan", "dhk-sciencelab", "dhk-shahbagh",
                        "dhk-paltan", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-rayerbag", "dhk-matuail",
                        "dhk-signboard", "dhk-chittagong-road", "nyg-kanchpur")));

        lines.add(new BusRouteLine("bus-glory-bhulta", "গ্লোরী এক্সপ্রেস (ভুলতা গাউছিয়া)",
                "গুলিস্তান / মতিঝিল ⇄ যাত্রাবাড়ী ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ কাঁচপুর ⇄ ভুলতা গাউছিয়া",
                "সিটিং সার্ভিস", true,
                List.of("dhk-paltan", "dhk-motijheel", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-signboard",
                        "dhk-chittagong-road", "nyg-kanchpur", "nyg-bhulta-gausia")));

        // =====================================================================
        // 2. DHAKA -> SIGNBOARD -> JALKURI / CHASHARA (NARAYANGANJ) & CHITTAGONG ROAD
        // =====================================================================
        lines.add(new BusRouteLine("bus-utshab", "উৎসব পরিবহন (হানিফ ফ্লাইওভার)",
                "গুলিস্তান / মতিঝিল ⇄ হানিফ ফ্লাইওভার ⇄ সাইনবোর্ড ⇄ জালকুড়ি ⇄ নারায়ণগঞ্জ (চাষাড়া)",
                "ফ্লাইওভার সিটিং সার্ভিস", false,
                List.of("dhk-paltan", "dhk-motijheel", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-signboard",
                        "nyg-jalkuri", "dist-narayanganj")));

        lines.add(new BusRouteLine("bus-bandhan", "বন্ধন পরিবহন (হানিফ ফ্লাইওভার)",
                "গুলিস্তান / মতিঝিল ⇄ হানিফ ফ্লাইওভার ⇄ সাইনবোর্ড ⇄ জালকুড়ি ⇄ নারায়ণগঞ্জ (চাষাড়া)",
                "ফ্লাইওভার সিটিং সার্ভিস", false,
                List.of("dhk-paltan", "dhk-motijheel", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-signboard",
                        "nyg-jalkuri", "dist-narayanganj")));

        lines.add(new BusRouteLine("bus-shitol", "শীতল ট্রান্সপোর্ট (এসি বাস)",
                "গুলিস্তান / মতিঝিল ⇄ হানিফ ফ্লাইওভার ⇄ সাইনবোর্ড ⇄ জালকুড়ি ⇄ নারায়ণগঞ্জ (চাষাড়া)",
                "এসি সিটিং সার্ভিস", false,
                List.of("dhk-paltan", "dhk-motijheel", "dhk-jatrabari", "dhk-signboard", "nyg-jalkuri",
                        "dist-narayanganj")));

        lines.add(new BusRouteLine("bus-brtc-narayanganj", "বিআরটিসি (গুলিস্তান–নারায়ণগঞ্জ এসি/দোতলা)",
                "পল্টন / মতিঝিল ⇄ যাত্রাবাড়ী ⇄ সাইনবোর্ড ⇄ জালকুড়ি ⇄ নারায়ণগঞ্জ (চাষাড়া)",
                "সরকারি সার্ভিস (৫০% ছাত্র ছাড়)", true,
                List.of("dhk-paltan", "dhk-motijheel", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-signboard",
                        "nyg-jalkuri", "dist-narayanganj")));

        lines.add(new BusRouteLine("bus-brtc-madanpur", "বিআরটিসি (সাভার/গাবতলী–মদনপুর)",
                "সাভার ⇄ গাবতলী ⇄ ফার্মগেট ⇄ গুলিস্তান ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ কাঁচপুর ⇄ মদনপুর",
                "সরকারি আর্টিকুলেটেড (৫০% ছাত্র ছাড়)", true,
                List.of("dhk-savar", "dhk-hemayetpur", "dhk-gabtoli", "dhk-technical", "dhk-shyamoli",
                        "dhk-farmgate", "dhk-shahbagh", "dhk-paltan", "dhk-sayedabad", "dhk-jatrabari",
                        "dhk-shanir-akhra", "dhk-rayerbag", "dhk-matuail", "dhk-signboard", "dhk-sanarpar",
                        "dhk-chittagong-road", "nyg-kanchpur", "nyg-madanpur")));

        lines.add(new BusRouteLine("bus-manjil", "মঞ্জিল এক্সপ্রেস",
                "আব্দুল্লাহপুর / উত্তরা ⇄ মহাখালী ⇄ মগবাজার ⇄ গুলিস্তান ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড",
                "সিটিং ও লোকাল", true,
                List.of("dhk-abdullahpur", "dhk-uttara-housebuilding", "dhk-airport", "dhk-kuril", "dhk-banani",
                        "dhk-mohakhali", "dhk-moghbazar", "dhk-malibagh", "dhk-kakrail", "dhk-paltan",
                        "dhk-sayedabad", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-rayerbag", "dhk-matuail",
                        "dhk-signboard", "dhk-sanarpar", "dhk-chittagong-road")));

        lines.add(new BusRouteLine("bus-himachal", "হিমাচল / শুভেচ্ছা পরিবহন",
                "মিরপুর ১২ ⇄ মিরপুর ১০ ⇄ ফার্মগেট ⇄ গুলিস্তান ⇄ সাইনবোর্ড ⇄ জালকুড়ি ⇄ নারায়ণগঞ্জ",
                "সিটিং ও লোকাল", true,
                List.of("dhk-mirpur-12", "dhk-pallabi", "dhk-mirpur-10", "dhk-agargaon", "dhk-farmgate",
                        "dhk-shahbagh", "dhk-paltan", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-signboard",
                        "nyg-jalkuri", "dist-narayanganj")));

        lines.add(new BusRouteLine("bus-asian-shitalakkha", "আসিয়ান / শীতলক্ষ্যা পরিবহন",
                "যাত্রাবাড়ী ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ সিদ্ধিরগঞ্জ আদমজী ⇄ নারায়ণগঞ্জ",
                "লোকাল ও সেমি-সিটিং", true,
                List.of("dhk-jatrabari", "dhk-shanir-akhra", "dhk-rayerbag", "dhk-matuail", "dhk-signboard",
                        "dhk-sanarpar", "dhk-chittagong-road", "nyg-adamjee", "dist-narayanganj")));

        lines.add(new BusRouteLine("bus-nilachol", "নীলাচল পরিবহন",
                "নবীনগর / সাভার ⇄ গাবতলী ⇄ ফার্মগেট ⇄ মতিঝিল ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড",
                "সিটিং ও লোকাল", true,
                List.of("dhk-nabinagar", "dhk-ju", "dhk-savar", "dhk-hemayetpur", "dhk-gabtoli",
                        "dhk-shyamoli", "dhk-farmgate", "dhk-shahbagh", "dhk-paltan", "dhk-motijheel",
                        "dhk-jatrabari", "dhk-shanir-akhra", "dhk-rayerbag", "dhk-matuail", "dhk-signboard",
                        "dhk-chittagong-road")));

        // =====================================================================
        // 3. PRAGATI SARANI / UTTARA / GAZIPUR / BADDA / JATRABARI / SIGNBOARD / NARAYANGANJ
        // =====================================================================
        lines.add(new BusRouteLine("bus-raida", "রাইদা পরিবহন",
                "উত্তরা দিয়াবাড়ি ⇄ বাড্ডা ⇄ রামপুরা ⇄ যাত্রাবাড়ী ⇄ পোস্তগোলা", "সিটিং ও লোকাল", true,
                List.of("dhk-uttara-north", "dhk-uttara-housebuilding", "dhk-airport", "dhk-khilkhet",
                        "dhk-kuril", "dhk-bashundhara", "dhk-notun-bazar", "dhk-badda", "dhk-bracu",
                        "dhk-rampura", "dhk-malibagh", "dhk-khilgaon", "dhk-sayedabad", "dhk-jatrabari", "dhk-postogola")));

        lines.add(new BusRouteLine("bus-victor", "ভিক্টর ক্লাসিক",
                "উত্তরা দিয়াবাড়ি ⇄ বাড্ডা ⇄ মালিবাগ ⇄ সদরঘাট", "লোকাল ও হাফ ভাড়া", true,
                List.of("dhk-uttara-north", "dhk-uttara-housebuilding", "dhk-airport", "dhk-khilkhet",
                        "dhk-kuril", "dhk-bashundhara", "dhk-notun-bazar", "dhk-badda", "dhk-bracu",
                        "dhk-rampura", "dhk-malibagh", "dhk-kakrail", "dhk-paltan", "dhk-jnu", "dhk-sadarghat")));

        lines.add(new BusRouteLine("bus-turag", "তুরাগ পরিবহন",
                "টঙ্গী / আব্দুল্লাহপুর ⇄ বাড্ডা ⇄ রামপুরা ⇄ যাত্রাবাড়ী", "লোকাল সার্ভিস", true,
                List.of("gzp-tongi", "dhk-abdullahpur", "dhk-uttara-housebuilding", "dhk-airport", "dhk-khilkhet",
                        "dhk-kuril", "dhk-bashundhara", "dhk-notun-bazar", "dhk-badda", "dhk-bracu",
                        "dhk-rampura", "dhk-malibagh", "dhk-sayedabad", "dhk-jatrabari")));

        lines.add(new BusRouteLine("bus-anabil", "অনাবিল সুপার / গ্রিন অনাবিল",
                "গাজীপুর চৌরাস্তা ⇄ উত্তরা ⇄ বাড্ডা ⇄ যাত্রাবাড়ী ⇄ সাইনবোর্ড ⇄ নারায়ণগঞ্জ (চাষাড়া)", "সিটিং ও লোকাল", true,
                List.of("dist-gazipur", "gzp-boardbazar", "gzp-tongi", "dhk-abdullahpur", "dhk-uttara-housebuilding",
                        "dhk-airport", "dhk-kuril", "dhk-bashundhara", "dhk-notun-bazar", "dhk-badda", "dhk-rampura",
                        "dhk-malibagh", "dhk-khilgaon", "dhk-sayedabad", "dhk-jatrabari", "dhk-shanir-akhra",
                        "dhk-rayerbag", "dhk-matuail", "dhk-signboard", "nyg-jalkuri", "dist-narayanganj")));

        lines.add(new BusRouteLine("bus-salsabil", "ছালছাবিল পরিবহন",
                "পোস্তগোলা ⇄ যাত্রাবাড়ী ⇄ রামপুরা ⇄ বাড্ডা ⇄ উত্তরা ⇄ টঙ্গী ⇄ গাজীপুর চৌরাস্তা", "সিটিং ও লোকাল", true,
                List.of("dhk-postogola", "dhk-jatrabari", "dhk-sayedabad", "dhk-khilgaon", "dhk-malibagh",
                        "dhk-rampura", "dhk-badda", "dhk-notun-bazar", "dhk-bashundhara", "dhk-kuril",
                        "dhk-khilkhet", "dhk-airport", "dhk-uttara-housebuilding", "dhk-abdullahpur",
                        "gzp-tongi", "gzp-boardbazar", "dist-gazipur")));

        lines.add(new BusRouteLine("bus-green-dhaka", "গ্রিন ঢাকা",
                "মতিঝিল ⇄ মালিবাগ ⇄ রামপুরা ⇄ বাড্ডা ⇄ বসুন্ধরা ⇄ বিমানবন্দর ⇄ আব্দুল্লাহপুর", "এসি ও নন-এসি সিটিং", false,
                List.of("dhk-motijheel", "dhk-paltan", "dhk-kakrail", "dhk-malibagh", "dhk-rampura",
                        "dhk-badda", "dhk-notun-bazar", "dhk-bashundhara", "dhk-kuril", "dhk-khilkhet",
                        "dhk-airport", "dhk-uttara-housebuilding", "dhk-abdullahpur")));

        lines.add(new BusRouteLine("bus-probhati-banasree", "প্রভাতী বনশ্রী পরিবহন",
                "গুলিস্তান ⇄ কাকরাইল ⇄ রামপুরা ⇄ বাড্ডা ⇄ উত্তরা ⇄ টঙ্গী ⇄ গাজীপুর চৌরাস্তা", "সিটিং ও লোকাল", true,
                List.of("dhk-paltan", "dhk-kakrail", "dhk-malibagh", "dhk-rampura", "dhk-badda",
                        "dhk-notun-bazar", "dhk-kuril", "dhk-airport", "dhk-uttara-housebuilding",
                        "dhk-abdullahpur", "gzp-tongi", "gzp-boardbazar", "dist-gazipur")));

        lines.add(new BusRouteLine("bus-akash", "আকাশ পরিবহন",
                "টঙ্গী / উত্তরা ⇄ বাড্ডা ⇄ কাকরাইল ⇄ সদরঘাট", "লোকাল সার্ভিস", true,
                List.of("gzp-tongi", "dhk-abdullahpur", "dhk-uttara-housebuilding", "dhk-airport",
                        "dhk-kuril", "dhk-bashundhara", "dhk-notun-bazar", "dhk-badda", "dhk-rampura",
                        "dhk-malibagh", "dhk-kakrail", "dhk-paltan", "dhk-sadarghat")));

        lines.add(new BusRouteLine("bus-brtc-purbachal", "বিআরটিসি (কুড়িল–পূর্বাচল–ভুলতা গাউছিয়া)",
                "কুড়িল বিশ্বরোড ⇄ পূর্বাচল ৩০০ ফিট (কাঞ্চন ব্রিজ) ⇄ ভুলতা গাউছিয়া", "সরকারি শাটল (৫০% ছাত্র ছাড়)", true,
                List.of("dhk-kuril", "dhk-purbachal", "nyg-bhulta-gausia")));

        // =====================================================================
        // 4. MIRPUR / KALSHI / KURIL / BADDA / RAMPURA / DEMRA STAFF QUARTER
        // =====================================================================
        lines.add(new BusRouteLine("bus-achim", "অছিম পরিবহন",
                "গাবতলী ⇄ মিরপুর ১০ ⇄ বসুন্ধরা ⇄ রামপুরা ⇄ বনশ্রী ⇄ ডেমরা স্টাফ কোয়ার্টার", "লোকাল ও হাফ ভাড়া", true,
                List.of("dhk-gabtoli", "dhk-technical", "dhk-mirpur-1", "dhk-mirpur-2", "dhk-mirpur-10",
                        "dhk-mirpur-11", "dhk-pallabi", "dhk-kalshi", "dhk-ecb", "dhk-kuril",
                        "dhk-bashundhara", "dhk-notun-bazar", "dhk-badda", "dhk-bracu", "dhk-rampura",
                        "dhk-banasree", "dhk-demra-staff")));

        lines.add(new BusRouteLine("bus-rajdhani", "রাজধানী সুপার সার্ভিস",
                "সাভার / গাবতলী ⇄ মিরপুর ১০ ⇄ কুড়িল ⇄ বাড্ডা ⇄ বনশ্রী ⇄ ডেমরা স্টাফ কোয়ার্টার", "সিটিং ও লোকাল", true,
                List.of("dhk-savar", "dhk-hemayetpur", "dhk-gabtoli", "dhk-technical", "dhk-mirpur-1",
                        "dhk-mirpur-2", "dhk-mirpur-10", "dhk-kalshi", "dhk-ecb", "dhk-kuril",
                        "dhk-bashundhara", "dhk-notun-bazar", "dhk-badda", "dhk-rampura", "dhk-banasree",
                        "dhk-demra-staff")));

        lines.add(new BusRouteLine("bus-robrob", "রবরব পরিবহন",
                "গাবতলী ⇄ মিরপুর ১০ ⇄ মিরপুর ১৪ ⇄ বনানী ⇄ গুলশান ২/১ ⇄ বাড্ডা ⇄ বনশ্রী", "সিটিং সার্ভিস", true,
                List.of("dhk-gabtoli", "dhk-technical", "dhk-mirpur-1", "dhk-mirpur-2", "dhk-mirpur-10",
                        "dhk-mirpur-14", "dhk-kalshi", "dhk-ecb", "dhk-banani", "dhk-gulshan-2",
                        "dhk-gulshan-1", "dhk-badda", "dhk-rampura", "dhk-banasree")));

        lines.add(new BusRouteLine("bus-almakka", "আল-মক্কা পরিবহন",
                "মতিঝিল ⇄ মালিবাগ ⇄ মহাখালী ⇄ বনানী ⇄ কালশী ⇄ মিরপুর ১০ ⇄ মিরপুর ১", "সিটিং ও লোকাল", true,
                List.of("dhk-motijheel", "dhk-paltan", "dhk-kakrail", "dhk-malibagh", "dhk-moghbazar",
                        "dhk-mohakhali", "dhk-banani", "dhk-ecb", "dhk-kalshi", "dhk-mirpur-10",
                        "dhk-mirpur-2", "dhk-mirpur-1")));

        lines.add(new BusRouteLine("bus-nuremakka", "নূর-এ-মক্কা পরিবহন",
                "মিরপুর ১ ⇄ মিরপুর ১০ ⇄ বসুন্ধরা ⇄ রামপুরা ⇄ মালিবাগ", "লোকাল সার্ভিস", true,
                List.of("dhk-mirpur-1", "dhk-mirpur-2", "dhk-mirpur-10", "dhk-pallabi", "dhk-kalshi",
                        "dhk-ecb", "dhk-kuril", "dhk-bashundhara", "dhk-notun-bazar", "dhk-badda",
                        "dhk-bracu", "dhk-rampura", "dhk-malibagh")));

        lines.add(new BusRouteLine("bus-akik", "আকিক পরিবহন",
                "গাবতলী ⇄ মিরপুর ১/১০ ⇄ কুড়িল ⇄ বসুন্ধরা ⇄ নতুন বাজার / বাড্ডা", "লোকাল সার্ভিস", true,
                List.of("dhk-gabtoli", "dhk-technical", "dhk-mirpur-1", "dhk-mirpur-2", "dhk-mirpur-10",
                        "dhk-kalshi", "dhk-ecb", "dhk-kuril", "dhk-bashundhara", "dhk-notun-bazar", "dhk-badda")));

        lines.add(new BusRouteLine("bus-projapoti", "প্রজাপতি পরিবহন",
                "বসিলা / মোহাম্মদপুর ⇄ মিরপুর ১০ ⇄ ইসিবি ⇄ উত্তরা / আব্দুল্লাহপুর", "সিটিং ও লোকাল", true,
                List.of("dhk-bosila", "dhk-mohammadpur", "dhk-collegegate", "dhk-shyamoli", "dhk-kallyanpur",
                        "dhk-technical", "dhk-mirpur-1", "dhk-mirpur-2", "dhk-mirpur-10", "dhk-pallabi",
                        "dhk-kalshi", "dhk-ecb", "dhk-kuril", "dhk-khilkhet", "dhk-airport",
                        "dhk-uttara-housebuilding", "dhk-abdullahpur")));

        lines.add(new BusRouteLine("bus-basumati", "বসুমতি ট্রান্সপোর্ট",
                "গাবতলী ⇄ মিরপুর ১০ ⇄ ইসিবি ⇄ উত্তরা ⇄ টঙ্গী ⇄ গাজীপুর", "লোকাল ও সিটিং", true,
                List.of("dhk-gabtoli", "dhk-technical", "dhk-mirpur-1", "dhk-mirpur-2", "dhk-mirpur-10",
                        "dhk-pallabi", "dhk-kalshi", "dhk-ecb", "dhk-airport", "dhk-uttara-housebuilding",
                        "dhk-abdullahpur", "gzp-tongi", "gzp-boardbazar", "dist-gazipur")));

        lines.add(new BusRouteLine("bus-alif-banasree", "আলিফ পরিবহন (বনশ্রী রুট)",
                "মিরপুর ১ / শ্যামলী ⇄ আগারগাঁও ⇄ মহাখালী ⇄ বাড্ডা ⇄ বনশ্রী", "লোকাল সার্ভিস", true,
                List.of("dhk-mirpur-1", "dhk-technical", "dhk-kallyanpur", "dhk-shyamoli", "dhk-agargaon",
                        "dhk-bijoy-sarani", "dhk-mohakhali", "dhk-gulshan-1", "dhk-badda", "dhk-rampura", "dhk-banasree")));

        lines.add(new BusRouteLine("bus-itihash", "ইতিহাস পরিবহন",
                "মিরপুর ১৪ ⇄ মিরপুর ১০ ⇄ মিরপুর ১ ⇄ গাবতলী ⇄ সাভার ⇄ নবীনগর ⇄ চন্দ্রা", "সিটিং ও লোকাল", true,
                List.of("dhk-mirpur-14", "dhk-mirpur-10", "dhk-mirpur-2", "dhk-mirpur-1", "dhk-technical",
                        "dhk-gabtoli", "dhk-hemayetpur", "dhk-savar", "dhk-ju", "dhk-nabinagar", "gzp-chandra")));

        // =====================================================================
        // 5. MIRPUR / AGARGAON / FARMGATE / SHAHBAGH / MOTIJHEEL / SADARGHAT / KERANIGANJ
        // =====================================================================
        lines.add(new BusRouteLine("bus-shikor", "শিকড় পরিবহন",
                "মিরপুর ১২ ⇄ ফার্মগেট ⇄ শাহবাগ ⇄ মতিঝিল ⇄ যাত্রাবাড়ী", "সিটিং ও লোকাল", true,
                List.of("dhk-mirpur-12", "dhk-pallabi", "dhk-mirpur-11", "dhk-mirpur-10", "dhk-kazipara",
                        "dhk-shewrapara", "dhk-agargaon", "dhk-bijoy-sarani", "dhk-farmgate", "dhk-kawran-bazar",
                        "dhk-banglamotor", "dhk-shahbagh", "dhk-du-tsc", "dhk-secretariat", "dhk-paltan",
                        "dhk-motijheel", "dhk-jatrabari")));

        lines.add(new BusRouteLine("bus-bikolpo", "বিকল্প অটো সার্ভিস",
                "মিরপুর ১২ ⇄ ফার্মগেট ⇄ শাহবাগ ⇄ মতিঝিল", "সিটিং ও হাফ ভাড়া", true,
                List.of("dhk-mirpur-12", "dhk-pallabi", "dhk-mirpur-11", "dhk-mirpur-10", "dhk-kazipara",
                        "dhk-shewrapara", "dhk-agargaon", "dhk-bijoy-sarani", "dhk-farmgate", "dhk-kawran-bazar",
                        "dhk-banglamotor", "dhk-shahbagh", "dhk-du-tsc", "dhk-secretariat", "dhk-paltan", "dhk-motijheel")));

        lines.add(new BusRouteLine("bus-shatabdi", "শতাব্দী পরিবহন",
                "মিরপুর ১২ ⇄ আগারগাঁও ⇄ ফার্মগেট ⇄ শাহবাগ ⇄ মতিঝিল", "সিটিং সার্ভিস", true,
                List.of("dhk-mirpur-12", "dhk-pallabi", "dhk-mirpur-11", "dhk-mirpur-10", "dhk-kazipara",
                        "dhk-shewrapara", "dhk-agargaon", "dhk-bijoy-sarani", "dhk-farmgate", "dhk-kawran-bazar",
                        "dhk-shahbagh", "dhk-paltan", "dhk-motijheel")));

        lines.add(new BusRouteLine("bus-brtc-mirpur", "বিআরটিসি (মিরপুর–মতিঝিল)",
                "মিরপুর ১২ ⇄ আগারগাঁও ⇄ ফার্মগেট ⇄ মতিঝিল ⇄ কমলাপুর", "সরকারি দোতলা ও এসি (৫০% ছাত্র ছাড়)", true,
                List.of("dhk-mirpur-12", "dhk-pallabi", "dhk-mirpur-11", "dhk-mirpur-10", "dhk-kazipara",
                        "dhk-shewrapara", "dhk-agargaon", "dhk-farmgate", "dhk-kawran-bazar", "dhk-shahbagh",
                        "dhk-secretariat", "dhk-paltan", "dhk-motijheel", "dhk-kamalapur")));

        lines.add(new BusRouteLine("bus-bihanga-gulshan", "বিহঙ্গ পরিবহন (গুলশান রুট)",
                "মিরপুর ১২ ⇄ আগারগাঁও ⇄ মহাখালী ⇄ গুলশান ১ ⇄ নতুন বাজার", "লোকাল ও সিটিং", true,
                List.of("dhk-mirpur-12", "dhk-pallabi", "dhk-mirpur-11", "dhk-mirpur-10", "dhk-kazipara",
                        "dhk-shewrapara", "dhk-agargaon", "dhk-bijoy-sarani", "dhk-mohakhali", "dhk-gulshan-1",
                        "dhk-badda", "dhk-notun-bazar")));

        lines.add(new BusRouteLine("bus-bihanga-azimpur", "বিহঙ্গ পরিবহন (আজিমপুর রুট)",
                "মিরপুর ১২ ⇄ মিরপুর ১ ⇄ সায়েন্সল্যাব ⇄ নীলক্ষেত / আজিমপুর", "লোকাল ও হাফ ভাড়া", true,
                List.of("dhk-mirpur-12", "dhk-pallabi", "dhk-mirpur-11", "dhk-mirpur-10", "dhk-mirpur-2",
                        "dhk-mirpur-1", "dhk-technical", "dhk-kallyanpur", "dhk-shyamoli", "dhk-collegegate",
                        "dhk-asadgate", "dhk-dhanmondi-27", "dhk-kalabagan", "dhk-sciencelab", "dhk-newmarket", "dhk-azimpur")));

        lines.add(new BusRouteLine("bus-mirpurlink", "মিরপুর লিংক",
                "মিরপুর ১২ ⇄ মিরপুর ১০ ⇄ সায়েন্সল্যাব ⇄ আজিমপুর", "সিটিং ও লোকাল", true,
                List.of("dhk-mirpur-12", "dhk-pallabi", "dhk-mirpur-10", "dhk-mirpur-2", "dhk-mirpur-1",
                        "dhk-technical", "dhk-kallyanpur", "dhk-shyamoli", "dhk-asadgate", "dhk-dhanmondi-27",
                        "dhk-kalabagan", "dhk-sciencelab", "dhk-newmarket", "dhk-azimpur")));

        lines.add(new BusRouteLine("bus-dishari", "দিশারী পরিবহন",
                "মিরপুর চিড়িয়াখানা ⇄ মিরপুর ১ ⇄ ফার্মগেট ⇄ গুলিস্তান ⇄ বাবুবাজার ব্রিজ (কেরানীগঞ্জ)", "লোকাল ও সিটিং", true,
                List.of("dhk-zoo", "dhk-mirpur-1", "dhk-technical", "dhk-kallyanpur", "dhk-shyamoli",
                        "dhk-collegegate", "dhk-asadgate", "dhk-farmgate", "dhk-kawran-bazar", "dhk-banglamotor",
                        "dhk-shahbagh", "dhk-secretariat", "dhk-paltan", "dhk-keraniganj")));

        lines.add(new BusRouteLine("bus-tanjil", "তানজিল পরিবহন",
                "মিরপুর চিড়িয়াখানা ⇄ মিরপুর ১ ⇄ ফার্মগেট ⇄ গুলিস্তান ⇄ সদরঘাট", "লোকাল ও হাফ ভাড়া", true,
                List.of("dhk-zoo", "dhk-mirpur-1", "dhk-technical", "dhk-kallyanpur", "dhk-shyamoli",
                        "dhk-collegegate", "dhk-asadgate", "dhk-farmgate", "dhk-kawran-bazar", "dhk-banglamotor",
                        "dhk-shahbagh", "dhk-secretariat", "dhk-paltan", "dhk-jnu", "dhk-sadarghat")));

        lines.add(new BusRouteLine("bus-transilva", "ট্রান্সিল্ভা পরিবহন",
                "মিরপুর ১ ⇄ শ্যামলী ⇄ ধানমন্ডি ⇄ সায়েন্সল্যাব ⇄ মতিঝিল ⇄ যাত্রাবাড়ী", "সিটিং সার্ভিস", true,
                List.of("dhk-mirpur-1", "dhk-technical", "dhk-kallyanpur", "dhk-shyamoli", "dhk-collegegate",
                        "dhk-asadgate", "dhk-dhanmondi-27", "dhk-kalabagan", "dhk-sciencelab", "dhk-shahbagh",
                        "dhk-secretariat", "dhk-paltan", "dhk-motijheel", "dhk-sayedabad", "dhk-jatrabari")));

        lines.add(new BusRouteLine("bus-trust", "ট্রাস্ট ট্রান্সপোর্ট সার্ভিসেস",
                "মিরপুর ডিওএইচএস (ইসিবি) ⇄ মহাখালী ⇄ ফার্মগেট ⇄ শাহবাগ ⇄ মতিঝিল", "সিটিং সার্ভিস", true,
                List.of("dhk-mirpur-12", "dhk-kalshi", "dhk-ecb", "dhk-banani", "dhk-mohakhali",
                        "dhk-farmgate", "dhk-kawran-bazar", "dhk-shahbagh", "dhk-paltan", "dhk-motijheel")));

        lines.add(new BusRouteLine("bus-newvision", "নিউ ভিশন",
                "মিরপুর ১ ⇄ শ্যামলী ⇄ ফার্মগেট ⇄ শাহবাগ ⇄ মতিঝিল", "সিটিং ও লোকাল", true,
                List.of("dhk-mirpur-1", "dhk-technical", "dhk-kallyanpur", "dhk-shyamoli", "dhk-collegegate",
                        "dhk-asadgate", "dhk-farmgate", "dhk-kawran-bazar", "dhk-banglamotor", "dhk-shahbagh",
                        "dhk-secretariat", "dhk-paltan", "dhk-motijheel")));

        lines.add(new BusRouteLine("bus-ayatt", "আয়াত পরিবহন",
                "মিরপুর ১২ / পল্লবী ⇄ ফার্মগেট ⇄ কমলাপুর রেলস্টেশন", "সিটিং ও লোকাল", true,
                List.of("dhk-mirpur-12", "dhk-pallabi", "dhk-mirpur-10", "dhk-kazipara", "dhk-shewrapara",
                        "dhk-agargaon", "dhk-farmgate", "dhk-banglamotor", "dhk-moghbazar", "dhk-malibagh",
                        "dhk-kakrail", "dhk-motijheel", "dhk-kamalapur")));

        // =====================================================================
        // 6. DHANMONDI / AZIMPUR / MOHAMMADPUR / FARMGATE / BADDA / KURIL / DEMRA
        // =====================================================================
        lines.add(new BusRouteLine("bus-dewan", "দেওয়ান পরিবহন",
                "আজিমপুর / নীলক্ষেত ⇄ শাহবাগ ⇄ ফার্মগেট ⇄ মহাখালী ⇄ বাড্ডা ⇄ বসুন্ধরা / কুড়িল", "সিটিং ও হাফ ভাড়া", true,
                List.of("dhk-azimpur", "dhk-newmarket", "dhk-sciencelab", "dhk-shahbagh", "dhk-banglamotor",
                        "dhk-kawran-bazar", "dhk-farmgate", "dhk-mohakhali", "dhk-gulshan-1", "dhk-badda",
                        "dhk-notun-bazar", "dhk-bashundhara", "dhk-kuril")));

        lines.add(new BusRouteLine("bus-vip27", "ভিআইপি ২৭ (VIP 27)",
                "আজিমপুর ⇄ সায়েন্সল্যাব ⇄ ফার্মগেট ⇄ উত্তরা ⇄ টঙ্গী ⇄ গাজীপুর চৌরাস্তা", "সিটিং সার্ভিস", true,
                List.of("dhk-azimpur", "dhk-newmarket", "dhk-sciencelab", "dhk-kalabagan", "dhk-dhanmondi-27",
                        "dhk-farmgate", "dhk-mohakhali", "dhk-banani", "dhk-kuril", "dhk-khilkhet",
                        "dhk-airport", "dhk-uttara-housebuilding", "dhk-abdullahpur", "gzp-tongi",
                        "gzp-boardbazar", "dist-gazipur")));

        lines.add(new BusRouteLine("bus-winner", "উইনার ট্রান্সপোর্ট",
                "আজিমপুর ⇄ সায়েন্সল্যাব ⇄ কলাবাগান ⇄ মহাখালী ⇄ গুলশান ⇄ কুড়িল", "সিটিং ও লোকাল", true,
                List.of("dhk-azimpur", "dhk-newmarket", "dhk-sciencelab", "dhk-kalabagan", "dhk-dhanmondi-27",
                        "dhk-farmgate", "dhk-mohakhali", "dhk-gulshan-1", "dhk-gulshan-2", "dhk-notun-bazar",
                        "dhk-bashundhara", "dhk-kuril")));

        lines.add(new BusRouteLine("bus-ramzan", "রমজান পরিবহন",
                "গাবতলী / মোহাম্মদপুর ⇄ ধানমন্ডি ১৫ ⇄ সায়েন্সল্যাব ⇄ শাহবাগ ⇄ রামপুরা / বনশ্রী", "লোকাল ও হাফ ভাড়া", true,
                List.of("dhk-gabtoli", "dhk-shyamoli", "dhk-collegegate", "dhk-mohammadpur", "dhk-dhanmondi-27",
                        "dhk-dhanmondi-15", "dhk-sciencelab", "dhk-shahbagh", "dhk-kakrail", "dhk-malibagh",
                        "dhk-rampura", "dhk-banasree")));

        lines.add(new BusRouteLine("bus-tarangaplus", "তরঙ্গ প্লাস",
                "মোহাম্মদপুর / বসিলা ⇄ ধানমন্ডি ১৫ ⇄ শাহবাগ ⇄ মালিবাগ ⇄ বনশ্রী", "সিটিং ও লোকাল", true,
                List.of("dhk-bosila", "dhk-mohammadpur", "dhk-dhanmondi-27", "dhk-dhanmondi-15", "dhk-sciencelab",
                        "dhk-shahbagh", "dhk-kakrail", "dhk-moghbazar", "dhk-malibagh", "dhk-rampura", "dhk-banasree")));

        lines.add(new BusRouteLine("bus-swadhin", "স্বাধীন পরিবহন",
                "বসিলা / মোহাম্মদপুর ⇄ ফার্মগেট ⇄ মগবাজার ⇄ রামপুরা ⇄ বনশ্রী ⇄ ডেমরা স্টাফ কোয়ার্টার", "সিটিং ও লোকাল", true,
                List.of("dhk-bosila", "dhk-mohammadpur", "dhk-asadgate", "dhk-farmgate", "dhk-banglamotor",
                        "dhk-moghbazar", "dhk-malibagh", "dhk-rampura", "dhk-banasree", "dhk-demra-staff")));

        lines.add(new BusRouteLine("bus-mtcl", "এমটিসিএল / রাজা সিটি (মোহাম্মদপুর–মতিঝিল)",
                "বসিলা / মোহাম্মদপুর ⇄ আসাদগেট ⇄ সায়েন্সল্যাব ⇄ শাহবাগ ⇄ মতিঝিল ⇄ কমলাপুর", "লোকাল ও সিটিং", true,
                List.of("dhk-bosila", "dhk-mohammadpur", "dhk-asadgate", "dhk-dhanmondi-27", "dhk-kalabagan",
                        "dhk-sciencelab", "dhk-shahbagh", "dhk-du-tsc", "dhk-secretariat", "dhk-paltan",
                        "dhk-motijheel", "dhk-kamalapur")));

        lines.add(new BusRouteLine("bus-poristhan", "পরিস্থান পরিবহন",
                "বসিলা / মোহাম্মদপুর ⇄ ধানমন্ডি ১৫ ⇄ সায়েন্সল্যাব ⇄ গুলিস্তান ⇄ যাত্রাবাড়ী", "লোকাল সার্ভিস", true,
                List.of("dhk-bosila", "dhk-mohammadpur", "dhk-dhanmondi-15", "dhk-sciencelab", "dhk-shahbagh",
                        "dhk-paltan", "dhk-sayedabad", "dhk-jatrabari")));

        lines.add(new BusRouteLine("bus-malancha", "মালঞ্চ পরিবহন",
                "মোহাম্মদপুর ⇄ ধানমন্ডি ১৫ ⇄ সায়েন্সল্যাব ⇄ গুলিস্তান ⇄ দয়াগঞ্জ / ধূপখোলা", "লোকাল ও হাফ ভাড়া", true,
                List.of("dhk-mohammadpur", "dhk-dhanmondi-15", "dhk-sciencelab", "dhk-shahbagh",
                        "dhk-secretariat", "dhk-paltan", "dhk-dhupkhola")));

        lines.add(new BusRouteLine("bus-nagar-21", "ঢাকা নগর পরিবহন (রুট ২১)",
                "গাবতলী / মোহাম্মদপুর ⇄ সায়েন্সল্যাব ⇄ শাহবাগ ⇄ যাত্রাবাড়ী ⇄ সাইনবোর্ড ⇄ জালকুড়ি ⇄ নারায়ণগঞ্জ", "সরকারি ফ্র্যাঞ্চাইজি কাউন্টার বাস", true,
                List.of("dhk-gabtoli", "dhk-shyamoli", "dhk-mohammadpur", "dhk-dhanmondi-27", "dhk-sciencelab",
                        "dhk-shahbagh", "dhk-secretariat", "dhk-paltan", "dhk-motijheel", "dhk-sayedabad",
                        "dhk-jatrabari", "dhk-shanir-akhra", "dhk-signboard", "nyg-jalkuri", "dist-narayanganj")));

        lines.add(new BusRouteLine("bus-nagar-22", "ঢাকা নগর পরিবহন (রুট ২২ ও ২৬)",
                "গাবতলী / কদমতলী ⇄ সায়েন্সল্যাব ⇄ মতিঝিল ⇄ চিটাগাং রোড ⇄ ডেমরা স্টাফ কোয়ার্টার", "সরকারি ফ্র্যাঞ্চাইজি কাউন্টার বাস", true,
                List.of("dhk-gabtoli", "dhk-mohammadpur", "dhk-sciencelab", "dhk-shahbagh", "dhk-paltan",
                        "dhk-motijheel", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-signboard", "dhk-chittagong-road",
                        "dhk-demra-staff")));

        lines.add(new BusRouteLine("bus-midline", "মিডলাইন পরিবহন",
                "মোহাম্মদপুর ⇄ ধানমন্ডি ১৫ ⇄ সায়েন্সল্যাব ⇄ শাহবাগ ⇄ খিলগাঁও", "লোকাল সার্ভিস", true,
                List.of("dhk-mohammadpur", "dhk-dhanmondi-27", "dhk-dhanmondi-15", "dhk-sciencelab",
                        "dhk-newmarket", "dhk-shahbagh", "dhk-kakrail", "dhk-malibagh", "dhk-khilgaon")));

        lines.add(new BusRouteLine("bus-bahon", "বাহন পরিবহন",
                "মিরপুর ১০ ⇄ আসাদগেট ⇄ সায়েন্সল্যাব ⇄ শাহবাগ ⇄ খিলগাঁও", "লোকাল সার্ভিস", true,
                List.of("dhk-mirpur-10", "dhk-mirpur-2", "dhk-mirpur-1", "dhk-technical", "dhk-shyamoli",
                        "dhk-collegegate", "dhk-asadgate", "dhk-dhanmondi-27", "dhk-kalabagan", "dhk-sciencelab",
                        "dhk-shahbagh", "dhk-kakrail", "dhk-malibagh", "dhk-khilgaon")));

        // =====================================================================
        // 7. UTTARA / AIRPORT / BANANI / MOHAKHALI / FARMGATE / MOTIJHEEL / GAZIPUR
        // =====================================================================
        lines.add(new BusRouteLine("bus-brtc-uttara", "বিআরটিসি আর্টিকুলেটেড (উত্তরা–মতিঝিল)",
                "টঙ্গী / আব্দুল্লাহপুর ⇄ বনানী ⇄ মহাখালী ⇄ ফার্মগেট ⇄ শাহবাগ ⇄ মতিঝিল", "সরকারি দোতলা ও এসি (৫০% ছাত্র ছাড়)", true,
                List.of("gzp-tongi", "dhk-abdullahpur", "dhk-uttara-housebuilding", "dhk-airport", "dhk-khilkhet",
                        "dhk-kuril", "dhk-banani", "dhk-mohakhali", "dhk-farmgate", "dhk-kawran-bazar",
                        "dhk-banglamotor", "dhk-shahbagh", "dhk-secretariat", "dhk-paltan", "dhk-motijheel")));

        lines.add(new BusRouteLine("bus-brtc-expressway", "বিআরটিসি (এলিভেটেড এক্সপ্রেসওয়ে শাটল)",
                "আব্দুল্লাহপুর / বিমানবন্দর ⇄ এলিভেটেড এক্সপ্রেসওয়ে ⇄ ফার্মগেট ⇄ মতিঝিল", "দ্রুতগতির এক্সপ্রেসওয়ে শাটল", true,
                List.of("dhk-abdullahpur", "dhk-uttara-housebuilding", "dhk-airport", "dhk-farmgate",
                        "dhk-shahbagh", "dhk-paltan", "dhk-motijheel")));

        lines.add(new BusRouteLine("bus-bangabandhu-ave", "এয়ারপোর্ট বঙ্গবন্ধু এভিনিউ পরিবহন (৩ নং)",
                "আব্দুল্লাহপুর / উত্তরা ⇄ মহাখালী ⇄ ফার্মগেট ⇄ শাহবাগ ⇄ গুলিস্তান / সদরঘাট", "লোকাল ও হাফ ভাড়া", true,
                List.of("dhk-abdullahpur", "dhk-uttara-housebuilding", "dhk-airport", "dhk-khilkhet",
                        "dhk-kuril", "dhk-banani", "dhk-mohakhali", "dhk-farmgate", "dhk-kawran-bazar",
                        "dhk-banglamotor", "dhk-shahbagh", "dhk-secretariat", "dhk-paltan", "dhk-jnu", "dhk-sadarghat")));

        lines.add(new BusRouteLine("bus-gazipur-paribahan", "গাজীপুর পরিবহন / বলাকা",
                "গাজীপুর চৌরাস্তা ⇄ টঙ্গী ⇄ উত্তরা ⇄ মহাখালী ⇄ মগবাজার ⇄ মতিঝিল ⇄ সায়েদাবাদ", "সিটিং ও লোকাল", true,
                List.of("dist-gazipur", "gzp-boardbazar", "gzp-tongi", "dhk-abdullahpur", "dhk-uttara-housebuilding",
                        "dhk-airport", "dhk-khilkhet", "dhk-kuril", "dhk-banani", "dhk-mohakhali", "dhk-aust",
                        "dhk-moghbazar", "dhk-kakrail", "dhk-paltan", "dhk-motijheel", "dhk-sayedabad", "dhk-jatrabari")));

        lines.add(new BusRouteLine("bus-ajmeri-glory", "আজমেরী গ্লোরী",
                "চন্দ্রা / গাজীপুর ⇄ উত্তরা ⇄ মহাখালী ⇄ কাকরাইল ⇄ সদরঘাট (জবি)", "সিটিং ও লোকাল", true,
                List.of("gzp-chandra", "dist-gazipur", "gzp-boardbazar", "gzp-tongi", "dhk-abdullahpur",
                        "dhk-uttara-housebuilding", "dhk-airport", "dhk-banani", "dhk-mohakhali", "dhk-moghbazar",
                        "dhk-malibagh", "dhk-kakrail", "dhk-paltan", "dhk-jnu", "dhk-sadarghat")));

        lines.add(new BusRouteLine("bus-bikash", "বিকাশ পরিবহন",
                "আব্দুল্লাহপুর / উত্তরা ⇄ বনানী ⇄ মহাখালী ⇄ ফার্মগেট ⇄ সায়েন্সল্যাব ⇄ আজিমপুর", "সিটিং সার্ভিস", true,
                List.of("dhk-abdullahpur", "dhk-uttara-housebuilding", "dhk-airport", "dhk-khilkhet",
                        "dhk-kuril", "dhk-banani", "dhk-mohakhali", "dhk-farmgate", "dhk-dhanmondi-27",
                        "dhk-kalabagan", "dhk-sciencelab", "dhk-newmarket", "dhk-azimpur")));

        // =====================================================================
        // 8. SAVAR / CHANDRA / JAHANGIRNAGAR (JU) / ASHULIA (DIU) -> SIGNBOARD / NARAYANGANJ
        // =====================================================================
        lines.add(new BusRouteLine("bus-moumita", "মৌমিতা পরিবহন",
                "চন্দ্রা / নবীনগর (জাবি) / সাভার ⇄ গাবতলী ⇄ সায়েন্সল্যাব ⇄ শনির আখড়া ⇄ সাইনবোর্ড ⇄ নারায়ণগঞ্জ (চাষাড়া)", "লোকাল ও হাফ ভাড়া", true,
                List.of("gzp-chandra", "dhk-nabinagar", "dhk-ju", "dhk-savar", "dhk-hemayetpur", "dhk-gabtoli",
                        "dhk-technical", "dhk-kallyanpur", "dhk-shyamoli", "dhk-collegegate", "dhk-asadgate",
                        "dhk-dhanmondi-27", "dhk-kalabagan", "dhk-sciencelab", "dhk-shahbagh", "dhk-secretariat",
                        "dhk-paltan", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-rayerbag", "dhk-matuail",
                        "dhk-signboard", "nyg-jalkuri", "dist-narayanganj")));

        lines.add(new BusRouteLine("bus-thikana", "ঠিকানা এক্সপ্রেস",
                "চন্দ্রা / সাভার ⇄ গাবতলী ⇄ নীলক্ষেত / আজিমপুর ⇄ সাইনবোর্ড ⇄ চিটাগাং রোড ⇄ মদনপুর", "সিটিং ও লোকাল", true,
                List.of("gzp-chandra", "dhk-nabinagar", "dhk-ju", "dhk-savar", "dhk-hemayetpur", "dhk-gabtoli",
                        "dhk-technical", "dhk-kallyanpur", "dhk-shyamoli", "dhk-asadgate", "dhk-dhanmondi-27",
                        "dhk-kalabagan", "dhk-sciencelab", "dhk-newmarket", "dhk-azimpur", "dhk-paltan",
                        "dhk-sayedabad", "dhk-jatrabari", "dhk-shanir-akhra", "dhk-rayerbag", "dhk-matuail",
                        "dhk-signboard", "dhk-sanarpar", "dhk-chittagong-road", "nyg-kanchpur", "nyg-madanpur")));

        lines.add(new BusRouteLine("bus-labbaik", "লাব্বাইক পরিবহন",
                "সাভার / জাবি ⇄ গাবতলী ⇄ শ্যামলী ⇄ ফার্মগেট ⇄ মতিঝিল ⇄ শনির আখড়া ⇄ সাইনবোর্ড", "সিটিং ও লোকাল", true,
                List.of("dhk-nabinagar", "dhk-ju", "dhk-savar", "dhk-hemayetpur", "dhk-gabtoli", "dhk-technical",
                        "dhk-kallyanpur", "dhk-shyamoli", "dhk-collegegate", "dhk-farmgate", "dhk-kawran-bazar",
                        "dhk-banglamotor", "dhk-shahbagh", "dhk-paltan", "dhk-motijheel", "dhk-jatrabari",
                        "dhk-shanir-akhra", "dhk-rayerbag", "dhk-matuail", "dhk-signboard")));

        lines.add(new BusRouteLine("bus-savar-paribahan", "সাভার পরিবহন / ওয়েলকাম",
                "চন্দ্রা / নবীনগর / সাভার ⇄ গাবতলী ⇄ ফার্মগেট ⇄ শাহবাগ ⇄ গুলিস্তান / সদরঘাট", "সিটিং ও হাফ ভাড়া", true,
                List.of("gzp-chandra", "dhk-nabinagar", "dhk-ju", "dhk-savar", "dhk-hemayetpur", "dhk-gabtoli",
                        "dhk-technical", "dhk-shyamoli", "dhk-asadgate", "dhk-farmgate", "dhk-shahbagh",
                        "dhk-du-tsc", "dhk-secretariat", "dhk-paltan", "dhk-motijheel", "dhk-sadarghat")));

        lines.add(new BusRouteLine("bus-boishakhi", "বৈশাখী পরিবহন",
                "সাভার ⇄ হেমায়েতপুর ⇄ গাবতলী ⇄ শ্যামলী ⇄ আগারগাঁও ⇄ মহাখালী ⇄ গুলশান ১ ⇄ নতুন বাজার", "সিটিং সার্ভিস", true,
                List.of("dhk-savar", "dhk-hemayetpur", "dhk-gabtoli", "dhk-kallyanpur", "dhk-shyamoli",
                        "dhk-agargaon", "dhk-bijoy-sarani", "dhk-mohakhali", "dhk-gulshan-1", "dhk-badda",
                        "dhk-notun-bazar")));

        lines.add(new BusRouteLine("bus-ashulia-classic", "আশুলিয়া ক্লাসিক / আলিফ (বেড়িবাঁধ রুট)",
                "নবীনগর / আশুলিয়া (ড্যাফোডিল রুট) ⇄ উত্তরা হাউজবিল্ডিং / আব্দুল্লাহপুর ⇄ কুড়িল", "লোকাল ও ছাত্র বাস", true,
                List.of("dhk-nabinagar", "dhk-savar", "dhk-diu", "dhk-uttara-north", "dhk-abdullahpur",
                        "dhk-uttara-housebuilding", "dhk-airport", "dhk-kuril")));

        lines.add(new BusRouteLine("bus-dishari-diu", "স্বজন / মিরপুর-আশুলিয়া লেগুনা ও মিনিবাস",
                "মিরপুর ১০ / মিরপুর ১ ⇄ টেকনিক্যাল / বেড়িবাঁধ ⇄ আশুলিয়া (ড্যাফোডিল স্মার্ট সিটি)", "ক্যাম্পাস সংযোগ রুট", true,
                List.of("dhk-mirpur-10", "dhk-mirpur-2", "dhk-mirpur-1", "dhk-technical", "dhk-gabtoli",
                        "dhk-diu", "dhk-savar")));

        // =====================================================================
        // 9. CHATTOGRAM METROPOLITAN CITY BUS ROUTES
        // =====================================================================
        lines.add(new BusRouteLine("ctg-bus-10", "চট্টগ্রাম টাউন বাস ১০ নং (কালুরঘাট–পতেঙ্গা)",
                "বহদ্দারহাট ⇄ মুরাদপুর ⇄ জিইসি মোড় ⇄ আগ্রাবাদ ⇄ পতেঙ্গা সৈকত", "চট্টগ্রাম সিটি সার্ভিস", true,
                List.of("ctg-bahaddarhat", "ctg-muradpur", "ctg-gec", "ctg-agrabad", "ctg-patenga")));

        lines.add(new BusRouteLine("ctg-bus-4", "চট্টগ্রাম সিটি বাস ৪ নং ও বিআরটিসি",
                "নিউমার্কেট (কোতোয়ালী) ⇄ জিইসি মোড় ⇄ মুরাদপুর ⇄ বহদ্দারহাট / এ কে খান", "চট্টগ্রাম সিটি সার্ভিস", true,
                List.of("ctg-newmarket", "ctg-agrabad", "ctg-akkhan", "ctg-gec", "ctg-muradpur", "ctg-bahaddarhat")));

        lines.add(new BusRouteLine("ctg-cu-fast", "চবি দ্রুতযান ৩ নং বাস ও শাটল করিডোর",
                "নিউমার্কেট / জিইসি মোড় ⇄ মুরাদপুর (২ নং গেট) ⇄ চট্টগ্রাম বিশ্ববিদ্যালয় (চবি)", "বিশ্ববিদ্যালয় ও লোকাল রুট", true,
                List.of("ctg-newmarket", "ctg-gec", "ctg-muradpur", "ctg-bahaddarhat", "ctg-cu")));

        this.busLines = Collections.unmodifiableList(lines);

        Set<String> stops = new LinkedHashSet<>();
        for (BusRouteLine line : lines) {
            stops.addAll(line.stopIds());
        }
        this.activeBusStopIds = Collections.unmodifiableSet(stops);
    }

    public List<BusRouteLine> getAllBusLines() {
        return busLines;
    }

    public Set<String> getActiveBusStopIds() {
        return activeBusStopIds;
    }

    /**
     * Finds all bus lines that run directly between boardStopId and alightStopId.
     */
    public List<BusSegmentDetail> findDirectBuses(String boardStopId, String alightStopId) {
        List<BusSegmentDetail> matches = new ArrayList<>();
        for (BusRouteLine line : busLines) {
            if (line.connects(boardStopId, alightStopId)) {
                matches.add(buildSegmentDetail(line, boardStopId, alightStopId));
            }
        }
        return matches;
    }

    public BusSegmentDetail buildSegmentDetail(BusRouteLine line, String boardStopId, String alightStopId) {
        List<String> ids = line.stopIds();
        int idxA = ids.indexOf(boardStopId);
        int idxB = ids.indexOf(alightStopId);

        List<String> segmentStopNames = new ArrayList<>();
        if (idxA >= 0 && idxB >= 0) {
            int step = idxA <= idxB ? 1 : -1;
            for (int i = idxA; ; i += step) {
                segmentStopNames.add(resolveStopName(ids.get(i)));
                if (i == idxB) break;
            }
        }

        List<String> fullRouteNames = new ArrayList<>(ids.size());
        for (String stopId : ids) {
            fullRouteNames.add(resolveStopName(stopId));
        }

        String boardName = resolveStopName(boardStopId);
        String alightName = resolveStopName(alightStopId);
        int betweenCount = Math.max(0, segmentStopNames.size() - 2);

        return new BusSegmentDetail(
                line.id(),
                line.busNameBn(),
                line.corridorTitleBn(),
                line.serviceTypeBn(),
                line.studentHalfFare(),
                boardName,
                alightName,
                betweenCount,
                segmentStopNames,
                fullRouteNames
        );
    }

    public LocationPoint findNearestActiveBusStop(double lat, double lon, double maxRadiusKm) {
        LocationPoint best = null;
        double bestDist = maxRadiusKm;
        for (String stopId : activeBusStopIds) {
            LocationPoint loc = locationRepo.findById(stopId);
            if (loc != null) {
                double d = bd.vara.util.BanglaNumberUtil.haversineKm(lat, lon, loc.lat(), loc.lon());
                if (d <= bestDist) {
                    bestDist = d;
                    best = loc;
                }
            }
        }
        return best;
    }

    private String resolveStopName(String stopId) {
        LocationPoint loc = locationRepo.findById(stopId);
        return loc != null ? loc.nameBn() : stopId;
    }
}
