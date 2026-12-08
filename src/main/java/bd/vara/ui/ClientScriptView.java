package bd.vara.ui;

/**
 * Pure Java generator for the browser map & UI state bridge (/assets/app.js).
 * Connects Leaflet OpenStreetMap Bangladesh road rendering, Transfer Pins, Step-by-Step Multi-Bus Journey Planner,
 * Interactive Bus Stoppage Inspector, and Navigator Geolocation to the Java backend APIs.
 */
public final class ClientScriptView {

    private ClientScriptView() {
    }

    public static String renderJs() {
        return renderCoreScript() + renderBottomSheetAndBootScript();
    }

    private static String renderCoreScript() {
        return """
                (function () {
                  'use strict';

                  const BANGLA_DIGITS = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];
                  function toBn(val) {
                    return String(val).replace(/[0-9]/g, d => BANGLA_DIGITS[Number(d)]);
                  }

                  const catalog = window.__INITIAL_CATALOG__ || { presets: [], districts: [], metroStations: [], allHubs: [] };
                  let currentResponse = window.__INITIAL_FARE__ || null;
                  let reports = window.__INITIAL_REPORTS__ || [];

                  const state = {
                    origin: currentResponse ? currentResponse.origin : null,
                    destination: currentResponse ? currentResponse.destination : null,
                    studentMode: false,
                    passengers: 1,
                    roundTrip: false,
                    activeCategory: 'all',
                    selectedPlanIndex: 0,
                    expandedBusKey: null, // 'legIdx:busId'
                    showFullRouteForKey: false,
                    selectedVehicleId: currentResponse && currentResponse.quotes && currentResponse.quotes.length
                      ? currentResponse.quotes[0].vehicleId
                      : null,
                    pinMode: null,
                    phonePreview: false
                  };

                  // Initialize Monochromatic Bangladesh Leaflet Map
                  const map = L.map('bd-map', {
                    zoomControl: false,
                    attributionControl: true
                  }).setView([23.777, 90.389], 12);

                  L.control.zoom({ position: 'bottomright' }).addTo(map);

                  const baseLayer = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
                    maxZoom: 19,
                    maxNativeZoom: 19,
                    detectRetina: true,
                    attribution: '&copy; OpenStreetMap বাংলাদেশ'
                  }).addTo(map);

                  baseLayer.on('tileerror', function () {
                    L.tileLayer('https://{s}.tile.openstreetmap.fr/hot/{z}/{x}/{y}.png', {
                      maxZoom: 19,
                      detectRetina: true
                    }).addTo(map);
                  });

                  let routeLayers = [];
                  let originMarker = null;
                  let destMarker = null;
                  let transferMarkers = [];
                  let gpsCircle = null;

                  // DOM references
                  const appShellEl = document.getElementById('app-shell');
                  const sheetEl = document.getElementById('control-sheet');
                  const sheetGrabber = document.getElementById('sheet-grabber');
                  const sheetScroll = document.getElementById('sheet-scroll');
                  const sheetBackdrop = document.getElementById('sheet-backdrop');
                  const sheetReopenBtn = document.getElementById('sheet-reopen-btn');
                  const sheetReopenLabel = document.getElementById('sheet-reopen-label');
                  const originInput = document.getElementById('origin-input');
                  const destInput = document.getElementById('dest-input');
                  const composerStudentBtn = document.getElementById('composer-student-btn');
                  const composerSubmitBtn = document.getElementById('composer-submit-btn');
                  const originAc = document.getElementById('origin-ac');
                  const destAc = document.getElementById('dest-ac');
                  const journeyContainerEl = document.getElementById('journey-planner-container');
                  const vehicleListEl = document.getElementById('vehicle-list');
                  const breakdownEl = document.getElementById('breakdown-container');
                  const presetsEl = document.getElementById('presets-container');
                  const mapDistVal = document.getElementById('map-dist-val');
                  const mapMinFare = document.getElementById('map-min-fare');
                  const mapFastTime = document.getElementById('map-fast-time');
                  const inlineSummary = document.getElementById('inline-distance-time');
                  const paxLabel = document.getElementById('pax-count-label');
                  const studentBanner = document.getElementById('student-savings-banner');
                  const studentBannerText = document.getElementById('student-savings-text');
                  const toastEl = document.getElementById('toast-banner');

                  let toastTimer = null;
                  function showToast(msg) {
                    toastEl.textContent = msg;
                    toastEl.classList.add('show');
                    clearTimeout(toastTimer);
                    toastTimer = setTimeout(() => toastEl.classList.remove('show'), 3200);
                  }

                  function escapeHtml(str) {
                    return String(str || '')
                      .replace(/&/g, '&amp;')
                      .replace(/</g, '&lt;')
                      .replace(/>/g, '&gt;')
                      .replace(/"/g, '&quot;');
                  }

                  function renderPresets() {
                    if (!presetsEl) return;
                    presetsEl.innerHTML = catalog.presets.map(p => {
                      const isActive = state.origin && state.destination
                        && state.origin.id === p.originId && state.destination.id === p.destinationId;
                      return `<button type="button" class="preset-chip ${isActive ? 'active' : ''}" data-from="${escapeHtml(p.originId)}" data-to="${escapeHtml(p.destinationId)}">
                        <span>${escapeHtml(p.labelBn)}</span>
                      </button>`;
                    }).join('');

                    presetsEl.querySelectorAll('.preset-chip').forEach(btn => {
                      btn.addEventListener('click', () => {
                        const fromHub = catalog.allHubs.find(h => h.id === btn.dataset.from);
                        const toHub = catalog.allHubs.find(h => h.id === btn.dataset.to);
                        if (fromHub && toHub) {
                          state.origin = fromHub;
                          state.destination = toHub;
                          state.selectedPlanIndex = 0;
                          state.expandedBusKey = null;
                          syncInputsFromState();
                          fetchFares();
                        }
                      });
                    });
                  }

                  function syncInputsFromState() {
                    originInput.value = state.origin ? state.origin.nameBn : '';
                    destInput.value = state.destination ? state.destination.nameBn : '';
                  }

                  function updateShellMode() {
                    if (!appShellEl) return;
                    const hasRoute = Boolean(currentResponse);
                    appShellEl.classList.toggle('state-empty', !hasRoute);
                    appShellEl.classList.toggle('state-active', hasRoute);
                  }

                  function syncStudentModeUi() {
                    if (composerStudentBtn) {
                      composerStudentBtn.classList.toggle('active', state.studentMode);
                      composerStudentBtn.setAttribute('aria-pressed', String(state.studentMode));
                    }
                    const rBtn = document.getElementById('mode-regular-btn');
                    const sBtn = document.getElementById('mode-student-btn');
                    if (rBtn) rBtn.classList.toggle('active-regular', !state.studentMode);
                    if (sBtn) sBtn.classList.toggle('active-student', state.studentMode);
                  }

                  function renderPartialPins() {
                    clearRouteLayers();
                    clearTransferMarkers();
                    if (originMarker) { map.removeLayer(originMarker); originMarker = null; }
                    if (destMarker) { map.removeLayer(destMarker); destMarker = null; }

                    const originIcon = L.divIcon({
                      className: '',
                      html: '<div class="custom-pin-origin"></div>',
                      iconSize: [18, 18],
                      iconAnchor: [9, 9]
                    });
                    const destIcon = L.divIcon({
                      className: '',
                      html: '<div class="custom-pin-dest"></div>',
                      iconSize: [18, 18],
                      iconAnchor: [9, 9]
                    });

                    if (state.origin) {
                      originMarker = L.marker([state.origin.lat, state.origin.lon], { icon: originIcon })
                        .bindTooltip('শুরু: ' + state.origin.nameBn, { direction: 'top', offset: [0, -8] })
                        .addTo(map);
                    }
                    if (state.destination) {
                      destMarker = L.marker([state.destination.lat, state.destination.lon], { icon: destIcon })
                        .bindTooltip('গন্তব্য: ' + state.destination.nameBn, { direction: 'top', offset: [0, -8] })
                        .addTo(map);
                    }

                    if (state.origin && state.destination) {
                      map.fitBounds([[state.origin.lat, state.origin.lon], [state.destination.lat, state.destination.lon]], { padding: [56, 56], maxZoom: 14 });
                    } else if (state.origin) {
                      map.panTo([state.origin.lat, state.origin.lon]);
                    } else if (state.destination) {
                      map.panTo([state.destination.lat, state.destination.lon]);
                    }
                  }

                  function clearTransferMarkers() {
                    transferMarkers.forEach(m => map.removeLayer(m));
                    transferMarkers = [];
                  }

                  function renderTransferPinsForActivePlan(data) {
                    clearTransferMarkers();
                    if (!data || !data.journeyPlans || !data.journeyPlans.length) return;
                    const plan = data.journeyPlans[Math.min(state.selectedPlanIndex, data.journeyPlans.length - 1)];
                    if (!plan || !plan.transferHubs || !plan.transferHubs.length) return;

                    const transferIcon = L.divIcon({
                      className: '',
                      html: '<div class="custom-pin-transfer"></div>',
                      iconSize: [20, 20],
                      iconAnchor: [10, 10]
                    });

                    plan.transferHubs.forEach(hub => {
                      const m = L.marker([hub.lat, hub.lon], { icon: transferIcon })
                        .bindTooltip('ট্রান্সফার / সংযোগ মোড়: ' + hub.nameBn, { direction: 'top', offset: [0, -10] })
                        .addTo(map);
                      transferMarkers.push(m);
                    });
                  }

                  function clearRouteLayers() {
                    routeLayers.forEach(l => map.removeLayer(l));
                    routeLayers = [];
                  }

                  // Draw road/metro/feeder polylines matching the active JourneyPlan 100%
                  function renderMapRoute(data) {
                    if (!data) return;
                    clearRouteLayers();
                    if (originMarker) map.removeLayer(originMarker);
                    if (destMarker) map.removeLayer(destMarker);

                    const plans = data.journeyPlans || [];
                    const activePlan = plans.length
                      ? plans[Math.min(state.selectedPlanIndex, plans.length - 1)]
                      : null;

                    const allBoundsPoints = [];

                    if (activePlan && activePlan.legs && activePlan.legs.length) {
                      activePlan.legs.forEach(leg => {
                        const coords = (leg.geometry && leg.geometry.length >= 2)
                          ? leg.geometry
                          : [[leg.fromLat, leg.fromLon], [leg.toLat, leg.toLon]];

                        coords.forEach(pt => allBoundsPoints.push(pt));

                        const isFeederOrWalk = leg.modeCode === 'walk' || leg.modeCode === 'feeder';
                        const isMetro = leg.modeCode === 'metro';
                        const isTrain = leg.modeCode === 'train';

                        const halo = L.polyline(coords, {
                          color: '#FFFFFF',
                          weight: (isMetro || isTrain) ? 8.5 : 8,
                          opacity: 0.92,
                          lineCap: 'round',
                          lineJoin: 'round'
                        }).addTo(map);

                        const line = L.polyline(coords, {
                          color: isMetro ? '#05944F' : (isTrain ? '#036B38' : (isFeederOrWalk ? '#52525B' : (state.studentMode ? '#05944F' : '#111113'))),
                          weight: (isMetro || isTrain) ? 5 : (isFeederOrWalk ? 3.5 : 4.5),
                          opacity: 1,
                          dashArray: isFeederOrWalk ? '7, 8' : (isTrain ? '10, 6' : null),
                          lineCap: 'round',
                          lineJoin: 'round'
                        }).bindTooltip(leg.legRoleBn + ': ' + leg.fromStopBn + ' → ' + leg.toStopBn, { sticky: true }).addTo(map);

                        routeLayers.push(halo, line);

                        if (isMetro || isTrain) {
                          const prefixLabel = isMetro ? 'মেট্রো' : 'রেলস্টেশন';
                          const startCircle = L.circleMarker([leg.fromLat, leg.fromLon], {
                            radius: 6,
                            color: '#FFFFFF',
                            weight: 2,
                            fillColor: '#05944F',
                            fillOpacity: 1
                          }).bindTooltip(prefixLabel + ' বোর্ডিং: ' + leg.fromStopBn, { direction: 'top' }).addTo(map);
                          const endCircle = L.circleMarker([leg.toLat, leg.toLon], {
                            radius: 6,
                            color: '#FFFFFF',
                            weight: 2,
                            fillColor: '#111113',
                            fillOpacity: 1
                          }).bindTooltip(prefixLabel + ' নামার স্টেশন: ' + leg.toStopBn, { direction: 'top' }).addTo(map);
                          routeLayers.push(startCircle, endCircle);
                        }
                      });
                    } else {
                      const coords = (data.geometry && data.geometry.length >= 2)
                        ? data.geometry
                        : [[data.origin.lat, data.origin.lon], [data.destination.lat, data.destination.lon]];
                      coords.forEach(pt => allBoundsPoints.push(pt));

                      const halo = L.polyline(coords, {
                        color: '#FFFFFF',
                        weight: 8,
                        opacity: 0.92,
                        lineCap: 'round',
                        lineJoin: 'round'
                      }).addTo(map);
                      const line = L.polyline(coords, {
                        color: state.studentMode ? '#05944F' : '#111113',
                        weight: 4.5,
                        opacity: 1,
                        lineCap: 'round',
                        lineJoin: 'round'
                      }).addTo(map);
                      routeLayers.push(halo, line);
                    }

                    const originIcon = L.divIcon({
                      className: '',
                      html: '<div class="custom-pin-origin"></div>',
                      iconSize: [18, 18],
                      iconAnchor: [9, 9]
                    });

                    const destIcon = L.divIcon({
                      className: '',
                      html: '<div class="custom-pin-dest"></div>',
                      iconSize: [18, 18],
                      iconAnchor: [9, 9]
                    });

                    originMarker = L.marker([data.origin.lat, data.origin.lon], { icon: originIcon })
                      .bindTooltip('শুরু: ' + data.origin.nameBn, { direction: 'top', offset: [0, -8] })
                      .addTo(map);

                    destMarker = L.marker([data.destination.lat, data.destination.lon], { icon: destIcon })
                      .bindTooltip('গন্তব্য: ' + data.destination.nameBn, { direction: 'top', offset: [0, -8] })
                      .addTo(map);

                    renderTransferPinsForActivePlan(data);

                    if (allBoundsPoints.length >= 2) {
                      map.fitBounds(L.latLngBounds(allBoundsPoints), { padding: [42, 42], maxZoom: 15 });
                    }
                  }

                  // =====================================================================
                  // RENDER STEP-BY-STEP BUS, TRANSFER & REMAINING-ROAD JOURNEY PLANNER
                  // =====================================================================
                  function renderJourneyPlanner() {
                    if (!currentResponse || !currentResponse.journeyPlans || !currentResponse.journeyPlans.length) {
                      journeyContainerEl.innerHTML = '';
                      return;
                    }

                    const plans = currentResponse.journeyPlans;
                    if (state.selectedPlanIndex >= plans.length) {
                      state.selectedPlanIndex = 0;
                    }
                    const activePlan = plans[state.selectedPlanIndex];

                    const tabsHtml = plans.length > 1
                      ? `<div class="plan-tabs-row" role="tablist">
                          ${plans.map((pl, idx) => `
                            <button type="button" class="plan-option-tab ${idx === state.selectedPlanIndex ? 'active' : ''}" data-pidx="${idx}">
                              <span>${escapeHtml(pl.badgeBn)}</span>
                            </button>
                          `).join('')}
                        </div>`
                      : '';

                    const legsHtml = (activePlan.legs || []).map((leg, legIdx) => {
                      const isFeeder = leg.modeCode === 'feeder' || leg.modeCode === 'walk';
                      const buses = leg.availableBuses || [];

                      // Interactive bus name chips
                      let busesBlockHtml = '';
                      if (buses.length > 0) {
                        const chipsHtml = buses.map(bus => {
                          const key = legIdx + ':' + bus.id;
                          const isExp = state.expandedBusKey === key;
                          return `<button type="button" class="bus-name-chip ${isExp ? 'expanded' : ''}" data-bkey="${escapeHtml(key)}">
                            <span>${escapeHtml(bus.busNameBn)}</span>
                          </button>`;
                        }).join('');

                        // Expanded bus stoppage inspector if one of this leg's buses is selected
                        let expandedDrawerHtml = '';
                        const activeBus = buses.find(b => (legIdx + ':' + b.id) === state.expandedBusKey);
                        if (activeBus) {
                          const stopsToShow = state.showFullRouteForKey
                            ? (activeBus.fullRouteStopsBn || [])
                            : (activeBus.segmentStopsBn && activeBus.segmentStopsBn.length ? activeBus.segmentStopsBn : activeBus.fullRouteStopsBn || []);

                          const stopsNodesHtml = stopsToShow.map((st, sIdx) => {
                            const isBoard = st === activeBus.boardStopBn;
                            const isAlight = st === activeBus.alightStopBn;
                            const cls = isBoard ? 'board-highlight' : (isAlight ? 'alight-highlight' : '');
                            const arrow = sIdx < stopsToShow.length - 1 ? '<span>→</span>' : '';
                            return `<span class="stop-node ${cls}">${escapeHtml(st)}</span>${arrow}`;
                          }).join('');

                          const canToggleFull = (activeBus.fullRouteStopsBn || []).length > (activeBus.segmentStopsBn || []).length;
                          const toggleBtnHtml = canToggleFull
                            ? `<button type="button" class="v-tag accent-tag" id="toggle-full-bus-stops-btn" style="cursor:pointer;">
                                ${state.showFullRouteForKey ? 'শুধু আপনার অংশ দেখুন' : 'বাসের পুরো রুট দেখুন (' + toBn(activeBus.fullRouteStopsBn.length) + ' স্টপ)'}
                              </button>`
                            : '';

                          expandedDrawerHtml = `<div class="bus-route-drawer">
                            <div class="bus-drawer-head">
                              <span>${escapeHtml(activeBus.busNameBn)} — ${escapeHtml(activeBus.corridorTitleBn)}</span>
                              ${toggleBtnHtml}
                            </div>
                            <div style="color:var(--text-muted); font-size:11px;">
                              ${escapeHtml(activeBus.serviceTypeBn)}${activeBus.studentHalfFare ? ' · ছাত্র হাফ ভাড়া প্রযোজ্য' : ''}
                            </div>
                            <div class="stops-chain">${stopsNodesHtml}</div>
                          </div>`;
                        }

                        const isTrainLeg = leg.modeCode === 'train';
                        const chipPrompt = isTrainLeg
                          ? `ট্রেন (${toBn(buses.length)}টি)`
                          : `বাস (${toBn(buses.length)}টি)`;
                        busesBlockHtml = `<div class="bus-chips-block">
                          <span class="bus-chips-caption">${chipPrompt}</span>
                          <div class="bus-chips-list">${chipsHtml}</div>
                          ${expandedDrawerHtml}
                        </div>`;
                      } else if (leg.intermediateStopsBn && leg.intermediateStopsBn.length > 0) {
                        busesBlockHtml = `<div class="bus-chips-caption">স্টেশন: ${escapeHtml(leg.intermediateStopsBn.join(' → '))}</div>`;
                      }

                      // Transfer banner if there is a next leg
                      const nextLeg = activePlan.legs[legIdx + 1];
                      const transferBannerHtml = nextLeg
                        ? `<div class="transfer-alert-bar">
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="M17 2l4 4-4 4"/><path d="M3 11v-1a4 4 0 0 1 4-4h14"/><path d="M7 22l-4-4 4-4"/><path d="M21 13v1a4 4 0 0 1-4 4H3"/></svg>
                            <span>বদল: <strong>${escapeHtml(leg.toStopBn)}</strong> → ${escapeHtml(nextLeg.vehicleLabelBn)}</span>
                          </div>`
                        : '';

                      return `<div class="step-item">
                          <div class="step-rail-col">
                            <span class="step-num-badge ${isFeeder ? 'feeder-badge' : ''}">${escapeHtml(leg.stepNumberBn)}</span>
                            <span class="step-connector-line"></span>
                          </div>
                          <div class="step-body">
                            <div class="step-top-row">
                              <div>
                                <div class="step-role-wrap">
                                  <img src="${escapeHtml(leg.iconUrl || '/images/vehicles/walk.jpg')}" alt="${escapeHtml(leg.vehicleLabelBn)}" class="step-mini-3d" />
                                  <span style="font-size:12px; color:var(--text-secondary); font-weight:500;">${escapeHtml(leg.vehicleLabelBn)}</span>
                                </div>
                                <div class="step-endpoints" style="margin-top:4px;">
                                  ${escapeHtml(leg.fromStopBn)} → ${escapeHtml(leg.toStopBn)}
                                </div>
                              </div>
                              <div class="step-fare-col">
                                <div class="step-fare-val">${escapeHtml(leg.activeFareBn)}</div>
                                <div class="step-dist-val">${escapeHtml(leg.distanceBn)} · ${escapeHtml(leg.durationBn)}</div>
                              </div>
                            </div>
                            ${busesBlockHtml}
                          </div>
                        </div>
                        ${transferBannerHtml}`;
                    }).join('');

                    journeyContainerEl.innerHTML = `<div class="journey-card">
                      <div class="journey-card-head">
                        <div class="journey-head-title">
                          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><circle cx="6" cy="19" r="3"/><path d="M9 19h8.5a3.5 3.5 0 0 0 0-7h-11a3.5 3.5 0 0 1 0-7H15"/><circle cx="18" cy="5" r="3"/></svg>
                          <span>কীভাবে যাবেন</span>
                        </div>
                        <span class="v-tag ${activePlan.hasDirectBus ? 'accent-tag' : ''}">
                          ${activePlan.legs.length === 1 ? 'সরাসরি' : toBn(activePlan.legs.length) + ' ধাপ'}
                        </span>
                      </div>

                      ${tabsHtml}

                      <div class="plan-summary-strip">
                        <div class="plan-sum-left">
                          <span class="plan-sum-title">${escapeHtml(activePlan.titleBn)}</span>
                        </div>
                        <div class="plan-sum-right">
                          <div class="plan-sum-fare">${escapeHtml(activePlan.activeTotalFareBn)}</div>
                          <div class="plan-sum-dur">~${escapeHtml(activePlan.totalDurationBn)}</div>
                        </div>
                      </div>

                      <div class="steps-timeline">
                        ${legsHtml}
                      </div>
                    </div>`;

                    // Wire plan option tabs — switching option updates BOTH instructions AND map route!
                    journeyContainerEl.querySelectorAll('.plan-option-tab').forEach(tab => {
                      tab.addEventListener('click', () => {
                        state.selectedPlanIndex = Number(tab.dataset.pidx);
                        state.expandedBusKey = null;
                        state.showFullRouteForKey = false;
                        renderJourneyPlanner();
                        renderMapRoute(currentResponse);
                      });
                    });

                    // Wire interactive bus chips to expand stoppage sequence
                    journeyContainerEl.querySelectorAll('.bus-name-chip').forEach(chip => {
                      chip.addEventListener('click', () => {
                        const key = chip.dataset.bkey;
                        if (state.expandedBusKey === key) {
                          state.expandedBusKey = null;
                        } else {
                          state.expandedBusKey = key;
                          state.showFullRouteForKey = false;
                        }
                        renderJourneyPlanner();
                      });
                    });

                    const fullToggleBtn = document.getElementById('toggle-full-bus-stops-btn');
                    if (fullToggleBtn) {
                      fullToggleBtn.addEventListener('click', () => {
                        state.showFullRouteForKey = !state.showFullRouteForKey;
                        renderJourneyPlanner();
                      });
                    }
                  }

                  // Render Uber-style 3D vehicle cards and selected breakdown
                  function renderFareResults() {
                    if (!currentResponse) return;

                    mapDistVal.textContent = currentResponse.roadDistanceBn;
                    mapMinFare.textContent = currentResponse.walkingRecommended ? 'ফ্রি (হাঁটা পথ)' : currentResponse.lowestFareBn;
                    mapFastTime.textContent = currentResponse.walkingRecommended ? currentResponse.walkingDurationBn : currentResponse.fastestDurationBn;
                    inlineSummary.textContent = currentResponse.roadDistanceBn + ' · ' + currentResponse.drivingDurationBn;

                    const walkBannerEl = document.getElementById('walk-directive-banner');
                    if (walkBannerEl) {
                      if (currentResponse.walkingRecommended) {
                        walkBannerEl.classList.add('visible');
                        const walkDistText = currentResponse.walkingDistanceBn || currentResponse.roadDistanceBn;
                        document.getElementById('walk-directive-title').textContent =
                          'দূরত্ব ১ কিমির মধ্যে (' + walkDistText + ') — হেঁটে যাওয়ার নির্দেশ';
                        document.getElementById('walk-directive-sub').textContent =
                          'গন্তব্য খুব কাছে হওয়ায় কোনো বাহনের প্রয়োজন নেই। পায়ে হেঁটে আনুমানিক '
                          + currentResponse.walkingDurationBn + ' সময়ে পৌঁছাতে পারবেন (ভাড়া ৳০)।';
                      } else {
                        walkBannerEl.classList.remove('visible');
                      }
                    }

                    if (state.studentMode) {
                      studentBanner.classList.add('visible');
                      if (currentResponse.maxStudentSavings > 0) {
                        studentBannerText.textContent = 'ছাত্র হাফ ভাড়ায় এই রুটে সর্বোচ্চ ' + currentResponse.maxStudentSavingsBn + ' সাশ্রয় হচ্ছে (আইডি কার্ড প্রযোজ্য)';
                      } else {
                        studentBannerText.textContent = 'ছাত্র মোড সক্রিয় · এই দূরপাল্লার রুটে নির্ধারিত হাফ ভাড়া নেই';
                      }
                    } else {
                      studentBanner.classList.remove('visible');
                    }

                    // Render Step-by-Step Bus & Feeder Journey Guide first
                    renderJourneyPlanner();

                    const filtered = currentResponse.quotes.filter(q =>
                      state.activeCategory === 'all' || q.categoryCode === state.activeCategory
                    );

                    if (!filtered.some(q => q.vehicleId === state.selectedVehicleId)) {
                      state.selectedVehicleId = filtered.length ? filtered[0].vehicleId : null;
                    }

                    if (!filtered.length) {
                      vehicleListEl.innerHTML = `<div class="policy-box">এই ক্যাটাগরিতে উক্ত দূরত্বের জন্য কোনো বাহন প্রযোজ্য নয়। 'সব বাহন' ট্যাব নির্বাচন করুন।</div>`;
                      breakdownEl.innerHTML = '';
                      return;
                    }

                    vehicleListEl.innerHTML = filtered.map(q => {
                      const isSelected = q.vehicleId === state.selectedVehicleId;
                      const selClass = isSelected
                        ? (q.studentDiscountApplied ? 'selected-student' : 'selected')
                        : '';
                      const badgeHtml = q.badgeTextBn
                        ? `<span class="v-tag ${q.studentDiscountApplied || q.highlighted ? 'accent-tag' : ''}">${escapeHtml(q.badgeTextBn)}</span>`
                        : '';
                      const strikeHtml = (q.studentDiscountApplied && q.regularTotalFare > q.activeTotalFare)
                        ? `<span class="price-strike">${escapeHtml(q.regularTotalFareBn)}</span>`
                        : '';
                      const perPersonHint = (state.passengers > 1)
                        ? `<span class="price-tier-hint">জনপ্রতি ${escapeHtml(q.perPersonActiveFareBn)}</span>`
                        : (q.secondaryTierLabelBn && q.secondaryTierFareSingleBn
                            ? `<span class="price-tier-hint">${escapeHtml(q.secondaryTierFareSingleBn)}</span>`
                            : '');

                      return `<button type="button" class="vehicle-row ${selClass}" data-vid="${escapeHtml(q.vehicleId)}">
                        <div class="vehicle-thumb-box">
                          <img src="${escapeHtml(q.iconUrl)}" alt="${escapeHtml(q.vehicleNameBn)}" class="vehicle-3d-img" loading="eager" />
                        </div>
                        <div class="vehicle-info">
                          <div class="vehicle-title-line">
                            <span class="vehicle-name">${escapeHtml(q.vehicleNameBn)}</span>
                            ${badgeHtml}
                          </div>
                          <div class="vehicle-sub">${escapeHtml(q.subtitleBn)}</div>
                          <div class="vehicle-meta">
                            <span>${escapeHtml(q.estimatedDurationBn)}</span>
                            <span>·</span>
                            <span>${escapeHtml(q.capacityBn)}</span>
                          </div>
                        </div>
                        <div class="vehicle-price-col">
                          <span class="price-main ${q.studentDiscountApplied ? 'student-highlight' : ''}">${escapeHtml(q.activeTotalFareBn)}</span>
                          ${strikeHtml}
                          ${perPersonHint}
                        </div>
                      </button>`;
                    }).join('');

                    vehicleListEl.querySelectorAll('.vehicle-row').forEach(row => {
                      row.addEventListener('click', () => {
                        const vid = row.dataset.vid;
                        state.selectedVehicleId = vid;
                        if (currentResponse && currentResponse.journeyPlans && currentResponse.journeyPlans.length) {
                          let targetPlanIdx = -1;
                          if (vid === 'metro-rail') {
                            targetPlanIdx = currentResponse.journeyPlans.findIndex(p => p.planId === 'plan-metro-hybrid');
                          } else if (vid === 'city-bus') {
                            targetPlanIdx = currentResponse.journeyPlans.findIndex(p => p.planId === 'plan-direct-bus' || p.planId === 'plan-transfer-bus');
                          } else if (vid === 'railway-train') {
                            targetPlanIdx = currentResponse.journeyPlans.findIndex(p => p.planId === 'plan-train-combo');
                          } else if (vid === 'intercity-bus') {
                            targetPlanIdx = currentResponse.journeyPlans.findIndex(p => p.planId === 'plan-intercity-direct' || p.planId === 'plan-via-dhaka');
                          }
                          if (targetPlanIdx >= 0) {
                            state.selectedPlanIndex = targetPlanIdx;
                            state.expandedBusKey = null;
                          }
                        }
                        renderFareResults();
                        if (currentResponse) {
                          renderMapRoute(currentResponse);
                        }
                        if (journeyContainerEl) {
                          journeyContainerEl.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
                        }
                      });
                    });

                    const selectedQuote = filtered.find(q => q.vehicleId === state.selectedVehicleId) || filtered[0];
                    renderBreakdownCard(selectedQuote);
                    renderPresets();
                  }

                  function renderBreakdownCard(q) {
                    if (!q) {
                      breakdownEl.innerHTML = '';
                      return;
                    }

                    const linesHtml = (q.breakdownLines || []).map(line =>
                      `<div class="bd-line">
                        <span class="bd-line-label">${escapeHtml(line.labelBn)}</span>
                        <span class="bd-line-val">${escapeHtml(line.valueBn)}</span>
                      </div>`
                    ).join('');

                    const opsHtml = (q.operatorsBn && q.operatorsBn.length)
                      ? `<div class="operators-wrap">
                          <span class="operators-label">এই রুটে চলাচলকারী সার্ভিস / পরিবহন</span>
                          <div class="operator-chips">
                            ${q.operatorsBn.map(op => `<span class="op-chip">${escapeHtml(op)}</span>`).join('')}
                          </div>
                        </div>`
                      : '';

                    breakdownEl.innerHTML = `<div class="breakdown-card">
                      <div class="bd-header">
                        <div class="bd-header-left">
                          <img src="${escapeHtml(q.iconUrl)}" alt="${escapeHtml(q.vehicleNameBn)}" class="bd-header-img" />
                          <div>
                            <div class="bd-title">${escapeHtml(q.vehicleNameBn)} — ভাড়ার হিসাব</div>
                            <div class="bd-cap">${escapeHtml(q.authoritySourceBn)}</div>
                          </div>
                        </div>
                        <div class="bd-total-pill">
                          <div class="bd-total-num">${escapeHtml(q.activeTotalFareBn)}</div>
                          <div class="bd-total-sub">${state.studentMode && q.studentDiscountApplied ? 'ছাত্র হাফ ভাড়া' : 'মোট আনুমানিক ভাড়া'}</div>
                        </div>
                      </div>

                      <div class="bd-lines">
                        ${linesHtml}
                        <div class="bd-line">
                          <span class="bd-line-label">সম্ভাব্য ভাড়ার পরিসর</span>
                          <span class="bd-line-val">${escapeHtml(q.practicalRangeBn)}</span>
                        </div>
                      </div>

                      ${opsHtml}

                      <div class="policy-box">
                        <span><strong>ছাত্র ও ভাড়া নীতিমালা:</strong> ${escapeHtml(q.studentPolicyBn)}</span>
                        <span><strong>হিসাব সূত্র:</strong> ${escapeHtml(q.formulaBn)}</span>
                      </div>

                      <div class="bd-actions">
                        <button type="button" class="btn-primary-action" id="report-this-fare-btn">
                          <span>এই রুটের বাস্তব ভাড়া রিপোর্ট করুন</span>
                        </button>
                      </div>
                    </div>`;

                    const repBtn = document.getElementById('report-this-fare-btn');
                    if (repBtn) {
                      repBtn.addEventListener('click', () => {
                        document.getElementById('rep-origin').value = currentResponse.origin.nameBn;
                        document.getElementById('rep-dest').value = currentResponse.destination.nameBn;
                        document.getElementById('rep-vehicle').value = q.vehicleNameBn;
                        document.getElementById('rep-fare').value = q.activeTotalFare;
                        document.getElementById('rep-student').checked = state.studentMode && q.studentDiscountApplied;
                        openModal('reports-modal');
                      });
                    }
                  }

                  async function fetchFares() {
                    if (!state.origin || !state.destination) return;

                    const params = new URLSearchParams();
                    if (state.origin.id && !state.origin.id.startsWith('pin-') && !state.origin.id.startsWith('osm-') && !state.origin.id.startsWith('custom-')) {
                      params.set('fromId', state.origin.id);
                    } else {
                      params.set('fromLat', state.origin.lat);
                      params.set('fromLon', state.origin.lon);
                      params.set('fromName', state.origin.nameBn);
                    }

                    if (state.destination.id && !state.destination.id.startsWith('pin-') && !state.destination.id.startsWith('osm-') && !state.destination.id.startsWith('custom-')) {
                      params.set('toId', state.destination.id);
                    } else {
                      params.set('toLat', state.destination.lat);
                      params.set('toLon', state.destination.lon);
                      params.set('toName', state.destination.nameBn);
                    }

                    params.set('student', String(state.studentMode));
                    params.set('passengers', String(state.passengers));
                    params.set('roundTrip', String(state.roundTrip));

                    try {
                      const res = await fetch('/api/fare?' + params.toString());
                      const data = await res.json();
                      if (!res.ok) {
                        showToast(data.error || 'ভাড়া নির্ণয়ে সমস্যা হয়েছে');
                        return;
                      }
                      currentResponse = data;
                      state.origin = data.origin;
                      state.destination = data.destination;
                      state.expandedBusKey = null;
                      updateShellMode();
                      syncInputsFromState();
                      syncStudentModeUi();
                      renderFareResults();
                      if (typeof bottomSheet !== 'undefined' && bottomSheet.isActive()) {
                        bottomSheet.snapTo('half');
                      }
                      setTimeout(() => {
                        map.invalidateSize();
                        renderMapRoute(data);
                      }, 80);
                    } catch (err) {
                      showToast('সার্ভারের সাথে সংযোগ স্থাপন করা যায়নি');
                    }
                  }

                  function setupAutocomplete(inputEl, menuEl, isOrigin) {
                    let debounceId = null;

                    async function runQuery(q) {
                      try {
                        const res = await fetch('/api/locations?limit=12&q=' + encodeURIComponent(q));
                        const items = await res.json();
                        if (!Array.isArray(items) || !items.length) {
                          menuEl.classList.remove('open');
                          return;
                        }
                        menuEl.innerHTML = items.map((item, idx) =>
                          `<button type="button" class="ac-item" data-idx="${idx}">
                            <div class="ac-main">
                              <span class="ac-title">${escapeHtml(item.nameBn)}</span>
                              <span class="ac-sub">${escapeHtml(item.districtBn)} · ${escapeHtml(item.divisionBn)} বিভাগ</span>
                            </div>
                            <span class="ac-badge">${escapeHtml(item.typeBn)}</span>
                          </button>`
                        ).join('');
                        menuEl.classList.add('open');

                        menuEl.querySelectorAll('.ac-item').forEach(btn => {
                          btn.addEventListener('mousedown', (e) => {
                            e.preventDefault();
                            const picked = items[Number(btn.dataset.idx)];
                            if (isOrigin) {
                              state.origin = picked;
                            } else {
                              state.destination = picked;
                            }
                            state.selectedPlanIndex = 0;
                            state.expandedBusKey = null;
                            inputEl.value = picked.nameBn;
                            menuEl.classList.remove('open');
                            if (state.origin && state.destination) {
                              fetchFares();
                            } else {
                              renderPartialPins();
                              if (isOrigin && !state.destination) destInput.focus();
                              if (!isOrigin && !state.origin) originInput.focus();
                            }
                          });
                        });
                      } catch (e) {
                        menuEl.classList.remove('open');
                      }
                    }

                    inputEl.addEventListener('focus', () => {
                      if (typeof bottomSheet !== 'undefined' && bottomSheet.isActive()) {
                        bottomSheet.snapTo('full');
                      }
                      runQuery(inputEl.value.trim());
                    });

                    inputEl.addEventListener('input', () => {
                      clearTimeout(debounceId);
                      debounceId = setTimeout(() => runQuery(inputEl.value.trim()), 180);
                    });

                    inputEl.addEventListener('blur', () => {
                      setTimeout(() => menuEl.classList.remove('open'), 150);
                    });
                  }

                  setupAutocomplete(originInput, originAc, true);
                  setupAutocomplete(destInput, destAc, false);

                  function resetAllRouteState() {
                    state.origin = null;
                    state.destination = null;
                    currentResponse = null;
                    state.selectedPlanIndex = 0;
                    state.expandedBusKey = null;
                    state.showFullRouteForKey = false;
                    state.selectedVehicleId = null;
                    setPinMode(null);

                    if (originAc) originAc.classList.remove('open');
                    if (destAc) destAc.classList.remove('open');

                    syncInputsFromState();
                    updateShellMode();
                    syncStudentModeUi();

                    clearRouteLayers();
                    clearTransferMarkers();
                    if (originMarker) { map.removeLayer(originMarker); originMarker = null; }
                    if (destMarker) { map.removeLayer(destMarker); destMarker = null; }
                    if (gpsCircle) { map.removeLayer(gpsCircle); gpsCircle = null; }

                    const walkBannerEl = document.getElementById('walk-directive-banner');
                    if (walkBannerEl) walkBannerEl.classList.remove('visible');
                    if (studentBanner) studentBanner.classList.remove('visible');
                    if (journeyContainerEl) journeyContainerEl.innerHTML = '';
                    if (vehicleListEl) vehicleListEl.innerHTML = '';
                    if (breakdownEl) breakdownEl.innerHTML = '';

                    if (typeof bottomSheet !== 'undefined' && bottomSheet.isActive()) {
                      bottomSheet.snapTo('half');
                    }
                    setTimeout(() => {
                      map.invalidateSize();
                      map.setView([23.777, 90.389], 12);
                    }, 80);

                    showToast('রুট রিসেট করা হয়েছে');
                    if (originInput && (typeof bottomSheet === 'undefined' || !bottomSheet.isActive())) {
                      originInput.focus();
                    }
                  }

                  const resetRouteBtn = document.getElementById('reset-route-btn');
                  if (resetRouteBtn) {
                    resetRouteBtn.addEventListener('click', resetAllRouteState);
                  }

                  document.getElementById('swap-route-btn').addEventListener('click', () => {
                    if (!state.origin && !state.destination) return;
                    const temp = state.origin;
                    state.origin = state.destination;
                    state.destination = temp;
                    state.selectedPlanIndex = 0;
                    state.expandedBusKey = null;
                    syncInputsFromState();
                    if (state.origin && state.destination) {
                      fetchFares();
                    } else {
                      renderPartialPins();
                    }
                  });

                  const regBtn = document.getElementById('mode-regular-btn');
                  const stuBtn = document.getElementById('mode-student-btn');
                  regBtn.addEventListener('click', () => {
                    if (!state.studentMode) return;
                    state.studentMode = false;
                    syncStudentModeUi();
                    fetchFares();
                  });
                  stuBtn.addEventListener('click', () => {
                    if (state.studentMode) return;
                    state.studentMode = true;
                    syncStudentModeUi();
                    fetchFares();
                  });

                  if (composerStudentBtn) {
                    composerStudentBtn.addEventListener('click', () => {
                      state.studentMode = !state.studentMode;
                      syncStudentModeUi();
                      if (currentResponse && state.origin && state.destination) {
                        fetchFares();
                      }
                    });
                  }

                  async function resolveSingleLocationByText(query) {
                    if (!query) return null;
                    try {
                      const res = await fetch('/api/locations?limit=1&q=' + encodeURIComponent(query));
                      const items = await res.json();
                      return (Array.isArray(items) && items.length) ? items[0] : null;
                    } catch (e) {
                      return null;
                    }
                  }

                  if (composerSubmitBtn) {
                    composerSubmitBtn.addEventListener('click', async () => {
                      if (!state.origin && originInput.value.trim()) {
                        state.origin = await resolveSingleLocationByText(originInput.value.trim());
                      }
                      if (!state.destination && destInput.value.trim()) {
                        state.destination = await resolveSingleLocationByText(destInput.value.trim());
                      }
                      if (!state.origin) {
                        showToast('অনুগ্রহ করে শুরুর স্থান নির্বাচন করুন');
                        originInput.focus();
                        return;
                      }
                      if (!state.destination) {
                        showToast('অনুগ্রহ করে গন্তব্য নির্বাচন করুন');
                        destInput.focus();
                        return;
                      }
                      syncInputsFromState();
                      fetchFares();
                    });
                  }

                  document.getElementById('pax-minus-btn').addEventListener('click', () => {
                    if (state.passengers > 1) {
                      state.passengers--;
                      paxLabel.textContent = toBn(state.passengers) + ' জন';
                      fetchFares();
                    }
                  });
                  document.getElementById('pax-plus-btn').addEventListener('click', () => {
                    if (state.passengers < 12) {
                      state.passengers++;
                      paxLabel.textContent = toBn(state.passengers) + ' জন';
                      fetchFares();
                    }
                  });

                  const rtBtn = document.getElementById('roundtrip-toggle-btn');
                  const rtLabel = document.getElementById('roundtrip-label');
                  rtBtn.addEventListener('click', () => {
                    state.roundTrip = !state.roundTrip;
                    rtBtn.classList.toggle('active', state.roundTrip);
                    rtLabel.textContent = state.roundTrip ? 'আসা-যাওয়া (দ্বিমুখী)' : 'একমুখী যাত্রা';
                    fetchFares();
                  });

                  document.querySelectorAll('.cat-tab').forEach(tab => {
                    tab.addEventListener('click', () => {
                      document.querySelectorAll('.cat-tab').forEach(t => t.classList.remove('active'));
                      tab.classList.add('active');
                      state.activeCategory = tab.dataset.cat;
                      renderFareResults();
                    });
                  });

                  function locateCurrentUser() {
                    if (!navigator.geolocation) {
                      showToast('আপনার ব্রাউজারে জিপিএস সুবিধা সমর্থিত নয়');
                      return;
                    }
                    showToast('আপনার বর্তমান জিপিএস অবস্থান খোঁজা হচ্ছে...');
                    navigator.geolocation.getCurrentPosition(
                      async (pos) => {
                        const lat = pos.coords.latitude;
                        const lon = pos.coords.longitude;
                        const acc = Math.min(pos.coords.accuracy || 120, 600);

                        if (lat < 20.4 || lat > 26.9 || lon < 87.8 || lon > 92.9) {
                          showToast('জিপিএস অবস্থান বাংলাদেশের বাইরে পাওয়ায় ঢাকা ফার্মগেট সেট করা হলো');
                          const dhk = catalog.allHubs.find(h => h.id === 'dhk-farmgate');
                          if (dhk) {
                            state.origin = dhk;
                            state.selectedPlanIndex = 0;
                            syncInputsFromState();
                            if (state.destination) {
                              fetchFares();
                            } else {
                              renderPartialPins();
                              destInput.focus();
                            }
                          }
                          return;
                        }

                        if (gpsCircle) map.removeLayer(gpsCircle);
                        gpsCircle = L.circle([lat, lon], {
                          radius: acc,
                          color: '#05944F',
                          weight: 1.5,
                          fillColor: '#05944F',
                          fillOpacity: 0.12
                        }).addTo(map);

                        try {
                          const res = await fetch(`/api/reverse?lat=${lat}&lon=${lon}&label=${encodeURIComponent('আমার বর্তমান অবস্থান')}`);
                          const loc = await res.json();
                          if (res.ok) {
                            state.origin = loc;
                            state.selectedPlanIndex = 0;
                            syncInputsFromState();
                            showToast('বর্তমান অবস্থান সেট হয়েছে: ' + loc.nameBn);
                            if (state.destination) {
                              fetchFares();
                            } else {
                              renderPartialPins();
                              destInput.focus();
                            }
                          }
                        } catch (e) {
                          showToast('অবস্থান নির্ণয় সম্পন্ন হয়েছে');
                        }
                      },
                      () => {
                        showToast('জিপিএস অনুমতি পাওয়া যায়নি — ম্যাপে ক্লিক করে অথবা নাম লিখে অবস্থান দিন');
                      },
                      { enableHighAccuracy: true, timeout: 7000, maximumAge: 30000 }
                    );
                  }

                  document.getElementById('locate-me-btn').addEventListener('click', locateCurrentUser);
                  document.getElementById('origin-gps-btn').addEventListener('click', locateCurrentUser);

                  const pinOriginBtn = document.getElementById('origin-map-btn');
                  const pinDestBtn = document.getElementById('dest-map-btn');

                  function setPinMode(mode) {
                    state.pinMode = state.pinMode === mode ? null : mode;
                    if (pinOriginBtn) pinOriginBtn.classList.toggle('active', state.pinMode === 'origin');
                    if (pinDestBtn) pinDestBtn.classList.toggle('active', state.pinMode === 'dest');
                    if (state.pinMode === 'origin') {
                      if (typeof bottomSheet !== 'undefined' && bottomSheet.isActive()) {
                        bottomSheet.snapTo('peek');
                      }
                      showToast('ম্যাপে ক্লিক করে শুরুর স্থান দিন');
                    } else if (state.pinMode === 'dest') {
                      if (typeof bottomSheet !== 'undefined' && bottomSheet.isActive()) {
                        bottomSheet.snapTo('peek');
                      }
                      showToast('ম্যাপে ক্লিক করে গন্তব্য দিন');
                    }
                  }

                  if (pinOriginBtn) pinOriginBtn.addEventListener('click', () => setPinMode('origin'));
                  if (pinDestBtn) pinDestBtn.addEventListener('click', () => setPinMode('dest'));

                  map.on('click', async (e) => {
                    const targetMode = state.pinMode || (!state.origin ? 'origin' : 'dest');
                    const lat = e.latlng.lat;
                    const lon = e.latlng.lng;
                    if (lat < 20.4 || lat > 26.85 || lon < 87.8 || lon > 92.85) {
                      showToast('অনুগ্রহ করে বাংলাদেশের সীমানার ভেতরে ক্লিক করুন');
                      return;
                    }
                    try {
                      const label = targetMode === 'origin' ? 'নির্বাচিত শুরুর পিন' : 'নির্বাচিত গন্তব্য পিন';
                      const res = await fetch(`/api/reverse?lat=${lat}&lon=${lon}&label=${encodeURIComponent(label)}`);
                      const point = await res.json();
                      if (res.ok) {
                        if (targetMode === 'origin') {
                          state.origin = point;
                        } else {
                          state.destination = point;
                        }
                        state.selectedPlanIndex = 0;
                        setPinMode(null);
                        syncInputsFromState();
                        if (state.origin && state.destination) {
                          fetchFares();
                        } else {
                          renderPartialPins();
                          if (!state.destination) {
                            showToast('শুরু সেট হয়েছে — এবার গন্তব্য নির্বাচন করুন');
                            destInput.focus();
                          } else {
                            showToast('গন্তব্য সেট হয়েছে — এবার শুরুর স্থান দিন');
                            originInput.focus();
                          }
                        }
                      }
                    } catch (err) {
                      showToast('ম্যাপ পিন লোড করা যায়নি');
                    }
                  });

                  const phoneViewBtn = document.getElementById('toggle-phone-view-btn');
                  const phoneViewLabel = document.getElementById('phone-view-label');
                  phoneViewBtn.addEventListener('click', () => {
                    state.phonePreview = !state.phonePreview;
                    document.body.classList.toggle('phone-preview-mode', state.phonePreview);
                    phoneViewBtn.classList.toggle('active-mode', state.phonePreview);
                    phoneViewLabel.textContent = state.phonePreview ? 'পিসি ভিউ' : 'ফোন ভিউ';
                    if (typeof bottomSheet !== 'undefined') {
                      bottomSheet.syncMode(true);
                    }
                    setTimeout(() => {
                      map.invalidateSize();
                      if (currentResponse) {
                        renderMapRoute(currentResponse);
                      } else {
                        renderPartialPins();
                      }
                    }, 240);
                  });

                  function openModal(id) {
                    document.getElementById(id).classList.add('open');
                  }
                  function closeModal(id) {
                    document.getElementById(id).classList.remove('open');
                  }

                  document.querySelectorAll('[data-close]').forEach(btn => {
                    btn.addEventListener('click', () => closeModal(btn.dataset.close));
                  });
                  document.querySelectorAll('.modal-backdrop').forEach(backdrop => {
                    backdrop.addEventListener('click', (e) => {
                      if (e.target === backdrop) backdrop.classList.remove('open');
                    });
                  });

                  const districtsGrid = document.getElementById('districts-grid');
                  const districtFilter = document.getElementById('district-filter-input');
                  function renderDistrictsGrid(filterText) {
                    const q = (filterText || '').trim().toLowerCase();
                    const list = (catalog.districts || []).filter(d =>
                      !q || d.nameBn.includes(q) || d.districtBn.includes(q) || d.divisionBn.includes(q) || d.nameEn.toLowerCase().includes(q)
                    );
                    districtsGrid.innerHTML = list.map(d =>
                      `<button type="button" class="district-btn" data-did="${escapeHtml(d.id)}">
                        <span class="district-name">${escapeHtml(d.districtBn)}</span>
                        <span class="district-div">${escapeHtml(d.divisionBn)} বিভাগ${d.railConnected ? ' · রেল' : ''}${d.launchConnected ? ' · লঞ্চ' : ''}</span>
                      </button>`
                    ).join('');

                    districtsGrid.querySelectorAll('.district-btn').forEach(btn => {
                      btn.addEventListener('click', () => {
                        const hub = catalog.districts.find(d => d.id === btn.dataset.did);
                        const role = document.getElementById('district-target-role').value;
                        if (hub) {
                          if (role === 'origin') {
                            state.origin = hub;
                          } else {
                            state.destination = hub;
                          }
                          state.selectedPlanIndex = 0;
                          closeModal('districts-modal');
                          syncInputsFromState();
                          if (state.origin && state.destination) {
                            fetchFares();
                          } else {
                            renderPartialPins();
                            if (!state.origin) {
                              showToast('গন্তব্য সেট হয়েছে — এবার শুরুর স্থান দিন');
                              originInput.focus();
                            } else {
                              showToast('শুরু সেট হয়েছে — এবার গন্তব্য দিন');
                              destInput.focus();
                            }
                          }
                        }
                      });
                    });
                  }
                  renderDistrictsGrid('');
                  districtFilter.addEventListener('input', () => renderDistrictsGrid(districtFilter.value));

                  document.getElementById('open-districts-btn').addEventListener('click', () => openModal('districts-modal'));
                  document.getElementById('mobile-districts-trigger').addEventListener('click', () => openModal('districts-modal'));

                  const metroFromSel = document.getElementById('metro-from-select');
                  const metroToSel = document.getElementById('metro-to-select');
                  if (catalog.metroStations && catalog.metroStations.length) {
                    const opts = catalog.metroStations.map(st =>
                      `<option value="${escapeHtml(st.id)}">${escapeHtml(st.nameBn)}</option>`
                    ).join('');
                    metroFromSel.innerHTML = opts;
                    metroToSel.innerHTML = opts;
                    metroToSel.selectedIndex = catalog.metroStations.length - 1;
                  }

                  document.getElementById('open-metro-btn').addEventListener('click', () => openModal('metro-modal'));
                  document.getElementById('apply-metro-route-btn').addEventListener('click', () => {
                    const f = catalog.metroStations.find(s => s.id === metroFromSel.value);
                    const t = catalog.metroStations.find(s => s.id === metroToSel.value);
                    if (f && t && f.id !== t.id) {
                      state.origin = f;
                      state.destination = t;
                      state.selectedVehicleId = 'metro-rail';
                      state.selectedPlanIndex = 0;
                      closeModal('metro-modal');
                      syncInputsFromState();
                      fetchFares();
                    } else {
                      showToast('অনুগ্রহ করে দুটি ভিন্ন মেট্রো স্টেশন নির্বাচন করুন');
                    }
                  });

                  const reportsListEl = document.getElementById('reports-list');
                  function renderReports() {
                    reportsListEl.innerHTML = (reports || []).map(r =>
                      `<div class="report-item">
                        <div>
                          <div style="font-weight:600; font-size:14px;">${escapeHtml(r.originBn)} → ${escapeHtml(r.destinationBn)}</div>
                          <div style="font-size:12px; color:var(--text-secondary);">${escapeHtml(r.vehicleNameBn)} · ${escapeHtml(r.noteBn)}</div>
                          <div style="font-size:11px; color:var(--text-muted); margin-top:2px;">${escapeHtml(r.reportedAtBn)}</div>
                        </div>
                        <div style="text-align:right; flex-shrink:0;">
                          <div style="font-size:16px; font-weight:600; color:var(--accent-ink);">${escapeHtml(r.paidFareBn)}</div>
                          ${r.studentFare ? '<span class="v-tag accent-tag">ছাত্র ভাড়া</span>' : '<span class="v-tag">সাধারণ</span>'}
                        </div>
                      </div>`
                    ).join('');
                  }
                  renderReports();

                  document.getElementById('open-reports-btn').addEventListener('click', () => openModal('reports-modal'));
                  document.getElementById('community-report-form').addEventListener('submit', async (e) => {
                    e.preventDefault();
                    const payload = {
                      originBn: document.getElementById('rep-origin').value.trim(),
                      destinationBn: document.getElementById('rep-dest').value.trim(),
                      vehicleNameBn: document.getElementById('rep-vehicle').value.trim(),
                      paidFare: document.getElementById('rep-fare').value.trim(),
                      noteBn: document.getElementById('rep-note').value.trim(),
                      studentFare: document.getElementById('rep-student').checked
                    };
                    try {
                      const res = await fetch('/api/reports', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(payload)
                      });
                      const created = await res.json();
                      if (res.ok) {
                        reports.unshift(created);
                        renderReports();
                        document.getElementById('rep-note').value = '';
                        showToast('আপনার ভাড়ার রিপোর্ট সফলভাবে যুক্ত হয়েছে');
                      } else {
                        showToast(created.error || 'রিপোর্ট জমা দেওয়া যায়নি');
                      }
                    } catch (err) {
                      showToast('নেটওয়ার্ক ত্রুটি');
                    }
                  });
                """;
    }

    private static String renderBottomSheetAndBootScript() {
        return """
                  // =====================================================================
                  // NATIVE SPRING-PHYSICS BOTTOM SHEET CONTROLLER (MOBILE & PHONE PREVIEW)
                  // Real damped spring (stiffness: 350, damping: 32, mass: 0.8),
                  // multi-stage snaps (peek 25%, half 50%, full 90%, closed), velocity flick,
                  // rubber-banding past top, scroll-vs-drag hand-off, dynamic backdrop & ARIA
                  // =====================================================================
                  const bottomSheet = (function () {
                    const STIFFNESS = 350;
                    const DAMPING = 32;
                    const MASS = 0.8;

                    let currentSnap = 'half';
                    let currentY = 0;
                    let velocityY = 0;
                    let rafId = null;

                    let isDragging = false;
                    let dragMode = null; // 'pending' | 'sheet' | 'scroll'
                    let startedOnGrabber = false;
                    let startClientY = 0;
                    let lastClientY = 0;
                    let dragStartY = 0;
                    let maxMoveDist = 0;
                    let lastDragEndAt = 0;
                    let samples = [];

                    function isActive() {
                      return window.innerWidth <= 920 || state.phonePreview;
                    }

                    function getMetrics() {
                      const H = (appShellEl && appShellEl.clientHeight)
                        ? appShellEl.clientHeight
                        : Math.max(400, window.innerHeight - 52);
                      const ratio = window.innerWidth <= 920 ? 0.88 : 0.90;
                      const sheetH = Math.round(H * ratio);
                      const full = 0;
                      const closed = sheetH + 32;

                      if (!currentResponse) {
                        const grabberH = sheetGrabber ? sheetGrabber.offsetHeight : 28;
                        const innerEl = sheetScroll ? sheetScroll.querySelector('.sheet-inner') : null;
                        const contentH = grabberH + (innerEl ? innerEl.scrollHeight : 280);
                        const emptyVisibleH = clamp(Math.ceil(contentH), 180, Math.round(H * 0.65));
                        const half = Math.max(0, sheetH - emptyVisibleH);
                        const peekVisibleH = Math.min(Math.round(H * 0.22), Math.max(112, emptyVisibleH - 96));
                        const peek = Math.max(half + 48, sheetH - peekVisibleH);
                        return { H, sheetH, full, half, peek, closed };
                      }

                      const half = Math.max(0, sheetH - Math.round(H * 0.50));
                      const peek = Math.max(0, sheetH - Math.round(H * 0.25));
                      return { H, sheetH, full, half, peek, closed };
                    }

                    function clamp(v, lo, hi) {
                      return Math.max(lo, Math.min(hi, v));
                    }

                    function applyRubberBand(rawY, closedY) {
                      if (rawY < 0) {
                        return -(1 - 1 / (Math.abs(rawY) * 0.0045 + 1)) * 56;
                      }
                      if (rawY > closedY) {
                        return closedY + (1 - 1 / ((rawY - closedY) * 0.005 + 1)) * 24;
                      }
                      return rawY;
                    }

                    function updateBackdropForY(y) {
                      if (!sheetBackdrop) return;
                      if (!isActive()) {
                        sheetBackdrop.style.opacity = '0';
                        sheetBackdrop.style.backdropFilter = 'none';
                        sheetBackdrop.style.webkitBackdropFilter = 'none';
                        sheetBackdrop.style.pointerEvents = 'none';
                        return;
                      }
                      const { half } = getMetrics();
                      const progress = clamp((half - y) / Math.max(1, half), 0, 1);
                      const blurPx = (progress * 4).toFixed(2);
                      sheetBackdrop.style.opacity = (progress * 0.9).toFixed(3);
                      sheetBackdrop.style.backdropFilter = progress > 0.02 ? ('blur(' + blurPx + 'px)') : 'none';
                      sheetBackdrop.style.webkitBackdropFilter = sheetBackdrop.style.backdropFilter;
                      sheetBackdrop.style.pointerEvents = progress > 0.08 ? 'auto' : 'none';
                    }

                    function applyFrame(y) {
                      currentY = y;
                      if (sheetEl) {
                        sheetEl.style.transform = 'translate3d(0, ' + y.toFixed(2) + 'px, 0)';
                      }
                      updateBackdropForY(y);
                    }

                    function syncClassesAndAria(snapName) {
                      if (!sheetEl) return;
                      sheetEl.classList.remove('snap-full', 'snap-half', 'snap-peek', 'snap-closed');
                      sheetEl.classList.add('snap-' + snapName);
                      sheetEl.setAttribute('role', 'dialog');
                      sheetEl.setAttribute('aria-modal', snapName === 'full' ? 'true' : 'false');
                      if (sheetGrabber) {
                        sheetGrabber.setAttribute('aria-expanded', snapName === 'full' ? 'true' : 'false');
                      }
                      if (sheetReopenBtn) {
                        const isClosed = snapName === 'closed';
                        sheetReopenBtn.classList.toggle('visible', isClosed);
                        if (sheetReopenLabel) {
                          sheetReopenLabel.textContent = currentResponse ? 'রুট ও ভাড়া দেখুন' : 'কোথায় যেতে চান?';
                        }
                      }
                    }

                    function clearDesktopTransforms() {
                      if (rafId) {
                        cancelAnimationFrame(rafId);
                        rafId = null;
                      }
                      velocityY = 0;
                      isDragging = false;
                      if (sheetEl) {
                        sheetEl.classList.remove('snap-full', 'snap-half', 'snap-peek', 'snap-closed', 'is-dragging');
                        sheetEl.style.transform = '';
                        sheetEl.removeAttribute('role');
                        sheetEl.removeAttribute('aria-modal');
                      }
                      if (sheetGrabber) {
                        sheetGrabber.removeAttribute('aria-expanded');
                      }
                      if (sheetReopenBtn) {
                        sheetReopenBtn.classList.remove('visible');
                      }
                      updateBackdropForY(9999);
                    }

                    function snapTo(snapName, initialVelocity, options) {
                      if (!isActive()) {
                        clearDesktopTransforms();
                        return;
                      }
                      if (rafId) {
                        cancelAnimationFrame(rafId);
                        rafId = null;
                      }
                      currentSnap = snapName;
                      syncClassesAndAria(snapName);

                      const metrics = getMetrics();
                      const target = metrics[snapName];
                      if (options && options.immediate) {
                        velocityY = 0;
                        applyFrame(target);
                        return;
                      }

                      let vel = clamp(initialVelocity !== undefined ? initialVelocity : velocityY, -4200, 4200);
                      let lastTime = performance.now();
                      const STEP = 0.004;

                      function tick(now) {
                        if (!isActive() || isDragging) {
                          rafId = null;
                          return;
                        }
                        let dt = Math.min(0.05, Math.max(0.001, (now - lastTime) / 1000));
                        lastTime = now;
                        let x = currentY;
                        const dest = getMetrics()[currentSnap];
                        while (dt > 0) {
                          const h = Math.min(STEP, dt);
                          const force = -STIFFNESS * (x - dest) - DAMPING * vel;
                          vel += (force / MASS) * h;
                          x += vel * h;
                          dt -= h;
                        }
                        velocityY = vel;
                        applyFrame(x);

                        if (Math.abs(x - dest) < 0.35 && Math.abs(vel) < 6) {
                          velocityY = 0;
                          applyFrame(dest);
                          rafId = null;
                          return;
                        }
                        rafId = requestAnimationFrame(tick);
                      }
                      rafId = requestAnimationFrame(tick);
                    }

                    function pushSample(y) {
                      const now = performance.now();
                      samples.push({ y: y, t: now });
                      while (samples.length > 1 && now - samples[0].t > 95) {
                        samples.shift();
                      }
                    }

                    function computeVelocityY() {
                      if (samples.length < 2) return 0;
                      const first = samples[0];
                      const last = samples[samples.length - 1];
                      const dt = (last.t - first.t) / 1000;
                      if (dt <= 0.004) return 0;
                      return (last.y - first.y) / dt;
                    }

                    function resolveTargetSnap(releaseY, vy) {
                      const { full, half, peek, closed } = getMetrics();
                      if (vy > 1350 && releaseY > half - 24) {
                        return 'closed';
                      }
                      if (vy > 480) {
                        if (releaseY < half - 20) return 'half';
                        if (releaseY < peek - 20) return 'peek';
                        return 'closed';
                      }
                      if (vy < -1500) {
                        return 'full';
                      }
                      if (vy < -480) {
                        if (releaseY > peek + 20) return 'peek';
                        if (releaseY > half + 20) return 'half';
                        return 'full';
                      }
                      if (releaseY > peek + (closed - peek) * 0.45) {
                        return 'closed';
                      }
                      const candidates = [
                        { name: 'full', d: Math.abs(releaseY - full) },
                        { name: 'half', d: Math.abs(releaseY - half) },
                        { name: 'peek', d: Math.abs(releaseY - peek) }
                      ];
                      candidates.sort((a, b) => a.d - b.d);
                      return candidates[0].name;
                    }

                    function beginDrag(clientY, targetEl, fromMouse) {
                      if (!isActive() || !sheetEl) return false;
                      startedOnGrabber = Boolean(targetEl && targetEl.closest('.sheet-grabber'));
                      if (!startedOnGrabber && fromMouse) return false;
                      if (!startedOnGrabber && targetEl && targetEl.closest('input, textarea, select, .autocomplete-menu, .input-icon-btn, .route-side-actions, .map-pick-row, .composer-actions')) {
                        return false;
                      }
                      if (rafId) {
                        cancelAnimationFrame(rafId);
                        rafId = null;
                      }
                      isDragging = true;
                      startClientY = clientY;
                      lastClientY = clientY;
                      dragStartY = currentY;
                      maxMoveDist = 0;
                      velocityY = 0;
                      samples = [];
                      pushSample(currentY);

                      if (startedOnGrabber || currentSnap !== 'full') {
                        dragMode = 'sheet';
                        sheetEl.classList.add('is-dragging');
                      } else {
                        dragMode = 'pending';
                      }
                      return true;
                    }

                    function moveDrag(clientY, rawEvent) {
                      if (!isDragging || !isActive()) return;
                      const totalDy = clientY - startClientY;
                      const stepDy = clientY - lastClientY;
                      lastClientY = clientY;
                      maxMoveDist = Math.max(maxMoveDist, Math.abs(totalDy));

                      if (dragMode === 'pending') {
                        if (Math.abs(totalDy) < 5) return;
                        const canPullDown = totalDy > 0 && (!sheetScroll || sheetScroll.scrollTop <= 0);
                        if (canPullDown) {
                          dragMode = 'sheet';
                          startClientY = clientY;
                          dragStartY = currentY;
                          if (sheetEl) sheetEl.classList.add('is-dragging');
                        } else {
                          dragMode = 'scroll';
                          return;
                        }
                      }

                      if (dragMode === 'scroll') {
                        if (stepDy > 0 && (!sheetScroll || sheetScroll.scrollTop <= 0)) {
                          dragMode = 'sheet';
                          startClientY = clientY;
                          dragStartY = currentY;
                          samples = [];
                          pushSample(currentY);
                          if (sheetEl) sheetEl.classList.add('is-dragging');
                        } else {
                          return;
                        }
                      }

                      if (dragMode === 'sheet') {
                        if (rawEvent && rawEvent.cancelable) {
                          rawEvent.preventDefault();
                        }
                        const { closed } = getMetrics();
                        const nextY = applyRubberBand(dragStartY + (clientY - startClientY), closed);
                        applyFrame(nextY);
                        pushSample(nextY);
                      }
                    }

                    function endDrag() {
                      if (!isDragging) return;
                      const wasSheetDrag = dragMode === 'sheet';
                      const moved = maxMoveDist;
                      isDragging = false;
                      dragMode = null;
                      if (sheetEl) sheetEl.classList.remove('is-dragging');

                      if (!wasSheetDrag || moved < 5) {
                        return;
                      }
                      lastDragEndAt = performance.now();
                      const vy = computeVelocityY();
                      const targetSnap = resolveTargetSnap(currentY, vy);
                      snapTo(targetSnap, vy);
                    }

                    function dismissFromKeyboardOrBackdrop() {
                      if (!isActive()) return;
                      if (currentSnap === 'full') {
                        snapTo('half', 200);
                      } else if (currentSnap !== 'closed') {
                        snapTo('closed', 600);
                        if (sheetReopenBtn) {
                          setTimeout(() => sheetReopenBtn.focus({ preventScroll: true }), 80);
                        }
                      }
                    }

                    if (sheetEl) {
                      sheetEl.addEventListener('touchstart', (e) => {
                        if (e.touches.length !== 1) return;
                        beginDrag(e.touches[0].clientY, e.target, false);
                      }, { passive: true });

                      sheetEl.addEventListener('touchmove', (e) => {
                        if (!isDragging || e.touches.length !== 1) return;
                        moveDrag(e.touches[0].clientY, e);
                      }, { passive: false });

                      sheetEl.addEventListener('touchend', endDrag, { passive: true });
                      sheetEl.addEventListener('touchcancel', endDrag, { passive: true });
                    }

                    if (sheetGrabber) {
                      sheetGrabber.addEventListener('mousedown', (e) => {
                        if (e.button !== 0 || !isActive()) return;
                        if (beginDrag(e.clientY, sheetGrabber, true)) {
                          e.preventDefault();
                        }
                      });
                      sheetGrabber.addEventListener('click', () => {
                        if (!isActive() || performance.now() - lastDragEndAt < 250) return;
                        if (currentSnap === 'peek') snapTo('half');
                        else if (currentSnap === 'half') snapTo('full');
                        else snapTo('half');
                      });
                      sheetGrabber.addEventListener('keydown', (e) => {
                        if (!isActive()) return;
                        if (e.key === 'Enter' || e.key === ' ') {
                          e.preventDefault();
                          if (currentSnap === 'peek') snapTo('half');
                          else if (currentSnap === 'half') snapTo('full');
                          else snapTo('half');
                        }
                      });
                    }

                    window.addEventListener('mousemove', (e) => {
                      if (isDragging) moveDrag(e.clientY, e);
                    });
                    window.addEventListener('mouseup', endDrag);

                    if (sheetBackdrop) {
                      sheetBackdrop.addEventListener('click', () => {
                        if (isActive() && currentSnap === 'full') {
                          snapTo('half', 200);
                        }
                      });
                    }

                    if (sheetReopenBtn) {
                      sheetReopenBtn.addEventListener('click', () => {
                        if (!isActive()) return;
                        snapTo('half');
                        if (sheetGrabber) {
                          setTimeout(() => sheetGrabber.focus({ preventScroll: true }), 80);
                        }
                      });
                    }

                    document.addEventListener('keydown', (e) => {
                      if (e.key !== 'Escape') return;
                      const openModalEl = document.querySelector('.modal-backdrop.open');
                      if (openModalEl) {
                        openModalEl.classList.remove('open');
                        return;
                      }
                      dismissFromKeyboardOrBackdrop();
                    });

                    function syncMode(resetToHalf) {
                      if (isActive()) {
                        const target = resetToHalf ? 'half' : (currentSnap || 'half');
                        snapTo(target, 0, { immediate: !resetToHalf });
                      } else {
                        clearDesktopTransforms();
                      }
                    }

                    let resizeTimer = null;
                    window.addEventListener('resize', () => {
                      clearTimeout(resizeTimer);
                      resizeTimer = setTimeout(() => {
                        syncMode(false);
                        map.invalidateSize();
                      }, 80);
                    });

                    if (document.fonts && document.fonts.ready) {
                      document.fonts.ready.then(() => {
                        if (isActive() && !currentResponse && !isDragging && currentSnap === 'half') {
                          snapTo('half', 0, { immediate: true });
                        }
                      });
                    }

                    return {
                      isActive,
                      snapTo,
                      syncMode
                    };
                  })();

                  // Initial Boot Render (empty composer on initial visit until user picks route)
                  updateShellMode();
                  syncInputsFromState();
                  syncStudentModeUi();
                  renderPresets();
                  bottomSheet.syncMode(false);
                  if (currentResponse) {
                    renderFareResults();
                    setTimeout(() => renderMapRoute(currentResponse), 100);
                  }
                })();
                """;
    }
}
