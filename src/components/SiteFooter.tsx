import { A } from "@solidjs/router";
import { t, type Locale } from "~/i18n";
import { getLocalizedPath, GITHUB_URL } from "~/seo";

interface SiteFooterProps {
  locale: Locale;
}

export function SiteFooter(props: SiteFooterProps) {
  const homePath = () => getLocalizedPath("home", props.locale);
  const downloadPath = () => getLocalizedPath("download", props.locale);
  const alternateLocale = (): Locale => (props.locale === "pl" ? "en" : "pl");

  return (
    <footer class="w-full border-t border-white/10 px-5 py-6 text-center font-f77-minecraft text-[10px] leading-5 text-text-secondary sm:px-8">
      <div class="mx-auto flex max-w-7xl flex-col items-center justify-between gap-3 sm:flex-row">
        <p>{t("footerDisclaimer", props.locale)}</p>
        <nav class="flex shrink-0 items-center gap-4 text-xs" aria-label={t("siteNavigation", props.locale)}>
          <A href={homePath()} class="hover:text-white underline-offset-4 hover:underline">
            {t("footerHomeLink", props.locale)}
          </A>
          <A href={downloadPath()} class="hover:text-white underline-offset-4 hover:underline">
            {t("footerDownloadLink", props.locale)}
          </A>
          <a
            href={GITHUB_URL}
            target="_blank"
            rel="noopener noreferrer"
            class="hover:text-white underline-offset-4 hover:underline"
          >
            {t("footerGithubLink", props.locale)}
          </a>
          <A
            href={getLocalizedPath("home", alternateLocale())}
            hreflang={alternateLocale()}
            class="hover:text-white underline-offset-4 hover:underline"
          >
            {alternateLocale().toUpperCase()}
          </A>
        </nav>
      </div>
    </footer>
  );
}
