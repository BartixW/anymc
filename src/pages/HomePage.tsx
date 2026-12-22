import compassIcon from "~/assets/ic_compass.webp?inline";
import diskIcon from "~/assets/ic_disk.webp?inline";
import pluginIcon from "~/assets/ic_plugin.webp?inline";
import profileIcon from "~/assets/ic_profile.webp?inline";
import { Button } from "~/components/Button";
import LauncherAppView from "~/components/LauncherAppView";
import { SeoHead } from "~/components/SeoHead";
import { SiteFooter } from "~/components/SiteFooter";
import { SiteHeader } from "~/components/SiteHeader";
import { t, type Locale } from "~/i18n";
import { getLocalizedPath } from "~/seo";

interface HomePageProps {
  locale: Locale;
}

export function HomePage(props: HomePageProps) {
  const downloadPath = () => getLocalizedPath("download", props.locale);

  return (
    <div class="flex min-h-dvh flex-col items-center bg-[#080a09] text-white">
      <SeoHead page="home" locale={props.locale} />
      <SiteHeader locale={props.locale} currentPage="home" />

      <main class="w-full flex-1">
        <section class="hero-grid flex min-h-[min(760px,88svh)] flex-col items-center justify-center px-5 py-16 text-center sm:px-8">
          <p class="mb-6 font-f77-minecraft text-xs uppercase tracking-[0.12em] text-[#74d5c1] sm:text-sm">
            {t("heroEyebrow", props.locale)}
          </p>
          <h1 class="max-w-5xl font-anymc-font text-5xl leading-tight sm:text-7xl">
            {t("heroTitle", props.locale)}
          </h1>
          <p class="mt-6 max-w-2xl font-f77-minecraft text-sm leading-7 text-text-secondary sm:text-base sm:leading-8">
            {t("heroSubtitle", props.locale)}
          </p>
          <div class="mt-9 flex w-full flex-col items-center justify-center gap-4 sm:w-auto sm:flex-row">
            <Button buttonStyle="Hero" href={downloadPath()} class="w-full sm:w-auto">
              {t("install", props.locale)}
            </Button>
            <Button
              buttonStyle="Secondary"
              href="#content"
              class="w-full sm:w-auto"
              onClick={(event) => {
                event.preventDefault();
                document.getElementById("content")?.scrollIntoView({ behavior: "smooth" });
              }}
            >
              {t("learnMore", props.locale)}
            </Button>
          </div>
          <div class="mt-16 grid w-full max-w-3xl grid-cols-3 border-y border-white/10 py-5 text-left sm:mt-20">
            <div class="px-2 sm:px-6">
              <p class="font-anymc-font text-sm text-[#74d5c1] sm:text-lg">MODRINTH</p>
              <p class="mt-1 font-f77-minecraft text-[10px] leading-5 text-text-secondary sm:text-xs">
                {t("highlightMods", props.locale)}
              </p>
            </div>
            <div class="border-x border-white/10 px-2 sm:px-6">
              <p class="font-anymc-font text-sm text-[#74d5c1] sm:text-lg">FABRIC + FORGE</p>
              <p class="mt-1 font-f77-minecraft text-[10px] leading-5 text-text-secondary sm:text-xs">
                {t("highlightLoaders", props.locale)}
              </p>
            </div>
            <div class="px-2 sm:px-6">
              <p class="font-anymc-font text-sm text-[#74d5c1] sm:text-lg">
                {t("highlightAccountsTitle", props.locale)}
              </p>
              <p class="mt-1 font-f77-minecraft text-[10px] leading-5 text-text-secondary sm:text-xs">
                {t("highlightAccounts", props.locale)}
              </p>
            </div>
          </div>
        </section>

        <section class="w-full bg-[#0d100f] px-5 py-16 sm:px-8 sm:py-24" id="content">
          <div class="mx-auto flex w-full max-w-6xl flex-col items-center gap-16 sm:gap-24">
            <div class="w-full overflow-hidden overflow-x-scroll border border-white/10 bg-[#151917]">
              <LauncherAppView locale={props.locale} class="aspect-300/157.5 max-w-300 min-h-130" />
            </div>
            <div class="w-full">
              <div class="mb-10 flex flex-col gap-3 border-b border-white/10 pb-6 sm:mb-12 sm:flex-row sm:items-end sm:justify-between">
                <h2 class="max-w-2xl font-anymc-font text-3xl leading-tight sm:text-4xl">
                  {t("featuresHeading", props.locale)}
                </h2>
                <p class="font-f77-minecraft text-xs text-text-secondary">{t("featuresIntro", props.locale)}</p>
              </div>
              <div class="grid gap-x-12 sm:grid-cols-2">
                <Feature
                  icon={compassIcon}
                  title={t("feature1Title", props.locale)}
                  text={t("feature1Text", props.locale)}
                />
                <Feature
                  icon={diskIcon}
                  title={t("feature2Title", props.locale)}
                  text={t("feature2Text", props.locale)}
                />
                <Feature
                  icon={profileIcon}
                  title={t("feature3Title", props.locale)}
                  text={t("feature3Text", props.locale)}
                  note={t("feature3Note", props.locale)}
                />
                <Feature
                  icon={pluginIcon}
                  title={t("feature4Title", props.locale)}
                  text={t("feature4Text", props.locale)}
                />
              </div>
              <p class="mt-16 text-center font-anymc-font text-4xl">
                {t("featureFooter", props.locale).toUpperCase()}
              </p>
            </div>
          </div>
        </section>

        <section class="flex w-full flex-col items-center gap-5 px-5 py-20 text-center sm:py-28">
          <h2 class="font-anymc-font text-3xl sm:text-4xl">{t("ctaTitle", props.locale)}</h2>
          <p class="max-w-xl font-f77-minecraft text-sm leading-7 text-text-secondary">{t("more", props.locale)}</p>
          <Button buttonStyle="Hero" href={downloadPath()} class="mt-3">
            {t("ctaButton", props.locale)}
          </Button>
        </section>
      </main>

      <SiteFooter locale={props.locale} />
    </div>
  );
}

function Feature(props: { icon: string; title: string; text: string; note?: string }) {
  return (
    <article class="flex gap-4 border-b border-white/10 py-7 sm:gap-6 sm:py-8">
      <div class="flex h-14 w-14 shrink-0 items-center justify-center border border-white/10 bg-[#151917] sm:h-16 sm:w-16">
        <img src={props.icon} width={40} height={40} class="h-9 w-9 rendering-pixelated sm:h-10 sm:w-10" alt="" aria-hidden="true" />
      </div>
      <div class="flex min-w-0 flex-col gap-2">
        <h3 class="font-anymc-font text-lg leading-snug text-white sm:text-xl">{props.title}</h3>
        <p class="font-f77-minecraft text-xs leading-6 text-text-secondary sm:text-sm">{props.text}</p>
        {props.note && <p class="font-f77-minecraft text-[10px] leading-5 text-[#8b938f]">{props.note}</p>}
      </div>
    </article>
  );
}
