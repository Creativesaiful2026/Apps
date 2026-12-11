/**
 * Shared Site Utilities, Bilingual Branding Hydration, Navigation & Data Loader
 */
(function () {
  var cfg = window.SITE_CONFIG || {};

  function lang() {
    return window.SiteI18n ? window.SiteI18n.getLanguage() : "en";
  }

  function t(key) {
    return window.SiteI18n ? window.SiteI18n.t(key) : key;
  }

  function pickLang(obj, enKey, bnKey, fallback) {
    if (!obj) return fallback || "";
    if (lang() === "bn" && obj[bnKey]) return obj[bnKey];
    return obj[enKey] || fallback || "";
  }

  function escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function isValidExternalDownloadUrl(url) {
    if (!url || typeof url !== "string") return false;
    var trimmed = url.trim();
    if (!trimmed || trimmed === "GITHUB_RELEASE_APK_URL") return false;
    try {
      var parsed = new URL(trimmed);
      return parsed.protocol === "https:" || parsed.protocol === "http:";
    } catch (_) {
      return false;
    }
  }

  function sanitizeAssetPath(path, fallback) {
    if (!path || typeof path !== "string") return fallback || "";
    var trimmed = path.trim();
    if (!trimmed) return fallback || "";
    if (/^(javascript|data|vbscript):/i.test(trimmed)) return fallback || "";
    return trimmed;
  }

  function formatDate(dateStr) {
    if (!dateStr) return "N/A";
    var d = new Date(dateStr + "T00:00:00");
    if (isNaN(d.getTime())) return String(dateStr);
    try {
      var locale = lang() === "bn" ? "bn-BD" : undefined;
      return d.toLocaleDateString(locale, {
        year: "numeric",
        month: "short",
        day: "numeric"
      });
    } catch (_) {
      return String(dateStr);
    }
  }

  var CATEGORY_MAP_BN = {
    Productivity: "উৎপাদনশীলতা",
    Personalization: "পার্সোনালাইজেশন",
    Utilities: "ইউটিলিটিজ",
    Education: "শিক্ষা",
    Communication: "যোগাযোগ",
    Experimental: "পরীক্ষামূলক",
    Other: "অন্যান্য"
  };

  function translateCategory(name) {
    if (lang() !== "bn") return name;
    return CATEGORY_MAP_BN[name] || name;
  }

  function hydrateBranding() {
    var brandName = pickLang(cfg, "brandName", "brandNameBn", "AppDock");
    var siteName = pickLang(cfg, "siteName", "siteNameBn", brandName);
    var tagline = pickLang(cfg, "tagline", "taglineBn", "");
    var logoPath = sanitizeAssetPath(cfg.logoPath, "assets/logo/logo.png");
    var faviconPath = sanitizeAssetPath(cfg.faviconPath, logoPath);

    document.querySelectorAll("[data-brand-name]").forEach(function (el) {
      el.textContent = brandName;
    });
    document.querySelectorAll("[data-site-name]").forEach(function (el) {
      el.textContent = siteName;
    });
    document.querySelectorAll("[data-brand-tagline]").forEach(function (el) {
      el.textContent = tagline;
    });
    document.querySelectorAll("[data-brand-logo]").forEach(function (el) {
      el.src = logoPath;
      el.alt = brandName + " logo";
    });
    document.querySelectorAll("[data-footer-note]").forEach(function (el) {
      el.textContent = pickLang(cfg.footer, "licenseNote", "licenseNoteBn", "");
    });
    document.querySelectorAll("[data-copyright-year]").forEach(function (el) {
      el.textContent = String(new Date().getFullYear());
    });

    var favicon = document.querySelector('link[rel="icon"]');
    if (favicon && faviconPath) {
      favicon.setAttribute("href", faviconPath);
    }

    var pageTitleSuffix = siteName || brandName || "Android Apps";
    var pageKey = document.body.getAttribute("data-page");
    if (pageKey === "home") {
      document.title = pageTitleSuffix + " — " + tagline;
    } else if (pageKey === "apps") {
      document.title = t("navAllApps") + " — " + pageTitleSuffix;
    } else if (pageKey === "about") {
      document.title = t("navAbout") + " — " + pageTitleSuffix;
    } else if (pageKey === "contact") {
      document.title = t("navContact") + " — " + pageTitleSuffix;
    }
  }

  function setupNavigation() {
    var currentPage = document.body.getAttribute("data-page") || "";
    document.querySelectorAll("[data-nav-page]").forEach(function (link) {
      if (link.getAttribute("data-nav-page") === currentPage) {
        link.classList.add("active");
        link.setAttribute("aria-current", "page");
      }
    });

    var toggleBtn = document.getElementById("mobileMenuToggle");
    var mobileMenu = document.getElementById("mobileMenu");
    if (toggleBtn && mobileMenu) {
      toggleBtn.addEventListener("click", function () {
        var isOpen = mobileMenu.classList.toggle("open");
        toggleBtn.setAttribute("aria-expanded", String(isOpen));
      });
    }
  }

  function hydrateDeveloperAndContactSections() {
    var dev = cfg.developer || {};
    document.querySelectorAll("[data-dev-name]").forEach(function (el) {
      el.textContent = pickLang(dev, "name", "nameBn", "Independent Developer");
    });
    document.querySelectorAll("[data-dev-role]").forEach(function (el) {
      el.textContent = pickLang(dev, "role", "roleBn", "Creator");
    });
    document.querySelectorAll("[data-dev-intro]").forEach(function (el) {
      el.textContent = pickLang(dev, "intro", "introBn", "");
    });
    document.querySelectorAll("[data-dev-philosophy]").forEach(function (el) {
      el.textContent = pickLang(dev, "philosophy", "philosophyBn", "");
    });
    document.querySelectorAll("[data-dev-disclaimer]").forEach(function (el) {
      el.textContent = pickLang(dev, "disclaimer", "disclaimerBn", "");
    });

    var contactContainer = document.getElementById("contactLinksContainer");
    if (contactContainer) {
      var contact = cfg.contact || {};
      var channels = [
        {
          key: "email",
          label: t("channelEmail"),
          hint: t("channelEmailHint"),
          badge: "@",
          formatHref: function (v) { return v.indexOf("mailto:") === 0 ? v : "mailto:" + v; }
        },
        {
          key: "github",
          label: t("channelGithub"),
          hint: t("channelGithubHint"),
          badge: "GH",
          formatHref: function (v) { return v; }
        },
        {
          key: "whatsapp",
          label: t("channelWhatsapp"),
          hint: t("channelWhatsappHint"),
          badge: "WA",
          formatHref: function (v) { return v; }
        },
        {
          key: "messenger",
          label: t("channelMessenger"),
          hint: t("channelMessengerHint"),
          badge: "MS",
          formatHref: function (v) { return v; }
        },
        {
          key: "telegram",
          label: t("channelTelegram"),
          hint: t("channelTelegramHint"),
          badge: "TG",
          formatHref: function (v) { return v; }
        },
        {
          key: "website",
          label: t("channelWebsite"),
          hint: t("channelWebsiteHint"),
          badge: "WEB",
          formatHref: function (v) { return v; }
        }
      ];

      var configured = channels.filter(function (item) {
        var val = contact[item.key];
        return typeof val === "string" && val.trim().length > 0;
      });

      if (configured.length === 0) {
        contactContainer.innerHTML =
          '<div class="state-box">' +
          "<p><strong>" + escapeHtml(t("noContactTitle")) + "</strong></p>" +
          '<p class="section-desc">' + escapeHtml(t("noContactDesc")) + "</p>" +
          "</div>";
      } else {
        contactContainer.innerHTML =
          '<div class="contact-grid">' +
          configured
            .map(function (item) {
              var raw = contact[item.key].trim();
              var href = item.formatHref(raw);
              var isHttp = /^https?:\/\//i.test(href);
              var isMail = /^mailto:/i.test(href);
              if (!isHttp && !isMail) return "";
              var attrs = isHttp ? ' target="_blank" rel="noopener noreferrer"' : "";
              return (
                '<a class="contact-card" href="' +
                escapeHtml(href) +
                '"' +
                attrs +
                ">" +
                '<span class="contact-icon" aria-hidden="true">' +
                escapeHtml(item.badge) +
                "</span>" +
                "<div>" +
                '<div style="font-weight:700">' +
                escapeHtml(item.label) +
                "</div>" +
                '<div style="font-size:0.86rem;color:var(--text-secondary)">' +
                escapeHtml(item.hint) +
                "</div>" +
                "</div>" +
                "</a>"
              );
            })
            .join("") +
          "</div>";
      }
    }
  }

  function normalizeAppsPayload(raw) {
    if (!raw || !Array.isArray(raw.apps)) {
      throw new Error("Invalid apps.json format: missing 'apps' array.");
    }
    var seenIds = Object.create(null);
    var published = [];
    raw.apps.forEach(function (app) {
      if (!app || typeof app !== "object") return;
      var id = typeof app.id === "string" ? app.id.trim() : "";
      if (!id || seenIds[id]) return;
      seenIds[id] = true;

      var status = typeof app.status === "string" ? app.status.trim().toLowerCase() : "draft";
      if (status !== "published") return;

      published.push({
        id: id,
        name: app.name || "Untitled App",
        nameBn: app.nameBn || "",
        shortDescription: app.shortDescription || "No summary provided.",
        shortDescriptionBn: app.shortDescriptionBn || "",
        description: app.description || app.shortDescription || "No detailed description provided.",
        descriptionBn: app.descriptionBn || "",
        icon: sanitizeAssetPath(app.icon, "assets/icons/sample-app.png"),
        category: app.category || "Other",
        version: app.version || "1.0.0",
        packageName: app.packageName || "N/A",
        minimumAndroid: app.minimumAndroid || "N/A",
        fileSize: app.fileSize || "N/A",
        releaseDate: app.releaseDate || "",
        updatedDate: app.updatedDate || app.releaseDate || "",
        downloadUrl: typeof app.downloadUrl === "string" ? app.downloadUrl.trim() : "",
        sha256: typeof app.sha256 === "string" ? app.sha256.trim() : "",
        screenshots: Array.isArray(app.screenshots)
          ? app.screenshots.map(function (s) { return sanitizeAssetPath(s, ""); }).filter(Boolean)
          : [],
        features: Array.isArray(app.features) ? app.features.filter(Boolean) : [],
        featuresBn: Array.isArray(app.featuresBn) ? app.featuresBn.filter(Boolean) : [],
        changelog: Array.isArray(app.changelog) ? app.changelog.filter(Boolean) : [],
        changelogBn: Array.isArray(app.changelogBn) ? app.changelogBn.filter(Boolean) : [],
        versionHistory: Array.isArray(app.versionHistory) ? app.versionHistory : [],
        featured: Boolean(app.featured),
        isSample: Boolean(app.isSample),
        status: status
      });
    });
    return published;
  }

  function fetchAppsData() {
    return fetch("data/apps.json", { cache: "no-store" })
      .then(function (res) {
        if (!res.ok) throw new Error("Failed to load applications database (" + res.status + ").");
        return res.json();
      })
      .then(normalizeAppsPayload);
  }

  function fetchCategoriesData() {
    return fetch("data/categories.json", { cache: "no-store" })
      .then(function (res) {
        if (!res.ok) throw new Error("Failed to load categories (" + res.status + ").");
        return res.json();
      })
      .then(function (data) {
        return Array.isArray(data && data.categories) ? data.categories : [];
      })
      .catch(function () {
        return [];
      });
  }

  function createAppCardHtml(app) {
    var detailsHref = "app.html?id=" + encodeURIComponent(app.id);
    var displayName = pickLang(app, "name", "nameBn", app.name);
    var displayShort = pickLang(app, "shortDescription", "shortDescriptionBn", app.shortDescription);
    var featuredBadge = app.featured
      ? '<span class="badge badge-featured">' + escapeHtml(t("featuredBadge")) + "</span>"
      : "";
    var sampleBadge = app.isSample
      ? '<span class="badge badge-sample">' + escapeHtml(t("sampleBadge")) + "</span>"
      : "";

    return (
      '<article class="app-card">' +
      '<div class="app-card-top">' +
      '<img class="app-icon" src="' +
      escapeHtml(app.icon) +
      '" alt="' +
      escapeHtml(displayName) +
      ' icon" loading="lazy" />' +
      '<div class="app-card-meta">' +
      '<div class="app-card-badges">' +
      featuredBadge +
      sampleBadge +
      '<span class="badge badge-category">' +
      escapeHtml(translateCategory(app.category)) +
      "</span>" +
      '<span class="badge badge-version">v' +
      escapeHtml(app.version) +
      "</span>" +
      "</div>" +
      '<h3 class="app-card-title">' +
      escapeHtml(displayName) +
      "</h3>" +
      "</div>" +
      "</div>" +
      '<p class="app-card-desc">' +
      escapeHtml(displayShort) +
      "</p>" +
      '<div class="app-card-footer">' +
      '<span class="app-card-specs">' +
      escapeHtml(app.minimumAndroid) +
      " • " +
      escapeHtml(formatDate(app.updatedDate)) +
      "</span>" +
      '<a class="btn btn-primary btn-sm" href="' +
      escapeHtml(detailsHref) +
      '">' +
      escapeHtml(t("viewDetails")) +
      "</a>" +
      "</div>" +
      "</article>"
    );
  }

  function refreshAllShared() {
    hydrateBranding();
    hydrateDeveloperAndContactSections();
  }

  document.addEventListener("DOMContentLoaded", function () {
    refreshAllShared();
    setupNavigation();
  });

  document.addEventListener("appdock:langchange", refreshAllShared);

  window.SiteApp = {
    escapeHtml: escapeHtml,
    isValidExternalDownloadUrl: isValidExternalDownloadUrl,
    sanitizeAssetPath: sanitizeAssetPath,
    formatDate: formatDate,
    translateCategory: translateCategory,
    pickLang: pickLang,
    t: t,
    lang: lang,
    fetchAppsData: fetchAppsData,
    fetchCategoriesData: fetchCategoriesData,
    createAppCardHtml: createAppCardHtml
  };
})();
