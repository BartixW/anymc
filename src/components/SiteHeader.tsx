import { A } from "@solidjs/router";
import { Show } from "solid-js";
import appIcon from "~/assets/app_icon.png?inline";
import githubIcon from "~/assets/ic_github.webp?inline";
import { Button } from "~/components/Button";
import { t, type Locale } from "~/i18n";
import { getLocalizedPath, GITHUB_URL } from "~/seo";

interface SiteHeaderProps {
  locale: Locale;
  currentPage: "home" | "download" | "notFound";
}

export function SiteHeader(props: SiteHeaderProps) {
  const alternateLocale = (): Locale => (props.locale === "pl" ? "en" : "pl");
  const homePath = () => getLocalizedPath("home", props.locale);
  const downloadPath = () => getLocalizedPath("download", props.locale);
  const languageSwitchPath = () => {
    const targetPage = props.currentPage === "download" ? "download" : "home";
    return getLocalizedPath(targetPage, alternateLocale());
  };

  return (
    <header class="flex w-full max-w-7xl items-center justify-between gap-4 px-5 py-5 sm:px-8">
      <A href={homePath()} class="flex min-w-0 items-center gap-3" aria-label="AnyMC Launcher">
        <img class="h-9 w-9 rendering-pixelated" src={appIcon} width={36} height={36} alt="" aria-hidden="true" />
        <span class="font-anymc-font text-lg sm:text-xl">ANYMC LAUNCHER</span>
      </A>
      <nav class="flex shrink-0 items-center gap-2 sm:gap-4" aria-label={t("siteNavigation", props.locale)}>
        <Button
          buttonStyle="Secondary"
          href={languageSwitchPath()}
          class="font-f77-minecraft text-xs uppercase sm:text-sm"
          aria-label={t("languageSwitchAria", props.locale)}
          hreflang={alternateLocale()}
        >
          {t("languageSwitch", props.locale)}
        </Button>
        <Show when={props.currentPage !== "download"}>
          <Button buttonStyle="Hero" href={downloadPath()} class="text-sm not-landscape:hidden">
            {t("install", props.locale)}
          </Button>
        </Show>
        <a
          href={GITHUB_URL}
          target="_blank"
          rel="noopener noreferrer"
          aria-label={t("githubAriaLabel", props.locale)}
          class="inline-flex items-center justify-center p-1 focus-visible:outline focus-visible:outline-white focus-visible:outline-offset-2"
        >
          <img src={githubIcon} alt="" aria-hidden="true" width={32} height={32} class="h-8 w-8 rendering-pixelated" />
        </a>
      </nav>
    </header>
  );
}
