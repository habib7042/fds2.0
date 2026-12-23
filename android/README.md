# FDS 2.0 — Native Android App (Kotlin + Jetpack Compose)

Friends Development Society (FDS 2.0) এর নেটিভ অ্যান্ড্রয়েড অ্যাপ, যা সরাসরি `design/modern-glossy-live` ব্রাঞ্চের API এবং গ্লসি এমারেল্ড/টিল ডিজাইন সিস্টেম অনুসরণ করে তৈরি।

- **Backend Base URL:** `https://newfds.vercel.app/`
- **Package ID:** `com.fds.society`
- **Tech Stack:** Kotlin 2.0.21, Jetpack Compose (Material 3), Navigation Compose, Retrofit 2, OkHttp 4 (`PersistentCookieJar`), Coil, Gson.
- **Min / Target / Compile SDK:** 24 / 35 / 35

## ফিচারসমূহ
- **সদস্য লগইন ও অ্যাডমিন লগইন:** মেম্বার `member_session` HttpOnly কুকি পারসিস্টেন্স ও অ্যাডমিন `Authorization: Bearer` টোকেন অটো-অ্যাটাচ।
- **সদস্য ড্যাশবোর্ড:** গ্লসি ডিজিটাল সদস্য কার্ড, মোট ব্যালেন্স বিবরণী (চাঁদা + ব্যক্তিগত/ফান্ড মুনাফা/চার্জ), বকেয়া হিসাব (সেপ্টেম্বর–ডিসেম্বর ২০২৫: ৳৫০০, ২০২৬+: ৳১০০০, ১০ তারিখের পরে হিসাব), চলতি বছরের জমা, চাঁদা জমার ইতিহাস।
- **লোন:** লোনের তালিকা ও নতুন লোনের আবেদন।
- **কমিউনিটি:** ছবি/টেক্সটসহ পোস্ট, লাইক, মন্তব্য এবং পোল ভোটিং।
- **প্রোফাইল:** ভেরিফায়েড স্ট্যাটাস ও সম্পূর্ণ প্রোফাইল/নমিনি সম্পাদনা (ছবি আপলোডসহ)।
- **অ্যাডমিন ড্যাশবোর্ড:**
  - বাংলাদেশ সময় (`Asia/Dhaka`) অনুযায়ী চলতি মাসের জমা, পরিশোধিত ও বকেয়া সদস্যের পরিসংখ্যান।
  - সদস্য তালিকা, সার্চ, নতুন সদস্য যোগ, মাসিক চাঁদা জমা (SMS নোটিফিকেশনসহ) এবং ট্যাপ-যোগ্য পেমেন্ট ম্যাট্রিক্স।
  - অর্থ ব্যবস্থাপনা: মুনাফা/চার্জ সমন্বয় (দশমিক সমর্থিত + Bearer auth হেডার), লোন অনুমোদন/প্রত্যাখ্যান/পরিশোধ, বিনিয়োগ যোগ ও `RETURNED` আপডেট।
  - পোল তৈরি ও চালু/বন্ধ করা।
- **নীতিমালা ও থিম:** সম্পূর্ণ বাংলা নীতিমালা (সেশন না কেটে ব্যাক নেভিগেশনসহ) এবং লাইট/ডার্ক গ্লসি থিম টগল।

## বিল্ড করার নিয়ম
Android Studio-তে `android/` ফোল্ডারটি ওপেন করুন, অথবা CLI থেকে:

```bash
cd android
ANDROID_HOME=/path/to/android-sdk gradle assembleDebug
```

Release APK (টেস্ট সাইনিংসহ):
```bash
ANDROID_HOME=/path/to/android-sdk gradle assembleRelease
```
*(Play Store বা প্রোডাকশন রিলিজের আগে `app/build.gradle.kts`-এ আপনার নিজস্ব release keystore যুক্ত করুন।)*
