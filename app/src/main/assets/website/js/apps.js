/**
 * Home Page & All Applications Catalog Renderer (Bilingual EN + BN)
 */
(function () {
  var S = window.SiteApp;
  var cfg = window.SITE_CONFIG || {};
  var cachedApps = [];
  var cachedCategories = [];

  function hydrateHero() {
    var hero = cfg.hero || {};
    var eyebrowEl = document.getElementById("heroEyebrow");
    var headingEl = document.getElementById("heroHeading");
    var descEl = document.getElementById("heroDescription");
    var primaryBtn = document.getElementById("heroPrimaryCta");
    var secondaryBtn = document.getElementById("heroSecondaryCta");
    var previewImg = document.getElementById("heroPreviewImage");

    if (eyebrowEl) eyebrowEl.textContent = S.pickLang(hero, "eyebrow", "eyebrowBn", "");
    if (headingEl) headingEl.textContent = S.pickLang(hero, "heading", "headingBn", "");
    if (descEl) descEl.textContent = S.pickLang(hero, "description", "descriptionBn", "");
    if (primaryBtn) primaryBtn.textContent = S.pickLang(hero, "primaryCtaLabel", "primaryCtaLabelBn", S.t("navAllApps"));
    if (secondaryBtn) secondaryBtn.textContent = S.pickLang(hero, "secondaryCtaLabel", "secondaryCtaLabelBn", S.t("navAbout"));
    if (previewImg && cfg.socialPreviewImage) {
      previewImg.src = S.sanitizeAssetPath(cfg.socialPreviewImage, "assets/images/social-preview.jpg");
    }
  }

  function renderHome(apps, categories) {
    hydrateHero();

    var statTotal = document.getElementById("statTotalApps");
    var statCategories = document.getElementById("statTotalCategories");
    var statUpdated = document.getElementById("statLastUpdated");

    if (statTotal) statTotal.textContent = String(apps.length);
    if (statCategories) {
      var activeCats = new Set(apps.map(function (a) { return a.category; }));
      statCategories.textContent = String(categories.length || activeCats.size);
    }
    if (statUpdated) {
      var sortedByUpdated = apps.slice().sort(function (a, b) {
        return window.AppSearch.parseDateValue(b.updatedDate) - window.AppSearch.parseDateValue(a.updatedDate);
      });
      statUpdated.textContent = sortedByUpdated[0] ? S.formatDate(sortedByUpdated[0].updatedDate) : "—";
    }

    var featuredContainer = document.getElementById("featuredAppsGrid");
    if (featuredContainer) {
      var featured = apps.filter(function (a) { return a.featured; });
      if (featured.length === 0) {
        featuredContainer.innerHTML =
          '<div class="state-box"><p>' + S.escapeHtml(S.t("noFeaturedApps")) + "</p></div>";
      } else {
        featuredContainer.innerHTML = featured.map(S.createAppCardHtml).join("");
      }
    }

    var recentContainer = document.getElementById("recentAppsGrid");
    if (recentContainer) {
      var recent = window.AppSearch
        .filterAndSortApps(apps, { sortBy: "updated" })
        .slice(0, 6);
      if (recent.length === 0) {
        recentContainer.innerHTML = '<div class="state-box"><p>' + S.escapeHtml(S.t("noPublishedApps")) + "</p></div>";
      } else {
        recentContainer.innerHTML = recent.map(S.createAppCardHtml).join("");
      }
    }

    var allPreviewContainer = document.getElementById("homeAllAppsGrid");
    if (allPreviewContainer) {
      if (apps.length === 0) {
        allPreviewContainer.innerHTML = '<div class="state-box"><p>' + S.escapeHtml(S.t("noPublishedApps")) + "</p></div>";
      } else {
        allPreviewContainer.innerHTML = apps.slice(0, 6).map(S.createAppCardHtml).join("");
      }
    }

    var catContainer = document.getElementById("homeCategoriesGrid");
    if (catContainer) {
      var counts = Object.create(null);
      apps.forEach(function (app) {
        counts[app.category] = (counts[app.category] || 0) + 1;
      });
      var list = categories.length > 0
        ? categories
        : Object.keys(counts).map(function (c) { return { id: c, name: c, icon: "📦", description: "" }; });

      catContainer.innerHTML = list
        .map(function (cat) {
          var count = counts[cat.id] || counts[cat.name] || 0;
          var catTitle = S.pickLang(cat, "name", "nameBn", cat.name);
          var catDesc = S.pickLang(cat, "description", "descriptionBn", cat.description || "");
          return (
            '<a class="category-card" href="apps.html?category=' +
            encodeURIComponent(cat.name) +
            '">' +
            '<div class="category-card-top">' +
            '<span class="category-icon" aria-hidden="true">' +
            S.escapeHtml(cat.icon || "📦") +
            "</span>" +
            '<span class="category-count">' +
            count +
            "</span>" +
            "</div>" +
            '<div class="category-name">' +
            S.escapeHtml(catTitle) +
            "</div>" +
            (catDesc ? '<div class="category-desc">' + S.escapeHtml(catDesc) + "</div>" : "") +
            "</a>"
          );
        })
        .join("");
    }
  }

  function renderCatalog(apps, categories) {
    var grid = document.getElementById("catalogAppsGrid");
    var searchInput = document.getElementById("catalogSearchInput");
    var sortSelect = document.getElementById("catalogSortSelect");
    var chipsWrap = document.getElementById("categoryFilterChips");
    var resultCountEl = document.getElementById("catalogResultCount");

    if (!grid) return;

    var params = new URLSearchParams(window.location.search);
    var state = {
      query: (searchInput && searchInput.value) || params.get("q") || "",
      category: params.get("category") || "All",
      sortBy: (sortSelect && sortSelect.value) || params.get("sort") || "updated"
    };

    if (searchInput && !searchInput.value) searchInput.value = state.query;
    if (sortSelect) sortSelect.value = state.sortBy;

    var categoryItems = [{ id: "All", label: S.t("allCategory") }];
    categories.forEach(function (c) {
      if (c && c.name && !categoryItems.some(function (x) { return x.id === c.name; })) {
        categoryItems.push({
          id: c.name,
          label: S.pickLang(c, "name", "nameBn", c.name)
        });
      }
    });
    apps.forEach(function (a) {
      if (a.category && !categoryItems.some(function (x) { return x.id === a.category; })) {
        categoryItems.push({ id: a.category, label: S.translateCategory(a.category) });
      }
    });

    function syncChips() {
      if (!chipsWrap) return;
      chipsWrap.innerHTML = categoryItems
        .map(function (cat) {
          var active = state.category.toLowerCase() === cat.id.toLowerCase();
          return (
            '<button type="button" class="chip' +
            (active ? " active" : "") +
            '" data-category="' +
            S.escapeHtml(cat.id) +
            '" aria-pressed="' +
            String(active) +
            '">' +
            S.escapeHtml(cat.label) +
            "</button>"
          );
        })
        .join("");

      chipsWrap.querySelectorAll("[data-category]").forEach(function (btn) {
        btn.addEventListener("click", function () {
          state.category = btn.getAttribute("data-category") || "All";
          syncChips();
          updateResults();
        });
      });
    }

    function updateResults() {
      var list = window.AppSearch.filterAndSortApps(apps, state);
      if (resultCountEl) {
        if (S.lang() === "bn") {
          resultCountEl.textContent =
            S.t("showingPrefix") + " " + apps.length + " " + S.t("ofText") + " " + list.length + S.t("publishedLabel");
        } else {
          resultCountEl.textContent =
            S.t("showingPrefix") +
            " " +
            list.length +
            " " +
            S.t("ofText") +
            " " +
            apps.length +
            " " +
            S.t("publishedLabel") +
            " " +
            (apps.length === 1 ? S.t("appSingular") : S.t("appsPlural"));
        }
      }
      if (list.length === 0) {
        grid.innerHTML =
          '<div class="state-box" style="grid-column:1/-1">' +
          "<p><strong>" + S.escapeHtml(S.t("noMatchingApps")) + "</strong></p>" +
          '<p class="section-desc">' + S.escapeHtml(S.t("noMatchingHint")) + "</p>" +
          '<button type="button" id="resetFiltersBtn" class="btn btn-secondary btn-sm" style="margin-top:12px">' +
          S.escapeHtml(S.t("resetFilters")) +
          "</button>" +
          "</div>";
        var resetBtn = document.getElementById("resetFiltersBtn");
        if (resetBtn) {
          resetBtn.addEventListener("click", function () {
            state.query = "";
            state.category = "All";
            state.sortBy = "updated";
            if (searchInput) searchInput.value = "";
            if (sortSelect) sortSelect.value = "updated";
            syncChips();
            updateResults();
          });
        }
      } else {
        grid.innerHTML = list.map(S.createAppCardHtml).join("");
      }
    }

    if (searchInput && !searchInput.dataset.bound) {
      searchInput.dataset.bound = "true";
      searchInput.addEventListener("input", function (e) {
        state.query = e.target.value || "";
        updateResults();
      });
    }

    if (sortSelect && !sortSelect.dataset.bound) {
      sortSelect.dataset.bound = "true";
      sortSelect.addEventListener("change", function (e) {
        state.sortBy = e.target.value || "updated";
        updateResults();
      });
    }

    syncChips();
    updateResults();
  }

  function renderLoadError(error) {
    var msg =
      '<div class="state-box" style="grid-column:1/-1">' +
      "<p><strong>" + S.escapeHtml(S.t("unableToLoad")) + "</strong></p>" +
      '<p class="section-desc">' +
      S.escapeHtml(error && error.message ? error.message : "") +
      "</p>" +
      "</div>";
    ["featuredAppsGrid", "recentAppsGrid", "homeAllAppsGrid", "catalogAppsGrid"].forEach(function (id) {
      var el = document.getElementById(id);
      if (el) el.innerHTML = msg;
    });
  }

  function renderCurrentPage() {
    var page = document.body.getAttribute("data-page");
    if (page === "home") {
      renderHome(cachedApps, cachedCategories);
    } else if (page === "apps") {
      renderCatalog(cachedApps, cachedCategories);
    }
  }

  document.addEventListener("DOMContentLoaded", function () {
    var page = document.body.getAttribute("data-page");
    if (page !== "home" && page !== "apps") return;

    if (page === "home") hydrateHero();

    Promise.all([S.fetchAppsData(), S.fetchCategoriesData()])
      .then(function (results) {
        cachedApps = results[0];
        cachedCategories = results[1];
        renderCurrentPage();
      })
      .catch(renderLoadError);
  });

  document.addEventListener("appdock:langchange", function () {
    if (cachedApps.length > 0 || cachedCategories.length > 0) {
      renderCurrentPage();
    } else if (document.body.getAttribute("data-page") === "home") {
      hydrateHero();
    }
  });
})();
