# Personal Android App Distribution Website (AppDock)

A zero-cost, static Android APK distribution portal powered by **HTML5, CSS3, Vanilla JavaScript, JSON, GitHub Pages, and GitHub Releases**—paired with a native Android companion app for live offline preview and smartphone-friendly catalog maintenance.

---

## 1. Website File Structure

```text
/
├── index.html                  # Home page (hero, featured, recently updated, categories, all apps)
├── apps.html                   # Full application catalog with search, category filter & sorting
├── app.html                    # Dynamic application details page (?id=<app-id>)
├── about.html                  # Developer intro, philosophy & experimental disclaimer
├── contact.html                # Dynamic contact links (hides unconfigured channels)
├── 404.html                    # Fallback page for invalid routes
├── sitemap.xml                 # SEO sitemap
├── robots.txt                  # Crawler rules
├── css/
│   ├── themes.css              # Light & Dark mode CSS custom properties
│   ├── style.css               # Design system, cards, lightbox, layout components
│   └── responsive.css          # Mobile-first breakpoints
├── js/
│   ├── config.js               # Centralized brand, hero, developer & contact configuration
│   ├── theme.js                # Theme toggle + localStorage persistence
│   ├── main.js                 # Shared header/footer hydration, JSON parser, card renderer
│   ├── search.js               # Client-side search, category filtering & sorting
│   ├── apps.js                 # Home & catalog page renderer
│   └── app-details.js          # App details, screenshot gallery, SHA-256 copy & APK link check
├── data/
│   ├── apps.json               # Application database (only status="published" apps are public)
│   └── categories.json         # Configurable categories
├── assets/
│   ├── logo/                   # Brand logo & favicon
│   ├── icons/                  # App icons
│   ├── screenshots/            # App screenshots
│   └── images/                 # Open Graph social preview banner
├── .github/workflows/
│   └── deploy.yml              # GitHub Actions deployment to GitHub Pages
├── README.md
└── LICENSE
```

---

## 2. Configuration (`js/config.js`)

Edit **`js/config.js`** to change the website name, brand name, tagline, hero copy, developer profile, or contact links across every page:

- Leave any contact field (`email`, `github`, `whatsapp`, `messenger`, `telegram`, `website`) as `""` to automatically hide it on `contact.html`.
- Update `socialPreviewImage` (`assets/images/social-preview.jpg`) for WhatsApp/Messenger link previews.

---

## 3. GitHub Repository & GitHub Pages Setup

1. Create a new public (or private with GitHub Pro) repository on GitHub.
2. Push this project to the `main` branch.
3. Open **Repository → Settings → Pages**.
4. Under **Build and deployment → Source**, select **GitHub Actions**.
5. Every push to `main` runs `.github/workflows/deploy.yml`, packages the static site into `_site`, and publishes it to your `https://<username>.github.io/<repo>/` URL.
6. Update `sitemap.xml` `<loc>` entries with your final GitHub Pages URL once live.

---

## 4. Publishing & Updating APKs via GitHub Releases

Do **not** commit large `.apk` binaries into the repository source tree. Instead:

1. Build your signed release APK in Android Studio (`Build > Generate Signed Bundle / APK`).
2. Compute its SHA-256 checksum (`sha256sum app-release.apk`).
3. On GitHub, go to **Releases → Draft a new release**.
4. Create a version tag (e.g., `v1.2.0`), upload the `.apk` (use a descriptive name like `focusboard-v1.2.0.apk`), and publish the release.
5. Copy the `.apk` asset's direct `https://github.com/<user>/<repo>/releases/download/<tag>/<file>.apk` URL.
6. Edit `data/apps.json` (can be done right from the GitHub Android mobile app or using the **AppDock Studio** tab in the companion Android app!):
   - Set `"downloadUrl"` to the GitHub Release APK URL.
   - Set `"version"`, `"fileSize"`, `"updatedDate"`, `"sha256"`, and `"changelog"`.
   - Set `"status": "published"` (entries with `"draft"` or `"archived"` stay hidden).
   - Remove `"isSample": true` when replacing the demonstration sample entries.
7. Commit and push `data/apps.json` to `main`. GitHub Actions redeploys automatically in ~30 seconds.

> **Android Compatibility Note:** For an update to install cleanly over an existing copy on users' devices, keep the exact same `applicationId` (`packageName`), sign with the exact same release keystore, and increment `versionCode`.

---

## 5. Verification Checklist

- [ ] Site loads cleanly on mobile & desktop viewports without horizontal overflow
- [ ] Light & Dark theme toggle works and persists across reloads (`localStorage`)
- [ ] Navigation links (`Home`, `Apps`, `About`, `Contact`) and `404.html` resolve with relative paths
- [ ] `data/apps.json` loads and hides `"draft"` / `"archived"` entries
- [ ] Search bar, category filter chips, and sorting (`Recently Updated`, `Latest Released`, `Name`) work offline
- [ ] `app.html?id=<id>` renders screenshots lightbox, version history, SHA-256 copy, and valid APK download links
- [ ] Unconfigured contact options remain hidden on `contact.html`
- [ ] GitHub Actions `deploy.yml` succeeds and GitHub Pages URL serves all assets
