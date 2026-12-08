# ভাড়াকত (VaraKoto) — Bangladesh Transit Fare & Road Map Engine

**100% Pure Java Object-Oriented Web Application** built for University OOP / Java Project.

## মূল বৈশিষ্ট্যসমূহ (Key Features)

1. **সম্পূর্ণ জাভা আর্কিটেকচার (100% Pure Java Stack)**:
   - Built strictly on standard JDK (`com.sun.net.httpserver.HttpServer`, `java.net.http.HttpClient`, Virtual Threads, Java Records, Polymorphism, Inheritance, Interfaces) with **zero external JAR dependencies**.
   - Standard Maven structure (`pom.xml`) so it opens directly in **IntelliJ IDEA, NetBeans, Eclipse, or VS Code**, plus 1-click `run.bat` execution on any JDK 21+.
2. **১০টি বাহনের ভাড়া ও ছাত্র হাফ ভাড়া নির্ণয় (10 Polymorphic Transport Modes)**:
   - **সিটি বাস (`CityBusVehicle`)**: BRTA official `৳2.70/km` (min `৳10`), **Student 50% Half-Fare** (`ছাত্র হাফ ভাড়া`), BRTC `৳5` min rule, and real Dhaka route bus suggestions (*বিআরটিসি, রাইদা, ভিক্টর ক্লাসিক, বিহঙ্গ, মিরপুর লিংক, দেওয়ান, মৌমিতা* ইত্যাদি).
   - **ঢাকা মেট্রোরেল (`MetroRailVehicle`)**: Official DMTCL 16×16 station fare matrix (`৳20 – ৳100`) + **10% MRT/Rapid Pass discount**.
   - **সিএনজি অটোরিকশা (`CngAutoVehicle`)**: Dual comparison of **Official BRTA Meter Fare** (`৳40` first 2 km + `৳12/km` + waiting) vs **Practical Street Negotiated Fare** + District Shared CNG.
   - **রিকশা (`PedalRickshawVehicle`)** ও **ইজিবাইক / লেগুনা (`EasybikeLegunaVehicle`)**: Neighborhood & local shared seat rates with student concession.
   - **মোটরবাইক রাইড (`MotorbikeRideVehicle`)** ও **প্রাইভেট কার (`PrivateCarRideVehicle`)**: Pathao / Uber Bangladesh fare algorithms + multi-passenger cost-per-person splitting.
   - **আন্তঃজেলা বাস (`IntercityBusVehicle`)**, **বাংলাদেশ রেলওয়ে (`RailwayTrainVehicle`)**, ও **নৌ-পথে লঞ্চ (`RiverLaunchVehicle`)**: Covers **all 64 Districts of Bangladesh**, including Padma Bridge & Jamuna Bridge corridors, Non-AC vs AC Business coaches, Shovon Chair vs Snigdha AC trains, and BIWTA Deck vs Cabin launch fares.
3. **ফ্রি বাংলাদেশ রোড ম্যাপ ও জিপিএস (Free Bangladesh Road Map & Live GPS)**:
   - Real road routing across Bangladesh via **OSRM Driving Road API** (`router.project-osrm.org`) + **OpenStreetMap Nominatim BD** (`countrycodes=bd`) + offline Bangladesh Highway Corridor fallback.
   - Live GPS **আমার অবস্থান** button + Tap-on-Map origin/destination pin mode.
4. **ডিজাইন (Monochromatic Uber-Inspired Mobile & PC UI)**:
   - Designed with **Anek Bangla** Bangla typography, strict 4px spacing grid, monochromatic graphite-ink surfaces with **zero gradients**, **one major highlight color** (`#05944F` Transit Emerald), custom soft-3D Bangladesh vehicle renders, responsive **Phone Bottom-Sheet UI**, **PC Split-Screen UI**, and a 1-click **`ফোন ভিউ`** simulator toggle on desktop.

## কীভাবে চালাবেন (How to Run)

### Option 1: Windows One-Click (`run.bat`)
```powershell
.\run.bat
```
Then open: `http://localhost:8080`

### Option 2: Command Line (`javac` & `java`)
```powershell
New-Item -ItemType Directory -Force target\classes | Out-Null
$files = (Get-ChildItem -Recurse -Filter *.java src\main\java).FullName
javac -encoding UTF-8 -d target\classes $files
Copy-Item -Recurse -Force src\main\resources\* target\classes\
java "-Dfile.encoding=UTF-8" -cp target\classes bd.vara.Main
```

### Option 3: IDE (IntelliJ IDEA / Eclipse / NetBeans / VS Code)
Open the folder `Vara` (`pom.xml`) and run `bd.vara.Main`.
