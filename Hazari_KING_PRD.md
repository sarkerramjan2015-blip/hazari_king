# Product Requirement Document: Hazari KING

## ১. Executive Summary
**Hazari KING** হলো একটি 2D মাল্টিপ্লেয়ার কার্ড গেম, যা বিশেষভাবে বাংলাদেশ এবং বাংলা ভাষাভাষী কার্ড গেম প্লেয়ারদের জন্য তৈরি করা হচ্ছে। গেমটির মূল লক্ষ্য হলো এমন একটি premium, fast, এবং low-end-phone-friendly অভিজ্ঞতা প্রদান করা, যা দেখতে আধুনিক, খেলতে সহজ এবং বন্ধুদের সাথে viral sharing-friendly হয়। Unity 2022.3 LTS ইঞ্জিন এবং Firebase ব্যাকএন্ড ব্যবহার করে তৈরি এই গেমটি Android প্ল্যাটফর্মের জন্য অপ্টিমাইজড হবে। এতে ইন্টারনেট ছাড়া Bot Arena থেকে শুরু করে, Online Grand Tournament, Private Friends Table, এবং Bluetooth Table এর মত কোর মোডসমূহ থাকবে, যা সব ধরণের ব্যবহারকারীর জন্য একটি স্বয়ংসম্পূর্ণ প্যাকেজ হিসেবে কাজ করবে।

## ২. Product Vision
Hazari KING হবে এমন একটি মোবাইল কার্ড গেম যেখানে নতুন প্লেয়ার সহজে শিখতে পারবে এবং অভিজ্ঞ প্লেয়ার প্রতিযোগিতার মজা পাবে।
**মূল অনুভূতি (Core Feel):** Premium, clean, royal, fast, smooth, competitive, social, Bangladesh-first, beginner-friendly. 
**বাতিলযোগ্য দিক:** সস্তা ডিজাইন, অতিরিক্ত রঙচঙে এনিমেশন, অগোছালো UI বা confusing UX কোনোভাবেই থাকবে না। ডিজাইন হবে ২০২৬ সালের আধুনিক স্ট্যান্ডার্ড অনুযায়ী পরিশীলিত।

## ৩. Target Users
1. **নতুন খেলোয়াড় (Beginners):** যারা হাজারি খেলা শিখতে চায় (এদের জন্য Auto Arrange, Hint, এবং Easy Bot থাকবে)।
2. **ক্যাজুয়াল গেমার:** যারা অফলাইনে বা বাসে/ট্রেনে যাওয়ার সময় AI বা ব্লুটুথ দিয়ে খেলতে পছন্দ করে।
3. **প্রতিযোগিতামূলক খেলোয়াড় (Competitive/Pro):** যারা অনলাইনে অপরিচিত খেলোয়াড়দের সাথে খেলে MMR র‍্যাঙ্ক বাড়াতে এবং লিডারবোর্ডে থাকতে চায়।
4. **সামাজিক গেমার (Social Players):** যারা বন্ধুদের সাথে প্রাইভেট রুমে বা ব্লুটুথের মাধ্যমে একসাথে মজা করতে পছন্দ করে।

---

## ৪. Core Features
- **Bot Arena:** ইন্টারনেটবিহীন Easy, Medium, Hard level এর AI Bot-এর বিপক্ষে খেলা।
- **Grand Tournament (Online):** ৪ জন রিয়েল-প্লেয়ারের সাথে MMR-ভিত্তিক গ্লোবাল ম্যাচমেকিং।
- **Friends Table (Private Room):** সোশ্যাল মিডিয়ায় ইনভাইট লিংকের মাধ্যমে হোস্ট-ভিত্তিক প্রাইভেট রুম।
- **Bluetooth Table:** পিয়ার-টু-পিয়ার কানেক্টিভিটি ব্যবহার করে কাছাকাছি বন্ধুদের সাথে ইন্টারনেট ছাড়াই মাল্টিপ্লেয়ার।
- **Dynamic AI & MMR:** ইউজার লেভেল অনুযায়ী অ্যাডাপ্টিভ বটস এবং ফেয়ার ম্যাচমেকিং।
- **Social Connect:** Quick chat, emoji reactions, এবং local Bangla voice dialogue।

---

## ৫. Game Rules
হাজারি কিং-এ ১৩টি তাস ৪ জন প্লেয়ারের মধ্যে বিতরণ করা হয়। প্লেয়ারদের ১৩টি তাসকে ৩, ৩, ৩, এবং ৪ কার্ডের ৪টি হাত (Set)-এ বিভক্ত করতে হবে।
**Card Combination Priority:**
1. Troy / Three of a Kind
2. Color Run / Pure Sequence
3. Run / Sequence
4. Color / Flush
5. Pair
6. Indi / High Card

**Tie-Breaker Logic:**
1. সর্বপ্রথম কম্বিনেশন টাইপ তুলনা করা হবে।
2. যদি একই টাইপ হয়, তাহলে কার্ড ভ্যালু (Highest card numeric value) চেক করা হবে।
3. যদি কার্ড ভ্যালুও সমান হয়, তখন Suit Rank তুলনা করা হবে। 
   *Suit Ranking:* Spade > Heart > Diamond > Club.

**Scoring & Validation:**
প্রতিটি রাউন্ড শেষে ৪ জন প্লেয়ারের মোট পয়েন্টের যোগফল সর্বদা ৩৬০ হতে হবে। এটি ক্লায়েন্ট ও সার্ভারে ভ্যালিডেট করা হবে। ৩৬০ না হলে round reset করা হবে।
**Match Win Condition:** যে প্লেয়ার সবার আগে ১০০০ পয়েন্ট ক্রস করবে, সে বিজয়ী। একই রাউন্ডে একাধিক প্লেয়ার ক্রস করলে যার পয়েন্ট সর্বাধিক সে বিজয়ী।

---

## ৬. Game State Machine
Game loop একটি Finite State Machine (FSM) ব্যবহার করে হ্যান্ডেল করা হবে:
- `STATE_INITIALIZE`: ডেটাবেস ভ্যালিডেশন, প্লেয়ার সিট অ্যাসাইনমেন্ট এবং ডেক তৈরি।
- `STATE_DEALING`: ১৩টি করে কার্ড ডিল করার এনিমেশন।
- `STATE_SORTING`: ২০ সেকেন্ডের কাউন্টডাউন। প্লেয়াররা তাস সাজাবে, শেষ মুহূর্তে auto-arrange হবে।
- `STATE_LOCKED`: সব প্লেয়ারের সেট সার্ভারে (বা অফলাইনে) লকড হবে।
- `STATE_SHOWDOWN`: প্রতিটি সেট ক্রমানুসারে রিভিল এবং কম্বিনেশন ও ভ্যালু কম্পেয়ার করা হবে।
- `STATE_SCORE_CALCULATION`: কে কত পয়েন্ট পেল তা গণনা এবং আপডেট।
- `STATE_ROUND_END`: রাউন্ডের ফলাফল স্কোরবোর্ডে দেখানো, নেক্সট রাউন্ডের প্রস্তুতি।
- `STATE_MATCH_OVER`: ১০০০ পয়েন্ট অতিক্রম করলে ট্রফি এনিমেশন, এক্সপি, কয়েন এবং MMR বিতরণ।

---

## ৭. AI Bot Logic
- **Easy Bot:** রেন্ডমলি বা দ্রুতतम প্রাপ্ত প্রথম valid set তৈরি করবে। কার্ডগুলোর maximum optimization এর চিন্তা করবে না। নতুনদের কনফিডেন্স বিল্ডআপে সাহায্য করবে।
- **Medium Bot:** Troy, Color Run বা Run কে প্রায়োরিটি দিয়ে সেট বানাবে, কিন্তু একদম এডভান্সড প্রেডিকশন বা স্যাক্রিফাইস স্ট্র্যাটেজি ব্যবহার করবে না। 
- **Hard Bot:** একটি ম্যাথমেটিক্যাল Probability Matrix ব্যবহার করবে। সব পসিবল গ্রুপিং ক্যালকুলেট করে সর্বোচ্চ cumulative strength বের করবে। এরা হাই-ভ্যালু কার্ড রিজার্ভ করতে পারে এবং দরকার হলে দুর্বল সেট স্যাক্রিফাইস করে শেষ সেটে পয়েন্ট সিকিউর করার স্ট্র্যাটেজি বুঝবে।

---

## ৮. Multiplayer Logic
- Photon Engine (বা Firebase Realtime Database) ব্যবহার করে State synchronization হবে। 
- **Matchmaking:** `User_MMR ± 150` রেঞ্জের প্লেয়ার সার্চ করবে। ৩০ সেকেন্ডে না পেলে রেঞ্জ ৫০ করে বৃদ্ধি পাবে। 
- **Latency Handling:** Client-side prediction রিকোয়ার্ড না, তবে network weak হলে "Waiting for player..." UI দেখাবে।

---

## ৯. Bluetooth Logic
- Unity এর Bluetooth Low Energy (BLE) / P2P Local Network API ব্যবহার হবে।
- একজন 'Host' হিসেবে কাজ করবে এবং বাকিরা 'Client' হিসেবে কানেক্ট করবে।
- ৪ জন না হলে Host চাইলে "Fill with Bot" অপশন দিয়ে বাকি সিটগুলো AI দিয়ে পূরণ করতে পারবে।
- Connection drop হলে ২০ সেকেন্ড ওয়েট করবে, এরপর Bot রিপ্লেস করবে।

---

## ১০. MMR & Ranking
ম্যাচ জয়ের উপর ভিত্তি করে Elo system স্টাইলে MMR (Matchmaking Rating) আপডেট হবে। 
**Rank Tiers:**
- `Novice`: ০–৫০০ MMR
- `Card Shark`: ৫০১–১২০০ MMR
- `Master`: ১২০১–২৫০০ MMR
- `Grandmaster`: ২৫০১–৫০০০ MMR
- `Hazari King`: ৫০০০+ MMR

**Offline Difficulty Auto-Scaling:**
- Novice = ৩টি Easy Bot
- Card Shark = Easy + Medium Bot
- Master = ২টি Medium + ১টি Hard
- Grandmaster / King = ৩টি Hard Bot

---

## ১১. UI/UX Screen-by-Screen Specification
- **Splash Screen:** Royal Gold এনিমেশন সহ Hazari KING লোগো, ৩ সেকেন্ডের বেশি লোডিং নয়।
- **Login Screen:** Guest, Google (One-tap), Phone/OTP লগইন অপশন।
- **Main Lobby:** Dark premium table background। Top bar এ profile, coin, gem. মাঝে তিনটি বড় mode card (Arena, Tournament, Friends) এবং নিচে Navigation Tab।
- **Game Table:** 2D Top-down view। প্লেয়ারের তাস নিচে। উপরে টাইমার। Auto Arrange এবং Hint বাটন অত্যন্ত স্পর্শকাতর স্থানে (Thumb-friendly)।
- **Auto Arrange UX:** স্মুথ কার্ড গ্লাইডিং এনিমেশন করে ৩-৩-৩-৪ স্লটে বসবে। 
- **Showdown Screen:** Winning set এর দিকে ফোকাস করে গ্লো করবে (যেমন "Troy Wins", "Spade > Heart").
- **Scoreboard:** প্রগ্রেস বার সহ ম্যাচ স্কোরের আপডেট।
- **Profile Dashboard:** Avatar, MMR, XP, Win percentage এবং Lifetime statistical charts।
- **Shop:** দেশীয় পেমেন্ট মেথড (bKash/Nagad/SSLCommerz) সহ প্যাকেজ, যেমন- ৳১০ = ৫০,০০০ coins।

---

## ১২. Design System
- **Visual Style:** Dark metallic background, soft gold accents, deep navy/charcoal base.
- **Card Assets:** Premium card faces, high contrast numbers.
- **Typography:** আধুনিক বাংলা এবং ইংরেজি ফন্ট। Text-heavy হবে না। UI button text হবে large and crisp.
- **No Clutter:** অপ্রয়োজনীয় গ্র্যাডিয়েন্ট ও পপ-আপ বর্জনীয়।

---

## ১৩. Backend Architecture
- **Auth:** Firebase Authentication.
- **Database:** Cloud Firestore (Profile, Global Stats) এবং Firebase Realtime Database (Live Match synchronization).
- **Matchmaking Server:** Cloud Functions বা কাস্টম Node.js গেম সার্ভার। 
- **Server Authority:** কার্ড ডিস্ট্রিবিউশন এবং স্কোর ভ্যালিডেশন সার্ভার দ্বারা নিয়ন্ত্রিত হবে যেন ক্লায়েন্ট হ্যাক করা না যায়।

---

## ১৪. Database Schema (Firebase/NoSQL)
**User Document:**
`{ user_id, display_name, avatar, level, xp, coins, gems, mmr, rank, total_matches, wins, losses, current_win_streak, highest_score, purchase_history, ad_history, last_login }`

**Match Document:**
`{ match_id, room_id, mode, players: [user_id_1, user_id_2...], bots_count, deck_seed, current_state, round_data: { round_1: { ...scores } }, created_at }`

---

## ১৫. Monetization Plan
- **Allowed:** 
  - Rewarded Ads (Extra Hint, Free Coins, Comeback bonus).
  - Interstitial Ads (শুধুমাত্র পুরো ম্যাচ শেষ হওয়ার পর, রাউন্ডের মাঝে নয়)।
  - In-App Purchase (IAP) - Coin packages & "No-Ads" subscription.
- **Not Allowed:** 
  - গেমপ্লের মাঝে ফর্সড এড, বা কার্ড সর্টিং এর সময় ব্যানার যা ক্লিক লেগে যেতে পারে।

---

## ১৬. Anti-Cheat System
- **Deck Protection:** ক্লায়েন্টে সম্পূর্ণ ডেক পাঠানো হবে না। ডেক সিডিং এবং শাফল সার্ভারে হবে।
- **State Protection:** লক করা কার্ড সার্ভার টাইমস্ট্যাম্প দিয়ে ভ্যালিডেট হবে। এরপর পরিবর্তন করাকে সার্ভার ব্লক করবে।
- **Economic Safety:** Coin/Gem আপডেটস কেবল Cloud Function এর মাধ্যমে পেমেন্ট রিসিটের ভ্যালিডেশনের পর অথবা ম্যাচ জয়ের লজিকের পর দেওয়া হবে।

---

## ১৭. Reconnect & Edge Cases
- **Minimize / Call received:** ইন্টারনেট কানেকশন ড্রপ করলে গেম ১৫ সেকেন্ড বিরতি নিবে। 
- **Bot Takeover:** ১৫ সেকেন্ড পর একটি Temporary Bot ইউজার সিট স্পনসর করবে লজিক ধরে রাখার জন্য।
- **Reconnection:** ৫ মিনিটের মধ্যে প্লেয়ার ফিরলে প্রম্পট দেখাবে: "আপনার একটি রানিং ম্যাচ আছে। জয়েন করতে চান?"। পজিটিভ রেসপন্সে প্লেয়ার আবার বটের জায়গা নিয়ে নিবে।
- **Penalty:** ইচ্ছাকৃত লভ বা ডিসকানেক্ট করলে কয়েন ডিডাক্ট হবে, তবে জেনুইন ডিসকানেক্ট হলে প্যানাল্টি কম হবে।

---

## ১৮. Testing Plan
- **Performance:** টার্গেট ৬০ FPS; সর্বনিম্ন ৩০ FPS সব এন্ড্রয়েড ফোনে। APK সাইজ ৪০-৭০ মেগাবাইটের মধ্যে রাখতে হবে।
- **Hardware Targets:** ২০টি ভিন্ন ভিন্ন ডিভাইসে (Low RAM, Old Android versions, Tablets) টেস্ট করতে হবে।
- **Edge Scenario Testing:** ইনকামিং কল, স্লো নেটওয়ার্ক (2G/3G), পেমেন্ট ফেইলুর, এবং ব্লুটুথ রেঞ্জ ড্রপ টেস্ট।

---

## ১৯. Sprint Plan (৪৫ দিনের)
- **Sprint 1 (Day 1-7) Architecture & UI Foundation:** 
  - Unity Setup, Firebase Auth, Main Lobby UI, Game table layout.
- **Sprint 2 (Day 8-21) Core Game Logic & Offline Bot:**
  - Card Deck, 3-3-3-4 System, Hand Evaluation, Bot Development (Easy/Medium/Hard), Offline Mode integration.
- **Sprint 3 (Day 22-35) Multiplayer & Social:**
  - Online Matchmaking, Private Rooms, Reconnect Sync, Bluetooth Protocol Prototype. 
- **Sprint 4 (Day 36-45) Monetization, QA & Release:**
  - Shops, SSLCommerz/AdMob integration, Bug Fixes, Memory Optimization, App Store Assets and Release.

---

## ২০. Final MVP Scope
প্রথম রিলিজের জন্য (MVP):
- Bot Arena এবং Grand Tournament (Online)।
- Guest এবং Google Login.
- Basic MMR System, Auto Arrange, Hint.
- Facebook/Local Server Leaderboard.
- AdMob integration এবং Google Play IAP। (Bluetooth এবং Local payment গেটওয়ে ফেজ-২ এর জন্য রাখা যেতে পারে যদি ডেভেলপমেন্টে বেশি সময় লাগে, তবে ডিজাইনে জায়গা করে রাখতে হবে)।

---

## ২১. Future Version Roadmap
- **v1.1:** Bluetooth Offline Mode & Local Payment Integration (Bikash/Nagad).
- **v1.2:** Crews / Guild System & Voice Chat.
- **v2.0:** Hazari Tournaments Module (Cash pool format) and Seasonal Battle Pass.

---

## ২২. Developer Handoff Checklist
- [ ] Complete UI Figma File (with components, fonts, color palettes).
- [ ] Exported 2D Assets (Atlases, Card Vectors, UI Sprites in clear resolutions).
- [ ] Firebase Service Account keys & Auth configurations.
- [ ] API keys for Admob, Matchmaking, and IAP Configs.
- [ ] Detailed Audio files (Shuffling sound, Card throw, Error beep, Winning theme, Menu loop, Local Bangla voice clips).
- [ ] Link to this PRD for Dev, QA, and Art QA cross-validation.
