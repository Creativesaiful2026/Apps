package com.example.model

enum class MainTab {
  Preview,
  Catalog,
  Config,
  Deploy,
}

data class VersionHistoryItem(
  val version: String,
  val date: String,
  val notes: String,
)

data class AppCatalogEntry(
  val id: String,
  val name: String,
  val nameBn: String = "",
  val shortDescription: String,
  val shortDescriptionBn: String = "",
  val description: String,
  val descriptionBn: String = "",
  val icon: String = "assets/icons/sample-app.png",
  val category: String = "Utilities",
  val version: String = "1.0.0",
  val packageName: String = "",
  val minimumAndroid: String = "Android 10 (API 29)",
  val fileSize: String = "",
  val releaseDate: String = "2026-12-11",
  val updatedDate: String = "2026-12-11",
  val downloadUrl: String = "GITHUB_RELEASE_APK_URL",
  val sha256: String = "",
  val screenshots: List<String> = emptyList(),
  val features: List<String> = emptyList(),
  val featuresBn: List<String> = emptyList(),
  val changelog: List<String> = emptyList(),
  val changelogBn: List<String> = emptyList(),
  val versionHistory: List<VersionHistoryItem> = emptyList(),
  val featured: Boolean = false,
  val isSample: Boolean = false,
  val status: String = "published",
)

data class SiteBrandConfig(
  val siteName: String = "AppDock Lab",
  val siteNameBn: String = "অ্যাপডক ল্যাব",
  val brandName: String = "AppDock",
  val brandNameBn: String = "অ্যাপডক",
  val tagline: String = "Personal Experimental Android Apps & Utilities",
  val taglineBn: String = "ব্যক্তিগত পরীক্ষামূলক অ্যান্ড্রয়েড অ্যাপ ও টুলস",
  val heroEyebrow: String = "Direct APK Distribution • Open Releases",
  val heroEyebrowBn: String = "সরাসরি APK বিতরণ • ওপেন রিলিজ",
  val heroHeading: String = "Discover Apps. Explore Possibilities.",
  val heroHeadingBn: String = "অ্যাপ আবিষ্কার করুন। সম্ভাবনা জানুন।",
  val heroDescription: String =
    "Explore a curated collection of experimental Android applications, creative tools, and useful open utility projects—distributed directly via GitHub Releases.",
  val heroDescriptionBn: String =
    "পরীক্ষামূলক অ্যান্ড্রয়েড অ্যাপ্লিকেশন, সৃজনশীল টুলস এবং প্রয়োজনীয় ওপেন ইউটিলিটি প্রজেক্টসমূহ ঘুরে দেখুন—GitHub Releases থেকে সরাসরি ডাউনলোডের সুবিধাসহ।",
  val developerName: String = "Independent Android Developer",
  val developerNameBn: String = "স্বাধীন অ্যান্ড্রয়েড ডেভেলপার",
  val developerRole: String = "Creator & Maintainer",
  val developerRoleBn: String = "নির্মাতা ও রক্ষণাবেক্ষণকারী",
  val developerIntro: String =
    "I build lightweight, privacy-respecting, and experimental Android utilities designed to solve everyday mobile workflows without bloat, ads, or subscriptions.",
  val developerIntroBn: String =
    "আমি বিজ্ঞাপন ও সাবস্ক্রিপশনমুক্ত, হালকা এবং গোপনীয়তা-বান্ধব পরীক্ষামূলক অ্যান্ড্রয়েড অ্যাপ তৈরি করি, যা দৈনন্দিন মোবাইল কাজকে সহজ করে।",
  val developerPhilosophy: String =
    "Every app published here is crafted with clean Kotlin architecture, minimal permissions, transparent SHA-256 verification, and straightforward GitHub Releases distribution.",
  val developerPhilosophyBn: String =
    "এখানে প্রকাশিত প্রতিটি অ্যাপ পরিচ্ছন্ন Kotlin আর্কিটেকচার, ন্যূনতম পারমিশন, স্বচ্ছ SHA-256 যাচাইকরণ এবং সহজ GitHub Releases ব্যবস্থাপনায় তৈরি।",
  val developerDisclaimer: String =
    "Experimental Software Notice: Applications listed on this platform are independent personal projects provided free of charge as-is. Always verify the SHA-256 checksum and review requested Android permissions before sideloading any APK.",
  val developerDisclaimerBn: String =
    "পরীক্ষামূলক সফটওয়্যার সতর্কতা: এই প্ল্যাটফর্মে তালিকাভুক্ত অ্যাপগুলো স্বাধীন ব্যক্তিগত প্রজেক্ট এবং সম্পূর্ণ বিনামূল্যে সরবরাহ করা হয়। যেকোনো APK ইনস্টল করার আগে সর্বদা SHA-256 চেকসাম এবং অ্যাপের অনুমতির তালিকা যাচাই করুন।",
  val email: String = "",
  val github: String = "",
  val whatsapp: String = "",
  val messenger: String = "",
  val telegram: String = "",
  val website: String = "",
)
