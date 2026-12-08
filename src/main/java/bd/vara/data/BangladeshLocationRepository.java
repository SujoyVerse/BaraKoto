package bd.vara.data;

import bd.vara.model.LocationPoint;
import bd.vara.util.BanglaNumberUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Comprehensive repository of Bangladesh locations:
 * - All 16 Dhaka Metro Rail (MRT-6) stations
 * - 75+ Major Dhaka, University, and Metropolitan transit hubs
 * - All 64 District headquarters across the 8 Divisions of Bangladesh
 * - Famous tourist & border destinations (Cox's Bazar, Sajek, Kuakata, Srimangal, Mongla)
 */
public class BangladeshLocationRepository {

    private final List<LocationPoint> locations;

    public BangladeshLocationRepository() {
        List<LocationPoint> list = new ArrayList<>(170);

        // =========================================================================
        // 1. DHAKA METRO RAIL (MRT LINE-6) 16 STATIONS (Exact OSM Relation 15060935 coords, index 0..15)
        // =========================================================================
        list.add(new LocationPoint("dhk-uttara-north", "উত্তরা উত্তর (দিয়াবাড়ি)", "Uttara North Diabari Metro", "ঢাকা", "ঢাকা", "মেট্রো ও বাস হাব", 23.869085, 90.367682, false, false, 0));
        list.add(new LocationPoint("dhk-uttara-center", "উত্তরা সেন্টার", "Uttara Center Metro", "ঢাকা", "ঢাকা", "মেট্রো স্টেশন", 23.859709, 90.365127, false, false, 1));
        list.add(new LocationPoint("dhk-uttara-south", "উত্তরা দক্ষিণ", "Uttara South Metro", "ঢাকা", "ঢাকা", "মেট্রো স্টেশন", 23.845911, 90.363084, false, false, 2));
        list.add(new LocationPoint("dhk-pallabi", "পল্লবী", "Pallabi Mirpur 12", "ঢাকা", "ঢাকা", "মেট্রো ও বাস স্টপ", 23.826157, 90.364212, false, false, 3));
        list.add(new LocationPoint("dhk-mirpur-11", "মিরপুর ১১", "Mirpur 11", "ঢাকা", "ঢাকা", "মেট্রো ও বাস স্টপ", 23.819103, 90.365308, false, false, 4));
        list.add(new LocationPoint("dhk-mirpur-10", "মিরপুর ১০ গোলচত্বর", "Mirpur 10 Circle", "ঢাকা", "ঢাকা", "মেট্রো ও প্রধান মোড়", 23.808368, 90.368279, false, false, 5));
        list.add(new LocationPoint("dhk-kazipara", "কাজীপাড়া", "Kazipara Mirpur", "ঢাকা", "ঢাকা", "মেট্রো ও বাস স্টপ", 23.799249, 90.372019, false, false, 6));
        list.add(new LocationPoint("dhk-shewrapara", "শেওড়াপাড়া", "Shewrapara Mirpur", "ঢাকা", "ঢাকা", "মেট্রো ও বাস স্টপ", 23.790972, 90.375542, false, false, 7));
        list.add(new LocationPoint("dhk-agargaon", "আগারগাঁও", "Agargaon IDB", "ঢাকা", "ঢাকা", "মেট্রো ও বাস স্টপ", 23.778448, 90.380161, false, false, 8));
        list.add(new LocationPoint("dhk-bijoy-sarani", "বিজয় সরণি", "Bijoy Sarani", "ঢাকা", "ঢাকা", "মেট্রো ও বাস স্টপ", 23.766391, 90.383121, false, false, 9));
        list.add(new LocationPoint("dhk-farmgate", "ফার্মগেট", "Farmgate Dhaka", "ঢাকা", "ঢাকা", "মেট্রো ও প্রধান হাব", 23.759078, 90.387078, false, false, 10));
        list.add(new LocationPoint("dhk-kawran-bazar", "কারওয়ান বাজার", "Kawran Bazar Karwan", "ঢাকা", "ঢাকা", "মেট্রো ও বাণিজ্যিক মোড়", 23.751304, 90.392815, false, false, 11));
        list.add(new LocationPoint("dhk-shahbagh", "শাহবাগ", "Shahbagh Square", "ঢাকা", "ঢাকা", "মেট্রো ও প্রধান মোড়", 23.740056, 90.396155, false, false, 12));
        list.add(new LocationPoint("dhk-du-tsc", "ঢাকা বিশ্ববিদ্যালয় (টিএসসি)", "Dhaka University TSC DU", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয় ও মেট্রো", 23.731698, 90.396843, false, false, 13));
        list.add(new LocationPoint("dhk-secretariat", "বাংলাদেশ সচিবালয় (প্রেস ক্লাব)", "Bangladesh Secretariat Press Club", "ঢাকা", "ঢাকা", "মেট্রো ও বাস স্টপ", 23.730042, 90.407559, false, false, 14));
        list.add(new LocationPoint("dhk-motijheel", "মতিঝিল শাপলা চত্বর", "Motijheel Shapla Chattar", "ঢাকা", "ঢাকা", "মেট্রো ও বাণিজ্যিক হাব", 23.728084, 90.419071, true, false, 15));

        // =========================================================================
        // 2. MAJOR DHAKA CITY STOPS, TERMINALS & UNIVERSITIES
        // =========================================================================
        list.add(new LocationPoint("dhk-uttara-housebuilding", "উত্তরা হাউজবিল্ডিং (আজমপুর)", "Uttara House Building Azampur", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.8732, 90.4005, false, false, -1));
        list.add(new LocationPoint("dhk-airport", "হযরত শাহজালাল বিমানবন্দর", "Dhaka Airport Bimanbandar Station", "ঢাকা", "ঢাকা", "বিমানবন্দর ও রেলস্টেশন", 23.8513, 90.4087, true, false, -1));
        list.add(new LocationPoint("dhk-khilkhet", "খিলক্ষেত", "Khilkhet", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.8294, 90.4198, false, false, -1));
        list.add(new LocationPoint("dhk-kuril", "কুড়িল বিশ্বরোড", "Kuril Bishwaroad Flyover", "ঢাকা", "ঢাকা", "প্রধান মোড়", 23.8206, 90.4212, false, false, -1));
        list.add(new LocationPoint("dhk-bashundhara", "বসুন্ধরা গেট (যমুনা ফিউচার পার্ক)", "Bashundhara Gate Jamuna Future Park", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.8133, 90.4241, false, false, -1));
        list.add(new LocationPoint("dhk-nsu", "নর্থ সাউথ বিশ্ববিদ্যালয় (NSU/IUB)", "North South University NSU IUB Bashundhara", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয়", 23.8151, 90.4255, false, false, -1));
        list.add(new LocationPoint("dhk-notun-bazar", "নতুন বাজার (বারিধারা)", "Notun Bazar Baridhara", "ঢাকা", "ঢাকা", "প্রধান মোড়", 23.7979, 90.4237, false, false, -1));
        list.add(new LocationPoint("dhk-uiu", "ইউনাইটেড ইন্টারন্যাশনাল ইউনিভার্সিটি (UIU)", "United International University UIU Madani Ave", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয়", 23.7978, 90.4497, false, false, -1));
        list.add(new LocationPoint("dhk-badda", "মধ্য বাড্ডা", "Middle Badda Link Road", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7805, 90.4261, false, false, -1));
        list.add(new LocationPoint("dhk-bracu", "ব্র্যাক বিশ্ববিদ্যালয় (মেরুল বাড্ডা)", "BRAC University Merul Badda", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয়", 23.7727, 90.4251, false, false, -1));
        list.add(new LocationPoint("dhk-ewu", "ইস্ট ওয়েস্ট বিশ্ববিদ্যালয় (আফতাবনগর)", "East West University EWU Aftabnagar", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয়", 23.7686, 90.4256, false, false, -1));
        list.add(new LocationPoint("dhk-rampura", "রামপুরা ব্রিজ", "Rampura Bridge", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7654, 90.4216, false, false, -1));
        list.add(new LocationPoint("dhk-malibagh", "মালিবাগ রেলগেট ও মোড়", "Malibagh Railgate", "ঢাকা", "ঢাকা", "প্রধান মোড়", 23.7495, 90.4128, false, false, -1));
        list.add(new LocationPoint("dhk-moghbazar", "মগবাজার চৌরাস্তা", "Moghbazar Crossroads", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7493, 90.4031, false, false, -1));
        list.add(new LocationPoint("dhk-gulshan-2", "গুলশান ২ গোলচত্বর", "Gulshan 2 Circle", "ঢাকা", "ঢাকা", "বাণিজ্যিক মোড়", 23.7947, 90.4143, false, false, -1));
        list.add(new LocationPoint("dhk-gulshan-1", "গুলশান ১", "Gulshan 1 Circle", "ঢাকা", "ঢাকা", "বাণিজ্যিক মোড়", 23.7807, 90.4167, false, false, -1));
        list.add(new LocationPoint("dhk-banani", "বনানী ১১ / কাকলী", "Banani Kakoli", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7937, 90.4043, false, false, -1));
        list.add(new LocationPoint("dhk-mohakhali", "মহাখালী বাস টার্মিনাল", "Mohakhali Bus Terminal", "ঢাকা", "ঢাকা", "আন্তঃজেলা বাস টার্মিনাল", 23.7776, 90.4014, false, false, -1));
        list.add(new LocationPoint("dhk-aust", "আহছানউল্লা বিশ্ববিদ্যালয় (AUST তেজগাঁও)", "Ahsanullah University AUST Tejgaon", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয়", 23.7638, 90.4067, false, false, -1));
        list.add(new LocationPoint("dhk-mirpur-1", "মিরপুর ১ (সনি সিনেমা হল)", "Mirpur 1 Sony Square", "ঢাকা", "ঢাকা", "প্রধান মোড়", 23.7985, 90.3536, false, false, -1));
        list.add(new LocationPoint("dhk-mirpur-2", "মিরপুর ২ স্টেডিয়াম", "Mirpur 2 Cricket Stadium", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.8047, 90.3627, false, false, -1));
        list.add(new LocationPoint("dhk-mirpur-12", "মিরপুর ১২ বাসস্ট্যান্ড", "Mirpur 12 Bus Stand", "ঢাকা", "ঢাকা", "বাস টার্মিনাল", 23.8336, 90.3647, false, false, -1));
        list.add(new LocationPoint("dhk-ecb", "ইসিবি চত্বর (মিরপুর ডিওএইচএস)", "ECB Chattar Cantonment", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.8226, 90.3917, false, false, -1));
        list.add(new LocationPoint("dhk-gabtoli", "গাবতলী বাস টার্মিনাল", "Gabtoli Bus Terminal", "ঢাকা", "ঢাকা", "আন্তঃজেলা বাস টার্মিনাল", 23.7836, 90.3442, false, false, -1));
        list.add(new LocationPoint("dhk-technical", "টেকনিক্যাল মোড়", "Technical Mor", "ঢাকা", "ঢাকা", "প্রধান মোড়", 23.7812, 90.3524, false, false, -1));
        list.add(new LocationPoint("dhk-kallyanpur", "কল্যাণপুর", "Kallyanpur Bus Counter", "ঢাকা", "ঢাকা", "বাস কাউন্টার হাব", 23.7793, 90.3596, false, false, -1));
        list.add(new LocationPoint("dhk-shyamoli", "শ্যামলী স্কয়ার", "Shyamoli Square", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7746, 90.3654, false, false, -1));
        list.add(new LocationPoint("dhk-mohammadpur", "মোহাম্মদপুর বাসস্ট্যান্ড", "Mohammadpur Bus Stand", "ঢাকা", "ঢাকা", "বাস টার্মিনাল", 23.7571, 90.3614, false, false, -1));
        list.add(new LocationPoint("dhk-asadgate", "আসাদগেট", "Asad Gate", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7601, 90.3728, false, false, -1));
        list.add(new LocationPoint("dhk-dhanmondi-27", "ধানমন্ডি ২৭", "Dhanmondi 27 Rapa Plaza", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7549, 90.3758, false, false, -1));
        list.add(new LocationPoint("dhk-dhanmondi-15", "ধানমন্ডি ১৫ (জিগাতলা)", "Dhanmondi 15 Jigatola", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7438, 90.3742, false, false, -1));
        list.add(new LocationPoint("dhk-sciencelab", "সায়েন্সল্যাব মোড়", "Science Lab Intersection", "ঢাকা", "ঢাকা", "প্রধান মোড়", 23.7393, 90.3834, false, false, -1));
        list.add(new LocationPoint("dhk-newmarket", "নিউমার্কেট / নীলক্ষেত", "New Market Nilkhet", "ঢাকা", "ঢাকা", "শপিং ও শিক্ষা হাব", 23.7332, 90.3842, false, false, -1));
        list.add(new LocationPoint("dhk-azimpur", "আজিমপুর ইডেন কলেজ", "Azimpur Eden College", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7279, 90.3861, false, false, -1));
        list.add(new LocationPoint("dhk-buet", "বুয়েট (পলাশী মোড়)", "BUET Polashi Dhaka", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয়", 23.7266, 90.3925, false, false, -1));
        list.add(new LocationPoint("dhk-paltan", "পল্টন / গুলিস্তান জিরো পয়েন্ট", "Paltan Gulistan Zero Point", "ঢাকা", "ঢাকা", "বাস হাব", 23.7285, 90.4112, false, false, -1));
        list.add(new LocationPoint("dhk-kamalapur", "কমলাপুর রেলওয়ে স্টেশন", "Kamalapur Railway Station Dhaka", "ঢাকা", "ঢাকা", "কেন্দ্রীয় রেলস্টেশন", 23.7318, 90.4261, true, false, -1));
        list.add(new LocationPoint("dhk-jnu", "জগন্নাথ বিশ্ববিদ্যালয় (সদরঘাট)", "Jagannath University JnU Sadarghat", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয় ও লঞ্চঘাট", 23.7088, 90.4114, false, true, -1));
        list.add(new LocationPoint("dhk-sadarghat", "সদরঘাট লঞ্চ টার্মিনাল", "Sadarghat Launch Terminal Dhaka", "ঢাকা", "ঢাকা", "কেন্দ্রীয় লঞ্চ টার্মিনাল", 23.7058, 90.4087, false, true, -1));
        list.add(new LocationPoint("dhk-sayedabad", "সায়েদাবাদ বাস টার্মিনাল", "Sayedabad Bus Terminal", "ঢাকা", "ঢাকা", "আন্তঃজেলা বাস টার্মিনাল", 23.7135, 90.4287, false, false, -1));
        list.add(new LocationPoint("dhk-jatrabari", "যাত্রাবাড়ী চৌরাস্তা", "Jatrabari Flyover Crossroads", "ঢাকা", "ঢাকা", "প্রধান প্রবেশদ্বার", 23.7104, 90.4357, false, false, -1));
        list.add(new LocationPoint("dhk-shanir-akhra", "শনির আখড়া", "Shanir Akhra", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7024, 90.4534, false, false, -1));
        list.add(new LocationPoint("dhk-rayerbag", "রায়েরবাগ", "Rayerbag Rayerbagh Dhaka", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.6991, 90.4648, false, false, -1));
        list.add(new LocationPoint("dhk-matuail", "মাতুয়াইল", "Matuail Dhaka", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.6968, 90.4765, false, false, -1));
        list.add(new LocationPoint("dhk-signboard", "সাইনবোর্ড (ঢাকা–নারায়ণগঞ্জ জংশন)", "Signboard Junction Dhaka Narayanganj", "নারায়ণগঞ্জ", "ঢাকা", "প্রধান বাস জংশন", 23.6951, 90.4882, false, false, -1));
        list.add(new LocationPoint("dhk-sanarpar", "সানারপাড় / সাদ্দাম মার্কেট", "Sanarpar Saddam Market", "নারায়ণগঞ্জ", "ঢাকা", "বাস স্টপ", 23.6962, 90.5021, false, false, -1));
        list.add(new LocationPoint("dhk-chittagong-road", "চিটাগাং রোড (শিমরাইল)", "Chittagong Road Shimrail", "নারায়ণগঞ্জ", "ঢাকা", "প্রধান মহাসড়ক হাব", 23.6975, 90.5142, false, false, -1));
        list.add(new LocationPoint("nyg-kanchpur", "কাঁচপুর ব্রিজ", "Kanchpur Bridge", "নারায়ণগঞ্জ", "ঢাকা", "মহাসড়ক জংশন", 23.7022, 90.5256, false, false, -1));
        list.add(new LocationPoint("nyg-madanpur", "মদনপুর", "Madanpur Narayanganj", "নারায়ণগঞ্জ", "ঢাকা", "বাস স্টপ", 23.6815, 90.5494, false, false, -1));
        list.add(new LocationPoint("nyg-sonargaon", "সোনারগাঁও (মোগরাপাড়া / পানাম নগর)", "Sonargaon Mograpara Panam City", "নারায়ণগঞ্জ", "ঢাকা", "ঐতিহাসিক ও বাস হাব", 23.6438, 90.6012, false, false, -1));
        list.add(new LocationPoint("nyg-meghnaghat", "মেঘনা ঘাট", "Meghna Ghat Sonargaon", "নারায়ণগঞ্জ", "ঢাকা", "টার্মিনাল ও শিল্পাঞ্চল", 23.6121, 90.6258, false, false, -1));
        list.add(new LocationPoint("nyg-jalkuri", "জালকুড়ি / শিবু মার্কেট", "Jalkuri Shibu Market Narayanganj", "নারায়ণগঞ্জ", "ঢাকা", "বাস স্টপ", 23.6584, 90.4945, false, false, -1));
        list.add(new LocationPoint("nyg-adamjee", "সিদ্ধিরগঞ্জ / আদমজী ইপিজেড", "Siddhirganj Adamjee EPZ", "নারায়ণগঞ্জ", "ঢাকা", "শিল্পাঞ্চল ও বাস স্টপ", 23.6712, 90.5178, false, false, -1));
        list.add(new LocationPoint("dhk-demra-staff", "ডেমরা স্টাফ কোয়ার্টার", "Demra Staff Quarter", "ঢাকা", "ঢাকা", "বাস টার্মিনাল", 23.7224, 90.4965, false, false, -1));
        list.add(new LocationPoint("nyg-bhulta-gausia", "ভুলতা গাউছিয়া", "Bhulta Gausia Rupganj", "নারায়ণগঞ্জ", "ঢাকা", "বাণিজ্যিক ও বাস হাব", 23.7848, 90.5675, false, false, -1));
        list.add(new LocationPoint("dhk-keraniganj", "কেরানীগঞ্জ (কদমতলী / বাবুবাজার)", "Keraniganj Kadamtali Babubazar", "ঢাকা", "ঢাকা", "বাস ও ব্রিজ হাব", 23.7021, 90.3915, false, false, -1));
        list.add(new LocationPoint("dhk-dhupkhola", "ধূপখোলা / দয়াগঞ্জ", "Dhupkhola Dayaganj Old Dhaka", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7067, 90.4221, false, false, -1));
        list.add(new LocationPoint("dhk-mirpur-14", "মিরপুর ১৪", "Mirpur 14 Bus Stand", "ঢাকা", "ঢাকা", "বাস টার্মিনাল", 23.8029, 90.3861, false, false, -1));
        list.add(new LocationPoint("dhk-zoo", "মিরপুর চিড়িয়াখানা", "Mirpur Zoo National Zoo", "ঢাকা", "ঢাকা", "বাস টার্মিনাল", 23.8124, 90.3471, false, false, -1));
        list.add(new LocationPoint("dhk-hemayetpur", "হেমায়েতপুর (সাভার)", "Hemayetpur Savar", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7945, 90.2712, false, false, -1));
        list.add(new LocationPoint("gzp-boardbazar", "বোর্ড বাজার (গাজীপুর)", "Board Bazar Gazipur", "গাজীপুর", "ঢাকা", "বাস স্টপ", 23.9478, 90.3812, false, false, -1));
        list.add(new LocationPoint("gzp-chandra", "চন্দ্রা মোড় (কালিয়াকৈর)", "Chandra Kaliakair Gazipur", "গাজীপুর", "ঢাকা", "মহাসড়ক বাস টার্মিনাল", 24.0412, 90.2335, false, false, -1));
        list.add(new LocationPoint("dhk-purbachal", "পূর্বাচল ৩০০ ফিট (কাঞ্চন ব্রিজ)", "Purbachal 300 Feet Kanchan Bridge", "নারায়ণগঞ্জ", "ঢাকা", "এক্সপ্রেসওয়ে হাব", 23.8461, 90.5112, false, false, -1));
        list.add(new LocationPoint("dhk-savar", "সাভার বাজার বাসস্ট্যান্ড", "Savar Bazar Bus Stand", "ঢাকা", "ঢাকা", "উপজেলা ও বাস হাব", 23.8483, 90.2587, false, false, -1));
        list.add(new LocationPoint("dhk-ju", "জাহাঙ্গীরনগর বিশ্ববিদ্যালয় (জাবি)", "Jahangirnagar University JU Savar", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয়", 23.8791, 90.2676, false, false, -1));
        list.add(new LocationPoint("dhk-diu", "ড্যাফোডিল স্মার্ট সিটি (আশুলিয়া)", "Daffodil International University DIU Ashulia", "ঢাকা", "ঢাকা", "বিশ্ববিদ্যালয়", 23.8768, 90.3203, false, false, -1));
        list.add(new LocationPoint("dhk-nabinagar", "নবীনগর (স্মৃতিসৌধ)", "Nabinagar National Memorial Savar", "ঢাকা", "ঢাকা", "বাস জংশন", 23.9142, 90.2564, false, false, -1));
        list.add(new LocationPoint("dhk-abdullahpur", "আব্দুল্লাহপুর বাসস্ট্যান্ড", "Abdullahpur Bus Stand Uttara", "ঢাকা", "ঢাকা", "প্রধান বাস জংশন", 23.8797, 90.4004, false, false, -1));
        list.add(new LocationPoint("dhk-kalshi", "কালশী মোড় (ফ্লাইওভার)", "Kalshi Flyover Mirpur", "ঢাকা", "ঢাকা", "বাস জংশন", 23.8199, 90.3775, false, false, -1));
        list.add(new LocationPoint("dhk-collegegate", "কলেজ গেট (সোহরাওয়ার্দী হাসপাতাল)", "College Gate Mohammadpur Shyamoli", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7681, 90.3688, false, false, -1));
        list.add(new LocationPoint("dhk-kalabagan", "কলাবাগান বাসস্ট্যান্ড", "Kalabagan Dhanmondi 32", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7488, 90.3797, false, false, -1));
        list.add(new LocationPoint("dhk-banglamotor", "বাংলামোটর", "Bangla Motor", "ঢাকা", "ঢাকা", "প্রধান মোড়", 23.7457, 90.3944, false, false, -1));
        list.add(new LocationPoint("dhk-kakrail", "কাকরাইল / শান্তিনগর", "Kakrail Shantinagar Mouchak", "ঢাকা", "ঢাকা", "প্রধান মোড়", 23.7385, 90.4088, false, false, -1));
        list.add(new LocationPoint("dhk-khilgaon", "খিলগাঁও / বাসাবো", "Khilgaon Flyover Bashabo Mugda", "ঢাকা", "ঢাকা", "বাস স্টপ", 23.7443, 90.4272, false, false, -1));
        list.add(new LocationPoint("dhk-banasree", "বনশ্রী / স্টাফ কোয়ার্টার রুট", "Banasree Demra Staff Quarter", "ঢাকা", "ঢাকা", "আবাসিক ও বাস হাব", 23.7619, 90.4385, false, false, -1));
        list.add(new LocationPoint("dhk-bosila", "বসিলা (মোহাম্মদপুর)", "Bosila Bridge Mohammadpur", "ঢাকা", "ঢাকা", "বাস টার্মিনাল", 23.7462, 90.3478, false, false, -1));
        list.add(new LocationPoint("dhk-postogola", "পোস্তগোলা ব্রিজ / ধোলাইপাড়", "Postogola Bridge Jurain Dholairpar", "ঢাকা", "ঢাকা", "বাস জংশন", 23.6894, 90.4288, false, false, -1));
        list.add(new LocationPoint("gzp-tongi", "টঙ্গী স্টেশন রোড", "Tongi Station Road", "গাজীপুর", "ঢাকা", "বাস ও রেল জংশন", 23.8915, 90.4023, true, false, -1));

        // =========================================================================
        // 3. CHATTOGRAM, SYLHET, RAJSHAHI & KHULNA URBAN / CAMPUS HUBS
        // =========================================================================
        list.add(new LocationPoint("ctg-gec", "জিইসি মোড় (চট্টগ্রাম)", "GEC Circle Chattogram", "চট্টগ্রাম", "চট্টগ্রাম", "শহর কেন্দ্র", 22.3590, 91.8215, false, false, -1));
        list.add(new LocationPoint("ctg-agrabad", "আগ্রাবাদ (চট্টগ্রাম)", "Agrabad Commercial Area Chattogram", "চট্টগ্রাম", "চট্টগ্রাম", "বাণিজ্যিক মোড়", 22.3264, 91.8124, false, false, -1));
        list.add(new LocationPoint("ctg-bahaddarhat", "বহদ্দারহাট (চট্টগ্রাম)", "Bahaddarhat Bus Terminal Chattogram", "চট্টগ্রাম", "চট্টগ্রাম", "বাস টার্মিনাল", 22.3688, 91.8447, false, false, -1));
        list.add(new LocationPoint("ctg-muradpur", "মুরাদপুর / ২ নং গেট (চট্টগ্রাম)", "Muradpur 2 No Gate Chattogram", "চট্টগ্রাম", "চট্টগ্রাম", "প্রধান মোড়", 22.3684, 91.8321, false, false, -1));
        list.add(new LocationPoint("ctg-newmarket", "নিউমার্কেট / কোতোয়ালী (চট্টগ্রাম)", "Chattogram New Market Station", "চট্টগ্রাম", "চট্টগ্রাম", "শহর হাব ও রেলস্টেশন", 22.3338, 91.8329, true, false, -1));
        list.add(new LocationPoint("ctg-akkhan", "এ কে খান / অলংকার মোড় (চট্টগ্রাম)", "AK Khan Alankar Circle Chattogram", "চট্টগ্রাম", "চট্টগ্রাম", "প্রবেশদ্বার ও বাস হাব", 22.3585, 91.7824, false, false, -1));
        list.add(new LocationPoint("ctg-patenga", "পতেঙ্গা সমুদ্র সৈকত (চট্টগ্রাম)", "Patenga Sea Beach Airport Chattogram", "চট্টগ্রাম", "চট্টগ্রাম", "পর্যটন ও বিমানবন্দর", 22.2386, 91.7918, false, false, -1));
        list.add(new LocationPoint("ctg-cu", "চট্টগ্রাম বিশ্ববিদ্যালয় (চবি)", "University of Chittagong CU Hathazari", "চট্টগ্রাম", "চট্টগ্রাম", "বিশ্ববিদ্যালয় ও শাটল", 22.4716, 91.7877, true, false, -1));
        list.add(new LocationPoint("syl-sust", "শাহজালাল বিজ্ঞান ও প্রযুক্তি বিশ্ববিদ্যালয় (SUST)", "SUST Sylhet University", "সিলেট", "সিলেট", "বিশ্ববিদ্যালয়", 24.9172, 91.8319, false, false, -1));
        list.add(new LocationPoint("raj-ru", "রাজশাহী বিশ্ববিদ্যালয় (রাবি)", "University of Rajshahi RU", "রাজশাহী", "রাজশাহী", "বিশ্ববিদ্যালয়", 24.3686, 88.6371, true, false, -1));
        list.add(new LocationPoint("khl-ku", "খুলনা বিশ্ববিদ্যালয় (খুবি)", "Khulna University KU Gollamari", "খুলনা", "খুলনা", "বিশ্ববিদ্যালয়", 22.8021, 89.5338, false, false, -1));

        // =========================================================================
        // 4. ALL 64 DISTRICTS OF BANGLADESH (8 DIVISIONS)
        // =========================================================================
        // Dhaka Division (13 Districts)
        list.add(new LocationPoint("dist-dhaka", "ঢাকা (কেন্দ্রীয় হাব)", "Dhaka City Central", "ঢাকা", "ঢাকা", "বিভাগ ও জেলা সদর", 23.7574, 90.3899, true, true, -1));
        list.add(new LocationPoint("dist-gazipur", "গাজীপুর চৌরাস্তা", "Gazipur Chowrasta", "গাজীপুর", "ঢাকা", "জেলা সদর", 23.9896, 90.3818, true, false, -1));
        list.add(new LocationPoint("dist-narayanganj", "নারায়ণগঞ্জ (চাষাড়া)", "Narayanganj Chashara", "নারায়ণগঞ্জ", "ঢাকা", "জেলা সদর", 23.6238, 90.4996, true, true, -1));
        list.add(new LocationPoint("dist-narsingdi", "নরসিংদী সদর", "Narsingdi", "নরসিংদী", "ঢাকা", "জেলা সদর", 23.9230, 90.7177, true, false, -1));
        list.add(new LocationPoint("dist-munshiganj", "মুন্সীগঞ্জ সদর", "Munshiganj", "মুন্সীগঞ্জ", "ঢাকা", "জেলা সদর", 23.5422, 90.5305, false, true, -1));
        list.add(new LocationPoint("dist-manikganj", "মানিকগঞ্জ বাসস্ট্যান্ড", "Manikganj", "মানিকগঞ্জ", "ঢাকা", "জেলা সদর", 23.8617, 90.0003, false, false, -1));
        list.add(new LocationPoint("dist-tangail", "টাঙ্গাইল সদর", "Tangail", "টাঙ্গাইল", "ঢাকা", "জেলা সদর", 24.2513, 89.9167, true, false, -1));
        list.add(new LocationPoint("dist-kishoreganj", "কিশোরগঞ্জ সদর", "Kishoreganj", "কিশোরগঞ্জ", "ঢাকা", "জেলা সদর", 24.4331, 90.7866, true, false, -1));
        list.add(new LocationPoint("dist-faridpur", "ফরিদপুর সদর (ভাঙ্গা রুট)", "Faridpur", "ফরিদপুর", "ঢাকা", "জেলা সদর", 23.6071, 89.8429, true, false, -1));
        list.add(new LocationPoint("dist-gopalganj", "গোপালগঞ্জ সদর", "Gopalganj", "গোপালগঞ্জ", "ঢাকা", "জেলা সদর", 23.0051, 89.8266, true, false, -1));
        list.add(new LocationPoint("dist-madaripur", "মাদারীপুর সদর", "Madaripur", "মাদারীপুর", "ঢাকা", "জেলা সদর", 23.1641, 90.1897, false, true, -1));
        list.add(new LocationPoint("dist-shariatpur", "শরীয়তপুর সদর", "Shariatpur", "শরীয়তপুর", "ঢাকা", "জেলা সদর", 23.2423, 90.4348, false, true, -1));
        list.add(new LocationPoint("dist-rajbari", "রাজবাড়ী সদর", "Rajbari", "রাজবাড়ী", "ঢাকা", "জেলা সদর", 23.7574, 89.6445, true, false, -1));

        // Chattogram Division (11 Districts)
        list.add(new LocationPoint("dist-chattogram", "চট্টগ্রাম (দামপাড়া / বটতলী)", "Chattogram Chittagong", "চট্টগ্রাম", "চট্টগ্রাম", "বিভাগ ও জেলা সদর", 22.3475, 91.8123, true, true, -1));
        list.add(new LocationPoint("dist-coxsbazar", "কক্সবাজার (কলাতলী ডলফিন মোড়)", "Coxs Bazar Cox's Bazar", "কক্সবাজার", "চট্টগ্রাম", "পর্যটন ও জেলা সদর", 21.4272, 92.0058, true, false, -1));
        list.add(new LocationPoint("dist-cumilla", "কুমিল্লা (শাসনগাছা / পদুয়ার বাজার)", "Cumilla Comilla", "কুমিল্লা", "চট্টগ্রাম", "জেলা সদর", 23.4607, 91.1809, true, false, -1));
        list.add(new LocationPoint("dist-brahmanbaria", "ব্রাহ্মণবাড়িয়া সদর", "Brahmanbaria", "ব্রাহ্মণবাড়িয়া", "চট্টগ্রাম", "জেলা সদর", 23.9608, 91.1115, true, false, -1));
        list.add(new LocationPoint("dist-chandpur", "চাঁদপুর (লঞ্চঘাট ও রেলস্টেশন)", "Chandpur", "চাঁদপুর", "চট্টগ্রাম", "জেলা সদর ও নৌবন্দর", 23.2321, 90.6631, true, true, -1));
        list.add(new LocationPoint("dist-noakhali", "নোয়াখালী (মাইজদী)", "Noakhali Maijdee", "নোয়াখালী", "চট্টগ্রাম", "জেলা সদর", 22.8724, 91.0973, true, false, -1));
        list.add(new LocationPoint("dist-feni", "ফেনী মহিপাল", "Feni Mohipal", "ফেনী", "চট্টগ্রাম", "জেলা সদর", 23.0159, 91.3976, true, false, -1));
        list.add(new LocationPoint("dist-lakshmipur", "লক্ষ্মীপুর সদর", "Lakshmipur", "লক্ষ্মীপুর", "চট্টগ্রাম", "জেলা সদর", 22.9447, 90.8282, false, true, -1));
        list.add(new LocationPoint("dist-rangamati", "রাঙ্গামাটি সদর", "Rangamati", "রাঙ্গামাটি", "চট্টগ্রাম", "পার্বত্য জেলা সদর", 22.6533, 92.1789, false, false, -1));
        list.add(new LocationPoint("dist-bandarban", "বান্দরবান সদর", "Bandarban", "বান্দরবান", "চট্টগ্রাম", "পার্বত্য জেলা সদর", 22.1953, 92.2184, false, false, -1));
        list.add(new LocationPoint("dist-khagrachhari", "খাগড়াছড়ি সদর", "Khagrachhari Khagrachari", "খাগড়াছড়ি", "চট্টগ্রাম", "পার্বত্য জেলা সদর", 23.1193, 91.9847, false, false, -1));
        list.add(new LocationPoint("tour-sajek", "সাজেক ভ্যালি (রাঙ্গামাটি)", "Sajek Valley", "রাঙ্গামাটি", "চট্টগ্রাম", "পর্যটন কেন্দ্র", 23.3820, 92.2938, false, false, -1));

        // Sylhet Division (4 Districts)
        list.add(new LocationPoint("dist-sylhet", "সিলেট (কদমতলী টার্মিনাল)", "Sylhet Kadamtali", "সিলেট", "সিলেট", "বিভাগ ও জেলা সদর", 24.8864, 91.8807, true, false, -1));
        list.add(new LocationPoint("dist-moulvibazar", "মৌলভীবাজার সদর", "Moulvibazar", "মৌলভীবাজার", "সিলেট", "জেলা সদর", 24.4829, 91.7774, false, false, -1));
        list.add(new LocationPoint("tour-srimangal", "শ্রীমঙ্গল (চায়ের দেশ)", "Srimangal Sreemangal", "মৌলভীবাজার", "সিলেট", "পর্যটন ও রেল জংশন", 24.3065, 91.7296, true, false, -1));
        list.add(new LocationPoint("dist-habiganj", "হবিগঞ্জ সদর (শায়েস্তাগঞ্জ)", "Habiganj Shayestaganj", "হবিগঞ্জ", "সিলেট", "জেলা সদর", 24.3840, 91.4169, true, false, -1));
        list.add(new LocationPoint("dist-sunamganj", "সুনামগঞ্জ সদর (টাঙ্গুয়ার হাওর রুট)", "Sunamganj", "সুনামগঞ্জ", "সিলেট", "জেলা সদর", 25.0658, 91.3950, false, false, -1));

        // Rajshahi Division (8 Districts)
        list.add(new LocationPoint("dist-rajshahi", "রাজশাহী (শিরোইল বাস ও রেলস্টেশন)", "Rajshahi City", "রাজশাহী", "রাজশাহী", "বিভাগ ও জেলা সদর", 24.3745, 88.6042, true, false, -1));
        list.add(new LocationPoint("dist-bogura", "বগুড়া সাতমাথা", "Bogura Bogra", "বগুড়া", "রাজশাহী", "জেলা সদর", 24.8481, 89.3730, true, false, -1));
        list.add(new LocationPoint("dist-pabna", "পাবনা সদর", "Pabna", "পাবনা", "রাজশাহী", "জেলা সদর", 24.0063, 89.2372, true, false, -1));
        list.add(new LocationPoint("dist-sirajganj", "সিরাজগঞ্জ সদর", "Sirajganj", "সিরাজগঞ্জ", "রাজশাহী", "জেলা সদর", 24.4534, 89.7007, true, false, -1));
        list.add(new LocationPoint("dist-natore", "নাটোর সদর", "Natore", "নাটোর", "রাজশাহী", "জেলা সদর", 24.4206, 89.0003, true, false, -1));
        list.add(new LocationPoint("dist-naogaon", "নওগাঁ সদর", "Naogaon", "নওগাঁ", "রাজশাহী", "জেলা সদর", 24.7936, 88.9318, true, false, -1));
        list.add(new LocationPoint("dist-chapainawabganj", "চাঁপাইনবাবগঞ্জ সদর", "Chapainawabganj", "চাঁপাইনবাবগঞ্জ", "রাজশাহী", "জেলা সদর", 24.5965, 88.2775, true, false, -1));
        list.add(new LocationPoint("dist-joypurhat", "জয়পুরহাট সদর", "Joypurhat", "জয়পুরহাট", "রাজশাহী", "জেলা সদর", 25.0968, 89.0227, true, false, -1));

        // Khulna Division (10 Districts)
        list.add(new LocationPoint("dist-khulna", "খুলনা (সোনাডাঙ্গা / রয়েল মোড়)", "Khulna Sonadanga", "খুলনা", "খুলনা", "বিভাগ ও জেলা সদর", 22.8158, 89.5532, true, false, -1));
        list.add(new LocationPoint("dist-jashore", "যশোর সদর (মণিহার)", "Jashore Jessore", "যশোর", "খুলনা", "জেলা সদর", 23.1664, 89.2081, true, false, -1));
        list.add(new LocationPoint("dist-kushtia", "কুষ্টিয়া মজমপুর", "Kushtia", "কুষ্টিয়া", "খুলনা", "জেলা সদর", 23.9013, 89.1204, true, false, -1));
        list.add(new LocationPoint("dist-satkhira", "সাতক্ষীরা সদর", "Satkhira", "সাতক্ষীরা", "খুলনা", "জেলা সদর", 22.7185, 89.0705, false, false, -1));
        list.add(new LocationPoint("dist-bagerhat", "বাগেরহাট সদর (ষাট গম্বুজ)", "Bagerhat", "বাগেরহাট", "খুলনা", "জেলা সদর", 22.6516, 89.7859, false, false, -1));
        list.add(new LocationPoint("dist-jhenaidah", "ঝিনাইদহ সদর", "Jhenaidah", "ঝিনাইদহ", "খুলনা", "জেলা সদর", 23.5450, 89.1726, false, false, -1));
        list.add(new LocationPoint("dist-chuadanga", "চুয়াডাঙ্গা সদর", "Chuadanga", "চুয়াডাঙ্গা", "খুলনা", "জেলা সদর", 23.6402, 88.8418, true, false, -1));
        list.add(new LocationPoint("dist-magura", "মাগুরা সদর", "Magura", "মাগুরা", "খুলনা", "জেলা সদর", 23.4873, 89.4199, false, false, -1));
        list.add(new LocationPoint("dist-narail", "নড়াইল সদর", "Narail", "নড়াইল", "খুলনা", "জেলা সদর", 23.1725, 89.5127, true, false, -1));
        list.add(new LocationPoint("dist-meherpur", "মেহেরপুর সদর (মুজিবনগর)", "Meherpur", "মেহেরপুর", "খুলনা", "জেলা সদর", 23.7622, 88.6318, false, false, -1));

        // Barishal Division (6 Districts)
        list.add(new LocationPoint("dist-barishal", "বরিশাল (নথুল্লাবাদ ও লঞ্চঘাট)", "Barishal Barisal", "বরিশাল", "বরিশাল", "বিভাগ ও জেলা সদর", 22.7010, 90.3535, false, true, -1));
        list.add(new LocationPoint("dist-patuakhali", "পটুয়াখালী সদর", "Patuakhali", "পটুয়াখালী", "বরিশাল", "জেলা সদর", 22.3596, 90.3299, false, true, -1));
        list.add(new LocationPoint("tour-kuakata", "কুয়াকাটা সমুদ্র সৈকত", "Kuakata Sea Beach", "পটুয়াখালী", "বরিশাল", "পর্যটন কেন্দ্র", 21.8182, 90.1198, false, false, -1));
        list.add(new LocationPoint("dist-bhola", "ভোলা সদর (ইলিশা লঞ্চঘাট)", "Bhola", "ভোলা", "বরিশাল", "দ্বীপ জেলা সদর", 22.6859, 90.6482, false, true, -1));
        list.add(new LocationPoint("dist-pirojpur", "পিরোজপুর সদর", "Pirojpur", "পিরোজপুর", "বরিশাল", "জেলা সদর", 22.5841, 89.9720, false, true, -1));
        list.add(new LocationPoint("dist-barguna", "বরগুনা সদর", "Barguna", "বরগুনা", "বরিশাল", "জেলা সদর", 22.1592, 90.1256, false, true, -1));
        list.add(new LocationPoint("dist-jhalokati", "ঝালকাঠি সদর", "Jhalokati Jhalokathi", "ঝালকাঠি", "বরিশাল", "জেলা সদর", 22.6406, 90.1987, false, true, -1));

        // Rangpur Division (8 Districts)
        list.add(new LocationPoint("dist-rangpur", "রংপুর (মডার্ন মোড় / কামারপাড়া)", "Rangpur", "রংপুর", "রংপুর", "বিভাগ ও জেলা সদর", 25.7439, 89.2752, true, false, -1));
        list.add(new LocationPoint("dist-dinajpur", "দিনাজপুর সদর", "Dinajpur", "দিনাজপুর", "রংপুর", "জেলা সদর", 25.6279, 88.6332, true, false, -1));
        list.add(new LocationPoint("dist-kurigram", "কুড়িগ্রাম সদর", "Kurigram", "কুড়িগ্রাম", "রংপুর", "জেলা সদর", 25.8054, 89.6362, true, false, -1));
        list.add(new LocationPoint("dist-gaibandha", "গাইবান্ধা সদর", "Gaibandha", "গাইবান্ধা", "রংপুর", "জেলা সদর", 25.3297, 89.5430, true, false, -1));
        list.add(new LocationPoint("dist-nilphamari", "নীলফামারী (সৈয়দপুর রুট)", "Nilphamari Saidpur", "নীলফামারী", "রংপুর", "জেলা সদর", 25.9318, 88.8560, true, false, -1));
        list.add(new LocationPoint("dist-lalmonirhat", "লালমনিরহাট সদর", "Lalmonirhat", "লালমনিরহাট", "রংপুর", "জেলা সদর", 25.9172, 89.4459, true, false, -1));
        list.add(new LocationPoint("dist-thakurgaon", "ঠাকুরগাঁও সদর", "Thakurgaon", "ঠাকুরগাঁও", "রংপুর", "জেলা সদর", 26.0337, 88.4617, true, false, -1));
        list.add(new LocationPoint("dist-panchagarh", "পঞ্চগড় (তেঁতুলিয়া বাংলাবান্ধা রুট)", "Panchagarh Tetulia", "পঞ্চগড়", "রংপুর", "সর্বউত্তরের জেলা সদর", 26.3411, 88.5542, true, false, -1));

        // Mymensingh Division (4 Districts)
        list.add(new LocationPoint("dist-mymensingh", "ময়মনসিংহ (মাসকান্দা / পাটগুদাম)", "Mymensingh BAU", "ময়মনসিংহ", "ময়মনসিংহ", "বিভাগ ও জেলা সদর", 24.7471, 90.4203, true, false, -1));
        list.add(new LocationPoint("dist-jamalpur", "জামালপুর সদর", "Jamalpur", "জামালপুর", "ময়মনসিংহ", "জেলা সদর", 24.9375, 89.9378, true, false, -1));
        list.add(new LocationPoint("dist-netrokona", "নেত্রকোনা সদর (দুর্গাপুর রুট)", "Netrokona", "নেত্রকোনা", "ময়মনসিংহ", "জেলা সদর", 24.8709, 90.7279, true, false, -1));
        list.add(new LocationPoint("dist-sherpur", "শেরপুর সদর", "Sherpur", "শেরপুর", "ময়মনসিংহ", "জেলা সদর", 25.0205, 90.0153, false, false, -1));

        this.locations = Collections.unmodifiableList(list);
    }

    public List<LocationPoint> getAllLocations() {
        return locations;
    }

    public List<LocationPoint> getAllDistrictHubs() {
        return locations.stream()
                .filter(loc -> loc.id().startsWith("dist-"))
                .toList();
    }

    public List<LocationPoint> getMetroStations() {
        return locations.stream()
                .filter(loc -> loc.metroStationIndex() >= 0)
                .sorted(Comparator.comparingInt(LocationPoint::metroStationIndex))
                .toList();
    }

    public LocationPoint findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (LocationPoint loc : locations) {
            if (loc.id().equalsIgnoreCase(id.trim())) {
                return loc;
            }
        }
        return null;
    }

    /**
     * Finds the closest known Bangladesh transit hub within maxKm, or null if none is near.
     */
    public LocationPoint findNearestKnownHub(double lat, double lon, double maxKm) {
        LocationPoint best = null;
        double bestDist = maxKm;
        for (LocationPoint loc : locations) {
            double d = BanglaNumberUtil.haversineKm(lat, lon, loc.lat(), loc.lon());
            if (d < bestDist) {
                bestDist = d;
                best = loc;
            }
        }
        return best;
    }

    /**
     * Finds the nearest Dhaka Metro Rail MRT-6 station within maxKm (default ~2.8 km walkable/rickshaw feeder).
     */
    public LocationPoint findNearestMetroStation(double lat, double lon, double maxKm) {
        LocationPoint best = null;
        double bestDist = maxKm;
        for (LocationPoint loc : locations) {
            if (loc.metroStationIndex() >= 0) {
                double d = BanglaNumberUtil.haversineKm(lat, lon, loc.lat(), loc.lon());
                if (d <= bestDist) {
                    bestDist = d;
                    best = loc;
                }
            }
        }
        return best;
    }

    /**
     * Searches locations in Bangla, English, or Banglish query text.
     */
    public List<LocationPoint> searchLocal(String rawQuery, int limit) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return locations.subList(0, Math.min(limit, locations.size()));
        }
        String q = BanglaNumberUtil.toEnglishDigits(rawQuery.trim().toLowerCase(Locale.ROOT));
        String qBn = BanglaNumberUtil.toBanglaDigits(rawQuery.trim());

        record Scored(LocationPoint loc, int score) {}
        List<Scored> matches = new ArrayList<>();

        for (LocationPoint loc : locations) {
            String nameBn = loc.nameBn();
            String nameEn = loc.nameEn().toLowerCase(Locale.ROOT);
            String distBn = loc.districtBn();

            int score = 0;
            if (nameBn.startsWith(rawQuery.trim()) || nameBn.startsWith(qBn) || nameEn.startsWith(q)) {
                score = 100;
            } else if (nameBn.contains(rawQuery.trim()) || nameBn.contains(qBn) || nameEn.contains(q)) {
                score = 75;
            } else if (distBn.contains(rawQuery.trim()) || distBn.contains(qBn)) {
                score = 50;
            } else {
                // Multi-word token match
                String[] tokens = q.split("\\s+");
                boolean allFound = tokens.length > 0;
                for (String token : tokens) {
                    if (!nameEn.contains(token) && !nameBn.contains(token)) {
                        allFound = false;
                        break;
                    }
                }
                if (allFound) {
                    score = 60;
                }
            }

            if (score > 0) {
                matches.add(new Scored(loc, score));
            }
        }

        matches.sort((a, b) -> Integer.compare(b.score(), a.score()));
        List<LocationPoint> result = new ArrayList<>(Math.min(limit, matches.size()));
        for (int i = 0; i < Math.min(limit, matches.size()); i++) {
            result.add(matches.get(i).loc());
        }
        return result;
    }
}
