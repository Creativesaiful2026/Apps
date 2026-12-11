/**
 * Bilingual i18n Engine (English & Bengali / বাংলা)
 * Persists language preference in localStorage and updates DOM without page reload.
 */
(function () {
  var STORAGE_KEY = "appdock_lang_preference";

  var DICT = {
    en: {
      navHome: "Home",
      navApps: "Apps",
      navAllApps: "All Applications",
      navAbout: "About",
      navContact: "Contact",
      skipToContent: "Skip to content",
      statPublished: "Published Apps",
      statCategories: "Categories",
      statLatestUpdate: "Latest Update",
      featuredTitle: "Featured Applications",
      featuredDesc: "Highlighted builds and flagship experimental tools.",
      viewAllApps: "View all apps →",
      recentTitle: "Recently Updated",
      recentDesc: "Newest releases and recent APK updates.",
      sortByUpdated: "Sort by updated →",
      categoriesTitle: "Browse by Category",
      categoriesDesc: "Explore builds organized by workflow and experiment type.",
      allAppsTitle: "All Applications",
      allAppsDesc: "Complete snapshot of published Android packages.",
      searchFilterCta: "Search & Filter Catalog",
      aboutPreviewTitle: "About the Platform",
      aboutPreviewCta: "Read Developer Notes",
      contactPreviewTitle: "Connect & Feedback",
      contactPreviewDesc:
        "Have feedback on an experimental build or want to report a bug? Reach out through configured developer channels.",
      contactPreviewCta: "Open Contact Page",
      searchPlaceholder: "Search by app name, description, or package...",
      sortUpdated: "Sort: Recently Updated",
      sortLatest: "Sort: Latest Released",
      sortName: "Sort: Name (A–Z)",
      loadingCatalog: "Loading application catalog...",
      allCategory: "All",
      showingPrefix: "Showing",
      ofText: "of",
      publishedLabel: "published",
      appSingular: "app",
      appsPlural: "apps",
      noMatchingApps: "No matching applications found.",
      noMatchingHint: 'Try clearing your search term or selecting "All" categories.',
      resetFilters: "Reset Filters",
      viewDetails: "View Details",
      featuredBadge: "Featured",
      sampleBadge: "Sample",
      sampleDemoBadge: "Sample Demonstration",
      noFeaturedApps: 'No featured applications marked yet. Set "featured": true in data/apps.json.',
      noPublishedApps: "No published applications available.",
      unableToLoad: "Unable to load applications right now.",
      breadcrumbDetails: "Details",
      downloadApk: "Download APK",
      apkPendingTitle: "APK Not Yet Uploaded:",
      apkPendingBody:
        "This entry does not have a live GitHub Release APK URL configured yet. Upload the signed .apk to GitHub Releases and set downloadUrl in data/apps.json.",
      metaVersion: "Version",
      metaSize: "APK Size",
      metaMinAndroid: "Min Android",
      metaUpdated: "Updated",
      metaReleased: "Released",
      metaPackage: "Package ID",
      screenshotsTitle: "Screenshots",
      noScreenshots: "No screenshots provided for this release.",
      aboutAppTitle: "About This App",
      keyFeaturesTitle: "Key Features",
      noFeatures: "No feature highlights listed.",
      whatsNewTitle: "What’s New",
      noChangelog: "No changelog notes for this version.",
      checksumTitle: "SHA-256 Checksum",
      checksumPending: "SHA-256 checksum will appear here once the signed APK is published.",
      copyBtn: "Copy",
      copiedBtn: "Copied!",
      versionHistoryTitle: "Version History",
      initialRelease: "Initial tracked release.",
      installNoticeTitle: "Installation & Update Notice:",
      installNoticeBody:
        "To install an APK outside Google Play, Android may prompt you to allow Install unknown apps for your browser. Updating an existing app requires matching package ID, signing certificate, and a newer version code.",
      appNotFoundTitle: "Application Not Found",
      appNotFoundDefault: "The requested application ID does not exist or is not published.",
      browseAllApps: "Browse All Applications",
      aboutPurposeTitle: "Purpose of This Platform",
      aboutPurposeBody:
        "This website serves as a personal, zero-cost distribution hub for experimental Android builds, utility tools, and open prototypes. APKs are hosted directly via GitHub Releases with transparent changelogs and SHA-256 verification.",
      aboutPhilosophyTitle: "Development Philosophy",
      aboutDisclaimerTitle: "Experimental Software Disclaimer",
      contactPageTitle: "Contact Developer",
      contactPageDesc:
        "Only configured public channels are shown below. Unconfigured channels remain hidden.",
      noContactTitle: "No public contact channels are configured yet.",
      noContactDesc:
        "Add your Email, GitHub, WhatsApp, or Messenger URL in js/config.js to display contact options here automatically.",
      channelEmail: "Email",
      channelEmailHint: "Send a direct message",
      channelGithub: "GitHub",
      channelGithubHint: "Source code & releases",
      channelWhatsapp: "WhatsApp",
      channelWhatsappHint: "Chat on WhatsApp",
      channelMessenger: "Messenger",
      channelMessengerHint: "Message via Messenger",
      channelTelegram: "Telegram",
      channelTelegramHint: "Direct Telegram channel",
      channelWebsite: "Website",
      channelWebsiteHint: "Developer homepage",
      langButtonLabel: "বাংলা",
      langAriaLabel: "Switch language to Bengali"
    },
    bn: {
      navHome: "হোম",
      navApps: "অ্যাপসমূহ",
      navAllApps: "সব অ্যাপ্লিকেশন",
      navAbout: "পরিচিতি",
      navContact: "যোগাযোগ",
      skipToContent: "মূল অংশে যান",
      statPublished: "প্রকাশিত অ্যাপ",
      statCategories: "ক্যাটাগরি",
      statLatestUpdate: "সর্বশেষ আপডেট",
      featuredTitle: "নির্বাচিত অ্যাপসমূহ",
      featuredDesc: "গুরুত্বপূর্ণ বিল্ড ও পরীক্ষামূলক ফ্ল্যাগশিপ টুলস।",
      viewAllApps: "সব অ্যাপ দেখুন →",
      recentTitle: "সাম্প্রতিক আপডেট",
      recentDesc: "নতুন রিলিজ এবং সাম্প্রতিক APK আপডেটসমূহ।",
      sortByUpdated: "আপডেট অনুযায়ী দেখুন →",
      categoriesTitle: "ক্যাটাগরি অনুযায়ী দেখুন",
      categoriesDesc: "কাজের ধরন ও ক্যাটাগরি অনুযায়ী অ্যাপ খুঁজুন।",
      allAppsTitle: "সব অ্যাপ্লিকেশন",
      allAppsDesc: "প্রকাশিত সব অ্যান্ড্রয়েড প্যাকেজের তালিকা।",
      searchFilterCta: "সার্চ ও ফিল্টার করুন",
      aboutPreviewTitle: "প্ল্যাটফর্ম পরিচিতি",
      aboutPreviewCta: "ডেভেলপার নোট পড়ুন",
      contactPreviewTitle: "যোগাযোগ ও মতামত",
      contactPreviewDesc:
        "কোনো পরীক্ষামূলক অ্যাপ নিয়ে মতামত বা বাগ রিপোর্ট জানাতে নির্ধারিত যোগাযোগ মাধ্যমে বার্তা পাঠান।",
      contactPreviewCta: "যোগাযোগ পেজ খুলুন",
      searchPlaceholder: "অ্যাপের নাম, বিবরণ বা প্যাকেজ আইডি দিয়ে খুঁজুন...",
      sortUpdated: "সাজান: সাম্প্রতিক আপডেট",
      sortLatest: "সাজান: নতুন রিলিজ",
      sortName: "সাজান: নাম অনুসারে",
      loadingCatalog: "অ্যাপ তালিকা লোড হচ্ছে...",
      allCategory: "সবগুলো",
      showingPrefix: "দেখানো হচ্ছে",
      ofText: "টি অ্যাপের মধ্যে",
      publishedLabel: "টি",
      appSingular: "অ্যাপ",
      appsPlural: "অ্যাপ",
      noMatchingApps: "কোনো অ্যাপ খুঁজে পাওয়া যায়নি।",
      noMatchingHint: 'অনুসন্ধান শব্দ মুছে ফেলুন অথবা "সবগুলো" ক্যাটাগরি নির্বাচন করুন।',
      resetFilters: "ফিল্টার রিসেট করুন",
      viewDetails: "বিস্তারিত দেখুন",
      featuredBadge: "নির্বাচিত",
      sampleBadge: "নমুনা",
      sampleDemoBadge: "নমুনা প্রদর্শনী",
      noFeaturedApps: "এখনও কোনো নির্বাচিত অ্যাপ নির্ধারণ করা হয়নি।",
      noPublishedApps: "এখনও কোনো প্রকাশিত অ্যাপ নেই।",
      unableToLoad: "এই মুহূর্তে অ্যাপের তথ্য লোড করা যাচ্ছে না।",
      breadcrumbDetails: "বিস্তারিত",
      downloadApk: "APK ডাউনলোড",
      apkPendingTitle: "APK এখনও আপলোড করা হয়নি:",
      apkPendingBody:
        "এই এন্ট্রিতে এখনও কোনো সক্রিয় GitHub Release APK লিংক যুক্ত করা হয়নি। GitHub Releases-এ স্বাক্ষরিত .apk আপলোড করে data/apps.json-এ downloadUrl দিন।",
      metaVersion: "ভার্সন",
      metaSize: "ফাইলের আকার",
      metaMinAndroid: "ন্যূনতম অ্যান্ড্রয়েড",
      metaUpdated: "আপডেট তারিখ",
      metaReleased: "প্রকাশের তারিখ",
      metaPackage: "প্যাকেজ আইডি",
      screenshotsTitle: "স্ক্রিনশট",
      noScreenshots: "এই রিলিজের জন্য কোনো স্ক্রিনশট যুক্ত করা হয়নি।",
      aboutAppTitle: "অ্যাপ সম্পর্কে",
      keyFeaturesTitle: "মূল বৈশিষ্ট্য",
      noFeatures: "কোনো বৈশিষ্ট্য তালিকাভুক্ত নেই।",
      whatsNewTitle: "নতুন কী আছে",
      noChangelog: "এই ভার্সনের জন্য কোনো পরিবর্তন নোট নেই।",
      checksumTitle: "SHA-256 চেকসাম",
      checksumPending: "স্বাক্ষরিত APK প্রকাশিত হলে এখানে SHA-256 চেকসাম দেখা যাবে।",
      copyBtn: "কপি",
      copiedBtn: "কপি হয়েছে!",
      versionHistoryTitle: "ভার্সন ইতিহাস",
      initialRelease: "প্রাথমিক রিলিজ।",
      installNoticeTitle: "ইনস্টলেশন ও আপডেট নির্দেশিকা:",
      installNoticeBody:
        "Google Play-এর বাইরে থেকে APK ইনস্টল করতে ব্রাউজারের জন্য 'Install unknown apps' অনুমতি প্রয়োজন হতে পারে। পূর্বের অ্যাপ আপডেট করতে একই প্যাকেজ আইডি, একই সাইনিং কী এবং উচ্চতর versionCode থাকা আবশ্যক।",
      appNotFoundTitle: "অ্যাপটি পাওয়া যায়নি",
      appNotFoundDefault: "অনুরোধকৃত অ্যাপ আইডিটি বিদ্যমান নয় অথবা প্রকাশিত হয়নি।",
      browseAllApps: "সব অ্যাপ দেখুন",
      aboutPurposeTitle: "প্ল্যাটফর্মের উদ্দেশ্য",
      aboutPurposeBody:
        "এই ওয়েবসাইটটি পরীক্ষামূলক অ্যান্ড্রয়েড বিল্ড, প্রয়োজনীয় ইউটিলিটি টুল এবং ব্যক্তিগত প্রোটোটাইপ বিনামূল্যে বিতরণের একটি কেন্দ্র। প্রতিটি APK স্বচ্ছ চেঞ্জলগ ও SHA-256 যাচাইসহ GitHub Releases থেকে সরবরাহ করা হয়।",
      aboutPhilosophyTitle: "উন্নয়ন দর্শন",
      aboutDisclaimerTitle: "পরীক্ষামূলক সফটওয়্যার সতর্কতা",
      contactPageTitle: "ডেভেলপারের সাথে যোগাযোগ",
      contactPageDesc:
        "শুধুমাত্র নির্ধারিত যোগাযোগ মাধ্যমগুলো নিচে দেখানো হয়েছে। বাকিগুলো স্বয়ংক্রিয়ভাবে লুকানো থাকে।",
      noContactTitle: "এখনও কোনো যোগাযোগ মাধ্যম সেট করা হয়নি।",
      noContactDesc:
        "যোগাযোগের অপশন দেখাতে js/config.js ফাইলে আপনার Email, GitHub, WhatsApp বা Messenger লিংক যুক্ত করুন।",
      channelEmail: "ইমেইল",
      channelEmailHint: "সরাসরি বার্তা পাঠান",
      channelGithub: "গিটহাব",
      channelGithubHint: "সোর্স কোড ও রিলিজ",
      channelWhatsapp: "হোয়াটসঅ্যাপ",
      channelWhatsappHint: "হোয়াটসঅ্যাপে চ্যাট করুন",
      channelMessenger: "মেসেঞ্জার",
      channelMessengerHint: "মেসেঞ্জারে বার্তা পাঠান",
      channelTelegram: "টেলিগ্রাম",
      channelTelegramHint: "সরাসরি টেলিগ্রাম চ্যানেল",
      channelWebsite: "ওয়েবসাইট",
      channelWebsiteHint: "ডেভেলপার হোমপেজ",
      langButtonLabel: "EN",
      langAriaLabel: "Switch language to English"
    }
  };

  function getLanguage() {
    try {
      var saved = localStorage.getItem(STORAGE_KEY);
      if (saved === "bn" || saved === "en") return saved;
    } catch (_) {
      // Ignore storage failures
    }
    return "en";
  }

  function setLanguage(lang) {
    var next = lang === "bn" ? "bn" : "en";
    try {
      localStorage.setItem(STORAGE_KEY, next);
    } catch (_) {
      // Ignore storage failures
    }
    applyLanguage(next);
    document.dispatchEvent(new CustomEvent("appdock:langchange", { detail: { lang: next } }));
  }

  function toggleLanguage() {
    setLanguage(getLanguage() === "bn" ? "en" : "bn");
  }

  function t(key) {
    var lang = getLanguage();
    return (DICT[lang] && DICT[lang][key]) || DICT.en[key] || key;
  }

  function applyLanguage(lang) {
    var current = lang || getLanguage();
    document.documentElement.setAttribute("lang", current);
    document.documentElement.setAttribute("data-lang", current);

    document.querySelectorAll("[data-i18n]").forEach(function (el) {
      var key = el.getAttribute("data-i18n");
      if (key) el.textContent = t(key);
    });

    document.querySelectorAll("[data-i18n-placeholder]").forEach(function (el) {
      var key = el.getAttribute("data-i18n-placeholder");
      if (key) el.setAttribute("placeholder", t(key));
    });

    document.querySelectorAll("[data-lang-toggle]").forEach(function (btn) {
      btn.textContent = t("langButtonLabel");
      btn.setAttribute("aria-label", t("langAriaLabel"));
      btn.setAttribute("title", t("langAriaLabel"));
    });
  }

  document.addEventListener("DOMContentLoaded", function () {
    applyLanguage(getLanguage());
    document.querySelectorAll("[data-lang-toggle]").forEach(function (btn) {
      btn.addEventListener("click", toggleLanguage);
    });
  });

  window.SiteI18n = {
    getLanguage: getLanguage,
    setLanguage: setLanguage,
    toggleLanguage: toggleLanguage,
    applyLanguage: applyLanguage,
    t: t
  };
})();
