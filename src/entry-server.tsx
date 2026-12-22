// @refresh reload
import { createHandler, StartServer } from "@solidjs/start/server";
import { getRequestEvent } from "solid-js/web";
import { getLocaleFromPath } from "~/seo";
import styles from "./app.css?inline";

function withBase(path: string) {
  const base = import.meta.env.BASE_URL || "/";
  const normalizedBase = base.endsWith("/") ? base : `${base}/`;
  return `${normalizedBase}${path.replace(/^\/+/, "")}`;
}

export default createHandler(() => {
  const event = getRequestEvent();
  const pathname = event ? new URL(event.request.url).pathname : "/";
  const lang = getLocaleFromPath(pathname);
  const fontStyles = `@font-face{font-family:'AnyMC Font';src:url('${withBase("fonts/AnyMCFont.woff2")}') format('woff2');font-display:swap;}@font-face{font-family:'F77 Minecraft';src:url('${withBase("fonts/F77_Minecraft.woff2")}') format('woff2');font-display:swap;}`;

  return (
    <StartServer
      document={({ assets, children, scripts }) => (
        <html lang={lang}>
          <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1" />
            <meta name="theme-color" content="#080a09" />
            <link rel="icon" href={withBase("favicon.ico")} />
            <link rel="icon" type="image/png" sizes="64x64" href={withBase("img/icon-64.png")} />
            <link rel="apple-touch-icon" sizes="180x180" href={withBase("apple-touch-icon.png")} />
            <link rel="manifest" href={withBase("site.webmanifest")} />
            <link rel="preload" href={withBase("fonts/F77_Minecraft.woff2")} as="font" type="font/woff2" crossorigin="anonymous" />
            <link rel="preload" href={withBase("fonts/AnyMCFont.woff2")} as="font" type="font/woff2" crossorigin="anonymous" />
            <style>{`${fontStyles}${styles}`}</style>
            {assets}
          </head>
          <body class="p-0 m-0">
            <div id="app">{children}</div>
            {scripts}
          </body>
        </html>
      )}
    />
  );
});
