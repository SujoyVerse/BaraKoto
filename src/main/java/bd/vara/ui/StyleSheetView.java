package bd.vara.ui;

/**
 * Pure Java CSS generator adhering strictly to Unslop design principles:
 * - Monochromatic Graphite-Ink ramp (#FFFFFF, #F4F4F5, #ECECEE, #111113)
 * - ZERO gradients anywhere
 * - ONE deliberate major highlight color: Bangladesh Transit Emerald (#05944F /
 * #036B38 text contrast)
 * - Anek Bangla typography (weights 400, 500, 600 only), 4px spacing grid,
 * nested radii, single easing curve
 * - Responsive Mobile-First Bottom-Sheet UI + Uber-Web Desktop Split View + PC
 * Phone-Preview Frame toggle
 */
public final class StyleSheetView {

  private StyleSheetView() {
  }

  public static String renderCss() {
    return """
        :root {
          --bg-canvas: #F4F4F5;
          --bg-surface: #FFFFFF;
          --bg-raised: #F4F4F5;
          --bg-hover: #EAEAEF;
          --bg-ink: #111113;
          --border-hairline: rgba(17, 17, 19, 0.08);
          --border-strong: rgba(17, 17, 19, 0.16);

          --text-primary: #111113;
          --text-secondary: #52525B;
          --text-muted: #71717A;

          /* Single major highlight color: Bangladesh Transit Emerald */
          --accent: #05944F;
          --accent-ink: #036B38;
          --accent-soft: #E7F6EE;
          --accent-border: rgba(5, 148, 79, 0.28);

          --danger-ink: #B91C1C;
          --danger-soft: #FEF2F2;

          --radius-panel: 20px;
          --radius-card: 14px;
          --radius-control: 10px;
          --radius-tag: 6px;

          --shadow-subtle: 0 1px 2px rgba(0, 0, 0, 0.04);
          --shadow-float: 0 8px 24px rgba(0, 0, 0, 0.06);
          --shadow-btn: 0 1px 2px rgba(17, 17, 19, 0.035);
          --shadow-btn-hover: 0 2px 6px rgba(17, 17, 19, 0.055), 0 1px 2px rgba(17, 17, 19, 0.03);
          --shadow-selected: 0 3px 8px rgba(17, 17, 19, 0.05), 0 1px 2px rgba(17, 17, 19, 0.03);

          --ease-out: cubic-bezier(0.22, 1, 0.36, 1);
          --font-sans: 'Anek Bangla', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
        }

        *, *::before, *::after {
          box-sizing: border-box;
          margin: 0;
          padding: 0;
        }

        html, body {
          height: 100vh;
          height: 100dvh;
          font-family: var(--font-sans);
          background-color: var(--bg-canvas);
          color: var(--text-primary);
          font-size: 15px;
          line-height: 1.45;
          -webkit-font-smoothing: antialiased;
          font-variant-numeric: tabular-nums;
          overflow: hidden;
          overscroll-behavior: none;
        }

        button, input, select, textarea {
          font-family: inherit;
          font-size: inherit;
          color: inherit;
        }

        button {
          cursor: pointer;
          border: none;
          background: none;
        }

        /* =========================================================
           TOP NAVIGATION BAR (DESKTOP & PHONE ADAPTIVE)
           ========================================================= */
        .topbar {
          height: 56px;
          background-color: var(--bg-surface);
          border-bottom: 1px solid var(--border-hairline);
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 0 20px;
          z-index: 1000;
          position: relative;
        }

        .brand {
          display: flex;
          align-items: center;
          gap: 10px;
          text-decoration: none;
          color: var(--text-primary);
        }

        .brand-mark {
          width: 44px;
          height: 44px;
          border-radius: 10px;
          background-color: transparent;
          display: inline-flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
          overflow: hidden;
        }

        .brand-logo-img {
          width: 100%;
          height: 100%;
          object-fit: contain;
          mix-blend-mode: multiply;
          display: block;
        }

        .brand-text-wrap {
          display: flex;
          flex-direction: column;
        }

        .brand-name {
          font-size: 18px;
          font-weight: 600;
          line-height: 1.1;
          letter-spacing: -0.01em;
        }

        .brand-tagline {
          font-size: 12px;
          color: var(--text-muted);
          line-height: 1.2;
        }

        .nav-links {
          display: flex;
          align-items: center;
          gap: 4px;
        }

        .nav-btn {
          height: 36px;
          padding: 0 12px;
          border-radius: var(--radius-control);
          font-size: 14px;
          font-weight: 500;
          color: var(--text-secondary);
          display: inline-flex;
          align-items: center;
          gap: 8px;
          transition: background-color 150ms var(--ease-out), color 150ms var(--ease-out);
        }

        .nav-btn:hover {
          background-color: var(--bg-raised);
          color: var(--text-primary);
        }

        .nav-btn.active {
          background-color: var(--bg-raised);
          color: var(--text-primary);
        }

        .topbar-actions {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .btn-outline {
          height: 36px;
          padding: 0 12px;
          border-radius: var(--radius-control);
          border: 1px solid var(--border-hairline);
          background-color: var(--bg-surface);
          color: var(--text-primary);
          font-size: 13px;
          font-weight: 500;
          display: inline-flex;
          align-items: center;
          gap: 8px;
          transition: background-color 150ms var(--ease-out), border-color 150ms var(--ease-out), transform 120ms var(--ease-out);
        }

        .btn-outline:hover {
          background-color: var(--bg-raised);
          border-color: var(--border-strong);
        }

        .btn-outline:active {
          transform: scale(0.98);
        }

        .btn-outline.active-mode {
          border-color: var(--accent);
          background-color: var(--accent-soft);
          color: var(--accent-ink);
        }

        .btn-gps {
          height: 36px;
          padding: 0 14px;
          border-radius: var(--radius-control);
          background-color: var(--bg-ink);
          color: #FFFFFF;
          font-size: 13px;
          font-weight: 500;
          display: inline-flex;
          align-items: center;
          gap: 8px;
          transition: background-color 150ms var(--ease-out), transform 120ms var(--ease-out);
        }

        .btn-gps:hover {
          background-color: #27272A;
        }

        .btn-gps:active {
          transform: scale(0.98);
        }

        .btn-gps .gps-dot {
          width: 8px;
          height: 8px;
          border-radius: 50%;
          background-color: var(--accent);
        }

        .gps-icon-svg,
        #mobile-districts-trigger {
          display: none;
        }

        /* =========================================================
           MAIN WORKSPACE SHELL (DESKTOP SPLIT & MOBILE SHEET)
           ========================================================= */
        .workspace-outer {
          height: calc(100vh - 56px);
          height: calc(100dvh - 56px);
          width: 100%;
          display: flex;
          align-items: stretch;
          justify-content: center;
          background-color: var(--bg-canvas);
          position: relative;
        }

        .app-shell {
          width: 100%;
          height: 100%;
          display: flex;
          flex-direction: row;
          background-color: var(--bg-surface);
          overflow: hidden;
          position: relative;
        }

        /* Desktop Phone-Preview Simulator Mode (for PC testing & viva presentation) */
        body.phone-preview-mode .workspace-outer {
          padding: 16px;
          align-items: center;
        }

        body.phone-preview-mode .app-shell {
          width: 412px;
          max-width: 100%;
          height: 100%;
          max-height: 868px;
          border-radius: 28px;
          border: 6px solid var(--bg-ink);
          box-shadow: var(--shadow-float);
          flex-direction: column-reverse;
        }

        /* Left / Bottom Control Sheet */
        .control-sheet {
          width: 448px;
          min-width: 448px;
          height: 100%;
          background-color: var(--bg-surface);
          border-right: 1px solid var(--border-hairline);
          display: flex;
          flex-direction: column;
          overflow: hidden;
          z-index: 500;
        }

        .sheet-scroll {
          flex: 1 1 auto;
          min-height: 0;
          overflow-y: auto;
          overscroll-behavior-y: contain;
          -webkit-overflow-scrolling: touch;
          scrollbar-width: thin;
        }

        .sheet-backdrop,
        .sheet-reopen-btn {
          display: none;
        }

        .sheet-grabber {
          display: none;
        }

        .sheet-inner {
          padding: 20px;
          display: flex;
          flex-direction: column;
          gap: 16px;
        }

        /* Right / Top Map Stage */
        .map-stage {
          flex: 1;
          height: 100%;
          position: relative;
          background-color: #EAEAEF;
        }

        #bd-map {
          width: 100%;
          height: 100%;
          z-index: 1;
        }

        /* Sharp retina map tiles (no GPU filter blur) */
        .leaflet-tile {
          image-rendering: -webkit-optimize-contrast;
        }

        .leaflet-control-attribution {
          font-size: 11px !important;
          background: rgba(255, 255, 255, 0.88) !important;
          color: var(--text-muted) !important;
        }

        /* Floating Map Overlays */
        .map-overlay-top {
          position: absolute;
          top: 16px;
          left: 16px;
          right: 16px;
          z-index: 400;
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 12px;
          pointer-events: none;
        }

        .map-pill {
          pointer-events: auto;
          background-color: var(--bg-surface);
          border: 1px solid var(--border-hairline);
          border-radius: var(--radius-card);
          padding: 8px 16px;
          box-shadow: var(--shadow-float);
          display: inline-flex;
          align-items: center;
          gap: 12px;
        }

        .map-stat-group {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .map-stat-divider {
          width: 1px;
          height: 24px;
          background-color: var(--border-hairline);
        }

        .map-stat-item {
          display: flex;
          flex-direction: column;
        }

        .map-stat-label {
          font-size: 11px;
          color: var(--text-muted);
          line-height: 1.2;
        }

        .map-stat-value {
          font-size: 15px;
          font-weight: 600;
          color: var(--text-primary);
          line-height: 1.25;
        }

        .map-stat-value.accent-val {
          color: var(--accent-ink);
        }

        .map-pin-toolbar {
          pointer-events: auto;
          display: flex;
          align-items: center;
          gap: 8px;
          background-color: var(--bg-surface);
          border: 1px solid var(--border-hairline);
          border-radius: var(--radius-control);
          padding: 4px;
          box-shadow: var(--shadow-float);
        }

        .pin-mode-btn {
          height: 32px;
          padding: 0 10px;
          border-radius: 6px;
          font-size: 12px;
          font-weight: 500;
          color: var(--text-secondary);
          display: inline-flex;
          align-items: center;
          gap: 6px;
          transition: background-color 140ms var(--ease-out), color 140ms var(--ease-out);
        }

        .pin-mode-btn:hover {
          background-color: var(--bg-raised);
          color: var(--text-primary);
        }

        .pin-mode-btn.active {
          background-color: var(--accent);
          color: #FFFFFF;
        }

        /* =========================================================
           UBER-INSPIRED ORIGIN / DESTINATION TIMELINE BOX
           ========================================================= */
        .route-card {
          background-color: var(--bg-surface);
          border: 1px solid var(--border-hairline);
          border-radius: var(--radius-card);
          padding: 12px;
          position: relative;
        }

        .timeline-row {
          display: flex;
          align-items: stretch;
          gap: 12px;
          position: relative;
        }

        /* Signature detail: Uber timeline rail */
        .timeline-rail {
          width: 16px;
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 12px 0;
          flex-shrink: 0;
        }

        .rail-dot-origin {
          width: 10px;
          height: 10px;
          border-radius: 50%;
          border: 2.5px solid var(--accent);
          background-color: var(--bg-surface);
        }

        .rail-line {
          flex: 1;
          width: 2px;
          background-color: var(--bg-ink);
          margin: 4px 0;
          min-height: 24px;
        }

        .rail-square-dest {
          width: 10px;
          height: 10px;
          background-color: var(--bg-ink);
          border-radius: 2px;
        }

        .inputs-stack {
          flex: 1;
          display: flex;
          flex-direction: column;
          gap: 8px;
          min-width: 0;
        }

        .input-box {
          position: relative;
          display: flex;
          align-items: center;
          background-color: var(--bg-raised);
          border: 1px solid transparent;
          border-radius: var(--radius-control);
          height: 44px;
          padding: 0 12px;
          transition: background-color 150ms var(--ease-out), border-color 150ms var(--ease-out);
        }

        .input-box:focus-within {
          background-color: var(--bg-surface);
          border-color: var(--bg-ink);
        }

        .input-tag {
          font-size: 12px;
          color: var(--text-muted);
          width: 52px;
          flex-shrink: 0;
        }

        .place-input {
          flex: 1;
          border: none;
          outline: none;
          background: transparent;
          font-size: 14px;
          font-weight: 500;
          color: var(--text-primary);
          min-width: 0;
        }

        .place-input::placeholder {
          color: var(--text-muted);
          font-weight: 400;
        }

        .input-icon-btn {
          width: 28px;
          height: 28px;
          border-radius: 6px;
          color: var(--text-muted);
          display: inline-flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
          transition: background-color 140ms var(--ease-out), color 140ms var(--ease-out);
        }

        .input-icon-btn:hover {
          background-color: var(--bg-hover);
          color: var(--text-primary);
        }

        .input-icon-btn.gps-inline {
          color: var(--accent-ink);
        }

        .route-side-actions {
          display: flex;
          flex-direction: column;
          justify-content: space-between;
          gap: 8px;
          flex-shrink: 0;
        }

        .swap-btn,
        .reset-route-btn {
          width: 38px;
          height: 44px;
          border-radius: var(--radius-control);
          background-color: var(--bg-raised);
          border: 1px solid var(--border-hairline);
          color: var(--text-primary);
          display: inline-flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
          box-shadow: var(--shadow-btn);
          transition: background-color 150ms var(--ease-out), border-color 150ms var(--ease-out), color 150ms var(--ease-out), transform 150ms var(--ease-out), box-shadow 150ms var(--ease-out);
        }

        .reset-route-btn {
          color: var(--text-secondary);
        }

        .swap-btn:hover {
          background-color: var(--bg-hover);
          border-color: var(--border-strong);
          transform: translateY(-0.5px);
          box-shadow: var(--shadow-btn-hover);
        }

        .reset-route-btn:hover {
          background-color: var(--danger-soft);
          border-color: rgba(185, 28, 28, 0.22);
          color: var(--danger-ink);
          transform: translateY(-0.5px);
          box-shadow: var(--shadow-btn-hover);
        }

        .swap-btn:active,
        .reset-route-btn:active {
          transform: translateY(0) scale(0.98);
          box-shadow: var(--shadow-subtle);
        }

        .map-pick-row {
          display: grid;
          grid-template-columns: 1fr 1fr;
          gap: 8px;
          margin-top: 10px;
          padding-top: 10px;
          border-top: 1px solid var(--border-hairline);
        }

        .map-pick-pill {
          height: 34px;
          padding: 0 12px;
          border-radius: 8px;
          background-color: var(--bg-raised);
          border: 1px solid var(--border-hairline);
          color: var(--text-secondary);
          font-size: 12px;
          font-weight: 500;
          display: inline-flex;
          align-items: center;
          justify-content: center;
          gap: 8px;
          box-shadow: var(--shadow-btn);
          transition: background-color 150ms var(--ease-out), border-color 150ms var(--ease-out), color 150ms var(--ease-out), transform 150ms var(--ease-out), box-shadow 150ms var(--ease-out);
        }

        .map-pick-pill:hover {
          background-color: var(--bg-hover);
          border-color: var(--border-strong);
          color: var(--text-primary);
          transform: translateY(-0.5px);
          box-shadow: var(--shadow-btn-hover);
        }

        .map-pick-pill:active {
          transform: translateY(0) scale(0.98);
          box-shadow: var(--shadow-subtle);
        }

        .pick-marker-dot {
          width: 8px;
          height: 8px;
          border-radius: 50%;
          border: 2px solid var(--accent);
          background-color: var(--bg-surface);
          flex-shrink: 0;
        }

        .pick-marker-sq {
          width: 8px;
          height: 8px;
          border-radius: 2px;
          background-color: var(--bg-ink);
          flex-shrink: 0;
        }

        .map-pick-pill.origin-pick.active {
          background-color: var(--accent-soft);
          border-color: var(--accent);
          color: var(--accent-ink);
          box-shadow: var(--shadow-btn);
        }

        .map-pick-pill.origin-pick.active .pick-marker-dot {
          background-color: var(--accent);
        }

        .map-pick-pill.dest-pick.active {
          background-color: var(--bg-ink);
          border-color: var(--bg-ink);
          color: #FFFFFF;
          box-shadow: var(--shadow-btn);
        }

        .map-pick-pill.dest-pick.active .pick-marker-sq {
          background-color: #FFFFFF;
        }

        /* Autocomplete Dropdown */
        .autocomplete-menu {
          position: absolute;
          left: 0;
          right: 0;
          top: calc(100% + 4px);
          background-color: var(--bg-surface);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-card);
          box-shadow: var(--shadow-float);
          max-height: 264px;
          overflow-y: auto;
          z-index: 900;
          display: none;
        }

        .autocomplete-menu.open {
          display: block;
        }

        .ac-item {
          width: 100%;
          padding: 10px 14px;
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 12px;
          text-align: left;
          border-bottom: 1px solid var(--border-hairline);
          transition: background-color 120ms var(--ease-out);
        }

        .ac-item:last-child {
          border-bottom: none;
        }

        .ac-item:hover {
          background-color: var(--bg-raised);
        }

        .ac-main {
          display: flex;
          flex-direction: column;
          min-width: 0;
        }

        .ac-title {
          font-size: 14px;
          font-weight: 500;
          color: var(--text-primary);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .ac-sub {
          font-size: 12px;
          color: var(--text-muted);
        }

        .ac-badge {
          font-size: 11px;
          color: var(--text-secondary);
          background-color: var(--bg-raised);
          padding: 2px 8px;
          border-radius: var(--radius-tag);
          flex-shrink: 0;
        }

        /* Quick Preset Horizontal Chips */
        .presets-scroller {
          display: flex;
          align-items: center;
          gap: 8px;
          overflow-x: auto;
          padding-bottom: 2px;
          scrollbar-width: none;
        }

        .presets-scroller::-webkit-scrollbar {
          display: none;
        }

        .preset-chip {
          height: 32px;
          padding: 0 12px;
          border-radius: 8px;
          background-color: var(--bg-raised);
          border: 1px solid var(--border-hairline);
          font-size: 12px;
          font-weight: 500;
          color: var(--text-secondary);
          white-space: nowrap;
          display: inline-flex;
          align-items: center;
          gap: 6px;
          transition: background-color 140ms var(--ease-out), color 140ms var(--ease-out), border-color 140ms var(--ease-out);
        }

        .preset-chip:hover {
          background-color: var(--bg-hover);
          color: var(--text-primary);
        }

        .preset-chip.active {
          background-color: var(--bg-ink);
          color: #FFFFFF;
          border-color: var(--bg-ink);
        }

        /* =========================================================
           STUDENT / REGULAR FARE & PASSENGER CONTROLS
           ========================================================= */
        .commuter-controls {
          display: flex;
          flex-direction: column;
          gap: 10px;
        }

        .fare-type-switch {
          display: grid;
          grid-template-columns: 1fr 1fr;
          background-color: var(--bg-raised);
          padding: 4px;
          border-radius: var(--radius-control);
          border: 1px solid var(--border-hairline);
        }

        .fare-mode-tab {
          height: 36px;
          border-radius: 7px;
          font-size: 13px;
          font-weight: 500;
          color: var(--text-secondary);
          display: inline-flex;
          align-items: center;
          justify-content: center;
          gap: 8px;
          transition: background-color 150ms var(--ease-out), color 150ms var(--ease-out);
        }

        .fare-mode-tab.active-regular {
          background-color: var(--bg-surface);
          color: var(--text-primary);
          box-shadow: var(--shadow-subtle);
        }

        .fare-mode-tab.active-student {
          background-color: var(--accent);
          color: #FFFFFF;
        }

        .trip-meta-bar {
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 8px;
        }

        .stepper-control {
          height: 36px;
          padding: 0 8px 0 12px;
          background-color: var(--bg-raised);
          border: 1px solid var(--border-hairline);
          border-radius: var(--radius-control);
          display: inline-flex;
          align-items: center;
          gap: 8px;
          font-size: 13px;
          color: var(--text-secondary);
        }

        .stepper-val {
          font-weight: 600;
          color: var(--text-primary);
          min-width: 36px;
          text-align: center;
        }

        .step-btn {
          width: 24px;
          height: 24px;
          border-radius: 6px;
          background-color: var(--bg-surface);
          border: 1px solid var(--border-hairline);
          color: var(--text-primary);
          display: inline-flex;
          align-items: center;
          justify-content: center;
          font-size: 14px;
          font-weight: 500;
        }

        .step-btn:hover {
          background-color: var(--bg-hover);
        }

        .roundtrip-btn {
          height: 36px;
          padding: 0 12px;
          border-radius: var(--radius-control);
          background-color: var(--bg-raised);
          border: 1px solid var(--border-hairline);
          font-size: 13px;
          font-weight: 500;
          color: var(--text-secondary);
          display: inline-flex;
          align-items: center;
          gap: 6px;
          transition: background-color 140ms var(--ease-out), color 140ms var(--ease-out), border-color 140ms var(--ease-out);
        }

        .roundtrip-btn.active {
          background-color: var(--accent-soft);
          border-color: var(--accent-border);
          color: var(--accent-ink);
        }

        /* Walking <= 1 km Directive Banner */
        .walk-directive-card {
          display: none;
          padding: 14px 16px;
          border-radius: var(--radius-card);
          background-color: var(--accent-soft);
          border: 1.5px solid var(--accent);
          color: var(--accent-ink);
          gap: 12px;
          align-items: flex-start;
        }

        .walk-directive-card.visible {
          display: flex;
        }

        .walk-icon-box {
          width: 52px;
          height: 44px;
          border-radius: 10px;
          background-color: transparent;
          display: inline-flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
        }

        .step-walk-icon {
          width: 32px;
          height: 28px;
          border-radius: 6px;
          background-color: var(--accent-soft);
          color: var(--accent-ink);
          display: inline-flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
        }

        /* Student savings banner */
        .student-notice {
          display: none;
          padding: 10px 12px;
          border-radius: var(--radius-control);
          background-color: var(--accent-soft);
          border: 1px solid var(--accent-border);
          color: var(--accent-ink);
          font-size: 12px;
          align-items: center;
          justify-content: space-between;
          gap: 8px;
        }

        .student-notice.visible {
          display: flex;
        }

        /* Category Filter Row */
        .category-tabs {
          display: flex;
          align-items: center;
          gap: 6px;
          border-bottom: 1px solid var(--border-hairline);
          padding-bottom: 10px;
        }

        .cat-tab {
          height: 30px;
          padding: 0 10px;
          border-radius: 6px;
          font-size: 13px;
          font-weight: 500;
          color: var(--text-muted);
          transition: background-color 140ms var(--ease-out), color 140ms var(--ease-out);
        }

        .cat-tab:hover {
          color: var(--text-primary);
          background-color: var(--bg-raised);
        }

        .cat-tab.active {
          background-color: var(--bg-ink);
          color: #FFFFFF;
        }

        /* =========================================================
           UBER-STYLE 3D VEHICLE LIST
           ========================================================= */
        .vehicles-section-head {
          display: flex;
          align-items: center;
          justify-content: space-between;
        }

        .section-title {
          font-size: 14px;
          font-weight: 600;
          color: var(--text-primary);
        }

        .route-summary-inline {
          font-size: 12px;
          color: var(--text-muted);
        }

        .vehicle-list {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .vehicle-row {
          width: 100%;
          min-height: 80px;
          padding: 12px;
          border-radius: 12px;
          border: 1.5px solid var(--border-hairline);
          background-color: var(--bg-surface);
          display: flex;
          align-items: center;
          gap: 12px;
          text-align: left;
          transition: border-color 150ms var(--ease-out), background-color 150ms var(--ease-out), transform 120ms var(--ease-out);
        }

        .vehicle-row:hover {
          background-color: var(--bg-raised);
          border-color: var(--border-strong);
        }

        .vehicle-row:active {
          transform: scale(0.99);
        }

        .vehicle-row.selected {
          border-color: var(--bg-ink);
          background-color: var(--bg-raised);
        }

        .vehicle-row.selected-student {
          border-color: var(--accent);
          background-color: var(--accent-soft);
        }

        .vehicle-thumb-box {
          width: 68px;
          height: 54px;
          flex-shrink: 0;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .vehicle-3d-img {
          width: 68px;
          height: 54px;
          object-fit: contain;
          mix-blend-mode: multiply;
          display: block;
        }

        .vehicle-info {
          flex: 1;
          min-width: 0;
          display: flex;
          flex-direction: column;
          gap: 2px;
        }

        .vehicle-title-line {
          display: flex;
          align-items: center;
          gap: 8px;
          flex-wrap: wrap;
        }

        .vehicle-name {
          font-size: 15px;
          font-weight: 600;
          color: var(--text-primary);
          line-height: 1.25;
        }

        .v-tag {
          font-size: 11px;
          font-weight: 500;
          padding: 1px 6px;
          border-radius: 4px;
          background-color: var(--bg-raised);
          color: var(--text-secondary);
        }

        .v-tag.accent-tag {
          background-color: var(--accent-soft);
          color: var(--accent-ink);
        }

        .vehicle-sub {
          font-size: 12px;
          color: var(--text-secondary);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .vehicle-meta {
          font-size: 12px;
          color: var(--text-muted);
          display: flex;
          align-items: center;
          gap: 6px;
        }

        .vehicle-price-col {
          display: flex;
          flex-direction: column;
          align-items: flex-end;
          flex-shrink: 0;
          gap: 2px;
        }

        .price-main {
          font-size: 18px;
          font-weight: 600;
          color: var(--text-primary);
          line-height: 1.15;
        }

        .price-main.student-highlight {
          color: var(--accent-ink);
        }

        .price-strike {
          font-size: 12px;
          color: var(--text-muted);
          text-decoration: line-through;
        }

        .price-tier-hint {
          font-size: 11px;
          color: var(--text-muted);
        }

        /* =========================================================
           SELECTED VEHICLE FARE BREAKDOWN CARD
           ========================================================= */
        .breakdown-card {
          background-color: var(--bg-surface);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-card);
          padding: 16px;
          display: flex;
          flex-direction: column;
          gap: 12px;
        }

        .bd-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 12px;
          border-bottom: 1px solid var(--border-hairline);
          padding-bottom: 12px;
        }

        .bd-header-left {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .bd-header-img {
          width: 56px;
          height: 44px;
          object-fit: contain;
          mix-blend-mode: multiply;
        }

        .bd-title {
          font-size: 16px;
          font-weight: 600;
        }

        .bd-cap {
          font-size: 12px;
          color: var(--text-muted);
        }

        .bd-total-pill {
          text-align: right;
        }

        .bd-total-num {
          font-size: 22px;
          font-weight: 600;
          color: var(--accent-ink);
          line-height: 1.1;
        }

        .bd-total-sub {
          font-size: 11px;
          color: var(--text-muted);
        }

        .bd-lines {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .bd-line {
          display: flex;
          align-items: baseline;
          justify-content: space-between;
          gap: 12px;
          font-size: 13px;
        }

        .bd-line-label {
          color: var(--text-secondary);
        }

        .bd-line-val {
          font-weight: 500;
          color: var(--text-primary);
          text-align: right;
        }

        .operators-wrap {
          display: flex;
          flex-direction: column;
          gap: 6px;
          padding-top: 8px;
          border-top: 1px solid var(--border-hairline);
        }

        .operators-label {
          font-size: 12px;
          color: var(--text-muted);
        }

        .operator-chips {
          display: flex;
          flex-wrap: wrap;
          gap: 6px;
        }

        .op-chip {
          font-size: 12px;
          padding: 3px 8px;
          border-radius: 6px;
          background-color: var(--bg-raised);
          color: var(--text-primary);
        }

        .policy-box {
          padding: 10px 12px;
          border-radius: 8px;
          background-color: var(--bg-raised);
          font-size: 12px;
          color: var(--text-secondary);
          display: flex;
          flex-direction: column;
          gap: 4px;
        }

        .bd-actions {
          display: flex;
          gap: 8px;
          padding-top: 4px;
        }

        .btn-primary-action {
          flex: 1;
          height: 40px;
          border-radius: var(--radius-control);
          background-color: var(--bg-ink);
          color: #FFFFFF;
          font-size: 13px;
          font-weight: 500;
          display: inline-flex;
          align-items: center;
          justify-content: center;
          gap: 8px;
          transition: background-color 150ms var(--ease-out);
        }

        .btn-primary-action:hover {
          background-color: #27272A;
        }

        /* =========================================================
           MODALS / DRAWERS (64 DISTRICTS, METRO CHART, COMMUNITY)
           ========================================================= */
        .modal-backdrop {
          position: fixed;
          inset: 0;
          background-color: rgba(17, 17, 19, 0.42);
          z-index: 2000;
          display: none;
          align-items: center;
          justify-content: center;
          padding: 16px;
        }

        .modal-backdrop.open {
          display: flex;
        }

        .modal-panel {
          width: 100%;
          max-width: 720px;
          max-height: 86vh;
          background-color: var(--bg-surface);
          border-radius: var(--radius-panel);
          border: 1px solid var(--border-hairline);
          box-shadow: var(--shadow-float);
          display: flex;
          flex-direction: column;
          overflow: hidden;
        }

        .modal-head {
          padding: 16px 20px;
          border-bottom: 1px solid var(--border-hairline);
          display: flex;
          align-items: center;
          justify-content: space-between;
        }

        .modal-title {
          font-size: 17px;
          font-weight: 600;
        }

        .modal-close {
          width: 32px;
          height: 32px;
          border-radius: 8px;
          background-color: var(--bg-raised);
          display: inline-flex;
          align-items: center;
          justify-content: center;
        }

        .modal-body {
          padding: 20px;
          overflow-y: auto;
          display: flex;
          flex-direction: column;
          gap: 16px;
        }

        .district-grid {
          display: grid;
          grid-template-columns: repeat(auto-fill, minmax(156px, 1fr));
          gap: 8px;
        }

        .district-btn {
          padding: 10px 12px;
          border-radius: var(--radius-control);
          border: 1px solid var(--border-hairline);
          background-color: var(--bg-surface);
          text-align: left;
          display: flex;
          flex-direction: column;
          gap: 2px;
          transition: background-color 140ms var(--ease-out), border-color 140ms var(--ease-out);
        }

        .district-btn:hover {
          background-color: var(--bg-raised);
          border-color: var(--bg-ink);
        }

        .district-name {
          font-size: 14px;
          font-weight: 500;
          color: var(--text-primary);
        }

        .district-div {
          font-size: 11px;
          color: var(--text-muted);
        }

        .metro-calc-bar {
          display: grid;
          grid-template-columns: 1fr 1fr auto;
          gap: 8px;
          padding: 12px;
          background-color: var(--bg-raised);
          border-radius: var(--radius-card);
          align-items: center;
        }

        .clean-select, .clean-input {
          height: 40px;
          padding: 0 12px;
          border-radius: var(--radius-control);
          border: 1px solid var(--border-strong);
          background-color: var(--bg-surface);
          outline: none;
          width: 100%;
        }

        .report-list {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .report-item {
          padding: 12px;
          border-radius: var(--radius-control);
          border: 1px solid var(--border-hairline);
          background-color: var(--bg-raised);
          display: flex;
          align-items: flex-start;
          justify-content: space-between;
          gap: 12px;
        }

        .report-form {
          display: grid;
          grid-template-columns: 1fr 1fr;
          gap: 10px;
          padding: 14px;
          border: 1px solid var(--border-hairline);
          border-radius: var(--radius-card);
        }

        .report-form .full-span {
          grid-column: 1 / -1;
        }

        /* Custom Map Markers */
        .custom-pin-origin {
          width: 18px;
          height: 18px;
          border-radius: 50%;
          background-color: var(--accent);
          border: 3px solid #FFFFFF;
          box-shadow: 0 2px 6px rgba(0,0,0,0.28);
        }

        .custom-pin-dest {
          width: 18px;
          height: 18px;
          border-radius: 4px;
          background-color: var(--bg-ink);
          border: 3px solid #FFFFFF;
          box-shadow: 0 2px 6px rgba(0,0,0,0.28);
        }

        .custom-pin-transfer {
          width: 20px;
          height: 20px;
          border-radius: 50%;
          background-color: #FFFFFF;
          border: 3.5px solid var(--accent);
          box-shadow: 0 2px 6px rgba(0,0,0,0.24);
        }

        /* =========================================================
           STEP-BY-STEP MULTI-BUS & FEEDER JOURNEY PLANNER CARD
           ========================================================= */
        .journey-card {
          background-color: var(--bg-surface);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-card);
          padding: 16px;
          display: flex;
          flex-direction: column;
          gap: 12px;
        }

        .journey-card-head {
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 8px;
        }

        .journey-head-title {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 14px;
          font-weight: 600;
          color: var(--text-primary);
        }

        .plan-tabs-row {
          display: flex;
          gap: 6px;
          overflow-x: auto;
          scrollbar-width: none;
        }

        .plan-tabs-row::-webkit-scrollbar {
          display: none;
        }

        .plan-option-tab {
          height: 32px;
          padding: 0 12px;
          border-radius: 8px;
          border: 1px solid var(--border-hairline);
          background-color: var(--bg-raised);
          font-size: 12px;
          font-weight: 500;
          color: var(--text-secondary);
          white-space: nowrap;
          display: inline-flex;
          align-items: center;
          gap: 6px;
          transition: background-color 140ms var(--ease-out), color 140ms var(--ease-out), border-color 140ms var(--ease-out);
        }

        .plan-option-tab:hover {
          background-color: var(--bg-hover);
          color: var(--text-primary);
        }

        .plan-option-tab.active {
          background-color: var(--bg-ink);
          border-color: var(--bg-ink);
          color: #FFFFFF;
        }

        .plan-summary-strip {
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 12px;
          padding: 10px 12px;
          border-radius: var(--radius-control);
          background-color: var(--bg-raised);
        }

        .plan-sum-left {
          display: flex;
          flex-direction: column;
          gap: 2px;
          min-width: 0;
        }

        .plan-sum-title {
          font-size: 13px;
          font-weight: 600;
          color: var(--text-primary);
        }

        .plan-sum-sub {
          font-size: 12px;
          color: var(--text-muted);
        }

        .plan-sum-right {
          text-align: right;
          flex-shrink: 0;
        }

        .plan-sum-fare {
          font-size: 18px;
          font-weight: 600;
          color: var(--accent-ink);
          line-height: 1.15;
        }

        .plan-sum-dur {
          font-size: 11px;
          color: var(--text-muted);
        }

        .steps-timeline {
          display: flex;
          flex-direction: column;
          gap: 0;
        }

        .step-item {
          display: flex;
          align-items: stretch;
          gap: 12px;
        }

        .step-rail-col {
          width: 24px;
          display: flex;
          flex-direction: column;
          align-items: center;
          flex-shrink: 0;
        }

        .step-num-badge {
          width: 24px;
          height: 24px;
          border-radius: 50%;
          background-color: var(--bg-ink);
          color: #FFFFFF;
          font-size: 12px;
          font-weight: 600;
          display: inline-flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
        }

        .step-num-badge.feeder-badge {
          background-color: var(--accent);
        }

        .step-connector-line {
          flex: 1;
          width: 2px;
          background-color: var(--border-strong);
          margin: 4px 0;
          min-height: 16px;
        }

        .step-item:last-child .step-connector-line {
          display: none;
        }

        .step-body {
          flex: 1;
          min-width: 0;
          padding-bottom: 14px;
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .step-item:last-child .step-body {
          padding-bottom: 2px;
        }

        .step-top-row {
          display: flex;
          align-items: flex-start;
          justify-content: space-between;
          gap: 8px;
        }

        .step-role-wrap {
          display: flex;
          align-items: center;
          gap: 8px;
          flex-wrap: wrap;
        }

        .step-mini-3d {
          width: 36px;
          height: 28px;
          object-fit: contain;
          mix-blend-mode: multiply;
          flex-shrink: 0;
        }

        .step-role-tag {
          font-size: 11px;
          font-weight: 600;
          padding: 2px 8px;
          border-radius: 5px;
          background-color: var(--bg-raised);
          color: var(--text-primary);
        }

        .step-role-tag.accent-role {
          background-color: var(--accent-soft);
          color: var(--accent-ink);
        }

        .step-endpoints {
          font-size: 14px;
          font-weight: 600;
          color: var(--text-primary);
        }

        .step-fare-col {
          text-align: right;
          flex-shrink: 0;
        }

        .step-fare-val {
          font-size: 15px;
          font-weight: 600;
          color: var(--text-primary);
        }

        .step-dist-val {
          font-size: 11px;
          color: var(--text-muted);
        }

        .step-instruction {
          font-size: 13px;
          color: var(--text-secondary);
          line-height: 1.45;
        }

        .bus-chips-block {
          display: flex;
          flex-direction: column;
          gap: 6px;
        }

        .bus-chips-caption {
          font-size: 11px;
          color: var(--text-muted);
        }

        .bus-chips-list {
          display: flex;
          flex-wrap: wrap;
          gap: 6px;
        }

        .bus-name-chip {
          height: 28px;
          padding: 0 10px;
          border-radius: 6px;
          border: 1px solid var(--border-strong);
          background-color: var(--bg-surface);
          font-size: 12px;
          font-weight: 500;
          color: var(--text-primary);
          display: inline-flex;
          align-items: center;
          gap: 6px;
          transition: background-color 140ms var(--ease-out), border-color 140ms var(--ease-out), color 140ms var(--ease-out);
        }

        .bus-name-chip:hover {
          background-color: var(--bg-raised);
          border-color: var(--bg-ink);
        }

        .bus-name-chip.expanded {
          background-color: var(--bg-ink);
          border-color: var(--bg-ink);
          color: #FFFFFF;
        }

        .bus-route-drawer {
          padding: 10px 12px;
          border-radius: 8px;
          background-color: var(--bg-raised);
          border: 1px solid var(--border-hairline);
          display: flex;
          flex-direction: column;
          gap: 6px;
          font-size: 12px;
        }

        .bus-drawer-head {
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 8px;
          font-weight: 600;
          color: var(--text-primary);
        }

        .stops-chain {
          display: flex;
          flex-wrap: wrap;
          align-items: center;
          gap: 4px;
          line-height: 1.5;
          color: var(--text-secondary);
        }

        .stop-node {
          padding: 1px 6px;
          border-radius: 4px;
          background-color: var(--bg-surface);
          border: 1px solid var(--border-hairline);
        }

        .stop-node.board-highlight {
          background-color: var(--accent-soft);
          border-color: var(--accent-border);
          color: var(--accent-ink);
          font-weight: 600;
        }

        .stop-node.alight-highlight {
          background-color: var(--bg-ink);
          border-color: var(--bg-ink);
          color: #FFFFFF;
          font-weight: 600;
        }

        .transfer-alert-bar {
          margin: 2px 0 12px 36px;
          padding: 8px 12px;
          border-radius: 8px;
          background-color: var(--accent-soft);
          border: 1px solid var(--accent-border);
          color: var(--accent-ink);
          font-size: 12px;
          font-weight: 500;
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .toast-banner {
          position: fixed;
          bottom: 20px;
          left: 50%;
          transform: translateX(-50%) translateY(20px);
          background-color: var(--bg-ink);
          color: #FFFFFF;
          padding: 10px 16px;
          border-radius: var(--radius-control);
          font-size: 13px;
          opacity: 0;
          pointer-events: none;
          z-index: 3000;
          transition: opacity 200ms var(--ease-out), transform 200ms var(--ease-out);
        }

        .toast-banner.show {
          opacity: 1;
          transform: translateX(-50%) translateY(0);
        }

        .route-results-area {
          display: flex;
          flex-direction: column;
          gap: 16px;
        }

        .composer-header {
          display: flex;
          flex-direction: column;
          gap: 4px;
        }

        .composer-title {
          font-size: 22px;
          font-weight: 600;
          line-height: 1.25;
          letter-spacing: -0.015em;
          color: var(--text-primary);
        }

        .composer-subtitle {
          font-size: 13px;
          font-weight: 400;
          line-height: 1.4;
          color: var(--text-muted);
        }

        .composer-actions {
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 12px;
        }

        .composer-student-toggle {
          height: 40px;
          padding: 0 12px;
          border-radius: var(--radius-control);
          border: 1px solid var(--border-hairline);
          background-color: var(--bg-surface);
          color: var(--text-secondary);
          font-size: 13px;
          font-weight: 500;
          display: inline-flex;
          align-items: center;
          gap: 8px;
          transition: background-color 140ms var(--ease-out), border-color 140ms var(--ease-out), color 140ms var(--ease-out);
        }

        .composer-student-toggle:hover {
          background-color: var(--bg-raised);
          color: var(--text-primary);
        }

        .composer-student-toggle.active {
          background-color: var(--accent-soft);
          border-color: var(--accent-border);
          color: var(--accent-ink);
        }

        .composer-check-box {
          width: 16px;
          height: 16px;
          border-radius: 4px;
          border: 1.5px solid var(--border-strong);
          background-color: var(--bg-surface);
          display: inline-flex;
          align-items: center;
          justify-content: center;
          position: relative;
          flex-shrink: 0;
          transition: background-color 140ms var(--ease-out), border-color 140ms var(--ease-out);
        }

        .composer-student-toggle.active .composer-check-box {
          background-color: var(--accent);
          border-color: var(--accent);
        }

        .composer-student-toggle.active .composer-check-box::after {
          content: "";
          width: 5px;
          height: 8px;
          border-right: 1.8px solid #FFFFFF;
          border-bottom: 1.8px solid #FFFFFF;
          transform: rotate(40deg) translate(-0.5px, -1px);
        }

        .composer-submit-btn {
          height: 44px;
          padding: 0 20px;
          border-radius: var(--radius-control);
          background-color: var(--bg-ink);
          color: #FFFFFF;
          font-size: 14px;
          font-weight: 500;
          display: inline-flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
          transition: background-color 140ms var(--ease-out), transform 120ms var(--ease-out);
        }

        .composer-submit-btn:hover {
          background-color: #27272A;
        }

        .composer-submit-btn:active {
          transform: scale(0.98);
        }

        /* State toggling between centered landing composer and split results */
        .app-shell.state-empty .route-results-area {
          display: none;
        }

        .app-shell.state-active .composer-header,
        .app-shell.state-active .composer-actions {
          display: none;
        }

        .app-shell.state-empty .map-pill {
          display: none;
        }

        .app-shell.state-empty .map-overlay-top {
          justify-content: flex-end;
        }

        .app-shell.state-empty .control-sheet {
          position: absolute;
          left: 50%;
          top: 46%;
          transform: translate(-50%, -50%);
          width: 520px;
          min-width: 0;
          max-width: calc(100% - 48px);
          height: auto;
          max-height: calc(100% - 64px);
          background-color: var(--bg-surface);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-panel);
          box-shadow: 0 16px 40px rgba(17, 17, 19, 0.10), 0 2px 6px rgba(17, 17, 19, 0.04);
          overflow: visible;
          z-index: 600;
        }

        .app-shell.state-empty .sheet-scroll {
          overflow: visible;
        }

        .app-shell.state-empty .sheet-inner {
          padding: 24px;
          gap: 16px;
        }

        .app-shell.state-empty .route-card {
          border-radius: 12px;
          padding: 12px;
        }

        /* Subtle soft-float tactile elevation on buttons & selected boxes */
        .btn-outline,
        .btn-gps,
        .composer-submit-btn,
        .composer-student-toggle,
        .swap-btn,
        .roundtrip-btn,
        .step-btn,
        .btn-primary-action,
        .plan-option-tab,
        .bus-name-chip,
        .district-btn {
          box-shadow: var(--shadow-btn);
          transition: transform 160ms var(--ease-out), box-shadow 160ms var(--ease-out), background-color 160ms var(--ease-out), border-color 160ms var(--ease-out), color 160ms var(--ease-out);
        }

        .vehicle-row,
        .input-box,
        .pin-mode-btn,
        .fare-mode-tab,
        .cat-tab,
        .nav-btn {
          transition: transform 160ms var(--ease-out), box-shadow 160ms var(--ease-out), background-color 160ms var(--ease-out), border-color 160ms var(--ease-out), color 160ms var(--ease-out);
        }

        .btn-outline:hover,
        .btn-gps:hover,
        .composer-submit-btn:hover,
        .composer-student-toggle:hover,
        .swap-btn:hover,
        .roundtrip-btn:hover,
        .step-btn:hover,
        .btn-primary-action:hover,
        .plan-option-tab:hover,
        .bus-name-chip:hover,
        .district-btn:hover,
        .pin-mode-btn:hover {
          transform: translateY(-0.5px);
          box-shadow: var(--shadow-btn-hover);
        }

        .btn-outline:active,
        .btn-gps:active,
        .composer-submit-btn:active,
        .composer-student-toggle:active,
        .swap-btn:active,
        .roundtrip-btn:active,
        .step-btn:active,
        .btn-primary-action:active,
        .plan-option-tab:active,
        .bus-name-chip:active,
        .district-btn:active,
        .pin-mode-btn:active {
          transform: translateY(0) scale(0.98);
          box-shadow: var(--shadow-subtle);
        }

        .vehicle-row:hover {
          box-shadow: var(--shadow-btn);
        }

        .vehicle-row.selected,
        .vehicle-row.selected-student {
          box-shadow: var(--shadow-selected);
        }

        .vehicle-row.selected {
          background-color: var(--bg-surface);
        }

        .input-box:focus-within {
          box-shadow: var(--shadow-btn);
        }

        .fare-mode-tab.active-regular,
        .fare-mode-tab.active-student,
        .cat-tab.active,
        .nav-btn.active,
        .btn-outline.active-mode,
        .pin-mode-btn.active,
        .roundtrip-btn.active,
        .composer-student-toggle.active,
        .plan-option-tab.active,
        .bus-name-chip.expanded {
          box-shadow: var(--shadow-btn);
        }

        /* =========================================================
           PHONE-FIRST MOBILE LAYOUT (<= 920px OR PHONE PREVIEW MODE)
           ========================================================= */
        @media (max-width: 920px) {
          .nav-links, .hide-mobile {
            display: none !important;
          }

          .topbar {
            position: fixed;
            top: 12px;
            left: 12px;
            right: 12px;
            height: 52px;
            padding: 0 8px 0 12px;
            border-radius: 9999px;
            background-color: rgba(255, 255, 255, 0.96);
            backdrop-filter: blur(8px);
            -webkit-backdrop-filter: blur(8px);
            border: 1px solid var(--border-strong);
            box-shadow: 0 8px 24px rgba(17, 17, 19, 0.10);
            z-index: 1000;
          }

          .brand-mark {
            width: 34px;
            height: 34px;
            border-radius: 9999px;
          }

          .brand-tagline {
            display: none;
          }

          #mobile-districts-trigger,
          #locate-me-btn {
            display: inline-flex;
            width: 36px;
            height: 36px;
            padding: 0;
            border-radius: 9999px;
            justify-content: center;
          }

          .topbar-actions .mobile-action-label,
          .topbar-actions .gps-dot {
            display: none;
          }

          .topbar-actions .gps-icon-svg {
            display: block;
          }

          .workspace-outer {
            height: 100vh;
            height: 100dvh;
          }

          .app-shell {
            display: block;
            position: relative;
            overflow: hidden;
          }

          .map-stage,
          .app-shell.state-empty .map-stage {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            min-height: 100%;
            flex: none;
          }

          .sheet-backdrop {
            display: block;
            position: absolute;
            inset: 0;
            z-index: 480;
            background-color: rgba(17, 17, 19, 0.34);
            opacity: 0;
            pointer-events: none;
            will-change: opacity, backdrop-filter;
          }

          .sheet-reopen-btn {
            position: absolute;
            bottom: 20px;
            left: 50%;
            transform: translate3d(-50%, 16px, 0);
            z-index: 520;
            height: 44px;
            padding: 0 20px;
            border-radius: 9999px;
            background-color: var(--bg-ink);
            color: #FFFFFF;
            font-size: 13px;
            font-weight: 500;
            box-shadow: 0 8px 24px rgba(17, 17, 19, 0.18);
            display: inline-flex;
            align-items: center;
            gap: 8px;
            opacity: 0;
            pointer-events: none;
            transition: opacity 220ms cubic-bezier(0.32, 0.72, 0, 1), transform 260ms cubic-bezier(0.32, 0.72, 0, 1), background-color 140ms var(--ease-out);
          }

          .sheet-reopen-btn.visible {
            opacity: 1;
            pointer-events: auto;
            transform: translate3d(-50%, 0, 0);
          }

          .sheet-reopen-pill-dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            background-color: var(--accent);
            flex-shrink: 0;
          }

          .app-shell.state-empty .control-sheet,
          .control-sheet {
            position: absolute;
            left: 0;
            right: 0;
            bottom: 0;
            top: auto;
            width: 100%;
            max-width: 100%;
            min-width: 0;
            height: 88%;
            max-height: 88%;
            border: none;
            border-right: none;
            border-top: 1px solid var(--border-strong);
            border-radius: 20px 20px 0 0;
            margin-top: 0;
            background-color: var(--bg-surface);
            box-shadow: 0 -10px 32px rgba(17, 17, 19, 0.12);
            display: flex;
            flex-direction: column;
            overflow: hidden;
            z-index: 600;
            will-change: transform;
            transform: translate3d(0, 0, 0);
            touch-action: pan-y;
          }

          .app-shell.state-empty .sheet-scroll,
          .sheet-scroll {
            overflow-y: auto;
            overscroll-behavior-y: contain;
          }

          .control-sheet:not(.snap-full) .sheet-scroll,
          .control-sheet.is-dragging .sheet-scroll {
            overflow-y: hidden;
            touch-action: none;
          }

          .sheet-grabber,
          .app-shell.state-empty .sheet-grabber {
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 12px 0;
            flex-shrink: 0;
            cursor: grab;
            touch-action: none;
            user-select: none;
            -webkit-user-select: none;
          }

          .sheet-grabber:active {
            cursor: grabbing;
          }

          .sheet-grabber-bar {
            width: 36px;
            height: 4px;
            border-radius: 9999px;
            background-color: rgba(17, 17, 19, 0.22);
            transition: background-color 150ms cubic-bezier(0.32, 0.72, 0, 1), width 150ms cubic-bezier(0.32, 0.72, 0, 1);
          }

          .control-sheet.is-dragging .sheet-grabber-bar {
            width: 44px;
            background-color: rgba(17, 17, 19, 0.38);
          }

          .sheet-inner,
          .app-shell.state-empty .sheet-inner {
            padding: 4px 16px 28px;
            gap: 12px;
          }

          .app-shell.state-empty .sheet-inner {
            padding: 4px 16px 16px;
          }

          .map-overlay-top {
            top: 76px;
            left: 12px;
            right: 12px;
            justify-content: flex-start;
          }

          .map-pill {
            padding: 6px 12px;
          }

          .map-stat-hide-sm {
            display: none;
          }

          .metro-calc-bar, .report-form {
            grid-template-columns: 1fr;
          }

          .app-shell.state-empty .composer-title {
            font-size: 18px;
          }

          .app-shell.state-empty .composer-subtitle {
            font-size: 12px;
          }
        }

        /* Apply native spring bottom sheet geometry when PC Phone-Preview mode is toggled */
        body.phone-preview-mode .app-shell {
          display: block;
          position: relative;
          overflow: hidden;
        }

        body.phone-preview-mode .app-shell.state-empty .map-stage,
        body.phone-preview-mode .map-stage {
          position: absolute;
          inset: 0;
          width: 100%;
          height: 100%;
          min-height: 100%;
          flex: none;
        }

        body.phone-preview-mode .sheet-backdrop {
          display: block;
          position: absolute;
          inset: 0;
          z-index: 480;
          background-color: rgba(17, 17, 19, 0.34);
          opacity: 0;
          pointer-events: none;
          will-change: opacity, backdrop-filter;
        }

        body.phone-preview-mode .sheet-reopen-btn {
          position: absolute;
          bottom: 20px;
          left: 50%;
          transform: translate3d(-50%, 16px, 0);
          z-index: 520;
          height: 44px;
          padding: 0 20px;
          border-radius: 9999px;
          background-color: var(--bg-ink);
          color: #FFFFFF;
          font-size: 13px;
          font-weight: 500;
          box-shadow: 0 8px 24px rgba(17, 17, 19, 0.18);
          display: inline-flex;
          align-items: center;
          gap: 8px;
          opacity: 0;
          pointer-events: none;
          transition: opacity 220ms cubic-bezier(0.32, 0.72, 0, 1), transform 260ms cubic-bezier(0.32, 0.72, 0, 1), background-color 140ms var(--ease-out);
        }

        body.phone-preview-mode .sheet-reopen-btn.visible {
          opacity: 1;
          pointer-events: auto;
          transform: translate3d(-50%, 0, 0);
        }

        body.phone-preview-mode .sheet-reopen-pill-dot {
          width: 8px;
          height: 8px;
          border-radius: 50%;
          background-color: var(--accent);
          flex-shrink: 0;
        }

        body.phone-preview-mode .app-shell.state-empty .control-sheet,
        body.phone-preview-mode .control-sheet {
          position: absolute;
          left: 0;
          right: 0;
          bottom: 0;
          top: auto;
          width: 100%;
          max-width: 100%;
          min-width: 0;
          height: 90%;
          max-height: 90%;
          border: none;
          border-right: none;
          border-top: 1px solid var(--border-strong);
          border-radius: 20px 20px 0 0;
          margin-top: 0;
          background-color: var(--bg-surface);
          box-shadow: 0 -10px 32px rgba(17, 17, 19, 0.12);
          display: flex;
          flex-direction: column;
          overflow: hidden;
          z-index: 600;
          will-change: transform;
          transform: translate3d(0, 0, 0);
          touch-action: pan-y;
        }

        body.phone-preview-mode .app-shell.state-empty .sheet-scroll,
        body.phone-preview-mode .sheet-scroll {
          overflow-y: auto;
          overscroll-behavior-y: contain;
        }

        body.phone-preview-mode .control-sheet:not(.snap-full) .sheet-scroll,
        body.phone-preview-mode .control-sheet.is-dragging .sheet-scroll {
          overflow-y: hidden;
          touch-action: none;
        }

        body.phone-preview-mode .app-shell.state-empty .sheet-grabber,
        body.phone-preview-mode .sheet-grabber {
          display: flex;
          align-items: center;
          justify-content: center;
          padding: 12px 0;
          flex-shrink: 0;
          cursor: grab;
          touch-action: none;
          user-select: none;
          -webkit-user-select: none;
        }

        body.phone-preview-mode .sheet-grabber:active {
          cursor: grabbing;
        }

        body.phone-preview-mode .sheet-grabber-bar {
          width: 36px;
          height: 4px;
          border-radius: 9999px;
          background-color: rgba(17, 17, 19, 0.22);
          transition: background-color 150ms cubic-bezier(0.32, 0.72, 0, 1), width 150ms cubic-bezier(0.32, 0.72, 0, 1);
        }

        body.phone-preview-mode .control-sheet.is-dragging .sheet-grabber-bar {
          width: 44px;
          background-color: rgba(17, 17, 19, 0.38);
        }

        body.phone-preview-mode .app-shell.state-empty .sheet-inner,
        body.phone-preview-mode .sheet-inner {
          padding: 4px 16px 28px;
          gap: 12px;
        }

        body.phone-preview-mode .app-shell.state-empty .sheet-inner {
          padding: 4px 16px 16px;
        }

        body.phone-preview-mode .map-stat-hide-sm {
          display: none;
        }

        body.phone-preview-mode .app-shell.state-empty .composer-title {
          font-size: 18px;
        }

        body.phone-preview-mode .app-shell.state-empty .composer-subtitle {
          font-size: 12px;
        }
        """;
  }
}
