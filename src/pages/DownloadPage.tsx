import { A } from "@solidjs/router";
import { Button } from "~/components/Button";
import { SeoHead } from "~/components/SeoHead";
import { SiteFooter } from "~/components/SiteFooter";
import { SiteHeader } from "~/components/SiteHeader";
import { t, type Locale } from "~/i18n";
import {
  getLocalizedPath,
  GITHUB_RELEASES_URL,
  LINUX_DOWNLOAD_URL,
  WINDOWS_DOWNLOAD_URL,
} from "~/seo";

interface DownloadPageProps {
  locale: Locale;
}

export function DownloadPage(props: DownloadPageProps) {
  const homePath = () => getLocalizedPath("home", props.locale);

  return (
    <div class="flex min-h-dvh flex-col items-center bg-[#080a09] text-white">
      <SeoHead page="download" locale={props.locale} />
      <SiteHeader locale={props.locale} currentPage="download" />

      <main class="hero-grid flex w-full flex-1 flex-col items-center justify-center px-5 py-16 text-center sm:px-8">
        <div class="flex w-full max-w-4xl flex-col items-center">
          <p class="mb-5 font-f77-minecraft text-xs uppercase tracking-[0.12em] text-[#74d5c1] sm:text-sm">
            {t("downloadEyebrow", props.locale)}
          </p>
          <h1 class="font-anymc-font text-5xl leading-tight text-white sm:text-7xl">
            {t("downloadTitle", props.locale)}
          </h1>
          <p class="mt-6 max-w-2xl font-f77-minecraft text-sm leading-7 text-text-secondary sm:text-base sm:leading-8">
            {t("downloadSubtitle", props.locale)}
          </p>

          <div class="mt-12 grid w-full max-w-4xl gap-6 sm:grid-cols-2">
            <article class="flex flex-col items-center justify-between gap-5 border border-white/10 bg-[#0d100f]/95 p-6">
              <div>
                <h2 class="font-anymc-font text-2xl text-[#74d5c1]">WINDOWS</h2>
                <p class="mt-2 font-f77-minecraft text-xs leading-6 text-text-secondary">
                  {t("downloadWindowsInfo", props.locale)}
                </p>
              </div>
              <Button
                buttonStyle="Hero"
                href={WINDOWS_DOWNLOAD_URL}
                external
                download="AnyMC-Installer.exe"
                class="w-full"
              >
                {t("downloadWindows", props.locale)}
              </Button>
            </article>

            <article class="flex flex-col items-center justify-between gap-5 border border-white/10 bg-[#0d100f]/95 p-6">
              <div>
                <h2 class="font-anymc-font text-2xl text-[#74d5c1]">LINUX</h2>
                <p class="mt-2 font-f77-minecraft text-xs leading-6 text-text-secondary">
                  {t("downloadLinuxInfo", props.locale)}
                </p>
              </div>
              <Button
                buttonStyle="Secondary"
                href={LINUX_DOWNLOAD_URL}
                external
                download="AnyMC-Installer-linux"
                class="w-full"
              >
                {t("downloadLinux", props.locale)}
              </Button>
            </article>
          </div>

          <section class="mt-12 w-full max-w-4xl border-y border-white/10 py-6 text-left">
            <h2 class="font-anymc-font text-lg text-white sm:text-xl">
              {t("downloadHighlightsHeading", props.locale)}
            </h2>
            <ul class="mt-3 space-y-2 font-f77-minecraft text-xs leading-6 text-text-secondary sm:text-sm">
              <li>• {t("downloadHighlight1", props.locale)}</li>
              <li>• {t("downloadHighlight2", props.locale)}</li>
              <li>• {t("downloadHighlight3", props.locale)}</li>
            </ul>
          </section>

          <div class="mt-8 flex flex-wrap items-center justify-center gap-6 font-f77-minecraft text-xs text-text-secondary sm:text-sm">
            <a
              href={GITHUB_RELEASES_URL}
              target="_blank"
              rel="noopener noreferrer"
              class="text-[#74d5c1] underline-offset-4 hover:underline"
            >
              {t("downloadAllReleases", props.locale)}
            </a>
            <A href={homePath()} class="underline-offset-4 hover:text-white hover:underline">
              {t("downloadBackHome", props.locale)}
            </A>
          </div>
        </div>
      </main>

      <SiteFooter locale={props.locale} />
    </div>
  );
}
