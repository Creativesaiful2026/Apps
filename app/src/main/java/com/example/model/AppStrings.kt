package com.example.model

data class AppStrings(
  val studioSubtitle: String,
  val langToggleLabel: String,
  val tabPreview: String,
  val tabCatalog: String,
  val tabConfig: String,
  val tabDeploy: String,
  val chipHome: String,
  val chipAllApps: String,
  val chipSampleDetails: String,
  val chipAbout: String,
  val chipContact: String,
  val catalogHeaderTitle: String,
  val catalogHeaderDesc: String,
  val copyAppsJson: String,
  val copiedAppsJson: String,
  val resetLabel: String,
  val statPublished: String,
  val statDraft: String,
  val statFeatured: String,
  val emptyCatalogTitle: String,
  val emptyCatalogDesc: String,
  val addAppTitle: String,
  val editAppTitle: String,
  val saveLabel: String,
  val cancelLabel: String,
  val configHeaderTitle: String,
  val configHeaderDesc: String,
  val contactLinksHeader: String,
  val saveAndPreview: String,
  val copyConfigJs: String,
  val copiedConfigJs: String,
  val restoreDefaultConfig: String,
  val deployTitle: String,
  val deployStepsBody: String,
  val checklistTitle: String,
  val checklistItems: List<String>,
  val compatibilityTitle: String,
  val compatibilityBody: String,
) {
  companion object {
    val English =
      AppStrings(
        studioSubtitle = "Distribution Studio",
        langToggleLabel = "বাংলা",
        tabPreview = "Live Site",
        tabCatalog = "Apps JSON",
        tabConfig = "Site Config",
        tabDeploy = "Deploy",
        chipHome = "Home",
        chipAllApps = "All Apps",
        chipSampleDetails = "Sample Details",
        chipAbout = "About",
        chipContact = "Contact",
        catalogHeaderTitle = "Smartphone Catalog Manager",
        catalogHeaderDesc =
          "Add or update releases on your phone, test them in Live Site, and copy data/apps.json for GitHub.",
        copyAppsJson = "Copy apps.json",
        copiedAppsJson = "Copied data/apps.json to clipboard",
        resetLabel = "Reset",
        statPublished = "Published",
        statDraft = "Draft/Hidden",
        statFeatured = "Featured",
        emptyCatalogTitle = "No app entries in data/apps.json",
        emptyCatalogDesc = "Tap + to create your first Android application release entry.",
        addAppTitle = "Add App Entry",
        editAppTitle = "Edit App Entry",
        saveLabel = "Save",
        cancelLabel = "Cancel",
        configHeaderTitle = "Brand & Contact Config (js/config.js)",
        configHeaderDesc =
          "Customize English & Bengali brand text, hero copy, and contact links. Blank contact fields stay hidden.",
        contactLinksHeader = "Contact Links (leave blank to hide)",
        saveAndPreview = "Save & Preview",
        copyConfigJs = "Copy config.js",
        copiedConfigJs = "Copied js/config.js to clipboard",
        restoreDefaultConfig = "Restore Default config.js",
        deployTitle = "GitHub Pages & Releases Workflow",
        deployStepsBody =
          "1. Push the root static files & .github/workflows/deploy.yml to your GitHub main branch.\n" +
            "2. In Repository Settings → Pages, select 'GitHub Actions'.\n" +
            "3. Upload signed APKs to GitHub Releases (never commit large APKs to Git).\n" +
            "4. Paste the Release APK URL, file size, version, changelog, and SHA-256 into data/apps.json.",
        checklistTitle = "Launch Readiness Checklist",
        checklistItems =
          listOf(
            "Customize brand & contact links in js/config.js",
            "Push static files & deploy.yml to GitHub main branch",
            "Enable GitHub Pages → Source: GitHub Actions",
            "Upload signed release .apk to GitHub Releases with tag",
            "Paste release APK URL & SHA-256 checksum into apps.json",
            "Verify live GitHub Pages site in English & Bengali",
          ),
        compatibilityTitle = "Android Update Compatibility Rule",
        compatibilityBody =
          "To allow users to update an installed APK smoothly, keep the exact same packageName/applicationId, sign with the same keystore, and increment versionCode.",
      )

    val Bengali =
      AppStrings(
        studioSubtitle = "অ্যাপ ডিস্ট্রিবিউশন স্টুডিও",
        langToggleLabel = "EN",
        tabPreview = "লাইভ সাইট",
        tabCatalog = "অ্যাপস JSON",
        tabConfig = "সাইট কনফিগ",
        tabDeploy = "পাবলিশ গাইড",
        chipHome = "হোম",
        chipAllApps = "সব অ্যাপ",
        chipSampleDetails = "নমুনা বিস্তারিত",
        chipAbout = "পরিচিতি",
        chipContact = "যোগাযোগ",
        catalogHeaderTitle = "স্মার্টফোন ক্যাটালগ ম্যানেজার",
        catalogHeaderDesc =
          "ফোন থেকেই নতুন অ্যাপ রিলিজ যোগ বা আপডেট করুন, লাইভ সাইটে পরীক্ষা করুন এবং GitHub-এর জন্য data/apps.json কপি করুন।",
        copyAppsJson = "apps.json কপি",
        copiedAppsJson = "data/apps.json ক্লিপবোর্ডে কপি হয়েছে",
        resetLabel = "রিসেট",
        statPublished = "প্রকাশিত",
        statDraft = "খসড়া/লুকানো",
        statFeatured = "নির্বাচিত",
        emptyCatalogTitle = "data/apps.json-এ কোনো অ্যাপ নেই",
        emptyCatalogDesc = "নতুন অ্যান্ড্রয়েড অ্যাপ রিলিজ যোগ করতে + বাটনে চাপুন।",
        addAppTitle = "নতুন অ্যাপ যোগ করুন",
        editAppTitle = "অ্যাপের তথ্য সম্পাদনা",
        saveLabel = "সংরক্ষণ",
        cancelLabel = "বাতিল",
        configHeaderTitle = "ব্র্যান্ড ও যোগাযোগ কনফিগারেশন",
        configHeaderDesc =
          "বাংলা ও ইংরেজি সাইটের নাম, হিরো লেখা এবং যোগাযোগের লিংক পরিবর্তন করুন। খালি রাখা লিংকগুলো স্বয়ংক্রিয়ভাবে লুকানো থাকবে।",
        contactLinksHeader = "যোগাযোগ লিংক (না চাইলে খালি রাখুন)",
        saveAndPreview = "সেভ ও প্রিভিউ",
        copyConfigJs = "config.js কপি",
        copiedConfigJs = "js/config.js ক্লিপবোর্ডে কপি হয়েছে",
        restoreDefaultConfig = "ডিফল্ট config.js ফিরিয়ে আনুন",
        deployTitle = "GitHub Pages ও Releases গাইড",
        deployStepsBody =
          "১. রিপোজিটরির রুট ফাইল ও .github/workflows/deploy.yml আপনার GitHub main ব্রাঞ্চে পুশ করুন।\n" +
            "২. Repository Settings → Pages থেকে 'GitHub Actions' নির্বাচন করুন।\n" +
            "৩. স্বাক্ষরিত APK ফাইলগুলো GitHub Releases-এ আপলোড করুন (সরাসরি Git-এ বড় APK রাখবেন না)।\n" +
            "৪. Release APK লিংক, ফাইলের আকার, ভার্সন, চেঞ্জলগ ও SHA-256 তথ্য data/apps.json-এ যুক্ত করুন।",
        checklistTitle = "পাবলিশ প্রস্তুতি চেকলিস্ট",
        checklistItems =
          listOf(
            "js/config.js-এ ব্র্যান্ডের নাম ও যোগাযোগ লিংক সেট করুন",
            "স্ট্যাটিক ফাইল ও deploy.yml GitHub main ব্রাঞ্চে পুশ করুন",
            "GitHub Pages → Source হিসেবে GitHub Actions চালু করুন",
            "ভার্সন ট্যাগসহ GitHub Releases-এ স্বাক্ষরিত .apk আপলোড করুন",
            "apps.json-এ Release APK লিংক ও SHA-256 চেকসাম যুক্ত করুন",
            "ইংরেজি ও বাংলা উভয় ভাষায় লাইভ সাইট যাচাই করুন",
          ),
        compatibilityTitle = "অ্যান্ড্রয়েড আপডেট সামঞ্জস্য নীতি",
        compatibilityBody =
          "ব্যবহারকারীর ফোনে থাকা পুরনো অ্যাপের ওপর নতুন আপডেট ইনস্টল করতে একই packageName/applicationId, একই সাইনিং কীস্টোর এবং পূর্বের চেয়ে বড় versionCode ব্যবহার করুন।",
      )

    fun forLang(isBengali: Boolean): AppStrings = if (isBengali) Bengali else English
  }
}
