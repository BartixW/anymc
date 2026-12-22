import type { Locale } from "./i18n";

export const SITE_URL = (import.meta.env.VITE_SITE_URL || "https://bartixw.github.io/anymc").replace(/\/+$/, "");
export const GITHUB_URL = "https://github.com/BartixW/anymc";
export const GITHUB_RELEASES_URL = `${GITHUB_URL}/releases`;
export const WINDOWS_DOWNLOAD_URL = `${GITHUB_URL}/releases/latest/download/AnyMC-Installer.exe`;
export const LINUX_DOWNLOAD_URL = `${GITHUB_URL}/releases/latest/download/AnyMC-Installer-linux`;

export type PageKey = "home" | "download" | "notFound";

export interface AlternateLink {
  hreflang: "en" | "pl" | "x-default";
  href: string;
}

export interface PageSeo {
  locale: Locale;
  title: string;
  description: string;
  keywords: string;
  canonicalUrl?: string;
  alternates: AlternateLink[];
  ogType: "website";
  ogSiteName: string;
  ogLocale: string;
  ogLocaleAlternate: string;
  ogImage: string;
  ogImageAlt: string;
  robots: string;
  jsonLd: Record<string, unknown>[];
}

export function stripBasePath(pathname: string, base = import.meta.env.BASE_URL || "/"): string {
  const normalizedBase = base.endsWith("/") ? base.slice(0, -1) : base;
  if (normalizedBase && normalizedBase !== "/" && pathname.startsWith(normalizedBase)) {
    const rest = pathname.slice(normalizedBase.length);
    return rest || "/";
  }
  return pathname || "/";
}

export function getLocaleFromPath(pathname: string): Locale {
  const path = stripBasePath(pathname);
  return path === "/pl" || path.startsWith("/pl/") ? "pl" : "en";
}

export function getLocalizedPath(page: "home" | "download", locale: Locale): string {
  if (page === "home") {
    return locale === "pl" ? "/pl" : "/";
  }
  return locale === "pl" ? "/pl/download" : "/download";
}

export function getAbsoluteUrl(path: string): string {
  const normalized = path.startsWith("/") ? path : `/${path}`;
  return normalized === "/" ? `${SITE_URL}/` : `${SITE_URL}${normalized}`;
}

export function getPageSeo(page: PageKey, locale: Locale): PageSeo {
  const ogImage = getAbsoluteUrl("/img/og-image.jpg");
  const ogLocale = locale === "pl" ? "pl_PL" : "en_US";
  const ogLocaleAlternate = locale === "pl" ? "en_US" : "pl_PL";
  const ogImageAlt =
    locale === "pl"
      ? "AnyMC Launcher — nowoczesny launcher do Minecraft: Java Edition"
      : "AnyMC Launcher — modern launcher for Minecraft: Java Edition";

  if (page === "notFound") {
    return {
      locale,
      title: locale === "pl" ? "Nie znaleziono strony — AnyMC Launcher" : "Page Not Found — AnyMC Launcher",
      description:
        locale === "pl"
          ? "Żądana strona nie została znaleziona w serwisie AnyMC Launcher."
          : "The requested page could not be found on AnyMC Launcher.",
      keywords: "AnyMC Launcher, Minecraft launcher",
      alternates: [],
      ogType: "website",
      ogSiteName: "AnyMC Launcher",
      ogLocale,
      ogLocaleAlternate,
      ogImage,
      ogImageAlt,
      robots: "noindex, nofollow",
      jsonLd: [],
    };
  }

  const enUrl = getAbsoluteUrl(getLocalizedPath(page, "en"));
  const plUrl = getAbsoluteUrl(getLocalizedPath(page, "pl"));
  const canonicalUrl = locale === "pl" ? plUrl : enUrl;
  const alternates: AlternateLink[] = [
    { hreflang: "en", href: enUrl },
    { hreflang: "pl", href: plUrl },
    { hreflang: "x-default", href: enUrl },
  ];

  const softwareSchema: Record<string, unknown> = {
    "@context": "https://schema.org",
    "@type": "SoftwareApplication",
    name: "AnyMC Launcher",
    applicationCategory: "GameApplication",
    operatingSystem: "Windows, Linux",
    inLanguage: locale,
    url: getAbsoluteUrl(getLocalizedPath("home", locale)),
    downloadUrl: getAbsoluteUrl(getLocalizedPath("download", locale)),
    image: ogImage,
    sameAs: [GITHUB_URL],
    offers: {
      "@type": "Offer",
      price: "0",
      priceCurrency: "USD",
    },
    featureList:
      locale === "pl"
        ? [
            "Wbudowana przeglądarka modów, shaderów i paczek zasobów z Modrinth",
            "Współdzielenie plików między instalacjami dla szybszego pobierania i oszczędności miejsca",
            "Obsługa kont Microsoft, Ely.by oraz offline",
            "Zintegrowana obsługa Fabric, Legacy Fabric i Forge",
          ]
        : [
            "Built-in Modrinth browser for mods, shaders, and resource packs",
            "Shared files between installations for faster installs and lower disk usage",
            "Support for Microsoft, Ely.by, and offline accounts",
            "Integrated Fabric, Legacy Fabric, and Forge mod loaders",
          ],
  };

  if (page === "home") {
    const title =
      locale === "pl"
        ? "AnyMC Launcher — Nowoczesny launcher do Minecraft: Java Edition"
        : "AnyMC Launcher — Modern Minecraft: Java Edition Launcher";
    const description =
      locale === "pl"
        ? "Pobierz AnyMC Launcher — prosty i nowoczesny launcher do Minecraft: Java Edition z wbudowaną przeglądarką Modrinth, wsparciem dla Fabric i Forge, współdzieleniem plików oraz obsługą kont Microsoft, Ely.by i offline."
        : "Download AnyMC Launcher, a simple and modern Minecraft: Java Edition launcher with a built-in Modrinth browser, Fabric & Forge support, shared file caching, and Microsoft, Ely.by, and offline accounts.";

    return {
      locale,
      title,
      description,
      keywords:
        locale === "pl"
          ? "AnyMC Launcher, Minecraft launcher, launcher Minecraft Java Edition, Modrinth, Fabric, Forge, Ely.by, launcher Minecraft Windows Linux"
          : "AnyMC Launcher, Minecraft launcher, Minecraft Java Edition launcher, Modrinth launcher, Fabric launcher, Forge launcher, Ely.by, Windows Linux Minecraft",
      canonicalUrl,
      alternates,
      ogType: "website",
      ogSiteName: "AnyMC Launcher",
      ogLocale,
      ogLocaleAlternate,
      ogImage,
      ogImageAlt,
      robots: "index, follow, max-image-preview:large",
      jsonLd: [
        {
          ...softwareSchema,
          description,
        },
        {
          "@context": "https://schema.org",
          "@type": "WebSite",
          name: "AnyMC Launcher",
          url: canonicalUrl,
          inLanguage: locale,
        },
      ],
    };
  }

  const title =
    locale === "pl"
      ? "Pobierz AnyMC Launcher na Windows i Linux"
      : "Download AnyMC Launcher for Windows & Linux";
  const description =
    locale === "pl"
      ? "Pobierz najnowszy instalator AnyMC Launcher dla systemów Windows (.exe) i Linux. Graj w Minecraft: Java Edition z modami Modrinth, Fabric, Legacy Fabric oraz Forge."
      : "Download the latest AnyMC Launcher installer for Windows (.exe) and Linux. Play Minecraft: Java Edition with Modrinth mods, Fabric, Legacy Fabric, and Forge.";

  return {
    locale,
    title,
    description,
    keywords:
      locale === "pl"
        ? "pobierz AnyMC Launcher, AnyMC download, Minecraft launcher Windows, Minecraft launcher Linux, AnyMC-Installer"
        : "download AnyMC Launcher, AnyMC Windows installer, AnyMC Linux installer, Minecraft Java launcher download",
    canonicalUrl,
    alternates,
    ogType: "website",
    ogSiteName: "AnyMC Launcher",
    ogLocale,
    ogLocaleAlternate,
    ogImage,
    ogImageAlt,
    robots: "index, follow, max-image-preview:large",
    jsonLd: [
      {
        ...softwareSchema,
        description,
      },
      {
        "@context": "https://schema.org",
        "@type": "BreadcrumbList",
        itemListElement: [
          {
            "@type": "ListItem",
            position: 1,
            name: locale === "pl" ? "Strona główna" : "Home",
            item: getAbsoluteUrl(getLocalizedPath("home", locale)),
          },
          {
            "@type": "ListItem",
            position: 2,
            name: locale === "pl" ? "Pobierz" : "Download",
            item: canonicalUrl,
          },
        ],
      },
    ],
  };
}
