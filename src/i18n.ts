import { createEffect, createSignal } from "solid-js";
import { isServer } from "solid-js/web";
import { getLocaleFromPath } from "./seo";

export type Locale = "en" | "pl";

const translations = {
  en: {
    heroTitle: "ANYMC LAUNCHER",
    heroSubtitle: "Simple, modern and functional launcher for Minecraft: Java Edition",
    heroEyebrow: "A BETTER WAY TO PLAY",
    siteNavigation: "Main navigation",
    install: "INSTALL",
    learnMore: "Learn more",
    highlightMods: "Mods, shaders and packs",
    highlightLoaders: "Modded versions, ready",
    highlightAccountsTitle: "ACCOUNTS",
    highlightAccounts: "Microsoft, Ely.by and offline",
    launcherPreviewLabel: "Interactive preview of the AnyMC Launcher interface",
    launcherBackgroundAlt: "Minecraft birch forest scene with Alex character in the AnyMC Launcher preview",
    launcherProfile: "Your profile",
    launcherHome: "Home screen",
    launcherWorlds: "Worlds",
    launcherMods: "Mods",
    launcherShaders: "Shaders",
    launcherResourcePacks: "Resource packs",
    launcherSettings: "Settings",
    launcherGreeting: "Hello, Alex!",
    launcherPlay: "PLAY",
    launcherVersionPicker: "Choose game version",
    launcherVersionRelease: "Latest release",
    launcherVersionReleaseDescription: "Stable game version",
    launcherVersionSnapshot: "Latest snapshot",
    launcherVersionSnapshotDescription: "Test features from an upcoming release",
    launcherVersionFabric: "Fabric profile",
    launcherVersionFabricDescription: "Play with Fabric mods",
    launcherDisclaimerFirst: "NOT AN OFFICIAL MINECRAFT PRODUCT.",
    launcherDisclaimerSecond: "NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.",
    featuresHeading: "MAIN LAUNCHER FEATURES:",
    featuresIntro: "Everything you need, in one place.",
    feature1Title: "BROWSE AND INSTALL MODS, SHADERS AND RESOURCE PACKS FROM MODRINTH",
    feature1Text:
      "The built-in Modrinth browser makes it easy to install mods, shaders and resource packs without leaving the launcher.",
    feature2Title: "FASTER INSTALLATION WITH LESS DISK SPACE USAGE",
    feature2Text:
      "Sharing files between installations enables faster installation, especially on slow internet, and saves disk space.",
    feature3Title: "MULTIPLE ACCOUNT OPTIONS",
    feature3Text:
      "The ability to play with Microsoft, Ely.by and offline accounts makes it easy to play under a different account on compatible servers*",
    feature3Note: "* Requires adding at least one Microsoft account with a purchased game",
    feature4Title: "SUPPORT FOR FABRIC AND FORGE",
    feature4Text:
      "The integrated mod loader for Fabric, Legacy Fabric and Forge lets you load your favorite mods for almost any game version.",
    featureFooter: "And more...",
    more: "Your game versions, mods and accounts, all in one launcher.",
    ctaTitle: "READY TO PLAY?",
    ctaButton: "INSTALL ANYMC",
    footerDisclaimer: "Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.",
    footerHomeLink: "Home",
    footerDownloadLink: "Download",
    footerGithubLink: "GitHub",
    githubAriaLabel: "AnyMC Launcher on GitHub",
    downloadEyebrow: "LATEST INSTALLERS",
    downloadTitle: "DOWNLOAD ANYMC",
    downloadSubtitle:
      "Choose the installer for your operating system to play Minecraft: Java Edition with built-in Modrinth mods, Fabric, Legacy Fabric, and Forge.",
    downloadWindows: "DOWNLOAD FOR WINDOWS",
    downloadWindowsInfo: "64-bit Windows installer (.exe)",
    downloadLinux: "Download for Linux",
    downloadLinuxInfo: "Native Linux installer binary",
    downloadAllReleases: "View all releases and source code on GitHub",
    downloadBackHome: "Back to home",
    downloadHighlightsHeading: "INCLUDED OUT OF THE BOX",
    downloadHighlight1: "Built-in Modrinth browser for mods, shaders, and resource packs",
    downloadHighlight2: "Integrated Fabric, Legacy Fabric, and Forge mod loaders",
    downloadHighlight3: "Shared game files to save disk space and speed up installs",
    notFoundTitle: "PAGE NOT FOUND",
    notFoundDescription: "The page you are looking for does not exist or has been moved.",
    notFoundHome: "Back to home",
    notFoundDownload: "Download AnyMC",
    languageSwitch: "PL / EN",
    languageSwitchAria: "Switch language to Polish",
    currentLanguage: "English",
  },
  pl: {
    heroTitle: "ANYMC LAUNCHER",
    heroSubtitle: "Prosty, nowoczesny i funkcjonalny launcher do Minecraft: Java Edition",
    heroEyebrow: "GRAJ PO SWOJEMU",
    siteNavigation: "Nawigacja główna",
    install: "ZAINSTALUJ",
    learnMore: "Dowiedz się więcej",
    highlightMods: "Mody, shadery i paczki",
    highlightLoaders: "Gotowy na modyfikacje",
    highlightAccountsTitle: "KONTA",
    highlightAccounts: "Microsoft, Ely.by i offline",
    launcherPreviewLabel: "Interaktywny podgląd interfejsu AnyMC Launcher",
    launcherBackgroundAlt: "Scena lasu brzozowego z gry Minecraft z postacią Alex w podglądzie AnyMC Launcher",
    launcherProfile: "Twój profil",
    launcherHome: "Ekran główny",
    launcherWorlds: "Światy",
    launcherMods: "Mody",
    launcherShaders: "Shadery",
    launcherResourcePacks: "Paczki zasobów",
    launcherSettings: "Ustawienia",
    launcherGreeting: "Cześć, Alex!",
    launcherPlay: "URUCHOM",
    launcherVersionPicker: "Wybierz wersję gry",
    launcherVersionRelease: "Najnowsze wydanie",
    launcherVersionReleaseDescription: "Stabilna wersja gry",
    launcherVersionSnapshot: "Najnowszy snapshot",
    launcherVersionSnapshotDescription: "Testuj funkcje z nadchodzącego wydania",
    launcherVersionFabric: "Profil Fabric",
    launcherVersionFabricDescription: "Graj z modami Fabric",
    launcherDisclaimerFirst: "NIE JEST OFICJALNYM PRODUKTEM MINECRAFT.",
    launcherDisclaimerSecond: "NIEZATWIERDZONE PRZEZ MOJANG ANI MICROSOFT ANI NIEZWIĄZANE Z NIMI.",
    featuresHeading: "GŁÓWNE FUNKCJE LAUNCHERA:",
    featuresIntro: "Wszystko, czego potrzebujesz, w jednym miejscu.",
    feature1Title: "PRZEGLĄDAJ I INSTALUJ MODY, SHADERY I PACZKI ZASOBÓW Z MODRINTH",
    feature1Text:
      "Wbudowana przeglądarka modów z Modrinth umożliwia wygodną instalację modyfikacji, shaderów i paczek zasobów bez opuszczania launchera.",
    feature2Title: "SZYBSZA INSTALACJA ZAJMUJĄCA MNIEJ MIEJSCA NA DYSKU",
    feature2Text:
      "Współdzielenie plików między instalacjami umożliwia szybszą instalację zwłaszcza przy wolnym internecie oraz oszczędza miejsce na dysku.",
    feature3Title: "WIELE OPCJI KONT",
    feature3Text:
      "Możliwość grania kontami Microsoft, Ely.by oraz offline daje łatwą możliwość zagrania pod innym kontem na zgodnych serwerach*",
    feature3Note: "* Wymaga dodania minimum jednego konta Microsoft z kupioną grą",
    feature4Title: "WSPARCIE DLA FABRIC I FORGE",
    feature4Text:
      "Zintegrowany mod loader dla Fabric, Legacy Fabric i Forge umożliwia wgranie twoich ulubionych modyfikacji pod praktycznie każdą wersję gry.",
    featureFooter: "I nie tylko...",
    more: "Wersje gry, mody i konta w jednym launcherze.",
    ctaTitle: "GOTOWY DO GRY?",
    ctaButton: "ZAINSTALUJ ANYMC",
    footerDisclaimer: "To nie jest oficjalny produkt Minecraft. Nie jest zatwierdzony przez Mojang ani Microsoft ani z nimi powiązany.",
    footerHomeLink: "Strona główna",
    footerDownloadLink: "Pobierz",
    footerGithubLink: "GitHub",
    githubAriaLabel: "AnyMC Launcher na GitHubie",
    downloadEyebrow: "NAJNOWSZE INSTALATORY",
    downloadTitle: "POBIERZ ANYMC",
    downloadSubtitle:
      "Wybierz instalator dla swojego systemu operacyjnego, aby grać w Minecraft: Java Edition z modami Modrinth, Fabric, Legacy Fabric i Forge.",
    downloadWindows: "POBIERZ NA WINDOWS",
    downloadWindowsInfo: "Instalator Windows 64-bit (.exe)",
    downloadLinux: "Pobierz na Linux",
    downloadLinuxInfo: "Natywny plik instalatora dla systemu Linux",
    downloadAllReleases: "Zobacz wszystkie wydania i kod źródłowy na GitHubie",
    downloadBackHome: "Wróć na stronę główną",
    downloadHighlightsHeading: "W ZESTAWIE OD RAZU PO INSTALACJI",
    downloadHighlight1: "Wbudowana przeglądarka Modrinth dla modów, shaderów i paczek zasobów",
    downloadHighlight2: "Zintegrowane loadery Fabric, Legacy Fabric i Forge",
    downloadHighlight3: "Współdzielenie plików gry dla oszczędności miejsca i szybszej instalacji",
    notFoundTitle: "NIE ZNALEZIONO STRONY",
    notFoundDescription: "Strona, której szukasz, nie istnieje lub została przeniesiona.",
    notFoundHome: "Wróć na stronę główną",
    notFoundDownload: "Pobierz AnyMC",
    languageSwitch: "EN / PL",
    languageSwitchAria: "Przełącz język na angielski",
    currentLanguage: "Polski",
  },
} as const;

export type TranslationKey = keyof (typeof translations)["en"];

export function getPreferredLocale(): Locale {
  if (isServer || typeof window === "undefined") return "en";

  return getLocaleFromPath(window.location.pathname);
}

export const [language, setLanguage] = createSignal<Locale>(getPreferredLocale());

createEffect(() => {
  const current = language();

  if (!isServer && typeof document !== "undefined") {
    document.documentElement.lang = current;
  }

  if (!isServer && typeof window !== "undefined") {
    try {
      window.localStorage.setItem("anymc-locale", current);
    } catch {
      // Ignore storage errors in restricted browser contexts.
    }
  }
});

export function t(key: TranslationKey, locale: Locale = language()) {
  return translations[locale][key] ?? translations.en[key] ?? key;
}

export function toggleLanguage() {
  setLanguage((current) => (current === "pl" ? "en" : "pl"));
}

export function getLanguageLabel(locale: Locale) {
  return locale === "pl" ? "PL" : "EN";
}
