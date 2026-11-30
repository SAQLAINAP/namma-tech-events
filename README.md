# Namma Tech Events

Every upcoming tech event in Bengaluru in one place, organised by domain and labelled by the platform you register on.

**Live site:** https://saqlainap.github.io/namma-tech-events/

![Namma Tech Events](docs/og.png)

## What it does

- **Discover** – browse events as poster cards or a compact list. Filter by date (today, tomorrow, next 7 / 30 days), domain, registration platform, perks (swag, food, free entry, hands-on, hackathon, prizes) and verified listings only. Sort by date, verification, perks, title, platform or domain.
- **Domains and fields** – AI & ML, Cloud & DevOps, Data, Dev & Web, Security, Web3, Product & Design, Startups, Hardware & IoT and Enterprise, each with sub-field chips (GenAI, Kubernetes, Flutter…).
- **Calendar** – month grid with a coloured dot per event; pick a day to see its line-up.
- **Find an event** – paste a poster caption, LinkedIn post or invite. The page reads the date, time and venue, shows the closest events in the library and everything else on that day, and builds ready-made searches for Luma, Meetup, Konfhub, LinkedIn and Bengaluru listing sites.
- **Event details** – registration link, copy button, Google Calendar link, map link, perks and where the listing was found.
- Day and night themes, phone layout with a slide-up filter sheet.

## Data

Events are collected from registration platforms (Luma, Meetup, Konfhub, HasGeek, Unstop, Eventbrite, Devfolio, Commudle, GDG), Bengaluru listing sites, community calendars, and conference and company event pages. Each event links to its registration page and is marked **Verified** when its date and venue were confirmed on that page, or **To confirm** when they came from a listing site.

Always check the registration page before you go.

### Refresh cadence

Each source in [`data/sources.json`](data/sources.json) has a refresh cadence:

| Cadence | Sources |
|---|---|
| Daily | Luma, Meetup, AllEvents, Unstop and Bengaluru listing sites |
| Weekly | Konfhub, Eventbrite, HasGeek, Devfolio, GDG and community calendars |
| Fortnightly | Conferences, industry listings and company event pages |

A refresh only re-crawls sources whose window has passed:

```bash
python3 data/refresh_plan.py                 # list sources that are due, grouped by crawl slice
python3 data/refresh_plan.py --mark <slice>  # record a slice as fetched today
```

## Project layout

```
index.html            app source (single file; also published as a claude.ai artifact with live web search)
data/crawl/           raw crawl results (JSON)
data/merge.py         dedupes crawl results and injects events + sources into index.html
data/refresh_plan.py  works out which sources are due for a refresh
data/build_site.py    builds the static site into docs/
site-assets/          favicon and social image sources
docs/                 GitHub Pages output (generated)
```

## Build

```bash
python3 data/merge.py        # after adding new files to data/crawl/
python3 data/build_site.py   # writes docs/
python3 -m http.server -d docs 8000
```

No dependencies beyond Python 3.

## Mobile app (branch `capacitor-app`)

The same app runs as a native iOS and Android app through [Capacitor](https://capacitorjs.com). The native projects are in `ios/` and `android/`, and `docs/` is the web content.

What the app adds:

- **Live data:** at launch it loads `events.json` from the website, so the app picks up every refresh without a new build. It keeps the last copy for offline use.
- **Links:** registration, map and calendar links open in an in-app browser sheet.
- **Native share sheet** on every event.
- **My events tab:** save any event with ☆ Save. Saved events and reminders are kept on the phone.
- **Reminders:** Remind me on an event offers four presets (day before at 6 pm, morning of at 8 am, 2 hours before, 30 minutes before) or a custom date and time. They arrive as local notifications, so no server or account is needed.
- **Weekly digest:** a notification on the day and time you pick, listing the coming week's events in the domains you follow.
- **New-event alerts:** when the app's data refresh finds new events in the domains you follow, it notifies you.
- **Settings tab (next to Find):**
  - **Profile:** kept only on the phone, with no account. It has a photo or initials, name, role, company, a short bio and links, greets you on Discover and signs your share cards. "Your data" lets you export a backup (without AI keys), import it on a new phone, or reset.
  - **Look:** three styles (Classic, a Library style with big poster rows, and Minimal), an accent colour (presets or any colour), background tone (neutral, warm, cool, pure black at night), font and day/night.
  - **Bring your own AI key:** Gemini, Groq, OpenRouter, NVIDIA NIM, Cerebras, Mistral, OpenAI, Anthropic, DeepSeek or any OpenAI-compatible endpoint. There are primary, backup and last-resort slots; a key that hits its quota or is rejected is set aside for a few minutes and the next one takes over.
  - **Fetch** re-reads only the sources due for their daily or weekly update. **Deep fetch** re-reads every source. The app downloads each event page itself and asks your model to pull out the events. A link the model gives that isn't on the page is replaced by the page's own link. New events are kept on the phone and merged with every data refresh.
  - **Find** with a key: it reads your pasted text, searches the web, reads the top pages and picks the matching listing.
- **Planning tools:**
  - **Calendar:** a calendar file per event or for all saved events, plus a self-updating subscribe link (`events.ics` on the website).
  - **Leave-by alerts:** use the distance from your home area, or your usual travel time; tapping the alert opens directions.
  - **Clash warnings:** shown for overlapping saved events, noting which one is closer.
  - **"I went" log:** with a yearly recap.
- **Nearby:** set a home area or use your location (it stays on the phone). Cards show distances, and there's a Nearest sort and a Near me filter. About 40 Bengaluru localities are mapped from each event's venue and area text.
- **Quick filters:** Free entry, Food, Swag, Certificate, Weekend and Near me.
- **For you:** a row ranked by the domains and tags of events you open, save and attend.
- **Share as image:** a 1080×1350 card with a QR code to the registration page. The QR encoder is bundled so it works offline.
- **Offline:** a text copy of each saved event's page is kept, and a banner shows when you're offline.
- **Day plans:** a day with two or more saved events becomes a timed route, with travel estimates between stops and a warning when a gap is too tight. One tap opens the whole route in Google Maps.
- **Notes and people:** keep notes, the people you met (name, company, link) and links for each event. Export them as Markdown, and the contacts as CSV.
- **Streaks and badges:** events this month, a weekly streak and 12 badges (First event, First hackathon, Explorer, Night owl, On a roll…), built from your "I went" log.
- **Home-screen widget (Android):** shows your next four events, with saved ones first. It refreshes when the app updates its data and every 30 minutes.
  - Everything runs on the phone. Keys are stored only on the device and sent only to the chosen provider. Calls go through Capacitor's native HTTP, so browser cross-site (CORS) blocks don't apply.
- **Status bar** colours that follow day and night mode.
- **Icons and splash screens**, generated from `site-assets/make-app-assets.js`.

### Build

```bash
npm install
npm run sync      # rebuild docs/ and copy it into both native projects
npm run ios       # opens Xcode (needs Xcode 26+; iOS uses Swift Package Manager, no CocoaPods)
npm run android   # opens Android Studio (needs JDK 21 and the Android SDK)
```

To change the icon, edit `site-assets/make-app-assets.js`, then run `node site-assets/make-app-assets.js && npm run assets`.

Every push to `capacitor-app` builds both apps in GitHub Actions:

- **Android:** a debug APK you can install on a phone. Download it from Actions → run → Artifacts → `namma-tech-events-android`.
- **iOS:** an unsigned simulator build, which proves the project compiles.

Putting the iOS app on a phone or in the App Store needs an Apple developer account and signing in Xcode.
