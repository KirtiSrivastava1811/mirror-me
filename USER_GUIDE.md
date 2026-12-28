# MirrorMe AI — Customer User Guide

This guide explains MirrorMe AI in simple Hinglish for a customer who wants to choose clothes, colours, and glasses before shopping.

Demo scenario: “Mujhe ek ₹5,000 ke andar outfit chahiye jo mujh par achha lage, aur main matching glasses bhi dekhna chahta/chahti hoon.”

## 1. App pehli baar open karna

**Feature kya hai?**  
MirrorMe AI aapka personal style studio hai. Yeh selfie aur aapke description se ek approximate digital twin banata hai.

**Kyun use karein?**  
Shopping se pehle outfit aur accessories ka idea milta hai.

**Kahan milega?**  
App open karte hi splash screen ke baad onboarding screen aati hai.

**Kya click karein?**

1. “Next” dabakar teen introduction pages dekhein.
2. Jaldi start karna ho to “Skip” dabayein.
3. Last page par “Get started” dabayein.

**Expected result:** Login screen open hogi.

**Real-life example:** Aap mall ya online store par jaane se pehle dekhna chahte hain ki ivory shirt aur black trousers ka combination kaisa lagega.

**Status:** UI implemented. Onboarding page counter mein current build ka ek text-display issue hai: page number expression ke roop mein dikh sakta hai.

## 2. Account banana ya Guest ke roop mein continue karna

**Feature kya hai?**  
Aap login, new account, ya guest access choose kar sakte hain.

**Kyun use karein?**  
Guest mode se aap app ko bina personal details diye try kar sakte hain.

**Steps:**

- Existing account ke liye Email aur Password enter karke “Log in” dabayein.
- New user hain to “Create a new account” dabayein.
- Account nahi banana ho to “Continue as guest” dabayein.

**Expected result:** Home dashboard open hota hai.

**Safe demo data:** Real email/password use na karein. Guest mode best hai.

**Status:** Navigation implemented. Real authentication/backend validation abhi connected nahi hai.

## 3. Home dashboard samajhna

Home screen par “Your style, reflected” aur “Create my twin” card dikhega.

Main options:

- Virtual trial room — kapde try karna
- Eyewear studio — glasses/accessories
- AI personal stylist — outfit advice
- My wardrobe — saved items
- Outfit battle — do looks compare karna
- Smart shopping — product import/upload
- Friends room — friends se vote lena
- Profile & privacy — settings aur privacy

Neeche bottom navigation mein Home, Try-On, Stylist, Wardrobe aur Profile milte hain.

**Status:** Fully navigable UI.

## 4. Sirf selfie se Digital Twin banana

**Feature kya hai?**  
Ek selfie aur aapke words se approximate digital twin.

**Important:** Full-body photograph ki zaroorat nahi hai.

**Steps:**

1. Home par “Create my twin” dabayein.
2. “Choose selfie” se ek safe demo selfie select karein, ya “Continue with demo face” dabayein.
3. Next screen par body/style description enter karein.
4. Demo ke liye “Use demo” dabayein.
5. “Continue” dabayein.
6. Height, weight, body shape, skin tone aur hairstyle options choose karein.
7. “Generate approximate twin” dabayein.

**Example description:** “Balanced proportions, natural hairstyle, warm skin tone.”

**Expected result:** Twin locally saved/generated notice dikhega.

**Status:** UI aur local demo flow implemented. Generation mock/simulated hai; fit approximate hai.

## 5. Body description: Voice ya text

Twin ke Step 2 par “Body and style description” box hai.

- Text ke liye box par tap karke description type karein.
- Voice ke liye “Voice input” dabayein aur bol sakte hain.
- Demo data ke liye “Use demo” dabayein.

**Example:** “Meri height medium hai, mujhe relaxed fit aur warm colours pasand hain.”

**Expected result:** Text twin setup mein use hota hai.

**Status:** Text field aur Android speech intent implemented. Voice result emulator/device speech support par depend karta hai.

## 6. Digital Twin customize karna

Step 3 par:

- Height
- Weight
- Body shape: Balanced, Athletic, Curvy, Relaxed
- Skin tone: Warm, Neutral, Cool
- Hairstyle: Natural, Short, Long, Textured

choose karein.

**Expected result:** “Generate approximate twin” ke baad twin save hone ka notice.

**Status:** Controls implemented; generated appearance approximate/demo hai.

## 7. Virtual clothing try-on

**Steps:**

1. Home se “Virtual trial room” dabayein.
2. Product card choose karein.
3. Safe shopping scenario ke liye “Ivory tailored shirt” select karein.
4. Black relaxed blazer, champagne silk kurta ya midnight trousers bhi compare karke dekhein.
5. “Save look to wardrobe” dabayein.

**Expected result:** Try-on preview aur saved-to-wardrobe notice.

**Example outfit:** Ivory shirt + black trousers + champagne accessories, total budget approx. ₹5,000 ke andar.

**Status:** Product cards and navigation implemented. Garment generation/try-on visual AI simulated hai.

## 8. Glasses aur accessories try karna

**Steps:**

1. Home par “Eyewear studio” dabayein.
2. Camera permission ke liye “Enable camera” dabayein, ya demo avatar dekhein.
3. Frame shape choose karein: Round, Classic, Sunglasses.
4. Colour choose karein: Gold, Black, Tortoise.

**Expected result:** Demo avatar/camera preview area aur selected style.

**Status:** Screen and fallback implemented. Actual camera overlay/face landmark fitting abhi placeholder/future integration hai.

## 9. AI Personal Stylist

**Steps:**

1. Home ya bottom bar se “Stylist” open karein.
2. Occasion choose karein: Casual, Interview, Wedding, Travel.
3. Budget choose karein: ₹2,000, ₹5,000, ₹10,000+.
4. “Ask for a look” box mein question type karein.
5. Send button dabayein.

**Example question:** “Mujhe wedding ke liye ₹5,000 ke andar ivory aur black outfit suggest karo.”

**Expected result:** Outfit suggestion chat mein appear hota hai.

**Status:** Chat UI works. Recommendation rule-based mock hai, real AI service connected nahi hai.

## 10. Budget-based recommendation

Stylist screen par budget chip select karein.

**Example:** ₹5,000 select karke interview ya wedding occasion choose karein. Phir question type karein.

**Expected result:** App budget ke saath recommendation text dikhata hai.

**Status:** Budget controls UI mein implemented. Actual price/catalog validation simulated hai.

## 11. Clothing screenshot upload karna

**Steps:**

1. Home se “Smart shopping” open karein.
2. “Upload screenshot / garment photo” dabayein.
3. Android photo picker se safe demo image select karein.

**Expected result:** Product import flow start hota hai.

**Status:** Picker button implemented. Real image recognition/product extraction abhi implemented nahi hai.

## 12. Shopping website se product import

**Steps:**

1. Smart shopping screen par “Product URL or description” box select karein.
2. Safe demo text enter karein, jaise: “champagne silk kurta”.
3. “Import mock product” dabayein.

**Expected result:** “Imported statement piece” card appear hota hai; use wardrobe mein save kiya ja sakta hai.

**Status:** Mock importer. Real website URL parsing/backend integration abhi nahi hai.

## 13. Digital wardrobe manage karna

**Steps:**

1. Bottom bar ya Home se “My wardrobe” open karein.
2. Saved product cards dekhein.
3. Product ke actions use karke shopping flow continue karein.

**Expected result:** Saved items local wardrobe mein listed hote hain.

**Status:** Room-backed local saving implemented. Favorite outfits ka complete customer flow abhi available nahi hai.

**Warning:** “Clear saved data” ya “Delete saved data” demo mein bina confirmation na dabayein.

## 14. Do outfits compare karna

**Steps:**

1. Home se “Outfit battle” open karein.
2. Look A aur Look B cards dekhein.
3. Apna preferred look select karein.
4. “Share comparison” optional hai.

**Example:** Look A = Ivory edit; Look B = Black edit.

**Expected result:** Simulated vote percentage dikhega.

**Status:** Comparison UI works; percentages simulated hain.

## 15. Friends ke saath outfit share karna

**Steps:**

1. Home se “Friends room” open karein.
2. “Share voting room” dabayein.
3. Android share chooser se app/contact choose karein.
4. Friends ke vote ke liye Look A ya Look B select karein.

**Expected result:** Vote recorded notice.

**Status:** Share intent and simulated voting available. Real-time friends collaboration connected nahi hai.

## 16. Profile, settings aur privacy

**Steps:**

1. Bottom bar par “Profile” dabayein.
2. “Manage digital twin” se twin settings par wapas ja sakte hain.
3. “Settings” mein language, notifications aur fit disclaimer dekhein.
4. “Privacy controls” open karein.

Privacy screen par:

- Selfie storage: private app storage
- Full-body photo: never required
- AI processing: simulated locally

dikhaya jata hai.

**Status:** Screens implemented. Settings/privacy values mostly static/local. Data deletion action ko carefully use karein.

## Additional customer tips

- Pehle Guest mode try karein.
- Pehle “Use demo” se twin banayein; real selfie baad mein try karein.
- Outfit planning ke liye pehle occasion aur budget set karein.
- Colour combination ke liye Ivory + Black + Champagne scenario try karein.
- Camera unavailable ho to Demo Avatar use karein.
- App ke notices mein “simulated” likha ho to result demo hai, real AI prediction nahi.

## Feature status summary

| Feature | Customer status |
|---|---|
| Splash/onboarding | Implemented |
| Guest access | Implemented |
| Login/register | UI only; real auth not connected |
| Digital twin | Demo/local simulated |
| Selfie-only flow | Implemented; full-body photo not required |
| Voice/text description | Text works; voice depends on device |
| Twin customization | UI implemented; approximate |
| Clothing try-on | Simulated |
| Eyewear | UI/fallback implemented; camera overlay incomplete |
| Stylist | Rule-based mock |
| Budget choices | UI implemented; recommendation backend not verified |
| Product screenshot upload | Picker UI implemented; extraction incomplete |
| Website product import | Mock importer |
| Wardrobe | Local Room-backed saving |
| Favorites | Not fully implemented |
| Outfit comparison | Simulated votes |
| Friends room | Simulated voting/share |
| Profile/settings/privacy | Screens implemented; mostly local/static |
