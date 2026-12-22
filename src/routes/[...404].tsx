import { useLocation } from "@solidjs/router";
import { HttpStatusCode } from "@solidjs/start";
import { Button } from "~/components/Button";
import { SeoHead } from "~/components/SeoHead";
import { SiteFooter } from "~/components/SiteFooter";
import { SiteHeader } from "~/components/SiteHeader";
import { t, type Locale } from "~/i18n";
import { getLocaleFromPath, getLocalizedPath } from "~/seo";

export default function NotFound() {
  const location = useLocation();
  const locale = (): Locale => getLocaleFromPath(location.pathname);

  return (
    <div class="flex min-h-dvh flex-col items-center bg-[#080a09] text-white">
      <HttpStatusCode code={404} />
      <SeoHead page="notFound" locale={locale()} />
      <SiteHeader locale={locale()} currentPage="notFound" />

      <main class="hero-grid flex w-full flex-1 flex-col items-center justify-center px-5 py-16 text-center sm:px-8">
        <p class="mb-4 font-f77-minecraft text-xs uppercase tracking-[0.12em] text-[#74d5c1] sm:text-sm">404</p>
        <h1 class="font-anymc-font text-5xl leading-tight sm:text-6xl">{t("notFoundTitle", locale())}</h1>
        <p class="mt-6 max-w-xl font-f77-minecraft text-sm leading-7 text-text-secondary sm:text-base">
          {t("notFoundDescription", locale())}
        </p>
        <div class="mt-9 flex w-full flex-col items-center justify-center gap-4 sm:w-auto sm:flex-row">
          <Button buttonStyle="Hero" href={getLocalizedPath("home", locale())} class="w-full sm:w-auto">
            {t("notFoundHome", locale())}
          </Button>
          <Button buttonStyle="Secondary" href={getLocalizedPath("download", locale())} class="w-full sm:w-auto">
            {t("notFoundDownload", locale())}
          </Button>
        </div>
      </main>

      <SiteFooter locale={locale()} />
    </div>
  );
}
