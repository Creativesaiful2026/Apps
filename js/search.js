/**
 * Client-Side Search, Category Filtering, and Sorting Engine (EN + BN)
 */
(function () {
  function parseDateValue(dateStr) {
    if (!dateStr) return 0;
    var t = Date.parse(dateStr);
    return isNaN(t) ? 0 : t;
  }

  function filterAndSortApps(apps, options) {
    var query = (options.query || "").trim().toLowerCase();
    var category = (options.category || "All").trim();
    var sortBy = options.sortBy || "updated";

    var filtered = apps.filter(function (app) {
      var matchesCategory =
        category === "All" ||
        app.category.toLowerCase() === category.toLowerCase();

      if (!matchesCategory) return false;
      if (!query) return true;

      var haystack = [
        app.name,
        app.nameBn,
        app.shortDescription,
        app.shortDescriptionBn,
        app.description,
        app.descriptionBn,
        app.category,
        app.packageName
      ]
        .join(" ")
        .toLowerCase();

      return haystack.indexOf(query) !== -1;
    });

    filtered.sort(function (a, b) {
      if (sortBy === "latest") {
        return parseDateValue(b.releaseDate) - parseDateValue(a.releaseDate);
      }
      if (sortBy === "name") {
        return a.name.localeCompare(b.name);
      }
      return parseDateValue(b.updatedDate) - parseDateValue(a.updatedDate);
    });

    return filtered;
  }

  window.AppSearch = {
    filterAndSortApps: filterAndSortApps,
    parseDateValue: parseDateValue
  };
})();
