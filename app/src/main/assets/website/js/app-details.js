/**
 * Application Details Page Renderer (app.html?id=...) — Bilingual EN + BN
 */
(function () {
  var S = window.SiteApp;
  var cfg = window.SITE_CONFIG || {};
  var currentApp = null;
  var lastErrorMsg = null;

  function updateMetaTag(selector, attr, value) {
    var el = document.querySelector(selector);
    if (el && value) el.setAttribute(attr, value);
  }

  function setupLightbox() {
    var modal = document.getElementById("screenshotLightbox");
    var modalImg = document.getElementById("lightboxImage");
    var closeBtn = document.getElementById("lightboxCloseBtn");
    if (!modal || !modalImg) return;

    function close() {
      modal.classList.remove("open");
      modal.setAttribute("aria-hidden", "true");
      modalImg.src = "";
    }

    if (closeBtn) closeBtn.addEventListener("click", close);
    modal.addEventListener("click", function (e) {
      if (e.target === modal) close();
    });
    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape" && modal.classList.contains("open")) close();
    });

    document.querySelectorAll("[data-lightbox-src]").forEach(function (btn) {
      btn.addEventListener("click", function () {
        modalImg.src = btn.getAttribute("data-lightbox-src") || "";
        modalImg.alt = btn.getAttribute("data-lightbox-alt") || "App screenshot";
        modal.classList.add("open");
        modal.setAttribute("aria-hidden", "false");
      });
    });
  }

  function renderAppDetails(app) {
    var root = document.getElementById("appDetailsRoot");
    if (!root) return;

    var displayName = S.pickLang(app, "name", "nameBn", app.name);
    var displayShort = S.pickLang(app, "shortDescription", "shortDescriptionBn", app.shortDescription);
    var displayDesc = S.pickLang(app, "description", "descriptionBn", app.description);
    var displayFeatures =
      S.lang() === "bn" && app.featuresBn && app.featuresBn.length > 0 ? app.featuresBn : app.features;
    var displayChangelog =
      S.lang() === "bn" && app.changelogBn && app.changelogBn.length > 0 ? app.changelogBn : app.changelog;

    var siteTitle = S.pickLang(cfg, "siteName", "siteNameBn", cfg.brandName || "AppDock");
    document.title = displayName + " v" + app.version + " — " + siteTitle;
    updateMetaTag('meta[name="description"]', "content", displayShort);
    updateMetaTag('meta[property="og:title"]', "content", displayName + " — " + siteTitle);
    updateMetaTag('meta[property="og:description"]', "content", displayShort);

    var breadcrumbName = document.getElementById("breadcrumbAppName");
    if (breadcrumbName) breadcrumbName.textContent = displayName;

    var hasRealApk = S.isValidExternalDownloadUrl(app.downloadUrl);
    var downloadActionHtml = hasRealApk
      ? '<a class="btn btn-primary" href="' +
        S.escapeHtml(app.downloadUrl) +
        '" target="_blank" rel="noopener noreferrer" download>' +
        S.escapeHtml(S.t("downloadApk")) +
        " (v" +
        S.escapeHtml(app.version) +
        ")" +
        "</a>"
      : '<div class="notice-box warning" role="status">' +
        "<strong>" +
        S.escapeHtml(S.t("apkPendingTitle")) +
        "</strong> " +
        S.escapeHtml(S.t("apkPendingBody")) +
        "</div>";

    var screenshotsHtml =
      app.screenshots.length > 0
        ? '<div class="screenshots-strip">' +
          app.screenshots
            .map(function (src, idx) {
              return (
                '<button type="button" class="screenshot-btn" data-lightbox-src="' +
                S.escapeHtml(src) +
                '" data-lightbox-alt="' +
                S.escapeHtml(displayName + " screenshot " + (idx + 1)) +
                '" aria-label="View screenshot ' +
                (idx + 1) +
                '">' +
                '<img src="' +
                S.escapeHtml(src) +
                '" alt="' +
                S.escapeHtml(displayName) +
                " screenshot " +
                (idx + 1) +
                '" loading="lazy" />' +
                "</button>"
              );
            })
            .join("") +
          "</div>"
        : '<p class="section-desc">' + S.escapeHtml(S.t("noScreenshots")) + "</p>";

    var featuresHtml =
      displayFeatures.length > 0
        ? '<ul class="feature-list">' +
          displayFeatures.map(function (f) { return "<li>" + S.escapeHtml(f) + "</li>"; }).join("") +
          "</ul>"
        : '<p class="section-desc">' + S.escapeHtml(S.t("noFeatures")) + "</p>";

    var changelogHtml =
      displayChangelog.length > 0
        ? '<ul class="changelog-list">' +
          displayChangelog.map(function (c) { return "<li>" + S.escapeHtml(c) + "</li>"; }).join("") +
          "</ul>"
        : '<p class="section-desc">' + S.escapeHtml(S.t("noChangelog")) + "</p>";

    var historyHtml =
      app.versionHistory.length > 0
        ? app.versionHistory
            .map(function (item) {
              return (
                '<div class="version-item">' +
                '<div class="version-item-header">' +
                '<span class="badge badge-version">v' +
                S.escapeHtml(item.version || "—") +
                "</span>" +
                '<span class="app-card-specs">' +
                S.escapeHtml(S.formatDate(item.date || "")) +
                "</span>" +
                "</div>" +
                '<p style="margin:0;color:var(--text-secondary);font-size:0.9rem">' +
                S.escapeHtml(item.notes || "") +
                "</p>" +
                "</div>"
              );
            })
            .join("")
        : '<p class="section-desc">' + S.escapeHtml(S.t("initialRelease")) + "</p>";

    var checksumHtml = app.sha256
      ? '<div class="checksum-box">' +
        '<code class="checksum-code" id="sha256Value">' +
        S.escapeHtml(app.sha256) +
        "</code>" +
        '<button type="button" class="btn btn-secondary btn-sm" id="copyShaBtn">' +
        S.escapeHtml(S.t("copyBtn")) +
        "</button>" +
        "</div>"
      : '<p class="section-desc">' + S.escapeHtml(S.t("checksumPending")) + "</p>";

    root.innerHTML =
      '<section class="details-hero">' +
      '<div class="details-header">' +
      '<div style="display:flex;align-items:center;gap:18px;flex-wrap:wrap">' +
      '<img class="details-icon" src="' +
      S.escapeHtml(app.icon) +
      '" alt="' +
      S.escapeHtml(displayName) +
      ' icon" />' +
      "<div>" +
      '<div class="app-card-badges">' +
      (app.featured ? '<span class="badge badge-featured">' + S.escapeHtml(S.t("featuredBadge")) + "</span>" : "") +
      (app.isSample ? '<span class="badge badge-sample">' + S.escapeHtml(S.t("sampleDemoBadge")) + "</span>" : "") +
      '<span class="badge badge-category">' +
      S.escapeHtml(S.translateCategory(app.category)) +
      "</span>" +
      '<span class="badge badge-version">v' +
      S.escapeHtml(app.version) +
      "</span>" +
      "</div>" +
      '<h1 class="details-title">' +
      S.escapeHtml(displayName) +
      "</h1>" +
      '<p style="margin:0;color:var(--text-secondary)">' +
      S.escapeHtml(displayShort) +
      "</p>" +
      "</div>" +
      "</div>" +
      '<div style="flex-shrink:0">' +
      (hasRealApk ? downloadActionHtml : "") +
      "</div>" +
      "</div>" +
      (!hasRealApk ? downloadActionHtml : "") +
      '<div class="details-meta-grid">' +
      '<div class="meta-item"><span class="meta-label">' + S.escapeHtml(S.t("metaVersion")) + '</span><span class="meta-value">' +
      S.escapeHtml(app.version) +
      "</span></div>" +
      '<div class="meta-item"><span class="meta-label">' + S.escapeHtml(S.t("metaSize")) + '</span><span class="meta-value">' +
      S.escapeHtml(app.fileSize) +
      "</span></div>" +
      '<div class="meta-item"><span class="meta-label">' + S.escapeHtml(S.t("metaMinAndroid")) + '</span><span class="meta-value">' +
      S.escapeHtml(app.minimumAndroid) +
      "</span></div>" +
      '<div class="meta-item"><span class="meta-label">' + S.escapeHtml(S.t("metaUpdated")) + '</span><span class="meta-value">' +
      S.escapeHtml(S.formatDate(app.updatedDate)) +
      "</span></div>" +
      '<div class="meta-item"><span class="meta-label">' + S.escapeHtml(S.t("metaReleased")) + '</span><span class="meta-value">' +
      S.escapeHtml(S.formatDate(app.releaseDate)) +
      "</span></div>" +
      '<div class="meta-item"><span class="meta-label">' + S.escapeHtml(S.t("metaPackage")) + '</span><span class="meta-value">' +
      S.escapeHtml(app.packageName) +
      "</span></div>" +
      "</div>" +
      "</section>" +
      '<div class="details-layout">' +
      '<div style="display:grid;gap:20px">' +
      '<section class="panel"><h2 class="panel-title">' + S.escapeHtml(S.t("screenshotsTitle")) + "</h2>" +
      screenshotsHtml +
      "</section>" +
      '<section class="panel"><h2 class="panel-title">' + S.escapeHtml(S.t("aboutAppTitle")) + '</h2><p style="margin:0;color:var(--text-secondary);white-space:pre-line">' +
      S.escapeHtml(displayDesc) +
      "</p></section>" +
      '<section class="panel"><h2 class="panel-title">' + S.escapeHtml(S.t("keyFeaturesTitle")) + "</h2>" +
      featuresHtml +
      "</section>" +
      "</div>" +
      '<aside style="display:grid;gap:20px">' +
      '<section class="panel"><h2 class="panel-title">' + S.escapeHtml(S.t("whatsNewTitle")) + "</h2>" +
      changelogHtml +
      "</section>" +
      '<section class="panel"><h2 class="panel-title">' + S.escapeHtml(S.t("checksumTitle")) + "</h2>" +
      checksumHtml +
      "</section>" +
      '<section class="panel"><h2 class="panel-title">' + S.escapeHtml(S.t("versionHistoryTitle")) + "</h2>" +
      historyHtml +
      "</section>" +
      '<section class="panel notice-box info">' +
      "<strong>" + S.escapeHtml(S.t("installNoticeTitle")) + "</strong><br />" +
      S.escapeHtml(S.t("installNoticeBody")) +
      "</section>" +
      "</aside>" +
      "</div>";

    var copyBtn = document.getElementById("copyShaBtn");
    if (copyBtn && app.sha256) {
      copyBtn.addEventListener("click", function () {
        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(app.sha256).then(function () {
            copyBtn.textContent = S.t("copiedBtn");
            setTimeout(function () { copyBtn.textContent = S.t("copyBtn"); }, 1800);
          });
        }
      });
    }

    setupLightbox();
  }

  function renderNotFound(message) {
    var root = document.getElementById("appDetailsRoot");
    if (!root) return;
    root.innerHTML =
      '<div class="state-box">' +
      "<h1>" + S.escapeHtml(S.t("appNotFoundTitle")) + "</h1>" +
      '<p class="section-desc">' +
      S.escapeHtml(message || S.t("appNotFoundDefault")) +
      "</p>" +
      '<a class="btn btn-primary" href="apps.html" style="margin-top:16px">' +
      S.escapeHtml(S.t("browseAllApps")) +
      "</a>" +
      "</div>";
  }

  document.addEventListener("DOMContentLoaded", function () {
    if (document.body.getAttribute("data-page") !== "app-details") return;
    var params = new URLSearchParams(window.location.search);
    var appId = (params.get("id") || "").trim();

    if (!appId) {
      lastErrorMsg = S.t("appNotFoundDefault");
      renderNotFound(lastErrorMsg);
      return;
    }

    S.fetchAppsData()
      .then(function (apps) {
        var found = apps.find(function (a) { return a.id === appId; });
        if (!found) {
          lastErrorMsg = S.t("appNotFoundDefault");
          renderNotFound(lastErrorMsg);
          return;
        }
        currentApp = found;
        renderAppDetails(found);
      })
      .catch(function (err) {
        lastErrorMsg = err && err.message ? err.message : S.t("unableToLoad");
        renderNotFound(lastErrorMsg);
      });
  });

  document.addEventListener("appdock:langchange", function () {
    if (document.body.getAttribute("data-page") !== "app-details") return;
    if (currentApp) {
      renderAppDetails(currentApp);
    } else if (lastErrorMsg !== null) {
      renderNotFound(S.t("appNotFoundDefault"));
    }
  });
})();
