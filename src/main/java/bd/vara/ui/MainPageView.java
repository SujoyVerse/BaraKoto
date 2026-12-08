package bd.vara.ui;

/**
 * Pure Java Server-Side HTML Document View Builder for VaraKoto (ভাড়াকত).
 * Uses zero emojis, crisp 1.5px stroke Lucide SVGs, Anek Bangla typography, and
 * server-injected initial data.
 */
public final class MainPageView {

  private MainPageView() {
  }

  public static String renderHtml(String initialCatalogJson, String initialFareJson, String initialReportsJson) {
    return """
        <!DOCTYPE html>
        <html lang="bn">
        <head>
          <meta charset="UTF-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <title>ভাড়াকত — বাংলাদেশের যেকোনো পথের সঠিক ভাড়া ও রুট ম্যাপ</title>
          <meta name="description" content="বাস, মেট্রোরেল, সিএনজি, রিকশা, ট্রেন ও লঞ্চের সাধারণ ও ছাত্র ভাড়া নির্ণয় এবং বাংলাদেশের রাস্তার ম্যাপ।" />
          <link rel="icon" type="image/png" href="/images/favicon.png?v=3" />
          <link rel="apple-touch-icon" sizes="192x192" href="/images/icon-192.png?v=3" />

          <link rel="preconnect" href="https://fonts.googleapis.com" />
          <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
          <link href="https://fonts.googleapis.com/css2?family=Anek+Bangla:wght@400;500;600&display=swap" rel="stylesheet" />

          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" crossorigin="" />
          <link rel="stylesheet" href="/assets/app.css" />
        </head>
        <body>
          <!-- TOP HEADER BAR -->
          <header class="topbar">
            <a href="/" class="brand" aria-label="ভাড়াকত হোম">
              <span class="brand-mark">
                <img src="/images/logo.jpg?v=3" alt="ভাড়াকত লোগো" class="brand-logo-img" width="44" height="44" />
              </span>
              <span class="brand-text-wrap">
                <span class="brand-name">ভাড়াকত</span>
                <span class="brand-tagline">সারা বাংলাদেশের রুট ও ভাড়া নির্ণয়</span>
              </span>
            </a>

            <nav class="nav-links" aria-label="প্রধান মেনু">
              <button type="button" class="nav-btn active" id="nav-route-btn">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="6" cy="19" r="3"/><path d="M9 19h8.5a3.5 3.5 0 0 0 0-7h-11a3.5 3.5 0 0 1 0-7H15"/><circle cx="18" cy="5" r="3"/></svg>
                <span>রুট ও ভাড়া</span>
              </button>
              <button type="button" class="nav-btn" id="open-districts-btn">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><polygon points="3 6 9 3 15 6 21 3 21 18 15 21 9 18 3 21"/><line x1="9" x2="9" y1="3" y2="18"/><line x1="15" x2="15" y1="6" y2="21"/></svg>
                <span>৬৪ জেলার তালিকা</span>
              </button>
              <button type="button" class="nav-btn" id="open-metro-btn">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect width="16" height="16" x="4" y="3" rx="2"/><path d="M4 11h16"/><path d="M12 3v8"/><path d="m8 19-2 3"/><path d="m18 22-2-3"/><path d="M8 15h.01"/><path d="M16 15h.01"/></svg>
                <span>মেট্রোরেল চার্ট</span>
              </button>
              <button type="button" class="nav-btn" id="open-reports-btn">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
                <span>ভাড়া যাচাই</span>
              </button>
            </nav>

            <div class="topbar-actions">
              <button type="button" class="btn-outline" id="mobile-districts-trigger" title="৬৪ জেলার তালিকা" aria-label="৬৪ জেলার তালিকা">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><polygon points="3 6 9 3 15 6 21 3 21 18 15 21 9 18 3 21"/><line x1="9" x2="9" y1="3" y2="18"/><line x1="15" x2="15" y1="6" y2="21"/></svg>
                <span class="mobile-action-label">৬৪ জেলা</span>
              </button>

              <button type="button" class="btn-outline hide-mobile" id="toggle-phone-view-btn" title="মোবাইল ও পিসি প্রিভিউ পরিবর্তন">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect width="14" height="20" x="5" y="2" rx="2" ry="2"/><path d="M12 18h.01"/></svg>
                <span id="phone-view-label">ফোন ভিউ</span>
              </button>

              <button type="button" class="btn-gps" id="locate-me-btn" title="আমার অবস্থান" aria-label="আমার বর্তমান অবস্থান">
                <span class="gps-dot" aria-hidden="true"></span>
                <svg class="gps-icon-svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M12 2v3"/><path d="M12 19v3"/><path d="M2 12h3"/><path d="M19 12h3"/></svg>
                <span class="mobile-action-label">আমার অবস্থান</span>
              </button>
            </div>
          </header>

          <!-- MAIN WORKSPACE (SPLIT ON PC, MAP + BOTTOM SHEET ON PHONE) -->
          <main class="workspace-outer">
            <div class="app-shell state-empty" id="app-shell">

              <!-- MOBILE DYNAMIC BACKDROP OVERLAY -->
              <div class="sheet-backdrop" id="sheet-backdrop" aria-hidden="true"></div>

              <!-- FLOATING REOPEN PILL WHEN BOTTOM SHEET IS CLOSED -->
              <button type="button" class="sheet-reopen-btn" id="sheet-reopen-btn" aria-label="প্যানেল খুলুন">
                <span class="sheet-reopen-pill-dot" aria-hidden="true"></span>
                <span id="sheet-reopen-label">রুট ও ভাড়া দেখুন</span>
              </button>

              <!-- CONTROL PANEL / COMPOSER / NATIVE-SPRING BOTTOM SHEET -->
              <section class="control-sheet" id="control-sheet" aria-label="ভাড়া ও গন্তব্য প্যানেল">
                <div class="sheet-grabber" id="sheet-grabber" role="button" tabindex="0" aria-label="শিট টেনে ছোট বা বড় করুন" aria-expanded="false"><div class="sheet-grabber-bar"></div></div>

                <div class="sheet-scroll" id="sheet-scroll">
                <div class="sheet-inner">
                  <div class="composer-header" id="composer-header">
                    <h1 class="composer-title">কোথায় যেতে চান</h1>
                    <p class="composer-subtitle">বাস, মেট্রোরেল, ট্রেন ও সিএনজির সঠিক ভাড়া ও রুট</p>
                  </div>

                  <!-- UBER-STYLE ORIGIN / DESTINATION TIMELINE INPUT -->
                  <div class="route-card">
                    <div class="timeline-row">
                      <div class="timeline-rail" aria-hidden="true">
                        <span class="rail-dot-origin"></span>
                        <span class="rail-line"></span>
                        <span class="rail-square-dest"></span>
                      </div>

                      <div class="inputs-stack">
                        <div class="input-box" id="origin-box">
                          <span class="input-tag">শুরু</span>
                          <input type="text" class="place-input" id="origin-input" autocomplete="off" placeholder="কোথা থেকে যাত্রা?" />
                          <button type="button" class="input-icon-btn gps-inline" id="origin-gps-btn" title="বর্তমান জিপিএস অবস্থান নিন" aria-label="বর্তমান জিপিএস অবস্থান নিন">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M12 2v3"/><path d="M12 19v3"/><path d="M2 12h3"/><path d="M19 12h3"/></svg>
                          </button>
                          <div class="autocomplete-menu" id="origin-ac"></div>
                        </div>

                        <div class="input-box" id="dest-box">
                          <span class="input-tag">গন্তব্য</span>
                          <input type="text" class="place-input" id="dest-input" autocomplete="off" placeholder="কোথায় যেতে চান? (যেমন: মতিঝিল, সিলেট)" />
                          <div class="autocomplete-menu" id="dest-ac"></div>
                        </div>
                      </div>

                      <div class="route-side-actions">
                        <button type="button" class="swap-btn" id="swap-route-btn" title="শুরু ও গন্তব্য অদলবদল করুন" aria-label="শুরু ও গন্তব্য অদলবদল করুন">
                          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="m3 16 4 4 4-4"/><path d="M7 20V4"/><path d="m21 8-4-4-4 4"/><path d="M17 4v16"/></svg>
                        </button>
                        <button type="button" class="reset-route-btn" id="reset-route-btn" title="সব মুছে নতুন রুট দিন" aria-label="রুট রিসেট করুন">
                          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"/><path d="M3 3v5h5"/></svg>
                        </button>
                      </div>
                    </div>

                    <div class="map-pick-row" role="group" aria-label="ম্যাপ থেকে নির্বাচন">
                      <button type="button" class="map-pick-pill origin-pick" id="origin-map-btn" title="ম্যাপ থেকে শুরুর স্থান দিন">
                        <span class="pick-marker-dot" aria-hidden="true"></span>
                        <span>ম্যাপে শুরু</span>
                      </button>
                      <button type="button" class="map-pick-pill dest-pick" id="dest-map-btn" title="ম্যাপ থেকে গন্তব্য দিন">
                        <span class="pick-marker-sq" aria-hidden="true"></span>
                        <span>ম্যাপে গন্তব্য</span>
                      </button>
                    </div>
                  </div>

                  <!-- EMPTY-STATE ACTIONS -->
                  <div class="composer-actions" id="composer-actions">
                    <button type="button" class="composer-student-toggle" id="composer-student-btn" aria-pressed="false">
                      <span class="composer-check-box" aria-hidden="true"></span>
                      <span>ছাত্র হাফ ভাড়া</span>
                    </button>
                    <button type="button" class="composer-submit-btn" id="composer-submit-btn">
                      <span>ভাড়া ও রুট দেখুন</span>
                    </button>
                  </div>

                  <!-- ROUTE RESULTS AREA (HIDDEN UNTIL A ROUTE IS SELECTED) -->
                  <div class="route-results-area" id="route-results-area">
                  <!-- STUDENT / REGULAR FARE & PASSENGER STEPPER -->
                  <div class="commuter-controls">
                    <div class="fare-type-switch" role="tablist" aria-label="ভাড়ার ধরন">
                      <button type="button" class="fare-mode-tab active-regular" id="mode-regular-btn">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                        <span>সাধারণ ভাড়া</span>
                      </button>
                      <button type="button" class="fare-mode-tab" id="mode-student-btn">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/></svg>
                        <span>ছাত্র ভাড়া (হাফ)</span>
                      </button>
                    </div>

                    <div class="trip-meta-bar">
                      <div class="stepper-control">
                        <span>যাত্রী</span>
                        <button type="button" class="step-btn" id="pax-minus-btn" aria-label="যাত্রী কমান">−</button>
                        <span class="stepper-val" id="pax-count-label">১ জন</span>
                        <button type="button" class="step-btn" id="pax-plus-btn" aria-label="যাত্রী বাড়ান">+</button>
                      </div>

                      <button type="button" class="roundtrip-btn" id="roundtrip-toggle-btn">
                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M17 2l4 4-4 4"/><path d="M3 11v-1a4 4 0 0 1 4-4h14"/><path d="M7 22l-4-4 4-4"/><path d="M21 13v1a4 4 0 0 1-4 4H3"/></svg>
                        <span id="roundtrip-label">একমুখী যাত্রা</span>
                      </button>
                    </div>

                    <div class="student-notice" id="student-savings-banner">
                      <span id="student-savings-text">ছাত্র আইডি কার্ড প্রদর্শনে সিটি বাসে ৫০% হাফ ভাড়া সক্রিয়</span>
                    </div>
                  </div>

                  <!-- WALKING DIRECTIVE BANNER (WHEN DISTANCE <= 1 KM) -->
                  <div class="walk-directive-card" id="walk-directive-banner" role="status">
                    <div class="walk-icon-box" aria-hidden="true">
                      <img src="/images/vehicles/walk.jpg" alt="হেঁটে যান" style="width:48px; height:40px; object-fit:contain; mix-blend-mode:multiply;" />
                    </div>
                    <div style="display:flex; flex-direction:column; gap:2px;">
                      <span style="font-size:14px; font-weight:600;" id="walk-directive-title">দূরত্ব ১ কিমির মধ্যে — হেঁটে যাওয়ার পরামর্শ</span>
                      <span style="font-size:12px; line-height:1.4;" id="walk-directive-sub">এই সংক্ষিপ্ত পথে কোনো বাহন না নিয়ে সরাসরি হেঁটে যান।</span>
                    </div>
                  </div>

                  <!-- STEP-BY-STEP BUS, TRANSFER & LAST-MILE FEEDER JOURNEY PLANNER -->
                  <div id="journey-planner-container"></div>

                  <!-- CATEGORY FILTER -->
                  <div class="category-tabs" id="category-tabs">
                    <button type="button" class="cat-tab active" data-cat="all">সব বাহন</button>
                    <button type="button" class="cat-tab" data-cat="city">শহরের বাহন</button>
                    <button type="button" class="cat-tab" data-cat="rideshare">রাইড ও রিজার্ভ</button>
                    <button type="button" class="cat-tab" data-cat="intercity">দূরপাল্লা</button>
                  </div>

                  <!-- VEHICLE QUOTES HEADER -->
                  <div class="vehicles-section-head">
                    <span class="section-title" id="vehicles-heading">উপলব্ধ বাহন ও ভাড়া</span>
                    <span class="route-summary-inline" id="inline-distance-time"></span>
                  </div>

                  <!-- UBER-STYLE 3D VEHICLE LIST -->
                  <div class="vehicle-list" id="vehicle-list"></div>

                  <!-- SELECTED VEHICLE FARE BREAKDOWN -->
                  <div id="breakdown-container"></div>
                  </div>
                </div>
                </div>
              </section>

              <!-- INTERACTIVE BANGLADESH ROAD MAP -->
              <section class="map-stage" aria-label="বাংলাদেশের রাস্তার ম্যাপ">
                <div class="map-overlay-top">
                  <div class="map-pill">
                    <div class="map-stat-group">
                      <div class="map-stat-item">
                        <span class="map-stat-label">রাস্তার দূরত্ব</span>
                        <span class="map-stat-value" id="map-dist-val">-- কিমি</span>
                      </div>
                      <div class="map-stat-divider"></div>
                      <div class="map-stat-item">
                        <span class="map-stat-label">সর্বনিম্ন ভাড়া</span>
                        <span class="map-stat-value accent-val" id="map-min-fare">৳--</span>
                      </div>
                      <div class="map-stat-divider map-stat-hide-sm"></div>
                      <div class="map-stat-item map-stat-hide-sm">
                        <span class="map-stat-label">দ্রুততম সময়</span>
                        <span class="map-stat-value" id="map-fast-time">-- মিনিট</span>
                      </div>
                    </div>
                  </div>
                </div>

                <div id="bd-map"></div>
              </section>

            </div>
          </main>

          <!-- MODAL 1: 64 DISTRICTS OF BANGLADESH DIRECTORY -->
          <div class="modal-backdrop" id="districts-modal" role="dialog" aria-modal="true">
            <div class="modal-panel">
              <div class="modal-head">
                <span class="modal-title">বাংলাদেশের ৬৪ জেলার ভাড়া ও রুট নির্বাচন</span>
                <button type="button" class="modal-close" data-close="districts-modal" aria-label="বন্ধ করুন">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 6 6 18"/><path d="m6 6 12 12"/></svg>
                </button>
              </div>
              <div class="modal-body">
                <div style="display:flex; gap:8px; align-items:center;">
                  <input type="text" class="clean-input" id="district-filter-input" placeholder="জেলার নাম লিখুন (যেমন: কক্সবাজার, সিলেট, রাজশাহী, বরিশাল)" />
                  <select class="clean-select" id="district-target-role" style="width:170px;">
                    <option value="dest">গন্তব্য হিসেবে সেট</option>
                    <option value="origin">শুরু হিসেবে সেট</option>
                  </select>
                </div>
                <div class="district-grid" id="districts-grid"></div>
              </div>
            </div>
          </div>

          <!-- MODAL 2: DHAKA METRO RAIL MRT-6 OFFICIAL CHART -->
          <div class="modal-backdrop" id="metro-modal" role="dialog" aria-modal="true">
            <div class="modal-panel">
              <div class="modal-head">
                <span class="modal-title">ঢাকা মেট্রোরেল (MRT Line-6) অফিসিয়াল ভাড়া তালিকা</span>
                <button type="button" class="modal-close" data-close="metro-modal" aria-label="বন্ধ করুন">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 6 6 18"/><path d="m6 6 12 12"/></svg>
                </button>
              </div>
              <div class="modal-body">
                <div class="metro-calc-bar">
                  <select class="clean-select" id="metro-from-select"></select>
                  <select class="clean-select" id="metro-to-select"></select>
                  <button type="button" class="btn-gps" id="apply-metro-route-btn">ম্যাপে দেখুন</button>
                </div>
                <div class="policy-box">
                  <span>ডিএমটিসিএল নির্ধারিত একক যাত্রার সর্বনিম্ন ভাড়া ৳২০ এবং উত্তরা উত্তর থেকে মতিঝিল সর্বোচ্চ ভাড়া ৳১০০।</span>
                  <span>এমআরটি পাস বা র‍্যাপিড পাস ব্যবহারে প্রতিটি রুটে ১০% ছাড় পাওয়া যায়।</span>
                </div>
              </div>
            </div>
          </div>

          <!-- MODAL 3: COMMUNITY FARE VERIFICATION & REPORT -->
          <div class="modal-backdrop" id="reports-modal" role="dialog" aria-modal="true">
            <div class="modal-panel">
              <div class="modal-head">
                <span class="modal-title">যাত্রীদের বাস্তব ভাড়া যাচাই ও রিপোর্ট</span>
                <button type="button" class="modal-close" data-close="reports-modal" aria-label="বন্ধ করুন">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 6 6 18"/><path d="m6 6 12 12"/></svg>
                </button>
              </div>
              <div class="modal-body">
                <form class="report-form" id="community-report-form">
                  <input type="text" class="clean-input" id="rep-origin" placeholder="কোথা থেকে" required />
                  <input type="text" class="clean-input" id="rep-dest" placeholder="কোথায় গিয়েছেন" required />
                  <input type="text" class="clean-input" id="rep-vehicle" placeholder="বাহনের নাম (যেমন: বিহঙ্গ বাস, সিএনজি)" required />
                  <input type="text" class="clean-input" id="rep-fare" placeholder="প্রদত্ত ভাড়া (টাকা)" required />
                  <input type="text" class="clean-input full-span" id="rep-note" placeholder="সংক্ষিপ্ত অভিজ্ঞতা বা নোট (ঐচ্ছিক)" />
                  <label style="display:flex; align-items:center; gap:8px; font-size:13px;">
                    <input type="checkbox" id="rep-student" />
                    <span>এটি ছাত্র হাফ ভাড়া ছিল</span>
                  </label>
                  <button type="submit" class="btn-primary-action">ভাড়া রিপোর্ট জমা দিন</button>
                </form>

                <div class="section-title">সাম্প্রতিক যাচাইকৃত ভাড়াসমূহ</div>
                <div class="report-list" id="reports-list"></div>
              </div>
            </div>
          </div>

          <div class="toast-banner" id="toast-banner"></div>

          <script>
            window.__INITIAL_CATALOG__ = __CATALOG_JSON__;
            window.__INITIAL_FARE__ = __FARE_JSON__;
            window.__INITIAL_REPORTS__ = __REPORTS_JSON__;
          </script>
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js" crossorigin=""></script>
          <script src="/assets/app.js"></script>
        </body>
        </html>
        """
        .replace("__CATALOG_JSON__", initialCatalogJson)
        .replace("__FARE_JSON__", initialFareJson)
        .replace("__REPORTS_JSON__", initialReportsJson);
  }
}
