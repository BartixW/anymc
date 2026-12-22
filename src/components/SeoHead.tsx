import { createEffect } from "solid-js";
import { escape, isServer, ssr, useAssets } from "solid-js/web";
import { setLanguage, type Locale } from "~/i18n";
import { getPageSeo, type PageKey, type PageSeo } from "~/seo";

interface SeoHeadProps {
  page: PageKey;
  locale: Locale;
}

function attr(name: string, value: string) {
  return ` ${name}="${escape(value, true)}"`;
}

function serializeJsonLd(data: Record<string, unknown>) {
  return JSON.stringify(data).replace(/</g, "\\u003c");
}

function renderHeadMarkup(seo: PageSeo): string {
  const tags: string[] = [
    `<title data-seo-managed="true">${escape(seo.title)}</title>`,
    `<meta data-seo-managed="true"${attr("name", "description")}${attr("content", seo.description)} />`,
    `<meta data-seo-managed="true"${attr("name", "keywords")}${attr("content", seo.keywords)} />`,
    `<meta data-seo-managed="true"${attr("name", "robots")}${attr("content", seo.robots)} />`,
    `<meta data-seo-managed="true"${attr("property", "og:type")}${attr("content", seo.ogType)} />`,
    `<meta data-seo-managed="true"${attr("property", "og:site_name")}${attr("content", seo.ogSiteName)} />`,
    `<meta data-seo-managed="true"${attr("property", "og:title")}${attr("content", seo.title)} />`,
    `<meta data-seo-managed="true"${attr("property", "og:description")}${attr("content", seo.description)} />`,
    `<meta data-seo-managed="true"${attr("property", "og:locale")}${attr("content", seo.ogLocale)} />`,
    `<meta data-seo-managed="true"${attr("property", "og:locale:alternate")}${attr("content", seo.ogLocaleAlternate)} />`,
    `<meta data-seo-managed="true"${attr("property", "og:image")}${attr("content", seo.ogImage)} />`,
    `<meta data-seo-managed="true"${attr("property", "og:image:type")}${attr("content", "image/jpeg")} />`,
    `<meta data-seo-managed="true"${attr("property", "og:image:width")}${attr("content", "1200")} />`,
    `<meta data-seo-managed="true"${attr("property", "og:image:height")}${attr("content", "630")} />`,
    `<meta data-seo-managed="true"${attr("property", "og:image:alt")}${attr("content", seo.ogImageAlt)} />`,
    `<meta data-seo-managed="true"${attr("name", "twitter:card")}${attr("content", "summary_large_image")} />`,
    `<meta data-seo-managed="true"${attr("name", "twitter:title")}${attr("content", seo.title)} />`,
    `<meta data-seo-managed="true"${attr("name", "twitter:description")}${attr("content", seo.description)} />`,
    `<meta data-seo-managed="true"${attr("name", "twitter:image")}${attr("content", seo.ogImage)} />`,
    `<meta data-seo-managed="true"${attr("name", "twitter:image:alt")}${attr("content", seo.ogImageAlt)} />`,
  ];

  if (seo.canonicalUrl) {
    tags.push(
      `<link data-seo-managed="true"${attr("rel", "canonical")}${attr("href", seo.canonicalUrl)} />`,
      `<meta data-seo-managed="true"${attr("property", "og:url")}${attr("content", seo.canonicalUrl)} />`,
    );
  }

  for (const alternate of seo.alternates) {
    tags.push(
      `<link data-seo-managed="true"${attr("rel", "alternate")}${attr("hreflang", alternate.hreflang)}${attr("href", alternate.href)} />`,
    );
  }

  for (const schema of seo.jsonLd) {
    tags.push(
      `<script data-seo-managed="true" type="application/ld+json">${serializeJsonLd(schema)}</script>`,
    );
  }

  return tags.join("");
}

function appendMeta(attrs: Record<string, string>) {
  const el = document.createElement("meta");
  el.setAttribute("data-seo-managed", "true");
  for (const [key, value] of Object.entries(attrs)) {
    el.setAttribute(key, value);
  }
  document.head.appendChild(el);
}

function appendLink(attrs: Record<string, string>) {
  const el = document.createElement("link");
  el.setAttribute("data-seo-managed", "true");
  for (const [key, value] of Object.entries(attrs)) {
    el.setAttribute(key, value);
  }
  document.head.appendChild(el);
}

export function SeoHead(props: SeoHeadProps) {
  if (isServer) {
    const seo = getPageSeo(props.page, props.locale);
    useAssets(() => ssr(renderHeadMarkup(seo)));
  }

  createEffect(() => {
    setLanguage(props.locale);

    if (isServer || typeof document === "undefined") return;

    const seo = getPageSeo(props.page, props.locale);
    document.title = seo.title;
    document.documentElement.lang = seo.locale;

    for (const node of document.head.querySelectorAll('[data-seo-managed="true"]')) {
      node.remove();
    }

    appendMeta({ name: "description", content: seo.description });
    appendMeta({ name: "keywords", content: seo.keywords });
    appendMeta({ name: "robots", content: seo.robots });
    appendMeta({ property: "og:type", content: seo.ogType });
    appendMeta({ property: "og:site_name", content: seo.ogSiteName });
    appendMeta({ property: "og:title", content: seo.title });
    appendMeta({ property: "og:description", content: seo.description });
    appendMeta({ property: "og:locale", content: seo.ogLocale });
    appendMeta({ property: "og:locale:alternate", content: seo.ogLocaleAlternate });
    appendMeta({ property: "og:image", content: seo.ogImage });
    appendMeta({ property: "og:image:type", content: "image/jpeg" });
    appendMeta({ property: "og:image:width", content: "1200" });
    appendMeta({ property: "og:image:height", content: "630" });
    appendMeta({ property: "og:image:alt", content: seo.ogImageAlt });
    appendMeta({ name: "twitter:card", content: "summary_large_image" });
    appendMeta({ name: "twitter:title", content: seo.title });
    appendMeta({ name: "twitter:description", content: seo.description });
    appendMeta({ name: "twitter:image", content: seo.ogImage });
    appendMeta({ name: "twitter:image:alt", content: seo.ogImageAlt });

    if (seo.canonicalUrl) {
      appendLink({ rel: "canonical", href: seo.canonicalUrl });
      appendMeta({ property: "og:url", content: seo.canonicalUrl });
    }

    for (const alternate of seo.alternates) {
      appendLink({ rel: "alternate", hreflang: alternate.hreflang, href: alternate.href });
    }

    for (const schema of seo.jsonLd) {
      const script = document.createElement("script");
      script.setAttribute("data-seo-managed", "true");
      script.setAttribute("type", "application/ld+json");
      script.textContent = serializeJsonLd(schema);
      document.head.appendChild(script);
    }
  });

  return null;
}
